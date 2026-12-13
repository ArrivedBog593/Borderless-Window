# Borderless Window 1.13.1

*NeoForge · Fabric 26.2 · 2026-12-13*

> **A GPU figure you can trust on Vulkan.** Show GPU no longer reports a false 100% while VSync holds the frame rate.

## ⚠️ Important Notes

- Every setting stays as it was
- When updating, delete the 1.13.0 jar from your mods folder

## 🐛 Fixes

- **Show GPU read 100% on Vulkan with VSync** while the graphics card was mostly idle. That is Minecraft's own figure (its F3 line says the same): when VSync is what holds the frame rate down, Minecraft counts the wait for the monitor as GPU work. The overlay now shows "GPU --" in exactly that case: Vulkan, VSync on, and a Max Framerate above the monitor's refresh rate or Unlimited. With Max Framerate at your refresh rate or lower, or on OpenGL, the real figure shows as before

## 📦 Dependencies

- Minecraft 26.2 with NeoForge 26.2.0.57 or newer, or with Fabric Loader 0.18.4 or newer
- Optional: Sodium 0.9.0 or newer on either loader, and Mod Menu on Fabric
- Not compatible with Chloride

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Una cifra de GPU confiable en Vulkan.** Mostrar GPU ya no marca un 100% falso mientras el VSync limita los FPS.

## ⚠️ Notas Importantes

- Los ajustes se quedan como estaban
- Al actualizar, borra el jar de la 1.13.0 de tu carpeta de mods

## 🐛 Arreglos

- **Mostrar GPU marcaba 100% con Vulkan y VSync** aunque la tarjeta gráfica estuviera casi sin trabajo. Es la cifra del propio Minecraft (su línea de F3 dice lo mismo): cuando es el VSync el que limita los FPS, Minecraft cuenta la espera del monitor como trabajo de la GPU. El contador ahora muestra "GPU --" justo en ese caso: Vulkan, VSync activado y unos FPS máximos por encima de la frecuencia del monitor o en Ilimitado. Con los FPS máximos en la frecuencia de tu monitor o menos, o con OpenGL, se ve la cifra real como antes

## 📦 Dependencias

- Minecraft 26.2 con NeoForge 26.2.0.57 o más nuevo, o con Fabric Loader 0.18.4 o más nuevo
- Opcional: Sodium 0.9.0 o más nuevo en cualquiera de los dos loaders, y Mod Menu en Fabric
- No es compatible con Chloride

</details>
