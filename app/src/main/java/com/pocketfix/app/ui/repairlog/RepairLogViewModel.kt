package com.pocketfix.app.ui.repairlog

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketfix.app.PocketFixApp
import com.pocketfix.app.data.local.entity.RepairLogEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class RepairLogEditorState(
    val editingId: Long? = null,
    val deviceName: String = "",
    val problemSummary: String = "",
    val screwAndWireNotes: String = "",
    val beforePhotoPath: String? = null,
    val afterPhotoPath: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class RepairLogViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PocketFixApp
    private val repository = app.repairLogRepository
    private val photoStorage = app.photoStorageManager

    val logs: StateFlow<List<RepairLogEntity>> = repository.observeLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _editorState = MutableStateFlow(RepairLogEditorState())
    val editorState: StateFlow<RepairLogEditorState> = _editorState.asStateFlow()

    fun startNewEntry() {
        _editorState.value = RepairLogEditorState()
    }

    fun loadEntryForEdit(logId: Long) {
        viewModelScope.launch {
            val existing = repository.getLog(logId) ?: return@launch
            _editorState.value = RepairLogEditorState(
                editingId = existing.id,
                deviceName = existing.deviceName,
                problemSummary = existing.problemSummary,
                screwAndWireNotes = existing.screwAndWireNotes,
                beforePhotoPath = existing.beforePhotoPath,
                afterPhotoPath = existing.afterPhotoPath
            )
        }
    }

    fun updateDeviceName(value: String) {
        _editorState.update { it.copy(deviceName = value, errorMessage = null) }
    }

    fun updateProblemSummary(value: String) {
        _editorState.update { it.copy(problemSummary = value) }
    }

    fun updateScrewAndWireNotes(value: String) {
        _editorState.update { it.copy(screwAndWireNotes = value) }
    }

    fun prepareCameraCapture(isBeforePhoto: Boolean): Pair<File, Uri> {
        return photoStorage.createTempCameraUri(if (isBeforePhoto) "before" else "after")
    }

    fun onCameraResult(capturedFile: File, isBeforePhoto: Boolean, success: Boolean) {
        if (!success) {
            if (capturedFile.exists()) capturedFile.delete()
            return
        }
        viewModelScope.launch {
            val prefix = if (isBeforePhoto) "before" else "after"
            val savedPath = photoStorage.finalizeCapturedFile(capturedFile, prefix) ?: return@launch
            _editorState.update { state ->
                if (isBeforePhoto) {
                    photoStorage.deletePhotoIfExists(state.beforePhotoPath)
                    state.copy(beforePhotoPath = savedPath)
                } else {
                    photoStorage.deletePhotoIfExists(state.afterPhotoPath)
                    state.copy(afterPhotoPath = savedPath)
                }
            }
        }
    }

    fun onGalleryImagePicked(uri: Uri?, isBeforePhoto: Boolean) {
        if (uri == null) return
        viewModelScope.launch {
            val prefix = if (isBeforePhoto) "before" else "after"
            val savedPath = photoStorage.importFromUri(uri, prefix) ?: return@launch
            _editorState.update { state ->
                if (isBeforePhoto) {
                    photoStorage.deletePhotoIfExists(state.beforePhotoPath)
                    state.copy(beforePhotoPath = savedPath)
                } else {
                    photoStorage.deletePhotoIfExists(state.afterPhotoPath)
                    state.copy(afterPhotoPath = savedPath)
                }
            }
        }
    }

    fun removePhoto(isBeforePhoto: Boolean) {
        val current = _editorState.value
        if (isBeforePhoto) {
            photoStorage.deletePhotoIfExists(current.beforePhotoPath)
            _editorState.update { it.copy(beforePhotoPath = null) }
        } else {
            photoStorage.deletePhotoIfExists(current.afterPhotoPath)
            _editorState.update { it.copy(afterPhotoPath = null) }
        }
    }

    fun saveEntry(onSaved: () -> Unit) {
        val state = _editorState.value
        if (state.deviceName.isBlank()) {
            _editorState.update { it.copy(errorMessage = "Please enter a device or board name.") }
            return
        }
        viewModelScope.launch {
            _editorState.update { it.copy(isSaving = true, errorMessage = null) }
            repository.saveLog(
                existingId = state.editingId,
                deviceName = state.deviceName,
                problemSummary = state.problemSummary,
                screwAndWireNotes = state.screwAndWireNotes,
                beforePhotoPath = state.beforePhotoPath,
                afterPhotoPath = state.afterPhotoPath
            )
            _editorState.update { it.copy(isSaving = false) }
            onSaved()
        }
    }

    fun deleteLog(log: RepairLogEntity) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }
}
