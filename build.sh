#!/usr/bin/env bash
# Compila o LabPermissoes sem Gradle: aapt2 + javac + d8 + zipalign + apksigner.
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$PWD/tools/android-sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
OUT="$PWD/build"
mkdir -p "$OUT/classes" "$OUT/dex"

# 1) Recursos + manifesto -> APK base (sem codigo)
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip" 2>/dev/null || true
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 --version-code 1 --version-name 1.0 \
  "$OUT/res.zip" 2>/dev/null || \
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 --version-code 1 --version-name 1.0

# 2) Java -> .class
"$JAVA_HOME/bin/javac" -source 17 -target 17 -cp "$ANDROID_JAR" \
  -d "$OUT/classes" \
  app/src/main/java/br/lab/permissoes/MainActivity.java

# 3) .class -> classes.dex
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

# 4) Junta dex no APK, alinha e assina (debug)
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex)
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

KEYSTORE="$OUT/debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$KEYSTORE" \
    -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Lab,C=BR" >/dev/null 2>&1
fi

mkdir -p "$HOME/workspace/your_files"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android \
  --key-pass pass:android \
  --out "$HOME/workspace/your_files/LabPermissoes-debug.apk" \
  "$OUT/aligned.apk"

"$BT/apksigner" verify --verbose "$HOME/workspace/your_files/LabPermissoes-debug.apk"
"$BT/aapt2" dump badging "$HOME/workspace/your_files/LabPermissoes-debug.apk" | head -20
ls -lh "$HOME/workspace/your_files/LabPermissoes-debug.apk"
