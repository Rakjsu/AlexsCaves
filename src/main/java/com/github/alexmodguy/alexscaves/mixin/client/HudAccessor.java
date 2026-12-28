package com.github.alexmodguy.alexscaves.mixin.client;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Gui.class)
public interface HudAccessor {
    @Accessor("tickCount")
    int getTickCount();
}
