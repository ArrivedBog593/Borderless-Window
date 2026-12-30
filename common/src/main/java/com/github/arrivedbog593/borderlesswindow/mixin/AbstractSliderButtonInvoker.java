package com.github.arrivedbog593.borderlesswindow.mixin;

import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Moves a slider from code, as a drag would. See VideoSettingsScreenMixin. */
@Mixin(AbstractSliderButton.class)
public interface AbstractSliderButtonInvoker {

    @Invoker("setValue")
    void borderlesswindow$setValue(double value);
}
