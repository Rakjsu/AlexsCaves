package com.github.alexmodguy.alexscaves.lib.mixin.client;

import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.RenderPassLayouts;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the depth from between the solid and the translucent parts, so that the effects show through water and glass. */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Final
    @Shadow
    private LevelTargetBundle targets;

    @WrapMethod(method = "executeClassicTransparency")
    private void cavelib$captureDepth(ChunkSectionsToRender chunks, ChunkSectionsToRender.ImprovedFogTextures fog, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, boolean waterMask, Operation<Void> original) {
        if (!PostEffectRegistry.needsSceneDepth()) {
            original.call(chunks, fog, frame, pass, waterMask);
            return;
        }
        pass.close();
        PostEffectRegistry.captureSceneDepth();
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        try (RenderPass next = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Main, translucent", RenderPassLayouts.COLOR_DEPTH, main.getColorTextureView(), main.getDepthTextureView())) {
            RenderSystem.bindDefaultUniforms(next);
            next.setUniform("WaterMaskSampler", this.targets.waterMask.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            original.call(chunks, fog, frame, next, waterMask);
        }
    }

    @Inject(method = "executeOit", at = @At("HEAD"))
    private void cavelib$captureDepthOit(CallbackInfo ci) {
        if (PostEffectRegistry.needsSceneDepth()) {
            PostEffectRegistry.captureSceneDepth();
        }
    }
}
