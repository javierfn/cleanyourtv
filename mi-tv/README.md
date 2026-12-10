# Una TV con estilo Apple TV, sobre Clean Your TV

*English summary at the end.*

Esta rama (`apple-tv-style`) es el launcher de [Clean Your TV](https://github.com/Gathin23/cleanyourtv) con un
aspecto más cercano al Apple TV, tal y como funciona en un Panasonic Google TV (Android 14, chip MediaTek). Los
cambios están en el código del launcher; esta carpeta tiene el tema, los iconos, los fondos y los scripts para
dejar la tele igual.

**Versión actual: 3.7-tv.1**, basada en Clean Your TV 3.7. El número de detrás (`-tv.N`) cuenta las entregas de esta
rama sobre la versión oficial y vuelve a 1 con cada versión oficial nueva. Las entregas están en
[Releases](https://github.com/javierfn/cleanyourtv/releases) y en el historial del final.

El launcher sigue **sin permiso de Internet**, como el oficial: lo que viene de fuera (el tiempo, las imágenes del
top shelf) lo traen complementos aparte.

## Instalar

```bash
TV_HOST=<ip de la TV> mi-tv/rebuild.sh
```

Compila e instala el launcher y los complementos (el tiempo, Brightness, Bluetooth Connect y TV Posters), baja los
fondos la primera vez (`fotos.sh`, de Wikimedia Commons) y aplica el tema. Necesita JDK 17, el SDK de Android 34 y
`tools/venv` (ver el README del proyecto).

- Otro tema: `TEMA=theme-navidad mi-tv/rebuild.sh` (o `theme-halloween`).
- Solo cambiar de tema, sin compilar: `tools/theme.sh mi-tv/theme-glass-oscuro`.
- `vpn_app` en el tema es un ejemplo (`com.example.vpn`): pon el paquete de tu app de VPN. La ciudad del tiempo se
  elige en la app «El tiempo» de la TV.

## Qué tiene

### Inicio
- **Top shelf como el de Apple TV** (`continue_watching`): al enfocar una app del dock, la parte de arriba enseña su
  Seguir viendo y sus sugerencias (Watch Next y canales de vista previa de Android TV); con ▲ se abre una vista grande
  de la tarjeta. Prime Video, YouTube, Plex, Movistar Plus+ y RTVE Play tienen fondo propio en 4K: sin logo detrás
  de las tarjetas, y con el logo grande cuando la app no tiene sugerencias. Las imágenes las trae el complemento
  TV Posters (`addons/posters`); el launcher necesita `READ_TV_LISTINGS` (lo concede `rebuild.sh`).
- **Dock con el fondo desenfocado** (`dock_blur`), como el Apple TV, también detrás del fondo de cada app.
- **El tiempo bajo el reloj** (`weather_now`): «☔ 11° · Lluvia · 80 % · Humedad 90 %», leído del complemento del
  tiempo. Con `"weather_now_place": false` no enseña la ciudad.
- **Fondos**: 45 fotos de día y de noche que cambian solas cada 10 minutos en orden aleatorio, con su nombre en una
  esquina. 25 son de España y Portugal (Alhambra, Teide, Sintra, Cuenca, Lisboa de noche…) y 10 nocturnas de la NASA
  desde la Estación Espacial. De noche salen solo las nocturnas. Opcional: movimiento lento del fondo (Ajustes del
  lanzador).
- **Iconos estilo tvOS** propios para TV en Vivo, Ajustes y El tiempo.

### Centro de control y menús
- **Centro de control con cristal Liquid Glass** (`control_center`, `liquid_glass`): Apagar, Red, Modo noche,
  Entradas, Chromecast, VPN y Ajustes, cada botón su propio cristal sobre el fondo.
- **Chromecast** (`cast_pill`): «Listo · nombre» o «No disponible», y una tarjeta con cómo enviar desde el móvil.
- **Modo noche**: el botón de sol y luna usa el complemento Brightness (atenúa y calienta la pantalla de 21:00 a
  8:00); mantenerlo pulsado da más opciones.
- **Un solo menú de ajustes** en la rueda (ajustes del televisor y del lanzador, tarjetas, dock, reordenar) y
  **Ajustes del lanzador con el aspecto de tvOS** (`tvos_settings`).
- **Foco estilo tvOS** (`tvos_focus`, apagado en el tema): la app enfocada crece desde su centro sobre una sombra.

### Temas de temporada
- **Navidad** (`theme-navidad`, se apaga solo tras el 6 de enero): fondos de Navidad y Año Nuevo de los temas
  oficiales, «¡Feliz Navidad!», nieve unos segundos al abrir Inicio cada día y, en el Centro de control, un abeto
  cuyas luces siguen a la conexión, una campana y una estrella (`seasonal_skin: christmas`).
- **Halloween** (`theme-halloween`): el disfraz y los fondos de Halloween de Clean Your TV.

## Más capturas

| Navidad: Centro de control | Icono: TV en Vivo | Icono: Ajustes | Icono: El tiempo |
|---|---|---|---|
| ![Centro de control con un abeto con luces en Red, una campana en Entradas y una estrella en Ajustes](../docs/fork/navidad-centro.jpg) | ![Icono de TV en Vivo: televisor de cristal con luz roja de directo](../docs/fork/icono-envivo.jpg) | ![Icono de Ajustes: engranaje de metal pulido sobre grafito](../docs/fork/icono-ajustes.jpg) | ![Icono del tiempo: sol y nubes de cristal sobre cielo azul](../docs/fork/icono-tiempo.jpg) |

## Carpeta mi-tv

| Ruta | Qué es |
|---|---|
| `rebuild.sh`, `fotos.sh` | Compilar e instalar todo; bajar los fondos |
| `theme-glass-oscuro/` | El tema de siempre: dock, nombres, iconos, 6 columnas, cristal oscuro, top shelf y fondos de día y de noche (`wallpaper_moods`; créditos en `wallpapers/CREDITOS.txt`) |
| `theme-navidad/`, `theme-halloween/` | El mismo tema con los fondos y el aspecto de cada temporada (créditos en cada carpeta) |
| `fondo-*.html`, `fondo-youtube.sh`, `logos-shelf.*`, `*-logo.svg` | Fuentes de los fondos y logos del top shelf (`fondo-youtube.sh <app> [sinlogo]`) |
| `iconos-tvos.html` / `.sh`, `banner_tvenvivo.*` | Fuentes de los iconos estilo tvOS y del de TV en Vivo |
| `hdmi-appletv/` | Mini app que abre la entrada HDMI 1 (oculta en los temas; se puede volver a poner en el dock) |
| `debloat.txt` | Apps desactivadas en esta TV |
| `novedades-*.md` | Qué trajo cada versión, en español |

## Historial

| Versión | Qué trajo |
|---|---|
| 3.7-tv.1 | Clean Your TV 3.7 (y 3.6), tema de Navidad, RTVE Play en el top shelf, dock sin el acceso a HDMI 1 |
| 3.5-tv.3 | Top shelf como el de Apple TV |
| 3.5-tv.2 | Dock con el fondo desenfocado (idea y código de devSviat) |
| 3.5-tv.1 | Clean Your TV 3.5; iconos en WebP, APK más ligero |
| 3.4-tv.1 | Clean Your TV 3.4 |
| 3.3-tv.10 | Ajustes del lanzador estilo tvOS |
| 3.3-tv.9 | Chromecast en el Centro de control |
| 3.3-tv.8 | El tiempo con lluvia y nieve |
| 3.3-tv.7 | Fondos nocturnos desde el espacio |
| 3.3-tv.6 | Fondos al azar |
| 3.3-tv.5 | Iconos estilo tvOS |
| 3.3-tv.4 | Fondos de España y Portugal |
| 3.3-tv.1 a 3.3-tv.3, y antes | Las primeras entregas sobre Clean Your TV 3.1 a 3.4.1 |

Cada una tiene su `novedades-*.md`; los más antiguos conservan su nombre de entonces.

## Créditos

Clean Your TV y su comunidad. Top shelf: fila y vista grande de ProfetGit, complemento TV Posters de burnhamrobertp,
idea original de bjrb20 y Mehdi-Ks. Dock desenfocado: devSviat. Fondos: Wikimedia Commons y NASA (créditos en cada
tema). Logos de las apps: de sus dueños.

## Traducciones

Los textos nuevos están en español y en inglés; cualquier otro idioma ve el inglés. Para traducirlos, copia las
cadenas de `launcher/app/src/main/res/values/strings.xml` a la carpeta de tu idioma y abre una PR.

---

## English summary

This branch is the Clean Your TV launcher with an Apple TV look, as it runs on a Panasonic Google TV. **Current
version: 3.7-tv.1**, on Clean Your TV 3.7 (`-tv.N` counts this branch's drops on each official release). The
launcher still has no Internet permission. Install with `TV_HOST=<tv ip> mi-tv/rebuild.sh`.

What it adds: an Apple TV-style top shelf with each app's own 4K backdrop, a dock with the wallpaper blurred behind
it, the weather under the clock, 45 day and night wallpapers (Spain, Portugal and NASA photos from space), tvOS-style
icons, a Liquid Glass Control Center with Chromecast and night mode, tvOS-style launcher settings, and seasonal themes
(a Christmas one until 6 January, and Halloween). New texts are in Spanish and English; translations are welcome.
