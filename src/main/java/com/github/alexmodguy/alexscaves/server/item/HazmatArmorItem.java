package com.github.alexmodguy.alexscaves.server.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Item;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class HazmatArmorItem extends Item implements ClientTickingItem {

    private final ACArmorMaterial acMaterial;

    public HazmatArmorItem(ACArmorMaterial armorMaterial, ArmorType slot, Item.Properties properties) {
        super(armorMaterial.apply(properties, slot));
        this.acMaterial = armorMaterial;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        // the breath particles are client side only, see clientInventoryTick
    }

    @Override
    public void clientInventoryTick(ItemStack stack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof Player)) {
            return;
        }
        // Moved from onArmorTick - check if worn on head slot
        if (entity instanceof Player player && player.getItemBySlot(EquipmentSlot.HEAD) == stack) {
            if (stack.is(ACItemRegistry.HAZMAT_MASK.get()) && Math.cos(player.tickCount * 0.05F) >= 0.9F && !isSubmerged(player)) {
                Vec3 eyes = player.getEyePosition();
                if (level.getRandom().nextBoolean()) {
                    Vec3 leftOffset = new Vec3(0.25F, -0.3F, 0.25F).xRot((float) Math.toRadians(-player.getXRot())).yRot((float) Math.toRadians(-player.getYHeadRot()));
                    level.addParticle(ACParticleRegistry.HAZMAT_BREATHE.get(), eyes.x + leftOffset.x, eyes.y + leftOffset.y, eyes.z + leftOffset.z, (level.getRandom().nextFloat() - 0.5F) * 0.1F, (level.getRandom().nextFloat() - 0.5F) * 0.1F, (level.getRandom().nextFloat() - 0.5F) * 0.1F);
                }
                if (level.getRandom().nextBoolean()) {
                    Vec3 rightOffset = new Vec3(-0.25F, -0.3F, 0.25F).xRot((float) Math.toRadians(-player.getXRot())).yRot((float) Math.toRadians(-player.getYHeadRot()));
                    level.addParticle(ACParticleRegistry.HAZMAT_BREATHE.get(), eyes.x + rightOffset.x, eyes.y + rightOffset.y, eyes.z + rightOffset.z, (level.getRandom().nextFloat() - 0.5F) * 0.1F, (level.getRandom().nextFloat() - 0.5F) * 0.1F, (level.getRandom().nextFloat() - 0.5F) * 0.1F);
                }
            }
        }
    }

    public static boolean isSubmerged(LivingEntity entity) {
        return entity.isEyeInFluid(FluidTags.WATER) || ACFluidRegistry.isEyeInAcid(entity);
    }

    public static int getWornAmount(LivingEntity entity) {
        int i = 0;
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ACItemRegistry.HAZMAT_MASK.get())) {
            i++;
        }
        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(ACItemRegistry.HAZMAT_CHESTPLATE.get())) {
            i++;
        }
        if (entity.getItemBySlot(EquipmentSlot.LEGS).is(ACItemRegistry.HAZMAT_LEGGINGS.get())) {
            i++;
        }
        if (entity.getItemBySlot(EquipmentSlot.FEET).is(ACItemRegistry.HAZMAT_BOOTS.get())) {
            i++;
        }
        return i;
    }
}
