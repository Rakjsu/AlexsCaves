package com.github.alexmodguy.alexscaves.server.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

public class PorousCoprolithBlock extends Block {
    public PorousCoprolithBlock() {
        super(BlockBehaviour.Properties.of().setId(ACBlockRegistry.registeringId).mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.75F, 4.0F).sound(BlockSoundSets.CALCITE).noOcclusion());
    }

}
