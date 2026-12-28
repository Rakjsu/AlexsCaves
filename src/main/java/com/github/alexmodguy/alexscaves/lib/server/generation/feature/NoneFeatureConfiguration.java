package com.github.alexmodguy.alexscaves.lib.server.generation.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public final class NoneFeatureConfiguration implements FeatureConfiguration {
    public static final NoneFeatureConfiguration INSTANCE = new NoneFeatureConfiguration();
    public static final Codec<NoneFeatureConfiguration> CODEC = MapCodec.unit(INSTANCE).codec();

    private NoneFeatureConfiguration() {
    }
}
