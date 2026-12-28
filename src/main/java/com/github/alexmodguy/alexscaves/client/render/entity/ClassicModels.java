package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.SubmittingBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** Items, blocks and baked quads drawn from classic renderers, which the game now only takes as submissions. */
public final class ClassicModels {

    private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private ClassicModels() {
    }

    private static int outlineColor(MultiBufferSource source) {
        return source instanceof SubmittingBufferSource submitting ? submitting.outlineColor() : 0;
    }

    public static ItemStackRenderState itemState(ItemStack stack, ItemDisplayContext context, Level level, int seed) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
        return state;
    }

    public static void renderItem(ItemStack stack, ItemDisplayContext context, Level level, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
        itemState(stack, context, level, 0).submit(poseStack, SubmittingBufferSource.collector(source), light, overlay, outlineColor(source));
    }

    public static void renderHeldItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource source, int light) {
        if (!stack.isEmpty()) {
            ItemStackRenderState state = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(state, stack, context, entity);
            state.submit(poseStack, SubmittingBufferSource.collector(source), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, outlineColor(source));
        }
    }

    /** The quads of an item model, without its display transforms. */
    public static List<BakedQuad> itemQuads(ItemStack stack, Level level) {
        List<BakedQuad> quads = new ArrayList<>();
        // the render state keeps its quads private, so read them back from what it submits
        SubmitNodeCollector reader = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(), new Class<?>[]{SubmitNodeCollector.class}, (proxy, method, args) -> {
            if (method.getName().equals("submitItem")) {
                for (Object arg : args) {
                    if (arg instanceof ItemQuads itemQuads) {
                        quads.addAll(itemQuads.all());
                    }
                }
            }
            return method.getReturnType().isInstance(proxy) ? proxy : null;
        });
        itemState(stack, ItemDisplayContext.NONE, level, 0).submit(new PoseStack(), reader, 0, 0, 0);
        return quads;
    }

    /** The first tint of an item model, or -1 when it has none. */
    public static int itemTint(ItemStack stack, Level level) {
        int[] tint = {-1};
        SubmitNodeCollector reader = (SubmitNodeCollector) Proxy.newProxyInstance(SubmitNodeCollector.class.getClassLoader(), new Class<?>[]{SubmitNodeCollector.class}, (proxy, method, args) -> {
            if (method.getName().equals("submitItem")) {
                for (Object arg : args) {
                    if (arg instanceof int[] tints && tints.length > 0) {
                        tint[0] = tints[0];
                    }
                }
            }
            return method.getReturnType().isInstance(proxy) ? proxy : null;
        });
        itemState(stack, ItemDisplayContext.GROUND, level, 0).submit(new PoseStack(), reader, 0, 0, 0);
        return tint[0];
    }

    public static List<BlockStateModelPart> blockParts(BlockState state) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(RandomSource.create(42L), parts);
        return parts;
    }

    public static List<BakedQuad> blockQuads(BlockState state) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BlockStateModelPart part : blockParts(state)) {
            for (Direction direction : Direction.values()) {
                quads.addAll(part.getQuads(direction));
            }
            quads.addAll(part.getQuads(null));
        }
        return quads;
    }

    public static void putQuad(PoseStack.Pose pose, VertexConsumer consumer, BakedQuad quad, float r, float g, float b, float a, int light, int overlay) {
        QuadInstance instance = new QuadInstance();
        instance.setColor(ARGB.colorFromFloat(a, Math.clamp(r, 0.0F, 1.0F), Math.clamp(g, 0.0F, 1.0F), Math.clamp(b, 0.0F, 1.0F)));
        instance.setLightCoords(light);
        instance.setOverlayCoords(overlay);
        consumer.putBakedQuad(pose, quad, instance);
    }

    public static void renderBlock(BlockState blockState, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
            BlockModelRenderState state = new BlockModelRenderState();
            Minecraft.getInstance().getBlockModelResolver().update(state, blockState, BLOCK_DISPLAY_CONTEXT);
            state.blockLightCoords = 0;
            state.submitMultiLayer(poseStack, SubmittingBufferSource.collector(source), light, overlay, outlineColor(source));
        }
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer consumer, AABB box, float r, float g, float b, float a) {
        PoseStack.Pose pose = poseStack.last();
        float width = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;
        for (float y : new float[]{y0, y1}) {
            for (float z : new float[]{z0, z1}) {
                line(pose, consumer, x0, y, z, x1, y, z, 1, 0, 0, r, g, b, a, width);
            }
        }
        for (float x : new float[]{x0, x1}) {
            for (float z : new float[]{z0, z1}) {
                line(pose, consumer, x, y0, z, x, y1, z, 0, 1, 0, r, g, b, a, width);
            }
            for (float y : new float[]{y0, y1}) {
                line(pose, consumer, x, y, z0, x, y, z1, 0, 0, 1, r, g, b, a, width);
            }
        }
    }

    private static void line(PoseStack.Pose pose, VertexConsumer consumer, float x0, float y0, float z0, float x1, float y1, float z1, float nx, float ny, float nz, float r, float g, float b, float a, float width) {
        consumer.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(width);
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setNormal(pose, nx, ny, nz).setLineWidth(width);
    }
}
