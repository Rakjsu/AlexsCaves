package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Renders straight from the block entity, through {@link #render}. */
public interface BlockEntityRenderer<T extends BlockEntity> extends net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T, BlockEntityRenderer.State<T>> {

    void render(T blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight, int packedOverlay);

    @Override
    default State<T> createRenderState() {
        return new State<>();
    }

    @Override
    default void extractRenderState(T blockEntity, State<T> state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.blockEntity = blockEntity;
        state.partialTicks = partialTicks;
    }

    @Override
    default void submit(State<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        try (SubmittingBufferSource source = new SubmittingBufferSource(collector)) {
            this.render(state.blockEntity, state.partialTicks, poseStack, source, state.lightCoords, OverlayTexture.NO_OVERLAY);
        }
    }

    class State<T extends BlockEntity> extends BlockEntityRenderState {
        public T blockEntity;
        public float partialTicks;
    }
}
