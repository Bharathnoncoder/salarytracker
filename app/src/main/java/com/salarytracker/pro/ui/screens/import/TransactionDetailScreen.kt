package com.salarytracker.pro.ui.screens.import

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.BankTransaction
import com.salarytracker.pro.domain.model.ExpenseCategory
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.ExpenseRed
import com.salarytracker.pro.ui.theme.IncomeGreen
import com.salarytracker.pro.viewmodel.ImportedTransactionsViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: ImportedTransactionsViewModel = hiltViewModel()
) {
    val allTransactions by viewModel.transactions.collectAsStateWithLifecycle()
    val tx = remember(allTransactions, transactionId) {
        allTransactions.firstOrNull { it.id == transactionId }
    }

    if (tx == null) {
        LaunchedEffect(Unit) { onNavigateBack() }
        return
    }

    TransactionDetailContent(tx, onNavigateBack) { id, category ->
        viewModel.updateCategory(id, category)
        onNavigateBack()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDetailContent(
    tx: BankTransaction,
    onNavigateBack: () -> Unit,
    onSaveCategory: (Long, String) -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var selectedCategory by remember { mutableStateOf(tx.category) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction Detail") },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (tx.isDebit) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (tx.isDebit) "−${formatCurrency(tx.debitAmount)}"
                        else "+${formatCurrency(tx.creditAmount)}",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (tx.isDebit) ExpenseRed else IncomeGreen
                    )
                    Text(dateFormat.format(tx.transactionDate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Details card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Details", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    DetailRow("Description", tx.description)
                    DetailRow("Date", dateFormat.format(tx.transactionDate))
                    if (tx.debitAmount > 0) DetailRow("Debit", formatCurrency(tx.debitAmount))
                    if (tx.creditAmount > 0) DetailRow("Credit", formatCurrency(tx.creditAmount))
                    if (tx.balance != null) DetailRow("Balance", formatCurrency(tx.balance))
                    DetailRow("Source", tx.sourcePdfName.ifBlank { "—" })
                    if (tx.isSalary) {
                        DetailRow("Type", "Salary Credit")
                    }
                }
            }

            // Category override
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Category", style = MaterialTheme.typography.titleMedium)
                    if (tx.isManualCategory) {
                        Text("Manually set", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }

                    ExposedDropdownMenuBox(
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory.lowercase().replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryDropdownExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            ExpenseCategory.values().forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                    onClick = {
                                        selectedCategory = cat.name
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onSaveCategory(tx.id, selectedCategory) },
                        enabled = selectedCategory != tx.category,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Category")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
    }
}
