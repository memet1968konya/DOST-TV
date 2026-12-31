"""ART requires sorted, unique DEX strings in UTF-16 code unit order."""
import struct
import sys
import zipfile

def check(data, name):
    count, start = struct.unpack_from('<II', data, 56)
    last = None
    for i in range(count):
        pos, = struct.unpack_from('<I', data, start + 4*i)
        while data[pos] & 128:
            pos += 1
        raw = data[pos+1:data.index(b'\0',pos+1)]
        key = raw.replace(b'\xc0\x80', b'\x00')
        # Modified UTF-8 stores each UTF-16 unit separately. After normalizing
        # NUL the lexicographic byte order matches the order of those units.
        if last is not None and key <= last:
            raise ValueError(f'{name}: invalid string ordering at index {i}')
        last = key
    print(name, count, 'strings OK')

with zipfile.ZipFile(sys.argv[1]) as apk:
    for name in apk.namelist():
        if name.startswith('classes') and name.endswith('.dex'):
            check(apk.read(name), name)
    local = apk.read('classes4.dex')
    if b'Ltv/dost/local/Lists;' not in local or b'download/media3/update.json' not in local:
        raise ValueError('Missing playlist code or update URL')
