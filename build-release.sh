#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK" ]]; then echo 'Set ANDROID_HOME to an SDK with platform 35 and build-tools 35.0.0.' >&2; exit 1; fi
BT="$SDK/build-tools/35.0.0"; JAR="$SDK/platforms/android-35/android.jar"
mkdir -p build/native/{classes,dex}
"$BT/aapt2" compile --dir app/src/main/res -o build/native/resources.zip
sed 's/<manifest /<manifest package="com.flux.calc" android:versionCode="11" android:versionName="2.1.3" /' app/src/main/AndroidManifest.xml > build/native/AndroidManifest.xml
"$BT/aapt2" link -I "$JAR" --manifest build/native/AndroidManifest.xml --java build/native --min-sdk-version 26 --target-sdk-version 35 -o build/native/resources.apk build/native/resources.zip
find app/src/main/java -name '*.java' > build/native/sources.txt
find build/native/com -name '*.java' >> build/native/sources.txt
javac -source 8 -target 8 -classpath "$JAR" -d build/native/classes @build/native/sources.txt
jar cf build/native/classes.jar -C build/native/classes .
"$BT/d8" --lib "$JAR" --min-api 26 --output build/native/dex build/native/classes.jar
cp build/native/resources.apk build/native/unaligned.apk
(cd build/native/dex && zip -q ../unaligned.apk classes*.dex)
"$BT/zipalign" -f 4 build/native/unaligned.apk build/native/aligned.apk
STORE="$(sed -n 's/^storeFile=//p' signing.properties)"
ALIAS="$(sed -n 's/^keyAlias=//p' signing.properties)"
export FLUX_STORE_PASS="$(sed -n 's/^storePassword=//p' signing.properties)"
export FLUX_KEY_PASS="$(sed -n 's/^keyPassword=//p' signing.properties)"
"$BT/apksigner" sign --ks "$STORE" --ks-key-alias "$ALIAS" --ks-pass env:FLUX_STORE_PASS --key-pass env:FLUX_KEY_PASS --out build/FluxCalculator-2.1.3.apk build/native/aligned.apk
"$BT/apksigner" verify --verbose --print-certs build/FluxCalculator-2.1.3.apk
