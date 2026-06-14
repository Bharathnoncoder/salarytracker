package com.salarytracker.pro.ui.screens.dashboard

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.CycleDashboardSummary
import com.salarytracker.pro.domain.model.DashboardSummary
import com.salarytracker.pro.domain.model.FinancialInsight
import com.salarytracker.pro.domain.model.InsightType
import com.salarytracker.pro.domain.model.SalaryCycle
import com.salarytracker.pro.ui.navigation.Screen
import com.salarytracker.pro.ui.theme.*
import com.salarytracker.pro.viewmodel.DashboardViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateTo: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val insights by viewModel.financialInsights.collectAsStateWithLifecycle()
    val monthlyData by viewModel.monthlyIncomeData.collectAsStateWithLifecycle()
    val isCycleModeEnabled by viewModel.isCycleModeEnabled.collectAsStateWithLifecycle()
    val currentCycle by viewModel.currentCycle.collectAsStateWithLifecycle()
    val cycleSummary by viewModel.cycleSummary.collectAsStateWithLifecycle()
    val hasPreviousCycle by viewModel.hasPreviousCycle.collectAsStateWithLifecycle()
    val hasNextCycle by viewModel.hasNextCycle.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Dashboard", style = MaterialTheme.typography.titleLarge)
                        Text("Overview", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { viewModel.setCycleModeEnabled(!isCycleModeEnabled) }) {
                        Icon(
                            if (isCycleModeEnabled) Icons.Filled.DateRange else Icons.Filled.DateRange,
                            null, tint = if (isCycleModeEnabled) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(onClick = { onNavigateTo(Screen.Reports.route) }) {
                        Icon(Icons.Filled.Assessment, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isCycleModeEnabled && currentCycle != null) {
                item {
                    CycleNavigationHeader(
                        cycle = currentCycle!!,
                        hasPrevious = hasPreviousCycle,
                        hasNext = hasNextCycle,
                        onPrevious = viewModel::navigateToPreviousCycle,
                        onNext = viewModel::navigateToNextCycle
                    )
                }
                item { CycleSummaryCard(cycleSummary) }
            }

            item { NetWorthCard(summary.netWorth) }
            item { SummaryCardsRow(summary, onNavigateTo) }
            if (insights.isNotEmpty()) {
                item { InsightsSection(insights) }
            }
            item { QuickActionsSection(onNavigateTo) }
            if (summary.categoryExpenses.isNotEmpty()) {
                item { CategoryBreakdownSection(summary.categoryExpenses) }
            }
        }
    }
}

@Composable
private fun CycleNavigationHeader(
    cycle: SalaryCycle,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious, enabled = hasPrevious) {
            Icon(Icons.Filled.ChevronLeft, "Previous cycle",
                tint = if (hasPrevious) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(cycle.label.ifBlank { "Salary Cycle" },
                style = MaterialTheme.typography.titleMedium)
            Text("${cycle.durationDays} day cycle",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onNext, enabled = hasNext) {
            Icon(Icons.Filled.ChevronRight, "Next cycle",
                tint = if (hasNext) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
    }
}

@Composable
private fun CycleSummaryCard(summary: CycleDashboardSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Salary Cycle Summary", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider()
            CycleSummaryRow("Salary Received", summary.salaryReceived, IncomeGreen)
            CycleSummaryRow("Total Expenses", summary.totalExpenses, ExpenseRed)
            CycleSummaryRow("Savings", summary.savingsAmount, SavingsBlue)
            CycleSummaryRow("Remaining", summary.remainingBalance,
                if (summary.remainingBalance >= 0) IncomeGreen else ExpenseRed)

            if (summary.categoryBreakdown.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Expenses by Category", style = MaterialTheme.typography.labelMedium)
                summary.categoryBreakdown.sortedByDescending { it.second }.take(3).forEach { (cat, amt) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(formatCurrency(amt), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun CycleSummaryRow(label: String, amount: Double, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(formatCurrency(amount), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun NetWorthCard(netWorth: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Net Worth", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
            Text(
                text = formatCurrency(netWorth),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun SummaryCardsRow(summary: DashboardSummary, onNavigateTo: (String) -> Unit) {
    val cards = listOf(
        Triple("Income", summary.currentMonthIncome, IncomeGreen),
        Triple("Expenses", summary.currentMonthExpenses, ExpenseRed),
        Triple("Savings", summary.totalSavings, SavingsBlue),
        Triple("Remaining", summary.remainingBalance, Secondary),
        Triple("Investments", summary.totalInvestments, InvestmentGold),
        Triple("EMI/Loans", summary.totalEmi, LoanOrange)
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(cards) { (label, amount, color) ->
            SummaryCard(label = label, amount = amount, color = color)
        }
    }
}

@Composable
private fun SummaryCard(label: String, amount: Double, color: Color) {
    Card(
        modifier = Modifier.width(140.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = color)
            Spacer(Modifier.height(4.dp))
            Text(formatCurrency(amount), style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}

@Composable
private fun InsightsSection(insights: List<FinancialInsight>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Insights", style = MaterialTheme.typography.titleMedium)
        insights.forEach { insight ->
            InsightCard(insight)
        }
    }
}

@Composable
private fun InsightCard(insight: FinancialInsight) {
    val (containerColor, contentColor) = when (insight.type) {
        InsightType.SUCCESS -> IncomeGreen.copy(alpha = 0.1f) to IncomeGreen
        InsightType.WARNING -> WarningYellow.copy(alpha = 0.1f) to WarningYellow
        InsightType.ALERT -> ExpenseRed.copy(alpha = 0.1f) to ExpenseRed
        InsightType.INFO -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Card(colors = CardDefaults.cardColors(containerColor = containerColor)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(
                when (insight.type) {
                    InsightType.SUCCESS -> Icons.Filled.CheckCircle
                    InsightType.WARNING -> Icons.Filled.Warning
                    InsightType.ALERT -> Icons.Filled.Error
                    InsightType.INFO -> Icons.Filled.Info
                },
                null, tint = contentColor, modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(insight.title, style = MaterialTheme.typography.labelLarge, color = contentColor)
                Text(insight.description, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun QuickActionsSection(onNavigateTo: (String) -> Unit) {
    Column {
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton("Import PDF", Icons.Filled.Upload, Modifier.weight(1f)) {
                onNavigateTo(Screen.ImportStatement.route)
            }
            QuickActionButton("Loans", Icons.Filled.CreditCard, Modifier.weight(1f)) {
                onNavigateTo(Screen.Loan.route)
            }
            QuickActionButton("Budget", Icons.Filled.PieChart, Modifier.weight(1f)) {
                onNavigateTo(Screen.Budget.route)
            }
            QuickActionButton("Reports", Icons.Filled.Assessment, Modifier.weight(1f)) {
                onNavigateTo(Screen.Reports.route)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton("Transactions", Icons.Filled.Receipt, Modifier.weight(1f)) {
                onNavigateTo(Screen.ImportedTransactions.route)
            }
            QuickActionButton("Cycles", Icons.Filled.DateRange, Modifier.weight(1f)) {
                onNavigateTo(Screen.SalaryCycles.route)
            }
            Spacer(Modifier.weight(2f))
        }
    }
}

@Composable
private fun QuickActionButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CategoryBreakdownSection(categories: List<Pair<String, Double>>) {
    Column {
        Text("Expenses by Category", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        val total = categories.sumOf { it.second }
        categories.sortedByDescending { it.second }.take(5).forEachIndexed { index, (category, amount) ->
            val progress = if (total > 0) (amount / total).toFloat() else 0f
            val color = CategoryColors.getOrNull(index) ?: CategoryColors.first()
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(category, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Column(modifier = Modifier.weight(2f)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = color,
                        trackColor = color.copy(alpha = 0.2f)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(formatCurrency(amount), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

fun formatCurrency(amount: Double, symbol: String = "₹"): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 0
    return "$symbol${formatter.format(amount)}"
}
