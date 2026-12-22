#!/usr/bin/env bash
set -euo pipefail
sdk="$ANDROID_HOME"
export PATH="$sdk/platform-tools:$sdk/cmdline-tools/latest/bin:$sdk/emulator:$PATH"
image='system-images;android-35;google_apis;x86_64'
sdkmanager "emulator" "platform-tools" "$image" >/dev/null
if [[ ! -w /dev/kvm && -e /dev/kvm ]]; then
  sudo setfacl -m "u:$(whoami):rw" /dev/kvm
fi
export ANDROID_USER_HOME="$HOME/.android"
export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
mkdir -p "$ANDROID_AVD_HOME"
echo no | avdmanager create avd --force -n test35 -k "$image" --device pixel_5 --path "$ANDROID_AVD_HOME/test35.avd"
if [[ ! -f "$ANDROID_AVD_HOME/test35.ini" ]]; then
  printf 'avd.ini.encoding=UTF-8\npath=%s/test35.avd\ntarget=android-35\n' "$ANDROID_AVD_HOME" > "$ANDROID_AVD_HOME/test35.ini"
fi
test -f "$ANDROID_AVD_HOME/test35.avd/config.ini"
emulator -list-avds
emulator -avd test35 -no-window -no-boot-anim -no-snapshot -no-audio -gpu swiftshader_indirect > /tmp/emulator.log 2>&1 &
trap 'tail -25 /tmp/emulator.log; timeout 5 adb logcat -d -b crash | tail -40 || true; timeout 5 adb emu kill || true' EXIT
pid=$!
export pid
timeout 180 bash -c 'until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d "\r")" = 1 ]]; do kill -0 "$pid" || exit 1; sleep 2; done'
adb shell input keyevent 82
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
sleep 10
adb install android/build/DarfinLingo-4.1.0.apk
adb shell am start -W -n id.darfin.lingo/.MainActivity
sleep 5
python3 - <<'PY'
import re,subprocess as sp,xml.etree.ElementTree as et,time
def tap(bounds):
 x,y,u,v=map(int,re.findall(r'\d+',bounds))
 sp.run(['adb','shell','input','tap',str((x+u)//2),str((y+v)//2)],check=True)
def screen(name,label=None,attempt=0):
 time.sleep(1)
 sp.run(['adb','shell','uiautomator','dump','/sdcard/dfl.xml'],check=True)
 xml=sp.check_output(['adb','exec-out','cat','/sdcard/dfl.xml'])
 labels={n.get('text'):n.get('bounds') for n in et.fromstring(xml).iter('node') if n.get('text')}
 print(name,list(labels)[:20])
 with open('android/build/'+name+'.png','wb') as f:sp.run(['adb','exec-out','screencap','-p'],stdout=f,check=True)
 if attempt<4 and ((label and label not in labels) or (not label and 'Keluar' not in labels)):
  if 'Wait' in labels and any("isn't responding" in key and "DarfinLingo" not in key for key in labels):
   tap(labels['Wait'])
  time.sleep(3)
  return screen(name,label,attempt+1)
 if label:tap(labels[label])
 return labels
screen('home','Mulai belajar')
screen('course','Mulai kuis')
assert any(k.startswith('A ') for k in screen('quiz'))
PY
