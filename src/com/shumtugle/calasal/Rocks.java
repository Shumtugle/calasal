package com.shumtugle.calasal;

/** The headland's cliffs and the stacks at sea: walls of rock pushed in and out by layers, cracks and wear. */
final class Rocks {
    private Rocks() { }

    /** How far the rock stands out at a point: great bulges, ledges layer on layer, cracks down it, small breaks. */
    static float relief(float x, float y, float z) {
        float warp = 1.6f * Noise.fbm(x / 13f, y / 13f, z / 13f, 2);
        float big = 6.5f * Noise.fbm(x / 21f, y / 34f, z / 21f, 3);
        // the layers: hard ones stand out, soft ones are eaten back
        float s = (y + warp + 0.05f * x) / 3.1f, f = s - (float) Math.floor(s);
        float hard = Noise.hash((int) Math.floor(s) + 40, 3, 7), next = Noise.hash((int) Math.floor(s) + 41, 3, 7);
        float layer = 1.9f * (Noise.mix(hard, next, Noise.step(0.72f, 0.98f, f)) - 0.5f);
        // cracks running down
        float crack = Noise.ridge(x / 7.5f, y / 40f, z / 7.5f, 2);
        crack = -2.3f * Noise.step(0.52f, 0.86f, crack);
        float small = 0.95f * Noise.fbm(x / 2.6f, y / 1.7f, z / 2.6f, 4) + 0.9f * (Noise.ridge(x / 4.2f, y / 3f, z / 4.2f, 3) - 0.35f);
        return big + layer + crack + small;
    }

    interface Foot { float r(double a); }

    interface Top { float y(float x, float z); }

    /** The same, with what the sea has eaten in at its own height. */
    private static float stand(float x, float y, float z) {
        return relief(x, y, z) - 1.5f * (float) Math.exp(-(y - 0.7f) * (y - 0.7f) / 2.2f);
    }

    /** How far out the wall is at a height (w of the way up), its foot at r, the rock there standing out by d. */
    private static float reach(float r, float y, float w, float d, float lean) {
        float in = lean * Math.max(y, 0f) / 36f - d;
        // over the edge at the top
        float over = Noise.step(0.9f, 1f, w);
        in = Noise.mix(in, Math.max(in, 0f) * 0.35f + 4.4f * Math.min(1f, r / 20f), over * over);
        return Math.max(r - in, 0.4f);
    }

    /** Where the falling water is, round the headland; where it strikes the sea. */
    static final double FALL = Math.PI + 0.36;
    static float fallX, fallZ;

    /** The falling water: a sheet from the edge down, thrown out by its own speed, over whatever rock stands out. */
    static Mesh fall() {
        Mesh m = new Mesh();
        int n = 40, h = 90;
        float[] time = new float[n + 1];
        float half = 4.2f, sumX = 0f, sumZ = 0f;
        float[] px = new float[(n + 1) * (h + 1) * 3];
        for (int i = 0; i <= n; i++) {
            float u = i / (float) n * 2f - 1f;
            double a = FALL + u * half / Land.headR(FALL);
            float r = Land.headR(a), c = (float) Math.cos(a), s = (float) Math.sin(a);
            float ty = Land.headTop(Land.HEAD_X + c * (r - 4f), Land.HEAD_Z + s * (r - 4f));
            float last = (float) Math.sqrt((ty + 0.7f) / 4.6f);
            time[i] = last;
            float lip = reach(r, ty, 0.965f, 0f, 5f), max = 0f;
            for (int j = 0; j <= h; j++) {
                float t = last * j / h, y = ty - 0.2f - 4.6f * t * t, w = (y + 7f) / (ty + 7f);
                float rock = 0f;
                // a hand's breadth clear of the rock behind it, and of that to its sides
                for (int k = -1; k <= 1; k++) {
                    double b = a + k * 0.008;
                    float cr = Land.headR(b), bx = Land.HEAD_X + (float) Math.cos(b) * cr, bz = Land.HEAD_Z + (float) Math.sin(b) * cr;
                    rock = Math.max(rock, reach(cr, y, w, stand(bx, y, bz), 5f));
                }
                max = Math.max(max + 0.01f, Math.max(lip - 0.8f + 2.1f * t, rock + 0.55f * Noise.step(0.92f, 0.8f, w) + 0.12f));
                int o = (i * (h + 1) + j) * 3;
                px[o] = Land.HEAD_X + c * max;
                px[o + 1] = y;
                px[o + 2] = Land.HEAD_Z + s * max;
                if (j == h) { sumX += px[o]; sumZ += px[o + 2]; }
            }
        }
        for (int i = 0; i <= n; i++) for (int j = 0; j <= h; j++) {
            int o = (i * (h + 1) + j) * 3;
            float c = (float) Math.cos(FALL), s = (float) Math.sin(FALL), u = i / (float) n - 0.5f;
            m.corner(px[o], px[o + 1], px[o + 2], c - s * u, 0.25f, s + c * u, i / (float) n, time[i] * j / h);
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < h; j++) {
            int q = i * (h + 1) + j, r = q + h + 1;
            m.tri(q, r, r + 1);
            m.tri(q, r + 1, q + 1);
        }
        fallX = sumX / (n + 1);
        fallZ = sumZ / (n + 1);
        return m;
    }

    /** A wall round (cx, cz): so many steps round and up, its foot given, up to its top; the part turned from a0 to a1. */
    static void wall(Mesh m, float cx, float cz, Foot foot, Top top, double a0, double a1, int n, int h, float bottom, float lean, float much, boolean cap) {
        float[] px = new float[(n + 1) * (h + 1) * 3];
        float[] rel = new float[(n + 1) * (h + 1)];
        for (int i = 0; i <= n; i++) {
            double a = a0 + (a1 - a0) * i / n;
            float c = (float) Math.cos(a), s = (float) Math.sin(a), r = foot.r(a);
            float ty = top.y(cx + c * (r - 4f * Math.min(1f, r / 20f)), cz + s * (r - 4f * Math.min(1f, r / 20f)));
            for (int j = 0; j <= h; j++) {
                float w = j / (float) h, y = bottom + (ty - bottom) * w;
                int o = (i * (h + 1) + j);
                float over = Noise.step(0.9f, 1f, w);
                float d = stand(cx + c * r, y, cz + s * r) * much, R = reach(r, y, w, d, lean);
                px[o * 3] = cx + c * R;
                px[o * 3 + 1] = y - 0.5f * over * over;
                px[o * 3 + 2] = cz + s * R;
                rel[o] = d;
            }
        }
        int base = m.verts;
        m.of(Mesh.ROCK, 0xFFFFFF, 0.92f, Mesh.DULL);
        for (int i = 0; i <= n; i++) for (int j = 0; j <= h; j++) {
            int i0 = Math.max(i - 1, 0), i1 = Math.min(i + 1, n), j0 = Math.max(j - 1, 0), j1 = Math.min(j + 1, h);
            if (a1 - a0 > 6.28) { i0 = i == 0 ? n - 1 : i - 1; i1 = i == n ? 1 : i + 1; }
            int A = (i0 * (h + 1) + j) * 3, B = (i1 * (h + 1) + j) * 3, C = (i * (h + 1) + j0) * 3, D = (i * (h + 1) + j1) * 3, O = (i * (h + 1) + j) * 3;
            float ux = px[B] - px[A], uy = px[B + 1] - px[A + 1], uz = px[B + 2] - px[A + 2];
            float wx = px[D] - px[C], wy = px[D + 1] - px[C + 1], wz = px[D + 2] - px[C + 2];
            // (round against the clock from above is -z after +x here: up crossed with round faces out)
            float nx = wy * uz - wz * uy, ny = wz * ux - wx * uz, nz = wx * uy - wy * ux;
            // sunk between its neighbours, it sees less of the sky
            float sum = 0f;
            int k = 0;
            int reach = h > 40 ? 3 : 1;
            for (int di = -2 * reach; di <= 2 * reach; di += reach) for (int dj = -2 * reach; dj <= 2 * reach; dj += reach) {
                int ii = i + di, jj = j + dj;
                if (ii < 0 || ii > n || jj < 0 || jj > h) continue;
                sum += rel[ii * (h + 1) + jj];
                k++;
            }
            float open = 0.74f + (rel[i * (h + 1) + j] - sum / k) / Math.max(much, 0.1f) * 0.24f;
            m.open = Math.max(0.22f, Math.min(1f, open));
            float y = px[O + 1];
            // its colours, layer by layer: ochre, honey, rust, pale lime; dark and green by the water
            float s = (y + 1.6f * Noise.fbm(px[O] / 13f, y / 13f, px[O + 2] / 13f, 2) + 0.05f * px[O]) / 3.1f;
            float t = Noise.hash((int) Math.floor(s), 11, 2), f = Noise.step(0.6f, 1f, s - (float) Math.floor(s));
            t = Noise.mix(t, Noise.hash((int) Math.floor(s) + 1, 11, 2), f);
            float g = Noise.fbm(px[O] / 5f, y / 9f, px[O + 2] / 5f, 3);
            float r0 = 0.80f + 0.14f * t + 0.16f * g, g0 = 0.62f + 0.17f * t + 0.16f * g, b0 = 0.44f + 0.2f * t + 0.14f * g;
            int col = (clip(r0) << 16) | (clip(g0) << 8) | clip(b0);
            m.tint(col);
            m.corner(px[O], px[O + 1], px[O + 2], nx, ny, nz, 0f, 0f);
        }
        m.open = 1f;
        for (int i = 0; i < n; i++) for (int j = 0; j < h; j++) {
            int q = base + i * (h + 1) + j, r = q + h + 1;
            m.tri(q, q + 1, r + 1);
            m.tri(q, r + 1, r);
        }
        if (cap) {
            // a crown over the top
            int c = m.corner(cx, top.y(cx, cz) + 0.4f, cz, 0f, 1f, 0f, 0f, 0f);
            for (int i = 0; i < n; i++) m.tri(base + i * (h + 1) + h, c, base + (i + 1) * (h + 1) + h);
        } else {
            // the brim: from the edge in under the grass of the top
            int brim = m.verts;
            for (int i = 0; i <= n; i++) {
                double a = a0 + (a1 - a0) * i / n;
                float c = (float) Math.cos(a), s = (float) Math.sin(a), r = foot.r(a) - 11f, x = cx + c * r, z = cz + s * r;
                m.corner(x, top.y(x, z) - 0.1f, z, 0f, 1f, 0f, 0f, 0f);
            }
            for (int i = 0; i < n; i++) {
                int q = base + i * (h + 1) + h, r = q + h + 1;
                m.tri(q, brim + i, brim + i + 1);
                m.tri(q, brim + i + 1, r);
            }
        }
    }

    private static int clip(float f) { return Math.max(0, Math.min(255, Math.round(f * 255f))); }

    /** The rock all round, its patches so many times larger than the finest. */
    static Mesh build(int coarse) {
        Mesh m = new Mesh();
        wall(m, Land.HEAD_X, Land.HEAD_Z, new Foot() {
            public float r(double a) { return Land.headR(a); }
        }, new Top() {
            public float y(float x, float z) { return Land.headTop(x, z); }
        }, 0, Math.PI * 2, 1000 / coarse, 92 / coarse, -7f, 5f, 1f, false);
        for (int k = 0; k < Land.STACKS.length; k++) {
            final float[] s = Land.STACKS[k];
            final int id = k;
            wall(m, s[0], s[1], new Foot() {
                public float r(double a) { return s[2] * (float) (1 + 0.16 * Math.sin(2 * a + id) + 0.09 * Math.sin(3 * a + id * 2)); }
            }, new Top() {
                public float y(float x, float z) { return s[3] + 2.4f * Noise.fbm(x / 5f, id, z / 5f, 3); }
            }, 0, Math.PI * 2, 150 / coarse, 60 / coarse, -9f, s[2] * 0.75f, 0.34f, true);
        }
        return m;
    }
}
