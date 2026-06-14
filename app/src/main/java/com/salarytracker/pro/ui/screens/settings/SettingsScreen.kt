package com.salarytracker.pro.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    val isAutoLockEnabled by viewModel.isAutoLockEnabled.collectAsStateWithLifecycle()
    val isNotificationEnabled by viewModel.isNotificationEnabled.collectAsStateWithLifecycle()
    val currencySymbol by viewModel.currencySymbol.collectAsStateWithLifecycle()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(vertical = 8.dp)) {

            item { SettingsSectionHeader("Appearance") }
            item {
                SettingsClickItem(
                    icon = Icons.Filled.Palette,
                    title = "Theme",
                    subtitle = themeMode.replaceFirstChar { it.titlecase() },
                    onClick = { showThemeDialog = true }
                )
            }

            item { SettingsSectionHeader("Security") }
            item {
                SettingsToggleItem(
                    icon = Icons.Filled.Fingerprint,
                    title = "Biometric Authentication",
                    subtitle = "Use fingerprint or face to unlock",
                    checked = isBiometricEnabled,
                    onCheckedChange = viewModel::setBiometricEnabled
                )
            }
            item {
                SettingsToggleItem(
                    icon = Icons.Filled.Lock,
                    title = "Auto Lock",
                    subtitle = "Lock app after inactivity",
                    checked = isAutoLockEnabled,
                    onCheckedChange = viewModel::setAutoLock
                )
            }
            item {
                SettingsClickItem(
                    icon = Icons.Filled.Password,
                    title = "Change PIN",
                    subtitle = "Update your security PIN",
                    onClick = { showChangePinDialog = true }
                )
            }

            item { SettingsSectionHeader("Notifications") }
            item {
                SettingsToggleItem(
                    icon = Icons.Filled.Notifications,
                    title = "Notifications",
                    subtitle = "Salary, EMI, and savings reminders",
                    checked = isNotificationEnabled,
                    onCheckedChange = viewModel::setNotificationEnabled
                )
            }

            item { SettingsSectionHeader("Data") }
            item {
                SettingsClickItem(
                    icon = Icons.Filled.Backup,
                    title = "Backup & Restore",
                    subtitle = "Export or import encrypted backup",
                    onClick = { showBackupDialog = true }
                )
            }
            item {
                SettingsClickItem(
                    icon = Icons.Filled.DeleteForever,
                    title = "Clear All Data",
                    subtitle = "Permanently delete all financial records",
                    onClick = { viewModel.showClearDataConfirmation() },
                    isDestructive = true
                )
            }

            item { SettingsSectionHeader("About") }
            item {
                SettingsInfoItem(
                    icon = Icons.Filled.Info,
                    title = "Version",
                    subtitle = "1.0.0"
                )
            }
            item {
                SettingsInfoItem(
                    icon = Icons.Filled.Security,
                    title = "Security",
                    subtitle = "AES-256 encrypted, offline-only"
                )
            }
            item {
                SettingsInfoItem(
                    icon = Icons.Filled.PrivacyTip,
                    title = "Privacy",
                    subtitle = "No data collection, no analytics"
                )
            }
        }
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = themeMode,
            onThemeSelected = { viewModel.setThemeMode(it); showThemeDialog = false },
            onDismiss = { showThemeDialog = false }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector, title: String, subtitle: String,
    checked: Boolean, onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) }
    )
}

@Composable
private fun SettingsClickItem(
    icon: ImageVector, title: String, subtitle: String,
    onClick: () -> Unit, isDestructive: Boolean = false
) {
    ListItem(
        headlineContent = { Text(title, color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Icon(icon, null, tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) },
        trailingContent = { Icon(Icons.Filled.ChevronRight, null) },
        modifier = Modifier.let { if (!isDestructive) it else it }
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun SettingsInfoItem(icon: ImageVector, title: String, subtitle: String) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
    )
}

@Composable
private fun ThemeSelectionDialog(currentTheme: String, onThemeSelected: (String) -> Unit, onDismiss: () -> Unit) {
    val themes = listOf("system" to "System Default", "light" to "Light", "dark" to "Dark", "amoled" to "AMOLED Black")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Theme") },
        text = {
            Column {
                themes.forEach { (key, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = currentTheme == key, onClick = { onThemeSelected(key) })
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
