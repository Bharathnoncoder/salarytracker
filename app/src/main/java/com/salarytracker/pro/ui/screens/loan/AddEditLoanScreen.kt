package com.salarytracker.pro.ui.screens.loan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.Loan
import com.salarytracker.pro.domain.model.LoanType
import com.salarytracker.pro.viewmodel.LoanUiState
import com.salarytracker.pro.viewmodel.LoanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLoanScreen(
    loanId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: LoanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var selectedLoanType by remember { mutableStateOf(LoanType.PERSONAL.name) }
    var principal by remember { mutableStateOf("") }
    var interestRate by remember { mutableStateOf("") }
    var tenure by remember { mutableStateOf("") }
    var emiAmount by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("1") }
    var lenderName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    val calculatedEmi by remember(principal, interestRate, tenure) {
        derivedStateOf {
            val p = principal.toDoubleOrNull() ?: 0.0
            val r = interestRate.toDoubleOrNull() ?: 0.0
            val n = tenure.toIntOrNull() ?: 0
            if (p > 0 && r > 0 && n > 0) viewModel.calculateEmi(p, r, n) else null
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is LoanUiState.Success) {
            viewModel.resetUiState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (loanId != null) "Edit Loan" else "Add Loan") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Loan Name") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = typeDropdownExpanded, onExpandedChange = { typeDropdownExpanded = it }) {
                OutlinedTextField(value = selectedLoanType, onValueChange = {}, readOnly = true,
                    label = { Text("Loan Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = typeDropdownExpanded, onDismissRequest = { typeDropdownExpanded = false }) {
                    LoanType.values().forEach { type ->
                        DropdownMenuItem(text = { Text(type.name) },
                            onClick = { selectedLoanType = type.name; typeDropdownExpanded = false })
                    }
                }
            }

            OutlinedTextField(value = principal, onValueChange = { principal = it },
                label = { Text("Principal Amount") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            OutlinedTextField(value = interestRate, onValueChange = { interestRate = it },
                label = { Text("Annual Interest Rate (%)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), suffix = { Text("%") })

            OutlinedTextField(value = tenure, onValueChange = { tenure = it },
                label = { Text("Tenure (months)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

            calculatedEmi?.let { emi ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(12.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Calculated EMI: ", style = MaterialTheme.typography.labelLarge)
                        Text("₹${"%.0f".format(emi)}", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { emiAmount = "%.0f".format(emi) }) { Text("Use this") }
                    }
                }
            }

            OutlinedTextField(value = emiAmount, onValueChange = { emiAmount = it },
                label = { Text("EMI Amount") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            OutlinedTextField(value = dueDate, onValueChange = { dueDate = it },
                label = { Text("Due Date (day of month, 1-28)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

            OutlinedTextField(value = lenderName, onValueChange = { lenderName = it },
                label = { Text("Lender Name (Optional)") }, modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = notes, onValueChange = { notes = it },
                label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

            Button(
                onClick = {
                    val loan = Loan(
                        id = loanId ?: 0,
                        name = name,
                        loanType = selectedLoanType,
                        principalAmount = principal.toDoubleOrNull() ?: 0.0,
                        interestRate = interestRate.toDoubleOrNull() ?: 0.0,
                        emiAmount = emiAmount.toDoubleOrNull() ?: 0.0,
                        dueDate = dueDate.toIntOrNull()?.coerceIn(1, 28) ?: 1,
                        startDate = System.currentTimeMillis(),
                        remainingBalance = principal.toDoubleOrNull() ?: 0.0,
                        lenderName = lenderName,
                        notes = notes
                    )
                    if (loanId != null) viewModel.updateLoan(loan) else viewModel.addLoan(loan)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && principal.isNotBlank() && emiAmount.isNotBlank()
            ) {
                Text(if (loanId != null) "Update Loan" else "Add Loan")
            }
        }
    }
}
