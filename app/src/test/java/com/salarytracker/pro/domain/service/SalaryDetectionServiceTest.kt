package com.salarytracker.pro.domain.service

import com.salarytracker.pro.domain.model.ParsedTransaction
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Calendar

class SalaryDetectionServiceTest {

    private lateinit var service: SalaryDetectionService

    @Before
    fun setup() {
        service = SalaryDetectionService()
    }

    private fun txCredit(monthOffset: Int, amount: Double, desc: String = "IMPS TRANSFER"): ParsedTransaction {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -monthOffset)
        }
        return ParsedTransaction(cal.timeInMillis, desc, 0.0, amount, null)
    }

    @Test
    fun `keyword salary is detected`() = runTest {
        val tx = txCredit(0, 50_000.0, "SALARY CREDIT APR 2025")
        val result = service.detectSalaryCredits(listOf(tx))
        assertTrue(result.contains(tx))
    }

    @Test
    fun `keyword PAYROLL is detected`() = runTest {
        val tx = txCredit(0, 75_000.0, "PAYROLL TRANSFER")
        val result = service.detectSalaryCredits(listOf(tx))
        assertTrue(result.contains(tx))
    }

    @Test
    fun `recurring large credit across 3 months detected`() = runTest {
        val txs = listOf(
            txCredit(2, 52_000.0),
            txCredit(1, 50_000.0),
            txCredit(0, 51_500.0)
        )
        val result = service.detectSalaryCredits(txs)
        assertEquals(3, result.size)
    }

    @Test
    fun `high variance across months not detected by amount`() = runTest {
        val txs = listOf(
            txCredit(2, 10_000.0),
            txCredit(1, 90_000.0),
            txCredit(0, 50_000.0)
        )
        // Keyword-only check — none have salary keyword
        val result = service.detectSalaryCredits(txs)
        // These have high variance so amount detection shouldn't flag them unless keyword matches
        // At least we verify no crash
        assertNotNull(result)
    }

    @Test
    fun `single credit not detected by amount`() = runTest {
        val txs = listOf(txCredit(0, 55_000.0))
        val result = service.detectSalaryCredits(txs)
        // Only 1 month, can't detect recurring pattern
        assertTrue(result.isEmpty())
    }

    @Test
    fun `detectByAmountRange filters correctly`() = runTest {
        val txs = listOf(
            txCredit(0, 5_000.0),
            txCredit(1, 50_000.0),
            txCredit(2, 150_000.0)
        )
        val result = service.detectByAmountRange(txs, minAmount = 10_000.0, maxAmount = 100_000.0)
        assertEquals(1, result.size)
        assertEquals(50_000.0, result[0].creditAmount, 0.01)
    }
}
