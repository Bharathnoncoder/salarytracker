package com.salarytracker.pro.domain.service

import com.salarytracker.pro.domain.model.ParsedTransaction
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class SalaryDetectionService @Inject constructor() {

    companion object {
        private const val SALARY_AMOUNT_VARIANCE = 0.20   // 20% tolerance
        private const val MIN_RECURRENCE_MONTHS = 2

        private val SALARY_KEYWORDS = listOf(
            "salary", "sal cr", "sal/", "pay cr", "neft cr",
            "employer", "payroll", "wages", "basic pay", "ctc",
            "monthly pay", "staff salary", "employee salary"
        )
    }

    /**
     * Auto-detects salary credits using a two-pass approach:
     * 1. Keyword match on description
     * 2. Recurring-largest-credit pattern across months
     */
    fun detectSalaryCredits(credits: List<ParsedTransaction>): List<ParsedTransaction> {
        if (credits.isEmpty()) return emptyList()

        // Pass 1: keyword-based detection
        val keywordMatched = credits.filter { isSalaryDescription(it.description) }.toMutableSet()

        // Pass 2: recurring monthly largest credit pattern
        val byMonth = credits.groupBy { monthKey(it.transactionDate) }
        if (byMonth.size >= MIN_RECURRENCE_MONTHS) {
            val largestPerMonth = byMonth.values.map { monthTxs ->
                monthTxs.maxByOrNull { it.creditAmount }!!
            }
            val amounts = largestPerMonth.map { it.creditAmount }
            val median = amounts.sorted()[amounts.size / 2]
            val isRecurring = amounts.all { amount ->
                abs(amount - median) / median.coerceAtLeast(1.0) <= SALARY_AMOUNT_VARIANCE
            }
            if (isRecurring) {
                keywordMatched.addAll(largestPerMonth)
            }
        }

        return keywordMatched.toList()
    }

    /**
     * Manual config: marks any credit within the given amount range as salary.
     */
    fun detectByAmountRange(
        credits: List<ParsedTransaction>,
        minAmount: Double,
        maxAmount: Double
    ): List<ParsedTransaction> =
        credits.filter { it.creditAmount in minAmount..maxAmount }

    private fun isSalaryDescription(description: String): Boolean {
        val lower = description.lowercase()
        return SALARY_KEYWORDS.any { lower.contains(it) }
    }

    private fun monthKey(epochMs: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
    }
}
