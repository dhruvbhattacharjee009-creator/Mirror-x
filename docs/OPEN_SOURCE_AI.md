# Open-source AI integration

## Selected model

MIRROR AI uses Google's pretrained **MediaPipe Face Landmarker** for optional, on-device landmark tracking. The official Android example is maintained here:

- Sample app: https://github.com/google-ai-edge/mediapipe-samples/tree/main/examples/face_landmarker/android
- Android setup: https://developers.google.com/edge/mediapipe/solutions/setup_android
- Face Landmarker guide: https://developers.google.com/edge/mediapipe/solutions/vision/face_landmarker

The official sample demonstrates CameraX streaming, the 478-point landmark output, CPU/GPU delegates, and model verification. MIRROR AI's implementation is intentionally being adapted to its smaller Compose app rather than copying the full demo application.

## Current integration boundary

- `FaceLandmarkerEngine.kt` wraps the pretrained model in LIVE_STREAM mode.
- The expected model asset is `app/src/main/assets/face_landmarker.task`.
- Camera frames must be passed in by the camera pipeline; this class does not open the camera itself.
- Results are reduced to a landmark count/timestamp callback. No facial image or landmark data is uploaded or saved.
- The current UI studios use the local deterministic `StyleEngine`; they are not represented as a trained generative AI model.

## Next integration tasks

1. Add the official model-download/verification step, pinning a known model revision and SHA-256 before packaging.
2. Connect CameraX ImageAnalysis to the engine using KEEP_ONLY_LATEST backpressure and a single background executor.
3. Add explicit camera permission/start/stop controls and close the landmarker with the screen lifecycle.
4. Draw a restrained landmark overlay and show inference timing; keep CPU as the low-memory fallback.
5. Only after tracking is stable, prototype hairstyle overlays. Landmark tracking alone does not generate realistic hairstyles.

## Device budget

The target device class is entry-level Android with limited memory. The initial pipeline should process one face, avoid retaining frames, skip stale frames, and keep cloud calls optional. No face photos are uploaded by default.

## Attribution

The integration follows the public Google AI Edge MediaPipe Android sample and API documentation. Review the upstream repository's Apache-2.0 license and model-specific terms before redistributing model assets.
