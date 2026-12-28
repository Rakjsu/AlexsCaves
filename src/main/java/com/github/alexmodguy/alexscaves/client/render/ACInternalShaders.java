package com.github.alexmodguy.alexscaves.client.render;

import com.mojang.blaze3d.shaders.UniformType;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@EventBusSubscriber(value = Dist.CLIENT, modid = AlexsCaves.MODID)
public class ACInternalShaders {

    private static final List<Pipeline> PIPELINES = new ArrayList<>();

    private static final BlendFunction EYES_ALPHA = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
    private static final DepthStencilState TEST_AND_WRITE = DepthStencilState.DEFAULT;
    private static final DepthStencilState TEST_ONLY = new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false);
    private static final DepthStencilState SAME_DEPTH = new DepthStencilState(CompareOp.EQUAL, false);

    // the 1.21.1 energy swirl shader
    static final Pipeline UNLIT_FADE = new Pipeline("unlit_fade", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_unlit_fade").withShaderDefine("ALPHA_CUTOUT", 0.1F).withCull(false));
    static final Pipeline UNLIT_FADE_TRIANGLES = new Pipeline("unlit_fade_triangles", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_unlit_fade").withShaderDefine("ALPHA_CUTOUT", 0.1F).withCull(false).withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.TRIANGLES));
    // the 1.21.1 eyes shader
    static final Pipeline EYES_ALPHA_ENABLED = new Pipeline("eyes_alpha", EYES_ALPHA, SAME_DEPTH, builder -> entity(builder, "rendertype_unlit_fade").withCull(false));

    static final Pipeline AMBERSOL_SHINE = new Pipeline("ambersol_shine", EYES_ALPHA, TEST_AND_WRITE, ACInternalShaders::lightning);
    static final Pipeline NUCLEEPER_LIGHTS = new Pipeline("nucleeper_lights", EYES_ALPHA, TEST_ONLY, ACInternalShaders::lightning);
    static final Pipeline CRUCIBLE_ITEM_BEAM = new Pipeline("crucible_item_beam", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, ACInternalShaders::lightning);
    static final Pipeline SUBMARINE_LIGHTS = new Pipeline("submarine_lights", BlendFunction.TRANSLUCENT, TEST_ONLY, ACInternalShaders::lightning);

    static final Pipeline FERROUSLIME_GEL = new Pipeline("ferrouslime_gel", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_ferrouslime_gel").withUniform("Lighting", UniformType.UNIFORM_BUFFER).withCull(false), ACInternalShaders::lightmap);
    static final Pipeline FERROUSLIME_GEL_TRIANGLES = new Pipeline("ferrouslime_gel_triangles", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_ferrouslime_gel").withUniform("Lighting", UniformType.UNIFORM_BUFFER).withCull(false).withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.TRIANGLES), ACInternalShaders::lightmap);
    static final Pipeline GHOSTLY = new Pipeline("ghostly", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_ghostly").withUniform("Lighting", UniformType.UNIFORM_BUFFER).withCull(false), builder -> builder.withSampler("Sampler1"));
    static final Pipeline RED_GHOST = new Pipeline("red_ghost", EYES_ALPHA, TEST_AND_WRITE, builder -> entity(builder, "rendertype_red_ghost").withCull(false), ACInternalShaders::lightmapAndOverlay);
    static final Pipeline SEPIA = new Pipeline("sepia", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_sepia").withCull(false));
    static final Pipeline BUBBLED_CULL = new Pipeline("bubbled_cull", BlendFunction.TRANSLUCENT, TEST_ONLY, builder -> entity(builder, "rendertype_bubbled").withUniform("Lighting", UniformType.UNIFORM_BUFFER), ACInternalShaders::lightmapAndOverlay);
    static final Pipeline BUBBLED_NO_CULL = new Pipeline("bubbled_no_cull", BlendFunction.TRANSLUCENT, TEST_ONLY, builder -> entity(builder, "rendertype_bubbled").withUniform("Lighting", UniformType.UNIFORM_BUFFER).withCull(false), ACInternalShaders::lightmapAndOverlay);
    static final Pipeline WATCHER_APPEARANCE = new Pipeline("watcher_appearance", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> gameEntity(builder).withShaderDefine("EMISSIVE").withShaderDefine("NO_OVERLAY"));

    static final Pipeline CAVE_MAP_BACKGROUND_CULL = new Pipeline("cave_map_background_cull", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, ACInternalShaders::text);
    static final Pipeline CAVE_MAP_BACKGROUND_NO_CULL = new Pipeline("cave_map_background_no_cull", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> text(builder).withCull(false));

    // only ever drawn into the target of a post effect
    static final Pipeline HOLOGRAM_LIGHTS = new Pipeline("hologram_lights", BlendFunction.TRANSLUCENT, TEST_ONLY, builder -> shader(builder, "rendertype_hologram", DefaultVertexFormat.POSITION_COLOR));
    static final Pipeline HOLOGRAM = new Pipeline("hologram", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, ACInternalShaders::gameEntity, ACInternalShaders::lightmapAndOverlay);
    static final Pipeline IRRADIATED = new Pipeline("irradiated", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_irradiated").withCull(false));
    static final Pipeline BLUE_IRRADIATED = new Pipeline("blue_irradiated", BlendFunction.TRANSLUCENT, TEST_AND_WRITE, builder -> entity(builder, "rendertype_blue_irradiated").withCull(false));
    static final Pipeline PURPLE_WITCH = new Pipeline("purple_witch", BlendFunction.LIGHTNING, TEST_AND_WRITE, builder -> shader(builder, "rendertype_purple_witch", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP).withSampler("Sampler0").withCull(false));

    // writes depth and no color
    static final Pipeline SUBMARINE_MASK = new Pipeline("submarine_mask", null, TEST_AND_WRITE, builder -> builder
            .withVertexShader("core/rendertype_water_mask")
            .withFragmentShader("core/rendertype_water_mask")
            .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
            .withCull(false));

    private static RenderPipeline.Builder shader(RenderPipeline.Builder builder, String name, VertexFormat format) {
        Identifier shader = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "core/" + name);
        return builder.withVertexShader(shader).withFragmentShader(shader).withVertexFormat(format, VertexFormat.Mode.QUADS);
    }

    private static RenderPipeline.Builder entity(RenderPipeline.Builder builder, String name) {
        return shader(builder, name, DefaultVertexFormat.ENTITY).withSampler("Sampler0");
    }

    private static RenderPipeline.Builder gameEntity(RenderPipeline.Builder builder) {
        return builder.withVertexShader("core/entity")
                .withFragmentShader("core/entity")
                .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS)
                .withSampler("Sampler0")
                .withUniform("Lighting", UniformType.UNIFORM_BUFFER)
                .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                .withCull(false);
    }

    private static RenderPipeline.Builder lightning(RenderPipeline.Builder builder) {
        return builder.withVertexShader("core/rendertype_lightning")
                .withFragmentShader("core/rendertype_lightning")
                .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS);
    }

    private static RenderPipeline.Builder text(RenderPipeline.Builder builder) {
        return builder.withVertexShader("core/rendertype_text")
                .withFragmentShader("core/rendertype_text")
                .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS)
                .withSampler("Sampler0")
                .withSampler("Sampler2");
    }

    private static void lightmap(RenderPipeline.Builder builder) {
        builder.withSampler("Sampler2");
    }

    private static void lightmapAndOverlay(RenderPipeline.Builder builder) {
        builder.withSampler("Sampler1").withSampler("Sampler2");
    }

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        for (Pipeline pipeline : PIPELINES) {
            event.registerPipeline(pipeline.pipeline());
        }
    }

    /** A pipeline of the mod, built when the game asks for them. */
    static class Pipeline {
        private final Identifier id;
        @Nullable
        private final BlendFunction blend;
        private final DepthStencilState depth;
        private final Consumer<RenderPipeline.Builder> setup;
        private final Consumer<RenderPipeline.Builder> colorSetup;
        private RenderPipeline pipeline;

        private Pipeline(String name, @Nullable BlendFunction blend, DepthStencilState depth, Consumer<RenderPipeline.Builder> setup) {
            this(name, blend, depth, setup, builder -> {
            });
        }

        /** @param colorSetup what only the passes that write color use: lightmap and overlay */
        private Pipeline(String name, @Nullable BlendFunction blend, DepthStencilState depth, Consumer<RenderPipeline.Builder> setup, Consumer<RenderPipeline.Builder> colorSetup) {
            this.id = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, name);
            this.blend = blend;
            this.depth = depth;
            this.setup = setup;
            this.colorSetup = colorSetup;
            PIPELINES.add(this);
        }

        private RenderPipeline.Builder builder() {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET);
            this.setup.accept(builder);
            return builder;
        }

        RenderPipeline pipeline() {
            if (this.pipeline == null) {
                RenderPipeline.Builder builder = builder();
                this.colorSetup.accept(builder);
                this.pipeline = builder.withLocation(this.id.withPrefix("pipeline/"))
                        .withColorTargetState(this.blend == null ? new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE) : new ColorTargetState(this.blend))
                        .withDepthStencilState(this.depth)
                        .build();
            }
            return this.pipeline;
        }
    }
}
