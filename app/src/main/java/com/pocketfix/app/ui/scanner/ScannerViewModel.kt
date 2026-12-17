package com.pocketfix.app.ui.scanner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketfix.app.PocketFixApp
import com.pocketfix.app.ml.ComponentDetection
import com.pocketfix.app.ml.DetectedMarking
import com.pocketfix.app.ml.VisionFrameResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as PocketFixApp).knowledgeBaseRepository

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun onVisionFrameResult(result: VisionFrameResult) {
        if (_uiState.value.isScanningPaused) return
        val hasRealDetections = result.detections.any { !it.isMock }
        _uiState.update {
            it.copy(
                detectedMarkings = result.markings,
                detections = result.detections,
                usingMockDetector = result.detections.isEmpty() || !hasRealDetections
            )
        }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchEnabled = !it.isTorchEnabled) }
    }

    fun togglePause() {
        _uiState.update { it.copy(isScanningPaused = !it.isScanningPaused) }
    }

    fun toggleBoundingBoxes() {
        _uiState.update { it.copy(showBoundingBoxes = !it.showBoundingBoxes) }
    }

    fun inspectMarking(marking: DetectedMarking) {
        openGuideForQuery(query = marking.text, detection = null)
    }

    fun inspectDetection(detection: ComponentDetection) {
        openGuideForQuery(query = detection.label, detection = detection)
    }

    fun dismissGuide() {
        _uiState.update {
            it.copy(
                selectedQuery = null,
                activeGuide = null,
                selectedDetection = null
            )
        }
    }

    private fun openGuideForQuery(query: String, detection: ComponentDetection?) {
        viewModelScope.launch {
            val guide = repository.lookupGuide(query)
            _uiState.update {
                it.copy(
                    selectedQuery = query,
                    activeGuide = guide,
                    selectedDetection = detection
                )
            }
        }
    }
}
