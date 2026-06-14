package com.salarytracker.pro.domain.service

import android.util.Log
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor
import com.itextpdf.kernel.pdf.canvas.parser.listener.LocationTextExtractionStrategy
import com.itextpdf.kernel.pdf.canvas.parser.listener.SimpleTextExtractionStrategy
import com.salarytracker.pro.domain.model.ParsedTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfParserService @Inject constructor() {

    companion object {
        private const val TAG = "PdfParserService"

        private val DATE_FORMATS = listOf(
            "dd/MM/yyyy", "dd-MM-yyyy", "dd.MM.yyyy",
            "dd MMM yyyy", "dd-MMM-yy", "dd/MM/yy", "dd MMM yy", "dd-MMM-yyyy"
        )

        // HDFC: date  narration  chq/ref  value_date  withdrawal  deposit  balance
        private val PATTERN_HDFC = Regex(
            """(\d{2}/\d{2}/\d{4})\s+(.+?)\s+[\w/\-]*\s+\d{2}/\d{2}/\d{4}\s+([\d,]*\.?\d*)\s+([\d,]*\.?\d*)\s+([\d,]+\.?\d*)"""
        )

        // SBI / Axis: date  description  ref?  debit  credit  balance
        private val PATTERN_SBI = Regex(
            """(\d{2}[/-]\d{2}[/-]\d{4})\s+(.{5,80}?)\s+([\d,]+\.\d{2})\s+([\d,]+\.\d{2})\s+([\d,]+\.\d{2})"""
        )

        // Generic: date  description  amount (one or two amounts at end)
        private val PATTERN_GENERIC = Regex(
            """(\d{2}[/\-]\d{2}[/\-]\d{2,4})\s+(.{5,80}?)\s+([\d,]+\.?\d*)\s+([\d,]+\.?\d*)"""
        )

        // ICICI location-extracted format: serial#  DD.MM.YYYY  amount  balance
        // LocationTextExtractionStrategy places all on one line; one column is blank so only 2 numbers appear.
        private val ICICI_ROW = Regex("""^\d+\s+(\d{2}\.\d{2}\.\d{4})\s+([\d,]+\.\d{2})\s+([\d,]+\.\d{2})\s*$""")

        private val ICICI_DATE_LINE = Regex(""".*\d{2}\.\d{2}\.\d{4}.*""")
        private val SALARY_CREDIT_KEYWORDS = Regex("""(?i)salary|payroll|wages|neft.*cr|imps.*cr""")
    }

    suspend fun parsePdf(
        filePath: String,
        fromDate: Long? = null,
        toDate: Long? = null
    ): List<ParsedTransaction> = withContext(Dispatchers.IO) {
        try {
            val simpleText = extractText(filePath, useLocation = false)
            val locationText = extractText(filePath, useLocation = true)
            val combined = simpleText + locationText
            if (combined.isBlank()) {
                Log.w(TAG, "No text extracted from $filePath — may be a scanned PDF")
                return@withContext emptyList()
            }
            val transactions = parseTransactions(simpleText, locationText)
            if (fromDate != null || toDate != null) {
                transactions.filter { tx ->
                    (fromDate == null || tx.transactionDate >= fromDate) &&
                    (toDate == null || tx.transactionDate <= toDate)
                }
            } else {
                transactions
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse PDF: $filePath", e)
            emptyList()
        }
    }

    private fun extractText(filePath: String, useLocation: Boolean): String {
        val sb = StringBuilder()
        PdfReader(filePath).use { reader ->
            PdfDocument(reader).use { pdf ->
                for (i in 1..pdf.numberOfPages) {
                    val page = pdf.getPage(i)
                    val strategy = if (useLocation) LocationTextExtractionStrategy()
                                   else SimpleTextExtractionStrategy()
                    val text = PdfTextExtractor.getTextFromPage(page, strategy)
                    sb.append(text).append("\n")
                }
            }
        }
        return sb.toString()
    }

    private fun parseTransactions(simpleText: String, locationText: String): List<ParsedTransaction> {
        // HDFC: most specific, try first on simple extraction
        val hdfcResults = tryPattern(simpleText, PATTERN_HDFC, isHdfc = true)
        if (hdfcResults.isNotEmpty()) return hdfcResults

        // ICICI: dot-separated dates + single amount column; requires location extraction
        val iciciResults = tryPatternIcici(locationText)
        if (iciciResults.isNotEmpty()) return iciciResults

        // SBI/Axis
        val sbiResults = tryPattern(simpleText, PATTERN_SBI, isHdfc = false)
        if (sbiResults.isNotEmpty()) return sbiResults

        // Generic fallback
        return tryPattern(simpleText, PATTERN_GENERIC, isHdfc = false)
    }

    private fun tryPatternIcici(locationText: String): List<ParsedTransaction> {
        val lines = locationText.lines()
        val results = mutableListOf<ParsedTransaction>()

        // Find all row-matched line indices
        val rowIndices = lines.indices.filter { i -> ICICI_ROW.matches(lines[i].trim()) }
        if (rowIndices.isEmpty()) return emptyList()

        var previousBalance: Double? = null

        for (idx in rowIndices.indices) {
            val lineIdx = rowIndices[idx]
            val match = ICICI_ROW.matchEntire(lines[lineIdx].trim()) ?: continue
            val date = parseDate(match.groupValues[1]) ?: continue
            val amount = parseAmount(match.groupValues[2])
            val balance = parseAmount(match.groupValues[3])

            // Payee name: line immediately before this row, if it looks like a name (not another date row)
            val prevLine = if (lineIdx > 0) lines[lineIdx - 1].trim() else ""
            val payeeName = if (prevLine.isNotBlank() && !ICICI_DATE_LINE.matches(prevLine)) prevLine else ""

            // All description lines after this row, up to (but not including) next row's payee line
            val nextRowStart = if (idx + 1 < rowIndices.size) rowIndices[idx + 1] else lines.size
            val refLineEnd = maxOf(lineIdx + 1, nextRowStart - 1)  // exclude next row's payee line
            val allRefLines = (lineIdx + 1 until refLineEnd)
                .map { lines.getOrElse(it) { "" }.trim() }
                .filter { it.isNotBlank() }

            // Description: payee name + first reference line
            val description = listOf(payeeName, allRefLines.firstOrNull() ?: "")
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .replace(Regex("\\s{2,}"), " ")
                .trim()
                .ifBlank { "TRANSACTION" }

            // Debit vs credit: infer from running balance direction
            val (debit, credit) = if (previousBalance != null) {
                if (balance >= previousBalance!!) 0.0 to amount else amount to 0.0
            } else {
                // First transaction: keyword search across all reference lines for better accuracy
                val fullContext = (listOf(payeeName) + allRefLines).joinToString(" ")
                if (SALARY_CREDIT_KEYWORDS.containsMatchIn(fullContext)) 0.0 to amount
                else amount to 0.0
            }
            previousBalance = balance

            if (amount > 0) {
                results.add(ParsedTransaction(date, description, debit, credit, balance))
            }
        }
        return results
    }

    private fun tryPattern(
        text: String,
        pattern: Regex,
        isHdfc: Boolean
    ): List<ParsedTransaction> {
        val results = mutableListOf<ParsedTransaction>()
        for (match in pattern.findAll(text)) {
            val groups = match.groupValues
            try {
                val date = parseDate(groups[1]) ?: continue
                val description = groups[2].trim().replace(Regex("\\s{2,}"), " ")
                val amount1 = parseAmount(groups[3])
                val amount2 = parseAmount(groups[4])
                val balance = if (groups.size > 5) parseAmount(groups[5]) else null

                val (debit, credit) = if (isHdfc) {
                    amount1 to amount2
                } else {
                    if (amount1 > 0 && amount2 == 0.0) amount1 to 0.0
                    else if (amount2 > 0 && amount1 == 0.0) 0.0 to amount2
                    else amount1 to amount2
                }

                if (debit > 0 || credit > 0) {
                    results.add(ParsedTransaction(date, description, debit, credit, balance))
                }
            } catch (e: Exception) {
                Log.w(TAG, "Skipping malformed transaction row", e)
            }
        }
        return results
    }

    internal fun parseDate(dateStr: String): Long? {
        val cleaned = dateStr.trim()
        for (format in DATE_FORMATS) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                sdf.isLenient = false
                val date = sdf.parse(cleaned) ?: continue
                return date.time
            } catch (_: Exception) { }
        }
        return null
    }

    private fun parseAmount(raw: String): Double {
        if (raw.isBlank()) return 0.0
        return raw.replace(",", "").toDoubleOrNull() ?: 0.0
    }
}
