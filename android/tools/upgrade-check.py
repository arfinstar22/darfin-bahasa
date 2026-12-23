"""Install the public APK, earn XP, replace it in place, and verify persisted UI data."""
import json
import os
import re
import subprocess as sp
import sys
import time
from pathlib import Path
from xml.etree import ElementTree as ET

PACKAGE = "id.darfin.lingo"
old, new = map(Path, sys.argv[1:])
tools = Path(os.environ["ANDROID_HOME"]) / "build-tools" / "35.0.0"


def version(apk):
    output = sp.check_output([str(tools / "aapt"), "dump", "badging", str(apk)], text=True)
    found = re.search(r"package: name='id\.darfin\.lingo' versionCode='(\d+)'", output)
    assert found, "Unexpected package: " + str(apk)
    return int(found.group(1))


def adb(*args):
    return sp.check_output(["adb", *args], text=True)


def tap(node):
    x, y, u, v = map(int, re.findall(r"\d+", node.get("bounds")))
    adb("shell", "input", "tap", str((x+u)//2), str((y+v)//2))


def screen(wanted):
    for _ in range(10):
        time.sleep(1)
        adb("shell", "uiautomator", "dump", "/sdcard/upgrade.xml")
        root = ET.fromstring(adb("exec-out", "cat", "/sdcard/upgrade.xml"))
        labels = {}
        for node in root.iter("node"):
            for field in ("text", "content-desc"):
                value = node.get(field)
                if value and (value not in labels or node.get("clickable") == "true"):
                    labels[value] = node
        if wanted in labels:
            return root, labels
        # The test emulator's Pixel Launcher can stall during startup. Recover only
        # from the launcher ANR, never from an ANR in DarfinLingo itself.
        if "Wait" in labels and any("Pixel Launcher" in key and "responding" in key for key in labels):
            tap(labels["Wait"])
            time.sleep(3)
            start()
    raise AssertionError(f"Expected {wanted!r}; got {list(labels)}")


def home_stats():
    root, _ = screen("Total XP")
    result = {}
    for parent in root.iter("node"):
        children = list(parent)
        texts = [child.get("text", "") for child in children]
        for label in ("Total XP", "Dipelajari", "Sesi selesai"):
            if label in texts:
                numbers = [int(text) for text in texts if text.isdigit()]
                assert len(numbers) == 1, (label, texts)
                result[label] = numbers[0]
    # Some Android accessibility trees flatten non-focusable layout groups.
    # Values are immediately above their labels in the same dashboard column.
    for label in ("Total XP", "Dipelajari", "Sesi selesai"):
        if label in result:
            continue
        node = next(n for n in root.iter("node") if n.get("text") == label)
        x0,y0,x1,y1 = map(int,re.findall(r"\d+",node.get("bounds")))
        candidates = []
        for n in root.iter("node"):
            t = n.get("text","")
            if not t.isdigit():
                continue
            a,b,c,d = map(int,re.findall(r"\d+",n.get("bounds")))
            if d <= y0 and min(x1,c) > max(x0,a):
                candidates.append((y0-d,int(t)))
        assert candidates, (label, result)
        result[label] = min(candidates)[1]
    return result


def start():
    adb("shell", "am", "start", "-W", "-n", PACKAGE+"/.MainActivity")


assert version(new) > version(old), "Version code would prevent Android upgrade"
print("Install official previous APK:", adb("install", str(old)).strip(), flush=True)
start()
_, home = screen("Mulai belajar")
tap(home["Mulai belajar"])
_, course = screen("Mulai kuis")
tap(course["Mulai kuis"])
_, quiz = screen("Keluar")
# Use the previous release's own course data to avoid changes in future words.
import zipfile
with zipfile.ZipFile(old) as archive:
    words = json.loads(archive.read("assets/lessons.json"))[0]["items"]
options = [key for key in quiz if re.match(r"^[A-F] ", key)]
correct = next((key for word in words if word["term"] in quiz for key in options if key[2:] == word["meaning"]), None)
assert correct, f"No correct option found: {list(quiz)}"
tap(quiz[correct])
_, feedback = screen("Lanjut")
assert "Tepat sekali!" in feedback
# Relaunch without clearing any data, then record the persisted progress.
adb("shell", "am", "force-stop", PACKAGE)
start()
before = home_stats()
assert before["Total XP"] > 0 and before["Dipelajari"] > 0, before
print("Progress before update:", before, flush=True)
# This is the actual Android package replacement pathway, not an uninstall.
print("Install candidate over previous version:", adb("install", "-r", str(new)).strip(), flush=True)
assert re.search(r"versionCode="+str(version(new))+r"\b", adb("shell", "dumpsys", "package", PACKAGE))
start()
after = home_stats()
assert before == after, (before, after)
with open("android/build/upgrade-preserved.png", "wb") as screenshot:
    sp.run(["adb", "exec-out", "screencap", "-p"], stdout=screenshot, check=True)
print("PASS: app updated in place and retained progress:", after, flush=True)
