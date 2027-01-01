package com.shumtugle.calasal;

/**
 * Somebody dressed for the evening, sitting: a body of clay and what is sewn for it, each a thing of its
 * own over the other. The seat is at the origin, the floor 0.47 under it, it looks along -z. A build and a
 * cut are made once; whose skin, hair and cloth they are is said when they are drawn, so that a few
 * bodies and a few heads make a full house in which no two are the same.
 */
final class Guest extends Clay {
    /** What of them is modelled now. */
    static final int FLESH = 0, GOWN = 1, JACKET = 2, SHIRT = 3, TROUSERS = 4, SHOES = 5, TIE = 6, PAPER = 7;

    /** A build and a cut. */
    static final class Cut {
        final boolean man;
        final float stout;
        /** Long sleeves to the gown; how low it is before and behind; how many folds fall from the knees; a bow in place of a tie, or nothing. */
        boolean sleeves, bow, bare;
        float before = 0.475f, behind = 0.44f, folds = 11f;
        int stuff = Mesh.SILK;
        /** Where the hands are: the wrists, and which way they point. */
        final float[] left = {-0.045f, 0.205f, -0.215f, 0.72f, -0.18f, -0.67f}, right = {0.060f, 0.235f, -0.225f, -0.80f, -0.20f, -0.56f};
        boolean paper;
        /** The colour of the tie. How far down the floor is; a gown that lies on it. Made to be moved: its hands are not modelled with it. */
        int tie = 0x4A1820;
        float floor = 0.47f, train;
        boolean moves;

        Cut(boolean man, float stout) { this.man = man; this.stout = stout; }

        Cut gown(int stuff, boolean sleeves, float before, float behind, float folds) { this.stuff = stuff; this.sleeves = sleeves; this.before = before; this.behind = behind; this.folds = folds; return this; }
        Cut suit(boolean bow, boolean bare) { this.bow = bow; this.bare = bare; stuff = Mesh.WOOL; return this; }
        Cut hands(float lx, float ly, float lz, float lu, float lv, float lw, float rx, float ry, float rz, float ru, float rv, float rw) {
            float[] a = {lx, ly, lz, lu, lv, lw}, b = {rx, ry, rz, ru, rv, rw};
            System.arraycopy(a, 0, left, 0, 6);
            System.arraycopy(b, 0, right, 0, 6);
            return this;
        }
        Cut paper() { paper = true; return this; }
    }

    final Cut c;
    int part;
    // the joints: shoulder, elbow, wrist, the way of the hand, its back, for either side
    final float[][] sh = new float[2][], el = new float[2][], wr = new float[2][];
    private final float[][] dir = new float[2][], up = new float[2][], side = new float[2][];
    private final float[][][] finger = new float[2][5][];
    final float k;
    /** Where the head goes. */
    final float headY, headZ;

    Guest(Cut c) {
        this.c = c;
        k = c.man ? 1f : 0.93f;
        headY = (c.man ? 0.768f : 0.772f) * k;
        headZ = 0.012f;
        for (int s = 0; s < 2; s++) {
            float g = s == 0 ? -1f : 1f;
            float[] w = s == 0 ? c.left : c.right;
            sh[s] = new float[]{g * (c.man ? 0.168f : 0.138f), 0.548f * k, 0.060f};
            wr[s] = new float[]{w[0], w[1], w[2]};
            el[s] = elbow(sh[s], wr[s], 0.292f * k, 0.262f * k, g, 0.25f, 0.55f);
            hand(s, w[3], w[4], w[5], 0.10f * g, 0.5f);
        }
    }

    /** Where an elbow is, between a shoulder and a wrist: out to its side, down and back. */
    static float[] elbow(float[] a, float[] b, float l1, float l2, float g, float out, float back) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), m = Math.min(d, (l1 + l2) * 0.999f);
        dx /= d; dy /= d; dz /= d;
        float t = (l1 * l1 - l2 * l2 + m * m) / (2f * m), h = (float) Math.sqrt(Math.max(0f, l1 * l1 - t * t)), px = g * out, py = -0.75f, pz = back, dot = px * dx + py * dy + pz * dz;
        px -= dot * dx; py -= dot * dy; pz -= dot * dz;
        float l = (float) Math.sqrt(px * px + py * py + pz * pz + 1e-9f);
        return new float[]{a[0] + dx * t + px / l * h, a[1] + dy * t + py / l * h, a[2] + dz * t + pz / l * h};
    }

    /** A hand there: the way it points, its back up as far as it can be, leaning so; its fingers bent so much. */
    private void hand(int s, float dx, float dy, float dz, float lean, float bent) {
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float ux = lean, uy = 1f, uz = 0f, dot = ux * dx + uy * dy + uz * dz;
        ux -= dot * dx; uy -= dot * dy; uz -= dot * dz;
        l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= l; uy /= l; uz /= l;
        dir[s] = new float[]{dx, dy, dz};
        up[s] = new float[]{ux, uy, uz};
        // toward the thumb
        float g = s == 0 ? 1f : -1f;
        side[s] = new float[]{g * (dy * uz - dz * uy), g * (dz * ux - dx * uz), g * (dx * uy - dy * ux)};
        float q = k * (c.man ? 1.06f : 0.97f);
        for (int i = 0; i < 5; i++) finger[s][i] = bones(i, q, bent);
    }

    /** A finger in the hand's own frame: along it, toward the thumb, out of its back; four joints. The thumb is the last. */
    static float[] bones(int i, float q, float bent) {
        if (i == 4) return new float[]{0.022f * q, 0.026f * q, -0.006f * q, 0.052f * q, 0.047f * q, -0.012f * q, 0.082f * q, 0.053f * q, -0.018f * q, 0.104f * q, 0.050f * q, -0.024f * q};
        float[] long1 = {0.041f, 0.045f, 0.042f, 0.033f}, at = {0.027f, 0.009f, -0.009f, -0.026f}, from = {0.088f, 0.092f, 0.088f, 0.081f};
        float x = from[i] * q, y = at[i] * q, z = 0f, a = -bent * (0.75f + 0.1f * i), l = long1[i] * q;
        float[] o = new float[12];
        for (int j = 0; j < 4; j++) {
            o[j * 3] = x; o[j * 3 + 1] = y; o[j * 3 + 2] = z;
            x += l * M4.cos(a);
            z += l * M4.sin(a);
            y += (at[i] > 0 ? 0.0010f : -0.0010f) * q;
            a -= bent * 0.95f;
            l *= j == 0 ? 0.66f : 0.80f;
        }
        return o;
    }

    /** How far from a hand a place is, in that hand's frame. */
    static float palm(float x, float y, float z, float[][] f, float q, float thick) {
        float d = ball(x, y, z, 0.050f * q, 0.001f, -0.002f, 0.056f * q, 0.041f * q, 0.0165f * q * thick);
        d = melt(d, limb(x, y, z, -0.004f, 0f, 0f, 0.0250f * q * thick, 0.030f * q, 0f, 0f, 0.021f * q * thick), 0.018f);
        for (int i = 0; i < 5; i++) {
            float[] b = f[i];
            float r = (i == 4 ? 0.0112f : i == 3 ? 0.0078f : 0.0090f) * q * thick, e = 9f;
            for (int j = 0; j < 3; j++) e = melt(e, limb(x, y, z, b[j * 3], b[j * 3 + 1], b[j * 3 + 2], r * (1f - 0.10f * j), b[j * 3 + 3], b[j * 3 + 4], b[j * 3 + 5], r * (0.92f - 0.11f * j)), 0.003f);
            // the knuckles
            e = melt(e, ball(x, y, z, b[3], b[4], b[5] + 0.001f, r * 1.05f, r * 1.05f, r * 1.08f), 0.003f);
            if (i < 4) e = melt(e, ball(x, y, z, b[0] - 0.002f, b[1], b[2] + 0.0035f * q, r * 1.15f, r * 1.05f, r * 1.05f), 0.006f);
            d = melt(d, e, i == 4 ? 0.014f : 0.0055f);
        }
        return d;
    }

    private float hands(float x, float y, float z) {
        float d = 9f;
        if (c.moves) return d;
        for (int s = 0; s < 2; s++) {
            float[] w = wr[s], a = dir[s], b = side[s], n = up[s];
            float px = x - w[0], py = y - w[1], pz = z - w[2], l = px * px + py * py + pz * pz;
            if (l > 0.26f * 0.26f) { d = Math.min(d, (float) Math.sqrt(l) - 0.20f); continue; }
            d = Math.min(d, palm(px * a[0] + py * a[1] + pz * a[2], px * b[0] + py * b[1] + pz * b[2], px * n[0] + py * n[1] + pz * n[2], finger[s], k * (c.man ? 1.06f : 0.97f), 1f));
        }
        return d;
    }

    private float arm(float x, float y, float z, float r0, float r1, float r2, float more) {
        int s = x < 0f ? 0 : 1;
        float d = 9f;
        // hands cross the middle: both are looked at near it
        for (int i = 0; i < 2; i++) {
            if (i != s && Math.abs(x) > 0.16f) continue;
            float[] a = sh[i], b = el[i], w = wr[i];
            float e = limb(x, y, z, a[0], a[1], a[2], r0 + more, b[0], b[1], b[2], r1 + more);
            float mx = b[0] + (w[0] - b[0]) * 0.28f, my = b[1] + (w[1] - b[1]) * 0.28f, mz = b[2] + (w[2] - b[2]) * 0.28f;
            e = melt(e, limb(x, y, z, b[0], b[1], b[2], r1 * 0.97f + more, mx, my, mz, r1 * 1.04f + more), 0.02f);
            e = melt(e, limb(x, y, z, mx, my, mz, r1 * 1.04f + more, w[0], w[1], w[2], r2 + more), 0.02f);
            d = Math.min(d, e);
        }
        return d;
    }

    /** The trunk, from the seat to the throat. */
    private float trunk(float x, float y, float z) {
        float a = Math.abs(x), t = c.stout, d;
        y /= k;
        if (c.man) {
            d = ball(x, y, z, 0f, 0.10f, 0.035f, 0.172f * t, 0.14f, 0.128f * t);
            d = melt(d, ball(x, y, z, 0f, 0.27f, 0.045f - 0.03f * (t - 1f), 0.148f * t, 0.17f, 0.112f * t * t), 0.07f);
            d = melt(d, ball(x, y, z, 0f, 0.445f, 0.050f, 0.160f, 0.160f, 0.116f), 0.06f);
            d = melt(d, limb(a, y, z, 0.060f, 0.562f, 0.060f, 0.068f, 0.158f, 0.552f, 0.060f, 0.054f), 0.06f);
            d = melt(d, ball(a, y, z, 0.075f, 0.455f, -0.035f, 0.075f, 0.060f, 0.040f), 0.04f);
        } else {
            d = ball(x, y, z, 0f, 0.10f, 0.035f, 0.182f * t, 0.14f, 0.132f * t);
            d = melt(d, ball(x, y, z, 0f, 0.28f, 0.045f - 0.02f * (t - 1f), 0.112f * t, 0.16f, 0.086f * t), 0.07f);
            d = melt(d, ball(x, y, z, 0f, 0.450f, 0.052f, 0.136f * (0.5f + 0.5f * t), 0.150f, 0.098f), 0.05f);
            d = melt(d, limb(a, y, z, 0.045f, 0.566f, 0.058f, 0.056f, 0.128f, 0.553f, 0.060f, 0.043f), 0.05f);
            d = melt(d, ball(a, y, z, 0.064f, 0.436f, -0.020f, 0.060f, 0.062f, 0.052f * (0.6f + 0.4f * t)), 0.040f);
            // the collar bones, the hollow between
            d -= 0.0032f * bell(y - 0.598f - 0.06f * (a - 0.06f), 0.0060f) * step(0.018f, 0.035f, a) * step(0.155f, 0.11f, a) * step(0.03f, -0.01f, z);
            d += 0.0045f * bell(a, 0.011f) * bell(y - 0.604f, 0.010f) * step(0.03f, 0f, z);
            // down the back
            d += 0.0045f * bell(a, 0.014f) * step(0.58f, 0.50f, y) * step(0.06f, 0.10f, z);
        }
        // the throat rises out of it, as the head has it
        float n = c.man ? 0.060f : 0.0495f;
        d = melt(d, limb(x, y * k, z, 0f, headY - 0.10f, headZ + 0.022f, n * 0.93f, 0f, headY - 0.235f, headZ + 0.060f, n * 1.18f), 0.055f);
        return d * k;
    }

    private float legs(float x, float y, float z, float more) {
        float a = Math.abs(x), t = 0.6f + 0.4f * c.stout;
        float d = limb(a, y, z, 0.090f, 0.095f, 0.02f, 0.086f * t + more, 0.098f, 0.062f, -0.43f * k, 0.060f + more);
        return melt(d, limb(a, y, z, 0.098f, 0.055f, -0.43f * k, 0.057f + more, 0.100f, -0.395f, -0.395f * k, 0.040f + more), 0.03f);
    }

    /** How cloth lies where a body bends: short folds, more by a joint. */
    private float creases(float x, float y, float z) {
        float much = 0.0018f;
        for (int s = 0; s < 2; s++) {
            float dx = x - el[s][0], dy = y - el[s][1], dz = z - el[s][2];
            much += 0.0045f * (float) Math.exp(-(dx * dx + dy * dy + dz * dz) * 90f);
        }
        much += 0.004f * (float) Math.exp(-((y - 0.16f) * (y - 0.16f) * 120f + (z + 0.05f) * (z + 0.05f) * 40f));
        return much * (2.2f * (Noise.value(x * 16f + 5f, y * 26f + z * 9f, z * 14f) - 0.5f) + 1.1f * (Noise.value(x * 34f, y * 46f + x * 12f, z * 32f + 7f) - 0.5f));
    }

    private float skirt(float x, float y, float z) {
        float a = Math.abs(x), t = 0.6f + 0.4f * c.stout, lap = limb(a, y, z, 0.080f, 0.095f, 0.02f, 0.098f * t, 0.082f, 0.066f, -0.42f * k, 0.074f);
        lap = melt(lap, limb(x, y, z, 0f, 0.085f, 0f, 0.098f, 0f, 0.060f, -0.41f * k, 0.068f), 0.05f);
        // from the knees it falls, and opens as it falls
        float down = Math.max(0f, Math.min(1f, (0.07f - y) / (c.floor + 0.06f))), low = c.train * down * down * down, cz = -0.40f * k + 0.5f * low, rx = 0.172f + 0.10f * down + 0.7f * low, rz = 0.098f + 0.085f * down + low, q = (z - cz) / rz, p = x / rx, l = (float) Math.sqrt(p * p + q * q), g = (float) Math.atan2(p, -q);
        float wave = M4.sin(c.folds * g + 1.1f * M4.sin(2f * g + 1f) + 1.5f * down) * 0.75f + 0.35f * M4.sin(c.folds * 2.3f * g + 2f);
        float fall = (l - 1f) * rz * 1.15f - 0.021f * down * wave * step(0f, 0.25f, l);
        fall = Math.max(fall, Math.max(y - 0.085f, 0.008f - c.floor - y));
        float d = melt(lap, fall, 0.06f);
        // drawn from one knee to the other, and to the lap
        float top = step(0.02f, 0.10f, y);
        return d + top * 0.0045f * M4.sin(z * 46f + 9f * a * a * 10f + 1.5f * Noise.value(x * 9f, 1f, z * 9f)) * step(-0.44f, -0.30f, z) * step(0.05f, -0.06f, z);
    }

    /** How high a gown comes up there. */
    private float neckline(float x, float z) {
        float a = Math.abs(x), fore = step(0.085f, 0.035f, z);
        float low = (c.before * fore + c.behind * (1f - fore)) * k;
        // straps over the shoulders, or all the shoulder
        float strap = c.sleeves ? step(0.055f, 0.110f, a) : step(0.060f, 0.078f, a) * step(0.116f, 0.104f, a);
        return low + 0.55f * a * a / 0.12f * 0.3f + strap * 0.20f;
    }

    @Override
    float at(float x, float y, float z) {
        switch (part) {
            case FLESH: {
                // nothing of it is wanted where it is dressed
                float d = c.man ? 9f : Math.max(trunk(x, y, z), neckline(x, z) - 0.030f - y);
                if (c.man) {
                    d = limb(x, y, z, 0f, headY - 0.10f, headZ + 0.022f, 0.056f, 0f, headY - 0.235f, headZ + 0.060f, 0.064f);
                    return apart ? hands(x, y, z) : d;
                }
                float e = c.sleeves ? 9f : arm(x, y, z, 0.0430f * (0.5f + 0.5f * c.stout), 0.0330f, 0.0225f, 0f);
                d = melt(d, e, 0.035f);
                if (apart) return hands(x, y, z);
                return d;
            }
            case GOWN: {
                float d = trunk(x, y, z) - 0.0045f;
                d = Math.max(d, y - neckline(x, z));
                if (c.sleeves) d = melt(d, arm(x, y, z, 0.050f * (0.5f + 0.5f * c.stout), 0.040f, 0.030f, 0f) + cuff(x, y, z), 0.03f);
                d = melt(d, skirt(x, y, z), 0.05f);
                return d - (c.stuff == Mesh.SEQUIN ? 0.4f : 1f) * creases(x, y, z);
            }
            case JACKET: {
                float d = trunk(x, y, z) - 0.019f, a = Math.abs(x);
                // it closes at the waist and opens over the lap
                d = Math.max(d, 0.075f + 0.5f * a * step(0.1f, -0.1f, z) * 0.3f - y);
                d = Math.max(d, y - 0.652f * k - 0.10f * step(0.08f, 0.05f, a));
                float vee = a - Math.max(0f, (y - 0.315f) * 0.31f), deep = 0.030f - z;
                // the lapels, laid back
                float lap = bell(vee - 0.028f, 0.018f) * step(0.05f, 0.0f, z) * step(0.32f, 0.36f, y);
                d -= 0.0075f * lap;
                d = carve(d, Math.max(vee, -deep), 0.006f);
                // the collar stands round the neck
                d = melt(d, Math.max(limb(x, y, z, 0f, headY - 0.130f, headZ + 0.036f, 0.073f, 0f, headY - 0.235f, headZ + 0.060f, 0.088f), Math.max(y - headY + 0.160f - 0.30f * (z - 0.02f), 0.036f - z * 1.0f)), 0.012f);
                float s = arm(x, y, z, 0.064f, 0.052f, 0.040f, 0.004f) + cuff(x, y, z);
                d = melt(d, s, 0.022f);
                return d - creases(x, y, z);
            }
            case SHIRT: {
                float d = trunk(x, y, z) - 0.007f;
                d = Math.max(d, Math.max(0.28f - y, Math.max(Math.abs(x) - 0.13f, z - 0.05f)));
                // its collar; its cuffs
                float gap = z < 0.02f ? Math.abs(x) - 0.006f - 0.55f * (y - headY + 0.165f) : 1f, ring = Math.abs(limb(x, y, z, 0f, headY - 0.115f, headZ + 0.026f, 0.0625f, 0f, headY - 0.235f, headZ + 0.058f, 0.073f)) - 0.0022f, over = y - headY + (c.bare ? 0.108f : 0.128f) - 0.28f * (z - 0.02f);
                d = Math.min(d, Math.max(Math.max(ring, c.bare || c.bow ? -1f : -gap), Math.max(over, headY - 0.20f - y)));
                for (int s = 0; s < 2; s++) {
                    float[] a = el[s], w = wr[s];
                    d = Math.min(d, limb(x, y, z, a[0] + (w[0] - a[0]) * 0.86f, a[1] + (w[1] - a[1]) * 0.86f, a[2] + (w[2] - a[2]) * 0.86f, 0.0375f, a[0] + (w[0] - a[0]) * 0.985f, a[1] + (w[1] - a[1]) * 0.985f, a[2] + (w[2] - a[2]) * 0.985f, 0.0355f));
                }
                return d;
            }
            case TROUSERS: {
                float d = legs(x, y, z, 0.012f), a = Math.abs(x);
                d = melt(d, ball(x, y, z, 0f, 0.10f, 0.03f, 0.185f * c.stout, 0.10f, 0.145f * c.stout), 0.05f);
                d = Math.max(d, -0.425f - y);
                // pressed down the middle of each
                d -= 0.004f * bell(a - 0.098f, 0.006f) * (y < 0.05f ? step(-0.42f, -0.46f, z) : step(0.09f, 0.12f, y));
                return d - 0.9f * creases(x, y, z) - 0.006f * (Noise.value(x * 14f, y * 9f + z * 30f, z * 12f) - 0.5f) * step(-0.25f, 0f, z);
            }
            case SHOES: {
                float a = Math.abs(x), toe = c.man ? 0.20f : 0.13f, h = c.man ? 0f : 0.012f;
                float d = limb(a, y, z, 0.102f, -0.418f + h, -0.375f * k, 0.036f, 0.108f, -0.440f, -0.375f * k - toe, 0.026f);
                d = melt(d, limb(a, y, z, 0.102f, -0.40f, -0.370f * k, 0.040f, 0.102f, -0.36f, -0.375f * k, 0.040f), 0.02f);
                return Math.max(d, -0.468f - y);
            }
            case TIE: {
                float y1 = headY - 0.155f, z1 = headZ - 0.046f;
                if (c.bow) return melt(limb(Math.abs(x), y, z, 0.006f, y1, z1, 0.008f, 0.044f, y1, z1 + 0.006f, 0.019f), ball(x, y, z, 0f, y1, z1 - 0.004f, 0.010f, 0.011f, 0.011f), 0.004f);
                float d = limb(x, y, z, 0f, y1 + 0.004f, z1 + 0.004f, 0.0135f, 0f, y1 - 0.014f, z1 + 0.001f, 0.0100f), t = Math.max(0f, Math.min(1f, (y1 - y) / 0.28f)), on = trunk(x, y, z) - 0.013f;
                return melt(d, Math.max(on, Math.max(Math.abs(x) - 0.012f - 0.026f * t, Math.max(y - y1, 0.30f - y))), 0.006f);
            }
            default: {
                // a program of the evening, in both hands
                float px = x - 0.005f, py = y - 0.262f, pz = z + 0.315f, q = py * 0.80f + pz * 0.60f, n = py * 0.60f - pz * 0.80f;
                return Math.max(Math.abs(px) - 0.075f, Math.max(Math.abs(q) - 0.105f, Math.abs(n - 0.10f * Math.abs(px)) - 0.0022f));
            }
        }
    }

    /** Nothing is left of a sleeve past the wrist. */
    private float cuff(float x, float y, float z) {
        float o = 0f;
        for (int s = 0; s < 2; s++) {
            float[] a = el[s], w = wr[s];
            float dx = w[0] - a[0], dy = w[1] - a[1], dz = w[2] - a[2], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), t = ((x - w[0]) * dx + (y - w[1]) * dy + (z - w[2]) * dz) / l + 0.022f, px = x - w[0], py = y - w[1], pz = z - w[2];
            if (t > 0f && px * px + py * py + pz * pz < 0.02f) o = Math.max(o, t * 1.5f);
        }
        return o;
    }

    @Override
    void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o) {
        o[0] = x + z * 0.7f;
        o[1] = y - z * 0.7f;
        switch (part) {
            case FLESH: {
                float red = 0f;
                for (int s = 0; s < 2; s++) {
                    float px = x - wr[s][0], py = y - wr[s][1], pz = z - wr[s][2], t = px * dir[s][0] + py * dir[s][1] + pz * dir[s][2];
                    if (px * px + py * py + pz * pz < 0.05f && t > 0f) red = Math.max(red, 0.16f + 0.30f * step(0.06f, 0.17f, t));
                    px = x - el[s][0]; py = y - el[s][1]; pz = z - el[s][2];
                    red = Math.max(red, 0.30f * (float) Math.exp(-(px * px + py * py + pz * pz) * 700f));
                }
                m.of(0, (int) (255f * red) << 16, 0.45f, Mesh.SKIN);
                return;
            }
            case SHIRT: m.of(0, c.bare ? 0x1F2024 : 0xECE9E2, 0.8f, Mesh.LINEN); return;
            case PAPER: m.of(0, 0xE6DEC8, 0.6f, Mesh.LINEN); return;
            case SHOES: m.of(0, 0x0C0A0A, 0.12f, Mesh.GLOSS); return;
            case TIE: m.of(0, c.bow ? 0x08080A : c.tie, 0.4f, Mesh.LINEN); return;
            case TROUSERS: m.of(0, 0xE8E8E8, 0.9f, Mesh.WOOL); return;
            case JACKET: {
                float a = Math.abs(x), vee = a - Math.max(0f, (y - 0.315f) * 0.31f);
                boolean lapel = c.bow && vee > -0.01f && vee < 0.046f && z < 0.03f && y > 0.32f;
                int edge = z < 0.03f && y > 0.33f ? (int) (255f * (1f - 0.45f * bell(vee - 0.052f, 0.0035f))) : 255;
                m.of(0, lapel ? 0xB0B0B0 : edge << 16 | edge << 8 | edge, lapel ? 0.35f : 0.9f, lapel ? Mesh.SILK : Mesh.WOOL);
                return;
            }
            default: m.of(0, 0xFFFFFF, 0.4f, c.stuff);
        }
    }

    private void of(Mesh m, int what, float cell, float x0, float y0, float z0, float x1, float y1, float z1) {
        part = what;
        net(m, x0, y0, z0, x1, y1, z1, cell);
    }

    /** All of it but the head, in cells so fine. */
    Mesh body(float cell) {
        Mesh m = new Mesh();
        float fine = cell < 0.02f ? 0.0085f : cell * 0.62f;
        // from afar the seats before them hide their legs
        boolean low = cell > 0.09f;
        if (c.man) {
            float y = headY - 0.235f;
            of(m, FLESH, fine * 1.5f, -0.07f, y + 0.03f, -0.07f, 0.07f, headY - 0.06f, 0.13f);
            grips(fine);
            of(m, JACKET, cell, -0.36f, 0.03f, -0.34f, 0.36f, 0.72f, 0.24f);
            of(m, SHIRT, cell < 0.02f ? 0.011f : cell * 0.7f, -0.14f, 0.27f, -0.18f, 0.14f, headY - 0.07f, 0.16f);
            if (!c.bare && cell < 0.05f) of(m, TIE, cell * 0.5f, -0.07f, 0.30f, -0.16f, 0.07f, headY - 0.12f, 0.02f);
            of(m, TROUSERS, cell, -0.24f, low ? -0.06f : -0.44f, -0.56f, 0.24f, 0.24f, 0.20f);
        } else {
            of(m, FLESH, c.sleeves ? cell * 0.8f : cell * 0.8f, c.sleeves ? -0.17f : -0.36f, c.sleeves ? 0.36f : 0.16f, c.sleeves ? -0.11f : c.moves ? -0.48f : -0.24f, c.sleeves ? 0.17f : 0.36f, headY - 0.05f, 0.20f);
            if (!c.moves) grips(fine);
            // its edge about the shoulders finer than the rest
            float part = cell < 0.02f ? 0.40f * k : 0.64f, edge = Math.min(0.0075f, cell * 0.75f);
            of(m, GOWN, cell, -0.36f - c.train, low ? -0.06f : -0.015f - c.floor, -0.68f, 0.36f + c.train, part, 0.24f);
            if (part < 0.6f) of(m, GOWN, edge, -0.30f, part - cell, -0.16f, 0.30f, 0.60f, 0.20f);
        }
        if (cell < 0.04f && !c.moves) of(m, SHOES, cell * 0.7f, -0.16f, -0.475f, -0.63f, 0.16f, -0.32f, -0.29f);
        if (c.paper && cell < 0.07f) of(m, PAPER, Math.min(0.014f, cell * 0.5f), -0.09f, 0.16f, -0.42f, 0.10f, 0.36f, -0.20f);
        return m;
    }

    /** The hands, apart from the rest: so small a thing has its own light and shade. */
    Mesh hands;
    private boolean apart;

    private void grips(float cell) {
        Mesh m = hands = new Mesh();
        float[] lo = {9f, 9f, 9f}, hi = {-9f, -9f, -9f};
        for (int s = 0; s < 2; s++) for (int i = 0; i < 3; i++) {
            lo[i] = Math.min(lo[i], Math.min(wr[s][i], wr[s][i] + 0.17f * dir[s][i]) - 0.055f);
            hi[i] = Math.max(hi[i], Math.max(wr[s][i], wr[s][i] + 0.17f * dir[s][i]) + 0.055f);
        }
        apart = true;
        of(m, FLESH, cell, lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]);
        apart = false;
        shade(m.trim(), null, 12, -0.35f, 0.8f, -0.5f);
    }
}
