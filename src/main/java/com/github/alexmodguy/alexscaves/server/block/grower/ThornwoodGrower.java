package com.github.alexmodguy.alexscaves.server.block.grower;

import java.util.Optional;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;


public class ThornwoodGrower {

    public static final ResourceKey<ConfiguredFeature<?, ?>> THORNWOOD_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "thornwood_tree"));

    public static final TreeGrower GROWER = new TreeGrower(
            "thornwood",
            Optional.empty(),
            Optional.of(THORNWOOD_TREE),
            Optional.empty()
    );
}
