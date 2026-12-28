package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.client.event.ClientEvents;
import com.github.alexmodguy.alexscaves.client.render.entity.LivingEntityRendererAccessor;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.LivingEntityRenderer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.server.entity.util.HeadRotationEntityAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Our own mobs do not go through the renderer of the game, nor through its events. */
@Mixin(value = LivingEntityRenderer.class, remap = false)
public abstract class ClassicLivingEntityRendererMixin implements LivingEntityRendererAccessor {

    @Shadow
    protected abstract void scale(LivingEntity living, PoseStack poseStack, float f);

    @Override
    public void scaleForHologram(LivingEntity entity, PoseStack poseStack, float partialTicks) {
        this.scale(entity, poseStack, partialTicks);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lcom/github/alexmodguy/alexscaves/lib/client/render/classic/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void ac_beforeRender(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight, CallbackInfo ci) {
        if (ClientEvents.shouldHideLiving(entity)) {
            ClientEvents.renderLivingEffects(entity, partialTicks, poseStack, source, packedLight);
            ci.cancel();
        } else if (entity instanceof HeadRotationEntityAccessor magnetic) {
            magnetic.setMagnetHeadRotation();
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lcom/github/alexmodguy/alexscaves/lib/client/render/classic/MultiBufferSource;I)V", at = @At("RETURN"))
    private void ac_afterRender(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight, CallbackInfo ci) {
        if (entity instanceof HeadRotationEntityAccessor magnetic) {
            magnetic.resetMagnetHeadRotation();
        }
        ClientEvents.renderLivingEffects(entity, partialTicks, poseStack, source, packedLight);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("RETURN"))
    private void ac_setupRotations(LivingEntity entity, PoseStack poseStack, float bob, float bodyYRot, float partialTicks, float scale, CallbackInfo ci) {
        ClientEvents.setupEntityRotations(entity, poseStack, bodyYRot, partialTicks);
    }
}
