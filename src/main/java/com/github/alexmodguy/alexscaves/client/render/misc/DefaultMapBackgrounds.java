package com.github.alexmodguy.alexscaves.client.render.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Locale;

public enum DefaultMapBackgrounds {

    DEFAULT,
    BORDER,
    WATER,
    FROZEN_OCEAN,
    PLAINS,
    DESERT,
    FOREST,
    JUNGLE,
    TAIGA,
    SNOWY,
    SNOWY_TAIGA,
    BADLANDS,
    MOUNTAIN,
    SNOWY_MOUNTAIN,
    ROOFED_FOREST,
    MUSHROOM,
    SWAMP,
    SAVANNA,
    ICE_SPIKES,
    BEACH,
    STONY_SHORE,
    DRIPSTONE_CAVES,
    LUSH_CAVES,
    DEEP_DARK,
    MAGNETIC_CAVES,
    PRIMORDIAL_CAVES,
    TOXIC_CAVES,
    ABYSSAL_CHASM,
    FORLORN_HOLLOWS,
    CANDY_CAVITY;

    private Identifier texture;

    private static final HashMap<Integer, MapBackgroundTexture> TEXTURE_HASH_MAP = new HashMap<>();

    private static MapBackgroundTexture getBackgroundTexture(int id, Identifier resourceLocation) {
        if (TEXTURE_HASH_MAP.containsKey(id)) {
            return TEXTURE_HASH_MAP.get(id);
        } else {
            MapBackgroundTexture simpleTexture = new MapBackgroundTexture();
            Minecraft.getInstance().getTextureManager().registerProvider(resourceLocation, simpleTexture);
            // loads it: registering no longer does
            Minecraft.getInstance().getTextureManager().getTexture(resourceLocation);
            TEXTURE_HASH_MAP.put(id, simpleTexture);
            return simpleTexture;
        }
    }

    public int getMapColor(int u, int v) {
        if(texture == null){
            texture = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/misc/map/" + this.name().toLowerCase(Locale.ROOT) + "_background.png");
        }
        MapBackgroundTexture backgroundTexture = getBackgroundTexture(this.ordinal(), texture);
        return backgroundTexture.getNativeImage() == null ? 0 : clampNativeImg(backgroundTexture.getNativeImage(), u, v);
    }

    private static int clampNativeImg(NativeImage nativeImage, int u, int v) {
        return nativeImage.getPixel(u % nativeImage.getWidth(), v % nativeImage.getHeight());
    }

    public static class MapBackgroundTexture extends TextureProvider2d {

        private NativeImage nativeImage;

        public NativeImage getNativeImage() {
            return nativeImage;
        }

        @Override
        public TextureResources createTexture(TextureContents contents, Identifier identifier) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            // the game closes its own image after this
            nativeImage = new NativeImage(contents.image().getWidth(), contents.image().getHeight(), false);
            nativeImage.copyFrom(contents.image());
            return super.createTexture(contents, identifier);
        }
    }

}
