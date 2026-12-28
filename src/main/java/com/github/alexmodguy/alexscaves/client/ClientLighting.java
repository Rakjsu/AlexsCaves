package com.github.alexmodguy.alexscaves.client;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.ACLoadedMods;
import com.github.alexmodguy.alexscaves.server.entity.util.PossessesCamera;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.github.alexmodguy.alexscaves.server.potion.DeepsightEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** What the cave biomes, some effects and the bosses do to the light seen by the player. */
public class ClientLighting {

    private static float getPartialTick() {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }

    private static float getBiomeAmbientLight() {
        return ClientProxy.lastBiomeAmbientLightAmountPrev + (ClientProxy.lastBiomeAmbientLightAmount - ClientProxy.lastBiomeAmbientLightAmountPrev) * getPartialTick();
    }

    /** @param brightness of a light level, between zero and one */
    public static float addAmbientLight(float brightness) {
        if (AlexsCaves.CLIENT_CONFIG.biomeAmbientLight.get()) {
            float f = getBiomeAmbientLight();
            float primordialBossAmount = AlexsCaves.PROXY.getPrimordialBossActiveAmount(getPartialTick());
            if (Minecraft.getInstance().getCameraEntity() instanceof PossessesCamera || Minecraft.getInstance().getCameraEntity() instanceof LivingEntity afflicted && afflicted.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE)) {
                f = Math.max(f, 0.35F);
            }
            Player player = Minecraft.getInstance().player;
            if (player != null && player.hasEffect(ACEffectRegistry.DEEPSIGHT) && player.isUnderWater()) {
                f = Math.min(1.0F, f + 0.05F * DeepsightEffect.getIntensity(player, getPartialTick()));
            }
            float light = f + brightness;
            if(primordialBossAmount > 0.0F){
                return Math.max(0.0F, light - primordialBossAmount * 0.06F);
            }else if (f != 0) {
                return light;
            }
        }
        return brightness;
    }

    /**
     * The game mixes the light in a shader now: the light added to every level goes to its ambient color, and the tint
     * to each of the colors it adds up.
     */
    public static void modifyLightmap(LightmapRenderState state) {
        if (AlexsCaves.CLIENT_CONFIG.biomeSkyOverrides.get() && ClientProxy.acSkyOverrideAmount > 0.0F) {
            state.skyFactor = Math.max(state.skyFactor, ClientProxy.acSkyOverrideAmount);
            state.skyLightColor = new Vector3f(state.skyLightColor).lerp(LightmapRenderStateExtractor.WHITE, Math.min(ClientProxy.acSkyOverrideAmount, 1.0F));
        }
        // measured at a level in the middle, as it can also be negative
        float ambientLight = addAmbientLight(0.5F) - 0.5F;
        if (ambientLight != 0.0F) {
            Vector3f ambientColor = new Vector3f(state.blockLightTint).mul(state.blockFactor).add(new Vector3f(state.skyLightColor).mul(state.skyFactor)).mul(ambientLight).add(state.ambientColor);
            state.ambientColor = ambientColor.max(new Vector3f());
        }
        if (AlexsCaves.CLIENT_CONFIG.biomeAmbientLightColoring.get() && !ACLoadedMods.isDistantHorizonsLoaded()) {
            Vec3 to = ClientProxy.lastBiomeLightColorPrev.add(ClientProxy.lastBiomeLightColor.subtract(ClientProxy.lastBiomeLightColorPrev).scale(getPartialTick()));
            state.ambientColor = tint(state.ambientColor, to);
            state.skyLightColor = tint(state.skyLightColor, to);
            state.blockLightTint = tint(state.blockLightTint, to);
            state.nightVisionColor = tint(state.nightVisionColor, to);
            float biomeAmbientLight = getBiomeAmbientLight();
            if(biomeAmbientLight > 0.0F){
                state.brightness = Math.clamp(state.brightness + biomeAmbientLight, 0.0F, 1.0F);
            }
        }
    }

    private static Vector3f tint(Vector3fc color, Vec3 tint) {
        return new Vector3f(color).mul((float) tint.x, (float) tint.y, (float) tint.z);
    }
}
