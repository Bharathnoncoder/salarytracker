package com.salarytracker.pro.viewmodel

import app.cash.turbine.test
import com.salarytracker.pro.data.repository.BankTransactionRepository
import com.salarytracker.pro.data.repository.SalaryCycleRepository
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.SalaryCycle
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ImportedTransactionsViewModelTest {

    private lateinit var bankTransactionRepo: BankTransactionRepository
    private lateinit var salaryCycleRepo: SalaryCycleRepository
    private lateinit var viewModel: ImportedTransactionsViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    private val testCycle = SalaryCycle(
        id = 1L, cycleStartDate = 1_700_000_000_000L, cycleEndDate = 1_702_678_399_000L,
        salaryAmount = 50_000.0, isManuallyCreated = false, label = "Nov 2023"
    )

    private fun testTx(id: Long, category: String = "FOOD", cycleId: Long? = null) = BankTransaction(
        id = id, transactionDate = 1_700_500_000_000L, description = "Test Tx $id",
        debitAmount = 100.0, creditAmount = 0.0, balance = null,
        category = category, isSalary = false, isManualCategory = false,
        deduplicationHash = "hash$id", sourcePdfName = "test.pdf", salaryCycleId = cycleId
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        bankTransactionRepo = mockk()
        salaryCycleRepo = mockk()

        every { bankTransactionRepo.getAllTransactions() } returns flowOf(emptyList())
        every { bankTransactionRepo.getSalaryTransactions() } returns flowOf(emptyList())
        every { bankTransactionRepo.getByCycleId(any()) } returns flowOf(emptyList())
        every { salaryCycleRepo.getRecentCycles(any()) } returns flowOf(emptyList())

        viewModel = ImportedTransactionsViewModel(bankTransactionRepo, salaryCycleRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has empty transactions and cycles`() = runTest {
        viewModel.transactions.test {
            assertEquals(emptyList<BankTransaction>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setCycleFilter triggers getByCycleId`() = runTest {
        val txs = listOf(testTx(1L, cycleId = 1L), testTx(2L, cycleId = 1L))
        every { bankTransactionRepo.getByCycleId(1L) } returns flowOf(txs)

        viewModel.transactions.test {
            awaitItem() // initial empty
            viewModel.setCycleFilter(1L)
            val result = awaitItem()
            assertEquals(2, result.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setShowSalaryOnly triggers getSalaryTransactions`() = runTest {
        val salaryTx = testTx(1L)
        every { bankTransactionRepo.getSalaryTransactions() } returns flowOf(listOf(salaryTx))

        viewModel.transactions.test {
            awaitItem()
            viewModel.setShowSalaryOnly(true)
            val result = awaitItem()
            assertEquals(1, result.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `searchQuery filters by description`() = runTest {
        val txs = listOf(testTx(1L), testTx(2L))
        every { bankTransactionRepo.getAllTransactions() } returns flowOf(txs)

        viewModel.transactions.test {
            awaitItem() // empty initial (from first setup mock)
            // Re-create viewModel with the right mock
            cancelAndIgnoreRemainingEvents()
        }

        val viewModel2 = ImportedTransactionsViewModel(bankTransactionRepo, salaryCycleRepo)
        viewModel2.transactions.test {
            awaitItem() // 2 txs
            viewModel2.setSearchQuery("Test Tx 1")
            val filtered = awaitItem()
            assertEquals(1, filtered.size)
            assertEquals(1L, filtered[0].id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setCategoryFilter filters by category`() = runTest {
        val txs = listOf(testTx(1L, category = "FOOD"), testTx(2L, category = "TRAVEL"))
        every { bankTransactionRepo.getAllTransactions() } returns flowOf(txs)

        val vm = ImportedTransactionsViewModel(bankTransactionRepo, salaryCycleRepo)
        vm.transactions.test {
            awaitItem() // both
            vm.setCategoryFilter("FOOD")
            val filtered = awaitItem()
            assertEquals(1, filtered.size)
            assertEquals("FOOD", filtered[0].category)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updateCategory calls repository`() = runTest {
        coEvery { bankTransactionRepo.updateCategory(1L, "TRAVEL") } just runs
        viewModel.updateCategory(1L, "TRAVEL")
        coVerify { bankTransactionRepo.updateCategory(1L, "TRAVEL") }
    }

    @Test
    fun `deleteTransaction calls repository`() = runTest {
        val tx = testTx(5L)
        coEvery { bankTransactionRepo.delete(tx) } just runs
        viewModel.deleteTransaction(tx)
        coVerify { bankTransactionRepo.delete(tx) }
    }
}
