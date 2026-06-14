package com.salarytracker.pro.data.db.dao

import androidx.room.*
import com.salarytracker.pro.data.db.entities.InvestmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(investment: InvestmentEntity): Long

    @Update
    suspend fun update(investment: InvestmentEntity)

    @Delete
    suspend fun delete(investment: InvestmentEntity)

    @Query("SELECT * FROM investments ORDER BY createdAt DESC")
    fun getAllInvestments(): Flow<List<InvestmentEntity>>

    @Query("SELECT * FROM investments WHERE id = :id")
    suspend fun getInvestmentById(id: Long): InvestmentEntity?

    @Query("SELECT * FROM investments WHERE investmentType = :type ORDER BY createdAt DESC")
    fun getInvestmentsByType(type: String): Flow<List<InvestmentEntity>>

    @Query("SELECT SUM(amountInvested) FROM investments")
    fun getTotalAmountInvested(): Flow<Double?>

    @Query("SELECT SUM(currentValue) FROM investments")
    fun getTotalCurrentValue(): Flow<Double?>
}
