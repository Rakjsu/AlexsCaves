package com.github.alexmodguy.alexscaves.server.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;

public class ACFoods {

    // Food effects and containers live outside FoodProperties now; identity keys because equal values carry different effects.
    // Declared first: the constants below register into these while the class loads.
    private static final Map<FoodProperties, List<Effect>> EFFECTS = new IdentityHashMap<>();
    private static final Set<FoodProperties> LEAVES_BOWL = Collections.newSetFromMap(new IdentityHashMap<>());

    private record Effect(Supplier<MobEffectInstance> instance, float probability) {
    }

    private static Effect effect(Supplier<MobEffectInstance> instance, float probability) {
        return new Effect(instance, probability);
    }

    private static FoodProperties food(FoodProperties food, Effect... effects) {
        EFFECTS.put(food, List.of(effects));
        return food;
    }

    private static FoodProperties bowlFood(FoodProperties food, Effect... effects) {
        LEAVES_BOWL.add(food);
        return food(food, effects);
    }

    private static Consumable.Builder addEffects(Consumable.Builder builder, FoodProperties food) {
        for (Effect effect : EFFECTS.getOrDefault(food, List.of())) {
            builder.onConsume(new ApplyStatusEffectsConsumeEffect(effect.instance().get(), effect.probability()));
        }
        return builder;
    }

    public static Item.Properties apply(Item.Properties properties, FoodProperties food) {
        return apply(properties, food, Consumables::defaultFood);
    }

    public static Item.Properties apply(Item.Properties properties, FoodProperties food, Supplier<Consumable.Builder> consumable) {
        // the effects are not bound yet while items are being constructed
        properties.delayedComponent(DataComponents.CONSUMABLE, context -> addEffects(consumable.get(), food).build());
        properties.component(DataComponents.FOOD, food);
        if (LEAVES_BOWL.contains(food)) {
            properties.usingConvertsTo(Items.BOWL);
        }
        return properties;
    }

    public static Supplier<Consumable.Builder> drink(Holder<SoundEvent> sound) {
        return drink(sound, 1.6F);
    }

    public static Supplier<Consumable.Builder> drink(Holder<SoundEvent> sound, float seconds) {
        return () -> Consumables.defaultDrink().sound(sound).consumeSeconds(seconds);
    }

    public static final FoodProperties TRILOCARIS_TAIL = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties TRILOCARIS_TAIL_COOKED = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.5F).build();
    public static final FoodProperties PINE_NUTS = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.175F).build();
    public static final FoodProperties DINOSAUR_NUGGETS = (new FoodProperties.Builder()).nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties SERENE_SALAD = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.35F).build();
    public static final FoodProperties SEETHING_STEW = food((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.6F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.RAGE, 2200), 1.0F));
    public static final FoodProperties PRIMORDIAL_SOUP = food((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.6F).build(), effect(() -> new MobEffectInstance(MobEffects.HASTE, 800), 1.0F));
    public static final FoodProperties RADGILL = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.IRRADIATED, 2000), 1.0F));
    public static final FoodProperties RADGILL_COOKED = food((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.IRRADIATED, 1000), 0.1F));
    public static final FoodProperties SPELUNKIE = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties SLAM = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.5F).build(), effect(() -> new MobEffectInstance(MobEffects.STRENGTH, 400), 1.0F));
    public static final FoodProperties SOYLENT_GREEN = (new FoodProperties.Builder()).nutrition(3).saturationModifier(0.35F).alwaysEdible().build();
    public static final FoodProperties LANTERNFISH = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.175F).build();
    public static final FoodProperties LANTERNFISH_COOKED = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties TRIPODFISH = (new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build();
    public static final FoodProperties TRIPODFISH_COOKED = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.34F).build();
    public static final FoodProperties SEA_PIG = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(MobEffects.HUNGER, 1200), 0.7F));
    public static final FoodProperties MUSSEL_COOKED = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.3F).build();
    public static final FoodProperties DEEP_SEA_SUSHI_ROLL = (new FoodProperties.Builder()).nutrition(7).saturationModifier(0.4F).build();
    public static final FoodProperties STINKY_FISH = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.STUNNED, 100), 1.0F));
    public static final FoodProperties VESPER_WING = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(MobEffects.HUNGER, 1200), 1.0F));
    public static final FoodProperties VESPER_SOUP = bowlFood((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3F).alwaysEdible().build(), effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 2400), 1.0F));
    public static final FoodProperties DARKENED_APPLE = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.35F).alwaysEdible().build();

    public static final FoodProperties BLOCK_OF_CHOCOLATE = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties BLOCK_OF_FROSTING = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties SWEET_PUFF = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties CAKE_LAYER = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties COOKIE = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties COOKIE_HALF = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.05F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties DOUGH = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LICOROOT = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(MobEffects.NAUSEA, 200), 0.1F));
    public static final FoodProperties LICOROOT_VINE = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(MobEffects.NAUSEA, 200), 0.1F));
    public static final FoodProperties SMALL_PEPPERMINT = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.15F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LARGE_PEPPERMINT = food((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.15F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties VANILLA_ICE_CREAM = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties CHOCOLATE_ICE_CREAM = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties SWEETBERRY_ICE_CREAM = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.03F));
    public static final FoodProperties SUNDAE = bowlFood((new FoodProperties.Builder()).nutrition(12).saturationModifier(0.35F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 400), 0.2F));
    public static final FoodProperties SPRINKLES = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GIANT_SWEETBERRY = (new FoodProperties.Builder()).nutrition(5).saturationModifier(0.2F).build();
    public static final FoodProperties CANDY_CANE = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties CANDY_CANE_POLE = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties LOLLIPOP_BUNCH = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties FROSTMINT = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SUGAR_GLASS = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SUNDROP = food((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.05F));
    public static final FoodProperties GUMMY_RING = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.15F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties ROCK_CANDY = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties JELLY_BEAN = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.05F).build();
    public static final FoodProperties GINGERBREAD = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GINGERBREAD_HALF = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GINGERBREAD_CRUMBS = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties PURPLE_SODA_BOTTLE = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties SWEETISH_FISH = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties GELATIN = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.25F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties HOT_CHOCOLATE_BOTTLE = food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.25F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties PEPPERMINT_POWDER = food((new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties CARAMEL = food((new FoodProperties.Builder()).nutrition(2).saturationModifier(0.3F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.04F));
    public static final FoodProperties CARAMEL_APPLE = food((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.02F));
    public static final FoodProperties GUMBALL_PILE = food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.2F).build(), effect(() -> new MobEffectInstance(ACEffectRegistry.SUGAR_RUSH, 200), 0.01F));
    public static final FoodProperties ALEX_MEAL = food((new FoodProperties.Builder()).nutrition(40).saturationModifier(5.0F).build(), effect(() -> new MobEffectInstance(MobEffects.NAUSEA, 200), 1.0F), effect(() -> new MobEffectInstance(MobEffects.BAD_OMEN, 48000), 1.0F));
    public static final FoodProperties BIOME_TREAT = (new FoodProperties.Builder()).nutrition(20).saturationModifier(0.1F).build();
    public static final FoodProperties BIOME_TREAT_DONE = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F).build();

}
