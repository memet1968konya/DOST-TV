#!/bin/bash
set -eu
adb shell input keyevent 82
for file in current candidate; do
 pkg=apphosts.ibo39.dost.media
 if [ "$file" = original ]; then pkg=apphosts.ibo39.dost.panel; fi
 adb install -r -g "$file.apk"
 adb logcat -c
 adb shell am start -W -n "$pkg/com.andyhax.MainActivity" || true
 for delay in 4 12 15; do
  sleep "$delay"
  adb shell dumpsys activity activities | grep -m1 'mResumedActivity' || true
  adb shell pidof "$pkg" || break
 done
 adb logcat -d -b crash | head -65
 adb logcat -d |grep -E 'AndroidRuntime:|Fatal signal|ActivityTaskManager: START|FATAL EXCEPTION|UnsatisfiedLink|VerifyError' |cut -c1-240|head -60 || true
 if [ "$file" = candidate ]; then
  adb shell dumpsys activity activities | grep mResumedActivity | grep -F "$pkg/com.flextv.livestore.activities.ChangePlaylistActivity"
  adb shell pidof "$pkg"
  adb shell dumpsys package "$pkg" | grep versionCode=49
  adb logcat -d -b crash > crash.txt
  if grep -F "FATAL EXCEPTION" crash.txt; then exit 1; fi
 fi
 adb shell am force-stop "$pkg"
done
