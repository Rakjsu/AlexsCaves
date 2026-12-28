package com.github.alexmodguy.alexscaves.client;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.lwjgl.sdl.SDLMouse;
import com.mojang.blaze3d.platform.InputConstants;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.event.ClientEvents;
import com.github.alexmodguy.alexscaves.client.gui.NuclearFurnaceScreen;
import com.github.alexmodguy.alexscaves.client.gui.SpelunkeryTableScreen;
import com.github.alexmodguy.alexscaves.client.gui.book.CaveBookPictureRenderer;
import com.github.alexmodguy.alexscaves.client.gui.book.CaveBookRenderState;
import com.github.alexmodguy.alexscaves.client.gui.book.CaveBookScreen;
import com.github.alexmodguy.alexscaves.client.model.baked.BakedModelShadeLayerFullbright;
import com.github.alexmodguy.alexscaves.client.particle.*;
import com.github.alexmodguy.alexscaves.client.render.blockentity.*;
import com.github.alexmodguy.alexscaves.client.render.entity.*;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.ClientLayerRegistry;
import com.github.alexmodguy.alexscaves.client.render.item.ACArmorRenderProperties;
import com.github.alexmodguy.alexscaves.client.render.item.ACItemModel;
import com.github.alexmodguy.alexscaves.client.render.item.ACItemModelProperty;
import com.github.alexmodguy.alexscaves.client.render.item.ACItemRenderProperties;
import com.github.alexmodguy.alexscaves.client.render.item.ACItemTintSource;
import com.github.alexmodguy.alexscaves.client.render.item.tooltip.ClientSackOfSatingTooltip;
import com.github.alexmodguy.alexscaves.client.sound.*;
import com.github.alexmodguy.alexscaves.mixin.client.SoundEngineAccessor;
import com.github.alexmodguy.alexscaves.mixin.client.SoundManagerAccessor;
import com.github.alexmodguy.alexscaves.server.CommonProxy;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.AcidBlock;
import com.github.alexmodguy.alexscaves.server.block.ActivatedByAltar;
import com.github.alexmodguy.alexscaves.server.block.FrostedChocolateBlock;
import com.github.alexmodguy.alexscaves.server.block.blockentity.*;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.BeholderEyeEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.QuarrySmasherEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.SubmarineEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.*;
import com.github.alexmodguy.alexscaves.server.inventory.ACMenuRegistry;
import com.github.alexmodguy.alexscaves.server.item.*;
import com.github.alexmodguy.alexscaves.server.item.tooltip.SackOfSatingTooltip;
import com.github.alexmodguy.alexscaves.server.misc.ACKeybindRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.github.alexmodguy.alexscaves.lib.client.tick.ClientTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.tick.ServerTickRateTracker;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;

import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

public class ClientProxy extends CommonProxy {

    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(AlexsCaves.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(AlexsCaves.MODID);
    private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(AlexsCaves.MODID);
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(AlexsCaves.MODID);
    private static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODELS = DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, AlexsCaves.MODID);
    private static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> ITEM_PROPERTIES = DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, AlexsCaves.MODID);
    private static final DeferredRegister<MapCodec<? extends ItemTintSource>> ITEM_TINTS = DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, AlexsCaves.MODID);
    private static final ContextKey<Entity> RENDERED_ENTITY = new ContextKey<>(Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "rendered_entity"));

    private static final List<String> FULLBRIGHTS = ImmutableList.of("alexscaves:ambersol#",
            "alexscaves:radrock_uranium_ore#", "alexscaves:acidic_radrock#", "alexscaves:uranium_rod#axis=x",
            "alexscaves:uranium_rod#axis=y", "alexscaves:uranium_rod#axis=z", "alexscaves:block_of_uranium#",
            "alexscaves:abyssal_altar#active=true", "alexscaves:abyssmarine_", "alexscaves:peering_coprolith#",
            "alexscaves:forsaken_idol#", "alexscaves:magnetic_light#", "alexscaves:tremorzilla_egg#");
    public static final Identifier BOMB_FLASH = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/misc/bomb_flash.png");
    public static final Identifier WATCHER_EFFECT = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/misc/watcher_effect.png");
    public static final Identifier IRRADIATED_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "irradiated");
    public static final Identifier HOLOGRAM_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "hologram");
    public static final Identifier PURPLE_WITCH_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "purple_witch");
    public static final RandomSource random = RandomSource.create();
    public static int lastTremorTick = -1;
    public static float[] randomTremorOffsets = new float[3];
    public static List<UUID> blockedEntityRenders = new ArrayList<>();
    public static Map<ClientLevel, List<BlockPos>> blockedParticleLocations = new HashMap<>();
    public static Map<LivingEntity, Vec3[]> darknessTrailPosMap = new HashMap<>();
    public static Map<LivingEntity, Integer> darknessTrailPointerMap = new HashMap<>();
    public static int muteNonNukeSoundsFor = 0;
    public static int renderNukeFlashFor = 0;
    public static boolean primordialBossActive = false;
    public static float prevPrimordialBossActiveAmount = 0;
    public static float primordialBossActiveAmount = 0;
    public static ClientLevel lastBossLevel;
    public static float prevNukeFlashAmount = 0;
    public static float nukeFlashAmount = 0;
    public static float prevPossessionStrengthAmount = 0;
    public static float possessionStrengthAmount = 0;
    public static int renderNukeSkyDarkFor = 0;
    public static float masterVolumeNukeModifier = 0.0F;
    // Client-side tracking for bubbled effect visuals (entity ID -> remaining ticks)
    private static final it.unimi.dsi.fastutil.ints.Int2IntMap BUBBLED_EFFECT_TICKS = new it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap();
    public static final Int2ObjectMap<AbstractTickableSoundInstance> ENTITY_SOUND_INSTANCE_MAP = new Int2ObjectOpenHashMap<>();
    public static final Map<BlockEntity, AbstractTickableSoundInstance> BLOCK_ENTITY_SOUND_INSTANCE_MAP = new HashMap<>();
    private final ACItemRenderProperties isterProperties = new ACItemRenderProperties();
    private final ACArmorRenderProperties armorProperties = new ACArmorRenderProperties();
    public static boolean spelunkeryTutorialComplete;
    public static boolean hasACSplashText = false;
    public static CameraType lastPOV = CameraType.FIRST_PERSON;
    public static Vec3 lastBiomeLightColor = Vec3.ZERO;
    public static float lastBiomeAmbientLightAmount = 0;
    public static Vec3 lastBiomeLightColorPrev = Vec3.ZERO;
    public static float lastBiomeAmbientLightAmountPrev = 0;
    public static Map<UUID, Integer> bossBarRenderTypes = new HashMap<>();
    private static Entity lastCameraEntity;
    public static float acSkyOverrideAmount;
    public static Vec3 acSkyOverrideColor = Vec3.ZERO;
    public static boolean disabledBiomeAmbientLightByOtherMod = false;

    /**
     * Ticks down all bubbled effect timers. Called from ClientEvents.
     */
    public static void tickBubbledEffects() {
        if (BUBBLED_EFFECT_TICKS.isEmpty()) return;
        var iterator = BUBBLED_EFFECT_TICKS.int2IntEntrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            int newValue = entry.getIntValue() - 1;
            if (newValue <= 0) {
                iterator.remove();
            } else {
                entry.setValue(newValue);
            }
        }
    }

    @Override
    public void commonInit(IEventBus modEventBus) {
        registerRenderers();
        setupParticles();
        MENU_SCREENS.registerScreen(ACMenuRegistry.SPELUNKERY_TABLE_MENU, SpelunkeryTableScreen::new);
        MENU_SCREENS.registerScreen(ACMenuRegistry.NUCLEAR_FURNACE_MENU, NuclearFurnaceScreen::new);
        ITEM_MODELS.register("item_renderer", () -> ACItemModel.Unbaked.MAP_CODEC);
        for (ACItemModelProperty property : ACItemModelProperty.values()) {
            ITEM_PROPERTIES.register(property.id(), property::type);
        }
        for (ACItemTintSource tintSource : ACItemTintSource.values()) {
            ITEM_TINTS.register(tintSource.id(), tintSource::type);
        }
        ENTITY_RENDERERS.register(modEventBus);
        BLOCK_ENTITY_RENDERERS.register(modEventBus);
        PARTICLE_PROVIDERS.register(modEventBus);
        MENU_SCREENS.register(modEventBus);
        ITEM_MODELS.register(modEventBus);
        ITEM_PROPERTIES.register(modEventBus);
        ITEM_TINTS.register(modEventBus);
        modEventBus.addListener(this::registerKeybinds);
        modEventBus.addListener(this::onBlockColors);
        modEventBus.addListener(this::onRegisterTooltips);
        modEventBus.addListener(this::registerRenderStateModifiers);
        modEventBus.addListener(this::registerPictureRenderers);
        // not in clientInit: it runs while the models are baking, and may register this too late
        modEventBus.addListener(this::bakeModels);
        modEventBus.addListener(ClientLayerRegistry::addLayers);
        modEventBus.addListener((EntityRenderersEvent.AddLayers event) -> ACArmorRenderProperties.clearModels());
        NeoForge.EVENT_BUS.addListener(ClientRecipes::onRecipesReceived);
    }

    @SuppressWarnings("removal")
    @Override
    public void clientInit(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(new ClientEvents());
        blockedParticleLocations.clear();
        PostEffectRegistry.registerEffect(IRRADIATED_SHADER);
        PostEffectRegistry.registerEffect(HOLOGRAM_SHADER);
        PostEffectRegistry.registerEffect(PURPLE_WITCH_SHADER);
        // Menu screens are registered in commonInit
        hasACSplashText = random.nextInt(300) == 0;
    }

    private void registerRenderers() {
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BOAT, (context) -> {
            return new AlexsCavesBoatRenderer(context, false);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CHEST_BOAT, (context) -> {
            return new AlexsCavesBoatRenderer(context, true);
        });
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.MAGNET, MagnetBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.TESLA_BULB, TelsaBulbBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.HOLOGRAM_PROJECTOR,
                HologramProjectorBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.QUARRY, QuarryBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.AMBERSOL, AmbersolBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.AMBER_MONOLITH, AmberMonolithBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.NUCLEAR_FURNACE, NuclearFurnaceBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.SIREN_LIGHT, SirenLightBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.ABYSSAL_ALTAR, AbyssalAltarBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.COPPER_VALVE, CopperValveBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.BEHOLDER, BeholderBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.GOBTHUMPER, GobthumperBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ACBlockEntityRegistry.CONVERSION_CRUCIBLE,
                ConversionCrucibleBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MOVING_METAL_BLOCK, MovingMetalBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TELETOR, TeletorRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MAGNETIC_WEAPON, MagneticWeaponRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MAGNETRON, MagnetronRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BOUNDROID, BoundroidRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BOUNDROID_WINCH, BoundroidWinchRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FERROUSLIME, FerrouslimeRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.NOTOR, NotorRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.QUARRY_SMASHER, QuarrySmasherRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SEEKING_ARROW, SeekingArrowRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SUBTERRANODON, SubterranodonRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.VALLUMRAPTOR, VallumraptorRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GROTTOCERATOPS, GrottoceratopsRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TRILOCARIS, TrilocarisRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TREMORSAURUS, TremorsaurusRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.RELICHEIRUS, RelicheirusRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FALLING_TREE_BLOCK, FallingTreeBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CRUSHED_BLOCK, CrushedBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.LIMESTONE_SPEAR, LimestoneSpearRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.EXTINCTION_SPEAR, ExtinctionSpearRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DINOSAUR_SPIRIT, DinosaurSpiritRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.LUXTRUCTOSAURUS, LuxtructosaurusRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TEPHRA, TephraRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.ATLATITAN, AtlatitanRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.NUCLEAR_EXPLOSION, EmptyRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.NUCLEAR_BOMB, NuclearBombRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.NUCLEEPER, NucleeperRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.RADGILL, RadgillRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BRAINIAC, BrainiacRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.THROWN_WASTE_DRUM, ThrownWasteDrumEntityRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GAMMAROACH, GammaroachRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.RAYCAT, RaycatRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CINDER_BRICK, (context) -> {
            return new ThrownItemRenderer<>(context, 1.25F, false);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TREMORZILLA, TremorzillaRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.LANTERNFISH, LanternfishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SEA_PIG, SeaPigRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SUBMARINE, SubmarineRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.HULLBREAKER, HullbreakerRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GOSSAMER_WORM, GossamerWormRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.TRIPODFISH, TripodfishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DEEP_ONE, DeepOneRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.INK_BOMB, (context) -> {
            return new ThrownItemRenderer<>(context, 1.25F, false);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DEEP_ONE_KNIGHT, DeepOneKnightRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DEEP_ONE_MAGE, DeepOneMageRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.WATER_BOLT, WaterBoltRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.WAVE, WaveRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MINE_GUARDIAN, MineGuardianRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MINE_GUARDIAN_ANCHOR, MineGuardianAnchorRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DEPTH_CHARGE, (context) -> {
            return new ThrownItemRenderer<>(context, 1.75F, true);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FLOATER, FloaterRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUANO, (context) -> {
            return new ThrownItemRenderer<>(context, 1.25F, false);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FALLING_GUANO, FallingBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GLOOMOTH, GloomothRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.UNDERZEALOT, UnderzealotRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.WATCHER, WatcherRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CORRODENT, CorrodentRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.VESPER, VesperRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FORSAKEN, ForsakenRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BEHOLDER_EYE, EmptyRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DESOLATE_DAGGER, DesolateDaggerRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.BURROWING_ARROW, BurrowingArrowRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.DARK_ARROW, DarkArrowRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SWEETISH_FISH, SweetishFishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CANIAC, CaniacRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUMBEEPER, GumbeeperRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUMBALL, GumballRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CANDICORN, CandicornRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUM_WORM, GumWormRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUM_WORM_SEGMENT, GumWormSegmentRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CARAMEL_CUBE, CaramelCubeRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.MELTED_CARAMEL, MeltedCaramelRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GUMMY_BEAR, GummyBearRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.LICOWITCH, LicowitchRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SPINNING_PEPPERMINT, SpinningPeppermintRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SUGAR_STAFF_HEX, SugarStaffHexRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.GINGERBREAD_MAN, GingerbreadManRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FALLING_FROSTMINT, FallingBlockRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.CANDY_CANE_HOOK, CandyCaneHookRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.SODA_BOTTLE_ROCKET, (render) -> {
            return new ThrownItemRenderer<>(render, 1.25F, true);
        });
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.FROSTMINT_SPEAR, FrostmintSpearRenderer::new);
        ENTITY_RENDERERS.registerRenderer(ACEntityRegistry.THROWN_ICE_CREAM_SCOOP, (context) -> {
            return new ThrownItemRenderer<>(context, 1.25F, false);
        });
    }

    private void setupParticles() {
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.SCARLET_MAGNETIC_ORBIT,
                MagneticOrbitParticle.ScarletFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.AZURE_MAGNETIC_ORBIT,
                MagneticOrbitParticle.AzureFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.SCARLET_MAGNETIC_FLOW,
                MagneticFlowParticle.ScarletFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.AZURE_MAGNETIC_FLOW, MagneticFlowParticle.AzureFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.TESLA_BULB_LIGHTNING,
                TeslaBulbLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.MAGNET_LIGHTNING, MagnetLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.GALENA_DEBRIS, GalenaDebrisParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.MAGNETIC_CAVES_AMBIENT,
                MagneticCavesAmbientParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FERROUSLIME, FerrouslimeParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.QUARRY_BORDER_LIGHTING,
                QuarryBorderLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.AZURE_SHIELD_LIGHTNING,
                ResistorShieldLightningParticle.AzureFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.SCARLET_SHIELD_LIGHTNING,
                ResistorShieldLightningParticle.ScarletFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FLY, FlyParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.WATER_TREMOR, WaterTremorParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.AMBER_MONOLITH, AmberMonolithParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.AMBER_EXPLOSION, SmallExplosionParticle.AmberFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.DINOSAUR_TRANSFORMATION_AMBER,
                DinosaurTransformParticle.AmberFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.DINOSAUR_TRANSFORMATION_TECTONIC,
                DinosaurTransformParticle.TectonicFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.STUN_STAR, StunStarParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TEPHRA, TephraParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TEPHRA_SMALL, TephraParticle.SmallFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TEPHRA_FLAME, TephraParticle.FlameFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.LUXTRUCTOSAURUS_SPIT,
                LuxtructosaurusSpitParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.LUXTRUCTOSAURUS_ASH,
                LuxtructosaurusAshParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.HAPPINESS, HappinessParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.ACID_BUBBLE, AcidBubbleParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BLACK_VENT_SMOKE, VentSmokeParticle.BlackFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.WHITE_VENT_SMOKE, VentSmokeParticle.WhiteFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.GREEN_VENT_SMOKE, VentSmokeParticle.GreenFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.RED_VENT_SMOKE, VentSmokeParticle.RedFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.MUSHROOM_CLOUD, MushroomCloudParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.MUSHROOM_CLOUD_SMOKE,
                SmallExplosionParticle.NukeFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.MUSHROOM_CLOUD_EXPLOSION,
                SmallExplosionParticle.NukeFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.PROTON, ProtonParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FALLOUT, FalloutParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.GAMMAROACH, GammaroachParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.HAZMAT_BREATHE, HazmatBreatheParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BLUE_HAZMAT_BREATHE,
                HazmatBreatheParticle.BlueFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.RADGILL_SPLASH, RadgillSplashParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.ACID_DROP, AcidDropParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.NUCLEAR_SIREN_SONAR,
                NuclearSirenSonarParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.RAYGUN_EXPLOSION,
                SmallExplosionParticle.RaygunFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BLUE_RAYGUN_EXPLOSION,
                SmallExplosionParticle.BlueRaygunFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.RAYGUN_BLAST, RaygunBlastParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_EXPLOSION,
                SmallExplosionParticle.TremorzillaFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_RETRO_EXPLOSION,
                SmallExplosionParticle.TremorzillaRetroFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_TECTONIC_EXPLOSION,
                SmallExplosionParticle.TremorzillaTectonicFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.TREMORZILLA_PROTON, TremorzillaProtonParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.TREMORZILLA_RETRO_PROTON,
                TremorzillaProtonParticle.RetroFactory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.TREMORZILLA_TECTONIC_PROTON,
                TremorzillaProtonParticle.TectonicFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_LIGHTNING,
                TremorzillaLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_RETRO_LIGHTNING,
                TremorzillaLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_TECTONIC_LIGHTNING,
                TremorzillaLightningParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_BLAST,
                RaygunBlastParticle.TremorzillaFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TREMORZILLA_STEAM, TremorzillaSteamParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.TUBE_WORM, TubeWormParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.DEEP_ONE_MAGIC, DeepOneMagicParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.WATER_FOAM, WaterFoamParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.BIG_SPLASH, BigSplashParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BIG_SPLASH_EFFECT, BigSplashEffectParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.MINE_EXPLOSION, SmallExplosionParticle.MineFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BIO_POP, BioPopParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.WATCHER_APPEARANCE, WatcherAppearanceParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.VOID_BEING_CLOUD, VoidBeingCloudParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.VOID_BEING_TENDRIL, VoidBeingTendrilParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.VOID_BEING_EYE, VoidBeingEyeParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.UNDERZEALOT_MAGIC, UnderzealotMagicParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.UNDERZEALOT_EXPLOSION,
                SmallExplosionParticle.UnderzealotFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FALLING_GUANO, FallingGuanoParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.MOTH_DUST, MothDustParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FORSAKEN_SPIT, ForsakenSpitParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FORSAKEN_SONAR, ForsakenSonarParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FORSAKEN_SONAR_LARGE,
                ForsakenSonarParticle.LargeFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.TOTEM_EXPLOSION, SmallExplosionParticle.TotemFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.ICE_CREAM_DRIP, IceCreamDripParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.ICE_CREAM_SPLASH, IceCreamSplashParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.PURPLE_SODA_BUBBLE, PurpleSodaBubbleParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.PURPLE_SODA_BUBBLE_EMITTER,
                PurpleSodaBubbleEmitterParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.PURPLE_SODA_FIZZ, PurpleSodaFizzParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.SUNDROP, SundropParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.RAINBOW, RainbowParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.PLAYER_RAINBOW, PlayerRainbowParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.CANDICORN_CHARGE, CandicornChargeParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.BIG_BLOCK_DUST, BigBlockDustParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.CARAMEL_DROP, CaramelDropParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.JELLY_BEAN_EAT, JellyBeanEatParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.SLEEP, SleepParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.WITCH_COOKIE, WitchCookieParticle.Factory::new);
        PARTICLE_PROVIDERS.registerProvider(ACParticleRegistry.PURPLE_WITCH_MAGIC, PurpleWitchMagicParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.PURPLE_WITCH_EXPLOSION,
                SmallExplosionParticle.PurpleWitchFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.GOBTHUMPER, GobthumperParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.COLORED_DUST, ColoredDustParticle.Factory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.SMALL_COLORED_DUST, ColoredDustParticle.SmallFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.CONVERSION_CRUCIBLE_EXPLOSION,
                SmallExplosionParticle.ConversionCrucibleFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.FROSTMINT_EXPLOSION,
                SmallExplosionParticle.FrostmintFactory::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(ACParticleRegistry.SUGAR_FLAKE, SugarFlakeParticle.Factory::new);
    }

    public void onBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        BlockTintSource frosting = new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return ARGB.opaque(FrostedChocolateBlock.calculateFrostingColor(null));
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return ARGB.opaque(FrostedChocolateBlock.calculateFrostingColor(pos));
            }
        };
        event.register(List.of(frosting), ACBlockRegistry.BLOCK_OF_FROSTED_CHOCOLATE.get(), ACBlockRegistry.BLOCK_OF_FROSTING.get());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) EntityRenderer.class, (Entity entity, EntityRenderState state) -> state.setRenderData(RENDERED_ENTITY, entity));
    }

    /** The entity a render state was extracted from, for what the game does not keep in the state. */
    @Nullable
    public static Entity getRenderedEntity(EntityRenderState state) {
        return state.getRenderData(RENDERED_ENTITY);
    }

    private void registerPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(CaveBookRenderState.class, CaveBookPictureRenderer::new);
    }

    private void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent registry) {
        registry.register(SackOfSatingTooltip.class, ClientSackOfSatingTooltip::new);
    }

    private void bakeModels(final ModelEvent.ModifyBakingResult e) {
        if (AlexsCaves.CLIENT_CONFIG.emissiveBlockModels.get()) {
            long time = System.currentTimeMillis();
            e.getBakingResult().blockStateModels().replaceAll((state, model) -> {
                String id = getModelName(state);
                return FULLBRIGHTS.stream().anyMatch(id::startsWith) ? new BakedModelShadeLayerFullbright(model) : model;
            });
            AlexsCaves.LOGGER.info("Loaded emissive block models in {} ms", System.currentTimeMillis() - time);

        }
    }

    private static String getModelName(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()) + "#" + state.getValues().map(Property.Value::toString).collect(Collectors.joining(","));
    }

    private void registerKeybinds(RegisterKeyMappingsEvent e) {
        e.register(ACKeybindRegistry.KEY_SPECIAL_ABILITY);
    }

    public Player getClientSidePlayer() {
        return Minecraft.getInstance().player;
    }

    public void blockRenderingEntity(UUID id) {
        blockedEntityRenders.add(id);
    }

    public void releaseRenderingEntity(UUID id) {
        blockedEntityRenders.remove(id);
    }

    public void setVisualFlag(int flag) {
    }

    public float getNukeFlashAmount(float partialTicks) {
        return prevNukeFlashAmount + (nukeFlashAmount - prevNukeFlashAmount) * partialTicks;
    }

    public float getPrimordialBossActiveAmount(float partialTicks) {
        return prevPrimordialBossActiveAmount
                + (primordialBossActiveAmount - prevPrimordialBossActiveAmount) * partialTicks;
    }

    public float getPossessionStrengthAmount(float partialTicks) {
        return prevPossessionStrengthAmount + (possessionStrengthAmount - prevPossessionStrengthAmount) * partialTicks;
    }

    public boolean checkIfParticleAt(SimpleParticleType simpleParticleType, BlockPos at) {
        if (!blockedParticleLocations.containsKey(Minecraft.getInstance().level)) {
            blockedParticleLocations.clear();
            blockedParticleLocations.put(Minecraft.getInstance().level, new ArrayList<>());
        }
        List blocked = blockedParticleLocations.get(Minecraft.getInstance().level);
        if (blocked.contains(at)) {
            return false;
        } else {
            blocked.add(at.immutable());
            return true;
        }
    }

    public void removeParticleAt(BlockPos at) {
        if (!blockedParticleLocations.containsKey(Minecraft.getInstance().level)) {
            blockedParticleLocations.clear();
            blockedParticleLocations.put(Minecraft.getInstance().level, new ArrayList<>());
        }
        blockedParticleLocations.get(Minecraft.getInstance().level).remove(at);
    }

    public boolean isKeyDown(int keyType) {
        if (keyType == -1) {
            return Minecraft.getInstance().options.keyLeft.isDown() || Minecraft.getInstance().options.keyRight.isDown()
                    || Minecraft.getInstance().options.keyUp.isDown()
                    || Minecraft.getInstance().options.keyDown.isDown()
                    || Minecraft.getInstance().options.keyJump.isDown();
        }
        if (keyType == 0) {
            return Minecraft.getInstance().options.keyJump.isDown();
        }
        if (keyType == 1) {
            return isSprintKeyHeld();
        }
        if (keyType == 2) {
            return ACKeybindRegistry.KEY_SPECIAL_ABILITY.isDown();
        }
        if (keyType == 3) {
            return Minecraft.getInstance().options.keyAttack.isDown();
        }
        if (keyType == 4) {
            return Minecraft.getInstance().options.keyShift.isDown();
        }
        return false;
    }

    /** With "Sprint: Toggle" the mapping stays down after one press, which would make mounts and submarines descend forever. */
    private static boolean isSprintKeyHeld() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.options.toggleSprint().get()) {
            return minecraft.options.keySprint.isDown();
        }
        InputConstants.Key key = minecraft.options.keySprint.getKey();
        if (minecraft.gui.screen() != null || key.equals(InputConstants.UNKNOWN)) {
            return false;
        }
        return key.getType() == InputConstants.Type.MOUSE ? (SDLMouse.SDL_GetMouseState(null, null) & 1 << key.getValue() - 1) != 0 : InputConstants.isKeyDown(key.getValue());
    }

    @Override
    public Object getISTERProperties() {
        return isterProperties;
    }

    @Override
    public Object getArmorProperties() {
        return armorProperties;
    }

    public float getPartialTicks() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    public void setSpelunkeryTutorialComplete(boolean completedTutorial) {
        spelunkeryTutorialComplete = completedTutorial;
    }

    public boolean isSpelunkeryTutorialComplete() {
        return spelunkeryTutorialComplete;
    }

    public void setRenderViewEntity(Player player, Entity entity) {
        if (player == Minecraft.getInstance().player
                && Minecraft.getInstance().getCameraEntity() == Minecraft.getInstance().player) {
            lastPOV = Minecraft.getInstance().options.getCameraType();
            Minecraft.getInstance().setCameraEntity(entity);
            Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
        }
        if (lastCameraEntity != Minecraft.getInstance().getCameraEntity()) {
            Minecraft.getInstance().levelExtractor.allChanged();
            lastCameraEntity = Minecraft.getInstance().getCameraEntity();
        }
    }

    public void resetRenderViewEntity(Player player) {
        if (player == Minecraft.getInstance().player) {
            Minecraft.getInstance().level = (ClientLevel) Minecraft.getInstance().player.level();
            Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
            Minecraft.getInstance().options.setCameraType(lastPOV);
        }
        if (lastCameraEntity != Minecraft.getInstance().getCameraEntity()) {
            Minecraft.getInstance().levelExtractor.allChanged();
            lastCameraEntity = Minecraft.getInstance().getCameraEntity();
        }
    }

    @Override
    public boolean hasBubbledEffectVisual(int entityId) {
        return BUBBLED_EFFECT_TICKS.getOrDefault(entityId, 0) > 0;
    }

    @Override
    public void setBubbledEffectTicks(int entityId, int ticks) {
        if (ticks <= 0) {
            BUBBLED_EFFECT_TICKS.remove(entityId);
        } else {
            BUBBLED_EFFECT_TICKS.put(entityId, ticks);
        }
    }

    private static int distantBeholderEyeId = -1;

    @Override
    public void handleBeholderSync(int beholderId, boolean active, double x, double y, double z, float yRot, float xRot, UUID usingPlayerUUID) {
        Player playerSided = getClientSidePlayer();
        if (playerSided != null && playerSided.level() instanceof ClientLevel clientLevel) {
            Entity watcher = clientLevel.getEntity(beholderId);
            // If entity doesn't exist on client and we have spawn data, create it
            // This is necessary when viewing a Beholder from far away (unloaded chunks)
            if (watcher == null && active && playerSided.getUUID().equals(usingPlayerUUID)) {
                BeholderEyeEntity beholderEye = ACEntityRegistry.BEHOLDER_EYE.get().create(clientLevel, EntitySpawnReason.LOAD);
                if (beholderEye != null) {
                    beholderEye.setId(beholderId);
                    beholderEye.setPos(x, y, z);
                    beholderEye.setEyeYRot(yRot);
                    beholderEye.setEyeXRot(xRot);
                    beholderEye.setUsingPlayerUUID(usingPlayerUUID);
                    beholderEye.hasTakenFullControlOfCamera = true;
                    clientLevel.addEntity(beholderEye);
                    distantBeholderEyeId = beholderId;
                    watcher = beholderEye;
                }
            }
            if (watcher instanceof BeholderEyeEntity beholderEye) {
                Entity beholderEyePlayer = beholderEye.getUsingPlayer();
                beholderEye.hasTakenFullControlOfCamera = true;
                if (beholderEyePlayer != null && beholderEyePlayer instanceof Player && beholderEyePlayer.equals(playerSided)) {
                    if (active) {
                        setRenderViewEntity(playerSided, beholderEye);
                    } else {
                        resetRenderViewEntity(playerSided);
                    }
                }
                if (!active && distantBeholderEyeId == beholderId) {
                    // nothing tracks this one, so the server never tells us to remove it
                    distantBeholderEyeId = -1;
                    clientLevel.removeEntity(beholderId, Entity.RemovalReason.DISCARDED);
                }
            }
        }
    }

    @Override
    public void playWorldSound(@Nullable Object soundEmitter, byte type) {
        if (soundEmitter instanceof Entity entity && !entity.level().isClientSide()) {
            return;
        }
        switch (type) {
            case 0:
                if (soundEmitter instanceof NuclearSirenBlockEntity nuclearSiren) {
                    NuclearSirenSound sound;
                    AbstractTickableSoundInstance old = BLOCK_ENTITY_SOUND_INSTANCE_MAP.get(nuclearSiren);
                    if (old == null || !(old instanceof NuclearSirenSound nuclearSirenSound
                            && nuclearSirenSound.isSameBlockEntity(nuclearSiren)) || old.isStopped()) {
                        sound = new NuclearSirenSound(nuclearSiren);
                        BLOCK_ENTITY_SOUND_INSTANCE_MAP.put(nuclearSiren, sound);
                    } else {
                        sound = (NuclearSirenSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 1:
                if (soundEmitter instanceof NucleeperEntity nucleeper) {
                    NucleeperSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(nucleeper.getId());
                    if (old == null || old.isStopped() || !(old instanceof NucleeperSound nucleeperSound
                            && nucleeperSound.isSameEntity(nucleeper))) {
                        sound = new NucleeperSound(nucleeper);
                        ENTITY_SOUND_INSTANCE_MAP.put(nucleeper.getId(), sound);
                    } else {
                        sound = (NucleeperSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 2:
                if (soundEmitter instanceof NotorEntity notor) {
                    NotorHologramSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(notor.getId());
                    if (old == null || old.isStopped() || !(old instanceof NotorHologramSound hologramSound
                            && hologramSound.isSameEntity(notor))) {
                        sound = new NotorHologramSound(notor);
                        ENTITY_SOUND_INSTANCE_MAP.put(notor.getId(), sound);
                    } else {
                        sound = (NotorHologramSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 3:
                if (soundEmitter instanceof HologramProjectorBlockEntity hologramProjector) {
                    HologramProjectorSound sound;
                    AbstractTickableSoundInstance old = BLOCK_ENTITY_SOUND_INSTANCE_MAP.get(hologramProjector);
                    if (old == null || !(old instanceof HologramProjectorSound hologramSound
                            && hologramSound.isSameBlockEntity(hologramProjector)) || old.isStopped()) {
                        sound = new HologramProjectorSound(hologramProjector);
                        BLOCK_ENTITY_SOUND_INSTANCE_MAP.put(hologramProjector, sound);
                    } else {
                        sound = (HologramProjectorSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 4:
                if (soundEmitter instanceof MagnetBlockEntity magnet) {
                    MagnetSound sound;
                    AbstractTickableSoundInstance old = BLOCK_ENTITY_SOUND_INSTANCE_MAP.get(magnet);
                    if (old == null
                            || !(old instanceof MagnetSound magnetSound && magnetSound.isSameBlockEntity(magnet))
                            || old.isStopped()) {
                        sound = new MagnetSound(magnet);
                        BLOCK_ENTITY_SOUND_INSTANCE_MAP.put(magnet, sound);
                    } else {
                        sound = (MagnetSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 5:
                if (soundEmitter instanceof UnderzealotEntity underzealot) {
                    UnderzealotSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(underzealot.getId());
                    if (old == null || old.isStopped() || !(old instanceof UnderzealotSound underzealotSound
                            && underzealotSound.isSameEntity(underzealot))) {
                        sound = new UnderzealotSound(underzealot);
                        ENTITY_SOUND_INSTANCE_MAP.put(underzealot.getId(), sound);
                    } else {
                        sound = (UnderzealotSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 6:
                if (soundEmitter instanceof CorrodentEntity corrodent) {
                    CorrodentSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(corrodent.getId());
                    if (old == null || old.isStopped() || !(old instanceof CorrodentSound corrodentSound
                            && corrodentSound.isSameEntity(corrodent))) {
                        sound = new CorrodentSound(corrodent);
                        ENTITY_SOUND_INSTANCE_MAP.put(corrodent.getId(), sound);
                    } else {
                        sound = (CorrodentSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 7:
                if (soundEmitter instanceof NuclearFurnaceBlockEntity nuclearFurnace) {
                    NuclearFurnaceSound sound;
                    AbstractTickableSoundInstance old = BLOCK_ENTITY_SOUND_INSTANCE_MAP.get(nuclearFurnace);
                    if (old == null || !(old instanceof NuclearFurnaceSound furnaceSound
                            && furnaceSound.isSameBlockEntity(nuclearFurnace)) || old.isStopped()) {
                        sound = new NuclearFurnaceSound(nuclearFurnace);
                        BLOCK_ENTITY_SOUND_INSTANCE_MAP.put(nuclearFurnace, sound);
                    } else {
                        sound = (NuclearFurnaceSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 8:
                if (soundEmitter instanceof LivingEntity livingEntity) {
                    RaygunSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(livingEntity.getId());
                    if (old == null || old.isStopped() || !(old instanceof RaygunSound raygunSound && raygunSound.isSameEntity(livingEntity))) {
                        sound = new RaygunSound(livingEntity);
                        ENTITY_SOUND_INSTANCE_MAP.put(livingEntity.getId(), sound);
                    } else {
                        sound = (RaygunSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 9:
                if (soundEmitter instanceof LivingEntity livingEntity) {
                    ResistorShieldSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(livingEntity.getId());
                    if (old == null || old.isStopped() || !(old instanceof ResistorShieldSound resistorShieldSound
                            && resistorShieldSound.isSameEntity(livingEntity) && !resistorShieldSound.isAzure())) {
                        sound = new ResistorShieldSound(livingEntity, false);
                        ENTITY_SOUND_INSTANCE_MAP.put(livingEntity.getId(), sound);
                    } else {
                        sound = (ResistorShieldSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 10:
                if (soundEmitter instanceof LivingEntity livingEntity) {
                    ResistorShieldSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(livingEntity.getId());
                    if (old == null || old.isStopped() || !(old instanceof ResistorShieldSound resistorShieldSound
                            && resistorShieldSound.isSameEntity(livingEntity) && resistorShieldSound.isAzure())) {
                        sound = new ResistorShieldSound(livingEntity, true);
                        ENTITY_SOUND_INSTANCE_MAP.put(livingEntity.getId(), sound);
                    } else {
                        sound = (ResistorShieldSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 11:
                if (soundEmitter instanceof LivingEntity livingEntity) {
                    GalenaGauntletSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(livingEntity.getId());
                    if (old == null || old.isStopped() || !(old instanceof GalenaGauntletSound gauntletSound
                            && gauntletSound.isSameEntity(livingEntity))) {
                        sound = new GalenaGauntletSound(livingEntity);
                        ENTITY_SOUND_INSTANCE_MAP.put(livingEntity.getId(), sound);
                    } else {
                        sound = (GalenaGauntletSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 12:
                if (soundEmitter instanceof BoundroidEntity boundroid) {
                    BoundroidSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(boundroid.getId());
                    if (old == null || old.isStopped() || !(old instanceof BoundroidSound boundroidSound
                            && boundroidSound.isSameEntity(boundroid))) {
                        sound = new BoundroidSound(boundroid);
                        ENTITY_SOUND_INSTANCE_MAP.put(boundroid.getId(), sound);
                    } else {
                        sound = (BoundroidSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 13:
                if (soundEmitter instanceof FerrouslimeEntity ferrouslime) {
                    FerrouslimeSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(ferrouslime.getId());
                    if (old == null || old.isStopped() || !(old instanceof FerrouslimeSound ferrouslimeSound
                            && ferrouslimeSound.isSameEntity(ferrouslime))) {
                        sound = new FerrouslimeSound(ferrouslime);
                        ENTITY_SOUND_INSTANCE_MAP.put(ferrouslime.getId(), sound);
                    } else {
                        sound = (FerrouslimeSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 14:
                if (soundEmitter instanceof QuarrySmasherEntity quarrySmasher) {
                    QuarrySmasherSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(quarrySmasher.getId());
                    if (old == null || old.isStopped() || !(old instanceof QuarrySmasherSound quarrySmasherSound
                            && quarrySmasherSound.isSameEntity(quarrySmasher))) {
                        sound = new QuarrySmasherSound(quarrySmasher);
                        ENTITY_SOUND_INSTANCE_MAP.put(quarrySmasher.getId(), sound);
                    } else {
                        sound = (QuarrySmasherSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 15:
                if (soundEmitter instanceof SubmarineEntity submarine) {
                    SubmarineSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(submarine.getId());
                    if (old == null || old.isStopped() || !(old instanceof SubmarineSound submarineSound
                            && submarineSound.isSameEntity(submarine))) {
                        sound = new SubmarineSound(submarine);
                        ENTITY_SOUND_INSTANCE_MAP.put(submarine.getId(), sound);
                    } else {
                        sound = (SubmarineSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 16:
                if (soundEmitter instanceof TremorzillaEntity tremorzilla) {
                    TremorzillaBeamSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(tremorzilla.getId());
                    if (old == null || old.isStopped() || !(old instanceof TremorzillaBeamSound tremorzillaBeamSound
                            && tremorzillaBeamSound.isSameEntity(tremorzilla))) {
                        sound = new TremorzillaBeamSound(tremorzilla);
                        ENTITY_SOUND_INSTANCE_MAP.put(tremorzilla.getId(), sound);
                    } else {
                        sound = (TremorzillaBeamSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 17:
                if (soundEmitter instanceof GumWormEntity gumWorm) {
                    GumWormSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(gumWorm.getId());
                    if (old == null || old.isStopped() || !(old instanceof GumWormSound gumWormSound && gumWormSound.isSameEntity(gumWorm))) {
                        sound = new GumWormSound(gumWorm);
                        ENTITY_SOUND_INSTANCE_MAP.put(gumWorm.getId(), sound);
                    } else {
                        sound = (GumWormSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 18:
                if (soundEmitter instanceof LivingEntity livingEntity) {
                    SugarRushSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(livingEntity.getId());
                    if (old == null || old.isStopped() || !(old instanceof SugarRushSound sugarRushSound
                            && sugarRushSound.isSameEntity(livingEntity))) {
                        sound = new SugarRushSound(livingEntity);
                        ENTITY_SOUND_INSTANCE_MAP.put(livingEntity.getId(), sound);
                    } else {
                        sound = (SugarRushSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
            case 19:
                if (soundEmitter instanceof CandicornEntity candicorn) {
                    CandicornSound sound;
                    AbstractTickableSoundInstance old = ENTITY_SOUND_INSTANCE_MAP.get(candicorn.getId());
                    if (old == null || old.isStopped() || !(old instanceof CandicornSound candicornSound
                            && candicornSound.isSameEntity(candicorn))) {
                        sound = new CandicornSound(candicorn);
                        ENTITY_SOUND_INSTANCE_MAP.put(candicorn.getId(), sound);
                    } else {
                        sound = (CandicornSound) old;
                    }
                    if (!isSoundPlaying(sound) && sound.canPlaySound()) {
                        Minecraft.getInstance().getSoundManager().queueTickingSound(sound);
                    }
                }
                break;
        }
    }

    private boolean isSoundPlaying(AbstractTickableSoundInstance sound) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        SoundEngine soundEngine = ((SoundManagerAccessor) soundManager).getSoundEngine();
        SoundEngineAccessor engineAccessor = (SoundEngineAccessor) soundEngine;
        // In 1.21, tickingSounds is a List, not a Map
        return engineAccessor.getQueuedTickableSounds().contains(sound)
                || engineAccessor.getTickingSounds().contains(sound);
    }

    public void playWorldEvent(int messageId, Level level, BlockPos pos) {
        if (messageId == 0 && AcidBlock.doesBlockCorrode(level.getBlockState(pos))) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.ACID_CORROSION.get(), SoundSource.BLOCKS, 0.5F,
                    level.getRandom().nextFloat() * 0.4F + 0.8F, false);
        }
        if (messageId == 1 && level.getBlockState(pos).getBlock() instanceof ActivatedByAltar) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.ABYSSMARINE_GLOW_ON.get(), SoundSource.BLOCKS, 1.5F,
                    level.getRandom().nextFloat() * 0.4F + 0.8F, false);
        }
        if (messageId == 2 && level.getBlockState(pos).getBlock() instanceof ActivatedByAltar) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.ABYSSMARINE_GLOW_OFF.get(), SoundSource.BLOCKS, 1.5F,
                    level.getRandom().nextFloat() * 0.4F + 0.8F, false);
        }
        if (messageId == 3 && level.getBlockState(pos).is(ACBlockRegistry.DRAIN.get())) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.DRAIN_START.get(), SoundSource.BLOCKS, 1.5F, level.getRandom().nextFloat() * 0.4F + 0.8F,
                    false);
        }
        if (messageId == 4 && level.getBlockState(pos).is(ACBlockRegistry.DRAIN.get())) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.DRAIN_STOP.get(), SoundSource.BLOCKS, 1.5F, level.getRandom().nextFloat() * 0.4F + 0.8F,
                    false);
        }
        if (messageId == 5 && level.getBlockState(pos).is(ACBlockRegistry.SPELUNKERY_TABLE.get())) {
            level.playLocalSound((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D,
                    ACSoundRegistry.SPELUNKERY_TABLE_FAIL.get(), SoundSource.BLOCKS, 1.5F,
                    level.getRandom().nextFloat() * 0.4F + 0.8F, false);
            BlockParticleOption blockparticleoption = new BlockParticleOption(ParticleTypes.BLOCK,
                    Blocks.STONE.defaultBlockState());
            for (int i = 0; i < 8; i++) {
                level.addParticle(blockparticleoption, pos.getX() + level.getRandom().nextFloat(), pos.getY() + 1.0F,
                        pos.getZ() + level.getRandom().nextFloat(), 0, 0, 0);
            }
        }
        if (messageId == 6 && level.getBlockState(pos).is(ACBlockRegistry.ABYSSAL_ALTAR.get())
                && level.getBlockEntity(pos) instanceof AbyssalAltarBlockEntity altarBlock) {
            altarBlock.resetSlideAnimation();
        }
        if (messageId == 7) {
            for (int i = 0; i < 8; i++) {
                level.addParticle(ACParticleRegistry.PURPLE_WITCH_EXPLOSION.get(),
                        pos.getX() + level.getRandom().nextFloat(), pos.getY() + level.getRandom().nextFloat(),
                        pos.getZ() + level.getRandom().nextFloat(), 0, 0, 0);
            }
        }
        if (messageId == 8) {
            for (int i = 0; i < 15; i++) {
                float particleX = random.nextFloat() * 8 - 4;
                float particleY = random.nextFloat() * 8 - 4;
                float particleZ = random.nextFloat() * 8 - 4;
                level.addAlwaysVisibleParticle(
                        random.nextInt(5) == 0 ? ACParticleRegistry.FROSTMINT_EXPLOSION.get() : ParticleTypes.SNOWFLAKE,
                        true, pos.getX() + particleX, pos.getY() + particleY, pos.getZ() + particleZ, 0, 0, 0);
            }
        }
        if (messageId == 9) {
            for (int i = 0; i < 30; i++) {
                float particleX = random.nextFloat() * 4 - 2;
                float particleY = random.nextFloat() * 4 - 2;
                float particleZ = random.nextFloat() * 4 - 2;
                level.addAlwaysVisibleParticle(ParticleTypes.SNOWFLAKE, true, pos.getX() + particleX,
                        pos.getY() + particleY, pos.getZ() + particleZ, 0, 0, 0);
            }
        }
    }

    public void clearSoundCacheFor(Entity entity) {
        int id = entity.getId();
        runOnClientThread(() -> ENTITY_SOUND_INSTANCE_MAP.remove(id));
    }

    public void clearSoundCacheFor(BlockEntity entity) {
        runOnClientThread(() -> BLOCK_ENTITY_SOUND_INSTANCE_MAP.remove(entity));
    }

    /** The integrated server removes entities on its own thread, and these maps are not thread safe. */
    private static void runOnClientThread(Runnable runnable) {
        Minecraft.getInstance().execute(runnable);
    }

    public Vec3 getDarknessTrailPosFor(LivingEntity living, int pointer, float partialTick) {
        if (living.isRemoved()) {
            partialTick = 1.0F;
        }
        Vec3[] trailPositions = darknessTrailPosMap.get(living);
        if (trailPositions == null || !darknessTrailPointerMap.containsKey(living)) {
            return living.position();
        }
        int trailPointer = darknessTrailPointerMap.get(living);
        int i = trailPointer - pointer & 63;
        int j = trailPointer - pointer - 1 & 63;
        Vec3 d0 = trailPositions[j];
        Vec3 d1 = trailPositions[i].subtract(d0);
        return d0.add(d1.scale(partialTick));
    }

    public int getPlayerTime() {
        return Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.tickCount;
    }

    public void preScreenRender(GuiGraphicsExtractor guiGraphics, float partialTick) {
        float screenEffectIntensity = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float watcherPossessionStrength = getPossessionStrengthAmount(partialTick);
        float nukeFlashAmount = getNukeFlashAmount(partialTick);
        if (nukeFlashAmount > 0 && (AlexsCaves.CLIENT_CONFIG.nuclearBombFlash.get())) {
            blitFullScreen(guiGraphics, ClientProxy.BOMB_FLASH, nukeFlashAmount * screenEffectIntensity);
        }
        if (watcherPossessionStrength > 0) {
            blitFullScreen(guiGraphics, ClientProxy.WATCHER_EFFECT, watcherPossessionStrength * screenEffectIntensity);
        }
    }

    private static void blitFullScreen(GuiGraphicsExtractor guiGraphics, Identifier texture, float alpha) {
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        guiGraphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, 0.0F, 0.0F, screenWidth, screenHeight, screenWidth, screenHeight, ARGB.white(Math.clamp(alpha, 0.0F, 1.0F)));
    }

    public boolean isFirstPersonPlayer(Entity entity) {
        return entity.equals(Minecraft.getInstance().getCameraEntity())
                && Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    public void openBookGUI(ItemStack itemStackIn) {
        Minecraft.getInstance().gui.setScreen(new CaveBookScreen());
    }

    @Override
    public Vec3 getCameraRotation() {
        return Vec3.ZERO;
    }

    public void setPrimordialBossActive(Level level, int id, boolean active) {
        if (level.isClientSide()) {
            primordialBossActive = active;
            if (!active && id != -1) {
                Minecraft.getInstance().getMusicManager().stopPlaying(ACMusics.LUXTRUCTOSAURUS_BOSS_MUSIC);
            }
        } else {
            super.setPrimordialBossActive(level, id, active);
        }
    }

    public boolean isPrimordialBossActive(Level level) {
        return level.isClientSide() ? primordialBossActive : super.isPrimordialBossActive(level);
    }

    public static Vec3 processSkyColor(Vec3 colorIn, float partialTick) {
        float primordialAmount = AlexsCaves.PROXY.getPrimordialBossActiveAmount(partialTick);
        if (primordialAmount > 0.0F) {
            Vec3 targetColor = new Vec3(0.2F, 0.15F, 0.1F);
            colorIn = colorIn.add(targetColor.subtract(colorIn).scale(primordialAmount));
        }
        return colorIn;
    }

    public void removeBossBarRender(UUID bossBar) {
        bossBarRenderTypes.remove(bossBar);
    }

    public void setBossBarRender(UUID bossBar, int renderType) {
        bossBarRenderTypes.put(bossBar, renderType);
    }

    public boolean isTickRateModificationActive(Level level) {
        return ClientTickRateTracker.getForClient(Minecraft.getInstance()).getClientTickRate() != 50;
    }

    @Override
    public boolean isFarFromCamera(double x, double y, double z) {
        return Minecraft.getInstance().gameRenderer.mainCamera().position().distanceToSqr(x, y, z) >= 256.0D;
    }

    public void renderVanillaMapDecoration(MapDecoration mapDecoration, int index) {
        ClientEvents.renderVanillaMapDecoration(mapDecoration, index + 1);
    }
}
