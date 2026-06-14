package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: SavingsGoalEntity): Long

    @Update
    suspend fun update(goal: SavingsGoalEntity)

    @Delete
    suspend fun delete(goal: SavingsGoalEntity)

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun getAllGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getGoalById(id: Long): SavingsGoalEntity?

    @Query("SELECT * FROM savings_goals WHERE isCompleted = 0 ORDER BY deadline ASC")
    fun getActiveGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT SUM(currentAmount) FROM savings_goals WHERE isCompleted = 0")
    fun getTotalSavings(): Flow<Double?>

    @Query("UPDATE savings_goals SET currentAmount = currentAmount + :amount, updatedAt = :timestamp WHERE id = :id")
    suspend fun addToGoal(id: Long, amount: Double, timestamp: Long = System.currentTimeMillis())
}
