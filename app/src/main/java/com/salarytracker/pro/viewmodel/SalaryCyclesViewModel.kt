package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.repository.SalaryCycleRepository
import com.salarytracker.pro.domain.model.SalaryCycle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SalaryCyclesViewModel @Inject constructor(
    private val salaryCycleRepo: SalaryCycleRepository
) : ViewModel() {

    val cycles: StateFlow<List<SalaryCycle>> = salaryCycleRepo.getAllCycles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addManualCycle(startDate: Long, salaryAmount: Double) {
        viewModelScope.launch {
            val label = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(startDate)
            val endDate = Calendar.getInstance().apply {
                timeInMillis = startDate
                add(Calendar.MONTH, 1)
                add(Calendar.DAY_OF_MONTH, -1)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            val cycle = SalaryCycle(
                id = 0,
                cycleStartDate = startDate,
                cycleEndDate = endDate,
                salaryAmount = salaryAmount,
                isManuallyCreated = true,
                label = label
            )
            salaryCycleRepo.addCycle(cycle)
        }
    }

    fun deleteCycle(cycle: SalaryCycle) {
        viewModelScope.launch { salaryCycleRepo.deleteCycle(cycle) }
    }
}
