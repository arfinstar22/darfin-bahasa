#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
image='system-images;android-35;google_apis;x86_64'
sdkmanager "emulator" "platform-tools" "$image" >/dev/null
if [[ ! -w /dev/kvm && -e /dev/kvm ]];then sudo setfacl -m "u:$(whoami):rw" /dev/kvm;fi
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"
echo no | avdmanager create avd --force -n studio35 -k "$image" --device pixel_5 --path "$ANDROID_AVD_HOME/studio35.avd"
if [[ ! -f "$ANDROID_AVD_HOME/studio35.ini" ]];then printf 'avd.ini.encoding=UTF-8\npath=%s/studio35.avd\ntarget=android-35\n' "$ANDROID_AVD_HOME" >"$ANDROID_AVD_HOME/studio35.ini";fi
emulator -avd studio35 -no-window -no-boot-anim -no-snapshot -no-audio -gpu swiftshader_indirect >/tmp/studio-emulator.log 2>&1 &
trap 'tail -25 /tmp/studio-emulator.log; timeout 5 adb logcat -d -b crash | tail -40 || true; timeout 5 adb emu kill || true' EXIT
timeout 180 bash -c 'until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d "\r")" = 1 ]];do sleep 2;done'
adb shell input keyevent 82
adb install android-studio/build/DarfinLingo-Studio.apk
adb shell am start -W -n id.darfin.lingo.studio/.StudioActivity
python3 - <<'PY'
import subprocess as s,time
for i in range(12):
 time.sleep(3)
 s.run(['adb','shell','uiautomator','dump','/sdcard/studio.xml'],check=False)
 data=s.check_output(['adb','exec-out','cat','/sdcard/studio.xml']).decode('utf8','replace')
 if 'Masuk admin' in data and 'Kata sandi' in data:
  print('Native Studio login UI: PASS');break
 if 'isn\'t responding' in data: s.run(['adb','shell','am','start','-W','-n','id.darfin.lingo.studio/.StudioActivity'],check=False)
else: raise SystemExit('Studio login not reached')
PY
adb exec-out screencap -p > android-studio/build/studio-login.png
