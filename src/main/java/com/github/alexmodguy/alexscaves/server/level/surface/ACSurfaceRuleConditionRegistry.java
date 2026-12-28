package com.github.alexmodguy.alexscaves.server.level.surface;


import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.condition.ConditionEvaluator;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

public class ACSurfaceRuleConditionRegistry {

    public static final DeferredRegister<MapCodec<? extends MaterialCondition>> DEF_REG = DeferredRegister.create(Registries.MATERIAL_CONDITION_TYPE, AlexsCaves.MODID);

    public static final DeferredHolder<MapCodec<? extends MaterialCondition>, MapCodec<SimplexConditionSource>> AC_SIMPLEX_CONDITION = DEF_REG.register("ac_simplex", () -> SimplexConditionSource.CODEC);
    public static final DeferredHolder<MapCodec<? extends MaterialCondition>, MapCodec<BiomeKeyConditionSource>> AC_BIOME_CONDITION = DEF_REG.register("ac_biome", () -> BiomeKeyConditionSource.CODEC);

    public static MaterialCondition simplexCondition(float noiseMin, float noiseMax, float noiseScale, float yScale, int offsetType) {
        return new SimplexConditionSource(noiseMin, noiseMax, noiseScale, yScale, offsetType);
    }

    public static MaterialCondition biomeCondition(ResourceKey<Biome> biome) {
        return new BiomeKeyConditionSource(biome);
    }

    // The game's own biome condition needs the biome registry, which does not exist yet when the rules are created
    private record BiomeKeyConditionSource(ResourceKey<Biome> biome) implements MaterialCondition {
        private static final MapCodec<BiomeKeyConditionSource> CODEC = ResourceKey.codec(Registries.BIOME).fieldOf("biome_is").xmap(BiomeKeyConditionSource::new, BiomeKeyConditionSource::biome);

        @Override
        public MapCodec<BiomeKeyConditionSource> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(MaterialRuleContext contextIn) {
            Set<Holder<Biome>> possibleBiomes = contextIn.possibleBiomes();
            if (possibleBiomes != null && possibleBiomes.stream().noneMatch(holder -> holder.is(biome))) {
                return () -> false;
            }
            return new MaterialRuleContext.LazyYCondition(contextIn) {
                @Override
                protected boolean compute() {
                    return this.context.getBiome().is(biome);
                }
            };
        }
    }

    private record SimplexConditionSource(float noiseMin, float noiseMax, float noiseScale, float yScale,
                                          int offsetType) implements MaterialCondition {
        private static final MapCodec<SimplexConditionSource> CODEC = RecordCodecBuilder.mapCodec((group) -> {
            return group.group(Codec.floatRange(-1F, 1F).fieldOf("noise_min").forGetter(SimplexConditionSource::noiseMin), Codec.floatRange(-1F, 1F).fieldOf("noise_max").forGetter(SimplexConditionSource::noiseMax), Codec.floatRange(1F, 10000F).fieldOf("noise_scale").forGetter(SimplexConditionSource::noiseScale), Codec.floatRange(0F, 10000F).fieldOf("y_scale").forGetter(SimplexConditionSource::yScale), Codec.intRange(0, 128).fieldOf("offset_type").forGetter(SimplexConditionSource::offsetType)).apply(group, SimplexConditionSource::new);
        });

        @Override
        public MapCodec<SimplexConditionSource> codec() {
            return CODEC;
        }

        @Override
        public ConditionEvaluator compile(final MaterialRuleContext contextIn) {
            class NoiseCondition implements ConditionEvaluator {

                private MaterialRuleContext context;

                NoiseCondition(MaterialRuleContext context) {
                    this.context = context;
                }

                public boolean test() {
                    double f = ACMath.sampleNoise3D(context.blockX() + (offsetType * 1000), (int) ((context.blockY() * yScale + offsetType * 2000)), context.blockZ() - (offsetType * 3000), SimplexConditionSource.this.noiseScale);
                    return f > SimplexConditionSource.this.noiseMin && f <= SimplexConditionSource.this.noiseMax;
                }
            }
            return new NoiseCondition(contextIn);
        }
    }
}
