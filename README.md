<h1 align="center">Flux Calculator</h1>

<p align="center">Calculate, convert units and plot functions on Android.</p>

<p align="center">
  <a href="https://github.com/jackson177/FluxCalculator/releases/download/v2.2.6/FluxCalculator.apk"><strong>Download the APK</strong></a> ·
  <a href="https://github.com/jackson177/FluxCalculator/releases/tag/v2.2.6">Release notes and checksum</a> ·
  <a href="https://github.com/jackson177/FluxCalculator/issues">Report an issue</a>
</p>

## New in 2.2.6

Numbers now show thousands separators as you type. [See 1,000,000 on the calculator](docs/screenshots/millions.jpg). History, Quick Calc, the widget and conversions use the same grouping. Copied answers keep plain digits for pasting into other apps.

## Keypad and history

Press a key to see it expand, then release it to let the keypad settle back. The answer gives a small bounce when you press equals. In the bottom bar, the selected icon fills as the sliding pill reaches it.

Star a calculation in **History** to reveal the **All** and **Pinned** filters. Long-press a calculation to give it a label, tap it to reuse the answer, or swipe it away to delete it.

## Screenshots

| Scientific | Graph | History |
| :---: | :---: | :---: |
| ![Scientific keypad](docs/screenshots/scientific.jpg) | ![Graph controls and plotted function](docs/screenshots/graph.jpg) | ![Pinned and recent calculations](docs/screenshots/history.jpg) |

Captured on an Android 14 emulator using example calculations.

## Features

- **Basic and scientific** support live answers, memory, inverse functions and degree or radian modes.
- **Convert** handles common units and currency. Check the displayed source and date before using a cached or sample rate.
- **Graph** supports multiple curves, pinch zoom, tracing and intersections. Angles use radians.
- **Ask math** can handle arithmetic and linear equations locally. Optional online providers require your own API key. Requests sent to a provider may incur charges.
- **Appearance** includes customizable key shapes, spacing, motion, colors and font choices.

## Install and build

Android 8.0 or newer · `com.flux.calc` · version code 18

Install the APK from Releases. Android requires a matching signing certificate to update an existing installation.

The app uses native Java and Android Canvas. The [build workflow](.github/workflows/build.yml) runs the Java checks and UI audit, builds and signs the APK, then exercises it on Android 14 for main branch builds. Builds without signing secrets use a temporary debug key.

For a local release, install JDK 17 or 21 and Android SDK Platform 35 with Build Tools 35. Set `ANDROID_HOME`, supply your private signing configuration and run `bash build-release.sh`. Keep the keystore and signing properties out of Git.

## Credits

See [launcher artwork provenance](ICON-PROVENANCE.md), [Material icon notices](NOTICE-MATERIAL-ICONS.txt) and the [icon license](LICENSE-MATERIAL-ICONS.txt).
