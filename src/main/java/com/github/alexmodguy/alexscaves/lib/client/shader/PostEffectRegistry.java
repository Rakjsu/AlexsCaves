package com.github.alexmodguy.alexscaves.lib.client.shader;

import java.util.OptionalInt;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.OptionalDouble;
import com.github.alexmodguy.alexscaves.lib.CaveLib;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Effects made of geometry drawn into a target of its own, which goes through a post chain and is then added to the
 * screen. An effect is only shown on the frames in which something asked for it, and only in the world: what is drawn
 * with its render types in the hand or in a screen is discarded.
 * <p>
 * The chain sees the target of the effect as {@code minecraft:main}.
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = CaveLib.MOD_ID)
public class PostEffectRegistry {

    private static final Map<Identifier, PostEffect> EFFECTS = new ConcurrentHashMap<>();
    private static final Map<RenderType, Identifier> EFFECT_BY_RENDER_TYPE = new ConcurrentHashMap<>();
    private static final Set<Identifier> LEVEL_EFFECTS = new LinkedHashSet<>();
    private static final CrossFrameResourcePool RESOURCES = new CrossFrameResourcePool(3);

    private static final RenderPipeline BLIT = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(CaveLib.id("pipeline/post_effect_blit"))
            .withVertexShader("core/screenquad")
            .withFragmentShader("core/blit_screen")
            .withSampler("InSampler")
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.OVERLAY), ColorTargetState.WRITE_COLOR))
            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
            .build();

    @Nullable
    private static RenderTarget sceneDepth;
    private static boolean sceneDepthCaptured;
    private static boolean renderingLevel;

    /** @param id of the post chain, as in {@code assets/<namespace>/post_effect/<path>.json} */
    public static void registerEffect(Identifier id) {
        EFFECTS.putIfAbsent(id, new PostEffect(id));
    }

    /** Shows the effect in the frame being drawn. */
    public static void renderEffectForNextTick(Identifier id) {
        PostEffect effect = EFFECTS.get(id);
        if (effect != null) {
            effect.enabled = true;
        }
    }

    /**
     * Runs a whole post chain over the world in the frame being drawn, before the hand is drawn. The post effects of
     * the game run after it.
     */
    public static void renderLevelEffectForNextTick(Identifier id) {
        LEVEL_EFFECTS.add(id);
    }

    /** Sends everything drawn with the render type to the target of the effect. */
    public static RenderType drawnInto(Identifier id, RenderType renderType) {
        EFFECT_BY_RENDER_TYPE.put(renderType, id);
        return renderType;
    }

    /**
     * Keeps the depth of the world from between the solid and the translucent parts, so that
     * effects are seen through water and glass; without it they are hidden by the depth of the finished world.
     */
    @SubscribeEvent
    static void captureSceneDepth(RenderLevelStageEvent.AfterOpaqueFeatures event) {
        if (EFFECTS.values().stream().noneMatch(effect -> effect.enabled)) {
            return;
        }
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (sceneDepth == null) {
            sceneDepth = new TextureTarget("Post effect scene depth", main.width, main.height, true);
        } else if (sceneDepth.width != main.width || sceneDepth.height != main.height) {
            sceneDepth.resize(main.width, main.height);
        }
        sceneDepth.copyDepthFrom(main);
        sceneDepthCaptured = true;
    }

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(BLIT);
    }

    @SubscribeEvent
    static void beforeFrame(RenderFrameEvent.Pre event) {
        renderingLevel = true;
    }

    @SubscribeEvent
    static void afterLevel(RenderLevelStageEvent.AfterLevel event) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        for (PostEffect effect : EFFECTS.values()) {
            if (effect.drawn) {
                PostChain chain = getChain(effect.id);
                if (chain != null) {
                    chain.process(effect.target, RESOURCES);
                    effect.blitTo(main);
                }
            }
            effect.enabled = false;
            effect.drawn = false;
        }
        for (Identifier id : LEVEL_EFFECTS) {
            PostChain chain = getChain(id);
            if (chain != null) {
                chain.process(main, RESOURCES);
            }
        }
        LEVEL_EFFECTS.clear();
        sceneDepthCaptured = false;
        renderingLevel = false;
        RESOURCES.endFrame();
    }

    @Nullable
    private static PostChain getChain(Identifier id) {
        return Minecraft.getInstance().getShaderManager().getPostChain(id, LevelTargetBundle.MAIN_TARGETS);
    }

    private static class PostEffect {
        private final Identifier id;
        @Nullable
        private RenderTarget target;
        private boolean enabled;
        private boolean drawn;

        private PostEffect(Identifier id) {
            this.id = id;
        }

        /** Every batch is hidden by the world only and not by the batches before it, so the depth is copied for each. */
        private void beginBatch() {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            if (this.target == null) {
                this.target = new TextureTarget(this.id.toString(), main.width, main.height, true);
            } else if (this.target.width != main.width || this.target.height != main.height) {
                this.target.resize(main.width, main.height);
            }
            if (!this.drawn) {
                RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.target.getColorTexture(), 0);
                this.drawn = true;
            }
            this.target.copyDepthFrom(sceneDepthCaptured ? sceneDepth : main);
        }

        private void blitTo(RenderTarget main) {
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blit " + this.id, main.getColorTextureView(), OptionalInt.empty())) {
                renderPass.setPipeline(BLIT);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.bindTexture("InSampler", this.target.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                renderPass.draw(0, 3);
            }
        }
    }

    /**
     * Whether what is drawn with the render type goes to an effect instead of the world.
     */
    public static boolean isEffect(RenderType renderType) {
        return EFFECT_BY_RENDER_TYPE.containsKey(renderType);
    }

    /** @return false when the effect is not shown now and nothing was drawn */
    public static boolean drawIntoEffect(RenderType renderType, Runnable draw) {
        PostEffect effect = EFFECTS.get(EFFECT_BY_RENDER_TYPE.get(renderType));
        if (!renderingLevel || effect == null || !effect.enabled) {
            return false;
        }
        effect.beginBatch();
        GpuTextureView color = RenderSystem.outputColorTextureOverride;
        GpuTextureView depth = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride = effect.target.getColorTextureView();
        RenderSystem.outputDepthTextureOverride = effect.target.getDepthTextureView();
        try {
            draw.run();
        } finally {
            RenderSystem.outputColorTextureOverride = color;
            RenderSystem.outputDepthTextureOverride = depth;
        }
        return true;
    }
}
