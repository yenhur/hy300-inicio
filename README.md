# Inicio para HY300

Un launcher minimalista para proyectores HY300 con Android 11: ocho botones, sin anuncios, y un menú lateral que se abre con ☰ encima de cualquier app.

**[Probar la demo en el navegador](https://yenhur.github.io/hy300-inicio/)** · *[English below](#english)*

> **Proyecto experimental.** No está listo para uso en producción: solo se ha probado en un equipo y puede fallar en otros. La demo es una simulación y no controla ningún proyector.

![Pantalla de inicio con el widget de estado abajo a la derecha](docs/img/inicio.png)

## Qué hace

- **Inicio con 8 botones** que eliges tú: apps o funciones.
- **Menú lateral con ☰**, también dentro de otras apps: cambiar de app, brillo, tono cálido, volumen y conexión.
- **Todas las apps** en iconos o en lista, en el orden que quieras. Puedes ocultar las que no uses.
- **Diseño:** siete temas, color de selección y fondo propio. La foto se envía desde el navegador del celular, por Wi-Fi.
- **Brillo por app.** Oscurece la imagen por software; no cambia la potencia de la lámpara.
- **Estado del equipo:** widget flotante opcional con temperatura del procesador, uso de CPU y memoria y tiempo encendido, y aviso si se calienta. La lámpara no tiene sensor en el equipo probado, así que su temperatura no se mide.
- **Ligero:** menos de 100 KB, sin dependencias, sin anuncios y sin recopilar datos.

## Compatibilidad

**Probado en un solo equipo:** HY300 con Rockchip RK3326, 1 GB de RAM, Android 11 y firmware ChipTrip. Hay muchos proyectores distintos vendidos como «HY300», varios con otro chip. En ellos el inicio debería funcionar, pero los accesos a Wi-Fi, Bluetooth, enfoque e idioma dependen de las apps del fabricante y pueden fallar.

Si lo pruebas en otro modelo, abre un *issue* con el resultado y la salida de `adb shell getprop ro.board.platform`.

## Instalar

Necesitas un PC con [Platform-Tools de Google](https://developer.android.com/tools/releases/platform-tools) y la depuración ADB activada en el proyector.

1. Descarga `inicio.apk` e `instalar.ps1` de [Releases](https://github.com/yenhur/hy300-inicio/releases/latest) en la misma carpeta.
2. En PowerShell: `powershell -ExecutionPolicy Bypass -File .\instalar.ps1 -Ip IP_DEL_PROYECTOR`
3. Espera unos 20 segundos en el inicio y pulsa ☰.

El launcher de fábrica no se borra. Para volver a él: `powershell -ExecutionPolicy Bypass -File .\desinstalar.ps1 -Ip IP_DEL_PROYECTOR`

## Qué cambia en el proyector

Conviene saberlo antes de instalar:

- **Accesibilidad:** activa un servicio propio para detectar ☰ y mostrar el menú. No lee el contenido de la pantalla (`canRetrieveWindowContent="false"`).
- **Vigilante del fabricante:** detiene `com.chiptrip.assist/.MyService`, que desactiva cualquier servicio de accesibilidad ajeno. No toca el resto de esa app.
- **Permisos por ADB:** `WRITE_SECURE_SETTINGS`, para el servicio y el bloqueo de anuncios, y lectura de archivos, para los fondos.
- **Bloquear anuncios** (opcional) usa el DNS privado de AdGuard: las consultas de dominios pasan por sus servidores.
- **Conexión con el PC** abre ADB por Wi-Fi **sin contraseña en el firmware probado**. Mientras esté abierta, cualquiera en tu red puede controlar el proyector. Ciérrala al terminar.
- **Enviar una foto** abre un servidor web local solo mientras se ve esa pantalla, protegido con un código de 4 cifras.

Úsalo bajo tu responsabilidad.

## Demo

La [demo en línea](https://yenhur.github.io/hy300-inicio/) (carpeta `docs`) es la maqueta interactiva con la que se diseñó. Es una simulación: incluye ideas que la app no tiene, como dos apps a la vez, y le faltan otras que sí tiene, como la sección Diseño.

## Compilar

Sin Gradle: JDK 17, plataforma Android 30, build-tools 34.0.0 y Bash (Git Bash en Windows).

```bash
export JAVA_HOME=... ANDROID_HOME=... FIRMA_CLAVE=...
bash app/compilar.sh
```

El paquete se llama `com.android.launcher.hy300` a propósito: este firmware cierra toda app que sale de pantalla, salvo las de una lista que incluye `com.android.launcher`. No es una app oficial de Android.

## English

A minimalist, ad-free launcher for HY300 projectors on Android 11: eight configurable buttons and a side menu that opens over any app with the ☰ key (apps, dimming, warm tone, volume, connectivity), plus an optional floating widget with CPU temperature and usage. Themes, custom wallpaper sent from your phone's browser, under 100 KB, no tracking. The interface is in Spanish only for now; translations are welcome.

**Experimental, not production-ready.** Try the [simulated browser demo](https://yenhur.github.io/hy300-inicio/). **Tested on a single unit** (Rockchip RK3326, 1 GB RAM, ChipTrip firmware). Many different projectors are sold as "HY300"; vendor shortcuts may not work on yours.

Install: download `inicio.apk` and `instalar.ps1` from [Releases](https://github.com/yenhur/hy300-inicio/releases/latest) into the same folder, then run `powershell -ExecutionPolicy Bypass -File .\instalar.ps1 -Ip PROJECTOR_IP`. The stock launcher stays installed; `desinstalar.ps1` reverts to it.

Before installing, note that it enables its own accessibility service (it does not read screen content), stops a vendor watchdog that disables third-party accessibility services, and can optionally open ADB over Wi-Fi, which has **no authentication on the tested firmware**: close it when done.

## Créditos

Creado por [yenhur](https://github.com/yenhur) y desarrollado con ayuda de Claude Code, de Anthropic. *Created by yenhur, developed with the help of Anthropic's Claude Code.*

Licencia [MIT](LICENSE). Proyecto independiente, sin relación con los fabricantes del HY300 ni con las marcas mencionadas.
