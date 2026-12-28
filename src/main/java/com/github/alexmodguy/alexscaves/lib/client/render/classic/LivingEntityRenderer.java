package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.scores.Team;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class LivingEntityRenderer<T extends LivingEntity, M extends BasicEntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {

    protected M model;
    protected final List<RenderLayer<T, M>> layers = new ArrayList<>();

    public LivingEntityRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context);
        this.model = model;
        this.shadowRadius = shadowRadius;
    }

    public final boolean addLayer(RenderLayer<T, M> layer) {
        return this.layers.add(layer);
    }

    @Override
    public M getModel() {
        return this.model;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        poseStack.pushPose();
        this.model.attackTime = this.getAttackAnim(entity, partialTicks);
        boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        this.model.riding = shouldSit;
        this.model.young = entity.isBaby();
        float bodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headRot = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        float netHeadYaw = headRot - bodyRot;
        if (shouldSit && entity.getVehicle() instanceof LivingEntity vehicle) {
            bodyRot = Mth.rotLerp(partialTicks, vehicle.yBodyRotO, vehicle.yBodyRot);
            float headDiff = Math.clamp(Mth.wrapDegrees(headRot - bodyRot), -85.0F, 85.0F);
            bodyRot = headRot - headDiff;
            if (headDiff * headDiff > 2500.0F) {
                bodyRot += headDiff * 0.2F;
            }
            netHeadYaw = headRot - bodyRot;
        }

        float headPitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        if (isEntityUpsideDown(entity)) {
            headPitch *= -1.0F;
            netHeadYaw *= -1.0F;
        }
        netHeadYaw = Mth.wrapDegrees(netHeadYaw);

        if (entity.hasPose(Pose.SLEEPING)) {
            Direction bed = entity.getBedOrientation();
            if (bed != null) {
                float headOffset = entity.getEyeHeight(Pose.STANDING) - 0.1F;
                poseStack.translate(-bed.getStepX() * headOffset, 0.0F, -bed.getStepZ() * headOffset);
            }
        }

        float scale = entity.getScale();
        poseStack.scale(scale, scale, scale);
        float ageInTicks = this.getBob(entity, partialTicks);
        this.setupRotations(entity, poseStack, ageInTicks, bodyRot, partialTicks, scale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        float limbSwingAmount = 0.0F;
        float limbSwing = 0.0F;
        if (!shouldSit && entity.isAlive()) {
            limbSwingAmount = Math.min(entity.walkAnimation.speed(partialTicks), 1.0F);
            limbSwing = entity.walkAnimation.position(partialTicks) * (entity.isBaby() ? 3.0F : 1.0F);
        }

        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        Minecraft minecraft = Minecraft.getInstance();
        boolean visible = this.isBodyVisible(entity);
        boolean translucent = !visible && !entity.isInvisibleTo(minecraft.player);
        RenderType renderType = this.getRenderType(entity, visible, translucent, minecraft.shouldEntityAppearGlowing(entity));
        if (renderType != null) {
            VertexConsumer consumer = source.getBuffer(renderType);
            this.model.renderToBuffer(poseStack, consumer, packedLight, getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, partialTicks)), translucent ? 654311423 : -1);
        }

        if (!entity.isSpectator()) {
            for (RenderLayer<T, M> layer : this.layers) {
                layer.render(poseStack, source, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            }
        }
        poseStack.popPose();
    }

    @Nullable
    protected RenderType getRenderType(T entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        Identifier texture = this.getTextureLocation(entity);
        if (translucent) {
            return ACRenderTypes.entityTranslucentCull(texture);
        } else if (bodyVisible) {
            return this.model.renderType(texture);
        }
        return glowing ? RenderTypes.outline(texture) : null;
    }

    public static int getOverlayCoords(LivingEntity entity, float whiteOverlay) {
        return OverlayTexture.pack(OverlayTexture.u(whiteOverlay), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
    }

    protected boolean isBodyVisible(T entity) {
        return !entity.isInvisible();
    }

    protected boolean isShaking(T entity) {
        return entity.isFullyFrozen();
    }

    private static float sleepDirectionToRotation(Direction direction) {
        return switch (direction) {
            case SOUTH -> 90.0F;
            case NORTH -> 270.0F;
            case EAST -> 180.0F;
            default -> 0.0F;
        };
    }

    protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (this.isShaking(entity)) {
            yBodyRot += (float) (Math.cos(entity.tickCount * 3.25D) * Math.PI * 0.4F);
        }
        if (!entity.hasPose(Pose.SLEEPING)) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
        }
        if (entity.deathTime > 0) {
            float fall = Math.min(Mth.sqrt((entity.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F), 1.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(fall * this.getFlipDegrees(entity)));
        } else if (entity.isAutoSpinAttack()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - entity.getXRot()));
            poseStack.mulPose(Axis.YP.rotationDegrees((entity.tickCount + partialTicks) * -75.0F));
        } else if (entity.hasPose(Pose.SLEEPING)) {
            Direction bed = entity.getBedOrientation();
            poseStack.mulPose(Axis.YP.rotationDegrees(bed != null ? sleepDirectionToRotation(bed) : yBodyRot));
            poseStack.mulPose(Axis.ZP.rotationDegrees(this.getFlipDegrees(entity)));
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        } else if (isEntityUpsideDown(entity)) {
            poseStack.translate(0.0F, (entity.getBbHeight() + 0.1F) / scale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    protected float getAttackAnim(T entity, float partialTicks) {
        return entity.getAttackAnim(partialTicks);
    }

    protected float getBob(T entity, float partialTicks) {
        return entity.tickCount + partialTicks;
    }

    protected float getFlipDegrees(T entity) {
        return 90.0F;
    }

    protected float getWhiteOverlayProgress(T entity, float partialTicks) {
        return 0.0F;
    }

    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
    }

    public static boolean isEntityUpsideDown(LivingEntity entity) {
        if (entity.getCustomName() == null) {
            return false;
        }
        String name = entity.getCustomName().getString(11);
        return "Dinnerbone".equals(name) || "Grumm".equals(name);
    }

    @Override
    protected boolean shouldShowName(T entity, double distanceToCameraSq) {
        if (entity.isDiscrete() && distanceToCameraSq >= 1024.0D) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean visible = !entity.isInvisibleTo(player);
        Team team = entity.getTeam();
        if (team != null) {
            Team playerTeam = player.getTeam();
            return switch (team.getNameTagVisibility()) {
                case ALWAYS -> visible;
                case NEVER -> false;
                case HIDE_FOR_OTHER_TEAMS -> playerTeam == null ? visible : team.isAlliedTo(playerTeam) && (team.canSeeFriendlyInvisibles() || visible);
                case HIDE_FOR_OWN_TEAM -> playerTeam == null ? visible : !team.isAlliedTo(playerTeam) && visible;
            };
        }
        return !minecraft.gui.hud.isHidden() && entity != minecraft.getCameraEntity() && visible && !entity.isVehicle();
    }

    @Override
    protected void extractNameTags(T entity, ClassicRenderState<T> state, float partialTicks) {
        this.extractNameTags(entity, state, partialTicks, entity.getAttributeValue(Attributes.NAME_TAG_DISTANCE), entity.getAttributeValue(Attributes.BELOW_NAME_DISTANCE));
    }

    @Override
    protected float getShadowRadius(T entity) {
        return super.getShadowRadius(entity) * entity.getScale();
    }
}
