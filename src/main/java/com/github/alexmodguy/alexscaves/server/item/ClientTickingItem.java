package com.github.alexmodguy.alexscaves.server.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** An item that also ticks in the inventory on the client: the game itself only does that on the server. */
public interface ClientTickingItem {

    void clientInventoryTick(ItemStack stack, Level level, Entity entity, @Nullable EquipmentSlot slot);
}
