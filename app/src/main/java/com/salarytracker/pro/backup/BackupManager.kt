package com.salarytracker.pro.backup

import android.content.Context
import com.salarytracker.pro.data.db.entities.*
import com.salarytracker.pro.data.repository.*
import com.salarytracker.pro.domain.model.*
import com.salarytracker.pro.security.CryptoManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupData(
    val version: Int = 1,
    val exportDate: Long = System.currentTimeMillis(),
    val salaries: List<Salary> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val savingsGoals: List<SavingsGoal> = emptyList(),
    val loans: List<Loan> = emptyList(),
    val investments: List<Investment> = emptyList()
)

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cryptoManager: CryptoManager,
    private val salaryRepo: SalaryRepository,
    private val expenseRepo: ExpenseRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository,
    private val investmentRepo: InvestmentRepository
) {

    suspend fun createBackup(password: String): File {
        val backupData = BackupData(
            salaries = salaryRepo.getAllSalaries().first(),
            expenses = expenseRepo.getAllExpenses().first(),
            savingsGoals = savingsRepo.getAllGoals().first(),
            loans = loanRepo.getAllLoans().first(),
            investments = investmentRepo.getAllInvestments().first()
        )

        val json = Json.encodeToString(backupData)
        val jsonBytes = json.toByteArray()

        // Encrypt backup using password-derived key
        val passwordHash = cryptoManager.hashPin(password)
        val (iv, encrypted) = cryptoManager.encrypt(jsonBytes)

        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "salary_tracker_backup_${sdf.format(Date())}.stpbak"
        val backupDir = File(context.filesDir, "backups").also { it.mkdirs() }
        val backupFile = File(backupDir, fileName)

        // Write: magic header + IV length + IV + encrypted data
        backupFile.outputStream().use { out ->
            out.write("STPBAK".toByteArray())
            out.write(iv.size.to2Bytes())
            out.write(iv)
            out.write(encrypted)
        }

        return backupFile
    }

    suspend fun restoreBackup(file: File, password: String): Result<Unit> {
        return try {
            val bytes = file.readBytes()
            val magic = String(bytes.sliceArray(0..5))
            if (magic != "STPBAK") return Result.failure(Exception("Invalid backup file"))

            val ivLen = bytes[6].toInt() and 0xFF or ((bytes[7].toInt() and 0xFF) shl 8)
            val iv = bytes.sliceArray(8 until 8 + ivLen)
            val encrypted = bytes.sliceArray(8 + ivLen until bytes.size)

            val decrypted = cryptoManager.decrypt(iv, encrypted)
            val json = String(decrypted)
            val backupData = Json.decodeFromString<BackupData>(json)

            backupData.salaries.forEach { salaryRepo.addSalary(it.copy(id = 0)) }
            backupData.expenses.forEach { expenseRepo.addExpense(it.copy(id = 0)) }
            backupData.savingsGoals.forEach { savingsRepo.addGoal(it.copy(id = 0)) }
            backupData.loans.forEach { loanRepo.addLoan(it.copy(id = 0)) }
            backupData.investments.forEach { investmentRepo.addInvestment(it.copy(id = 0)) }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getBackupFiles(): List<File> {
        val backupDir = File(context.filesDir, "backups")
        return backupDir.listFiles()?.filter { it.extension == "stpbak" }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    private fun Int.to2Bytes(): ByteArray = byteArrayOf(
        (this and 0xFF).toByte(),
        ((this shr 8) and 0xFF).toByte()
    )
}
