from pathlib import Path
import re,sys
root=Path(sys.argv[1])
exo='Lcom/google/android/exoplayer2/ExoPlayer;'
builder=exo[:-1]+'$Builder;'
player=exo.replace('ExoPlayer','Player')
engine='Ltv/dost/media/Engine;'
count=0
for f in (root/'smali/com/flextv/livestore').rglob('*.smali'):
 s=f.read_text()
 if exo not in s: continue
 def build(m):
  global count
  count+=1
  return 'invoke-static {p0, '+m[1]+'}, '+engine+'->create(Landroid/content/Context;'+builder+')'+player
 s=re.sub(r'invoke-virtual \{(\w+)\}, '+re.escape(builder+'->build()'+exo),build,s)
 for name,target in [('setAudioAttributes','audio'),('addAnalyticsListener','analytics')]:
  s=re.sub(r'invoke-interface (\{[^}]+\}), '+re.escape(exo+'->'+name+'('),r'invoke-static \1, '+engine+'->'+target+'('+player,s)
 assert exo+'->' not in s
 f.write_text(s.replace(exo,player))
assert count==9,count
