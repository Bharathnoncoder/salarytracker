package com.salarytracker.pro.domain.service

import android.util.Log
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor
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
            "dd/MM/yyyy", "dd-MM-yyyy", "dd MMM yyyy",
            "dd-MMM-yy", "dd/MM/yy", "dd MMM yy", "dd-MMM-yyyy"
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

        // Date-only line detection for multi-line descriptions
        private val DATE_LINE = Regex("""^\d{2}[/\-]\d{2}[/\-]\d{2,4}""")
    }

    suspend fun parsePdf(
        filePath: String,
        fromDate: Long? = null,
        toDate: Long? = null
    ): List<ParsedTransaction> = withContext(Dispatchers.IO) {
        try {
            val rawText = extractText(filePath)
            if (rawText.isBlank()) {
                Log.w(TAG, "No text extracted from $filePath — may be a scanned PDF")
                return@withContext emptyList()
            }
            val transactions = parseTransactions(rawText)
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

    private fun extractText(filePath: String): String {
        val sb = StringBuilder()
        PdfReader(filePath).use { reader ->
            PdfDocument(reader).use { pdf ->
                for (i in 1..pdf.numberOfPages) {
                    val page = pdf.getPage(i)
                    val text = PdfTextExtractor.getTextFromPage(page, SimpleTextExtractionStrategy())
                    sb.append(text).append("\n")
                }
            }
        }
        return sb.toString()
    }

    private fun parseTransactions(rawText: String): List<ParsedTransaction> {
        // Try HDFC pattern first (most specific)
        val hdfcResults = tryPattern(rawText, PATTERN_HDFC, isHdfc = true)
        if (hdfcResults.isNotEmpty()) return hdfcResults

        // Try SBI/Axis pattern
        val sbiResults = tryPattern(rawText, PATTERN_SBI, isHdfc = false)
        if (sbiResults.isNotEmpty()) return sbiResults

        // Generic fallback
        return tryPattern(rawText, PATTERN_GENERIC, isHdfc = false)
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
                    // For generic/SBI: first non-zero is debit, second is credit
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
