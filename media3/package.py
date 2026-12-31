from struct import pack,pack_into,unpack_from
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import hashlib,zlib
src=Path('base.apk')
assert hashlib.sha256(src.read_bytes()).hexdigest()=='f959991b2d55c2fc3fe8c2b56369394fbe631af454e83b13f5c2b5fa859977ed'
z=ZipFile(src)
b=bytearray(z.read('AndroidManifest.xml'))
def u(i):return unpack_from('<I',b,i)[0]
def w(i,v):pack_into('<I',b,i,v)
def e(s):return s.encode('utf-16le')
b=b.replace(e('apphosts.ibo39.dost.panel'),e('apphosts.ibo39.dost.media'))
b=b.replace(e('4.2')+bytes(2),e('4.5')+bytes(2))
n=u(16); off=8+u(28); end=8+u(12)
def string(i):
 if i>=n:return ''
 p=off+u(36+i*4)
 return b[p+2:p+2+2*unpack_from('<H',b,p)[0]].decode('utf-16le')
p=end
activities=[]
while p<len(b):
 if u(p)&65535==258:
  tag=string(u(p+20))
  for j in range(p+36,p+36+20*(u(p+28)&65535),20):
   k=string(u(j+4));v=u(j+16)
   if tag=='manifest' and k=='versionCode':w(j+16,48)
   if tag=='application' and k=='label':
    w(j+8,n);w(j+12,0x03000008);w(j+16,n)
   if tag=='activity' and k=='name' and string(v)=='com.flextv.livestore.activities.HomeActivity':
    at=p+u(p+4)
    assert u(at)&65535==259
    after=at+u(at+4)
    for index in (n+1,n+2):
     node=b[p:after]
     pack_into('<I',node,j-p+8,index)
     pack_into('<I',node,j-p+16,index)
     activities.append(node)
 p+=u(p+4)
assert len(activities)==2
b[after:after]=b''.join(activities)
extra=bytearray()
offsets=bytearray()
for name in ['DOST TV 4.5','at.dizi.rehber.Ana','at.dizi.rehber.Oynat']:
 offsets+=pack('<I',end-off+len(extra))
 extra+=pack('<H',len(name))+e(name)+bytes(2)
extra+=bytes(-len(extra)%4)
b[end:end]=extra
b[36+n*4:36+n*4]=offsets
w(16,n+3);w(28,off-8+len(offsets));w(12,end-8+len(offsets)+len(extra));w(4,len(b))
with ZipFile('unsigned.apk','w',ZIP_DEFLATED) as out:
 for f in z.infolist():
  if f.filename.startswith('META-INF/') and f.filename.endswith(('.MF','.SF','.RSA','.DSA','.EC')):continue
  data=z.read(f)
  if f.filename=='AndroidManifest.xml':data=b
  if f.filename=='classes.dex':data=ZipFile('mod2.apk').read(f.filename)
  if f.filename=='classes4.dex':
   assert data.count(b'latest/download/update.json')==1
   data=bytearray(data.replace(b'latest/download/update.json',b'download/media3/update.json'))
   data[12:32]=hashlib.sha1(data[32:]).digest()
   pack_into('<I',data,8,zlib.adler32(data[12:]))
  out.writestr(f,data)
 for i,file in enumerate(sorted(Path('dex').glob('classes*.dex')),5):
  out.write(file,'classes%d.dex'%i)
 for f in (Path(__file__).parent/'assets').iterdir():out.write(f,'assets/'+f.name)
