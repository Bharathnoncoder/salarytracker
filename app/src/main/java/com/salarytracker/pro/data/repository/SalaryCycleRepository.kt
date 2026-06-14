package com.salarytracker.pro.data.repository

import com.salarytracker.pro.data.db.dao.SalaryCycleDao
import com.salarytracker.pro.domain.model.SalaryCycle
import com.salarytracker.pro.domain.model.toDomain
import com.salarytracker.pro.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalaryCycleRepository @Inject constructor(private val dao: SalaryCycleDao) {

    fun getAllCycles(): Flow<List<SalaryCycle>> =
        dao.getAllCycles().map { list -> list.map { it.toDomain() } }

    fun getRecentCycles(limit: Int = 12): Flow<List<SalaryCycle>> =
        dao.getRecentCycles(limit).map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): SalaryCycle? = dao.getById(id)?.toDomain()

    suspend fun getCycleContainingDate(timestamp: Long): SalaryCycle? =
        dao.getCycleContainingDate(timestamp)?.toDomain()

    suspend fun getMostRecentCycle(): SalaryCycle? = dao.getMostRecentCycle()?.toDomain()

    suspend fun getCycleCount(): Int = dao.getCycleCount()

    suspend fun addCycle(cycle: SalaryCycle): Long = dao.insert(cycle.toEntity())

    suspend fun updateCycle(cycle: SalaryCycle) = dao.update(cycle.toEntity())

    suspend fun deleteCycle(cycle: SalaryCycle) = dao.delete(cycle.toEntity())
}
