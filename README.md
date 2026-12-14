# Proyecto Nexus Launcher (actualizado el 14 de diciembre de 2026)

## Lo que NO está en este repositorio

Por derechos de autor y seguridad, no se suben estos archivos:

| Falta | Cómo recuperarlo |
|---|---|
| `Nexus-BL/jni/armeabi-v7a/libminecraftpe.so` y `libfmod.so` | Abre tu APK de Minecraft PE 1.0.9 como ZIP y cópialas desde `lib/armeabi-v7a/` |
| `Nexus-BL/nexus-build/debug.keystore` (firma) | Cópiala a mano desde el PC original. Sin ella se crea una nueva y habrá que desinstalar Nexus BL antes de instalar |
| Herramientas (JDK, SDK, NDK) | Ver **Retomar en otra máquina** |

Las partes de este documento que mencionan `apk/`, `conversacion/`, `minecraft-libs` o `copia-mundos` se refieren al PC original.

## Objetivo
Recrear, actualizado, el antiguo Nexus v0.3.1 (ver `capturas/referencia-nexus-v0.3.1.png`) para Minecraft PE 1.0.9.

Equipo de pruebas: Tecno Spark Go 2024 (BG6m), Android 14, `armeabi-v7a`. Versión del juego: 1.0.9.1.

## Estado actual

**Funciona (probado en el teléfono)**
- Nexus BL abre Minecraft PE 1.0.9 y llega al menú.
- Crear un mundo (probado por el usuario).
- Menú de la llave: paquete de texturas, administrar ModPE Scripts y captura de pantalla (probado por el usuario).
- Opciones del launcher, pantalla completa y guardado de ajustes.
- Ventana de error con botón para copiar (errores de Java y cierres nativos).

**Pendiente**
- Probar un script ModPE (primer objetivo: `[Nexus] Hola` en el chat).
- El motor de scripts avisa de funciones que no existen en la 1.0.9, así que algunos mods pueden fallar.
- Añadir la capa propia de Nexus (comandos, carga de mods, mensajes en el chat).
- Guardar los cambios de `Nexus-BL` en git (están sin commit).

## Qué hay en esta carpeta
| Carpeta | Contenido |
|---|---|
| `apk/` | La última versión instalada de Nexus BL |
| `scripts/` | Copia de `probar.sh` |
| `cambios-codigo/` | Parche con todos los cambios sobre BlockLauncher (commit `3ef3c61`) |
| `capturas/` | Capturas del teléfono y la referencia del Nexus antiguo |
| `conversacion/conversacion.md` | La conversación, solo los mensajes escritos (hasta que se pidió este resumen) |
| `conversacion/registro-completo-privado.jsonl` | Registro técnico completo. **Privado**: ver abajo |
| `notas/` | Notas que guarda Claude para retomar el proyecto |

## Qué hay en `I:\LauncherMCP`
| Elemento | Qué es | ¿Llevarlo al USB? |
|---|---|---|
| `documentacion/` (5 MB sin el registro) | Este material | Sí |
| `Nexus-BL/` (39 MB sin `.git` ni `obj`; 1,6 GB con ellos) | **El proyecto que funciona** | Sí, sin `.git` ni `obj` |
| `aFileChooser/`, `libsuperuser/` | Dependencias para compilar | Sí (pequeñas) |
| `minecraft-pe-1-0-9.apk`, `minecraft-libs/` | Tu juego y sus librerías | Solo para uso propio; no publicarlos |
| `copia-mundos/` (18 MB) | Copia de tus mundos antes de las pruebas | Sí, como respaldo |
| `Nexus-Launcher/` | El proyecto inicial (la base sin modificar el juego) | Opcional |
| `herramientas/` (6 GB) | JDK, Android SDK, NDK, Ant | Opcional: se pueden volver a descargar. Incluye `probar.sh`, que conviene conservar |
| `MCPELauncher/` (1,5 GB) | BlockLauncher original | No hace falta: está en GitHub |
| `mc-dex/`, `log.txt`, `crash.txt` | Temporales de diagnóstico | No |

**Importante:** `Nexus-BL/nexus-build/debug.keystore` es la firma de la app. Si se pierde, no se podrá actualizar la app instalada sin desinstalarla (y se perderían sus ajustes).

## Privacidad antes de compartir
`registro-completo-privado.jsonl`, `log.txt`, `crash.txt` y algunas capturas pueden mostrar tu correo, datos del teléfono, otras apps o nombres de tus mundos. No los compartas sin revisarlos.

## Cómo compilar y probar
Desde Git Bash, con el teléfono conectado y la depuración USB activada. Cambia `/ruta/a/LauncherMCP` por la carpeta donde lo hayas puesto (por ejemplo `/i/LauncherMCP`).

1. Solo si cambió el código C++ (carpeta `jni`):
   ```
   cd /ruta/a/LauncherMCP/Nexus-BL
   /ruta/a/LauncherMCP/herramientas/ndk-r10e/android-ndk-r10e/ndk-build.cmd APP_ABI=armeabi-v7a -j8
   ```
2. Compilar, instalar y abrir:
   ```
   sh /ruta/a/LauncherMCP/herramientas/probar.sh
   ```

Instalación manual:
```
adb install -r --bypass-low-target-sdk-block I:\LauncherMCP\documentacion\apk\nexus-bl.apk
```

Para compilar hacen falta las librerías del juego en `Nexus-BL/jni/armeabi-v7a/`, los recursos de CardView en `herramientas/cardview/` y `libsuperuser` en el commit `8de5a59`.

## Qué se corrigió para que funcionara en Android 14
| Problema | Solución |
|---|---|
| Android bloqueaba la instalación | Opción `--bypass-low-target-sdk-block` |
| Faltaba `createDeviceID` | Se añadió en `MainActivity` |
| No encontraba la librería `minecraftpe` | `addNativePath` |
| El modo seguro apagaba los parches | Límite de fallos subido a 1000 mientras se desarrolla |
| Faltaba el archivo de relleno `startup.images` | Añadido en `nexus-build/assets` |
| El paquete de skins se daba por inexistente | Se quitó la excepción en `jni/fakeassets.cpp` |
| Faltaban las clases de Xbox Live | Se cargan desde el Minecraft instalado |
| Los ajustes no se guardaban | Se cambia `ANDROID_APPDATA_PATH` en `jni/prepatch.cpp` |
| La pantalla salía recortada | `max_aspect` y uso de la zona de la cámara |
| Cierre en opciones del launcher | Tema visual en el manifiesto |

## Licencias
BlockLauncher usa principalmente Apache 2.0, con partes bajo otras licencias (ver su `README.md` y `LICENSE`). Si se publica Nexus, hay que conservar esos avisos y no incluir archivos de Minecraft.

## Historia del avance
1. Se revisó `Nexus-Launcher`: es una base que no modifica el juego, y su pantalla de juego no podía arrancar.
2. Se decidió partir de BlockLauncher (zhuowei/MCPELauncher), en el commit `3ef3c61` (30/03/2017), el último antes de Minecraft 1.1.0.
3. Antes de compilar se comprobó que 196 de las 207 funciones que busca por nombre existen en la 1.0.9.
4. Se compiló con las herramientas de la época y se creó un manifiesto y scripts propios en `Nexus-BL/nexus-build/`.
5. Se corrigieron uno a uno los fallos en el teléfono (tabla de arriba).
6. Se añadió la ventana de error, en `Nexus-BL/src/com/nexus/report/`.

## Retomar en otra máquina (Windows)

### 1. Copiar las carpetas
Ponlas juntas dentro de una misma carpeta: `Nexus-BL`, `aFileChooser`, `libsuperuser`, `documentacion` y `herramientas/cardview`. Los nombres importan, porque los scripts usan rutas relativas. `Nexus-BL` se puede copiar sin `.git` (el historial, 1,5 GB) ni `obj` (compilados).

### 2. Instalar Git para Windows
Trae Git Bash, donde se ejecutan los comandos.

### 3. Descargar las herramientas en `herramientas/`
Las de la primera columna deben quedar con estos nombres:

| Carpeta | Descarga | Debe existir |
|---|---|---|
| `jdk8/` | https://api.adoptium.net/v3/binary/latest/8/ga/windows/x64/jdk/hotspot/normal/eclipse | `jdk8/jdk8u514-b01/bin/javac.exe` |
| `ndk-r10e/` | https://dl.google.com/android/repository/android-ndk-r10e-windows-x86_64.zip | `ndk-r10e/android-ndk-r10e/ndk-build.cmd` |
| `cmdline-tools/` | https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip | `cmdline-tools/cmdline-tools/bin/sdkmanager.bat` |
| `cardview/` | https://dl.google.com/dl/android/maven2/com/android/support/cardview-v7/25.3.1/cardview-v7-25.3.1.aar (se abre como ZIP) | `cardview/res/` |

Si el JDK 8 descargado es más nuevo, su carpeta tendrá otro número: cambia `jdk8u514-b01` en `nexus-build/compile-java.sh` y `package-apk.sh`.

### 4. Instalar el SDK de Android
`sdkmanager` necesita Java 17 o superior instalado en el equipo (no el JDK 8). Desde `herramientas/`:
```
./cmdline-tools/cmdline-tools/bin/sdkmanager.bat --sdk_root="RUTA/herramientas/sdk" "platform-tools" "platforms;android-21" "platforms;android-23" "build-tools;28.0.3"
```
Acepta las licencias cuando las pida.

### 5. Preparar el proyecto
- Copia `documentacion/scripts/probar.sh` a `herramientas/`.
- Comprueba que `Nexus-BL/jni/armeabi-v7a/` tenga `libminecraftpe.so` y `libfmod.so`. Si no, cópialas de `minecraft-libs/lib/armeabi-v7a/`.

### 6. Compilar y probar
En el teléfono activa la depuración USB. Luego sigue la sección **Cómo compilar y probar**. La primera vez ejecuta también el paso 1 (C++).

Si el teléfono ya tiene Nexus BL, la nueva compilación solo se instalará encima si conservaste `Nexus-BL/nexus-build/debug.keystore`.

### Si solo tienes BlockLauncher de GitHub
El parche de `cambios-codigo/` se aplica sobre el commit `3ef3c61` con `git apply`. No incluye la firma ni las dependencias (`aFileChooser`, `libsuperuser` y `jni/libcorkscrew`, de los repositorios `zhuowei/aFileChooser`, `Chainfire/libsuperuser` y `zhuowei/libcorkscrew-ndk`).

Los pasos para otra máquina se escribieron a partir de lo que se hizo en esta; **todavía no se han probado en un equipo limpio**.

### Para retomarlo con Claude
Abre la carpeta del proyecto y pídele que lea `documentacion/README.md` y `documentacion/notas/nexus-port-estado.md`.
