package com.github.alexmodguy.alexscaves.compat.jei;

import com.github.alexmodguy.alexscaves.server.item.CaveMapItem;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

public class CaveMapSubtypeInterpreter implements IIngredientSubtypeInterpreter<ItemStack> {
    public static final CaveMapSubtypeInterpreter INSTANCE = new CaveMapSubtypeInterpreter();

    private CaveMapSubtypeInterpreter() {

    }

    @Override
    public String apply(ItemStack itemStack, UidContext context) {
        ResourceKey<Biome> biomeKey = CaveMapItem.getBiomeTarget(itemStack);
        return biomeKey == null ? "" : biomeKey.location().toString();
    }
}
