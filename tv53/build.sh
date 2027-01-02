#!/usr/bin/env bash
# Run in a new directory with apktool.jar, unsigned.apk (5.2) and zipalign on PATH.
set -euo pipefail
src="$(cd "$(dirname "$0")" && pwd)"
(cd "$src" && bash art.sh)
mkdir smsrc
unzip -q unsigned.apk classes4.dex classes5.dex AndroidManifest.xml -d smsrc
(cd smsrc; mv classes4.dex classes.dex; mv classes5.dex classes2.dex; zip -q ../parts.apk classes.dex classes2.dex AndroidManifest.xml)
java -Xmx1g -jar apktool.jar d -r parts.apk -o dalvik
bash "$src/native.sh"
python3 "$src/assemble.py" unsigned.apk
zipalign -f -P 16 4 raw.apk aligned.apk
