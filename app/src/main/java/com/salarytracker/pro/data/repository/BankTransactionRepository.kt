package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.data.db.dao.CategoryTotal
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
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

    fun getTotalExpensesForMonth(month: Int, year: Int): Flow<Double> {
        val (start, end) = monthBounds(month, year)
        return dao.getTotalDebitForDateRange(start, end)
    }

    fun getCategoryTotalsForMonth(month: Int, year: Int): Flow<List<CategoryTotal>> {
        val (start, end) = monthBounds(month, year)
        return dao.getCategoryTotalsForDateRange(start, end)
    }

    fun getExpensesForMonth(month: Int, year: Int): Flow<List<BankTransaction>> {
        val (start, end) = monthBounds(month, year)
        return dao.getDebitsByDateRange(start, end).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getById(id: Long): BankTransaction? = dao.getById(id)?.toDomain()

    suspend fun updateCategory(id: Long, category: String) = dao.updateCategory(id, category)

    suspend fun delete(tx: BankTransaction) = dao.delete(tx.toEntity())

    private fun monthBounds(month: Int, year: Int): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(year, month - 1, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = Calendar.getInstance().apply {
            set(year, month - 1, 1, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
            add(Calendar.MONTH, 1)
            add(Calendar.DAY_OF_MONTH, -1)
        }.timeInMillis
        return start to end
    }
}
