from zipfile import ZipFile
# The app's R8-optimized SimpleBasePlayer only supports its built-in subclass.
# Keep the original API surface in a separate class for the Media3 adapter.
with ZipFile('old/exoplayer-common.jar') as src, ZipFile('isolated/adapter.jar','w') as dst:
 for name in src.namelist():
  if name.startswith('com/google/android/exoplayer2/SimpleBasePlayer'):
   dst.writestr(name.replace('SimpleBasePlayer','DostTVBasePlayer'),src.read(name).replace(b'SimpleBasePlayer',b'DostTVBasePlayer'))
