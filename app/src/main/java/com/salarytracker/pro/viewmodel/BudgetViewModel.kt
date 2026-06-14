package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.BudgetRepository
import com.salarytracker.pro.data.repository.ExpenseRepository
import com.salarytracker.pro.domain.model.Budget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepo: BudgetRepository,
    private val expenseRepo: ExpenseRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentMonth = calendar.get(Calendar.MONTH) + 1
    private val currentYear = calendar.get(Calendar.YEAR)
    private val monthStr = String.format("%02d", currentMonth)

    val budgets: StateFlow<List<Budget>> = budgetRepo.getBudgetsForMonth(currentMonth, currentYear)
        .combine(expenseRepo.getCategoryTotalsForMonth(monthStr, currentYear.toString())) { budgets, categoryTotals ->
            val spentMap = categoryTotals.associate { it.category to it.total }
            budgets.map { budget -> budget.copy(spentAmount = spentMap[budget.category] ?: 0.0) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addBudget(budget: Budget) {
        viewModelScope.launch { budgetRepo.addBudget(budget) }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch { budgetRepo.deleteBudget(budget) }
    }
}
