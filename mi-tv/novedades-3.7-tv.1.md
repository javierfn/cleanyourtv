# Novedades de esta rama 3.7-tv.1 (10 dic 2026): pasa a Clean Your TV 3.7 y tema de Navidad

Basada en Clean Your TV 3.7; primera entrega de esta rama sobre ella (3.5-tv.3 → 3.7-tv.1; la 3.6 no tuvo
entrega propia y va incluida).

## Qué traen la 3.6 y la 3.7 oficiales (lo que afecta a esta tele)

- **Editar dock** deja el dock donde lo pones y la cuadrícula no se oscurece mientras editas (#3996).
- **Pie de foto del fondo**: la sombra ya no tiene bordes duros (#4028), deja hueco bajo los botones de arriba
  (#4112) y se desvanece mientras te desplazas por la cuadrícula (#4335).
- **Fondos en sRGB**: una foto con perfil de color no se convierte en cada fotograma (#4317).
- **Memoria**: el inicio suelta los iconos cuando el sistema lo pide estando delante (#4532).
- **Brillo ambiental** con el color correcto para YouTube y Netflix (#4675).
- **`power_on_home`** se desarma al pulsar una tecla en Inicio (#4176); `key_filter` sigue activo con
  `stock_home_redirect` (#3930).
- Opciones nuevas apagadas: `settings_button_panel` (#4666), `wait_storage` (#4843), `app_keys` con acción (#4419).
  No las usamos: el engranaje sigue abriendo nuestro menú propio.
- Temas nuevos (onyx, orba, midnight-glass, new-year, bursa, prismui; christmas con 7 fotos), complementos nuevos
  (Floating Clock, Releases, calendarios hindúes, Winter Cabin), 542 modelos de tele y 36 idiomas.

## Tema de Navidad (`mi-tv/theme-navidad`, hasta el 6 de enero)

- Es el tema de siempre (glass-oscuro: top shelf, Liquid Glass, foco tvOS, Chromecast…) con fondos navideños:
  las 7 fotos del tema oficial `christmas` y las 4 de fuegos artificiales de `new-year`, con pies en español,
  al azar cada 10 minutos.
- **Aspecto navideño nuevo en el launcher** (`seasonal_skin: christmas`, igual que el de Halloween): la píldora
  de red es un abeto cuyas luces se encienden con la conexión (más luces cuanta más señal; se apagan sin red),
  Entradas lleva la campana, Ajustes una estrella dorada que gira al enfocarla, nieve que cae unos segundos la
  primera vez que se abre Inicio cada día, saludo «¡Feliz Navidad!» y brillo de foco dorado. Con el Centro de
  control (nuestro caso) los iconos salen en sus mosaicos: abeto en Red, campana en Entradas, estrella en Ajustes.
- `festival_until: 2027-01-06`: el aspecto navideño se apaga solo después de Reyes. Para volver a los fondos de
  siempre: `tools/theme.sh mi-tv/theme-glass-oscuro`.
- Todo dibujado en código (sin imágenes nuevas): +3 KB de APK.

## Cómo se integró

- Fusión de `v3.7.0` en esta rama. Choques en `Config.java` (el constructor junta `settings_button_panel` con
  las nuestras), `MainActivity.java` (engranaje: se queda nuestro menú; al salir de Inicio y en cada tecla van las
  dos cosas), `WallpaperPlayer.java` (sombra del pie oficial + nuestras funciones de pie), manifiesto (queries de
  las dos), `build.gradle` (versionCode 16, `3.7-tv.1`) y documentación.
- Parches de `mi-tv/` regenerados contra `v3.7.0` y comprobados con `git apply --check` sobre la 3.7 limpia.
- Compilado; los tests del launcher pasan.

## Otros

- Dock de los temas: TV en Vivo, YouTube, Movistar+, Prime Video, RTVE Play y Plex. El acceso «Apple TV · HDMI 1»
  sale del dock y de la cuadrícula (la mini app se queda en `hdmi-appletv/` por si alguien la quiere).
- **RTVE Play en el top shelf**, como Prime Video: fondo propio sin logo detrás de sus sugerencias («Contenido
  destacado»), fondo con el logo grande cuando no tiene, y su logo encima de las tarjetas (`shelf_rtve`,
  `shelf_rtve_fondo`, `shelf_logo_rtve`; fuente `fondo-rtve.html`, logo `rtve-logo.svg` convertido del vector que
  trae la propia app).
