package com.github.alexmodguy.alexscaves.client.render.item;

import com.github.alexmodguy.alexscaves.server.item.BiomeTreatItem;
import com.github.alexmodguy.alexscaves.server.item.CaveInfoItem;
import com.github.alexmodguy.alexscaves.server.item.GazingPearlItem;
import com.github.alexmodguy.alexscaves.server.item.JellyBeanItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.ToIntFunction;

/** The item colors of the mod, to be used in the "tints" of item models. */
public enum ACItemTintSource implements ItemTintSource {
    CAVE_INFO_BIOME(stack -> CaveInfoItem.getBiomeColorOf(Minecraft.getInstance().level, stack, false) | 0xFF000000),
    GAZING_PEARL(GazingPearlItem::getPearlColor),
    JELLY_BEAN(JellyBeanItem::getBeanColor),
    BIOME_TREAT(stack -> BiomeTreatItem.getBiomeTreatColorOf(Minecraft.getInstance().level, stack) | 0xFF000000);

    private final ToIntFunction<ItemStack> color;
    private final MapCodec<ACItemTintSource> codec = MapCodec.unit(this);

    ACItemTintSource(ToIntFunction<ItemStack> color) {
        this.color = color;
    }

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return color.applyAsInt(itemStack);
    }

    @Override
    public MapCodec<ACItemTintSource> type() {
        return codec;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
