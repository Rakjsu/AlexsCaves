package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.PrimitiveTopology;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.List;

/**
 * Records what a renderer draws and submits it when closed. Consecutive draws with the same render type are merged,
 * and the order between different ones is kept.
 * <p>
 * The poses are already applied when the vertices are written, so a model can be posed again right after being drawn.
 */
public class SubmittingBufferSource implements MultiBufferSource, AutoCloseable {

    private final SubmitNodeCollector collector;
    private final int outlineColor;
    private final List<RenderType> types = new ArrayList<>();
    private final List<RecordedGeometry> geometries = new ArrayList<>();

    public SubmittingBufferSource(SubmitNodeCollector collector) {
        this(collector, 0);
    }

    /** @param outlineColor color of the glowing outline, or zero for none */
    public SubmittingBufferSource(SubmitNodeCollector collector, int outlineColor) {
        this.collector = collector;
        this.outlineColor = outlineColor;
    }

    /** For what the game can only draw through its own collector: items, blocks, text and vanilla models. */
    public SubmitNodeCollector collector() {
        return collector;
    }

    public static SubmitNodeCollector collector(MultiBufferSource source) {
        return ((SubmittingBufferSource) source).collector();
    }

    public int outlineColor() {
        return outlineColor;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        int last = types.size() - 1;
        if (last >= 0 && types.get(last) == renderType && renderType.canConsolidateConsecutiveGeometry()) {
            return geometries.get(last);
        }
        RecordedGeometry geometry = new RecordedGeometry();
        types.add(renderType);
        geometries.add(geometry);
        return geometry;
    }

    /** For enchanted items: whatever is drawn goes to both, the glint over the item. */
    public VertexConsumer getBufferWithGlint(RenderType renderType, RenderType glint) {
        return new PairedConsumer(getBuffer(renderType), getBuffer(glint));
    }

    /** Call before closing, see {@link RecordedGeometry#keepLightOnBackFaces()}. */
    public void keepLightOnBackFaces() {
        for (int i = 0; i < types.size(); i++) {
            if (types.get(i).primitiveTopology() == PrimitiveTopology.QUADS) {
                geometries.get(i).keepLightOnBackFaces();
            }
        }
    }

    @Override
    public void close() {
        PoseStack identity = new PoseStack();
        for (int i = 0; i < types.size(); i++) {
            RenderType renderType = types.get(i);
            RecordedGeometry geometry = geometries.get(i);
            if (geometry.isEmpty()) {
                continue;
            }
            // the game groups what has the same order by render type, in no particular sequence
            OrderedSubmitNodeCollector ordered = collector.order(i);
            if (!renderType.isOutline()) {
                ordered.submitCustomGeometry(identity, renderType, (pose, buffer) -> geometry.replay(buffer));
                if (outlineColor != 0) {
                    renderType.outline().ifPresent(outline -> ordered.submitCustomGeometry(identity, outline, (pose, buffer) -> geometry.replay(buffer, outlineColor)));
                }
            } else if (outlineColor != 0) {
                ordered.submitCustomGeometry(identity, renderType, (pose, buffer) -> geometry.replay(buffer, outlineColor));
            }
        }
        types.clear();
        geometries.clear();
    }
}
