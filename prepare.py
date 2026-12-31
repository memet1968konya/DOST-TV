from pathlib import Path
import sys,hashlib,subprocess,os,tempfile
src=Path(sys.argv[1]).resolve()
if hashlib.sha256(src.read_bytes()).hexdigest()!='3475ff1caff5d5d9d1dad47013c649c8863431bdb422bc7ad8345ea205d9a99f':
    raise ValueError('3.9 APK doğrulanamadı')
out=Path('DOST-TV-4.3-unsigned.apk').resolve()
if out.exists():raise FileExistsError(out)
here=Path(__file__).resolve().parent
sdk=Path(os.environ['ANDROID_HOME']).resolve()
android=sdk/'platforms/android-35/android.jar'
tools=sdk/'build-tools'/os.environ.get('BUILD_TOOLS','35.0.0')
def run(*a):subprocess.run(list(map(str,a)),check=True)
with tempfile.TemporaryDirectory() as tmp:
    os.chdir(tmp)
    Path('classes').mkdir()
    Path('dex').mkdir()
    run('javac','-source','8','-target','8','-encoding','UTF-8','-classpath',android,'-d','classes',here/'Dost.java',here/'Pair.java',here/'Lists.java')
    run('java','-cp',tools/'lib/d8.jar','com.android.tools.r8.D8','--min-api','21','--lib',android,'--output','dex',*Path('classes').rglob('*.class'))
    run('apktool','d',src,'-o','decoded')
    run(sys.executable,here/'patch.py','decoded')
    run(sys.executable,here/'pairpatch.py','decoded')
    run(sys.executable,here/'persist.py','decoded')
    run(sys.executable,here/'launcher.py','decoded','--standalone')
    run('apktool','b','decoded','-o','main.apk')
    run(tools/'zipalign','-p','4','main.apk',out)
    os.chdir(here)
