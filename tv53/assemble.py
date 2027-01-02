from axml import *
import re,sys
source=Path(sys.argv[1])
art=Path(__file__).resolve().parent
def manifest(data):
 b=bytearray(data)
 v,o=strings(b)
 a=next(a for t,a in elements(b) if t=="manifest")
 assert u32(b,a["versionCode"]+16)==55
 put32(b,a['versionCode']+16,56)
 for old,new in [('DOST TV 4.9','MEVLANA ONE'),('5.2','5.3')]:
  p,n,enc=o[v.index(old)]
  assert len(new.encode(enc))==n
  b[p:p+n]=new.encode(enc)
 return b
colors={'809aff':'5ce7b4','405bb8':'08624e','859aff':'f8c36a','374fa2':'08624e','1a1e25':'0d2439','101216':'061426','f44336':'08624e','ffeb3b':'f8c36a','03a9f4':'5ce7b4','124177':'103343','291b32':'0d2439','028bf8':'00865e','fde407':'f8c36a','ff806b':'f8c36a','272c34':'11334a','f1f2f4':'faf4de','23272e':'103343','1e2229':'0d2439'}
def typed(m):
 key=m[2][::-1].hex()
 return m[1]+bytes.fromhex(colors.get(key,key))[::-1]+m[3]
with zipfile.ZipFile(source) as src,zipfile.ZipFile('rebuilt.apk') as dex,zipfile.ZipFile('raw.apk','w') as dest:
 for entry in src.infolist():
  f=entry.filename
  b=src.read(entry)
  if f=='AndroidManifest.xml':b=manifest(b)
  elif f in ['classes4.dex','classes5.dex']:
   new=dex.read('classes.dex' if f=='classes4.dex' else 'classes2.dex')
   assert u32(new,96)==u32(b,96)
   b=new
  elif f in ['assets/dost.png','res/drawable/home_logo.png']:b=(art/'horizontal.png').read_bytes()
  elif f.endswith('/banner.png'):b=(art/'banner.png').read_bytes()
  elif f==OFFLINE:b=(art/'offline.png').read_bytes()
  elif f=='res/drawable/background1.jpg':b=(art/'navy.jpg').read_bytes()
  elif f=='res/drawable/launcher_logo.png' or re.fullmatch('res/mipmap-.*/ic_launcher.*[.]png',f):b=(art/('foreground.png' if 'foreground' in f else 'icon.png')).read_bytes()
  elif f in ('assets/home.html','assets/index.html'):
   b=b.replace(b'DOST TV',b'MEVLANA ONE').replace(b'</body>',b'<style>'+ (art/'theme.css').read_bytes()+b'</style></body>')
  elif f=='assets/stil.css':
   for k,v in colors.items():b=b.replace(('#'+k).encode(),('#'+v).encode())
  elif f=='resources.arsc' or f.endswith('.xml') and b[:4]==bytes.fromhex('03000800'):
   b=b.replace(b'DOST TV Panel',b'MEVLANA ONE  ')
   b=re.sub(rb'(\x08\x00\x00[\x1c-\x1f])(...)(.)',typed,b,flags=re.S)
  entry.extra=b''
  dest.writestr(entry,b)
