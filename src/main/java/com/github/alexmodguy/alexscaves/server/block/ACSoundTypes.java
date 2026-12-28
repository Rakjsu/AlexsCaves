package com.github.alexmodguy.alexscaves.server.block;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/** The sounds themselves are in data/alexscaves/block_sound_set. */
public class ACSoundTypes {

    public static final ResourceKey<BlockSoundSet> NEODYMIUM = create("neodymium");
    public static final ResourceKey<BlockSoundSet> METAL_SWARF = create("metal_swarf");
    public static final ResourceKey<BlockSoundSet> SCRAP_METAL = create("scrap_metal");
    public static final ResourceKey<BlockSoundSet> METAL_SCAFFOLDING = create("metal_scaffolding");
    public static final ResourceKey<BlockSoundSet> AMBER = create("amber");
    public static final ResourceKey<BlockSoundSet> AMBER_MONOLITH = create("amber_monolith");
    public static final ResourceKey<BlockSoundSet> PEWEN_BRANCH = create("pewen_branch");
    public static final ResourceKey<BlockSoundSet> FLOOD_BASALT = create("flood_basalt");
    public static final ResourceKey<BlockSoundSet> RADROCK = create("radrock");
    public static final ResourceKey<BlockSoundSet> SULFUR = create("sulfur");
    public static final ResourceKey<BlockSoundSet> URANIUM = create("uranium");
    public static final ResourceKey<BlockSoundSet> HAZMAT_BLOCK = create("hazmat_block");
    public static final ResourceKey<BlockSoundSet> CINDER_BLOCK = create("cinder_block");
    public static final ResourceKey<BlockSoundSet> UNREFINED_WASTE = create("unrefined_waste");
    public static final ResourceKey<BlockSoundSet> NUCLEAR_BOMB = create("nuclear_bomb");
    public static final ResourceKey<BlockSoundSet> TUBE_WORM = create("tube_worm");
    public static final ResourceKey<BlockSoundSet> THORNWOOD_BRANCH = create("thornwood_branch");
    public static final ResourceKey<BlockSoundSet> PEERING_COPROLITH = create("peering_coprolith");
    public static final ResourceKey<BlockSoundSet> MOTH_BALL = create("moth_ball");
    public static final ResourceKey<BlockSoundSet> BEHOLDER = create("beholder");
    public static final ResourceKey<BlockSoundSet> SOFT_CANDY = create("soft_candy");
    public static final ResourceKey<BlockSoundSet> DENSE_CANDY = create("dense_candy");
    public static final ResourceKey<BlockSoundSet> HARD_CANDY = create("hard_candy");
    public static final ResourceKey<BlockSoundSet> SQUISHY_CANDY = create("squishy_candy");

    private static ResourceKey<BlockSoundSet> create(String name) {
        return ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, name));
    }
}
