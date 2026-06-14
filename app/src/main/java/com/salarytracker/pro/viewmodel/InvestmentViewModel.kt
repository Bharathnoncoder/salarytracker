package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.InvestmentRepository
import com.salarytracker.pro.domain.model.Investment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InvestmentViewModel @Inject constructor(
    private val repository: InvestmentRepository
) : ViewModel() {

    val investments: StateFlow<List<Investment>> = repository.getAllInvestments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalInvested: StateFlow<Double> = repository.getTotalAmountInvested()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCurrentValue: StateFlow<Double> = repository.getTotalCurrentValue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalProfitLoss: StateFlow<Double> = combine(totalCurrentValue, totalInvested) { current, invested ->
        current - invested
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _uiState = MutableStateFlow<InvestmentUiState>(InvestmentUiState.Idle)
    val uiState: StateFlow<InvestmentUiState> = _uiState.asStateFlow()

    fun addInvestment(investment: Investment) {
        viewModelScope.launch {
            _uiState.value = InvestmentUiState.Loading
            try {
                repository.addInvestment(investment)
                _uiState.value = InvestmentUiState.Success("Investment added")
            } catch (e: Exception) {
                _uiState.value = InvestmentUiState.Error(e.message ?: "Failed to add investment")
            }
        }
    }

    fun updateInvestment(investment: Investment) {
        viewModelScope.launch {
            _uiState.value = InvestmentUiState.Loading
            try {
                repository.updateInvestment(investment)
                _uiState.value = InvestmentUiState.Success("Investment updated")
            } catch (e: Exception) {
                _uiState.value = InvestmentUiState.Error(e.message ?: "Failed to update investment")
            }
        }
    }

    fun deleteInvestment(investment: Investment) {
        viewModelScope.launch {
            try {
                repository.deleteInvestment(investment)
                _uiState.value = InvestmentUiState.Success("Investment deleted")
            } catch (e: Exception) {
                _uiState.value = InvestmentUiState.Error(e.message ?: "Failed to delete investment")
            }
        }
    }

    fun resetUiState() { _uiState.value = InvestmentUiState.Idle }
}

sealed class InvestmentUiState {
    object Idle : InvestmentUiState()
    object Loading : InvestmentUiState()
    data class Success(val message: String) : InvestmentUiState()
    data class Error(val message: String) : InvestmentUiState()
}
