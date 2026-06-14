package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.*
import com.salarytracker.pro.domain.model.CycleDashboardSummary
import com.salarytracker.pro.domain.model.SalaryCycle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class ReportSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val savings: Double = 0.0,
    val investments: Double = 0.0
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val salaryRepo: SalaryRepository,
    private val expenseRepo: ExpenseRepository,
    private val savingsRepo: SavingsRepository,
    private val investmentRepo: InvestmentRepository,
    private val salaryCycleRepo: SalaryCycleRepository,
    private val bankTransactionRepo: BankTransactionRepository
) : ViewModel() {

    private val _periodIndex = MutableStateFlow(0)
    val periodIndex: StateFlow<Int> = _periodIndex.asStateFlow()

    val monthlySummary: StateFlow<ReportSummary> = _periodIndex.flatMapLatest { period ->
        if (period == 4) return@flatMapLatest flowOf(ReportSummary()) // cycle mode — no monthly summary
        val (month, year) = getPeriodMonthYear(period)
        val (monthInt, yearInt) = getPeriodMonthYearInt(period)
        combine(
            salaryRepo.getTotalIncomeForMonth(month, year),
            expenseRepo.getTotalExpensesForMonth(month, year),
            savingsRepo.getTotalSavings(),
            investmentRepo.getTotalCurrentValue(),
            bankTransactionRepo.getTotalExpensesForMonth(monthInt, yearInt)
        ) { income, manualExpenses, savings, investments, importedExpenses ->
            ReportSummary(income, manualExpenses + importedExpenses, savings, investments)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportSummary())

    val yearlyData: StateFlow<List<Pair<String, Double>>> = flow {
        val data = mutableListOf<Pair<String, Double>>()
        val cal = Calendar.getInstance()
        repeat(12) {
            val month = String.format("%02d", cal.get(Calendar.MONTH) + 1)
            val year = cal.get(Calendar.YEAR).toString()
            val income = salaryRepo.getTotalIncomeForMonth(month, year).first()
            val label = "${cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, java.util.Locale.getDefault())} '${year.takeLast(2)}"
            data.add(0, label to income)
            cal.add(Calendar.MONTH, -1)
        }
        emit(data)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Salary Cycle Report ──────────────────────────────────────────────────

    val cycleReportData: StateFlow<List<Pair<SalaryCycle, CycleDashboardSummary>>> =
        salaryCycleRepo.getRecentCycles(12).flatMapLatest { cycles ->
            if (cycles.isEmpty()) return@flatMapLatest flowOf(emptyList())
            combine(cycles.map { cycle ->
                combine(
                    bankTransactionRepo.getTotalExpensesForCycle(cycle.id),
                    bankTransactionRepo.getCategoryTotalsForCycle(cycle.id)
                ) { expenses, categories ->
                    cycle to CycleDashboardSummary(
                        cycle = cycle,
                        salaryReceived = cycle.salaryAmount,
                        totalExpenses = expenses,
                        remainingBalance = cycle.salaryAmount - expenses,
                        categoryBreakdown = categories.map { it.category to it.total }
                    )
                }
            }) { it.toList() }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setPeriod(index: Int) { _periodIndex.value = index }

    fun exportPdf() {
        viewModelScope.launch {
            // PDF export implementation - triggers WorkManager task
        }
    }

    private fun getPeriodMonthYear(period: Int): Pair<String, String> {
        val cal = Calendar.getInstance()
        when (period) {
            1 -> cal.add(Calendar.MONTH, -1)
            2 -> {}
            3 -> cal.add(Calendar.YEAR, -1)
        }
        return String.format("%02d", cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR).toString()
    }

    private fun getPeriodMonthYearInt(period: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        when (period) {
            1 -> cal.add(Calendar.MONTH, -1)
            3 -> cal.add(Calendar.YEAR, -1)
        }
        return (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR)
    }
}
