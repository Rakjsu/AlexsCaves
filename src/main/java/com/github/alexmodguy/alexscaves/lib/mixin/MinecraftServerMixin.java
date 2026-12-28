package com.github.alexmodguy.alexscaves.lib.mixin;

import com.github.alexmodguy.alexscaves.lib.server.world.ModifiableTickRateServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;

/**
 * In 1.21+, Minecraft uses TickRateManager with setTickRate() instead of hardcoded 50L constants.
 * We use the native API to modify tick rate instead of @ModifyConstant.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements ModifiableTickRateServer {

    @Shadow @Final private ServerTickRateManager tickRateManager;

    @Unique
    private long cavelib$modifiedMsPerTick = -1;
    @Unique
    private long cavelib$masterMs;
    @Unique
    private float cavelib$originalTickRate = 20.0F;
    @Unique
    private boolean cavelib$hasStoredOriginalTickRate = false;

    @Inject(
            method = "runServer",

            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;processPacketsAndTick(Z)V",
                    shift = At.Shift.BEFORE
            )
    )
    protected void cavelib$beforeServerTick(CallbackInfo ci) {
        masterTick();
    }

    @Unique
    private void masterTick() {
        cavelib$masterMs += 50L;
    }

    @Override
    public void setGlobalTickLengthMs(long msPerTick) {
        this.cavelib$modifiedMsPerTick = msPerTick;
        
        if (msPerTick == -1) {
            // Reset to original tick rate (20 TPS = 50ms per tick)
            if (cavelib$hasStoredOriginalTickRate) {
                tickRateManager.setTickRate(cavelib$originalTickRate);
            } else {
                tickRateManager.setTickRate(20.0F);
            }
        } else {
            // Store original tick rate before modifying
            if (!cavelib$hasStoredOriginalTickRate) {
                cavelib$originalTickRate = tickRateManager.tickrate();
                cavelib$hasStoredOriginalTickRate = true;
            }
            // Convert ms per tick to ticks per second: TPS = 1000 / msPerTick
            float newTickRate = 1000.0F / msPerTick;
            tickRateManager.setTickRate(newTickRate);
        }
    }

    @Override
    public long getMasterMs() {
        return cavelib$masterMs;
    }
}
