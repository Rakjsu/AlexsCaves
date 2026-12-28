package com.github.alexmodguy.alexscaves.server.entity.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.phys.Vec3;

/**
 * Hands the position packets to the entity's own lerpTo, the way the game did before InterpolationHandler existed.
 * Those entities step towards the target in their own tick, so there is nothing to interpolate here.
 */
public class LegacyInterpolation extends InterpolationHandler {

    // the step count the client used for entity movement packets
    private static final int STEPS = 3;

    private final Target target;

    public LegacyInterpolation(Entity entity, Target target) {
        super(entity, STEPS);
        this.target = target;
    }

    @Override
    public void interpolateTo(Vec3 position, float yRot, float xRot) {
        this.target.lerpTo(position.x, position.y, position.z, yRot, xRot, STEPS);
    }

    @Override
    public void interpolate() {
    }

    @Override
    public boolean hasActiveInterpolation() {
        return false;
    }

    @FunctionalInterface
    public interface Target {
        void lerpTo(double x, double y, double z, float yRot, float xRot, int steps);
    }
}
