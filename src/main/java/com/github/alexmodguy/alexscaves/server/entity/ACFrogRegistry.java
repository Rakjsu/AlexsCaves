package com.github.alexmodguy.alexscaves.server.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.frog.FrogVariant;

public class ACFrogRegistry {

    // frog variants are a datapack registry, see data/alexscaves/frog_variant
    public static final ResourceKey<FrogVariant> PRIMORDIAL = ResourceKey.create(Registries.FROG_VARIANT, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "primordial"));

}
