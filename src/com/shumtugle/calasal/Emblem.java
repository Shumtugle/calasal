package com.shumtugle.calasal;

/**
 * The town's crest, as a thing: a shield with three towers of brick over it; on it a letter laid of
 * brick, a lamp within, its beam out over the sea. Flat pieces, one just before another; it looks
 * along -z.
 */
final class Emblem {
    private static final float[][] CUT = cuts();
    private final Mesh m;
    private final float x, y, z, k;
    private int lay;

    private Emblem(Mesh m, float x, float y, float z, float high) {
        this.m = m;
        this.x = x;
        this.y = y;
        this.z = z;
        k = high / 520f;
    }

    /** Its middle there, so high all in all. */
    static void put(Mesh m, float x, float y, float z, float high) { new Emblem(m, x, y, z, high).draw(); }

    // no two of the letter's bricks are quite alike
    private static float[][] cuts() {
        float[] w = {0.93f, 1.01f, 0.96f, 1.03f, 1.05f, 0.94f, 0.92f};
        float all = 0f, a = 42f;
        for (float f : w) all += f;
        float[][] o = new float[w.length][2];
        for (int i = 0; i < w.length; i++) { o[i][0] = a; a += 276f * w[i] / all; o[i][1] = a; }
        return o;
    }

    private void of(int color, int flag) {
        m.of(Mesh.PLASTER, color, 0.42f, flag);
        lay++;
    }

    private int at(float a, float b) { return m.corner(x - (a - 256f) * k, y - (b - 312f) * k, z - 0.011f * lay * Math.max(1f, k * 260f), 0f, 0f, -1f, a * 0.01f, b * 0.01f); }

    /** A round about its own middle: places, two numbers each, any way about. */
    private void fan(float[] p, float ca, float cb) {
        int c = at(ca, cb), n = p.length / 2, first = -1, last = -1;
        float turn = 0f;
        for (int i = 0; i < n; i++) { int j = (i + 1) % n; turn += p[i * 2] * p[j * 2 + 1] - p[j * 2] * p[i * 2 + 1]; }
        for (int i = 0; i <= n; i++) {
            int e = i == n ? first : at(p[i * 2], p[i * 2 + 1]);
            if (i == 0) first = e; else if (turn < 0f) m.tri(c, last, e); else m.tri(c, e, last);
            last = e;
        }
    }

    private void four(float a0, float b0, float a1, float b1, float a2, float b2, float a3, float b3) { fan(new float[]{a0, b0, a1, b1, a2, b2, a3, b3}, (a0 + a1 + a2 + a3) / 4f, (b0 + b1 + b2 + b3) / 4f); }

    private static float bend(float a, float b, float c, float d, float t) { float s = 1f - t; return s * s * s * a + 3f * s * s * t * b + 3f * s * t * t * c + t * t * t * d; }

    /** The shield's edge, drawn in toward its middle by so much. */
    private static float[] shield(float in) {
        int n = 12;
        float[] o = new float[(2 + 2 * n + 1) * 2];
        int q = 0;
        o[q++] = 40f; o[q++] = 96f; o[q++] = 472f; o[q++] = 96f;
        for (int i = 0; i <= n; i++) { float t = i / (float) n; o[q++] = bend(472f, 472f, 380f, 256f, t); o[q++] = bend(330f, 440f, 512f, 560f, t); }
        for (int i = 1; i <= n; i++) { float t = i / (float) n; o[q++] = bend(256f, 132f, 40f, 40f, t); o[q++] = bend(560f, 512f, 440f, 330f, t); }
        for (int i = 0; i < o.length; i += 2) { o[i] = 256f + (o[i] - 256f) * (1f - in); o[i + 1] = 300f + (o[i + 1] - 300f) * (1f - in); }
        return o;
    }

    private void draw() {
        float[] towers = {104f, 58f, 256f, 78f, 408f, 58f};
        of(0xC8452C, Mesh.PAINT);
        for (int i = 0; i < 6; i += 2) {
            float c = towers[i], h = towers[i + 1];
            four(c - 46f, 104f, c - 41f, 116f - h, c + 41f, 116f - h, c + 46f, 104f);
            for (int j = -1; j <= 1; j++) four(c + j * 31f - 10f, 118f - h, c + j * 31f - 10f, 104f - h, c + j * 31f + 10f, 104f - h, c + j * 31f + 10f, 118f - h);
        }
        of(0xD9A344, Mesh.PAINT);
        fan(shield(0f), 256f, 300f);
        of(0x0F2F3A, Mesh.PAINT);
        float[] s = shield(0.055f);
        fan(s, 256f, 300f);
        of(0xFFC04D, Mesh.LAMP);
        four(236f, 242f, 460f, 194f, 460f, 312f, 236f, 264f);
        of(0xFFE9AE, Mesh.LAMP);
        four(236f, 247f, 460f, 221f, 460f, 285f, 236f, 259f);
        // the sea, under a line of foam, as far as the shield goes
        for (int pass = 0; pass < 2; pass++) {
            of(pass == 0 ? 0x081A21 : 0xFFF8EA, Mesh.PAINT);
            float pa = 0f, pt = 0f, pb = 0f;
            boolean any = false;
            for (int i = 0; i <= 24; i++) {
                float a = 53f + 406f * i / 24f, t = 398f - 13f * M4.sin(a * 0.0135f + 2.5f), b = foot(s, a);
                if (b < t + 2f) { any = false; continue; }
                if (any) { if (pass == 0) four(pa, pt, pa, pb, a, b, a, t); else four(pa, pt - 5f, pa, pt + 6f, a, t + 6f, a, t - 5f); }
                pa = a; pt = t; pb = b;
                any = true;
            }
        }
        of(0xD9A344, Mesh.PAINT);
        for (int r = 0; r < 2; r++) for (int i = 0, n = r == 0 ? 20 : 11; i < n; i++) {
            float a = 256f + (i - n * 0.5f) * 13.6f, c = a + 13.6f, b = 452f + 42f * r - 8f * M4.sin(a * 0.0462f), d = 452f + 42f * r - 8f * M4.sin(c * 0.0462f);
            four(a, b - 5f, a, b + 5f, c, d + 5f, c, d - 5f);
        }
        letter(236f, 253f, 116f);
        of(0xFFB52E, Mesh.LAMP);
        disc(236f, 253f, 29f);
        of(0xFFF3CF, Mesh.LAMP);
        disc(236f, 253f, 17f);
    }

    /** How low the shield's edge is there. */
    private static float foot(float[] s, float a) {
        float o = 0f;
        for (int i = 0, n = s.length / 2; i < n; i++) {
            int j = (i + 1) % n;
            float p = s[i * 2], q = s[j * 2];
            if (p != q && a >= Math.min(p, q) && a <= Math.max(p, q)) o = Math.max(o, s[i * 2 + 1] + (s[j * 2 + 1] - s[i * 2 + 1]) * (a - p) / (q - p));
        }
        return o;
    }

    private void disc(float a, float b, float r) {
        float[] p = new float[36];
        for (int i = 0; i < 18; i++) { p[i * 2] = a + r * M4.cos(i * 0.349066f); p[i * 2 + 1] = b + r * M4.sin(i * 0.349066f); }
        fan(p, a, b);
    }

    private static final int[] DARK = {0x8E8371, 0x99301F, 0x8E2A1A, 0x8E8371, 0x8E2A1A, 0x99301F, 0x8E8371}, LIGHT = {0xF1E6CF, 0xDE5533, 0xE8603A, 0xF1E6CF, 0xE8603A, 0xDE5533, 0xF1E6CF};

    private void letter(float a, float b, float r) {
        for (int pass = 0; pass < 2; pass++) {
            lay++;
            for (int i = 0; i < CUT.length; i++) {
                m.of(Mesh.PLASTER, pass == 0 ? DARK[i] : LIGHT[i], 0.6f, Mesh.PAINT);
                float r0 = 0.505f * r, r1 = pass == 0 ? r : 0.79f * r, g0 = 3.4f, g1 = 1.9f;
                int n = 6;
                float[] p = new float[(n + 1) * 4];
                for (int j = 0; j <= n; j++) {
                    float o = (CUT[i][0] + g1 + (CUT[i][1] - CUT[i][0] - 2f * g1) * j / n) * 0.0174533f, in = (CUT[i][1] - g0 - (CUT[i][1] - CUT[i][0] - 2f * g0) * j / n) * 0.0174533f;
                    p[j * 2] = a + r1 * M4.cos(o);
                    p[j * 2 + 1] = b - r1 * M4.sin(o);
                    p[(n + 1 + j) * 2] = a + r0 * M4.cos(in);
                    p[(n + 1 + j) * 2 + 1] = b - r0 * M4.sin(in);
                }
                float mid = (CUT[i][0] + CUT[i][1]) * 0.5f * 0.0174533f;
                fan(p, a + (r0 + r1) * 0.5f * M4.cos(mid), b - (r0 + r1) * 0.5f * M4.sin(mid));
            }
        }
    }
}
