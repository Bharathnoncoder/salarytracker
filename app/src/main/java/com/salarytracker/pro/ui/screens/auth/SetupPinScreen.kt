package com.salarytracker.pro.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.salarytracker.pro.viewmodel.AuthViewModel

@Composable
fun SetupPinScreen(
    onPinSet: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var step by remember { mutableStateOf(SetupStep.ENTER_PIN) }
    var firstPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Lock, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            text = when (step) {
                SetupStep.ENTER_PIN -> "Create a PIN"
                SetupStep.CONFIRM_PIN -> "Confirm your PIN"
            },
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            text = when (step) {
                SetupStep.ENTER_PIN -> "Set a 6-digit PIN to secure your financial data"
                SetupStep.CONFIRM_PIN -> "Enter your PIN again to confirm"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(40.dp))

        PinEntryPad(
            onPinEntered = { pin ->
                when (step) {
                    SetupStep.ENTER_PIN -> {
                        firstPin = pin
                        step = SetupStep.CONFIRM_PIN
                        errorMessage = null
                    }
                    SetupStep.CONFIRM_PIN -> {
                        if (viewModel.setPin(firstPin, pin)) {
                            onPinSet()
                        } else {
                            errorMessage = "PINs do not match. Try again."
                            step = SetupStep.ENTER_PIN
                            firstPin = ""
                        }
                    }
                }
            },
            errorMessage = errorMessage
        )
    }
}

private enum class SetupStep { ENTER_PIN, CONFIRM_PIN }
