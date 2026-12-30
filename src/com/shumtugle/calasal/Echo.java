package com.shumtugle.calasal;

/**
 * The empty hall over the ice, for the ear: whatever sounds in it comes back off boards, wood and a
 * round roof, thinner and later each time. First two or three plain answers from the far walls,
 * then a tail of eight loops of unlike length, dulled a little on each round.
 */
final class Echo {
    private static final int[] LOOPS = {2473, 2767, 3217, 3557, 3907, 4127, 4481, 4967}, SPREAD = {601, 211};
    private static final int[] WALLS = {1720, 2390, 3110, 4480};
    private static final float[] BACK = {0.42f, 0.34f, 0.26f, 0.20f};
    private final float[][] loop = new float[LOOPS.length][], over = new float[SPREAD.length * 2][];
    private final float[] dull = new float[LOOPS.length], past = new float[1 << 13];
    private final int[] at = new int[LOOPS.length], to = new int[SPREAD.length * 2];
    private int now;
    private float low;
    float left, right;

    Echo() {
        for (int i = 0; i < loop.length; i++) loop[i] = new float[LOOPS[i]];
        for (int i = 0; i < over.length; i++) over[i] = new float[SPREAD[i / 2] + (i % 2) * 23];
    }

    /** One sample into the hall; what comes back, into left and right. */
    void feed(float in) {
        // nothing that does not swing: it would only pile up
        low += (in - low) * 0.004f;
        in -= low;
        past[now] = in;
        float first = 0f, second = 0f;
        for (int i = 0; i < WALLS.length; i++) {
            float b = past[now - WALLS[i] & past.length - 1] * BACK[i];
            if (i % 2 == 0) first += b; else second += b;
        }
        now = now + 1 & past.length - 1;
        float send = (in + first + second) * 0.16f, a = 0f, b = 0f;
        for (int i = 0; i < loop.length; i++) {
            float[] l = loop[i];
            float o = l[at[i]];
            dull[i] += (o - dull[i]) * 0.52f;
            l[at[i]] = send + dull[i] * 0.825f + 1e-18f;
            if (++at[i] == l.length) at[i] = 0;
            if (i % 2 == 0) a += o; else b += o;
        }
        left = first * 0.8f + second * 0.3f + spread(spread(a, 0), 2);
        right = second * 0.8f + first * 0.3f + spread(spread(b, 1), 3);
    }

    private float spread(float x, int k) {
        float[] l = over[k];
        float o = l[to[k]], y = o - 0.6f * x;
        l[to[k]] = x + 0.6f * y;
        if (++to[k] == l.length) to[k] = 0;
        return y;
    }
}
