package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.GumbeeperModel;
import com.github.alexmodguy.alexscaves.server.entity.living.GumbeeperEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.TremorsaurusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.Identifier;

public class GumbeeperEnergySwirlLayer extends EnergySwirlLayer<GumbeeperEntity, GumbeeperModel> {
    private static final Identifier POWER_LOCATION = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gumbeeper_charged.png");
    private final GumbeeperModel model = new GumbeeperModel(1.0F);

    public GumbeeperEnergySwirlLayer(RenderLayerParent<GumbeeperEntity, GumbeeperModel> renderer) {
        super(renderer);
    }

    protected float xOffset(float f) {
        return f * 0.01F;
    }

    protected Identifier getTextureLocation() {
        return POWER_LOCATION;
    }

    protected BasicEntityModel<GumbeeperEntity> model() {
        return this.model;
    }
}
