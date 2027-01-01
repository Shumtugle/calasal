package com.shumtugle.calasal;

/**
 * The streets of the town as lines, and the hill it stands on. An avenue goes up from the sea, two
 * streets cross it, a lane of long steps joins them, another runs behind the shore's row; none of them straight. How near a street's
 * middle a place is decides what is laid there: asphalt, a kerb, a pavement, a yard.
 * The town grows piece by piece: a piece is a few lines, how far round them it is done, and a river
 * or a bridge if it has one. The first is the quarter by the sea; the second the road home, east over
 * the river and up onto the terrace; the third the upper town, on the level over the first: broad
 * and nearly straight, and a second bridge from it to the terrace; the fourth what lay
 * between the three, shut: a street from the avenue by the town hall down to the river, a bridge for those on foot, a garden
 * up to the terrace, and a lane through the middle of the upper town.
 */
final class Ways {
    static final int AVENUE = 0, SECOND = 1, THIRD = 2, LANE = 3, BACK = 4;
    /** The road home: over the bridge to the terrace, and up to the house. The boulevard, on up from the avenue; one down from the terrace to the shore, for cars alone. The river, between its quays. */
    static final int BRIDGE = 5, HOME = 6, BOULEVARD = 7, DOWN = 8, RIVER = 9;
    /** The upper town's: the street across the boulevard, the one that goes round by the north, the way over the second bridge to the terrace. */
    static final int UPPER = 10, GATES = 11, HIGH = 12;
    /** The fourth piece's: the street by the town hall to the river; over it on foot and up through the garden to the terrace; the lane in the middle of the upper town. */
    static final int HALLS = 13, GARDEN = 14, COURT = 15;
    /** The road round the cape, to the east (see Cape). */
    static final int CAPE = 16;
    /** The three that go over the river. */
    static final int[] OVER = {BRIDGE, HIGH, GARDEN};
    /** Half the roadway of each; from its middle to the houses' fronts. */
    static final float[] HALF = {3.8f, 2.9f, 2.9f, -9f, -9f, 2.9f, 2.7f, 6f, 2.9f, -9f, 5f, 4f, 2.9f, 2.9f, -9f, -9f, Cape.HALF}, WIDE = {7.3f, 5.4f, 5.4f, 2.0f, 4.6f, 5.4f, 4.6f, 9.2f, 5.4f, 12f, 8f, 6.9f, 5.4f, 5.6f, 2.5f, 2.3f, 6.6f};
    /** Half the river's channel; how deep it is; how wide the bridge is, half; how much the river falls at a weir. */
    static final float CHANNEL = 8f, DEEP = 1.0f, DECK = 5.05f, WEIR = 2.2f;
    private static final float[][] MARKS = {
            {-1.0f, -8f, -1.0f, 14f, -4f, 34f, -14f, 70f, -26f, 108f, -36f, 142f, -46f, 172f, -60f, 208f},
            {-172f, 84f, -142f, 87f, -112f, 87f, -80f, 83f, -46f, 76f, -14f, 70f, 16f, 62f, 40f, 59f, 66f, 60f},
            {-176f, 158f, -148f, 163f, -120f, 162f, -92f, 156f, -64f, 149f, -36f, 142f, -8f, 134f, 18f, 130f, 44f, 131f, 68f, 134f},
            {-60f, 79f, -64f, 96f, -72f, 116f, -76f, 134f, -80f, 153f},
            // behind the shore's row, paved from wall to wall
            {-237f, 29.7f, -180f, 29.9f, -120f, 30.6f, -60f, 30.2f, 0f, 30f, 60f, 30.5f, 100f, 30.1f, 127.6f, 29.8f},
            {-176f, 158f, -206f, 151f, -232f, 152f, -258f, 157.5f, -288f, 163f, -318f, 168f, -338f, 174f},
            {-338f, 174f, -349f, 190f, -367f, 208f, -390f, 222f, -403f, 228f},
            {-60f, 208f, -64f, 238f, -62f, 270f, -50f, 308f, -36f, 342f, -15f, 379f, 6f, 414f, 30f, 452f, 52f, 488f, 66f, 520f},
            {-338f, 174f, -334f, 152f, -327f, 126f, -318f, 100f, -311f, 74f, -304f, 46f, -299f, 22f, -297f, 3f},
            {-176f, 352f, -216f, 296f, -238f, 240f, -248f, 200f, -257f, 158f, -266f, 122f, -272f, 92f, -274f, 64f},
            {150f, 352f, 124f, 337f, 92f, 328f, 30f, 331f, -36f, 342f, -96f, 327f, -148f, 304f, -180f, 300f},
            {150f, 352f, 166f, 376f, 164f, 408f, 138f, 432f, 104f, 441f, 66f, 435f, 6f, 414f, -50f, 402f, -84f, 372f, -96f, 327f},
            {-180f, 300f, -208f, 308f, -238f, 322f, -270f, 334f, -302f, 340f, -334f, 336f, -360f, 318f, -376f, 290f, -385f, 260f, -391f, 236f},
            {-60f, 208f, -78f, 211f, -100f, 219f, -124f, 227f, -152f, 232f, -184f, 235f, -208f, 235.5f, -224f, 235f},
            {-222f, 235f, -239f, 234f, -254f, 232f, -272f, 224f, -292f, 221f, -310f, 211f, -330f, 209f, -353f, 194.5f},
            {92f, 328f, 95f, 348f, 88f, 370f, 91f, 394f, 84f, 416f, 87f, 439f},
            {-296f, 0f, -318f, 0f, -344f, -9f, -373f, -37f, -397f, -80f, -421f, -128f, -453f, -176f, -497f, -213f, -548f, -229f, -597f, -213f, -627f, -174f, -630f, -126f, -611f, -80f, -594f, -32f, -592f, 16f, -610f, 60f, -648f, 96f, -700f, 118f}};
    /** Round the fourth piece: x, z; its corners lie on the streets of the others, so that nothing is left between. */
    private static final float[] MIDDLE = {-62f, 196f, -62f, 262f, -70f, 316f, -104f, 324f, -148f, 304f, -180f, 300f, -238f, 322f, -302f, 340f, -360f, 318f, -376f, 290f, -391f, 236f, -390f, 222f, -367f, 208f, -338f, 174f, -288f, 163f, -232f, 152f, -176f, 158f, -120f, 162f, -100f, 176f};
    /** What is done of the second piece: so far round its lines; and only laid, for the eye, so much farther. */
    private static final float ROUND_BRIDGE = 33f, ROUND_HOME = 28f, ROUND_DOWN = 17f, ROUND_UPPER = 40f, ROUND_HIGH = 26f, LAID = 9f, SEAM = 22f;
    /** Each line, close-set: x, z, the way along it, how far along; five numbers a point, a meter and a half or so apart. */
    static final float[][] LINE = new float[MARKS.length][];
    private static final int RUN = 8;
    private static final float[][] ROUND = new float[MARKS.length][], BOX = new float[MARKS.length][];
    /** How far one may go: as far as the streets are done. */
    static final float EAST = -142f, WEST = 40f, NORTH = 186f;

    // how near the roadway each half meter is; under 0, on it
    private static final float X0 = -440f, Z0 = 4f, STEP = 0.5f;
    private static final int NX = 1304, NZ = 1064;
    private static final float[] ROADWAY = new float[NX * NZ];

    static {
        for (int i = 0; i < MARKS.length; i++) LINE[i] = through(MARKS[i]);
        for (int i = 0; i < MARKS.length; i++) {
            ROUND[i] = rounds(LINE[i]);
            float[] b = BOX[i] = new float[]{1e9f, 1e9f, -1e9f, -1e9f};
            for (int k = 0; k < LINE[i].length; k += 5) {
                b[0] = Math.min(b[0], LINE[i][k]);
                b[1] = Math.min(b[1], LINE[i][k + 1]);
                b[2] = Math.max(b[2], LINE[i][k]);
                b[3] = Math.max(b[3], LINE[i][k + 1]);
            }
        }
        pools();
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
    static float[] through(float[] p) {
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

    /** No nearer to a line than this: how far from the box round it. */
    private static float off(int line, float x, float z) {
        float[] b = BOX[line];
        float dx = Math.max(0f, Math.max(b[0] - x, x - b[2])), dz = Math.max(0f, Math.max(b[1] - z, z - b[3]));
        return dx == 0f ? dz : dz == 0f ? dx : (float) Math.sqrt(dx * dx + dz * dz);
    }

    private static float less(float a, float b, float k) {
        float h = Math.max(k - Math.abs(a - b), 0f) / k;
        return Math.min(a, b) - h * h * k * 0.25f;
    }

    /** How far a place is from the nearest roadway's edge, the corners where two meet rounded; under 0, on it. */
    static float road(float x, float z) {
        float d = Math.abs(z) - Land.ROAD;
        for (int i = 0; i < LINE.length; i++) if (HALF[i] > 0f && off(i, x, z) - HALF[i] < d + 7f) d = less(d, from(i, x, z, null) - HALF[i], 7f);
        return x < -380f ? less(d, roundel(x, z) - 6.0f, 3f) : d;
    }

    /** The round place before the last house of the road home: how far along it, how far a spot is from its middle. */
    static final float ROUNDEL_AT = 77f;
    private static float roundX, roundZ;

    private static float roundel(float x, float z) {
        if (roundX == 0f) {
            float[] p = new float[4];
            at(HOME, ROUNDEL_AT, p);
            roundZ = p[1];
            roundX = p[0];
        }
        float dx = x - roundX, dz = z - roundZ;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    /** How many of the lines count for that: while the first pieces' houses are placed, only those there were then, so that they stand where they stood. */
    static int reckoned = MARKS.length;

    /** How far from the houses' line of the nearest street; under 0, on the street. */
    static float front(float x, float z) {
        float d = 1e9f;
        for (int i = 0; i < reckoned; i++) {
            float w = i == BOULEVARD && reckoned <= UPPER ? 5.6f : WIDE[i];
            if (off(i, x, z) - w < d) d = Math.min(d, from(i, x, z, null) - w);
        }
        return x < -380f ? Math.min(d, roundel(x, z) - 8.0f) : d;
    }

    /** How far aside of the nearest roadway's middle, as on the wide shore road. */
    static float aside(float x, float z) {
        float d = Math.abs(z);
        for (int i = 0; i < LINE.length; i++) if (HALF[i] > 0f && off(i, x, z) / HALF[i] * Land.ROAD < d) d = Math.min(d, from(i, x, z, null) / HALF[i] * Land.ROAD);
        return d;
    }

    /** Over the first quarter the slope gives way to a broad level, and past the river to the terrace: as far up as this it still goes. */
    private static float level(float x, float z) {
        float z0 = 196f + 46f * Noise.step(-262f, -330f, x), d = z - z0;
        return d <= 0f ? z : z0 + 0.16f * d + 0.84f * 26f * (1f - (float) Math.exp(-d / 26f));
    }

    /** The hill the town goes up: level by the shore. */
    static float hill(float x, float z) {
        return Land.cape(x, z) ? Cape.y(x, z) : slope(x, z);
    }

    /** The same, as if there were no cape. */
    static float slope(float x, float z) {
        if (z < 18f) return Land.WALK;
        z = level(x, z);
        float d = z - 38f;
        float up = x > -272f ? 0f : 11f * Noise.step(-272f, -398f, x) * Noise.step(96f, 176f, z);
        return Land.WALK + up + 0.046f * (d + (float) Math.sqrt(d * d + 144f)) * Noise.step(18f, 38f, z) + 1.1f * M4.sin(x / 52f + 0.5f) * Noise.step(44f, 96f, z);
    }

    /** What one walks on north of the shore road's middle. */
    static float top(float x, float z) {
        if (wet(x, z) && from(RIVER, x, z, along) < CHANNEL) return level(along[0]) - DEEP;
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

    // ---- the river ----

    // one thread asks for this while the place is built, one while it is played
    private static final float[] along = new float[1];
    /** The river's surface at each point of its line; where its weirs are, along it. */
    private static float[] POOL;
    static float[] WEIRS;

    /** Level pools, each a weir's height under the last, so far under the streets by them. */
    private static void pools() {
        float[] l = LINE[RIVER];
        int n = l.length / 5, k = 0;
        POOL = new float[n];
        float[] w = new float[n];
        float y = hill(l[(n - 1) * 5], l[(n - 1) * 5 + 1]) - 5.5f;
        for (int i = n - 1; i >= 0; i--) {
            if (hill(l[i * 5], l[i * 5 + 1]) - 4.6f > y + WEIR) {
                y += WEIR;
                // the pool above it reaches as far as the place below
                w[k++] = l[Math.min(i + 1, n - 1) * 5 + 4];
            }
            POOL[i] = y;
        }
        WEIRS = java.util.Arrays.copyOf(w, k);
    }

    /** The river's surface so far along it. */
    static float level(float s) {
        float[] l = LINE[RIVER];
        int lo = 0, hi = POOL.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (l[mid * 5 + 4] <= s) lo = mid; else hi = mid - 1;
        }
        return POOL[lo];
    }

    /** Whether a place may be in the river at all. */
    private static boolean wet(float x, float z) { return x < -160f && x > -290f && z > 63f && z < 352f; }

    /** How far from the river's middle; far, where there is none. */
    static float river(float x, float z) { return x < -130f && x > -320f && z > 40f && z < 380f ? from(RIVER, x, z, null) : 99f; }

    /** The river's surface at a place in its channel; under -90, none there. */
    static float water(float x, float z) { return wet(x, z) && from(RIVER, x, z, along) < CHANNEL ? level(along[0]) : -99f; }

    /** Whether the bridge is over (or under) a place. */
    static boolean onBridge(float x, float z) { return x < -190f && x > -232f && z > 290f && z < 336f && from(HIGH, x, z, null) < DECK && from(RIVER, x, z, null) < CHANNEL + 0.6f || x < -244f && x > -272f && z > 140f && z < 176f && from(BRIDGE, x, z, null) < DECK && from(RIVER, x, z, null) < CHANNEL + 0.6f || x < -224f && x > -254f && z > 218f && z < 250f && from(GARDEN, x, z, null) < DECK && from(RIVER, x, z, null) < CHANNEL + 0.6f; }

    /** The bridge's deck: as the street would be. */
    static float deck(float x, float z) { return hill(x, z) - (road(x, z) < 0f ? Land.WALK - Land.STREET : 0f); }

    // ---- how far it is done ----

    /** How far inside of what is done a place is; under 0, outside. Down by the shore it has walls of its own. */
    static float open(float x, float z) {
        if (Land.cape(x, z)) return Cape.open(x, z);
        if (z < 47f) return 9f;
        // along the third street the two pieces lie over each other: no narrow place between them, on its roofs either
        float a = Math.min(Math.min(x - EAST + SEAM * Noise.step(128f, 142f, z), WEST - x), NORTH - z);
        if (a > 9f) return a;
        if (z > 150f) a = Math.max(a, Math.max(upper(x, z), middle(x, z)));
        return x > EAST + 40f || a > 9f ? a : Math.max(a, Math.max(east(x, z), yard(x, z)));
    }

    /** The same of the yards behind the houses by the sea, as far as the river's farther bank. */
    static float yard(float x, float z) { return Math.min(Math.min(x + 300f, EAST + 8f - x), 136f - z); }

    /** The same of the fourth piece: how far within its corners. */
    static float middle(float x, float z) {
        if (z < 130f || z > 460f || x < -420f || x > 166f) return -99f;
        // the upper town's middle, between its two streets
        float o = x > 25f && z > 325f && z < 440f ? 70f - from(COURT, x, z, null) : -99f;
        if (x > -30f) return o;
        float best = 1e9f;
        boolean in = false;
        for (int i = 0, n = MIDDLE.length, j = n - 2; i < n; j = i, i += 2) {
            float ax = MIDDLE[j], az = MIDDLE[j + 1], dx = MIDDLE[i] - ax, dz = MIDDLE[i + 1] - az, ex = x - ax, ez = z - az, t = Math.max(0f, Math.min(1f, (ex * dx + ez * dz) / (dx * dx + dz * dz)));
            if (az > z != MIDDLE[i + 1] > z && x < ax + dx * (z - az) / dz) in = !in;
            ex -= dx * t;
            ez -= dz * t;
            best = Math.min(best, ex * ex + ez * ez);
        }
        return Math.max(o, (float) Math.sqrt(best) * (in ? 1f : -1f));
    }

    /** The same of the second piece alone. */
    static float east(float x, float z) {
        if (x > EAST + 45f || x < -450f || z < 46f || z > 280f) return -99f;
        float a = ROUND_BRIDGE - off(BRIDGE, x, z), b = ROUND_HOME - off(HOME, x, z), c = ROUND_DOWN - off(DOWN, x, z);
        if (a < -20f && b < -20f && c < -20f) return Math.max(a, Math.max(b, c));
        return Math.max(ROUND_DOWN - from(DOWN, x, z, null), Math.max(ROUND_BRIDGE - from(BRIDGE, x, z, null), ROUND_HOME - from(HOME, x, z, null)));
    }

    /** The same of the third piece. */
    static float upper(float x, float z) {
        if (z < 158f || z > 520f || x < -432f || x > 214f) return -99f;
        float a = z > 484f ? -99f : ROUND_UPPER - off(BOULEVARD, x, z), b = ROUND_UPPER - off(UPPER, x, z), c = ROUND_UPPER - off(GATES, x, z), d = ROUND_HIGH - off(HIGH, x, z), o = -99f;
        if (a > -20f) o = Math.max(o, Math.min(ROUND_UPPER - from(BOULEVARD, x, z, null), 486f - z));
        if (b > -20f) o = Math.max(o, ROUND_UPPER - from(UPPER, x, z, null));
        if (c > -20f) o = Math.max(o, ROUND_UPPER - from(GATES, x, z, null));
        if (d > -20f) o = Math.max(o, ROUND_HIGH - from(HIGH, x, z, null));
        return o;
    }

    /** Whether the fine ground is laid there: the pieces, a strip along the streets that go on, the river's banks. */
    static boolean laid(float x, float z) {
        if (z > 530f || x < -442f || x > 212f || Land.cape(x, z)) return false;
        if (upper(x, z) > -LAID || middle(x, z) > -LAID || z > 470f && from(BOULEVARD, x, z, null) < 18f) return true;
        if (z > 344f) return false;
        if (x > -196f && x < 100f && z < 214f || z < 52f || z < 150f && yard(x, z) > -LAID) return true;
        return east(x, z) > -LAID || x < -278f && x > -360f && z < 194f && from(DOWN, x, z, null) < 15f || river(x, z) < 21f;
    }

    /** How near to any of the later pieces' lines, of the streets that go on, of the river. */
    static float beside(float x, float z) {
        float o = 1e9f;
        for (int i = BRIDGE; i < LINE.length; i++) o = Math.min(o, from(i, x, z, null));
        return o;
    }
}
