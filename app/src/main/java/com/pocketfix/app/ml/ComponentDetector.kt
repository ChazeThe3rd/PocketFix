package com.pocketfix.app.ml

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.Rot90Op
import org.tensorflow.lite.task.core.BaseOptions
import org.tensorflow.lite.task.vision.detector.ObjectDetector

interface ComponentObjectDetector {
    fun detect(bitmap: Bitmap, rotationDegrees: Int): List<ComponentDetection>
    fun close()
}

class LiteRtComponentDetector(
    context: Context,
    modelAssetName: String = DEFAULT_MODEL_ASSET,
    scoreThreshold: Float = 0.45f,
    maxResults: Int = 6,
    numThreads: Int = 2
) : ComponentObjectDetector {

    private var detector: ObjectDetector? = null
    private var isReady: Boolean = false

    init {
        if (assetExists(context, modelAssetName)) {
            try {
                val baseOptions = BaseOptions.builder()
                    .setNumThreads(numThreads)
                    .build()

                val options = ObjectDetector.ObjectDetectorOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setScoreThreshold(scoreThreshold)
                    .setMaxResults(maxResults)
                    .build()

                detector = ObjectDetector.createFromFileAndOptions(context, modelAssetName, options)
                isReady = true
            } catch (_: Exception) {
                detector = null
                isReady = false
            }
        }
    }

    override fun detect(bitmap: Bitmap, rotationDegrees: Int): List<ComponentDetection> {
        val activeDetector = detector ?: return emptyList()
        if (!isReady) return emptyList()

        val quarterTurns = ((rotationDegrees / 90) % 4 + 4) % 4
        val imageProcessor = ImageProcessor.Builder()
            .apply {
                if (quarterTurns != 0) {
                    add(Rot90Op(-quarterTurns))
                }
            }
            .build()

        val tensorImage = imageProcessor.process(TensorImage.fromBitmap(bitmap))
        val results = activeDetector.detect(tensorImage)

        val uprightWidth = tensorImage.width.toFloat().coerceAtLeast(1f)
        val uprightHeight = tensorImage.height.toFloat().coerceAtLeast(1f)

        return results.mapNotNull { detection ->
            val topCategory = detection.categories.maxByOrNull { it.score } ?: return@mapNotNull null
            val label = topCategory.label.ifBlank {
                topCategory.displayName.ifBlank { "Component" }
            }
            val box = detection.boundingBox

            ComponentDetection(
                label = label,
                confidence = topCategory.score,
                normalizedBox = Rect(
                    left = (box.left / uprightWidth).coerceIn(0f, 1f),
                    top = (box.top / uprightHeight).coerceIn(0f, 1f),
                    right = (box.right / uprightWidth).coerceIn(0f, 1f),
                    bottom = (box.bottom / uprightHeight).coerceIn(0f, 1f)
                ),
                isMock = false
            )
        }
    }

    override fun close() {
        detector?.close()
        detector = null
        isReady = false
    }

    private fun assetExists(context: Context, fileName: String): Boolean {
        return try {
            context.assets.list("")?.contains(fileName) == true
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        const val DEFAULT_MODEL_ASSET = "components_detector.tflite"
    }
}
