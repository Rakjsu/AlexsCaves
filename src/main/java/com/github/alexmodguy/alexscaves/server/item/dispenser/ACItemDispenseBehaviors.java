package com.github.alexmodguy.alexscaves.server.item.dispenser;

import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.*;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACProjectileDispenseBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;
import java.util.function.BiFunction;

public class ACItemDispenseBehaviors {

    public static void register() {
        arrow(ACItemRegistry.SEEKING_ARROW.get(), (level, position) -> new SeekingArrowEntity(level, position.x(), position.y(), position.z()));
        set(ACItemRegistry.GALENA_GAUNTLET.get(), new MainHandEquipDispenseBehavior());
        List.of(ACItemRegistry.TRILOCARIS_BUCKET, ACItemRegistry.ACID_BUCKET, ACItemRegistry.RADGILL_BUCKET,
                        ACItemRegistry.LANTERNFISH_BUCKET, ACItemRegistry.TRIPODFISH_BUCKET, ACItemRegistry.SEA_PIG_BUCKET,
                        ACItemRegistry.GOSSAMER_WORM_BUCKET, ACItemRegistry.PURPLE_SODA_BUCKET, ACItemRegistry.SWEETISH_FISH_RED_BUCKET,
                        ACItemRegistry.SWEETISH_FISH_GREEN_BUCKET, ACItemRegistry.SWEETISH_FISH_BLUE_BUCKET,
                        ACItemRegistry.SWEETISH_FISH_YELLOW_BUCKET, ACItemRegistry.SWEETISH_FISH_PINK_BUCKET)
                .forEach(bucket -> set(bucket.get(), new FluidContainerDispenseItemBehavior()));
        projectile(ACItemRegistry.CINDER_BRICK.get(), (level, position, stack) -> new CinderBrickEntity(level, position.x(), position.y(), position.z()));
        projectile(ACItemRegistry.INK_BOMB.get(), (level, position, stack) -> new InkBombEntity(level, position.x(), position.y(), position.z()));
        projectile(ACItemRegistry.GLOW_INK_BOMB.get(), (level, position, stack) -> {
            InkBombEntity inkBombEntity = new InkBombEntity(level, position.x(), position.y(), position.z());
            inkBombEntity.setGlowingBomb(true);
            inkBombEntity.setItem(stack);
            return inkBombEntity;
        });
        projectile(ACItemRegistry.GUANO.get(), (level, position, stack) -> new GuanoEntity(level, position.x(), position.y(), position.z()));
        arrow(ACItemRegistry.BURROWING_ARROW.get(), (level, position) -> new BurrowingArrowEntity(level, position.x(), position.y(), position.z()));
        set(ACBlockRegistry.NUCLEAR_BOMB.get(), new NuclearBombBehavior());
    }

    private static void set(ItemLike item, DispenseItemBehavior behavior) {
        DispenserBlock.registerBehavior(item, behavior);
    }

    private interface ProjectileFactory {
        Projectile create(Level level, Position position, ItemStack stack);
    }

    private static void projectile(ItemLike item, ProjectileFactory factory) {
        set(item, new ACProjectileDispenseBehavior() {
            @Override
            protected Projectile getProjectile(Level level, Position position, ItemStack stack) {
                return factory.create(level, position, stack);
            }
        });
    }

    private static void arrow(ItemLike item, BiFunction<Level, Position, AbstractArrow> factory) {
        projectile(item, (level, position, stack) -> {
            AbstractArrow arrow = factory.apply(level, position);
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            return arrow;
        });
    }

    private static class NuclearBombBehavior extends DefaultDispenseItemBehavior {
        @Override
        protected ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
            Level level = blockSource.level();
            BlockPos blockpos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
            NuclearBombEntity nuclearBomb = new NuclearBombEntity(level, (double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D);
            level.addFreshEntity(nuclearBomb);
            level.playSound((Player)null, nuclearBomb.getX(), nuclearBomb.getY(), nuclearBomb.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent((Entity)null, GameEvent.ENTITY_PLACE, blockpos);
            itemStack.shrink(1);
            return itemStack;
        }
    }
}
