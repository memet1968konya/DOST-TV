from pathlib import Path
import sys
r=Path(sys.argv[1])
f=r/'smali/androidx/fragment/app/FragmentActivity.smali'
s=f.read_text()
for method,action in [('onResume','start'),('onPause','stop')]:
    anchor='    invoke-super {p0}, Landroid/app/Activity;->'+method+'()V'
    assert s.count(anchor)==1
    s=s.replace(anchor,anchor+'''
    instance-of v0, p0, Lcom/flextv/livestore/activities/ChangePlaylistActivity;
    if-eqz v0, :skip_pair
    invoke-static {p0}, Ltv/dost/local/Pair;->'''+action+'''(Landroid/app/Activity;)V
    :skip_pair
''')
f.write_text(s)
f=r/'AndroidManifest.xml'
s=f.read_text().replace('apphosts.ibo39.dost.dnstest','apphosts.ibo39.dost').replace('apphosts.ibo39.dost','apphosts.ibo39.dost.panel').replace('android:allowBackup="true"','android:allowBackup="false"')
f.write_text(s)
f=r/'res/values/strings.xml'
f.write_text(f.read_text().replace('name="app_name">Dost TV<','name="app_name">DOST TV Panel<').replace('name="app_name">DOST TV DNS Test<','name="app_name">DOST TV Panel<'))
f=r/'apktool.yml'
f.write_text(f.read_text().replace('versionName: 4.0','versionName: 4.1').replace('versionCode: 43','versionCode: 44'))
