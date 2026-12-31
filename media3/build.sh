#!/usr/bin/env bash
set -euo pipefail
src="$(cd "$(dirname "$0")" && pwd)"
version=${1:-$(cat "$src/version")}
[[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
output=$PWD
bt="$ANDROID_HOME/build-tools/35.0.0"
lib="$ANDROID_HOME/platforms/android-35/android.jar"
work=$(mktemp -d)
cd "$work"
mkdir new old dex classes
cat "$src"/../apk-parts/part-* >base.apk
echo 'f959991b2d55c2fc3fe8c2b56369394fbe631af454e83b13f5c2b5fa859977ed  base.apk'|sha256sum -c -
get(){ curl --retry 3 -fsSL "$1" -o "$2"; }
get https://github.com/iBotPeaches/Apktool/releases/download/v2.11.1/apktool_2.11.1.jar apktool.jar
echo '56d59c524fc764263ba8d345754d8daf55b1887818b15cd3b594f555d249e2db  apktool.jar'|sha256sum -c -
aar(){
 get "https://dl.google.com/dl/android/maven2/$1/$2/$3/$2-$3.aar" "$4/$2.aar"
 unzip -p "$4/$2.aar" classes.jar > "$4/$2.jar"
}
for mod in common container datasource decoder extractor database exoplayer exoplayer-hls exoplayer-dash exoplayer-rtsp exoplayer-smoothstreaming; do
 aar androidx/media3 media3-$mod "$version" new
done
for mod in common core; do aar com/google/android/exoplayer exoplayer-$mod 2.18.6 old; done
repo=https://repo.maven.apache.org/maven2/com/google/guava
get "$repo/guava/31.1-android/guava-31.1-android.jar" old/guava.jar
get "$repo/guava/33.3.1-android/guava-33.3.1-android.jar" new/guava.jar
get "$repo/failureaccess/1.0.2/failureaccess-1.0.2.jar" new/failure.jar
get https://dl.google.com/dl/android/maven2/androidx/concurrent/concurrent-futures/1.1.0/concurrent-futures-1.1.0.jar old/futures.jar
python3 "$src/shade.py"
python3 "$src/adapter.py"
get https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar ecj.jar
java -jar ecj.jar -proc:none -nowarn -1.8 -cp "$(echo old/*.jar isolated/*.jar "$lib"|tr ' ' :)" -d classes "$src"/*.java
java -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 21 --lib "$lib" --classpath old/futures.jar --classpath old/guava.jar --classpath old/exoplayer-common.jar --classpath old/exoplayer-core.jar --output dex isolated/*.jar $(find classes -name '*.class')
java -jar apktool.jar d -r base.apk -o decoded
python3 "$src/patch.py" decoded
python3 "$src/screens.py" decoded
python3 "$src/feed.py" decoded
java -jar apktool.jar b decoded -o mod2.apk
python3 "$src/package.py"
"$bt/zipalign" -P 16 4 unsigned.apk "$output/media3-unsigned.apk"
python3 "$src/verify.py" "$output/media3-unsigned.apk"
