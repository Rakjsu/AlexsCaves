package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import com.github.alexmodguy.alexscaves.client.render.item.ACItemstackRenderer;
import com.github.alexmodguy.alexscaves.client.render.item.SepiaItemCollector;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import com.google.gson.annotations.Expose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import javax.annotation.Nullable;

public class ItemWidget extends BookWidget {

    @Expose
    private String item;
    @Expose
    private String nbt;
    @Expose
    private boolean sepia;

    @Expose(serialize = false, deserialize = false)
    private ItemStack actualItem = ItemStack.EMPTY;

    public ItemWidget(int displayPage, String item, String nbt, boolean sepia, int x, int y, float scale) {
        super(displayPage, Type.ITEM, x, y, scale);
        this.item = item;
        this.nbt = nbt;
        this.sepia = sepia;
    }

    public void render(PoseStack poseStack, MultiBufferSource bufferSource, float partialTicks, boolean onFlippingPage) {
        if (actualItem == null && item != null) {
            actualItem = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item)));
            if (nbt != null && !nbt.isEmpty()) {
                CompoundTag parsedTag = null;
                try {
                    parsedTag = TagParser.parseCompoundFully(nbt);
                } catch (CommandSyntaxException e) {
                    e.printStackTrace();
                }
                if (parsedTag != null) {
                    final CompoundTag finalTag = parsedTag;
                    CustomData.update(DataComponents.CUSTOM_DATA, actualItem, existingTag -> {
                        existingTag.merge(finalTag);
                    });
                }
            }
        }
        float scale = 16.0F * getScale();

        poseStack.pushPose();
        poseStack.translate(getX(), getY(), 0);
        poseStack.translate(0, 0, 50);
        renderItem(actualItem, poseStack, bufferSource, sepia, scale);
        poseStack.popPose();

    }

    public static void renderItem(ItemStack itemStack, PoseStack poseStack, MultiBufferSource bufferSource, boolean sepia, float scale){
        if(itemStack == null){
            return;
        }
        poseStack.pushPose();
        try {
            poseStack.scale(scale, scale, scale);
            if (!sepia) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180F));
            } else {
                poseStack.mulPose(Axis.ZN.rotationDegrees(180F));
                poseStack.scale(-1F, 1F, 1F);
                ACItemstackRenderer.sepiaFlag = true;
            }
            ItemStackRenderState state = extractItem(itemStack);
            if (sepia && !hasCustomRenderer(itemStack)) {
                renderSepiaItem(poseStack, state, bufferSource);
            } else {
                state.submit(poseStack, SubmittingBufferSource.collector(bufferSource), 240, OverlayTexture.NO_OVERLAY, 0);
            }
            if (sepia) {
                ACItemstackRenderer.sepiaFlag = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        poseStack.popPose();
    }

    private static ItemStackRenderState extractItem(ItemStack itemStack) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, itemStack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
        return state;
    }

    /** Ours pick the sepia look by themselves, and the ones of the game never had it. */
    private static boolean hasCustomRenderer(ItemStack itemStack) {
        boolean[] custom = new boolean[1];
        ItemStackRenderState state = new ItemStackRenderState() {
            @Override
            public LayerRenderState newLayer() {
                return new LayerRenderState() {
                    @Override
                    public <T> void setupSpecialModel(SpecialModelRenderer<T> renderer, @Nullable T argument) {
                        custom[0] = true;
                    }
                };
            }
        };
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, itemStack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
        return custom[0];
    }

    public static void renderSepiaItem(PoseStack poseStack, ItemStack itemStack, MultiBufferSource bufferSource){
        renderSepiaItem(poseStack, extractItem(itemStack), bufferSource);
    }

    private static void renderSepiaItem(PoseStack poseStack, ItemStackRenderState state, MultiBufferSource bufferSource){
        state.submit(poseStack, new SepiaItemCollector(bufferSource), 240, OverlayTexture.NO_OVERLAY, 0);
    }
}
