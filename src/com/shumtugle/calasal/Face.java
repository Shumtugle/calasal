package com.shumtugle.calasal;

/**
 * A face seen from close by, modelled as one skin and not put together of pebbles: a skull's rings
 * and, over them, the brow, the sockets, a nose with its wings, cheeks, lips, a chin, each a swell
 * or a dent of that one skin, and its own colour where the blood is near. The eyes are set into it:
 * a ball, what is seen of it between two lids, a light in it. It looks along -z.
 */
final class Face {
    /** How far up; how far back its middle is; half its breadth; half its depth. */
    private static final float[][] SKULL = {
            {1.538f, -0.046f, 0.004f, 0.006f}, {1.546f, -0.047f, 0.030f, 0.036f}, {1.562f, -0.040f, 0.046f, 0.055f}, {1.585f, -0.028f, 0.0575f, 0.071f}, {1.61f, -0.020f, 0.0650f, 0.0795f}, {1.64f, -0.014f, 0.0710f, 0.0865f},
            {1.67f, -0.010f, 0.0745f, 0.0920f}, {1.70f, -0.008f, 0.0755f, 0.0955f}, {1.735f, -0.006f, 0.0720f, 0.0930f}, {1.765f, -0.002f, 0.0590f, 0.0760f}, {1.785f, 0f, 0.030f, 0.040f}, {1.790f, 0f, 0.002f, 0.002f}};
    static final float EYE_X = 0.0305f, EYE_Y = 1.6765f, BALL = 0.0138f;
    private final Mesh m;
    private final int skin, hair, iris;
    // years, 0 to 1; how the mouth goes at its corners: up, 1; how strong the nose is; how full the lips; how soft all of it
    private final float age, smile, nose, lips, soft;
    private final float[] r = new float[4];

    private Face(Mesh m, int skin, int hair, int iris, float age, float smile, float nose, float lips, float soft) {
        this.soft = soft;
        this.m = m;
        this.skin = skin;
        this.hair = hair;
        this.iris = iris;
        this.age = age;
        this.smile = smile;
        this.nose = nose;
        this.lips = lips;
    }

    static void of(Mesh m, int skin, int hair, int iris, float age, float smile, float nose, float lips, float soft) {
        Face f = new Face(m, skin, hair, iris, age, smile, nose, lips, soft);
        f.skin();
        for (int s = -1; s <= 1; s += 2) {
            f.eye(s);
            f.brow(s);
            f.ear(s);
        }
    }

    private static float bell(float d, float w) { d /= w; return (float) Math.exp(-0.5f * d * d); }

    private static float step(float a, float b, float x) { return Noise.step(a, b, x); }

    private void ring(float y) {
        int i = 0, n = SKULL.length;
        while (i < n - 2 && SKULL[i + 1][0] < y) i++;
        float[] a = SKULL[Math.max(0, i - 1)], b = SKULL[i], c = SKULL[i + 1], d = SKULL[Math.min(n - 1, i + 2)];
        float h = c[0] - b[0], t = Math.max(0f, Math.min(1f, (y - b[0]) / h)), t2 = t * t, t3 = t2 * t;
        for (int k = 1; k < 4; k++) {
            float m0 = i == 0 ? c[k] - b[k] : (c[k] - a[k]) / (c[0] - a[0]) * h, m1 = i == n - 2 ? c[k] - b[k] : (d[k] - b[k]) / (d[0] - b[0]) * h;
            r[k] = (2 * t3 - 3 * t2 + 1) * b[k] + (t3 - 2 * t2 + t) * m0 + (3 * t2 - 2 * t3) * c[k] + (t3 - t2) * m1;
        }
        r[2] *= 1f - 0.085f * soft * step(1.650f, 1.575f, y);
    }

    /** Where the lips meet, at so far from the middle. */
    private float mouth(float x) { return 1.6050f + smile * 0.0042f * (x / 0.024f) * (x / 0.024f); }

    /** How far the skin stands out over the skull there. */
    private float swell(float x, float y) {
        float a = Math.abs(x), o = 0f;
        // the brow, and between the brows
        o += (0.0042f - 0.0026f * soft) * bell(y - 1.6985f - 0.0025f * bell(a - 0.032f, 0.016f), 0.0065f) * step(0.060f, 0.030f, a);
        // the sockets
        o -= 0.0125f * bell(a - 0.0300f, 0.0150f) * bell(y - EYE_Y, 0.0098f);
        // the nose: a ridge that grows to its tip and ends there, its wings
        float down = step(1.694f, 1.6445f, y), under = step(1.6330f, 1.6405f, y);
        o += nose * (0.0050f * bell(y - 1.690f, 0.010f) + 0.0225f * down) * under * bell(a, 0.0058f + 0.0034f * down * down);
        o += nose * 0.0052f * bell(a, 0.0085f) * bell(y - 1.6455f, 0.0065f);
        o += nose * 0.0092f * bell(a - 0.0128f, 0.0046f) * bell(y - 1.6420f, 0.0056f);
        o -= 0.0030f * bell(a - 0.0195f, 0.0032f) * bell(y - 1.6420f, 0.0070f);
        // cheekbones, the hollow under them, the cheeks a smile lifts
        o += 0.0050f * bell(a - 0.0470f, 0.0150f) * bell(y - 1.6560f, 0.0110f);
        o -= 0.0022f * bell(a - 0.0480f, 0.0120f) * bell(y - 1.6200f, 0.0120f);
        o += (0.0020f + 0.0020f * smile) * bell(a - 0.0360f, 0.0110f) * bell(y - 1.6340f, 0.0110f);
        // round the mouth; the furrow under the nose; the lips, the line between them; the dent, the chin
        float q = mouth(a), in = step(0.0265f, 0.0200f, a), bow = 0.0052f - 0.0011f * bell(a, 0.0028f) + 0.0007f * bell(a - 0.0060f, 0.0035f);
        o += 0.0046f * bell(a, 0.0230f) * bell(y - 1.6040f, 0.0165f);
        o -= 0.0013f * bell(a, 0.0026f) * bell(y - 1.6225f, 0.0065f);
        o += lips * in * (0.0040f * bell(y - q - 0.55f * bow, 0.0028f) * (1f - 0.4f * a / 0.024f) + 0.0056f * bell(y - q + 0.0046f, 0.0034f) * (1f - 0.6f * a / 0.024f));
        o -= 0.0042f * step(0.0280f, 0.0225f, a) * bell(y - q, 0.0011f);
        o -= 0.0022f * bell(a - 0.0275f, 0.0028f) * bell(y - q, 0.0045f);
        o -= 0.0028f * bell(a, 0.0150f) * bell(y - 1.5905f, 0.0042f);
        o += (0.0062f - 0.0014f * soft) * bell(a, 0.0150f - 0.0030f * soft) * bell(y - 1.5720f, 0.0110f);
        // from the wings of the nose past the mouth, deeper with the years
        float line = 0.0210f + (1.6400f - y) * 0.42f;
        o -= (0.0005f + 0.0013f * age + 0.0006f * smile) * bell(a - line, 0.0022f) * step(1.5950f, 1.6100f, y) * step(1.6440f, 1.6330f, y);
        return o;
    }

    private void at(float turn, float y, float[] p) {
        ring(y);
        float s = M4.sin(turn), c = M4.cos(turn), x = r[2] * s, z = r[1] - r[3] * c;
        if (c > 0f) {
            float o = swell(x, y) * step(0f, 0.35f, c);
            // straight ahead for what is in front, outward for what is at the side
            x += o * s * 0.7f;
            z -= o * (0.35f + 0.65f * c);
        }
        p[0] = x;
        p[1] = y;
        p[2] = z;
    }

    private void tint(float x, float y, float front) {
        float a = Math.abs(x), red = 0f, dark = 0f;
        int c = skin;
        if (front > 0f) {
            red = 0.20f * bell(a - 0.0420f, 0.0140f) * bell(y - 1.6430f, 0.0120f) + 0.26f * bell(a, 0.0110f) * bell(y - 1.6440f, 0.0080f) + 0.10f * bell(a, 0.0140f) * bell(y - 1.5720f, 0.0090f);
            c = Town.mix(c, 0xCF6A56, red);
            // under the eyes and in the corners by the nose, the lids
            dark = 0.24f * bell(a - 0.0290f, 0.0120f) * bell(y - EYE_Y + 0.0140f, 0.0045f) + 0.34f * bell(a - 0.0170f, 0.0050f) * bell(y - EYE_Y, 0.0080f) + 0.30f * bell(a - 0.0300f, 0.0130f) * bell(y - EYE_Y - 0.0110f, 0.0045f);
            c = Town.mix(c, 0x7E4636, Math.min(0.6f, dark));
            float q = mouth(a), in = step(0.0262f, 0.0225f, a);
            float up = 0.0070f - 0.0012f * bell(a, 0.0028f) - 0.0050f * (a / 0.025f) * (a / 0.025f), low = 0.0088f - 0.0068f * (a / 0.025f) * (a / 0.025f);
            float on = in * step(q - low - 0.0012f, q - low + 0.0008f, y) * step(q + up + 0.0012f, q + up - 0.0008f, y);
            c = Town.mix(c, 0xB4574C, 0.72f * on);
            c = Town.mix(c, 0x4A1C1A, 0.80f * step(0.0280f, 0.0230f, a) * bell(y - q, 0.0010f));
            // the nostrils
            c = Town.mix(c, 0x3A1814, 0.88f * bell(a - 0.0066f, 0.0030f) * bell(y - 1.6352f, 0.0018f));
            c = Town.mix(c, hair, 0.28f * bell(y - 1.7000f - 0.0030f * bell(a - 0.034f, 0.012f), 0.0034f) * step(0.0100f, 0.0160f, a) * step(0.0540f, 0.0440f, a));
        }
        m.tint(c);
    }

    private void skin() {
        int n = 104, k = 118, base = m.verts;
        m.of(Mesh.PLASTER, skin, 0.60f, Mesh.CLOTH);
        float[] p = new float[3], a = new float[3], b = new float[3], c = new float[3], d = new float[3];
        for (int j = 0; j <= k; j++) {
            float w = j / (float) k, y = 1.538f + 0.252f * w;
            for (int i = 0; i <= n; i++) {
                // laid close in front, wide behind
                float u = 2f * i / n - 1f, turn = 3.14159f * (0.42f * u + 0.58f * u * u * u), e = 0.004f, f = 0.0006f;
                at(turn, y, p);
                at(turn + e, y, a);
                at(turn - e, y, b);
                at(turn, Math.min(1.790f, y + f), c);
                at(turn, Math.max(1.538f, y - f), d);
                float ux = a[0] - b[0], uy = a[1] - b[1], uz = a[2] - b[2], vx = c[0] - d[0], vy = c[1] - d[1], vz = c[2] - d[2];
                tint(p[0], p[1], M4.cos(turn));
                // out is across both, the other way about
                m.corner(p[0], p[1], p[2], uz * vy - uy * vz, ux * vz - uz * vx, uy * vx - ux * vy, 0.35f * u, 0.4f * w);
            }
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int q = base + j * (n + 1) + i;
            m.tri(q, q + n + 2, q + 1);
            m.tri(q, q + n + 1, q + n + 2);
        }
    }

    // ---- the eyes ----

    // how far up the upper lid's edge is there, how far down the lower one's, by how far round the ball
    private float upper(float t) { return (0.50f + 0.06f * soft) * (float) Math.pow(Math.max(0f, M4.cos(1.18f * t)), 0.75f) - 0.05f * age; }
    private float lower(float t) { return -0.36f * (float) Math.pow(Math.max(0f, M4.cos(1.18f * t)), 0.85f) + 0.06f * smile; }

    private float ex, ez;

    private void ball(float turn, float up, float r, float[] p) {
        p[0] = ex + r * M4.sin(turn) * M4.cos(up);
        p[1] = EYE_Y + r * M4.sin(up);
        p[2] = ez - r * M4.cos(turn) * M4.cos(up);
    }

    private void eye(int s) {
        float[] p = new float[3];
        ex = s * EYE_X;
        ez = -0.0800f;
        m.of(Mesh.PLASTER, 0xEFE9E1, 0.18f, Mesh.PAINT);
        m.stone(ex, EYE_Y, ez, BALL, BALL, BALL, 2f, 0f, 1, 16);
        // the dark of it: a ring, its colour, the hole in it
        float[] far = {0.500f, 0.455f, 0.33f, 0.215f, 0.20f, 0f};
        int[] hue = {0x1E1814, Town.mix(iris, 0x120E0A, 0.45f), iris, Town.mix(iris, 0xC8A070, 0.25f), 0x070505, 0x070505};
        int n = 22, base = m.verts;
        m.of(Mesh.PLASTER, iris, 0.10f, Mesh.PAINT);
        for (int j = 0; j < far.length; j++) for (int i = 0; i <= n; i++) {
            float a = 6.28319f * i / n, sn = M4.sin(far[j]), x = sn * M4.cos(a), y = sn * M4.sin(a), z = -M4.cos(far[j]), q = BALL + 0.0003f;
            m.tint(hue[j]);
            m.corner(ex + q * x, EYE_Y + 0.0002f + q * y, ez + q * z, x, y, z, x * 0.02f, y * 0.02f);
        }
        for (int j = 0; j + 1 < far.length; j++) for (int i = 0; i < n; i++) {
            int q = base + j * (n + 1) + i;
            m.tri(q, q + n + 2, q + 1);
            m.tri(q, q + n + 1, q + n + 2);
        }
        m.of(Mesh.PLASTER, 0xFFFFFF, 0.05f, Mesh.PAINT);
        m.stone(ex - 0.0024f, EYE_Y + 0.0030f, ez - BALL - 0.0001f, 0.0013f, 0.0013f, 0.0006f, 2f, 0f, 1, 7);
        lid(true);
        lid(false);
        // the lashes: dark along the upper edge, a thin wet line along the lower one
        int k = 13;
        float[] up = new float[(k + 1) * 4], low = new float[(k + 1) * 4];
        for (int i = 0; i <= k; i++) {
            float t = -1.12f + 2.24f * i / k;
            ball(t, upper(t), BALL + 0.0012f, p);
            up[i * 4] = p[0]; up[i * 4 + 1] = p[1] - 0.0001f; up[i * 4 + 2] = p[2]; up[i * 4 + 3] = 0.0006f + 0.0005f * M4.cos(1.2f * t);
            ball(t, lower(t), BALL + 0.0009f, p);
            low[i * 4] = p[0]; low[i * 4 + 1] = p[1]; low[i * 4 + 2] = p[2]; low[i * 4 + 3] = 0.0004f;
        }
        m.of(Mesh.PLASTER, 0x1E1411, 0.7f, Mesh.CLOTH);
        m.pipe(up, 5);
        m.of(Mesh.PLASTER, Town.mix(skin, 0x8A3C34, 0.5f), 0.3f, Mesh.CLOTH);
        m.pipe(low, 4);
    }

    /** A lid: a shell over the ball from its edge back under the brow, or under the cheek. */
    private void lid(boolean top) {
        int n = 18, k = 7, base = m.verts;
        m.of(Mesh.PLASTER, skin, 0.5f, Mesh.CLOTH);
        float[] p = new float[3];
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float t = -1.45f + 2.9f * i / n, edge = top ? upper(t) : lower(t), w = j / (float) k, up = edge + ((top ? 1.35f : -1.35f) - edge) * w;
            // the fold over the upper one
            float r = BALL + 0.0010f + (top ? 0.0008f * bell(w - 0.55f, 0.18f) : 0.0006f * bell(w - 0.35f, 0.2f));
            ball(t, up, r, p);
            m.tint(Town.mix(skin, 0x8A4C3C, top ? 0.22f + 0.22f * bell(w - 0.42f, 0.10f) : 0.20f * (1f - w)));
            m.corner(p[0], p[1], p[2], p[0] - ex, p[1] - EYE_Y, p[2] - ez, 0.02f * t, 0.02f * up);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int q = base + j * (n + 1) + i;
            if (top) { m.tri(q, q + n + 2, q + 1); m.tri(q, q + n + 1, q + n + 2); }
            else { m.tri(q, q + 1, q + n + 2); m.tri(q, q + n + 2, q + n + 1); }
        }
    }

    /** A brow: short hairs, each lying outward along it. */
    private void brow(int s) {
        float[] p = new float[3], q = new float[3];
        m.of(Mesh.PLASTER, hair, 0.8f, Mesh.CLOTH);
        for (int i = 0; i < 26; i++) {
            float u = i / 25f, row = (i % 3 - 1) * 0.0012f * (1f - u), x = 0.0125f + 0.0345f * u, y = 1.7010f + 0.0050f * M4.sin(2.5f * u) - 0.0060f * u + row;
            on(s * x, y, 0.0006f, p);
            on(s * (x + 0.0062f), y + 0.0022f * (1f - 2.0f * u), 0.0010f, q);
            m.pipe(new float[]{p[0], p[1], p[2], 0.0009f, q[0], q[1], q[2], 0.0002f}, 4);
        }
    }

    /** On the skin in front, so far off it. */
    private void on(float x, float y, float off, float[] p) {
        ring(y);
        float t = (float) Math.asin(Math.max(-0.99f, Math.min(0.99f, x / r[2])));
        at(t, y, p);
        p[2] -= off;
    }

    private void ear(int s) {
        m.of(Mesh.PLASTER, Town.mix(skin, 0xCF6A56, 0.16f), 0.55f, Mesh.CLOTH);
        m.pipe(new float[]{s * 0.0735f, 1.668f, -0.010f, 0.0030f, s * 0.0800f, 1.682f, -0.004f, 0.0036f, s * 0.0845f, 1.684f, 0.008f, 0.0036f, s * 0.0845f, 1.668f, 0.013f, 0.0034f, s * 0.0800f, 1.648f, 0.006f, 0.0036f, s * 0.0755f, 1.636f, -0.003f, 0.0044f, s * 0.0725f, 1.640f, -0.008f, 0.0020f}, 7);
        m.of(Mesh.PLASTER, Town.mix(skin, 0x8A3C34, 0.34f), 0.6f, Mesh.CLOTH);
        m.stone(s * 0.0765f, 1.661f, 0.002f, 0.0040f, 0.0185f, 0.0095f, 2.2f, 0f, 1, 9);
    }
}
