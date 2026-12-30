package com.github.arrivedbog593.borderlesswindow.mixin;

import com.github.arrivedbog593.borderlesswindow.general.HudState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Transparent Chat (HudState), for the box the messages are typed in. */
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {

    @ModifyExpressionValue(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundColor(I)I"))
    private int borderlesswindow$transparentInput(int color) {
        return HudState.isChatTransparent() ? 0 : color;
    }
}
