package com.pocketfix.app.ml

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import kotlin.math.sin

class MockComponentDetector : ComponentObjectDetector {

    private var frameCounter = 0

    private val sampleTargets = listOf(
        Triple("Electrolytic Capacitor", 0.88f, Rect(0.20f, 0.28f, 0.48f, 0.52f)),
        Triple("IC / Controller Chip", 0.82f, Rect(0.50f, 0.34f, 0.80f, 0.60f)),
        Triple("Axial Resistor", 0.76f, Rect(0.26f, 0.58f, 0.56f, 0.70f))
    )

    override fun detect(bitmap: Bitmap, rotationDegrees: Int): List<ComponentDetection> {
        frameCounter++
        val primaryIndex = (frameCounter / 4) % sampleTargets.size
        val secondaryIndex = (primaryIndex + 1) % sampleTargets.size
        val jitter = (sin(frameCounter * 0.4) * 0.015).toFloat()

        return listOf(primaryIndex, secondaryIndex).map { idx ->
            val (label, baseConf, rect) = sampleTargets[idx]
            ComponentDetection(
                label = label,
                confidence = (baseConf + jitter).coerceIn(0.60f, 0.96f),
                normalizedBox = Rect(
                    left = (rect.left + jitter).coerceIn(0.02f, 0.85f),
                    top = (rect.top - jitter).coerceIn(0.05f, 0.85f),
                    right = (rect.right + jitter).coerceIn(0.15f, 0.98f),
                    bottom = (rect.bottom - jitter).coerceIn(0.15f, 0.95f)
                ),
                isMock = true
            )
        }
    }

    override fun close() = Unit
}
