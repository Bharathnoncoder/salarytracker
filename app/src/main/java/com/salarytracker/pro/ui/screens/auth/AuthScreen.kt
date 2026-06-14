package com.salarytracker.pro.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.security.BiometricStatus
import com.salarytracker.pro.viewmodel.AuthState
import com.salarytracker.pro.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    onSetupPin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val isPinSet by viewModel.isPinSet.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) onAuthenticated()
    }

    // null = DataStore still loading; wait before deciding navigation
    LaunchedEffect(isPinSet) {
        if (isPinSet == false) onSetupPin()
    }

    if (isPinSet == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.AccountBalance,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Salary Tracker Pro",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Your secure financial companion",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(48.dp))

        PinEntryPad(
            onPinEntered = { pin -> viewModel.verifyPin(pin) },
            errorMessage = when (val state = authState) {
                is AuthState.WrongPin -> "Incorrect PIN. ${state.remainingAttempts} attempts remaining."
                is AuthState.LockedOut -> "Too many failed attempts."
                else -> null
            }
        )

        if (isBiometricEnabled && viewModel.biometricStatus == BiometricStatus.AVAILABLE) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = { /* Biometric handled in Activity context via side effect */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Fingerprint, null)
                Spacer(Modifier.width(8.dp))
                Text("Use Biometric")
            }
        }
    }
}

@Composable
fun PinEntryPad(
    onPinEntered: (String) -> Unit,
    errorMessage: String? = null,
    pinLength: Int = 6
) {
    var pin by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            repeat(pinLength) { index ->
                Surface(
                    modifier = Modifier.size(16.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (index < pin.length) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                ) {}
            }
        }

        errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
        }

        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "⌫")
        )

        keys.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.size(72.dp))
                    } else {
                        FilledTonalButton(
                            onClick = {
                                when (key) {
                                    "⌫" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                    else -> {
                                        if (pin.length < pinLength) {
                                            pin += key
                                            if (pin.length == pinLength) {
                                                onPinEntered(pin)
                                                pin = ""
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(72.dp),
                            shape = RoundedCornerShape(36.dp)
                        ) {
                            Text(key, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
