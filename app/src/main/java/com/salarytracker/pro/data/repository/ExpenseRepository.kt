package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.CategoryTotal
import com.salarytracker.pro.data.db.dao.ExpenseDao
import com.salarytracker.pro.domain.model.Expense
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(private val dao: ExpenseDao) {

    fun getAllExpenses(): Flow<List<Expense>> = dao.getAllExpenses().map { list -> list.map { it.toDomain() } }

    fun getExpensesByMonth(month: String, year: String): Flow<List<Expense>> =
        dao.getExpensesByMonth(month, year).map { list -> list.map { it.toDomain() } }

    fun getExpensesByCategory(category: String): Flow<List<Expense>> =
        dao.getExpensesByCategory(category).map { list -> list.map { it.toDomain() } }

    fun searchExpenses(query: String): Flow<List<Expense>> =
        dao.searchExpenses(query).map { list -> list.map { it.toDomain() } }

    fun getTotalExpensesForMonth(month: String, year: String): Flow<Double> =
        dao.getTotalExpensesForMonth(month, year).map { it ?: 0.0 }

    fun getCategoryTotalsForMonth(month: String, year: String): Flow<List<CategoryTotal>> =
        dao.getCategoryTotalsForMonth(month, year)

    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> =
        dao.getExpensesByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    suspend fun getExpenseById(id: Long): Expense? = dao.getExpenseById(id)?.toDomain()

    suspend fun addExpense(expense: Expense): Long = dao.insert(expense.toEntity())

    suspend fun updateExpense(expense: Expense) = dao.update(expense.toEntity())

    suspend fun deleteExpense(expense: Expense) = dao.delete(expense.toEntity())
}
