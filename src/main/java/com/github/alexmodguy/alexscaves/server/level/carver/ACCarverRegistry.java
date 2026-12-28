package com.github.alexmodguy.alexscaves.server.level.carver;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ACCarverRegistry {

    public static final DeferredRegister<MapCodec<? extends WorldCarver>> DEF_REG = DeferredRegister.create(Registries.CARVER_TYPE, AlexsCaves.MODID);

    //Unused for now.
    public static DeferredHolder<MapCodec<? extends WorldCarver>, MapCodec<WaterBubbleCarver>> WATER_BUBBLE_CARVER = DEF_REG.register("water_bubble_carver", () -> WaterBubbleCarver.CODEC);

}
