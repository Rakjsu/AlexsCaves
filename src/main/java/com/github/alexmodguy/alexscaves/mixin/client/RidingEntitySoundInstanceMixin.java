package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.server.entity.util.MinecartAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.RidingEntitySoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RidingEntitySoundInstance.class)
public abstract class RidingEntitySoundInstanceMixin extends AbstractTickableSoundInstance {

    @Shadow
    @Final
    private Entity entity;
    @Shadow
    @Final
    private LocalPlayer player;

    protected RidingEntitySoundInstanceMixin(SoundEvent soundEvent, SoundSource soundSource, RandomSource randomSource) {
        super(soundEvent, soundSource, randomSource);
    }

    @Inject(
            method = {"Lnet/minecraft/client/resources/sounds/RidingEntitySoundInstance;tick()V"},
            remap = true,
            at = @At(value = "HEAD"),
            cancellable = true
    )
    public void ac_tick(CallbackInfo ci) {
        if (!entity.isRemoved() && player.getVehicle() == entity && entity instanceof MinecartAccessor minecart && minecart.isOnMagLevRail()) {
            volume = 0.0F;
            ci.cancel();
        }
    }
}
