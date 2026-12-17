package com.pocketfix.app.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketfix.app.ml.MarkingCategory
import com.pocketfix.app.ui.scanner.components.CameraPreview
import com.pocketfix.app.ui.scanner.components.DetectionOverlay
import com.pocketfix.app.ui.scanner.components.ResultBottomSheet

@Composable
fun ScannerScreen(
    modifier: Modifier = Modifier,
    viewModel: ScannerViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (hasCameraPermission) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                torchEnabled = uiState.isTorchEnabled,
                onVisionFrameResult = viewModel::onVisionFrameResult
            )

            if (uiState.showBoundingBoxes && uiState.detections.isNotEmpty()) {
                DetectionOverlay(
                    detections = uiState.detections,
                    selectedDetection = uiState.selectedDetection,
                    onSelectDetection = viewModel::inspectDetection,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top controls bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.68f)
                ) {
                    val modeText = when {
                        uiState.isScanningPaused -> "PAUSED"
                        uiState.usingMockDetector -> "OFFLINE OCR + SIM BOXES"
                        else -> "OFFLINE OCR + LITE-RT"
                    }
                    Text(
                        text = modeText,
                        color = if (uiState.isScanningPaused)
                            MaterialTheme.colorScheme.secondary
                        else
                            MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(onClick = viewModel::toggleBoundingBoxes) {
                        Icon(
                            imageVector = if (uiState.showBoundingBoxes)
                                Icons.Default.CropFree
                            else
                                Icons.Default.HideSource,
                            contentDescription = "Toggle bounding boxes"
                        )
                    }
                    FilledTonalIconButton(onClick = viewModel::togglePause) {
                        Icon(
                            imageVector = if (uiState.isScanningPaused)
                                Icons.Default.PlayArrow
                            else
                                Icons.Default.Pause,
                            contentDescription = "Pause or resume scan"
                        )
                    }
                    FilledTonalIconButton(onClick = viewModel::toggleTorch) {
                        Icon(
                            imageVector = if (uiState.isTorchEnabled)
                                Icons.Default.FlashOn
                            else
                                Icons.Default.FlashOff,
                            contentDescription = "Toggle flashlight"
                        )
                    }
                }
            }

            // Bottom strip: detected components + OCR markings
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .background(Color.Black.copy(alpha = 0.76f))
                    .padding(16.dp)
            ) {
                if (uiState.detections.isNotEmpty()) {
                    Text(
                        text = "Detected components (tap for guide):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(
                            items = uiState.detections,
                            key = { index, det -> "${index}_${det.label}_${det.normalizedBox.left}" }
                        ) { _, det ->
                            FilterChip(
                                selected = uiState.selectedDetection == det,
                                onClick = { viewModel.inspectDetection(det) },
                                label = {
                                    Text("${det.label} (${(det.confidence * 100).toInt()}%)")
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = if (uiState.detectedMarkings.isEmpty())
                        "Point camera at component markings or PCB silk-screen…"
                    else
                        "OCR markings (tap for guide):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(
                        items = uiState.detectedMarkings,
                        key = { index, marking -> "${index}_${marking.text}" }
                    ) { _, marking ->
                        AssistChip(
                            onClick = { viewModel.inspectMarking(marking) },
                            label = {
                                Text(
                                    text = if (marking.categoryHint == MarkingCategory.RAW)
                                        marking.text
                                    else
                                        "${marking.text} · ${marking.categoryHint.label}"
                                )
                            }
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Camera permission is required to scan components offline.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Grant Camera Permission")
                }
            }
        }

        val activeGuide = uiState.activeGuide
        if (activeGuide != null) {
            ResultBottomSheet(
                scannedQuery = uiState.selectedQuery.orEmpty(),
                guide = activeGuide,
                onDismiss = viewModel::dismissGuide
            )
        }
    }
}
