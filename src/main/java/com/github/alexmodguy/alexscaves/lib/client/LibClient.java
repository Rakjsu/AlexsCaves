package com.github.alexmodguy.alexscaves.lib.client;

import org.jspecify.annotations.Nullable;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.minecraft.util.context.ContextKey;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import com.github.alexmodguy.alexscaves.lib.CaveLib;
import com.github.alexmodguy.alexscaves.lib.LibProxy;
import com.github.alexmodguy.alexscaves.lib.animation.IAnimatedEntity;
import com.github.alexmodguy.alexscaves.lib.client.particle.CustomParticle;
import com.github.alexmodguy.alexscaves.lib.client.render.CaveLecternRenderer;
import com.github.alexmodguy.alexscaves.lib.client.tick.ClientTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.entity.LibEntityData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;

public class LibClient extends LibProxy {

    private static final ContextKey<Entity> RENDERED_ENTITY = new ContextKey<>(CaveLib.id("rendered_entity"));

    private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS = DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, CaveLib.MOD_ID);

    @Override
    public void init(IEventBus modBus) {
        BLOCK_ENTITY_RENDERERS.register("lectern", () -> (BlockEntityRendererProvider) CaveLecternRenderer::new);
        BLOCK_ENTITY_RENDERERS.register(modBus);
        modBus.addListener((RegisterParticleGroupsEvent event) -> event.register(CustomParticle.GROUP, CustomParticle.Group::new));
        modBus.addListener(this::registerRenderStateModifiers);
        NeoForge.EVENT_BUS.addListener(this::clientTick);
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

    private void clientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isPaused() && minecraft.isRunning() && minecraft.level != null && minecraft.player != null) {
            ClientTickRateTracker.getForClient(minecraft).masterTick();
        }
    }

    @Override
    public void handleAnimationPacket(int entityId, int index) {
        if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(entityId) instanceof IAnimatedEntity entity) {
            entity.setAnimation(index == -1 ? IAnimatedEntity.NO_ANIMATION : entity.getAnimations()[index]);
            entity.setAnimationTick(0);
        }
    }

    @Override
    public void handlePropertiesPacket(String propertyID, CompoundTag compound, int entityID) {
        if (compound == null || Minecraft.getInstance().level == null) {
            return;
        }
        Entity entity = Minecraft.getInstance().level.getEntity(entityID);
        if (propertyID.equals("LibTagUpdate") && entity instanceof LivingEntity living) {
            LibEntityData.setLibTag(living, compound);
        }
    }

    @Override
    public void handleClientTickRatePacket(CompoundTag compound) {
        ClientTickRateTracker.getForClient(Minecraft.getInstance()).syncFromServer(compound);
    }

    @Override
    public boolean canEntityTickClient(Level level, Entity entity) {
        return canEntityTick(ClientTickRateTracker.getForClient(Minecraft.getInstance()), entity);
    }

    @Override
    public Player getClientSidePlayer() {
        return Minecraft.getInstance().player;
    }
}
