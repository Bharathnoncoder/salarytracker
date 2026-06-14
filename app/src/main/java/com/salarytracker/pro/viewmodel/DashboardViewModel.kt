package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.preferences.AppPreferences
import com.salarytracker.pro.data.repository.*
import com.salarytracker.pro.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import android.util.Log
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val salaryRepo: SalaryRepository,
    private val expenseRepo: ExpenseRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository,
    private val investmentRepo: InvestmentRepository,
    private val salaryCycleRepo: SalaryCycleRepository,
    private val bankTransactionRepo: BankTransactionRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentMonth = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
    private val currentYear = calendar.get(Calendar.YEAR).toString()
    private val currentMonthInt = calendar.get(Calendar.MONTH) + 1
    private val currentYearInt = calendar.get(Calendar.YEAR)

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        combine(
            salaryRepo.getTotalIncomeForMonth(currentMonth, currentYear),
            expenseRepo.getTotalExpensesForMonth(currentMonth, currentYear),
            savingsRepo.getTotalSavings()
        ) { income, expenses, savings -> Triple(income, expenses, savings) },
        combine(
            loanRepo.getTotalMonthlyEmi(),
            investmentRepo.getTotalCurrentValue(),
            expenseRepo.getCategoryTotalsForMonth(currentMonth, currentYear)
        ) { emi, investments, categories -> Triple(emi, investments, categories) },
        combine(
            bankTransactionRepo.getTotalExpensesForMonth(currentMonthInt, currentYearInt),
            bankTransactionRepo.getCategoryTotalsForMonth(currentMonthInt, currentYearInt)
        ) { importedTotal, importedCategories -> importedTotal to importedCategories }
    ) { (income, manualExpenses, savings), (emi, investments, manualCategories), (importedTotal, importedCategories) ->
        val totalExpenses = manualExpenses + importedTotal
        val remaining = income - totalExpenses - emi
        val netWorth = savings + investments
        val mergedCategories = (manualCategories.map { it.category to it.total } +
            importedCategories.map { it.category to it.total })
            .groupBy({ it.first }, { it.second })
            .map { (cat, amounts) -> cat to amounts.sum() }
        DashboardSummary(
            currentMonthIncome = income,
            currentMonthExpenses = totalExpenses,
            totalSavings = savings,
            remainingBalance = remaining,
            totalInvestments = investments,
            totalEmi = emi,
            netWorth = netWorth,
            categoryExpenses = mergedCategories
        )
    }.catch { e ->
        Log.e("DashboardViewModel", "Error loading dashboard data", e)
        emit(DashboardSummary())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    val monthlyIncomeData: StateFlow<List<Pair<String, Double>>> = flow {
        val data = mutableListOf<Pair<String, Double>>()
        val cal = Calendar.getInstance()
        repeat(6) {
            val month = String.format("%02d", cal.get(Calendar.MONTH) + 1)
            val year = cal.get(Calendar.YEAR).toString()
            val income = salaryRepo.getTotalIncomeForMonth(month, year).first()
            val label = "${cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, java.util.Locale.getDefault())} $year"
            data.add(0, label to income)
            cal.add(Calendar.MONTH, -1)
        }
        emit(data)
    }.catch { e ->
        Log.e("DashboardViewModel", "Error loading monthly data", e)
        emit(mutableListOf<Pair<String, Double>>())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialInsights: StateFlow<List<FinancialInsight>> = dashboardSummary.map { summary ->
        buildInsights(summary)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Salary Cycle support ──────────────────────────────────────────────────

    val isCycleModeEnabled: StateFlow<Boolean> = appPreferences.isCycleModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val allCycles: StateFlow<List<SalaryCycle>> = salaryCycleRepo.getAllCycles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentCycleOffset = MutableStateFlow(0)

    val currentCycle: StateFlow<SalaryCycle?> = combine(allCycles, _currentCycleOffset) { cycles, offset ->
        cycles.getOrNull(offset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val hasPreviousCycle: StateFlow<Boolean> = combine(allCycles, _currentCycleOffset) { cycles, offset ->
        offset < cycles.size - 1
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val hasNextCycle: StateFlow<Boolean> = _currentCycleOffset
        .map { it > 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val cycleSummary: StateFlow<CycleDashboardSummary> = currentCycle.flatMapLatest { cycle ->
        if (cycle == null) {
            flowOf(CycleDashboardSummary())
        } else {
            combine(
                bankTransactionRepo.getTotalExpensesForCycle(cycle.id),
                bankTransactionRepo.getCategoryTotalsForCycle(cycle.id)
            ) { totalExpenses, categories ->
                CycleDashboardSummary(
                    cycle = cycle,
                    salaryReceived = cycle.salaryAmount,
                    totalExpenses = totalExpenses,
                    remainingBalance = cycle.salaryAmount - totalExpenses,
                    categoryBreakdown = categories.map { it.category to it.total }
                )
            }
        }
    }.catch { e ->
        Log.e("DashboardViewModel", "Error loading cycle summary", e)
        emit(CycleDashboardSummary())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleDashboardSummary())

    fun navigateToPreviousCycle() {
        val max = allCycles.value.size - 1
        if (_currentCycleOffset.value < max) _currentCycleOffset.value++
    }

    fun navigateToNextCycle() {
        if (_currentCycleOffset.value > 0) _currentCycleOffset.value--
    }

    fun setCycleModeEnabled(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setCycleModeEnabled(enabled) }
    }

    private fun buildInsights(summary: DashboardSummary): List<FinancialInsight> {
        val insights = mutableListOf<FinancialInsight>()
        val income = summary.currentMonthIncome
        if (income > 0) {
            val savingsRate = (summary.totalSavings / income * 100).toInt()
            if (savingsRate < 20) {
                insights.add(FinancialInsight(
                    "Low Savings Rate",
                    "Your savings rate is $savingsRate%. Financial experts recommend saving at least 20% of income.",
                    InsightType.WARNING
                ))
            } else {
                insights.add(FinancialInsight(
                    "Good Savings Rate",
                    "You're saving $savingsRate% of your income this month. Keep it up!",
                    InsightType.SUCCESS
                ))
            }
            val expenseRatio = (summary.currentMonthExpenses / income * 100).toInt()
            if (expenseRatio > 80) {
                insights.add(FinancialInsight(
                    "High Expense Ratio",
                    "You've spent $expenseRatio% of your income on expenses this month.",
                    InsightType.ALERT
                ))
            }
            if (summary.totalEmi > income * 0.4) {
                insights.add(FinancialInsight(
                    "High EMI Burden",
                    "Your total EMIs exceed 40% of income. Consider debt reduction.",
                    InsightType.WARNING
                ))
            }
        }
        return insights
    }
}
