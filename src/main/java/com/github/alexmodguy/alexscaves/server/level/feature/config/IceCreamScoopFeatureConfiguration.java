package com.github.alexmodguy.alexscaves.server.level.feature.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import com.github.alexmodguy.alexscaves.lib.server.generation.feature.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class IceCreamScoopFeatureConfiguration implements FeatureConfiguration {

    public static final Codec<IceCreamScoopFeatureConfiguration> CODEC = RecordCodecBuilder.create((config) -> {
        return config.group(BlockStateProvider.CODEC.fieldOf("ice_cream").forGetter((otherConfig) -> {
            return otherConfig.iceCreamBlock;
        })).apply(config, IceCreamScoopFeatureConfiguration::new);
    });
    public final Holder<BlockStateProvider> iceCreamBlock;

    public IceCreamScoopFeatureConfiguration(Holder<BlockStateProvider> iceCreamBlock) {
        this.iceCreamBlock = iceCreamBlock;
    }
}
