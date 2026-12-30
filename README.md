# Borderless Window

[![CurseForge](https://cf.way2muchnoise.eu/versions/minecraft-borderless-window.svg)](https://www.curseforge.com/minecraft/mc-mods/minecraft-borderless-window)
[![CurseForge](https://cf.way2muchnoise.eu/minecraft-borderless-window.svg)](https://www.curseforge.com/minecraft/mc-mods/minecraft-borderless-window)

*[Español](README_ES.md)*

A lightweight client-side mod for **NeoForge and Fabric 26.2** that adds **borderless fullscreen** to Minecraft, replacing the exclusive fullscreen toggle with a proper 3-mode system — plus a set of video and quality-of-life options Minecraft doesn't expose.

## Features

### Window

- **Three screen modes**: Windowed, Borderless, and Fullscreen, which is always exclusive with OpenGL (Minecraft's own "Exclusive Fullscreen" option is no longer needed), at the Fullscreen Resolution picked in the video settings. With Vulkan, Minecraft 26.2's other graphics API, Fullscreen at the desktop's resolution (Current) is not exclusive, so there it does not conflict with HDR; any other resolution has to switch the monitor's display mode, which behaves like exclusive fullscreen with either API.
- **Configurable F11**: toggle Borderless, toggle exclusive Fullscreen, or **cycle through all three modes**.
- **HDR-friendly**: avoids the black-screen flash and color profile switch that exclusive fullscreen (and naive borderless implementations) cause with Windows HDR enabled.
- **Multi-monitor aware**: applies on the monitor the window is currently on, not always the primary one.

### Video and quality of life

- **FPS overlay**: the current FPS, or a single line with the Min / Avg / Max over the last 15 seconds. Any screen corner or the top center, with the margin you choose and an optional background. It samples the game's own counter, so it always matches F3 and respects VSync and FPS caps, and it hides itself while F3 is open. Optionally, a second line with the memory in use and the GPU usage, the same figures F3 shows, without opening it.
- **Background options**: Minecraft only slows down while minimized or after a minute with no input (its Inactivity FPS Limit), and never lowers the volume. Four independent options go further:
  - **Unfocused FPS limit**: cap the frame rate while the game is in the background (alt-tabbed, minimized, or behind another window), from 5 to 60 FPS.
  - **Idle FPS limit**: cap the frame rate after a few minutes with no keyboard or mouse input, even while the window is focused, with an optional second, lower cap after a longer wait. Any input lifts it at once. While it is on, it takes the place of Minecraft's "AFK" mode; Minecraft's 10 FPS while minimized stays. Minecraft's "Reduce FPS When" option is greyed out meanwhile, since it has no effect.
  - **Pause rendering when minimized**: stop drawing frames entirely while minimized — Minecraft only caps them at 10 FPS and keeps drawing them. Nothing else changes — sounds and multiplayer carry on, and single player pauses just as it does without the mod; only the picture stops.
  - **Unfocused volume**: lower or mute the game while it is in the background, as a share of your Master Volume.
  - All four stack with Minecraft's own Inactivity FPS Limit and Dynamic FPS: the lowest frame rate cap wins. The one exception is Minecraft's "AFK" mode, which the idle FPS limit replaces while it is on.
- **Draw distances**: how far entities, block entities, and particles are drawn, each kind with its own slider. A **General** slider covers each group, and every kind inside it can follow it or take its own distance: hostile mobs, animals, water mobs, villagers, dropped items, experience orbs, armor stands and mannequins, frames and leash knots, boats and minecarts, falling blocks and TNT, projectiles; chests, sign text, banners, heads, books, bells, campfire food, decorated pots, spawners; and eight groups of particles, from smoke and redstone to explosions and portals. Purely visual — mobs keep moving, items can still be picked up and orbs still reach you. Players, glowing entities, and named armor stands (holograms, floating text) are always drawn, and an **Always Drawn** list adds whatever you want to it: a single mob or block, or everything from one mod.
- **Brightness**: Minecraft's slider with more room at both ends, from -50 to 150. From 0 to 100 it is the same as always; below Moody, places without light fade to pitch black, with a toggle per dimension and nights that follow the moon; above Bright, everything gets brighter, up to fully lit. Some servers do not allow the brighter side.
- **Fog toggles**: Terrain (the distance haze, including the Nether's thick fog), Water, Lava, and Powder Snow, each independent. Fog from Blindness and Darkness is never affected, so those effects still work as intended. **Fog Start** chooses where the terrain fog begins, as OptiFine's does, for a softer haze or one pushed to the very edge.
- **Cloud height**: raise or lower the cloud layer between y=64 and y=320. On Default every dimension keeps its own height, and dimensions with no clouds at all — the Nether, the End, cloudless dimensions from other mods — stay that way at any setting.
- **Sky and weather**: hide the sun and moon, the stars, or the falling rain and snow — options Minecraft doesn't have, from OptiFine's Details menu. Only the drawing goes: day still turns into night, and it still rains for mobs, crops, and fishing. Beacon beams can stop at the build limit instead of rising 2048 blocks into the sky, or be hidden; beacons keep their effects.
- **Held item name**: turn off the item name shown above the hotbar when you switch slots.
- **Transparent chat**: remove the dark background behind the chat messages and the box you type in, without touching the one behind subtitles and other texts.
- **Notifications**: hide the advancement, recipe, tutorial, and narrator toasts, the unverified chat warning, or the server pack download progress, each on its own. System errors and other mods' notifications always show.
- **Fast language switch**: changing the language applies almost at once, without reloading every resource behind the loading screen. The creative inventory search follows, and so does the search of JEI and REI (and of EMI, once it has a build for 26.2).
- **Screen overlays**: remove the water texture drawn over your view while swimming, and the flames drawn while burning, or just lower the flames so they cover less of the screen. Fire also has a smart mode that hides the flames only while Fire Resistance is active. The Totem of Undying animation can go too. The suffocation overlay shown inside solid blocks is never touched.
- **Status effects**: Night Vision can fade out smoothly or stay steady in its last seconds instead of flickering, and the particles of your own effects can stop floating through your view.
- **Nametags**: show all of them, only players', only mobs', or none.
- **Camera overlays**: remove the pumpkin blur, the powder snow frost border, the Nether portal warp, and the spyglass scope. The spyglass zoom itself is unchanged — only the frame around it goes. The vignette is left alone on purpose: it doubles as the world border warning.
- **Split field of view**: Minecraft has one FOV Effects slider for every source at once. Here Speed, Flying, Bow, and Fluid are four separate sliders, so you can calm the constant FOV shift from Speed potions without losing the bow zoom.
- **Split distortion**: same idea for the Distortion Effects slider — the Nether portal and the Nausea effect get one slider each, correctly told apart even when both happen at once.
- **Split view bobbing**: Minecraft turns bobbing on or off for everything at once. Here the camera and the held item are separate, and the camera adds a **Vertical Only** mode that keeps the up-and-down bounce while removing the sway and the tilt — the horizon stays level, which is the part that causes motion sickness for most people.
- **Zoom**: press **C** (rebindable in Controls) to zoom in, 4× by default. Hold or toggle, scroll the mouse wheel to go from 1× to 50×, smooth or instant, and optionally hide the hand and the HUD while zooming. The mouse turns slower in proportion, so aiming feels the same. It only narrows the field of view — nothing is drawn any farther — and steps aside while you use a spyglass.
- **Enchantment numerals**: Minecraft only ships Roman numerals up to X and shows raw text like `enchantment.level.11` above that — levels are legal all the way to 255. This fixes it and lets you choose the style: Roman up to X and plain numbers past it, always Roman, or always numbers. Resource packs that do translate high levels keep working.
- **Minecraft's hidden sliders**: Sodium's video settings leave out several of Minecraft's own accessibility options. The mod brings back Distortion Effects, FOV Effects, Glint Speed, and Glint Strength, each next to the options it relates to, and Menu Background Blur, Damage Tilt, Darkness Pulsing, and Hide Lightning Flashes together on the General page.

### Configuration and compatibility

- **NeoForge and Fabric**: the same mod, every feature, on both loaders. They even share the same config file.
- **Built into Minecraft's own menus**: without Sodium, the "Fullscreen" toggle in Video Settings becomes a "Screen Mode" selector (Minecraft's "Exclusive Fullscreen" toggle is hidden), and a "Borderless Window..." button there opens the full config screen. No other mod needed on either loader.
- **Sodium integration** (optional): with [Sodium](https://www.curseforge.com/minecraft/mc-mods/sodium) 0.9.0 or newer installed, the "Fullscreen Mode" selector in its video settings is replaced by a "Screen Mode" selector, its Brightness slider by the extended one, and the mod gets its own section with six pages. Built entirely on Sodium's official Config API — no fragile mixins into Sodium internals. Also plays nice with Reese's Sodium Options.
- **Iris shaders**: with a shaderpack on, Iris draws the hand and moves the view bobbing and the distortion spin to its own matrices; the zoom's Hide Hand, both bobbing settings and the Portal and Nausea Distortion sliders follow it there too. Brightness below 0 or above 100 may do nothing while a shaderpack is on, since many compute their own light.
- **Nothing else to install**: works with or without Sodium. On Fabric it does not require Fabric API — the two small pieces it uses, to load its translations and to add the zoom key to Controls, ship inside the jar, as Sodium does. Mod Menu is optional.
- **Persistent**: all settings are remembered between sessions (`config/borderlesswindow.json`).
- **Translatable**: all strings live in standard lang files (`en_us`, `es_mx`, `es_es` included — contributions welcome).

## Why borderless?

Exclusive fullscreen changes your monitor's actual display mode, which causes slow alt-tabbing, black-screen flashes with HDR, resolution desync bugs, and broken window states when the game restarts. Borderless fullscreen is just a window sized to your monitor with no decorations: it looks identical, but alt-tab is instant and nothing ever desyncs.

## Configuration

- **In game (no Sodium):** Options → Video Settings → the "Screen Mode" selector (in place of "Fullscreen") and the "Borderless Window..." button at the end. The same config screen also opens from NeoForge's Mods menu (Config button) and, on Fabric, from Mod Menu if installed. Every option lives in one scrollable list in two columns, grouped by feature, in the same order as the Sodium pages. Changes apply instantly.
- **In game (with Sodium):** Video Settings → the "Screen Mode" option (replaces Sodium's fullscreen checkbox) and the "Borderless Window" section with its six pages: General, Enchantments, FPS & Background, Visual Effects, Camera, and Distances. Minecraft's own sliders that Sodium leaves out sit on the pages they relate to; they are saved with Minecraft's options, exactly as if changed from its Accessibility menu.
- **Config file:** `config/borderlesswindow.json`. If the mod ever gets stuck in a weird state, delete this file and restart — defaults are regenerated safely.

Every visual setting defaults to vanilla behavior, so installing or updating the mod never changes how the game looks until you ask it to. Two things are on from the start: the zoom key, which does nothing until you press it, and the fast language switch, which only changes how quickly a new language applies (turn it off on the General page for Minecraft's full reload).

**Note on refined settings:** several options sharpen a Minecraft setting rather than replacing it, and do nothing while that setting is off. Bobbing sits under "View Bobbing", the four FOV sliders under "FOV Effects", and the two distortion sliders under "Distortion Effects". The last two live in Minecraft's Accessibility Settings.

## Requirements

- Minecraft **26.2**
- **NeoForge** 26.2.0.57+, or **Fabric Loader** 0.18.4+ (Fabric API not required)
- (Optional) **Sodium 0.9.0+** for the video settings integration
- (Optional, Fabric) **Mod Menu**, to also open the config from its mod list
- Not compatible with **Chloride**: both replace Sodium's Fullscreen option and take over F11, and the loader refuses to start with both installed
- Not compatible with **Sodium Extras** either: it does many of the same things (borderless window, F11, FPS overlay, darkness, fog, draw distances), so keep only one of the two

Download the jar for your loader: `borderlesswindow-neoforge-…` or `borderlesswindow-fabric-…`.

**Vulkan on NeoForge:** NeoForge 26.2's early loading screen (still in 26.2.0.95) always opens an OpenGL window, so with the Graphics API set to Vulkan the game stops at launch with "GLFW error 65540". Until NeoForge fixes it, set `earlyWindowControl = false` in `config/fml.toml`. Fabric is not affected.

## License

[MIT](LICENSE)
