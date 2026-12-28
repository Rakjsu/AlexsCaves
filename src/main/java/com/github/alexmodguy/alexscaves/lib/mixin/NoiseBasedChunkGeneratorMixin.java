package com.github.alexmodguy.alexscaves.lib.mixin;

import com.github.alexmodguy.alexscaves.lib.server.generation.SurfaceRulesManager;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin {

    // the rule is read inside a lambda, these are the two methods it is handed to
    @ModifyVariable(method = {"buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/material/rule/MaterialRule;)V", "generateCarvers"}, at = @At("HEAD"), argsOnly = true)
    private MaterialRule cavelib$mergeMaterialRules(MaterialRule original) {
        return SurfaceRulesManager.mergeOverworldRules(original);
    }
}
