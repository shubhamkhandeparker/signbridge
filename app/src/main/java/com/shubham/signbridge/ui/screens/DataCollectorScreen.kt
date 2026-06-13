package com.shubham.signbridge.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.shubham.signbridge.ml.HandLandmarkerHelper
import com.shubham.signbridge.ml.LandmarkLogger
import java.util.concurrent.Executors
import androidx.compose.foundation.lazy.items

@OptIn(ExperimentalPermissionsApi::class)
@SuppressLint("UnsafeOptInUsageError")
@Composable
fun DataCollectorScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val helper = remember { HandLandmarkerHelper(context) }
    val logger = remember { LandmarkLogger(context) }

    var currentLabel by remember { mutableStateOf("A") }
    var count by remember { mutableStateOf(0) }
    var latestLandmarks by remember { mutableStateOf<List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>?>(null) }

    val labels = ('A'..'Z').map { it.toString() }

    if (!cameraPermission.status.isGranted) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = { cameraPermission.launchPermissionRequest() }) {
                Text("Grant Camera Permission")
            }
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    val provider = future.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val analyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    analyzer.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                        val bitmap = imageProxy.toBitmap()
                        val mpImage = BitmapImageBuilder(bitmap).build()
                        val result = helper.detect(mpImage)
                        latestLandmarks = if (result.landmarks().isNotEmpty())
                            result.landmarks()[0] else null
                        imageProxy.close()
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        analyzer
                    )
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            }
        )

        Column(
            Modifier.align(Alignment.BottomCenter).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Label: $currentLabel   |   Saved: $count",
                color = Color.White,
                fontSize = 20.sp
            )
            Spacer(Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow {
                items(labels) { label ->
                    Button(
                        onClick = { currentLabel = label; count = 0 },
                        modifier = Modifier.padding(4.dp)
                    ) { Text(label) }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    latestLandmarks?.let {
                        logger.log(currentLabel, it)
                        count++
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("📸 Capture sample ($currentLabel)", fontSize = 18.sp)
            }
        }
    }
}