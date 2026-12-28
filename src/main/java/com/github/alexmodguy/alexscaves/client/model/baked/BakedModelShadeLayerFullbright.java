package com.github.alexmodguy.alexscaves.client.model.baked;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.minecraft.util.TriState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BakedModelShadeLayerFullbright extends DelegateBlockStateModel {

    public BakedModelShadeLayerFullbright(BlockStateModel originalModel) {
        super(originalModel);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        List<BlockStateModelPart> original = new ArrayList<>();
        delegate.collectParts(random, original);
        original.forEach(part -> parts.add(new FullbrightPart(part)));
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        List<BlockStateModelPart> original = new ArrayList<>();
        delegate.collectParts(level, pos, state, random, original);
        original.forEach(part -> parts.add(new FullbrightPart(part)));
    }

    private static List<BakedQuad> transformUnshadedQuad(List<BakedQuad> oldQuads) {
        List<BakedQuad> quads = new ArrayList<>(oldQuads);
        if (!quads.isEmpty()) {
            // "shade": false is now written as a shade direction override of up
            quads.replaceAll(quad -> quad.materialInfo().shadeDirectionOverride() == Direction.UP ? setFullbright(quad) : quad);
        }
        return quads;
    }

    private static BakedQuad setFullbright(BakedQuad quad) {
        BakedQuad.MaterialInfo info = quad.materialInfo();
        BakedQuad.MaterialInfo fullbright = new BakedQuad.MaterialInfo(info.sprite(), info.layer(), info.itemRenderType(), info.itemGlintRenderType(), info.itemGlintSpecialRenderType(), info.tintIndex(), info.shadeDirectionOverride(), 15, info.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(), fullbright, quad.bakedNormals(), quad.bakedColors());
    }

    private record FullbrightPart(BlockStateModelPart part) implements BlockStateModelPart {
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return transformUnshadedQuad(part.getQuads(direction));
        }

        @Override
        @Deprecated
        public boolean useAmbientOcclusion() {
            return part.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion() {
            return part.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return part.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return part.materialFlags();
        }
    }
}
