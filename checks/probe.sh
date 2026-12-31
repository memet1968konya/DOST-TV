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
for f in current probe; do
 "$bt/apksigner" sign --ks runner.p12 --ks-pass pass:ephemeral "$f.apk"
 adb install -g "$f.apk"
done
adb logcat -c
adb shell am instrument -w tv.test/.Check || true
adb logcat -d -s PROBE DOST AndroidRuntime ExoPlayerImplInternal |head -120
cat server.log|tail -4
for scene in LiveActivity MoviePlayerActivity SeasonActivity; do
 adb logcat -c
 timeout 32 adb shell am instrument -w -e scene "$scene" tv.test/.Check || true
 adb logcat -d -s PROBE DOST AndroidRuntime ExoPlayerImplInternal |head -70
 adb shell am force-stop apphosts.ibo39.dost.media
done
tail -10 server.log
