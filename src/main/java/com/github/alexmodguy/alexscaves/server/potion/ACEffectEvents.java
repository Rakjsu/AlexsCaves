package com.github.alexmodguy.alexscaves.server.potion;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.ArrayList;

@EventBusSubscriber(modid = AlexsCaves.MODID)
public class ACEffectEvents {

    // the game only ticks effects on the server now
    @SubscribeEvent
    public static void tickClientEffects(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity living && living.level().isClientSide() && !living.getActiveEffects().isEmpty()) {
            for (MobEffectInstance instance : new ArrayList<>(living.getActiveEffects())) {
                if (instance.getEffect().value() instanceof ACClientTickingEffect effect
                        && instance.getEffect().value().shouldApplyEffectTickThisTick(instance.isInfiniteDuration() ? living.tickCount : instance.getDuration(), instance.getAmplifier())) {
                    effect.tickEffect(living, instance.getAmplifier());
                }
            }
        }
    }

    // milk could not cure these (only a totem could), effect cures no longer exist
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void keepEffectThroughMilk(MobEffectEvent.Remove event) {
        Holder<?> effect = event.getEffect();
        if (effect.value() instanceof BubbledEffect || effect.value() instanceof DarknessIncarnateEffect || effect.value() instanceof IrradiatedEffect) {
            LivingEntity entity = event.getEntity();
            Consumable consumable = entity.isUsingItem() ? entity.getUseItem().get(DataComponents.CONSUMABLE) : null;
            if (consumable != null && consumable.onConsumeEffects().contains(ClearAllStatusEffectsConsumeEffect.INSTANCE)) {
                event.setCanceled(true);
            }
        }
    }
}
