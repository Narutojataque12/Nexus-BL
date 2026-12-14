#!/bin/sh
# Rebuild, reinstall, launch on the phone and summarise the log.
cd "$(dirname "$0")/.."
A=herramientas/sdk/platform-tools/adb.exe; P=net.zhuoweizhang.mcpelauncher
(cd Nexus-BL && sh nexus-build/package-apk.sh 2>&1 | grep -E 'error|APK:') || exit 1
$A install -r --bypass-low-target-sdk-block Nexus-BL/obj/nexus-bl.apk || exit 1
$A logcat -c
$A shell am start -W -n $P/com.mojang.minecraftpe.MainActivity >/dev/null
$A shell sleep 12
$A logcat -d > log.txt
$A logcat -d -b crash > crash.txt
P1=$(grep -oE 'Start proc [0-9]+:net.zhuoweizhang' log.txt | tail -1 | grep -oE '[0-9]+')
echo "== pid $P1  reads=$(grep -c 'NEXUSDBG read' log.txt)"
grep -A60 "pid: $P1," crash.txt | grep -E 'signal |fault addr|Abort message| #(0[0-9]|1[0-4]) pc' | head -16 | cut -c33-300 | sed -E 's#/data/app/[^ ]*/lib/arm/##'
awk -v p="$P1" '$3==p && ($5=="W"||$5=="E")' log.txt | grep -E 'System.err|MinecraftPE|BlockLauncher/' | cut -c32-230 | tail -14
