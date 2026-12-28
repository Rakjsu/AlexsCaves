package com.github.alexmodguy.alexscaves.lib.server;

import com.github.alexmodguy.alexscaves.lib.CaveLib;
import com.github.alexmodguy.alexscaves.lib.server.block.CaveLecternBlock;
import com.github.alexmodguy.alexscaves.lib.server.block.CaveLecternBlockEntity;
import com.github.alexmodguy.alexscaves.lib.server.block.LecternBooks;
import com.github.alexmodguy.alexscaves.lib.server.entity.LibEntityData;
import com.github.alexmodguy.alexscaves.lib.server.tick.ServerTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.world.LibServerData;
import com.github.alexmodguy.alexscaves.lib.server.world.ModifiableTickRateServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class LibEvents {

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).is(Blocks.LECTERN) && LecternBooks.isLecternBook(event.getItemStack())) {
            event.getEntity().getCooldowns().addCooldown(event.getItemStack(), 1);
            BlockState oldLectern = event.getLevel().getBlockState(event.getPos());
            if (event.getLevel().getBlockEntity(event.getPos()) instanceof LecternBlockEntity oldBe && !oldBe.hasBook()) {
                BlockState newLectern = CaveLib.LECTERN.get().defaultBlockState().setValue(CaveLecternBlock.FACING, oldLectern.getValue(LecternBlock.FACING)).setValue(CaveLecternBlock.POWERED, oldLectern.getValue(LecternBlock.POWERED)).setValue(CaveLecternBlock.HAS_BOOK, true);
                event.getLevel().setBlockAndUpdate(event.getPos(), newLectern);
                CaveLecternBlockEntity newBe = new CaveLecternBlockEntity(event.getPos(), newLectern);
                ItemStack bookCopy = event.getItemStack().copy();
                bookCopy.setCount(1);
                newBe.setBook(bookCopy);
                if (!event.getEntity().isCreative()) {
                    event.getItemStack().shrink(1);
                }
                event.getLevel().setBlockEntity(newBe);
                event.getEntity().swing(event.getHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
                event.getLevel().playSound(null, event.getPos(), SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (LibEntityData.getLibTag(event.getOriginal()) != null) {
            LibEntityData.setLibTag(event.getEntity(), LibEntityData.getLibTag(event.getOriginal()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerTick(ServerTickEvent.Pre event) {
        if (event.getServer().isRunning()) {
            ServerTickRateTracker tickRateTracker = LibServerData.get(event.getServer()).getOrCreateTickRateTracker();
            if (event.getServer() instanceof ModifiableTickRateServer modifiableServer) {
                long l = tickRateTracker.getServerTickLengthMs();
                if (l == ServerTickRateTracker.MS_PER_TICK) {
                    modifiableServer.resetGlobalTickLengthMs();
                } else {
                    modifiableServer.setGlobalTickLengthMs(tickRateTracker.getServerTickLengthMs());
                }
                if (!event.getServer().isShutdown()) {
                    tickRateTracker.masterTick();
                }
            }
        }
    }
}
