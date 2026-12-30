package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.general.HudState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Transparent Chat (HudState): the messages are drawn as if Minecraft's
 * Text Background Opacity were 0, without touching that setting. The box
 * they are typed in is ChatScreenMixin's.
 */
@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    /** The first number read after asking for that option is its value. */
    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;textBackgroundOpacity()Lnet/minecraft/client/OptionInstance;")),
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
    private float borderlesswindow$transparentMessages(float opacity) {
        return HudState.isChatTransparent() ? 0.0F : opacity;
    }
}
