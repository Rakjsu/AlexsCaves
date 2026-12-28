package com.github.alexmodguy.alexscaves.server.block.fluid;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACFluidRegistry {
    public static final DeferredRegister<Fluid> FLUID_DEF_REG = DeferredRegister.create(BuiltInRegistries.FLUID, AlexsCaves.MODID);

    // dripstone below them never fills a cauldron (chance 0) and does not drip water: nothing for acid, purple drops for soda
    private static Fluid.Properties acidProperties() {
        return baseProperties()
                .bucketItem(ResourceKey.create(Registries.ITEM, ACItemRegistry.ACID_BUCKET.getId()))
                .soundEvent(ACSoundRegistry.ACID_SUBMERGE.get())
                .lightEmission(5)
                .pathType(PathType.LAVA)
                .adjacentPathType(PathType.DAMAGING_IN_NEIGHBOR)
                .sound(SoundActions.BUCKET_EMPTY, ACSoundRegistry.ACID_UNSUBMERGE.get())
                .dripstoneTransfer(0.0D, null, () -> Blocks.CAULDRON, null);
    }

    private static Fluid.Properties purpleSodaProperties() {
        return baseProperties()
                .bucketItem(ResourceKey.create(Registries.ITEM, ACItemRegistry.PURPLE_SODA_BUCKET.getId()))
                .soundEvent(ACSoundRegistry.PURPLE_SODA_SUBMERGE.get())
                .pathType(PathType.WATER)
                .adjacentPathType(PathType.WATER_BORDER)
                .sound(SoundActions.BUCKET_EMPTY, ACSoundRegistry.PURPLE_SODA_UNSUBMERGE.get())
                .dripParticle(ParticleTypes.DRIPPING_OBSIDIAN_TEAR)
                .dripstoneTransfer(0.0D, ParticleTypes.DRIPPING_OBSIDIAN_TEAR, () -> Blocks.CAULDRON, null);
    }

    // the vanilla defaults changed: these keep the values modded fluids had before
    private static Fluid.Properties baseProperties() {
        return Fluid.Properties.of().explosionResistance(1.0F).fallDistanceMultiplier(0.5F).drag(0.91F).pathfindable();
    }

    public static final DeferredHolder<Fluid, FlowingFluid> ACID_FLUID_SOURCE = FLUID_DEF_REG.register("acid", () -> new AcidFluidType(acidProperties(), () -> (LiquidBlock) ACBlockRegistry.ACID.get()));
    // still and flowing are now a single fluid
    public static final DeferredHolder<Fluid, FlowingFluid> ACID_FLUID_FLOWING = ACID_FLUID_SOURCE;

    public static final DeferredHolder<Fluid, FlowingFluid> PURPLE_SODA_FLUID_SOURCE = FLUID_DEF_REG.register("purple_soda", () -> new PurpleSodaFluidType(purpleSodaProperties(), () -> (LiquidBlock) ACBlockRegistry.PURPLE_SODA.get()));
    public static final DeferredHolder<Fluid, FlowingFluid> PURPLE_SODA_FLUID_FLOWING = PURPLE_SODA_FLUID_SOURCE;

    static {
        FLUID_DEF_REG.addAlias(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "acid_flowing"), Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "acid"));
        FLUID_DEF_REG.addAlias(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "purple_soda_flowing"), Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "purple_soda"));
    }

    public static boolean isAcid(FluidState state) {
        return state.getType() == ACID_FLUID_SOURCE.get();
    }

    public static boolean isPurpleSoda(FluidState state) {
        return state.getType() == PURPLE_SODA_FLUID_SOURCE.get();
    }

    public static double getAcidHeight(Entity entity) {
        return entity.getFluidHeight(ACID_FLUID_SOURCE.get());
    }

    public static double getPurpleSodaHeight(Entity entity) {
        return entity.getFluidHeight(PURPLE_SODA_FLUID_SOURCE.get());
    }

    public static boolean isInAcid(Entity entity) {
        return getAcidHeight(entity) > 0.0D;
    }

    public static boolean isInPurpleSoda(Entity entity) {
        return getPurpleSodaHeight(entity) > 0.0D;
    }

    public static boolean isEyeInAcid(Entity entity) {
        return entity.isEyeInFluid(ACID_FLUID_SOURCE.get());
    }

    public static boolean isEyeInPurpleSoda(Entity entity) {
        return entity.isEyeInFluid(PURPLE_SODA_FLUID_SOURCE.get());
    }

    public static void postInit() {
        Fluid acid = ACID_FLUID_SOURCE.get();
        Fluid soda = PURPLE_SODA_FLUID_SOURCE.get();
        FluidInteractionRegistry.addInteraction(acid, new FluidInteractionRegistry.InteractionInformation(
                Fluids.WATER,
                fluidState -> Blocks.MUD.defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(acid, new FluidInteractionRegistry.InteractionInformation(
                Fluids.LAVA,
                fluidState -> ACBlockRegistry.RADROCK.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.WATER, new FluidInteractionRegistry.InteractionInformation(
                acid,
                fluidState -> Blocks.MUD.defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new FluidInteractionRegistry.InteractionInformation(
                acid,
                fluidState -> ACBlockRegistry.RADROCK.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(soda, new FluidInteractionRegistry.InteractionInformation(
                Fluids.WATER,
                fluidState -> ACBlockRegistry.BLUE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(soda, new FluidInteractionRegistry.InteractionInformation(
                Fluids.LAVA,
                fluidState -> ACBlockRegistry.ORANGE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(soda, new FluidInteractionRegistry.InteractionInformation(
                acid,
                fluidState -> ACBlockRegistry.GREEN_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.WATER, new FluidInteractionRegistry.InteractionInformation(
                soda,
                fluidState -> ACBlockRegistry.BLUE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(Fluids.LAVA, new FluidInteractionRegistry.InteractionInformation(
                soda,
                fluidState -> ACBlockRegistry.ORANGE_ROCK_CANDY.get().defaultBlockState()
        ));
        FluidInteractionRegistry.addInteraction(acid, new FluidInteractionRegistry.InteractionInformation(
                soda,
                fluidState -> ACBlockRegistry.GREEN_ROCK_CANDY.get().defaultBlockState()
        ));
    }
}
