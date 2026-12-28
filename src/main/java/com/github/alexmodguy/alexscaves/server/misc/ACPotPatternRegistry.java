package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

/** The patterns are files in data/alexscaves/decorated_pot_pattern; each sherd points to its own through an item component. */
public class ACPotPatternRegistry {

    public static final ResourceKey<DecoratedPotPattern> DINOSAUR = create("dinosaur_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> FOOTPRINT = create("footprint_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> GUARDIAN = create("guardian_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> HERO = create("hero_pottery_pattern");

    private static ResourceKey<DecoratedPotPattern> create(String name) {
        return ResourceKey.create(Registries.DECORATED_POT_PATTERN, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, name));
    }
}
