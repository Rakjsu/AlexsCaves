package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.client.model.ClassicArmedModel;
import com.github.alexmodguy.alexscaves.client.render.entity.ClassicModels;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.RenderLayerParent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The game's ItemInHandLayer, for classic renderers. */
public class ClassicItemInHandLayer<T extends LivingEntity, M extends BasicEntityModel<T> & ClassicArmedModel> extends RenderLayer<T, M> {

    public ClassicItemInHandLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean rightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
        ItemStack left = rightHanded ? entity.getOffhandItem() : entity.getMainHandItem();
        ItemStack right = rightHanded ? entity.getMainHandItem() : entity.getOffhandItem();
        if (!left.isEmpty() || !right.isEmpty()) {
            poseStack.pushPose();
            if (this.getParentModel().young) {
                poseStack.translate(0.0F, 0.75F, 0.0F);
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }
            this.renderArmWithItem(entity, right, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, poseStack, buffer, packedLight);
            this.renderArmWithItem(entity, left, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, poseStack, buffer, packedLight);
            poseStack.popPose();
        }
    }

    protected void renderArmWithItem(LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, HumanoidArm arm, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (!stack.isEmpty()) {
            poseStack.pushPose();
            this.getParentModel().translateToHand(arm, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            boolean leftHand = arm == HumanoidArm.LEFT;
            poseStack.translate((float) (leftHand ? -1 : 1) / 16.0F, 0.125F, -0.625F);
            ClassicModels.renderHeldItem(entity, stack, displayContext, poseStack, buffer, packedLight);
            poseStack.popPose();
        }
    }
}
