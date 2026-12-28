package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.lib.server.tick.TickRateTracker;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Around a player with a sugar rush, the tracker keeps ticking entities that were already removed, so primed tnt
 * explodes again and dying mobs drop their loot again. Passengers are ticked by it and by their vehicle.
 */
@Mixin(value = TickRateTracker.class, remap = false)
public abstract class TickRateTrackerMixin {

    @Shadow
    public List<Entity> specialTickRateEntities;

    @Inject(method = "masterTick()V", at = @At("HEAD"))
    private void ac_masterTick(CallbackInfo ci) {
        specialTickRateEntities.removeIf(TickRateTrackerMixin::ac_isTickedElsewhere);
    }

    @Inject(method = "tickBlockedEntity(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void ac_tickBlockedEntity(Entity entity, CallbackInfo ci) {
        if (ac_isTickedElsewhere(entity)) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean ac_isTickedElsewhere(Entity entity) {
        return entity.isRemoved() || entity.isPassenger();
    }
}
