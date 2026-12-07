#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_SDK_ROOT:?Indique ANDROID_SDK_ROOT}"
: "${ECJ_JAR:?Indique ECJ_JAR}"
bt="$ANDROID_SDK_ROOT/build-tools/35.0.0"
jar="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
mkdir -p classes dex
java -jar "$ECJ_JAR" -1.8 -classpath "$jar" -d classes src/*.java
mapfile -t classfiles < <(find classes -name '*.class')
"$bt/d8" --lib "$jar" --min-api 26 --output dex "${classfiles[@]}"
"$bt/aapt" package -f -M AndroidManifest.xml -I "$jar" -S res -A assets -F base.apk
(cd dex && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f -p 4 base.apk aligned.apk
"$bt/apksigner" sign --ks firma/salidas.p12 --ks-pass file:firma/password.txt --out Salidas_Nueva_3_13.apk aligned.apk
"$bt/apksigner" verify --verbose Salidas_Nueva_3_13.apk
