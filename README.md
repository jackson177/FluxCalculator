<p align="center">
  <img src="docs/icon.svg" width="128" alt="Flux Calculator app icon">
</p>

<h1 align="center">Flux Calculator</h1>

<p align="center">Calculate, convert units and plot functions on Android.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0 or newer">
  <img src="https://img.shields.io/badge/Version-2.2.6-0A8063?style=flat-square" alt="Version 2.2.6">
  <img src="https://img.shields.io/badge/Native-Java-455A64?style=flat-square" alt="Native Java">
</p>

<p align="center">
  <a href="https://github.com/jackson177/FluxCalculator/releases/download/v2.2.6/FluxCalculator.apk"><img src="https://img.shields.io/badge/Download-Flux%20Calculator%202.2.6-0A8063?style=for-the-badge&logo=android&logoColor=white" alt="Download Flux Calculator 2.2.6"></a>
</p>

<p align="center">
  <a href="https://github.com/jackson177/FluxCalculator/releases/tag/v2.2.6">Release notes and checksum</a> ·
  <a href="https://github.com/jackson177/FluxCalculator/issues">Report an issue</a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> ·
  <a href="#features">Features</a> ·
  <a href="#install-and-build">Install</a> ·
  <a href="#credits">Credits</a>
</p>

## Screenshots

<table>
  <tr>
    <td align="center" valign="top" width="25%">
      <a href="docs/screenshots/millions.png"><img src="docs/screenshots/millions.png" width="200" alt="Basic screen in Flux Calculator"></a><br>
      <strong>Basic</strong><br>
      <sub>Large numbers are grouped as you type.</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <a href="docs/screenshots/scientific.png"><img src="docs/screenshots/scientific.png" width="200" alt="Scientific screen in Flux Calculator"></a><br>
      <strong>Scientific</strong><br>
      <sub>Functions, memory and degree or radian modes.</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <a href="docs/screenshots/graph.png"><img src="docs/screenshots/graph.png" width="200" alt="Graph screen in Flux Calculator"></a><br>
      <strong>Graph</strong><br>
      <sub>Plot, trace and find intersections.</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <a href="docs/screenshots/history.png"><img src="docs/screenshots/history.png" width="200" alt="History screen in Flux Calculator"></a><br>
      <strong>History</strong><br>
      <sub>Pin, label and reuse calculations.</sub>
    </td>
  </tr>
</table>

Captured on an Android 14 emulator using example calculations.

## Features

<table>
  <tr>
    <td width="50%" valign="top"><strong>🧮 Basic and scientific</strong><br>Live answers, memory, inverse functions and degree or radian modes.</td>
    <td width="50%" valign="top"><strong>🔁 Convert</strong><br>Common units and currency. Check the displayed source and date before using a cached or sample rate.</td>
  </tr>
  <tr>
    <td width="50%" valign="top"><strong>📈 Graph</strong><br>Multiple curves, pinch zoom, tracing and intersections. Angles use radians.</td>
    <td width="50%" valign="top"><strong>✨ Ask math</strong><br>Arithmetic and linear equations locally. Optional online providers need your own API key and may charge.</td>
  </tr>
  <tr>
    <td width="50%" valign="top"><strong>🕘 History</strong><br>Star to pin, long-press to label, tap to reuse or swipe to delete.</td>
    <td width="50%" valign="top"><strong>🎨 Appearance</strong><br>Key shapes, spacing, motion, colors and font choices.</td>
  </tr>
</table>

<details>
<summary><strong>New in 2.2.6 and keypad tips</strong></summary>

Numbers now show thousands separators as you type. [See 1,000,000 on the calculator](docs/screenshots/millions.png). History, Quick Calc, the widget and conversions use the same grouping. Copied answers keep plain digits for pasting into other apps.

Press a key to see it expand, then release it to let the keypad settle back. The answer gives a small bounce when you press equals. In the bottom bar, the selected icon fills as the sliding pill reaches it.

Star a calculation in **History** to reveal the **All** and **Pinned** filters. Long-press a calculation to give it a label, tap it to reuse the answer, or swipe it away to delete it.

</details>

## Install and build

Android 8.0 or newer · `com.flux.calc` · version code 18

Install the APK from Releases. Android requires a matching signing certificate to update an existing installation.

The app uses native Java and Android Canvas. The [build workflow](.github/workflows/build.yml) runs the Java checks and UI audit, builds and signs the APK, then exercises it on Android 14 for main branch builds. Builds without signing secrets use a temporary debug key.

For a local release, install JDK 17 or 21 and Android SDK Platform 35 with Build Tools 35. Set `ANDROID_HOME`, supply your private signing configuration and run `bash build-release.sh`. Keep the keystore and signing properties out of Git.

## Credits

See [launcher artwork provenance](ICON-PROVENANCE.md), [Material icon notices](NOTICE-MATERIAL-ICONS.txt) and the [icon license](LICENSE-MATERIAL-ICONS.txt).
