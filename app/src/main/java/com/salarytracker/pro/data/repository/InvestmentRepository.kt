package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.InvestmentDao
import com.salarytracker.pro.domain.model.Investment
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InvestmentRepository @Inject constructor(private val dao: InvestmentDao) {

    fun getAllInvestments(): Flow<List<Investment>> = dao.getAllInvestments().map { list -> list.map { it.toDomain() } }

    fun getInvestmentsByType(type: String): Flow<List<Investment>> =
        dao.getInvestmentsByType(type).map { list -> list.map { it.toDomain() } }

    fun getTotalAmountInvested(): Flow<Double> = dao.getTotalAmountInvested().map { it ?: 0.0 }

    fun getTotalCurrentValue(): Flow<Double> = dao.getTotalCurrentValue().map { it ?: 0.0 }

    suspend fun getInvestmentById(id: Long): Investment? = dao.getInvestmentById(id)?.toDomain()

    suspend fun addInvestment(investment: Investment): Long = dao.insert(investment.toEntity())

    suspend fun updateInvestment(investment: Investment) = dao.update(investment.toEntity())

    suspend fun deleteInvestment(investment: Investment) = dao.delete(investment.toEntity())
}
