#!/bin/sh
# Builds $APK. Needs the native build (ndk-build) done first.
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

MANIFEST=nexus-build/AndroidManifest.xml
KS=nexus-build/debug.keystore
APK=obj/nexus-bl.apk
if [ "${NEXUS_SIDEBAR:-0}" = 1 ]; then
  sed -e 's/package="net.zhuoweizhang.mcpelauncher"/package="com.nexus.lateral"/' \
      -e 's/android:label="Nexus"/android:label="Nexus"/' \
      -e 's/android:versionName="0.1-nexus"/android:versionName="0.2-nexus"/' \
      nexus-build/AndroidManifest.xml > "$P/AndroidManifest.xml"
  MANIFEST="$P/AndroidManifest.xml"
  KS=nexus-build/lateral.keystore
  APK=obj/nexus-lateral.apk
fi

"$BT/aapt.exe" package -f -M "$MANIFEST" -A nexus-build/assets \
  -S res -S ../aFileChooser/aFileChooser/res -S "$H/cardview/res" --auto-add-overlay \
  --extra-packages com.ipaulpro.afilechooser:android.support.v7.cardview -I "$AJRES" -F "$P/unaligned.apk"

# Game libraries are NOT packaged: they are loaded from the installed Minecraft.
cp libs/armeabi-v7a/*.so "$P/lib/armeabi-v7a/"
( cd "$P" && "../../$BT/aapt.exe" add unaligned.apk classes*.dex lib/armeabi-v7a/*.so >/dev/null )
"$BT/zipalign.exe" -f 4 "$P/unaligned.apk" "$P/aligned.apk"

[ -f "$KS" ] || "$J/keytool.exe" -genkeypair -keystore "$KS" -storepass android -keypass android \
  -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Nexus Debug"
"$J/java.exe" -jar "$BT/lib/apksigner.jar" sign --ks "$KS" --ks-pass pass:android --out $APK "$P/aligned.apk"
"$J/java.exe" -jar "$BT/lib/apksigner.jar" verify $APK
echo "APK: $(pwd)/$APK"