package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.SalaryCycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryCycleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cycle: SalaryCycleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cycles: List<SalaryCycleEntity>): List<Long>

    @Update
    suspend fun update(cycle: SalaryCycleEntity)

    @Delete
    suspend fun delete(cycle: SalaryCycleEntity)

    @Query("SELECT * FROM salary_cycles ORDER BY cycleStartDate DESC")
    fun getAllCycles(): Flow<List<SalaryCycleEntity>>

    @Query("SELECT * FROM salary_cycles WHERE id = :id")
    suspend fun getById(id: Long): SalaryCycleEntity?

    @Query("""
        SELECT * FROM salary_cycles
        WHERE cycleStartDate <= :timestamp AND cycleEndDate >= :timestamp
        LIMIT 1
    """)
    suspend fun getCycleContainingDate(timestamp: Long): SalaryCycleEntity?

    @Query("SELECT * FROM salary_cycles ORDER BY cycleStartDate DESC LIMIT 1")
    suspend fun getMostRecentCycle(): SalaryCycleEntity?

    @Query("SELECT * FROM salary_cycles ORDER BY cycleStartDate DESC LIMIT :limit")
    fun getRecentCycles(limit: Int = 12): Flow<List<SalaryCycleEntity>>

    @Query("SELECT COUNT(*) FROM salary_cycles")
    suspend fun getCycleCount(): Int
}
