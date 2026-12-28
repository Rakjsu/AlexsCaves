package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.client.ClientProxy;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SplashManager.class)
public abstract class SplashManagerMixin {

    @Inject(method = "Lnet/minecraft/client/resources/SplashManager;getSplash()Lnet/minecraft/client/gui/components/SplashRenderer;", at = @At("RETURN"), cancellable = true)
    private void ac_getSplash(CallbackInfoReturnable<SplashRenderer> cir) {
        if (ClientProxy.hasACSplashText && cir.getReturnValue() != null) {
            cir.setReturnValue(new SplashRenderer(Component.literal("30k downloads max").withColor(0X00B6D5)));
        }
    }
}
