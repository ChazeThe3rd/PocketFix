package com.pocketfix.app.ml

import androidx.compose.ui.geometry.Rect

data class ComponentDetection(
    val label: String,
    val confidence: Float,
    val normalizedBox: Rect,
    val isMock: Boolean = false
)
