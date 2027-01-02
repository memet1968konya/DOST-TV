from pathlib import Path
import base64,lzma,hashlib,json
root=Path("tv53")
files=sorted((root/"release").glob("delta*"))
assert len(files)==19
cuts,extra=lzma.decompress(base64.b64decode(b''.join(p.read_bytes() for p in files))).split(b'\n',1)
raw=Path("candidate/unsigned.apk").read_bytes()
assert hashlib.sha256(raw).hexdigest()=="934593e7c983b4321c83db522b4428edf5e372a1b28b330997d12d7e48a4554b"
data=bytearray()
last=0
for end,pos,n in json.loads(cuts):
    data.extend(extra[last:end])
    data.extend(raw[pos:pos+n] if pos>=0 else data[-pos:-pos+n])
    last=end
assert hashlib.sha256(data).hexdigest()==json.loads((root/"update.json").read_text())["sha256"]
Path("next.apk").write_bytes(data)
