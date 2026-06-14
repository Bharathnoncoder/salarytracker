package com.salarytracker.pro.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val loanType: String,
    val principalAmount: Double,
    val interestRate: Double,
    val emiAmount: Double,
    val dueDate: Int,
    val startDate: Long,
    val endDate: Long?,
    val remainingBalance: Double,
    val lenderName: String = "",
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
