package com.salarytracker.pro.viewmodel

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.salarytracker.pro.domain.model.ImportResult
import com.salarytracker.pro.worker.PdfImportWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

sealed class ImportUiState {
    object Idle : ImportUiState()
    data class FilesSelected(val uris: List<Uri>, val fileNames: List<String>) : ImportUiState()
    object Copying : ImportUiState()
    object Queued : ImportUiState()
    data class Success(val result: ImportResult) : ImportUiState()
    data class Error(val message: String) : ImportUiState()
}

@HiltViewModel
class ImportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val workManager: WorkManager
) : ViewModel() {

    companion object {
        private const val TAG = "ImportViewModel"
    }

    private val _uiState = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private val _fromDate = MutableStateFlow<Long?>(null)
    private val _toDate = MutableStateFlow<Long?>(null)
    val fromDate: StateFlow<Long?> = _fromDate.asStateFlow()
    val toDate: StateFlow<Long?> = _toDate.asStateFlow()

    private val _workIds = MutableStateFlow<List<UUID>>(emptyList())

    val workStatuses: StateFlow<List<WorkInfo>> = _workIds.flatMapLatest { ids ->
        if (ids.isEmpty()) flowOf(emptyList())
        else combine(ids.map { id -> workManager.getWorkInfoByIdFlow(id) }) { infos ->
            infos.filterNotNull()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            workStatuses.collect { infos ->
                if (infos.isEmpty()) return@collect
                val allDone = infos.all { it.state.isFinished }
                if (allDone) {
                    val anyFailed = infos.any { it.state == WorkInfo.State.FAILED }
                    if (anyFailed) {
                        val errorMsg = infos
                            .firstOrNull { it.state == WorkInfo.State.FAILED }
                            ?.outputData?.getString(PdfImportWorker.KEY_ERROR)
                            ?: "Import failed"
                        _uiState.value = ImportUiState.Error(errorMsg)
                    } else {
                        val combined = infos.fold(ImportResult()) { acc, info ->
                            val r = PdfImportWorker.importResultFromWorkInfo(info) ?: return@fold acc
                            acc.copy(
                                totalParsed = acc.totalParsed + r.totalParsed,
                                inserted = acc.inserted + r.inserted,
                                duplicatesSkipped = acc.duplicatesSkipped + r.duplicatesSkipped,
                                filteredOut = acc.filteredOut + r.filteredOut,
                                parseErrors = acc.parseErrors + r.parseErrors,
                                cyclesGenerated = acc.cyclesGenerated + r.cyclesGenerated
                            )
                        }
                        _uiState.value = ImportUiState.Success(combined)
                    }
                }
            }
        }
    }

    fun onFilesSelected(uris: List<Uri>) {
        val names = uris.map { uri -> getFileName(context.contentResolver, uri) }
        _uiState.value = ImportUiState.FilesSelected(uris, names)
    }

    fun setFromDate(date: Long?) { _fromDate.value = date }
    fun setToDate(date: Long?) { _toDate.value = date }

    fun startImport() {
        val state = _uiState.value
        if (state !is ImportUiState.FilesSelected || state.uris.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = ImportUiState.Copying
            try {
                val copied = copyPdfsToInternalStorage(state.uris, state.fileNames)
                if (copied.isEmpty()) {
                    _uiState.value = ImportUiState.Error("Failed to copy PDF files")
                    return@launch
                }

                val requests = copied.map { (path, name) ->
                    PdfImportWorker.buildRequest(path, name, _fromDate.value, _toDate.value)
                }
                workManager.enqueue(requests)
                _workIds.value = requests.map { it.id }
                _uiState.value = ImportUiState.Queued
            } catch (e: Exception) {
                Log.e(TAG, "Import failed", e)
                _uiState.value = ImportUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetState() {
        _uiState.value = ImportUiState.Idle
        _workIds.value = emptyList()
        _fromDate.value = null
        _toDate.value = null
    }

    private suspend fun copyPdfsToInternalStorage(
        uris: List<Uri>,
        names: List<String>
    ): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "pdf_imports").also { it.mkdirs() }
        uris.zip(names).mapNotNull { (uri, name) ->
            try {
                val dest = File(dir, "${UUID.randomUUID()}_$name")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                dest.absolutePath to name
            } catch (e: Exception) {
                Log.e(TAG, "Failed to copy $name", e)
                null
            }
        }
    }

    private fun getFileName(resolver: ContentResolver, uri: Uri): String {
        var name = "statement.pdf"
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && idx >= 0) {
                name = cursor.getString(idx)
            }
        }
        return name
    }
}
