package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.fps.FpsOverlayState;
import com.github.arrivedbog593.borderlesswindow.fps.IdleFpsState;
import com.github.arrivedbog593.borderlesswindow.fps.MinimizedRenderState;
import com.github.arrivedbog593.borderlesswindow.fps.UnfocusedVolumeState;
import com.github.arrivedbog593.borderlesswindow.general.BorderlessHandler;
import com.mojang.blaze3d.platform.Window;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips drawing while the window is minimized (see MinimizedRenderState),
 * re-applies the volume when the focus changes (see UnfocusedVolumeState)
 * and keeps GPU utilization measured for the FPS overlay (see
 * FpsOverlayState.isGpuMeasured). The frame rate caps live in
 * FramerateLimitTrackerMixin.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    public abstract Window getWindow();

    /**
     * Once per frame, after the previous frame's window events were
     * handled: Windows may have undone a Fullscreen resolution change in
     * between (see BorderlessHandler.checkFullscreenMode), or put the
     * window back on screen after Alt+Tab (see
     * BorderlessHandler.checkStrandedFullscreen).
     */
    @Inject(method = "runTick", at = @At("HEAD"))
    private void borderlesswindow$checkFullscreenMode(boolean renderLevel, CallbackInfo ci) {
        BorderlessHandler.applyDeferredMode(this.getWindow());
        BorderlessHandler.checkFullscreenMode(this.getWindow());
        BorderlessHandler.checkStrandedFullscreen(this.getWindow());
    }

    /**
     * The whole frame -- world, GUI, screens -- is drawn by this one call,
     * between NeoForge's RenderFrameEvent Pre and Post. Everything else in
     * runTick (ticks, packets, sound) still runs while it is skipped.
     */
    @WrapWithCondition(method = "runTick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private boolean borderlesswindow$skipRenderWhenMinimized(GameRenderer renderer,
                                                             DeltaTracker deltaTracker, boolean renderLevel) {
        return !MinimizedRenderState.shouldSkipRendering();
    }

    /**
     * Vanilla measures GPU utilization (a GPU timer query around the
     * frame) only while F3 shows its GPU line, and otherwise leaves
     * Minecraft.getGpuUtilization() at 0. The FPS overlay hides itself
     * under F3, so with "Show GPU" on this keeps the measurement going
     * without it. This isCurrentlyEnabled() call is the only one in
     * runTick, and asks about the GPU line: it decides that and nothing
     * else.
     */
    @ModifyExpressionValue(method = "runTick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/Identifier;)Z"))
    private boolean borderlesswindow$measureGpuForOverlay(boolean gpuLineShown) {
        return gpuLineShown || FpsOverlayState.isGpuMeasured();
    }

    /**
     * setWindowActive is the GLFW focus callback's landing point, so this
     * fires on every focus change. Runs at TAIL: windowActive must already
     * hold the new value when the listener gain is recomputed. Clicking
     * back into the game also counts as activity for the idle cap.
     */
    @Inject(method = "setWindowActive", at = @At("TAIL"))
    private void borderlesswindow$onFocusChanged(boolean focused, CallbackInfo ci) {
        UnfocusedVolumeState.refresh();
        if (focused) {
            IdleFpsState.markInput();
        }
    }
}
