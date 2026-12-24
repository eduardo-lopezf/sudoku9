#!/bin/bash
# Compila la app sin Gradle ni descargas: solo JDK y SDK de Android. Resultado: build/SudokuNueve.apk
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
BT="$SDK/build-tools/36.1.0"
JAR="$SDK/platforms/android-34/android.jar"
# PRUEBA=1 genera una copia con otro identificador, para probar sin tocar los datos de la app real.
OUT="build/SudokuNueve.apk"
EXTRA=""
if [ -n "${PRUEBA:-}" ]; then
  OUT="build/SudokuNueve-prueba.apk"
  EXTRA="--rename-manifest-package app.sudokunueve.prueba --debug-mode"
fi
# Conserva este archivo: sin la misma firma no se puede actualizar la app instalada.
KEY="keystore/sudoku.keystore"

rm -rf build/apk
mkdir -p build/apk/gen build/apk/classes keystore
"$BT/aapt2" compile --dir res -o build/apk/res.zip
"$BT/aapt2" link -o build/apk/base.apk -I "$JAR" --manifest AndroidManifest.xml -A assets $EXTRA \
  --java build/apk/gen build/apk/res.zip
find src build/apk/gen -name '*.java' > build/apk/sources.txt
javac --release 17 -nowarn -Xlint:-options -cp "$JAR" -d build/apk/classes @build/apk/sources.txt
find build/apk/classes -name '*.class' > build/apk/classes.txt
"$BT/d8" --release --min-api 24 --lib "$JAR" --output build/apk @build/apk/classes.txt
(cd build/apk && zip -q base.apk classes.dex)
"$BT/zipalign" -f 4 build/apk/base.apk build/apk/aligned.apk
if [ ! -f "$KEY" ]; then
  keytool -genkeypair -keystore "$KEY" -storepass android -keypass android \
    -alias sudoku -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Sudoku Nueve"
fi
"$BT/apksigner" sign --ks "$KEY" --ks-pass pass:android --out "$OUT" build/apk/aligned.apk
ls -lh "$OUT"
