package com.github.alexmodguy.alexscaves.lib.mixin.client;

import com.github.alexmodguy.alexscaves.lib.client.LibClient;
import com.github.alexmodguy.alexscaves.lib.client.event.EventPosePlayerHand;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Inject(at = @At("TAIL"), method = "setupAnim")
    private void cavelib$poseHands(HumanoidRenderState state, CallbackInfo ci) {
        if (!(LibClient.getRenderedEntity(state) instanceof LivingEntity entity)) {
            return;
        }
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        NeoForge.EVENT_BUS.post(new EventPosePlayerHand(entity, model, false));
        NeoForge.EVENT_BUS.post(new EventPosePlayerHand(entity, model, true));
    }
}
