package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public abstract class RenderLayer<T extends Entity, M extends BasicEntityModel<T>> {

    private final RenderLayerParent<T, M> renderer;

    public RenderLayer(RenderLayerParent<T, M> renderer) {
        this.renderer = renderer;
    }

    public M getParentModel() {
        return this.renderer.getModel();
    }

    protected Identifier getTextureLocation(T entity) {
        return this.renderer.getTextureLocation(entity);
    }

    public abstract void render(PoseStack poseStack, MultiBufferSource source, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch);
}
