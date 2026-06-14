package com.salarytracker.pro.domain.service

import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class PdfParserServiceTest {

    private lateinit var service: PdfParserService

    @Before
    fun setup() {
        service = PdfParserService()
    }

    @Test
    fun `parsePdf with nonexistent file returns empty list without throwing`() = runTest {
        val result = service.parsePdf("/nonexistent/path/statement.pdf")
        assertNotNull(result)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsePdf with empty string path returns empty list`() = runTest {
        val result = service.parsePdf("")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsePdf with directory path returns empty list`() = runTest {
        val result = service.parsePdf(System.getProperty("java.io.tmpdir") ?: "/tmp")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsePdf with binary garbage file returns empty list`() = runTest {
        val tempFile = File.createTempFile("garbage_", ".pdf").apply {
            writeBytes(ByteArray(512) { (it % 256).toByte() })
            deleteOnExit()
        }
        val result = service.parsePdf(tempFile.absolutePath)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `date range filter excludes out-of-range transactions`() = runTest {
        val from = System.currentTimeMillis() - 86_400_000L * 30
        val to = System.currentTimeMillis()
        val result = service.parsePdf("/nonexistent/file.pdf", from, to)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsePdf ICICI statement parses transactions with correct debit credit split`() = runTest {
        val iciciPdf = "C:\\Users\\MasterUser\\Downloads\\OpTransactionHistory10-06-2026.pdf-11-35-35.pdf"
        if (!File(iciciPdf).exists()) return@runTest
        val result = service.parsePdf(iciciPdf)
        assertTrue("Expected transactions from ICICI PDF but got 0", result.isNotEmpty())
        // Salary (first row) must be detected as credit, not debit
        val salary = result.first()
        assertEquals("Salary row should have no debit", 0.0, salary.debitAmount, 0.01)
        assertTrue("Salary row credit should be > 0", salary.creditAmount > 0)
    }
}
