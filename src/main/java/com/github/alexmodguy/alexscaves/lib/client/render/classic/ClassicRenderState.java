package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/** Carries the entity itself: classic renderers read what they need while submitting, in the same frame. */
public class ClassicRenderState<T extends Entity> extends EntityRenderState {
    public T entity;
    public float entityYaw;
}
