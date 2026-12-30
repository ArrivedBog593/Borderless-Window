package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.BrightnessState;
import com.github.arrivedbog593.borderlesswindow.visual.LightmapHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Since 26.1 the light map is worked out here and drawn later, by
 * Lightmap. This prepares the brightness past Minecraft's own range
 * (BrightnessState) at the same moment; LightmapMixin applies it.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {

    /** Vanilla's "redraw on the next frame", set once per game tick. */
    @Shadow
    private boolean needsUpdate;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extract", at = @At("HEAD"))
    private void borderlesswindow$prepareBrightness(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        BrightnessState.followVanilla();
        // No ticks while the game is paused: redraw for our own changes.
        if (BrightnessState.consumeLightmapStale()) {
            this.needsUpdate = true;
        }
        if (this.needsUpdate) {
            LightmapHandler.prepare(this.minecraft.level, this.minecraft.player, partialTicks);
        }
    }
}
