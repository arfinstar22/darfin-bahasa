#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; : "${sdk:?Android SDK required}"
tools="$sdk/build-tools/35.0.0"; android="$sdk/platforms/android-35/android.jar"
out=android-studio/build; src=android-studio/src/main
version="${STUDIO_VERSION_NAME:-1.0.0}"; code="${STUDIO_VERSION_CODE:-10000}"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-b[0-9]+)?$ && "$code" =~ ^[0-9]+$ ]]
rm -rf "$out/classes" "$out/dex" "$out/gen" "$out/res"
mkdir -p "$out"/{classes,dex,gen,res,assets}
cp -R "$src/res/." "$out/res/"
mkdir -p "$out/res/drawable-nodpi"
cp public/icon-512.png "$out/res/drawable-nodpi/wowo.png"
node android-studio/tools/catalog.mjs "$out/assets"
"$tools/aapt2" compile --dir "$out/res" -o "$out/resources.zip"
sed -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$code\"/" -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$version\"/" "$src/AndroidManifest.xml" > "$out/AndroidManifest.xml"
"$tools/aapt2" link --manifest "$out/AndroidManifest.xml" -I "$android" --java "$out/gen" -A "$out/assets" -o "$out/base.apk" "$out/resources.zip"
javac -encoding UTF-8 --release 8 -classpath "$android" -d "$out/classes" $(find "$src/java" "$out/gen" -name '*.java')
jar cf "$out/code.jar" -C "$out/classes" .
"$tools/d8" --lib "$android" --min-api 26 --output "$out/dex" "$out/code.jar"
zip -q -j "$out/base.apk" "$out/dex/"*.dex
"$tools/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
: "${DARFIN_KEYSTORE:?Official signing key required}"
: "${DARFIN_KEYSTORE_PASSWORD:?Missing signing password}"
: "${DARFIN_KEY_ALIAS:?Missing signing alias}"
export DARFIN_SIGN_STOREPASS="$DARFIN_KEYSTORE_PASSWORD" DARFIN_SIGN_KEYPASS="${DARFIN_KEY_PASSWORD:-$DARFIN_KEYSTORE_PASSWORD}"
apk="$out/DarfinLingo-Studio.apk"
"$tools/apksigner" sign --ks "$DARFIN_KEYSTORE" --ks-key-alias "$DARFIN_KEY_ALIAS" --ks-pass env:DARFIN_SIGN_STOREPASS --key-pass env:DARFIN_SIGN_KEYPASS --out "$apk" "$out/aligned.apk"
certs=$("$tools/apksigner" verify --verbose --print-certs "$apk")
actual=$(printf '%s\n' "$certs" | sed -n 's/^Signer #1 certificate SHA-256 digest: //p')
[[ "$actual" = 48ac4e884e59e55d9ae3fda0c5f740dfce903954402a7cc59aa5671f10c9d463 ]]
"$tools/aapt" dump badging "$apk" | grep -E '^package:|^application-label:|^launchable-activity:'
sha256sum "$apk"
