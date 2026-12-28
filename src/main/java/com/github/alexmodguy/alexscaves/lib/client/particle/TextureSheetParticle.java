package com.github.alexmodguy.alexscaves.lib.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;

/** A quad particle that picks its sprite after being built, through {@link #pickSprite} or {@link #setSpriteFromAge}. */
public abstract class TextureSheetParticle extends SingleQuadParticle {

    protected TextureSheetParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, null);
    }

    protected TextureSheetParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, null);
    }

    public void pickSprite(SpriteSet sprites) {
        this.setSprite(sprites.get(this.random));
    }
}
