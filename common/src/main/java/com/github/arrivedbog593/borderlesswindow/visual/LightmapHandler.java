package com.github.arrivedbog593.borderlesswindow.visual;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/**
 * Applies BrightnessState to Minecraft's light map: the 16x16 image, block
 * light by sky light, that everything in the world is tinted with.
 * <p>
 * It works on vanilla's finished colors instead of replacing its formula,
 * so the warm tint of torches, the Brightness setting, boss fights and
 * whatever other mods change in it all carry over.
 * <p>
 * DARKER. Vanilla never lets a place go black: it adds a floor to every
 * color. Rather than undoing that floor, each color is scaled by how much
 * real light its cell has, which is zero with neither block nor sky light.
 * Sky light counts in full by day and only as much as the moon gives at
 * night.
 * <p>
 * BRIGHTER. Each color moves toward white, reaching it at the maximum.
 * <p>
 * Effects keep their meaning: Night Vision and Conduit Power see through
 * the dark, and Darkness takes away the extra brightness, as it does with
 * vanilla's own Brightness.
 */
public final class LightmapHandler {

    /** The share of a vanilla night's light a full moon leaves. */
    private static final float FULL_MOON_LIGHT = 0.6F;

    private static final float[] LIGHT_CURVE = new float[16];

    static {
        for (int light = 0; light < LIGHT_CURVE.length; light++) {
            LIGHT_CURVE[light] = lightCurve(light);
        }
    }

    // Set by prepare() before each redraw, read for its 256 cells.
    private static float darkness = 0.0F;
    private static float skyShare = 1.0F;
    private static float extraLight = 0.0F;

    private LightmapHandler() {
    }

    /** Once per redraw of the light map, before its colors are computed. */
    public static void prepare(ClientLevel level, LocalPlayer player, float partialTick) {
        darkness = 0.0F;
        extraLight = 0.0F;
        int extra = BrightnessState.getExtra();
        if (extra == 0 || level == null || player == null) {
            return;
        }
        if (extra > 0) {
            float bright = extra / (float) BrightnessState.EXTRA;
            extraLight = Math.max(0.0F, bright - darknessEffect(player, partialTick));
        } else if (isDark(level.dimension())) {
            float dark = -extra / (float) BrightnessState.EXTRA;
            darkness = dark * (1.0F - seeingInTheDark(player, partialTick));
            skyShare = level.getSkyFlashTime() > 0 ? 1.0F : skyShare(
                    daylight(level.getTimeOfDay(1.0F)),
                    BrightnessState.isMoonPhasesEnabled() ? level.getMoonBrightness() : 0.0F);
        }
    }

    /** The color for one cell of the light map, given vanilla's. */
    public static int apply(int blockLight, int skyLight, int color) {
        if (darkness > 0.0F) {
            return scale(color, keptLight(blockLight, skyLight, skyShare, darkness));
        }
        if (extraLight > 0.0F) {
            return towardWhite(color, extraLight);
        }
        return color;
    }

    /** 0 in a cell with no light and full darkness, 1 where nothing changes. */
    static float keptLight(int blockLight, int skyLight, float skyShare, float darkness) {
        float light = Math.max(LIGHT_CURVE[blockLight], LIGHT_CURVE[skyLight] * skyShare);
        return 1.0F - darkness * (1.0F - light);
    }

    /**
     * Rises quickly from 0, so only places with little or no light change:
     * about half is kept at light level 3, and nearly all from 10 up.
     */
    private static float lightCurve(int light) {
        float missing = 1.0F - light / 15.0F;
        return 1.0F - missing * missing * missing;
    }

    /** How much of its light the sky keeps: all by day, the moon's at night. */
    static float skyShare(float daylight, float moonBrightness) {
        return Mth.lerp(daylight, FULL_MOON_LIGHT * moonBrightness, 1.0F);
    }

    /**
     * 1 by day, 0 at night. Level.getSkyDarken's curve without its rain
     * and thunder part: a storm at noon is not a night.
     */
    static float daylight(float timeOfDay) {
        return Mth.clamp(Mth.cos(timeOfDay * Mth.TWO_PI) * 2.0F + 0.8F, 0.0F, 1.0F);
    }

    private static boolean isDark(ResourceKey<Level> dimension) {
        if (dimension == Level.OVERWORLD) {
            return BrightnessState.isOverworldDark();
        }
        if (dimension == Level.NETHER) {
            return BrightnessState.isNetherDark();
        }
        if (dimension == Level.END) {
            return BrightnessState.isEndDark();
        }
        return BrightnessState.isOtherDark();
    }

    /** The same two effects, in the same order, as vanilla's light map. */
    private static float seeingInTheDark(LocalPlayer player, float partialTick) {
        if (player.hasEffect(MobEffects.NIGHT_VISION)) {
            return Mth.clamp(GameRenderer.getNightVisionScale(player, partialTick), 0.0F, 1.0F);
        }
        return player.hasEffect(MobEffects.CONDUIT_POWER) ? player.getWaterVision() : 0.0F;
    }

    /** What vanilla subtracts from its Brightness under Darkness. */
    private static float darknessEffect(LocalPlayer player, float partialTick) {
        MobEffectInstance effect = player.getEffect(MobEffects.DARKNESS);
        if (effect == null) {
            return 0.0F;
        }
        return effect.getBlendFactor(player, partialTick)
                * Minecraft.getInstance().options.darknessEffectScale().get().floatValue();
    }

    // Both treat red, green and blue alike, so the byte order is irrelevant.

    static int scale(int color, float factor) {
        int first = Math.round((color & 0xFF) * factor);
        int second = Math.round((color >> 8 & 0xFF) * factor);
        int third = Math.round((color >> 16 & 0xFF) * factor);
        return color & 0xFF000000 | third << 16 | second << 8 | first;
    }

    static int towardWhite(int color, float amount) {
        int first = Math.round(Mth.lerp(amount, color & 0xFF, 255.0F));
        int second = Math.round(Mth.lerp(amount, color >> 8 & 0xFF, 255.0F));
        int third = Math.round(Mth.lerp(amount, color >> 16 & 0xFF, 255.0F));
        return color & 0xFF000000 | third << 16 | second << 8 | first;
    }
}
