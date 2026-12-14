#!/bin/sh
# Compiles resources and Java sources into obj/java. Run from anywhere.
set -e
cd "$(dirname "$0")/.."
H=../herramientas
J="$H/jdk8/jdk8u514-b01/bin"
BT="$H/sdk/build-tools/28.0.3"
AJ="$H/sdk/platforms/android-21/android.jar"
AJRES="$H/sdk/platforms/android-23/android.jar"
O=obj/java
rm -rf "$O"; mkdir -p "$O/gen" "$O/classes"

"$BT/aapt.exe" package -f -m -J "$O/gen" -M AndroidManifest.xml \
  -S res -S ../aFileChooser/aFileChooser/res -S "$H/cardview/res" --auto-add-overlay \
  --extra-packages com.ipaulpro.afilechooser:android.support.v7.cardview -I "$AJRES"

for pkg in net.zhuoweizhang.mcpelauncher eu.chainfire.libsuperuser; do
  dir="$O/gen/$(echo $pkg | tr . /)"; mkdir -p "$dir"
  printf 'package %s;\npublic final class BuildConfig {\n  public static final boolean DEBUG = true;\n}\n' "$pkg" > "$dir/BuildConfig.java"
done

find src "$O/gen" ../aFileChooser/aFileChooser/src ../libsuperuser/libsuperuser/src -name '*.java' > "$O/sources.txt"
CP="$AJ;$(ls libs/*.jar | tr '\n' ';')"
"$J/javac.exe" -source 1.7 -target 1.7 -encoding utf-8 -nowarn -Xmaxerrs 500 \
  -cp "$CP" -d "$O/classes" "@$O/sources.txt"
