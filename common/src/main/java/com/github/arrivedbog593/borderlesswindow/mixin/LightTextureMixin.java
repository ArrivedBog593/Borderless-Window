package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.BrightnessState;
import com.github.arrivedbog593.borderlesswindow.visual.LightmapHandler;
import com.github.arrivedbog593.borderlesswindow.visual.LightmapPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The brightness past Minecraft's own range (BrightnessState), applied to
 * the light map right after vanilla draws it. See LightmapHandler.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    /** Vanilla's "redraw on the next frame", set once per game tick. */
    @Shadow
    private boolean updateLightTexture;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private GpuTextureView textureView;

    @Inject(method = "updateLightTexture", at = @At("HEAD"))
    private void borderlesswindow$prepareBrightness(float partialTicks, CallbackInfo ci) {
        BrightnessState.followVanilla();
        // No ticks while the game is paused: redraw for our own changes.
        if (BrightnessState.consumeLightmapStale()) {
            this.updateLightTexture = true;
        }
        if (this.updateLightTexture) {
            LightmapHandler.prepare(this.minecraft.level, this.minecraft.player, partialTicks);
        }
    }

    /** Only reached on a redraw, once vanilla's render pass is closed. */
    @Inject(method = "updateLightTexture",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MappableRingBuffer;rotate()V"))
    private void borderlesswindow$applyBrightness(float partialTicks, CallbackInfo ci) {
        if (LightmapHandler.isActive()) {
            LightmapPass.draw(this.textureView);
        }
    }
}
