from visual import brand
import struct,zipfile,pathlib
def manifest(data):
    b=bytearray(data)
    u=lambda i:struct.unpack_from('<I',b,i)[0]
    put=lambda i,x:struct.pack_into('<I',b,i,x)
    start=8+u(28)
    assert u(24)==u(20)==0
    table=bytearray()
    for i in range(u(16)):
        p=start+u(36+i*4)
        l=struct.unpack_from('<H',b,p)[0]
        s=b[p+2:p+2+l*2].decode('utf-16le')
        s={'com.andyhax.MainActivity':'com.flextv.livestore.MainActivity','com.flextv.livestore.MainActivity':'com.andyhax.MainActivity','android.permission.DISABLE_KEYGUARD':'android.permission.REQUEST_INSTALL_PACKAGES'}.get(s,s)
        s=s.replace('apphosts.ibo39.dost.media','apphosts.ibo39.dost.tvnew')
        put(36+i*4,len(table))
        x=s.encode('utf-16le')
        table+=struct.pack('<H',len(x)//2)+x+b'\0\0'
    table+=bytes(-len(table)%4)
    b[start:8+u(12)]=table
    put(12,start+len(table)-8)
    put(4,len(b))
    return b
with zipfile.ZipFile('media3-unsigned.apk') as src,zipfile.ZipFile('raw.apk','w') as dst:
    for info in src.infolist():
        d=src.read(info)
        if info.filename=='AndroidManifest.xml':d=manifest(d)
        if info.filename=='classes4.dex':d=pathlib.Path('dex/classes.dex').read_bytes()
        info.extra=b''
        if info.filename!="assets/logo.svg":dst.writestr(info,brand(info.filename,d))
    dst.write("branding/dost.png","assets/dost.png")
