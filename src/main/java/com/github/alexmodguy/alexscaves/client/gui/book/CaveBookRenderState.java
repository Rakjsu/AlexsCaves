package com.github.alexmodguy.alexscaves.client.gui.book;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import javax.annotation.Nullable;

public record CaveBookRenderState(CaveBookScreen screen, int mouseX, int mouseY, float partialTick, int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {

    public CaveBookRenderState(CaveBookScreen screen, int mouseX, int mouseY, float partialTick, int width, int height) {
        this(screen, mouseX, mouseY, partialTick, 0, 0, width, height, null, new ScreenRectangle(0, 0, width, height));
    }

    @Override
    public float scale() {
        return 1.0F;
    }
}
