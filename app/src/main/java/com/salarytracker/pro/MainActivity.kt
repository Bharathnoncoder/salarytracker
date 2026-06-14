package com.salarytracker.pro

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.salarytracker.pro.data.preferences.AppPreferences
import com.salarytracker.pro.security.RootDetector
import com.salarytracker.pro.ui.navigation.SalaryTrackerNavGraph
import com.salarytracker.pro.ui.theme.SalaryTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appPreferences: AppPreferences

    @Inject
    lateinit var rootDetector: RootDetector

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (BuildConfig.ENABLE_SCREENSHOT_PROTECTION) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }

        setContent {
            val themeMode by appPreferences.themeMode.collectAsStateWithLifecycle(initialValue = "system")

            SalaryTrackerTheme(themeMode = themeMode) {
                SalaryTrackerNavGraph(
                    isRooted = BuildConfig.ENABLE_ROOT_DETECTION && rootDetector.isRooted()
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Lock on minimize is handled via AppPreferences setting
    }
}
