set -eu
pkg=apphosts.ibo39.dost.media
echo 'bf92dbfab28f968d13df98991285c56f71b1b0de638859b9dc80775b43c54293  current.apk' | sha256sum -c -
adb install -g current.apk
adb shell input keyevent 82
adb logcat -c
launch_bad=0
for mode in cold warm; do
 adb shell input keyevent KEYCODE_HOME
 sleep 2
 adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -p "$pkg" | grep -F "$pkg/com.andyhax.MainActivity" || launch_bad=1
 adb shell am start -W -f 0x10200000 -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n "$pkg/com.andyhax.MainActivity"
 sleep 16
 echo "TV launch $mode"
 adb shell dumpsys activity activities | grep -m1 mResumedActivity >active.txt
 cat active.txt
 grep -F "$pkg/" active.txt || launch_bad=1
done
adb logcat -d -s ActivityTaskManager AndroidRuntime | grep -E 'START u|FATAL EXCEPTION|Caused by' | cut -c1-160 | tail -25 || true
adb logcat -d -b crash | grep -E 'AndroidRuntime: (Process:|.*Exception|.*at [a-z])' | sed -E 's#https?://[^ ]+#(URL)#g' | head -38
exit "$launch_bad"
