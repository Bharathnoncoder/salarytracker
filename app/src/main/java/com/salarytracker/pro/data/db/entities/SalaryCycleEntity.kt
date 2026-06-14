package com.salarytracker.pro.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salary_cycles")
data class SalaryCycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cycleStartDate: Long,
    val cycleEndDate: Long,
    val salaryAmount: Double,
    val sourceBankTransactionId: Long? = null,
    val isManuallyCreated: Boolean = false,
    val label: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
