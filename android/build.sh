#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
: "${sdk:?Set ANDROID_HOME to your Android SDK}"
tools="$sdk/build-tools/35.0.0"
android="$sdk/platforms/android-35/android.jar"
out=android/build
src=android/src/main
version="${DARFIN_VERSION_NAME:-$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' "$src/AndroidManifest.xml")}"
code="${DARFIN_VERSION_CODE:-$(sed -n 's/.*android:versionCode="\([0-9]*\)".*/\1/p' "$src/AndroidManifest.xml")}"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-b[0-9]+)?$ && "$code" =~ ^[0-9]+$ ]]
rm -rf "$out/classes" "$out/dex" "$out/gen" "$out/res"
mkdir -p "$out"/{classes,dex,assets,res/drawable-nodpi}
cp -R "$src/res/." "$out/res/"
cp public/icon-512.png "$out/res/drawable-nodpi/launcher.png"
node android/tools/catalog.mjs
"$tools/aapt2" compile --dir "$out/res" -o "$out/resources.zip"
sed -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$code\"/" -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$version\"/" "$src/AndroidManifest.xml" > "$out/AndroidManifest.xml"
"$tools/aapt2" link --manifest "$out/AndroidManifest.xml" -I "$android" --java "$out/gen" -A "$out/assets" -o "$out/base.apk" "$out/resources.zip"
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
 if [ "${DARFIN_RELEASE_REQUIRED:-0}" = 1 ]; then echo "Release signing key missing" >&2; exit 1; fi
 key="$out/preview.keystore"; alias=preview; storepass=android; keypass=android
 if [ ! -f "$key" ]; then
  keytool -genkeypair -keystore "$key" -alias preview -storepass android -keypass android -dname "CN=DarfinLingo Preview" -keyalg RSA -keysize 2048 -validity 3650
 fi
fi
apk="$out/DarfinLingo-$version.apk"
export DARFIN_SIGN_STOREPASS="$storepass" DARFIN_SIGN_KEYPASS="$keypass"
"$tools/apksigner" sign --ks "$key" --ks-key-alias "$alias" --ks-pass env:DARFIN_SIGN_STOREPASS --key-pass env:DARFIN_SIGN_KEYPASS --out "$apk" "$out/aligned.apk"
certs=$("$tools/apksigner" verify --verbose --print-certs "$apk")
printf '%s\n' "$certs"
if [ "${DARFIN_RELEASE_REQUIRED:-0}" = 1 ]; then
 expected=48ac4e884e59e55d9ae3fda0c5f740dfce903954402a7cc59aa5671f10c9d463
 actual=$(printf '%s\n' "$certs" | sed -n 's/^Signer #1 certificate SHA-256 digest: //p')
 [ "$actual" = "$expected" ] || { echo "Release signing certificate differs from the official v4.3.0 certificate"; exit 1; }
fi
badging=$("$tools/aapt" dump badging "$apk")
printf '%s\n' "$badging" | grep -F "versionCode='$code' versionName='$version'" >/dev/null
printf '%s\n' "$badging" | grep -E '^package:|^application-label:|^launchable-activity:'
sha256sum "$apk"
if [ -n "${GITHUB_ENV:-}" ]; then printf 'APK_PATH=%s\n' "$apk" >> "$GITHUB_ENV"; fi
