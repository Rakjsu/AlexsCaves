package com.github.alexmodguy.alexscaves.server.item.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.BlockHitResult;

public class FluidContainerDispenseItemBehavior implements DispenseBehavior {

    private final MapCodec<FluidContainerDispenseItemBehavior> codec = MapCodec.unit(this);

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
        DispensibleContainerItem dispensiblecontaineritem = (DispensibleContainerItem)itemStack.getItem();
        BlockPos blockpos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
        Level level = blockSource.level();
        if (dispensiblecontaineritem.emptyContents((Player)null, level, blockpos, (BlockHitResult)null, itemStack)) {
            dispensiblecontaineritem.checkExtraContent((Player)null, level, itemStack, blockpos);
            return DispenseBehavior.DispenseResult.success(new ItemStack(Items.BUCKET));
        } else {
            return DropItemDispenseBehavior.INSTANCE.execute(blockSource, itemStack);
        }
    }

    @Override
    public MapCodec<FluidContainerDispenseItemBehavior> codec() {
        return codec;
    }
}
