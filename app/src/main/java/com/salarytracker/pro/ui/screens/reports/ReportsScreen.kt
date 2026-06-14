package com.salarytracker.pro.ui.screens.reports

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
import com.salarytracker.pro.domain.model.CycleDashboardSummary
import com.salarytracker.pro.domain.model.SalaryCycle
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.ui.theme.ExpenseRed
import com.salarytracker.pro.ui.theme.IncomeGreen
import com.salarytracker.pro.ui.theme.SavingsBlue
import com.salarytracker.pro.viewmodel.ReportsViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: ReportsViewModel = hiltViewModel()) {
    val reportSummary by viewModel.monthlySummary.collectAsStateWithLifecycle()
    val yearlyData by viewModel.yearlyData.collectAsStateWithLifecycle()
    val periodIndex by viewModel.periodIndex.collectAsStateWithLifecycle()
    val cycleReportData by viewModel.cycleReportData.collectAsStateWithLifecycle()

    val isCycleMode = periodIndex == 4

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary),
                actions = {
                    IconButton(onClick = { viewModel.exportPdf() }) {
                        Icon(Icons.Filled.PictureAsPdf, null, tint = MaterialTheme.colorScheme.onPrimary)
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
            item { PeriodSelector(viewModel, periodIndex) }

            if (isCycleMode) {
                if (cycleReportData.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center) {
                            Text("No salary cycles found. Import a bank statement to generate cycle reports.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(cycleReportData) { (cycle, summary) ->
                        CycleReportCard(cycle, summary)
                    }
                }
            } else {
                item {
                    ReportSummaryCard(
                        income = reportSummary.income,
                        expenses = reportSummary.expenses,
                        savings = reportSummary.savings,
                        investments = reportSummary.investments
                    )
                }
                item { YearlyTrendSection(yearlyData) }
            }
        }
    }
}

@Composable
private fun PeriodSelector(viewModel: ReportsViewModel, periodIndex: Int) {
    val periods = listOf("This Month", "Last Month", "This Year", "Last Year", "By Cycle")

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        periods.forEachIndexed { index, label ->
            SegmentedButton(
                selected = periodIndex == index,
                onClick = { viewModel.setPeriod(index) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size)
            ) { Text(label, style = MaterialTheme.typography.labelSmall) }
        }
    }
}

@Composable
private fun CycleReportCard(cycle: SalaryCycle, summary: CycleDashboardSummary) {
    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(cycle.label.ifBlank { "Cycle ${cycle.id}" },
                    style = MaterialTheme.typography.titleMedium)
                Text("${dateFormat.format(cycle.cycleStartDate)} – ${dateFormat.format(cycle.cycleEndDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider()
            ReportRow("Salary Received", summary.salaryReceived, IncomeGreen)
            ReportRow("Total Expenses", summary.totalExpenses, ExpenseRed)
            ReportRow("Savings", summary.savingsAmount, SavingsBlue)
            val remaining = summary.remainingBalance
            ReportRow("Remaining", remaining, if (remaining >= 0) IncomeGreen else ExpenseRed)

            if (summary.salaryReceived > 0) {
                val savePct = (summary.savingsAmount / summary.salaryReceived * 100).toInt()
                val expPct = (summary.totalExpenses / summary.salaryReceived * 100).toInt()
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (summary.totalExpenses / summary.salaryReceived).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = ExpenseRed,
                    trackColor = IncomeGreen.copy(alpha = 0.2f)
                )
                Text("Spent ${expPct}% · Saved ${savePct}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ReportSummaryCard(income: Double, expenses: Double, savings: Double, investments: Double) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Financial Summary", style = MaterialTheme.typography.titleMedium)
            ReportRow("Total Income", income, com.salarytracker.pro.ui.theme.IncomeGreen)
            HorizontalDivider()
            ReportRow("Total Expenses", expenses, com.salarytracker.pro.ui.theme.ExpenseRed)
            ReportRow("Total Savings", savings, com.salarytracker.pro.ui.theme.SavingsBlue)
            ReportRow("Investments", investments, com.salarytracker.pro.ui.theme.InvestmentGold)
            HorizontalDivider()
            ReportRow("Net Balance", income - expenses, if (income >= expenses)
                com.salarytracker.pro.ui.theme.IncomeGreen else com.salarytracker.pro.ui.theme.ExpenseRed)
        }
    }
}

@Composable
private fun ReportRow(label: String, amount: Double, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(formatCurrency(amount), style = MaterialTheme.typography.titleSmall, color = color)
    }
}

@Composable
private fun YearlyTrendSection(data: List<Pair<String, Double>>) {
    if (data.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Monthly Income Trend", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            val maxValue = data.maxOfOrNull { it.second } ?: 1.0
            data.forEach { (month, amount) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(month, modifier = Modifier.width(60.dp), style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(
                        progress = { (amount / maxValue).toFloat() },
                        modifier = Modifier.weight(1f).height(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(formatCurrency(amount), style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(80.dp))
                }
            }
        }
    }
}
