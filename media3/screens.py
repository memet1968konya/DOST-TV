from pathlib import Path
import re,sys
root=Path(sys.argv[1])/'smali/com/flextv/livestore/activities'
def hook(name,method,where,code):
 f=root/(name+'.smali')
 s=f.read_text()
 m=re.search(r'^\.method [^\n]* '+method+r'\([^\n]*\n    \.locals \d+\n.*?^\.end method',s,re.M|re.S)
 assert m,(f,method)
 t=m[0]
 if where=='end':
  i=t.rindex('    return-void')
 else:i=t.index('\n',t.index('.locals'))+1
 f.write_text(s[:m.start()]+t[:i]+code.replace('@','Lcom/flextv/livestore/activities/'+name+';')+'\n'+t[i:]+s[m.end():])
for name,call in [('HomeActivity','attach'),('SearchActivity','applySearch')]:
 hook(name,'onCreate','end','    invoke-static {p0}, Ltv/dost/media/Menu;->'+call+'(Landroid/app/Activity;)V')
for name in ['LiveActivity','LiveChannelActivity','MoviePlayerActivity','SeriesPlayerActivity']:
 hook(name,'playVideo','start','    invoke-static {p0}, Ltv/dost/media/Menu;->remember(Landroid/app/Activity;)V')
for name in ['LiveActivity','LiveChannelActivity']:
 hook(name,'dispatchKeyEvent','start','''
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
    move-result v0
    const/16 v1, 0x13
    if-eq v0, v1, :dost_vertical
    const/16 v1, 0x14
    if-ne v0, v1, :dost_original
    :dost_vertical
    iget-object v1, p0, @->recycler_channel:Lcom/flextv/livestore/view/LiveVerticalGridView;
    if-eqz v1, :dost_full
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z
    move-result v2
    if-eqz v2, :dost_full
    invoke-virtual {v1}, Landroid/view/View;->hasFocus()Z
    move-result v2
    if-eqz v2, :dost_original
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
    move-result v2
    if-nez v2, :dost_done
    invoke-virtual {v1}, Landroidx/recyclerview/widget/RecyclerView;->getAdapter()Landroidx/recyclerview/widget/RecyclerView$Adapter;
    move-result-object v2
    if-eqz v2, :dost_original
    invoke-virtual {v2}, Landroidx/recyclerview/widget/RecyclerView$Adapter;->getItemCount()I
    move-result v2
    if-lez v2, :dost_original
    invoke-virtual {v1}, Landroidx/leanback/widget/BaseGridView;->getSelectedPosition()I
    move-result v3
    const/16 v4, 0x13
    if-ne v0, v4, :dost_down
    add-int/lit8 v3, v3, -0x1
    if-gez v3, :dost_select
    add-int/lit8 v3, v2, -0x1
    goto :dost_select
    :dost_down
    add-int/lit8 v3, v3, 0x1
    if-lt v3, v2, :dost_select
    const/4 v3, 0x0
    :dost_select
    invoke-virtual {v1, v3}, Landroidx/leanback/widget/BaseGridView;->setSelectedPosition(I)V
    goto :dost_done
    :dost_full
    iget-boolean v1, p0, @->is_full:Z
    if-eqz v1, :dost_original
    iget-object v1, p0, @->ly_control:Landroidx/constraintlayout/widget/ConstraintLayout;
    if-eqz v1, :dost_original
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z
    move-result v1
    if-nez v1, :dost_original
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
    move-result v1
    if-nez v1, :dost_done
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getRepeatCount()I
    move-result v1
    if-nez v1, :dost_done
    iget-object v1, p0, @->epgChannels:Lio/realm/RealmResults;
    if-eqz v1, :dost_done
    invoke-virtual {v1}, Lio/realm/RealmResults;->size()I
    move-result v1
    if-lez v1, :dost_done
    const/16 v1, 0x13
    if-ne v0, v1, :dost_prev
    invoke-direct {p0}, @->playNextChannel()V
    goto :dost_done
    :dost_prev
    invoke-direct {p0}, @->playPreviousChannel()V
    :dost_done
    const/4 v0, 0x1
    return v0
    :dost_original
''')

# Ask the active Media3 player first. Keep the existing online search fallback.
for name in ['SeriesPlayerActivity','MoviePlayerActivity']:
 hook(name,'getSubtitleTrackFromVideo','start','''
    iget-object v0, p0, @->player:Lcom/google/android/exoplayer2/Player;
    invoke-static {p0, v0}, Ltv/dost/media/Engine;->subtitles(Landroid/app/Activity;Lcom/google/android/exoplayer2/Player;)Z
    move-result v0
    if-eqz v0, :dost_original_subtitles
    return-void
    :dost_original_subtitles
''')
