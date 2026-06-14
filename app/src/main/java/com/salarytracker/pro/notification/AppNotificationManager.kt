package com.salarytracker.pro.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.salarytracker.pro.MainActivity
import com.salarytracker.pro.domain.model.ImportResult
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_REMINDERS = "reminders"
        const val CHANNEL_ALERTS = "alerts"
        const val NOTIFICATION_EMI_DUE = 1001
        const val NOTIFICATION_SALARY_CREDIT = 1002
        const val NOTIFICATION_SAVINGS_GOAL = 1003
        const val NOTIFICATION_BUDGET_ALERT = 1004
        const val NOTIFICATION_IMPORT_COMPLETE = 1005
    }

    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS, "Reminders", NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Salary, EMI, and savings reminders" }

        val alertsChannel = NotificationChannel(
            CHANNEL_ALERTS, "Alerts", NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Budget warnings and important alerts" }

        notificationManager.createNotificationChannels(listOf(remindersChannel, alertsChannel))
    }

    private fun buildIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    fun showEmiDueReminder(loanName: String, amount: Double, daysUntilDue: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("EMI Due Reminder")
            .setContentText("$loanName EMI of ₹${"%.0f".format(amount)} due in $daysUntilDue days")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildIntent())
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_EMI_DUE, notification)
    }

    fun showBudgetAlert(category: String, usagePercent: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Budget Alert")
            .setContentText("$category budget is at $usagePercent%. Consider reducing spending.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(buildIntent())
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_BUDGET_ALERT, notification)
    }

    fun showSavingsGoalReminder(goalName: String, progressPercent: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Savings Goal Update")
            .setContentText("You're $progressPercent% towards your '$goalName' goal!")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(buildIntent())
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_SAVINGS_GOAL, notification)
    }

    fun showImportCompleteNotification(result: ImportResult) {
        val cycleText = if (result.cyclesGenerated > 0)
            " ${result.cyclesGenerated} salary cycle(s) detected." else ""
        val dupText = if (result.duplicatesSkipped > 0)
            " ${result.duplicatesSkipped} duplicate(s) skipped." else ""
        val text = "Imported ${result.inserted} transactions.$dupText$cycleText"

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Import Complete")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildIntent())
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_IMPORT_COMPLETE, notification)
    }
}
