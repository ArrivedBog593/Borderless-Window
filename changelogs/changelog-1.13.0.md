# Borderless Window 1.13.0

*NeoForge · Fabric 26.4 · 2026-12-12*

> **Now on Minecraft 26.4.** Every feature of 1.13.0, on both loaders, with nothing else to install.

## ⚠️ Important Notes

- **The first version for Minecraft 26.4.** Download the file for 26.4 and your loader; the 26.3 and older jars do not work here
- **NeoForge for 26.4 has only betas so far**: the jar needs NeoForge 26.4.0.25-beta or newer. Beta builds can still change from one to the next; once a stable one is out, update to it
- **Fabric Loader 0.20.0 or newer**: the small pieces of Fabric API inside the jar need it on 26.4
- **Sodium integration needs Sodium 0.9.4 or newer**, the first one for 26.4. Iris for 26.4 is out on Fabric only for now; the hand, bobbing and distortion settings were also tested with Iris for NeoForge built from its source, so they are ready for its release
- **Minecraft 26.4 uses Vulkan by default** and switches everyone to Default once on updating. The mod was tested on both Vulkan and OpenGL. With Vulkan and VSync (and Prefer DXGI Present off), Show GPU reads "GPU --": there Minecraft counts the wait for the monitor as GPU work, and its own F3 line reads 100% even when the graphics card is mostly idle
- Same config file and option IDs as on the other versions: copying `config/borderlesswindow.json` from an older instance carries your settings over

## ✨ New Features

- **Everything from 1.13.0, on Minecraft 26.4**: the three screen modes and configurable F11, the FPS counter with its memory and GPU line, the background options, fog, clouds, sky and weather with the beacon beam option, the held item name and notifications, screen and camera overlays, FOV, distortion and view bobbing, zoom, enchantment numerals and glint, draw distances for entities, block entities and particles, the fast language switch, and Minecraft's own sliders that Sodium leaves out

## 🔧 Technical Changes

- Ported to Minecraft 26.4. Every hook was checked against the 26.4 code:
  - **Menus**: Minecraft 26.4 no longer hands the mouse position to each widget as it is drawn; the mod's settings screen follows
  - **HUD**: NeoForge renamed its HUD events (`RenderHudEvent`, `RenderHudLayerEvent`); the FPS counter and the held item name use the new ones, and hiding the HUD while zooming follows Minecraft's new HUD call
  - **GPU usage**: Minecraft 26.4 changed how it asks whether F3 shows the GPU line; Show GPU follows it
- NeoForge 26.4.0.25-beta, Fabric API 0.169.3, Loom 1.19.7, Sodium API 0.9.4, Mod Menu 22.0.0-rc.1

## 📦 Dependencies

- Minecraft 26.4 with NeoForge 26.4.0.25-beta or newer, or with Fabric Loader 0.20.0 or newer
- Optional: Sodium 0.9.4 or newer on either loader, and Mod Menu on Fabric
- Not compatible with Chloride

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Ya está en Minecraft 26.4.** Todas las funciones de la 1.13.0, en los dos loaders, sin instalar nada más.

## ⚠️ Notas Importantes

- **La primera versión para Minecraft 26.4.** Descarga el archivo para 26.4 y tu loader; los jars de 26.3 y anteriores no funcionan aquí
- **NeoForge para 26.4 por ahora solo tiene betas**: el jar necesita NeoForge 26.4.0.25-beta o más nuevo. Las betas todavía pueden cambiar de una a otra; cuando salga una estable, actualiza a ella
- **Fabric Loader 0.20.0 o más nuevo**: las partes pequeñas de Fabric API que trae el jar lo necesitan en 26.4
- **La integración con Sodium necesita Sodium 0.9.4 o más nuevo**, el primero para 26.4. Iris para 26.4 por ahora solo está en Fabric; los ajustes de la mano, el balanceo y la distorsión también se probaron con Iris para NeoForge compilado desde su código, así que están listos para cuando salga
- **Minecraft 26.4 usa Vulkan por defecto** y al actualizar pasa a todos a Predeterminado una vez. El mod se probó con Vulkan y con OpenGL. Con Vulkan y VSync (y Preferir DXGI Present desactivado), Mostrar GPU marca "GPU --": ahí Minecraft cuenta la espera del monitor como trabajo de la GPU, y su propia línea de F3 marca 100% aunque la tarjeta gráfica esté casi sin trabajo
- El mismo archivo de config e IDs de opciones que en las otras versiones: copiar `config/borderlesswindow.json` de una instancia anterior conserva tus ajustes

## ✨ Nuevas Características

- **Todo lo de la 1.13.0, en Minecraft 26.4**: los tres modos de pantalla y F11 configurable, el contador de FPS con su línea de memoria y GPU, las opciones de segundo plano, la niebla, las nubes, el cielo y el clima con la opción del rayo del faro, el nombre del objeto en mano y las notificaciones, los overlays de pantalla y de cámara, el FOV, la distorsión y el balanceo de la vista, el zoom, los números y el brillo de los encantamientos, las distancias de dibujo de entidades, entidades de bloque y partículas, el cambio rápido de idioma, y los sliders de Minecraft que Sodium deja fuera

## 🔧 Cambios Técnicos

- Portado a Minecraft 26.4. Cada enganche se revisó contra el código de 26.4:
  - **Menús**: Minecraft 26.4 ya no le pasa la posición del mouse a cada widget al dibujarlo; la pantalla de ajustes del mod lo sigue
  - **HUD**: NeoForge renombró sus eventos del HUD (`RenderHudEvent`, `RenderHudLayerEvent`); el contador de FPS y el nombre del objeto en mano usan los nuevos, y ocultar el HUD con el zoom sigue la nueva llamada del HUD de Minecraft
  - **Uso de la GPU**: Minecraft 26.4 cambió cómo pregunta si F3 muestra la línea de GPU; Mostrar GPU lo sigue
- NeoForge 26.4.0.25-beta, Fabric API 0.169.3, Loom 1.19.7, Sodium API 0.9.4, Mod Menu 22.0.0-rc.1

## 📦 Dependencias

- Minecraft 26.4 con NeoForge 26.4.0.25-beta o más nuevo, o con Fabric Loader 0.20.0 o más nuevo
- Opcional: Sodium 0.9.4 o más nuevo en cualquiera de los dos loaders, y Mod Menu en Fabric
- No es compatible con Chloride

</details>
