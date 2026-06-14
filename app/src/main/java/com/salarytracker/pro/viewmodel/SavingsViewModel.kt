package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.SavingsRepository
import com.salarytracker.pro.domain.model.SavingsGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val repository: SavingsRepository
) : ViewModel() {

    val goals: StateFlow<List<SavingsGoal>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSavings: StateFlow<Double> = repository.getTotalSavings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _uiState = MutableStateFlow<SavingsUiState>(SavingsUiState.Idle)
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    fun addGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            _uiState.value = SavingsUiState.Loading
            try {
                repository.addGoal(goal)
                _uiState.value = SavingsUiState.Success("Goal created")
            } catch (e: Exception) {
                _uiState.value = SavingsUiState.Error(e.message ?: "Failed to create goal")
            }
        }
    }

    fun updateGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            _uiState.value = SavingsUiState.Loading
            try {
                repository.updateGoal(goal)
                _uiState.value = SavingsUiState.Success("Goal updated")
            } catch (e: Exception) {
                _uiState.value = SavingsUiState.Error(e.message ?: "Failed to update goal")
            }
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            try {
                repository.deleteGoal(goal)
                _uiState.value = SavingsUiState.Success("Goal deleted")
            } catch (e: Exception) {
                _uiState.value = SavingsUiState.Error(e.message ?: "Failed to delete goal")
            }
        }
    }

    fun addAmountToGoal(goalId: Long, amount: Double) {
        viewModelScope.launch {
            try {
                repository.addToGoal(goalId, amount)
                _uiState.value = SavingsUiState.Success("Amount added to goal")
            } catch (e: Exception) {
                _uiState.value = SavingsUiState.Error(e.message ?: "Failed to add amount")
            }
        }
    }

    fun resetUiState() { _uiState.value = SavingsUiState.Idle }
}

sealed class SavingsUiState {
    object Idle : SavingsUiState()
    object Loading : SavingsUiState()
    data class Success(val message: String) : SavingsUiState()
    data class Error(val message: String) : SavingsUiState()
}
