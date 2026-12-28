package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayer;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.NucleeperModel;
import com.github.alexmodguy.alexscaves.server.entity.living.NucleeperEntity;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayerParent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;

public class NucleeperEnergySwirlLayer  extends RenderLayer<NucleeperEntity, NucleeperModel> {
    private static final Identifier POWER_LOCATION = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_charged.png");
    private final NucleeperModel model = new NucleeperModel(1.0F);

    public NucleeperEnergySwirlLayer(RenderLayerParent<NucleeperEntity, NucleeperModel> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource source, int packedLight, NucleeperEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isPowered()) {
            float f = entity.tickCount + partialTicks;
            BasicEntityModel<NucleeperEntity> swirlModel = this.model();
            swirlModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            swirlModel.attackTime = this.getParentModel().attackTime;
            swirlModel.riding = this.getParentModel().riding;
            swirlModel.young = this.getParentModel().young;
            VertexConsumer consumer = source.getBuffer(RenderTypes.energySwirl(this.getTextureLocation(), this.xOffset(f) % 1.0F, f * 0.01F % 1.0F));
            swirlModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            swirlModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, -8355712);
        }
    }

    protected float xOffset(float f) {
        return f * 0.01F;
    }

    protected Identifier getTextureLocation() {
        return POWER_LOCATION;
    }

    protected BasicEntityModel<NucleeperEntity> model() {
        return this.model;
    }
}
