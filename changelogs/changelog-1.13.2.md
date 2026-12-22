# Borderless Window 1.13.2

*NeoForge · Fabric 26.4 and 26.4.1 · 2026-12-21*

> **Now on Minecraft 26.4.1.** The same jar runs on 26.4 and 26.4.1, and on Fabric it starts again without Fabric API.

## ⚠️ Important Notes

- Every setting stays as it was
- When updating, delete the 1.13.1 jar from your mods folder: it does not start on 26.4.1
- **NeoForge for 26.4 and 26.4.1 has only betas so far**: the jar needs NeoForge 26.4.0.25-beta or newer. Beta builds can still change from one to the next; once a stable one is out, update to it
- **With Iris on 26.4.1, use Iris 1.12.5 or newer**, which is also the first Iris for NeoForge on 26.4

## 🐛 Fixes

- **Fabric: the game refused to start without Fabric API or Iris**, asking for `fabric-screen-api-v1`. On 26.4 one of the small pieces of Fabric API inside the jar needs another one, which 1.13.0 and 1.13.1 left out. It is included now, so again there is nothing else to install

## 🔧 Changes

- **Minecraft 26.4.1 is accepted.** Earlier versions asked for exactly 26.4, so the game refused to start with them on 26.4.1. Nothing the mod hooks into changed between the two, so its features are the same on both. Later 26.4 patches are accepted too

## 📦 Dependencies

- Minecraft 26.4 or 26.4.1 with NeoForge 26.4.0.25-beta or newer, or with Fabric Loader 0.20.0 or newer
- Optional: Sodium 0.9.4 or newer on either loader, and Mod Menu on Fabric
- Not compatible with Chloride

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Ya funciona en Minecraft 26.4.1.** El mismo jar sirve en 26.4 y en 26.4.1, y en Fabric vuelve a arrancar sin Fabric API.

## ⚠️ Notas Importantes

- Los ajustes se quedan como estaban
- Al actualizar, borra el jar de la 1.13.1 de tu carpeta de mods: no arranca en 26.4.1
- **NeoForge para 26.4 y 26.4.1 por ahora solo tiene betas**: el jar necesita NeoForge 26.4.0.25-beta o más nuevo. Las betas todavía pueden cambiar de una a otra; cuando salga una estable, actualiza a ella
- **Con Iris en 26.4.1, usa Iris 1.12.5 o más nuevo**, que también es el primer Iris para NeoForge en 26.4

## 🐛 Arreglos

- **Fabric: el juego no arrancaba sin Fabric API o Iris**, y pedía `fabric-screen-api-v1`. En 26.4 una de las partes pequeñas de Fabric API que trae el jar necesita otra, que faltaba en la 1.13.0 y la 1.13.1. Ya viene incluida, así que otra vez no hay que instalar nada más

## 🔧 Cambios

- **Se acepta Minecraft 26.4.1.** Las versiones anteriores pedían exactamente 26.4, así que el juego no arrancaba con ellas en 26.4.1. Nada de lo que el mod engancha cambió entre las dos, así que sus funciones son las mismas en ambas. También se aceptan los siguientes parches de 26.4

## 📦 Dependencias

- Minecraft 26.4 o 26.4.1 con NeoForge 26.4.0.25-beta o más nuevo, o con Fabric Loader 0.20.0 o más nuevo
- Opcional: Sodium 0.9.4 o más nuevo en cualquiera de los dos loaders, y Mod Menu en Fabric
- No es compatible con Chloride

</details>
