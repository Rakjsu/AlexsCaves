package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;

/** Draws any entity, vanilla or modded, from inside another renderer. */
public final class ClassicEntities {

    private ClassicEntities() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void render(Entity entity, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        net.minecraft.client.renderer.entity.EntityRenderer renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, partialTicks);
        state.lightCoords = packedLight;
        state.nameTag = null;
        state.scoreText = null;
        state.shadowPieces.clear();
        renderer.submit(state, poseStack, SubmittingBufferSource.collector(source), new CameraRenderState());
    }
}
