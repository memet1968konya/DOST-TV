"""Rebrand the offline screen and suppress only the playback spinner; preserve all DEX."""
import argparse, hashlib, io, struct, zipfile
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

BASE_HASH = "dd52e921fd77c8b3782b25451cc3adf29125c94161648932858cd7d28d8d7562"
OFFLINE = "res/drawable/def_image.png"
LOADER = "res/drawable/loader.gif"
PLAYER_XMLS = ("res/layout/exo_styled_player_view.xml", "res/layout/exo_player_view.xml")

def u16(b, p): return struct.unpack_from("<H", b, p)[0]
def u32(b, p): return struct.unpack_from("<I", b, p)[0]
def put32(b, p, x): struct.pack_into("<I", b, p, x)

def strings(b):
    p = 8
    if u16(b,p) != 1: raise ValueError("Missing XML string pool")
    data = p + u32(b,p+20)
    utf8 = bool(u32(b,p+16) & 256)
    result, offsets = [], []
    for i in range(u32(b,p+8)):
        pos = data + u32(b,p+u16(b,p+2)+4*i)
        if utf8:
            for _ in range(2):
                size = b[pos]; pos += 1
                if size & 128:
                    size = ((size & 127) << 8) | b[pos]; pos += 1
            enc = "utf-8"
        else:
            size = u16(b,pos); pos += 2
            if size & 32768:
                size = ((size & 32767) << 16) | u16(b,pos); pos += 2
            size *= 2; enc = "utf-16le"
        result.append(b[pos:pos+size].decode(enc))
        offsets.append((pos,size,enc))
    return result, offsets

def elements(b):
    values,_=strings(b)
    p=8
    while p<len(b):
        size=u32(b,p+4)
        if size<8 or p+size>len(b): raise ValueError("Malformed XML")
        if u16(b,p)==0x102:
            tag = values[u32(b,p+20)]
            off = p+16+u16(b,p+24)
            stride=u16(b,p+26)
            yield tag, {values[u32(b,off+i*stride+4)]:off+i*stride for i in range(u16(b,p+28))}
        p+=size

def manifest(raw):
    b=bytearray(raw)
    values, offsets = strings(b)
    attrs = [a for t,a in elements(b) if t=="manifest"]
    if len(attrs)!=1: raise ValueError("Missing manifest")
    a=attrs[0]; code=a["versionCode"]; name=a["versionName"]
    assert u32(b,code+16)==52 and b[name+15]==3
    i=u32(b,name+16); assert values[i]=="4.9"
    p,n,enc=offsets[i]; encoded="5.0".encode(enc)
    assert len(encoded)==n
    b[p:p+n]=encoded
    put32(b,code+16,53)
    return bytes(b)

def hide_buffer_spinner(raw):
    b=bytearray(raw)
    nodes=[a for t,a in elements(b) if t=="ProgressBar" and
           "id" in a and u32(b,a["id"]+16)==0x7f0b0136]
    if len(nodes)!=1: raise ValueError("Unexpected player buffering indicator")
    # Keep the view and its ID for ExoPlayer logic, but measure it at 0dp.
    for key in ("layout_width","layout_height"):
        off=nodes[0][key]
        b[off+15]=5
        put32(b,off+16,0)
    return bytes(b)

def offline_image():
    image=Image.new("RGB",(986,540),"#111316")
    draw=ImageDraw.Draw(image)
    regular="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    bold="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
    draw.rounded_rectangle((462,118,524,124),radius=3,fill="#ff806b")
    draw.text((493,205),"Kanal Bakımda",font=ImageFont.truetype(bold,55),fill="#ffffff",anchor="mm")
    draw.text((493,291),"Sender in Wartung",font=ImageFont.truetype(regular,37),fill="#e1e4eb",anchor="mm")
    draw.text((493,345),"Channel under maintenance",font=ImageFont.truetype(regular,32),fill="#adb5c2",anchor="mm")
    out=io.BytesIO();image.save(out,format="PNG",optimize=True)
    return out.getvalue()

def clear_loader():
    image=Image.new("P",(264,264),0)
    image.putpalette([0]*768)
    out=io.BytesIO()
    image.save(out,format="GIF",transparency=0)
    assert Image.open(io.BytesIO(out.getvalue())).convert("RGBA").getchannel("A").getextrema()==(0,0)
    return out.getvalue()

def patch(source,dest):
    if hashlib.sha256(Path(source).read_bytes()).hexdigest()!=BASE_HASH:
        raise ValueError("Not the verified DOST TV 4.9 release")
    changes={OFFLINE:offline_image(),LOADER:clear_loader()}
    with zipfile.ZipFile(source) as src:
        changes["AndroidManifest.xml"]=manifest(src.read("AndroidManifest.xml"))
        for path in PLAYER_XMLS: changes[path]=hide_buffer_spinner(src.read(path))
        with zipfile.ZipFile(dest,"w") as out:
            for item in src.infolist():
                # Remove stale v1 signatures. Rebuilding removes the previous APK signing block.
                name=item.filename
                if name.upper().startswith("META-INF/") and name.upper().endswith((".RSA",".DSA",".EC",".SF","MANIFEST.MF")):
                    continue
                item.extra=b""
                out.writestr(item,changes.get(name,src.read(name)))
    with zipfile.ZipFile(source) as old,zipfile.ZipFile(dest) as new:
        assert new.testzip() is None
        for item in new.namelist():
            if item not in changes: assert old.read(item)==new.read(item),item
        assert set(changes).issubset(new.namelist())
    print("Verified: five targeted resource/manifest changes; all DEX and other files unchanged.")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("source");parser.add_argument("dest")
    args=parser.parse_args();patch(args.source,args.dest)
