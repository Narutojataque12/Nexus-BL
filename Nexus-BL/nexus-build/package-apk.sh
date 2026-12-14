#!/bin/sh
# Builds obj/nexus-bl.apk. Needs the native build (ndk-build) done first.
set -e
cd "$(dirname "$0")/.."
sh nexus-build/compile-java.sh
H=../herramientas
J="$H/jdk8/jdk8u514-b01/bin"
BT="$H/sdk/build-tools/28.0.3"
AJRES="$H/sdk/platforms/android-23/android.jar"
O=obj/java; P=obj/apk
rm -rf "$P"; mkdir -p "$P/lib/armeabi-v7a"

"$J/java.exe" -jar "$BT/lib/dx.jar" --dex --multi-dex --output="$P" "$O/classes" libs/*.jar

"$BT/aapt.exe" package -f -M nexus-build/AndroidManifest.xml -A nexus-build/assets \
  -S res -S ../aFileChooser/aFileChooser/res -S "$H/cardview/res" --auto-add-overlay \
  --extra-packages com.ipaulpro.afilechooser:android.support.v7.cardview -I "$AJRES" -F "$P/unaligned.apk"

# Game libraries are NOT packaged: they are loaded from the installed Minecraft.
cp libs/armeabi-v7a/*.so "$P/lib/armeabi-v7a/"
( cd "$P" && "../../$BT/aapt.exe" add unaligned.apk classes*.dex lib/armeabi-v7a/*.so >/dev/null )
"$BT/zipalign.exe" -f 4 "$P/unaligned.apk" "$P/aligned.apk"

KS=nexus-build/debug.keystore
[ -f "$KS" ] || "$J/keytool.exe" -genkeypair -keystore "$KS" -storepass android -keypass android \
  -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Nexus Debug"
"$J/java.exe" -jar "$BT/lib/apksigner.jar" sign --ks "$KS" --ks-pass pass:android --out obj/nexus-bl.apk "$P/aligned.apk"
"$J/java.exe" -jar "$BT/lib/apksigner.jar" verify obj/nexus-bl.apk
echo "APK: $(pwd)/obj/nexus-bl.apk"
