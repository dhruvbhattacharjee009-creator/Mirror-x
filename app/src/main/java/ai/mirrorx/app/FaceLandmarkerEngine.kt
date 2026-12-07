package ai.mirrorx.app

import android.content.Context
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import java.util.concurrent.atomic.AtomicReference

/**
 * Small on-device adapter around Google's pretrained MediaPipe Face Landmarker.
 *
 * The model file "face_landmarker.task" must be bundled in app/src/main/assets.
 * Frames and landmark results stay in process memory; this class does not upload or persist them.
 */
class FaceLandmarkerEngine(
    context: Context,
    private val listener: Listener
) : AutoCloseable {

    private val landmarker: FaceLandmarker
    private val pendingImage = AtomicReference<MPImage?>(null)

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(MODEL_ASSET)
            .build()

        val options = FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumFaces(1)
            .setOutputFaceBlendshapes(false)
            .setOutputFacialTransformationMatrixes(false)
            .setResultListener { result: FaceLandmarkerResult, inputImage: MPImage ->
                val landmarks = result.faceLandmarks().firstOrNull().orEmpty()
                val normalizedPoints = landmarks.map { point -> point.x() to point.y() }
                inputImage.close()
                pendingImage.compareAndSet(inputImage, null)
                listener.onLandmarks(normalizedPoints, result.timestampMs())
                listener.onFrameComplete()
            }
            .setErrorListener { error: RuntimeException ->
                pendingImage.getAndSet(null)?.close()
                listener.onError(error.message ?: "Face tracking could not continue.")
                listener.onFrameComplete()
            }
            .build()

        landmarker = FaceLandmarker.createFromOptions(context, options)
    }

    /** Submit an already-oriented frame from the camera analysis pipeline. */
    fun processFrame(image: MPImage, timestampMs: Long) {
        pendingImage.set(image)
        try {
            landmarker.detectAsync(image, timestampMs)
        } catch (error: RuntimeException) {
            pendingImage.compareAndSet(image, null)
            image.close()
            throw error
        }
    }

    override fun close() {
        pendingImage.getAndSet(null)?.close()
        landmarker.close()
    }

    interface Listener {
        fun onLandmarks(points: List<Pair<Float, Float>>, timestampMs: Long)
        fun onError(message: String)
        fun onFrameComplete()
    }

    companion object {
        const val MODEL_ASSET = "face_landmarker.task"
    }
}
