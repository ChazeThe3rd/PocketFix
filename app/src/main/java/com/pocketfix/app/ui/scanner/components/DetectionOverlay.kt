package com.pocketfix.app.ui.scanner.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketfix.app.ml.ComponentDetection
import com.pocketfix.app.ui.theme.CircuitCyan
import com.pocketfix.app.ui.theme.WarningAmber

@Composable
fun DetectionOverlay(
    detections: List<ComponentDetection>,
    selectedDetection: ComponentDetection?,
    onSelectDetection: (ComponentDetection) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(detections) {
                detectTapGestures { tapOffset ->
                    val width = size.width.toFloat()
                    val height = size.height.toFloat()

                    val tapped = detections.lastOrNull { det ->
                        val left = det.normalizedBox.left * width
                        val top = det.normalizedBox.top * height
                        val right = det.normalizedBox.right * width
                        val bottom = det.normalizedBox.bottom * height
                        tapOffset.x in left..right && tapOffset.y in top..bottom
                    }
                    if (tapped != null) {
                        onSelectDetection(tapped)
                    }
                }
            }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        for (detection in detections) {
            val isSelected = selectedDetection?.label == detection.label &&
                selectedDetection.normalizedBox == detection.normalizedBox

            val boxColor = when {
                isSelected -> Color(0xFF4ADE80)
                detection.isMock -> WarningAmber
                else -> CircuitCyan
            }

            val left = detection.normalizedBox.left * canvasWidth
            val top = detection.normalizedBox.top * canvasHeight
            val right = detection.normalizedBox.right * canvasWidth
            val bottom = detection.normalizedBox.bottom * canvasHeight
            val boxWidth = (right - left).coerceAtLeast(12f)
            val boxHeight = (bottom - top).coerceAtLeast(12f)

            drawRoundRect(
                color = boxColor,
                topLeft = Offset(left, top),
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                style = Stroke(width = if (isSelected) 3.5.dp.toPx() else 2.5.dp.toPx())
            )

            val percent = (detection.confidence * 100).toInt()
            val badgeText = if (detection.isMock) {
                "SIM · ${detection.label} $percent%"
            } else {
                "${detection.label} $percent%"
            }

            val measured = textMeasurer.measure(
                text = badgeText,
                style = TextStyle(
                    color = Color(0xFF090D12),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            val padH = 6.dp.toPx()
            val padV = 3.dp.toPx()
            val pillWidth = measured.size.width + padH * 2
            val pillHeight = measured.size.height + padV * 2
            val pillTop = (top - pillHeight - 4.dp.toPx()).coerceAtLeast(4.dp.toPx())
            val pillLeft = left.coerceIn(4.dp.toPx(), (canvasWidth - pillWidth - 4.dp.toPx()).coerceAtLeast(4.dp.toPx()))

            drawRoundRect(
                color = boxColor,
                topLeft = Offset(pillLeft, pillTop),
                size = Size(pillWidth, pillHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            drawText(
                textLayoutResult = measured,
                topLeft = Offset(pillLeft + padH, pillTop + padV)
            )
        }
    }
}
