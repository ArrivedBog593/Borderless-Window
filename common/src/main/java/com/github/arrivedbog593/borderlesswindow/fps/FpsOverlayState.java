package com.github.arrivedbog593.borderlesswindow.fps;

import com.github.arrivedbog593.borderlesswindow.config.BorderlessConfigFile;
import net.minecraft.client.Minecraft;

/**
 * Holds the FPS overlay settings (mode, position, margin, background,
 * and the memory and GPU line), mirroring the role BorderlessHandler plays for the screen mode.
 * Both UIs (the vanilla config screen and the Sodium video settings
 * integration) read and write through this class, so they always agree.
 * <p>
 * Every setter persists immediately to config/borderlesswindow.json --
 *  the same behavior as the screen mode options. init() is the only entry
 * that does NOT save: it is called once at startup by
 * BorderlessHandler.initializeFromConfig() with the values just loaded
 * from disk, and saving there would be redundant.
 */
public final class FpsOverlayState {

    /** Distance to the edges of the screen, in GUI pixels. */
    public static final int MIN_MARGIN = 0;
    public static final int MAX_MARGIN = 50;
    public static final int DEFAULT_MARGIN = 4;

    private static FpsOverlayMode mode = FpsOverlayMode.OFF;
    private static FpsOverlayPosition position = FpsOverlayPosition.TOP_LEFT;
    private static boolean memory = false;
    private static boolean gpu = false;
    private static int margin = DEFAULT_MARGIN;
    private static boolean background = false;

    private FpsOverlayState() {
    }

    /** Called once at startup with the values loaded from disk. */
    public static void init(FpsOverlayMode loadedMode, FpsOverlayPosition loadedPosition,
                            boolean loadedMemory, boolean loadedGpu,
                            int loadedMargin, boolean loadedBackground) {
        mode = loadedMode;
        position = loadedPosition;
        memory = loadedMemory;
        gpu = loadedGpu;
        margin = Math.clamp(loadedMargin, MIN_MARGIN, MAX_MARGIN);
        background = loadedBackground;
    }

    public static FpsOverlayMode getMode() {
        return mode;
    }

    public static void setMode(FpsOverlayMode newMode) {
        mode = newMode;
        BorderlessConfigFile.saveCurrent();
    }

    public static FpsOverlayPosition getPosition() {
        return position;
    }

    public static void setPosition(FpsOverlayPosition newPosition) {
        position = newPosition;
        BorderlessConfigFile.saveCurrent();
    }

    public static boolean isMemoryEnabled() {
        return memory;
    }

    public static void setMemoryEnabled(boolean enabled) {
        memory = enabled;
        BorderlessConfigFile.saveCurrent();
    }

    public static boolean isGpuEnabled() {
        return gpu;
    }

    public static void setGpuEnabled(boolean enabled) {
        gpu = enabled;
        BorderlessConfigFile.saveCurrent();
    }

    public static int getMargin() {
        return margin;
    }

    /** Memory only, for the slider; call {@link #persist()} afterwards. */
    public static void applyMargin(int newMargin) {
        margin = Math.clamp(newMargin, MIN_MARGIN, MAX_MARGIN);
    }

    public static void setMargin(int newMargin) {
        applyMargin(newMargin);
        persist();
    }

    public static void persist() {
        BorderlessConfigFile.saveCurrent();
    }

    public static boolean isBackgroundEnabled() {
        return background;
    }

    public static void setBackgroundEnabled(boolean enabled) {
        background = enabled;
        BorderlessConfigFile.saveCurrent();
    }

    /**
     * Whether the overlay needs Minecraft to measure GPU utilization.
     * Vanilla only measures it while F3 shows it (see MinecraftMixin), so
     * this is what keeps the timer query running with F3 closed -- and
     * only while the GPU is actually on screen, since each measured frame
     * costs two GPU timestamps.
     * <p>
     * Never outside a world: entering one straight from the launcher
     * (quick play) runs a frame inside another, and Minecraft cannot
     * measure two at once ("Current profile not ended"), which left the
     * world stuck loading.
     */
    public static boolean isGpuMeasured() {
        return gpu && mode != FpsOverlayMode.OFF && Minecraft.getInstance().level != null;
    }
}
