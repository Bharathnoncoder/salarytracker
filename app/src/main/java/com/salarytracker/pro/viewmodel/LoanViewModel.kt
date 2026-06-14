package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.LoanRepository
import com.salarytracker.pro.domain.model.Loan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow
import javax.inject.Inject

@HiltViewModel
class LoanViewModel @Inject constructor(
    private val repository: LoanRepository
) : ViewModel() {

    val loans: StateFlow<List<Loan>> = repository.getAllLoans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeLoans: StateFlow<List<Loan>> = repository.getActiveLoans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalMonthlyEmi: StateFlow<Double> = repository.getTotalMonthlyEmi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalRemainingDebt: StateFlow<Double> = repository.getTotalRemainingDebt()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _uiState = MutableStateFlow<LoanUiState>(LoanUiState.Idle)
    val uiState: StateFlow<LoanUiState> = _uiState.asStateFlow()

    fun calculateEmi(principal: Double, annualRate: Double, tenureMonths: Int): Double {
        if (annualRate == 0.0) return principal / tenureMonths
        val monthlyRate = annualRate / 12 / 100
        val emi = principal * monthlyRate * (1 + monthlyRate).pow(tenureMonths) /
                ((1 + monthlyRate).pow(tenureMonths) - 1)
        return emi
    }

    fun addLoan(loan: Loan) {
        viewModelScope.launch {
            _uiState.value = LoanUiState.Loading
            try {
                repository.addLoan(loan)
                _uiState.value = LoanUiState.Success("Loan added")
            } catch (e: Exception) {
                _uiState.value = LoanUiState.Error(e.message ?: "Failed to add loan")
            }
        }
    }

    fun updateLoan(loan: Loan) {
        viewModelScope.launch {
            _uiState.value = LoanUiState.Loading
            try {
                repository.updateLoan(loan)
                _uiState.value = LoanUiState.Success("Loan updated")
            } catch (e: Exception) {
                _uiState.value = LoanUiState.Error(e.message ?: "Failed to update loan")
            }
        }
    }

    fun deleteLoan(loan: Loan) {
        viewModelScope.launch {
            try {
                repository.deleteLoan(loan)
                _uiState.value = LoanUiState.Success("Loan deleted")
            } catch (e: Exception) {
                _uiState.value = LoanUiState.Error(e.message ?: "Failed to delete loan")
            }
        }
    }

    fun resetUiState() { _uiState.value = LoanUiState.Idle }
}

sealed class LoanUiState {
    object Idle : LoanUiState()
    object Loading : LoanUiState()
    data class Success(val message: String) : LoanUiState()
    data class Error(val message: String) : LoanUiState()
}
