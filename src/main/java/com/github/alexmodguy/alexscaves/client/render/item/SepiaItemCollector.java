package com.github.alexmodguy.alexscaves.client.render.item;

import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws plain item quads with the sepia look of the cave book. Everything else submitted to it is discarded. */
public class SepiaItemCollector extends SubmitNodeStorage {

    private final MultiBufferSource source;

    public SepiaItemCollector(MultiBufferSource source) {
        this.source = source;
    }

    @Override
    public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords, int outlineColor, int[] tintLayers, ItemQuads quads, ItemStackRenderState.FoilType foilType) {
        QuadInstance instance = new QuadInstance();
        instance.setLightCoords(lightCoords);
        instance.setOverlayCoords(overlayCoords);
        for (BakedQuad quad : quads.all()) {
            source.getBuffer(ACRenderTypes.getBookWidget(quad.materialInfo().sprite().atlasLocation(), true)).putBakedQuad(poseStack.last(), quad, instance);
        }
    }
}
