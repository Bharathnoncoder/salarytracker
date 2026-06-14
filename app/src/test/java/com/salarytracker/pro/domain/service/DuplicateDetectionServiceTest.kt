package com.salarytracker.pro.domain.service

import com.salarytracker.pro.data.db.dao.BankTransactionDao
import com.salarytracker.pro.domain.model.ParsedTransaction
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class DuplicateDetectionServiceTest {

    private lateinit var dao: BankTransactionDao
    private lateinit var service: DuplicateDetectionService

    @Before
    fun setup() {
        dao = mockk()
        service = DuplicateDetectionService(dao)
    }

    @Test
    fun `same inputs produce same hash`() {
        val date = 1_700_000_000_000L
        val h1 = service.computeHash(date, "SWIGGY ORDER", 250.0, 0.0)
        val h2 = service.computeHash(date, "SWIGGY ORDER", 250.0, 0.0)
        assertEquals(h1, h2)
    }

    @Test
    fun `different description produces different hash`() {
        val date = 1_700_000_000_000L
        val h1 = service.computeHash(date, "SWIGGY ORDER", 250.0, 0.0)
        val h2 = service.computeHash(date, "ZOMATO ORDER", 250.0, 0.0)
        assertNotEquals(h1, h2)
    }

    @Test
    fun `different amount produces different hash`() {
        val date = 1_700_000_000_000L
        val h1 = service.computeHash(date, "PAYMENT", 100.0, 0.0)
        val h2 = service.computeHash(date, "PAYMENT", 200.0, 0.0)
        assertNotEquals(h1, h2)
    }

    @Test
    fun `date normalised to start of day — timestamps within same day match`() {
        val base = 1_700_000_000_000L
        val dayMs = 86_400_000L
        val dayStart = (base / dayMs) * dayMs
        val dayMid = dayStart + 43_200_000L  // noon
        val h1 = service.computeHash(dayStart, "PAYMENT", 100.0, 0.0)
        val h2 = service.computeHash(dayMid, "PAYMENT", 100.0, 0.0)
        assertEquals(h1, h2)
    }

    @Test
    fun `deduplicateAndAnnotate filters known hashes`() = runTest {
        val existingDate = 1_700_000_000_000L
        val tx1 = ParsedTransaction(existingDate, "OLD TX", 500.0, 0.0, null)
        val tx2 = ParsedTransaction(existingDate + 86_400_000L, "NEW TX", 300.0, 0.0, null)

        val existingHash = service.computeHash(tx1.transactionDate, tx1.description, tx1.debitAmount, tx1.creditAmount)
        coEvery { dao.getExistingHashes(any()) } returns listOf(existingHash)

        val result = service.deduplicateAndAnnotate(listOf(tx1, tx2), "test.pdf")
        assertEquals(1, result.size)
        assertEquals("NEW TX", result[0].first.description)
    }

    @Test
    fun `deduplicateAndAnnotate returns all when no duplicates`() = runTest {
        val tx1 = ParsedTransaction(1_700_000_000_000L, "TX A", 100.0, 0.0, null)
        val tx2 = ParsedTransaction(1_700_100_000_000L, "TX B", 200.0, 0.0, null)
        coEvery { dao.getExistingHashes(any()) } returns emptyList()

        val result = service.deduplicateAndAnnotate(listOf(tx1, tx2), "test.pdf")
        assertEquals(2, result.size)
    }

    @Test
    fun `hash is 64 hex chars (SHA-256)`() {
        val h = service.computeHash(1_700_000_000_000L, "TEST", 0.0, 100.0)
        assertEquals(64, h.length)
        assertTrue(h.all { it in "0123456789abcdef" })
    }
}
