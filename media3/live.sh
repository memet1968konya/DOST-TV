set -eu
pkg=apphosts.ibo39.dost.media
ffmpeg -v error -f lavfi -i testsrc2=size=480x270:rate=15 -t 45 -preset ultrafast -c:v libx264 -f mpegts test.ts
python3 media3/live.py >server.log 2>&1 &
adb root
adb wait-for-device
adb reverse tcp:8888 tcp:8888
adb install -g current.apk
adb shell input keyevent 82
adb shell am start -W -n "$pkg/com.andyhax.MainActivity"
sleep 9
adb shell am force-stop "$pkg"
cat >demo.xml <<'XML'
<map><string name="order">1800000000</string><string name="name1800000000">DEMOLOCAL</string><string name="url1800000000">http://127.0.0.1:8888/get.php?username=demo&amp;password=demo&amp;type=m3u_plus&amp;output=ts</string><string name="migrated">yes</string></map>
XML
dir=/data/data/$pkg/shared_prefs
adb push demo.xml "$dir/DOST_LOCAL_V1.xml"
adb shell "cd $dir && chown \$(stat -c %u PREF.xml) DOST_LOCAL_V1.xml && restorecon DOST_LOCAL_V1.xml"
adb logcat -c
adb shell am start -W -n "$pkg/com.andyhax.MainActivity"
for i in 1 2 3 4 5; do
 sleep 7
 adb shell dumpsys activity activities|grep -m1 mResumedActivity || true
 adb shell pidof "$pkg" || break
 adb shell uiautomator dump /sdcard/u.xml >/dev/null || true
 adb exec-out cat /sdcard/u.xml >u.xml
 python3 - <<'PY'
import xml.etree.ElementTree as ET,re,subprocess
for n in ET.parse('u.xml').iter('node'):
 t=n.get('text') or n.get('content-desc','')
 if t in ['DEMOLOCAL','Live','Canlı kanallar','Test1'] or n.get('focused')=='true':print('ui',t[:16] if t in ['DEMOLOCAL','Live','Canlı kanallar','Test1'] else n.get('resource-id'),n.get('bounds'))
 if t in ['DEMOLOCAL','Live','Canlı kanallar','Test1']:
  x,y,a,b=map(int,re.findall(r'\d+',n.get('bounds')))
  subprocess.run(['adb','shell','input','tap',str((x+a)//2),str((y+b)//2)])
  break
else:subprocess.run(['adb','shell','input','keyevent','23'])
PY
done
sleep 5
tail -10 server.log
adb logcat -b crash -d |head -65
adb logcat -d |grep -E 'AndroidRuntime: FATAL|ExoPlayerImpl:|ActivityTaskManager: START|E DOST|VerifyError'|cut -c1-240|tail -24 || true
