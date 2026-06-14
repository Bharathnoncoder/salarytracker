package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.BankTransactionRepository
import com.salarytracker.pro.data.repository.SalaryCycleRepository
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.SalaryCycle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImportedTransactionsViewModel @Inject constructor(
    private val bankTransactionRepo: BankTransactionRepository,
    private val salaryCycleRepo: SalaryCycleRepository
) : ViewModel() {

    private val _selectedCycleId = MutableStateFlow<Long?>(null)
    private val _categoryFilter = MutableStateFlow<String?>(null)
    private val _showSalaryOnly = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    val selectedCycleId: StateFlow<Long?> = _selectedCycleId.asStateFlow()
    val categoryFilter: StateFlow<String?> = _categoryFilter.asStateFlow()
    val showSalaryOnly: StateFlow<Boolean> = _showSalaryOnly.asStateFlow()
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val cycles: StateFlow<List<SalaryCycle>> = salaryCycleRepo.getRecentCycles(24)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<BankTransaction>> = combine(
        _selectedCycleId,
        _categoryFilter,
        _showSalaryOnly,
        _searchQuery
    ) { cycleId, category, salaryOnly, query ->
        FilterState(cycleId, category, salaryOnly, query)
    }.flatMapLatest { filter ->
        val base = when {
            filter.cycleId != null -> bankTransactionRepo.getByCycleId(filter.cycleId)
            filter.salaryOnly -> bankTransactionRepo.getSalaryTransactions()
            else -> bankTransactionRepo.getAllTransactions()
        }
        base.map { list ->
            list.filter { tx ->
                (filter.category == null || tx.category == filter.category) &&
                (filter.query.isBlank() || tx.description.contains(filter.query, ignoreCase = true))
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCycleFilter(cycleId: Long?) { _selectedCycleId.value = cycleId }
    fun setCategoryFilter(category: String?) { _categoryFilter.value = category }
    fun setShowSalaryOnly(salaryOnly: Boolean) { _showSalaryOnly.value = salaryOnly }
    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun updateCategory(transactionId: Long, category: String) {
        viewModelScope.launch {
            bankTransactionRepo.updateCategory(transactionId, category)
        }
    }

    fun deleteTransaction(tx: BankTransaction) {
        viewModelScope.launch {
            bankTransactionRepo.delete(tx)
        }
    }

    private data class FilterState(
        val cycleId: Long?,
        val category: String?,
        val salaryOnly: Boolean,
        val query: String
    )
}
