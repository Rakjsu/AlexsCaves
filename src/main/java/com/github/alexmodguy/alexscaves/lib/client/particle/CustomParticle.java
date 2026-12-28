package com.github.alexmodguy.alexscaves.lib.client.particle;

import com.github.alexmodguy.alexscaves.lib.CaveLib;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** A particle that draws its own geometry: trails, lightning, models. Vertices are relative to the camera. */
public abstract class CustomParticle extends Particle {

    public static final ParticleRenderType GROUP = new ParticleRenderType(CaveLib.MOD_ID + ":custom", "AC");

    protected float rCol = 1.0F;
    protected float gCol = 1.0F;
    protected float bCol = 1.0F;
    protected float alpha = 1.0F;
    protected float roll;
    protected float oRoll;

    protected CustomParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected CustomParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public abstract void render(MultiBufferSource source, Camera camera, float partialTick);

    public AABB getRenderBoundingBox(float partialTick) {
        return this.getBoundingBox().inflate(1.0D);
    }

    public void setColor(float r, float g, float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
    }

    protected void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    @Override
    public final ParticleRenderType getGroup() {
        return GROUP;
    }

    public static class Group extends ParticleGroup<CustomParticle> {

        public Group(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTick) {
            List<CustomParticle> visible = new ArrayList<>();
            for (CustomParticle particle : this.particles) {
                AABB bounds = particle.getRenderBoundingBox(partialTick);
                if (bounds.isInfinite() || frustum.isVisible(bounds)) {
                    visible.add(particle);
                }
            }
            return new State(visible, camera, partialTick);
        }
    }

    private record State(List<CustomParticle> particles, Camera camera, float partialTick) implements ParticleGroupRenderState {
        @Override
        public void submit(SubmitNodeCollector collector, CameraRenderState cameraState) {
            try (SubmittingBufferSource source = new SubmittingBufferSource(collector)) {
                for (CustomParticle particle : this.particles) {
                    particle.render(source, this.camera, this.partialTick);
                }
                source.keepLightOnBackFaces();
            }
        }
    }
}
