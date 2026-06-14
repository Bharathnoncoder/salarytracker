package com.salarytracker.pro.domain.service

import com.salarytracker.pro.domain.model.ParsedTransaction
import com.salarytracker.pro.domain.model.SalaryCycle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalaryCycleService @Inject constructor() {

    /**
     * Builds SalaryCycle objects from salary transactions (sorted ascending).
     * Cycle[n].start = salary date of tx[n]
     * Cycle[n].end   = salary date of tx[n+1] - 1 day  (or today for last cycle)
     */
    fun generateCycles(salaryTransactions: List<ParsedTransaction>): List<SalaryCycle> {
        if (salaryTransactions.isEmpty()) return emptyList()

        val sorted = salaryTransactions.sortedBy { it.transactionDate }
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        return sorted.mapIndexed { index, tx ->
            val start = tx.transactionDate
            val end = if (index < sorted.size - 1) {
                dayBefore(sorted[index + 1].transactionDate)
            } else {
                today
            }
            SalaryCycle(
                cycleStartDate = start,
                cycleEndDate = end,
                salaryAmount = tx.creditAmount,
                label = generateLabel(start)
            )
        }
    }

    /** If the given date falls on a weekend, adjust to the previous Friday. */
    fun adjustForWeekend(date: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = date }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> {
                cal.add(Calendar.DAY_OF_MONTH, -1)
                cal.timeInMillis
            }
            Calendar.SUNDAY -> {
                cal.add(Calendar.DAY_OF_MONTH, -2)
                cal.timeInMillis
            }
            else -> date
        }
    }

    private fun dayBefore(epochMs: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMs
            add(Calendar.DAY_OF_MONTH, -1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    internal fun generateLabel(startDate: Long): String {
        val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        return sdf.format(startDate)
    }
}
