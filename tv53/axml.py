"""Rebrand the offline screen and suppress only the playback spinner; preserve all DEX."""
import argparse, hashlib, io, struct, zipfile
from pathlib import Path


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


