package com.github.alexmodguy.alexscaves.server.item.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import java.util.List;

// vanilla equip dispensing only handles equippable items, the old armor behavior also filled empty main hands
public class MainHandEquipDispenseBehavior implements DispenseBehavior {

    private final MapCodec<MainHandEquipDispenseBehavior> codec = MapCodec.unit(this);

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack dispensed) {
        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        List<LivingEntity> entities = source.level().getEntitiesOfClass(LivingEntity.class, new AABB(pos), entity -> canTake(entity, dispensed));
        if (entities.isEmpty()) {
            return DropItemDispenseBehavior.INSTANCE.execute(source, dispensed);
        }
        LivingEntity target = entities.get(0);
        EquipmentSlot slot = target.getEquipmentSlotForItem(dispensed);
        if (!dispensed.canEquip(slot, target)) {
            return DropItemDispenseBehavior.INSTANCE.execute(source, dispensed);
        }
        target.setItemSlot(slot, dispensed.split(1));
        if (target instanceof Mob mob) {
            mob.setGuaranteedDrop(slot);
            mob.setPersistenceRequired();
        }
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    private static boolean canTake(LivingEntity entity, ItemStack stack) {
        if (!entity.isAlive() || entity.isSpectator() || !entity.getItemBySlot(entity.getEquipmentSlotForItem(stack)).isEmpty()) {
            return false;
        }
        return entity instanceof ArmorStand || entity instanceof Mob mob && mob.canPickUpLoot();
    }

    @Override
    public MapCodec<MainHandEquipDispenseBehavior> codec() {
        return codec;
    }
}
