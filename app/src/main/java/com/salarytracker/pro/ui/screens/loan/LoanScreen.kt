package com.salarytracker.pro.ui.screens.loan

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
import com.salarytracker.pro.domain.model.Loan
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.LoanOrange
import com.salarytracker.pro.viewmodel.LoanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanScreen(
    onAddLoan: () -> Unit,
    onEditLoan: (Long) -> Unit,
    viewModel: LoanViewModel = hiltViewModel()
) {
    val loans by viewModel.activeLoans.collectAsStateWithLifecycle()
    val totalEmi by viewModel.totalMonthlyEmi.collectAsStateWithLifecycle()
    val totalDebt by viewModel.totalRemainingDebt.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Loans & EMI") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddLoan) { Icon(Icons.Filled.Add, "Add Loan") }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryMiniCard("Monthly EMI", totalEmi, LoanOrange, Modifier.weight(1f))
                SummaryMiniCard("Total Debt", totalDebt, MaterialTheme.colorScheme.error, Modifier.weight(1f))
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(loans, key = { it.id }) { loan ->
                    LoanCard(
                        loan = loan,
                        onEdit = { onEditLoan(loan.id) },
                        onDelete = { viewModel.deleteLoan(loan) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMiniCard(label: String, amount: Double, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(formatCurrency(amount), style = MaterialTheme.typography.titleSmall, color = color)
        }
    }
}

@Composable
private fun LoanCard(loan: Loan, onEdit: () -> Unit, onDelete: () -> Unit) {
    val paidPercent = if (loan.principalAmount > 0)
        ((loan.principalAmount - loan.remainingBalance) / loan.principalAmount).toFloat().coerceIn(0f, 1f)
    else 0f

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(loan.name, style = MaterialTheme.typography.titleMedium)
                    Text(loan.loanType, style = MaterialTheme.typography.labelSmall,
                        color = LoanOrange)
                    Text("Due day: ${loan.dueDate} of every month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("EMI: ${formatCurrency(loan.emiAmount)}", style = MaterialTheme.typography.titleSmall, color = LoanOrange)
                    Text("Remaining: ${formatCurrency(loan.remainingBalance)}",
                        style = MaterialTheme.typography.bodySmall)
                }
                Column {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp)) }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, null, modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Paid: ${(paidPercent * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                Text("@${loan.interestRate}% p.a.", style = MaterialTheme.typography.labelSmall)
            }
            LinearProgressIndicator(
                progress = { paidPercent },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
