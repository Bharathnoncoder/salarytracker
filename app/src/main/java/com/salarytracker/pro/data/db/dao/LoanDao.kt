package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.LoanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(loan: LoanEntity): Long

    @Update
    suspend fun update(loan: LoanEntity)

    @Delete
    suspend fun delete(loan: LoanEntity)

    @Query("SELECT * FROM loans ORDER BY createdAt DESC")
    fun getAllLoans(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE id = :id")
    suspend fun getLoanById(id: Long): LoanEntity?

    @Query("SELECT * FROM loans WHERE isActive = 1 ORDER BY dueDate ASC")
    fun getActiveLoans(): Flow<List<LoanEntity>>

    @Query("SELECT SUM(emiAmount) FROM loans WHERE isActive = 1")
    fun getTotalMonthlyEmi(): Flow<Double?>

    @Query("SELECT SUM(remainingBalance) FROM loans WHERE isActive = 1")
    fun getTotalRemainingDebt(): Flow<Double?>
}
