package com.salarytracker.pro.viewmodel

import app.cash.turbine.test
import com.salarytracker.pro.data.repository.SalaryRepository
import com.salarytracker.pro.domain.model.Salary
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SalaryViewModelTest {

    private lateinit var repository: SalaryRepository
    private lateinit var viewModel: SalaryViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        every { repository.getAllSalaries() } returns flowOf(emptyList())
        viewModel = SalaryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addSalary emits Success state`() = runTest {
        val salary = testSalary()
        coEvery { repository.addSalary(salary) } returns 1L

        viewModel.uiState.test {
            awaitItem() // initial Idle
            viewModel.addSalary(salary)
            val loading = awaitItem()
            assert(loading is SalaryUiState.Loading)
            val success = awaitItem()
            assert(success is SalaryUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addSalary emits Error when repository throws`() = runTest {
        val salary = testSalary()
        coEvery { repository.addSalary(salary) } throws Exception("DB error")

        viewModel.uiState.test {
            awaitItem()
            viewModel.addSalary(salary)
            awaitItem() // Loading
            val error = awaitItem()
            assert(error is SalaryUiState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteSalary calls repository`() = runTest {
        val salary = testSalary()
        coEvery { repository.deleteSalary(salary) } just runs

        viewModel.deleteSalary(salary)

        coVerify { repository.deleteSalary(salary) }
    }

    @Test
    fun `resetUiState sets Idle state`() = runTest {
        viewModel.uiState.test {
            awaitItem() // Idle
            viewModel.resetUiState()
            assert(awaitItem() is SalaryUiState.Idle)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun testSalary() = Salary(
        id = 1L,
        companyName = "Test Corp",
        amount = 50000.0,
        salaryDate = System.currentTimeMillis(),
        bonus = 5000.0,
        deductions = 2000.0
    )
}
