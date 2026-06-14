package com.salarytracker.pro.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.salarytracker.pro.security.CryptoManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cryptoManager: CryptoManager
) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val securePrefs = EncryptedSharedPreferences.create(
        context,
        "secure_auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private val PIN_SET = booleanPreferencesKey("pin_set")
        private val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val AUTO_LOCK_ENABLED = booleanPreferencesKey("auto_lock_enabled")
        private val AUTO_LOCK_TIMEOUT = intPreferencesKey("auto_lock_timeout_seconds")
        private val LOCK_ON_MINIMIZE = booleanPreferencesKey("lock_on_minimize")
        private val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        private val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        private val BACKUP_ENABLED = booleanPreferencesKey("backup_enabled")
        private const val HASHED_PIN_KEY = "hashed_pin"
        private const val BACKUP_PASSWORD_KEY = "backup_password"

        // Bank import & salary cycle preferences
        private val SALARY_DAY = intPreferencesKey("salary_day")
        private val CYCLE_MODE_ENABLED = booleanPreferencesKey("cycle_mode_enabled")
        private val MIN_SALARY_AMOUNT = floatPreferencesKey("min_salary_amount")
        private val SALARY_DETECTION_AUTO = booleanPreferencesKey("salary_detection_auto")
    }

    val isPinSet: Flow<Boolean> = context.dataStore.data.map { it[PIN_SET] ?: false }

    // Bank import & salary cycle flows
    val salaryDay: Flow<Int> = context.dataStore.data.map { it[SALARY_DAY] ?: 30 }
    val isCycleModeEnabled: Flow<Boolean> = context.dataStore.data.map { it[CYCLE_MODE_ENABLED] ?: false }
    val minSalaryAmount: Flow<Float> = context.dataStore.data.map { it[MIN_SALARY_AMOUNT] ?: 10_000f }
    val isSalaryDetectionAuto: Flow<Boolean> = context.dataStore.data.map { it[SALARY_DETECTION_AUTO] ?: true }
    val isBiometricEnabled: Flow<Boolean> = context.dataStore.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val themeMode: Flow<String> = context.dataStore.data.map { it[THEME_MODE] ?: "system" }
    val isAutoLockEnabled: Flow<Boolean> = context.dataStore.data.map { it[AUTO_LOCK_ENABLED] ?: true }
    val autoLockTimeout: Flow<Int> = context.dataStore.data.map { it[AUTO_LOCK_TIMEOUT] ?: 60 }
    val isLockOnMinimize: Flow<Boolean> = context.dataStore.data.map { it[LOCK_ON_MINIMIZE] ?: false }
    val currencySymbol: Flow<String> = context.dataStore.data.map { it[CURRENCY_SYMBOL] ?: "₹" }
    val isNotificationEnabled: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATION_ENABLED] ?: true }
    val isBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[BACKUP_ENABLED] ?: false }

    suspend fun setPin(pin: String) {
        val hashedPin = cryptoManager.hashPin(pin)
        securePrefs.edit().putString(HASHED_PIN_KEY, hashedPin).apply()
        context.dataStore.edit { it[PIN_SET] = true }
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = securePrefs.getString(HASHED_PIN_KEY, null) ?: return false
        return cryptoManager.verifyPin(pin, storedHash)
    }

    suspend fun clearPin() {
        securePrefs.edit().remove(HASHED_PIN_KEY).apply()
        context.dataStore.edit { it[PIN_SET] = false }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[THEME_MODE] = mode }
    }

    suspend fun setAutoLock(enabled: Boolean, timeoutSeconds: Int = 60) {
        context.dataStore.edit {
            it[AUTO_LOCK_ENABLED] = enabled
            it[AUTO_LOCK_TIMEOUT] = timeoutSeconds
        }
    }

    suspend fun setLockOnMinimize(enabled: Boolean) {
        context.dataStore.edit { it[LOCK_ON_MINIMIZE] = enabled }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { it[CURRENCY_SYMBOL] = symbol }
    }

    suspend fun setNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATION_ENABLED] = enabled }
    }

    fun setBackupPassword(password: String) {
        val hashed = cryptoManager.hashPin(password)
        securePrefs.edit().putString(BACKUP_PASSWORD_KEY, hashed).apply()
    }

    fun verifyBackupPassword(password: String): Boolean {
        val stored = securePrefs.getString(BACKUP_PASSWORD_KEY, null) ?: return false
        return cryptoManager.verifyPin(password, stored)
    }

    suspend fun setSalaryDay(day: Int) {
        context.dataStore.edit { it[SALARY_DAY] = day.coerceIn(1, 31) }
    }

    suspend fun setCycleModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[CYCLE_MODE_ENABLED] = enabled }
    }

    suspend fun setMinSalaryAmount(amount: Float) {
        context.dataStore.edit { it[MIN_SALARY_AMOUNT] = amount }
    }

    suspend fun setSalaryDetectionAuto(auto: Boolean) {
        context.dataStore.edit { it[SALARY_DETECTION_AUTO] = auto }
    }
}
