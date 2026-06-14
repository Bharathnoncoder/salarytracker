package com.salarytracker.pro.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salaries")
data class SalaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyName: String,
    val amount: Double,
    val salaryDate: Long,
    val bonus: Double = 0.0,
    val incentives: Double = 0.0,
    val deductions: Double = 0.0,
    val notes: String = "",
    val incomeType: String = "MONTHLY",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
