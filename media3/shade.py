# Keep Media3's Guava private. ExoPlayer 2 uses an older, binary-incompatible copy.
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
Path('isolated').mkdir(exist_ok=True)
for path in Path('new').glob('*.jar'):
 with ZipFile(path) as src, ZipFile('isolated/'+path.name,'w',ZIP_DEFLATED) as dst:
  for name in src.namelist():
   if not name.endswith('.class') or name.startswith('META-INF/') or name=='module-info.class':continue
   data=src.read(name).replace(b'com/google/common/',b'tv3/google/common/').replace(b'com.google.common.',b'tv3.google.common.')
   data=data.replace(b"com/google/thirdparty/",b"tv3/google/thirdparty/")
   name=name.replace("com/google/thirdparty/","tv3/google/thirdparty/")
   dst.writestr(name.replace('com/google/common/','tv3/google/common/'),data)
