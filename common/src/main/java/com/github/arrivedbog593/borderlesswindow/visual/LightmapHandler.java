package com.github.arrivedbog593.borderlesswindow.visual;

import com.github.arrivedbog593.borderlesswindow.mixin.ClientLevelAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * Applies BrightnessState to Minecraft's light map: the 16x16 image, block
 * light by sky light, that everything in the world is tinted with.
 * <p>
 * It works on vanilla's finished colors instead of replacing its formula
 * (LightmapPass lays the cells over them), so the warm tint of torches,
 * the Brightness setting, boss fights and whatever other mods change in it
 * all carry over.
 * <p>
 * DARKER. Vanilla never lets a place go black: it adds a floor to every
 * color. Rather than undoing that floor, each color is scaled by how much
 * real light its cell has, which is zero with neither block nor sky light.
 * Sky light counts in full by day and only as much as the moon gives at
 * night. In the End it only counts while one of its flashes lasts.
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

    /** Once per redraw of the light map, before it is drawn. */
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
            skyShare = skyShare(level, partialTick);
        }
    }

    /** Whether the light map prepared last needs anything done to it. */
    public static boolean isActive() {
        return darkness > 0.0F || extraLight > 0.0F;
    }

    /**
     * What to do with one cell of the light map, as an ARGB color: alpha is
     * how much of vanilla's color stays, and the rest is added on top.
     */
    public static int cell(int blockLight, int skyLight) {
        if (darkness > 0.0F) {
            return ARGB.color(Math.round(255.0F * keptLight(blockLight, skyLight, skyShare, darkness)), 0);
        }
        // Toward white: what vanilla's color loses, white gains.
        int added = Math.round(255.0F * extraLight);
        return ARGB.color(255 - added, added, added, added);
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

    private static float skyShare(ClientLevel level, float partialTick) {
        if (((ClientLevelAccessor) level).borderlesswindow$getSkyFlashTime() > 0) {
            return 1.0F;
        }
        Minecraft minecraft = Minecraft.getInstance();
        // The End has sky light, but vanilla only shows it during a flash.
        EndFlashState endFlash = level.endFlashState();
        if (endFlash != null) {
            return minecraft.options.hideLightningFlash().get() ? 0.0F : endFlash.getIntensity(partialTick);
        }
        EnvironmentAttributeProbe attributes = minecraft.gameRenderer.getMainCamera().attributeProbe();
        float moonBrightness = BrightnessState.isMoonPhasesEnabled()
                ? DimensionType.MOON_BRIGHTNESS_PER_PHASE[
                        attributes.getValue(EnvironmentAttributes.MOON_PHASE, partialTick).index()]
                : 0.0F;
        return skyShare(daylight(attributes.getValue(EnvironmentAttributes.SUN_ANGLE, partialTick)), moonBrightness);
    }

    /** How much of its light the sky keeps: all by day, the moon's at night. */
    static float skyShare(float daylight, float moonBrightness) {
        return Mth.lerp(daylight, FULL_MOON_LIGHT * moonBrightness, 1.0F);
    }

    /**
     * 1 by day, 0 at night, from the sun's angle in degrees, 0 being noon.
     * Not from vanilla's sky light, which rain and thunder lower too: a
     * storm at noon is not a night. Without a sun it is always day.
     */
    static float daylight(float sunAngle) {
        return Mth.clamp(Mth.cos(sunAngle * Mth.DEG_TO_RAD) * 2.0F + 0.8F, 0.0F, 1.0F);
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
        return player.getEffectBlendFactor(MobEffects.DARKNESS, partialTick)
                * Minecraft.getInstance().options.darknessEffectScale().get().floatValue();
    }
}
