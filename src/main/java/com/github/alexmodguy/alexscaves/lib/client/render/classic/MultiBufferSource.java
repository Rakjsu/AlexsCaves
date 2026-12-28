package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Hands out vertex consumers by render type, the way the game did before draws were collected and submitted.
 * Renderers written against it work on every version the mod supports; {@link SubmittingBufferSource} feeds the
 * recorded geometry to the game.
 */
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType renderType);
}
