package com.salarytracker.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salarytracker.pro.data.preferences.AppPreferences
import com.salarytracker.pro.security.BiometricAuthManager
import com.salarytracker.pro.security.BiometricStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val appPreferences: AppPreferences,
    private val biometricAuthManager: BiometricAuthManager
) : ViewModel() {

    // null = still loading from DataStore; false = not set; true = set
    val isPinSet: StateFlow<Boolean?> = appPreferences.isPinSet
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isBiometricEnabled: StateFlow<Boolean> = appPreferences.isBiometricEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val biometricStatus: BiometricStatus get() = biometricAuthManager.isBiometricAvailable()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _pinAttempts = MutableStateFlow(0)
    private val maxAttempts = 5

    fun verifyPin(pin: String) {
        if (appPreferences.verifyPin(pin)) {
            _pinAttempts.value = 0
            _authState.value = AuthState.Authenticated
        } else {
            val attempts = _pinAttempts.value + 1
            _pinAttempts.value = attempts
            if (attempts >= maxAttempts) {
                _authState.value = AuthState.LockedOut
            } else {
                _authState.value = AuthState.WrongPin(maxAttempts - attempts)
            }
        }
    }

    fun setPin(pin: String, confirmPin: String): Boolean {
        if (pin != confirmPin || pin.length < 4) return false
        viewModelScope.launch {
            withContext(NonCancellable) { appPreferences.setPin(pin) }
        }
        return true
    }

    fun onBiometricSuccess() {
        _authState.value = AuthState.Authenticated
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { appPreferences.setBiometricEnabled(enabled) }
    }

    fun resetAuth() {
        _authState.value = AuthState.Unauthenticated
        _pinAttempts.value = 0
    }
}

sealed class AuthState {
    object Unauthenticated : AuthState()
    object Authenticated : AuthState()
    data class WrongPin(val remainingAttempts: Int) : AuthState()
    object LockedOut : AuthState()
}
