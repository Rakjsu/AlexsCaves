package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.render.entity.GummyBearRenderer;
import com.github.alexmodguy.alexscaves.server.entity.living.GummyBearEntity;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.github.alexmodguy.alexscaves.server.potion.DarknessIncarnateEffect;
import com.github.alexmodguy.alexscaves.server.potion.IrradiatedEffect;
import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import net.minecraft.client.model.HumanoidModel;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.LivingEntityRenderer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayerParent;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class ACPotionEffectLayer extends RenderLayer {

    private static final Identifier TEXTURE_BUBBLE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/entity/deep_one/bubble.png");
    private static final Identifier TEXTURE_WATER = Identifier.parse("textures/block/water_still.png");
    public static final Identifier INSIDE_BUBBLE_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/misc/inside_bubble.png");
    public static final Identifier TEXTURE_DARKNESS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/entity/darkness_incarnate.png");
    public static final Identifier TEXTURE_SUGAR_RUSH = Identifier.fromNamespaceAndPath(AlexsCaves.MODID,
            "textures/entity/sugar_rush.png");
    private RenderLayerParent parent;

    public ACPotionEffectLayer(RenderLayerParent parent) {
        super(parent);
        this.parent = parent;
    }

    public static void renderBubbledFirstPerson(PoseStack poseStack, SubmitNodeCollector collector) {
        poseStack.pushPose();
        renderBubbledFluid(Minecraft.getInstance(), poseStack, collector, TEXTURE_BUBBLE, false);
        renderBubbledFluid(Minecraft.getInstance(), poseStack, collector, INSIDE_BUBBLE_TEXTURE, true);
        poseStack.popPose();
    }

    public static void renderBubbledFluid(Minecraft p110726, PoseStack poseStack, SubmitNodeCollector collector, Identifier texture,
            boolean translate) {
        BlockPos blockpos = BlockPos.containing(p110726.player.getX(), p110726.player.getEyeY(), p110726.player.getZ());
        float f = Lightmap.getBrightness(p110726.player.level().dimensionType(),
                p110726.player.level().getMaxLocalRawBrightness(blockpos));
        int color = ARGB.colorFromFloat(translate ? 0.3F : 1.0F, f, f, f);
        float yRot = p110726.player.getYRot();
        float xRot = p110726.player.getXRot();
        collector.submitCustomGeometry(poseStack, RenderTypes.blockScreenEffect(texture), (pose, buffer) -> {
            Matrix4f matrix4f = pose.pose();
            if (translate) {
                float f7 = -yRot / 64.0F;
                float f8 = xRot / 64.0F;
                buffer.addVertex(matrix4f, -1.0F, -1.0F, -0.5F).setUv(4.0F + f7, 4.0F + f8).setColor(color);
                buffer.addVertex(matrix4f, 1.0F, -1.0F, -0.5F).setUv(0.0F + f7, 4.0F + f8).setColor(color);
                buffer.addVertex(matrix4f, 1.0F, 1.0F, -0.5F).setUv(0.0F + f7, 0.0F + f8).setColor(color);
                buffer.addVertex(matrix4f, -1.0F, 1.0F, -0.5F).setUv(4.0F + f7, 0.0F + f8).setColor(color);
            } else {
                float min = -0.5F;
                float max = 1.5F;
                buffer.addVertex(matrix4f, -1.0F, -1.0F, -0.5F).setUv(max, max).setColor(color);
                buffer.addVertex(matrix4f, 1.0F, -1.0F, -0.5F).setUv(min, max).setColor(color);
                buffer.addVertex(matrix4f, 1.0F, 1.0F, -0.5F).setUv(min, min).setColor(color);
                buffer.addVertex(matrix4f, -1.0F, 1.0F, -0.5F).setUv(max, min).setColor(color);
            }
        });
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn, Entity entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
            float headPitch) {
        if (entity instanceof LivingEntity living) {
            if (living.hasEffect(ACEffectRegistry.IRRADIATED)
                    && AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get() && !living.isInvisible()) {
                BasicEntityModel glowModel = this.getParentModel();
                Identifier glowTexture = getTextureLocation(entity);
                if (living instanceof GummyBearEntity gummyBear && parent instanceof GummyBearRenderer gummyBearRenderer) {
                    // the parent model is the stomach, which is invisible while empty
                    GummyBearRenderer.OUTSIDE_MODEL.attackTime = glowModel.attackTime;
                    GummyBearRenderer.OUTSIDE_MODEL.riding = glowModel.riding;
                    GummyBearRenderer.OUTSIDE_MODEL.young = glowModel.young;
                    GummyBearRenderer.OUTSIDE_MODEL.setupAnim(gummyBear, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                    glowModel = GummyBearRenderer.OUTSIDE_MODEL;
                    glowTexture = gummyBearRenderer.getOutsideTextureLocation(gummyBear);
                }
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
                int level = living.getEffect(ACEffectRegistry.IRRADIATED).getAmplifier() + 1;
                VertexConsumer ivertexbuilder = bufferIn.getBuffer(level >= IrradiatedEffect.BLUE_LEVEL
                        ? ACRenderTypes.getBlueRadiationGlow(glowTexture)
                        : ACRenderTypes.getRadiationGlow(glowTexture));
                float alpha = level >= IrradiatedEffect.BLUE_LEVEL ? 0.9F : Math.min(level * 0.33F, 1F);
                poseStack.pushPose();
                glowModel.renderToBuffer(poseStack, ivertexbuilder, packedLightIn,
                        LivingEntityRenderer.getOverlayCoords((LivingEntity) entity, 0), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
                poseStack.popPose();
            }
            renderBubbled(living, partialTicks, ageInTicks, poseStack, bufferIn, packedLightIn);
            if (living.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE)
                    && AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get() && living.isAlive()) {
                VertexConsumer ivertexbuilder = bufferIn
                        .getBuffer(RenderTypes.entityTranslucent(getTextureLocation(entity)));
                poseStack.pushPose();
                float alpha = DarknessIncarnateEffect.getIntensity(living, partialTicks, 25F);
                this.getParentModel().renderToBuffer(poseStack, ivertexbuilder, 0,
                        LivingEntityRenderer.getOverlayCoords((LivingEntity) entity, 0), ColorUtil.packColor(0.0F, 0.0F, 0.0F, alpha));
                poseStack.popPose();
            }
        }
    }

    private static void renderBubbled(LivingEntity living, float partialTicks, float ageInTicks, PoseStack poseStack,
            MultiBufferSource bufferIn, int packedLightIn) {
        // Check both the MobEffect (for local player) and client-side visual tracker (for remote entities)
        if ((living.hasEffect(ACEffectRegistry.BUBBLED) || AlexsCaves.PROXY.hasBubbledEffectVisual(living.getId())) && living.isAlive()) {
            float bodyYaw = Mth.rotLerp(partialTicks, living.yBodyRotO, living.yBodyRot);
            poseStack.pushPose();
            float size = (float) Math.ceil(Math.max(living.getBbHeight(), living.getBbWidth()));
            poseStack.translate(0, 1.4 - size * 0.5F, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(180 - bodyYaw));
            poseStack.scale(1.1F, 1.1F, 1.1F);
            float waterAnimOffset = (float) (Math.round(ageInTicks * 0.4)) % 16.0F;
            renderBubble(living, partialTicks, poseStack,
                    bufferIn.getBuffer(ACRenderTypes.getBubbledCull(TEXTURE_WATER)), size - 0.1F, packedLightIn,
                    size * 0.5F, size * 0.5F * 0.0625F, -0.0625F * waterAnimOffset, true);
            renderBubble(living, partialTicks, poseStack,
                    bufferIn.getBuffer(ACRenderTypes.getBubbledNoCull(TEXTURE_BUBBLE)), size, packedLightIn, 1, 1,
                    0, false);
            poseStack.popPose();
        }
    }

    private static void renderBubble(LivingEntity entity, float partialTicks, PoseStack poseStack,
            VertexConsumer consumer, float size, int packedLight, float textureScaleXZ, float textureScaleY,
            float uvOffset, boolean water) {
        Matrix4f cubeAt = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        float cubeStart = size * -0.5F;
        float cubeEnd = size * 0.5F;
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeStart, cubeEnd, cubeEnd,
                cubeEnd, cubeEnd, cubeEnd, textureScaleXZ, textureScaleY, uvOffset, water);
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeEnd, cubeStart,
                cubeStart, cubeStart, cubeStart, cubeStart, textureScaleXZ, textureScaleY, uvOffset, water);
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeEnd, cubeEnd, cubeEnd, cubeStart, cubeStart,
                cubeEnd, cubeEnd, cubeStart, textureScaleXZ, textureScaleY, uvOffset, water);
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeStart, cubeStart, cubeEnd,
                cubeStart, cubeEnd, cubeEnd, cubeStart, textureScaleXZ, textureScaleY, uvOffset, water);
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeStart, cubeStart,
                cubeStart, cubeStart, cubeEnd, cubeEnd, textureScaleXZ, textureScaleY, uvOffset, water);
        renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeEnd, cubeEnd, cubeEnd,
                cubeEnd, cubeStart, cubeStart, textureScaleXZ, textureScaleY, uvOffset, water);
    }

    private static void renderCubeFace(LivingEntity entity, Matrix4f matrix4f, Matrix3f matrix3f,
            VertexConsumer vertexConsumer, int packedLightIn, float f1, float f2, float f3, float f4, float f5,
            float f6, float f7, float f8, float textureScaleXZ, float textureScaleY, float uvOffset, boolean water) {
        int overlayCoords = OverlayTexture.NO_OVERLAY;
        int colorR = 255;
        int colorG = 255;
        int colorB = 255;
        int colorA = water ? 200 : 255;
        if (water) {
            int waterColorAt = entity.level().getBiome(entity.blockPosition()).value().getWaterColor();
            colorR = waterColorAt >> 16 & 255;
            colorG = waterColorAt >> 8 & 255;
            colorB = waterColorAt & 255;
        }
        vertexConsumer.addVertex(matrix4f, f1, f3, f5).setColor(colorR, colorG, colorB, colorA)
                .setUv((float) 0, (float) textureScaleY + uvOffset).setOverlay(overlayCoords).setLight(packedLightIn)
                .setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f2, f3, f6).setColor(colorR, colorG, colorB, colorA)
                .setUv((float) textureScaleXZ, (float) textureScaleY + uvOffset).setOverlay(overlayCoords)
                .setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f2, f4, f7).setColor(colorR, colorG, colorB, colorA)
                .setUv((float) textureScaleXZ, (float) uvOffset).setOverlay(overlayCoords).setLight(packedLightIn)
                .setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f1, f4, f8).setColor(colorR, colorG, colorB, colorA)
                .setUv((float) 0, (float) uvOffset).setOverlay(overlayCoords).setLight(packedLightIn)
                .setNormal(0.0F, -1.0F, 0.0F);
    }
    /** The same effects on the game's own renderers, which draw from a render state. */
    public static class Vanilla<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends net.minecraft.client.renderer.entity.layers.RenderLayer<S, M> {
        private final net.minecraft.client.renderer.entity.LivingEntityRenderer<?, S, M> renderer;

        public Vanilla(net.minecraft.client.renderer.entity.LivingEntityRenderer<?, S, M> renderer) {
            super(renderer);
            this.renderer = renderer;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
            if (!(ClientProxy.getRenderedEntity(state) instanceof LivingEntity living)) {
                return;
            }
            float partialTicks = state.partialTick;
            int overlay = net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(state, 0.0F);
            if (living.hasEffect(ACEffectRegistry.IRRADIATED)
                    && AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get() && !living.isInvisible()) {
                Identifier glowTexture = this.renderer.getTextureLocation(state);
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.IRRADIATED_SHADER);
                int level = living.getEffect(ACEffectRegistry.IRRADIATED).getAmplifier() + 1;
                float alpha = level >= IrradiatedEffect.BLUE_LEVEL ? 0.9F : Math.min(level * 0.33F, 1F);
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, level >= IrradiatedEffect.BLUE_LEVEL
                        ? ACRenderTypes.getBlueRadiationGlow(glowTexture)
                        : ACRenderTypes.getRadiationGlow(glowTexture), lightCoords, overlay, ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha), null, state.outlineColor, null);
            }
            try (SubmittingBufferSource source = new SubmittingBufferSource(collector)) {
                renderBubbled(living, partialTicks, state.ageInTicks, poseStack, source, lightCoords);
            }
            if (living.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE)
                    && AlexsCaves.CLIENT_CONFIG.radiationGlowEffect.get() && living.isAlive()) {
                float alpha = DarknessIncarnateEffect.getIntensity(living, partialTicks, 25F);
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(this.renderer.getTextureLocation(state)), 0, overlay, ColorUtil.packColor(0.0F, 0.0F, 0.0F, alpha), null, state.outlineColor, null);
            }
            if (living.hasEffect(ACEffectRegistry.SUGAR_RUSH) && this.getParentModel() instanceof HumanoidModel<?>) {
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityCutout(TEXTURE_SUGAR_RUSH), lightCoords, overlay, ColorUtil.packColor(1.0F, 1.0F, 1.0F, 1.0F), null, state.outlineColor, null);
            }
        }
    }

}
