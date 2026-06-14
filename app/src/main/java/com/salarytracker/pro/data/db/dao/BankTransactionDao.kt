package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.BankTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BankTransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tx: BankTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(transactions: List<BankTransactionEntity>): List<Long>

    @Update
    suspend fun update(tx: BankTransactionEntity)

    @Delete
    suspend fun delete(tx: BankTransactionEntity)

    @Query("SELECT * FROM bank_transactions ORDER BY transactionDate DESC")
    fun getAllTransactions(): Flow<List<BankTransactionEntity>>

    @Query("SELECT * FROM bank_transactions WHERE id = :id")
    suspend fun getById(id: Long): BankTransactionEntity?

    @Query("""
        SELECT * FROM bank_transactions
        WHERE transactionDate >= :startDate AND transactionDate <= :endDate
        ORDER BY transactionDate DESC
    """)
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<BankTransactionEntity>>

    @Query("SELECT * FROM bank_transactions WHERE salaryCycleId = :cycleId ORDER BY transactionDate DESC")
    fun getByCycleId(cycleId: Long): Flow<List<BankTransactionEntity>>

    @Query("SELECT * FROM bank_transactions WHERE isSalary = 1 ORDER BY transactionDate DESC")
    fun getSalaryTransactions(): Flow<List<BankTransactionEntity>>

    @Query("""
        SELECT * FROM bank_transactions
        WHERE isSalary = 1 AND transactionDate >= :startDate AND transactionDate <= :endDate
        ORDER BY transactionDate ASC
    """)
    suspend fun getSalaryTransactionsInRange(startDate: Long, endDate: Long): List<BankTransactionEntity>

    @Query("SELECT deduplicationHash FROM bank_transactions WHERE deduplicationHash IN (:hashes)")
    suspend fun getExistingHashes(hashes: List<String>): List<String>

    @Query("""
        SELECT SUM(debitAmount) FROM bank_transactions
        WHERE salaryCycleId = :cycleId AND isSalary = 0
    """)
    fun getTotalExpensesForCycle(cycleId: Long): Flow<Double?>

    @Query("""
        SELECT category, SUM(debitAmount) as total
        FROM bank_transactions
        WHERE salaryCycleId = :cycleId AND isSalary = 0
        GROUP BY category
    """)
    fun getCategoryTotalsForCycle(cycleId: Long): Flow<List<CategoryTotal>>

    @Query("""
        UPDATE bank_transactions
        SET salaryCycleId = :cycleId, updatedAt = :now
        WHERE transactionDate >= :startDate AND transactionDate <= :endDate
    """)
    suspend fun assignCycleToRange(
        cycleId: Long,
        startDate: Long,
        endDate: Long,
        now: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE bank_transactions
        SET category = :category, isManualCategory = 1, updatedAt = :now
        WHERE id = :id
    """)
    suspend fun updateCategory(
        id: Long,
        category: String,
        now: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT COALESCE(SUM(debitAmount), 0.0) FROM bank_transactions
        WHERE transactionDate >= :startDate AND transactionDate <= :endDate AND debitAmount > 0
    """)
    fun getTotalDebitForDateRange(startDate: Long, endDate: Long): Flow<Double>

    @Query("""
        SELECT category, SUM(debitAmount) as total
        FROM bank_transactions
        WHERE transactionDate >= :startDate AND transactionDate <= :endDate AND debitAmount > 0
        GROUP BY category ORDER BY total DESC
    """)
    fun getCategoryTotalsForDateRange(startDate: Long, endDate: Long): Flow<List<CategoryTotal>>

    @Query("""
        SELECT * FROM bank_transactions
        WHERE transactionDate >= :startDate AND transactionDate <= :endDate AND debitAmount > 0
        ORDER BY transactionDate DESC
    """)
    fun getDebitsByDateRange(startDate: Long, endDate: Long): Flow<List<BankTransactionEntity>>
}
