from pathlib import Path
import sys
r=Path(sys.argv[1])
base=r/'smali/com/flextv/livestore'
def edit(f,x,y):
 s=f.read_text()
 assert s.count(x)==1,(x,s.count(x))
 f.write_text(s.replace(x,y))
f=base/'helper/PreferenceHelper.smali'
a='    const-string v0, "PREF"'
edit(f,a,'    invoke-static {p1}, Ltv/dost/local/Lists;->init(Landroid/content/Context;)V\n'+a)
a='    check-cast v1, Lcom/flextv/livestore/models/AppInfoModel;'
edit(f,a,a+'\n    invoke-static {v1}, Ltv/dost/local/Lists;->restore(Ljava/lang/Object;)V')
f=base/'MainActivity.smali'
a='    iput-object p1, p0, Lcom/flextv/livestore/MainActivity;->preferenceHelper:Lcom/flextv/livestore/helper/PreferenceHelper;'
edit(f,a,a+'''
    invoke-virtual {p1}, Lcom/flextv/livestore/helper/PreferenceHelper;->getSharedPreferenceAppInfo()Lcom/flextv/livestore/models/AppInfoModel;
    move-result-object v0
    invoke-static {v0}, Ltv/dost/local/Lists;->migrate(Ljava/lang/Object;)V''')
for regs,obj in [('v1, v0','v0'),('p2, p1','p1')]:
 a='    invoke-virtual {'+regs+'}, Lcom/flextv/livestore/helper/PreferenceHelper;->setSharedPreferenceAppInfo(Lcom/flextv/livestore/models/AppInfoModel;)V'
 edit(f,a,'    invoke-static {'+obj+'}, Ltv/dost/local/Lists;->restore(Ljava/lang/Object;)V\n'+a)
f=base/'dlgfragment/AddPlaylistDlgFragment.smali'
a='    invoke-static {v1, v2}, Ltv/dost/local/Dost;->local(Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;'
edit(f,a,'''    const/4 v3, 0x0
    invoke-static {v3, v1, v2}, Ltv/dost/local/Lists;->remember(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
'''+a)
a='    invoke-virtual {p1, p2}, Lcom/flextv/livestore/models/AppInfoModel;->setResult(Ljava/util/List;)V'
edit(f,a,a+'\n    invoke-static {p1}, Ltv/dost/local/Lists;->restore(Ljava/lang/Object;)V')
for layout in ['activity_change_playlist','activity_change_playlist_mobile']:
 f=r/('res/layout/'+layout+'.xml')
 import xml.etree.ElementTree as ET
 ns='{http://schemas.android.com/apk/res/android}'
 ET.register_namespace('android',ns[1:-1]);ET.register_namespace('app','http://schemas.android.com/apk/res-auto')
 t=ET.parse(f)
 for el in t.iter():
  if el.get(ns+'id') in ('@id/notiTitle','@id/notiContent'):
   el.set(ns+'visibility','gone');el.set(ns+'alpha','0.0');el.set(ns+'importantForAccessibility','no')
 t.write(f,encoding='utf-8',xml_declaration=True)
edit(r/'apktool.yml','versionCode: 44','versionCode: 45')
edit(r/'apktool.yml','versionName: 4.1','versionName: 4.2')
