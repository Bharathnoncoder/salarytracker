package com.salarytracker.pro.ui.screens.salary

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
import com.salarytracker.pro.domain.model.Salary
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.IncomeGreen
import com.salarytracker.pro.viewmodel.SalaryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryScreen(
    onAddSalary: () -> Unit,
    onEditSalary: (Long) -> Unit,
    viewModel: SalaryViewModel = hiltViewModel()
) {
    val salaries by viewModel.salaries.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Salary & Income") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddSalary) {
                Icon(Icons.Filled.Add, contentDescription = "Add Salary")
            }
        }
    ) { padding ->
        if (salaries.isEmpty()) {
            EmptyState(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(salaries, key = { it.id }) { salary ->
                    SalaryCard(
                        salary = salary,
                        onEdit = { onEditSalary(salary.id) },
                        onDelete = { viewModel.deleteSalary(salary) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SalaryCard(salary: Salary, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(salary.companyName, style = MaterialTheme.typography.titleMedium)
                Text(sdf.format(Date(salary.salaryDate)), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text(salary.incomeType, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatCurrency(salary.netAmount), style = MaterialTheme.typography.titleMedium,
                    color = IncomeGreen)
                if (salary.bonus > 0) Text("Bonus: ${formatCurrency(salary.bonus)}",
                    style = MaterialTheme.typography.labelSmall, color = IncomeGreen.copy(alpha = 0.7f))
            }
            Column {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, null, modifier = Modifier.size(20.dp)) }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Salary?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDeleteDialog = false }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.AccountBalance, null, modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline)
            Spacer(Modifier.height(16.dp))
            Text("No salary records yet", style = MaterialTheme.typography.titleMedium)
            Text("Tap + to add your first salary", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}
