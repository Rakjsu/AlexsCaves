package com.github.alexmodguy.alexscaves.server.level.feature.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import com.github.alexmodguy.alexscaves.lib.server.generation.feature.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class AbyssalFloraFeatureConfiguration implements FeatureConfiguration {

    public static final Codec<AbyssalFloraFeatureConfiguration> CODEC = RecordCodecBuilder.create((config) -> {
        return config.group(BlockStateProvider.CODEC.fieldOf("flora").forGetter((otherConfig) -> {
            return otherConfig.floraBlock;
        })).apply(config, AbyssalFloraFeatureConfiguration::new);
    });
    public final Holder<BlockStateProvider> floraBlock;

    public AbyssalFloraFeatureConfiguration(Holder<BlockStateProvider> floraBlock) {
        this.floraBlock = floraBlock;
    }
}
