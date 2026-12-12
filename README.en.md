# TouchEngine

[中文](README.md) ｜ [日本語](README.ja.md) ｜ **English**

**Phone too big for one hand? Push a joystick with your thumb and tap what you can’t reach.**

TouchEngine is a one-handed control app for Android. It doesn't shrink or shift the screen. Instead, it puts a floating joystick next to your thumb: push in a direction and the selection box jumps that way, then let go and tap once to tap the selected item.

<p align="center">
  <img src="docs/images/demo-joystick.gif" height="440" alt="Animation: pushing the joystick moves the selection box step by step to the search button at the top, then one tap presses it">
  &nbsp;&nbsp;
  <img src="docs/images/demo-real.gif" height="440" alt="Phone recording: the joystick selects icons at the top, then an item, and one tap opens it">
</p>
<p align="center"><sub>Left: illustrative animation · Right: v50 recorded on a real phone</sub></p>

<p align="center">
  <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50"><b>⬇ Download test build v50 (APK, about 163 MB)</b></a><br>
  <sub>Android 7.0 or later · <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases">All releases</a></sub>
</p>

> [!NOTE]
> This is a test build. It is tested mainly on the Redmi K70 Ultra and may not work perfectly on other phones.

## Features

- **The screen stays as it is.** Nothing is shrunk or pulled down, unlike the one-handed modes built into most phones.
- **It doesn't rely only on what apps report.** Accessibility data, image recognition and text recognition are combined to find what you can tap.
- **Fewer redundant targets.** An icon and the label below it become one target, so you need fewer pushes.
- **Illustrated guides.** Step-by-step pictures in the app, in English, Japanese and Chinese.
- **Adjustable.** Change the joystick's size and opacity, and the selection box's color and thickness.

## How to use it

<p align="center">
  <img src="docs/images/usage-en.png" width="640" alt="Four illustrated steps: drag to select; let go, then tap once; hold at the edge to scroll; with nothing selected, tap once for Back or twice for Home">
</p>

| Action | Result |
| --- | --- |
| Flick briefly | Move the selection one step |
| Hold in a direction | Keep moving, faster and faster |
| Let go, then tap within 6 seconds | Tap the selected item |
| Keep holding once you reach the screen edge | Scroll or flip the page |
| Tap once with nothing selected | Back |
| Tap twice with nothing selected | Home screen |
| Hold for about half a second, then drag | Move the joystick |

## Install

1. [Download the APK](https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50) on your phone and install it. The test build appears on your home screen as **“TouchEngine 流畅度验证”**.
2. Open the app and follow the illustrated guide to turn on the accessibility service.
3. Return to the app and turn on the main service switch on Home. The joystick appears.

**Is the accessibility switch greyed out?** Some phones running Android 13 or later restrict apps installed from an APK. Open this app's “App info” page in the system settings, choose “Allow restricted settings” from the top-right menu, then try again. The guide in the app shows this with pictures.

## Privacy

- The app needs the accessibility permission to read on-screen controls, capture the screen and tap for you.
- Image recognition (YOLO) and text recognition (OCR) run on the phone. The app's own code does not upload screen content.
- The APK includes network and other permissions that come from third-party components. One of them, Google ML Kit, may send usage and performance statistics to Google. See [ML Kit's data disclosure](https://developers.google.com/ml-kit/android-data-disclosure).

## How it works

1. **Recognize:** accessibility nodes, YOLO detection of interface elements and ML Kit text recognition are used together.
2. **Merge:** duplicates are removed, and an icon and text that belong to the same button are combined.
3. **Navigate:** targets are linked into a navigation mesh. The direction and strength of your push decide the next target.
4. **Act:** once you confirm, the accessibility service performs the tap or scroll.

Diagrams (in Japanese): [system architecture](docs/architecture/system-architecture.png) · [navigation mesh construction](docs/architecture/navigation-mesh-construction.png) · [navigation algorithm](docs/architecture/contagion-navigation-flow.png) · [continuous navigation states](docs/architecture/continuous-navigation-state-machine.png)

## Build it yourself

1. Clone this repository and open its root folder in Android Studio.
2. Wait for the Gradle sync to finish. The first sync needs an internet connection; you don't need to install Gradle separately.
3. Connect a phone and run `app`.

The recognition models are included in `app/src/main/assets/yolo/`, so there is nothing else to download.

## Feedback

Found a problem or have an idea? Please open an [issue](https://github.com/yu6339096-creator/android-one-hand-mode/issues) with your phone model, Android version and the app where it happened. Hide any personal information before uploading screenshots.

## License and credits

This project is licensed under [AGPL-3.0](LICENSE). You are free to use, modify and share it. If you distribute a modified version or offer it as a network service, you must publish its source code under the same license.

The interface detection model is [android_ui_detection_yolov8](https://huggingface.co/yasirfaizahmed/android_ui_detection_yolov8) by yasirfaizahmed, trained from [Ultralytics YOLOv8](https://github.com/ultralytics/ultralytics). This project only converted its format. Many thanks to the author for sharing it.

Google ML Kit, used for text recognition, is not open source and has its own terms. See the [third-party notices](THIRD_PARTY_NOTICES.md).
