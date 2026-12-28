package com.github.alexmodguy.alexscaves.client.event;

import com.github.alexmodguy.alexscaves.server.item.ClientTickingItem;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.neoforged.neoforge.event.level.LevelEvent;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.gui.ACAdvancementTabs;
import com.github.alexmodguy.alexscaves.client.render.blockentity.AmbersolBlockRenderer;
import com.github.alexmodguy.alexscaves.client.render.blockentity.HologramProjectorBlockRenderer;
import com.github.alexmodguy.alexscaves.client.render.entity.CorrodentRenderer;
import com.github.alexmodguy.alexscaves.client.render.entity.LicowitchRenderer;
import com.github.alexmodguy.alexscaves.client.render.entity.SubmarineRenderer;
import com.github.alexmodguy.alexscaves.client.render.item.RaygunRenderHelper;
import com.github.alexmodguy.alexscaves.client.render.misc.CaveMapRenderer;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.fluid.ACFluidRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.BeholderEyeEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.NuclearBombEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.SubmarineEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.*;
import com.github.alexmodguy.alexscaves.server.entity.util.*;
import com.github.alexmodguy.alexscaves.server.item.*;
import com.github.alexmodguy.alexscaves.server.level.biome.ACBiomeRegistry;
import com.github.alexmodguy.alexscaves.server.level.biome.BiomeSampler;
import com.github.alexmodguy.alexscaves.server.misc.ACVanillaMapUtil;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.github.alexmodguy.alexscaves.server.potion.DarknessIncarnateEffect;
import com.github.alexmodguy.alexscaves.server.potion.DeepsightEffect;
import com.github.alexmodguy.alexscaves.lib.client.event.EventGetOutlineColor;
import com.github.alexmodguy.alexscaves.lib.client.event.EventPosePlayerHand;
import com.github.alexmodguy.alexscaves.lib.client.tick.ClientTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.tick.TickRateTracker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.advancements.AdvancementHolder;
import com.github.alexmodguy.alexscaves.mixin.client.AdvancementTabAccessor;
import com.github.alexmodguy.alexscaves.mixin.client.AdvancementWidgetAccessor;
import com.github.alexmodguy.alexscaves.mixin.client.AdvancementsScreenAccessor;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.*;
import net.minecraft.client.gui.Hud;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
// NeoForge 1.21 tick events are now in net.neoforged.neoforge.event.tick.*
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.util.TriState;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

import com.github.alexmodguy.alexscaves.mixin.client.CameraAccessor;
import com.github.alexmodguy.alexscaves.mixin.client.HudAccessor;

import java.util.Arrays;
import java.util.UUID;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class ClientEvents {

    private static final Identifier POTION_EFFECT_HUD_OVERLAYS = Identifier
            .fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/potion_effect_hud_overlays.png");
    private static final Identifier BOSS_BAR_HUD_OVERLAYS = Identifier
            .fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/boss_bar_hud_overlays.png");
    private static final Identifier DINOSAUR_HUD_OVERLAYS = Identifier
            .fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/dinosaur_hud_overlays.png");
    private static final Identifier ARMOR_HUD_OVERLAYS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/misc/armor_hud_overlays.png");
    private static final Identifier SUBMARINE_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "submarine_light");
    private static final Identifier WATCHER_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "watcher_perspective");
    private static final Identifier SUGAR_RUSH_SHADER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "sugar_rush");
    private static final Identifier TRAIL_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/particle/teletor_trail.png");

    private static float lastSampledFogNearness = 0.0F;
    private static float lastSampledWaterFogFarness = 0.0F;
    private static Vec3 lastSampledFogColor = Vec3.ZERO;
    private static Vec3 lastSampledWaterFogColor = Vec3.ZERO;

    public static PoseStack lastVanillaMapPoseStack;
    public static SubmitNodeCollector lastVanillaMapRenderBuffer;
    public static int lastVanillaMapRenderPackedLight;
    private static final RenderType UNDERGROUND_CABIN_MAP_ICONS = RenderTypes.text(
            Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/underground_cabin_map_icons.png"));

    /** Called after the game rotates the body of a living entity. */
    public static void setupEntityRotations(LivingEntity entity, PoseStack poseStack, float bodyYRot, float partialTicks) {
        if (entity instanceof MagneticEntityAccessor magnetic) {
            float width = entity.getBbWidth();
            float height = entity.getBbHeight();
            float progress = magnetic.getAttachmentProgress(partialTicks);
            float prevProg = 1F - progress;
            float bodyRot = 180.0F - bodyYRot;
            if (magnetic.getMagneticAttachmentFace().getAxis() != Direction.Axis.Y) {
                poseStack.mulPose(Axis.YN.rotationDegrees(bodyRot));
            }
            rotateForAngle(entity, poseStack, magnetic.getPrevMagneticAttachmentFace(), prevProg,
                    width, height);
            rotateForAngle(entity, poseStack, magnetic.getMagneticAttachmentFace(), progress,
                    width, height);
        }
    }

    /** Hidden players are cancelled here already, or listeners of the player event still draw what they attach to them. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void preRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        if (ClientProxy.getRenderedEntity(event.getRenderState()) instanceof Player player && ClientProxy.blockedEntityRenders.contains(player.getUUID()) && !AlexsCaves.PROXY.isFirstPersonPlayer(player)) {
            postLivingEvent(event);
            ClientProxy.blockedEntityRenders.remove(player.getUUID());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void preRenderLiving(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (ClientProxy.getRenderedEntity(event.getRenderState()) instanceof LivingEntity entity && shouldHideLiving(entity)) {
            postLivingEvent(event);
            event.setCanceled(true);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void postLivingEvent(RenderLivingEvent event) {
        NeoForge.EVENT_BUS.post(new RenderLivingEvent.Post(event.getRenderState(), event.getRenderer(), event.getPartialTick(), event.getPoseStack(), event.getSubmitNodeCollector()));
    }

    /** Whether something else draws the entity in this frame. Asking takes it out of the hidden ones. */
    public static boolean shouldHideLiving(LivingEntity entity) {
        if (ClientProxy.blockedEntityRenders.contains(entity.getUUID())) {
            boolean hidden = !AlexsCaves.PROXY.isFirstPersonPlayer(entity);
            ClientProxy.blockedEntityRenders.remove(entity.getUUID());
            return hidden;
        }
        return false;
    }

    @SubscribeEvent
    public void postRenderLiving(RenderLivingEvent.Post<?, ?, ?> event) {
        if (ClientProxy.getRenderedEntity(event.getRenderState()) instanceof LivingEntity entity) {
            try (SubmittingBufferSource source = new SubmittingBufferSource(event.getSubmitNodeCollector())) {
                renderLivingEffects(entity, event.getPartialTick(), event.getPoseStack(), source, event.getRenderState().lightCoords);
            }
        }
    }

    /** The raygun ray and the darkness trail of an entity that was just drawn. */
    public static void renderLivingEffects(LivingEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource source, int packedLightIn) {
        if (entity != Minecraft.getInstance().getCameraEntity() || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            RaygunRenderHelper.renderRaysFor(entity, entity.getPosition(partialTick), poseStack,
                    source, partialTick, false, 0);
        }
        if (entity.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE) && entity.isAlive()) {
            Vec3 trailOffset = new Vec3(0, entity.getBbHeight() * 0.5F, 0);
            double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
            double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
            double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
            int samples = 0;
            int sampleSize = 60;
            float trailHeight = entity.getBbHeight() * 0.8F;
            Vec3 topAngleVec = new Vec3(0, trailHeight, 0);
            Vec3 bottomAngleVec = new Vec3(0, -trailHeight, 0);
            Vec3 drawFrom = trailOffset;
            VertexConsumer vertexconsumer = source
                    .getBuffer(RenderTypes.entityTranslucent(TRAIL_TEXTURE));
            float trailA = DarknessIncarnateEffect.getIntensity(entity, partialTick, 20F);
            while (samples < sampleSize) {
                Vec3 sample = AlexsCaves.PROXY.getDarknessTrailPosFor(entity, samples + 5, partialTick)
                        .subtract(x, y, z).add(trailOffset);
                float u1 = samples / (float) sampleSize;
                float u2 = u1 + 1 / (float) sampleSize;

                Vec3 draw1 = drawFrom;
                Vec3 draw2 = sample;

                PoseStack.Pose posestack$pose = poseStack.last();
                Matrix4f matrix4f = posestack$pose.pose();
                Matrix3f matrix3f = posestack$pose.normal();

                vertexconsumer
                        .addVertex(matrix4f, (float) draw1.x + (float) bottomAngleVec.x,
                                (float) draw1.y + (float) bottomAngleVec.y, (float) draw1.z + (float) bottomAngleVec.z)
                        .setColor(0, 0, 0, trailA).setUv(u1, 1F).setOverlay(NO_OVERLAY).setLight(packedLightIn)
                        .setNormal(0.0F, 1.0F, 0.0F);
                vertexconsumer
                        .addVertex(matrix4f, (float) draw2.x + (float) bottomAngleVec.x,
                                (float) draw2.y + (float) bottomAngleVec.y, (float) draw2.z + (float) bottomAngleVec.z)
                        .setColor(0, 0, 0, trailA).setUv(u2, 1F).setOverlay(NO_OVERLAY).setLight(packedLightIn)
                        .setNormal(0.0F, 1.0F, 0.0F);
                vertexconsumer
                        .addVertex(matrix4f, (float) draw2.x + (float) topAngleVec.x,
                                (float) draw2.y + (float) topAngleVec.y, (float) draw2.z + (float) topAngleVec.z)
                        .setColor(0, 0, 0, trailA).setUv(u2, 0).setOverlay(NO_OVERLAY).setLight(packedLightIn)
                        .setNormal(0.0F, 1.0F, 0.0F);
                vertexconsumer
                        .addVertex(matrix4f, (float) draw1.x + (float) topAngleVec.x,
                                (float) draw1.y + (float) topAngleVec.y, (float) draw1.z + (float) topAngleVec.z)
                        .setColor(0, 0, 0, trailA).setUv(u1, 0).setOverlay(NO_OVERLAY).setLight(packedLightIn)
                        .setNormal(0.0F, 1.0F, 0.0F);
                samples++;
                drawFrom = sample;
            }
        }
    }

    private static void updateShader(Identifier resourceLocation, boolean active) {
        GameRenderer renderer = Minecraft.getInstance().gameRenderer;
        boolean loaded = resourceLocation.equals(renderer.currentPostEffect());
        if (active && !loaded) {
            renderer.setPostEffect(resourceLocation);
        } else if (!active && loaded) {
            renderer.checkEntityPostEffect(null);
        }
    }

    @SubscribeEvent
    public void preRenderFrame(RenderFrameEvent.Pre event) {
        Entity player = Minecraft.getInstance().getCameraEntity();
        if (Minecraft.getInstance().level == null || player == null) {
            return;
        }
        boolean firstPerson = Minecraft.getInstance().options.getCameraType().isFirstPerson();
        boolean submarine = firstPerson && player.isPassenger() && player.getVehicle() instanceof SubmarineEntity submarineEntity
                && SubmarineRenderer.isFirstPersonFloodlightsMode(submarineEntity);
        boolean watcher = !submarine && (firstPerson && player instanceof PossessesCamera || player instanceof LivingEntity afflicted
                && afflicted.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE));
        boolean sugarRush = !submarine && !watcher && player instanceof LivingEntity afflicted && afflicted.hasEffect(ACEffectRegistry.SUGAR_RUSH)
                && AlexsCaves.CLIENT_CONFIG.sugarRushSaturationEffect.get();
        if (submarine) {
            PostEffectRegistry.renderLevelEffectForNextTick(SUBMARINE_SHADER);
        }
        updateShader(WATCHER_SHADER, watcher);
        updateShader(SUGAR_RUSH_SHADER, sugarRush);
    }

    @SubscribeEvent
    public void submitLevelGeometry(SubmitCustomGeometryEvent event) {
        Entity player = Minecraft.getInstance().getCameraEntity();
        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        PoseStack poseStack = event.getPoseStack();
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int renderTick = (int) Minecraft.getInstance().level.getGameTime();
        if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && player instanceof LivingEntity living) {
            try (SubmittingBufferSource source = new SubmittingBufferSource(collector)) {
                Vec3 cameraPos = camera.position();
                RaygunRenderHelper.renderRaysFor(living, cameraPos, poseStack, source, partialTick, true, 2);
                RaygunRenderHelper.renderRaysFor(living, cameraPos, poseStack, source, partialTick, true, 1);
            }
        }
        HologramProjectorBlockRenderer.renderEntireBatch(collector, poseStack, renderTick, camera, partialTick);
        CorrodentRenderer.renderEntireBatch(collector, poseStack, renderTick, camera, partialTick);
        LicowitchRenderer.renderEntireBatch(collector, poseStack, renderTick, camera, partialTick);
        if (AlexsCaves.CLIENT_CONFIG.ambersolShines.get()) {
            AmbersolBlockRenderer.renderEntireBatch(collector, poseStack, renderTick, camera, partialTick);
        }
    }

    @SubscribeEvent
    public void computeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Entity player = Minecraft.getInstance().getCameraEntity();
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (player instanceof PossessesCamera watcherEntity) {
            Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
        }
        // Screen shake logic has been moved to CameraMixin because ComputeCameraAngles
        // event fires BEFORE setPosition() in Camera.setup(), causing move() effects to be overwritten
        if (player != null && player.isPassenger() && player.getVehicle() instanceof SubmarineEntity
                && event.getCamera().isDetached()) {
            CameraAccessor cameraAccessor = (CameraAccessor) event.getCamera();
            cameraAccessor.invokeMove(-cameraAccessor.invokeGetMaxZoom(4.0F), 0, 0);
        }
        if (player != null && player.isPassenger() && player.getVehicle() instanceof TremorsaurusEntity
                && event.getCamera().isDetached()) {
            CameraAccessor cameraAccessor = (CameraAccessor) event.getCamera();
            cameraAccessor.invokeMove(-cameraAccessor.invokeGetMaxZoom(2.0F), 0, 0);
        }
        if (player != null && player.isPassenger() && player.getVehicle() instanceof AtlatitanEntity
                && event.getCamera().isDetached()) {
            CameraAccessor cameraAccessor = (CameraAccessor) event.getCamera();
            cameraAccessor.invokeMove(-cameraAccessor.invokeGetMaxZoom(4.0F), 0, 0);
        }
        if (player != null && player.isPassenger() && player.getVehicle() instanceof TremorzillaEntity
                && event.getCamera().isDetached()) {
            CameraAccessor cameraAccessor = (CameraAccessor) event.getCamera();
            cameraAccessor.invokeMove(-cameraAccessor.invokeGetMaxZoom(10.0F), 0, 0);
        }
        if (player != null && player.isPassenger() && player.getVehicle() instanceof GumWormSegmentEntity
                && event.getCamera().isDetached()) {
            CameraAccessor cameraAccessor = (CameraAccessor) event.getCamera();
            cameraAccessor.invokeMove(-cameraAccessor.invokeGetMaxZoom(12.0F), 0, 0);
        }
        if (player != null && player instanceof LivingEntity livingEntity
                && livingEntity.hasEffect(ACEffectRegistry.STUNNED)) {
            event.setRoll((float) (Math.sin((player.tickCount + partialTick) * 0.2F) * 10F));
        }
        Direction dir = MagnetUtil.getEntityMagneticDirection(player);

    }

    @SubscribeEvent
    public void clientLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        if (!entity.level().isClientSide()) {
            return;
        }
        if (entity.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE) && entity.isAlive()) {
            int trailPointer = ClientProxy.darknessTrailPointerMap.getOrDefault(entity, -1);
            Vec3 latest = entity.position();
            if (ClientProxy.darknessTrailPosMap.get(entity) == null) {
                Vec3[] trailPositions = new Vec3[64];
                if (trailPointer == -1) {
                    Arrays.fill(trailPositions, latest);
                }
                ClientProxy.darknessTrailPosMap.put(entity, trailPositions);
            }
            if (++trailPointer == ClientProxy.darknessTrailPosMap.get(entity).length) {
                trailPointer = 0;
            }
            ClientProxy.darknessTrailPointerMap.put(entity, trailPointer);
            Vec3[] vector3ds = ClientProxy.darknessTrailPosMap.get(entity);
            vector3ds[trailPointer] = latest;
            ClientProxy.darknessTrailPosMap.put(entity, vector3ds);
        } else if (ClientProxy.darknessTrailPosMap.containsKey(entity)) {
            ClientProxy.darknessTrailPosMap.remove(entity);
            ClientProxy.darknessTrailPointerMap.remove(entity);
        }
    }

    @SubscribeEvent
    public void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof PossessesCamera) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof PossessesCamera) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPreRenderGuiOverlay(RenderGuiLayerEvent.Pre event) {
        Entity player = Minecraft.getInstance().getCameraEntity();
        if (player instanceof PossessesCamera && (event.getName().equals(VanillaGuiLayers.CROSSHAIR)
                || isContextualBar(event.getName())
                || event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME))) {
            event.setCanceled(true);
        }
        // the jump meter is shown in the same layer as the experience bar
        if (player != null && player.getVehicle() instanceof RidingMeterMount dinosaur && dinosaur.hasRidingMeter()
                && isContextualBar(event.getName()) && Minecraft.getInstance().player.jumpableVehicle() == null) {
            event.setCanceled(true);
        }
    }

    private static boolean isContextualBar(Identifier layer) {
        return layer.equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND) || layer.equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR);
    }

    @SubscribeEvent
    public void onPoseHand(EventPosePlayerHand event) {
        LivingEntity player = (LivingEntity) event.getEntityIn();
        float f = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float rightHandResistorShieldUseProgress = 0.0F;
        float leftHandResistorShieldUseProgress = 0.0F;
        float rightHandGalenaGauntletUseProgress = 0.0F;
        float leftHandGalenaGauntletUseProgress = 0.0F;
        float rightHandSpearUseProgress = 0.0F;
        float leftHandSpearUseProgress = 0.0F;
        float rightHandRaygunUseProgress = 0.0F;
        float leftHandRaygunUseProgress = 0.0F;
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ResistorShieldItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                rightHandResistorShieldUseProgress = Math.max(rightHandResistorShieldUseProgress,
                        ResistorShieldItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            } else {
                leftHandResistorShieldUseProgress = Math.max(leftHandResistorShieldUseProgress,
                        ResistorShieldItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            }
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ResistorShieldItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                leftHandResistorShieldUseProgress = Math.max(leftHandResistorShieldUseProgress,
                        ResistorShieldItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            } else {
                rightHandResistorShieldUseProgress = Math.max(rightHandResistorShieldUseProgress,
                        ResistorShieldItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            }
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof GalenaGauntletItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                rightHandGalenaGauntletUseProgress = Math.max(rightHandGalenaGauntletUseProgress,
                        GalenaGauntletItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            } else {
                leftHandGalenaGauntletUseProgress = Math.max(leftHandGalenaGauntletUseProgress,
                        GalenaGauntletItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            }
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof GalenaGauntletItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                leftHandGalenaGauntletUseProgress = Math.max(leftHandGalenaGauntletUseProgress,
                        GalenaGauntletItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            } else {
                rightHandGalenaGauntletUseProgress = Math.max(rightHandGalenaGauntletUseProgress,
                        GalenaGauntletItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            }
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof SpearItem && player.isUsingItem()
                && player.getUseItemRemainingTicks() > 0) {
            float f7 = (player.getItemInHand(InteractionHand.MAIN_HAND).getUseDuration(player)
                    - ((float) player.getUseItemRemainingTicks() - f + 1.0F))
                    / 10.0F;
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                rightHandSpearUseProgress = Math.max(rightHandSpearUseProgress, f7);
            } else {
                leftHandSpearUseProgress = Math.max(leftHandSpearUseProgress, f7);
            }
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof SpearItem && player.isUsingItem()
                && player.getUseItemRemainingTicks() > 0) {
            float f7 = (player.getItemInHand(InteractionHand.OFF_HAND).getUseDuration(player)
                    - ((float) player.getUseItemRemainingTicks() - f + 1.0F))
                    / 10.0F;
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                leftHandSpearUseProgress = Math.max(leftHandSpearUseProgress, f7);
            } else {
                rightHandSpearUseProgress = Math.max(rightHandSpearUseProgress, f7);
            }
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof RaygunItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                rightHandRaygunUseProgress = Math.max(rightHandRaygunUseProgress,
                        RaygunItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            } else {
                leftHandRaygunUseProgress = Math.max(leftHandRaygunUseProgress,
                        RaygunItem.getLerpedUseTime(player.getItemInHand(InteractionHand.MAIN_HAND), f));
            }
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof RaygunItem) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                leftHandRaygunUseProgress = Math.max(leftHandRaygunUseProgress,
                        RaygunItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            } else {
                rightHandRaygunUseProgress = Math.max(rightHandRaygunUseProgress,
                        RaygunItem.getLerpedUseTime(player.getItemInHand(InteractionHand.OFF_HAND), f));
            }
        }
        if (player.isPassenger() && player.getVehicle() instanceof SubterranodonEntity subterranodon) {
            float flight = subterranodon.getFlyProgress(f) - subterranodon.getHoverProgress(f);
            if (flight > 0.0F) {
                event.getModel().leftArm.xRot = -(float) Math.toRadians(180F) * flight;
                event.getModel().leftArm.zRot = (float) Math.toRadians(-10F) * flight;
                event.getModel().rightArm.xRot = -(float) Math.toRadians(180F) * flight;
                event.getModel().rightArm.zRot = (float) Math.toRadians(10F) * flight;
            }
            event.setResult(TriState.TRUE);
        }
        if (leftHandResistorShieldUseProgress > 0.0F) {
            float useProgress = Math.min(10F, leftHandResistorShieldUseProgress) / 10F;
            float useProgressTurn = Math.min(useProgress * 4F, 1F);
            float useProgressUp = (float) Math.sin(useProgress * Math.PI);
            float armTilt = player.isCrouching() ? 120F : 80F;
            event.getModel().leftArm.xRot = -(float) Math.toRadians(armTilt)
                    - (float) Math.toRadians(80F) * useProgressUp;
            event.getModel().leftArm.yRot = (float) Math.toRadians(20F) * useProgressTurn;
            event.setResult(TriState.TRUE);
        }
        if (rightHandResistorShieldUseProgress > 0.0F) {
            float useProgress = Math.min(10F, rightHandResistorShieldUseProgress) / 10F;
            float useProgressTurn = Math.min(useProgress * 4F, 1F);
            float useProgressUp = (float) Math.sin(useProgress * Math.PI);
            float armTilt = player.isCrouching() ? 120F : 80F;
            event.getModel().rightArm.xRot = -(float) Math.toRadians(armTilt)
                    - (float) Math.toRadians(80F) * useProgressUp;
            event.getModel().rightArm.yRot = -(float) Math.toRadians(20F) * useProgressTurn;
            event.setResult(TriState.TRUE);
        }
        if (leftHandGalenaGauntletUseProgress > 0.0F) {
            float useProgress = Math.min(5F, leftHandGalenaGauntletUseProgress) / 5F;
            event.getModel().leftArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(80F)) * useProgress;
            event.getModel().leftArm.yRot = event.getModel().head.yRot * useProgress;
            event.setResult(TriState.TRUE);
        }
        if (rightHandGalenaGauntletUseProgress > 0.0F) {
            float useProgress = Math.min(5F, rightHandGalenaGauntletUseProgress) / 5F;
            event.getModel().rightArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(80F)) * useProgress;
            event.getModel().rightArm.yRot = event.getModel().head.yRot * useProgress;
            event.setResult(TriState.TRUE);
        }
        if (leftHandSpearUseProgress > 0.0F) {
            float useProgress = Math.min(1F, leftHandSpearUseProgress);
            float useProgressMiddle = (float) Math.sin(useProgress * Math.PI);
            event.getModel().leftArm.xRot = useProgress * ((float) Math.toRadians(-180F) + event.getModel().head.xRot);
            event.getModel().leftArm.yRot = useProgressMiddle
                    * ((float) Math.toRadians(-25F) - event.getModel().head.yRot);
            event.getModel().leftArm.zRot = useProgress * (float) Math.toRadians(50F) - (float) Math.toRadians(25F);
            event.setResult(TriState.TRUE);
        }
        if (rightHandSpearUseProgress > 0.0F) {
            float useProgress = Math.min(1F, rightHandSpearUseProgress);
            float useProgressMiddle = (float) Math.sin(useProgress * Math.PI);
            event.getModel().rightArm.xRot = useProgress * ((float) Math.toRadians(-180F) + event.getModel().head.xRot);
            event.getModel().rightArm.yRot = useProgressMiddle
                    * ((float) Math.toRadians(25F) - event.getModel().head.yRot);
            event.getModel().rightArm.zRot = useProgress * -(float) Math.toRadians(50F) + (float) Math.toRadians(25F);
            event.setResult(TriState.TRUE);
        }
        if (event.getEntityIn().getVehicle() instanceof NuclearBombEntity) {
            float ageInTicks = event.getEntityIn().tickCount + f;
            event.getModel().rightArm.xRot = (float) Math.toRadians(-170F);
            event.getModel().rightArm.yRot = (float) Math.toRadians(100F)
                    + (float) Math.cos(ageInTicks * 0.35F) * (float) Math.toRadians(20F);
            event.getModel().rightArm.zRot = (float) Math.sin(ageInTicks * 0.35F) * (float) Math.toRadians(50F)
                    - (float) Math.toRadians(70F);
            event.getModel().leftArm.yRot = (float) Math.toRadians(30F);
            event.setResult(TriState.TRUE);
        }
        if (leftHandRaygunUseProgress > 0.0F) {
            float useProgress = Math.min(5F, leftHandRaygunUseProgress) / 5F;
            event.getModel().leftArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(80F)) * useProgress;
            event.getModel().leftArm.yRot = event.getModel().head.yRot * useProgress;
            event.getModel().leftArm.zRot = 0;
            event.setResult(TriState.TRUE);
        }
        if (rightHandRaygunUseProgress > 0.0F) {
            float useProgress = Math.min(5F, rightHandRaygunUseProgress) / 5F;
            event.getModel().rightArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(80F)) * useProgress;
            event.getModel().rightArm.yRot = event.getModel().head.yRot * useProgress;
            event.getModel().rightArm.zRot = 0;
            event.setResult(TriState.TRUE);
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ShotGumItem
                && ShotGumItem.shouldBeHeldUpright(player.getItemInHand(InteractionHand.MAIN_HAND))) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                event.getModel().rightArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(70F));
                event.getModel().rightArm.yRot = event.getModel().head.yRot;
                event.getModel().rightArm.zRot = 0;
                event.getModel().leftArm.xRot = event.getModel().head.xRot - (float) Math.toRadians(70F);
                event.getModel().leftArm.yRot = event.getModel().head.yRot + (float) Math.toRadians(40F);
                event.getModel().leftArm.zRot = (float) Math.toRadians(20F);
            } else {
                event.getModel().leftArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(70F));
                event.getModel().leftArm.yRot = event.getModel().head.yRot;
                event.getModel().leftArm.zRot = 0;
                event.getModel().rightArm.xRot = event.getModel().head.xRot - (float) Math.toRadians(70F);
                event.getModel().rightArm.yRot = event.getModel().head.yRot + (float) Math.toRadians(-40F);
                event.getModel().rightArm.zRot = (float) Math.toRadians(-20F);
            }
            event.setResult(TriState.TRUE);
        }
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ShotGumItem
                && ShotGumItem.shouldBeHeldUpright(player.getItemInHand(InteractionHand.OFF_HAND))) {
            if (player.getMainArm() == HumanoidArm.RIGHT) {
                event.getModel().leftArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(70F));
                event.getModel().leftArm.yRot = event.getModel().head.yRot;
                event.getModel().leftArm.zRot = 0;
                event.getModel().rightArm.xRot = event.getModel().head.xRot - (float) Math.toRadians(70F);
                event.getModel().rightArm.yRot = event.getModel().head.yRot + (float) Math.toRadians(-40F);
                event.getModel().rightArm.zRot = (float) Math.toRadians(-20F);

            } else {
                event.getModel().rightArm.xRot = (event.getModel().head.xRot - (float) Math.toRadians(70F));
                event.getModel().rightArm.yRot = event.getModel().head.yRot;
                event.getModel().rightArm.zRot = 0;
                event.getModel().leftArm.xRot = event.getModel().head.xRot - (float) Math.toRadians(70F);
                event.getModel().leftArm.yRot = event.getModel().head.yRot + (float) Math.toRadians(40F);
                event.getModel().leftArm.zRot = (float) Math.toRadians(20F);
            }
            event.setResult(TriState.TRUE);
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof CandyCaneHookItem
                && CandyCaneHookItem.isActive(player.getItemInHand(InteractionHand.MAIN_HAND))
                && player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof CandyCaneHookItem
                && CandyCaneHookItem.isActive(player.getItemInHand(InteractionHand.OFF_HAND))
                && player.getVehicle() instanceof GumWormSegmentEntity) {
            float rightWiggle = -Math.min(player.xxa, 0F)
                    * (float) Math.sin(player.tickCount + AlexsCaves.PROXY.getPartialTicks()) * 25;
            float leftWiggle = Math.max(player.xxa, 0F)
                    * (float) Math.sin(player.tickCount + AlexsCaves.PROXY.getPartialTicks()) * 25;
            event.getModel().rightArm.xRot = (float) Math.toRadians(-100F + rightWiggle);
            event.getModel().leftArm.xRot = (float) Math.toRadians(-100F + leftWiggle);
            event.getModel().rightArm.yRot = (float) Math.toRadians(20F);
            event.getModel().leftArm.yRot = (float) Math.toRadians(-20F);
            event.getModel().rightLeg.xRot = (float) Math.toRadians(-20F);
            event.getModel().leftLeg.xRot = (float) Math.toRadians(20F);
            event.setResult(TriState.TRUE);
        }
        if (event.getResult() != TriState.TRUE && player.hasEffect(ACEffectRegistry.SUGAR_RUSH)
                && !AlexsCaves.PROXY.isFirstPersonPlayer(player)) {
            float speedModifier = 0.35F;
            if (AlexsCaves.COMMON_CONFIG.sugarRushSlowsTime.get()
                    && AlexsCaves.PROXY.isTickRateModificationActive(Minecraft.getInstance().level)) {
                float tickRate = ClientTickRateTracker.getForClient(Minecraft.getInstance()).getClientTickRate()
                        / 50.0F;
                speedModifier *= tickRate;
            }
            float deltaSpeed = 1.0F;
            float partialTicks = AlexsCaves.PROXY.getPartialTicks();
            float walkPos = player.walkAnimation.position(partialTicks);
            float walkSpeed = player.walkAnimation.speed(partialTicks);
            float headXRot = player.getViewXRot(partialTicks);
            float headYRot = Mth.lerp(partialTicks, player.yHeadRotO, player.yHeadRot)
                    - Mth.lerp(partialTicks, player.yBodyRotO, player.yBodyRot);
            event.getModel().rightArm.xRot = Mth.cos(walkPos * speedModifier + (float) Math.PI * 0.5F) * 2.0F
                    * walkSpeed * 0.5F / deltaSpeed;
            event.getModel().leftArm.xRot = Mth.cos(walkPos * speedModifier) * 2.0F * walkSpeed * 0.5F / deltaSpeed;
            event.getModel().rightArm.zRot = (Mth.sin(walkPos * -speedModifier + (float) Math.PI * 0.5F) + 2.5F) * 1.5F
                    * walkSpeed * 0.5F / deltaSpeed;
            event.getModel().leftArm.zRot = (Mth.sin(walkPos * -speedModifier) - 2.5F) * 1.5F * walkSpeed * 0.5F
                    / deltaSpeed;
            event.getModel().head.xRot = headXRot * ((float) Math.PI / 180F)
                    + Mth.cos(walkPos * speedModifier + (float) Math.PI) * 1.0F * walkSpeed * 0.5F / deltaSpeed;
            event.getModel().head.yRot = headYRot * ((float) Math.PI / 180F)
                    + Mth.sin(walkPos * speedModifier + (float) Math.PI) * 1.0F * walkSpeed * 0.5F / deltaSpeed;
            event.getModel().leftLeg.xRot = Mth.cos(walkPos * speedModifier + (float) Math.PI) * 4.0F * walkSpeed * 0.5F
                    / deltaSpeed;
            event.getModel().rightLeg.xRot = Mth.cos(walkPos * speedModifier) * 4.0F * walkSpeed * 0.5F / deltaSpeed;
            event.setResult(TriState.TRUE);
        }
    }

    @SubscribeEvent
    public void onPostRenderGuiOverlay(RenderGuiLayerEvent.Post event) {
        // with F1 and a screen open the layers are skipped, but this event still fires
        if (Minecraft.getInstance().gui.hud.isHidden()) {
            return;
        }
        Player player = AlexsCaves.PROXY.getClientSidePlayer();
        int hudY = 0;
        if (event.getName().equals(VanillaGuiLayers.HOTBAR) && player.getVehicle() instanceof RidingMeterMount mount
                && mount.hasRidingMeter()) {
            int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            Hud gui = Minecraft.getInstance().gui.hud;
            int forgeGuiY = Math.max(gui.leftHeight, gui.rightHeight);
            if (player.getArmorValue() > 0 && mount instanceof SubterranodonEntity) {
                forgeGuiY += 25;
            }
            if (forgeGuiY < 53) {
                forgeGuiY = 53;
            }
            int j = screenWidth / 2 - AlexsCaves.CLIENT_CONFIG.subterranodonIndicatorX.get();
            int k = screenHeight - forgeGuiY - AlexsCaves.CLIENT_CONFIG.subterranodonIndicatorY.get();
            float f = mount.getMeterAmount();
            float invProgress = 1 - f;
            int uOffset = 0;
            int vOffset = 0;
            int dinoHeight = 31;
            if (mount instanceof TremorsaurusEntity) {
                vOffset = 63;
                k += 5;
                hudY = 20;
            } else if (mount instanceof AtlatitanEntity) {
                vOffset = 126;
                dinoHeight = 32;
                k += 3;
                hudY = 40;
            } else if (mount instanceof TremorzillaEntity tremorzilla) {
                vOffset = 193;
                if (tremorzilla.isPowered() && !tremorzilla.isFiring() && tremorzilla.getSpikesDownAmount() > 0) {
                    if (tremorzilla.tickCount / 2 % 2 == 1) {
                        vOffset = 251;
                    }
                    invProgress = 1F;
                }
                dinoHeight = 29;
                k += 5;
                hudY = 20;
            } else if (mount instanceof CandicornEntity) {
                vOffset = 280;
                dinoHeight = 25;
                hudY = 40;
                k += 4;
            } else {
                hudY = 40;
            }
            event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, DINOSAUR_HUD_OVERLAYS, j, k, uOffset, vOffset + dinoHeight, 43, dinoHeight,
                    128, 512);
            event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, DINOSAUR_HUD_OVERLAYS, j, k, uOffset, vOffset, 43,
                    (int) Math.floor(dinoHeight * invProgress), 128, 512);
        }
        if (event.getName().equals(VanillaGuiLayers.HOTBAR) && DarknessArmorItem.hasMeter(player)) {
            ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
            int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int forgeGuiY = Math.max(Minecraft.getInstance().gui.hud.leftHeight, Minecraft.getInstance().gui.hud.rightHeight);
            if (forgeGuiY < 53) {
                forgeGuiY = 53;
            }
            int j = screenWidth / 2 - AlexsCaves.CLIENT_CONFIG.subterranodonIndicatorX.get() + 13;
            int k = screenHeight - forgeGuiY - AlexsCaves.CLIENT_CONFIG.subterranodonIndicatorY.get() + 9 - hudY;
            float f = DarknessArmorItem.getMeterProgress(stack);
            float invProgress = 1 - f;
            int uvOffset = DarknessArmorItem.canChargeUp(stack) && f >= 1.0F ? 0 : 18;
            event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, ARMOR_HUD_OVERLAYS, j, k, uvOffset, 19, 18, 19, 128, 128);
            event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, ARMOR_HUD_OVERLAYS, j, k, 0, 0, 18, (int) Math.floor(19 * invProgress), 128,
                    128);
        }
        if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) && Minecraft.getInstance().gameMode.canHurtPlayer()
                && Minecraft.getInstance().getCameraEntity() instanceof Player
                && player.hasEffect(ACEffectRegistry.IRRADIATED)) {
            int leftHeight = 39;
            int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            int health = Mth.ceil(player.getHealth());
            int forgeGuiTick = ((HudAccessor) Minecraft.getInstance().gui.hud).getTickCount();
            AttributeInstance attrMaxHealth = player.getAttribute(Attributes.MAX_HEALTH);
            float healthMax = (float) attrMaxHealth.getValue();
            float absorb = Mth.ceil(player.getAbsorptionAmount());

            int healthRows = Mth.ceil((healthMax + absorb) / 2.0F / 10.0F);
            int rowHeight = Math.max(10 - (healthRows - 2), 3);

            ClientProxy.random.setSeed(forgeGuiTick * 312871L);
            int left = width / 2 - 91;
            int top = height - leftHeight;
            int regen = -1;
            if (player.hasEffect(MobEffects.REGENERATION)) {
                regen = forgeGuiTick % Mth.ceil(healthMax + 5.0F);
            }
            final int heartV = player.level().getLevelData().isHardcore() ? 9 : 0;
            int heartU = 0;
            float absorbRemaining = absorb;
            for (int i = Mth.ceil((healthMax + absorb) / 2.0F) - 1; i >= 0; --i) {
                int row = Mth.ceil((float) (i + 1) / 10.0F) - 1;
                int x = left + i % 10 * 8;
                int y = top - row * rowHeight;
                if (health <= 4) {
                    y += ClientProxy.random.nextInt(2);
                }
                if (i == regen) {
                    y -= 2;
                }
                event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, POTION_EFFECT_HUD_OVERLAYS, x, y, heartU, heartV + 18, 9, 9, 32, 32);
                if (absorbRemaining > 0.0F) {
                    if (absorbRemaining == absorb && absorb % 2.0F == 1.0F) {
                        event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, POTION_EFFECT_HUD_OVERLAYS, x, y, heartU + 9, heartV, 9, 9, 32,
                                32);
                        absorbRemaining -= 1.0F;
                    } else {
                        event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, POTION_EFFECT_HUD_OVERLAYS, x, y, heartU, heartV, 9, 9, 32, 32);
                        absorbRemaining -= 2.0F;
                    }
                } else {
                    if (i * 2 + 1 < health) {
                        event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, POTION_EFFECT_HUD_OVERLAYS, x, y, heartU, heartV, 9, 9, 32, 32);
                    } else if (i * 2 + 1 == health) {
                        event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, POTION_EFFECT_HUD_OVERLAYS, x, y, heartU + 9, heartV, 9, 9, 32,
                                32);
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void renderBossOverlay(CustomizeGuiOverlayEvent.BossEventProgress event) {
        if (ClientProxy.bossBarRenderTypes.containsKey(event.getBossEvent().getId())) {
            int renderTypeFor = ClientProxy.bossBarRenderTypes.get(event.getBossEvent().getId());
            int i = event.getGuiGraphics().guiWidth();
            int j = event.getY();
            Component component = event.getBossEvent().getName();
            if (renderTypeFor == 0) {
                event.setCanceled(true);
                event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, BOSS_BAR_HUD_OVERLAYS, event.getX(), event.getY(), 0, 0, 182, 15, 256, 256);
                int progressScaled = (int) (event.getBossEvent().getProgress() * 183.0F);
                event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, BOSS_BAR_HUD_OVERLAYS, event.getX(), event.getY(), 0, 15, progressScaled,
                        15, 256, 256);
                int l = Minecraft.getInstance().font.width(component);
                int i1 = i / 2 - l / 2;
                int j1 = j - 9;
                drawTextWithOutline(event.getGuiGraphics(), component.getVisualOrderText(), i1, j1, 0XFFFF5100, 0XFF361515);
                event.setIncrement(event.getIncrement() + 7);
            }
        }
    }

    private static void drawTextWithOutline(GuiGraphicsExtractor guiGraphics, FormattedCharSequence text, int x, int y, int color, int outlineColor) {
        Font font = Minecraft.getInstance().font;
        FormattedCharSequence outline = sink -> text.accept((position, style, codePoint) -> sink.accept(position, style.withColor(outlineColor), codePoint));
        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
                if (xOffset != 0 || yOffset != 0) {
                    guiGraphics.text(font, outline, x + xOffset, y + yOffset, outlineColor, false);
                }
            }
        }
        guiGraphics.text(font, text, x, y, color, false);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void fogRender(ViewportEvent.RenderFog event) {
        Entity player = Minecraft.getInstance().getCameraEntity();
        FluidState fluidstate = player.level().getFluidState(event.getCamera().blockPosition());
        BlockState blockState = player.level().getBlockState(event.getCamera().blockPosition());
        if (ACFluidRegistry.isAcid(fluidstate)) {
            float farness = 10.0F;
            if (Minecraft.getInstance().player.hasEffect(ACEffectRegistry.DEEPSIGHT)) {
                farness *= 1.0F + 1.5F
                        * DeepsightEffect.getIntensity(Minecraft.getInstance().player, (float) event.getPartialTick());
            }
            setFog(event, 0.0F, farness);
            return;
        }
        if (ACFluidRegistry.isPurpleSoda(fluidstate)) {
            float farness = 20.0F;
            float nearness = -8.0F;
            if (Minecraft.getInstance().player.hasEffect(ACEffectRegistry.DEEPSIGHT)) {
                float f = DeepsightEffect.getIntensity(Minecraft.getInstance().player, (float) event.getPartialTick());
                farness *= 1.0F + 1.5F * f;
                nearness *= 1.0F - f;
            }
            setFog(event, nearness, farness);
            return;
        }
        if (blockState.is(ACBlockRegistry.PRIMAL_MAGMA.get())
                || blockState.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get())) {
            float farness = 2.0F;
            if (Minecraft.getInstance().player.hasEffect(ACEffectRegistry.DEEPSIGHT)) {
                farness *= 1.0F + 1.5F
                        * DeepsightEffect.getIntensity(Minecraft.getInstance().player, (float) event.getPartialTick());
            }
            setFog(event, 0.0F, farness);
            return;
        }
        if (event.getCamera().getFluidInCamera() == FogType.WATER
                && AlexsCaves.CLIENT_CONFIG.biomeWaterFogOverrides.get()) {
            float farness = lastSampledWaterFogFarness;
            if (Minecraft.getInstance().player.hasEffect(ACEffectRegistry.DEEPSIGHT)) {
                farness *= 1.0F + 1.5F
                        * DeepsightEffect.getIntensity(Minecraft.getInstance().player, (float) event.getPartialTick());
            }
            if (farness != 1.0F) {
                setFog(event, event.getNearPlaneDistance(), event.getFarPlaneDistance() * farness);
            }
        } else if (event.getType() == FogType.ATMOSPHERIC
                && AlexsCaves.CLIENT_CONFIG.biomeSkyFogOverrides.get()) {
            float nearness = lastSampledFogNearness;
            float primordialBossAmount = AlexsCaves.PROXY.getPrimordialBossActiveAmount((float) event.getPartialTick());
            boolean flag = Math.abs(nearness) - 1.0F < 0.01F;
            if (primordialBossAmount > 0.0F) {
                flag = true;
                nearness *= (1.0F - primordialBossAmount * 0.75F);
            }
            if (flag) {
                // the fog at the edge of the render distance, the one the game had before
                event.getFogData().renderDistanceStart *= nearness;
            }
        }
    }

    private static void setFog(ViewportEvent.RenderFog event, float near, float far) {
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.getFogData().skyEnd = far;
        event.getFogData().cloudEnd = far;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void fogColor(ViewportEvent.ComputeFogColor event) {
        Entity player = Minecraft.getInstance().player;
        BlockState blockState = player.level().getBlockState(event.getCamera().blockPosition());
        if (blockState.is(ACBlockRegistry.PRIMAL_MAGMA.get())
                || blockState.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get())) {
            event.setRed(1F);
            event.setGreen(0.4F);
            event.setBlue((float) (0));
        } else if (ACFluidRegistry.isEyeInAcid(player)) {
            event.setRed((float) (0));
            event.setGreen((float) (1));
            event.setBlue((float) (0));
        } else if (ACFluidRegistry.isEyeInPurpleSoda(player)) {
            event.setRed(0.6F);
            event.setGreen(0.1F);
            event.setBlue(0.85F);
        } else if (event.getCamera().getFluidInCamera() == FogType.NONE
                && AlexsCaves.CLIENT_CONFIG.biomeSkyFogOverrides.get()) {
            float override = ClientProxy.acSkyOverrideAmount;
            float setR = event.getRed();
            float setG = event.getGreen();
            float setB = event.getBlue();

            boolean flag = false;
            if (override != 0.0F) {
                flag = true;
                Vec3 vec3 = lastSampledFogColor;
                setR = (float) (vec3.x - setR) * override + setR;
                setG = (float) (vec3.y - setG) * override + setG;
                setB = (float) (vec3.z - setB) * override + setB;
            }
            float primordialBossAmount = AlexsCaves.PROXY.getPrimordialBossActiveAmount((float) event.getPartialTick());
            if (primordialBossAmount > 0.0F) {
                flag = true;
                setR = (0.8F - setR) * primordialBossAmount + setR;
                setG = (0.2F - setG) * primordialBossAmount + setG;
                setB = (0.15F - setB) * primordialBossAmount + setB;
            }
            if (flag) {
                event.setRed(setR);
                event.setGreen(setG);
                event.setBlue(setB);
            }
        } else if (event.getCamera().getFluidInCamera() == FogType.WATER
                && AlexsCaves.CLIENT_CONFIG.biomeWaterFogOverrides.get()) {
            int i = Minecraft.getInstance().options.biomeBlendRadius().get();
            float override = ClientProxy.acSkyOverrideAmount;
            if (override != 0) {
                Vec3 vec3 = lastSampledWaterFogColor;
                event.setRed((float) (event.getRed() + (vec3.x - event.getRed()) * override));
                event.setGreen((float) (event.getGreen() + (vec3.y - event.getGreen()) * override));
                event.setBlue((float) (event.getBlue() + (vec3.z - event.getBlue()) * override));
            }
        }
    }

    private static void rotateForAngle(LivingEntity entity, PoseStack matrixStackIn, Direction rotate, float f, float width,
            float height) {
        boolean down = entity.zza < 0.0F;
        switch (rotate) {
            case DOWN:
                break;
            case UP:
                matrixStackIn.translate(0.0D, height * f, 0.0D);
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(-180.0F * f));
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(-180.0F * f));
                break;
            case NORTH:
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * f));
                matrixStackIn.translate(0.0D, -0.25f * f, 0.0D);
                if (down) {
                    matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F * f));
                }
                break;
            case SOUTH:
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(180 * f));
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * f));
                matrixStackIn.translate(0.0D, -0.25f * f, 0.0D);
                if (down) {
                    matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F * f));
                }
                break;
            case WEST:
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(90 * f));
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * f));
                matrixStackIn.translate(0.0D, -0.25f * f, 0.0D);
                if (down) {
                    matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F * f));
                }
                break;
            case EAST:
                matrixStackIn.mulPose(Axis.YP.rotationDegrees(-90 * f));
                matrixStackIn.mulPose(Axis.XP.rotationDegrees(90.0F * f));
                matrixStackIn.translate(0.0D, -0.25f * f, 0.0D);
                if (down) {
                    matrixStackIn.mulPose(Axis.YP.rotationDegrees(180.0F * f));
                }
                break;
        }
    }

    private static float calculateBiomeAmbientLight(Entity player) {
        int i = Minecraft.getInstance().options.biomeBlendRadius().get();
        if (i == 0) {
            return ACBiomeRegistry.getBiomeAmbientLight(player.level().getBiome(player.blockPosition()));
        } else {
            return BiomeSampler.sampleBiomesFloat(player.level(), player.position(),
                    ACBiomeRegistry::getBiomeAmbientLight);
        }
    }

    private static Vec3 calculateBiomeLightColor(Entity player) {
        int i = Minecraft.getInstance().options.biomeBlendRadius().get();
        if (i == 0) {
            return ACBiomeRegistry.getBiomeLightColorOverride(player.level().getBiome(player.blockPosition()));
        } else {
            return BiomeSampler.sampleBiomesVec3(player.level(), player.position(),
                    ACBiomeRegistry::getBiomeLightColorOverride);
        }
    }

    private static float calculateBiomeFogNearness(Entity player) {
        int i = Minecraft.getInstance().options.biomeBlendRadius().get();
        float nearness;
        if (i == 0) {
            nearness = ACBiomeRegistry.getBiomeFogNearness(player.level().getBiome(player.blockPosition()));
        } else {
            nearness = BiomeSampler.sampleBiomesFloat(player.level(), player.position(),
                    ACBiomeRegistry::getBiomeFogNearness);
        }
        return nearness;
    }

    private static float calculateBiomeWaterFogFarness(Entity player) {
        int i = Minecraft.getInstance().options.biomeBlendRadius().get();
        float farness;
        if (i == 0) {
            farness = ACBiomeRegistry.getBiomeWaterFogFarness(player.level().getBiome(player.blockPosition()));
        } else {
            farness = BiomeSampler.sampleBiomesFloat(player.level(), player.position(),
                    ACBiomeRegistry::getBiomeWaterFogFarness);
        }
        return farness;
    }

    private static Vec3 calculateBiomeFogColor(Entity player) {
        return calculateBiomeColor(player, EnvironmentAttributes.FOG_COLOR, 0XC0D8FF);
    }

    private Vec3 calculateBiomeWaterFogColor(Entity player) {
        return calculateBiomeColor(player, EnvironmentAttributes.WATER_FOG_COLOR, 0X050533);
    }

    /** @param defaultColor for the biomes that leave it to the dimension */
    private static Vec3 calculateBiomeColor(Entity player, EnvironmentAttribute<Integer> attribute, int defaultColor) {
        int i = Minecraft.getInstance().options.biomeBlendRadius().get();
        if (i == 0) {
            return getBiomeColor(player.level().getBiome(player.blockPosition()), attribute, defaultColor);
        } else {
            return BiomeSampler.sampleBiomesVec3(player.level(), player.position(), biomeHolder -> getBiomeColor(biomeHolder, attribute, defaultColor));
        }
    }

    private static Vec3 rgb(int color) {
        return new Vec3(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color));
    }

    private static Vec3 getBiomeColor(Holder<Biome> biome, EnvironmentAttribute<Integer> attribute, int defaultColor) {
        return rgb(biome.value().getAttributes().applyModifier(attribute, defaultColor));
    }

    @SubscribeEvent
    public void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            // the player of the previous dimension would keep ticking and sending its old position
            ClientTickRateTracker.getForClient(Minecraft.getInstance()).specialTickRateEntities.clear();
        }
    }

    private boolean waitingForChunksAfterEye = false;

    /** The chunks sent for a distant eye can take the slots of the ones around the player: do not fall while those are missing. */
    @SubscribeEvent
    public void beforeClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            waitingForChunksAfterEye = false;
            return;
        }
        boolean usingEye = minecraft.getCameraEntity() instanceof BeholderEyeEntity;
        if (usingEye || waitingForChunksAfterEye) {
            AABB box = minecraft.player.getBoundingBox();
            waitingForChunksAfterEye = isChunkMissing(minecraft, box.minX, box.minZ) || isChunkMissing(minecraft, box.minX, box.maxZ)
                    || isChunkMissing(minecraft, box.maxX, box.minZ) || isChunkMissing(minecraft, box.maxX, box.maxZ);
            if (waitingForChunksAfterEye) {
                minecraft.player.setDeltaMovement(Vec3.ZERO);
                minecraft.player.fallDistance = 0.0F;
            }
        }
    }

    private static boolean isChunkMissing(Minecraft minecraft, double x, double z) {
        return minecraft.level.getChunkSource().getChunk(SectionPos.posToSectionCoord(x), SectionPos.posToSectionCoord(z), ChunkStatus.FULL, false) == null;
    }

    /** The client only ticks the inventory of its own player, so the use animation of these items never ran for the others. */
    private static void tickItemsOfOtherPlayers() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.isPaused()) {
            return;
        }
        for (Player player : minecraft.level.players()) {
            if (player == minecraft.player) {
                continue;
            }
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof RaygunItem || stack.getItem() instanceof ResistorShieldItem
                        || stack.getItem() instanceof GalenaGauntletItem || stack.getItem() instanceof DreadbowItem) {
                    ((ClientTickingItem) stack.getItem()).clientInventoryTick(stack, minecraft.level, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                }
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        float partialTicks = AlexsCaves.PROXY.getPartialTicks();
        // Tick down bubbled effect visual timers
        ClientProxy.tickBubbledEffects();
        tickItemsOfOtherPlayers();
        ClientProxy.prevPrimordialBossActiveAmount = ClientProxy.primordialBossActiveAmount;
        ClientProxy.prevNukeFlashAmount = ClientProxy.nukeFlashAmount;
        if (cameraEntity != null) {
            ClientProxy.acSkyOverrideAmount = ACBiomeRegistry.calculateBiomeSkyOverride(cameraEntity);
            if (ClientProxy.acSkyOverrideAmount > 0) {
                ClientProxy.acSkyOverrideColor = BiomeSampler.sampleBiomesVec3(Minecraft.getInstance().level,
                        cameraEntity.position(),
                        biomeHolder -> getBiomeColor(biomeHolder, EnvironmentAttributes.SKY_COLOR, 0X78A7FF));
            }
            ClientProxy.lastBiomeLightColorPrev = ClientProxy.lastBiomeLightColor;
            ClientProxy.lastBiomeLightColor = calculateBiomeLightColor(cameraEntity);
            ClientProxy.lastBiomeAmbientLightAmountPrev = ClientProxy.lastBiomeAmbientLightAmount;
            ClientProxy.lastBiomeAmbientLightAmount = calculateBiomeAmbientLight(cameraEntity);
            lastSampledFogNearness = calculateBiomeFogNearness(cameraEntity);
            lastSampledWaterFogFarness = calculateBiomeWaterFogFarness(cameraEntity);
            if (cameraEntity.level() instanceof ClientLevel) { // fixes crash with beholder
                lastSampledFogColor = calculateBiomeFogColor(cameraEntity);
                lastSampledWaterFogColor = calculateBiomeWaterFogColor(cameraEntity);
            }
        }
        if (ClientProxy.renderNukeSkyDarkFor > 0) {
            ClientProxy.renderNukeSkyDarkFor--;
        }
        if (ClientProxy.muteNonNukeSoundsFor > 0) {
            ClientProxy.muteNonNukeSoundsFor--;
            if (ClientProxy.masterVolumeNukeModifier < 1.0F) {
                ClientProxy.masterVolumeNukeModifier += 0.1F;
            }
        } else if (ClientProxy.masterVolumeNukeModifier > 0.0F) {
            ClientProxy.masterVolumeNukeModifier -= 0.1F;
        }
        if (ClientProxy.lastBossLevel != Minecraft.getInstance().level) {
            ClientProxy.primordialBossActive = false;
            ClientProxy.primordialBossActiveAmount = 0;
            ClientProxy.lastBossLevel = Minecraft.getInstance().level;
        }
        if (ClientProxy.primordialBossActive) {
            if (ClientProxy.primordialBossActiveAmount < 1.0F) {
                ClientProxy.primordialBossActiveAmount += 0.025F;
            }
        } else {
            if (ClientProxy.primordialBossActiveAmount > 0.0F) {
                ClientProxy.primordialBossActiveAmount -= 0.025F;
            }
        }
        if (ClientProxy.renderNukeFlashFor > 0) {
            if (ClientProxy.nukeFlashAmount < 1F) {
                ClientProxy.nukeFlashAmount = Math.min(ClientProxy.nukeFlashAmount + 0.4F, 1F);
            }
            ClientProxy.renderNukeFlashFor--;
        } else if (ClientProxy.nukeFlashAmount > 0F) {
            ClientProxy.nukeFlashAmount = Math.max(ClientProxy.nukeFlashAmount - 0.05F, 0F);
        }
        ClientProxy.prevPossessionStrengthAmount = ClientProxy.possessionStrengthAmount;
        if (Minecraft.getInstance().getCameraEntity() instanceof PossessesCamera watcherEntity) {
            if (watcherEntity.instant()) {
                ClientProxy.possessionStrengthAmount = watcherEntity.getPossessionStrength(partialTicks);
            } else {
                if (ClientProxy.possessionStrengthAmount < watcherEntity.getPossessionStrength(partialTicks)) {
                    ClientProxy.possessionStrengthAmount = Math.min(ClientProxy.possessionStrengthAmount + 0.2F,
                            watcherEntity.getPossessionStrength(partialTicks));
                } else {
                    ClientProxy.possessionStrengthAmount = Math.max(ClientProxy.possessionStrengthAmount - 0.2F,
                            watcherEntity.getPossessionStrength(partialTicks));
                }
            }
            if (watcherEntity instanceof BeholderEyeEntity beholderEye) {
                beholderEye.setOldRots();
                beholderEye.setEyeYRot(Minecraft.getInstance().player.getYHeadRot());
                beholderEye.setEyeXRot(Minecraft.getInstance().player.getXRot());
                if (AlexsCaves.PROXY.isKeyDown(4)) {
                    AlexsCaves.PROXY.resetRenderViewEntity(Minecraft.getInstance().player);
                }
            }
        } else if (ClientProxy.possessionStrengthAmount > 0F) {
            ClientProxy.possessionStrengthAmount = Math.max(ClientProxy.possessionStrengthAmount - 0.05F, 0F);
        }
        if (Minecraft.getInstance().gui.screen() instanceof AdvancementsScreen advancementsScreen) {
            AdvancementTab selectedTab = ((AdvancementsScreenAccessor) advancementsScreen).getSelectedTab();
            if (selectedTab != null) {
                AdvancementWidget rootWidget = ((AdvancementTabAccessor) selectedTab).getRootWidget();
                if (rootWidget != null) {
                    AdvancementHolder holder = ((AdvancementWidgetAccessor) rootWidget).getAdvancementNode().holder();
                    if (ACAdvancementTabs.isAlexsCavesWidget(holder)) {
                        ACAdvancementTabs.tick();
                    }
                }
            }
        }
        if (ClientProxy.primordialBossActive && Minecraft.getInstance().level != null
                && !Minecraft.getInstance().isPaused()) {
            ClientLevel level = Minecraft.getInstance().level;
            BlockPos cameraBlockPos = Minecraft.getInstance().getCameraEntity().blockPosition();
            BlockPos.MutableBlockPos trySpawnParticleBlockPos = new BlockPos.MutableBlockPos();
            int dist = 16;
            for (int particles = 0; particles < 100; ++particles) {
                int i = cameraBlockPos.getX() + level.getRandom().nextInt(dist) - level.getRandom().nextInt(dist);
                int j = cameraBlockPos.getY() + level.getRandom().nextInt(dist) - level.getRandom().nextInt(dist);
                int k = cameraBlockPos.getZ() + level.getRandom().nextInt(dist) - level.getRandom().nextInt(dist);
                trySpawnParticleBlockPos.set(i, j, k);
                BlockState blockstate = level.getBlockState(trySpawnParticleBlockPos);
                if (!blockstate.isCollisionShapeFullBlock(level, trySpawnParticleBlockPos)) {
                    level.addParticle(ParticleTypes.ASH,
                            (double) trySpawnParticleBlockPos.getX() + level.getRandom().nextDouble(),
                            (double) trySpawnParticleBlockPos.getY() + level.getRandom().nextDouble(),
                            (double) trySpawnParticleBlockPos.getZ() + level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    @SubscribeEvent
    public void onRenderBlockScreenEffect(RenderBlockScreenEffectEvent event) {
        Player player = event.getPlayer();
        if (player.isPassenger() && player.getVehicle() instanceof SubmarineEntity
                && event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.WATER) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderItemInFrame(RenderItemInFrameEvent event) {
        ItemFrameRenderState state = event.getItemFrameRenderState();
        if (ClientProxy.getRenderedEntity(state) instanceof ItemFrame itemFrame && itemFrame.getItem().is(ACItemRegistry.CAVE_MAP.get()) && CaveMapItem.isFilled(itemFrame.getItem())) {
            event.setCanceled(true);
            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            // the game has already moved it to where items are, the map starts from the center of the frame
            poseStack.translate(0.0F, 0.0F, state.isInvisible ? -0.5F : -0.4375F);
            int j = state.rotation % 4 * 2;
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) j * 360.0F / 8.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            float scale = 1F / 128F;
            poseStack.scale(scale, scale, scale);
            try (SubmittingBufferSource source = new SubmittingBufferSource(event.getSubmitNodeCollector())) {
                CaveMapRenderer.getMapFor(itemFrame.getItem(), false).render(poseStack, source, itemFrame.getItem(), true, state.lightCoords);
            }
            poseStack.popPose();
        }
    }

    @SubscribeEvent
    public void onComputeFOV(ViewportEvent.ComputeFov event) {
        if (event.getCamera().entity() instanceof PossessesCamera) {
            event.setFOV(90);
        }
        Player player = Minecraft.getInstance().player;
        FogType fogtype = event.getCamera().getFluidInCamera();
        if (player != null && player.isPassenger() && player.getVehicle() instanceof SubmarineEntity
                && fogtype == FogType.WATER) {
            float f = (float) Mth.lerp(Minecraft.getInstance().options.fovEffectScale().get(), 1.0D, 0.85714287F);
            event.setFOV(event.getFOV() / f);
        }
    }

    @SubscribeEvent
    public void onComputeFOVModifier(ComputeFovModifierEvent event) {
        ItemStack itemstack = event.getPlayer().getUseItem();
        if (event.getPlayer().isUsingItem()) {
            if (itemstack.is(ACItemRegistry.DREADBOW.get())) {
                int i = event.getPlayer().getTicksUsingItem();
                float f1 = (float) i / 20.0F;
                if (f1 > 1.0F) {
                    f1 = 1.0F;
                } else {
                    f1 *= f1;
                }
                event.setNewFovModifier(event.getFovModifier() * (1.0F - f1 * 0.15F));
            }
        }
    }

    @SubscribeEvent
    public void outlineColor(EventGetOutlineColor event) {
        if (Minecraft.getInstance().player.getUseItem() != null
                && Minecraft.getInstance().player.getUseItem().is(ACItemRegistry.TOTEM_OF_POSSESSION.get())) {
            ItemStack stack = Minecraft.getInstance().player.getUseItem();
            UUID boundUUID = TotemOfPossessionItem.getBoundEntityUUID(stack);
            if (boundUUID != null && boundUUID.equals(event.getEntityIn().getUUID())) {
                event.setResult(TriState.TRUE);
                event.setColor(0xFF0000);
            }
        }
        if (event.getEntityIn() instanceof ItemEntity item) {
            if (item.getItem().is(ACItemRegistry.TECTONIC_SHARD.get())) {
                event.setResult(TriState.TRUE);
                event.setColor(0XFFDB00);
            }
            if (item.getItem().is(ACItemRegistry.SWEET_TOOTH.get())) {
                event.setResult(TriState.TRUE);
                event.setColor(0XFF8ACD);
            }
        }
    }

    public static void renderVanillaMapDecoration(MapDecoration mapdecoration, int k) {
        // In 1.21, mapdecoration.type() returns Holder<MapDecorationType>
        if (ACVanillaMapUtil.isUndergroundCabinDecoration(mapdecoration.type())) {
            if (lastVanillaMapRenderBuffer == null) {
                return;
            }
            SubmittingBufferSource multiBufferSource = new SubmittingBufferSource(lastVanillaMapRenderBuffer);
            PoseStack poseStack = lastVanillaMapPoseStack == null ? new PoseStack() : lastVanillaMapPoseStack;
            poseStack.pushPose();
            poseStack.translate(0.0F + (float) mapdecoration.x() / 2.0F + 64.0F,
                    0.0F + (float) mapdecoration.y() / 2.0F + 64.0F, -0.02F);
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (mapdecoration.rot() * 360) / 16.0F));
            poseStack.scale(4.0F, 4.0F, 3.0F);
            poseStack.translate(-0.125F, 0.125F, 0.0F);
            byte b0 = ACVanillaMapUtil.getMapIconRenderOrdinal(mapdecoration.type());
            float f1 = (float) (b0 % 16 + 0) / 16.0F;
            float f2 = (float) (b0 / 16 + 0) / 16.0F;
            float f3 = (float) (b0 % 16 + 1) / 16.0F;
            float f4 = (float) (b0 / 16 + 1) / 16.0F;
            Matrix4f matrix4f1 = poseStack.last().pose();
            float f5 = -0.001F;
            VertexConsumer vertexconsumer1 = multiBufferSource.getBuffer(UNDERGROUND_CABIN_MAP_ICONS);
            vertexconsumer1.addVertex(matrix4f1, -1.0F, 1.0F, (float) k * -0.001F).setColor(255, 255, 255, 255)
                    .setUv(f1, f2).setLight(lastVanillaMapRenderPackedLight);
            vertexconsumer1.addVertex(matrix4f1, 1.0F, 1.0F, (float) k * -0.001F).setColor(255, 255, 255, 255)
                    .setUv(f3, f2).setLight(lastVanillaMapRenderPackedLight);
            vertexconsumer1.addVertex(matrix4f1, 1.0F, -1.0F, (float) k * -0.001F).setColor(255, 255, 255, 255)
                    .setUv(f3, f4).setLight(lastVanillaMapRenderPackedLight);
            vertexconsumer1.addVertex(matrix4f1, -1.0F, -1.0F, (float) k * -0.001F).setColor(255, 255, 255, 255)
                    .setUv(f1, f4).setLight(lastVanillaMapRenderPackedLight);
            poseStack.popPose();
            multiBufferSource.close();
            // mapdecoration.name() returns Optional<Component> in 1.21
            mapdecoration.name().ifPresent(component -> {
                Font font = Minecraft.getInstance().font;
                float f6 = (float) font.width(component);
                float f7 = Math.clamp(25.0F / f6, 0.0F, 6.0F / 9.0F);
                poseStack.pushPose();
                poseStack.translate(0.0F + (float) mapdecoration.x() / 2.0F + 64.0F - f6 * f7 / 2.0F,
                        0.0F + (float) mapdecoration.y() / 2.0F + 64.0F + 4.0F, -0.025F);
                poseStack.scale(f7, f7, 1.0F);
                poseStack.translate(0.0F, 0.0F, -0.1F);
                multiBufferSource.collector().submitText(poseStack, 0.0F, 0.0F, component.getVisualOrderText(), false,
                        Font.DisplayMode.NORMAL, lastVanillaMapRenderPackedLight, -1, Integer.MIN_VALUE, 0);
                poseStack.popPose();
            });
        }
    }
}
