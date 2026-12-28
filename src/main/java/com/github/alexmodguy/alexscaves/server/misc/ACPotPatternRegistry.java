package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.BiConsumer;

public class ACPotPatternRegistry {

    public static final DeferredRegister<DecoratedPotPattern> DEF_REG = DeferredRegister.create(Registries.DECORATED_POT_PATTERN, AlexsCaves.MODID);

    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> DINOSAUR = register("dinosaur_pottery_pattern");
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> FOOTPRINT = register("footprint_pottery_pattern");
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> GUARDIAN = register("guardian_pottery_pattern");
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> HERO = register("hero_pottery_pattern");

    private static DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> register(String name) {
        return DEF_REG.register(name, () -> new DecoratedPotPattern(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, name)));
    }

    public static void itemToPatternMappings(BiConsumer<ResourceKey<Item>, ResourceKey<DecoratedPotPattern>> itemToPattern) {
        itemToPattern.accept(ACItemRegistry.DINOSAUR_POTTERY_SHERD.getKey(), DINOSAUR.getKey());
        itemToPattern.accept(ACItemRegistry.FOOTPRINT_POTTERY_SHERD.getKey(), FOOTPRINT.getKey());
        itemToPattern.accept(ACItemRegistry.GUARDIAN_POTTERY_SHERD.getKey(), GUARDIAN.getKey());
        itemToPattern.accept(ACItemRegistry.HERO_POTTERY_SHERD.getKey(), HERO.getKey());
    }
}
