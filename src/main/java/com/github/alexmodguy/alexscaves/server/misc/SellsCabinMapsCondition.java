package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import javax.annotation.Nullable;

/** Trades are data files now, so this is how the cabin map ones still obey the config. */
public record SellsCabinMapsCondition(boolean wanderingTrader) implements LootItemCondition {

    public static final MapCodec<SellsCabinMapsCondition> CODEC = Codec.BOOL.fieldOf("wandering_trader").xmap(SellsCabinMapsCondition::new, SellsCabinMapsCondition::wanderingTrader);

    @Override
    public MapCodec<SellsCabinMapsCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        return this.wanderingTrader ? AlexsCaves.COMMON_CONFIG.wanderingTradersSellCabinMaps.get() : AlexsCaves.COMMON_CONFIG.cartographersSellCabinMaps.get();
    }

    @Override
    @Nullable
    public Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
        return null;
    }

    @Override
    public void validate(ValidationContext context) {
    }
}
