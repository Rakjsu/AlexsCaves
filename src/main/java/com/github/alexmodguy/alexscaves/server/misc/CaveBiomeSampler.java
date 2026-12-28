package com.github.alexmodguy.alexscaves.server.misc;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.structure.Structure;

/** The biome a world would generate at a quart position, with the climate it is asked for already in place. */
@FunctionalInterface
public interface CaveBiomeSampler {

    Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ);

    static CaveBiomeSampler of(BiomeSource source, Climate.Sampler sampler) {
        return (quartX, quartY, quartZ) -> source.getNoiseBiome(quartX, quartY, quartZ, sampler);
    }

    static CaveBiomeSampler of(Structure.GenerationContext context) {
        return of(context.biomeSource(), context.randomState().sampler());
    }
}
