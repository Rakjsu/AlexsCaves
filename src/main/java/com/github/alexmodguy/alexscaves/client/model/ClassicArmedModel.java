package com.github.alexmodguy.alexscaves.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;

/** The game's ArmedModel now poses from a render state; our models are still posed from the entity. */
public interface ClassicArmedModel {
    void translateToHand(HumanoidArm arm, PoseStack poseStack);
}
