package com.salarytracker.pro.ui.screens.investment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.domain.model.Investment
import com.salarytracker.pro.domain.model.InvestmentType
import com.salarytracker.pro.viewmodel.InvestmentUiState
import com.salarytracker.pro.viewmodel.InvestmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInvestmentScreen(
    investmentId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: InvestmentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(InvestmentType.MUTUAL_FUNDS.name) }
    var amountInvested by remember { mutableStateOf("") }
    var currentValue by remember { mutableStateOf("") }
    var isSIP by remember { mutableStateOf(false) }
    var sipAmount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is InvestmentUiState.Success) {
            viewModel.resetUiState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (investmentId != null) "Edit Investment" else "Add Investment") },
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
                label = { Text("Investment Name") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = typeDropdownExpanded, onExpandedChange = { typeDropdownExpanded = it }) {
                OutlinedTextField(value = selectedType, onValueChange = {}, readOnly = true,
                    label = { Text("Investment Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeDropdownExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(expanded = typeDropdownExpanded, onDismissRequest = { typeDropdownExpanded = false }) {
                    InvestmentType.values().forEach { type ->
                        DropdownMenuItem(text = { Text(type.name.replace("_", " ")) },
                            onClick = { selectedType = type.name; typeDropdownExpanded = false })
                    }
                }
            }

            OutlinedTextField(value = amountInvested, onValueChange = { amountInvested = it },
                label = { Text("Amount Invested") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            OutlinedTextField(value = currentValue, onValueChange = { currentValue = it },
                label = { Text("Current Value") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isSIP, onCheckedChange = { isSIP = it })
                Text("This is a SIP (Systematic Investment Plan)")
            }

            if (isSIP) {
                OutlinedTextField(value = sipAmount, onValueChange = { sipAmount = it },
                    label = { Text("Monthly SIP Amount") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), prefix = { Text("₹") })
            }

            OutlinedTextField(value = notes, onValueChange = { notes = it },
                label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)

            Button(
                onClick = {
                    val investment = Investment(
                        id = investmentId ?: 0,
                        name = name,
                        investmentType = selectedType,
                        amountInvested = amountInvested.toDoubleOrNull() ?: 0.0,
                        currentValue = currentValue.toDoubleOrNull() ?: amountInvested.toDoubleOrNull() ?: 0.0,
                        purchaseDate = System.currentTimeMillis(),
                        notes = notes,
                        isSIP = isSIP,
                        sipAmount = sipAmount.toDoubleOrNull() ?: 0.0
                    )
                    if (investmentId != null) viewModel.updateInvestment(investment) else viewModel.addInvestment(investment)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && amountInvested.isNotBlank()
            ) {
                Text(if (investmentId != null) "Update Investment" else "Add Investment")
            }
        }
    }
}
