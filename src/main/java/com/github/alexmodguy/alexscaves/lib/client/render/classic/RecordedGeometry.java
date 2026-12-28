package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.Arrays;

/** Keeps vertices exactly as they were written, to be replayed later into the buffer the game picks. */
public class RecordedGeometry implements VertexConsumer {

    private static final int COLOR = 1;
    private static final int UV = 2;
    private static final int OVERLAY = 4;
    private static final int LIGHT = 8;
    private static final int NORMAL = 16;
    private static final int LINE_WIDTH = 32;
    private static final int UV3 = 64;
    private static final int FLOATS = 11;
    private static final int INTS = 4;

    private float[] floats = new float[FLOATS * 64];
    private int[] ints = new int[INTS * 64];
    private int count;

    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        if ((count + 1) * FLOATS > floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        int f = count * FLOATS;
        floats[f] = x;
        floats[f + 1] = y;
        floats[f + 2] = z;
        ints[count * INTS] = 0;
        count++;
        return this;
    }

    private int floatIndex() {
        return (count - 1) * FLOATS;
    }

    private int mark(int element) {
        int i = (count - 1) * INTS;
        ints[i] |= element;
        return i;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255);
    }

    @Override
    public VertexConsumer setColor(int color) {
        ints[mark(COLOR) + 1] = color;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        mark(UV);
        int f = floatIndex();
        floats[f + 3] = u;
        floats[f + 4] = v;
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        ints[mark(OVERLAY) + 2] = u & 65535 | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        ints[mark(LIGHT) + 3] = u & 65535 | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        mark(UV3);
        int f = floatIndex();
        floats[f + 5] = u;
        floats[f + 6] = v;
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        mark(NORMAL);
        int f = floatIndex();
        floats[f + 7] = x;
        floats[f + 8] = y;
        floats[f + 9] = z;
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        mark(LINE_WIDTH);
        floats[floatIndex() + 10] = width;
        return this;
    }

    public void replay(VertexConsumer target) {
        replay(target, 0);
    }

    /** @param forcedColor replaces every vertex color when it is not zero, for outlines */
    public void replay(VertexConsumer target, int forcedColor) {
        for (int vertex = 0; vertex < count; vertex++) {
            int f = vertex * FLOATS;
            int i = vertex * INTS;
            int elements = ints[i];
            target.addVertex(floats[f], floats[f + 1], floats[f + 2]);
            if (forcedColor != 0) {
                target.setColor(forcedColor);
            } else if ((elements & COLOR) != 0) {
                target.setColor(ints[i + 1]);
            }
            if ((elements & UV) != 0) {
                target.setUv(floats[f + 3], floats[f + 4]);
            }
            if ((elements & OVERLAY) != 0) {
                target.setUv1(ints[i + 2] & 65535, ints[i + 2] >>> 16);
            }
            if ((elements & LIGHT) != 0) {
                target.setUv2(ints[i + 3] & 65535, ints[i + 3] >>> 16);
            }
            if ((elements & UV3) != 0) {
                target.setUv3(floats[f + 5], floats[f + 6]);
            }
            if ((elements & NORMAL) != 0) {
                target.setNormal(floats[f + 7], floats[f + 8], floats[f + 9]);
            }
            if ((elements & LINE_WIDTH) != 0) {
                target.setLineWidth(floats[f + 10]);
            }
        }
    }
}
