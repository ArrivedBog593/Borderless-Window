package com.github.arrivedbog593.borderlesswindow.visual;

import com.github.arrivedbog593.borderlesswindow.config.BorderlessConfigFile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;

/**
 * Holds the brightness: Minecraft's own setting and what the mod adds past
 * both of its ends, as one slider that takes the place of Minecraft's (and
 * of Sodium's copy of it).
 * <p>
 * - {@link #MIN} to -1, darker: places with no light fade to black, down
 *   to pitch black. Nights follow, by moon phase if asked to.
 * - 0 to 100, Minecraft's own Brightness, from Moody to Bright.
 * - 101 to {@link #MAX}, brighter: everything fades to fully lit.
 * <p>
 * WHERE IT LIVES. The 0 to 100 part is Minecraft's gamma option and stays
 * in options.txt, which refuses anything outside its range. Only the part
 * past an end, {@link #getExtra()}, is ours to keep. It only holds while
 * gamma sits at that same end: if something else moves gamma (another
 * mod, an edited options.txt), that is the newer choice and the extra is
 * dropped. See {@link #followVanilla()}.
 * <p>
 * The dimension and moon settings only concern the darker side; the
 * brighter one applies everywhere. LightmapHandler does the math.
 * <p>
 * The slider splits apply from save, like CloudState. Every change marks
 * the light map as stale: vanilla only redraws it on a game tick, so
 * without that nothing would move while a single player game is paused,
 * which is where the slider is dragged.
 */
public final class BrightnessState {

    public static final int MIN = -50;
    public static final int VANILLA_MIN = 0;
    public static final int VANILLA_MAX = 100;
    public static final int MAX = 150;
    public static final int STEP = 1;
    /** Minecraft's own default. */
    public static final int DEFAULT = 50;

    /** How far the slider goes past either end of Minecraft's range. */
    public static final int EXTRA = 50;

    private static int extra = 0;
    private static boolean overworldDark = true;
    private static boolean netherDark = false;
    private static boolean endDark = false;
    private static boolean otherDark = false;
    private static boolean moonPhases = true;

    private static boolean lightmapStale = false;

    private BrightnessState() {
    }

    /** Called once at startup with the values loaded from disk. */
    public static void init(int loadedExtra, boolean loadedOverworld, boolean loadedNether,
                            boolean loadedEnd, boolean loadedOther, boolean loadedMoonPhases) {
        extra = Math.clamp(loadedExtra, -EXTRA, EXTRA);
        overworldDark = loadedOverworld;
        netherDark = loadedNether;
        endDark = loadedEnd;
        otherDark = loadedOther;
        moonPhases = loadedMoonPhases;
        lightmapStale = true;
    }

    /** Where the slider stands, {@link #MIN} to {@link #MAX}. */
    public static int getLevel() {
        followVanilla();
        if (extra < 0) {
            return extra;
        }
        if (extra > 0) {
            return VANILLA_MAX + extra;
        }
        // Clamped: some mods let gamma go past its range.
        return Math.clamp(Math.round(gamma().get() * 100.0D), VANILLA_MIN, VANILLA_MAX);
    }

    /** Past Minecraft's range: negative is darker, positive brighter. */
    public static int getExtra() {
        return extra;
    }

    /** Memory only, for the slider; call {@link #persist()} afterwards. */
    public static void applyLevel(int newLevel) {
        int level = Math.clamp(newLevel, MIN, MAX);
        int vanilla = Math.clamp(level, VANILLA_MIN, VANILLA_MAX);
        gamma().set(vanilla / 100.0D);
        extra = level - vanilla;
        lightmapStale = true;
    }

    /** Drops the extra once gamma has left the end it goes past. */
    public static void followVanilla() {
        if (extra == 0) {
            return;
        }
        double gamma = gamma().get();
        if (extra < 0 ? gamma > 0.0D : gamma < 1.0D) {
            extra = 0;
            changed();
        }
    }

    private static OptionInstance<Double> gamma() {
        return Minecraft.getInstance().options.gamma();
    }

    public static void setLevel(int newLevel) {
        applyLevel(newLevel);
        persist();
    }

    /** Both halves: the extra in our config, gamma in options.txt. */
    public static void persist() {
        BorderlessConfigFile.saveCurrent();
        Minecraft.getInstance().options.save();
    }

    public static boolean isOverworldDark() {
        return overworldDark;
    }

    public static void setOverworldDark(boolean enabled) {
        overworldDark = enabled;
        changed();
    }

    public static boolean isNetherDark() {
        return netherDark;
    }

    public static void setNetherDark(boolean enabled) {
        netherDark = enabled;
        changed();
    }

    public static boolean isEndDark() {
        return endDark;
    }

    public static void setEndDark(boolean enabled) {
        endDark = enabled;
        changed();
    }

    /** Every dimension that is not one of Minecraft's three. */
    public static boolean isOtherDark() {
        return otherDark;
    }

    public static void setOtherDark(boolean enabled) {
        otherDark = enabled;
        changed();
    }

    public static boolean isMoonPhasesEnabled() {
        return moonPhases;
    }

    public static void setMoonPhasesEnabled(boolean enabled) {
        moonPhases = enabled;
        changed();
    }

    private static void changed() {
        lightmapStale = true;
        BorderlessConfigFile.saveCurrent();
    }

    /** Whether the light map has to be redrawn; asking clears it. */
    public static boolean consumeLightmapStale() {
        boolean stale = lightmapStale;
        lightmapStale = false;
        return stale;
    }

    /** Slider label shared by every UI. 0 to 100 reads as in Minecraft. */
    public static Component format(int value) {
        return switch (value) {
            case MIN -> Component.translatable("borderlesswindow.options.brightness.pitch_black");
            case VANILLA_MIN -> Component.translatable("options.gamma.min");
            case DEFAULT -> Component.translatable("options.gamma.default");
            case VANILLA_MAX -> Component.translatable("options.gamma.max");
            case MAX -> Component.translatable("borderlesswindow.options.brightness.full");
            default -> Component.literal(value + "%");
        };
    }
}
