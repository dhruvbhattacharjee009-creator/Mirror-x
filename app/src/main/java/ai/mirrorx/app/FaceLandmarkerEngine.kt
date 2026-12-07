package ai.mirrorx.app

import android.content.Context
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult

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
            .setResultListener { result: FaceLandmarkerResult, _: MPImage ->
                val pointCount = result.faceLandmarks().firstOrNull()?.size ?: 0
                input.close()
                listener.onLandmarks(pointCount, result.timestampMs())
                listener.onFrameComplete()
            }
            .setErrorListener { error: RuntimeException ->
                listener.onError(error.message ?: "Face tracking could not continue.")
                listener.onFrameComplete()
            }
            .build()

        landmarker = FaceLandmarker.createFromOptions(context, options)
    }

    /** Submit an already-oriented frame from the camera analysis pipeline. */
    fun processFrame(image: MPImage, timestampMs: Long) {
        landmarker.detectAsync(image, timestampMs)
    }

    override fun close() {
        landmarker.close()
    }

    interface Listener {
        fun onLandmarks(pointCount: Int, timestampMs: Long)
        fun onError(message: String)
        fun onFrameComplete()
    }

    companion object {
        const val MODEL_ASSET = "face_landmarker.task"
    }
}
