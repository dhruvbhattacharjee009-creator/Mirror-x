package ai.mirrorx.app

import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mediapipe.framework.image.BitmapImageBuilder
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun LiveMirrorCamera() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionGranted by remember { mutableStateOf(
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    ) }
    var cameraRequested by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Camera is off") }
    var landmarkCount by remember { mutableIntStateOf(0) }
    var landmarkPoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var inferenceMs by remember { mutableLongStateOf(0L) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        cameraRequested = granted
        status = if (granted) "Preparing private camera session…" else "Camera permission was not granted"
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF0C0D10)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeader("MIRROR ROOM / 01", "Your live workspace.", "A private space to explore styling ideas in real time.")
        if (!permissionGranted || !cameraRequested) {
            Box(
                Modifier.fillMaxWidth().weight(1f).background(Color(0xFF17191E), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.CameraAlt, null, tint = Color(0xFFC9A978), modifier = Modifier.size(36.dp))
                    Text("THE MIRROR ROOM", color = Color(0xFFC9A978), fontSize = 9.sp, letterSpacing = 2.sp)
                    Text("Your camera stays off until you begin.", color = Color(0xFFF1EEE8), fontSize = 14.sp)
                    Text("Landmark processing runs on this device.", color = Color(0xFF9699A1), fontSize = 10.sp)
                    Button(
                        onClick = {
                            if (permissionGranted) cameraRequested = true
                            else permissionLauncher.launch(android.Manifest.permission.CAMERA)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC9A978), contentColor = Color(0xFF0C0D10)),
                        shape = RoundedCornerShape(3.dp)
                    ) {
                        Text(if (permissionGranted) "OPEN CAMERA" else "ALLOW CAMERA", fontSize = 9.sp, letterSpacing = 1.2.sp)
                    }
                }
            }
        } else {
            val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                Canvas(Modifier.fillMaxSize()) {
                    val points = landmarkPoints
                    if (points.isNotEmpty()) {
                        val faceOutline = listOf(10, 338, 297, 332, 284, 251, 389, 356, 454, 323, 361, 288, 397, 365, 379, 378, 400, 377, 152, 148, 176, 149, 150, 136, 172, 58, 132, 93, 234, 127, 162, 21, 54, 103, 67, 109, 10)
                        val leftEye = listOf(33, 160, 158, 133, 153, 144, 33)
                        val rightEye = listOf(362, 385, 387, 263, 373, 380, 362)
                        val lips = listOf(61, 146, 91, 181, 84, 17, 314, 405, 321, 375, 291)
                        fun connect(indices: List<Int>) {
                            indices.zipWithNext().forEach { (from, to) ->
                                if (from in points.indices && to in points.indices) {
                                    val a = points[from]
                                    val b = points[to]
                                    drawLine(
                                        color = Color(0xFFD8BE91).copy(alpha = 0.78f),
                                        start = Offset(a.first * size.width, a.second * size.height),
                                        end = Offset(b.first * size.width, b.second * size.height),
                                        strokeWidth = 1.25.dp.toPx()
                                    )
                                }
                            }
                        }
                        connect(faceOutline)
                        connect(leftEye)
                        connect(rightEye)
                        connect(lips)
                        points.forEach { (x, y) ->
                            drawCircle(
                                color = Color(0xFFF4E8D2).copy(alpha = 0.9f),
                                radius = 1.35.dp.toPx(),
                                center = Offset(x * size.width, y * size.height)
                            )
                        }
                    }
                }
            }
            Text(status, color = Color(0xFFF1EEE8), fontSize = 11.sp)
            Text(
                if (landmarkCount > 0) "$landmarkCount landmarks · ${inferenceMs}ms inference"
                else "Waiting for a face in frame",
                color = Color(0xFFC9A978), fontSize = 10.sp
            )
            OutlinedButton(
                onClick = { cameraRequested = false; status = "Camera is off"; landmarkCount = 0; landmarkPoints = emptyList() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(3.dp)
            ) { Text("END SESSION", color = Color(0xFFC9A978), fontSize = 9.sp, letterSpacing = 1.2.sp) }

            DisposableEffect(previewView, lifecycleOwner) {
                val mainHandler = Handler(Looper.getMainLooper())
                val executor = Executors.newSingleThreadExecutor()
                val inFlight = AtomicBoolean(false)
                var cameraProvider: ProcessCameraProvider? = null
                val engine = try {
                    FaceLandmarkerEngine(context, object : FaceLandmarkerEngine.Listener {
                        override fun onLandmarks(points: List<Pair<Float, Float>>, timestampMs: Long) {
                            mainHandler.post {
                                landmarkPoints = points
                                landmarkCount = points.size
                                inferenceMs = SystemClock.uptimeMillis() - timestampMs
                                status = if (points.isNotEmpty()) "LANDMARK TRACKING ACTIVE" else "FACE NOT IN FRAME"
                            }
                        }
                        override fun onError(message: String) {
                            mainHandler.post { landmarkPoints = emptyList(); status = "Tracking paused: $message" }
                        }
                        override fun onFrameComplete() { inFlight.set(false) }
                    })
                } catch (error: Exception) {
                    mainHandler.post { status = "Model unavailable: ${error.message ?: "initialisation failed"}" }
                    null
                }

                if (engine != null) {
                    val future = ProcessCameraProvider.getInstance(context)
                    future.addListener({
                        try {
                            val provider = future.get()
                            cameraProvider = provider
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setTargetResolution(android.util.Size(480, 640))
                                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            analysis.setAnalyzer(executor) { proxy: ImageProxy ->
                                if (!inFlight.compareAndSet(false, true)) {
                                    proxy.close()
                                    return@setAnalyzer
                                }
                                try {
                                    val source = proxy.toRgbaBitmap()
                                    val transform = Matrix().apply {
                                        postRotate(proxy.imageInfo.rotationDegrees.toFloat())
                                        postScale(-1f, 1f)
                                    }
                                    val oriented = Bitmap.createBitmap(source, 0, 0, source.width, source.height, transform, true)
                                    if (oriented !== source) source.recycle()
                                    val mpImage = BitmapImageBuilder(oriented).build()
                                    engine.processFrame(mpImage, SystemClock.uptimeMillis())
                                } catch (error: Exception) {
                                    inFlight.set(false)
                                    mainHandler.post { status = "Frame processing paused: ${error.message ?: "camera error"}" }
                                } finally {
                                    proxy.close()
                                }
                            }
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
                            mainHandler.post { status = "LIVE SESSION · ON-DEVICE" }
                        } catch (error: Exception) {
                            mainHandler.post { status = "Camera unavailable: ${error.message ?: "could not start"}" }
                        }
                    }, ContextCompat.getMainExecutor(context))
                }

                onDispose {
                    cameraProvider?.unbindAll()
                    engine?.close()
                    executor.shutdown()
                }
            }
        }
        val reportShape = remember(landmarkPoints) {
            val p = landmarkPoints
            if (p.size > 454) {
                val faceWidth = kotlin.math.abs(p[454].first - p[234].first)
                val faceHeight = kotlin.math.abs(p[152].second - p[10].second)
                val jawWidth = kotlin.math.abs(p[397].first - p[172].first)
                val foreheadWidth = kotlin.math.abs(p[284].first - p[54].first)
                StyleEngine.faceShapeHint(faceWidth, faceHeight, jawWidth, foreheadWidth)
            } else FaceShapeHint.UNKNOWN
        }
        PersonalStyleReport(faceShapeHint = reportShape, scanAvailable = landmarkCount > 0)

        Text("PRIVATE SESSION  /  FRAMES PROCESSED LOCALLY", color = Color(0xFF9699A1), fontSize = 8.sp, letterSpacing = 1.3.sp)
    }
}


/** Converts CameraX RGBA_8888 analysis frames without relying on an optional extension. */
private fun ImageProxy.toRgbaBitmap(): Bitmap {
    val plane = planes.first()
    val buffer = plane.buffer.duplicate()
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val pixels = IntArray(width * height)
    val rowStride = plane.rowStride
    val pixelStride = plane.pixelStride

    for (y in 0 until height) {
        for (x in 0 until width) {
            val offset = y * rowStride + x * pixelStride
            val red = bytes[offset].toInt() and 0xFF
            val green = bytes[offset + 1].toInt() and 0xFF
            val blue = bytes[offset + 2].toInt() and 0xFF
            val alpha = if (pixelStride >= 4) bytes[offset + 3].toInt() and 0xFF else 0xFF
            pixels[y * width + x] = android.graphics.Color.argb(alpha, red, green, blue)
        }
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}
