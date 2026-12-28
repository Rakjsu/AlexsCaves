package com.github.alexmodguy.alexscaves.server.block;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.ConversionCrucibleModel;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.github.alexmodguy.alexscaves.server.block.grower.AncientTreeGrower;
import com.github.alexmodguy.alexscaves.server.block.grower.LicorootGrower;
import com.github.alexmodguy.alexscaves.server.block.grower.PewenGrower;
import com.github.alexmodguy.alexscaves.server.block.grower.ThornwoodGrower;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.item.*;
import com.github.alexmodguy.alexscaves.lib.item.BlockItemWithSupplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class ACBlockRegistry {

    public static final BlockBehaviour.Properties GALENA_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F, 10.0F).sound(BlockSoundSets.DEEPSLATE);
    public static final BlockBehaviour.Properties ENERGIZED_GALENA_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3F, 10.0F).lightLevel(state -> 5).sound(BlockSoundSets.DEEPSLATE);
    public static final BlockBehaviour.Properties LIMESTONE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.2F, 4.5F).sound(BlockSoundSets.DRIPSTONE_BLOCK);
    public static final BlockBehaviour.Properties PEWEN_LOG_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(BlockSoundSets.CHERRY_WOOD).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties PEWEN_PLANKS_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(BlockSoundSets.CHERRY_WOOD).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties RADROCK_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4F, 11.0F).sound(ACSoundTypes.RADROCK);
    public static final BlockBehaviour.Properties CINDER_BLOCK_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5F, 20.0F).sound(ACSoundTypes.CINDER_BLOCK);
    public static final BlockBehaviour.Properties RADON_LAMP_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).requiresCorrectToolForDrops().lightLevel(state -> 15).strength(2F, 11.0F).sound(BlockSoundSets.GLASS);
    public static final BlockBehaviour.Properties SMOOTH_BONE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(2.0F).sound(BlockSoundSets.BONE_BLOCK);
    public static final BlockBehaviour.Properties ABYSSMARINE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5F, 50.0F).sound(BlockSoundSets.DEEPSLATE);
    public static final BlockBehaviour.Properties GUANOSTONE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.3F, 2.0F).sound(BlockSoundSets.BASALT);
    public static final BlockBehaviour.Properties COPROLITH_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.75F, 4.0F).sound(BlockSoundSets.CALCITE);
    public static final BlockBehaviour.Properties POROUS_COPROLITH_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.75F, 4.0F).sound(BlockSoundSets.CALCITE).noOcclusion();
    public static final BlockBehaviour.Properties PEERING_COPROLITH_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.75F, 4.0F).sound(ACSoundTypes.PEERING_COPROLITH).noOcclusion();
    public static final BlockBehaviour.Properties THORNWOOD_LOG_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(BlockSoundSets.WOOD).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties THORNWOOD_PLANKS_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties CHOCOLATE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.0F, 2.0F).sound(ACSoundTypes.DENSE_CANDY).instrument(NoteBlockInstrument.BASEDRUM);
    public static final BlockBehaviour.Properties COOKIE_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 1.5F).sound(ACSoundTypes.DENSE_CANDY).instrument(NoteBlockInstrument.BASEDRUM);
    public static final BlockBehaviour.Properties DOUGH_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 1.5F).sound(BlockSoundSets.WOOL).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties LICOROOT_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0F, 1.5F).sound(BlockSoundSets.NETHER_WOOD).instrument(NoteBlockInstrument.SNARE);
    public static final BlockBehaviour.Properties ROCK_CANDY_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.0F, 1.5F).sound(BlockSoundSets.STONE).instrument(NoteBlockInstrument.BASS);
    public static final BlockBehaviour.Properties GINGERBREAD_PROPERTIES = BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.0F, 1.5F).sound(ACSoundTypes.DENSE_CANDY).instrument(NoteBlockInstrument.BASS);
    public static final WoodType PEWEN_WOOD_TYPE = new WoodType("alexscaves:pewen", BlockSetType.DEFAULT_WOOD);
    public static final WoodType THORNWOOD_WOOD_TYPE = new WoodType("alexscaves:thornwood", BlockSetType.DEFAULT_WOOD);

    public static final DeferredRegister<Block> DEF_REG = DeferredRegister.create(Registries.BLOCK, AlexsCaves.MODID);
    // every block and item needs its registry key before it is constructed
    public static ResourceKey<Block> registeringId;

    // DyeColor no longer carries the sign text color
    public static int dyeTextColor(DyeColor color) {
        return switch (color) {
            case WHITE -> 16777215;
            case ORANGE -> 16738335;
            case MAGENTA -> 16711935;
            case LIGHT_BLUE -> 10141901;
            case YELLOW -> 16776960;
            case LIME -> 12582656;
            case PINK -> 16738740;
            case GRAY -> 8421504;
            case LIGHT_GRAY -> 13882323;
            case CYAN -> 65535;
            case PURPLE -> 10494192;
            case BLUE -> 255;
            case BROWN -> 9127187;
            case GREEN -> 65280;
            case RED -> 16711680;
            case BLACK -> 0;
        };
    }

    private static BlockBehaviour.Properties withId(BlockBehaviour.Properties properties) {
        return properties.setId(registeringId);
    }

    private static Item.Properties itemProperties(DeferredHolder<Block, Block> block) {
        // a block item keeps showing its block's name, which is not always derived from the id
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, block.getId())).overrideDescription(block.get().getDescriptionId());
    }

    private static DeferredHolder<Block, Block> register(String name, Supplier<? extends Block> block) {
        return DEF_REG.register(name, id -> {
            registeringId = ResourceKey.create(Registries.BLOCK, id);
            return block.get();
        });
    }

    public static final DeferredHolder<Block, Block> SPELUNKERY_TABLE = registerBlockAndItem("spelunkery_table", () -> new SpelunkeryTableBlock());
    public static final DeferredHolder<Block, Block> GALENA = registerBlockAndItem("galena", () -> new Block(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_STAIRS = registerBlockAndItem("galena_stairs", () -> new StairBlock(GALENA.get().defaultBlockState(), withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_SLAB = registerBlockAndItem("galena_slab", () -> new SlabBlock(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_WALL = registerBlockAndItem("galena_wall", () -> new WallBlock(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PACKED_GALENA = registerBlockAndItem("packed_galena", () -> new Block(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_BRICKS = registerBlockAndItem("galena_bricks", () -> new Block(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_BRICK_STAIRS = registerBlockAndItem("galena_brick_stairs", () -> new StairBlock(GALENA_BRICKS.get().defaultBlockState(), withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_BRICK_SLAB = registerBlockAndItem("galena_brick_slab", () -> new SlabBlock(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_BRICK_WALL = registerBlockAndItem("galena_brick_wall", () -> new WallBlock(withId(GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_PILLAR = registerBlockAndItem("galena_pillar", () -> new GalenaPillarBlock());
    public static final DeferredHolder<Block, Block> GALENA_IRON_ORE = registerBlockAndItem("galena_iron_ore", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE).setId(registeringId).sound(BlockSoundSets.DEEPSLATE)));
    public static final DeferredHolder<Block, Block> ENERGIZED_GALENA_NEUTRAL = registerBlockAndItem("energized_galena_neutral", () -> new EnergizedGalenaBlock(withId(ENERGIZED_GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ENERGIZED_GALENA_SCARLET = registerBlockAndItem("energized_galena_scarlet", () -> new EnergizedGalenaBlock(withId(ENERGIZED_GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ENERGIZED_GALENA_AZURE = registerBlockAndItem("energized_galena_azure", () -> new EnergizedGalenaBlock(withId(ENERGIZED_GALENA_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GALENA_SPIRE = registerBlockAndItem("galena_spire", () -> new GalenaSpireBlock());
    public static final DeferredHolder<Block, Block> TESLA_BULB = registerBlockAndItem("tesla_bulb", () -> new TeslaBulbBlock());
    public static final DeferredHolder<Block, Block> METAL_SWARF = registerBlockAndItem("metal_swarf", () -> new FallingBlockWithColor(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.METAL).strength(0.6F).sound(ACSoundTypes.METAL_SWARF), 0X404253));
    public static final DeferredHolder<Block, Block> SCRAP_METAL = registerBlockAndItem("scrap_metal", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5F, 15.0F).sound(ACSoundTypes.SCRAP_METAL)));
    public static final DeferredHolder<Block, Block> SCRAP_METAL_PLATE = registerBlockAndItem("scrap_metal_plate", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5F, 15.0F).sound(ACSoundTypes.SCRAP_METAL)));
    public static final DeferredHolder<Block, Block> METAL_REBAR = registerBlockAndItem("metal_rebar", () -> new RebarBlock());
    public static final DeferredHolder<Block, Block> METAL_SCAFFOLDING = registerBlockAndItem("metal_scaffolding", () -> new MetalScaffoldingBlock(), 2);
    public static final DeferredHolder<Block, Block> MAGNETIC_ACTIVATOR = registerBlockAndItem("magnetic_activator", () -> new MagneticActivatorBlock());
    public static final DeferredHolder<Block, Block> SCARLET_NEODYMIUM_NODE = registerBlockAndItem("scarlet_neodymium_node", () -> new NeodymiumNodeBlock(false));
    public static final DeferredHolder<Block, Block> AZURE_NEODYMIUM_NODE = registerBlockAndItem("azure_neodymium_node", () -> new NeodymiumNodeBlock(true));
    public static final DeferredHolder<Block, Block> SCARLET_NEODYMIUM_PILLAR = registerBlockAndItem("scarlet_neodymium_pillar", () -> new NeodymiumPillarBlock(false));
    public static final DeferredHolder<Block, Block> AZURE_NEODYMIUM_PILLAR = registerBlockAndItem("azure_neodymium_pillar", () -> new NeodymiumPillarBlock(true));
    public static final DeferredHolder<Block, Block> BLOCK_OF_SCARLET_NEODYMIUM = registerBlockAndItem("block_of_scarlet_neodymium", () -> new NeodymiumOreBlock(false));
    public static final DeferredHolder<Block, Block> BLOCK_OF_AZURE_NEODYMIUM = registerBlockAndItem("block_of_azure_neodymium", () -> new NeodymiumOreBlock(true));
    public static final DeferredHolder<Block, Block> SCARLET_MAGNET = registerBlockAndItem("scarlet_magnet", () -> new MagnetBlock(false));
    public static final DeferredHolder<Block, Block> AZURE_MAGNET = registerBlockAndItem("azure_magnet", () -> new MagnetBlock(true));
    public static final DeferredHolder<Block, Block> HEART_OF_IRON = registerBlockAndItem("heart_of_iron", () -> new HeartOfIronBlock());
    public static final DeferredHolder<Block, Block> HOLOGRAM_PROJECTOR = registerBlockAndItem("hologram_projector", () -> new HologramProjectorBlock());
    public static final DeferredHolder<Block, Block> MAGNETIC_LIGHT = registerBlockAndItem("magnetic_light", () -> new MagneticLightBlock());
    public static final DeferredHolder<Block, Block> MAGNETIC_LEVITATION_RAIL = registerBlockAndItem("magnetic_levitation_rail", () -> new MagneticLevitationRailBlock());
    public static final DeferredHolder<Block, Block> QUARRY = registerBlockAndItem("quarry", () -> new QuarryBlock());
    public static final DeferredHolder<Block, Block> LIMESTONE = registerBlockAndItem("limestone", () -> new Block(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIMESTONE_STAIRS = registerBlockAndItem("limestone_stairs", () -> new StairBlock(LIMESTONE.get().defaultBlockState(), withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIMESTONE_SLAB = registerBlockAndItem("limestone_slab", () -> new SlabBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIMESTONE_WALL = registerBlockAndItem("limestone_wall", () -> new WallBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIMESTONE_PILLAR = registerBlockAndItem("limestone_pillar", () -> new RotatedPillarBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIMESTONE_CHISELED = registerBlockAndItem("limestone_chiseled", () -> new DirectionalFacingBlock(withId(LIMESTONE_PROPERTIES), true));
    public static final DeferredHolder<Block, Block> SMOOTH_LIMESTONE = registerBlockAndItem("smooth_limestone", () -> new SmoothLimestoneBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_LIMESTONE_STAIRS = registerBlockAndItem("smooth_limestone_stairs", () -> new StairBlock(SMOOTH_LIMESTONE.get().defaultBlockState(), withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_LIMESTONE_SLAB = registerBlockAndItem("smooth_limestone_slab", () -> new SlabBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_LIMESTONE_WALL = registerBlockAndItem("smooth_limestone_wall", () -> new WallBlock(withId(LIMESTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_AMBERSOL = registerBlockAndItem("cave_painting_ambersol", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_DARK = registerBlockAndItem("cave_painting_dark", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_FOOTPRINT = registerBlockAndItem("cave_painting_footprint", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_FOOTPRINTS = registerBlockAndItem("cave_painting_footprints", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_TREE_STARS = registerBlockAndItem("cave_painting_tree_stars", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_PEWEN = registerBlockAndItem("cave_painting_pewen", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_TRILOCARIS = registerBlockAndItem("cave_painting_trilocaris", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_GROTTOCERATOPS = registerBlockAndItem("cave_painting_grottoceratops", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_GROTTOCERATOPS_FRIEND = registerBlockAndItem("cave_painting_grottoceratops_friend", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_DINO_NUGGETS = registerBlockAndItem("cave_painting_dino_nuggets", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_VALLUMRAPTOR_CHEST = registerBlockAndItem("cave_painting_vallumraptor_chest", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_VALLUMRAPTOR_FRIEND = registerBlockAndItem("cave_painting_vallumraptor_friend", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_RELICHEIRUS = registerBlockAndItem("cave_painting_relicheirus", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_RELICHEIRUS_SLASH = registerBlockAndItem("cave_painting_relicheirus_slash", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_ENDERMAN = registerBlockAndItem("cave_painting_enderman", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_PORTAL = registerBlockAndItem("cave_painting_portal", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_SUBTERRANODON = registerBlockAndItem("cave_painting_subterranodon", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_SUBTERRANODON_RIDE = registerBlockAndItem("cave_painting_subterranodon_ride", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_TREMORSAURUS = registerBlockAndItem("cave_painting_tremorsaurus", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_TREMORSAURUS_FRIEND = registerBlockAndItem("cave_painting_tremorsaurus_friend", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_1 = registerBlockAndItem("cave_painting_mystery_1", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_2 = registerBlockAndItem("cave_painting_mystery_2", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_3 = registerBlockAndItem("cave_painting_mystery_3", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_4 = registerBlockAndItem("cave_painting_mystery_4", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_5 = registerBlockAndItem("cave_painting_mystery_5", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_6 = registerBlockAndItem("cave_painting_mystery_6", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_7 = registerBlockAndItem("cave_painting_mystery_7", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_8 = registerBlockAndItem("cave_painting_mystery_8", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> CAVE_PAINTING_MYSTERY_9 = registerBlockAndItem("cave_painting_mystery_9", () -> new CavePaintingBlock(), 1);
    public static final DeferredHolder<Block, Block> AMBER = registerBlockAndItem("amber", () -> new TransparentBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_ORANGE).noOcclusion().requiresCorrectToolForDrops().strength(0.3F, 2.0F).sound(ACSoundTypes.AMBER)));
    public static final DeferredHolder<Block, Block> AMBERSOL = registerBlockAndItem("ambersol", () -> new AmbersolBlock());
    public static final DeferredHolder<Block, Block> AMBERSOL_LIGHT = register("ambersol_light", () -> new AmbersolLightBlock(BlockBehaviour.Properties.of().setId(registeringId).noOcclusion().strength(-1.0F, 3600000.8F).noLootTable().noOcclusion().replaceable().lightLevel(((state -> 15)))));
    public static final DeferredHolder<Block, Block> AMBER_MONOLITH = registerBlockAndItem("amber_monolith", () -> new AmberMonolithBlock());
    public static final DeferredHolder<Block, Block> SUBTERRANODON_EGG = registerBlockAndItem("subterranodon_egg", () -> new MultipleDinosaurEggsBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.SUBTERRANODON, 4));
    public static final DeferredHolder<Block, Block> VALLUMRAPTOR_EGG = registerBlockAndItem("vallumraptor_egg", () -> new MultipleDinosaurEggsBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.VALLUMRAPTOR, 4));
    public static final DeferredHolder<Block, Block> GROTTOCERATOPS_EGG = registerBlockAndItem("grottoceratops_egg", () -> new DinosaurEggBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.GROTTOCERATOPS, 8, 10));
    public static final DeferredHolder<Block, Block> TREMORSAURUS_EGG = registerBlockAndItem("tremorsaurus_egg", () -> new DinosaurEggBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.TREMORSAURUS, 10, 16));
    public static final DeferredHolder<Block, Block> RELICHEIRUS_EGG = registerBlockAndItem("relicheirus_egg", () -> new DinosaurEggBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.RELICHEIRUS, 14, 16));
    public static final DeferredHolder<Block, Block> ATLATITAN_EGG = registerBlockAndItem("atlatitan_egg", () -> new DinosaurEggBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(BlockSoundSets.METAL).randomTicks(), (DeferredHolder) ACEntityRegistry.ATLATITAN, 16, 16));
    public static final DeferredHolder<Block, Block> DINOSAUR_CHOP = registerBlockAndItem("dinosaur_chop", () -> new DinosaurChopBlock(3, 0.2F));
    public static final DeferredHolder<Block, Block> COOKED_DINOSAUR_CHOP = registerBlockAndItem("cooked_dinosaur_chop", () -> new DinosaurChopBlock(7, 0.35F));
    public static final DeferredHolder<Block, Block> CARMINE_FROGLIGHT = registerBlockAndItem("carmine_froglight", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_YELLOW).strength(0.3F).lightLevel((blockState) -> 15).sound(BlockSoundSets.FROGLIGHT)));
    public static final DeferredHolder<Block, Block> PEWEN_LOG = registerBlockAndItem("pewen_log", () -> new StrippableLogBlock(withId(PEWEN_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_WOOD = registerBlockAndItem("pewen_wood", () -> new StrippableLogBlock(withId(PEWEN_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> STRIPPED_PEWEN_LOG = registerBlockAndItem("stripped_pewen_log", () -> new RotatedPillarBlock(withId(PEWEN_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> STRIPPED_PEWEN_WOOD = registerBlockAndItem("stripped_pewen_wood", () -> new RotatedPillarBlock(withId(PEWEN_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_PLANKS = registerBlockAndItem("pewen_planks", () -> new Block(withId(PEWEN_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_PLANKS_STAIRS = registerBlockAndItem("pewen_stairs", () -> new StairBlock(PEWEN_PLANKS.get().defaultBlockState(), withId(PEWEN_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_PLANKS_SLAB = registerBlockAndItem("pewen_slab", () -> new SlabBlock(withId(PEWEN_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_PLANKS_FENCE = registerBlockAndItem("pewen_fence", () -> new FenceBlock(withId(PEWEN_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEWEN_SIGN = register("pewen_sign", () -> new StandingSignBlock(PEWEN_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).noCollision().strength(1.0F).sound(BlockSoundSets.CHERRY_WOOD)));
    public static final DeferredHolder<Block, Block> PEWEN_WALL_SIGN = register("pewen_wall_sign", () -> new WallSignBlock(PEWEN_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).noCollision().strength(1.0F).sound(BlockSoundSets.CHERRY_WOOD).overrideDescription(PEWEN_SIGN.get().getDescriptionId())));
    public static final DeferredHolder<Block, Block> PEWEN_HANGING_SIGN = register("pewen_hanging_sign", () -> new CeilingHangingSignBlock(PEWEN_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0F)));
    public static final DeferredHolder<Block, Block> PEWEN_WALL_HANGING_SIGN = register("pewen_wall_hanging_sign", () -> new WallHangingSignBlock(PEWEN_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0F).overrideLootTable(PEWEN_HANGING_SIGN.get().getLootTable()).overrideDescription(PEWEN_HANGING_SIGN.get().getDescriptionId())));
    public static final DeferredHolder<Block, Block> PEWEN_PRESSURE_PLATE = registerBlockAndItem("pewen_pressure_plate", () -> new PressurePlateBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.ofFullCopy(PEWEN_PLANKS.get()).setId(registeringId).noCollision().strength(0.5F).sound(BlockSoundSets.CHERRY_WOOD)));
    public static final DeferredHolder<Block, Block> PEWEN_TRAPDOOR = registerBlockAndItem("pewen_trapdoor", () -> new TrapDoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).strength(3.0F).sound(BlockSoundSets.CHERRY_WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> PEWEN_BUTTON = registerBlockAndItem("pewen_button", () -> new ButtonBlock(BlockSetType.CHERRY, 30, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).noCollision().strength(0.5F).sound(BlockSoundSets.CHERRY_WOOD)));
    public static final DeferredHolder<Block, Block> PEWEN_FENCE_GATE = registerBlockAndItem("pewen_fence_gate", () -> new FenceGateBlock(BlockBehaviour.Properties.ofFullCopy(PEWEN_PLANKS.get()).setId(registeringId).strength(2.0F, 3.0F).sound(BlockSoundSets.CHERRY_WOOD).forceSolidOn(), SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE, SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE));
    public static final DeferredHolder<Block, Block> PEWEN_DOOR = register("pewen_door", () -> new DoorBlock(BlockSetType.CHERRY, BlockBehaviour.Properties.ofFullCopy(PEWEN_PLANKS.get()).setId(registeringId).strength(3.0F).sound(BlockSoundSets.CHERRY_WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> PEWEN_BRANCH = registerBlockAndItem("pewen_branch", () -> new PewenBranchBlock());
    public static final DeferredHolder<Block, Block> PEWEN_PINES = registerBlockAndItem("pewen_pines", () -> new PewenPinesBlock());
    public static final DeferredHolder<Block, Block> POTTED_PEWEN_PINES = register("potted_pewen_pines", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PEWEN_PINES, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> PEWEN_SAPLING = registerBlockAndItem("pewen_sapling", () -> new SaplingBlock(PewenGrower.GROWER, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.GRASS).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS)));
    public static final DeferredHolder<Block, Block> POTTED_PEWEN_SAPLING = register("potted_pewen_sapling", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PEWEN_SAPLING, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> FIDDLEHEAD = registerBlockAndItem("fiddlehead", () -> new FiddleheadBlock());
    public static final DeferredHolder<Block, Block> POTTED_FIDDLEHEAD = register("potted_fiddlehead", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, FIDDLEHEAD, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> CURLY_FERN = registerBlockAndItem("curly_fern", () -> new DoublePlantWithRotationBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.GRASS).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
    public static final DeferredHolder<Block, Block> POTTED_CURLY_FERN = register("potted_curly_fern", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, CURLY_FERN, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> FLYTRAP = registerBlockAndItem("flytrap", () -> new FlytrapBlock());
    public static final DeferredHolder<Block, Block> POTTED_FLYTRAP = register("potted_flytrap", () -> new PottedFlytrapBlock());
    public static final DeferredHolder<Block, Block> CYCAD = registerBlockAndItem("cycad", () -> new CycadBlock());
    public static final DeferredHolder<Block, Block> POTTED_CYCAD = register("potted_cycad", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, CYCAD, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> ARCHAIC_VINE = registerBlockAndItem("archaic_vine", () -> new ArchaicVineBlock());
    public static final DeferredHolder<Block, Block> ARCHAIC_VINE_PLANT = register("archaic_vine_plant", () -> new ArchaicVinePlantBlock());
    public static final DeferredHolder<Block, Block> ANCIENT_LEAVES = registerBlockAndItem("ancient_leaves", () -> new LeavesBlock(Optional.empty(), BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.GRASS).strength(0.2F).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion().isSuffocating((blockState, getter, pos) -> false)));
    public static final DeferredHolder<Block, Block> ANCIENT_SAPLING = registerBlockAndItem("ancient_sapling", () -> new AncientSaplingBlock(AncientTreeGrower.GROWER, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.GRASS).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS)));
    public static final DeferredHolder<Block, Block> POTTED_ANCIENT_SAPLING = register("potted_ancient_sapling", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, ANCIENT_SAPLING, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> TREE_STAR = registerBlockAndItem("tree_star", () -> new TreeStarBlock());
    public static final DeferredHolder<Block, Block> FERN_THATCH = registerBlockAndItem("fern_thatch", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_GREEN).strength(0.5F).sound(BlockSoundSets.GRASS).noOcclusion()));
    public static final DeferredHolder<Block, Block> PRIMAL_MAGMA = registerBlockAndItem("primal_magma", () -> new PrimalMagmaBlock());
    public static final DeferredHolder<Block, Block> FISSURE_PRIMAL_MAGMA = register("fissure_primal_magma", () -> new FissurePrimalMagmaBlock());
    public static final DeferredHolder<Block, Block> FLOOD_BASALT = registerBlockAndItem("flood_basalt", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_RED).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0F, 100.0F).sound(ACSoundTypes.FLOOD_BASALT).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VOLCANIC_CORE = registerBlockAndItem("volcanic_core", () -> new VolcanicCoreBlock(), 7);
    public static final DeferredHolder<Block, Block> RADROCK = registerBlockAndItem("radrock", () -> new Block(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_STAIRS = registerBlockAndItem("radrock_stairs", () -> new StairBlock(RADROCK.get().defaultBlockState(), withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_SLAB = registerBlockAndItem("radrock_slab", () -> new SlabBlock(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_WALL = registerBlockAndItem("radrock_wall", () -> new WallBlock(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_BRICKS = registerBlockAndItem("radrock_bricks", () -> new Block(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_BRICK_STAIRS = registerBlockAndItem("radrock_brick_stairs", () -> new StairBlock(RADROCK_BRICKS.get().defaultBlockState(), withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_BRICK_SLAB = registerBlockAndItem("radrock_brick_slab", () -> new SlabBlock(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_BRICK_WALL = registerBlockAndItem("radrock_brick_wall", () -> new WallBlock(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_CHISELED = registerBlockAndItem("radrock_chiseled", () -> new Block(withId(RADROCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RADROCK_URANIUM_ORE = registerBlockAndItem("radrock_uranium_ore", () -> new RadrockUraniumOreBlock(), 4);
    public static final DeferredHolder<Block, Block> ACIDIC_RADROCK = registerBlockAndItem("acidic_radrock", () -> new AcidicRadrockBlock());
    public static final DeferredHolder<Block, Block> GEOTHERMAL_VENT = registerBlockAndItem("geothermal_vent", () -> new GeothermalVentBlock());
    public static final DeferredHolder<Block, Block> GEOTHERMAL_VENT_MEDIUM = registerBlockAndItem("geothermal_vent_medium", () -> new ThinGeothermalVentBlock(12));
    public static final DeferredHolder<Block, Block> GEOTHERMAL_VENT_THIN = registerBlockAndItem("geothermal_vent_thin", () -> new ThinGeothermalVentBlock(8));
    public static final DeferredHolder<Block, Block> ACID = register("acid", () -> new AcidBlock(ACFluidRegistry.ACID_FLUID_SOURCE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_LIGHT_GREEN).noCollision().strength(100.0F).lightLevel(state -> 7).emissiveRendering(state -> false).noLootTable().replaceable().liquid().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> UNDERWEED = registerBlockAndItem("underweed", () -> new CavePlantBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_BROWN).instabreak().offsetType(BlockBehaviour.OffsetType.XZ).sound(BlockSoundSets.GRASS).noOcclusion().noCollision().replaceable(), false));
    public static final DeferredHolder<Block, Block> POTTED_UNDERWEED = register("potted_underweed", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, UNDERWEED, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> METAL_BARREL = registerBlockAndItem("metal_barrel", () -> new MetalBarrelBlock());
    public static final DeferredHolder<Block, Block> WASTE_DRUM = registerBlockAndItem("waste_drum", () -> new WasteDrumBlock(), 5);
    public static final DeferredHolder<Block, Block> RUSTY_SCRAP_METAL = registerBlockAndItem("rusty_scrap_metal", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5F, 15.0F).sound(ACSoundTypes.SCRAP_METAL)));
    public static final DeferredHolder<Block, Block> RUSTY_SCRAP_METAL_PLATE = registerBlockAndItem("rusty_scrap_metal_plate", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops().strength(5F, 15.0F).sound(ACSoundTypes.SCRAP_METAL)));
    public static final DeferredHolder<Block, Block> RUSTY_BARREL = registerBlockAndItem("rusty_barrel", () -> new MetalBarrelBlock());
    public static final DeferredHolder<Block, Block> RUSTY_REBAR = registerBlockAndItem("rusty_rebar", () -> new RebarBlock());
    public static final DeferredHolder<Block, Block> RUSTY_SCAFFOLDING = registerBlockAndItem("rusty_scaffolding", () -> new MetalScaffoldingBlock(), 2);
    public static final DeferredHolder<Block, Block> URANIUM_ROD = registerBlockAndItem("uranium_rod", () -> new UraniumRodBlock());
    public static final DeferredHolder<Block, Block> BLOCK_OF_URANIUM = registerBlockAndItem("block_of_uranium", () -> new UraniumFullBlock(), 4);
    public static final DeferredHolder<Block, Block> NUCLEAR_BOMB = registerBlockAndItem("nuclear_bomb", () -> new NuclearBombBlock());
    public static final DeferredHolder<Block, Block> UNREFINED_WASTE = registerBlockAndItem("unrefined_waste", () -> new UnrefinedWasteBlock(), 4);
    public static final DeferredHolder<Block, Block> NUCLEAR_FURNACE_COMPONENT = registerBlockAndItem("nuclear_furnace_component", () -> new NuclearFurnaceComponentBlock());
    public static final DeferredHolder<Block, Block> NUCLEAR_FURNACE = register("nuclear_furnace", () -> new NuclearFurnaceBlock());
    public static final DeferredHolder<Block, Block> SULFUR = registerBlockAndItem("sulfur", () -> new SulfurBlock());
    public static final DeferredHolder<Block, Block> SULFUR_BUD_SMALL = registerBlockAndItem("sulfur_bud_small", () -> new SulfurBudBlock(6, 4));
    public static final DeferredHolder<Block, Block> SULFUR_BUD_MEDIUM = registerBlockAndItem("sulfur_bud_medium", () -> new SulfurBudBlock(6, 8));
    public static final DeferredHolder<Block, Block> SULFUR_BUD_LARGE = registerBlockAndItem("sulfur_bud_large", () -> new SulfurBudBlock(6, 12));
    public static final DeferredHolder<Block, Block> SULFUR_CLUSTER = registerBlockAndItem("sulfur_cluster", () -> new SulfurBudBlock(6, 14));
    public static final DeferredHolder<Block, Block> CINDER_BLOCK = registerBlockAndItem("cinder_block", () -> new Block(withId(CINDER_BLOCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> CINDER_BLOCK_STAIRS = registerBlockAndItem("cinder_block_stairs", () -> new StairBlock(CINDER_BLOCK.get().defaultBlockState(), withId(CINDER_BLOCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> CINDER_BLOCK_SLAB = registerBlockAndItem("cinder_block_slab", () -> new SlabBlock(withId(CINDER_BLOCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> CINDER_BLOCK_WALL = registerBlockAndItem("cinder_block_wall", () -> new WallBlock(withId(CINDER_BLOCK_PROPERTIES)));
    public static final DeferredHolder<Block, Block> HAZMAT_BLOCK = registerBlockAndItem("hazmat_block", () -> new HazmatBlock());
    public static final DeferredHolder<Block, Block> HAZMAT_WARNING_BLOCK = registerBlockAndItem("hazmat_warning_block", () -> new HazmatBlock());
    public static final DeferredHolder<Block, Block> HAZMAT_SKULL_BLOCK = registerBlockAndItem("hazmat_skull_block", () -> new HazmatBlock());
    public static final DeferredHolder<Block, Block> SIREN_LIGHT = registerBlockAndItem("siren_light", () -> new SirenLightBlock(), 3);
    public static final DeferredHolder<Block, Block> NUCLEAR_SIREN = registerBlockAndItem("nuclear_siren", () -> new NuclearSirenBlock());
    public static final DeferredHolder<Block, Block> WHITE_RADON_LAMP = registerBlockAndItem("radon_lamp_white", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ORANGE_RADON_LAMP = registerBlockAndItem("radon_lamp_orange", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> MAGENTA_RADON_LAMP = registerBlockAndItem("radon_lamp_magenta", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIGHT_BLUE_RADON_LAMP = registerBlockAndItem("radon_lamp_light_blue", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> YELLOW_RADON_LAMP = registerBlockAndItem("radon_lamp_yellow", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIME_RADON_LAMP = registerBlockAndItem("radon_lamp_lime", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PINK_RADON_LAMP = registerBlockAndItem("radon_lamp_pink", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GRAY_RADON_LAMP = registerBlockAndItem("radon_lamp_gray", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> LIGHT_GRAY_RADON_LAMP = registerBlockAndItem("radon_lamp_light_gray", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> CYAN_RADON_LAMP = registerBlockAndItem("radon_lamp_cyan", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PURPLE_RADON_LAMP = registerBlockAndItem("radon_lamp_purple", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> BLUE_RADON_LAMP = registerBlockAndItem("radon_lamp_blue", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> BROWN_RADON_LAMP = registerBlockAndItem("radon_lamp_brown", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GREEN_RADON_LAMP = registerBlockAndItem("radon_lamp_green", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> RED_RADON_LAMP = registerBlockAndItem("radon_lamp_red", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> BLACK_RADON_LAMP = registerBlockAndItem("radon_lamp_black", () -> new Block(withId(RADON_LAMP_PROPERTIES)));
    public static final DeferredHolder<Block, Block> TREMORZILLA_EGG = registerBlockAndItem("tremorzilla_egg", () -> new TremorzillaEggBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_LIGHT_GREEN).strength(2.0F, 5000.0F).sound(BlockSoundSets.METAL).randomTicks()), 8);
    public static final DeferredHolder<Block, Block> ABYSSMARINE = registerBlockAndItem("abyssmarine", () -> new Block(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_STAIRS = registerBlockAndItem("abyssmarine_stairs", () -> new StairBlock(ABYSSMARINE.get().defaultBlockState(), withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_SLAB = registerBlockAndItem("abyssmarine_slab", () -> new SlabBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_WALL = registerBlockAndItem("abyssmarine_wall", () -> new WallBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_BRICKS = registerBlockAndItem("abyssmarine_bricks", () -> new GlowingAbyssmarineBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_BRICK_STAIRS = registerBlockAndItem("abyssmarine_brick_stairs", () -> new AbyssmarineStairBlock(ABYSSMARINE_BRICKS.get().defaultBlockState(), withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_BRICK_SLAB = registerBlockAndItem("abyssmarine_brick_slab", () -> new AbyssmarineSlabBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_BRICK_WALL = registerBlockAndItem("abyssmarine_brick_wall", () -> new AbyssmarineWallBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_PILLAR = registerBlockAndItem("abyssmarine_pillar", () -> new AbyssmarinePillarBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSMARINE_TILES = registerBlockAndItem("abyssmarine_tiles", () -> new GlowingAbyssmarineBlock(withId(ABYSSMARINE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> ABYSSAL_ALTAR = registerBlockAndItem("abyssal_altar", () -> new AbyssalAltarBlock());
    public static final DeferredHolder<Block, Block> MUCK = registerBlockAndItem("muck", () -> new MuckBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.5F).sound(BlockSoundSets.FROGSPAWN)));
    public static final DeferredHolder<Block, Block> TUBE_WORM = registerBlockAndItem("tube_worm", () -> new TubeWormBlock());
    public static final DeferredHolder<Block, Block> HOLLOW_BONE = registerBlockAndItem("hollow_bone", () -> new HollowBoneBlock());
    public static final DeferredHolder<Block, Block> THIN_BONE = registerBlockAndItem("thin_bone", () -> new ThinBoneBlock());
    public static final DeferredHolder<Block, Block> BONE_NODULE = registerBlockAndItem("bone_nodule", () -> new BoneNoduleBlock());
    public static final DeferredHolder<Block, Block> BONE_RIBS = registerBlockAndItem("bone_ribs", () -> new BoneRibsBlock());
    public static final DeferredHolder<Block, Block> BALEEN_BONE = registerBlockAndItem("baleen_bone", () -> new BaleenBoneBlock());
    public static final DeferredHolder<Block, Block> SMOOTH_BONE = registerBlockAndItem("smooth_bone", () -> new Block(withId(SMOOTH_BONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_BONE_STAIRS = registerBlockAndItem("smooth_bone_stairs", () -> new StairBlock(SMOOTH_BONE.get().defaultBlockState(), withId(SMOOTH_BONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_BONE_SLAB = registerBlockAndItem("smooth_bone_slab", () -> new SlabBlock(withId(SMOOTH_BONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_BONE_WALL = registerBlockAndItem("smooth_bone_wall", () -> new WallBlock(withId(SMOOTH_BONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> BONE_WORMS = registerBlockAndItem("bone_worms", () -> new BoneWormsBlock());
    public static final DeferredHolder<Block, Block> PING_PONG_SPONGE = registerBlockAndItem("ping_pong_sponge", () -> new PingPongSpongeBlock());
    public static final DeferredHolder<Block, Block> DUSK_ANEMONE = registerBlockAndItem("dusk_anemone", () -> new OceanFloraBlock());
    public static final DeferredHolder<Block, Block> TWILIGHT_ANEMONE = registerBlockAndItem("twilight_anemone", () -> new OceanFloraBlock());
    public static final DeferredHolder<Block, Block> MIDNIGHT_ANEMONE = registerBlockAndItem("midnight_anemone", () -> new OceanFloraBlock());
    public static final DeferredHolder<Block, Block> MUSSEL = registerBlockAndItem("mussel", () -> new MusselBlock());
    public static final DeferredHolder<Block, Block> BLOCK_OF_PEARL = registerBlockAndItem("block_of_pearl", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(3.5F).sound(BlockSoundSets.AMETHYST_BLOCK)));
    public static final DeferredHolder<Block, Block> BIOLUMINESCENT_TORCH = register("bioluminescent_torch", () -> new BioluminescentTorch());
    public static final DeferredHolder<Block, Block> BIOLUMINESCENT_WALL_TORCH = register("bioluminescent_wall_torch", () -> new BioluminescentWallTorch());
    public static final DeferredHolder<Block, Block> DRAIN = registerBlockAndItem("drain", () -> new DrainBlock());
    public static final DeferredHolder<Block, Block> DEPTH_GLASS = registerBlockAndItem("depth_glass", () -> new DepthGlassBlock());
    public static final DeferredHolder<Block, Block> COPPER_VALVE = registerBlockAndItem("copper_valve", () -> new CopperValveBlock(), 3);
    public static final DeferredHolder<Block, Block> ENIGMATIC_ENGINE = registerBlockAndItem("enigmatic_engine", () -> new EnigmaticEngineBlock(), 6);
    public static final DeferredHolder<Block, Block> GUANO_BLOCK = registerBlockAndItem("guano_block", () -> new GuanoBlock());
    public static final DeferredHolder<Block, Block> GUANO_LAYER = registerBlockAndItem("guano_layer", () -> new GuanoLayerBlock());
    public static final DeferredHolder<Block, Block> GUANOSTONE = registerBlockAndItem("guanostone", () -> new Block(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_STAIRS = registerBlockAndItem("guanostone_stairs", () -> new StairBlock(GUANOSTONE.get().defaultBlockState(), withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_SLAB = registerBlockAndItem("guanostone_slab", () -> new SlabBlock(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_WALL = registerBlockAndItem("guanostone_wall", () -> new WallBlock(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_BRICKS = registerBlockAndItem("guanostone_bricks", () -> new Block(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_BRICK_STAIRS = registerBlockAndItem("guanostone_brick_stairs", () -> new StairBlock(GUANOSTONE_BRICKS.get().defaultBlockState(), withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_BRICK_SLAB = registerBlockAndItem("guanostone_brick_slab", () -> new SlabBlock(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_BRICK_WALL = registerBlockAndItem("guanostone_brick_wall", () -> new WallBlock(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_CHISELED = registerBlockAndItem("guanostone_chiseled", () -> new Block(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_TILES = registerBlockAndItem("guanostone_tiles", () -> new Block(withId(GUANOSTONE_PROPERTIES)));
    public static final DeferredHolder<Block, Block> GUANOSTONE_REDSTONE_ORE = registerBlockAndItem("guanostone_redstone_ore", () -> new RedStoneOreBlock(UniformInt.of(1, 5), BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_ORE).setId(registeringId).sound(BlockSoundSets.BASALT)));
    public static final DeferredHolder<Block, Block> COPROLITH = registerBlockAndItem("coprolith", () -> new Block(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> COPROLITH_STAIRS = registerBlockAndItem("coprolith_stairs", () -> new StairBlock(COPROLITH.get().defaultBlockState(), withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> COPROLITH_SLAB = registerBlockAndItem("coprolith_slab", () -> new SlabBlock(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> COPROLITH_WALL = registerBlockAndItem("coprolith_wall", () -> new WallBlock(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_COPROLITH = registerBlockAndItem("smooth_coprolith", () -> new Block(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_COPROLITH_STAIRS = registerBlockAndItem("smooth_coprolith_stairs", () -> new StairBlock(SMOOTH_COPROLITH.get().defaultBlockState(), withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_COPROLITH_SLAB = registerBlockAndItem("smooth_coprolith_slab", () -> new SlabBlock(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> SMOOTH_COPROLITH_WALL = registerBlockAndItem("smooth_coprolith_wall", () -> new WallBlock(withId(COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> COPROLITH_COAL_ORE = registerBlockAndItem("coprolith_coal_ore", () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_ORE).setId(registeringId).sound(BlockSoundSets.CALCITE)));
    public static final DeferredHolder<Block, Block> POROUS_COPROLITH = registerBlockAndItem("porous_coprolith", () -> new Block(withId(POROUS_COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> PEERING_COPROLITH = registerBlockAndItem("peering_coprolith", () -> new Block(withId(PEERING_COPROLITH_PROPERTIES)));
    public static final DeferredHolder<Block, Block> FORSAKEN_IDOL = registerBlockAndItem("forsaken_idol", () -> new ForsakenIdolBlock());
    public static final DeferredHolder<Block, Block> THORNWOOD_LOG = registerBlockAndItem("thornwood_log", () -> new StrippableLogBlock(withId(THORNWOOD_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_BRANCH = registerBlockAndItem("thornwood_branch", () -> new ThornwoodBranchBlock());
    public static final DeferredHolder<Block, Block> POTTED_THORNWOOD_BRANCH = register("potted_thornwood_branch", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, THORNWOOD_BRANCH, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> THORNWOOD_WOOD = registerBlockAndItem("thornwood_wood", () -> new StrippableLogBlock(withId(THORNWOOD_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> STRIPPED_THORNWOOD_LOG = registerBlockAndItem("stripped_thornwood_log", () -> new RotatedPillarBlock(withId(THORNWOOD_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> STRIPPED_THORNWOOD_WOOD = registerBlockAndItem("stripped_thornwood_wood", () -> new RotatedPillarBlock(withId(THORNWOOD_LOG_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_PLANKS = registerBlockAndItem("thornwood_planks", () -> new Block(withId(THORNWOOD_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_PLANKS_STAIRS = registerBlockAndItem("thornwood_stairs", () -> new StairBlock(THORNWOOD_PLANKS.get().defaultBlockState(), withId(THORNWOOD_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_PLANKS_SLAB = registerBlockAndItem("thornwood_slab", () -> new SlabBlock(withId(THORNWOOD_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_PLANKS_FENCE = registerBlockAndItem("thornwood_fence", () -> new FenceBlock(withId(THORNWOOD_PLANKS_PROPERTIES)));
    public static final DeferredHolder<Block, Block> THORNWOOD_SIGN = register("thornwood_sign", () -> new StandingSignBlock(THORNWOOD_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_GRAY).noCollision().strength(1.0F).sound(BlockSoundSets.WOOD)));
    public static final DeferredHolder<Block, Block> THORNWOOD_WALL_SIGN = register("thornwood_wall_sign", () -> new WallSignBlock(THORNWOOD_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_GRAY).noCollision().strength(1.0F).sound(BlockSoundSets.WOOD).overrideDescription(THORNWOOD_SIGN.get().getDescriptionId())));
    public static final DeferredHolder<Block, Block> THORNWOOD_HANGING_SIGN = register("thornwood_hanging_sign", () -> new CeilingHangingSignBlock(THORNWOOD_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0F)));
    public static final DeferredHolder<Block, Block> THORNWOOD_WALL_HANGING_SIGN = register("thornwood_wall_hanging_sign", () -> new WallHangingSignBlock(THORNWOOD_WOOD_TYPE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0F).overrideLootTable(THORNWOOD_HANGING_SIGN.get().getLootTable()).overrideDescription(THORNWOOD_HANGING_SIGN.get().getDescriptionId())));
    public static final DeferredHolder<Block, Block> THORNWOOD_PRESSURE_PLATE = registerBlockAndItem("thornwood_pressure_plate", () -> new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, BlockBehaviour.Properties.ofFullCopy(THORNWOOD_PLANKS.get()).setId(registeringId).noCollision().strength(0.5F).sound(BlockSoundSets.WOOD)));
    public static final DeferredHolder<Block, Block> THORNWOOD_TRAPDOOR = registerBlockAndItem("thornwood_trapdoor", () -> new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_GRAY).strength(3.0F).sound(BlockSoundSets.WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> THORNWOOD_BUTTON = registerBlockAndItem("thornwood_button", () -> new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, BlockBehaviour.Properties.ofFullCopy(THORNWOOD_PLANKS.get()).setId(registeringId).noCollision().strength(0.5F).sound(BlockSoundSets.WOOD)));
    public static final DeferredHolder<Block, Block> THORNWOOD_FENCE_GATE = registerBlockAndItem("thornwood_fence_gate", () -> new FenceGateBlock(BlockBehaviour.Properties.ofFullCopy(THORNWOOD_PLANKS.get()).setId(registeringId).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).forceSolidOn(), SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN));
    public static final DeferredHolder<Block, Block> THORNWOOD_DOOR = register("thornwood_door", () -> new DoorBlock(BlockSetType.DEFAULT_WOOD, BlockBehaviour.Properties.ofFullCopy(THORNWOOD_PLANKS.get()).setId(registeringId).strength(3.0F).sound(BlockSoundSets.WOOD).noOcclusion()));
    public static final DeferredHolder<Block, Block> THORNWOOD_SAPLING = registerBlockAndItem("thornwood_sapling", () -> new CaveSaplingBlock(ThornwoodGrower.GROWER, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.GRASS).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS), true));
    public static final DeferredHolder<Block, Block> POTTED_THORNWOOD_SAPLING = register("potted_thornwood_sapling", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, THORNWOOD_SAPLING, BlockBehaviour.Properties.of().setId(registeringId).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> MOTH_BALL = registerBlockAndItem("moth_ball", () -> new MothBallBlock());
    public static final DeferredHolder<Block, Block> BEHOLDER = registerBlockAndItem("beholder", () -> new BeholderBlock(), 3);
    public static final DeferredHolder<Block, Block> BLOCK_OF_CHOCOLATE = registerBlockAndItemEdible("block_of_chocolate", () -> new ChocolateBlock(withId(CHOCOLATE_PROPERTIES)), ACFoods.BLOCK_OF_CHOCOLATE);
    public static final DeferredHolder<Block, Block> BLOCK_OF_POLISHED_CHOCOLATE = registerBlockAndItemEdible("block_of_polished_chocolate", () -> new Block(withId(CHOCOLATE_PROPERTIES)), ACFoods.BLOCK_OF_CHOCOLATE);
    public static final DeferredHolder<Block, Block> BLOCK_OF_CHISELED_CHOCOLATE = registerBlockAndItemEdible("block_of_chiseled_chocolate", () -> new Block(withId(CHOCOLATE_PROPERTIES)), ACFoods.BLOCK_OF_CHOCOLATE);
    public static final DeferredHolder<Block, Block> BLOCK_OF_FROSTED_CHOCOLATE = registerBlockAndItemEdible("block_of_frosted_chocolate", () -> new FrostedChocolateBlock(), ACFoods.BLOCK_OF_CHOCOLATE);
    public static final DeferredHolder<Block, Block> BLOCK_OF_FROSTING = registerBlockAndItemEdible("block_of_frosting", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_PINK).strength(1.0F, 1.0F).sound(ACSoundTypes.SQUISHY_CANDY).instrument(NoteBlockInstrument.BASEDRUM)), ACFoods.BLOCK_OF_FROSTING);
    public static final DeferredHolder<Block, Block> BLOCK_OF_VANILLA_FROSTING = registerBlockAndItemEdible("block_of_vanilla_frosting", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.TERRACOTTA_WHITE).strength(1.0F, 1.0F).sound(ACSoundTypes.SQUISHY_CANDY).instrument(NoteBlockInstrument.BASEDRUM)), ACFoods.BLOCK_OF_FROSTING);
    public static final DeferredHolder<Block, Block> BLOCK_OF_CHOCOLATE_FROSTING = registerBlockAndItemEdible("block_of_chocolate_frosting", () -> new Block(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(ACSoundTypes.SQUISHY_CANDY).instrument(NoteBlockInstrument.BASEDRUM)), ACFoods.BLOCK_OF_FROSTING);
    public static final DeferredHolder<Block, Block> SWEET_PUFF = registerBlockAndItemEdible("sweet_puff", () -> new CavePlantBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_PINK).instabreak().offsetType(BlockBehaviour.OffsetType.XYZ).sound(BlockSoundSets.GRASS).noOcclusion().noCollision().replaceable(), true), ACFoods.SWEET_PUFF);
    public static final DeferredHolder<Block, Block> CAKE_LAYER = registerBlockAndItemEdible("cake_layer", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.DIRT).strength(1.5F, 1.0F).sound(ACSoundTypes.SOFT_CANDY).instrument(NoteBlockInstrument.BASEDRUM)), ACFoods.CAKE_LAYER);
    public static final DeferredHolder<Block, Block> DOUGH_BLOCK = registerBlockAndItemEdible("dough_block", () -> new Block(withId(DOUGH_PROPERTIES)), ACFoods.DOUGH);
    public static final DeferredHolder<Block, Block> COOKIE_BLOCK = registerBlockAndItemEdible("cookie_block", () -> new Block(withId(COOKIE_PROPERTIES)), ACFoods.COOKIE);
    public static final DeferredHolder<Block, Block> WAFER_COOKIE_BLOCK = registerBlockAndItemEdible("wafer_cookie_block", () -> new Block(withId(COOKIE_PROPERTIES)), ACFoods.COOKIE);
    public static final DeferredHolder<Block, Block> WAFER_COOKIE_STAIRS = registerBlockAndItemEdible("wafer_cookie_stairs", () -> new StairBlock(WAFER_COOKIE_BLOCK.get().defaultBlockState(), withId(COOKIE_PROPERTIES)), ACFoods.COOKIE_HALF);
    public static final DeferredHolder<Block, Block> WAFER_COOKIE_SLAB = registerBlockAndItemEdible("wafer_cookie_slab", () -> new SlabBlock(withId(COOKIE_PROPERTIES)), ACFoods.COOKIE_HALF);
    public static final DeferredHolder<Block, Block> WAFER_COOKIE_WALL = registerBlockAndItemEdible("wafer_cookie_wall", () -> new WallBlock(withId(COOKIE_PROPERTIES)), ACFoods.COOKIE_HALF);
    public static final DeferredHolder<Block, Block> LICOROOT = registerBlockAndItemEdible("licoroot", () -> new RotatedPillarBlock(withId(LICOROOT_PROPERTIES)), ACFoods.LICOROOT);
    public static final DeferredHolder<Block, Block> LICOROOT_VINE = registerBlockAndItemEdible("licoroot_vine", () -> new LicorootVineBlock(), ACFoods.LICOROOT_VINE);
    public static final DeferredHolder<Block, Block> LICOROOT_SPROUT = registerBlockAndItemEdible("licoroot_sprout", () -> new CaveSaplingBlock(LicorootGrower.GROWER, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_BLACK).instabreak().offsetType(BlockBehaviour.OffsetType.XZ).sound(BlockSoundSets.GRASS).noOcclusion().noCollision().replaceable(), false), ACFoods.LICOROOT_VINE);
    public static final DeferredHolder<Block, Block> SMALL_PEPPERMINT = registerBlockAndItemEdible("small_peppermint", () -> new PeppermintBlock(2.0D, 6.0D), ACFoods.SMALL_PEPPERMINT);
    public static final DeferredHolder<Block, Block> LARGE_PEPPERMINT = registerBlockAndItemEdible("large_peppermint", () -> new PeppermintBlock(0.0D, 8.0D), ACFoods.LARGE_PEPPERMINT);
    public static final DeferredHolder<Block, Block> VANILLA_ICE_CREAM = registerBlockAndItemEdible("vanilla_ice_cream", () -> new IceCreamBlock(0), ACFoods.VANILLA_ICE_CREAM);
    public static final DeferredHolder<Block, Block> CHOCOLATE_ICE_CREAM = registerBlockAndItemEdible("chocolate_ice_cream", () -> new IceCreamBlock(1), ACFoods.CHOCOLATE_ICE_CREAM);
    public static final DeferredHolder<Block, Block> SWEETBERRY_ICE_CREAM = registerBlockAndItemEdible("sweetberry_ice_cream", () -> new IceCreamBlock(2), ACFoods.SWEETBERRY_ICE_CREAM);
    public static final DeferredHolder<Block, Block> SPRINKLES = registerBlockAndItemEdible("sprinkles", () -> new SprinklesBlock(), ACFoods.SPRINKLES);
    public static final DeferredHolder<Block, Block> GIANT_SWEETBERRY = registerBlockAndItemEdible("giant_sweetberry", () -> new GiantSweetberryBlock(), ACFoods.GIANT_SWEETBERRY);
    public static final DeferredHolder<Block, Block> CANDY_CANE = registerBlockAndItemEdible("candy_cane", () -> new SmallCandyCaneBlock(), ACFoods.CANDY_CANE);
    public static final DeferredHolder<Block, Block> CANDY_CANE_BLOCK = registerBlockAndItemEdible("candy_cane_block", () -> new CandyCaneBlock(), ACFoods.CANDY_CANE);
    public static final DeferredHolder<Block, Block> CHISELED_CANDY_CANE_BLOCK = registerBlockAndItemEdible("chiseled_candy_cane_block", () -> new CandyCaneBlock(), ACFoods.CANDY_CANE);
    public static final DeferredHolder<Block, Block> STRIPPED_CANDY_CANE_BLOCK = registerBlockAndItemEdible("stripped_candy_cane_block", () -> new CandyCaneBlock(), ACFoods.CANDY_CANE);
    public static final DeferredHolder<Block, Block> CANDY_CANE_POLE = registerBlockAndItemEdible("candy_cane_pole", () -> new CandyCanePoleBlock(), ACFoods.CANDY_CANE_POLE);
    public static final DeferredHolder<Block, Block> STRIPPED_CANDY_CANE_POLE = registerBlockAndItemEdible("stripped_candy_cane_pole", () -> new CandyCanePoleBlock(), ACFoods.CANDY_CANE_POLE);
    public static final DeferredHolder<Block, Block> LOLLIPOP_BUNCH = registerBlockAndItemEdible("lollipop_bunch", () -> new CavePlantBlock(BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_ORANGE).instabreak().offsetType(BlockBehaviour.OffsetType.XZ).sound(BlockSoundSets.STONE).noOcclusion().noCollision(), true), ACFoods.LOLLIPOP_BUNCH);
    public static final DeferredHolder<Block, Block> FROSTMINT = registerBlockAndItemEdible("frostmint", () -> new FrostmintBlock(), ACFoods.FROSTMINT);
    public static final DeferredHolder<Block, Block> SUGAR_GLASS = registerBlockAndItemEdible("sugar_glass", () -> new SugarGlassBlock(), ACFoods.SUGAR_GLASS);
    public static final DeferredHolder<Block, Block> PURPLE_SODA = register("purple_soda", () -> new PurpleSodaBlock(ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE, BlockBehaviour.Properties.of().setId(registeringId).mapColor(MapColor.COLOR_PURPLE).noCollision().strength(100.0F).emissiveRendering(state -> false).noLootTable().replaceable().liquid().pushReaction(PushReaction.POPPED)));
    public static final DeferredHolder<Block, Block> SUNDROP = registerBlockAndItemEdible("sundrop", () -> new SundropBlock(), ACFoods.SUNDROP);
    public static final DeferredHolder<Block, Block> GUMMY_RING_RED = registerBlockAndItemEdible("gummy_ring_red", () -> new GummyRingBlock(), ACFoods.GUMMY_RING);
    public static final DeferredHolder<Block, Block> GUMMY_RING_GREEN = registerBlockAndItemEdible("gummy_ring_green", () -> new GummyRingBlock(), ACFoods.GUMMY_RING);
    public static final DeferredHolder<Block, Block> GUMMY_RING_YELLOW = registerBlockAndItemEdible("gummy_ring_yellow", () -> new GummyRingBlock(), ACFoods.GUMMY_RING);
    public static final DeferredHolder<Block, Block> GUMMY_RING_BLUE = registerBlockAndItemEdible("gummy_ring_blue", () -> new GummyRingBlock(), ACFoods.GUMMY_RING);
    public static final DeferredHolder<Block, Block> GUMMY_RING_PINK = registerBlockAndItemEdible("gummy_ring_pink", () -> new GummyRingBlock(), ACFoods.GUMMY_RING);
    public static final DeferredHolder<Block, Block> GOBTHUMPER = registerBlockAndItem("gobthumper", () -> new GobthumperBlock(), 3);
    public static final DeferredHolder<Block, Block> CONVERSION_CRUCIBLE = registerBlockAndItem("conversion_crucible", () -> new ConversionCrucibleBlock(), 6);
    public static final DeferredHolder<Block, Block> WHITE_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_white", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> ORANGE_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_orange", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> MAGENTA_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_magenta", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> LIGHT_BLUE_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_light_blue", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> YELLOW_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_yellow", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> LIME_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_lime", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> PINK_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_pink", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> GRAY_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_gray", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> LIGHT_GRAY_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_light_gray", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> CYAN_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_cyan", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> PURPLE_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_purple", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> BLUE_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_blue", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> BROWN_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_brown", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> GREEN_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_green", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> RED_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_red", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> BLACK_ROCK_CANDY = registerBlockAndItemEdible("rock_candy_black", () -> new Block(withId(ROCK_CANDY_PROPERTIES)), ACFoods.ROCK_CANDY);
    public static final DeferredHolder<Block, Block> GINGERBREAD_BLOCK = registerBlockAndItemEdible("gingerbread_block", () -> new Block(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD);
    public static final DeferredHolder<Block, Block> GINGERBREAD_STAIRS = registerBlockAndItemEdible("gingerbread_stairs", () -> new StairBlock(GINGERBREAD_BLOCK.get().defaultBlockState(), withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_SLAB = registerBlockAndItemEdible("gingerbread_slab", () -> new SlabBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_WALL = registerBlockAndItemEdible("gingerbread_wall", () -> new WallBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_DOOR = registerBlockAndItemEdible("gingerbread_door", () -> new GingerbreadDoorBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBARREL = registerBlockAndItemEdible("gingerbarrel", () -> new GingerbarrelBlock(), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_BLOCK = registerBlockAndItemEdible("frosted_gingerbread_block", () -> new Block(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_STAIRS = registerBlockAndItemEdible("frosted_gingerbread_stairs", () -> new StairBlock(GINGERBREAD_BLOCK.get().defaultBlockState(), withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_SLAB = registerBlockAndItemEdible("frosted_gingerbread_slab", () -> new SlabBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_WALL = registerBlockAndItemEdible("frosted_gingerbread_wall", () -> new WallBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_DOOR = registerBlockAndItemEdible("frosted_gingerbread_door", () -> new GingerbreadDoorBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_BRICKS = registerBlockAndItemEdible("gingerbread_bricks", () -> new Block(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD);
    public static final DeferredHolder<Block, Block> GINGERBREAD_BRICK_STAIRS = registerBlockAndItemEdible("gingerbread_brick_stairs", () -> new StairBlock(GINGERBREAD_BRICKS.get().defaultBlockState(), withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_BRICK_SLAB = registerBlockAndItemEdible("gingerbread_brick_slab", () -> new SlabBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> GINGERBREAD_BRICK_WALL = registerBlockAndItemEdible("gingerbread_brick_wall", () -> new WallBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_BRICKS = registerBlockAndItemEdible("frosted_gingerbread_bricks", () -> new Block(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_BRICK_STAIRS = registerBlockAndItemEdible("frosted_gingerbread_brick_stairs", () -> new StairBlock(GINGERBREAD_BRICKS.get().defaultBlockState(), withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_BRICK_SLAB = registerBlockAndItemEdible("frosted_gingerbread_brick_slab", () -> new SlabBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> FROSTED_GINGERBREAD_BRICK_WALL = registerBlockAndItemEdible("frosted_gingerbread_brick_wall", () -> new WallBlock(withId(GINGERBREAD_PROPERTIES)), ACFoods.GINGERBREAD_HALF);
    public static final DeferredHolder<Block, Block> CONFECTION_OVEN = registerBlockAndItem("confection_oven", () -> new ConfectionOvenBlock());

    private static DeferredHolder<Block, Block> registerBlockAndItem(String name, Supplier<Block> block) {
        return registerBlockAndItem(name, block, 0);
    }

    private static DeferredHolder<Block, Block> registerBlockAndItem(String name, Supplier<Block> block, int itemType) {
        DeferredHolder<Block, Block> blockObj = register(name, block);
        ACItemRegistry.DEF_REG.register(name, getBlockSupplier(itemType, blockObj));
        return blockObj;
    }

    private static DeferredHolder<Block, Block> registerBlockAndItemEdible(String name, Supplier<Block> block, FoodProperties foodProperties) {
        DeferredHolder<Block, Block> blockObj = register(name, block);
        ACItemRegistry.DEF_REG.register(name, () -> new BlockItemWithSupplier(blockObj, itemProperties(blockObj).food(foodProperties)));
        return blockObj;
    }

    private static Supplier<? extends BlockItemWithSupplier> getBlockSupplier(int itemType, DeferredHolder<Block, Block> blockObj) {
        switch (itemType) {
            default:
                return () -> new BlockItemWithSupplier(blockObj, itemProperties(blockObj));
            case 1:
                return () -> new BlockItemWithSupplierLore(blockObj, itemProperties(blockObj));
            case 2:
                return () -> new BlockItemWithScaffolding(blockObj, itemProperties(blockObj));
            case 3:
                return () -> new BlockItemWithISTER(blockObj, itemProperties(blockObj));
            case 4:
                return () -> new RadioactiveBlockItem(blockObj, itemProperties(blockObj), 0.001F);
            case 5:
                return () -> new RadioactiveOnDestroyedBlockItem(blockObj, itemProperties(blockObj), 0.01F);
            case 6:
                return () -> new BlockItemWithSupplier(blockObj, itemProperties(blockObj).rarity(Rarity.UNCOMMON));
            case 7:
                return () -> new BlockItemWithSupplier(blockObj, itemProperties(blockObj).rarity(Rarity.UNCOMMON).fireResistant());
            case 8:
                return () -> new BlockItemWithSupplier(blockObj, itemProperties(blockObj).rarity(Rarity.UNCOMMON).fireResistant().rarity(ACItemRegistry.getRarityNuclear()));
            case 9:
                return () -> new BlockItemWithISTER(blockObj, itemProperties(blockObj).rarity(Rarity.UNCOMMON));
        }
    }


    public static void setup() {
        // the loader now links each potted block to the empty pot by itself
    }
}
