package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.visual.SkyState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The beacon beam (see BeaconBeamMode). render() draws the beam one
 * section per color, each through this call, the last one 1024 blocks
 * tall; the poses are relative to the beacon block, and yOffset is where
 * the section starts above it.
 * <p>
 * Only beacons: the End gateway's beam goes through the public overload
 * of renderBeaconBeam, from TheEndGatewayRenderer, and is left alone.
 */
@Mixin(BeaconRenderer.class)
public abstract class BeaconRendererMixin {

    @WrapOperation(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BeaconRenderer;renderBeaconBeam(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;FJIII)V"))
    private void borderlesswindow$beaconBeam(PoseStack poseStack, MultiBufferSource bufferSource,
                                             float partialTick, long gameTime, int yOffset,
                                             int height, int color, Operation<Void> original,
                                             @Local(argsOnly = true) BeaconBlockEntity beacon) {
        switch (SkyState.getBeaconBeamMode()) {
            case NORMAL -> original.call(poseStack, bufferSource, partialTick, gameTime,
                    yOffset, height, color);
            case BUILD_LIMIT -> {
                // getMaxBuildHeight is one past the highest placeable block,
                // so the beam ends at the top face of that block.
                Level level = beacon.getLevel();
                int room = level == null ? height
                        : level.getMaxBuildHeight() - beacon.getBlockPos().getY() - yOffset;
                int capped = Math.min(height, room);
                if (capped > 0) {
                    original.call(poseStack, bufferSource, partialTick, gameTime,
                            yOffset, capped, color);
                }
            }
            case HIDDEN -> {
            }
        }
    }
}
