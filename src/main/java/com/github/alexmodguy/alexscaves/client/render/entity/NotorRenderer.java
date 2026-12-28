package com.github.alexmodguy.alexscaves.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.model.*;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.entity.living.*;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MobRenderer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.LivingEntityRenderer;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.animal.fish.TropicalFishLargeModel;
import net.minecraft.client.model.animal.fish.TropicalFishSmallModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.model.animal.golem.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;


public class NotorRenderer extends MobRenderer<NotorEntity, NotorModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/notor.png");
    private static final Identifier TEXTURE_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/notor_glow.png");
    private static final Identifier TEXTURE_EYES = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/notor_eyes.png");
    private static final List<NotorEntity> allOnScreen = new ArrayList<>();

    public NotorRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new NotorModel(), 0.25F);
        this.addLayer(new NotorRenderer.LayerGlow());
    }

    public boolean shouldRender(NotorEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        if (super.shouldRender(entity, camera, x, y, z, partialTicks)) {
            return true;
        } else {
            if (entity.getBeamProgress(1.0F) > 0) {
                Vec3 vec3 = entity.position();
                Vec3 vec31 = entity.getBeamEndPosition(1.0F);
                return camera.isVisible(new AABB(vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z));
            }
            return false;
        }
    }

    protected void scale(NotorEntity mob, PoseStack matrixStackIn, float partialTicks) {
    }

    public void render(NotorEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, source, packedLight);
        Vec3 renderAt = entity.getPosition(partialTicks);
        if (entity.isAlive()) {
            Entity hologramEntity = entity.getHologramEntity();
            boolean scanning = !entity.showingHologram();
            Vec3 hologramScanPos = entity.getBeamEndPosition(partialTicks);
            float beamProgress = entity.getBeamProgress(partialTicks);
            if (hologramEntity != null && entity.showingHologram()) {
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.HOLOGRAM_SHADER);
                poseStack.pushPose();
                poseStack.translate(hologramScanPos.x - renderAt.x, hologramScanPos.y - renderAt.y, hologramScanPos.z - renderAt.z);
                poseStack.scale(1F, entity.getHologramProgress(partialTicks), 1F);
                poseStack.rotate(Axis.YP.rotationDegrees((entity.tickCount + partialTicks) * 3F));
                renderEntityInHologram(hologramEntity, 0, 0, 0, 0, partialTicks, poseStack, source, 240);
                poseStack.popPose();
            }
            if (hologramScanPos != null) {
                Vec3 eyeOffset = entity.getViewVector(1.0F).scale(0.1F);
                Vec3 modelOffset = model.getChainPosition(Vec3.ZERO).add(eyeOffset);
                Vec3 toTranslate = hologramScanPos.subtract(entity.getPosition(partialTicks).add(modelOffset));
                float yRot = ((float) Mth.atan2(toTranslate.x, toTranslate.z)) * 180.0F / (float) Math.PI;
                float xRot = -(float) (Mth.atan2(toTranslate.y, toTranslate.horizontalDistance()) * (double) (180F / (float) Math.PI));
                float length = ((float) toTranslate.length() - (scanning ? 0 : 0)) * beamProgress;
                float width = hologramEntity == null ? 1.3F : hologramEntity.getBbHeight() / 2F;
                poseStack.pushPose();
                poseStack.translate(modelOffset.x, modelOffset.y, modelOffset.z);
                poseStack.rotate(Axis.YP.rotationDegrees(yRot - 90));
                poseStack.rotate(Axis.ZN.rotationDegrees(xRot));
                poseStack.rotate(Axis.ZN.rotationDegrees(90));
                if (scanning) {
                    poseStack.rotate(Axis.YN.rotationDegrees(90));
                }
                PoseStack.Pose posestack$pose = poseStack.last();
                Matrix4f matrix4f1 = posestack$pose.pose();
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.HOLOGRAM_SHADER);
                VertexConsumer lightConsumer = source.getBuffer(ACRenderTypes.getHologramLights());
                shineOriginVertex(lightConsumer, matrix4f1, 0, 0);
                shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
                shineRightCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
                shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
                poseStack.popPose();
            }
        }

    }

    public static <E extends Entity> void renderEntityInHologram(E entityIn, double x, double y, double z, float yaw, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn, int packedLight) {
        PostEffectRegistry.renderEffectForNextTick(ClientProxy.HOLOGRAM_SHADER);

        net.minecraft.client.renderer.entity.EntityRenderer<? super E, ?> render = null;
        EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            render = manager.getRenderer(entityIn);
            float xRot = entityIn.getXRot();
            float xRotOld = entityIn.xRotO;
            float yRot = entityIn.getYRot();
            float yRotOld = entityIn.yRotO;
            float yBodyRot = 0;
            float yBodyRotOld = 0;
            float headRot = 0;
            float headRotOld = 0;
            if (entityIn instanceof LivingEntity living) {
                headRot = living.yHeadRot;
                headRotOld = living.yHeadRotO;
                yBodyRot = living.yBodyRot;
                yBodyRotOld = living.yBodyRotO;
                living.yHeadRot = 0;
                living.yHeadRotO = 0;
                living.yBodyRot = 0;
                living.yBodyRotO = 0;
                entityIn.setXRot(0);
                entityIn.xRotO = 0;
                entityIn.setYRot(0);
                entityIn.yRotO = 0;
                if ((Object) render instanceof LivingEntityRenderer renderer && renderer.getModel() != null) {
                    renderClassicModelInHologram(living, renderer, partialTicks, matrixStack, bufferIn);
                } else if ((Object) render instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer renderer && renderer.getModel() != null) {
                    renderGameModelInHologram(living, renderer, partialTicks, matrixStack, bufferIn);
                } else if ((Object) render instanceof FerrouslimeRenderer ferrouslimeRenderer && living instanceof FerrouslimeEntity ferrouslime) {
                    matrixStack.pushPose();
                    matrixStack.translate(0, -1, 0);
                    matrixStack.scale(-living.getScale(), -living.getScale(), living.getScale());
                    VertexConsumer ivertexbuilder = bufferIn.getBuffer(ACRenderTypes.getHologram(ferrouslimeRenderer.getTextureLocation(ferrouslime)));
                    FerrouslimeRenderer.FERROUSLIME_MODEL.setupAnim(ferrouslime, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F);
                    FerrouslimeRenderer.FERROUSLIME_MODEL.renderToBuffer(matrixStack, ivertexbuilder, 240, OverlayTexture.NO_OVERLAY, -1);
                    matrixStack.popPose();
                }
                entityIn.setXRot(xRot);
                entityIn.xRotO = xRotOld;
                entityIn.setYRot(yRot);
                entityIn.yRotO = yRotOld;
                living.yHeadRot = headRot;
                living.yHeadRotO = headRotOld;
                living.yBodyRot = yBodyRot;
                living.yBodyRotO = yBodyRotOld;
            }
        } catch (Throwable throwable3) {
            CrashReport crashreport = CrashReport.forThrowable(throwable3, "Rendering entity in world");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
            entityIn.fillCrashReportCategory(crashreportcategory);
            CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
            crashreportcategory1.setDetail("Assigned renderer", render);
            crashreportcategory1.setDetail("Rotation", Float.valueOf(yaw));
            crashreportcategory1.setDetail("Delta", Float.valueOf(partialTicks));
            throw new ReportedException(crashreport);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void renderClassicModelInHologram(LivingEntity living, LivingEntityRenderer renderer, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn) {
        BasicEntityModel model = renderer.getModel();
        Identifier texture = renderer.getTextureLocation(living);
        if (living instanceof DeepOneMageEntity) {
            texture = DeepOneMageRenderer.TEXTURE;
        } else if (living instanceof GummyBearEntity gummyBearEntity && (Object) renderer instanceof GummyBearRenderer gummyBearRenderer) {
            texture = gummyBearRenderer.getOutsideTextureLocation(gummyBearEntity);
            model = GummyBearRenderer.OUTSIDE_MODEL;
        }
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(ACRenderTypes.getHologram(texture));
        matrixStack.pushPose();
        boolean shouldSit = living.isPassenger() && (living.getVehicle() != null && living.getVehicle().shouldRiderSit());
        model.young = living.isBaby();
        model.riding = shouldSit;
        model.attackTime = living.getSwingAnimation(partialTicks);
        if(model instanceof UnderzealotModel underzealotModel){
            underzealotModel.noBurrowing = true;
        }
        if(model instanceof HullbreakerModel hullbreakerModel){
            hullbreakerModel.straighten = true;
        }
        if(model instanceof SauropodBaseModel sauropodBaseModel){
            sauropodBaseModel.straighten = true;
        }
        if(model instanceof TremorzillaModel tremorzillaModel){
            tremorzillaModel.straighten = true;
        }
        model.setupAnim(living, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F);

        if(model instanceof UnderzealotModel underzealotModel){
            underzealotModel.noBurrowing = false;
        }
        if(model instanceof HullbreakerModel hullbreakerModel){
            hullbreakerModel.straighten = false;
        }
        if(model instanceof SauropodBaseModel sauropodBaseModel){
            sauropodBaseModel.straighten = false;
        }
        if(model instanceof TremorzillaModel tremorzillaModel){
            tremorzillaModel.straighten = false;
        }
        if(model instanceof GummyBearModel gummyBearModel){
            gummyBearModel.ignoreColor = true;
        }
        matrixStack.translate(0, -1.5F, 0);
        matrixStack.scale(-living.getScale(), -living.getScale(), living.getScale());
        ((LivingEntityRendererAccessor) (Object) renderer).scaleForHologram(living, matrixStack, partialTicks);
        // models are built 1.5 blocks above the ground, and that offset grows with the scale of the renderer
        matrixStack.translate(0, -1.501F, 0);
        if(living instanceof CaramelCubeEntity caramelCubeEntity){
            float scaleBy = caramelCubeEntity.getSlimeSize() == 2 ? 4 : caramelCubeEntity.getSlimeSize() == 1 ? 2 : 1;
            matrixStack.translate(0, -scaleBy * 0.25F, 0);
        }
        model.renderToBuffer(matrixStack, ivertexbuilder, 240, OverlayTexture.NO_OVERLAY, -1);
        matrixStack.popPose();
        if(model instanceof GummyBearModel gummyBearModel){
            gummyBearModel.ignoreColor = false;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void renderGameModelInHologram(LivingEntity living, net.minecraft.client.renderer.entity.LivingEntityRenderer renderer, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn) {
        LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState(living, partialTicks);
        state.walkAnimationPos = 0.0F;
        state.walkAnimationSpeed = 0.0F;
        state.ageInTicks = -0.1F;
        state.yRot = 0.0F;
        state.xRot = 0.0F;
        state.bodyRot = 0.0F;
        if (state instanceof HumanoidRenderState humanoidState) {
            humanoidState.isCrouching = false;
        }
        EntityModel model = renderer.getModel();
        int color = -1;
        if (state instanceof TropicalFishRenderState fishState) {
            // the renderer keeps the model of the last fish it has drawn
            model = fishState.pattern.base() == TropicalFish.Base.SMALL ? HologramLayers.FISH_SMALL : HologramLayers.FISH_LARGE;
            color = fishState.baseColor;
        }
        VertexConsumer ivertexbuilder = bufferIn.getBuffer(ACRenderTypes.getHologram(renderer.getTextureLocation(state)));
        matrixStack.pushPose();
        model.setupAnim(state);
        matrixStack.translate(0, -1.5F, 0);
        matrixStack.scale(-living.getScale(), -living.getScale(), living.getScale());
        scaleForHologram(renderer, state, matrixStack);
        // models are built 1.5 blocks above the ground, and that offset grows with the scale of the renderer
        matrixStack.translate(0, -1.501F, 0);
        model.renderToBuffer(matrixStack, ivertexbuilder, 240, OverlayTexture.NO_OVERLAY, color);
        renderLayerInHologram(living, renderer, state, model, matrixStack, bufferIn);
        matrixStack.popPose();
    }

    private static void scaleForHologram(net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?, ?> renderer, LivingEntityRenderState state, PoseStack matrixStack) {
        try {
            ObfuscationReflectionHelper.findMethod(net.minecraft.client.renderer.entity.LivingEntityRenderer.class, "scale", LivingEntityRenderState.class, PoseStack.class).invoke(renderer, state, matrixStack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** What the vanilla renderers of these mobs draw in a layer, on top of their model. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void renderLayerInHologram(LivingEntity living, net.minecraft.client.renderer.entity.LivingEntityRenderer renderer, LivingEntityRenderState state, EntityModel model, PoseStack matrixStack, MultiBufferSource bufferIn) {
        if (state instanceof TropicalFishRenderState fishState) {
            boolean small = fishState.pattern.base() == TropicalFish.Base.SMALL;
            Identifier pattern = Identifier.withDefaultNamespace("textures/entity/fish/tropical_" + (small ? "a" : "b") + "_pattern_" + ((fishState.pattern.getPackedId() >> 8) + 1) + ".png");
            EntityModel<TropicalFishRenderState> patternModel = small ? HologramLayers.FISH_SMALL_PATTERN : HologramLayers.FISH_LARGE_PATTERN;
            patternModel.setupAnim(fishState);
            patternModel.renderToBuffer(matrixStack, bufferIn.getBuffer(ACRenderTypes.getHologram(pattern)), 240, OverlayTexture.NO_OVERLAY, fishState.patternColor);
        } else if (renderer instanceof StrayRenderer && state instanceof SkeletonRenderState skeletonState) {
            HologramLayers.STRAY_CLOTHES.setupAnim(skeletonState);
            HologramLayers.STRAY_CLOTHES.renderToBuffer(matrixStack, bufferIn.getBuffer(ACRenderTypes.getHologram(HologramLayers.STRAY_CLOTHES_TEXTURE)), 240, OverlayTexture.NO_OVERLAY, -1);
        } else if (renderer instanceof SlimeRenderer) {
            HologramLayers.SLIME_OUTER.setupAnim(state);
            HologramLayers.SLIME_OUTER.renderToBuffer(matrixStack, bufferIn.getBuffer(ACRenderTypes.getHologram(renderer.getTextureLocation(state))), 240, OverlayTexture.NO_OVERLAY, -1);
        } else if (living instanceof SnowGolem snowGolem && snowGolem.hasPumpkin() && renderer instanceof SnowGolemRenderer && model instanceof SnowGolemModel snowGolemModel) {
            matrixStack.pushPose();
            snowGolemModel.getHead().translateAndRotate(matrixStack);
            matrixStack.translate(0.0F, -0.34375F, 0.0F);
            matrixStack.rotate(Axis.YP.rotationDegrees(180.0F));
            matrixStack.scale(0.625F, -0.625F, -0.625F);
            matrixStack.translate(-0.5F, -0.5F, -0.5F);
            VertexConsumer pumpkin = bufferIn.getBuffer(ACRenderTypes.getHologram(TextureAtlas.LOCATION_BLOCKS));
            for (BakedQuad quad : ClassicModels.blockQuads(Blocks.CARVED_PUMPKIN.defaultBlockState())) {
                ClassicModels.putQuad(matrixStack.last(), pumpkin, quad, 1.0F, 1.0F, 1.0F, 1.0F, 240, OverlayTexture.NO_OVERLAY);
            }
            matrixStack.popPose();
        }
    }

    private static void shineOriginVertex(VertexConsumer p_114220_, Matrix4f p_114221_, float xOffset, float yOffset) {
        p_114220_.addVertex(p_114221_, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 230);
    }

    private static void shineLeftCornerVertex(VertexConsumer p_114215_, Matrix4f p_114216_, float p_114217_, float p_114218_, float xOffset, float yOffset) {
        p_114215_.addVertex(p_114216_, -ACMath.HALF_SQRT_3 * p_114218_, p_114217_, 0).setColor(0, 0, 255, 0);
    }

    private static void shineRightCornerVertex(VertexConsumer p_114224_, Matrix4f p_114225_, float p_114226_, float p_114227_, float xOffset, float yOffset) {
        p_114224_.addVertex(p_114225_, ACMath.HALF_SQRT_3 * p_114227_, p_114226_, 0).setColor(0, 0, 255, 0);
    }


    public Identifier getTextureLocation(NotorEntity entity) {
        return TEXTURE;
    }

    /** Baked the first time one of these mobs is shown. */
    private static class HologramLayers {
        private static final Identifier STRAY_CLOTHES_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/stray_overlay.png");
        private static final EntityModel<TropicalFishRenderState> FISH_SMALL = new TropicalFishSmallModel(bake(ModelLayers.TROPICAL_FISH_SMALL));
        private static final EntityModel<TropicalFishRenderState> FISH_LARGE = new TropicalFishLargeModel(bake(ModelLayers.TROPICAL_FISH_LARGE));
        private static final EntityModel<TropicalFishRenderState> FISH_SMALL_PATTERN = new TropicalFishSmallModel(bake(ModelLayers.TROPICAL_FISH_SMALL_PATTERN));
        private static final EntityModel<TropicalFishRenderState> FISH_LARGE_PATTERN = new TropicalFishLargeModel(bake(ModelLayers.TROPICAL_FISH_LARGE_PATTERN));
        private static final SkeletonModel<SkeletonRenderState> STRAY_CLOTHES = new SkeletonModel<>(bake(ModelLayers.STRAY_OUTER_LAYER));
        private static final SlimeModel SLIME_OUTER = new SlimeModel(bake(ModelLayers.SLIME_OUTER));

        private static ModelPart bake(ModelLayerLocation location) {
            return Minecraft.getInstance().getEntityModels().bakeLayer(location);
        }
    }

    class LayerGlow extends RenderLayer<NotorEntity, NotorModel> {

        public LayerGlow() {
            super(NotorRenderer.this);
        }

        public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn, NotorEntity entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!entitylivingbaseIn.isInvisible()) {
                VertexConsumer ivertexbuilder = bufferIn.getBuffer(ACRenderTypes.getGhostly(TEXTURE_GLOW));
                float alpha = 1F;
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(entitylivingbaseIn, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
            }
            VertexConsumer ivertexbuilder2;
            if (entitylivingbaseIn.getBeamProgress(partialTicks) > 0) {
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.HOLOGRAM_SHADER);
                ivertexbuilder2 = bufferIn.getBuffer(ACRenderTypes.getHologram(TEXTURE_EYES));
            } else {
                ivertexbuilder2 = bufferIn.getBuffer(RenderTypes.eyes(TEXTURE_EYES));
            }
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder2, packedLightIn, LivingEntityRenderer.getOverlayCoords(entitylivingbaseIn, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, 1.0F));

        }
    }
}


