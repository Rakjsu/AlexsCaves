package com.github.alexmodguy.alexscaves.server.misc;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.stream.Stream;

/**
 * A dummy BiomeSource that doesn't provide any biomes.
 * Used as a placeholder in the registration system.
 */
public class ACDummyBiomeSource extends BiomeSource {

    public static final MapCodec<ACDummyBiomeSource> CODEC = MapCodec.unit(ACDummyBiomeSource::new);

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        // Return empty stream - this is a dummy source
        return Stream.empty();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        return null;
    }
}
