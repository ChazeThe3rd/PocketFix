package com.pocketfix.app.ui.scanner.components

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pocketfix.app.ml.CombinedVisionAnalyzer
import com.pocketfix.app.ml.ComponentObjectDetector
import com.pocketfix.app.ml.LiteRtComponentDetector
import com.pocketfix.app.ml.MockComponentDetector
import com.pocketfix.app.ml.VisionFrameResult
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    torchEnabled: Boolean,
    onVisionFrameResult: (VisionFrameResult) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }

    val objectDetector: ComponentObjectDetector = remember {
        val realDetector = LiteRtComponentDetector(context)
        // Test whether the real TFLite asset loaded; if not, use the mock analyzer
        val testBitmap = android.graphics.Bitmap.createBitmap(16, 16, android.graphics.Bitmap.Config.ARGB_8888)
        val probe = runCatching { realDetector.detect(testBitmap, 0) }.getOrDefault(emptyList())
        testBitmap.recycle()

        if (probe.isEmpty() && context.assets.list("")?.contains(LiteRtComponentDetector.DEFAULT_MODEL_ASSET) != true) {
            realDetector.close()
            MockComponentDetector()
        } else {
            realDetector
        }
    }

    val visionAnalyzer = remember {
        CombinedVisionAnalyzer(
            objectDetector = objectDetector,
            onResult = onVisionFrameResult
        )
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            visionAnalyzer.close()
            analyzerExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
        update = { view ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = view.surfaceProvider
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                    .also {
                        it.setAnalyzer(analyzerExecutor, visionAnalyzer)
                    }

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                    if (camera.cameraInfo.hasFlashUnit()) {
                        camera.cameraControl.enableTorch(torchEnabled)
                    }
                } catch (_: Exception) {
                    // Camera binding failed
                }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}
