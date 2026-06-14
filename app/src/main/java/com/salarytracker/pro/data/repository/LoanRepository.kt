package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.LoanDao
import com.salarytracker.pro.domain.model.Loan
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoanRepository @Inject constructor(private val dao: LoanDao) {

    fun getAllLoans(): Flow<List<Loan>> = dao.getAllLoans().map { list -> list.map { it.toDomain() } }

    fun getActiveLoans(): Flow<List<Loan>> = dao.getActiveLoans().map { list -> list.map { it.toDomain() } }

    fun getTotalMonthlyEmi(): Flow<Double> = dao.getTotalMonthlyEmi().map { it ?: 0.0 }

    fun getTotalRemainingDebt(): Flow<Double> = dao.getTotalRemainingDebt().map { it ?: 0.0 }

    suspend fun getLoanById(id: Long): Loan? = dao.getLoanById(id)?.toDomain()

    suspend fun addLoan(loan: Loan): Long = dao.insert(loan.toEntity())

    suspend fun updateLoan(loan: Loan) = dao.update(loan.toEntity())

    suspend fun deleteLoan(loan: Loan) = dao.delete(loan.toEntity())
}
