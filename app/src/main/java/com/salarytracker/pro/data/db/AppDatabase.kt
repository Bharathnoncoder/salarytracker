package com.salarytracker.pro.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.salarytracker.pro.data.db.dao.*
import com.salarytracker.pro.data.db.entities.*

@Database(
    entities = [
        SalaryEntity::class,
        ExpenseEntity::class,
        SavingsGoalEntity::class,
        LoanEntity::class,
        InvestmentEntity::class,
        BudgetEntity::class,
        BankTransactionEntity::class,
        SalaryCycleEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun salaryDao(): SalaryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun savingsDao(): SavingsDao
    abstract fun loanDao(): LoanDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun budgetDao(): BudgetDao
    abstract fun bankTransactionDao(): BankTransactionDao
    abstract fun salaryCycleDao(): SalaryCycleDao

    companion object {
        const val DATABASE_NAME = "salary_tracker.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `salary_cycles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cycleStartDate` INTEGER NOT NULL,
                        `cycleEndDate` INTEGER NOT NULL,
                        `salaryAmount` REAL NOT NULL,
                        `sourceBankTransactionId` INTEGER,
                        `isManuallyCreated` INTEGER NOT NULL DEFAULT 0,
                        `label` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `bank_transactions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `transactionDate` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `debitAmount` REAL NOT NULL DEFAULT 0.0,
                        `creditAmount` REAL NOT NULL DEFAULT 0.0,
                        `balance` REAL,
                        `category` TEXT NOT NULL DEFAULT 'CUSTOM',
                        `isSalary` INTEGER NOT NULL DEFAULT 0,
                        `isManualCategory` INTEGER NOT NULL DEFAULT 0,
                        `deduplicationHash` TEXT NOT NULL,
                        `sourcePdfName` TEXT NOT NULL DEFAULT '',
                        `salaryCycleId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                """.trimIndent())

                database.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_bank_transactions_deduplicationHash`
                    ON `bank_transactions` (`deduplicationHash`)
                """.trimIndent())
            }
        }
    }
}
