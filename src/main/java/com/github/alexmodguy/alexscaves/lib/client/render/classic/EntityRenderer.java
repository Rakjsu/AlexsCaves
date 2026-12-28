package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Renders straight from the entity. Subclasses override {@link #render} instead of dealing with render states. */
public abstract class EntityRenderer<T extends Entity> extends net.minecraft.client.renderer.entity.EntityRenderer<T, ClassicRenderState<T>> {

    protected EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ClassicRenderState<T> createRenderState() {
        return new ClassicRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, ClassicRenderState<T> state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.entityYaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
    }

    @Override
    public final void submit(ClassicRenderState<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        try (SubmittingBufferSource source = new SubmittingBufferSource(collector, state.outlineColor)) {
            this.render(state.entity, state.entityYaw, state.partialTick, poseStack, source, state.lightCoords);
        }
        super.submit(state, poseStack, collector, camera);
    }

    /** The name tag, the leash and the shadow are added by the game. */
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
    }

    /** Draws another entity inside this one, at the current pose. */
    public static <E extends Entity> void renderOther(E entity, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        ClassicEntities.render(entity, partialTicks, poseStack, source, packedLight);
    }

    @Override
    public final Vec3 getRenderOffset(ClassicRenderState<T> state) {
        return super.getRenderOffset(state).add(this.getRenderOffset(state.entity, state.partialTick));
    }

    public Vec3 getRenderOffset(T entity, float partialTicks) {
        return Vec3.ZERO;
    }

    @Override
    protected final float getShadowRadius(ClassicRenderState<T> state) {
        return this.getShadowRadius(state.entity);
    }

    protected float getShadowRadius(T entity) {
        return this.shadowRadius;
    }

    public abstract Identifier getTextureLocation(T entity);
}
