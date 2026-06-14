package com.salarytracker.pro.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.salarytracker.pro.data.repository.LoanRepository
import com.salarytracker.pro.data.repository.SavingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val loanRepo: LoanRepository,
    private val savingsRepo: SavingsRepository,
    private val notificationManager: AppNotificationManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        checkEmiDueDates()
        checkSavingsGoals()
        return Result.success()
    }

    private suspend fun checkEmiDueDates() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val loans = loanRepo.getActiveLoans().first()
        loans.forEach { loan ->
            val daysUntilDue = when {
                loan.dueDate > today -> loan.dueDate - today
                loan.dueDate == today -> 0
                else -> 30 - today + loan.dueDate
            }
            if (daysUntilDue <= 3) {
                notificationManager.showEmiDueReminder(loan.name, loan.emiAmount, daysUntilDue)
            }
        }
    }

    private suspend fun checkSavingsGoals() {
        val goals = savingsRepo.getActiveGoals().first()
        goals.forEach { goal ->
            if (goal.progressPercent > 0 && goal.progressPercent.toInt() % 25 == 0) {
                notificationManager.showSavingsGoalReminder(goal.name, goal.progressPercent.toInt())
            }
        }
    }
}
