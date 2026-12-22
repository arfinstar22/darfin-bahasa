#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
: "${sdk:?Set ANDROID_HOME to your Android SDK}"
tools="$sdk/build-tools/35.0.0"
android="$sdk/platforms/android-35/android.jar"
out=android/build
version=4.3.0
src=android/src/main
mkdir -p "$out"/{classes,dex,assets,res/drawable-nodpi}
cp -R "$src/res/." "$out/res/"
cp public/icon-512.png "$out/res/drawable-nodpi/launcher.png"
node android/tools/catalog.mjs
"$tools/aapt2" compile --dir "$out/res" -o "$out/resources.zip"
"$tools/aapt2" link --manifest "$src/AndroidManifest.xml" -I "$android" --java "$out/gen" -A "$out/assets" -o "$out/base.apk" "$out/resources.zip"
javac -encoding UTF-8 --release 8 -classpath "$android" -d "$out/classes" $(find "$src/java" "$out/gen" -name '*.java')
jar cf "$out/code.jar" -C "$out/classes" .
"$tools/d8" --lib "$android" --min-api 26 --output "$out/dex" "$out/code.jar"
zip -q -j "$out/base.apk" "$out/dex/"*.dex
"$tools/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
if [ -n "${DARFIN_KEYSTORE:-}" ]; then
 : "${DARFIN_KEYSTORE_PASSWORD:?Set DARFIN_KEYSTORE_PASSWORD}"
 : "${DARFIN_KEY_ALIAS:?Set DARFIN_KEY_ALIAS}"
 key="$DARFIN_KEYSTORE"; alias="$DARFIN_KEY_ALIAS"; storepass="$DARFIN_KEYSTORE_PASSWORD"; keypass="${DARFIN_KEY_PASSWORD:-$DARFIN_KEYSTORE_PASSWORD}"
else
 key="$out/preview.keystore"; alias=preview; storepass=android; keypass=android
 if [ ! -f "$key" ]; then
  keytool -genkeypair -keystore "$key" -alias preview -storepass android -keypass android -dname "CN=DarfinLingo Preview" -keyalg RSA -keysize 2048 -validity 3650
 fi
fi
apk="$out/DarfinLingo-$version.apk"
"$tools/apksigner" sign --ks "$key" --ks-key-alias "$alias" --ks-pass "pass:$storepass" --key-pass "pass:$keypass" --out "$apk" "$out/aligned.apk"
"$tools/apksigner" verify --verbose --print-certs "$apk"
"$tools/aapt" dump badging "$apk" | grep -E '^package:|^application-label:|^launchable-activity:'
sha256sum "$apk"
