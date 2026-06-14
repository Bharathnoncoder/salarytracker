package com.salarytracker.pro.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.salarytracker.pro.domain.model.ImportResult
import com.salarytracker.pro.domain.service.TransactionImportService
import com.salarytracker.pro.notification.AppNotificationManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class PdfImportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val importService: TransactionImportService,
    private val notificationManager: AppNotificationManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val filePath = inputData.getString(KEY_FILE_PATH)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Missing file path"))
        val sourceName = inputData.getString(KEY_SOURCE_NAME) ?: "statement.pdf"
        val fromDate = inputData.getLong(KEY_FROM_DATE, -1L).takeIf { it != -1L }
        val toDate = inputData.getLong(KEY_TO_DATE, -1L).takeIf { it != -1L }

        return try {
            val result = importService.importPdf(filePath, sourceName, fromDate, toDate)
            notificationManager.showImportCompleteNotification(result)
            Result.success(
                workDataOf(
                    KEY_TOTAL_PARSED to result.totalParsed,
                    KEY_INSERTED to result.inserted,
                    KEY_DUPLICATES to result.duplicatesSkipped,
                    KEY_FILTERED to result.filteredOut,
                    KEY_PARSE_ERRORS to result.parseErrors,
                    KEY_CYCLES to result.cyclesGenerated
                )
            )
        } catch (e: Exception) {
            if (runAttemptCount < 1) {
                Result.retry()
            } else {
                Result.failure(workDataOf(KEY_ERROR to (e.message ?: "Unknown error")))
            }
        }
    }

    companion object {
        const val KEY_FILE_PATH = "file_path"
        const val KEY_SOURCE_NAME = "source_name"
        const val KEY_FROM_DATE = "from_date"
        const val KEY_TO_DATE = "to_date"
        const val KEY_TOTAL_PARSED = "total_parsed"
        const val KEY_INSERTED = "inserted"
        const val KEY_DUPLICATES = "duplicates_skipped"
        const val KEY_FILTERED = "filtered_out"
        const val KEY_PARSE_ERRORS = "parse_errors"
        const val KEY_CYCLES = "cycles_generated"
        const val KEY_ERROR = "error"

        fun buildRequest(
            internalFilePath: String,
            sourceName: String,
            fromDate: Long? = null,
            toDate: Long? = null
        ): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<PdfImportWorker>()
                .setInputData(
                    workDataOf(
                        KEY_FILE_PATH to internalFilePath,
                        KEY_SOURCE_NAME to sourceName,
                        KEY_FROM_DATE to (fromDate ?: -1L),
                        KEY_TO_DATE to (toDate ?: -1L)
                    )
                )
                .setConstraints(Constraints.Builder().build())
                .build()

        fun importResultFromWorkInfo(workInfo: androidx.work.WorkInfo): ImportResult? {
            if (workInfo.state != androidx.work.WorkInfo.State.SUCCEEDED) return null
            val data = workInfo.outputData
            return ImportResult(
                totalParsed = data.getInt(KEY_TOTAL_PARSED, 0),
                inserted = data.getInt(KEY_INSERTED, 0),
                duplicatesSkipped = data.getInt(KEY_DUPLICATES, 0),
                filteredOut = data.getInt(KEY_FILTERED, 0),
                parseErrors = data.getInt(KEY_PARSE_ERRORS, 0),
                cyclesGenerated = data.getInt(KEY_CYCLES, 0)
            )
        }
    }
}
