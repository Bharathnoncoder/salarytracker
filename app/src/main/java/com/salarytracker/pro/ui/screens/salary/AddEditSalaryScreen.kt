package com.salarytracker.pro.ui.screens.salary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.IncomeType
import com.salarytracker.pro.domain.model.Salary
import com.salarytracker.pro.viewmodel.SalaryUiState
import com.salarytracker.pro.viewmodel.SalaryViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSalaryScreen(
    salaryId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: SalaryViewModel = hiltViewModel()
) {
    val isEditing = salaryId != null
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var companyName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var bonus by remember { mutableStateOf("") }
    var incentives by remember { mutableStateOf("") }
    var deductions by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedIncomeType by remember { mutableStateOf(IncomeType.MONTHLY.name) }
    var salaryDate by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(uiState) {
        if (uiState is SalaryUiState.Success) {
            viewModel.resetUiState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Salary" else "Add Salary") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = companyName, onValueChange = { companyName = it },
                label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = amount, onValueChange = { amount = it },
                label = { Text("Salary Amount") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("₹") })

            OutlinedTextField(value = bonus, onValueChange = { bonus = it },
                label = { Text("Bonus (Optional)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("₹") })

            OutlinedTextField(value = incentives, onValueChange = { incentives = it },
                label = { Text("Incentives (Optional)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("₹") })

            OutlinedTextField(value = deductions, onValueChange = { deductions = it },
                label = { Text("Deductions (Optional)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("₹") })

            Text("Income Type", style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                IncomeType.values().forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = selectedIncomeType == type.name,
                        onClick = { selectedIncomeType = type.name },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = IncomeType.values().size)
                    ) { Text(type.name.take(4)) }
                }
            }

            OutlinedTextField(value = notes, onValueChange = { notes = it },
                label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth(),
                minLines = 2)

            if (uiState is SalaryUiState.Error) {
                Text((uiState as SalaryUiState.Error).message, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val salary = Salary(
                        id = salaryId ?: 0,
                        companyName = companyName,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        salaryDate = salaryDate,
                        bonus = bonus.toDoubleOrNull() ?: 0.0,
                        incentives = incentives.toDoubleOrNull() ?: 0.0,
                        deductions = deductions.toDoubleOrNull() ?: 0.0,
                        notes = notes,
                        incomeType = selectedIncomeType
                    )
                    if (isEditing) viewModel.updateSalary(salary) else viewModel.addSalary(salary)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = companyName.isNotBlank() && amount.isNotBlank() && uiState !is SalaryUiState.Loading
            ) {
                if (uiState is SalaryUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEditing) "Update Salary" else "Add Salary")
                }
            }
        }
    }
}
