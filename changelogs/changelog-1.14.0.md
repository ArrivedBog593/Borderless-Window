# Borderless Window 1.14.0

*NeoForge · Fabric 26.1.2 · 2026-12-30*

> **One Brightness slider from pitch black to fully lit, a list of things that are always drawn, and a transparent chat.** Everything new starts off or at Minecraft's own values.

## ⚠️ Important Notes

- **Sodium Extras is now marked incompatible.** The two mods do many of the same things (borderless window and F11, FPS overlay, darkness, fog, draw distances). If you have both, NeoForge and Fabric now stop at startup and say so: keep only one of the two
- Your settings stay as they were, Brightness included
- When updating, delete the 1.13.0 jar from your mods folder

## ✨ New Features

- **Brightness with more room at both ends**: the slider in Minecraft's and Sodium's video settings now goes from -50 to 150. From 0 to 100 it is the same as always. Below Moody, places without light fade to pitch black; above Bright, everything gets brighter, up to fully lit. Shader packs may ignore the extra at both ends, and some servers do not allow the brighter side
- **Where it gets dark**: with Brightness below Moody, choose whether the Overworld, the Nether, the End, and modded dimensions go dark, each on its own. **Moon Phases** makes nights darker or lighter with the moon. Only the Overworld goes dark at first
- **Always Drawn**: a list of entities and blocks that no distance slider hides, such as `minecraft:ghast`, or `create:*` for a whole mod. Edit it from the Distances page
- **Transparent Chat**: removes the dark background behind the chat messages and the box you type in
- **FPS overlay**: it can go at the **Top Center**, with its own **margin** and an optional **background** to read it over bright places

## 🔧 Changes

- FPS Overlay Position is now just called Position

## 🐛 Fixes

- With Show GPU on, joining a world straight from the launcher (quick play) could stay stuck on "Reading world data"

## 📦 Dependencies

- Minecraft 26.1.2 with NeoForge 26.1.2.71 or newer, or with Fabric Loader 0.18.4 or newer
- Optional: Sodium 0.9.0 or newer on either loader, and Mod Menu on Fabric
- Not compatible with Chloride or Sodium Extras

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

> **Un solo slider de Brillo, de la oscuridad total a todo iluminado, una lista de cosas que siempre se dibujan y el chat transparente.** Todo lo nuevo empieza desactivado o con los valores del propio Minecraft.

## ⚠️ Notas Importantes

- **Sodium Extras ahora está marcado como incompatible.** Los dos mods hacen muchas de las mismas cosas (ventana sin bordes y F11, contador de FPS, oscuridad, niebla, distancias de dibujado). Si tienes los dos, NeoForge y Fabric ahora se detienen al arrancar y lo avisan: quédate solo con uno
- Tus ajustes se quedan como estaban, incluido el Brillo
- Al actualizar, borra el jar de la 1.13.0 de tu carpeta de mods

## ✨ Nuevas Características

- **Brillo con más espacio en los dos extremos**: el slider de los ajustes de video de Minecraft y de Sodium ahora va de -50 a 150. De 0 a 100 es igual que siempre. Por debajo de Moderado, los lugares sin luz se van a negro; por encima de Claro, todo se ilumina más, hasta quedar iluminado por completo. Los shaders pueden ignorar lo extra de los dos extremos, y algunos servidores no permiten el lado claro
- **Dónde se oscurece**: con el Brillo por debajo de Moderado, elige si se oscurecen el Overworld, el Nether, el End y las dimensiones de mods, cada uno por separado. **Fases de la luna** hace las noches más oscuras o más claras según la luna. Al principio solo se oscurece el Overworld
- **Siempre visibles**: una lista de entidades y bloques que ningún slider de distancia oculta, como `minecraft:ghast`, o `create:*` para todo un mod. Se edita desde la página Distancias
- **Chat transparente**: quita el fondo oscuro de los mensajes del chat y de la barra donde escribes
- **Contador de FPS**: puede ir **arriba al centro**, con su propio **margen** y un **fondo** opcional para leerlo sobre lugares claros

## 🔧 Cambios

- La Posición del contador ahora se llama solo Posición

## 🐛 Correcciones

- Con Mostrar GPU activado, entrar a un mundo directo desde el launcher (quick play) podía quedarse atorado en "Leyendo datos del mundo"

## 📦 Dependencias

- Minecraft 26.1.2 con NeoForge 26.1.2.71 o más nuevo, o con Fabric Loader 0.18.4 o más nuevo
- Opcional: Sodium 0.9.0 o más nuevo en cualquiera de los dos loaders, y Mod Menu en Fabric
- No es compatible con Chloride ni con Sodium Extras

</details>
