package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.LightmapHandler;
import com.github.arrivedbog593.borderlesswindow.visual.LightmapPass;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The brightness past Minecraft's own range (BrightnessState), applied to
 * the light map right after vanilla draws it. What to apply was worked out
 * before, in LightmapRenderStateExtractorMixin. See LightmapHandler.
 */
@Mixin(Lightmap.class)
public abstract class LightmapMixin {

    @Shadow
    @Final
    private GpuTextureView textureView;

    /** Only reached on a redraw, once vanilla's render pass is closed. */
    @Inject(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MappableRingBuffer;rotate()V"))
    private void borderlesswindow$applyBrightness(LightmapRenderState renderState, CallbackInfo ci) {
        if (LightmapHandler.isActive()) {
            LightmapPass.draw(this.textureView);
        }
    }
}
