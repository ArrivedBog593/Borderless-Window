# Borderless Window 1.13.1

*NeoForge · Fabric 26.4 · 2026-12-12*

> **A GPU figure you can trust on Vulkan.** Show GPU now hides Minecraft's figure only when it is actually wrong.

## ⚠️ Important Notes

- Every setting stays as it was
- When updating, delete the 1.13.0 jar from your mods folder
- **NeoForge for 26.4 has only betas so far**: the jar needs NeoForge 26.4.0.25-beta or newer. Beta builds can still change from one to the next; once a stable one is out, update to it

## 🐛 Fixes

- **Show GPU hid a correct figure on Vulkan with VSync.** 1.13.0 already showed "GPU --" there instead of Minecraft's false 100%, but it did so whenever VSync was on, even when the figure was right. The false 100% only happens when VSync is what holds the frame rate down: with Max Framerate above the monitor's refresh rate or Unlimited. With Max Framerate at your refresh rate or lower, Minecraft's own limiter holds the frames back and the figure is real, so it now shows. "Prefer DXGI Present" and OpenGL keep showing the real figure as before

## 📦 Dependencies

- Minecraft 26.4 with NeoForge 26.4.0.25-beta or newer, or with Fabric Loader 0.20.0 or newer
- Optional: Sodium 0.9.4 or newer on either loader, and Mod Menu on Fabric
- Not compatible with Chloride

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Una cifra de GPU confiable en Vulkan.** Mostrar GPU ahora oculta la cifra de Minecraft solo cuando de verdad está mal.

## ⚠️ Notas Importantes

- Los ajustes se quedan como estaban
- Al actualizar, borra el jar de la 1.13.0 de tu carpeta de mods
- **NeoForge para 26.4 por ahora solo tiene betas**: el jar necesita NeoForge 26.4.0.25-beta o más nuevo. Las betas todavía pueden cambiar de una a otra; cuando salga una estable, actualiza a ella

## 🐛 Arreglos

- **Mostrar GPU ocultaba una cifra correcta con Vulkan y VSync.** La 1.13.0 ya mostraba "GPU --" ahí en lugar del 100% falso de Minecraft, pero lo hacía siempre que el VSync estaba activado, aunque la cifra fuera correcta. El 100% falso solo pasa cuando es el VSync el que limita los FPS: con los FPS máximos por encima de la frecuencia del monitor o en Ilimitado. Con los FPS máximos en la frecuencia de tu monitor o menos, el propio limitador de Minecraft frena los fotogramas y la cifra es real, así que ahora se muestra. "Preferir DXGI Present" y OpenGL siguen mostrando la cifra real como antes

## 📦 Dependencias

- Minecraft 26.4 con NeoForge 26.4.0.25-beta o más nuevo, o con Fabric Loader 0.20.0 o más nuevo
- Opcional: Sodium 0.9.4 o más nuevo en cualquiera de los dos loaders, y Mod Menu en Fabric
- No es compatible con Chloride

</details>
