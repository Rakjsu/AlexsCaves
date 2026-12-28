package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.config.BiomeGenerationConfig;
import com.github.alexmodguy.alexscaves.server.config.BiomeGenerationNoiseCondition;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRarity;
import com.github.alexmodguy.alexscaves.server.level.biome.BiomeSourceAccessor;
import com.github.alexmodguy.alexscaves.server.level.biome.MultiNoiseBiomeSourceAccessor;
import com.github.alexmodguy.alexscaves.server.misc.VoronoiGenerator;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(value = MultiNoiseBiomeSource.class, priority = -69420)
public class MultiNoiseBiomeSourceMixin implements MultiNoiseBiomeSourceAccessor {

    private long lastSampledWorldSeed;

    private ResourceKey<Level> lastSampledDimension;

    @ModifyReturnValue(at = @At("RETURN"),
            method = "createResolver(Lnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;")
    private NoiseBiomeResolver ac_createResolver(NoiseBiomeResolver original, @Local(argsOnly = true) Climate.Sampler sampler) {
        return ac_withRareBiomes(original, sampler);
    }

    // chunk generation asks for this one, which does not go through createResolver
    @ModifyReturnValue(at = @At("RETURN"),
            method = "createResolverForChunk(Lnet/minecraft/world/level/biome/Climate$Sampler;IIIIII)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;")
    private NoiseBiomeResolver ac_createResolverForChunk(NoiseBiomeResolver original, @Local(argsOnly = true) Climate.Sampler sampler) {
        return ac_withRareBiomes(original, sampler);
    }

    @Unique
    private NoiseBiomeResolver ac_withRareBiomes(NoiseBiomeResolver original, Climate.Sampler sampler) {
        return (x, y, z) -> {
            Holder<Biome> rareBiome = ac_getRareBiome(x, y, z, sampler);
            return rareBiome != null ? rareBiome : original.getNoiseBiome(x, y, z);
        };
    }

    @Unique
    private Holder<Biome> ac_getRareBiome(int x, int y, int z, Climate.Sampler sampler) {
        Holder<Biome> rareBiome = null;
        VoronoiGenerator.VoronoiInfo voronoiInfo = ACBiomeRarity.getRareBiomeInfoForQuad(lastSampledWorldSeed, x, z);
        if(voronoiInfo != null){
            float unquantizedDepth = Climate.unquantizeCoord(sampler.sample(x, y, z).depth());
            int foundRarityOffset = ACBiomeRarity.getRareBiomeOffsetId(voronoiInfo);
            for (Map.Entry<ResourceKey<Biome>, BiomeGenerationNoiseCondition> condition : BiomeGenerationConfig.BIOMES.entrySet()) {
                if (foundRarityOffset == condition.getValue().getRarityOffset() && condition.getValue().test(x, y, z, unquantizedDepth, sampler, lastSampledDimension, voronoiInfo)) {
                    rareBiome = ((BiomeSourceAccessor)this).getResourceKeyMap().get(condition.getKey());
                }
            }
        }
        return rareBiome;
    }

    @Override
    public void setLastSampledSeed(long seed) {
        lastSampledWorldSeed = seed;
    }

    @Override
    public void setLastSampledDimension(ResourceKey<Level> dimension) {
        lastSampledDimension = dimension;
    }
}
