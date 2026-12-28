package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.server.misc.ACPotPatternRegistry;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.*;
import com.github.alexmodguy.alexscaves.server.entity.util.AlexsCavesBoat;
import com.github.alexmodguy.alexscaves.server.entity.util.GummyColors;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexmodguy.alexscaves.lib.server.block.LecternBooks;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.entity.Mob;

public class ACItemRegistry {
    private static Map<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> creativeTabSpawnEggMap = new LinkedHashMap<>();
    
    // Custom item rarities - uses NeoForge extensible enum system
    // Defined in ACRarityEnumParams and registered via META-INF/enumextensions.json
    // Use lazy initialization via getter methods to ensure enum extensions are applied first
    private static Rarity RARITY_DEMONIC_CACHE = null;
    private static Rarity RARITY_NUCLEAR_CACHE = null;
    private static Rarity RARITY_SWEET_CACHE = null;
    private static Rarity RARITY_RAINBOW_CACHE = null;
    
    public static Rarity getRarityDemonic() {
        if (RARITY_DEMONIC_CACHE == null) {
            RARITY_DEMONIC_CACHE = Rarity.valueOf("ALEXSCAVES_DEMONIC");
        }
        return RARITY_DEMONIC_CACHE;
    }
    
    public static Rarity getRarityNuclear() {
        if (RARITY_NUCLEAR_CACHE == null) {
            RARITY_NUCLEAR_CACHE = Rarity.valueOf("ALEXSCAVES_NUCLEAR");
        }
        return RARITY_NUCLEAR_CACHE;
    }
    
    public static Rarity getRaritySweet() {
        if (RARITY_SWEET_CACHE == null) {
            RARITY_SWEET_CACHE = Rarity.valueOf("ALEXSCAVES_SWEET");
        }
        return RARITY_SWEET_CACHE;
    }
    
    public static Rarity getRarityRainbow() {
        if (RARITY_RAINBOW_CACHE == null) {
            RARITY_RAINBOW_CACHE = Rarity.valueOf("ALEXSCAVES_RAINBOW");
        }
        return RARITY_RAINBOW_CACHE;
    }
    
    public static final ACArmorMaterial PRIMORDIAL_ARMOR_MATERIAL = new ACArmorMaterial("primordial", 20, new int[]{3, 4, 3, 2}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0F);
    public static final ACArmorMaterial HAZMAT_SUIT_ARMOR_MATERIAL = new ACArmorMaterial("hazmat_suit", 20, new int[]{2, 4, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_IRON, 0.5F);
    public static final ACArmorMaterial DIVING_SUIT_ARMOR_MATERIAL = new ACArmorMaterial("diving_suit", 20, new int[]{2, 6, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_IRON, 0.0F);
    public static final ACArmorMaterial DARKNESS_ARMOR_MATERIAL = new ACArmorMaterial("darkness", 15, new int[]{4, 5, 1, 1}, 40, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F);
    public static final ACArmorMaterial RAINBOUNCE_ARMOR_MATERIAL = new ACArmorMaterial("rainbounce", 6, new int[]{2, 2, 1, 2}, 40, SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F);
    public static final ACArmorMaterial GINGERBREAD_ARMOR_MATERIAL = new ACArmorMaterial("gingerbread", 10, new int[]{2, 4, 5, 2}, 25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F);
    public static final DeferredRegister.Items DEF_REG = DeferredRegister.createItems(AlexsCaves.MODID);
    public static final DeferredHolder<Item, Item> ADVANCEMENT_TAB_ICON = DEF_REG.registerItem("advancement_tab_icon", p -> new Item(p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> CAVE_TABLET = DEF_REG.registerItem("cave_tablet", p -> new CaveInfoItem(p, true));
    public static final DeferredHolder<Item, Item> CAVE_CODEX = DEF_REG.registerItem("cave_codex", p -> new CaveInfoItem(p, false));
    public static final DeferredHolder<Item, Item> CAVE_BOOK = DEF_REG.registerItem("cave_book", p -> new CaveBookItem(p));
    public static final DeferredHolder<Item, Item> CAVE_MAP = DEF_REG.registerItem("cave_map", p -> new CaveMapItem(p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> CAVE_MAP_SPRITE = DEF_REG.registerItem("cave_map_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> CAVE_MAP_LOADING_SPRITE = DEF_REG.registerItem("cave_map_loading", p -> new Item(p));
    public static final DeferredHolder<Item, Item> CAVE_MAP_FILLED_SPRITE = DEF_REG.registerItem("cave_map_filled", p -> new Item(p));
    public static final DeferredHolder<Item, Item> RAW_SCARLET_NEODYMIUM = DEF_REG.registerItem("raw_scarlet_neodymium", p -> new Item(p));
    public static final DeferredHolder<Item, Item> RAW_AZURE_NEODYMIUM = DEF_REG.registerItem("raw_azure_neodymium", p -> new Item(p));
    public static final DeferredHolder<Item, Item> SCARLET_NEODYMIUM_INGOT = DEF_REG.registerItem("scarlet_neodymium_ingot", p -> new Item(p));
    public static final DeferredHolder<Item, Item> AZURE_NEODYMIUM_INGOT = DEF_REG.registerItem("azure_neodymium_ingot", p -> new Item(p));
    public static final DeferredHolder<Item, Item> TELECORE = DEF_REG.registerItem("telecore", p -> new Item(p));
    public static final DeferredHolder<Item, Item> NOTOR_COMPONENT = DEF_REG.registerItem("notor_gizmo", p -> new Item(p));
    public static final DeferredHolder<Item, Item> HEAVYWEIGHT = DEF_REG.registerItem("heavyweight", p -> new Item(p));
    public static final DeferredHolder<Item, Item> FERROUSLIME_BALL = DEF_REG.registerItem("ferrouslime_ball", p -> new Item(p));
    public static final DeferredHolder<Item, Item> QUARRY_SMASHER = DEF_REG.registerItem("quarry_smasher", p -> new QuarrySmasherItem(p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> HOLOCODER = DEF_REG.registerItem("holocoder", p -> new HolocoderItem(p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEEKING_ARROW = DEF_REG.registerItem("seeking_arrow", p -> new SeekingArrowItem(p));
    public static final DeferredHolder<Item, Item> GALENA_GAUNTLET = DEF_REG.registerItem("galena_gauntlet", p -> new GalenaGauntletItem(p));
    public static final DeferredHolder<Item, Item> RESISTOR_SHIELD = DEF_REG.registerItem("resistor_shield", p -> new ResistorShieldItem(p));
    public static final DeferredHolder<Item, Item> POLARITY_ARMOR_TRIM_SMITHING_TEMPLATE = DEF_REG.registerItem("polarity_armor_trim_smithing_template", p -> SmithingTemplateItem.createArmorTrimTemplate(p));
    public static final DeferredHolder<Item, Item> PEWEN_DOOR = DEF_REG.registerItem("pewen_door", p -> new DoubleHighBlockItem(ACBlockRegistry.PEWEN_DOOR.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_SIGN = DEF_REG.registerItem("pewen_sign", p -> new StandingAndWallBlockItem(ACBlockRegistry.PEWEN_SIGN.get(), ACBlockRegistry.PEWEN_WALL_SIGN.get(), Direction.DOWN, p.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_HANGING_SIGN = DEF_REG.registerItem("pewen_hanging_sign", p -> new HangingSignItem(ACBlockRegistry.PEWEN_HANGING_SIGN.get(), ACBlockRegistry.PEWEN_WALL_HANGING_SIGN.get(), p.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> PEWEN_BOAT = DEF_REG.registerItem("pewen_boat", p -> new CaveBoatItem(false, AlexsCavesBoat.Type.PEWEN, p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> PEWEN_CHEST_BOAT = DEF_REG.registerItem("pewen_chest_boat", p -> new CaveBoatItem(true, AlexsCavesBoat.Type.PEWEN, p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRILOCARIS_BUCKET = DEF_REG.registerItem("trilocaris_bucket", p -> new ModFishBucketItem(ACEntityRegistry.TRILOCARIS, () -> Fluids.WATER, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRILOCARIS_TAIL = DEF_REG.registerItem("trilocaris_tail", p -> new Item(ACFoods.apply(p, ACFoods.TRILOCARIS_TAIL)));
    public static final DeferredHolder<Item, Item> COOKED_TRILOCARIS_TAIL = DEF_REG.registerItem("cooked_trilocaris_tail", p -> new Item(ACFoods.apply(p, ACFoods.TRILOCARIS_TAIL_COOKED)));
    public static final DeferredHolder<Item, Item> PINE_NUTS = DEF_REG.registerItem("pine_nuts", p -> new Item(ACFoods.apply(p, ACFoods.PINE_NUTS)));
    public static final DeferredHolder<Item, Item> PEWEN_SAP = DEF_REG.registerItem("pewen_sap", p -> new Item(p));
    public static final DeferredHolder<Item, Item> AMBER_CURIOSITY = DEF_REG.registerItem("amber_curiosity", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DINOSAUR_NUGGET = DEF_REG.registerItem("dinosaur_nugget", p -> new Item(ACFoods.apply(p, ACFoods.DINOSAUR_NUGGETS)));
    public static final DeferredHolder<Item, Item> SERENE_SALAD = DEF_REG.registerItem("serene_salad", p -> new PrehistoricMixtureItem(ACFoods.apply(p.stacksTo(1), ACFoods.SERENE_SALAD)));
    public static final DeferredHolder<Item, Item> SEETHING_STEW = DEF_REG.registerItem("seething_stew", p -> new PrehistoricMixtureItem(ACFoods.apply(p.stacksTo(1), ACFoods.SEETHING_STEW)));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_SOUP = DEF_REG.registerItem("primordial_soup", p -> new PrehistoricMixtureItem(ACFoods.apply(p.stacksTo(1), ACFoods.PRIMORDIAL_SOUP)));
    public static final DeferredHolder<Item, Item> TOUGH_HIDE = DEF_REG.registerItem("tough_hide", p -> new Item(p));
    public static final DeferredHolder<Item, Item> HEAVY_BONE = DEF_REG.registerItem("heavy_bone", p -> new Item(p.stacksTo(16)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_CLUB = DEF_REG.registerItem("primitive_club", p -> new PrimitiveClubItem(p.durability(120)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_CLUB_SPRITE = DEF_REG.registerItem("primitive_club_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_HELMET = DEF_REG.registerItem("primordial_helmet", p -> new PrimordialArmorItem(PRIMORDIAL_ARMOR_MATERIAL, ArmorType.HELMET, p));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_TUNIC = DEF_REG.registerItem("primordial_tunic", p -> new PrimordialArmorItem(PRIMORDIAL_ARMOR_MATERIAL, ArmorType.CHESTPLATE, p));
    public static final DeferredHolder<Item, Item> PRIMORDIAL_PANTS = DEF_REG.registerItem("primordial_pants", p -> new PrimordialArmorItem(PRIMORDIAL_ARMOR_MATERIAL, ArmorType.LEGGINGS, p));
    public static final DeferredHolder<Item, Item> LIMESTONE_SPEAR = DEF_REG.registerItem("limestone_spear", p -> new LimestoneSpearItem(p.stacksTo(16)));
    public static final DeferredHolder<Item, Item> LIMESTONE_SPEAR_SPRITE = DEF_REG.registerItem("limestone_spear_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> OMINOUS_CATALYST = DEF_REG.registerItem("ominous_catalyst", p -> new Item(p.rarity(Rarity.UNCOMMON).fireResistant()));
    public static final DeferredHolder<Item, Item> TECTONIC_SHARD = DEF_REG.registerItem("tectonic_shard", p -> new Item(p.rarity(getRarityDemonic()).fireResistant()));
    public static final DeferredHolder<Item, Item> EXTINCTION_SPEAR = DEF_REG.registerItem("extinction_spear", p -> new ExtinctionSpearItem(p.durability(1300).rarity(getRarityDemonic()).fireResistant()));
    public static final DeferredHolder<Item, Item> EXTINCTION_SPEAR_SPRITE = DEF_REG.registerItem("extinction_spear_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DINOSAUR_POTTERY_SHERD = DEF_REG.registerItem("dinosaur_pottery_sherd", p -> new Item(p.potPattern(ACPotPatternRegistry.DINOSAUR)));
    public static final DeferredHolder<Item, Item> FOOTPRINT_POTTERY_SHERD = DEF_REG.registerItem("footprint_pottery_sherd", p -> new Item(p.potPattern(ACPotPatternRegistry.FOOTPRINT)));
    public static final DeferredHolder<Item, Item> DINOSAUR_TRAIN = DEF_REG.registerItem("dinosaur_train", p -> new Item(p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> ACID_BUCKET = DEF_REG.registerItem("acid_bucket", p -> new BucketItem(ACFluidRegistry.ACID_FLUID_SOURCE.get(), p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> RADGILL_BUCKET = DEF_REG.registerItem("radgill_bucket", p -> new ModFishBucketItem(ACEntityRegistry.RADGILL, ACFluidRegistry.ACID_FLUID_SOURCE::get, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> RADGILL = DEF_REG.registerItem("radgill", p -> new Item(ACFoods.apply(p, ACFoods.RADGILL)));
    public static final DeferredHolder<Item, Item> COOKED_RADGILL = DEF_REG.registerItem("cooked_radgill", p -> new Item(ACFoods.apply(p, ACFoods.RADGILL_COOKED)));
    public static final DeferredHolder<Item, Item> URANIUM = DEF_REG.registerItem("uranium", p -> new RadioactiveItem(p, 0.001F));
    public static final DeferredHolder<Item, Item> URANIUM_SHARD = DEF_REG.registerItem("uranium_shard", p -> new RadioactiveItem(p, 0.001F));
    public static final DeferredHolder<Item, Item> SULFUR_DUST = DEF_REG.registerItem("sulfur_dust", p -> new Item(p));
    public static final DeferredHolder<Item, Item> RADON_BOTTLE = DEF_REG.registerItem("radon_bottle", p -> new Item(p.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));
    public static final DeferredHolder<Item, Item> CINDER_BRICK = DEF_REG.registerItem("cinder_brick", p -> new ThrownProjectileItem(p, player -> new CinderBrickEntity(player.level(), player), -20.0F, 0.65F, 0.9F));
    public static final DeferredHolder<Item, Item> SPELUNKIE = DEF_REG.registerItem("spelunkie", p -> new RadiationRemovingFoodItem(ACFoods.apply(p, ACFoods.SPELUNKIE)));
    public static final DeferredHolder<Item, Item> SLAM = DEF_REG.registerItem("slam", p -> new RadiationRemovingFoodItem(ACFoods.apply(p, ACFoods.SLAM)));
    public static final DeferredHolder<Item, Item> GREEN_SOYLENT = DEF_REG.registerItem("green_soylent", p -> new RadiationRemovingFoodItem(ACFoods.apply(p, ACFoods.SOYLENT_GREEN, ACFoods.drink(SoundEvents.HONEY_DRINK))));
    public static final DeferredHolder<Item, Item> TOXIC_PASTE = DEF_REG.registerItem("toxic_paste", p -> new Item(p));
    public static final DeferredHolder<Item, Item> POLYMER_PLATE = DEF_REG.registerItem("polymer_plate", p -> new Item(p));
    public static final DeferredHolder<Item, Item> HAZMAT_MASK = DEF_REG.registerItem("hazmat_mask", p -> new HazmatArmorItem(HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.HELMET, p));
    public static final DeferredHolder<Item, Item> HAZMAT_CHESTPLATE = DEF_REG.registerItem("hazmat_chestplate", p -> new HazmatArmorItem(HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.CHESTPLATE, p));
    public static final DeferredHolder<Item, Item> HAZMAT_LEGGINGS = DEF_REG.registerItem("hazmat_leggings", p -> new HazmatArmorItem(HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.LEGGINGS, p));
    public static final DeferredHolder<Item, Item> HAZMAT_BOOTS = DEF_REG.registerItem("hazmat_boots", p -> new HazmatArmorItem(HAZMAT_SUIT_ARMOR_MATERIAL, ArmorType.BOOTS, p));
    public static final DeferredHolder<Item, Item> FISSILE_CORE = DEF_REG.registerItem("fissile_core", p -> new RadioactiveItem(p.rarity(Rarity.UNCOMMON), 0.001F));
    public static final DeferredHolder<Item, Item> CHARRED_REMNANT = DEF_REG.registerItem("charred_remnant", p -> new RadioactiveItem(p, 0.0005F));
    public static final DeferredHolder<Item, Item> REMOTE_DETONATOR = DEF_REG.registerItem("remote_detonator", p -> new RemoteDetonatorItem(p));
    public static final DeferredHolder<Item, Item> RAYGUN = DEF_REG.registerItem("raygun", p -> new RaygunItem(p));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_FUSION_FRAGMENT = DEF_REG.registerItem("disc_fragment_fusion", p -> new DiscFragmentItem(p));
    // Music discs - in 1.21+, use jukeboxPlayable component in item properties
    // The jukebox songs are data-driven and defined in data/alexscaves/jukebox_song/
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_FUSION = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "fusion"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_FUSION = DEF_REG.registerItem("music_disc_fusion", p -> new Item(p.stacksTo(1).rarity(getRarityNuclear()).jukeboxPlayable(JUKEBOX_SONG_FUSION)));
    public static final DeferredHolder<Item, Item> LANTERNFISH_BUCKET = DEF_REG.registerItem("lanternfish_bucket", p -> new ModFishBucketItem(ACEntityRegistry.LANTERNFISH, () -> Fluids.WATER, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> LANTERNFISH = DEF_REG.registerItem("lanternfish", p -> new Item(ACFoods.apply(p, ACFoods.LANTERNFISH)));
    public static final DeferredHolder<Item, Item> COOKED_LANTERNFISH = DEF_REG.registerItem("cooked_lanternfish", p -> new Item(ACFoods.apply(p, ACFoods.LANTERNFISH_COOKED)));
    public static final DeferredHolder<Item, Item> TRIPODFISH_BUCKET = DEF_REG.registerItem("tripodfish_bucket", p -> new ModFishBucketItem(ACEntityRegistry.TRIPODFISH, () -> Fluids.WATER, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> TRIPODFISH = DEF_REG.registerItem("tripodfish", p -> new Item(ACFoods.apply(p, ACFoods.TRIPODFISH)));
    public static final DeferredHolder<Item, Item> COOKED_TRIPODFISH = DEF_REG.registerItem("cooked_tripodfish", p -> new Item(ACFoods.apply(p, ACFoods.TRIPODFISH_COOKED)));
    public static final DeferredHolder<Item, Item> SEA_PIG_BUCKET = DEF_REG.registerItem("sea_pig_bucket", p -> new ModFishBucketItem(ACEntityRegistry.SEA_PIG, () -> Fluids.WATER, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEA_PIG = DEF_REG.registerItem("sea_pig", p -> new Item(ACFoods.apply(p, ACFoods.SEA_PIG)));
    public static final DeferredHolder<Item, Item> MARINE_SNOW = DEF_REG.registerItem("marine_snow", p -> new MarineSnowItem(p));
    public static final DeferredHolder<Item, Item> GOSSAMER_WORM_BUCKET = DEF_REG.registerItem("gossamer_worm_bucket", p -> new ModFishBucketItem(ACEntityRegistry.GOSSAMER_WORM, () -> Fluids.WATER, p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> BIOLUMINESSCENCE = DEF_REG.registerItem("bioluminesscence", p -> new Item(p));
    public static final DeferredHolder<Item, Item> PEARL = DEF_REG.registerItem("pearl", p -> new Item(p));
    public static final DeferredHolder<Item, Item> COOKED_MUSSEL = DEF_REG.registerItem("cooked_mussel", p -> new Item(ACFoods.apply(p, ACFoods.MUSSEL_COOKED)));
    public static final DeferredHolder<Item, Item> DEEP_SEA_SUSHI_ROLL = DEF_REG.registerItem("deep_sea_sushi_roll", p -> new Item(ACFoods.apply(p, ACFoods.DEEP_SEA_SUSHI_ROLL)));
    public static final DeferredHolder<Item, Item> SEA_GLASS_SHARDS = DEF_REG.registerItem("sea_glass_shards", p -> new Item(p));
    public static final DeferredHolder<Item, Item> SUBMARINE = DEF_REG.registerItem("submarine", p -> new SubmarineItem(p.stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> DIVING_HELMET = DEF_REG.registerItem("diving_helmet", p -> new DivingArmorItem(DIVING_SUIT_ARMOR_MATERIAL, ArmorType.HELMET, p));
    public static final DeferredHolder<Item, Item> DIVING_CHESTPLATE = DEF_REG.registerItem("diving_chestplate", p -> new DivingArmorItem(DIVING_SUIT_ARMOR_MATERIAL, ArmorType.CHESTPLATE, p));
    public static final DeferredHolder<Item, Item> DIVING_LEGGINGS = DEF_REG.registerItem("diving_leggings", p -> new DivingArmorItem(DIVING_SUIT_ARMOR_MATERIAL, ArmorType.LEGGINGS, p));
    public static final DeferredHolder<Item, Item> DIVING_BOOTS = DEF_REG.registerItem("diving_boots", p -> new DivingArmorItem(DIVING_SUIT_ARMOR_MATERIAL, ArmorType.BOOTS, p));
    public static final DeferredHolder<Item, Item> FLOATER = DEF_REG.registerItem("floater", p -> new FloaterItem(p));
    public static final DeferredHolder<Item, Item> GAZING_PEARL = DEF_REG.registerItem("gazing_pearl", p -> new GazingPearlItem(p));
    public static final DeferredHolder<Item, Item> INK_BOMB = DEF_REG.registerItem("ink_bomb", p -> new InkBombItem(p, false));
    public static final DeferredHolder<Item, Item> GLOW_INK_BOMB = DEF_REG.registerItem("glow_ink_bomb", p -> new InkBombItem(p, true));
    public static final DeferredHolder<Item, Item> MAGIC_CONCH = DEF_REG.registerItem("magic_conch", p -> new MagicConchItem(p.durability(5).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> SEA_STAFF = DEF_REG.registerItem("sea_staff", p -> new SeaStaffItem(p.durability(850).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> SEA_STAFF_SPRITE = DEF_REG.registerItem("sea_staff_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> ORTHOLANCE = DEF_REG.registerItem("ortholance", p -> new OrtholanceItem(p.durability(340).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> ORTHOLANCE_SPRITE = DEF_REG.registerItem("ortholance_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DEPTH_CHARGE = DEF_REG.registerItem("depth_charge", p -> new ThrownProjectileItem(p, player -> new DepthChargeEntity(player.level(), player), -10.0F, 0.65F, 1.5F));
    public static final DeferredHolder<Item, Item> GUARDIAN_POTTERY_SHERD = DEF_REG.registerItem("guardian_pottery_sherd", p -> new Item(p.potPattern(ACPotPatternRegistry.GUARDIAN)));
    public static final DeferredHolder<Item, Item> HERO_POTTERY_SHERD = DEF_REG.registerItem("hero_pottery_sherd", p -> new Item(p.potPattern(ACPotPatternRegistry.HERO)));
    public static final DeferredHolder<Item, Item> BIOLUMINESCENT_TORCH = DEF_REG.registerItem("bioluminescent_torch", p -> new StandingAndWallBlockItem(ACBlockRegistry.BIOLUMINESCENT_TORCH.get(), ACBlockRegistry.BIOLUMINESCENT_WALL_TORCH.get(), Direction.DOWN, p.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> GAME_CONTROLLER = DEF_REG.registerItem("game_controller", p -> new Item(p.rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> STINKY_FISH = DEF_REG.registerItem("stinky_fish", p -> new Item(ACFoods.apply(p.rarity(Rarity.RARE), ACFoods.STINKY_FISH)));
    public static final DeferredHolder<Item, Item> IMMORTAL_EMBRYO = DEF_REG.registerItem("immortal_embryo", p -> new Item(p.rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> GUANO = DEF_REG.registerItem("guano", p -> new ThrownProjectileItem(p, player -> new GuanoEntity(player.level(), player), 0.0F, 1.0F, 1.0F));
    public static final DeferredHolder<Item, Item> MOTH_DUST = DEF_REG.registerItem("moth_dust", p -> new MothDustItem(p));
    public static final DeferredHolder<Item, Item> FERTILIZER = DEF_REG.registerItem("fertilizer", p -> new FertilizerItem(p));
    public static final DeferredHolder<Item, Item> DARK_TATTERS = DEF_REG.registerItem("dark_tatters", p -> new Item(p));
    public static final DeferredHolder<Item, Item> OCCULT_GEM = DEF_REG.registerItem("occult_gem", p -> new OccultGemItem(p));
    public static final DeferredHolder<Item, Item> TOTEM_OF_POSSESSION = DEF_REG.registerItem("totem_of_possession", p -> new TotemOfPossessionItem(p));
    public static final DeferredHolder<Item, Item> DESOLATE_DAGGER = DEF_REG.registerItem("desolate_dagger", p -> new DesolateDaggerItem(p));
    public static final DeferredHolder<Item, Item> CORRODENT_TEETH = DEF_REG.registerItem("corrodent_teeth", p -> new Item(p));
    public static final DeferredHolder<Item, Item> BURROWING_ARROW = DEF_REG.registerItem("burrowing_arrow", p -> new BurrowingArrowItem(p));
    public static final DeferredHolder<Item, Item> VESPER_WING = DEF_REG.registerItem("vesper_wing", p -> new Item(ACFoods.apply(p, ACFoods.VESPER_WING)));
    public static final DeferredHolder<Item, Item> VESPER_STEW = DEF_REG.registerItem("vesper_stew", p -> new Item(ACFoods.apply(p, ACFoods.VESPER_SOUP).stacksTo(1)));
    public static final DeferredHolder<Item, Item> PURE_DARKNESS = DEF_REG.registerItem("pure_darkness", p -> new Item(p.rarity(getRarityDemonic())));
    public static final DeferredHolder<Item, Item> SHADOW_SILK = DEF_REG.registerItem("shadow_silk", p -> new Item(p));
    public static final DeferredHolder<Item, Item> HOOD_OF_DARKNESS = DEF_REG.registerItem("hood_of_darkness", p -> new DarknessArmorItem(DARKNESS_ARMOR_MATERIAL, ArmorType.HELMET, p));
    public static final DeferredHolder<Item, Item> CLOAK_OF_DARKNESS = DEF_REG.registerItem("cloak_of_darkness", p -> new DarknessArmorItem(DARKNESS_ARMOR_MATERIAL, ArmorType.CHESTPLATE, p));
    public static final DeferredHolder<Item, Item> DARKENED_APPLE = DEF_REG.registerItem("darkened_apple", p -> new DarkenedAppleItem(p));
    public static final DeferredHolder<Item, Item> DREADBOW = DEF_REG.registerItem("dreadbow", p -> new DreadbowItem(p));
    public static final DeferredHolder<Item, Item> DREADBOW_SPRITE = DEF_REG.registerItem("dreadbow_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_0_SPRITE = DEF_REG.registerItem("dreadbow_pulling_0_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_1_SPRITE = DEF_REG.registerItem("dreadbow_pulling_1_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> DREADBOW_PULLING_2_SPRITE = DEF_REG.registerItem("dreadbow_pulling_2_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> THORNWOOD_DOOR = DEF_REG.registerItem("thornwood_door", p -> new DoubleHighBlockItem(ACBlockRegistry.THORNWOOD_DOOR.get(), p.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_SIGN = DEF_REG.registerItem("thornwood_sign", p -> new StandingAndWallBlockItem(ACBlockRegistry.THORNWOOD_SIGN.get(), ACBlockRegistry.THORNWOOD_WALL_SIGN.get(), Direction.DOWN, p.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_HANGING_SIGN = DEF_REG.registerItem("thornwood_hanging_sign", p -> new HangingSignItem(ACBlockRegistry.THORNWOOD_HANGING_SIGN.get(), ACBlockRegistry.THORNWOOD_WALL_HANGING_SIGN.get(), p.stacksTo(16).signText().useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> THORNWOOD_BOAT = DEF_REG.registerItem("thornwood_boat", p -> new CaveBoatItem(false, AlexsCavesBoat.Type.THORNWOOD, p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> THORNWOOD_CHEST_BOAT = DEF_REG.registerItem("thornwood_chest_boat", p -> new CaveBoatItem(true, AlexsCavesBoat.Type.THORNWOOD, p.stacksTo(1)));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BUCKET = DEF_REG.registerItem("purple_soda_bucket", p -> new BucketItem(ACFluidRegistry.PURPLE_SODA_FLUID_SOURCE.get(), p.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BOTTLE = DEF_REG.registerItem("purple_soda_bottle", p -> new DrinkableBottledItem(ACFoods.apply(p.stacksTo(16), ACFoods.PURPLE_SODA_BOTTLE, ACFoods.drink(SoundEvents.GENERIC_DRINK, 2.0F))));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_RED_BUCKET = DEF_REG.registerItem("sweetish_fish_red_bucket", p -> new SweetishFishBucketItem(p, GummyColors.RED));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_GREEN_BUCKET = DEF_REG.registerItem("sweetish_fish_green_bucket", p -> new SweetishFishBucketItem(p, GummyColors.GREEN));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_BLUE_BUCKET = DEF_REG.registerItem("sweetish_fish_blue_bucket", p -> new SweetishFishBucketItem(p, GummyColors.BLUE));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_YELLOW_BUCKET = DEF_REG.registerItem("sweetish_fish_yellow_bucket", p -> new SweetishFishBucketItem(p, GummyColors.YELLOW));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_PINK_BUCKET = DEF_REG.registerItem("sweetish_fish_pink_bucket", p -> new SweetishFishBucketItem(p, GummyColors.PINK));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_RED = DEF_REG.registerItem("sweetish_fish_red", p -> new Item(ACFoods.apply(p, ACFoods.SWEETISH_FISH)));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_GREEN = DEF_REG.registerItem("sweetish_fish_green", p -> new Item(ACFoods.apply(p, ACFoods.SWEETISH_FISH)));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_BLUE = DEF_REG.registerItem("sweetish_fish_blue", p -> new Item(ACFoods.apply(p, ACFoods.SWEETISH_FISH)));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_YELLOW = DEF_REG.registerItem("sweetish_fish_yellow", p -> new Item(ACFoods.apply(p, ACFoods.SWEETISH_FISH)));
    public static final DeferredHolder<Item, Item> SWEETISH_FISH_PINK = DEF_REG.registerItem("sweetish_fish_pink", p -> new Item(ACFoods.apply(p, ACFoods.SWEETISH_FISH)));
    public static final DeferredHolder<Item, Item> GELATIN_RED = DEF_REG.registerItem("gelatin_red", p -> new Item(ACFoods.apply(p, ACFoods.GELATIN)));
    public static final DeferredHolder<Item, Item> GELATIN_GREEN = DEF_REG.registerItem("gelatin_green", p -> new Item(ACFoods.apply(p, ACFoods.GELATIN)));
    public static final DeferredHolder<Item, Item> GELATIN_BLUE = DEF_REG.registerItem("gelatin_blue", p -> new Item(ACFoods.apply(p, ACFoods.GELATIN)));
    public static final DeferredHolder<Item, Item> GELATIN_YELLOW = DEF_REG.registerItem("gelatin_yellow", p -> new Item(ACFoods.apply(p, ACFoods.GELATIN)));
    public static final DeferredHolder<Item, Item> GELATIN_PINK = DEF_REG.registerItem("gelatin_pink", p -> new Item(ACFoods.apply(p, ACFoods.GELATIN)));
    public static final DeferredHolder<Item, Item> HOT_CHOCOLATE_BOTTLE = DEF_REG.registerItem("hot_chocolate_bottle", p -> new HotChocolateBottleItem(p));
    public static final DeferredHolder<Item, Item> VANILLA_ICE_CREAM_SCOOP = DEF_REG.registerItem("vanilla_ice_cream_scoop", p -> new ThrownProjectileItem(p, player -> new ThrownIceCreamScoopEntity(player.level(), player), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> CHOCOLATE_ICE_CREAM_SCOOP = DEF_REG.registerItem("chocolate_ice_cream_scoop", p -> new ThrownProjectileItem(p, player -> new ThrownIceCreamScoopEntity(player.level(), player), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> SWEETBERRY_ICE_CREAM_SCOOP = DEF_REG.registerItem("sweetberry_ice_cream_scoop", p -> new ThrownProjectileItem(p, player -> new ThrownIceCreamScoopEntity(player.level(), player), -10.0F, 1.0F, 0.2F));
    public static final DeferredHolder<Item, Item> SUNDAE = DEF_REG.registerItem("sundae", p -> new Item(ACFoods.apply(p, ACFoods.SUNDAE).rarity(getRaritySweet()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> SHARPENED_CANDY_CANE = DEF_REG.registerItem("sharpened_candy_cane", p -> new SharpenedCandyCaneItem(ACFoods.apply(p, ACFoods.CANDY_CANE)));
    public static final DeferredHolder<Item, Item> PEPPERMINT_POWDER = DEF_REG.registerItem("peppermint_powder", p -> new Item(ACFoods.apply(p, ACFoods.PEPPERMINT_POWDER)));
    public static final DeferredHolder<Item, Item> RAINBOUNCE_BOOTS = DEF_REG.registerItem("rainbounce_boots", p -> new RainbounceBootsItem(RAINBOUNCE_ARMOR_MATERIAL, p));
    public static final DeferredHolder<Item, Item> GUMBALL_PILE = DEF_REG.registerItem("gumball_pile", p -> new Item(ACFoods.apply(p, ACFoods.GUMBALL_PILE)));
    public static final DeferredHolder<Item, Item> SHOT_GUM = DEF_REG.registerItem("shot_gum", p -> new ShotGumItem(p));
    public static final DeferredHolder<Item, Item> CARAMEL = DEF_REG.registerItem("caramel", p -> new Item(ACFoods.apply(p, ACFoods.CARAMEL)));
    public static final DeferredHolder<Item, Item> CARAMEL_APPLE = DEF_REG.registerItem("caramel_apple", p -> new Item(ACFoods.apply(p, ACFoods.CARAMEL_APPLE)));
    public static final DeferredHolder<Item, Item> CANDY_CANE_HOOK = DEF_REG.registerItem("candy_cane_hook", p -> new CandyCaneHookItem(p));
    public static final DeferredHolder<Item, Item> SWEET_TOOTH = DEF_REG.registerItem("sweet_tooth", p -> new Item(p.rarity(getRaritySweet())));
    public static final DeferredHolder<Item, Item> RADIANT_ESSENCE = DEF_REG.registerItem("radiant_essence", p -> new RadiantEssenceItem(p));
    public static final DeferredHolder<Item, Item> LICOWITCH_RADIANT_ESSENCE = DEF_REG.registerItem("licowitch_radiant_essence", p -> new RadiantEssenceItem(p));
    public static final DeferredHolder<Item, Item> SACK_OF_SATING = DEF_REG.registerItem("sack_of_sating", p -> new SackOfSatingItem(p));
    public static final DeferredHolder<Item, Item> SUGAR_STAFF = DEF_REG.registerItem("sugar_staff", p -> new SugarStaffItem(p.durability(100).rarity(Rarity.UNCOMMON)));
    public static final DeferredHolder<Item, Item> SUGAR_STAFF_SPRITE = DEF_REG.registerItem("sugar_staff_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> GINGERBREAD_CRUMBS = DEF_REG.registerItem("gingerbread_crumbs", p -> new Item(ACFoods.apply(p, ACFoods.GINGERBREAD_CRUMBS)));
    public static final DeferredHolder<Item, Item> GINGERBREAD_HELMET = DEF_REG.registerItem("gingerbread_helmet", p -> new GingerbreadArmorItem(GINGERBREAD_ARMOR_MATERIAL, ArmorType.HELMET, p));
    public static final DeferredHolder<Item, Item> GINGERBREAD_CHESTPLATE = DEF_REG.registerItem("gingerbread_chestplate", p -> new GingerbreadArmorItem(GINGERBREAD_ARMOR_MATERIAL, ArmorType.CHESTPLATE, p));
    public static final DeferredHolder<Item, Item> GINGERBREAD_LEGGINGS = DEF_REG.registerItem("gingerbread_leggings", p -> new GingerbreadArmorItem(GINGERBREAD_ARMOR_MATERIAL, ArmorType.LEGGINGS, p));
    public static final DeferredHolder<Item, Item> GINGERBREAD_BOOTS = DEF_REG.registerItem("gingerbread_boots", p -> new GingerbreadArmorItem(GINGERBREAD_ARMOR_MATERIAL, ArmorType.BOOTS, p));
    public static final DeferredHolder<Item, Item> PURPLE_SODA_BOTTLE_ROCKET = DEF_REG.registerItem("purple_soda_bottle_rocket", p -> new SodaBottleRocketItem(p));
    public static final DeferredHolder<Item, Item> FROSTMINT_SPEAR = DEF_REG.registerItem("frostmint_spear", p -> new FrostmintSpearItem(p.stacksTo(16)));
    public static final DeferredHolder<Item, Item> FROSTMINT_SPEAR_SPRITE = DEF_REG.registerItem("frostmint_spear_inventory", p -> new Item(p));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_TASTY_FRAGMENT = DEF_REG.registerItem("disc_fragment_tasty", p -> new DiscFragmentItem(p));
    public static final ResourceKey<JukeboxSong> JUKEBOX_SONG_TASTY = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "tasty"));
    public static final DeferredHolder<Item, Item> MUSIC_DISC_TASTY = DEF_REG.registerItem("music_disc_tasty", p -> new Item(p.stacksTo(1).rarity(getRaritySweet()).jukeboxPlayable(JUKEBOX_SONG_TASTY)));
    public static final DeferredHolder<Item, Item> ALEX_MEAL = DEF_REG.registerItem("alex_meal", p -> new AlexMealItem(p));
    public static final DeferredHolder<Item, Item> BIOME_TREAT = DEF_REG.registerItem("biome_treat", p -> new BiomeTreatItem(p));
    public static final DeferredHolder<Item, Item> JELLY_BEAN = DEF_REG.registerItem("jelly_bean", p -> new JellyBeanItem(p));

    static {
        spawnEgg("teletor", ACEntityRegistry.TELETOR, 0X433B4A, 0X0060EF, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("magnetron", ACEntityRegistry.MAGNETRON, 0XFF002A, 0X203070, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("boundroid", ACEntityRegistry.BOUNDROID, 0XBB1919, 0XFFFFFF, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("ferrouslime", ACEntityRegistry.FERROUSLIME, 0X26272D, 0X53556C, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("notor", ACEntityRegistry.NOTOR, 0X5F5369, 0XC6C6C6, ACBiomeRegistry.MAGNETIC_CAVES);
        spawnEgg("subterranodon", ACEntityRegistry.SUBTERRANODON, 0X00B1B2, 0XFFF11C, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("vallumraptor", ACEntityRegistry.VALLUMRAPTOR, 0X22389A, 0XEEE5AB, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("grottoceratops", ACEntityRegistry.GROTTOCERATOPS, 0XAC3B03, 0XD39B4E, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("trilocaris", ACEntityRegistry.TRILOCARIS, 0X713E0D, 0X8B2010, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("tremorsaurus", ACEntityRegistry.TREMORSAURUS, 0X53780E, 0XDFA211, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("relicheirus", ACEntityRegistry.RELICHEIRUS, 0X6AE4F9, 0X5B2152, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("luxtructosaurus", ACEntityRegistry.LUXTRUCTOSAURUS, 0X1F0E15, 0XB30C03, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("atlatitan", ACEntityRegistry.ATLATITAN, 0XB67000, 0XBFBAA4, ACBiomeRegistry.PRIMORDIAL_CAVES);
        spawnEgg("nucleeper", ACEntityRegistry.NUCLEEPER, 0X95A1A5, 0X00FF00, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("radgill", ACEntityRegistry.RADGILL, 0X43302C, 0XE8E400, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("brainiac", ACEntityRegistry.BRAINIAC, 0X3E5136, 0XE87C9E, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("gammaroach", ACEntityRegistry.GAMMAROACH, 0X56682A, 0X2A2B19, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("raycat", ACEntityRegistry.RAYCAT, 0X67FF00, 0X030A00, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("tremorzilla", ACEntityRegistry.TREMORZILLA, 0X574D2F, 0X8CFF08, ACBiomeRegistry.TOXIC_CAVES);
        spawnEgg("lanternfish", ACEntityRegistry.LANTERNFISH, 0X182538, 0XECA500, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("sea_pig", ACEntityRegistry.SEA_PIG, 0XFFA3B9, 0XF88672, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("hullbreaker", ACEntityRegistry.HULLBREAKER, 0X182538, 0X76FFFD, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("gossamer_worm", ACEntityRegistry.GOSSAMER_WORM, 0XC8F1FF, 0X96DEF6, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("tripodfish", ACEntityRegistry.TRIPODFISH, 0X34529D, 0X81A1CF, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one", ACEntityRegistry.DEEP_ONE, 0X0D2547, 0X0A843B, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one_knight", ACEntityRegistry.DEEP_ONE_KNIGHT, 0X472C3B, 0XD4CCC3, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("deep_one_mage", ACEntityRegistry.DEEP_ONE_MAGE, 0X96DEF6, 0XD1FF00, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("mine_guardian", ACEntityRegistry.MINE_GUARDIAN, 0X404253, 0XE62008, ACBiomeRegistry.ABYSSAL_CHASM);
        spawnEgg("gloomoth", ACEntityRegistry.GLOOMOTH, 0X5E463D, 0XEBD3BE, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("underzealot", ACEntityRegistry.UNDERZEALOT, 0X291C17, 0XF27C68, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("watcher", ACEntityRegistry.WATCHER, 0X291C17, 0XEC1900, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("corrodent", ACEntityRegistry.CORRODENT, 0X351A14, 0X593B33, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("vesper", ACEntityRegistry.VESPER, 0X884E2A, 0XA54A6B, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("forsaken", ACEntityRegistry.FORSAKEN, 0X000000, 0X110909, ACBiomeRegistry.FORLORN_HOLLOWS);
        spawnEgg("sweetish_fish", ACEntityRegistry.SWEETISH_FISH, 0XE9132C, 0XFF364D, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("caniac", ACEntityRegistry.CANIAC, 0XF9F0FF, 0XFF3F56, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gumbeeper", ACEntityRegistry.GUMBEEPER, 0XFF2B44, 0XE7BAFF, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("candicorn", ACEntityRegistry.CANDICORN, 0XE86B00, 0XFFEF57, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gum_worm", ACEntityRegistry.GUM_WORM, 0X92FFD9, 0XFFA1DC, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("caramel_cube", ACEntityRegistry.CARAMEL_CUBE, 0XCC8015, 0XB86A0D, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gummy_bear", ACEntityRegistry.GUMMY_BEAR, 0XFF463F, 0XFDA09E, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("licowitch", ACEntityRegistry.LICOWITCH, 0X681182, 0XFF6CD7, ACBiomeRegistry.CANDY_CAVITY);
        spawnEgg("gingerbread_man", ACEntityRegistry.GINGERBREAD_MAN, 0XBB581D, 0XFFFFFF, ACBiomeRegistry.CANDY_CAVITY);
    }

    private static void spawnEgg(String entityName, Supplier<? extends EntityType<? extends Mob>> type, int color1, int color2, ResourceKey<Biome> biomeTab) {
        DeferredHolder<Item, Item> item = DEF_REG.registerItem("spawn_egg_" + entityName, p -> new SpawnEggItem(p.spawns(type.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
        creativeTabSpawnEggMap.put(item, biomeTab);
    }

    public static void setup() {
        // dispenser behaviors are item components now, see ACItemDispenseBehaviors
        LecternBooks.BOOKS.put(CAVE_BOOK.getId(), new LecternBooks.BookData(0X81301C, 0XFDF8EC));
        // Compostables are now registered via data map: data/neoforge/data_maps/item/compostables.json

    }

    public static List<DeferredHolder<Item, Item>> getSpawnEggsForTab(ResourceKey<Biome> tabName) {
        List<DeferredHolder<Item, Item>> list = new ArrayList<>();
        for (Map.Entry<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> entry : creativeTabSpawnEggMap.entrySet()) {
            if (entry.getValue().equals(tabName)) {
                list.add((DeferredHolder<Item, Item>) entry.getKey());
            }
        }
        return list;
    }

    public static Item getSpawnEggFor(EntityType type) {
        for (Map.Entry<DeferredHolder<Item, ? extends Item>, ResourceKey<Biome>> entry : creativeTabSpawnEggMap.entrySet()) {
            if (entry.getKey().get() instanceof SpawnEggItem spawnEggItem) {
                TypedEntityData<EntityType<?>> data = spawnEggItem.components().get(DataComponents.ENTITY_DATA);
                if (data != null && data.type() == type) {
                    return spawnEggItem;
                }
            }
        }
        return Items.AIR;
    }
}
