set -eu
sed -i 's/"DOST TV/"MEVLANA ONE/g; s/"DOST \\u00b7/"MEVLANA ONE \\u00b7/g;s/-0xae1d39$/-0xa3184c/;s/-0x402d21$/-0x6091c/' dalvik/smali/tv/dost/local/{Dost,Lists,Pair}.smali dalvik/smali/tv/dost/media/Engind.smali
sed -i 's/"DOST TV"/"MEVLANA ONE"/;s/-0xefedea$/-0xf9ebda/' dalvik/smali_classes2/tv/dost/media/Menu.smali
java -Xmx1g -jar apktool.jar b -j 3 dalvik -o rebuilt.apk
