package com.salarytracker.pro.ui.screens.investment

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
import com.salarytracker.pro.domain.model.Investment
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.IncomeGreen
import com.salarytracker.pro.ui.theme.InvestmentGold
import com.salarytracker.pro.viewmodel.InvestmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentScreen(
    onAddInvestment: () -> Unit,
    onEditInvestment: (Long) -> Unit,
    viewModel: InvestmentViewModel = hiltViewModel()
) {
    val investments by viewModel.investments.collectAsStateWithLifecycle()
    val totalInvested by viewModel.totalInvested.collectAsStateWithLifecycle()
    val totalCurrentValue by viewModel.totalCurrentValue.collectAsStateWithLifecycle()
    val totalProfitLoss by viewModel.totalProfitLoss.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Investments") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddInvestment) { Icon(Icons.Filled.Add, "Add Investment") }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortfolioStatCard("Invested", totalInvested, InvestmentGold, Modifier.weight(1f))
                PortfolioStatCard("Current Value", totalCurrentValue, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                PortfolioStatCard(
                    label = if (totalProfitLoss >= 0) "Profit" else "Loss",
                    amount = totalProfitLoss,
                    color = if (totalProfitLoss >= 0) IncomeGreen else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(investments, key = { it.id }) { investment ->
                    InvestmentCard(
                        investment = investment,
                        onEdit = { onEditInvestment(investment.id) },
                        onDelete = { viewModel.deleteInvestment(investment) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PortfolioStatCard(label: String, amount: Double, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(formatCurrency(kotlin.math.abs(amount)), style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

@Composable
private fun InvestmentCard(investment: Investment, onEdit: () -> Unit, onDelete: () -> Unit) {
    val isProfit = investment.profitLoss >= 0
    val profitColor = if (isProfit) IncomeGreen else MaterialTheme.colorScheme.error

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(investment.name, style = MaterialTheme.typography.titleSmall)
                Text(investment.investmentType, style = MaterialTheme.typography.labelSmall, color = InvestmentGold)
                if (investment.isSIP) {
                    Text("SIP: ${formatCurrency(investment.sipAmount)}/month",
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 8.dp)) {
                Text(formatCurrency(investment.currentValue), style = MaterialTheme.typography.titleSmall)
                Text(
                    "${if (isProfit) "+" else ""}${formatCurrency(investment.profitLoss)} " +
                            "(${"%+.1f".format(investment.profitLossPercent)}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = profitColor
                )
            }
            Column {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, null, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
