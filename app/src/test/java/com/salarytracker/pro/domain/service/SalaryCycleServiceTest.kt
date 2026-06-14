package com.salarytracker.pro.domain.service

import com.salarytracker.pro.domain.model.ParsedTransaction
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.concurrent.TimeUnit

class SalaryCycleServiceTest {

    private lateinit var service: SalaryCycleService

    @Before
    fun setup() {
        service = SalaryCycleService()
    }

    private fun salaryTx(year: Int, month: Int, day: Int, amount: Double = 50_000.0): ParsedTransaction {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ParsedTransaction(cal.timeInMillis, "SALARY CREDIT", 0.0, amount, null)
    }

    @Test
    fun `two salary dates produce one cycle`() {
        val txs = listOf(salaryTx(2025, 4, 1), salaryTx(2025, 5, 1))
        val cycles = service.generateCycles(txs)
        assertEquals(2, cycles.size)
        // First cycle ends the day before second salary
        val cal = Calendar.getInstance().apply { timeInMillis = cycles[0].cycleEndDate }
        assertEquals(30, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.APRIL, cal.get(Calendar.MONTH))
    }

    @Test
    fun `last cycle end is today`() {
        val today = Calendar.getInstance()
        val txs = listOf(salaryTx(2025, 4, 1), salaryTx(2025, 5, 1))
        val cycles = service.generateCycles(txs)
        val lastCycleEndCal = Calendar.getInstance().apply { timeInMillis = cycles.last().cycleEndDate }
        assertEquals(today.get(Calendar.DAY_OF_YEAR), lastCycleEndCal.get(Calendar.DAY_OF_YEAR))
    }

    @Test
    fun `Saturday salary adjusts to Friday`() {
        // Find a Saturday: 2025-04-05 is a Saturday
        val sat = Calendar.getInstance().apply { set(2025, Calendar.APRIL, 5, 0, 0, 0) }
        val adjusted = service.adjustForWeekend(sat.timeInMillis)
        val adjustedCal = Calendar.getInstance().apply { timeInMillis = adjusted }
        assertEquals(Calendar.FRIDAY, adjustedCal.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun `Sunday salary adjusts to previous Friday`() {
        // 2025-04-06 is a Sunday
        val sun = Calendar.getInstance().apply { set(2025, Calendar.APRIL, 6, 0, 0, 0) }
        val adjusted = service.adjustForWeekend(sun.timeInMillis)
        val adjustedCal = Calendar.getInstance().apply { timeInMillis = adjusted }
        assertEquals(Calendar.FRIDAY, adjustedCal.get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun `weekday is not adjusted`() {
        // 2025-04-07 is a Monday
        val mon = Calendar.getInstance().apply { set(2025, Calendar.APRIL, 7, 0, 0, 0) }
        val adjusted = service.adjustForWeekend(mon.timeInMillis)
        assertEquals(mon.timeInMillis, adjusted)
    }

    @Test
    fun `generateLabel produces MMM yyyy format`() {
        val cal = Calendar.getInstance().apply { set(2025, Calendar.JUNE, 1, 0, 0, 0) }
        val label = service.generateLabel(cal.timeInMillis)
        assertTrue(label.contains("2025"))
        assertTrue(label.contains("Jun"))
    }

    @Test
    fun `empty salary list produces empty cycles`() {
        val cycles = service.generateCycles(emptyList())
        assertTrue(cycles.isEmpty())
    }

    @Test
    fun `single salary produces single cycle`() {
        val txs = listOf(salaryTx(2025, 5, 1))
        val cycles = service.generateCycles(txs)
        assertEquals(1, cycles.size)
    }

    @Test
    fun `cycle salary amount matches transaction credit`() {
        val txs = listOf(salaryTx(2025, 4, 1, 75_000.0), salaryTx(2025, 5, 1, 76_000.0))
        val cycles = service.generateCycles(txs)
        assertEquals(75_000.0, cycles[0].salaryAmount, 0.01)
    }
}
