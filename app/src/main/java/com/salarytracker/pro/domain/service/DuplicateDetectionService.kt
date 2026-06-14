package com.salarytracker.pro.domain.service

import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.domain.model.ParsedTransaction
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuplicateDetectionService @Inject constructor(
    private val bankTransactionDao: BankTransactionDao
) {
    /**
     * Compute a deterministic hash from the transaction's key fields.
     * Date is normalized to start-of-day to handle timezone drift between overlapping PDF exports.
     */
    fun computeHash(
        date: Long,
        description: String,
        debitAmount: Double,
        creditAmount: Double
    ): String {
        val dayEpoch = date / 86_400_000L * 86_400_000L
        val normalized = description.lowercase().trim().replace(Regex("\\s+"), " ")
        val raw = "$dayEpoch|$normalized|${"%.2f".format(debitAmount)}|${"%.2f".format(creditAmount)}"
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    /**
     * Returns only the candidates whose hashes do not already exist in the database,
     * paired with their computed hash strings.
     */
    suspend fun deduplicateAndAnnotate(
        candidates: List<ParsedTransaction>,
        pdfName: String
    ): List<Pair<ParsedTransaction, String>> {
        if (candidates.isEmpty()) return emptyList()

        val annotated = candidates.map { tx ->
            tx to computeHash(tx.transactionDate, tx.description, tx.debitAmount, tx.creditAmount)
        }

        val allHashes = annotated.map { it.second }
        val existingHashes = bankTransactionDao.getExistingHashes(allHashes).toSet()

        return annotated.filter { (_, hash) -> hash !in existingHashes }
    }
}
