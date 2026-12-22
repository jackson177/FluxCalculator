# Flux Calculator 2.1.3 — native Android release

Package: com.flux.calc. Android 8.0+ (API 26), target 35. No WebView or external runtime libraries. Native Java + Android Canvas. This is a port of the supplied HTML mockup.

## Build a signed release
1. Install JDK 17, Android SDK Platform 35 and Android Build Tools 35.0.0.
2. Extract the separate **FluxCalc-Signing.zip** next to this README, so `fluxcalc-release.p12` and `signing.properties` are at the project root.
3. Set ANDROID_HOME (or ANDROID_SDK_ROOT) and put the JDK bin directory on PATH.
4. Run `./build-release.sh` (Linux/macOS, bash; requires zip). The script compiles resources and Java code, creates DEX, aligns, signs and verifies the APK. Output: `build/FluxCalculator-2.1.3.apk`.
5. Alternatively open the Gradle project in Android Studio using Gradle 8.9 / AGP 8.7.3 and set the Android SDK path. Run `gradle assembleRelease`. The standalone SDK script is the verified build route.

Keep the signing archive private and backed up. Its properties file contains the keystore password and alias. Future updates must use the same package ID and signing key, with a higher version code. Never publish the signing archive.

## Features and notes
Basic/scientific calculator with a recursive descent parser; degree/radian, inverse functions, memory, live preview, swipe-delete, history. Convert length, weight, temperature, data and currency (live Exchange Rate API, jsDelivr backup, saved rates and built-in samples). Graph uses radians and supports panning and pinch/wheel zoom. Ask math uses native voice recognition, photo picker and camera intent, user-selected provider, user key, editable model and local arithmetic/linear equation fallback. Results are persisted in History. API keys are encrypted using Android Keystore AES/GCM and sent to the selected provider only; the key approach is for personal use only. Provider fees and model availability depend on the user's account. No API key is bundled.

Native typeface replaces the web font. Navigation icons use the official AndroidX Material Icons rounded and outlined vectors (Apache 2.0) for Calculate, ReceiptLong, AutoAwesome and MoreVert; these are the corresponding Material icons, not the exact variable-font Material Symbols glyphs. The edge glow uses an animated contour glow; it is not copied from OxygenOS. Photo capture and speech recognition depend on installed Android apps. Native controls reproduce the layout and palette but are not pixel-identical to the HTML. Live APIs are not integration-tested here; Android device/emulator UI testing was unavailable.

## Parser tests
From the root: `mkdir -p build/tests && javac -d build/tests app/src/main/java/com/flux/calc/{MathEngine,Converter,LinearEquation,AdvancedMath,GraphMath,ExpressionOps,KeypadConfig,AvatarCrop}.java tests/*.java && java -cp build/tests MathEngineTest && java -cp build/tests CalculationAudit && java -cp build/tests AdvancedAudit && java -cp build/tests com.flux.calc.EditorAudit && java -cp build/tests com.flux.calc.AvatarCropAudit`.

## 1.1 changes
- Fixed standard decimal display for ordinary numbers, including 12 × 20 = 240, without unnecessary exponential notation; applied globally and to older numeric history items.
- Draw bottom navigation through the transparent Android system gesture-bar inset, with system contrast enforcement and divider disabled.
- Replace hand-drawn nav icons with official Material icon vector pairs, animated together with the active indicator.
- Same release key and application ID as 1.0.

## 1.2 changes
- Independent accessible tab controls: 300 ms symmetric indicator and icon reveal, rapid taps start from the current progress, haptic on selection.
- Arbitrary-precision decimal-based arithmetic (40-digit arithmetic context), exact factorials up to 500, precision-preserving chained/memory results, undefined-domain checks, contextual arithmetic percentages, and offline linear equation solving using coefficient algebra rather than guessing from sample values. Scientific transcendental functions use normal floating-point approximations; no calculator can guarantee exact arbitrary real-valued functions.
- Decimal SI storage units (KB, MB, GB) and separately labeled binary IEC units (KiB, MiB, GiB). Exact standard length/weight factors and decimal temperature/cross-currency formulas. Currency figures are only as accurate/current as the rate feed.
- Profile avatar: tap to select an image, change initials, or remove the photo. Photo stored locally and center cropped; API 28+ image decoding handles orientation.
- Long-press the result to copy it.
- Launcher icon reconstructed from the supplied icon pack without changing the original artwork or gradients. See ICON-PROVENANCE.md.
- 34 original regression checks and 743 new audit checks passed, including randomized arithmetic, scientific, invalid domains, equations, and every available unit/rate pair's round trip. Device-specific UI and actual live rate/AI API calls remain untested in this environment.

## 1.3 — advanced and appearance update
- Menu → Appearance: Material You system wallpaper colors (Android 12+), custom hex/preset accent, connected/floating navigation, three key shapes (connected, rounded, pills), selectable haptic intensity, and optional animated result transitions. Themes Auto/Dark/AMOLED/Light remain available. Custom accent uses light/dark tonal blending for contrast.
- Scientific → Advanced math: exact rational fractions, coefficient-based linear/quadratic equations (including complex quadratic roots), matrices up to 8 × 8 (add, subtract, multiply, determinant, inverse), numerical derivative at a point, numerical definite integral, and selectable constants. Calculus runs in the background and reports convergence problems; it is numerical rather than a symbolic algebra system. For grouped fractions use parentheses, e.g. (1/3) ÷ (2/9).
- Scientific keypad expands/collapses with an animated transition; Basic/Scientific/Convert/Graph selection pills morph independently. Long-press result copies; down swipe on display opens History; left swipe deletes last character.
- History: pin/unpin entries, pinned section, swipe horizontally to delete individual entries, clear unpinned or all; capped recent history does not evict pinned items.
- Graph: up to four functions, differentiated curves, tap to trace coordinates, optional sampled intersection annotations, reset, pan/pinch/scroll zoom. Sampling runs on a background executor to keep UI responsive. Intersection detection includes sign changes and sampled tangencies and is approximate, so not every possible root is guaranteed. Standard radians in graphs.
- Interactive home-screen calculator widget with independent expression state for each widget, full basic keypad, launch shortcut, wallpaper colors on Android 12+. Menu → Home screen widget → Add, or add via launcher widget picker. Long-press launcher icon for shortcuts to Scientific, Convert, Graph and Advanced math. Widgets require compatible launcher support.
- Original icon, signing identity, profile photo, Ask math settings, conversions, history, all themes and system-navigation transparency preserved.
- 816 automated mathematical checks passed (34 original, 743 calculation audit, 39 advanced). APK compiled and v2/v3 signature verified. No Android device/emulator available to visually verify animations, actual widget placement, or device-specific wallpaper color behavior. Live currency/AI requests remain dependent on network/provider availability.

## 1.4 — expressive UI polish
- Basic/Scientific/Convert/Graph now share a persistent segmented control: selected segment gently expands, neighbors adapt, and corner radii/color morph using a damped spring. Text remains intact instead of being clipped by a reveal. Rapid selection changes continue from the in-progress state.
- Advanced math stays in Scientific (and its existing launcher shortcut), not in Menu. Custom Flux-themed bottom sheet with a tool card grid, rounded input panels, matrix operation chips and highlighted results; no stock list dialog.
- Profile: themed bottom sheet, preview, initials and photo controls. Selection uses Android's privacy-preserving system photo picker (or document picker); the app cannot style the system-owned picker. After selection, the custom circle framing editor starts with the whole image fitted inside the avatar, includes zoom/reposition/reset, and stores an original copy for later adjustments. Images previously center-cropped by older versions must be selected again for their missing areas to be restored.
- The application inherits the system TextView typeface and derives medium weight from it; canvas keypad/navigation/segmented labels share that inherited typeface instead of naming sans-serif-medium. Final font behavior depends on the OS/custom ROM.
- 816 mathematics regression checks passed before this UI-only update; signed v2/v3 APK verified. The custom native MD3 Expressive-inspired sheets/spring are not an exact Material library implementation. Physical-device UI checks remain necessary.

## 2.0 — calculator workspace
- Pull down on the result display or tap the chevron to expand recent/pinned history inside the calculator. Tap a numeric answer to reuse it. Collapse with the chevron or an upward swipe on the result.
- Native expression editing: tap to place the cursor, long-press to select text, use the calculator keys to insert or replace a selection, and tap the keyboard button for native typing. Function-token deletion and selection editing are covered by new pure Java tests.
- Keypad Studio in Settings: live preview, adjustable gap and inner/outer rounding, shapes and operator colors, customizable scientific key order (tap two keys or long-press and drag).
- Converter: searchable unit/currency selectors, locally saved favorite conversion pairs, swap, multiple simultaneous outputs, copy values and currency source/refresh. Long-press a favorite to remove it.
- Dedicated Math Scanner under Ask: live camera guide, gallery fallback, adjustable crop, rotation, editable recognition and solving. Using Recognize or Solve image directly sends only the selected crop to the selected AI provider using the user's configured API key. Without a key, manual transcription and the existing offline arithmetic/linear equation solver remain available. There is no bundled offline OCR model.
- Categorized settings, live appearance preview and expressive animated switches. Existing themes, dynamic colors, avatar customization, advanced math, graph and widget remain.
- Android 26+; uses the same application ID and private release signing certificate as previous versions. All 816 mathematics regression checks and 21 editing/configuration checks pass. Camera, animation, gesture, custom ROM and live network behavior still require physical-device verification. Custom native controls are MD3 Expressive-inspired, not a verbatim Material library implementation.

## 2.0.1 — display and navigation polish
- Centered vector chevrons in a circular history control and the scientific keys toggle; rotate as state changes.
- Added 12dp of separation before the keyboard control, with safe cursor padding inside the expression field. Replaced the keyboard text symbol with a centered vector.
- History active state now uses a genuinely solid receipt silhouette with cutout lines, retaining the same centered animated reveal and pill expansion as other navigation tabs.

## 2.1 — interface polish
- Shared size-aware pill shapes and centered native vector controls; eliminated text-glyph arrows in settings, sheets, converter, favorites, scanner and calculator. Icons retain consistent insets, with semantic descriptions for accessibility.
- Graph controls arranged in two pairs of equal-height pills, with distinct selected states and legible labels. Curves have aligned color dots, fields and clear/remove controls. Curve list scrolls when needed, grid labels are spaced and trace/intersection labels remain inside the plot.
- Matched sheet and scanner navigation controls, improved padding in forms, title space and graph controls, and centered bottom navigation labels.
- Keypad backspace uses a vector icon; scientific rows redistribute height during presses, long key labels fit their keys, and old glow animations are cancelled before a new press.
- Existing features, themes, signing key and data remain compatible. The layout has been reviewed in source; a physical-device visual check remains necessary.

## 2.1.1 — device typography
- App-owned native text and canvas text now resolve directly through Android's default typeface without a named family, themed TextView cache, or derived 500-weight typeface. Emphasis uses the same family rather than selecting a separate font.
- Keypad, navigation, segmented control and graph now respect system font scale within their safe layout bounds.
- Settings → Appearance → Font provides a private local TTF/OTF/TTC import fallback for custom ROMs that do not expose their system UI font to third-party apps; reset to Device font at any time. Font file is used by app-owned text, not the OS-owned keyboard, photo picker or home-screen widget.
- Physical-device verification of the ROM-dependent default is required.

## 2.1.2 — avatar framing
- Profile editor scales the image to the minimum square cover, not a fitted diagonal; drag, pinch and slider zoom remain bounded so no empty edge appears, and preview/export share the same crop.
- Saved zoom and pan are restored on reopening the editor. Existing avatars are automatically regenerated from the local original image where available; if unavailable, reselect the photo to remove previously baked-in gaps.

## 2.1.3 — branding
- Launcher and Android app label: Flux Calculator. Lowercase flux calculator branding in header and widget; Calculator in navigation. Adaptive text sizing keeps the longer header and tab label inside available space. Application package and signing remain unchanged.
