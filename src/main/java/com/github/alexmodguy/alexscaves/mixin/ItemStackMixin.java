package com.github.alexmodguy.alexscaves.mixin;

import javax.annotation.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import com.github.alexmodguy.alexscaves.server.item.ClientTickingItem;
import com.github.alexmodguy.alexscaves.server.item.TotemOfPossessionItem;
import net.minecraft.core.Holder;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)V", at = @At("TAIL"))
    private void ac_init(Holder<Item> item, int count, PatchedDataComponentMap components, CallbackInfo ci) {
        if (item.isBound() && item.value() instanceof TotemOfPossessionItem) {
            TotemOfPossessionItem.dropOldEntityData((ItemStack) (Object) this);
        }
    }

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void ac_inventoryTick(Level level, Entity owner, @Nullable EquipmentSlot slot, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (level.isClientSide() && stack.getItem() instanceof ClientTickingItem ticking) {
            ticking.clientInventoryTick(stack, level, owner, slot);
        }
    }
}
