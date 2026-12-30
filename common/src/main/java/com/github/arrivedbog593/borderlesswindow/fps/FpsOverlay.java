package com.github.arrivedbog593.borderlesswindow.fps;

import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.GpuSurface;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;

/**
 * Draws the FPS overlay. Loader-neutral: each loader calls
 * {@link #render} once per frame after the HUD is drawn (NeoForge:
 * RenderHudEvent.Post). Fully independent of Sodium; the only mixin it
 * relies on keeps vanilla measuring GPU utilization with F3 closed (see
 * MinecraftMixin), for the GPU figure below.
 * <p>
 * With "Show Memory" or "Show GPU" on, a second line follows, in either
 * mode: "Mem 45% 1840/4096 MiB - GPU 35%", F3's own figures.
 * <p>
 * SIMPLE mode shows "60 FPS"; EXTENDED shows a single line:
 * "60 FPS (Min 55 - Avg 58 - Max 62)".
 * <p>
 * MEASUREMENT APPROACH -- why we sample vanilla's counter instead of
 * timing frames ourselves: a first implementation measured the elapsed
 * time between consecutive render events and derived min/avg/max from
 * those deltas. That is subtly wrong under VSync: the GPU driver queues
 * 1-3 frames, so the CPU alternately runs ahead (short deltas) and
 * blocks on the full queue (long deltas). CPU-side frame times
 * genuinely oscillate around the average even while the on-screen
 * presentation is a perfectly paced 180 FPS -- producing absurd
 * readings like "Max 278" with VSync capping at 180, and a "Min" stuck
 * well below what the player actually experiences.
 * <p>
 * Vanilla's own FPS counter (Minecraft.getFps(), the same number F3
 * shows) counts frames actually presented per rolling second, so it is
 * ground truth for what the player sees. We sample it once per second
 * into a 15-sample sliding window and take the min / average / max of
 * those samples. At a steady 180 FPS all three read 180, and Max can
 * never exceed the VSync cap. Since every sample is already a
 * one-second average, the raw minimum of the window is naturally
 * hitch-resistant -- no percentile machinery needed.
 * <p>
 * The overlay hides itself while the F3 debug screen is open (F3
 * already shows FPS), and while the GUI is hidden with F1; sampling
 * continues in both cases so the stats stay warm.
 */
public final class FpsOverlay {

    /** Sliding window over which min / avg / max are computed. */
    private static final long WINDOW_NANOS = 15_000_000_000L;

    /**
     * One sample per second: vanilla recomputes its FPS counter once
     * per second, so sampling faster would only record duplicates.
     */
    private static final long SAMPLE_INTERVAL_NANOS = 1_000_000_000L;

    /**
     * A gap longer than this between render events means rendering of
     * the in-world HUD was paused (menu screen, a window minimized). The
     * window is reset, and one full sample interval must elapse before
     * sampling resumes -- vanilla's counter needs a second to reflect
     * in-world rendering again after such a pause.
     */
    private static final long PAUSE_THRESHOLD_NANOS = 2_000_000_000L;

    /** Don't show min / avg / max until the window has this many samples. */
    private static final int MIN_SAMPLES = 2;

    private static final int TEXT_COLOR = 0xFFFFFFFF;

    /** The color F3 puts behind its own lines. */
    private static final int BACKGROUND_COLOR = 0x90505050;
    private static final int BACKGROUND_PADDING = 2;

    private record FpsSample(long timestampNanos, int fps) {
    }

    /** Gap between the FPS line and the memory/GPU line. */
    private static final int LINE_SPACING = 2;
    private static final long STATS_REFRESH_NANOS = 500_000_000L;
    private static final long BYTES_PER_MIB = 1024L * 1024L;
    /** What Max Framerate reports at "Unlimited", as F3 reads it too. */
    private static final int UNLIMITED_FRAMERATE = 260;
    private static final Component SEPARATOR = Component.literal(" · ");

    private static final ArrayDeque<FpsSample> samples = new ArrayDeque<>();
    private static Component statsLine = null;
    private static boolean statsLineMemory = false;
    private static boolean statsLineGpu = false;
    private static long statsLineNanos = 0L;
    private static long lastRenderNanos = 0L;
    private static long lastSampleNanos = 0L;

    private FpsOverlay() {
    }

    public static void render(GuiGraphicsExtractor guiGraphics) {
        if (FpsOverlayState.getMode() == FpsOverlayMode.OFF) {
            // Drop any stale data, so re-enabling starts a fresh window.
            samples.clear();
            lastRenderNanos = 0L;
            lastSampleNanos = 0L;
            statsLine = null;
            return;
        }

        long now = System.nanoTime();
        Minecraft minecraft = Minecraft.getInstance();
        sample(now, minecraft);

        if (minecraft.gui.hud.isHidden() || minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }

        draw(guiGraphics, minecraft);
    }

    private static void sample(long now, Minecraft minecraft) {
        if (lastRenderNanos != 0L && now - lastRenderNanos > PAUSE_THRESHOLD_NANOS) {
            // Rendering was paused: the old window no longer reflects
            // "now", and vanilla's counter is polluted by the pause.
            // Clearing and delaying the next sample by one interval
            // (lastSampleNanos = now) skips the polluted second.
            samples.clear();
            lastSampleNanos = now;
        }
        lastRenderNanos = now;

        if (now - lastSampleNanos >= SAMPLE_INTERVAL_NANOS) {
            samples.addLast(new FpsSample(now, minecraft.getFps()));
            lastSampleNanos = now;
        }

        while (!samples.isEmpty()
                && now - samples.peekFirst().timestampNanos() > WINDOW_NANOS) {
            samples.removeFirst();
        }
    }

    private static void draw(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        Font font = minecraft.font;

        // SIMPLE:   "60 FPS"
        // EXTENDED: "60 FPS (Min 55 - Avg 58 - Max 62)" -- single line;
        //           "--" placeholders while the window is still warming up.
        Component line = getLine(minecraft);
        // "Mem 45% 1840/4096 MiB - GPU 35%", or null when both are off.
        Component statsLine = getStatsLine(minecraft);

        // The FPS line sits by the edge and the stats line next to it, away
        // from the edge: below it at the top, above it at the bottom.
        FpsOverlayPosition position = FpsOverlayState.getPosition();
        int margin = FpsOverlayState.getMargin();
        int step = font.lineHeight + LINE_SPACING;
        int y = position.isTop()
                ? margin
                : guiGraphics.guiHeight() - margin - font.lineHeight;
        drawLine(guiGraphics, font, line, position, y);
        if (statsLine != null) {
            drawLine(guiGraphics, font, statsLine, position, position.isTop() ? y + step : y - step);
        }
    }

    private static void drawLine(GuiGraphicsExtractor guiGraphics, Font font, Component line,
                                 FpsOverlayPosition position, int y) {
        int margin = FpsOverlayState.getMargin();
        int width = font.width(line);
        int free = guiGraphics.guiWidth() - 2 * margin - width;
        int x = margin + Math.round(free * position.getHorizontal());
        if (FpsOverlayState.isBackgroundEnabled()) {
            // As tall as the step between lines, so two of them neither
            // overlap nor leave a gap.
            guiGraphics.fill(x - BACKGROUND_PADDING, y - 1,
                    x + width + BACKGROUND_PADDING, y - 1 + font.lineHeight + LINE_SPACING,
                    BACKGROUND_COLOR);
        }
        guiGraphics.text(font, line, x, y, TEXT_COLOR, true);
    }

    /**
     * The memory and GPU line, refreshed twice a second rather than every
     * frame: GPU utilization in particular changes from one frame to the
     * next, and a number that never settles cannot be read. Null when
     * neither is on.
     */
    private static Component getStatsLine(Minecraft minecraft) {
        boolean memory = FpsOverlayState.isMemoryEnabled();
        boolean gpu = FpsOverlayState.isGpuEnabled();
        if (!memory && !gpu) {
            statsLine = null;
            return null;
        }
        long now = System.nanoTime();
        if (statsLine != null && memory == statsLineMemory && gpu == statsLineGpu
                && now - statsLineNanos < STATS_REFRESH_NANOS) {
            return statsLine;
        }

        MutableComponent line = Component.empty();
        if (memory) {
            // The same numbers as F3's "Mem:" line: the heap in use, out of
            // the most the JVM may take (-Xmx).
            Runtime runtime = Runtime.getRuntime();
            long max = runtime.maxMemory();
            long used = runtime.totalMemory() - runtime.freeMemory();
            line.append(Component.translatable("borderlesswindow.fps_overlay.memory",
                    used * 100L / max, used / BYTES_PER_MIB, max / BYTES_PER_MIB));
        }
        if (gpu) {
            if (memory) {
                line.append(SEPARATOR);
            }
            line.append(isGpuFigureUnreliable(minecraft)
                    ? Component.translatable("borderlesswindow.fps_overlay.gpu_pending")
                    : getGpuComponent(minecraft.getGpuUtilization()));
        }

        statsLine = line;
        statsLineMemory = memory;
        statsLineGpu = gpu;
        statsLineNanos = now;
        return line;
    }

    /**
     * Minecraft's GPU figure is wrong on Vulkan when VSync is what holds
     * the frame rate down. Its two GPU timestamps then fall on either side
     * of the wait for the monitor's next refresh, so that wait counts as
     * GPU work: F3 itself reads a red 100% while the GPU is mostly idle
     * (seen at 180 FPS on 180 Hz, 100% in F3 against 18% in the Task
     * Manager; OpenGL read 15% in the same scene). With Max Framerate at
     * or under the monitor's refresh rate, Minecraft's own limiter holds
     * the frames back before they start, nothing waits between the
     * timestamps, and the figure is right (seen on 26.3 at 180 Hz: 5% with
     * Max Framerate 180, a false 100% with 190). So "GPU --" only with
     * Vulkan, a present mode that waits for the refresh (FIFO, FIFO
     * relaxed; Vulkan also falls back to FIFO with VSync off when the
     * driver has nothing else) and a cap above the refresh rate or
     * Unlimited (260); also when the monitor's mode is unknown. On OpenGL
     * vanilla's figure always stands, and so it does with "Prefer DXGI
     * Present": the frame then goes out through a DXGI swapchain, which
     * also reports FIFO, but F3 read a sound 18% there in the same scene.
     */
    private static boolean isGpuFigureUnreliable(Minecraft minecraft) {
        if ("OpenGL".equals(RenderSystem.getDevice().getDeviceInfo().backendName())
                || minecraft.windowSurface().isDXGI()) {
            return false;
        }
        GpuSurface.PresentMode mode = minecraft.windowSurface().currentConfiguration()
                .map(GpuSurface.Configuration::presentMode)
                .orElse(null);
        if (mode != GpuSurface.PresentMode.FIFO && mode != GpuSurface.PresentMode.FIFO_RELAXED) {
            return false;
        }
        VideoMode videoMode = minecraft.getWindow().getActiveVideoMode();
        if (videoMode == null) {
            return true;
        }
        int limit = minecraft.getFramerateLimitTracker().getFramerateLimit();
        return limit >= UNLIMITED_FRAMERATE || limit > Math.round(videoMode.getRefreshRate());
    }

    /**
     * F3's "GPU:" figure: the time the GPU spent on a frame, as a share
     * of the whole frame. Past 100% the GPU is the bottleneck, which F3
     * shows as a red 100%, and so does this. It reads 0 until the first
     * measurement comes back (and stays 0 on a driver without timer
     * queries): "--" then, as the FPS line does while warming up.
     */
    private static Component getGpuComponent(double utilization) {
        if (utilization <= 0.0) {
            return Component.translatable("borderlesswindow.fps_overlay.gpu_pending");
        }
        if (utilization > 100.0) {
            return Component.translatable("borderlesswindow.fps_overlay.gpu", 100)
                    .withStyle(ChatFormatting.RED);
        }
        return Component.translatable("borderlesswindow.fps_overlay.gpu", Math.round(utilization));
    }

    private static @NotNull Component getLine(Minecraft minecraft) {
        Component line;
        if (FpsOverlayState.getMode() == FpsOverlayMode.EXTENDED) {
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;
            long total = 0L;
            for (FpsSample sample : samples) {
                min = Math.min(min, sample.fps());
                max = Math.max(max, sample.fps());
                total += sample.fps();
            }
            boolean warm = samples.size() >= MIN_SAMPLES;
            line = Component.translatable("borderlesswindow.fps_overlay.extended",
                    minecraft.getFps(),
                    warm ? String.valueOf(min) : "--",
                    warm ? String.valueOf(Math.round((double) total / samples.size())) : "--",
                    warm ? String.valueOf(max) : "--");
        } else {
            line = Component.translatable("borderlesswindow.fps_overlay.fps",
                    minecraft.getFps());
        }
        return line;
    }
}
