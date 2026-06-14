package com.salarytracker.pro.ui.screens.import

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.SalaryCycle
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.viewmodel.SalaryCyclesViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryCyclesScreen(
    onNavigateBack: () -> Unit,
    viewModel: SalaryCyclesViewModel = hiltViewModel()
) {
    val cycles by viewModel.cycles.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var cycleToDelete by remember { mutableStateOf<SalaryCycle?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Salary Cycles") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, "Add Cycle")
            }
        }
    ) { padding ->
        if (cycles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Filled.DateRange, null, modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    Spacer(Modifier.height(16.dp))
                    Text("No salary cycles yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Cycles are created automatically when you import a bank statement with salary credits. " +
                        "You can also create one manually.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cycles, key = { it.id }) { cycle ->
                    CycleCard(cycle, onDelete = { cycleToDelete = cycle })
                }
            }
        }
    }

    if (showAddDialog) {
        AddCycleDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { startDate, salaryAmount ->
                viewModel.addManualCycle(startDate, salaryAmount)
                showAddDialog = false
            }
        )
    }

    cycleToDelete?.let { cycle ->
        AlertDialog(
            onDismissRequest = { cycleToDelete = null },
            title = { Text("Delete Cycle") },
            text = { Text("Delete the cycle '${cycle.label}'? This will not delete the imported transactions.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCycle(cycle)
                    cycleToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { cycleToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CycleCard(cycle: SalaryCycle, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cycle.label.ifBlank { "Cycle ${cycle.id}" },
                        style = MaterialTheme.typography.titleMedium)
                    if (cycle.isManuallyCreated) {
                        Spacer(Modifier.width(8.dp))
                        AssistChip(onClick = {}, label = { Text("Manual",
                            style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(20.dp))
                    }
                }
                Text(
                    "${dateFormat.format(cycle.cycleStartDate)} → ${dateFormat.format(cycle.cycleEndDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Salary: ${formatCurrency(cycle.salaryAmount)} · ${cycle.durationDays} days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AddCycleDialog(onDismiss: () -> Unit, onConfirm: (Long, Double) -> Unit) {
    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var salaryAmountText by remember { mutableStateOf("") }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Salary Cycle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(context, { _, y, m, d ->
                            Calendar.getInstance().apply { set(y, m, d, 0, 0, 0) }.also {
                                selectedDate = it.timeInMillis
                            }
                        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedDate != null) "Start: ${dateFormat.format(selectedDate!!)}" else "Select Start Date")
                }
                OutlinedTextField(
                    value = salaryAmountText,
                    onValueChange = { salaryAmountText = it },
                    label = { Text("Salary Amount (₹)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val date = selectedDate ?: return@TextButton
                    val amount = salaryAmountText.toDoubleOrNull() ?: return@TextButton
                    onConfirm(date, amount)
                },
                enabled = selectedDate != null && salaryAmountText.toDoubleOrNull() != null
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
