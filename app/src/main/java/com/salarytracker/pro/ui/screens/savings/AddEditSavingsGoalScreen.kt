package com.salarytracker.pro.ui.screens.savings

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
import com.salarytracker.pro.domain.model.SavingsGoal
import com.salarytracker.pro.viewmodel.SavingsUiState
import com.salarytracker.pro.viewmodel.SavingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSavingsGoalScreen(
    goalId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: SavingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var goalAmount by remember { mutableStateOf("") }
    var currentAmount by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        if (uiState is SavingsUiState.Success) {
            viewModel.resetUiState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (goalId != null) "Edit Goal" else "Add Savings Goal") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, null) } },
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
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Goal Name (e.g., Buy Bike, Emergency Fund)") }, modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = goalAmount, onValueChange = { goalAmount = it },
                label = { Text("Target Amount") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            OutlinedTextField(value = currentAmount, onValueChange = { currentAmount = it },
                label = { Text("Current Amount Saved") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            OutlinedTextField(value = notes, onValueChange = { notes = it },
                label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

            Button(
                onClick = {
                    val goal = SavingsGoal(
                        id = goalId ?: 0,
                        name = name,
                        goalAmount = goalAmount.toDoubleOrNull() ?: 0.0,
                        currentAmount = currentAmount.toDoubleOrNull() ?: 0.0,
                        notes = notes
                    )
                    if (goalId != null) viewModel.updateGoal(goal) else viewModel.addGoal(goal)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && goalAmount.isNotBlank() && uiState !is SavingsUiState.Loading
            ) {
                Text(if (goalId != null) "Update Goal" else "Create Goal")
            }
        }
    }
}
