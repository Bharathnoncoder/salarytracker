package com.salarytracker.pro.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.salarytracker.pro.ui.screens.auth.AuthScreen
import com.salarytracker.pro.ui.screens.auth.SetupPinScreen
import com.salarytracker.pro.ui.screens.budget.BudgetScreen
import com.salarytracker.pro.ui.screens.dashboard.DashboardScreen
import com.salarytracker.pro.ui.screens.expense.AddEditExpenseScreen
import com.salarytracker.pro.ui.screens.expense.ExpenseScreen
import com.salarytracker.pro.ui.screens.import.ImportStatementScreen
import com.salarytracker.pro.ui.screens.import.ImportedTransactionsScreen
import com.salarytracker.pro.ui.screens.import.SalaryCyclesScreen
import com.salarytracker.pro.ui.screens.import.TransactionDetailScreen
import com.salarytracker.pro.ui.screens.investment.AddEditInvestmentScreen
import com.salarytracker.pro.ui.screens.investment.InvestmentScreen
import com.salarytracker.pro.ui.screens.loan.AddEditLoanScreen
import com.salarytracker.pro.ui.screens.loan.LoanScreen
import com.salarytracker.pro.ui.screens.reports.ReportsScreen
import com.salarytracker.pro.ui.screens.salary.AddEditSalaryScreen
import com.salarytracker.pro.ui.screens.salary.SalaryScreen
import com.salarytracker.pro.ui.screens.savings.AddEditSavingsGoalScreen
import com.salarytracker.pro.ui.screens.savings.SavingsScreen
import com.salarytracker.pro.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object SetupPin : Screen("setup_pin")
    object Dashboard : Screen("dashboard")
    object Salary : Screen("salary")
    object AddEditSalary : Screen("add_edit_salary?id={id}") {
        fun createRoute(id: Long? = null) = if (id != null) "add_edit_salary?id=$id" else "add_edit_salary"
    }
    object Expense : Screen("expense")
    object AddEditExpense : Screen("add_edit_expense?id={id}") {
        fun createRoute(id: Long? = null) = if (id != null) "add_edit_expense?id=$id" else "add_edit_expense"
    }
    object Savings : Screen("savings")
    object AddEditSavings : Screen("add_edit_savings?id={id}") {
        fun createRoute(id: Long? = null) = if (id != null) "add_edit_savings?id=$id" else "add_edit_savings"
    }
    object Loan : Screen("loan")
    object AddEditLoan : Screen("add_edit_loan?id={id}") {
        fun createRoute(id: Long? = null) = if (id != null) "add_edit_loan?id=$id" else "add_edit_loan"
    }
    object Investment : Screen("investment")
    object AddEditInvestment : Screen("add_edit_investment?id={id}") {
        fun createRoute(id: Long? = null) = if (id != null) "add_edit_investment?id=$id" else "add_edit_investment"
    }
    object Budget : Screen("budget")
    object Reports : Screen("reports")
    object Settings : Screen("settings")
    object ImportStatement : Screen("import_statement")
    object ImportedTransactions : Screen("imported_transactions")
    object TransactionDetail : Screen("transaction_detail?id={id}") {
        fun createRoute(id: Long) = "transaction_detail?id=$id"
    }
    object SalaryCycles : Screen("salary_cycles")
}

data class BottomNavItem(val screen: Screen, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dashboard", Icons.Filled.Dashboard),
    BottomNavItem(Screen.Expense, "Expenses", Icons.Filled.Receipt),
    BottomNavItem(Screen.Salary, "Salary", Icons.Filled.AccountBalance),
    BottomNavItem(Screen.Savings, "Savings", Icons.Filled.Savings),
    BottomNavItem(Screen.Settings, "Settings", Icons.Filled.Settings)
)

@Composable
fun SalaryTrackerNavGraph(isRooted: Boolean = false) {
    val navController = rememberNavController()

    if (isRooted) {
        RootedDeviceWarning()
        return
    }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val showBottomBar = currentDestination?.route !in listOf(Screen.Auth.route, Screen.SetupPin.route)

            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Auth.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onAuthenticated = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                    onSetupPin = { navController.navigate(Screen.SetupPin.route) }
                )
            }
            composable(Screen.SetupPin.route) {
                SetupPinScreen(onPinSet = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateTo = { navController.navigate(it) }
                )
            }
            composable(Screen.Salary.route) {
                SalaryScreen(
                    onAddSalary = { navController.navigate(Screen.AddEditSalary.createRoute()) },
                    onEditSalary = { id -> navController.navigate(Screen.AddEditSalary.createRoute(id)) }
                )
            }
            composable(Screen.AddEditSalary.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                AddEditSalaryScreen(salaryId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Expense.route) {
                ExpenseScreen(
                    onAddExpense = { navController.navigate(Screen.AddEditExpense.createRoute()) },
                    onEditExpense = { id -> navController.navigate(Screen.AddEditExpense.createRoute(id)) }
                )
            }
            composable(Screen.AddEditExpense.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                AddEditExpenseScreen(expenseId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Savings.route) {
                SavingsScreen(
                    onAddGoal = { navController.navigate(Screen.AddEditSavings.createRoute()) },
                    onEditGoal = { id -> navController.navigate(Screen.AddEditSavings.createRoute(id)) }
                )
            }
            composable(Screen.AddEditSavings.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                AddEditSavingsGoalScreen(goalId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Loan.route) {
                LoanScreen(
                    onAddLoan = { navController.navigate(Screen.AddEditLoan.createRoute()) },
                    onEditLoan = { id -> navController.navigate(Screen.AddEditLoan.createRoute(id)) }
                )
            }
            composable(Screen.AddEditLoan.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                AddEditLoanScreen(loanId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Investment.route) {
                InvestmentScreen(
                    onAddInvestment = { navController.navigate(Screen.AddEditInvestment.createRoute()) },
                    onEditInvestment = { id -> navController.navigate(Screen.AddEditInvestment.createRoute(id)) }
                )
            }
            composable(Screen.AddEditInvestment.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                AddEditInvestmentScreen(investmentId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Budget.route) { BudgetScreen() }
            composable(Screen.Reports.route) { ReportsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
            composable(Screen.ImportStatement.route) {
                ImportStatementScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.ImportedTransactions.route) {
                ImportedTransactionsScreen(
                    onTransactionClick = { id -> navController.navigate(Screen.TransactionDetail.createRoute(id)) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.TransactionDetail.route) { backStack ->
                val id = backStack.arguments?.getString("id")?.toLongOrNull()
                TransactionDetailScreen(
                    transactionId = id,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.SalaryCycles.route) {
                SalaryCyclesScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun RootedDeviceWarning() {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Security Warning") },
        text = { Text("This device appears to be rooted. For the security of your financial data, Salary Tracker Pro cannot run on rooted devices.") },
        confirmButton = {}
    )
}
