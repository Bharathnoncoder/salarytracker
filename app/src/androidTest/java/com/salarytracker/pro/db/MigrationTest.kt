package com.salarytracker.pro.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.salarytracker.pro.data.db.AppDatabase
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    companion object {
        private const val TEST_DB = "migration-test"
    }

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate1To2_preservesExistingTables() {
        // Create version 1 database and insert data into existing tables
        helper.createDatabase(TEST_DB, 1).apply {
            // Insert a salary record into the existing v1 table
            execSQL("""
                INSERT INTO salaries (companyName, amount, salaryDate, bonus, deductions)
                VALUES ('Test Corp', 50000.0, 1700000000000, 0.0, 0.0)
            """.trimIndent())
            close()
        }

        // Run migration 1 → 2
        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, AppDatabase.MIGRATION_1_2)

        // Verify existing salary record survived
        val cursor = db.query("SELECT * FROM salaries WHERE companyName = 'Test Corp'")
        assertTrue("Salary record should survive migration", cursor.count > 0)
        cursor.close()

        // Verify new tables exist
        val bankTxCursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='bank_transactions'")
        assertTrue("bank_transactions table should exist", bankTxCursor.count > 0)
        bankTxCursor.close()

        val cycleCursor = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='salary_cycles'")
        assertTrue("salary_cycles table should exist", cycleCursor.count > 0)
        cycleCursor.close()

        // Verify unique index on deduplicationHash
        val indexCursor = db.query(
            "SELECT name FROM sqlite_master WHERE type='index' AND name='index_bank_transactions_deduplicationHash'"
        )
        assertTrue("Unique index on deduplicationHash should exist", indexCursor.count > 0)
        indexCursor.close()

        db.close()
    }

    @Test
    fun migrate1To2_bankTransactionsTableHasCorrectColumns() {
        helper.createDatabase(TEST_DB + "_cols", 1).close()
        val db = helper.runMigrationsAndValidate(TEST_DB + "_cols", 2, true, AppDatabase.MIGRATION_1_2)

        // Insert a test row to verify column structure
        db.execSQL("""
            INSERT INTO bank_transactions
            (transactionDate, description, debitAmount, creditAmount, balance, category,
             isSalary, isManualCategory, deduplicationHash, sourcePdfName, salaryCycleId,
             createdAt, updatedAt)
            VALUES (1700000000000, 'Test Tx', 250.0, 0.0, NULL, 'FOOD', 0, 0, 'abc123hash', 'test.pdf', NULL,
                    1700000000000, 1700000000000)
        """.trimIndent())

        val cursor = db.query("SELECT * FROM bank_transactions WHERE description = 'Test Tx'")
        assertTrue(cursor.count > 0)
        cursor.close()
        db.close()
    }

    @Test
    fun migrate1To2_salaryCyclesTableHasCorrectColumns() {
        helper.createDatabase(TEST_DB + "_cycles", 1).close()
        val db = helper.runMigrationsAndValidate(TEST_DB + "_cycles", 2, true, AppDatabase.MIGRATION_1_2)

        db.execSQL("""
            INSERT INTO salary_cycles
            (cycleStartDate, cycleEndDate, salaryAmount, sourceBankTransactionId,
             isManuallyCreated, label, createdAt, updatedAt)
            VALUES (1700000000000, 1702678399000, 50000.0, NULL, 0, 'Nov 2023',
                    1700000000000, 1700000000000)
        """.trimIndent())

        val cursor = db.query("SELECT * FROM salary_cycles WHERE label = 'Nov 2023'")
        assertTrue(cursor.count > 0)
        cursor.close()
        db.close()
    }

    @Test
    fun migrate1To2_deduplicationHashUniquenessEnforced() {
        helper.createDatabase(TEST_DB + "_dedup", 1).close()
        val db = helper.runMigrationsAndValidate(TEST_DB + "_dedup", 2, true, AppDatabase.MIGRATION_1_2)

        val insertSql = """
            INSERT INTO bank_transactions
            (transactionDate, description, debitAmount, creditAmount, balance, category,
             isSalary, isManualCategory, deduplicationHash, sourcePdfName, salaryCycleId,
             createdAt, updatedAt)
            VALUES (1700000000000, 'TX', 100.0, 0.0, NULL, 'CUSTOM', 0, 0, 'DUPLICATE_HASH', 'f.pdf', NULL,
                    1700000000000, 1700000000000)
        """.trimIndent()
        db.execSQL(insertSql)

        // Second insert with same hash should fail (UNIQUE constraint)
        var threw = false
        try {
            db.execSQL(insertSql)
        } catch (e: Exception) {
            threw = true
        }
        assertTrue("UNIQUE constraint should have prevented duplicate hash insertion", threw)
        db.close()
    }
}
