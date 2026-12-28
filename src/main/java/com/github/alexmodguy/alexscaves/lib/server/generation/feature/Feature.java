package com.github.alexmodguy.alexscaves.lib.server.generation.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;

/**
 * A feature kept apart from its settings. The game registers one codec per feature type and reads the settings
 * together with it; {@link #type()} is that codec and {@link Configured} is what comes out of each file.
 */
public abstract class Feature<FC extends FeatureConfiguration> {

    private final MapCodec<Configured<FC>> type;

    protected Feature(Codec<FC> codec) {
        this.type = MapCodec.assumeMapUnsafe(codec).xmap(config -> new Configured<>(this, config), Configured::config);
    }

    public abstract boolean place(FeaturePlaceContext<FC> context);

    public final MapCodec<Configured<FC>> type() {
        return this.type;
    }

    /** Places it from code, without a file. */
    public final boolean place(FC config, WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        return this.place(new FeaturePlaceContext<>(level, generator, random, origin, config));
    }

    protected void setBlock(LevelWriter level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    public record Configured<FC extends FeatureConfiguration>(Feature<FC> feature, FC config) implements net.minecraft.world.level.levelgen.feature.Feature {
        @Override
        public MapCodec<Configured<FC>> codec() {
            return this.feature.type();
        }

        @Override
        public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
            return this.feature.place(this.config, level, generator, random, origin);
        }
    }
}
