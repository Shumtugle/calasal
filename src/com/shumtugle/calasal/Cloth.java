package com.shumtugle.calasal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Cloth over the skeleton, in one piece: every corner of it goes with two or three bones at once, by
 * so much with each, so that it bends where they do and shows no joint. Worked out anew each frame.
 */
final class Cloth {
    static final int BONES = 4;

    interface Hang {
        /** How much a place of it, as it lies round the rest pose, goes with each bone: into w, bone by bone. */
        void on(int corner, float x, float y, float z, float[] w);
    }

    final Mesh mesh;
    /** Its corners as they are now, where they are in the world. */
    final ByteBuffer now;
    private final float[] at, way, much;
    private final byte[] bone;

    Cloth(Mesh m, int bones, Hang h) {
        mesh = m.trim();
        int n = m.verts;
        at = new float[n * 3];
        way = new float[n * 3];
        much = new float[n * BONES];
        bone = new byte[n * BONES];
        float[] w = new float[bones];
        for (int i = 0; i < n; i++) {
            int o = i * Mesh.BYTES;
            for (int k = 0; k < 3; k++) {
                at[i * 3 + k] = m.v.getFloat(o + k * 4);
                way[i * 3 + k] = m.v.get(o + 12 + k) / 127f;
            }
            java.util.Arrays.fill(w, 0f);
            h.on(i, at[i * 3], at[i * 3 + 1], at[i * 3 + 2], w);
            float all = 0f;
            for (int k = 0; k < BONES; k++) {
                int best = 0;
                for (int b = 1; b < bones; b++) if (w[b] > w[best]) best = b;
                bone[i * BONES + k] = (byte) best;
                // what hardly counts is left out here, and the rest made up to a whole: left out later, it would be missed
                much[i * BONES + k] = w[best] < 0.01f ? 0f : w[best];
                all += much[i * BONES + k];
                w[best] = 0f;
            }
            for (int k = 0; k < BONES; k++) much[i * BONES + k] /= all;
        }
        now = ByteBuffer.allocateDirect(n * Mesh.BYTES).order(ByteOrder.nativeOrder());
        now.put(m.v.array(), 0, n * Mesh.BYTES);
        now.clear();
    }

    /** The same cloth on another: all that does not move is one for both. */
    Cloth(Cloth like) {
        mesh = like.mesh;
        at = like.at;
        way = like.way;
        much = like.much;
        bone = like.bone;
        now = ByteBuffer.allocateDirect(mesh.verts * Mesh.BYTES).order(ByteOrder.nativeOrder());
        now.put(mesh.v.array(), 0, mesh.verts * Mesh.BYTES);
        now.clear();
    }

    /** Laid over the bones as they are put. */
    void lay(float[][] put) {
        int n = mesh.verts;
        for (int i = 0; i < n; i++) {
            float x = at[i * 3], y = at[i * 3 + 1], z = at[i * 3 + 2], a = way[i * 3], b = way[i * 3 + 1], c = way[i * 3 + 2];
            float px = 0f, py = 0f, pz = 0f, nx = 0f, ny = 0f, nz = 0f;
            for (int k = 0; k < BONES; k++) {
                float w = much[i * BONES + k];
                if (w == 0f) break;
                float[] m = put[bone[i * BONES + k]];
                px += w * (m[0] * x + m[4] * y + m[8] * z + m[12]);
                py += w * (m[1] * x + m[5] * y + m[9] * z + m[13]);
                pz += w * (m[2] * x + m[6] * y + m[10] * z + m[14]);
                nx += w * (m[0] * a + m[4] * b + m[8] * c);
                ny += w * (m[1] * a + m[5] * b + m[9] * c);
                nz += w * (m[2] * a + m[6] * b + m[10] * c);
            }
            float l = 127f / (float) Math.sqrt(nx * nx + ny * ny + nz * nz + 1e-12f);
            int o = i * Mesh.BYTES;
            now.putFloat(o, px).putFloat(o + 4, py).putFloat(o + 8, pz);
            now.put(o + 12, (byte) Math.round(nx * l)).put(o + 13, (byte) Math.round(ny * l)).put(o + 14, (byte) Math.round(nz * l));
        }
    }
}
