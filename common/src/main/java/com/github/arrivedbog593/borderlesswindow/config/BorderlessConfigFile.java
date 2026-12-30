package com.github.arrivedbog593.borderlesswindow.config;

import com.github.arrivedbog593.borderlesswindow.camera.BobbingState;
import com.github.arrivedbog593.borderlesswindow.camera.CameraBobMode;
import com.github.arrivedbog593.borderlesswindow.camera.DistortionState;
import com.github.arrivedbog593.borderlesswindow.camera.FovState;
import com.github.arrivedbog593.borderlesswindow.camera.ZoomMode;
import com.github.arrivedbog593.borderlesswindow.camera.ZoomState;
import com.github.arrivedbog593.borderlesswindow.distance.AlwaysDrawnList;
import com.github.arrivedbog593.borderlesswindow.distance.DistanceCategory;
import com.github.arrivedbog593.borderlesswindow.distance.DistanceState;
import com.github.arrivedbog593.borderlesswindow.enchantment.EnchantmentLevelState;
import com.github.arrivedbog593.borderlesswindow.enchantment.EnchantmentLevelStyle;
import com.github.arrivedbog593.borderlesswindow.fps.FpsOverlayMode;
import com.github.arrivedbog593.borderlesswindow.fps.FpsOverlayPosition;
import com.github.arrivedbog593.borderlesswindow.fps.FpsOverlayState;
import com.github.arrivedbog593.borderlesswindow.fps.IdleFpsState;
import com.github.arrivedbog593.borderlesswindow.fps.MinimizedRenderState;
import com.github.arrivedbog593.borderlesswindow.fps.UnfocusedFpsState;
import com.github.arrivedbog593.borderlesswindow.fps.UnfocusedVolumeState;
import com.github.arrivedbog593.borderlesswindow.general.BorderlessHandler;
import com.github.arrivedbog593.borderlesswindow.general.F11Mode;
import com.github.arrivedbog593.borderlesswindow.general.HudState;
import com.github.arrivedbog593.borderlesswindow.general.LanguageState;
import com.github.arrivedbog593.borderlesswindow.general.ScreenMode;
import com.github.arrivedbog593.borderlesswindow.general.ToastState;
import com.github.arrivedbog593.borderlesswindow.visual.CloudState;
import com.github.arrivedbog593.borderlesswindow.visual.FogState;
import com.github.arrivedbog593.borderlesswindow.visual.NametagMode;
import com.github.arrivedbog593.borderlesswindow.visual.NametagState;
import com.github.arrivedbog593.borderlesswindow.visual.NightVisionMode;
import com.github.arrivedbog593.borderlesswindow.visual.ScreenEffectState;
import com.github.arrivedbog593.borderlesswindow.visual.BeaconBeamMode;
import com.github.arrivedbog593.borderlesswindow.visual.BrightnessState;
import com.github.arrivedbog593.borderlesswindow.visual.SkyState;
import com.github.arrivedbog593.borderlesswindow.visual.StatusEffectState;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal persistence in config/borderlesswindow.json. Stores the F11
 * mode (the screen mode itself is vanilla's, in options.txt), the FPS
 * overlay settings, the fog toggles,
 * the custom cloud height, the screen overlay toggles, the bobbing
 * settings and the enchantment numeral style so they can be restored at
 * game startup.
 * <p>
 * Deliberately fault-tolerant, but never silent: if the file is missing,
 * corrupt, or has invalid or absent values, the defaults are used (F11 ->
 * Borderless / FPS overlay off, top-left / no unfocused FPS cap / no idle FPS caps
 * / full volume while unfocused / rendering while minimized / all fog enabled / cloud height
 * default / water and fire overlays on, smart fire off / full camera and
 * hand bobbing / mixed enchantment numerals) without crashing, and the
 * log says why. A corrupt file is kept beside it as .bak before the
 * next save replaces it.
 * Configs written by older versions of the mod simply lack the newer
 * fields and fall back to those defaults -- no migration needed.
 */
public final class BorderlessConfigFile {

    /** Kept apart from Data, like the distances: read leniently by hand. */
    private static final String ALWAYS_DRAWN_KEY = "distance_always_drawn";

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Above 0 while a batch of changes is applied (see {@link #batch}):
     * saveCurrent() then only marks the file as stale, and the batch
     * writes it once at the end.
     */
    private static int batchDepth = 0;
    private static boolean savePending = false;

    /**
     * <game dir>/config, built from vanilla's own game directory rather
     * than a loader API: it is where both NeoForge's FMLPaths.CONFIGDIR and
     * Fabric's getConfigDir() point, so the file stays the same on either.
     * Resolved when this class is first used -- always after the Minecraft
     * constructor has set gameDirectory.
     */
    private static final Path PATH = Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config").resolve("borderlesswindow.json");

    /** JSON structure. Gson serializes/deserializes this directly. */
    private static class Data {
        // Only read, from configs written before 26.3 (see
        // BorderlessHandler.initializeFromConfig): null is never written.
        String screen_mode = null;
        String f11_mode = F11Mode.BORDERLESS.name();
        String fps_overlay_mode = FpsOverlayMode.OFF.name();
        String fps_overlay_position = FpsOverlayPosition.TOP_LEFT.name();
        boolean fps_overlay_memory = false;
        boolean fps_overlay_gpu = false;
        int fps_overlay_margin = FpsOverlayState.DEFAULT_MARGIN;
        boolean fps_overlay_background = false;
        int unfocused_fps_limit = UnfocusedFpsState.OFF;
        int unfocused_volume = UnfocusedVolumeState.DEFAULT_PERCENT;
        boolean minimized_skip_render = false;
        int idle_fps_delay = IdleFpsState.OFF;
        int idle_fps_limit = IdleFpsState.DEFAULT_LIMIT;
        int idle_fps_second_delay = IdleFpsState.OFF;
        int idle_fps_second_limit = IdleFpsState.DEFAULT_SECOND_LIMIT;
        boolean fog_terrain = true;
        boolean fog_water = true;
        boolean fog_lava = true;
        boolean fog_powder_snow = true;
        int cloud_height = CloudState.DEFAULT_HEIGHT;
        boolean overlay_water = true;
        boolean overlay_fire = true;
        boolean overlay_fire_smart = false;
        boolean overlay_pumpkin = true;
        boolean overlay_freeze = true;
        boolean overlay_portal = true;
        boolean overlay_spyglass = true;
        String bob_camera = CameraBobMode.FULL.name();
        boolean bob_hand = true;
        String enchantment_level_style = EnchantmentLevelStyle.MIXED.name();
        int distortion_portal = DistortionState.DEFAULT_PERCENT;
        int distortion_nausea = DistortionState.DEFAULT_PERCENT;
        int fov_speed = FovState.DEFAULT_PERCENT;
        int fov_flying = FovState.DEFAULT_PERCENT;
        int fov_bow = FovState.DEFAULT_PERCENT;
        int fov_fluid = FovState.DEFAULT_PERCENT;
        // The distance_* keys are not fields: one per DistanceCategory,
        // read and written by readDistances() and saveCurrent().
        String zoom_mode = ZoomMode.HOLD.name();
        int zoom_level = ZoomState.DEFAULT_LEVEL;
        boolean zoom_scroll = true;
        boolean zoom_smooth = true;
        boolean zoom_hide_hand = true;
        boolean zoom_hide_hud = false;
        int fog_terrain_start = FogState.DEFAULT_START;
        boolean sky_sun_moon = true;
        boolean sky_stars = true;
        boolean sky_weather = true;
        String beacon_beam = BeaconBeamMode.NORMAL.name();
        boolean hud_held_item_name = true;
        boolean hud_transparent_chat = false;
        boolean toast_advancements = true;
        boolean toast_recipes = true;
        boolean toast_tutorial = true;
        boolean toast_unverified_chat = true;
        boolean toast_narrator = true;
        boolean toast_pack_download = true;
        boolean fast_language_reload = true;
        int overlay_fire_height = ScreenEffectState.MAX_FIRE_HEIGHT;
        boolean overlay_totem = true;
        String night_vision = NightVisionMode.FLICKER.name();
        boolean effect_particles_own = true;
        String nametags = NametagMode.ALL.name();
        int brightness_extra = 0;
        boolean darkness_overworld = true;
        boolean darkness_nether = false;
        boolean darkness_end = false;
        boolean darkness_other = false;
        boolean darkness_moon_phases = true;
    }

    public record LoadedConfig(@Nullable ScreenMode legacyScreenMode, F11Mode f11Mode,
                               FpsOverlayMode fpsOverlayMode,
                               FpsOverlayPosition fpsOverlayPosition,
                               boolean fpsOverlayMemory, boolean fpsOverlayGpu,
                               int fpsOverlayMargin, boolean fpsOverlayBackground,
                               int unfocusedFpsLimit, int unfocusedVolume,
                               boolean minimizedSkipRender,
                               int idleFpsDelay, int idleFpsLimit,
                               int idleFpsSecondDelay, int idleFpsSecondLimit,
                               boolean terrainFog, boolean waterFog,
                               boolean lavaFog, boolean powderSnowFog,
                               int cloudHeight,
                               boolean waterOverlay, boolean fireOverlay,
                               boolean smartFire,
                               boolean pumpkinOverlay, boolean freezeOverlay,
                               boolean portalOverlay, boolean spyglassOverlay,
                               CameraBobMode cameraBobMode, boolean handBob,
                               EnchantmentLevelStyle enchantmentLevelStyle,
                               int distortionPortal, int distortionNausea,
                               int fovSpeed, int fovFlying,
                               int fovBow, int fovFluid,
                               int[] distances, List<String> alwaysDrawn,
                               ZoomMode zoomMode, int zoomLevel,
                               boolean zoomScroll, boolean zoomSmooth,
                               boolean zoomHideHand, boolean zoomHideHud,
                               int fogTerrainStart,
                               boolean sunMoon, boolean stars, boolean weather,
                               BeaconBeamMode beaconBeamMode,
                               boolean heldItemName, boolean chatTransparent,
                               boolean advancementToasts, boolean recipeToasts,
                               boolean tutorialToasts, boolean unverifiedChatToast,
                               boolean narratorToast, boolean packDownloadToast,
                               boolean fastLanguageReload,
                               int fireHeight, boolean totemAnimation,
                               NightVisionMode nightVisionMode, boolean ownEffectParticles,
                               NametagMode nametagMode,
                               int brightnessExtra, boolean overworldDark,
                               boolean netherDark, boolean endDark,
                               boolean otherDark, boolean moonPhases) {
    }

    private BorderlessConfigFile() {
    }

    public static LoadedConfig load() {
        Data data = new Data();
        JsonObject json = new JsonObject();
        if (Files.exists(PATH)) {
            try {
                JsonElement root = JsonParser.parseString(Files.readString(PATH));
                if (root.isJsonObject()) {
                    json = root.getAsJsonObject();
                    data = GSON.fromJson(json, Data.class);
                } else if (!root.isJsonNull()) {
                    throw new JsonParseException("Expected a JSON object");
                }
            } catch (Exception e) {
                // Unreadable or not valid JSON: start from the defaults, but
                // keep the file for the player, since the next save
                // overwrites it.
                LOGGER.warn("Could not read {}, using the default settings", PATH, e);
                backUpUnreadableFile();
                data = new Data();
                json = new JsonObject();
            }
        }
        return new LoadedConfig(
                parseOrDefault(ScreenMode.class, data.screen_mode, null),
                parseOrDefault(F11Mode.class, data.f11_mode, F11Mode.BORDERLESS),
                parseOrDefault(FpsOverlayMode.class, data.fps_overlay_mode, FpsOverlayMode.OFF),
                parseOrDefault(FpsOverlayPosition.class, data.fps_overlay_position,
                        FpsOverlayPosition.TOP_LEFT),
                data.fps_overlay_memory, data.fps_overlay_gpu,
                data.fps_overlay_margin, data.fps_overlay_background,
                data.unfocused_fps_limit, data.unfocused_volume,
                data.minimized_skip_render,
                data.idle_fps_delay, data.idle_fps_limit,
                data.idle_fps_second_delay, data.idle_fps_second_limit,
                data.fog_terrain, data.fog_water, data.fog_lava, data.fog_powder_snow,
                data.cloud_height,
                data.overlay_water, data.overlay_fire, data.overlay_fire_smart,
                data.overlay_pumpkin, data.overlay_freeze,
                data.overlay_portal, data.overlay_spyglass,
                parseOrDefault(CameraBobMode.class, data.bob_camera, CameraBobMode.FULL),
                data.bob_hand,
                parseOrDefault(EnchantmentLevelStyle.class, data.enchantment_level_style,
                        EnchantmentLevelStyle.MIXED),
                data.distortion_portal, data.distortion_nausea,
                data.fov_speed, data.fov_flying, data.fov_bow, data.fov_fluid,
                readDistances(json), readAlwaysDrawn(json),
                parseOrDefault(ZoomMode.class, data.zoom_mode, ZoomMode.HOLD),
                data.zoom_level, data.zoom_scroll, data.zoom_smooth,
                data.zoom_hide_hand, data.zoom_hide_hud,
                data.fog_terrain_start,
                data.sky_sun_moon, data.sky_stars, data.sky_weather,
                parseOrDefault(BeaconBeamMode.class, data.beacon_beam, BeaconBeamMode.NORMAL),
                data.hud_held_item_name, data.hud_transparent_chat,
                data.toast_advancements, data.toast_recipes, data.toast_tutorial,
                data.toast_unverified_chat, data.toast_narrator, data.toast_pack_download,
                data.fast_language_reload,
                data.overlay_fire_height, data.overlay_totem,
                parseOrDefault(NightVisionMode.class, data.night_vision, NightVisionMode.FLICKER),
                data.effect_particles_own,
                parseOrDefault(NametagMode.class, data.nametags, NametagMode.ALL),
                data.brightness_extra, data.darkness_overworld, data.darkness_nether,
                data.darkness_end, data.darkness_other, data.darkness_moon_phases);
    }

    /**
     * Persists the CURRENT live state of every setting, read from its
     * owner (BorderlessHandler for window state, FpsOverlayState for the
     * overlay, FogState for fog, CloudState for cloud height,
     * ScreenEffectState for the water/fire overlays, BobbingState for the
     * bobbing settings, EnchantmentLevelState for the numeral style).
     * Having a single
     * gathering point means new settings can't be accidentally clobbered
     * by a save triggered from an unrelated option, which is what would
     * happen if each caller passed only the values it knows about.
     */
    public static void saveCurrent() {
        if (batchDepth > 0) {
            savePending = true;
            return;
        }
        Data data = new Data();
        data.f11_mode = BorderlessHandler.getF11Target().name();
        data.fps_overlay_mode = FpsOverlayState.getMode().name();
        data.fps_overlay_position = FpsOverlayState.getPosition().name();
        data.fps_overlay_memory = FpsOverlayState.isMemoryEnabled();
        data.fps_overlay_gpu = FpsOverlayState.isGpuEnabled();
        data.fps_overlay_margin = FpsOverlayState.getMargin();
        data.fps_overlay_background = FpsOverlayState.isBackgroundEnabled();
        data.unfocused_fps_limit = UnfocusedFpsState.getLimit();
        data.unfocused_volume = UnfocusedVolumeState.getPercent();
        data.minimized_skip_render = MinimizedRenderState.isEnabled();
        data.idle_fps_delay = IdleFpsState.getDelayMinutes();
        data.idle_fps_limit = IdleFpsState.getLimit();
        data.idle_fps_second_delay = IdleFpsState.getSecondDelayMinutes();
        data.idle_fps_second_limit = IdleFpsState.getSecondLimit();
        data.fog_terrain = FogState.isTerrainFogEnabled();
        data.fog_water = FogState.isWaterFogEnabled();
        data.fog_lava = FogState.isLavaFogEnabled();
        data.fog_powder_snow = FogState.isPowderSnowFogEnabled();
        data.cloud_height = CloudState.getHeight();
        data.overlay_water = ScreenEffectState.isWaterOverlayEnabled();
        data.overlay_fire = ScreenEffectState.isFireOverlayEnabled();
        data.overlay_fire_smart = ScreenEffectState.isSmartFireEnabled();
        data.overlay_pumpkin = ScreenEffectState.isPumpkinOverlayEnabled();
        data.overlay_freeze = ScreenEffectState.isFreezeOverlayEnabled();
        data.overlay_portal = ScreenEffectState.isPortalOverlayEnabled();
        data.overlay_spyglass = ScreenEffectState.isSpyglassOverlayEnabled();
        data.bob_camera = BobbingState.getCameraBobMode().name();
        data.bob_hand = BobbingState.isHandBobEnabled();
        data.enchantment_level_style = EnchantmentLevelState.getStyle().name();
        data.distortion_portal = DistortionState.getPortalPercent();
        data.distortion_nausea = DistortionState.getNauseaPercent();
        data.fov_speed = FovState.getSpeedPercent();
        data.fov_flying = FovState.getFlyingPercent();
        data.fov_bow = FovState.getBowPercent();
        data.fov_fluid = FovState.getFluidPercent();
        data.zoom_mode = ZoomState.getMode().name();
        data.zoom_level = ZoomState.getInitialLevel();
        data.zoom_scroll = ZoomState.isScrollEnabled();
        data.zoom_smooth = ZoomState.isSmoothEnabled();
        data.zoom_hide_hand = ZoomState.isHideHandEnabled();
        data.zoom_hide_hud = ZoomState.isHideHudEnabled();
        data.fog_terrain_start = FogState.getTerrainStart();
        data.sky_sun_moon = SkyState.isSunMoonEnabled();
        data.sky_stars = SkyState.isStarsEnabled();
        data.sky_weather = SkyState.isWeatherEnabled();
        data.beacon_beam = SkyState.getBeaconBeamMode().name();
        data.hud_held_item_name = HudState.isHeldItemNameEnabled();
        data.hud_transparent_chat = HudState.isChatTransparent();
        data.toast_advancements = ToastState.isAdvancementsEnabled();
        data.toast_recipes = ToastState.isRecipesEnabled();
        data.toast_tutorial = ToastState.isTutorialEnabled();
        data.toast_unverified_chat = ToastState.isUnverifiedChatEnabled();
        data.toast_narrator = ToastState.isNarratorEnabled();
        data.toast_pack_download = ToastState.isPackDownloadEnabled();
        data.fast_language_reload = LanguageState.isFastReloadEnabled();
        data.overlay_fire_height = ScreenEffectState.getFireHeight();
        data.overlay_totem = ScreenEffectState.isTotemAnimationEnabled();
        data.night_vision = StatusEffectState.getNightVisionMode().name();
        data.effect_particles_own = StatusEffectState.isOwnParticlesEnabled();
        data.nametags = NametagState.getMode().name();
        data.brightness_extra = BrightnessState.getExtra();
        data.darkness_overworld = BrightnessState.isOverworldDark();
        data.darkness_nether = BrightnessState.isNetherDark();
        data.darkness_end = BrightnessState.isEndDark();
        data.darkness_other = BrightnessState.isOtherDark();
        data.darkness_moon_phases = BrightnessState.isMoonPhasesEnabled();
        JsonObject json = GSON.toJsonTree(data).getAsJsonObject();
        for (DistanceCategory category : DistanceCategory.values()) {
            json.addProperty(category.configKey(), DistanceState.get(category));
        }
        json.add(ALWAYS_DRAWN_KEY, GSON.toJsonTree(AlwaysDrawnList.getEntries()));
        write(GSON.toJson(json));
    }

    /**
     * One value per DistanceCategory, indexed by ordinal, for
     * DistanceState.init. A missing key (an older config, or a category
     * added since) is DEFAULT; one that is not a number is DEFAULT too,
     * and the log says so.
     */
    private static int[] readDistances(JsonObject json) {
        DistanceCategory[] categories = DistanceCategory.values();
        int[] distances = new int[categories.length];
        for (DistanceCategory category : categories) {
            JsonElement value = json.get(category.configKey());
            if (value == null) {
                distances[category.ordinal()] = DistanceState.DEFAULT;
            } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                distances[category.ordinal()] = value.getAsNumber().intValue();
            } else {
                LOGGER.warn("Ignoring {} in {}: not a number", category.configKey(), PATH);
                distances[category.ordinal()] = DistanceState.DEFAULT;
            }
        }
        return distances;
    }

    /** The texts in the list; anything else in it is skipped, and logged. */
    private static List<String> readAlwaysDrawn(JsonObject json) {
        List<String> entries = new ArrayList<>();
        JsonElement value = json.get(ALWAYS_DRAWN_KEY);
        if (value == null) {
            return entries;
        }
        if (!value.isJsonArray()) {
            LOGGER.warn("Ignoring {} in {}: not a list", ALWAYS_DRAWN_KEY, PATH);
            return entries;
        }
        for (JsonElement entry : value.getAsJsonArray()) {
            if (entry.isJsonPrimitive()) {
                entries.add(entry.getAsString());
            } else {
                LOGGER.warn("Ignoring an entry of {} in {}: not text", ALWAYS_DRAWN_KEY, PATH);
            }
        }
        return entries;
    }

    /**
     * Applies several changes and writes the file once at the end, rather
     * than once per change: closing the config screen or applying Sodium's
     * page can change a dozen options at a time. Nested batches write when
     * the outermost one ends.
     */
    public static void batch(Runnable changes) {
        batchDepth++;
        try {
            changes.run();
        } finally {
            batchDepth--;
            if (batchDepth == 0 && savePending) {
                savePending = false;
                saveCurrent();
            }
        }
    }

    /**
     * Writes to a temporary file and then moves it over the real one, so
     * the game closing mid-write can never leave a truncated config. The
     * folder is created first: Fabric only creates config/ when some mod
     * asks it for that folder, and this file does not go through the
     * loader.
     */
    private static void write(String json) {
        try {
            Files.createDirectories(PATH.getParent());
            Path temp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
            Files.writeString(temp, json);
            try {
                Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            // Not critical: the settings still apply, they just won't be
            // remembered next time. Better that than crashing.
            LOGGER.warn("Could not save {}", PATH, e);
        }
    }

    /** Copies an unreadable config to borderlesswindow.json.bak. */
    private static void backUpUnreadableFile() {
        Path backup = PATH.resolveSibling(PATH.getFileName() + ".bak");
        try {
            Files.copy(PATH, backup, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.warn("Kept a copy of the unreadable file as {}", backup);
        } catch (IOException e) {
            LOGGER.warn("Could not back up {}", PATH, e);
        }
    }

    private static <T extends Enum<T>> T parseOrDefault(Class<T> type, String value, @Nullable T fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
