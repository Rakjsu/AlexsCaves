package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/** Fuel used to follow the wood tags and composting was a data map; both are item components now. */
@EventBusSubscriber(modid = AlexsCaves.MODID)
public class ACItemDefaultComponents {

    private static final ResourceKey<ContextIntProvider> COMPOSTABLE_20 = compostable("chance_20");
    private static final ResourceKey<ContextIntProvider> COMPOSTABLE_40 = compostable("chance_40");

    @SubscribeEvent
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        for (String wood : new String[]{"pewen", "thornwood"}) {
            fuel(event, ContextIntProviders.COOKING_TIME_WOOD_BLOCKS, wood + "_log", wood + "_wood", "stripped_" + wood + "_log", "stripped_" + wood + "_wood", wood + "_planks",
                    wood + "_stairs", wood + "_trapdoor", wood + "_pressure_plate", wood + "_fence", wood + "_fence_gate");
            fuel(event, ContextIntProviders.COOKING_TIME_WOOD_SLABS, wood + "_slab");
            fuel(event, ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE, wood + "_door", wood + "_sign");
            fuel(event, ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL, wood + "_button");
            fuel(event, ContextIntProviders.COOKING_TIME_HANGING_SIGNS, wood + "_hanging_sign");
            fuel(event, ContextIntProviders.COOKING_TIME_BOATS, wood + "_boat", wood + "_chest_boat");
        }
        fuel(event, ContextIntProviders.COOKING_TIME_DRY_PLANTS, "pewen_sapling", "ancient_sapling", "thornwood_sapling");

        compost(event, COMPOSTABLE_20, "pewen_sap");
        compost(event, ContextIntProviders.COMPOSTABLE_LOW, "pewen_sapling", "pewen_pines", "pewen_branch", "ancient_sapling", "ancient_leaves", "curly_fern", "underweed", "thornwood_branch", "thornwood_sapling");
        compost(event, COMPOSTABLE_40, "fiddlehead");
        compost(event, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, "pine_nuts", "archaic_vine");
        compost(event, ContextIntProviders.COMPOSTABLE_MEDIUM, "flytrap", "cycad", "tree_star");
        compost(event, ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH, "fern_thatch");
    }

    private static void fuel(ModifyDefaultComponentsEvent event, ResourceKey<ContextIntProvider> burnTime, String... items) {
        set(event, DataComponents.COOKING_FUEL, new CookingFuel(burnTime, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER), items);
    }

    private static void compost(ModifyDefaultComponentsEvent event, ResourceKey<ContextIntProvider> layers, String... items) {
        set(event, DataComponents.COMPOSTABLE, new Compostable(layers), items);
    }

    private static <T> void set(ModifyDefaultComponentsEvent event, DataComponentType<T> type, T value, String... items) {
        for (String name : items) {
            Item item = BuiltInRegistries.ITEM.getOptional(id(name)).orElseThrow(() -> new IllegalStateException("Unknown item " + name));
            event.modify(item, (components, context, key) -> components.set(type, value));
        }
    }

    private static ResourceKey<ContextIntProvider> compostable(String name) {
        return ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, id("compostable/" + name));
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(AlexsCaves.MODID, name);
    }
}
