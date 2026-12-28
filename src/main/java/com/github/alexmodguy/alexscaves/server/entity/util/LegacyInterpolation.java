package com.github.alexmodguy.alexscaves.server.entity.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Hands the position packets to the entity's own lerpTo, the way the game did before InterpolationHandler existed.
 * Those entities step towards the target in their own tick, so there is nothing to interpolate here.
 */
public class LegacyInterpolation implements InterpolationHandler {

    // the step count the client used for entity movement packets
    private static final int STEPS = 3;

    private final Entity entity;
    private final Target target;

    public LegacyInterpolation(Entity entity, Target target) {
        this.entity = entity;
        this.target = target;
    }

    @Override
    public @Nullable PositionAndRotation target() {
        return null;
    }

    @Override
    public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, boolean hasRotation) {
        Vec3 to = position != null ? position.endPosition() : this.entity.position();
        this.target.lerpTo(to.x, to.y, to.z, hasRotation ? yRot : this.entity.getYRot(), hasRotation ? xRot : this.entity.getXRot(), STEPS);
        return true;
    }

    @Override
    public void interpolate() {
    }

    @Override
    public void applyPredictedMovement(Vec3 delta) {
    }

    @Override
    public boolean hasActiveInterpolation() {
        return false;
    }

    @Override
    public void cancel() {
    }

    @FunctionalInterface
    public interface Target {
        void lerpTo(double x, double y, double z, float yRot, float xRot, int steps);
    }
}
