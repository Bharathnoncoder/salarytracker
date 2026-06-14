package com.salarytracker.pro.domain.model

import kotlinx.serialization.Serializable

enum class IncomeType { MONTHLY, WEEKLY, FREELANCE, OTHER }

enum class ExpenseCategory {
    FOOD, TRAVEL, RENT, SHOPPING, ENTERTAINMENT, HEALTH,
    INSURANCE, EDUCATION, UTILITIES, INVESTMENTS, CUSTOM;

    companion object {
        val defaultCategories = values().filter { it != CUSTOM }.map { it.name }
    }
}

enum class LoanType { PERSONAL, HOME, BIKE, CREDIT_CARD, OTHER }

enum class InvestmentType { STOCKS, MUTUAL_FUNDS, FIXED_DEPOSITS, GOLD, CRYPTO, SIP, OTHER }

@Serializable
data class Salary(
    val id: Long = 0,
    val companyName: String,
    val amount: Double,
    val salaryDate: Long,
    val bonus: Double = 0.0,
    val incentives: Double = 0.0,
    val deductions: Double = 0.0,
    val notes: String = "",
    val incomeType: String = IncomeType.MONTHLY.name,
    val createdAt: Long = System.currentTimeMillis()
) {
    val netAmount: Double get() = amount + bonus + incentives - deductions
}

@Serializable
data class Expense(
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val notes: String = "",
    val isRecurring: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class SavingsGoal(
    val id: Long = 0,
    val name: String,
    val goalAmount: Double,
    val currentAmount: Double = 0.0,
    val deadline: Long? = null,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercent: Float
        get() = if (goalAmount > 0) (currentAmount / goalAmount * 100).toFloat().coerceIn(0f, 100f) else 0f

    val remainingAmount: Double get() = (goalAmount - currentAmount).coerceAtLeast(0.0)
}

@Serializable
data class Loan(
    val id: Long = 0,
    val name: String,
    val loanType: String,
    val principalAmount: Double,
    val interestRate: Double,
    val emiAmount: Double,
    val dueDate: Int,
    val startDate: Long,
    val endDate: Long? = null,
    val remainingBalance: Double,
    val lenderName: String = "",
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class Investment(
    val id: Long = 0,
    val name: String,
    val investmentType: String,
    val amountInvested: Double,
    val currentValue: Double,
    val purchaseDate: Long,
    val notes: String = "",
    val isSIP: Boolean = false,
    val sipAmount: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val profitLoss: Double get() = currentValue - amountInvested
    val profitLossPercent: Double
        get() = if (amountInvested > 0) (profitLoss / amountInvested * 100) else 0.0
}

@Serializable
data class Budget(
    val id: Long = 0,
    val category: String,
    val budgetAmount: Double,
    val month: Int,
    val year: Int,
    val spentAmount: Double = 0.0
) {
    val remainingAmount: Double get() = budgetAmount - spentAmount
    val usagePercent: Float
        get() = if (budgetAmount > 0) (spentAmount / budgetAmount * 100).toFloat().coerceIn(0f, 100f) else 0f
    val isOverBudget: Boolean get() = spentAmount > budgetAmount
}

data class DashboardSummary(
    val currentMonthIncome: Double = 0.0,
    val currentMonthExpenses: Double = 0.0,
    val totalSavings: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val totalInvestments: Double = 0.0,
    val totalEmi: Double = 0.0,
    val netWorth: Double = 0.0,
    val categoryExpenses: List<Pair<String, Double>> = emptyList()
)

data class FinancialInsight(
    val title: String,
    val description: String,
    val type: InsightType
)

enum class InsightType { INFO, WARNING, SUCCESS, ALERT }

// ─── Bank Import & Salary Cycle models ────────────────────────────────────────

data class ParsedTransaction(
    val transactionDate: Long,
    val description: String,
    val debitAmount: Double,
    val creditAmount: Double,
    val balance: Double?
)

data class BankTransaction(
    val id: Long = 0,
    val transactionDate: Long,
    val description: String,
    val debitAmount: Double = 0.0,
    val creditAmount: Double = 0.0,
    val balance: Double? = null,
    val category: String = ExpenseCategory.CUSTOM.name,
    val isSalary: Boolean = false,
    val isManualCategory: Boolean = false,
    val deduplicationHash: String,
    val sourcePdfName: String = "",
    val salaryCycleId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isDebit: Boolean get() = debitAmount > 0.0
    val isCredit: Boolean get() = creditAmount > 0.0
    val netAmount: Double get() = creditAmount - debitAmount
}

data class SalaryCycle(
    val id: Long = 0,
    val cycleStartDate: Long,
    val cycleEndDate: Long,
    val salaryAmount: Double,
    val sourceBankTransactionId: Long? = null,
    val isManuallyCreated: Boolean = false,
    val label: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val durationDays: Int
        get() = ((cycleEndDate - cycleStartDate) / 86_400_000L).toInt() + 1
}

data class CycleDashboardSummary(
    val cycle: SalaryCycle? = null,
    val salaryReceived: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val categoryBreakdown: List<Pair<String, Double>> = emptyList(),
    val transactionCount: Int = 0
) {
    val savingsAmount: Double get() = salaryReceived - totalExpenses
}

data class ImportResult(
    val totalParsed: Int = 0,
    val inserted: Int = 0,
    val duplicatesSkipped: Int = 0,
    val filteredOut: Int = 0,
    val parseErrors: Int = 0,
    val cyclesGenerated: Int = 0
)
