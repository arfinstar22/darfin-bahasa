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
if [ -n "${PREVIOUS_APK:-}" ]; then
  python3 android/tools/upgrade-check.py "$PREVIOUS_APK" "$APK_PATH"
  # Reset only the disposable emulator, after proving user data survived.
  adb shell pm clear id.darfin.lingo
else
  adb install "${APK_PATH:-android/build/DarfinLingo-4.4.0.apk}"
fi
adb shell am start -W -n id.darfin.lingo/.MainActivity
sleep 5
python3 - <<'PY'
import json,re,subprocess as sp,xml.etree.ElementTree as et,time
def tap(bounds):
 x,y,u,v=map(int,re.findall(r'\d+',bounds))
 sp.run(['adb','shell','input','tap',str((x+u)//2),str((y+v)//2)],check=True)
def state(name,label=None,attempt=0):
 time.sleep(1)
 sp.run(['adb','shell','uiautomator','dump','/sdcard/dfl.xml'],check=True)
 xml=sp.check_output(['adb','exec-out','cat','/sdcard/dfl.xml'])
 nodes=list(et.fromstring(xml).iter('node'))
 labels={}
 for n in nodes:
  for key in ['text','content-desc']:
   value=n.get(key)
   if value and (value not in labels or n.get('clickable')=='true'):labels[value]=n.get('bounds')
 print(name,list(labels)[:32],flush=True)
 if label and label not in labels and attempt<5:
  if 'Wait' in labels and any("isn't responding" in key and "DarfinLingo" not in key for key in labels):tap(labels['Wait'])
  time.sleep(3)
  return state(name,label,attempt+1)
 if label: assert label in labels,(name,label,labels)
 with open('android/build/'+name+'.png','wb') as f:sp.run(['adb','exec-out','screencap','-p'],stdout=f,check=True)
 return labels
home=state('home','Mulai belajar')
assert all(k in home for k in ['Beranda','Belajar','Kamus','Audio'])
tap(home['Mulai belajar'])
course=state('course','Mulai kuis');tap(course['Mulai kuis'])
quiz=state('quiz','Keluar')
words=json.load(open('android/build/assets/lessons.json'))[0]['items']
correct=None
for word in words:
 if word['term'] in quiz:
  options=[key for key in quiz if re.match(r'^[A-F] ',key)]
  correct=next((key for key in options if key[2:]==word['meaning']),None)
  if correct:break
assert any(k.startswith('A ') for k in quiz)
tap(quiz[correct or next(k for k in quiz if k.startswith('A '))])
feedback=state('feedback','Lanjut')
if correct:assert 'Tepat sekali!' in feedback
assert any(k in feedback for k in ['Tepat sekali!','Belum tepat. Coba lagi!'])
tap(feedback['Lanjut'])
q=state('quiz-next','Keluar')
next_options=[key for key in q if re.match(r'^[A-F] ',key)]
next_true=next((w['meaning'] for w in words if w['term'] in q and any(x[2:]==w['meaning'] for x in next_options)),None)
if next_true:
 tap(q[next(x for x in next_options if x[2:]!=next_true)])
 wrong=state('feedback-wrong','Lanjut');assert 'Belum tepat. Coba lagi!' in wrong
 tap(wrong['Lanjut']);q=state('quiz-third','Keluar')
tap(q['Keluar'])
confirm=state('exit-confirm');key=next(k for k in confirm if k.casefold()=='akhiri sesi');tap(confirm[key])
course=state('course-return','Kamus')
sp.run(['adb','shell','input','swipe','540','1800','540','700','350'],check=True)
state('course-path')
sp.run(['adb','shell','input','swipe','540','700','540','1800','350'],check=True)
course=state('course-return-top','Kamus');tap(course['Kamus'])
dictionary=state('dictionary','Kata tersimpan');tap(dictionary['Audio'])
audio=state('audio','Mulai listening');tap(audio['Beranda'])
home=state('home-return','Ganti bahasa');tap(home['Ganti bahasa'])
catalog=state('catalog','Pilih bahasa')
# Smaller phone: logical 360dp wide, 640dp tall.
sp.run(['adb','shell','wm','size','720x1280'],check=True)
sp.run(['adb','shell','wm','density','320'],check=True)
time.sleep(2)
compact=state('compact','Beranda');tap(compact['Beranda'])
compact=state('compact-home','Mulai belajar')
assert all(k in compact for k in ['Beranda','Belajar','Kamus','Audio'])
# Update UI remains available even with limited network.
tap(compact['Sumber dan privasi'])
info=state('updates-info','Periksa update');tap(info['Periksa update'])
update=state('updates-dialog','Pembaruan aplikasi');assert any('Versi ' in key for key in update)
sp.run(['adb','shell','wm','size','reset'],check=True)
sp.run(['adb','shell','wm','density','reset'],check=True)
PY
