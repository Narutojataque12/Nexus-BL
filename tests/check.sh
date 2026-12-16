#!/usr/bin/env bash
# Compile and execute with the exact Rhino fork bundled in Nexus-BL.
set -euo pipefail
base=$(cd "$(dirname "$0")/.." && pwd)
engine=${1:?Path to the Nexus-Minecraft-PE checkout}
jar="$base/Nexus-BL/libs/smalljs.jar"
out=$(mktemp -d)
sources=("$base"/tests/*.java "$base/Nexus-BL/src/com/nexus/runtime/ManagedRuntime.java")
if [[ -n "${ECJ:-}" ]]; then
    java -jar "$ECJ" -proc:none -source 1.7 -target 1.7 -nowarn -cp "$jar" -d "$out" "${sources[@]}"
else
    javac -cp "$jar" -d "$out" "${sources[@]}"
fi
java -cp "$out:$jar" ManagedRuntimeTest
cd "$engine"
node sdk/build.js
node sdk/pack.js
java -cp "$out:$jar" EngineIntegration tests/rhino-integration.js tests/distribution.js tests/managed-integration.js
