package com.github.alexmodguy.alexscaves.server.misc;

/** How much a minecart has risen over a magnetic levitation rail, from 0 to 1. */
public interface MagLevMinecart {

    float getMagLevProgress(float partialTicks);
}
