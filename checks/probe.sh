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
for f in test48 probe; do
 "$bt/apksigner" sign --ks runner.p12 --ks-pass pass:ephemeral "$f.apk"
 adb install -g "$f.apk"
done
adb shell input keyevent 82
adb shell dumpsys package apphosts.ibo39.dost.media | grep versionCode
bad=0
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
