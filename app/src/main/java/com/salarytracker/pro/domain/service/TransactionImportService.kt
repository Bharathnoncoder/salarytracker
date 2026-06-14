package com.salarytracker.pro.domain.service

import android.util.Log
import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.data.db.dao.SalaryCycleDao
import com.salarytracker.pro.data.db.entities.BankTransactionEntity
import com.salarytracker.pro.data.db.entities.SalaryCycleEntity
import com.salarytracker.pro.domain.model.ImportResult
import com.salarytracker.pro.domain.model.ParsedTransaction
import com.salarytracker.pro.domain.model.SalaryCycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionImportService @Inject constructor(
    private val pdfParserService: PdfParserService,
    private val duplicateDetectionService: DuplicateDetectionService,
    private val categorizationService: ExpenseCategorizationService,
    private val salaryDetectionService: SalaryDetectionService,
    private val salaryCycleService: SalaryCycleService,
    private val bankTransactionDao: BankTransactionDao,
    private val salaryCycleDao: SalaryCycleDao
) {

    companion object {
        private const val TAG = "TransactionImportService"
    }

    /**
     * Full import pipeline for a single PDF file.
     * Parse → deduplicate → categorize → detect salary → persist → generate cycles.
     */
    suspend fun importPdf(
        filePath: String,
        sourcePdfName: String,
        fromDate: Long? = null,
        toDate: Long? = null
    ): ImportResult = withContext(Dispatchers.IO) {
        Log.i(TAG, "Starting import: $sourcePdfName")

        // Step 1: Parse
        val parsed = try {
            pdfParserService.parsePdf(filePath, fromDate, toDate)
        } catch (e: Exception) {
            Log.e(TAG, "Parse failed for $sourcePdfName", e)
            return@withContext ImportResult(parseErrors = 1)
        }

        val totalParsed = parsed.size
        var filteredOut = 0

        // Step 2: Date range filter (already applied in parsePdf, but count for reporting)
        val inRange = if (fromDate != null || toDate != null) {
            val filtered = parsed.filter { tx ->
                (fromDate == null || tx.transactionDate >= fromDate) &&
                (toDate == null || tx.transactionDate <= toDate)
            }
            filteredOut = totalParsed - filtered.size
            filtered
        } else {
            parsed
        }

        if (inRange.isEmpty()) {
            return@withContext ImportResult(totalParsed = totalParsed, filteredOut = filteredOut)
        }

        // Step 3: Deduplication
        val annotated = duplicateDetectionService.deduplicateAndAnnotate(inRange, sourcePdfName)
        val duplicatesSkipped = inRange.size - annotated.size

        if (annotated.isEmpty()) {
            return@withContext ImportResult(
                totalParsed = totalParsed,
                duplicatesSkipped = duplicatesSkipped,
                filteredOut = filteredOut
            )
        }

        // Step 4: Categorize + salary detection
        val credits = annotated.filter { (tx, _) -> tx.creditAmount > 0 }.map { it.first }
        val salaryTxs = salaryDetectionService.detectSalaryCredits(credits)
        val salaryHashes = salaryTxs.map { tx ->
            duplicateDetectionService.computeHash(tx.transactionDate, tx.description, tx.debitAmount, tx.creditAmount)
        }.toSet()

        // Step 5: Build entities
        val now = System.currentTimeMillis()
        val entities = annotated.map { (tx, hash) ->
            val isSalary = hash in salaryHashes
            val category = if (isSalary) {
                "SALARY_CREDIT"
            } else if (tx.isDebit()) {
                categorizationService.categorize(tx.description)
            } else {
                "CREDIT"
            }
            BankTransactionEntity(
                transactionDate = tx.transactionDate,
                description = tx.description,
                debitAmount = tx.debitAmount,
                creditAmount = tx.creditAmount,
                balance = tx.balance,
                category = category,
                isSalary = isSalary,
                isManualCategory = false,
                deduplicationHash = hash,
                sourcePdfName = sourcePdfName,
                createdAt = now,
                updatedAt = now
            )
        }

        // Step 6: Insert (IGNORE on duplicate hash)
        val insertedIds = bankTransactionDao.insertAll(entities)
        val inserted = insertedIds.count { it != -1L }
        Log.i(TAG, "Inserted $inserted / ${entities.size} transactions from $sourcePdfName")

        // Step 7: Generate salary cycles
        val cycles = salaryCycleService.generateCycles(salaryTxs)
        var cyclesGenerated = 0

        if (cycles.isNotEmpty()) {
            val cycleEntities = cycles.map { cycle ->
                SalaryCycleEntity(
                    cycleStartDate = cycle.cycleStartDate,
                    cycleEndDate = cycle.cycleEndDate,
                    salaryAmount = cycle.salaryAmount,
                    label = cycle.label,
                    createdAt = now,
                    updatedAt = now
                )
            }
            val cycleIds = salaryCycleDao.insertAll(cycleEntities)
            cyclesGenerated = cycleIds.count { it > 0 }

            // Step 8: Assign transactions to their cycles
            cycleIds.zip(cycles).forEach { (cycleId, cycle) ->
                if (cycleId > 0) {
                    bankTransactionDao.assignCycleToRange(
                        cycleId = cycleId,
                        startDate = cycle.cycleStartDate,
                        endDate = cycle.cycleEndDate
                    )
                }
            }
        }

        ImportResult(
            totalParsed = totalParsed,
            inserted = inserted,
            duplicatesSkipped = duplicatesSkipped,
            filteredOut = filteredOut,
            parseErrors = 0,
            cyclesGenerated = cyclesGenerated
        )
    }

    private fun ParsedTransaction.isDebit() = debitAmount > 0.0
}
