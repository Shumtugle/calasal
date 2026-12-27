package com.shumtugle.calasal;

/**
 * The streets of the town as lines, and the hill it stands on. An avenue goes up from the sea, two
 * streets cross it, a lane of long steps joins them, another runs behind the shore's row; none of them straight. How near a street's
 * middle a place is decides what is laid there: asphalt, a kerb, a pavement, a yard.
 */
final class Ways {
    static final int AVENUE = 0, SECOND = 1, THIRD = 2, LANE = 3, BACK = 4;
    /** Half the roadway of each; from its middle to the houses' fronts. */
    static final float[] HALF = {3.8f, 2.9f, 2.9f, -9f, -9f}, WIDE = {7.3f, 5.4f, 5.4f, 2.0f, 4.6f};
    private static final float[][] MARKS = {
            {-1.0f, -8f, -1.0f, 14f, -4f, 34f, -14f, 70f, -26f, 108f, -36f, 142f, -46f, 172f, -60f, 208f},
            {-172f, 84f, -142f, 87f, -112f, 87f, -80f, 83f, -46f, 76f, -14f, 70f, 16f, 62f, 40f, 59f, 66f, 60f},
            {-176f, 158f, -148f, 163f, -120f, 162f, -92f, 156f, -64f, 149f, -36f, 142f, -8f, 134f, 18f, 130f, 44f, 131f, 68f, 134f},
            {-60f, 79f, -64f, 96f, -72f, 116f, -76f, 134f, -80f, 153f},
            // behind the shore's row, paved from wall to wall
            {-237f, 29.7f, -180f, 29.9f, -120f, 30.6f, -60f, 30.2f, 0f, 30f, 60f, 30.5f, 100f, 30.1f, 127.6f, 29.8f}};
    /** Each line, close-set: x, z, the way along it, how far along; five numbers a point, a meter and a half or so apart. */
    static final float[][] LINE = new float[MARKS.length][];
    private static final int RUN = 8;
    private static final float[][] ROUND = new float[MARKS.length][];
    /** How far one may go: as far as the streets are done. */
    static final float EAST = -142f, WEST = 40f, NORTH = 186f;

    // how near the roadway each half meter is; under 0, on it
    private static final float X0 = -200f, Z0 = 4f, STEP = 0.5f;
    private static final int NX = 672, NZ = 424;
    private static final float[] ROADWAY = new float[NX * NZ];

    static {
        for (int i = 0; i < MARKS.length; i++) LINE[i] = through(MARKS[i]);
        for (int i = 0; i < MARKS.length; i++) ROUND[i] = rounds(LINE[i]);
        // only on which side of the roadway's edge a place is matters there: a piece that lies clear of any edge is settled by its middle
        int n = 8;
        for (int j = 0; j < NZ; j += n) for (int i = 0; i < NX; i += n) {
            float half = (n - 1) * 0.5f, d = road(X0 + (i + half) * STEP, Z0 + (j + half) * STEP);
            boolean clear = Math.abs(d) > (half + 1f) * STEP * 1.4143f + 0.1f;
            for (int q = j; q < Math.min(j + n, NZ); q++) for (int p = i; p < Math.min(i + n, NX); p++) ROADWAY[q * NX + p] = clear ? d : road(X0 + p * STEP, Z0 + q * STEP);
        }
    }

    /** For every few pieces of a line together, a circle round them: its middle, its radius. */
    private static float[] rounds(float[] l) {
        int n = l.length / 5 - 1, m = (n + RUN - 1) / RUN;
        float[] o = new float[m * 3];
        for (int g = 0; g < m; g++) {
            int a = g * RUN, b = Math.min(n, a + RUN);
            float x = (l[a * 5] + l[b * 5]) * 0.5f, z = (l[a * 5 + 1] + l[b * 5 + 1]) * 0.5f, r = 0f;
            for (int i = a; i <= b; i++) r = Math.max(r, (float) Math.hypot(l[i * 5] - x, l[i * 5 + 1] - z));
            o[g * 3] = x;
            o[g * 3 + 1] = z;
            o[g * 3 + 2] = r + 0.01f;
        }
        return o;
    }

    private Ways() { }

    /** A smooth line through the marks. */
    private static float[] through(float[] p) {
        int n = p.length / 2, k = 0;
        float[] o = new float[n * 40 * 5];
        for (int i = 0; i + 1 < n; i++) {
            int a = Math.max(0, i - 1) * 2, b = i * 2, c = b + 2, d = Math.min(n - 1, i + 2) * 2;
            float dx = p[c] - p[b], dz = p[c + 1] - p[b + 1];
            int m = Math.max(2, Math.round((float) Math.sqrt(dx * dx + dz * dz) / 1.5f));
            for (int s = 0; s < (i + 2 == n ? m + 1 : m); s++) {
                float u = s / (float) m, u2 = u * u, u3 = u2 * u;
                for (int q = 0; q < 2; q++) {
                    float m0 = (p[c + q] - p[a + q]) * (a == b ? 1f : 0.5f), m1 = (p[d + q] - p[b + q]) * (d == c ? 1f : 0.5f);
                    o[k * 5 + q] = (2 * u3 - 3 * u2 + 1) * p[b + q] + (u3 - 2 * u2 + u) * m0 + (3 * u2 - 2 * u3) * p[c + q] + (u3 - u2) * m1;
                }
                k++;
            }
        }
        o = java.util.Arrays.copyOf(o, k * 5);
        for (int i = 0; i < k; i++) {
            int a = Math.max(0, i - 1) * 5, b = Math.min(k - 1, i + 1) * 5;
            float dx = o[b] - o[a], dz = o[b + 1] - o[a + 1], l = (float) Math.sqrt(dx * dx + dz * dz);
            o[i * 5 + 2] = dx / l;
            o[i * 5 + 3] = dz / l;
            if (i > 0) {
                dx = o[i * 5] - o[i * 5 - 5];
                dz = o[i * 5 + 1] - o[i * 5 - 4];
                o[i * 5 + 4] = o[i * 5 - 1] + (float) Math.sqrt(dx * dx + dz * dz);
            }
        }
        return o;
    }

    static float length(int line) { return LINE[line][LINE[line].length - 1]; }

    /** So far along a line: x, z, the way there, into o. */
    static void at(int line, float s, float[] o) {
        float[] l = LINE[line];
        int n = l.length / 5, lo = 0, hi = n - 2;
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (l[mid * 5 + 4] <= s) lo = mid; else hi = mid - 1;
        }
        float a = l[lo * 5 + 4], b = l[lo * 5 + 9], k = (s - a) / (b - a);
        for (int q = 0; q < 4; q++) o[q] = l[lo * 5 + q] + (l[lo * 5 + 5 + q] - l[lo * 5 + q]) * k;
    }

    /** How far a place is from a line's middle; how far along the nearest of it is, into o, if asked. */
    static float from(int line, float x, float z, float[] o) {
        float[] l = LINE[line];
        float best = 1e9f, along = 0f, most = 1e9f;
        // no farther than the far side of the nearest circle: circles all beyond that are passed by
        float[] c = ROUND[line];
        for (int g = 0; g < c.length; g += 3) {
            float dx = c[g] - x, dz = c[g + 1] - z;
            most = Math.min(most, (float) Math.sqrt(dx * dx + dz * dz) + c[g + 2]);
        }
        for (int g = 0; g < c.length; g += 3) {
            float gx = c[g] - x, gz = c[g + 1] - z, reach = most + c[g + 2] + 0.01f;
            if (gx * gx + gz * gz > reach * reach) continue;
            for (int i = g / 3 * RUN * 5, end = Math.min(l.length - 5, i + RUN * 5); i < end; i += 5) {
                float ax = l[i], az = l[i + 1], dx = l[i + 5] - ax, dz = l[i + 6] - az, ex = x - ax, ez = z - az;
                float t = Math.max(0f, Math.min(1f, (ex * dx + ez * dz) / (dx * dx + dz * dz)));
                ex -= dx * t;
                ez -= dz * t;
                float d = ex * ex + ez * ez;
                if (d < best) {
                    best = d;
                    along = l[i + 4] + (l[i + 9] - l[i + 4]) * t;
                }
            }
        }
        if (o != null) o[0] = along;
        return (float) Math.sqrt(best);
    }

    private static float less(float a, float b, float k) {
        float h = Math.max(k - Math.abs(a - b), 0f) / k;
        return Math.min(a, b) - h * h * k * 0.25f;
    }

    /** How far a place is from the nearest roadway's edge, the corners where two meet rounded; under 0, on it. */
    static float road(float x, float z) {
        float d = Math.abs(z) - Land.ROAD;
        for (int i = 0; i < LINE.length; i++) if (HALF[i] > 0f) d = less(d, from(i, x, z, null) - HALF[i], 7f);
        return d;
    }

    /** How far from the houses' line of the nearest street; under 0, on the street. */
    static float front(float x, float z) {
        float d = 1e9f;
        for (int i = 0; i < LINE.length; i++) d = Math.min(d, from(i, x, z, null) - WIDE[i]);
        return d;
    }

    /** How far aside of the nearest roadway's middle, as on the wide shore road. */
    static float aside(float x, float z) {
        float d = Math.abs(z);
        for (int i = 0; i < LINE.length; i++) if (HALF[i] > 0f) d = Math.min(d, from(i, x, z, null) / HALF[i] * Land.ROAD);
        return d;
    }

    /** The hill the town goes up: level by the shore. */
    static float hill(float x, float z) {
        if (z < 18f) return Land.WALK;
        float d = z - 38f;
        return Land.WALK + 0.046f * (d + (float) Math.sqrt(d * d + 144f)) * Noise.step(18f, 38f, z) + 1.1f * M4.sin(x / 52f + 0.5f) * Noise.step(44f, 96f, z);
    }

    /** What one walks on north of the shore road's middle. */
    static float top(float x, float z) {
        float u = (x - X0) / STEP, v = (z - Z0) / STEP;
        boolean on = z < Land.ROAD;
        if (u >= 0f && v >= 0f && u < NX - 1 && v < NZ - 1) {
            int i = (int) u, j = (int) v, o = j * NX + i;
            u -= i;
            v -= j;
            on = (ROADWAY[o] * (1f - u) + ROADWAY[o + 1] * u) * (1f - v) + (ROADWAY[o + NX] * (1f - u) + ROADWAY[o + NX + 1] * u) * v < 0f;
        }
        return hill(x, z) - (on ? Land.WALK - Land.STREET : 0f);
    }
}
