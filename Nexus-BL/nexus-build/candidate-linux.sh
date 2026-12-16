#!/usr/bin/env bash
# Assemble a separate local Android test application from the two checkouts.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${BT:?Android build-tools 28.0.3}" "${API21:?android.jar}" "${API23:?android.jar}" "${ECJ:?Eclipse compiler jar}"
: "${ENGINE:?Path to Nexus-Minecraft-PE/build/Nexus.js}"
grep -Fq 'var VERSION = "1.0.0-rc.1";' "$ENGINE"
mkdir -p obj
work=$(mktemp -d "$PWD/obj/candidate.XXXXXX")
mkdir -p "$work"/{gen,classes,assets,lib/armeabi-v7a}
cp nexus-build/assets/{Nexus-LICENSE.txt,startup.images} "$work/assets"
cp "$ENGINE" "$work/assets/Nexus_V1.0.0-rc.1.js"
for name in gnustl_shared mcpelauncher mcpelauncher_lite mcpelauncher_tinysubstrate; do
    cp "libs/armeabi-v7a/lib$name.so" "$work/lib/armeabi-v7a/"
done
resources=(-S res -S ../aFileChooser/aFileChooser/res -S ../herramientas/cardview/res
    --auto-add-overlay --extra-packages com.ipaulpro.afilechooser:android.support.v7.cardview -I "$API23")
"$BT/aapt" package -f -m -J "$work/gen" -M AndroidManifest.xml "${resources[@]}"
for pkg in net.zhuoweizhang.mcpelauncher eu.chainfire.libsuperuser; do
    dir="$work/gen/${pkg//.//}"
    mkdir -p "$dir"
    printf 'package %s;\npublic final class BuildConfig { public static final boolean DEBUG = true; }\n' "$pkg" > "$dir/BuildConfig.java"
done
find src "$work/gen" ../aFileChooser/aFileChooser/src ../libsuperuser/libsuperuser/src -name '*.java' -printf '"%p"\n' > "$work/sources.txt"
cpj="$API21"
for jar in libs/*.jar; do cpj="$cpj:$jar"; done
java -jar "$ECJ" -source 1.7 -target 1.7 -proc:none -encoding utf-8 -nowarn -cp "$cpj" -d "$work/classes" "@$work/sources.txt"
java -jar "$BT/lib/dx.jar" --dex --multi-dex --output="$work" "$work/classes" libs/*.jar
sed -e 's/package="net.zhuoweizhang.mcpelauncher"/package="com.nexus.candidate"/' \
    -e 's/android:label="Nexus"/android:label="Nexus RC"/' \
    -e 's/android:versionName="0.1-nexus"/android:versionName="1.0.0-rc.1"/' \
    nexus-build/AndroidManifest.xml > "$work/AndroidManifest.xml"
"$BT/aapt" package -f -M "$work/AndroidManifest.xml" -A "$work/assets" "${resources[@]}" -F "$work/unsigned.apk"
(cd "$work" && "$BT/aapt" add unsigned.apk classes*.dex lib/armeabi-v7a/*.so)
"$BT/zipalign" -f 4 "$work/unsigned.apk" "$work/aligned.apk"
ks=nexus-build/candidate.keystore
if [[ ! -f "$ks" ]]; then
    keytool -genkeypair -keystore "$ks" -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Nexus RC Debug"
fi
java -jar "$BT/lib/apksigner.jar" sign --ks "$ks" --ks-pass pass:android --out "$work/Nexus-RC.apk" "$work/aligned.apk"
java -jar "$BT/lib/apksigner.jar" verify --verbose "$work/Nexus-RC.apk"
"$BT/zipalign" -c 4 "$work/Nexus-RC.apk"
unzip -p "$work/Nexus-RC.apk" assets/Nexus_V1.0.0-rc.1.js | cmp - "$ENGINE"
cp "$work/Nexus-RC.apk" obj/Nexus-RC.apk
