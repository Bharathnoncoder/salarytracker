package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.SalaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(salary: SalaryEntity): Long

    @Update
    suspend fun update(salary: SalaryEntity)

    @Delete
    suspend fun delete(salary: SalaryEntity)

    @Query("SELECT * FROM salaries ORDER BY salaryDate DESC")
    fun getAllSalaries(): Flow<List<SalaryEntity>>

    @Query("SELECT * FROM salaries WHERE id = :id")
    suspend fun getSalaryById(id: Long): SalaryEntity?

    @Query("""
        SELECT * FROM salaries
        WHERE strftime('%m', salaryDate / 1000, 'unixepoch') = :month
        AND strftime('%Y', salaryDate / 1000, 'unixepoch') = :year
        ORDER BY salaryDate DESC
    """)
    fun getSalariesByMonth(month: String, year: String): Flow<List<SalaryEntity>>

    @Query("SELECT SUM(amount + bonus + incentives - deductions) FROM salaries WHERE strftime('%m', salaryDate / 1000, 'unixepoch') = :month AND strftime('%Y', salaryDate / 1000, 'unixepoch') = :year")
    fun getTotalIncomeForMonth(month: String, year: String): Flow<Double?>

    @Query("SELECT SUM(amount + bonus + incentives - deductions) FROM salaries")
    fun getTotalIncomeAllTime(): Flow<Double?>

    @Query("SELECT * FROM salaries ORDER BY salaryDate DESC LIMIT :limit")
    fun getRecentSalaries(limit: Int = 5): Flow<List<SalaryEntity>>
}
