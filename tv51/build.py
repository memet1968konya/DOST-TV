import zipfile as z,struct,hashlib,sys,zlib,pathlib
from pathlib import Path
sys.path.insert(0,'tv50/src')
from patch50 import strings,elements,u32,put32
def manifest(data):
 b=bytearray(data)
 vals,offsets=strings(b)
 a=next(a for t,a in elements(b) if t=='manifest')
 assert u32(b,a['versionCode']+16)==53
 put32(b,a['versionCode']+16,54)
 i=u32(b,a['versionName']+16)
 p,n,enc=offsets[i]
 assert vals[i]=='5.0'
 b[p:p+n]='5.1'.encode(enc)
 for t,a in elements(b):
  if t=='application' and 'extractNativeLibs' in a:put32(b,a['extractNativeLibs']+16,0xffffffff)
 return b
def legacy(data):
 b=bytearray(data.replace(b'Ltv/dost/media/Engine',b'Ltv/dost/media/Engind'))
 assert b!=data
 b[12:32]=hashlib.sha1(b[32:]).digest()
 put32(b,8,zlib.adler32(b[12:]))
 return b
def web(data):
 old=b'vid.currentTime=Math.max(0,Math.min(vid.duration-2,vid.currentTime+sn));'
 assert data.count(old)==1
 return data.replace(old,b'{var now=Date.now();if(!vid.__dostStep||now-vid.__dostStep>=480){vid.__dostStep=now;vid.currentTime=Math.max(0,Math.min(vid.duration-2,vid.currentTime+(sn<0?-5:5)));}}')
with z.ZipFile("base.apk") as src,z.ZipFile("raw.apk","w",compression=z.ZIP_DEFLATED) as out:
 for info in src.infolist():
  name=info.filename
  if name.startswith('META-INF/') and name.endswith(('.RSA','.SF','.DSA','.EC','MANIFEST.MF')):continue
  data=src.read(info)
  if name=='classes4.dex':data=legacy(data)
  if name=='AndroidManifest.xml':data=manifest(data)
  if name=='assets/buyut.js':data=web(data)
  info.extra=b''
  out.writestr(info,data)
 out.write('dex/classes.dex','classes6.dex')
 for path in sorted(Path('libs').glob('*.aar')):
  with z.ZipFile(path) as aar:
   for n in aar.namelist():
    if n.startswith('jni/') and n.endswith('.so'):out.writestr('lib/'+n[4:],aar.read(n))
 out.write('tv51/NOTICE.txt','assets/player-notices.txt')
with z.ZipFile('raw.apk') as apk:
 for abi in ('arm64-v8a','armeabi-v7a','x86','x86_64'):
  for lib in ('vlc','vlcjni','ijkplayer','ijkffmpeg','ijksdl'):assert 'lib/'+abi+'/lib'+lib+'.so' in apk.namelist()
 assert len(apk.namelist())==len(set(apk.namelist()))

