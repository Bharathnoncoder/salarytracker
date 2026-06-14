package com.salarytracker.pro.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bank_transactions",
    indices = [Index(value = ["deduplicationHash"], unique = true)]
)
data class BankTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionDate: Long,
    val description: String,
    val debitAmount: Double = 0.0,
    val creditAmount: Double = 0.0,
    val balance: Double? = null,
    val category: String = "CUSTOM",
    val isSalary: Boolean = false,
    val isManualCategory: Boolean = false,
    val deduplicationHash: String,
    val sourcePdfName: String = "",
    val salaryCycleId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
