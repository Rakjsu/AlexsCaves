package com.github.alexmodguy.alexscaves.lib.client.model.basic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;

/** A model made of {@link BasicModelPart}s and posed straight from the entity. */
public abstract class BasicEntityModel<T extends Entity> {
    public int textureWidth = 64;
    public int textureHeight = 32;
    public float attackTime;
    public boolean riding;
    public boolean young = true;
    private final Function<Identifier, RenderType> renderType;

    protected BasicEntityModel() {
        this(RenderTypes::entityCutout);
    }

    protected BasicEntityModel(Function<Identifier, RenderType> renderType) {
        this.renderType = renderType;
    }

    public RenderType renderType(Identifier texture) {
        return this.renderType.apply(texture);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        this.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, -1);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        this.parts().forEach(part -> part.render(poseStack, consumer, packedLight, packedOverlay, color));
    }

    public abstract Iterable<BasicModelPart> parts();

    public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTicks) {
    }

    public void copyPropertiesTo(BasicEntityModel<T> model) {
        model.attackTime = this.attackTime;
        model.riding = this.riding;
        model.young = this.young;
    }
}
