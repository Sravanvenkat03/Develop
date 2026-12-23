#!/bin/sh
# Needs: android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange and a JDK
set -e
: "${KS_PASS:?Set KS_PASS to your signing keystore password}"
export KS_PASS
cd "$(dirname "$0")"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build && mkdir -p build/gen build/classes
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I $J
javac -nowarn -encoding UTF-8 -source 8 -target 8 -classpath $J -d build/classes src/in/panta/sahayi/*.java build/gen/in/panta/sahayi/R.java
dalvik-exchange --dex --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -I $J -F build/unsigned.apk
(cd build && aapt add unsigned.apk classes.dex >/dev/null)
zipalign -f 4 build/unsigned.apk build/aligned.apk
[ -f signing.keystore ] || keytool -genkeypair -keystore signing.keystore -storepass "$KS_PASS" -keypass "$KS_PASS" -alias app -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Panta Sahayi"
apksigner sign --ks signing.keystore --ks-pass env:KS_PASS --out build/PantaSahayi.apk build/aligned.apk
apksigner verify build/PantaSahayi.apk
echo OK
