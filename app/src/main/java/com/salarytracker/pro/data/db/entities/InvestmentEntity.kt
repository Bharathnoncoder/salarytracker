package com.salarytracker.pro.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "investments")
data class InvestmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val investmentType: String,
    val amountInvested: Double,
    val currentValue: Double,
    val purchaseDate: Long,
    val notes: String = "",
    val isSIP: Boolean = false,
    val sipAmount: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
