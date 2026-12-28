package com.github.alexmodguy.alexscaves.client.gui.book;

import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.buffers.GpuBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import javax.annotation.Nullable;

/** The cave book is a 3D model with everything on its pages, so it is drawn to a picture as big as the screen. */
public class CaveBookPictureRenderer extends PictureInPictureRenderer<CaveBookRenderState> {

    private static final Vector3f LIGHT = new Vector3f(1, 1.0F, -1.0F);
    @Nullable
    private GpuBuffer lightBuffer;

    public CaveBookPictureRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<CaveBookRenderState> getRenderStateClass() {
        return CaveBookRenderState.class;
    }

    @Override
    protected void renderToTexture(CaveBookRenderState state, PoseStack poseStack) {
        FeatureRenderDispatcher dispatcher = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
        this.setupLighting();
        poseStack.scale(1.0F, 1.0F, -1.0F);
        // keeps the pages that turn towards the viewer in front of the near plane on big gui scales, without touching the normals
        poseStack.last().pose().scale(1.0F, 1.0F, 1.0F / Minecraft.getInstance().getWindow().getGuiScale());
        state.screen().renderBook(poseStack, dispatcher.getSubmitNodeStorage(), state.mouseX(), state.mouseY(), state.partialTick());
        dispatcher.renderAllFeatures();
    }

    private void setupLighting() {
        if (this.lightBuffer == null) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                this.lightBuffer = RenderSystem.getDevice().createBuffer(() -> "Cave book lighting", GpuBuffer.USAGE_UNIFORM, Std140Builder.onStack(stack, Lighting.UBO_SIZE).putVec3(LIGHT).putVec3(LIGHT).get());
            }
        }
        RenderSystem.setShaderLights(this.lightBuffer.slice());
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "cave book";
    }

    @Override
    public void close() {
        super.close();
        if (this.lightBuffer != null) {
            this.lightBuffer.close();
        }
    }
}
