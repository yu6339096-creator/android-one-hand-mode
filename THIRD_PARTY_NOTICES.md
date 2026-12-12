# Third-party notices

TouchEngine, Copyright (C) 2026 yu6339096-creator, is licensed under the
GNU Affero General Public License v3.0. See [LICENSE](LICENSE).

The components below are the work of others and remain under their own terms.

## UI detection model

| | |
| --- | --- |
| Files | `app/src/main/assets/yolo/ui-detector-fp32.tflite` (640×640)<br>`app/src/main/assets/yolo/ui-detector-fp32-960.tflite` (960×960) |
| Original | `best.pt` from [yasirfaizahmed/android_ui_detection_yolov8](https://huggingface.co/yasirfaizahmed/android_ui_detection_yolov8) |
| Original SHA-256 | `3f39b0d64832801072ac099ba370afe113aea32a360d4de8e24960b017b6d782` |
| Author | yasirfaizahmed |
| Base model | [Ultralytics YOLOv8](https://github.com/ultralytics/ultralytics) (`yolov8n.pt`) |
| Changes | Converted to TensorFlow Lite (FP32) at two input sizes on 2026-06-01. The weights were not retrained. |

The sources state different licenses for this model:

- The model page on Hugging Face says **Apache-2.0**.
- The metadata inside the model file, written by the Ultralytics software, says
  **AGPL-3.0** (<https://ultralytics.com/license>).

This project follows the stricter one, AGPL-3.0.

## Open-source libraries

| Component | License |
| --- | --- |
| [TensorFlow Lite](https://github.com/tensorflow/tensorflow) (runtime, GPU API, GPU delegate plugin) | Apache-2.0 |
| [AndroidX](https://github.com/androidx/androidx), including Jetpack Compose and Material 3 | Apache-2.0 |
| [Kotlin](https://github.com/JetBrains/kotlin) standard library and [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Apache-2.0 |

The text of the Apache License 2.0 is available at
<https://www.apache.org/licenses/LICENSE-2.0>.

## Proprietary component

Google ML Kit (`text-recognition-chinese`, `object-detection`) is **not** open
source. It is downloaded by Gradle at build time, is included in the released
APK, and is governed by the [ML Kit Terms of Service](https://developers.google.com/ml-kit/terms).
It is not covered by this project's AGPL-3.0 license, and its source code is not
in this repository.
