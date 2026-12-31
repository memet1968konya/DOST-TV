import hashlib,zlib,struct
from pathlib import Path
def brand(n,d):
 if n=='classes5.dex':
  assert d.count(b'Ltv/dost/media/Engine;')==1
  d=bytearray(d.replace(b'Ltv/dost/media/Engine;',b'Ltv/dost/media/Enginf;'))
  d[12:32]=hashlib.sha1(d[32:]).digest()
  struct.pack_into('<I',d,8,zlib.adler32(d[12:]))
 if n=='AndroidManifest.xml':
  d=bytearray(d.replace('4.8'.encode('utf-16le'),'4.9'.encode('utf-16le')))
  k=d.index(bytes.fromhex('02011000'),8+struct.unpack_from('<I',d,12)[0])
  for i in range(k+36,k+36+20*struct.unpack_from('<H',d,k+28)[0],20):
   if struct.unpack_from('<I',d,i+16)[0]==51 and d[i+15]==16:
    struct.pack_into('<I',d,i+16,52)
 if n in ['assets/home.html','assets/index.html']:
  d=d.replace(b'logo.svg',b'dost.png').replace(b'ECHO',b'DOST TV')
 if n=='assets/stil.css':d=d.replace(b'#ffc94d',b'#ff806b')
 if n=="assets/home.html":d=d.replace(b"</style>",Path("look.css").read_bytes()+b"</style>")
 if n=="assets/home.js":d=d.replace(b"WEBDIZI",b"Web Dizi").replace(b"Serie",b"Series").replace(b"'Live'",b"'Live TV'")
 if n=='res/drawable/background1.jpg':return Path('branding/bg.jpg').read_bytes()
 if n.endswith('/banner.png'):return Path('branding/banner.png').read_bytes()
 if n.endswith('/launcher_logo.png') or ('mipmap-' in n and 'ic_launcher' in n and n.endswith('.png')):return Path('branding/icon.png').read_bytes()
 if n.endswith('/home_logo.png'):return Path('branding/dost.png').read_bytes()
 if n.endswith(('.xml','.arsc')) and not n.startswith('assets/'):
  for x,y in [('cc1b5e20','cc1a1e25'),('aa1b5e20','aa1a1e25'),('ff49f436','ff809aff'),('ff008000','ff405bb8'),('ff86c739','ff809aff'),('ff03dac6','ff859aff'),('ff03dac5','ff859aff'),('ff008577','ff374fa2'),('ff7fa87f','ff809aff'),('66009688','664760ba')]:
   d=d.replace(bytes.fromhex(x)[::-1],bytes.fromhex(y)[::-1])
 return d
