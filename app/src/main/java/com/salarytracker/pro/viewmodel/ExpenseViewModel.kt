package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.BankTransactionRepository
import com.salarytracker.pro.data.repository.ExpenseRepository
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val bankTransactionRepo: BankTransactionRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentMonthInt = calendar.get(Calendar.MONTH) + 1
    private val currentYearInt = calendar.get(Calendar.YEAR)

    val importedExpenses: StateFlow<List<BankTransaction>> =
        bankTransactionRepo.getExpensesForMonth(currentMonthInt, currentYearInt)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val expenses: StateFlow<List<Expense>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category -> Pair(query, category) }
        .flatMapLatest { (query, category) ->
            when {
                query.isNotBlank() -> repository.searchExpenses(query)
                category != null -> repository.getExpensesByCategory(category)
                else -> repository.getAllExpenses()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<ExpenseUiState>(ExpenseUiState.Idle)
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSelectedCategory(category: String?) { _selectedCategory.value = category }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            _uiState.value = ExpenseUiState.Loading
            try {
                repository.addExpense(expense)
                _uiState.value = ExpenseUiState.Success("Expense added")
            } catch (e: Exception) {
                _uiState.value = ExpenseUiState.Error(e.message ?: "Failed to add expense")
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            _uiState.value = ExpenseUiState.Loading
            try {
                repository.updateExpense(expense)
                _uiState.value = ExpenseUiState.Success("Expense updated")
            } catch (e: Exception) {
                _uiState.value = ExpenseUiState.Error(e.message ?: "Failed to update expense")
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                repository.deleteExpense(expense)
                _uiState.value = ExpenseUiState.Success("Expense deleted")
            } catch (e: Exception) {
                _uiState.value = ExpenseUiState.Error(e.message ?: "Failed to delete expense")
            }
        }
    }

    fun resetUiState() { _uiState.value = ExpenseUiState.Idle }
}

sealed class ExpenseUiState {
    object Idle : ExpenseUiState()
    object Loading : ExpenseUiState()
    data class Success(val message: String) : ExpenseUiState()
    data class Error(val message: String) : ExpenseUiState()
}
