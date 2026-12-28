package com.shumtugle.calasal;

/**
 * What one rides on the water: a saddle on a boat's hull, driven by a jet; and the rider's two
 * hands of stone on its bar, lace at the wrists. Its keel is at 0, its nose toward -z.
 */
final class Rig {
    static final float BAR_Y = 1.09f, BAR_Z = -0.44f;

    private Rig() { }

    static Mesh body() {
        final Mesh m = new Mesh();
        final int cream = 0xF1E6CF, red = 0xD9482B, dark = 0x1B1D20;
        // the hood: a long rounded back, falling to the nose, a broad stripe down it
        for (int part = 0; part < 3; part++) {
            m.of(Mesh.PLASTER, part == 1 ? red : cream, 0.16f, Mesh.PAINT);
            final float u0 = part == 0 ? 0f : part == 1 ? 0.41f : 0.59f, u1 = part == 0 ? 0.41f : part == 1 ? 0.59f : 1f;
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    hood(u0 + (u1 - u0) * u, w, p);
                }
            }, part == 1 ? 10 : 26, 40, 1f, 1.5f);
        }
        // the hull: a keel, a hard edge, sides flaring out to a black band all round
        for (int part = 0; part < 3; part++) {
            m.of(Mesh.PLASTER, part == 1 ? red : cream, 0.17f, Mesh.PAINT);
            final float a0 = part == 0 ? 0f : part == 1 ? 0.60f : 0.74f, a1 = part == 0 ? 0.60f : part == 1 ? 0.74f : 1f;
            for (int s = -1; s <= 1; s += 2) {
                final int side = s;
                m.skin(new Mesh.Surf() {
                    public void at(float u, float w, float[] p) { hull(side, a0 + (a1 - a0) * (side > 0 ? 1f - u : u), w, p); }
                }, 10, 44, 1f, 2.4f);
            }
        }
        m.of(Mesh.PLASTER, dark, 0.6f, Mesh.DULL);
        float[] band = new float[41 * 4], q = new float[3];
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= 40; i++) {
                hull(s, 1f, i / 40f, q);
                band[i * 4] = q[0];
                band[i * 4 + 1] = q[1];
                band[i * 4 + 2] = q[2];
                band[i * 4 + 3] = 0.034f;
            }
            m.pipe(band, 10);
        }
        // the deck between the bands, wells for the feet, the stern
        for (int i = 0; i < 40; i++) {
            hull(1, 1f, i / 40f, q);
            float ax = q[0], ay = q[1] - 0.02f, az = q[2];
            hull(1, 1f, (i + 1) / 40f, q);
            float bx = q[0], by = q[1] - 0.02f, bz = q[2];
            m.of(Mesh.PLASTER, az > -0.5f ? 0x26292C : cream, az > -0.5f ? 0.85f : 0.18f, az > -0.5f ? Mesh.DULL : Mesh.PAINT);
            m.quad(-ax, ay, az, ax, ay, az, bx, by, bz, -bx, by, bz);
        }
        m.of(Mesh.PLASTER, cream, 0.18f, Mesh.PAINT);
        for (int s = -1; s <= 1; s += 2) m.stone(s * 0.29f, 0.68f, 0.30f, 0.075f, 0.11f, 0.72f, 3.4f, 0f, 6, 16);
        m.of(Mesh.PLASTER, dark, 0.5f, Mesh.DULL);
        hull(1, 1f, 0f, q);
        m.quad(-q[0], 0.10f, q[2], q[0], 0.10f, q[2], q[0], q[1], q[2], -q[0], q[1], q[2]);
        m.stone(0f, 0.24f, q[2] + 0.05f, 0.13f, 0.11f, 0.10f, 2.2f, 0f, 7, 16);
        // the saddle and the tank before it
        m.of(Mesh.GRANITE, 0x26221F, 0.75f, Mesh.CLOTH);
        m.stone(0f, 0.80f, 0.42f, 0.17f, 0.11f, 0.5f, 3.2f, 0f, 1, 16);
        m.of(Mesh.PLASTER, red, 0.2f, Mesh.PAINT);
        m.stone(0f, 0.80f, -0.2f, 0.2f, 0.17f, 0.34f, 3f, 0f, 2, 18);
        // the console: a dark pod leaned back toward the rider, its glass on the near face
        float[] pod = new float[16];
        M4.place(pod, 0f, 1.165f, -0.60f, 0f, -0.62f, 0f);
        m.at = pod;
        m.of(Mesh.PLASTER, 0x202327, 0.45f, Mesh.DULL);
        m.stone(0f, 0f, 0f, 0.142f, 0.070f, 0.030f, 6f, 0f, 3, 20);
        m.of(Mesh.PLASTER, 0x101215, 0.2f, Mesh.DIAL);
        float w = 0.122f, h = 0.053f, f = 0.0312f;
        int a = m.corner(-w, -h, f, 0f, 0f, 1f, 0f, 0f), b = m.corner(w, -h, f, 0f, 0f, 1f, 1f, 0f);
        int c = m.corner(w, h, f, 0f, 0f, 1f, 1f, 1f), d = m.corner(-w, h, f, 0f, 0f, 1f, 0f, 1f);
        m.tri(a, b, c);
        m.tri(a, c, d);
        m.at = null;
        m.of(Mesh.PLASTER, dark, 0.5f, Mesh.DULL);
        m.stone(0f, 1.05f, -0.62f, 0.075f, 0.09f, 0.05f, 4f, 0f, 3, 12);
        // a low screen of smoked glass over the nose of the console
        m.of(Mesh.PLASTER, 0x15171A, 0.08f, Mesh.PAINT);
        m.skin(new Mesh.Surf() {
            public void at(float u, float v, float[] p) {
                float k = u * 2f - 1f;
                p[0] = -0.21f * k * (1f - 0.25f * v);
                p[1] = 0.98f + 0.15f * v * (1f - 0.35f * k * k);
                p[2] = -0.80f + 0.1f * v + 0.13f * k * k;
            }
        }, 20, 8, 0.4f, 0.2f);
        // the headlamps in the nose
        m.of(Mesh.PLASTER, 0xFFF0D0, 0.1f, Mesh.LAMP);
        for (int s = -1; s <= 1; s += 2) m.stone(s * 0.17f, 0.62f, -1.6f, 0.07f, 0.045f, 0.05f, 2.4f, 0f, 4, 10);
        return m;
    }

    /** The hull's side: a from the keel to the band, w from the stern to the nose. */
    private static void hull(int side, float a, float w, float[] p) {
        double nose = Math.pow(Math.max(0, (w - 0.35) / 0.65), 2.3), half = 0.60 * (1 - 0.06 * (1 - w)) * Math.sqrt(Math.max(0, 1 - nose * nose * 0.985));
        double keel = 0.05 + 0.44 * Math.pow(Math.max(0, (w - 0.55) / 0.45), 2.6), edge = 0.27 + 0.27 * nose, top = 0.60 + 0.09 * nose;
        double x, y;
        if (a < 0.55f) {
            double k = a / 0.55;
            x = half * 0.86 * k;
            y = keel + (Math.max(edge, keel + 0.02) - keel) * Math.pow(k, 1.2);
        } else {
            double k = (a - 0.55) / 0.45;
            x = half * (0.86 + 0.14 * Math.pow(k, 0.7));
            y = Math.max(edge, keel + 0.02) + (top - Math.max(edge, keel + 0.02)) * k;
        }
        p[0] = (float) (side * x);
        p[1] = (float) y;
        p[2] = (float) (1.28 - 3.10 * w + 0.10 * (1 - a) * w * w);
    }

    private static void hood(float u, float w, float[] p) {
        // u across from the right to the left, w from the rider to the nose
        double k = 1 - 2 * u;
        double half = 0.40 - 0.13 * w * w - 0.09 * Math.pow(w, 6), top = 0.985 - 0.09 * w - 0.2 * w * w - 0.12 * Math.pow(w, 8), foot = 0.46;
        double a = k * Math.PI * 0.5;
        double sx = Math.signum(Math.sin(a)) * Math.pow(Math.abs(Math.sin(a)), 0.72), sy = Math.pow(Math.max(0, Math.cos(a)), 0.5);
        // a raised back down the middle, hollows beside it
        double ridge = 0.03 * Math.exp(-Math.pow(k / 0.24, 4)) - 0.022 * Math.exp(-Math.pow((Math.abs(k) - 0.42) / 0.13, 2));
        p[0] = (float) (half * sx);
        p[1] = (float) (foot + (top - foot) * sy + ridge * (1 - 0.6 * w));
        p[2] = (float) (-0.52 - 1.16 * w + 0.12 * k * k * (1 - w) + 0.16 * k * k * w * w);
    }

    /** What turns with the bar: about the column's top at 0. */
    static Mesh bar() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xB9BDC2, 0.28f, Mesh.METAL);
        m.pipe(new float[]{-0.40f, 0.075f, 0.13f, 0.0135f, -0.24f, 0.082f, 0.085f, 0.0135f, -0.13f, 0.05f, 0.035f, 0.0135f, -0.06f, 0.028f, 0.012f, 0.0135f, 0f, 0.024f, 0.008f, 0.0135f,
                0.06f, 0.028f, 0.012f, 0.0135f, 0.13f, 0.05f, 0.035f, 0.0135f, 0.24f, 0.082f, 0.085f, 0.0135f, 0.40f, 0.075f, 0.13f, 0.0135f}, 14);
        m.of(Mesh.PLASTER, 0x1A1C1F, 0.6f, Mesh.DULL);
        m.stone(0f, 0.0f, 0.0f, 0.062f, 0.036f, 0.045f, 4f, 0f, 1, 14);
        for (int s = -1; s <= 1; s += 2) {
            // the grip, a switch block, the lever, a mirror on its stalk
            m.of(Mesh.ASPHALT, 0x222326, 0.85f, Mesh.DULL);
            m.pipe(new float[]{s * 0.275f, 0.081f, 0.095f, 0.019f, s * 0.41f, 0.0745f, 0.133f, 0.019f}, 14);
            m.stone(s * 0.225f, 0.083f, 0.078f, 0.028f, 0.026f, 0.026f, 4f, 0f, 2, 12);
            m.of(Mesh.PLASTER, 0x9EA3A8, 0.3f, Mesh.METAL);
            m.pipe(new float[]{s * 0.235f, 0.078f, 0.05f, 0.007f, s * 0.29f, 0.07f, 0.035f, 0.007f, s * 0.40f, 0.062f, 0.068f, 0.006f, s * 0.415f, 0.061f, 0.075f, 0.009f}, 8);
            m.of(Mesh.PLASTER, 0x17191B, 0.35f, Mesh.METAL);
            m.pipe(new float[]{s * 0.215f, 0.09f, 0.075f, 0.007f, s * 0.235f, 0.15f, 0.045f, 0.0065f, s * 0.285f, 0.205f, 0.02f, 0.006f}, 8);
            m.of(Mesh.PLASTER, 0x17191B, 0.3f, Mesh.PAINT);
            m.stone(s * 0.325f, 0.225f, 0.01f, 0.072f, 0.043f, 0.022f, 2.5f, 0f, 3, 16);
            m.of(Mesh.PLASTER, 0xDDE4E8, 0.03f, Mesh.METAL);
            m.stone(s * 0.325f, 0.225f, 0.0265f, 0.064f, 0.036f, 0.0085f, 2.5f, 0f, 3, 16);
        }
        return m;
    }

    /** The rider's hands, on the bar and with it; not there when no one rides. */
    /** The arm from the shoulder, at nought, to the elbow, REACH away behind: seen only when that hand is off the bar. */
    static Mesh upper() {
        Mesh m = new Mesh();
        m.of(Mesh.GRANITE, 0xC6B7AA, 0.82f, Mesh.DULL);
        m.stone(0f, 0f, 0.03f, 0.105f, 0.100f, 0.105f, 4.5f, 0.03f, 41, 16);
        m.stone(0f, 0f, 0.235f, 0.080f, 0.076f, 0.125f, 5f, 0.03f, 43, 16);
        m.stone(0f, 0f, 0.455f, 0.066f, 0.062f, 0.115f, 5f, 0.03f, 47, 14);
        return m;
    }

    static final float REACH = 0.55f;
    /** Where the elbow of the left arm is, as its mesh has it. */
    static final float[] ELBOW = {-0.47f, -0.055f, 0.62f};

    static Mesh hand(int side) {
        Mesh m = new Mesh();
        arm(m, side);
        return m;
    }

    private static void arm(Mesh m, int s) {
        int stone = 0xC6B7AA;
        float gx = s * 0.345f, gy = 0.078f, gz = 0.114f, k = 1.12f;
        m.of(Mesh.GRANITE, stone, 0.82f, Mesh.DULL);
        // the back of the hand over the grip; four fingers of three stones each, a thumb below
        float[] put = new float[16];
        M4.place(put, gx, gy, gz, -s * 0.27f, 0f, -s * 0.05f);
        m.at = put;
        m.stone(0f, 0.035f * k, 0.040f * k, 0.055f * k, 0.023f * k, 0.037f * k, 5f, 0.035f, 5 + s, 17);
        for (int f = 0; f < 4; f++) {
            float x = (f - 1.5f) * 0.0275f * k, w = 0.0128f * k, out = f == (s > 0 ? 3 : 0) ? 0.86f : f == 1 || f == 2 ? 1.04f : 0.98f;
            m.tint(Town.mix(stone, (f & 1) == 0 ? 0xD6C9BC : 0xAFA196, 0.35f));
            m.stone(x, 0.0375f * k, -0.022f * k * out, w, 0.0145f * k, 0.0245f * k, 5f, 0.03f, 11 + f, 11);
            m.stone(x, 0.0085f * k, -0.0405f * k * out, w * 0.97f, 0.0185f * k, 0.0125f * k, 5f, 0.03f, 15 + f, 11);
            m.stone(x, -0.0215f * k, -0.026f * k * out, w * 0.93f, 0.0115f * k, 0.0145f * k, 4f, 0.03f, 19 + f, 7);
        }
        m.tint(stone);
        m.stone(-s * 0.064f * k, 0.012f * k, 0.030f * k, 0.0135f * k, 0.015f * k, 0.026f * k, 4.5f, 0.03f, 25, 14);
        m.stone(-s * 0.066f * k, 0.004f * k, -0.012f * k, 0.0125f * k, 0.013f * k, 0.019f * k, 4.5f, 0.03f, 26, 12);
        m.at = null;
        // the forearm: from the wrist back and out to the elbow, stone on stone
        final float wx = gx + s * 0.012f, wy = gy + 0.026f, wz = gz + 0.085f, ex = s * 0.47f, ey = -0.055f, ez = 0.62f;
        float dx = ex - wx, dy = ey - wy, dz = ez - wz, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float yaw = (float) Math.atan2(-dx, dz), pitch = (float) Math.asin(-dy / l);
        float[] a = new float[16];
        M4.place(a, wx, wy, wz, yaw, pitch, s * 0.15f);
        m.at = a;
        m.of(Mesh.GRANITE, stone, 0.82f, Mesh.DULL);
        m.stone(0f, 0f, 0.045f, 0.035f, 0.027f, 0.07f, 4f, 0.03f, 31, 14);
        m.stone(0f, 0f, 0.212f, 0.050f, 0.046f, 0.104f, 5f, 0.03f, 33 + s, 16);
        m.stone(0f, 0f, 0.43f, 0.060f, 0.056f, 0.11f, 5f, 0.03f, 37 + s, 14);
        // the cuff: a white band, a frill of lace standing off each of its edges
        m.of(Mesh.PLASTER, 0xF4EFE6, 0.95f, Mesh.CLOTH);
        m.pipe(new float[]{0f, 0f, 0.058f, 0.046f, 0f, 0f, 0.062f, 0.0535f, 0f, 0f, 0.098f, 0.0565f, 0f, 0f, 0.102f, 0.05f}, 32);
        for (int q = 0; q < 2; q++) {
            final float z0 = q == 0 ? 0.062f : 0.098f, back = q == 0 ? -0.017f : 0.015f;
            for (int face = 0; face < 2; face++) {
                final boolean flip = (face == 0) == (back > 0f);
                m.skin(new Mesh.Surf() {
                    public void at(float u, float w, float[] p) {
                        float t = (flip ? 1f - u : u) * 6.28318f, wave = M4.sin(t * 20f) * w;
                        // scalloped along its edge
                        float r = 0.0525f + 0.0115f * w + 0.0022f * wave, edge = 1f + 0.18f * w * M4.cos(t * 40f);
                        p[0] = M4.cos(t) * r;
                        p[1] = M4.sin(t) * r;
                        p[2] = z0 + back * w * edge + 0.0018f * wave;
                    }
                }, 132, 2, 0.36f, 0.02f);
            }
        }
        m.at = null;
    }
}
