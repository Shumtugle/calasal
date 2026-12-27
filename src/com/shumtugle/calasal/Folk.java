package com.shumtugle.calasal;

/**
 * Someone of the town, a meter and three quarters tall, sewn and combed by hand on the same skeleton
 * as the giants: the vet in a white coat, or the one who has been looking for a puppy all night, in
 * a yellow raincoat with the hood up; or anyone else, by a look of their own, all of one piece. Laid out round the rest pose, arms held out, facing -z.
 */
final class Folk extends Figure {
    static final int VET = 0, OWNER = 1, TOWN = 2;
    private static final int SKIN = 0xE3B08C, SKIN2 = 0xF0C6A4, COAT = 0xF5F3EE, TEAL = 0x2E8C86, RAIN = 0xF0B51E, JEANS = 0x3C5878, BOOT = 0xB4382C, HAIR = 0x4A3A33, HAIR2 = 0x6E3F22;
    private final int who;

    /** How one of the many looks: the coat, how low it comes; the legs, the boots, hair, skin; how tall; a hood, a hat, or neither. */
    static final class Look {
        final int coat, legs, boots, hair, skin, head;
        final float low, tall;

        Look(int coat, float low, int legs, int boots, int hair, int skin, int head, float tall) {
            this.coat = coat;
            this.low = low;
            this.legs = legs;
            this.boots = boots;
            this.hair = hair;
            this.skin = skin;
            this.head = head;
            this.tall = tall;
        }
    }

    static final int BARE = 0, HOOD = 1, BERET = 2, BRIM = 3;
    private final Look look;
    // for one of the many: all in one mesh; from which corner on it hangs on which bone
    private Mesh one;
    private int[] since = new int[64];
    private int sinces;
    private Mesh m;
    float x, y, z, yaw, stoop;
    /** Where it stood at first. */
    float x0, z0;
    /** Indoors, not to be seen; how fast it walks, how far through its steps it is; the post that stands where it stands. */
    boolean gone;
    float pace, steps;
    float[] post;
    private float time;
    private static final int LEG_L = 15, LEG_R = 19;

    Folk(Moves moves, int who) { this(moves, who, null); }

    Folk(Moves moves, int who, Look look) {
        super(moves, look != null ? look.tall : who == VET ? 1.0f : 0.95f);
        this.who = who;
        this.look = look;
        every = true;
        legs();
        body();
        arms();
        head();
        sew();
        time = who * 1.7f;
        for (Mesh x : on) if (x != null) x.trim();
    }

    /** Another who looks the same: made once, worn by many. */
    Folk(Folk like) {
        super(like.moves, like.look.tall);
        who = like.who;
        look = like.look;
        every = true;
        cloth = new Cloth(like.cloth);
    }

    private void bone(String name) {
        int b = moves.bone(name);
        if (look != null) {
            if (one == null) one = new Mesh();
            one.thin = THIN;
            since[sinces++] = one.verts;
            since[sinces++] = b;
            m = one;
            return;
        }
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

    /** How finely one of the many is made. */
    private static final float THIN = 0.42f;

    private static float[] at(float... f) { return f; }

    private void legs() {
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.089f;
            String side = s < 0 ? "_l" : "_r";
            bone("foot" + side);
            if (who == OWNER) m.of(Mesh.PLASTER, BOOT, 0.25f, Mesh.PAINT);
            else if (look != null) m.of(Mesh.PLASTER, look.boots, 0.4f, Mesh.DULL);
            else m.of(Mesh.PLASTER, 0xEDEDEA, 0.6f, Mesh.DULL);
            tube(2, 0, 0f, 18, at(-0.165f, 0.035f, x, 0.004f, 0.01f), at(-0.155f, 0.038f, x, 0.024f, 0.034f), at(-0.09f, 0.045f, x, 0.036f, 0.047f), at(0.0f, 0.062f, x, 0.052f, 0.042f), at(0.06f, 0.058f, x, 0.05f, 0.039f), at(0.088f, 0.05f, x, 0.03f, 0.024f), at(0.09f, 0.05f, x, 0.002f, 0.002f));
            m.of(Mesh.PLASTER, who != VET ? 0x2A2422 : TEAL, 0.8f, Mesh.DULL);
            tube(1, 0, 0f, 18, at(0.0f, x, -0.035f, 0.047f, 0.125f), at(0.014f, x, -0.035f, 0.050f, 0.130f), at(0.02f, x, -0.035f, 0.044f, 0.122f));
        }
    }

    /** All that is sewn, in one: the trousers, the coat with its sleeves, what is under the chin. */
    private void sew() {
        m = one != null ? one : new Mesh();
        final int rigid = m.verts;
        boolean vet = who == VET;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.089f;
            m.of(Mesh.PLASTER, vet ? TEAL : look != null ? look.legs : JEANS, 0.95f, Mesh.CLOTH);
            tube(1, 5, 0.022f, 22, at(0.08f, x, 0.022f, 0.052f, 0.058f), at(0.12f, x, 0.018f, 0.056f, 0.062f), at(0.25f, x, 0.015f, 0.056f, 0.063f), at(0.40f, x, 0.008f, 0.057f, 0.063f), at(0.53f, x, -0.002f, 0.059f, 0.064f), at(0.66f, x, -0.003f, 0.066f, 0.072f), at(0.80f, x, 0f, 0.078f, 0.085f), at(0.95f, x, 0.004f, 0.082f, 0.090f), at(1.0f, x, 0.004f, 0.05f, 0.05f));
            if (!vet) {
                m.of(Mesh.PLASTER, look != null ? look.boots : BOOT, 0.25f, Mesh.PAINT);
                tube(1, 0, 0f, 22, at(0.06f, x, 0.022f, 0.052f, 0.056f), at(0.10f, x, 0.022f, 0.059f, 0.066f), at(0.25f, x, 0.016f, 0.066f, 0.074f), at(0.36f, x, 0.012f, 0.072f, 0.078f), at(0.372f, x, 0.012f, 0.073f, 0.079f), at(0.365f, x, 0.012f, 0.060f, 0.064f));
            }
        }
        final int coat = m.verts;
        // the coat: from the hem up, falling free of the waist, closing at the neck
        boolean dry = vet || look != null && look.head != HOOD;
        int c = vet ? COAT : look != null ? look.coat : RAIN, how = dry ? Mesh.CLOTH : Mesh.PAINT;
        float rough = dry ? 0.9f : 0.42f, low = vet ? 0.52f : look != null ? look.low : 0.62f;
        m.of(Mesh.PLASTER, c, rough, how);
        tube(1, 7, vet ? 0.014f : 0.016f, 64, at(low + 0.014f, 0f, 0.002f, 0.232f, 0.182f), at(low, 0f, 0.002f, 0.242f, 0.192f), at(low + 0.10f, 0f, 0.002f, 0.230f, 0.180f), at(0.80f, 0f, 0.004f, 0.212f, 0.162f), at(0.95f, 0f, 0.006f, 0.194f, 0.144f),
                at(1.08f, 0f, 0.006f, 0.180f, 0.131f), at(1.20f, 0f, 0.004f, 0.176f, 0.127f), at(1.31f, 0f, 0.004f, 0.183f, 0.126f), at(1.395f, 0f, 0.008f, 0.190f, 0.113f), at(1.450f, 0f, 0.012f, 0.166f, 0.092f), at(1.488f, 0f, 0.014f, 0.116f, 0.076f), at(1.512f, 0f, 0.014f, 0.078f, 0.068f), at(1.535f, 0f, 0.013f, 0.068f, 0.066f));
        final int sleeves = m.verts;
        for (int s = -1; s <= 1; s += 2) along(s, new float[][]{at(0.085f, 0.038f, 1.425f, 0.052f, 0.050f), at(0.13f, 0.044f, 1.430f, 0.066f, 0.066f), at(0.19f, 0.056f, 1.436f, 0.066f, 0.069f), at(0.28f, 0.065f, 1.440f, 0.060f, 0.064f), at(0.38f, 0.069f, 1.441f, 0.056f, 0.059f), at(0.47f, 0.070f, 1.441f, 0.054f, 0.056f),
                at(0.58f, 0.069f, 1.441f, 0.052f, 0.053f), at(0.69f, 0.066f, 1.441f, 0.052f, 0.051f), at(0.722f, 0.066f, 1.441f, 0.053f, 0.052f), at(0.716f, 0.066f, 1.441f, 0.038f, 0.036f)}, 5, 0.022f);
        final int seam = m.verts;
        // the seam it closes by
        m.of(Mesh.PLASTER, vet ? 0xD9D5CB : look != null ? Town.mix(look.coat, 0x201C1A, 0.35f) : 0xC99410, 0.8f, Mesh.CLOTH);
        int n = 16;
        for (int k = 0; k < n; k++) {
            float y0 = low + (1.40f - low) * k / n, y1 = low + (1.40f - low) * (k + 1) / n;
            m.quad(0.006f, y0, before(y0, low), -0.003f, y0, before(y0, low), -0.003f, y1, before(y1, low), 0.006f, y1, before(y1, low));
        }
        final int throat = m.verts;
        if (!vet && (look == null || look.head == HOOD)) {
            // under the hood, drawn round the neck
            m.of(Mesh.PLASTER, c, rough, how);
            tube(1, 5, 0.02f, 34, at(1.455f, 0f, 0.012f, 0.128f, 0.092f), at(1.485f, 0f, 0.013f, 0.112f, 0.088f), at(1.52f, 0f, 0.014f, 0.092f, 0.087f), at(1.56f, 0f, 0.016f, 0.090f, 0.094f), at(1.60f, 0f, 0.016f, 0.080f, 0.088f));
        } else {
            m.of(Mesh.PLASTER, skin(), 0.62f, Mesh.CLOTH);
            tube(1, 0, 0f, 18, at(1.47f, 0f, 0.012f, 0.056f, 0.056f), at(1.52f, 0f, 0.008f, 0.050f, 0.052f), at(1.60f, 0f, 0.004f, 0.050f, 0.052f));
        }
        final int pelvis = moves.bone("pelvis"), sp1 = moves.bone("spine_01"), sp2 = moves.bone("spine_02"), sp3 = moves.bone("spine_03"), head = moves.bone("Head"), neck = moves.bone("neck_01");
        final int[] cl = {moves.bone("clavicle_l"), moves.bone("clavicle_r")}, up = {moves.bone("upperarm_l"), moves.bone("upperarm_r")}, fore = {moves.bone("lowerarm_l"), moves.bone("lowerarm_r")};
        final int[] th = {moves.bone("thigh_l"), moves.bone("thigh_r")}, ca = {moves.bone("calf_l"), moves.bone("calf_r")}, fo = {moves.bone("foot_l"), moves.bone("foot_r")};
        cloth = new Cloth(m, moves.bone.length, new Cloth.Hang() {
            public void on(int i, float x, float y, float z, float[] w) {
                if (i < rigid) {
                    int k = 0;
                    while (k + 2 < sinces && since[k + 2] <= i) k += 2;
                    w[since[k + 1]] = 1f;
                    return;
                }
                int s = x < 0f ? 0 : 1;
                float ax = Math.abs(x);
                if (i < coat) {
                    // a leg
                    float knee = Noise.step(0.60f, 0.46f, y), hip = Noise.step(0.86f, 0.98f, y), foot = Noise.step(0.13f, 0.07f, y);
                    w[pelvis] = hip;
                    w[ca[s]] = (1f - hip) * knee * (1f - 0.6f * foot);
                    w[fo[s]] = (1f - hip) * knee * 0.6f * foot;
                    w[th[s]] = (1f - hip) * (1f - knee);
                } else if (i >= sleeves && i < seam) {
                    // a sleeve: from the collar bone to the arm, and round the elbow
                    float out = Noise.step(0.095f, 0.225f, ax), bend = Noise.step(0.405f, 0.53f, ax);
                    w[fore[s]] = out * bend;
                    w[up[s]] = out * (1f - bend);
                    w[cl[s]] = (1f - out) * 0.6f;
                    w[sp3] = (1f - out) * 0.4f;
                } else if (i < throat && y < 1.0f) {
                    // the skirts go with the thighs, the lower the more, the middle with both
                    float down = 0.62f * Noise.step(1.0f, 0.68f, y), right = Noise.step(-0.17f, 0.17f, x);
                    w[th[0]] = down * (1f - right);
                    w[th[1]] = down * right;
                    w[pelvis] = 1f - down;
                } else {
                    float to = i < throat ? 0.55f * Noise.step(0.09f, 0.18f, ax) * Noise.step(1.33f, 1.43f, y) : 0f;
                    w[cl[s]] = to;
                    spine(y, w, 1f - to);
                }
            }

            private void spine(float y, float[] w, float all) {
                int[] b = {pelvis, sp1, sp2, sp3, neck, head};
                float[] at = {0.96f, 1.08f, 1.20f, 1.36f, 1.53f, 1.59f};
                int k = 0;
                while (k < 4 && y > at[k + 1]) k++;
                float u = Noise.step(at[k], at[k + 1], y);
                w[b[k]] += all * (1f - u);
                w[b[k + 1]] += all * u;
            }
        });
    }

    /** The sewn part, over the bones. */
    Cloth cloth;

    /** Where the coat's front is at a height. */
    private static float before(float y, float low) {
        float[] h = {low, low + 0.10f, 0.80f, 0.95f, 1.08f, 1.20f, 1.31f, 1.395f, 1.45f}, z = {-0.190f, -0.178f, -0.158f, -0.138f, -0.125f, -0.123f, -0.122f, -0.105f, -0.080f};
        int k = 0;
        while (k < h.length - 2 && y > h[k + 1]) k++;
        float u = Math.max(0f, Math.min(1f, (y - h[k]) / (h[k + 1] - h[k])));
        return z[k] + (z[k + 1] - z[k]) * u - 0.006f;
    }

    /** What is stiff on the chest and the hips: a collar, buttons, pockets, what one listens to hearts with. */
    private void body() {
        boolean vet = who == VET;
        if (look != null) return;
        bone("spine_03");
        if (vet) {
            m.of(Mesh.PLASTER, TEAL, 0.9f, Mesh.CLOTH);
            tri(0f, 1.29f, -0.1315f, 0.050f, 1.475f, -0.088f, -0.050f, 1.475f, -0.088f);
            m.of(Mesh.PLASTER, 0xFFFFFF, 0.9f, Mesh.CLOTH);
            for (int s = -1; s <= 1; s += 2) {
                tri(0f, 1.282f, -0.135f, s * 0.048f, 1.482f, -0.092f, s * 0.090f, 1.395f, -0.122f);
                tri(s * 0.048f, 1.482f, -0.092f, s * 0.094f, 1.460f, -0.092f, s * 0.090f, 1.395f, -0.122f);
            }
            m.of(Mesh.PLASTER, 0x23282B, 0.45f, Mesh.PAINT);
            m.pipe(new float[]{0.062f, 1.30f, -0.139f, 0.0055f, 0.075f, 1.40f, -0.130f, 0.0055f, 0.078f, 1.485f, -0.085f, 0.0055f, 0.074f, 1.530f, 0.0f, 0.0055f, 0.045f, 1.540f, 0.078f, 0.0055f, 0f, 1.538f, 0.090f, 0.0055f,
                    -0.045f, 1.540f, 0.078f, 0.0055f, -0.074f, 1.530f, 0.0f, 0.0055f, -0.078f, 1.485f, -0.085f, 0.0055f, -0.070f, 1.40f, -0.130f, 0.0055f, -0.050f, 1.32f, -0.139f, 0.0055f}, 8);
            m.of(Mesh.PLASTER, 0xC9CED0, 0.25f, Mesh.METAL);
            m.stone(0.062f, 1.285f, -0.140f, 0.017f, 0.017f, 0.007f, 2.4f, 0f, 1, fine(10));
        } else {
            m.of(Mesh.PLASTER, 0xC08E12, 0.4f, Mesh.PAINT);
            for (int k = 0; k < 2; k++) m.stone(0.0015f, 1.30f + 0.09f * k, before(1.30f + 0.09f * k, 0.62f) - 0.002f, 0.010f, 0.010f, 0.005f, 2.4f, 0f, 1, fine(8));
        }
    }

    /** How finely a round thing is made: for one of the many, half as fine. */
    private int fine(int n) { return look != null ? Math.max(4, n * 2 / 5) : n; }

    private int skin() { return look != null ? look.skin : who == VET ? SKIN : SKIN2; }

    private void tri(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz) {
        int a = m.corner(ax, ay, az, 0f, 0.1f, -1f, 0f, 0f), b = m.corner(bx, by, bz, 0.3f * Math.signum(bx), 0.4f, -1f, 0.1f, 0.2f), c = m.corner(cx, cy, cz, 0.3f * Math.signum(cx), 0.4f, -1f, 0.2f, 0.2f);
        m.tri(a, b, c);
        m.tri(a, c, b);
    }

    private void arms() {
        for (int s = -1; s <= 1; s += 2) {
            bone(s < 0 ? "hand_l" : "hand_r");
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
        tube(0, folds, deep, 24, o);
    }

    private void head() {
        bone("Head");
        m.of(Mesh.PLASTER, skin(), 0.60f, Mesh.CLOTH);
        tube(1, 0, 0f, 40, at(1.540f, 0f, -0.050f, 0.012f, 0.020f), at(1.548f, 0f, -0.050f, 0.030f, 0.040f), at(1.575f, 0f, -0.036f, 0.050f, 0.062f), at(1.61f, 0f, -0.022f, 0.064f, 0.080f), at(1.66f, 0f, -0.013f, 0.072f, 0.092f), at(1.71f, 0f, -0.009f, 0.075f, 0.096f), at(1.76f, 0f, -0.004f, 0.062f, 0.080f), at(1.785f, 0f, 0f, 0.03f, 0.04f), at(1.79f, 0f, 0f, 0.002f, 0.002f));
        // nose, ears, lips
        m.stone(0f, 1.653f, -0.108f, 0.0115f, 0.020f, 0.016f, 2.0f, 0f, 1, fine(10));
        m.stone(0f, 1.641f, -0.115f, 0.0135f, 0.0095f, 0.011f, 2.0f, 0f, 1, fine(10));
        for (int s = -1; s <= 1; s += 2) m.stone(s * 0.075f, 1.655f, -0.004f, 0.007f, 0.027f, 0.017f, 2.2f, 0f, 1, fine(10));
        m.of(Mesh.PLASTER, Town.mix(skin(), 0xA8403A, 0.55f), 0.5f, Mesh.CLOTH);
        m.stone(0f, 1.6085f, -0.0985f, 0.021f, 0.0036f, 0.007f, 2.0f, 0f, 1, fine(8));
        m.stone(0f, 1.6015f, -0.0965f, 0.017f, 0.0044f, 0.007f, 2.0f, 0f, 1, fine(8));
        int hair = look != null ? look.hair : who == VET ? HAIR : HAIR2;
        for (int s = -1; s <= 1; s += 2) {
            // an eye: the white, the dark of it, a lid over; a brow
            float x = s * 0.0295f, y = 1.678f;
            m.of(Mesh.PLASTER, 0xF2EEE8, 0.25f, Mesh.PAINT);
            m.stone(x, y, -0.0915f, 0.0125f, 0.0068f, 0.0085f, 2f, 0f, 1, fine(10));
            m.of(Mesh.PLASTER, who == VET ? 0x3A2A1E : 0x2E4A3A, 0.12f, Mesh.PAINT);
            m.stone(x, y, -0.0965f, 0.0060f, 0.0064f, 0.0050f, 2f, 0f, 1, fine(10));
            m.of(Mesh.PLASTER, Town.mix(skin(), 0x7A4A38, 0.35f), 0.6f, Mesh.CLOTH);
            m.stone(x, y + 0.0085f, -0.0935f, 0.0145f, 0.0038f, 0.0095f, 2f, 0f, 1, fine(8));
            m.of(Mesh.PLASTER, hair, 0.8f, Mesh.CLOTH);
            m.pipe(new float[]{s * 0.0125f, y + 0.0215f, -0.1005f, 0.0022f, s * 0.028f, y + 0.0262f, -0.0985f, 0.0032f, s * 0.045f, y + 0.0205f, -0.0885f, 0.0014f}, 6);
        }
        if (who == VET) {
            // combed back, a knot behind; spectacles
            m.of(Mesh.PLASTER, hair, 0.42f, Mesh.PAINT);
            tube(1, 26, 0.012f, 78, at(1.600f, 0f, 0.052f, 0.052f, 0.040f), at(1.635f, 0f, 0.034f, 0.073f, 0.068f), at(1.68f, 0f, 0.024f, 0.081f, 0.084f), at(1.725f, 0f, 0.010f, 0.0815f, 0.100f), at(1.765f, 0f, 0.0f, 0.070f, 0.092f), at(1.798f, 0f, 0.004f, 0.040f, 0.055f), at(1.803f, 0f, 0.004f, 0.002f, 0.002f));
            m.stone(0f, 1.705f, 0.122f, 0.042f, 0.040f, 0.034f, 2.1f, 0.07f, 3, fine(14));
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
        if (look != null && look.head != HOOD) {
            m.of(Mesh.PLASTER, hair, 0.55f, Mesh.PAINT);
            tube(1, 0, 0f, 40, at(1.590f, 0f, 0.050f, 0.056f, 0.040f), at(1.635f, 0f, 0.034f, 0.075f, 0.068f), at(1.68f, 0f, 0.024f, 0.083f, 0.084f), at(1.725f, 0f, 0.010f, 0.0835f, 0.100f), at(1.765f, 0f, 0.0f, 0.072f, 0.092f), at(1.798f, 0f, 0.004f, 0.040f, 0.055f), at(1.803f, 0f, 0.004f, 0.002f, 0.002f));
            if (look.head == BERET) {
                m.of(Mesh.PLASTER, ((look.coat >> 16) & 255) > 140 ? 0x2F3A4A : 0xB4382C, 0.95f, Mesh.CLOTH);
                tube(1, 0, 0f, 40, at(1.735f, 0f, 0.0f, 0.086f, 0.102f), at(1.755f, 0.012f, 0.012f, 0.128f, 0.132f), at(1.785f, 0.018f, 0.018f, 0.124f, 0.126f), at(1.806f, 0.016f, 0.016f, 0.05f, 0.05f), at(1.810f, 0.016f, 0.016f, 0.002f, 0.002f));
            } else if (look.head == BRIM) {
                m.of(Mesh.PLASTER, Town.mix(look.coat, 0x2A2420, 0.45f), 0.95f, Mesh.CLOTH);
                tube(1, 0, 0f, 40, at(1.722f, 0f, 0.004f, 0.150f, 0.172f), at(1.730f, 0f, 0.004f, 0.153f, 0.175f), at(1.738f, 0f, 0.004f, 0.092f, 0.108f), at(1.79f, 0f, 0.004f, 0.086f, 0.102f), at(1.835f, 0f, 0.004f, 0.078f, 0.094f), at(1.846f, 0f, 0.004f, 0.03f, 0.04f), at(1.847f, 0f, 0.004f, 0.002f, 0.002f));
            }
            return;
        }
        // hair wet on the forehead, a lock down either cheek; the hood
        m.of(Mesh.PLASTER, hair, 0.35f, Mesh.PAINT);
        m.stone(0f, 1.755f, -0.052f, 0.070f, 0.034f, 0.056f, 2.1f, 0.05f, 5, fine(14));
        for (int s = -1; s <= 1; s += 2) {
            m.pipe(new float[]{s * 0.022f, 1.772f, -0.092f, 0.013f, s * 0.052f, 1.735f, -0.088f, 0.015f, s * 0.069f, 1.68f, -0.066f, 0.013f, s * 0.070f, 1.615f, -0.058f, 0.010f, s * 0.064f, 1.565f, -0.062f, 0.003f}, 8);
        }
        m.of(Mesh.PLASTER, look != null ? look.coat : RAIN, 0.35f, Mesh.PAINT);
        tube(2, 0, 0f, 40, at(-0.085f, 1.665f, 0f, 0.118f, 0.082f), at(-0.105f, 1.668f, 0f, 0.130f, 0.092f), at(-0.112f, 1.670f, 0f, 0.140f, 0.099f), at(-0.09f, 1.672f, 0f, 0.146f, 0.106f), at(-0.02f, 1.678f, 0f, 0.150f, 0.114f), at(0.05f, 1.675f, 0f, 0.142f, 0.112f), at(0.11f, 1.660f, 0f, 0.105f, 0.088f), at(0.14f, 1.645f, 0f, 0.05f, 0.045f), at(0.145f, 1.645f, 0f, 0.002f, 0.002f));
    }

    // ---- standing there ----

    /** Where it stands and whom it looks at; time goes on by so much. Down on its heels as far as it stoops. */
    void live(float dt, float toX, float toZ) {
        float want = (float) Math.atan2(toX - x, -(toZ - z));
        yaw += (float) Math.IEEEremainder(want - yaw, 2 * Math.PI) * Math.min(1f, dt * 2.6f);
        pace += (0f - pace) * Math.min(1f, dt * 6f);
        pose(dt);
    }

    /** A step on toward a place at so many meters a second. True, it is there. */
    boolean walk(float dt, float toX, float toZ, float fast) {
        float dx = toX - x, dz = toZ - z, d = (float) Math.sqrt(dx * dx + dz * dz);
        pace += (fast - pace) * Math.min(1f, dt * 5f);
        stoop += (0f - stoop) * Math.min(1f, dt * 4f);
        if (d > 0.02f) yaw += (float) Math.IEEEremainder((float) Math.atan2(dx, -dz) - yaw, 2 * Math.PI) * Math.min(1f, dt * 6f);
        float go = Math.min(d, pace * (1f - 0.8f * stoop) * dt);
        x += dx / Math.max(d, 1e-4f) * go;
        z += dz / Math.max(d, 1e-4f) * go;
        steps += go / 1.32f;
        pose(dt);
        return d < 0.1f;
    }

    /** How far the right arm is up, holding something over the head; or waving. */
    float holds, waves;
    private static final int ARM = 12;
    /** Not seen, or far off: the time goes on, the pose waits. */
    boolean slack;
    /** Laid out anew since it was last handed on. */
    boolean fresh;

    /** Where the right hand holds, into o. */
    void hand(float[] o) {
        float[] m = put[14];
        float x = 0.80f, y = 1.425f, z = 0.055f;
        for (int i = 0; i < 3; i++) o[i] = m[i] * x + m[4 + i] * y + m[8 + i] * z + m[12 + i];
    }

    private void pose(float dt) {
        time += dt;
        if (slack) return;
        fresh = true;
        int idle = moves.motion("idle"), walk = moves.motion("walk");
        stand(idle, time * 0.9f, moves.motion("crouch"), time * 0.6f, stoop);
        float on = Math.min(1f, pace / 0.9f) * (1f - stoop);
        over(walk, steps * moves.length(walk), on);
        // the feet closer together than a giant's
        float in = 0.17f * (1f - stoop) * (1f - on);
        swing(LEG_L, LEG_L + 3, LEG_L, 0f, -in);
        swing(LEG_R, LEG_R + 3, LEG_R, 0f, in);
        if (holds > 0f) {
            // an umbrella over the head, in the right hand
            swing(ARM + 1, ARM + 2, ARM + 1, -1.55f * holds, 0f);
            swing(ARM, ARM + 2, ARM, -0.42f * holds, 0.10f * holds);
        }
        if (waves > 0f) {
            swing(ARM, ARM + 2, ARM, 0f, 2.35f * waves);
            swing(ARM + 1, ARM + 2, ARM + 1, 0f, waves * (0.25f + 0.35f * M4.sin(time * 9f)));
        }
        // the head up again to see, the hands held out
        swing(5, 6, 5, -0.55f * stoop, 0f);
        reach = 0.55f * stoop;
        bow = 0.16f * stoop;
        done(x, y, z, yaw, dt);
        cloth.lay(put);
    }
}
