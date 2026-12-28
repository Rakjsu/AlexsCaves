package com.github.alexmodguy.alexscaves.server.item.dispenser;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.*;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACProjectileDispenseBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.List;
import java.util.function.BiFunction;

// dispenser behaviors are a default item component now, these replace the old DispenserBlock.registerBehavior calls
@EventBusSubscriber(modid = AlexsCaves.MODID)
public class ACItemDispenseBehaviors {

    @SubscribeEvent
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        arrow(event, ACItemRegistry.SEEKING_ARROW.get(), (level, position) -> new SeekingArrowEntity(level, position.x(), position.y(), position.z()));
        set(event, ACItemRegistry.GALENA_GAUNTLET.get(), new MainHandEquipDispenseBehavior());
        List.of(ACItemRegistry.TRILOCARIS_BUCKET, ACItemRegistry.ACID_BUCKET, ACItemRegistry.RADGILL_BUCKET,
                        ACItemRegistry.LANTERNFISH_BUCKET, ACItemRegistry.TRIPODFISH_BUCKET, ACItemRegistry.SEA_PIG_BUCKET,
                        ACItemRegistry.GOSSAMER_WORM_BUCKET, ACItemRegistry.PURPLE_SODA_BUCKET, ACItemRegistry.SWEETISH_FISH_RED_BUCKET,
                        ACItemRegistry.SWEETISH_FISH_GREEN_BUCKET, ACItemRegistry.SWEETISH_FISH_BLUE_BUCKET,
                        ACItemRegistry.SWEETISH_FISH_YELLOW_BUCKET, ACItemRegistry.SWEETISH_FISH_PINK_BUCKET)
                .forEach(bucket -> set(event, bucket.get(), new FluidContainerDispenseItemBehavior()));
        projectile(event, ACItemRegistry.CINDER_BRICK.get(), (level, position, stack) -> new CinderBrickEntity(level, position.x(), position.y(), position.z()));
        projectile(event, ACItemRegistry.INK_BOMB.get(), (level, position, stack) -> new InkBombEntity(level, position.x(), position.y(), position.z()));
        projectile(event, ACItemRegistry.GLOW_INK_BOMB.get(), (level, position, stack) -> {
            InkBombEntity inkBombEntity = new InkBombEntity(level, position.x(), position.y(), position.z());
            inkBombEntity.setGlowingBomb(true);
            inkBombEntity.setItem(stack);
            return inkBombEntity;
        });
        projectile(event, ACItemRegistry.GUANO.get(), (level, position, stack) -> new GuanoEntity(level, position.x(), position.y(), position.z()));
        arrow(event, ACItemRegistry.BURROWING_ARROW.get(), (level, position) -> new BurrowingArrowEntity(level, position.x(), position.y(), position.z()));
        set(event, ACBlockRegistry.NUCLEAR_BOMB.get(), new NuclearBombBehavior());
    }

    private static void set(ModifyDefaultComponentsEvent event, ItemLike item, DispenseBehavior behavior) {
        event.modify(item, (components, context, key) -> components.set(DataComponents.DISPENSE_BEHAVIOR, Holder.direct(List.of(behavior))));
    }

    private interface ProjectileFactory {
        Projectile create(Level level, Position position, ItemStack stack);
    }

    private static void projectile(ModifyDefaultComponentsEvent event, ItemLike item, ProjectileFactory factory) {
        set(event, item, new ACProjectileDispenseBehavior() {
            private final MapCodec<DispenseBehavior> codec = MapCodec.unit((DispenseBehavior) this);

            @Override
            protected Projectile getProjectile(Level level, Position position, ItemStack stack) {
                return factory.create(level, position, stack);
            }

            @Override
            public MapCodec<DispenseBehavior> codec() {
                return codec;
            }
        });
    }

    private static void arrow(ModifyDefaultComponentsEvent event, ItemLike item, BiFunction<Level, Position, AbstractArrow> factory) {
        projectile(event, item, (level, position, stack) -> {
            AbstractArrow arrow = factory.apply(level, position);
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
            return arrow;
        });
    }

    private static class NuclearBombBehavior implements DispenseBehavior {
        private final MapCodec<NuclearBombBehavior> codec = MapCodec.unit(this);

        @Override
        public DispenseBehavior.DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
            Level level = blockSource.level();
            BlockPos blockpos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
            NuclearBombEntity nuclearBomb = new NuclearBombEntity(level, (double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D);
            level.addFreshEntity(nuclearBomb);
            level.playSound((Player)null, nuclearBomb.getX(), nuclearBomb.getY(), nuclearBomb.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent((Entity)null, GameEvent.ENTITY_PLACE, blockpos);
            itemStack.shrink(1);
            return DispenseBehavior.DispenseResult.success(itemStack);
        }

        @Override
        public MapCodec<NuclearBombBehavior> codec() {
            return codec;
        }
    }
}
