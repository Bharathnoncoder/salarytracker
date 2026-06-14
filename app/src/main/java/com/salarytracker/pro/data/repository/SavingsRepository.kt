package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.SavingsDao
import com.salarytracker.pro.domain.model.SavingsGoal
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsRepository @Inject constructor(private val dao: SavingsDao) {

    fun getAllGoals(): Flow<List<SavingsGoal>> = dao.getAllGoals().map { list -> list.map { it.toDomain() } }

    fun getActiveGoals(): Flow<List<SavingsGoal>> = dao.getActiveGoals().map { list -> list.map { it.toDomain() } }

    fun getTotalSavings(): Flow<Double> = dao.getTotalSavings().map { it ?: 0.0 }

    suspend fun getGoalById(id: Long): SavingsGoal? = dao.getGoalById(id)?.toDomain()

    suspend fun addGoal(goal: SavingsGoal): Long = dao.insert(goal.toEntity())

    suspend fun updateGoal(goal: SavingsGoal) = dao.update(goal.toEntity())

    suspend fun deleteGoal(goal: SavingsGoal) = dao.delete(goal.toEntity())

    suspend fun addToGoal(id: Long, amount: Double) = dao.addToGoal(id, amount)
}
