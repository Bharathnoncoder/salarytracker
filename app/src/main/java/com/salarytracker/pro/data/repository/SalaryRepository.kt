package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.SalaryDao
import com.salarytracker.pro.domain.model.Salary
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalaryRepository @Inject constructor(private val dao: SalaryDao) {

    fun getAllSalaries(): Flow<List<Salary>> = dao.getAllSalaries().map { list -> list.map { it.toDomain() } }

    fun getSalariesByMonth(month: String, year: String): Flow<List<Salary>> =
        dao.getSalariesByMonth(month, year).map { list -> list.map { it.toDomain() } }

    fun getTotalIncomeForMonth(month: String, year: String): Flow<Double> =
        dao.getTotalIncomeForMonth(month, year).map { it ?: 0.0 }

    fun getTotalIncomeAllTime(): Flow<Double> =
        dao.getTotalIncomeAllTime().map { it ?: 0.0 }

    fun getRecentSalaries(limit: Int = 5): Flow<List<Salary>> =
        dao.getRecentSalaries(limit).map { list -> list.map { it.toDomain() } }

    suspend fun getSalaryById(id: Long): Salary? = dao.getSalaryById(id)?.toDomain()

    suspend fun addSalary(salary: Salary): Long = dao.insert(salary.toEntity())

    suspend fun updateSalary(salary: Salary) = dao.update(salary.toEntity())

    suspend fun deleteSalary(salary: Salary) = dao.delete(salary.toEntity())
}
