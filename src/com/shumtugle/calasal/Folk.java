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

    /**
     * How one of the many looks: how tall, how broad in the shoulders, how much belly, how stout the
     * limbs; the face; what is worn, and what is carried. All that is not said stays plain.
     */
    static final class Look {
        final float tall, broad, belly, stout;
        int skin = 0xE0AC86, hair = 0x2E2118, style = SHORT, beard = -1;
        /** The breadth of the face; how old, 0 to 1; how big a nose. */
        float face = 1f, age = 0.3f, nose = 1f;
        /** The jacket or the coat, how low it comes, how far it stands open; what is under it; its collar. */
        int coat = -1, shirt = 0x2B2A2A;
        float low = 0.90f, gap = 0f;
        boolean rolled, wet, hood;
        int legs = 0x2B2D33, boots = 0x3A2A20, belt = 0x2A1C14, vest = -1, scarf = -1;
        /** How wide the trousers fall; whether there are pockets on them; how high the boots are. */
        float wide = 1f, high = 0.17f;
        boolean pockets;
        int thing = NONE, colour;

        Look(float tall, float broad, float belly, float stout) {
            this.tall = tall;
            this.broad = broad;
            this.belly = belly;
            this.stout = stout;
        }

        Look face(int skin, int hair, int style, float face, float age, float nose) {
            this.skin = skin;
            this.hair = hair;
            this.style = style;
            this.face = face;
            this.age = age;
            this.nose = nose;
            return this;
        }

        Look coat(int coat, float low, float gap, boolean rolled) {
            this.coat = coat;
            this.low = low;
            this.gap = gap;
            this.rolled = rolled;
            return this;
        }

        Look legs(int shirt, int legs, float wide, boolean pockets, int boots, float high) {
            this.shirt = shirt;
            this.legs = legs;
            this.wide = wide;
            this.pockets = pockets;
            this.boots = boots;
            this.high = high;
            return this;
        }

        Look with(int thing, int colour) {
            this.thing = thing;
            this.colour = colour;
            return this;
        }

        Look beard() { beard = hair; return this; }
        Look vest(int c) { vest = c; return this; }
        Look scarf(int c) { scarf = c; return this; }
        Look wet(boolean hood) { wet = true; this.hood = hood; return this; }

        /** The shirt's sleeves are rolled up, and no jacket over it. */
        boolean bare() { return coat < 0; }
    }

    static final int SHORT = 0, CURLY = 1, BOB = 2, SHAVED = 3, BUN = 4, WAVY = 5;
    static final int NONE = 0, GLOVES = 1, HELMET = 2, RADIO = 3, PAPER = 4, SATCHEL = 5;
    final Look look;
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

    /** Sitting at the wheel of a car, its hips there: all of one piece, still. */
    Mesh seated(float[] at) {
        Folk f = new Folk(this);
        Duty.sit(moves, 0f, 0f, 0f, 0f, f.q, f.p);
        f.set(at[0], at[1], at[2], 0f);
        f.cloth.lay(f.put);
        return cloth.mesh.as(f.cloth.now);
    }

    /** The same from afar: a head, a trunk. */
    Mesh speck(float[] at) {
        Mesh o = new Mesh();
        float k = look.tall;
        o.of(Mesh.PLASTER, look.vest >= 0 ? look.vest : look.coat >= 0 ? look.coat : look.shirt, 0.9f, Mesh.CLOTH);
        o.stone(at[0], at[1] + 0.27f * k, at[2] + 0.04f, 0.22f * look.broad, 0.30f * k, 0.13f, 3f, 0f, 1, 6);
        o.of(Mesh.PLASTER, look.skin, 0.7f, Mesh.CLOTH);
        o.stone(at[0], at[1] + 0.70f * k, at[2] - 0.01f, 0.078f, 0.115f, 0.09f, 2f, 0f, 1, 5);
        o.of(Mesh.PLASTER, look.hair, 0.8f, Mesh.CLOTH);
        o.stone(at[0], at[1] + 0.745f * k, at[2] + 0.015f, 0.086f, 0.085f, 0.095f, 2f, 0f, 1, 5);
        return o.trim();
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
        final float gap = this.gap;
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
                double g = gap * (1.15f - 0.55f * w), e = gap == 0f ? -2 * Math.PI * u : gap > 0f ? -Math.PI / 2 - g / 2 - (2 * Math.PI - g) * u : Math.PI / 2 + g / 2 - (2 * Math.PI + g) * u;
                float f = folds == 0 ? 1f : 1f + deep * (float) (Math.cos(folds * e + 2 * w) + 0.4 * Math.cos(folds * 0.5 * e + 5 * w + 1)) * (0.35f + 0.65f * w);
                float p1 = r[1] + Math.max(r[3], 0.0005f) * f * (float) Math.cos(e), p2 = r[2] + Math.max(r[4], 0.0005f) * f * (float) Math.sin(e);
                if (axis == 1) { o[0] = p1; o[1] = r[0]; o[2] = p2; }
                else if (axis == 0) { o[0] = r[0]; o[1] = p2; o[2] = p1; }
                else { o[0] = p2; o[1] = p1; o[2] = r[0]; }
            }
        }, around, Math.max(8, (n - 1) * 5), 0.6f, 0.6f);
    }

    /** How far a skin along y stands open before (under 0: behind), radians. */
    private float gap;

    /** How finely one of the many is made. */
    private static final float THIN = 0.42f;

    private static float[] at(float... f) { return f; }

    private void legs() {
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.089f;
            String side = s < 0 ? "_l" : "_r";
            bone("foot" + side);
            if (who == OWNER) m.of(Mesh.PLASTER, BOOT, 0.25f, Mesh.PAINT);
            else if (look != null) m.of(Mesh.PLASTER, look.boots, 0.45f, Mesh.DULL);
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
        if (look != null) trousers();
        else for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.089f;
            m.of(Mesh.PLASTER, vet ? TEAL : JEANS, 0.95f, Mesh.CLOTH);
            tube(1, 5, 0.022f, 22, at(0.08f, x, 0.022f, 0.052f, 0.058f), at(0.12f, x, 0.018f, 0.056f, 0.062f), at(0.25f, x, 0.015f, 0.056f, 0.063f), at(0.40f, x, 0.008f, 0.057f, 0.063f), at(0.53f, x, -0.002f, 0.059f, 0.064f), at(0.66f, x, -0.003f, 0.066f, 0.072f), at(0.80f, x, 0f, 0.078f, 0.085f), at(0.95f, x, 0.004f, 0.082f, 0.090f), at(1.0f, x, 0.004f, 0.05f, 0.05f));
            if (!vet) {
                m.of(Mesh.PLASTER, BOOT, 0.25f, Mesh.PAINT);
                tube(1, 0, 0f, 22, at(0.06f, x, 0.022f, 0.052f, 0.056f), at(0.10f, x, 0.022f, 0.059f, 0.066f), at(0.25f, x, 0.016f, 0.066f, 0.074f), at(0.36f, x, 0.012f, 0.072f, 0.078f), at(0.372f, x, 0.012f, 0.073f, 0.079f), at(0.365f, x, 0.012f, 0.060f, 0.064f));
            }
        }
        final int coat = m.verts;
        if (look != null) clothes();
        boolean dry = vet;
        int c = vet ? COAT : RAIN, how = dry ? Mesh.CLOTH : Mesh.PAINT;
        float rough = dry ? 0.9f : 0.42f, low = vet ? 0.52f : 0.62f;
        m.of(Mesh.PLASTER, c, rough, how);
        // the coat: from the hem up, falling free of the waist, closing at the neck
        if (look == null) tube(1, 7, vet ? 0.014f : 0.016f, 64, at(low + 0.014f, 0f, 0.002f, 0.232f, 0.182f), at(low, 0f, 0.002f, 0.242f, 0.192f), at(low + 0.10f, 0f, 0.002f, 0.230f, 0.180f), at(0.80f, 0f, 0.004f, 0.212f, 0.162f), at(0.95f, 0f, 0.006f, 0.194f, 0.144f),
                at(1.08f, 0f, 0.006f, 0.180f, 0.131f), at(1.20f, 0f, 0.004f, 0.176f, 0.127f), at(1.31f, 0f, 0.004f, 0.183f, 0.126f), at(1.395f, 0f, 0.008f, 0.190f, 0.113f), at(1.450f, 0f, 0.012f, 0.166f, 0.092f), at(1.488f, 0f, 0.014f, 0.116f, 0.076f), at(1.512f, 0f, 0.014f, 0.078f, 0.068f), at(1.535f, 0f, 0.013f, 0.068f, 0.066f));
        final int sleeves = m.verts;
        if (look != null) sleeves();
        else for (int s = -1; s <= 1; s += 2) along(s, new float[][]{at(0.085f, 0.038f, 1.425f, 0.052f, 0.050f), at(0.13f, 0.044f, 1.430f, 0.066f, 0.066f), at(0.19f, 0.056f, 1.436f, 0.066f, 0.069f), at(0.28f, 0.065f, 1.440f, 0.060f, 0.064f), at(0.38f, 0.069f, 1.441f, 0.056f, 0.059f), at(0.47f, 0.070f, 1.441f, 0.054f, 0.056f),
                at(0.58f, 0.069f, 1.441f, 0.052f, 0.053f), at(0.69f, 0.066f, 1.441f, 0.052f, 0.051f), at(0.722f, 0.066f, 1.441f, 0.053f, 0.052f), at(0.716f, 0.066f, 1.441f, 0.038f, 0.036f)}, 5, 0.022f);
        final int seam = m.verts;
        if (look != null) across();
        else {
        // the seam it closes by
        m.of(Mesh.PLASTER, vet ? 0xD9D5CB : 0xC99410, 0.8f, Mesh.CLOTH);
        int n = 16;
        for (int k = 0; k < n; k++) {
            float y0 = low + (1.40f - low) * k / n, y1 = low + (1.40f - low) * (k + 1) / n;
            m.quad(0.006f, y0, before(y0, low), -0.003f, y0, before(y0, low), -0.003f, y1, before(y1, low), 0.006f, y1, before(y1, low));
        }
        }
        final int throat = m.verts;
        if (look != null) neck();
        else if (!vet) {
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

    // ---- one of the many: a build of its own, and what is worn over it ----

    private static final float[] UP = {0.80f, 0.90f, 0.98f, 1.08f, 1.20f, 1.31f, 1.395f, 1.45f, 1.488f, 1.512f, 1.535f}, SIDE = {0.168f, 0.172f, 0.165f, 0.158f, 0.165f, 0.179f, 0.190f, 0.168f, 0.116f, 0.078f, 0.063f},
            FORE = {0.120f, 0.124f, 0.116f, 0.111f, 0.116f, 0.120f, 0.110f, 0.092f, 0.076f, 0.068f, 0.060f}, MID = {0.008f, 0.008f, 0.005f, 0.003f, 0.003f, 0.004f, 0.008f, 0.012f, 0.014f, 0.014f, 0.013f};

    /** The body at a height, as a ring, so much larger all round. */
    private float[] girth(float y, float more) {
        int k = 0;
        while (k < UP.length - 2 && y > UP[k + 1]) k++;
        float u = Math.max(0f, Math.min(1f, (y - UP[k]) / (UP[k + 1] - UP[k])));
        float hx = SIDE[k] + (SIDE[k + 1] - SIDE[k]) * u, hz = FORE[k] + (FORE[k + 1] - FORE[k]) * u, c = MID[k] + (MID[k + 1] - MID[k]) * u;
        float top = Noise.step(1.52f, 1.42f, y), s = 1f + (look.stout - 1f) * 0.8f * Noise.step(1.42f, 1.25f, y), a = (y - 1.07f) / 0.15f, g = look.belly * (float) Math.exp(-a * a);
        hx *= s * (1f + (look.broad - 1f) * Noise.step(1.05f, 1.34f, y) * top);
        hz *= s * (1f + (look.broad - 1f) * 0.7f * Noise.step(1.05f, 1.34f, y) * top);
        // below the hips a coat falls outward
        float down = Math.max(0f, 0.86f - y);
        return at(y, 0f, c - 0.062f * g, hx + 0.036f * g + more + 0.13f * down, hz + 0.070f * g + more + 0.12f * down);
    }

    private float front(float y, float more) {
        float[] r = girth(y, more);
        return r[2] - r[4];
    }

    private void trousers() {
        float st = look.stout;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.089f, w = look.wide, hem = w > 1.25f ? 0.15f : look.high > 0.25f ? look.high - 0.05f : 0.055f;
            m.of(Mesh.PLASTER, look.legs, 0.95f, Mesh.CLOTH);
            float[][] l = {at(hem + 0.012f, x, 0.022f, 0.046f * w, 0.052f * w), at(hem, x, 0.020f, 0.060f * w, 0.066f * w), at(hem + 0.06f, x, 0.018f, 0.062f * w, 0.068f * w), at(Math.max(0.28f, hem + 0.09f), x, 0.015f, 0.061f * w, 0.068f * w), at(0.44f, x, 0.008f, 0.062f * w, 0.069f * w), at(0.53f, x, -0.004f, 0.064f, 0.070f),
                    at(0.66f, x, -0.003f, 0.072f, 0.078f), at(0.80f, x, 0.002f, 0.083f, 0.092f), at(0.92f, x, 0.006f, 0.086f, 0.100f), at(0.98f, x, 0.006f, 0.05f, 0.05f)};
            for (int i = 0; i < l.length; i++) {
                l[i][3] *= i < 4 ? 1f + (st - 1f) * 0.5f : st;
                l[i][4] *= i < 4 ? 1f + (st - 1f) * 0.5f : st;
            }
            tube(1, 5, 0.03f, 22, l);
            if (look.pockets) for (int k = 0; k < 2; k++) {
                m.of(Mesh.PLASTER, Town.mix(look.legs, 0x0A0A0A, 0.22f + 0.2f * k), 0.95f, Mesh.CLOTH);
                m.stone(s * (0.089f + 0.066f * st), 0.60f + 0.066f * k, 0.006f, 0.022f, k == 0 ? 0.080f : 0.022f, 0.056f, 5f, 0f, 1, 5);
            }
            m.of(Mesh.PLASTER, look.boots, 0.42f, look.high > 0.25f ? Mesh.PAINT : Mesh.DULL);
            float h = look.high, wide = h > 0.25f ? 0.016f : 0f;
            tube(1, 0, 0f, 22, at(0.05f, x, 0.022f, 0.050f, 0.056f), at(0.10f, x, 0.022f, 0.050f + wide * 0.5f, 0.058f + wide * 0.5f), at(h * 0.8f, x, 0.018f, 0.050f + wide, 0.057f + wide), at(h, x, 0.016f, 0.052f + wide, 0.058f + wide), at(h - 0.006f, x, 0.016f, 0.040f, 0.044f));
        }
    }

    /** Rings of the body from one height to another, so much larger; the first drawn in a little, as a hem is. */
    private float[][] rings(float from, float to, float more, float hem) {
        float[] y = {from + 0.012f, from, from + (Math.max(from + 0.03f, 0.98f) - from) * 0.5f, 0.98f, 1.08f, 1.20f, 1.31f, 1.395f, 1.45f, 1.488f, 1.512f, 1.535f};
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        for (int i = 0; i < y.length; i++) {
            if (i > 1 && (y[i] <= from + 0.02f || y[i] > to)) continue;
            float[] r = girth(y[i], more + (i == 1 ? hem : i == 0 ? hem - 0.010f : 0f));
            l.add(r);
        }
        return l.toArray(new float[0][]);
    }

    private void clothes() {
        // the hips
        m.of(Mesh.PLASTER, look.legs, 0.95f, Mesh.CLOTH);
        tube(1, 0, 0f, 40, scaled(girth(0.81f, 0f), 0.72f), girth(0.86f, 0.004f), girth(0.92f, 0.004f), girth(0.985f, 0.002f));
        // the shirt, tucked in; a belt over that
        m.of(Mesh.PLASTER, look.shirt, 0.9f, Mesh.CLOTH);
        // under a closed coat there is no need of all of it
        tube(1, 6, 0.010f, 40, rings(look.coat >= 0 && look.gap == 0f ? 1.36f : 0.975f, look.coat >= 0 || look.vest >= 0 ? 1.50f : 1.515f, 0.004f, 0.002f));
        if (look.belt >= 0) {
            m.of(Mesh.PLASTER, look.belt, 0.5f, Mesh.PAINT);
            tube(1, 0, 0f, 48, girth(0.958f, 0.004f), girth(0.960f, 0.010f), girth(0.978f, 0.011f), girth(0.996f, 0.010f), girth(0.998f, 0.004f));
        }
        if (look.coat >= 0) {
            float more = look.wet ? 0.026f : 0.020f;
            m.of(Mesh.PLASTER, look.coat, look.wet ? 0.40f : 0.85f, look.wet ? Mesh.PAINT : Mesh.CLOTH);
            gap = look.gap;
            tube(1, 7, look.low < 0.7f ? 0.020f : 0.014f, 52, rings(look.low, 1.50f, more, look.low < 0.7f ? 0.012f : -0.002f));
            gap = 0f;
        }
        if (look.vest >= 0) {
            m.of(Mesh.PLASTER, look.vest, 0.7f, Mesh.CLOTH);
            gap = 0.24f;
            tube(1, 0, 0f, 48, rings(0.90f, 1.46f, 0.018f, 0.004f));
            m.of(Mesh.PLASTER, 0xC9CCC8, 0.35f, Mesh.PAINT);
            for (int k = 0; k < 2; k++) {
                float y = 1.03f + 0.17f * k;
                tube(1, 0, 0f, 48, girth(y - 0.025f, 0.019f), girth(y - 0.024f, 0.022f), girth(y, 0.022f), girth(y + 0.024f, 0.022f), girth(y + 0.025f, 0.019f));
            }
            gap = 0f;
        }
    }

    private static float[] scaled(float[] r, float k) {
        r[3] *= k;
        r[4] *= k;
        return r;
    }

    private void sleeves() {
        int c = look.bare() ? look.shirt : look.coat;
        float more = look.bare() ? 0f : 0.006f, st = 0.5f + 0.5f * look.stout, b = 1f + (look.broad - 1f) * 0.6f;
        float[][] l = {at(0.085f, 0.038f, 1.425f, 0.052f, 0.050f), at(0.13f, 0.044f, 1.421f, 0.062f, 0.058f), at(0.19f, 0.056f, 1.427f, 0.064f, 0.062f), at(0.28f, 0.065f, 1.437f, 0.059f, 0.061f), at(0.38f, 0.069f, 1.441f, 0.055f, 0.058f), at(0.47f, 0.070f, 1.441f, 0.052f, 0.054f),
                at(0.58f, 0.069f, 1.441f, 0.049f, 0.050f), at(0.69f, 0.066f, 1.441f, 0.043f, 0.042f), at(0.722f, 0.066f, 1.441f, 0.043f, 0.041f), at(0.716f, 0.066f, 1.441f, 0.032f, 0.030f)};
        for (int i = 0; i < l.length; i++) {
            l[i][3] = l[i][3] * b * st + more;
            l[i][4] = l[i][4] * b * st + more;
        }
        if (look.rolled) {
            float[] a = l[4], e = l[5];
            l = new float[][]{l[0], l[1], l[2], l[3], a, at(0.455f, 0.070f, 1.441f, e[3], e[4]), at(0.460f, 0.070f, 1.441f, e[3] + 0.007f, e[4] + 0.007f), at(0.505f, 0.070f, 1.441f, e[3] + 0.007f, e[4] + 0.007f), at(0.510f, 0.070f, 1.441f, 0.040f, 0.040f)};
        }
        m.of(Mesh.PLASTER, c, look.wet ? 0.40f : 0.9f, look.wet ? Mesh.PAINT : Mesh.CLOTH);
        for (int s = -1; s <= 1; s += 2) along(s, l, 5, 0.026f);
        if (!look.rolled) return;
        m.of(Mesh.PLASTER, look.skin, 0.62f, Mesh.CLOTH);
        for (int s = -1; s <= 1; s += 2) along(s, new float[][]{at(0.46f, 0.070f, 1.441f, 0.041f * st, 0.042f * st), at(0.54f, 0.069f, 1.441f, 0.043f * st, 0.043f * st), at(0.63f, 0.067f, 1.441f, 0.034f * st, 0.032f * st), at(0.71f, 0.066f, 1.441f, 0.027f * st, 0.022f * st)}, 0, 0f);
    }

    /** What lies on the chest: where a coat closes; a strap from the shoulder to the hip. */
    private void across() {
        if (look.coat >= 0 && look.gap == 0f) {
            m.of(Mesh.PLASTER, Town.mix(look.coat, 0x201C1A, 0.40f), 0.8f, Mesh.CLOTH);
            for (int k = 0; k < 16; k++) {
                float y0 = look.low + (1.40f - look.low) * k / 16f, y1 = look.low + (1.40f - look.low) * (k + 1) / 16f, z0 = front(y0, 0.031f), z1 = front(y1, 0.031f);
                m.quad(0.006f, y0, z0, -0.004f, y0, z0, -0.004f, y1, z1, 0.006f, y1, z1);
            }
        }
        if (look.thing == SATCHEL) {
            m.of(Mesh.PLASTER, look.colour, 0.6f, Mesh.PAINT);
            float[] a = new float[11 * 4];
            for (int k = 0; k <= 10; k++) {
                // from behind the left shoulder over it, down across the chest to the right hip
                float u = Math.max(0f, (k - 2) / 8f), y = k == 0 ? 1.36f : k == 1 ? 1.490f : 1.455f - 0.47f * u, x = k < 2 ? -0.130f : -0.120f + 0.32f * u;
                float[] g = girth(y, 0.032f);
                float t = Math.min(0.97f, Math.abs(x) / g[3]);
                a[k * 4] = x;
                a[k * 4 + 1] = y;
                a[k * 4 + 2] = k == 0 ? 0.115f : k == 1 ? 0.015f : g[2] - g[4] * (float) Math.sqrt(1f - t * t);
                a[k * 4 + 3] = 0.011f;
            }
            m.pipe(a, 6);
        }
    }

    /** The throat, a collar round it; a hood drawn up; a scarf. */
    private void neck() {
        if (look.hood) {
            m.of(Mesh.PLASTER, look.coat, 0.42f, Mesh.PAINT);
            tube(1, 5, 0.02f, 34, at(1.455f, 0f, 0.012f, 0.128f, 0.092f), at(1.485f, 0f, 0.013f, 0.112f, 0.088f), at(1.52f, 0f, 0.014f, 0.092f, 0.087f), at(1.56f, 0f, 0.016f, 0.090f, 0.094f), at(1.60f, 0f, 0.016f, 0.080f, 0.088f));
            return;
        }
        float st = 0.6f + 0.4f * look.stout + 0.35f * (look.broad - 1f);
        m.of(Mesh.PLASTER, look.skin, 0.62f, Mesh.CLOTH);
        tube(1, 0, 0f, 18, at(1.465f, 0f, 0.012f, 0.062f * st, 0.060f * st), at(1.52f, 0f, 0.006f, 0.052f * st, 0.054f * st), at(1.60f, 0f, 0.002f, 0.050f * st, 0.054f * st));
        if (look.scarf >= 0) {
            m.of(Mesh.PLASTER, look.scarf, 0.95f, Mesh.CLOTH);
            tube(1, 6, 0.07f, 40, at(1.440f, 0f, 0.004f, 0.098f, 0.084f), at(1.452f, 0f, 0.004f, 0.112f, 0.100f), at(1.485f, 0f, 0.004f, 0.108f, 0.098f), at(1.510f, 0f, 0.006f, 0.088f, 0.082f), at(1.515f, 0f, 0.006f, 0.070f, 0.066f));
            m.of(Mesh.PLASTER, Town.mix(look.scarf, 0xE8DCC0, 0.45f), 0.95f, Mesh.CLOTH);
            tube(1, 6, 0.07f, 40, at(1.500f, 0f, 0.006f, 0.080f, 0.076f), at(1.512f, 0f, 0.006f, 0.092f, 0.086f), at(1.535f, 0f, 0.006f, 0.086f, 0.082f), at(1.548f, 0f, 0.006f, 0.068f, 0.066f));
            return;
        }
        if (look.coat < 0 && look.vest < 0) return;
        int c = look.coat < 0 ? look.shirt : look.coat;
        m.of(Mesh.PLASTER, Town.mix(c, 0x14100E, 0.22f), look.wet ? 0.40f : 0.85f, look.wet ? Mesh.PAINT : Mesh.CLOTH);
        gap = 0.9f;
        tube(1, 0, 0f, 34, at(1.446f, 0f, 0.012f, 0.160f, 0.112f), at(1.476f, 0f, 0.013f, 0.146f, 0.108f), at(1.508f, 0f, 0.016f, 0.092f, 0.086f), at(1.542f, 0f, 0.020f, 0.080f, 0.080f), at(1.540f, 0f, 0.020f, 0.070f, 0.070f));
        gap = 0f;
    }

    /** What is stiff: a buckle, a radio at the belt, a bag at the hip; what is in the left hand. */
    private void things() {
        bone("pelvis");
        if (look.belt >= 0 && (look.coat < 0 || look.gap > 0f)) {
            m.of(Mesh.PLASTER, 0x9C8A58, 0.3f, Mesh.METAL);
            m.stone(0f, 0.978f, front(0.978f, 0.014f), 0.022f, 0.017f, 0.006f, 5f, 0f, 1, 4);
        }
        if (look.thing == RADIO) {
            float[] g = girth(0.97f, 0.03f);
            m.of(Mesh.PLASTER, 0x17181A, 0.5f, Mesh.PAINT);
            m.stone(-g[3] * 0.80f, 0.985f, -g[4] * 0.62f, 0.028f, 0.060f, 0.020f, 5f, 0f, 1, 4);
            m.pipe(new float[]{-g[3] * 0.80f, 1.03f, -g[4] * 0.62f, 0.006f, -g[3] * 0.80f, 1.15f, -g[4] * 0.62f, 0.004f}, 4);
        } else if (look.thing == SATCHEL) {
            float[] g = girth(0.90f, 0.05f);
            m.of(Mesh.PLASTER, look.colour, 0.55f, Mesh.PAINT);
            m.stone(g[3], 0.865f, -0.02f, 0.045f, 0.115f, 0.145f, 5f, 0f, 1, 5);
            m.of(Mesh.PLASTER, Town.mix(look.colour, 0x100804, 0.35f), 0.55f, Mesh.PAINT);
            m.stone(g[3] + 0.020f, 0.915f, -0.02f, 0.035f, 0.060f, 0.150f, 5f, 0f, 1, 5);
        }
        if (look.thing != GLOVES && look.thing != HELMET && look.thing != PAPER) return;
        bone("hand_l");
        m.of(Mesh.PLASTER, look.colour, look.thing == HELMET ? 0.35f : 0.9f, look.thing == HELMET ? Mesh.PAINT : Mesh.CLOTH);
        if (look.thing == GLOVES) {
            m.stone(-0.90f, 1.432f, 0.050f, 0.085f, 0.017f, 0.038f, 3f, 0.10f, 2, 5);
            m.stone(-0.88f, 1.415f, 0.078f, 0.080f, 0.015f, 0.034f, 3f, 0.10f, 5, 5);
        } else if (look.thing == HELMET) {
            m.stone(-0.975f, 1.425f, 0.058f, 0.132f, 0.122f, 0.135f, 2.3f, 0f, 1, 12);
            m.of(Mesh.PLASTER, 0x141416, 0.8f, Mesh.DULL);
            m.stone(-0.90f, 1.425f, 0.058f, 0.075f, 0.100f, 0.110f, 2.3f, 0f, 1, 7);
            m.of(Mesh.PLASTER, 0xA3302A, 0.35f, Mesh.PAINT);
            m.stone(-0.982f, 1.425f, 0.058f, 0.133f, 0.030f, 0.139f, 2.3f, 0f, 1, 12);
        } else {
            m.box(-1.16f, 1.385f, -0.055f, -0.84f, 1.475f, 0.165f);
        }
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
        if (look != null) { things(); return; }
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
        if (look != null) {
            // a grown one's head: smaller against the body, its breadth its own
            float k = 0.945f;
            m.at = new float[]{k * look.face, 0f, 0f, 0f, 0f, k, 0f, 0f, 0f, 0f, k, 0f, 0f, 1.545f * (1f - k), 0f, 1f};
            face();
            m.at = null;
            return;
        }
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
        // hair wet on the forehead, a lock down either cheek; the hood
        m.of(Mesh.PLASTER, hair, 0.35f, Mesh.PAINT);
        m.stone(0f, 1.755f, -0.052f, 0.070f, 0.034f, 0.056f, 2.1f, 0.05f, 5, fine(14));
        for (int s = -1; s <= 1; s += 2) {
            m.pipe(new float[]{s * 0.022f, 1.772f, -0.092f, 0.013f, s * 0.052f, 1.735f, -0.088f, 0.015f, s * 0.069f, 1.68f, -0.066f, 0.013f, s * 0.070f, 1.615f, -0.058f, 0.010f, s * 0.064f, 1.565f, -0.062f, 0.003f}, 8);
        }
        hood(RAIN);
    }

    private void hood(int c) {
        m.of(Mesh.PLASTER, c, 0.35f, Mesh.PAINT);
        tube(2, 0, 0f, 40, at(-0.085f, 1.665f, 0f, 0.118f, 0.082f), at(-0.105f, 1.668f, 0f, 0.130f, 0.092f), at(-0.112f, 1.670f, 0f, 0.140f, 0.099f), at(-0.09f, 1.672f, 0f, 0.146f, 0.106f), at(-0.02f, 1.678f, 0f, 0.150f, 0.114f), at(0.05f, 1.675f, 0f, 0.142f, 0.112f), at(0.11f, 1.660f, 0f, 0.105f, 0.088f), at(0.14f, 1.645f, 0f, 0.05f, 0.045f), at(0.145f, 1.645f, 0f, 0.002f, 0.002f));
    }

    /** A face of their own: as broad as it is, as old, the hair on it and over it. */
    private void face() {
        float a = look.age, n = look.nose;
        int skin = look.skin, shade = Town.mix(skin, 0x4A2418, 0.30f), grey = look.hair;
        m.of(Mesh.PLASTER, skin, 0.62f, Mesh.CLOTH);
        // a jaw under it, the brow over the eyes
        tube(1, 0, 0f, 40, at(1.540f, 0f, -0.052f, 0.012f, 0.020f), at(1.547f, 0f, -0.052f, 0.034f, 0.040f), at(1.575f, 0f, -0.036f, 0.054f, 0.063f), at(1.61f, 0f, -0.022f, 0.066f - 0.003f * a, 0.079f), at(1.66f, 0f, -0.013f, 0.074f, 0.091f), at(1.71f, 0f, -0.009f, 0.076f, 0.098f), at(1.76f, 0f, -0.004f, 0.064f, 0.082f), at(1.785f, 0f, 0f, 0.03f, 0.04f), at(1.79f, 0f, 0f, 0.002f, 0.002f));
        m.stone(0f, 1.652f, -0.107f, 0.0115f * n, 0.024f, 0.017f * n, 2.0f, 0f, 1, 5);
        m.stone(0f, 1.638f, -0.115f, 0.0155f * n, 0.0105f * n, 0.012f * n, 2.0f, 0f, 1, 5);
        m.stone(0f, 1.6985f, -0.0935f, 0.046f, 0.0075f, 0.0095f, 2.4f, 0f, 1, 5);
        for (int s = -1; s <= 1; s += 2) {
            m.stone(s * 0.077f, 1.655f, -0.004f, 0.008f, 0.029f, 0.018f, 2.2f, 0f, 1, 5);
        }
        m.of(Mesh.PLASTER, Town.mix(skin, 0x8A3A34, 0.40f), 0.55f, Mesh.CLOTH);
        m.stone(0f, 1.6065f, -0.0985f, 0.023f, 0.0035f, 0.007f, 2.0f, 0f, 1, 5);
        m.stone(0f, 1.5995f, -0.0965f, 0.018f, 0.0044f, 0.007f, 2.0f, 0f, 1, 5);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.0300f, y = 1.678f;
            m.of(Mesh.PLASTER, 0xDCD5CC, 0.25f, Mesh.PAINT);
            m.stone(x, y, -0.0915f, 0.0118f, 0.0054f, 0.0085f, 2f, 0f, 1, 5);
            m.of(Mesh.PLASTER, 0x241A14, 0.12f, Mesh.PAINT);
            m.stone(x, y, -0.0965f, 0.0056f, 0.0056f, 0.0050f, 2f, 0f, 1, 5);
            m.of(Mesh.PLASTER, shade, 0.6f, Mesh.CLOTH);
            m.stone(x, y + 0.0070f, -0.0935f, 0.0145f, 0.0036f, 0.0095f, 2f, 0f, 1, 5);
            m.stone(x, y - 0.0085f, -0.0905f, 0.0125f, 0.0022f + 0.002f * a, 0.0085f, 2f, 0f, 1, 5);
            // a line from the nose past the mouth
            if (a > 0.4f) m.pipe(new float[]{s * 0.019f, 1.640f, -0.1005f, 0.0012f, s * 0.029f, 1.620f, -0.0955f, 0.0018f + 0.0012f * a, s * 0.031f, 1.600f, -0.0880f, 0.0008f}, 4);
            m.of(Mesh.PLASTER, look.style == SHAVED ? 0x1C1614 : grey, 0.8f, Mesh.CLOTH);
            m.pipe(new float[]{s * 0.0120f, y + 0.0190f, -0.1035f, 0.0030f, s * 0.029f, y + 0.0235f, -0.1015f, 0.0040f, s * 0.047f, y + 0.0165f, -0.0885f, 0.0018f}, 5);
        }
        if (look.beard >= 0) {
            m.of(Mesh.PLASTER, look.beard, 0.9f, Mesh.CLOTH);
            m.stone(0f, 1.570f, -0.066f, 0.050f, 0.030f, 0.046f, 2.4f, 0.05f, 3, 8);
            for (int s = -1; s <= 1; s += 2) {
                m.stone(s * 0.056f, 1.605f, -0.038f, 0.020f, 0.048f, 0.040f, 2.2f, 0.05f, 4, 6);
                m.pipe(new float[]{s * 0.002f, 1.6185f, -0.1045f, 0.0055f, s * 0.020f, 1.6145f, -0.1005f, 0.0062f, s * 0.034f, 1.595f, -0.0860f, 0.0060f}, 5);
            }
        }
        if (look.hood) {
            hood(look.coat);
            m.of(Mesh.PLASTER, look.hair, 0.35f, Mesh.PAINT);
            m.stone(0f, 1.755f, -0.052f, 0.070f, 0.034f, 0.056f, 2.1f, 0.05f, 5, 8);
            return;
        }
        hair();
    }

    private void hair() {
        int c = look.hair, st = look.style;
        if (st == SHAVED) {
            m.of(Mesh.PLASTER, Town.mix(look.skin, c, 0.45f), 0.8f, Mesh.CLOTH);
            tube(1, 0, 0f, 40, at(1.640f, 0f, 0.030f, 0.066f, 0.058f), at(1.68f, 0f, 0.016f, 0.0755f, 0.080f), at(1.73f, 0f, 0.004f, 0.0750f, 0.093f), at(1.765f, 0f, -0.002f, 0.0640f, 0.081f), at(1.788f, 0f, 0f, 0.034f, 0.044f), at(1.793f, 0f, 0f, 0.002f, 0.002f));
            return;
        }
        m.of(Mesh.PLASTER, c, 0.75f, Mesh.CLOTH);
        tube(1, 9, st == SHORT ? 0.02f : 0.045f, 40, at(1.600f, 0f, 0.052f, 0.056f, 0.040f), at(1.640f, 0f, 0.034f, 0.076f, 0.068f), at(1.685f, 0f, 0.024f, 0.084f, 0.084f), at(1.728f, 0f, 0.010f, 0.0850f, 0.101f), at(1.768f, 0f, 0.0f, 0.074f, 0.094f), at(1.803f, 0f, 0.004f, 0.042f, 0.056f), at(1.808f, 0f, 0.004f, 0.002f, 0.002f));
        if (st == CURLY || st == BUN) {
            // locks all over it
            int n = st == CURLY ? 26 : 18;
            for (int i = 0; i < n; i++) {
                double up = 0.12 + 0.80 * (i + 0.5) / n, a = i * 2.39996;
                float ring = (float) Math.sqrt(1 - up * up), x = ring * (float) Math.cos(a), z = ring * (float) Math.sin(a), y = 1.690f + 0.112f * (float) up;
                if (z < -0.62f && y < 1.735f) y = 1.748f;
                m.stone(x * 0.078f, y, 0.006f + z * 0.092f, 0.026f, 0.021f, 0.026f, 2f, 0.12f, i, 4);
            }
        }
        if (st == BUN) {
            m.stone(0f, 1.815f, 0.062f, 0.050f, 0.042f, 0.048f, 2.1f, 0.12f, 3, 8);
            for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{s * 0.070f, 1.720f, -0.062f, 0.010f, s * 0.082f, 1.670f, -0.050f, 0.008f, s * 0.078f, 1.610f, -0.046f, 0.003f}, 5);
        }
        if (st == BOB || st == WAVY) {
            // down to the jaw, open round the face
            gap = 2.05f;
            tube(1, 8, st == WAVY ? 0.055f : 0.022f, 44, at(1.553f, 0f, 0.012f, 0.080f, 0.074f), at(1.548f, 0f, 0.012f, 0.092f, 0.086f), at(1.60f, 0f, 0.010f, 0.099f, 0.096f), at(1.66f, 0f, 0.008f, 0.0975f, 0.104f), at(1.72f, 0f, 0.006f, 0.093f, 0.107f), at(1.77f, 0f, 0.002f, 0.076f, 0.092f), at(1.805f, 0f, 0.002f, 0.042f, 0.055f));
            gap = 0f;
            // parted, across the forehead
            m.stone(0.022f, 1.764f, -0.050f, 0.056f, 0.022f, 0.046f, 2.2f, 0.04f, 5, 6);
            m.stone(-0.036f, 1.758f, -0.048f, 0.042f, 0.026f, 0.044f, 2.2f, 0.04f, 7, 5);
        }
        if (st == SHORT) m.stone(0f, 1.762f, -0.050f, 0.062f, 0.022f, 0.050f, 2.3f, 0.05f, 6, 6);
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
