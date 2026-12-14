---
name: nexus-port-estado
description: Meta, decisiones y estado del port de Nexus sobre BlockLauncher (a 2026-12-14); como compilar y probar
metadata:
  type: project
---

Meta del usuario (habla español): recrear actualizado su antiguo Nexus v0.3.1 (mensajes [Nexus] en el chat, carga de mods, /storage/emulated/0/Nexus/Mods) para Minecraft PE 1.0.9 en un Tecno Spark Go 2024 (Android 14, armeabi-v7a).

Ruta: copia `i:\LauncherMCP\Nexus-BL` (rama nexus-1.0.9 desde BlockLauncher 3ef3c61, cambios sin commit). Probar con `sh herramientas/probar.sh`; antes, ndk-build r10e si cambia C++.

Estado: el juego abre, crea mundos, menu de la llave y opciones funcionan, ajustes se guardan, pantalla completa. Siguiente: probar ModPE (script "[Nexus] Hola"); el motor de scripts reporta simbolos ausentes en 1.0.9. Luego integrar la capa Nexus.

**How to apply:** Nexus BL comparte los mundos de /sdcard/games/com.mojang con el Minecraft real (copia en i:\LauncherMCP\copia-mundos). El telefono oculta logs info nativos y su buffer es pequeño (`adb logcat -G 16M`). MAX_FAILS=1000 evita el modo seguro, que desactiva los parches.
