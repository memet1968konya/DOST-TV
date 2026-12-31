#!/bin/bash
set -eu
adb shell input keyevent 82
for file in current original; do
 pkg=apphosts.ibo39.dost.media
 if [ "$file" = original ]; then pkg=apphosts.ibo39.dost.panel; fi
 adb install -g "$file.apk" || continue
 adb logcat -c
 adb shell am start -W -n "$pkg/com.andyhax.MainActivity" || true
 for delay in 4 12 15; do
  sleep "$delay"
  adb shell dumpsys activity activities | grep -m1 'mResumedActivity' || true
  adb shell pidof "$pkg" || break
 done
 adb logcat -d -b crash | head -65
 adb logcat -d |grep -E 'AndroidRuntime:|Fatal signal|ActivityTaskManager: START|FATAL EXCEPTION|UnsatisfiedLink|VerifyError' |cut -c1-240|head -60 || true
 adb shell am force-stop "$pkg"
done
