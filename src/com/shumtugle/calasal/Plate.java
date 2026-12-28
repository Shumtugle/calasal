package com.shumtugle.calasal;

/**
 * The plate by the last house's door: a slab of pale stone on four studs. The name on it is cut by
 * a rule, letter by letter; where a language has a name of its own for the one who lives there, it is
 * written over that with a brush, in a hurry, and what is under it still shows. It looks along -z.
 */
final class Plate {
    static final float WIDE = 0.84f, HIGH = 0.50f;
    private final Mesh m;
    private float lay = 0.056f;

    private Plate(Mesh m) { this.m = m; }

    /** The slab with its cut name; and, if it is so called there, the other name over it. */
    static Mesh of(boolean brushed) {
        Plate p = new Plate(new Mesh());
        p.slab();
        p.cut(brushed ? 0.075f : 0f);
        if (brushed) p.brush();
        return p.m.trim();
    }

    private void slab() {
        float a = WIDE * 0.5f, b = HIGH * 0.5f;
        m.of(Mesh.PLASTER, 0xE8D9B8, 0.55f, Mesh.DULL);
        m.box(-a, -b, -0.045f, a, b, 0f);
        m.shade(1.06f);
        // its edge taken off all round
        m.box(-a + 0.012f, -b + 0.012f, -0.052f, a - 0.012f, b - 0.012f, -0.045f);
        m.of(Mesh.PLASTER, 0xB08A48, 0.3f, Mesh.METAL);
        for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0 ? -1f : 1f) * (a - 0.045f), y = (i < 2 ? -1f : 1f) * (b - 0.045f);
            int c = m.corner(x, y, -0.066f, 0f, 0f, -1f, 0f, 0f), last = -1;
            for (int k = 0; k <= 10; k++) {
                float t = 0.628318f * k;
                int e = m.corner(x + 0.015f * M4.cos(t), y + 0.015f * M4.sin(t), -0.053f, 0.7f * M4.cos(t), 0.7f * M4.sin(t), -0.7f, 0f, 0f);
                if (k > 0) m.tri(c, e, last);
                last = e;
            }
        }
    }

    // along the plate as one reads it, up from its middle
    private int at(float a, float b) { return m.corner(-a, b, -lay, 0f, 0f, -1f, a, b); }

    /** A piece with four corners, whichever way round they are told. */
    private void four(float a0, float b0, float a1, float b1, float a2, float b2, float a3, float b3) {
        float turn = (a1 - a0) * (b2 - b0) - (a2 - a0) * (b1 - b0) + (a2 - a0) * (b3 - b0) - (a3 - a0) * (b2 - b0);
        int p = at(a0, b0), q = at(a1, b1), r = at(a2, b2), s = at(a3, b3);
        if (turn > 0f) { m.tri(p, q, r); m.tri(p, r, s); } else { m.tri(p, r, q); m.tri(p, s, r); }
    }

    private void bar(float a0, float b0, float a1, float b1) { four(a0, b0, a1, b0, a1, b1, a0, b1); }

    /** The name as the workshop cuts it: all its letters by one measure. */
    private void cut(float up) {
        String name = "FREEDIE";
        float h = 0.150f, w = 0.080f, gap = 0.024f, s = 0.021f, all = -gap;
        for (int i = 0; i < name.length(); i++) all += (name.charAt(i) == 'I' ? s : w) + gap;
        // the cut's far side takes the light, its near side is in shade
        for (int pass = 0; pass < 2; pass++) {
            m.of(Mesh.PLASTER, pass == 0 ? 0xFFF8EA : 0x3A332B, 0.9f, Mesh.DULL);
            lay = pass == 0 ? 0.056f : 0.060f;
            float x = -all * 0.5f + (pass == 0 ? 0.003f : 0f), y = up - h * 0.5f - (pass == 0 ? 0.003f : 0f);
            for (int i = 0; i < name.length(); i++) {
                char c = name.charAt(i);
                bar(x, y, x + s, y + h);
                if (c == 'E' || c == 'F') {
                    bar(x + s, y + h - s, x + w * 0.92f, y + h);
                    bar(x + s, y + h * 0.5f - s * 0.4f, x + w * 0.78f, y + h * 0.5f + s * 0.6f);
                    if (c == 'E') bar(x + s, y, x + w * 0.92f, y + s);
                } else if (c == 'R') {
                    bow(x + s, y + h * 0.44f, w - s, h * 0.56f, s);
                    four(x + w * 0.42f, y + h * 0.46f, x + w * 0.42f + s * 1.2f, y + h * 0.46f, x + w, y, x + w - s * 1.25f, y);
                } else if (c == 'D') bow(x + s, y, w - s, h, s);
                x += (c == 'I' ? s : w) + gap;
            }
        }
    }

    /** Half a round on a stem: from its foot out and back to its top. */
    private void bow(float x, float y, float w, float h, float s) {
        int n = 14;
        float flat = Math.max(0f, w - h * 0.5f);
        bar(x, y, x + flat, y + s);
        bar(x, y + h - s, x + flat, y + h);
        float ra = w - flat, rb = h * 0.5f;
        for (int k = 0; k < n; k++) {
            float t = -1.5708f + 3.14159f * k / n, u = -1.5708f + 3.14159f * (k + 1) / n;
            four(x + flat + ra * M4.cos(t), y + rb + rb * M4.sin(t), x + flat + ra * M4.cos(u), y + rb + rb * M4.sin(u), x + flat + (ra - s) * M4.cos(u), y + rb + (rb - s) * M4.sin(u), x + flat + (ra - s) * M4.cos(t), y + rb + (rb - s) * M4.sin(t));
        }
    }

    // the brush: each stroke places one after another along it, how broad it is there; from the left, up from the letters' foot
    private static final float[][] STROKES = {
            // the first letter: a stem with a tail, a ring laid through it at one go
            {0.150f, 0.335f, 0.020f, 0.147f, 0.250f, 0.034f, 0.140f, 0.130f, 0.036f, 0.130f, 0.010f, 0.030f, 0.118f, -0.080f, 0.012f},
            {0.140f, 0.262f, 0.018f, 0.075f, 0.268f, 0.030f, 0.030f, 0.205f, 0.034f, 0.045f, 0.135f, 0.032f, 0.120f, 0.110f, 0.026f, 0.205f, 0.135f, 0.032f, 0.245f, 0.195f, 0.034f, 0.220f, 0.258f, 0.030f, 0.155f, 0.268f, 0.014f},
            // the second: down, up again and over its bowl
            {0.290f, 0.165f, 0.016f, 0.292f, 0.080f, 0.032f, 0.282f, -0.030f, 0.030f, 0.268f, -0.100f, 0.010f},
            {0.288f, 0.060f, 0.014f, 0.312f, 0.135f, 0.026f, 0.350f, 0.160f, 0.030f, 0.380f, 0.115f, 0.032f, 0.368f, 0.045f, 0.030f, 0.325f, 0.018f, 0.022f, 0.288f, 0.045f, 0.010f},
            // the third: two downs with a hook between
            {0.420f, 0.160f, 0.016f, 0.416f, 0.090f, 0.032f, 0.424f, 0.028f, 0.030f, 0.455f, 0.020f, 0.022f, 0.498f, 0.085f, 0.016f, 0.516f, 0.160f, 0.026f, 0.508f, 0.080f, 0.034f, 0.514f, 0.022f, 0.028f, 0.545f, 0.024f, 0.012f},
            // the fourth: a round, and its tail thrown up and back
            {0.655f, 0.150f, 0.014f, 0.605f, 0.158f, 0.028f, 0.570f, 0.100f, 0.034f, 0.590f, 0.030f, 0.030f, 0.640f, 0.028f, 0.026f, 0.672f, 0.090f, 0.032f, 0.655f, 0.175f, 0.032f, 0.600f, 0.245f, 0.030f, 0.605f, 0.300f, 0.026f, 0.680f, 0.315f, 0.010f},
            // the last: a round, a down, and the brush leaves the stone
            {0.800f, 0.145f, 0.016f, 0.750f, 0.160f, 0.028f, 0.712f, 0.095f, 0.034f, 0.730f, 0.028f, 0.030f, 0.780f, 0.050f, 0.022f, 0.808f, 0.150f, 0.026f, 0.804f, 0.080f, 0.034f, 0.818f, 0.022f, 0.030f, 0.870f, 0.036f, 0.022f, 0.930f, 0.085f, 0.005f}};

    private void brush() {
        lay = 0.065f;
        for (int k = 0; k < STROKES.length; k++) {
            m.of(Mesh.PLASTER, 0xC23A22, 0.38f, Mesh.PAINT);
            stroke(STROKES[k]);
            lay += 0.0008f;
        }
        // one drop that ran
        m.of(Mesh.PLASTER, 0xC23A22, 0.38f, Mesh.PAINT);
        stroke(new float[]{0.424f, 0.020f, 0.012f, 0.425f, -0.020f, 0.010f, 0.424f, -0.052f, 0.014f, 0.424f, -0.060f, 0.008f});
    }

    /** One stroke, smooth through all its places. */
    private void stroke(float[] p) {
        int n = p.length / 3, each = 9;
        float pa = 0f, pb = 0f, qa = 0f, qb = 0f;
        float[] o = new float[3], e = new float[3];
        for (int i = 0; i <= (n - 1) * each; i++) {
            on(p, n, i / (float) each, o);
            on(p, n, Math.min(n - 1f, i / (float) each + 0.05f), e);
            float[] f = new float[3];
            on(p, n, Math.max(0f, i / (float) each - 0.05f), f);
            float da = e[0] - f[0], db = e[1] - f[1], l = Math.max(1e-5f, (float) Math.sqrt(da * da + db * db)), w = o[2] * 0.5f * (1f + 0.07f * M4.sin(i * 2.3f + p[0] * 40f));
            float na = -db / l * w, nb = da / l * w;
            // written small, a little uphill, across the middle of the slab
            float a0 = o[0] + na, b0 = o[1] + nb, a1 = o[0] - na, b1 = o[1] - nb, c = 0.996f, s = 0.087f, k = 0.78f, ma = 0.49f, mb = 0.205f;
            float a = ((a0 - ma) * c - (b0 - mb) * s) * k, b = ((a0 - ma) * s + (b0 - mb) * c) * k, a2 = ((a1 - ma) * c - (b1 - mb) * s) * k, b2 = ((a1 - ma) * s + (b1 - mb) * c) * k;
            if (i > 0) four(pa, pb, a, b, a2, b2, qa, qb);
            pa = a; pb = b; qa = a2; qb = b2;
        }
    }

    private static void on(float[] p, int n, float t, float[] o) {
        int i = Math.min(n - 2, (int) t);
        float u = t - i;
        for (int k = 0; k < 3; k++) {
            float a = p[Math.max(0, i - 1) * 3 + k], b = p[i * 3 + k], c = p[(i + 1) * 3 + k], d = p[Math.min(n - 1, i + 2) * 3 + k];
            o[k] = 0.5f * (2f * b + (c - a) * u + (2f * a - 5f * b + 4f * c - d) * u * u + (3f * b - a - 3f * c + d) * u * u * u);
        }
        o[2] = Math.max(0.003f, o[2]);
    }
}
