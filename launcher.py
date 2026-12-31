from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ET.register_namespace("android", "http://schemas.android.com/apk/res/android")
android = "{http://schemas.android.com/apk/res/android}"
path = Path(sys.argv[1]) / "AndroidManifest.xml"
tree = ET.parse(path)
activities = {a.get(android+"name"): a for a in tree.findall("application/activity")}
old = activities["com.andyhax.MainActivity"]
main = activities["com.flextv.livestore.MainActivity"]
for intent in old.findall("intent-filter"):
    if any(c.get(android+"name") in ("android.intent.category.LAUNCHER",
            "android.intent.category.LEANBACK_LAUNCHER") for c in intent.findall("category")):
        old.remove(intent)
        main.append(intent)
if not main.findall("intent-filter"):
    raise ValueError("Launcher missing")
if "--standalone" in sys.argv:
    tree.find("application").set(android+"label", "DOST TV 4.3")
    for node in tree.iter():
        for key, value in node.items():
            node.set(key, value.replace("apphosts.ibo39.dost.panel", "apphosts.ibo39.dost.fixed"))
tree.write(path, encoding="utf-8", xml_declaration=True)
if "--standalone" in sys.argv:
    config = path.with_name("apktool.yml")
    config.write_text(config.read_text().replace("dost.panel","dost.fixed").replace("versionCode: 45","versionCode: 46").replace("versionName: 4.2","versionName: 4.3"))
