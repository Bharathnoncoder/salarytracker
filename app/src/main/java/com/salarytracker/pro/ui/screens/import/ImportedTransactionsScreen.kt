package com.salarytracker.pro.ui.screens.import

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
fun ImportedTransactionsScreen(
    onTransactionClick: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ImportedTransactionsViewModel = hiltViewModel()
) {
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val cycles by viewModel.cycles.collectAsStateWithLifecycle()
    val selectedCycleId by viewModel.selectedCycleId.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    val showSalaryOnly by viewModel.showSalaryOnly.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showFilters by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Imported Transactions") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(Icons.Filled.FilterList, "Filters")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search bar
            SearchBar(
                query = searchQuery,
                onQueryChange = viewModel::setSearchQuery,
                onSearch = {},
                active = false,
                onActiveChange = {},
                placeholder = { Text("Search transactions…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Filled.Clear, "Clear")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            ) {}

            if (showFilters) {
                FilterPanel(
                    cycles = cycles,
                    selectedCycleId = selectedCycleId,
                    categoryFilter = categoryFilter,
                    showSalaryOnly = showSalaryOnly,
                    onCycleSelected = viewModel::setCycleFilter,
                    onCategorySelected = viewModel::setCategoryFilter,
                    onSalaryOnlyToggle = viewModel::setShowSalaryOnly
                )
            }

            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Receipt, null, modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        Spacer(Modifier.height(8.dp))
                        Text("No transactions found", style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                Text(
                    "${transactions.size} transaction(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionListItem(tx, onClick = { onTransactionClick(tx.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPanel(
    cycles: List<com.salarytracker.pro.domain.model.SalaryCycle>,
    selectedCycleId: Long?,
    categoryFilter: String?,
    showSalaryOnly: Boolean,
    onCycleSelected: (Long?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSalaryOnlyToggle: (Boolean) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Filters", style = MaterialTheme.typography.labelMedium)

        // Cycle filter
        if (cycles.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCycleId == null,
                        onClick = { onCycleSelected(null) },
                        label = { Text("All Cycles") }
                    )
                }
                items(cycles) { cycle ->
                    FilterChip(
                        selected = selectedCycleId == cycle.id,
                        onClick = { onCycleSelected(if (selectedCycleId == cycle.id) null else cycle.id) },
                        label = { Text(cycle.label.ifBlank { "Cycle ${cycle.id}" }) }
                    )
                }
            }
        }

        // Category filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = categoryFilter == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text("All") }
                )
            }
            items(ExpenseCategory.values().toList()) { cat ->
                FilterChip(
                    selected = categoryFilter == cat.name,
                    onClick = { onCategorySelected(if (categoryFilter == cat.name) null else cat.name) },
                    label = { Text(cat.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        // Salary only toggle
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = showSalaryOnly, onCheckedChange = onSalaryOnlyToggle)
            Spacer(Modifier.width(8.dp))
            Text("Salary credits only", style = MaterialTheme.typography.bodyMedium)
        }

        HorizontalDivider()
    }
}

@Composable
private fun TransactionListItem(tx: BankTransaction, onClick: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date column
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(40.dp)) {
                Text(
                    dateFormat.format(tx.transactionDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Description + category
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.description, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(tx.category.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(20.dp)
                    )
                    if (tx.isSalary) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Salary", style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = { Icon(Icons.Filled.Star, null, modifier = Modifier.size(12.dp)) },
                            modifier = Modifier.height(20.dp),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = IncomeGreen.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }

            // Amount
            Column(horizontalAlignment = Alignment.End) {
                if (tx.debitAmount > 0) {
                    Text(
                        "−${formatCurrency(tx.debitAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ExpenseRed
                    )
                }
                if (tx.creditAmount > 0) {
                    Text(
                        "+${formatCurrency(tx.creditAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = IncomeGreen
                    )
                }
            }
        }
    }
}
