set -eu
cp media3/demo.ts test.ts
python3 media3/live.py >server.log 2>&1 &
adb reverse tcp:8888 tcp:8888
bt=$ANDROID_HOME/build-tools/35.0.0
lib=$ANDROID_HOME/platforms/android-35/android.jar
mkdir -p code
javac -source 8 -target 8 -classpath "$lib" -d code checks/Check.java
"$bt/d8" --min-api 23 --lib "$lib" code/tv/test/*.class
"$bt/aapt2" link -I "$lib" --manifest checks/AndroidManifest.xml -o probe.apk
zip -q probe.apk classes.dex
keytool -genkeypair -keystore runner.p12 -alias runner -storepass ephemeral -keyalg RSA -dname CN=Runner
# Exercise the exact public build before installing the instrumented build.
pkg=apphosts.ibo39.dost.media
echo 'bf92dbfab28f968d13df98991285c56f71b1b0de638859b9dc80775b43c54293  current.apk' | sha256sum -c -
adb install -g current.apk
adb shell input keyevent 82
adb logcat -c
launch_bad=0
for mode in cold warm; do
 adb shell input keyevent KEYCODE_HOME
 sleep 2
 adb shell am start -W -f 0x10200000 -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -p "$pkg"
 sleep 16
 echo "TV launch $mode"
 adb shell dumpsys activity activities | grep -m1 mResumedActivity >active.txt
 cat active.txt
 grep -F "$pkg/" active.txt || launch_bad=1
done
adb logcat -d -s ActivityTaskManager AndroidRuntime | grep -E 'START u|FATAL EXCEPTION|Caused by' | cut -c1-160 | tail -25 || true
adb uninstall "$pkg"
for f in test48 probe; do
 "$bt/apksigner" sign --ks runner.p12 --ks-pass pass:ephemeral "$f.apk"
 adb install -g "$f.apk"
done
adb shell input keyevent 82
adb shell dumpsys package apphosts.ibo39.dost.media | grep versionCode
bad=$launch_bad
for scene in SeriesPlayerActivity MoviePlayerActivity External HomeActivity; do
 adb logcat -c
 timeout 45 adb shell am instrument -w -e scene "$scene" tv.test/.Check || bad=1
 adb logcat -d -s PROBE DOST AndroidRuntime ExoPlayerImplInternal chromium > "$scene.log"
 if [ "$scene" != HomeActivity ]; then
  expected="DOST TEST TR"
  if [ "$scene" = External ]; then expected="EXTERNAL TR"; fi
  grep -q "CUE ON $expected" "$scene.log" && grep -q 'CUE OFF OK' "$scene.log" || bad=1
 fi
 head -85 "$scene.log"
 if grep -q 'FATAL EXCEPTION' "$scene.log" || ! grep -Eq 'player .* position [1-9][0-9]+ state 3' "$scene.log"; then bad=1; fi
 adb shell am force-stop apphosts.ibo39.dost.media
done
tail -10 server.log
exit "$bad"
