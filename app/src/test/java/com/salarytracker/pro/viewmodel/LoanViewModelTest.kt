package com.salarytracker.pro.viewmodel

import com.salarytracker.pro.data.repository.LoanRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoanViewModelTest {

    private lateinit var repository: LoanRepository
    private lateinit var viewModel: LoanViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        every { repository.getAllLoans() } returns flowOf(emptyList())
        every { repository.getActiveLoans() } returns flowOf(emptyList())
        every { repository.getTotalMonthlyEmi() } returns flowOf(0.0)
        every { repository.getTotalRemainingDebt() } returns flowOf(0.0)
        viewModel = LoanViewModel(repository)
    }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `calculateEmi returns correct value for standard loan`() {
        val principal = 100000.0
        val rate = 12.0
        val tenure = 12
        val emi = viewModel.calculateEmi(principal, rate, tenure)
        assertEquals(8884.88, emi, 1.0)
    }

    @Test
    fun `calculateEmi with zero rate returns simple division`() {
        val emi = viewModel.calculateEmi(120000.0, 0.0, 12)
        assertEquals(10000.0, emi, 0.01)
    }

    @Test
    fun `initial state has zero EMI total`() {
        assertEquals(0.0, viewModel.totalMonthlyEmi.value, 0.01)
    }
}
