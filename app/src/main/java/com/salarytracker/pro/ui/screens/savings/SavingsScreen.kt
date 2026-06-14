package com.salarytracker.pro.ui.screens.savings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.SavingsGoal
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.IncomeGreen
import com.salarytracker.pro.viewmodel.SavingsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    onAddGoal: () -> Unit,
    onEditGoal: (Long) -> Unit,
    viewModel: SavingsViewModel = hiltViewModel()
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val totalSavings by viewModel.totalSavings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Savings Goals") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddGoal) { Icon(Icons.Filled.Add, "Add Goal") }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = IncomeGreen.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Savings, null, tint = IncomeGreen, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Total Savings", style = MaterialTheme.typography.labelMedium, color = IncomeGreen)
                        Text(formatCurrency(totalSavings), style = MaterialTheme.typography.titleLarge, color = IncomeGreen)
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(goals, key = { it.id }) { goal ->
                    SavingsGoalCard(
                        goal = goal,
                        onEdit = { onEditGoal(goal.id) },
                        onDelete = { viewModel.deleteGoal(goal) },
                        onAddAmount = { amount -> viewModel.addAmountToGoal(goal.id, amount) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoal,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddAmount: (Double) -> Unit
) {
    var showAddAmountDialog by remember { mutableStateOf(false) }
    var amountToAdd by remember { mutableStateOf("") }
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium)
                    goal.deadline?.let {
                        Text("Deadline: ${sdf.format(Date(it))}", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
                Row {
                    IconButton(onClick = { showAddAmountDialog = true }) { Icon(Icons.Filled.AddCircle, null, tint = IncomeGreen) }
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp)) }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatCurrency(goal.currentAmount), style = MaterialTheme.typography.labelMedium, color = IncomeGreen)
                Text("${goal.progressPercent.toInt()}%", style = MaterialTheme.typography.labelMedium)
                Text(formatCurrency(goal.goalAmount), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { goal.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = if (goal.isCompleted) IncomeGreen else MaterialTheme.colorScheme.primary
            )
        }
    }

    if (showAddAmountDialog) {
        AlertDialog(
            onDismissRequest = { showAddAmountDialog = false; amountToAdd = "" },
            title = { Text("Add to ${goal.name}") },
            text = {
                OutlinedTextField(
                    value = amountToAdd,
                    onValueChange = { amountToAdd = it },
                    label = { Text("Amount") },
                    prefix = { Text("₹") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    amountToAdd.toDoubleOrNull()?.let { onAddAmount(it) }
                    showAddAmountDialog = false
                    amountToAdd = ""
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddAmountDialog = false }) { Text("Cancel") } }
        )
    }
}
