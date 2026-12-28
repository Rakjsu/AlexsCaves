package com.github.alexmodguy.alexscaves.lib.mixin.client;

import java.util.OptionalDouble;
import java.util.Optional;
import com.mojang.renderpearl.api.textures.FilterMode;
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

    @WrapMethod(method = "executeClassicTransparency")
    private void cavelib$captureDepth(ChunkSectionsToRender chunks, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, Operation<Void> original) {
        if (!PostEffectRegistry.needsSceneDepth()) {
            original.call(chunks, frame, pass);
            return;
        }
        pass.close();
        PostEffectRegistry.captureSceneDepth();
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        try (RenderPass next = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Main, translucent", main.getColorTextureView(), Optional.empty(), main.getDepthTextureView(), OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(next);
            original.call(chunks, frame, next);
        }
    }

    @Inject(method = "executeOit", at = @At("HEAD"))
    private void cavelib$captureDepthOit(CallbackInfo ci) {
        if (PostEffectRegistry.needsSceneDepth()) {
            PostEffectRegistry.captureSceneDepth();
        }
    }
}
