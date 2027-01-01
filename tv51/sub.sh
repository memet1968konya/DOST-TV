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
 if t.upper().replace('İ','I').startswith(sys.argv[1].upper().replace('İ','I')):
  l,y,r,b=map(int,re.findall(r'\d+',node.get("bounds")))
  subprocess.run(["adb","shell","input","tap",str((l+r)//2),str((y+b)//2)],check=True)
  print("Selected",t)
  break
else:raise SystemExit(str(texts))
PY
}
adb shell settings put secure show_ime_with_hard_keyboard 0
adb shell input keyevent 82
tap_label 'Altyazı indir'
sleep 1
adb shell input text 'https://raw.githubusercontent.com/memet1968konya/DOST-TV/9c69b66fa675ba4a9a104d78e66fdd4ebe880971/tv51/sample.srt'
sleep 1
adb shell uiautomator dump /sdcard/sub.xml
adb exec-out cat /sdcard/sub.xml |grep -o 'https://[^"]*'|head -1
tap_label 'İndir'
sleep 9
player=SUB
adb exec-out screencap -p > "$player.png"
python3 - "$player.png" <<'PY'
from PIL import Image
import sys
im=Image.open(sys.argv[1]).convert("RGB")
print(sys.argv[1], im.size, [im.getpixel((im.width*i//14,im.height//2)) for i in range(1,14,2)])
PY
adb shell ls -l /data/data/$pkg/cache/ |grep sub-
adb logcat -d |grep -Ei 'DOST|subtitle|TextRenderer|UnknownHost|SSLHandshake|Exception'|cut -c1-190|tail -20
