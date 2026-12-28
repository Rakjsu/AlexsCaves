package com.github.alexmodguy.alexscaves.client.render;

import net.minecraft.client.renderer.RenderPipelines;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;


// one instance per texture: a new one on every call made each mob its own batch
public class ACRenderTypes {

    // the game only has this one drawing into the item target
    private static final Function<Identifier, RenderType> ENTITY_TRANSLUCENT_CULL = Util.memoize((Identifier locationIn) ->
            RenderType.create("entity_translucent_cull", outlined(RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_CULL))
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType entityTranslucentCull(Identifier resourceLocation) {
        return ENTITY_TRANSLUCENT_CULL.apply(resourceLocation);
    }

    private static final Function<Identifier, RenderType> PARTICLE_TRAIL = Util.memoize((Identifier locationIn) ->
            create("particle_trail", ACInternalShaders.UNLIT_FADE, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR))
                    .affectsCrumbling()
                    .sortOnUpload()));

    public static RenderType getParticleTrail(Identifier resourceLocation) {
        return PARTICLE_TRAIL.apply(resourceLocation);
    }

    private static final Function<Identifier, RenderType> VOID_BEING_CLOUD = Util.memoize((Identifier locationIn) ->
            create("void_being", ACInternalShaders.UNLIT_FADE, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling()
                    .sortOnUpload()));

    public static RenderType getVoidBeingCloud(Identifier resourceLocation) {
        return VOID_BEING_CLOUD.apply(resourceLocation);
    }

    private static final Function<Identifier, RenderType> EYES_ALPHA_ENABLED = Util.memoize((Identifier locationIn) ->
            create("eye_alpha", ACInternalShaders.EYES_ALPHA_ENABLED, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling()));

    public static RenderType getEyesAlphaEnabled(Identifier locationIn) {
        return EYES_ALPHA_ENABLED.apply(locationIn);
    }

    private static final RenderType AMBERSOL_SHINE = create("ambersol_shine", ACInternalShaders.AMBERSOL_SHINE, setup -> setup
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .sortOnUpload());

    public static RenderType getAmbersolShine() {
        return AMBERSOL_SHINE;
    }

    private static final RenderType NUCLEEPER_LIGHTS = create("nucleeper_lights", ACInternalShaders.NUCLEEPER_LIGHTS, setup -> setup
            .affectsCrumbling()
            .sortOnUpload());

    public static RenderType getNucleeperLights() {
        return NUCLEEPER_LIGHTS;
    }

    private static final RenderType HOLOGRAM_LIGHTS = PostEffectRegistry.drawnInto(ClientProxy.HOLOGRAM_SHADER, create("hologram_lights", ACInternalShaders.HOLOGRAM_LIGHTS, setup -> setup
            .affectsCrumbling()
            .sortOnUpload()));

    public static RenderType getHologramLights() {
        return HOLOGRAM_LIGHTS;
    }

    private static final RenderType CRUCIBLE_ITEM_BEAM = create("crucible_item_beam", ACInternalShaders.CRUCIBLE_ITEM_BEAM, setup -> setup
            .affectsCrumbling()
            .sortOnUpload());

    public static RenderType getCrucibleItemBeam() {
        return CRUCIBLE_ITEM_BEAM;
    }

    private static final RenderType SUBMARINE_LIGHTS = create("submarine_lights", ACInternalShaders.SUBMARINE_LIGHTS, setup -> setup
            .affectsCrumbling()
            .sortOnUpload());

    public static RenderType getSubmarineLights() {
        return SUBMARINE_LIGHTS;
    }

    private static final Function<Identifier, RenderType> GEL = Util.memoize((Identifier locationIn) ->
            create("ferrouslime_gel", ACInternalShaders.FERROUSLIME_GEL, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .affectsCrumbling()
                    .sortOnUpload()));

    public static RenderType getGel(Identifier locationIn) {
        return GEL.apply(locationIn);
    }

    private static final Function<Identifier, RenderType> RADIATION_GLOW = Util.memoize((Identifier locationIn) ->
            PostEffectRegistry.drawnInto(ClientProxy.IRRADIATED_SHADER, create("radiation_glow", ACInternalShaders.IRRADIATED, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling()
                    .sortOnUpload())));

    public static RenderType getRadiationGlow(Identifier locationIn) {
        return RADIATION_GLOW.apply(locationIn);
    }

    private static final Function<Identifier, RenderType> BLUE_RADIATION_GLOW = Util.memoize((Identifier locationIn) ->
            PostEffectRegistry.drawnInto(ClientProxy.IRRADIATED_SHADER, create("blue_radiation_glow", ACInternalShaders.BLUE_IRRADIATED, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling()
                    .sortOnUpload())));

    public static RenderType getBlueRadiationGlow(Identifier locationIn) {
        return BLUE_RADIATION_GLOW.apply(locationIn);
    }

    // the game only sorts quads
    private static final Function<Identifier, RenderType> GEL_TRIANGLES = Util.memoize((Identifier locationIn) ->
            create("ferrouslime_gel_triangles", ACInternalShaders.FERROUSLIME_GEL_TRIANGLES, setup -> setup
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .affectsCrumbling()));

    public static RenderType getGelTriangles(Identifier locationIn) {
        return GEL_TRIANGLES.apply(locationIn);
    }

    private static final RenderType SUBMARINE_MASK = create("submarine_mask", ACInternalShaders.SUBMARINE_MASK, setup -> setup
            .affectsCrumbling()
            .sortOnUpload());

    public static RenderType getSubmarineMask() {
        return SUBMARINE_MASK;
    }

    private static final Function<Identifier, RenderType> GHOSTLY = Util.memoize((Identifier locationIn) ->
            create("ghostly", ACInternalShaders.GHOSTLY, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()));

    public static RenderType getGhostly(Identifier texture) {
        return GHOSTLY.apply(texture);
    }

    private static final Function<Identifier, RenderType> TESLA_BULB = Util.memoize((Identifier locationIn) ->
            create("tesla_bulb", ACInternalShaders.UNLIT_FADE, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .sortOnUpload()));

    public static RenderType getTeslaBulb(Identifier resourceLocation) {
        return TESLA_BULB.apply(resourceLocation);
    }

    private static final Function<Identifier, RenderType> RAINBOW = Util.memoize((Identifier locationIn) ->
            // Use TRANSLUCENT_TRANSPARENCY like 1.20 for more solid rainbow appearance
            create("rainbow", ACInternalShaders.UNLIT_FADE, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .sortOnUpload()));

    public static RenderType getRainbow(Identifier resourceLocation) {
        return RAINBOW.apply(resourceLocation);
    }

    private static final Function<Identifier, RenderType> HOLOGRAM = Util.memoize((Identifier locationIn) ->
            PostEffectRegistry.drawnInto(ClientProxy.HOLOGRAM_SHADER, create("hologram", ACInternalShaders.HOLOGRAM, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload())));

    public static RenderType getHologram(Identifier locationIn) {
        return HOLOGRAM.apply(locationIn);
    }

    private static final Function<Identifier, RenderType> RED_GHOST = Util.memoize((Identifier locationIn) ->
            create("red_ghost", ACInternalShaders.RED_GHOST, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()));

    public static RenderType getRedGhost(Identifier locationIn) {
        return RED_GHOST.apply(locationIn);
    }

    private static final BiFunction<Identifier, Boolean, RenderType> CAVE_MAP_BACKGROUND = Util.memoize((Identifier locationIn, Boolean showBackground) ->
            create("cave_map_background", showBackground ? ACInternalShaders.CAVE_MAP_BACKGROUND_NO_CULL : ACInternalShaders.CAVE_MAP_BACKGROUND_CULL, setup -> setup
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .sortOnUpload()));

    public static RenderType getCaveMapBackground(Identifier locationIn, boolean showBackground) {
        return CAVE_MAP_BACKGROUND.apply(locationIn, showBackground);
    }

    private static final Function<Identifier, RenderType> SEPIA_BOOK_WIDGET = Util.memoize((Identifier locationIn) ->
            create("book_widget", ACInternalShaders.SEPIA, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .sortOnUpload()));

    public static RenderType getBookWidget(Identifier locationIn, boolean sepia) {
        if(sepia){
            return SEPIA_BOOK_WIDGET.apply(locationIn);
        }else{
            return RenderTypes.entityTranslucent(locationIn);
        }

    }

    private static final Function<Identifier, RenderType> BUBBLED_CULL = Util.memoize((Identifier locationIn) ->
            create("bubbled_cull", ACInternalShaders.BUBBLED_CULL, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()));

    public static RenderType getBubbledCull(Identifier locationIn) {
        return BUBBLED_CULL.apply(locationIn);
    }

    private static final Function<Identifier, RenderType> BUBBLED_NO_CULL = Util.memoize((Identifier locationIn) ->
            create("bubbled_no_cull", ACInternalShaders.BUBBLED_NO_CULL, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .useLightmap()
                    .useOverlay()));

    public static RenderType getBubbledNoCull(Identifier locationIn) {
        return BUBBLED_NO_CULL.apply(locationIn);
    }

    private static final BiFunction<Identifier, Boolean, RenderType> RAYGUN_RAY = Util.memoize((Identifier locationIn, Boolean irradiated) ->
            irradiated(irradiated, create("raygun_ray", ACInternalShaders.UNLIT_FADE_TRIANGLES, setup -> setup
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling())));

    public static RenderType getRaygunRay(Identifier locationIn, boolean irradiated) {
        return RAYGUN_RAY.apply(locationIn, irradiated);
    }

    private static final BiFunction<Identifier, Boolean, RenderType> TREMORZILLA_BEAM = Util.memoize((Identifier locationIn, Boolean irradiated) ->
            irradiated(irradiated, create("tremorzilla_beam", ACInternalShaders.UNLIT_FADE, setup -> setup
                    .withTexture("Sampler0", locationIn)
                    .affectsCrumbling()
                    .sortOnUpload())));

    public static RenderType getTremorzillaBeam(Identifier locationIn, boolean irradiated) {
        return TREMORZILLA_BEAM.apply(locationIn, irradiated);
    }

    private static final Function<Identifier, RenderType> PURPLE_WITCH = Util.memoize((Identifier locationIn) ->
            PostEffectRegistry.drawnInto(ClientProxy.PURPLE_WITCH_SHADER, create("purple_witch", ACInternalShaders.PURPLE_WITCH, setup -> setup
                    .withTexture("Sampler0", locationIn)
                    .sortOnUpload())));

    public static RenderType getPurpleWitch(Identifier locationIn) {
        return PURPLE_WITCH.apply(locationIn);
    }

    private static final Function<Identifier, RenderType> WATCHER_APPEARANCE = Util.memoize((Identifier locationIn) ->
            create("watcher_appearance", ACInternalShaders.WATCHER_APPEARANCE, setup -> outlined(setup)
                    .withTexture("Sampler0", locationIn)
                    .sortOnUpload()));

    public static RenderType getWatcherAppearance(Identifier locationIn) {
        return WATCHER_APPEARANCE.apply(locationIn);
    }

    private static RenderType create(String name, ACInternalShaders.Pipeline pipeline, UnaryOperator<RenderSetup.RenderSetupBuilder> setup) {
        RenderSetup.RenderSetupBuilder builder = setup.apply(RenderSetup.builder(pipeline.pipeline()));
        return RenderType.create(name, builder.createRenderSetup());
    }

    private static RenderSetup.RenderSetupBuilder outlined(RenderSetup.RenderSetupBuilder setup) {
        return setup.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE);
    }

    private static RenderType irradiated(boolean irradiated, RenderType renderType) {
        return irradiated ? PostEffectRegistry.drawnInto(ClientProxy.IRRADIATED_SHADER, renderType) : renderType;
    }

}
