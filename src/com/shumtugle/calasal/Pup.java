package com.shumtugle.calasal;

import java.util.Random;

/**
 * A puppy: a few soft shapes on a small skeleton worked out as it goes, and a coat of hairs over
 * them. It gallops, stops short, looks about, sits, leaps, swims, shakes itself dry. It faces -z.
 */
final class Pup {
    static final int CHEST = 0, RUMP = 1, HEAD = 2, EAR_L = 3, EAR_R = 4, TAIL = 5, LEGS = 6, PARTS = 14;
    static final float SIZE = 1.25f, STROKE = 10.5f;
    private static final int COAT = 0xCF9A5E, DEEP = 0xB07A45, CREAM = 0xF3E6CF, DARK = 0x1B1512;

    final Mesh[] on = new Mesh[PARTS], bare = new Mesh[PARTS];
    final float[][] put = new float[PARTS][16];
    private final Random rnd = new Random(21);

    // how it is now: where, which way; how much of each thing it is doing; how wet
    float x, y, z, yaw, pitch, roll;
    /** Indoors, not to be seen. */
    boolean away;
    float run, sit, swim, crouch, shake, wag = 0.4f, wet;
    /** Its legs' place in their round; the head's turn and nod; how far the ears are blown back. */
    float phase, look, nod, blown;
    /** Off the ground: its height is given, its legs stretched so far (1 leaping). */
    float leap;
    float time;

    /** The shapes a part is melted together from: middle and half sizes, six numbers each. */
    private static float field(float[] s, float k, float x, float y, float z) {
        float d = 1e9f;
        for (int o = 0; o < s.length; o += 6) {
            float px = x - s[o], py = y - s[o + 1], pz = z - s[o + 2], a = s[o + 3], b = s[o + 4], c = s[o + 5];
            float k0 = (float) Math.sqrt(px * px / (a * a) + py * py / (b * b) + pz * pz / (c * c));
            float k1 = (float) Math.sqrt(px * px / (a * a * a * a) + py * py / (b * b * b * b) + pz * pz / (c * c * c * c));
            float e = k1 < 1e-6f ? -Math.min(a, Math.min(b, c)) : k0 * (k0 - 1f) / k1;
            float h = Math.max(0f, k - Math.abs(d - e)) / k;
            d = Math.min(d, e) - h * h * k * 0.25f;
        }
        return d;
    }

    private interface Coat {
        int colour(float x, float y, float z);

        /** The way the hair lies there, and in the fourth, how long it is. */
        void lie(float x, float y, float z, float[] o);
    }

    /** One soft shape: seen from its middle outward, every way meets its skin once. */
    private void shape(int part, float[] s, float k, float mx, float my, float mz, float most, int n, int hairs, Coat c) {
        Mesh m = new Mesh(), b = new Mesh();
        m.of(Mesh.PLASTER, COAT, 0.9f, Mesh.LEAF);
        b.of(Mesh.PLASTER, COAT, 0.9f, Mesh.LEAF);
        float[] p = new float[6];
        int[] id = new int[(n + 1) * (n / 2 + 1)];
        for (int j = 0; j <= n / 2; j++) for (int i = 0; i <= n; i++) {
            skin(s, k, mx, my, mz, most, 2 * Math.PI * i / n, Math.PI * j / (n / 2) - Math.PI / 2, p);
            int col = c.colour(p[0], p[1], p[2]);
            m.tint(col).shade(0.82f);
            m.open = 0.72f;
            id[j * (n + 1) + i] = m.corner(p[0], p[1], p[2], p[3], p[4], p[5], 0f, 0f);
            b.tint(col);
            b.corner(p[0], p[1], p[2], p[3], p[4], p[5], 0f, 0f);
        }
        for (int j = 0; j < n / 2; j++) for (int i = 0; i < n; i++) {
            int a = id[j * (n + 1) + i], d = a + n + 1;
            m.tri(a, d, d + 1); m.tri(a, d + 1, a + 1);
            b.tri(a, d, d + 1); b.tri(a, d + 1, a + 1);
        }
        float[] l = new float[4];
        for (int h = 0; h < hairs; h++) {
            skin(s, k, mx, my, mz, most, 2 * Math.PI * rnd.nextFloat(), Math.asin(2 * rnd.nextFloat() - 1), p);
            if (part == HEAD && nearEye(p)) continue;
            c.lie(p[0], p[1], p[2], l);
            hair(m, p, l, c.colour(p[0], p[1], p[2]));
        }
        on[part] = m;
        bare[part] = b;
    }

    /** A hair lying over the skin, a lock of a few in one: broad at its root, pointed, lighter at the tip. */
    private void hair(Mesh m, float[] p, float[] l, int col) {
        float nx = p[3], ny = p[4], nz = p[5], in = l[0] * nx + l[1] * ny + l[2] * nz;
        float fx = l[0] - nx * in, fy = l[1] - ny * in, fz = l[2] - nz * in, fl = (float) Math.sqrt(fx * fx + fy * fy + fz * fz) + 1e-5f;
        fx = fx / fl + 0.5f * (rnd.nextFloat() - 0.5f);
        fy = fy / fl + 0.5f * (rnd.nextFloat() - 0.5f);
        fz = fz / fl + 0.5f * (rnd.nextFloat() - 0.5f);
        float up = (l[3] < 0.013f ? 0.10f : 0.22f) + (l[3] < 0.013f ? 0.15f : 0.35f) * rnd.nextFloat(), len = l[3] * (0.6f + 0.8f * rnd.nextFloat()), w = Math.min(0.0022f + 0.0022f * rnd.nextFloat(), len * 0.10f);
        float dx = fx + nx * up, dy = fy + ny * up, dz = fz + nz * up, dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= dl; dy /= dl; dz /= dl;
        float sx = dy * nz - dz * ny, sy = dz * nx - dx * nz, sz = dx * ny - dy * nx, sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz) + 1e-5f;
        sx *= w / sl; sy *= w / sl; sz *= w / sl;
        float tone = 0.80f + 0.36f * rnd.nextFloat();
        m.tint(col).shade(tone * 0.86f);
        m.open = 0.7f;
        int a = m.corner(p[0] - sx, p[1] - sy, p[2] - sz, nx, ny, nz, 0f, 0f), b = m.corner(p[0] + sx, p[1] + sy, p[2] + sz, nx, ny, nz, 0f, 0f);
        // it droops toward its tip
        float hx = p[0] + dx * len * 0.55f, hy = p[1] + dy * len * 0.55f, hz = p[2] + dz * len * 0.55f;
        m.open = 0.9f;
        m.tint(col).shade(tone);
        int c = m.corner(hx - sx * 0.7f, hy - sy * 0.7f, hz - sz * 0.7f, nx + dx * 0.4f, ny + dy * 0.4f, nz + dz * 0.4f, len * 0.55f * (dx * nx + dy * ny + dz * nz), 0.55f);
        int d = m.corner(hx + sx * 0.7f, hy + sy * 0.7f, hz + sz * 0.7f, nx + dx * 0.4f, ny + dy * 0.4f, nz + dz * 0.4f, len * 0.55f * (dx * nx + dy * ny + dz * nz), 0.55f);
        m.open = 1f;
        m.tint(col).shade(tone * 1.12f);
        int e = m.corner(p[0] + dx * len - nx * len * 0.10f, p[1] + dy * len - ny * len * 0.10f, p[2] + dz * len - nz * len * 0.10f, nx + dx * 0.8f, ny + dy * 0.8f, nz + dz * 0.8f, len * (dx * nx + dy * ny + dz * nz - 0.10f), 1f);
        m.tri(a, b, d); m.tri(a, d, c); m.tri(c, d, e);
    }

    private static void skin(float[] s, float k, float mx, float my, float mz, float most, double a, double e, float[] p) {
        float dx = (float) (Math.cos(a) * Math.cos(e)), dy = (float) Math.sin(e), dz = (float) (Math.sin(a) * Math.cos(e));
        float hi = most, lo = 0f;
        // from outside in: the first skin met
        for (float t = most; t > 0f; t -= most / 60f) {
            if (field(s, k, mx + dx * t, my + dy * t, mz + dz * t) < 0f) { lo = t; hi = t + most / 60f; break; }
        }
        for (int i = 0; i < 12; i++) {
            float t = (lo + hi) * 0.5f;
            if (field(s, k, mx + dx * t, my + dy * t, mz + dz * t) < 0f) lo = t; else hi = t;
        }
        float x = mx + dx * lo, y = my + dy * lo, z = mz + dz * lo, q = 0.002f;
        p[0] = x; p[1] = y; p[2] = z;
        p[3] = field(s, k, x + q, y, z) - field(s, k, x - q, y, z);
        p[4] = field(s, k, x, y + q, z) - field(s, k, x, y - q, z);
        p[5] = field(s, k, x, y, z + q) - field(s, k, x, y, z - q);
        float l = (float) Math.sqrt(p[3] * p[3] + p[4] * p[4] + p[5] * p[5]) + 1e-9f;
        p[3] /= l; p[4] /= l; p[5] /= l;
    }

    private static int mix(int a, int b, float t) { return Town.mix(a, b, Math.max(0f, Math.min(1f, t))); }

    Pup() {
        // the front half: a deep chest, a ruff of cream down the front of it
        shape(CHEST, new float[]{0f, 0f, -0.075f, 0.080f, 0.098f, 0.100f, 0f, 0.012f, 0.02f, 0.072f, 0.080f, 0.095f, 0f, 0.050f, -0.125f, 0.056f, 0.066f, 0.066f}, 0.05f,
                0f, 0.005f, -0.04f, 0.26f, 30, 5200, new Coat() {
                    public int colour(float x, float y, float z) {
                        float front = Noise.step(-0.06f, -0.15f, z) * Noise.step(0.075f, 0.02f, y), under = Noise.step(-0.035f, -0.085f, y);
                        return mix(mix(DEEP, COAT, Noise.step(0.09f, 0.03f, y)), CREAM, Math.max(front, under));
                    }

                    public void lie(float x, float y, float z, float[] o) {
                        o[0] = x * 1.5f; o[1] = -0.75f; o[2] = 1f;
                        o[3] = 0.030f + 0.014f * Noise.step(0.02f, -0.07f, y) + 0.010f * Noise.step(-0.10f, -0.16f, z);
                    }
                });
        shape(RUMP, new float[]{0f, 0.004f, 0.01f, 0.070f, 0.077f, 0.085f, 0f, 0.008f, 0.095f, 0.074f, 0.082f, 0.080f}, 0.05f,
                0f, 0.005f, 0.06f, 0.24f, 28, 4200, new Coat() {
                    public int colour(float x, float y, float z) {
                        return mix(mix(DEEP, COAT, Noise.step(0.085f, 0.02f, y)), CREAM, Noise.step(-0.035f, -0.075f, y));
                    }

                    public void lie(float x, float y, float z, float[] o) {
                        o[0] = x * 1.5f; o[1] = -0.8f; o[2] = 1f;
                        o[3] = 0.030f + 0.012f * Noise.step(0.0f, -0.07f, y) + 0.012f * Noise.step(0.10f, 0.17f, z);
                    }
                });
        head();
        for (int s = 0; s < 2; s++) {
            final float side = s == 0 ? -1f : 1f;
            // an ear: hung from its top edge, soft, a little longer than broad
            shape(EAR_L + s, new float[]{side * 0.012f, -0.020f, 0f, 0.013f, 0.032f, 0.034f, side * 0.020f, -0.066f, -0.006f, 0.011f, 0.044f, 0.032f}, 0.03f,
                    side * 0.016f, -0.045f, -0.002f, 0.11f, 16, 1200, new Coat() {
                        public int colour(float x, float y, float z) { return mix(0x8A5830, 0xA06A3A, Noise.step(-0.10f, -0.01f, y)); }

                        public void lie(float x, float y, float z, float[] o) { o[0] = side * 0.1f; o[1] = -1f; o[2] = 0.15f; o[3] = 0.022f; }
                    });
        }
        // the tail: up and over, feathered under
        shape(TAIL, new float[]{0f, 0.012f, 0.012f, 0.022f, 0.022f, 0.03f, 0f, 0.040f, 0.040f, 0.019f, 0.030f, 0.026f, 0f, 0.082f, 0.056f, 0.016f, 0.034f, 0.022f, 0f, 0.122f, 0.056f, 0.012f, 0.028f, 0.016f}, 0.03f,
                0f, 0.055f, 0.045f, 0.15f, 18, 1500, new Coat() {
                    public int colour(float x, float y, float z) { return mix(COAT, CREAM, Noise.step(0.08f, 0.14f, y) + 0.5f * Noise.step(0.05f, 0.08f, z)); }

                    public void lie(float x, float y, float z, float[] o) { o[0] = x * 6f; o[1] = 0.55f; o[2] = 0.8f; o[3] = 0.040f; }
                });
        for (int l = 0; l < 4; l++) {
            boolean hind = l >= 2;
            shape(LEGS + l * 2, hind ? new float[]{0f, -0.020f, 0.004f, 0.036f, 0.056f, 0.052f, 0f, -0.075f, 0.002f, 0.024f, 0.045f, 0.030f}
                            : new float[]{0f, -0.018f, 0f, 0.032f, 0.050f, 0.038f, 0f, -0.078f, 0f, 0.022f, 0.045f, 0.024f}, 0.03f,
                    0f, -0.045f, 0f, 0.14f, 16, 1100, new Coat() {
                        public int colour(float x, float y, float z) { return mix(COAT, mix(COAT, CREAM, 0.55f), Noise.step(-0.05f, -0.12f, y)); }

                        public void lie(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = -1f; o[2] = 0.5f; o[3] = 0.021f + 0.012f * Noise.step(0.0f, 0.04f, z); }
                    });
            // the shin and the paw, too big for it yet
            shape(LEGS + l * 2 + 1, new float[]{0f, -0.030f, 0f, 0.0195f, 0.050f, 0.021f, 0f, -0.075f, 0f, 0.0185f, 0.040f, 0.019f, 0f, -0.112f, -0.014f, 0.029f, 0.019f, 0.036f,
                            -0.013f, -0.114f, -0.040f, 0.012f, 0.014f, 0.016f, 0.013f, -0.114f, -0.040f, 0.012f, 0.014f, 0.016f}, 0.018f,
                    0f, -0.075f, -0.004f, 0.10f, 20, 900, new Coat() {
                        public int colour(float x, float y, float z) { return mix(mix(COAT, CREAM, 0.45f), CREAM, Noise.step(-0.05f, -0.09f, y)); }

                        public void lie(float x, float y, float z, float[] o) { o[0] = 0f; o[1] = -1f; o[2] = y < -0.10f ? -0.9f : 0.3f; o[3] = y < -0.10f ? 0.010f : 0.016f; }
                    });
        }
    }

    private static final float[] SKULL = new float[]{0f, 0.092f, -0.050f, 0.072f, 0.066f, 0.068f, 0f, 0.060f, -0.116f, 0.034f, 0.028f, 0.040f, 0f, 0.042f, -0.112f, 0.027f, 0.018f, 0.038f, -0.030f, 0.062f, -0.082f, 0.031f, 0.031f, 0.036f, 0.030f, 0.062f, -0.082f, 0.031f, 0.031f, 0.036f, 0f, 0.030f, -0.012f, 0.047f, 0.060f, 0.048f};

    private static boolean nearEye(float[] p) {
        float x = Math.abs(p[0]) - 0.034f, y = p[1] - 0.090f;
        return p[2] < -0.07f && x * x + y * y < 0.0185f * 0.0185f;
    }

    private void head() {
        // a round skull, a short broad muzzle, full cheeks, the neck going down behind
        shape(HEAD, SKULL, 0.035f,
                0f, 0.070f, -0.060f, 0.17f, 44, 7600, new Coat() {
                    public int colour(float x, float y, float z) {
                        // a cream blaze up between the eyes, a cream muzzle
                        float blaze = Noise.step(0.020f, 0.008f, Math.abs(x)) * Noise.step(-0.06f, -0.09f, z), nose = Noise.step(-0.105f, -0.125f, z), under = Noise.step(0.050f, 0.028f, y) * Noise.step(0.0f, -0.05f, z);
                        return mix(mix(COAT, DEEP, 0.55f * Noise.step(0.10f, 0.145f, y)), CREAM, Math.max(Math.max(blaze, nose), under));
                    }

                    public void lie(float x, float y, float z, float[] o) {
                        o[0] = x * 5f; o[1] = y < 0.06f ? -0.9f : 0.25f; o[2] = 1f;
                        o[3] = z < -0.095f ? 0.009f : z < -0.060f ? 0.012f : 0.020f + 0.012f * Noise.step(0.06f, 0.0f, y);
                    }
                });
        for (int k = 0; k < 2; k++) {
            Mesh m = k == 0 ? on[HEAD] : bare[HEAD];
            int n = k == 0 ? 14 : 7;
            for (int s = -1; s <= 1; s += 2) {
                // the eyes: dark, wide, a rim of dark skin round them; set where the skull is
                float[] e = new float[6];
                double a = Math.atan2(-0.052, s * 0.034), up = Math.atan2(0.020, 0.062);
                skin(SKULL, 0.035f, 0f, 0.070f, -0.060f, 0.17f, a, up, e);
                m.of(Mesh.PLASTER, DARK, 0.6f, Mesh.LEAF);
                m.stone(e[0] - e[3] * 0.0060f, e[1] - e[4] * 0.006f, e[2] - e[5] * 0.006f, 0.0165f, 0.0150f, 0.0095f, 2f, 0f, 1, n);
                m.of(Mesh.PLASTER, 0x24120A, 0.05f, Mesh.PAINT);
                m.stone(e[0] - e[3] * 0.0045f, e[1] - e[4] * 0.0045f, e[2] - e[5] * 0.0045f, 0.0132f, 0.0132f, 0.0120f, 2f, 0f, 1, n);
                // a brow that makes it look up at one
                m.of(Mesh.PLASTER, mix(COAT, CREAM, 0.55f), 0.9f, Mesh.LEAF);
                m.stone(e[0] * 0.90f, e[1] + 0.0185f, e[2] + 0.004f, 0.0130f, 0.0048f, 0.0060f, 2f, 0f, 1, n);
            }
            m.of(Mesh.PLASTER, 0x15110F, 0.22f, Mesh.PAINT);
            m.stone(0f, 0.0720f, -0.1620f, 0.0150f, 0.0110f, 0.0090f, 2.4f, 0f, 2, n);
            m.of(Mesh.PLASTER, 0x3A1C18, 0.6f, Mesh.LEAF);
            m.stone(0f, 0.0425f, -0.1470f, 0.0190f, 0.0032f, 0.0100f, 2f, 0f, 2, n);
            // the tongue, a little out
            m.of(Mesh.PLASTER, 0xD9727A, 0.35f, Mesh.PAINT);
            m.stone(0.004f, 0.0350f, -0.1530f, 0.0100f, 0.0090f, 0.0040f, 2.2f, 0f, 3, n);
            // a collar, turquoise, its tag
            m.of(Mesh.PLASTER, 0x1F8C86, 0.4f, Mesh.PAINT);
            float[] c = new float[25 * 4];
            for (int i = 0; i < 25; i++) {
                double a = 2 * Math.PI * i / 24;
                c[i * 4] = (float) (0.060 * Math.cos(a));
                c[i * 4 + 1] = (float) (0.010 + 0.018 * Math.sin(a));
                c[i * 4 + 2] = (float) (-0.012 + 0.064 * Math.sin(a) * -1);
                c[i * 4 + 3] = 0.0075f;
            }
            m.pipe(c, k == 0 ? 8 : 4);
            m.of(Mesh.PLASTER, 0xE0B24A, 0.25f, Mesh.PAINT);
            m.stone(0f, 0.004f, -0.086f, 0.0115f, 0.0125f, 0.0030f, 2f, 0f, 4, n);
        }
    }

    private final float[] tmp = new float[16], root = new float[16], pt = new float[3];

    private void hang(int part, float[] from, float px, float py, float pz, float yaw, float pitch, float roll) {
        M4.place(tmp, px, py, pz, yaw, pitch, roll);
        M4.mul(put[part], from, tmp);
    }

    /** Its bones put where all that is said above has them; its paws brought to the ground unless it leaps or swims. */
    void pose() {
        float gait = run * (1f - sit) * (1f - swim) * (1f - leap), ph = phase, s1 = M4.sin(ph), c1 = M4.cos(ph);
        // a paddle: one paw, then the other; the whole of it goes with them
        float pa = time * STROKE, row = swim * M4.sin(pa), heave = swim * M4.sin(2f * pa + 0.5f);
        float quake = shake * M4.sin(time * 46f), bob = gait * 0.022f * M4.sin(ph + 0.6f);
        float lean = pitch + 0.72f * sit + gait * 0.09f * M4.sin(ph + 2.2f) - 0.30f * crouch + 0.40f * swim + 0.045f * heave;
        M4.place(root, x, y + 0.028f * heave, z, yaw + 0.07f * row, lean, roll + 0.34f * quake + 0.13f * row);
        for (int i = 0; i < 12; i++) root[i] *= SIZE;
        float flex = gait * 0.20f * M4.sin(ph + 0.4f) - 0.12f * leap;
        hang(CHEST, root, 0f, bob, 0f, 0.10f * quake + 0.13f * row, flex * 0.5f, 0.05f * row);
        hang(RUMP, root, 0f, bob, 0.02f, -0.12f * quake - 0.24f * swim * M4.sin(pa - 0.7f), -flex * 1.1f - 0.16f * sit, 0f);
        float up = nod - lean * 0.85f + 0.06f * M4.sin(time * 1.9f) * (1f - gait) + gait * 0.10f * M4.sin(ph + 1.2f) + 0.24f * swim + 0.07f * swim * M4.sin(2f * pa + 1.4f) - 0.05f;
        // held level over the water, whatever goes on under it
        hang(HEAD, put[CHEST], 0f, 0.052f + 0.012f * swim, -0.150f - 0.010f * swim, look - 0.16f * row, up, 0.9f * quake - 0.12f * row + 0.10f * M4.sin(time * 0.7f) * (1f - gait));
        for (int e = 0; e < 2; e++) {
            float sd = e == 0 ? -1f : 1f, flap = gait * 0.45f * Math.max(0f, M4.sin(ph + 2.6f)) + 0.9f * Math.abs(quake) + blown * (0.5f + 0.18f * M4.sin(time * 17f + e)) + swim * (0.13f + 0.12f * M4.sin(2f * pa + e * 0.8f));
            hang(EAR_L + e, put[HEAD], sd * 0.063f, 0.132f, -0.036f, 0f, -0.55f * blown - 0.3f * gait * c1 * 0.5f, sd * -(0.24f + flap));
        }
        hang(TAIL, put[RUMP], 0f, 0.050f, 0.155f, wag * 0.75f * M4.sin(time * 13f) + 0.45f * swim * M4.sin(pa - 1.5f), 0.25f * sit + 0.75f * swim + 0.5f * gait * 0.3f - 0.5f * crouch, 0f);
        for (int l = 0; l < 4; l++) {
            boolean hind = l >= 2;
            float sd = (l & 1) == 0 ? -1f : 1f, a = ph + (hind ? 2.5f : 0f) + sd * (hind ? 0.18f : 0.32f), sa = M4.sin(a), ca = M4.cos(a);
            float u = hind ? 0.42f : 0.10f, v = hind ? -0.52f : -0.12f;
            u += gait * (hind ? 0.95f : 0.92f) * sa;
            v += gait * (hind ? -0.75f * Math.max(0f, ca) + 0.35f * Math.max(0f, -sa) : -1.35f * Math.max(0f, ca) * (0.5f + 0.5f * M4.cos(a - 0.5f)));
            // sitting: folded under behind, straight in front
            u = Noise.mix(u, hind ? 0.80f : -lean + 0.05f, sit);
            v = Noise.mix(v, hind ? -1.55f + 0.0f : 0.0f, sit);
            float pl = pa + (l == 0 || l == 3 ? 0f : 3.14f);
            u = Noise.mix(u, (hind ? -0.55f : 0.72f) + (hind ? 0.55f : 0.88f) * M4.sin(pl), swim);
            v = Noise.mix(v, (hind ? -0.40f : -0.70f) - (hind ? 0.45f : 0.70f) * M4.cos(pl), swim);
            u = Noise.mix(u, hind ? -0.95f : 1.15f, leap);
            v = Noise.mix(v, hind ? 0.10f : -0.35f, leap);
            u += (hind ? 0.25f : 0.35f) * crouch;
            v += (hind ? -0.35f : -0.55f) * crouch;
            int q = LEGS + l * 2;
            hang(q, put[hind ? RUMP : CHEST], sd * (hind ? 0.050f : 0.048f), hind ? -0.028f : -0.045f, hind ? 0.105f : -0.085f, 0f, u, sd * 0.04f + 0.1f * quake);
            hang(q + 1, put[q], 0f, -0.108f, 0f, 0f, v, 0f);
        }
        if (leap < 0.5f && swim < 0.5f) {
            float low = 1e9f;
            for (int l = 0; l < 4; l++) {
                M4.point(pt, put[LEGS + l * 2 + 1], 0f, -0.132f, -0.012f);
                low = Math.min(low, pt[1]);
            }
            if (sit > 0.4f) {
                M4.point(pt, put[RUMP], 0f, -0.078f, 0.11f);
                low = Math.min(low, pt[1]);
            }
            float d = y - low;
            for (int i = 0; i < PARTS; i++) put[i][13] += d;
        } else {
            // its height is said of its paws, as they hang under it
            for (int i = 0; i < PARTS; i++) put[i][13] += 0.31f;
        }
    }

    /** Set on something that carries it: every bone moved with it (after pose() at the origin). */
    void carry(float[] by) {
        for (int i = 0; i < PARTS; i++) {
            System.arraycopy(put[i], 0, tmp, 0, 16);
            M4.mul(put[i], by, tmp);
        }
    }

    int triangles() {
        int n = 0;
        for (Mesh m : on) n += m.count / 3;
        return n;
    }

    /** What it ran after: a ball of red and cream rubber, about its own middle. */
    static final float BALL = 0.17f;

    static Mesh ball() {
        Mesh m = new Mesh();
        for (int k = 0; k < 6; k++) {
            final int from = k;
            m.of(Mesh.PLASTER, k % 2 == 0 ? 0xD8402A : 0xF4E7CC, 0.28f, Mesh.PAINT);
            m.skin(new Mesh.Surf() {
                public void at(float u, float v, float[] p) {
                    double a = -2 * Math.PI * (from + u) / 6, e = Math.PI * (v - 0.5);
                    p[0] = (float) (BALL * Math.cos(e) * Math.cos(a));
                    p[1] = (float) (BALL * Math.sin(e));
                    p[2] = (float) (BALL * Math.cos(e) * Math.sin(a));
                }
            }, 8, 28, 1f, 1f);
        }
        m.of(Mesh.PLASTER, 0x2C6E78, 0.3f, Mesh.PAINT);
        m.stone(0f, BALL * 0.985f, 0f, 0.032f, 0.008f, 0.032f, 2f, 0f, 1, 14);
        m.stone(0f, -BALL * 0.985f, 0f, 0.032f, 0.008f, 0.032f, 2f, 0f, 1, 14);
        return m;
    }
}
