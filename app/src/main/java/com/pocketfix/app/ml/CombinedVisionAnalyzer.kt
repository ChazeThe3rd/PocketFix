package com.pocketfix.app.ml

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.pocketfix.app.util.ComponentTextParser

data class VisionFrameResult(
    val markings: List<DetectedMarking>,
    val detections: List<ComponentDetection>
)

class CombinedVisionAnalyzer(
    private val objectDetector: ComponentObjectDetector,
    private val onResult: (VisionFrameResult) -> Unit,
    private val throttleMs: Long = 500L
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var lastAnalyzedTimestamp = 0L

    override fun analyze(imageProxy: ImageProxy) {
        val now = System.currentTimeMillis()
        if (now - lastAnalyzedTimestamp < throttleMs) {
            imageProxy.close()
            return
        }
        lastAnalyzedTimestamp = now

        val rotation = imageProxy.imageInfo.rotationDegrees

        // The analysis stream is RGBA_8888 (see CameraPreview), which ML Kit's
        // fromMediaImage() does not accept, so convert once to an upright Bitmap
        // and feed that bitmap to BOTH OCR and the object detector.
        val uprightBitmap: Bitmap? = runCatching {
            val rawBitmap = imageProxy.toBitmap()
            if (rotation != 0) {
                val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
            } else {
                rawBitmap
            }
        }.getOrNull()

        // Done with the camera buffer as soon as we have our own bitmap copy
        imageProxy.close()

        if (uprightBitmap == null) return

        val detections = runCatching {
            objectDetector.detect(uprightBitmap, rotationDegrees = 0)
        }.getOrDefault(emptyList())

        recognizer.process(InputImage.fromBitmap(uprightBitmap, 0))
            .addOnSuccessListener { visionText ->
                val lines = visionText.textBlocks.flatMap { block ->
                    block.lines.map { it.text }
                }
                val markings = ComponentTextParser.extractMarkings(lines)
                onResult(VisionFrameResult(markings = markings, detections = detections))
            }
            .addOnFailureListener {
                onResult(VisionFrameResult(markings = emptyList(), detections = detections))
            }
    }

    fun close() {
        recognizer.close()
        objectDetector.close()
    }
}
