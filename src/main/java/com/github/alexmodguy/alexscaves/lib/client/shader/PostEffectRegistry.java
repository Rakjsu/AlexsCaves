package com.github.alexmodguy.alexscaves.lib.client.shader;

import com.github.alexmodguy.alexscaves.lib.CaveLib;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector4f;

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
    private static final Vector4f TRANSPARENT = new Vector4f();

    private static final RenderPipeline BLIT = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(CaveLib.id("pipeline/post_effect_blit"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader("core/blit_screen")
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.OVERLAY), ColorTargetState.WRITE_COLOR))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();

    @Nullable
    private static FeatureRenderDispatcher wrappedDispatcher;
    @Nullable
    private static RenderTarget sceneDepth;
    private static boolean sceneDepthCaptured;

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

    /** Whether something will be drawn for an effect in this frame, and so needs to be hidden by the world. */
    public static boolean needsSceneDepth() {
        return EFFECTS.values().stream().anyMatch(effect -> effect.pending);
    }

    /**
     * Keeps the depth of the world as it is now. To be called between the solid and the translucent parts, so that
     * effects are seen through water and glass; without it they are hidden by the depth of the finished world.
     */
    public static void captureSceneDepth() {
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (sceneDepth == null) {
            sceneDepth = new TextureTarget("Post effect scene depth", main.width, main.height, null, GpuFormat.D32_FLOAT);
        } else if (sceneDepth.width != main.width || sceneDepth.height != main.height) {
            sceneDepth.resize(main.width, main.height);
        }
        sceneDepth.copyDepthFrom(main);
        sceneDepthCaptured = true;
    }

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(BLIT, RenderPassLayouts.COLOR_ONLY);
    }

    @SubscribeEvent
    static void beforeFrame(RenderFrameEvent.Pre event) {
        FeatureRenderDispatcher dispatcher = Minecraft.getInstance().gameRenderer.featureRenderDispatcher();
        if (dispatcher != wrappedDispatcher) {
            wrappedDispatcher = dispatcher;
            FeatureRendererMap renderers = dispatcher.featureRenderers;
            renderers.put(CustomFeatureRenderer.TYPE, new EffectFeatureRenderer<>(renderers.getOrThrow(CustomFeatureRenderer.TYPE), new CustomFeatureRenderer(), CustomFeatureRenderer.Submit::renderType));
            renderers.put(ModelFeatureRenderer.TYPE, new EffectFeatureRenderer<>(renderers.getOrThrow(ModelFeatureRenderer.TYPE), new ModelFeatureRenderer(), ModelFeatureRenderer.Submit::renderType));
        }
    }

    @SubscribeEvent
    static void afterLevel(RenderLevelStageEvent.AfterLevel event) {
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        for (PostEffect effect : EFFECTS.values()) {
            if (effect.drawn) {
                PostChain chain = getChain(effect.id);
                if (chain != null) {
                    chain.process(effect.target, RESOURCES);
                    effect.blitTo(main);
                }
            }
            effect.enabled = false;
            effect.pending = false;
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
        private boolean pending;
        private boolean drawn;

        private PostEffect(Identifier id) {
            this.id = id;
        }

        /** Every batch is hidden by the world only and not by the batches before it, so the depth is copied for each. */
        private RenderPass beginBatch() {
            RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            if (this.target == null) {
                this.target = new TextureTarget(this.id.toString(), main.width, main.height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
            } else if (this.target.width != main.width || this.target.height != main.height) {
                this.target.resize(main.width, main.height);
            }
            if (!this.drawn) {
                RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.target.getColorTexture(), TRANSPARENT);
                this.drawn = true;
            }
            this.target.copyDepthFrom(sceneDepthCaptured ? sceneDepth : main);
            RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(this.id::toString, RenderPassLayouts.COLOR_DEPTH, this.target.getColorTextureView(), this.target.getDepthTextureView());
            RenderSystem.bindDefaultUniforms(renderPass);
            return renderPass;
        }

        private void blitTo(RenderTarget main) {
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blit " + this.id, RenderPassLayouts.COLOR_ONLY, main.getColorTextureView())) {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(BLIT, renderPass.activeSubpass()));
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("InSampler", this.target.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                renderPass.draw(3, 1, 0, 0);
            }
        }
    }

    /** Takes the draws of the effects out of the ones the game does, and does them once the world is finished. */
    private static class EffectFeatureRenderer<S extends SubmitNode> implements FeatureRenderer<S> {
        private final FeatureRenderer<S> normal;
        private final FeatureRenderer<S> effects;
        private final Function<S, RenderType> renderType;
        private final List<PostEffect> effectGroups = new ArrayList<>();

        private EffectFeatureRenderer(FeatureRenderer<S> normal, FeatureRenderer<S> effects, Function<S, RenderType> renderType) {
            this.normal = normal;
            this.effects = effects;
            this.renderType = renderType;
        }

        @Override
        public void beginPrepare(FeatureFrameContext context) {
            this.normal.beginPrepare(context);
            this.effects.beginPrepare(context);
        }

        @Override
        public void prepareGroup(FeatureFrameContext context, List<S> submits, boolean strictlyOrdered) {
            List<S> kept = submits;
            Map<RenderType, List<S>> taken = Map.of();
            for (int i = 0; i < submits.size(); i++) {
                S submit = submits.get(i);
                RenderType type = this.renderType.apply(submit);
                if (EFFECT_BY_RENDER_TYPE.containsKey(type)) {
                    if (kept == submits) {
                        kept = new ArrayList<>(submits.subList(0, i));
                        taken = new LinkedHashMap<>();
                    }
                    taken.computeIfAbsent(type, unused -> new ArrayList<>()).add(submit);
                } else if (kept != submits) {
                    kept.add(submit);
                }
            }
            // even when empty: groups are numbered
            this.normal.prepareGroup(context, kept, strictlyOrdered);
            if (RenderSystem.isRenderingLevel) {
                taken.forEach((type, list) -> {
                    PostEffect effect = EFFECTS.get(EFFECT_BY_RENDER_TYPE.get(type));
                    if (effect != null && effect.enabled) {
                        this.effects.prepareGroup(context, list, strictlyOrdered);
                        this.effectGroups.add(effect);
                        effect.pending = true;
                    }
                });
            }
        }

        @Override
        public void finishPrepare(FeatureFrameContext context) {
            this.normal.finishPrepare(context);
            this.effects.finishPrepare(context);
        }

        @Override
        public void executeGroup(FeatureFrameContext context, @Nullable OitStage stage, RenderPass renderPass, int groupIndex, List<S> submits, boolean strictlyOrdered) {
            this.normal.executeGroup(context, stage, renderPass, groupIndex, submits, strictlyOrdered);
        }

        @Override
        public void finishExecute(FeatureFrameContext context) {
            for (int i = 0; i < this.effectGroups.size(); i++) {
                try (RenderPass renderPass = this.effectGroups.get(i).beginBatch()) {
                    this.effects.executeGroup(context, null, renderPass, i, List.of(), false);
                }
            }
            this.effectGroups.clear();
            this.effects.finishExecute(context);
            this.normal.finishExecute(context);
        }

        @Override
        public void close() {
            this.normal.close();
            this.effects.close();
        }
    }
}
