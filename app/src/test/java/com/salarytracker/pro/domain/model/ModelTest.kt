package com.salarytracker.pro.domain.model

import org.junit.Assert.*
import org.junit.Test

class SalaryModelTest {

    @Test
    fun `netAmount calculates correctly`() {
        val salary = Salary(
            companyName = "Test", amount = 50000.0, salaryDate = 0,
            bonus = 5000.0, incentives = 2000.0, deductions = 3000.0
        )
        assertEquals(54000.0, salary.netAmount, 0.01)
    }
}

class SavingsGoalModelTest {

    @Test
    fun `progressPercent is correct`() {
        val goal = SavingsGoal(name = "Bike", goalAmount = 100000.0, currentAmount = 25000.0)
        assertEquals(25.0f, goal.progressPercent, 0.1f)
    }

    @Test
    fun `progressPercent caps at 100`() {
        val goal = SavingsGoal(name = "Bike", goalAmount = 1000.0, currentAmount = 2000.0)
        assertEquals(100.0f, goal.progressPercent, 0.1f)
    }

    @Test
    fun `remainingAmount is correct`() {
        val goal = SavingsGoal(name = "Bike", goalAmount = 100000.0, currentAmount = 30000.0)
        assertEquals(70000.0, goal.remainingAmount, 0.01)
    }

    @Test
    fun `remainingAmount cannot be negative`() {
        val goal = SavingsGoal(name = "Bike", goalAmount = 1000.0, currentAmount = 2000.0)
        assertEquals(0.0, goal.remainingAmount, 0.01)
    }
}

class InvestmentModelTest {

    @Test
    fun `profitLoss is positive when value exceeds cost`() {
        val inv = Investment(
            name = "NIFTY50", investmentType = "MUTUAL_FUNDS",
            amountInvested = 10000.0, currentValue = 12000.0, purchaseDate = 0
        )
        assertEquals(2000.0, inv.profitLoss, 0.01)
        assertEquals(20.0, inv.profitLossPercent, 0.01)
    }

    @Test
    fun `profitLoss is negative when value is less than cost`() {
        val inv = Investment(
            name = "Crypto", investmentType = "CRYPTO",
            amountInvested = 5000.0, currentValue = 3000.0, purchaseDate = 0
        )
        assertEquals(-2000.0, inv.profitLoss, 0.01)
        assertEquals(-40.0, inv.profitLossPercent, 0.01)
    }
}
