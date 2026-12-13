package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.SkyState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The beacon beam (see BeaconBeamMode). submit() hands the beam over one
 * section per color, each through this call, the last one 2048 blocks
 * tall; the poses are relative to the beacon block, and yOffset is where
 * the section starts above it.
 * <p>
 * Only beacons: the End gateway's beam goes through the public overload
 * of submitBeaconBeam, from TheEndGatewayRenderer, and is left alone.
 */
@Mixin(BeaconRenderer.class)
public abstract class BeaconRendererMixin {

    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BeaconRenderer;submitBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;FFIII)V"))
    private void borderlesswindow$beaconBeam(PoseStack poseStack, SubmitNodeCollector nodeCollector,
                                             float radiusScale, float animationTime, int yOffset,
                                             int height, int color, Operation<Void> original,
                                             @Local(argsOnly = true) BeaconRenderState state) {
        switch (SkyState.getBeaconBeamMode()) {
            case NORMAL -> original.call(poseStack, nodeCollector, radiusScale, animationTime,
                    yOffset, height, color);
            case BUILD_LIMIT -> {
                // getMaxY is the highest placeable block, so the beam ends
                // at the top face of that block.
                ClientLevel level = Minecraft.getInstance().level;
                int room = level == null ? height
                        : level.getMaxY() + 1 - state.blockPos.getY() - yOffset;
                int capped = Math.min(height, room);
                if (capped > 0) {
                    original.call(poseStack, nodeCollector, radiusScale, animationTime,
                            yOffset, capped, color);
                }
            }
            case HIDDEN -> {
            }
        }
    }
}
