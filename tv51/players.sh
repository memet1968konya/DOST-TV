set -eu
pkg=apphosts.ibo39.dost.tvnew
pid=$(adb shell pidof "$pkg")
tap_label(){
 sleep 1
 adb shell uiautomator dump /sdcard/menu.xml >/dev/null
 adb exec-out cat /sdcard/menu.xml > menu.xml
 python3 - "$1" <<'PY'
import re,sys,subprocess,xml.etree.ElementTree as ET
texts=[]
for node in ET.parse("menu.xml").iter("node"):
 t=node.get("text","")
 texts.append(t[:25])
 if t.startswith(sys.argv[1]):
  l,y,r,b=map(int,re.findall(r'\d+',node.get("bounds")))
  subprocess.run(["adb","shell","input","tap",str((l+r)//2),str((y+b)//2)],check=True)
  print("Selected",t)
  break
else:raise SystemExit(str(texts))
PY
}
adb shell input keyevent 82
tap_label 'Altyazı indir'
sleep 1
adb shell uiautomator dump /sdcard/sub.xml
adb exec-out cat /sdcard/sub.xml |grep -q 'Altyazı bağlantısı'
adb shell input keyevent 4
sleep 1
for player in VLC IJK; do
 adb shell input keyevent 82
 count=$(grep -c 'GET /live/demo/demo/' server.log)
 tap_label "$player"
 sleep 5
 adb logcat -d |grep -Ei 'libvlc|ijkmedia|unsatisfiedlink|NoClassDefFound|VerifyError|FATAL EXCEPTION'|tail -12 || true
 test "$pid" = "$(adb shell pidof "$pkg")"
 test "$(grep -c 'GET /live/demo/demo/' server.log)" -gt "$count"
 adb shell input keyevent 4
 sleep 2
done
