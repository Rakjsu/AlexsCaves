package com.github.alexmodguy.alexscaves.server.level.feature.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import com.github.alexmodguy.alexscaves.lib.server.generation.feature.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class MagneticNodeFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<MagneticNodeFeatureConfiguration> CODEC = RecordCodecBuilder.create((config) -> {
        return config.group(BlockStateProvider.CODEC.fieldOf("pillar").forGetter((otherConfig) -> {
            return otherConfig.pillarBlock;
        }), BlockStateProvider.CODEC.fieldOf("node").forGetter((otherConfig) -> {
            return otherConfig.nodeBlock;
        })).apply(config, MagneticNodeFeatureConfiguration::new);
    });
    public final Holder<BlockStateProvider> pillarBlock;
    public final Holder<BlockStateProvider> nodeBlock;

    public MagneticNodeFeatureConfiguration(Holder<BlockStateProvider> pillarBlock, Holder<BlockStateProvider> nodeBlock) {
        this.pillarBlock = pillarBlock;
        this.nodeBlock = nodeBlock;
    }
}
