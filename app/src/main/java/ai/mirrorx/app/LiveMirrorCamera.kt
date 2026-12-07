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
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().weight(1f))
            Text(status, color = Color(0xFFF1EEE8), fontSize = 11.sp)
            Text(
                if (landmarkCount > 0) "$landmarkCount landmarks · ${inferenceMs}ms inference"
                else "Waiting for a face in frame",
                color = Color(0xFFC9A978), fontSize = 10.sp
            )
            OutlinedButton(
                onClick = { cameraRequested = false; status = "Camera is off"; landmarkCount = 0 },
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
                        override fun onLandmarks(pointCount: Int, timestampMs: Long) {
                            mainHandler.post {
                                landmarkCount = pointCount
                                inferenceMs = SystemClock.uptimeMillis() - timestampMs
                                status = if (pointCount > 0) "LANDMARK TRACKING ACTIVE" else "FACE NOT IN FRAME"
                            }
                        }
                        override fun onError(message: String) {
                            mainHandler.post { status = "Tracking paused: $message" }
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
