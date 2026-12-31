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
echo 'bf92dbfab28f968d13df98991285c56f71b1b0de638859b9dc80775b43c54293  current.apk' | sha256sum -c -
"$bt/apksigner" verify --print-certs current.apk | grep -F '5fc93b3a31a5f89a4a53f2db4e4ae96076451b15de6437f60f6799e752713cfe'
echo '1ed3a1ba036491e6bcee528252b1c1a952f63a6796d2a1a42a0b3c4f541ddfe5  previous.apk' | sha256sum -c -
pkg=apphosts.ibo39.dost.media
adb install -g previous.apk
adb shell dumpsys package "$pkg" | grep 'versionCode=49 '
adb install -r -g current.apk
adb shell dumpsys package "$pkg" | grep 'versionCode=50 '
echo "Signed upgrade 49 to 50 OK"
# Remove only this disposable emulator's install before test signing.
adb uninstall "$pkg"
for f in current probe; do
 "$bt/apksigner" sign --ks runner.p12 --ks-pass pass:ephemeral "$f.apk"
 adb install -g "$f.apk"
done
adb shell input keyevent 82
adb shell dumpsys package apphosts.ibo39.dost.media | grep versionCode
bad=0
for scene in HomeActivity LiveChannelActivity LiveActivity; do
 adb logcat -c
 timeout 32 adb shell am instrument -w -e scene "$scene" tv.test/.Check || bad=1
 adb logcat -d -s PROBE DOST AndroidRuntime ExoPlayerImplInternal chromium > "$scene.log"
 head -85 "$scene.log"
 if grep -q 'FATAL EXCEPTION' "$scene.log" || ! grep -Eq 'player .* position [1-9][0-9]+ state 3' "$scene.log"; then bad=1; fi
 adb shell am force-stop apphosts.ibo39.dost.media
done
tail -10 server.log
exit "$bad"
