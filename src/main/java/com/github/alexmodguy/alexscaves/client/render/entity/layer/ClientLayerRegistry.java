package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.player.AbstractClientPlayer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.stream.Collectors;

@OnlyIn(Dist.CLIENT)
public class ClientLayerRegistry {

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        List<EntityType<? extends LivingEntity>> entityTypes = ImmutableList.copyOf(
                BuiltInRegistries.ENTITY_TYPE.stream()
                        .filter(DefaultAttributes::hasSupplier)
                        .map(entityType -> (EntityType<? extends LivingEntity>) entityType)
                        .collect(Collectors.toList()));
        entityTypes.forEach((entityType -> {
            addLayerIfApplicable(entityType, event);
        }));
        for (PlayerModelType modelType : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(modelType);
            if (renderer != null) {
                renderer.addLayer(new ACPotionEffectLayer.Vanilla<>(renderer));
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addLayerIfApplicable(EntityType<? extends LivingEntity> entityType, EntityRenderersEvent.AddLayers event) {
        if (entityType != EntityTypes.ENDER_DRAGON) {
            Object renderer = null;
            try {
                renderer = event.getRenderer((EntityType) entityType);
            } catch (Exception e) {
                AlexsCaves.LOGGER.warn("Could not apply radiation glow layer to " + BuiltInRegistries.ENTITY_TYPE.getKey(entityType) + ", has custom renderer that is not LivingEntityRenderer.");
            }
            if (renderer instanceof LivingEntityRenderer classicRenderer) {
                classicRenderer.addLayer(new ACPotionEffectLayer(classicRenderer));
            } else if (renderer instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer vanillaRenderer) {
                vanillaRenderer.addLayer(new ACPotionEffectLayer.Vanilla(vanillaRenderer));
            }
        }
    }
}
