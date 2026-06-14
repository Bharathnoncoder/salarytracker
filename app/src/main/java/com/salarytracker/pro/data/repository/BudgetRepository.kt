package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.BudgetDao
import com.salarytracker.pro.domain.model.Budget
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(private val dao: BudgetDao) {

    fun getBudgetsForMonth(month: Int, year: Int): Flow<List<Budget>> =
        dao.getBudgetsForMonth(month, year).map { list -> list.map { it.toDomain() } }

    fun getTotalBudgetForMonth(month: Int, year: Int): Flow<Double> =
        dao.getTotalBudgetForMonth(month, year).map { it ?: 0.0 }

    suspend fun getBudgetById(id: Long): Budget? = dao.getBudgetById(id)?.toDomain()

    suspend fun getBudgetForCategory(category: String, month: Int, year: Int): Budget? =
        dao.getBudgetForCategory(category, month, year)?.toDomain()

    suspend fun addBudget(budget: Budget): Long = dao.insert(budget.toEntity())

    suspend fun updateBudget(budget: Budget) = dao.update(budget.toEntity())

    suspend fun deleteBudget(budget: Budget) = dao.delete(budget.toEntity())
}
