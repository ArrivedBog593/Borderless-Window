package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.BrightnessState;
import com.github.arrivedbog593.borderlesswindow.visual.LightmapHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The brightness past Minecraft's own range (BrightnessState), applied to each color of the
 * light map right as vanilla stores it. See LightmapHandler.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    /** Vanilla's "redraw on the next frame", set once per game tick. */
    @Shadow
    private boolean updateLightTexture;

    @Shadow
    @Final
    private Minecraft minecraft;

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

    /** x is the block light and y the sky light of the cell. */
    @ModifyArg(
            method = "updateLightTexture",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V"),
            index = 2)
    private int borderlesswindow$applyBrightness(int x, int y, int color) {
        return LightmapHandler.apply(x, y, color);
    }
}
