package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.client.ClientLighting;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightmapRenderStateExtractor.class, priority = -100)
public abstract class LightmapRenderStateExtractorMixin {

    @Inject(
            method = {"Lnet/minecraft/client/renderer/LightmapRenderStateExtractor;extract(Lnet/minecraft/client/renderer/state/LightmapRenderState;F)V"},
            remap = true,
            at = @At(value = "TAIL")
    )
    private void ac_extract(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (renderState.needsUpdate) {
            ClientLighting.modifyLightmap(renderState);
        }
    }
}
