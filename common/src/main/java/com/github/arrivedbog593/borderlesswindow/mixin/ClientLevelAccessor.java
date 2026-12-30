package com.github.arrivedbog593.borderlesswindow.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Whether lightning is lighting up the sky. See LightmapHandler. */
@Mixin(ClientLevel.class)
public interface ClientLevelAccessor {

    /** 0 with vanilla's Hide Lightning Flashes on. */
    @Invoker("getSkyFlashTime")
    int borderlesswindow$getSkyFlashTime();
}
