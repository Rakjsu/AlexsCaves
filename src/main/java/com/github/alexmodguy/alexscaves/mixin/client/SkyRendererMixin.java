package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkyRenderer.class, priority = 800)
public abstract class SkyRendererMixin {

    @Inject(method = "Lnet/minecraft/client/renderer/SkyRenderer;extractRenderState(Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/state/level/SkyRenderState;)V", at = @At(value = "TAIL"))
    private void ac_extractRenderState(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (AlexsCaves.CLIENT_CONFIG.biomeSkyOverrides.get()) {
            // the black under the horizon would show through the caves
            state.shouldRenderDarkDisc = false;
        }
        float override = ClientProxy.acSkyOverrideAmount;
        float primordialBoss = AlexsCaves.PROXY.getPrimordialBossActiveAmount(partialTicks);
        if (state.skybox != DimensionType.Skybox.OVERWORLD || !AlexsCaves.CLIENT_CONFIG.biomeSkyOverrides.get() || override <= 0.0F && primordialBoss <= 0.0F) {
            return;
        }
        Vec3 skyColor = new Vec3(state.skyColor.x(), state.skyColor.y(), state.skyColor.z());
        if (override > 0.0F) {
            Vec3 sampledColor = ClientProxy.processSkyColor(ClientProxy.acSkyOverrideColor, partialTicks);
            skyColor = skyColor.add(sampledColor.subtract(skyColor).scale(override));
        }
        skyColor = ClientProxy.processSkyColor(skyColor, partialTicks);
        state.skyColor = new Vector3f((float) skyColor.x, (float) skyColor.y, (float) skyColor.z);
        // remove sunrises, the sun, the moon and the stars inside cave biomes.
        Vector4f sunriseColor = new Vector4f(state.sunriseAndSunsetColor);
        sunriseColor.w *= 1F - override;
        state.sunriseAndSunsetColor = sunriseColor;
        state.rainBrightness = Math.min(state.rainBrightness, 1.0F - override);
        state.starBrightness *= 1.0F - override;
    }
}
