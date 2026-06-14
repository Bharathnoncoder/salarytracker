package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.SalaryRepository
import com.salarytracker.pro.domain.model.Salary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SalaryViewModel @Inject constructor(
    private val repository: SalaryRepository
) : ViewModel() {

    val salaries: StateFlow<List<Salary>> = repository.getAllSalaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<SalaryUiState>(SalaryUiState.Idle)
    val uiState: StateFlow<SalaryUiState> = _uiState.asStateFlow()

    fun addSalary(salary: Salary) {
        viewModelScope.launch {
            _uiState.value = SalaryUiState.Loading
            try {
                repository.addSalary(salary)
                _uiState.value = SalaryUiState.Success("Salary added successfully")
            } catch (e: Exception) {
                _uiState.value = SalaryUiState.Error(e.message ?: "Failed to add salary")
            }
        }
    }

    fun updateSalary(salary: Salary) {
        viewModelScope.launch {
            _uiState.value = SalaryUiState.Loading
            try {
                repository.updateSalary(salary)
                _uiState.value = SalaryUiState.Success("Salary updated successfully")
            } catch (e: Exception) {
                _uiState.value = SalaryUiState.Error(e.message ?: "Failed to update salary")
            }
        }
    }

    fun deleteSalary(salary: Salary) {
        viewModelScope.launch {
            _uiState.value = SalaryUiState.Loading
            try {
                repository.deleteSalary(salary)
                _uiState.value = SalaryUiState.Success("Salary deleted")
            } catch (e: Exception) {
                _uiState.value = SalaryUiState.Error(e.message ?: "Failed to delete salary")
            }
        }
    }

    fun resetUiState() {
        _uiState.value = SalaryUiState.Idle
    }
}

sealed class SalaryUiState {
    object Idle : SalaryUiState()
    object Loading : SalaryUiState()
    data class Success(val message: String) : SalaryUiState()
    data class Error(val message: String) : SalaryUiState()
}
