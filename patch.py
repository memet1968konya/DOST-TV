from pathlib import Path
import sys,shutil
r=Path(sys.argv[1])
def change(f,a,b):
 s=f.read_text()
 if s.count(a)!=1: raise ValueError((f,a,s.count(a)))
 f.write_text(s.replace(a,b))
change(r/'apktool.yml','versionCode: 42','versionCode: 43')
change(r/'apktool.yml','versionName: 3.9','versionName: 4.0')
base=r/'smali/com/flextv/livestore'
f=base/'dlgfragment/AddPlaylistDlgFragment.smali'
cls='Lcom/flextv/livestore/dlgfragment/AddPlaylistDlgFragment;'
helper='Ltv/dost/local/Dost;'
edit='Landroid/widget/EditText;'
a='    :cond_2\n    invoke-direct {p0}, '+cls+'->changeXCFormat()V'
change(f,a,'''    :cond_2
    iget v0, p0, @->playlist_position:I
    const/4 p2, -0x1
    if-ne v0, p2, :format_existing
    const/4 v0, 0x1
    iput-boolean v0, p0, @->is_xc:Z
    :format_existing
'''.replace('@',cls)+a.split('\n')[1])
change(f,'    return-object p1\n.end method','''    invoke-direct {p0}, @->dostServers()V
    return-object p1
.end method

.method private dostServers()V
    .locals 4
    iget v0, p0, @->playlist_position:I
    const/4 v1, -0x1
    if-ne v0, v1, :done
    iget-object v0, p0, @->et_name:$
    iget-object v1, p0, @->et_url:$
    iget-object v2, p0, @->et_username:$
    iget-object v3, p0, @->et_password:$
    invoke-static {v0, v1, v2, v3}, #->attach($$$$)V
    :done
    return-void
.end method'''.replace('@',cls).replace('$',edit).replace('#',helper))
a='    :cond_4\n    iget-object v0, p0, '+cls+'->sharedPreferenceHelper:'
change(f,a,'''    :cond_4
    iget v0, p0, @->playlist_position:I
    const/4 v1, -0x1
    if-ne v0, v1, :existing
    iget-object v1, p0, @->playlistName:Ljava/lang/String;
    iget-object v2, p0, @->playlistUrl:Ljava/lang/String;
    invoke-static {v1, v2}, #->local(Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, @->OnGetResponseResult(Lorg/json/JSONObject;I)V
    return-void
    :existing
'''.replace('@',cls).replace('#',helper)+a.split('\n')[1])
f=base/'activities/HomeActivity.smali'
a='    invoke-virtual {p0, p1}, Landroidx/appcompat/app/AppCompatActivity;->setContentView(I)V'
change(f,a,a+'\n    invoke-static {p0}, '+helper+'->updates(Landroid/app/Activity;)V')
shutil.copyfile('dex/classes.dex',r/'classes4.dex')
