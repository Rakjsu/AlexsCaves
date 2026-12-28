package com.github.alexmodguy.alexscaves.server.block.blockentity;

import net.minecraft.world.level.block.entity.BlockEntityTypes;
import javax.annotation.Nullable;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.core.Direction;
import com.github.alexmodguy.alexscaves.server.block.NuclearFurnaceComponentBlock;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACBlockEntityRegistry {

    public static final DeferredRegister<BlockEntityType<?>> DEF_REG = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AlexsCaves.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VolcanicCoreBlockEntity>> VOLCANIC_CORE = DEF_REG.register("volcanic_core", () -> new BlockEntityType<>(VolcanicCoreBlockEntity::new, ACBlockRegistry.VOLCANIC_CORE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagnetBlockEntity>> MAGNET = DEF_REG.register("magnet", () -> new BlockEntityType<>(MagnetBlockEntity::new, ACBlockRegistry.SCARLET_MAGNET.get(), ACBlockRegistry.AZURE_MAGNET.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeslaBulbBlockEntity>> TESLA_BULB = DEF_REG.register("tesla_bulb", () -> new BlockEntityType<>(TeslaBulbBlockEntity::new, ACBlockRegistry.TESLA_BULB.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HologramProjectorBlockEntity>> HOLOGRAM_PROJECTOR = DEF_REG.register("hologram_projector", () -> new BlockEntityType<>(HologramProjectorBlockEntity::new, ACBlockRegistry.HOLOGRAM_PROJECTOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuarryBlockEntity>> QUARRY = DEF_REG.register("quarry", () -> new BlockEntityType<>(QuarryBlockEntity::new, ACBlockRegistry.QUARRY.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmbersolBlockEntity>> AMBERSOL = DEF_REG.register("ambersol", () -> new BlockEntityType<>(AmbersolBlockEntity::new, ACBlockRegistry.AMBERSOL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmberMonolithBlockEntity>> AMBER_MONOLITH = DEF_REG.register("amber_monolith", () -> new BlockEntityType<>(AmberMonolithBlockEntity::new, ACBlockRegistry.AMBER_MONOLITH.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeothermalVentBlockEntity>> GEOTHERMAL_VENT = DEF_REG.register("geothermal_vent", () -> new BlockEntityType<>(GeothermalVentBlockEntity::new, ACBlockRegistry.GEOTHERMAL_VENT.get(), ACBlockRegistry.GEOTHERMAL_VENT_MEDIUM.get(), ACBlockRegistry.GEOTHERMAL_VENT_THIN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NuclearFurnaceBlockEntity>> NUCLEAR_FURNACE = DEF_REG.register("nuclear_furnace", () -> new BlockEntityType<>(NuclearFurnaceBlockEntity::new, ACBlockRegistry.NUCLEAR_FURNACE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SirenLightBlockEntity>> SIREN_LIGHT = DEF_REG.register("siren_light", () -> new BlockEntityType<>(SirenLightBlockEntity::new, ACBlockRegistry.SIREN_LIGHT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NuclearSirenBlockEntity>> NUCLEAR_SIREN = DEF_REG.register("nuclear_siren", () -> new BlockEntityType<>(NuclearSirenBlockEntity::new, ACBlockRegistry.NUCLEAR_SIREN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MetalBarrelBlockEntity>> METAL_BARREL = DEF_REG.register("metal_barrel", () -> new BlockEntityType<>(MetalBarrelBlockEntity::new, ACBlockRegistry.METAL_BARREL.get(), ACBlockRegistry.RUSTY_BARREL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AbyssalAltarBlockEntity>> ABYSSAL_ALTAR = DEF_REG.register("abyssal_altar", () -> new BlockEntityType<>(AbyssalAltarBlockEntity::new, ACBlockRegistry.ABYSSAL_ALTAR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperValveBlockEntity>> COPPER_VALVE = DEF_REG.register("copper_valve", () -> new BlockEntityType<>(CopperValveBlockEntity::new, ACBlockRegistry.COPPER_VALVE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnigmaticEngineBlockEntity>> ENIGMATIC_ENGINE = DEF_REG.register("enigmatic_engine", () -> new BlockEntityType<>(EnigmaticEngineBlockEntity::new, ACBlockRegistry.ENIGMATIC_ENGINE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeholderBlockEntity>> BEHOLDER = DEF_REG.register("beholder", () -> new BlockEntityType<>(BeholderBlockEntity::new, ACBlockRegistry.BEHOLDER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GobthumperBlockEntity>> GOBTHUMPER = DEF_REG.register("gobthumper", () -> new BlockEntityType<>(GobthumperBlockEntity::new, ACBlockRegistry.GOBTHUMPER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConversionCrucibleBlockEntity>> CONVERSION_CRUCIBLE = DEF_REG.register("conversion_crucible", () -> new BlockEntityType<>(ConversionCrucibleBlockEntity::new, ACBlockRegistry.CONVERSION_CRUCIBLE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GingerbarrelBlockEntity>> GINGERBARREL = DEF_REG.register("gingerbarrel", () -> new BlockEntityType<>(GingerbarrelBlockEntity::new, ACBlockRegistry.GINGERBARREL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConfectionOvenBlockEntity>> CONFECTION_OVEN = DEF_REG.register("confection_oven", () -> new BlockEntityType<>(ConfectionOvenBlockEntity::new, ACBlockRegistry.CONFECTION_OVEN.get()));

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, NUCLEAR_FURNACE.get(), (be, side) -> itemHandler(be, side));
        event.registerBlock(Capabilities.Item.BLOCK, (level, pos, state, be, side) -> {
            WorldlyContainer furnace = ((NuclearFurnaceComponentBlock) state.getBlock()).getContainer(state, level, pos);
            return furnace == null ? null : itemHandler(furnace, side);
        }, ACBlockRegistry.NUCLEAR_FURNACE_COMPONENT.get());
        // Sided even for a null side, so that nothing can pull the offering out of the altar
        event.registerBlockEntity(Capabilities.Item.BLOCK, ABYSSAL_ALTAR.get(), (be, side) -> new WorldlyContainerWrapper(be, side == null ? Direction.UP : side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, GINGERBARREL.get(), (be, side) -> VanillaContainerWrapper.of(be));
        event.registerBlockEntity(Capabilities.Item.BLOCK, METAL_BARREL.get(), (be, side) -> VanillaContainerWrapper.of(be));
    }

    private static ResourceHandler<ItemResource> itemHandler(WorldlyContainer container, @Nullable Direction side) {
        return side == null ? VanillaContainerWrapper.of(container) : new WorldlyContainerWrapper(container, side);
    }

    // Custom sign blocks are added to vanilla BlockEntityTypes.SIGN and BlockEntityTypes.HANGING_SIGN
    // using access transformers to make validBlocks accessible (public-f in accesstransformer.cfg)
    public static void expandVanillaDefinitions() {
        ImmutableSet.Builder<Block> validSignBlocks = new ImmutableSet.Builder<>();
        validSignBlocks.addAll(BlockEntityTypes.SIGN.validBlocks);
        validSignBlocks.add(ACBlockRegistry.PEWEN_SIGN.get());
        validSignBlocks.add(ACBlockRegistry.PEWEN_WALL_SIGN.get());
        validSignBlocks.add(ACBlockRegistry.THORNWOOD_SIGN.get());
        validSignBlocks.add(ACBlockRegistry.THORNWOOD_WALL_SIGN.get());
        BlockEntityTypes.SIGN.validBlocks = validSignBlocks.build();
        
        ImmutableSet.Builder<Block> validHangingSignBlocks = new ImmutableSet.Builder<>();
        validHangingSignBlocks.addAll(BlockEntityTypes.HANGING_SIGN.validBlocks);
        validHangingSignBlocks.add(ACBlockRegistry.PEWEN_HANGING_SIGN.get());
        validHangingSignBlocks.add(ACBlockRegistry.PEWEN_WALL_HANGING_SIGN.get());
        validHangingSignBlocks.add(ACBlockRegistry.THORNWOOD_HANGING_SIGN.get());
        validHangingSignBlocks.add(ACBlockRegistry.THORNWOOD_WALL_HANGING_SIGN.get());
        BlockEntityTypes.HANGING_SIGN.validBlocks = validHangingSignBlocks.build();
    }
}
