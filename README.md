# Nexus RC · 1.0.0-rc.1

Variante de prueba con paquete `com.nexus.candidate`, firma de depuración local y actualizador desactivado. Usa el [motor de la misma rama](https://github.com/Narutojataque12/Nexus-Minecraft-PE/tree/nexus/1.0.0-rc.1). Activa ModPE y Nexus API y reinicia. [Guía de prueba](https://github.com/Narutojataque12/Nexus-Minecraft-PE/blob/nexus/1.0.0-rc.1/releases/V1.0.0-rc.1/README.md).

El intérprete administrado ofrece ámbitos distintos por script, límites de ejecución y mensajes opcionales. Comparte el proceso de la aplicación. Admite hasta 32 scripts de confianza con 64 suscripciones por script. Un fallo de ejecución desactiva el script. Un tiempo de espera agotado detiene el intérprete administrado hasta reiniciar. El modo clásico mantiene sus privilegios.

Para probar desde Linux, ejecuta `bash tests/check.sh /ruta/Nexus-Minecraft-PE` con JDK, Node 20 y Python 3. También puedes indicar la ruta al compilador Eclipse con ECJ. Para compilar la APK coloca las cuatro bibliotecas ARMv7 del launcher en Nexus-BL/libs/armeabi-v7a. Define rutas absolutas para BT (Android build-tools 28.0.3), API21 y API23 (cada android.jar), ECJ (compilador .jar) y ENGINE (build/Nexus.js generado). Ejecuta `bash Nexus-BL/nexus-build/candidate-linux.sh`. Verifica la firma y compara el motor empaquetado antes de entregar Nexus-BL/obj/Nexus-RC.apk. Las bibliotecas de Minecraft proceden del juego instalado.

## Referencia de la versión anterior

# Nexus · Android

**Launcher 0.2-nexus · Motor incluido 0.3.1 experimental · 15 de diciembre de 2026**

Nexus abre Minecraft Pocket Edition 1.0.9 desde Android y añade un menú flotante para gestionar scripts ModPE, texturas, capturas y el motor Nexus. Requiere una copia compatible del juego instalada en el dispositivo. El APK del launcher no incluye Minecraft.

| Ajustes | Debugging |
| --- | --- |
| ![Panel lateral de Nexus](documentacion/capturas/Panel.png) | ![Herramientas de diagnóstico](documentacion/capturas/Debugging.png) |

## Uso rápido

1. Toca la **N** para abrir el menú. Arrastra la N para guardar su posición. También puedes mover el panel desde el encabezado y cerrarlo con la ×.
2. **Mods** abre el administrador de scripts ModPE. **Texturas** gestiona paquetes y **Captura** guarda una imagen en la carpeta Nexus de Imágenes.
3. En **Ajustes**, activa **Nexus API** si quieres probar el motor experimental. Guarda el mundo y reinicia la aplicación después de cambiar ModPE o Nexus API.
4. Si desactivas **Mostrar N**, toca la misma zona de la pantalla para recuperarla. En **Debugging** puedes restablecer la posición para el próximo inicio.

El nombre visible y el icono son Nexus. El identificador interno de la variante de pruebas conserva la palabra lateral para actualizar la instalación anterior sin cambiar de aplicación. El launcher y Minecraft pueden compartir mundos. Haz una copia antes de experimentar con mods.

## ModPE y Nexus API

| Opción | Comportamiento |
| --- | --- |
| ModPE | Activo de fábrica. Al apagarlo se desactiva también Nexus API. |
| Nexus API | Apagada de fábrica. Al activarla se habilita ModPE y el motor se carga antes de los scripts del usuario. |
| Autoactualizar | Activa de fábrica. Consulta el repositorio al iniciar con ModPE y Nexus API habilitados. |
| Buscar versión | Comprueba e instala manualmente una versión superior incluso si la actualización automática está pausada. |

Los scripts ModPE se administran en **Mods**. El motor Nexus busca sus propios mods en `/sdcard/Nexus/Mods/*.js`. Evita importar otra copia del motor como script independiente. Usa solo código de confianza, ya que los scripts comparten el entorno de ejecución.

### Publicar una actualización del motor

En [Nexus-Minecraft-PE](https://github.com/Narutojataque12/Nexus-Minecraft-PE/tree/main/engine), añade a la rama `main` un archivo como `engine/Nexus_V0.3.2.js`. El nombre debe llevar tres números de versión. Cambiar solo el contenido de una versión existente o crear una etiqueta no activa la actualización.

Nexus elige la versión numérica más alta que supere la local, descarga el JavaScript por HTTPS y compara su hash con el identificador del archivo de GitHub. Esta comprobación verifica integridad, no la autoría ni la compatibilidad. El archivo se guarda en el almacenamiento privado y se carga al reiniciar. Si falla la consulta, se conserva la versión local. El actualizador no cambia el APK.

**Debugging → Restaurar motor** recupera la versión incluida y pausa las actualizaciones automáticas. Reinicia Nexus para aplicarlo.

## Diagnóstico y errores

| Diagnóstico | Informe editable |
| --- | --- |
| ![Estado del motor](documentacion/capturas/Diagnostico.png) | ![Revisión antes de compartir](documentacion/capturas/Informe.png) |

- **Registro ModPE** conserva en memoria hasta 24 nombres de llamadas recientes, sin argumentos ni texto del chat. Omite `modTick` y está apagado de fábrica.
- **Guardar errores** guarda localmente un resumen del último fallo compatible de Java, código nativo o scripts. Apagarlo detiene el guardado futuro. **Borrar registros locales** elimina el resumen y las llamadas recientes.
- **Estado del motor** muestra Android, versión seleccionada, estado de carga y resultado de la última consulta. La ventana usa el mismo diseño oscuro que el panel.
- **Ver informe y enviar a GitHub** permite revisar y editar el texto. **Copiar y abrir GitHub** lo copia al portapapeles y abre una [incidencia nueva](https://github.com/Narutojataque12/Nexus-BL/issues/new). Pega el texto, elimina datos privados, añade los pasos para reproducir el fallo y decide si publicarlo. Necesitas una cuenta con acceso al repositorio. No hay envío automático.

## Estado de las pruebas

Probado por USB en un Tecno Spark Go 2024 (BG6m), Android 14, ARMv7 de 32 bits, con Minecraft PE 1.0.9.1.

- **Verificado en el dispositivo** — instalación y actualización del APK, arranque hasta el menú, movimiento y ocultación de la N, apertura de Mods y Texturas, captura, ajustes, consulta de GitHub, diagnóstico e informe. El motor indicó que cargó 0.3.1.
- **Pendiente** — probar mods reales dentro de un mundo, actualizar a una versión superior y volver atrás, validar informes ante fallos reales y comprobar la compilación nativa desde cero. No se publicó ninguna incidencia de prueba.
- **Limitaciones** — la base detectó 196 de 207 funciones nativas buscadas en Minecraft 1.0.9. Algunos mods pueden fallar. El umbral de modo seguro sigue elevado durante el desarrollo.

## Compilación en Windows

Usa Git Bash desde la raíz del repositorio. Mantén juntas las carpetas `Nexus-BL/`, `aFileChooser/`, `libsuperuser/` y `herramientas/`. CardView ya está en `herramientas/cardview/`. No se distribuyen el juego, sus bibliotecas, las herramientas descargables, las claves de firma ni los APK.

### 1. Descargar las herramientas en `herramientas/`
Las de la primera columna deben quedar con estos nombres:

| Carpeta | Descarga | Debe existir |
|---|---|---|
| `jdk8/` | https://api.adoptium.net/v3/binary/latest/8/ga/windows/x64/jdk/hotspot/normal/eclipse | `jdk8/jdk8u514-b01/bin/javac.exe` |
| `ndk-r10e/` | https://dl.google.com/android/repository/android-ndk-r10e-windows-x86_64.zip | `ndk-r10e/android-ndk-r10e/ndk-build.cmd` |
| `cmdline-tools/` | https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip | `cmdline-tools/cmdline-tools/bin/sdkmanager.bat` |
| `cardview/` | https://dl.google.com/dl/android/maven2/com/android/support/cardview-v7/25.3.1/cardview-v7-25.3.1.aar (se abre como ZIP) | `cardview/res/` |

Si el JDK 8 descargado es más nuevo, su carpeta tendrá otro número: cambia `jdk8u514-b01` en `nexus-build/compile-java.sh` y `package-apk.sh`.

### 2. Instalar el SDK de Android
`sdkmanager` necesita Java 17 o superior instalado en el equipo (no el JDK 8). Desde `herramientas/`:
```
./cmdline-tools/cmdline-tools/bin/sdkmanager.bat --sdk_root="RUTA/herramientas/sdk" "platform-tools" "platforms;android-21" "platforms;android-23" "build-tools;28.0.3"
```
Acepta las licencias cuando las pida.
### 3. Preparar las bibliotecas nativas

Extrae de tu APK compatible de Minecraft PE 1.0.9 los archivos `lib/armeabi-v7a/libminecraftpe.so` y `lib/armeabi-v7a/libfmod.so` y colócalos en `Nexus-BL/jni/armeabi-v7a/`. Para la primera compilación o después de cambiar C++ ejecuta desde la raíz:

```bash
(cd Nexus-BL && ../herramientas/ndk-r10e/android-ndk-r10e/ndk-build.cmd APP_ABI=armeabi-v7a -j8)
```

Para la prueba de interfaz reutilizamos las bibliotecas nativas de la instalación previa de Nexus BL en `Nexus-BL/libs/armeabi-v7a/`. El empaquetador necesita estas bibliotecas compiladas. Las del juego se cargan desde Minecraft instalado.

### 4. Crear e instalar la variante probada

```bash
NEXUS_SIDEBAR=1 bash Nexus-BL/nexus-build/package-apk.sh
adb -d devices
adb -d install -r --bypass-low-target-sdk-block Nexus-BL/obj/nexus-lateral.apk
adb -d shell am start -n com.nexus.lateral/com.mojang.minecraftpe.MainActivity
```

El comando supone que ADB está en el PATH y hay un solo dispositivo USB autorizado. Android 14 puede requerir revisión de permisos por el SDK antiguo. No desactives Play Protect.

| Variante | Paquete | APK en Nexus-BL/obj | Firma en Nexus-BL/nexus-build |
| --- | --- | --- | --- |
| NEXUS_SIDEBAR=1 | com.nexus.lateral | nexus-lateral.apk | lateral.keystore |
| Predeterminada | net.zhuoweizhang.mcpelauncher | nexus-bl.apk | debug.keystore |

Conserva la firma correspondiente fuera de Git. Si falta, el script crea una nueva y Android rechazará la actualización sobre una instalación firmada con otra clave. No desinstales sin respaldar los datos.

## Mapa del código

- [Sidebar](Nexus-BL/src/com/nexus/ui/Sidebar.java) y [Controls](Nexus-BL/src/com/nexus/ui/Controls.java) implementan el menú, los gestos y los ajustes.
- [Engine](Nexus-BL/src/com/nexus/ui/Engine.java) gestiona el motor y las actualizaciones. [ScriptManager](Nexus-BL/src/net/zhuoweizhang/mcpelauncher/ScriptManager.java) integra la carga de scripts y los eventos.
- [Reports](Nexus-BL/src/com/nexus/ui/Reports.java) y [ErrorReporter](Nexus-BL/src/com/nexus/report/ErrorReporter.java) gestionan los informes.
- [MainActivity](Nexus-BL/src/com/mojang/minecraftpe/MainActivity.java) enlaza el juego con el launcher. [package-apk.sh](Nexus-BL/nexus-build/package-apk.sh) empaqueta y firma.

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
## Origen y licencias

La adaptación parte de BlockLauncher de zhuowei (MCPELauncher, commit `3ef3c61`). Conserva sus avisos de Apache 2.0 y las licencias de sus componentes. El motor Nexus es obra de Sebastián C. y se distribuye con su [licencia de atribución no comercial](Nexus-BL/nexus-build/assets/Nexus-LICENSE.txt). Minecraft y sus recursos pertenecen a sus respectivos titulares.

El [README del 14 de diciembre](https://github.com/Narutojataque12/Nexus-BL/blob/6d83f41/README.md) conserva el historial del port y las rutas del equipo original.
