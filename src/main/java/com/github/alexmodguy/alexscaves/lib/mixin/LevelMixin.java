package com.github.alexmodguy.alexscaves.lib.mixin;


import com.github.alexmodguy.alexscaves.lib.CaveLib;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(Level.class)
public class LevelMixin {
    @Shadow
    @Final
    public boolean isClientSide;

    @Inject(at = @At("HEAD"), cancellable = true, method = "guardEntityTick")
    private void cavelib$guardEntityTick(Consumer<Entity> ticker, Entity entity, CallbackInfo ci) {
        if (!isClientSide) {
            if (!CaveLib.PROXY.canEntityTickServer((Level) (Object) this, entity)) {
                ci.cancel();
            }
        } else {
            if (!CaveLib.PROXY.canEntityTickClient((Level) (Object) this, entity)) {
                ci.cancel();
            }
        }
    }
}
