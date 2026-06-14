package com.salarytracker.pro.ui.screens.import

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.ui.screens.dashboard.formatCurrency
import com.salarytracker.pro.viewmodel.ImportUiState
import com.salarytracker.pro.viewmodel.ImportViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportStatementScreen(
    onNavigateBack: () -> Unit,
    viewModel: ImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fromDate by viewModel.fromDate.collectAsStateWithLifecycle()
    val toDate by viewModel.toDate.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) viewModel.onFilesSelected(uris)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Bank Statement") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FileSelectorCard(
                    uiState = uiState,
                    onSelectFiles = { pdfLauncher.launch(arrayOf("application/pdf")) }
                )
            }

            item {
                DateFilterCard(
                    fromDate = fromDate,
                    toDate = toDate,
                    onFromDateSelected = { viewModel.setFromDate(it) },
                    onToDateSelected = { viewModel.setToDate(it) }
                )
            }

            item {
                val hasFiles = uiState is ImportUiState.FilesSelected
                val isWorking = uiState is ImportUiState.Copying || uiState is ImportUiState.Queued
                Button(
                    onClick = { viewModel.startImport() },
                    enabled = hasFiles && !isWorking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isWorking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (uiState is ImportUiState.Copying) "Copying files…" else "Importing…")
                    } else {
                        Icon(Icons.Filled.Upload, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Import Transactions")
                    }
                }
            }

            when (val state = uiState) {
                is ImportUiState.Success -> item { ImportResultCard(state.result) }
                is ImportUiState.Error -> item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Error, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(state.message, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
                else -> {}
            }

            if (uiState is ImportUiState.Success || uiState is ImportUiState.Error) {
                item {
                    OutlinedButton(onClick = { viewModel.resetState() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Import Another Statement")
                    }
                }
            }
        }
    }
}

@Composable
private fun FileSelectorCard(uiState: ImportUiState, onSelectFiles: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PDF Files", style = MaterialTheme.typography.titleMedium)

            when (uiState) {
                is ImportUiState.FilesSelected -> {
                    uiState.fileNames.forEach { name ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PictureAsPdf, null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(name, style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.CheckCircle, null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp))
                        }
                    }
                }
                else -> {
                    Text(
                        "Select one or more bank statement PDFs to import transactions automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(onClick = onSelectFiles, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.AttachFile, null)
                Spacer(Modifier.width(8.dp))
                Text(if (uiState is ImportUiState.FilesSelected) "Change Files" else "Select PDF(s)")
            }
        }
    }
}

@Composable
private fun DateFilterCard(
    fromDate: Long?,
    toDate: Long?,
    onFromDateSelected: (Long?) -> Unit,
    onToDateSelected: (Long?) -> Unit
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    var expanded by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Date Range Filter", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Hide" else "Optional")
                }
            }

            if (expanded) {
                Text(
                    "Leave empty to import all transactions from the PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(context, { _, y, m, d ->
                                Calendar.getInstance().apply { set(y, m, d, 0, 0, 0) }.also {
                                    onFromDateSelected(it.timeInMillis)
                                }
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (fromDate != null) dateFormat.format(fromDate) else "From Date",
                            style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(context, { _, y, m, d ->
                                Calendar.getInstance().apply { set(y, m, d, 23, 59, 59) }.also {
                                    onToDateSelected(it.timeInMillis)
                                }
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (toDate != null) dateFormat.format(toDate) else "To Date",
                            style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (fromDate != null || toDate != null) {
                    TextButton(onClick = { onFromDateSelected(null); onToDateSelected(null) }) {
                        Text("Clear dates")
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportResultCard(result: com.salarytracker.pro.domain.model.ImportResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Import Complete", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            ResultRow("Transactions found", result.totalParsed.toString())
            ResultRow("Imported", result.inserted.toString())
            if (result.duplicatesSkipped > 0)
                ResultRow("Duplicates skipped", result.duplicatesSkipped.toString())
            if (result.filteredOut > 0)
                ResultRow("Outside date range", result.filteredOut.toString())
            if (result.cyclesGenerated > 0)
                ResultRow("Salary cycles detected", result.cyclesGenerated.toString())
            if (result.parseErrors > 0)
                ResultRow("Parse errors", result.parseErrors.toString())
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(value, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
