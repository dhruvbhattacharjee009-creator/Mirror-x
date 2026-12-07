# MIRROR AI intelligence roadmap

## Track A — styling intelligence
1. Build a transparent recommendation layer from curated hairstyle and outfit knowledge.
2. Accept user-selected hair texture, length, maintenance preference, budget, occasion, climate and style vibe.
3. Treat face-shape estimates as approximate hints, never as attractiveness scores or judgments.
4. Add feedback such as "save", "not my style", and "show similar" to tune ranking locally.
5. Add optional cloud-language adapter later; never ship API secrets in the APK.

## Track B — perception
- Integrate MediaPipe Face Landmarker for landmarks and head pose.
- Keep processing on-device; use landmarks transiently.
- Do not identify people, infer sensitive attributes, or upload face images by default.
- Add camera permission rationale and visible camera-on state.

## Training reality
The initial engine is deterministic software, not a newly trained neural network. A small on-device ranker can later be calibrated from explicit user feedback. Foundation-model training is out of scope for a free Android-only workflow.
