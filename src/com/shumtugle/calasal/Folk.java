package com.shumtugle.calasal;

/**
 * Someone of the town, a meter and three quarters tall, sewn and combed by hand on the same skeleton
 * as the giants: the vet in a white coat, or the one who has been looking for a puppy all night, in
 * a yellow raincoat with the hood up. Laid out round the rest pose, arms held out, facing -z.
 */
final class Folk extends Figure {
    static final int VET = 0, OWNER = 1;
    private static final int SKIN = 0xE3B08C, SKIN2 = 0xF0C6A4, COAT = 0xF5F3EE, TEAL = 0x2E8C86, RAIN = 0xF0B51E, JEANS = 0x3C5878, BOOT = 0xB4382C, HAIR = 0x4A3A33, HAIR2 = 0x6E3F22;
    private final int who;
    private Mesh m;
    float x, y, z, yaw, stoop;
    private float time;
    private static final int LEG_L = 15, LEG_R = 19;

    Folk(Moves moves, int who) {
        super(moves, who == VET ? 1.0f : 0.95f);
        this.who = who;
        legs();
        body();
        arms();
        head();
        time = who * 1.7f;
        for (Mesh x : on) if (x != null) x.trim();
    }

    private void bone(String name) {
        int b = moves.bone(name);
        if (on[b] == null) on[b] = new Mesh();
        m = on[b];
    }

    /**
     * A skin through rings, smooth from one to the next; each ring: how far along, its middle's two
     * numbers, its two halves. Along y (axis 1): x and z; along x (0): z and y; along z (2): y and x.
     */
    private void tube(final int axis, final int folds, final float deep, int around, final float[]... ring) {
        final int n = ring.length;
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] o) {
                float t = Math.min(w, 0.99999f) * (n - 1);
                int i = (int) t;
                t -= i;
                float[] a = ring[Math.max(0, i - 1)], b = ring[i], c = ring[i + 1], d = ring[Math.min(n - 1, i + 2)];
                float[] r = new float[5];
                for (int k = 0; k < 5; k++) {
                    float m0 = (c[k] - a[k]) * 0.5f, m1 = (d[k] - b[k]) * 0.5f, t2 = t * t, t3 = t2 * t;
                    r[k] = (2 * t3 - 3 * t2 + 1) * b[k] + (t3 - 2 * t2 + t) * m0 + (3 * t2 - 2 * t3) * c[k] + (t3 - t2) * m1;
                }
                double e = -2 * Math.PI * u;
                float f = folds == 0 ? 1f : 1f + deep * (float) (Math.cos(folds * e + 2 * w) + 0.4 * Math.cos(folds * 0.5 * e + 5 * w + 1)) * (0.35f + 0.65f * w);
                float p1 = r[1] + Math.max(r[3], 0.0005f) * f * (float) Math.cos(e), p2 = r[2] + Math.max(r[4], 0.0005f) * f * (float) Math.sin(e);
                if (axis == 1) { o[0] = p1; o[1] = r[0]; o[2] = p2; }
                else if (axis == 0) { o[0] = r[0]; o[1] = p2; o[2] = p1; }
                else { o[0] = p2; o[1] = p1; o[2] = r[0]; }
            }
        }, around, Math.max(8, (n - 1) * 5), 0.6f, 0.6f);
    }

    private static float[] at(float... f) { return f; }

    private void legs() {
        int cloth = who == VET ? TEAL : JEANS;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_l" : "_r";
            float x = s * 0.089f;
            bone("thigh" + side);
            m.of(Mesh.PLASTER, cloth, 0.95f, Mesh.CLOTH);
            tube(1, 5, 0.03f, 20, at(0.49f, x, 0f, 0.02f, 0.02f), at(0.505f, x, 0f, 0.055f, 0.058f), at(0.62f, x, -0.004f, 0.064f, 0.070f), at(0.80f, x * 1.03f, 0f, 0.080f, 0.086f), at(0.95f, x * 1.02f, 0.006f, 0.084f, 0.092f), at(1.0f, x, 0.006f, 0.05f, 0.05f));
            bone("calf" + side);
            m.of(Mesh.PLASTER, cloth, 0.95f, Mesh.CLOTH);
            tube(1, 4, 0.035f, 20, at(0.085f, x, 0.022f, 0.052f, 0.058f), at(0.12f, x, 0.018f, 0.055f, 0.060f), at(0.33f, x, 0.014f, 0.056f, 0.062f), at(0.50f, x, 0f, 0.056f, 0.060f), at(0.565f, x, 0f, 0.03f, 0.03f));
            if (who == OWNER) {
                m.of(Mesh.PLASTER, BOOT, 0.25f, Mesh.PAINT);
                tube(1, 0, 0f, 22, at(0.07f, x, 0.022f, 0.052f, 0.056f), at(0.10f, x, 0.022f, 0.057f, 0.064f), at(0.25f, x, 0.016f, 0.064f, 0.072f), at(0.36f, x, 0.012f, 0.070f, 0.076f), at(0.372f, x, 0.012f, 0.071f, 0.077f), at(0.365f, x, 0.012f, 0.060f, 0.064f));
            }
            bone("foot" + side);
            if (who == OWNER) m.of(Mesh.PLASTER, BOOT, 0.25f, Mesh.PAINT);
            else m.of(Mesh.PLASTER, 0xEDEDEA, 0.6f, Mesh.DULL);
            tube(2, 0, 0f, 18, at(-0.165f, 0.035f, x, 0.004f, 0.01f), at(-0.155f, 0.038f, x, 0.024f, 0.034f), at(-0.09f, 0.045f, x, 0.036f, 0.047f), at(0.0f, 0.062f, x, 0.052f, 0.042f), at(0.06f, 0.058f, x, 0.05f, 0.039f), at(0.088f, 0.05f, x, 0.03f, 0.024f), at(0.09f, 0.05f, x, 0.002f, 0.002f));
            m.of(Mesh.PLASTER, who == OWNER ? 0x2A2422 : TEAL, 0.8f, Mesh.DULL);
            tube(1, 0, 0f, 18, at(0.0f, x, -0.035f, 0.047f, 0.125f), at(0.014f, x, -0.035f, 0.050f, 0.130f), at(0.02f, x, -0.035f, 0.044f, 0.122f));
        }
    }

    private void body() {
        boolean vet = who == VET;
        int c = vet ? COAT : RAIN;
        float rough = vet ? 0.9f : 0.35f;
        int how = vet ? Mesh.CLOTH : Mesh.PAINT;
        bone("pelvis");
        m.of(Mesh.PLASTER, vet ? TEAL : JEANS, 0.95f, Mesh.CLOTH);
        tube(1, 0, 0f, 24, at(0.80f, 0f, 0.0f, 0.10f, 0.06f), at(0.86f, 0f, 0.008f, 0.155f, 0.105f), at(0.96f, 0f, 0.010f, 0.158f, 0.108f), at(1.04f, 0f, 0.010f, 0.14f, 0.098f));
        // the skirts of the coat
        m.of(Mesh.PLASTER, c, rough, how);
        float low = vet ? 0.54f : 0.70f;
        tube(1, 9, vet ? 0.022f : 0.012f, 56, at(low + 0.012f, 0f, -0.006f, 0.212f, 0.192f), at(low, 0f, -0.006f, 0.222f, 0.202f), at((0.88f + low) / 2, 0f, -0.004f, 0.206f, 0.184f), at(0.88f, 0f, 0.004f, 0.186f, 0.154f), at(1.0f, 0f, 0.010f, 0.163f, 0.122f), at(1.09f, 0f, 0.008f, 0.146f, 0.106f));
        // where it is buttoned
        m.of(Mesh.PLASTER, vet ? 0xD9D5CB : 0xC08E12, 0.8f, Mesh.CLOTH);
        for (int k = 0; k < 6; k++) {
            float y0 = 1.02f - (1.02f - low) * k / 6f, y1 = 1.02f - (1.02f - low) * (k + 1) / 6f, z0 = skirt(y0, low), z1 = skirt(y1, low);
            m.quad(0.006f, y1, z1, -0.002f, y1, z1, -0.002f, y0, z0, 0.006f, y0, z0);
        }
        for (int s = -1; s <= 1; s += 2) {
            // pockets
            float y = vet ? 0.86f : 0.88f;
            m.of(Mesh.PLASTER, vet ? 0xE6E2D8 : 0xDDA417, rough, how);
            m.stone(s * 0.115f, y, -0.122f, 0.05f, 0.055f, 0.022f, 6f, 0f, 1, 8);
        }
        bone("spine_01");
        m.of(Mesh.PLASTER, c, rough, how);
        tube(1, 5, 0.012f, 30, at(1.00f, 0f, 0.010f, 0.150f, 0.108f), at(1.06f, 0f, 0.008f, 0.147f, 0.106f), at(1.14f, 0f, 0.004f, 0.150f, 0.106f), at(1.20f, 0f, 0.002f, 0.145f, 0.10f));
        if (vet) {
            m.of(Mesh.PLASTER, TEAL, 0.9f, Mesh.CLOTH);
            tube(1, 0, 0f, 30, at(1.045f, 0f, 0.008f, 0.151f, 0.110f), at(1.06f, 0f, 0.008f, 0.153f, 0.112f), at(1.075f, 0f, 0.008f, 0.151f, 0.110f));
        }
        bone("spine_02");
        m.of(Mesh.PLASTER, c, rough, how);
        tube(1, 5, 0.012f, 30, at(1.12f, 0f, 0.004f, 0.146f, 0.103f), at(1.20f, 0f, 0f, 0.158f, 0.112f), at(1.30f, 0f, 0f, 0.166f, 0.118f), at(1.35f, 0f, 0f, 0.15f, 0.10f));
        bone("spine_03");
        m.of(Mesh.PLASTER, c, rough, how);
        tube(1, 0, 0f, 34, at(1.24f, 0f, 0f, 0.150f, 0.103f), at(1.31f, 0f, 0f, 0.167f, 0.118f), at(1.39f, 0f, 0.004f, 0.182f, 0.114f), at(1.45f, 0f, 0.010f, 0.176f, 0.092f), at(1.492f, 0f, 0.014f, 0.125f, 0.072f), at(1.515f, 0f, 0.014f, 0.072f, 0.062f), at(1.52f, 0f, 0.014f, 0.05f, 0.05f));
        if (vet) {
            // the shirt in the opening, its lapels, what one listens to hearts with, the badge
            m.of(Mesh.PLASTER, TEAL, 0.9f, Mesh.CLOTH);
            tri(0f, 1.27f, -0.1235f, 0.052f, 1.475f, -0.082f, -0.052f, 1.475f, -0.082f);
            m.of(Mesh.PLASTER, 0xFFFFFF, 0.9f, Mesh.CLOTH);
            for (int s = -1; s <= 1; s += 2) {
                tri(0f, 1.262f, -0.127f, s * 0.050f, 1.480f, -0.088f, s * 0.094f, 1.385f, -0.112f);
                tri(s * 0.050f, 1.480f, -0.088f, s * 0.098f, 1.455f, -0.082f, s * 0.094f, 1.385f, -0.112f);
            }
            m.of(Mesh.PLASTER, 0x23282B, 0.45f, Mesh.PAINT);
            m.pipe(new float[]{0.062f, 1.30f, -0.133f, 0.0055f, 0.075f, 1.40f, -0.122f, 0.0055f, 0.074f, 1.485f, -0.075f, 0.0055f, 0.060f, 1.528f, 0.0f, 0.0055f, 0.035f, 1.532f, 0.066f, 0.0055f, 0f, 1.530f, 0.080f, 0.0055f,
                    -0.035f, 1.532f, 0.066f, 0.0055f, -0.060f, 1.528f, 0.0f, 0.0055f, -0.074f, 1.485f, -0.075f, 0.0055f, -0.070f, 1.40f, -0.122f, 0.0055f, -0.050f, 1.32f, -0.132f, 0.0055f}, 8);
            m.of(Mesh.PLASTER, 0xC9CED0, 0.25f, Mesh.METAL);
            m.stone(0.062f, 1.285f, -0.134f, 0.017f, 0.017f, 0.007f, 2.4f, 0f, 1, 10);
            m.of(Mesh.PLASTER, Town.TURQUOISE, 0.4f, Mesh.PAINT);
            m.stone(-0.112f, 1.345f, -0.098f, 0.017f, 0.017f, 0.006f, 2.4f, 0f, 1, 10);
        } else {
            m.of(Mesh.PLASTER, 0xC08E12, 0.4f, Mesh.PAINT);
            for (int k = 0; k < 3; k++) m.stone(0.004f, 1.27f + 0.075f * k, -0.121f + 0.006f * k * k, 0.009f, 0.009f, 0.005f, 2.4f, 0f, 1, 8);
        }
        bone("neck_01");
        m.of(Mesh.PLASTER, skin(), 0.62f, Mesh.CLOTH);
        if (vet) tube(1, 0, 0f, 18, at(1.47f, 0f, 0.012f, 0.056f, 0.056f), at(1.52f, 0f, 0.008f, 0.050f, 0.052f), at(1.60f, 0f, 0.004f, 0.050f, 0.052f));
        else {
            m.of(Mesh.PLASTER, RAIN, 0.35f, Mesh.PAINT);
            tube(1, 4, 0.03f, 26, at(1.47f, 0f, 0.014f, 0.095f, 0.076f), at(1.52f, 0f, 0.012f, 0.082f, 0.080f), at(1.57f, 0f, 0.014f, 0.086f, 0.092f), at(1.60f, 0f, 0.016f, 0.07f, 0.08f));
        }
    }

    private int skin() { return who == VET ? SKIN : SKIN2; }

    private static float skirt(float y, float low) {
        float t = (1.09f - y) / (1.09f - low);
        return 0.008f - 0.014f * t - (0.106f + 0.096f * (float) Math.pow(t, 0.75)) - 0.010f;
    }

    private void tri(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz) {
        int a = m.corner(ax, ay, az, 0f, 0.1f, -1f, 0f, 0f), b = m.corner(bx, by, bz, 0.3f * Math.signum(bx), 0.4f, -1f, 0.1f, 0.2f), c = m.corner(cx, cy, cz, 0.3f * Math.signum(cx), 0.4f, -1f, 0.2f, 0.2f);
        m.tri(a, b, c);
        m.tri(a, c, b);
    }

    private void arms() {
        int c = who == VET ? COAT : RAIN, how = who == VET ? Mesh.CLOTH : Mesh.PAINT;
        float rough = who == VET ? 0.9f : 0.35f;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_l" : "_r";
            bone("clavicle" + side);
            m.of(Mesh.PLASTER, c, rough, how);
            m.stone(s * 0.160f, 1.436f, 0.040f, 0.066f, 0.050f, 0.056f, 2.3f, 0f, 1, 14);
            bone("upperarm" + side);
            m.of(Mesh.PLASTER, c, rough, how);
            float[][] r = {at(0.145f, 0.055f, 1.441f, 0.03f, 0.03f), at(0.165f, 0.062f, 1.441f, 0.056f, 0.060f), at(0.25f, 0.066f, 1.441f, 0.055f, 0.058f), at(0.38f, 0.069f, 1.441f, 0.049f, 0.051f), at(0.47f, 0.070f, 1.441f, 0.046f, 0.047f), at(0.50f, 0.070f, 1.441f, 0.02f, 0.02f)};
            along(s, r, 4, 0.03f);
            bone("lowerarm" + side);
            m.of(Mesh.PLASTER, c, rough, how);
            along(s, new float[][]{at(0.43f, 0.070f, 1.441f, 0.02f, 0.02f), at(0.445f, 0.070f, 1.441f, 0.045f, 0.046f), at(0.56f, 0.069f, 1.441f, 0.045f, 0.046f), at(0.70f, 0.066f, 1.441f, 0.044f, 0.043f), at(0.712f, 0.066f, 1.441f, 0.045f, 0.044f), at(0.708f, 0.066f, 1.441f, 0.034f, 0.032f)}, 5, 0.035f);
            bone("hand" + side);
            m.of(Mesh.PLASTER, skin(), 0.62f, Mesh.CLOTH);
            along(s, new float[][]{at(0.69f, 0.065f, 1.441f, 0.026f, 0.022f), at(0.735f, 0.063f, 1.441f, 0.030f, 0.020f), at(0.79f, 0.060f, 1.440f, 0.040f, 0.017f), at(0.82f, 0.058f, 1.438f, 0.038f, 0.014f), at(0.828f, 0.058f, 1.437f, 0.03f, 0.01f)}, 0, 0f);
            // the fingers, a little bent; the thumb
            for (int k = 0; k < 4; k++) {
                float z = 0.030f + 0.0195f * k, l = k == 0 ? 0.064f : k == 3 ? 0.052f : 0.074f;
                m.pipe(new float[]{s * 0.812f, 1.438f, z, 0.0098f, s * (0.812f + l * 0.5f), 1.434f, z, 0.0094f, s * (0.812f + l), 1.420f, z, 0.0082f, s * (0.812f + l + 0.008f), 1.415f, z, 0.003f}, 8);
            }
            m.pipe(new float[]{s * 0.745f, 1.438f, 0.040f, 0.013f, s * 0.775f, 1.432f, 0.012f, 0.0115f, s * 0.805f, 1.427f, -0.002f, 0.0095f, s * 0.813f, 1.425f, -0.005f, 0.003f}, 8);
        }
    }

    /** Rings along an arm, from the shoulder out, to the left or the right. */
    private void along(int s, float[][] r, int folds, float deep) {
        float[][] o = new float[r.length][];
        for (int i = 0; i < r.length; i++) {
            float[] a = r[s > 0 ? i : r.length - 1 - i].clone();
            a[0] *= s;
            o[i] = a;
        }
        tube(0, folds, deep, 20, o);
    }

    private void head() {
        bone("Head");
        m.of(Mesh.PLASTER, skin(), 0.60f, Mesh.CLOTH);
        tube(1, 0, 0f, 40, at(1.540f, 0f, -0.050f, 0.012f, 0.020f), at(1.548f, 0f, -0.050f, 0.030f, 0.040f), at(1.575f, 0f, -0.036f, 0.050f, 0.062f), at(1.61f, 0f, -0.022f, 0.064f, 0.080f), at(1.66f, 0f, -0.013f, 0.072f, 0.092f), at(1.71f, 0f, -0.009f, 0.075f, 0.096f), at(1.76f, 0f, -0.004f, 0.062f, 0.080f), at(1.785f, 0f, 0f, 0.03f, 0.04f), at(1.79f, 0f, 0f, 0.002f, 0.002f));
        // nose, ears, lips
        m.stone(0f, 1.653f, -0.108f, 0.0115f, 0.020f, 0.016f, 2.0f, 0f, 1, 10);
        m.stone(0f, 1.641f, -0.115f, 0.0135f, 0.0095f, 0.011f, 2.0f, 0f, 1, 10);
        for (int s = -1; s <= 1; s += 2) m.stone(s * 0.075f, 1.655f, -0.004f, 0.007f, 0.027f, 0.017f, 2.2f, 0f, 1, 10);
        m.of(Mesh.PLASTER, Town.mix(skin(), 0xA8403A, 0.55f), 0.5f, Mesh.CLOTH);
        m.stone(0f, 1.6085f, -0.0985f, 0.021f, 0.0036f, 0.007f, 2.0f, 0f, 1, 8);
        m.stone(0f, 1.6015f, -0.0965f, 0.017f, 0.0044f, 0.007f, 2.0f, 0f, 1, 8);
        int hair = who == VET ? HAIR : HAIR2;
        for (int s = -1; s <= 1; s += 2) {
            // an eye: the white, the dark of it, a lid over; a brow
            float x = s * 0.0295f, y = 1.678f;
            m.of(Mesh.PLASTER, 0xF2EEE8, 0.25f, Mesh.PAINT);
            m.stone(x, y, -0.0915f, 0.0125f, 0.0068f, 0.0085f, 2f, 0f, 1, 10);
            m.of(Mesh.PLASTER, who == VET ? 0x3A2A1E : 0x2E4A3A, 0.12f, Mesh.PAINT);
            m.stone(x, y, -0.0965f, 0.0060f, 0.0064f, 0.0050f, 2f, 0f, 1, 10);
            m.of(Mesh.PLASTER, Town.mix(skin(), 0x7A4A38, 0.35f), 0.6f, Mesh.CLOTH);
            m.stone(x, y + 0.0085f, -0.0935f, 0.0145f, 0.0038f, 0.0095f, 2f, 0f, 1, 8);
            m.of(Mesh.PLASTER, hair, 0.8f, Mesh.CLOTH);
            m.pipe(new float[]{s * 0.0125f, y + 0.0215f, -0.1005f, 0.0022f, s * 0.028f, y + 0.0262f, -0.0985f, 0.0032f, s * 0.045f, y + 0.0205f, -0.0885f, 0.0014f}, 6);
        }
        if (who == VET) {
            // combed back, a knot behind; spectacles
            m.of(Mesh.PLASTER, hair, 0.42f, Mesh.PAINT);
            tube(1, 26, 0.012f, 78, at(1.600f, 0f, 0.052f, 0.052f, 0.040f), at(1.635f, 0f, 0.034f, 0.073f, 0.068f), at(1.68f, 0f, 0.024f, 0.081f, 0.084f), at(1.725f, 0f, 0.010f, 0.0815f, 0.100f), at(1.765f, 0f, 0.0f, 0.070f, 0.092f), at(1.798f, 0f, 0.004f, 0.040f, 0.055f), at(1.803f, 0f, 0.004f, 0.002f, 0.002f));
            m.stone(0f, 1.705f, 0.122f, 0.042f, 0.040f, 0.034f, 2.1f, 0.07f, 3, 14);
            m.of(Mesh.PLASTER, 0x2A2522, 0.3f, Mesh.PAINT);
            for (int s = -1; s <= 1; s += 2) {
                float[] p = new float[17 * 4];
                for (int i = 0; i <= 16; i++) {
                    double a = 2 * Math.PI * i / 16;
                    p[i * 4] = s * 0.031f + 0.0205f * (float) Math.cos(a);
                    p[i * 4 + 1] = 1.676f + 0.0165f * (float) Math.sin(a);
                    p[i * 4 + 2] = -0.1115f + 0.010f * Math.max(0f, s * (float) Math.cos(a));
                    p[i * 4 + 3] = 0.0017f;
                }
                m.pipe(p, 6);
                m.pipe(new float[]{s * 0.0515f, 1.681f, -0.100f, 0.0016f, s * 0.073f, 1.682f, -0.060f, 0.0016f, s * 0.079f, 1.672f, 0.0f, 0.0016f}, 5);
            }
            m.pipe(new float[]{-0.011f, 1.680f, -0.112f, 0.0016f, 0f, 1.683f, -0.115f, 0.0016f, 0.011f, 1.680f, -0.112f, 0.0016f}, 5);
            return;
        }
        // hair wet on the forehead, a lock down either cheek; the hood
        m.of(Mesh.PLASTER, hair, 0.35f, Mesh.PAINT);
        m.stone(0f, 1.755f, -0.052f, 0.070f, 0.034f, 0.056f, 2.1f, 0.05f, 5, 14);
        for (int s = -1; s <= 1; s += 2) {
            m.pipe(new float[]{s * 0.022f, 1.772f, -0.092f, 0.013f, s * 0.052f, 1.735f, -0.088f, 0.015f, s * 0.069f, 1.68f, -0.066f, 0.013f, s * 0.070f, 1.615f, -0.058f, 0.010f, s * 0.064f, 1.565f, -0.062f, 0.003f}, 8);
        }
        m.of(Mesh.PLASTER, RAIN, 0.35f, Mesh.PAINT);
        tube(2, 0, 0f, 40, at(-0.085f, 1.665f, 0f, 0.118f, 0.082f), at(-0.105f, 1.668f, 0f, 0.130f, 0.092f), at(-0.112f, 1.670f, 0f, 0.140f, 0.099f), at(-0.09f, 1.672f, 0f, 0.146f, 0.106f), at(-0.02f, 1.678f, 0f, 0.150f, 0.114f), at(0.05f, 1.675f, 0f, 0.142f, 0.112f), at(0.11f, 1.660f, 0f, 0.105f, 0.088f), at(0.14f, 1.645f, 0f, 0.05f, 0.045f), at(0.145f, 1.645f, 0f, 0.002f, 0.002f));
    }

    // ---- standing there ----

    /** Where it stands and whom it looks at; time goes on by so much. Down on its heels as far as it stoops. */
    void live(float dt, float toX, float toZ) {
        time += dt;
        float want = (float) Math.atan2(toX - x, -(toZ - z));
        float by = (float) Math.IEEEremainder(want - yaw, 2 * Math.PI);
        yaw += by * Math.min(1f, dt * 2.6f);
        stand(moves.motion("idle"), time * 0.9f, moves.motion("crouch"), time * 0.6f, stoop);
        // the feet closer together than a giant's
        float in = 0.17f * (1f - stoop);
        swing(LEG_L, LEG_L + 3, LEG_L, 0f, -in);
        swing(LEG_R, LEG_R + 3, LEG_R, 0f, in);
        // the head up again to see, the hands held out
        swing(5, 6, 5, -0.55f * stoop, 0f);
        reach = 0.55f * stoop;
        bow = 0.16f * stoop;
        done(x, y, z, yaw, dt);
    }
}
