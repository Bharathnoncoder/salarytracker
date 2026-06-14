package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.data.db.dao.CategoryTotal
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BankTransactionRepository @Inject constructor(private val dao: BankTransactionDao) {

    fun getAllTransactions(): Flow<List<BankTransaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<BankTransaction>> =
        dao.getByDateRange(startDate, endDate).map { list -> list.map { it.toDomain() } }

    fun getByCycleId(cycleId: Long): Flow<List<BankTransaction>> =
        dao.getByCycleId(cycleId).map { list -> list.map { it.toDomain() } }

    fun getSalaryTransactions(): Flow<List<BankTransaction>> =
        dao.getSalaryTransactions().map { list -> list.map { it.toDomain() } }

    fun getTotalExpensesForCycle(cycleId: Long): Flow<Double> =
        dao.getTotalExpensesForCycle(cycleId).map { it ?: 0.0 }

    fun getCategoryTotalsForCycle(cycleId: Long): Flow<List<CategoryTotal>> =
        dao.getCategoryTotalsForCycle(cycleId)

    suspend fun getById(id: Long): BankTransaction? = dao.getById(id)?.toDomain()

    suspend fun updateCategory(id: Long, category: String) = dao.updateCategory(id, category)

    suspend fun delete(tx: BankTransaction) = dao.delete(tx.toEntity())
}
