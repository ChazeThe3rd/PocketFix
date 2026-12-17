package com.pocketfix.app.ui.scanner

import com.pocketfix.app.data.local.entity.ComponentGuideEntity
import com.pocketfix.app.ml.ComponentDetection
import com.pocketfix.app.ml.DetectedMarking

data class ScannerUiState(
    val detectedMarkings: List<DetectedMarking> = emptyList(),
    val detections: List<ComponentDetection> = emptyList(),
    val usingMockDetector: Boolean = true,
    val showBoundingBoxes: Boolean = true,
    val isTorchEnabled: Boolean = false,
    val isScanningPaused: Boolean = false,
    val selectedQuery: String? = null,
    val activeGuide: ComponentGuideEntity? = null,
    val selectedDetection: ComponentDetection? = null
)
