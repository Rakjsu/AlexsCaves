package com.github.alexmodguy.alexscaves.server.potion;

import net.minecraft.world.entity.LivingEntity;

/** Effects whose tick also has client side work. */
public interface ACClientTickingEffect {
    boolean tickEffect(LivingEntity entity, int amplifier);
}
