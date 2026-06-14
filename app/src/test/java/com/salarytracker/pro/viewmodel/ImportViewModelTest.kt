package com.salarytracker.pro.viewmodel

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.work.WorkManager
import app.cash.turbine.test
import com.salarytracker.pro.domain.model.ImportResult
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ImportViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─── ImportUiState sealed class tests ────────────────────────────────────

    @Test
    fun `ImportUiState Idle is singleton object`() {
        val s1 = ImportUiState.Idle
        val s2 = ImportUiState.Idle
        assertEquals(s1, s2)
    }

    @Test
    fun `ImportUiState FilesSelected holds uris and names`() {
        val uri = mockk<Uri>()
        val state = ImportUiState.FilesSelected(listOf(uri), listOf("statement.pdf"))
        assertEquals(1, state.uris.size)
        assertEquals("statement.pdf", state.fileNames[0])
    }

    @Test
    fun `ImportUiState Success holds ImportResult`() {
        val result = ImportResult(totalParsed = 42, inserted = 40, duplicatesSkipped = 2)
        val state = ImportUiState.Success(result)
        assertEquals(42, state.result.totalParsed)
        assertEquals(40, state.result.inserted)
        assertEquals(2, state.result.duplicatesSkipped)
    }

    @Test
    fun `ImportUiState Error holds message string`() {
        val state = ImportUiState.Error("PDF parse failed")
        assertEquals("PDF parse failed", state.message)
    }

    @Test
    fun `ImportResult default values are zero`() {
        val result = ImportResult()
        assertEquals(0, result.totalParsed)
        assertEquals(0, result.inserted)
        assertEquals(0, result.duplicatesSkipped)
        assertEquals(0, result.filteredOut)
        assertEquals(0, result.parseErrors)
        assertEquals(0, result.cyclesGenerated)
    }

    @Test
    fun `ImportResult copy accumulates correctly`() {
        val r1 = ImportResult(totalParsed = 10, inserted = 8)
        val r2 = ImportResult(totalParsed = 15, inserted = 14, duplicatesSkipped = 1)
        val combined = r1.copy(
            totalParsed = r1.totalParsed + r2.totalParsed,
            inserted = r1.inserted + r2.inserted,
            duplicatesSkipped = r1.duplicatesSkipped + r2.duplicatesSkipped
        )
        assertEquals(25, combined.totalParsed)
        assertEquals(22, combined.inserted)
        assertEquals(1, combined.duplicatesSkipped)
    }

    // ─── MutableStateFlow state machine simulation ────────────────────────────

    @Test
    fun `state transitions Idle → FilesSelected → Copying → Queued`() = runTest {
        val _state = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
        val uri = mockk<Uri>()

        _state.test {
            assertEquals(ImportUiState.Idle, awaitItem())

            _state.value = ImportUiState.FilesSelected(listOf(uri), listOf("bank.pdf"))
            val selected = awaitItem()
            assertTrue(selected is ImportUiState.FilesSelected)

            _state.value = ImportUiState.Copying
            assertEquals(ImportUiState.Copying, awaitItem())

            _state.value = ImportUiState.Queued
            assertEquals(ImportUiState.Queued, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `state transitions to Success carries result`() = runTest {
        val _state = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
        val result = ImportResult(totalParsed = 50, inserted = 48, cyclesGenerated = 2)

        _state.test {
            awaitItem()
            _state.value = ImportUiState.Success(result)
            val success = awaitItem()
            assertTrue(success is ImportUiState.Success)
            assertEquals(50, (success as ImportUiState.Success).result.totalParsed)
            assertEquals(2, success.result.cyclesGenerated)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `state reset returns to Idle`() = runTest {
        val _state = MutableStateFlow<ImportUiState>(ImportUiState.Error("failed"))

        _state.test {
            awaitItem()
            _state.value = ImportUiState.Idle
            assertEquals(ImportUiState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
