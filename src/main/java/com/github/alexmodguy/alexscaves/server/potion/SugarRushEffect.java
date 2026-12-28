package com.github.alexmodguy.alexscaves.server.potion;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.Mth;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.lib.server.tick.ServerTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.tick.modifier.LocalEntityTickRateModifier;
import com.github.alexmodguy.alexscaves.lib.server.tick.modifier.TickRateModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SugarRushEffect extends MobEffect implements ACClientTickingEffect {

    public static final float SLOW_MOTION = 2F;
    private static final int INFINITE_DURATION = 1000000000;


    protected SugarRushEffect() {
        super(MobEffectCategory.BENEFICIAL, 0XFFA4EB);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.parse("alexscaves:sugar_rush_speed"), 0.7F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        return tickEffect(entity, amplifier);
    }

    @Override
    public boolean tickEffect(LivingEntity entity, int amplifier) {
        if(entity.level().isClientSide()){
            AlexsCaves.PROXY.playWorldSound(entity, (byte)18);
        } else if (entity instanceof Player player && entity.tickCount % 10 == 0 && !player.isSpectator() && AlexsCaves.COMMON_CONFIG.sugarRushSlowsTime.get() && !isInSlowMotion(player, player.level())) {
            // the slow motion is lost when changing dimensions or logging in again, the effect is not
            MobEffectInstance instance = entity.getEffect(ACEffectRegistry.SUGAR_RUSH);
            if (instance != null) {
                enterSlowMotion(player, player.level(), instance.getDuration(), SLOW_MOTION);
            }
        }
        return true;
    }

    /** Restarts the slow motion with the given effect duration, a negative one lasts as long as the effect. */
    public static void enterSlowMotion(Player entity, Level level, int effectDuration, float speed) {
        if (!level.isClientSide() && level instanceof ServerLevel) {
            ServerTickRateTracker tracker = ServerTickRateTracker.getForServer(level.getServer());
            tracker.tickRateModifierList.removeIf(modifier -> isSlowMotionOf(modifier, entity));
            float duration = effectDuration < 0 ? INFINITE_DURATION : Math.min(effectDuration * speed, INFINITE_DURATION);
            tracker.addTickRateModifier(new LocalEntityTickRateModifier(entity.getId(), entity.getType(), 10, level.dimension(), Mth.ceil(duration), speed));
        }
    }

    public static void leaveSlowMotion(Player entity, Level level) {
        if (!level.isClientSide() && level instanceof ServerLevel) {
            // an expired modifier is removed by the tracker itself, which also tells the clients
            for (TickRateModifier modifier : ServerTickRateTracker.getForServer(level.getServer()).tickRateModifierList) {
                if (isSlowMotionOf(modifier, entity)) {
                    modifier.setMaxDuration(0);
                }
            }
        }
    }

    private static boolean isInSlowMotion(Player entity, Level level) {
        for (TickRateModifier modifier : ServerTickRateTracker.getForServer(level.getServer()).tickRateModifierList) {
            if (isSlowMotionOf(modifier, entity) && !modifier.doRemove()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSlowMotionOf(TickRateModifier modifier, Player entity) {
        return modifier instanceof LocalEntityTickRateModifier entityTick && entityTick.getEntityId() == entity.getId();
    }

}
