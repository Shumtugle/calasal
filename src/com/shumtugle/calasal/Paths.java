package com.shumtugle.calasal;

import java.util.Arrays;

/**
 * Every place in the town one may stand on the ground, in squares a stride and a half wide, and how
 * far each is from wherever one is to go, walking: round the houses, through a passage, over
 * what is low, down what is not too high, never out of what is done of the town. Streets are liked better than yards. The way is reckoned anew only when
 * where one is to go has moved, beside the picture if there is a thread for it.
 */
final class Paths {
    private static final float CELL = 1.5f, X0 = -444f, Z0 = -38f, SEEN = 34f;
    private static final int NX = 440, NZ = 376, FAR = 1 << 29;
    /** So much one steps or hops up from one square to the next; so much one drops. */
    private static final float UP = 1.0f, DOWN = 7f;
    /** Whether to reckon in a thread of its own; not on the stand. */
    static boolean aside;
    /** What a stride there costs: 0, one cannot be there. */
    private final byte[] cost = new byte[NX * NZ];
    private final float[] high = new float[NX * NZ];
    private int[] field = new int[NX * NZ], next = new int[NX * NZ];
    private final int[] heap = new int[NX * NZ * 2], key = new int[NX * NZ * 2];
    // from the promenade: what can be got to at all
    private final int[] got = new int[NX * NZ];
    private int many, goal = -1, asked = -1;
    private volatile boolean busy, fresh;

    Paths() {
        for (int j = 0; j < NZ; j++) for (int i = 0; i < NX; i++) {
            float x = X0 + (i + 0.5f) * CELL, z = Z0 + (j + 0.5f) * CELL;
            if (Ways.open(x, z) < 1f || Ways.river(x, z) < Ways.CHANNEL + 0.8f && !Ways.onBridge(x, z)) continue;
            float y = Solid.floor(x, z, (Ways.onBridge(x, z) ? Math.max(Land.drive(x, z), Ways.deck(x, z)) : Land.drive(x, z)) + 1.0f);
            if (y < 0.2f || wall(x, z, y + 1.7f, y + 2.0f) || Solid.posted(x, z, 0.7f, y + 0.45f, y + 2.0f)) continue;
            // what is low is gone over at a hop: rather not
            boolean low = wall(x, z, y + 0.45f, y + 1.7f);
            cost[j * NX + i] = (byte) (low ? 60 : z < 20f || Ways.road(x, z) < 3.2f ? 10 : 15);
            high[j * NX + i] = y;
        }
        // a slot between two houses: only if there is no other way
        byte[] was = cost.clone();
        for (int j = 1; j < NZ - 1; j++) for (int i = 1; i < NX - 1; i++) {
            int n = 0;
            for (int q = 0; q < 8; q++) if (was[(j + STEP[q * 2 + 1]) * NX + i + STEP[q * 2]] == 0) n++;
            if (n > 3 && was[j * NX + i] > 0) cost[j * NX + i] = (byte) Math.min(120, was[j * NX + i] * 3);
        }
        reckon(near(0f, 8f, null), got, true);
    }

    /** Whether something stands there or hard by, between two heights. */
    private static boolean wall(float x, float z, float a, float b) {
        return Solid.inside(x, z, a, b) || Solid.inside(x + 0.5f, z, a, b) || Solid.inside(x - 0.5f, z, a, b) || Solid.inside(x, z + 0.5f, a, b) || Solid.inside(x, z - 0.5f, a, b);
    }

    /** How many places there are; of them, how many are reached from a spot. */
    int[] count(float x, float z) {
        reckon(near(x, z, null), next, false);
        int[] o = new int[2];
        for (int i = 0; i < cost.length; i++) if (cost[i] > 0) { o[0]++; if (next[i] < FAR) o[1]++; }
        return o;
    }

    /** The square nearest to a spot where one can be; and, if a field is given, from where one gets there. */
    private int near(float x, float z, int[] f) {
        int ci = (int) ((x - X0) / CELL), cj = (int) ((z - Z0) / CELL), o = -1;
        float best = 1e9f;
        for (int r = 0; r < 22 && (o < 0 || (r - 1) * CELL < best); r++) for (int j = cj - r; j <= cj + r; j++) for (int i = ci - r; i <= ci + r; i += j == cj - r || j == cj + r ? 1 : Math.max(1, 2 * r)) {
            if (i < 0 || j < 0 || i >= NX || j >= NZ || cost[j * NX + i] == 0 || f != null && f[j * NX + i] >= FAR) continue;
            float dx = X0 + (i + 0.5f) * CELL - x, dz = Z0 + (j + 0.5f) * CELL - z, d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d < best) { best = d; o = j * NX + i; }
        }
        return o;
    }

    /** The nearest one that can be got to from the streets. */
    private int cell(float x, float z) { return near(x, z, got); }

    private void push(int k, int at) {
        int i = many++;
        while (i > 0) {
            int up = (i - 1) / 2;
            if (key[up] <= k) break;
            key[i] = key[up]; heap[i] = heap[up];
            i = up;
        }
        key[i] = k; heap[i] = at;
    }

    private int pop() {
        int o = heap[0], k = key[--many], at = heap[many], i = 0;
        for (;;) {
            int c = 2 * i + 1;
            if (c >= many) break;
            if (c + 1 < many && key[c + 1] < key[c]) c++;
            if (key[c] >= k) break;
            key[i] = key[c]; heap[i] = heap[c];
            i = c;
        }
        key[i] = k; heap[i] = at;
        return o;
    }

    /** How far it is from every square to that one; or, the other way about, from that one to every square. */
    private void reckon(int from, int[] f, boolean out) {
        Arrays.fill(f, FAR);
        many = 0;
        if (from < 0) return;
        f[from] = 0;
        push(0, from);
        while (many > 0) {
            int k = key[0], c = pop();
            if (k > f[c]) continue;
            int i = c % NX, j = c / NX;
            for (int q = 0; q < 8; q++) {
                int a = i + STEP[q * 2], b = j + STEP[q * 2 + 1], n = b * NX + a;
                if (a < 0 || b < 0 || a >= NX || b >= NZ || cost[n] == 0 || (out ? high[n] - high[c] : high[c] - high[n]) > UP || (out ? high[c] - high[n] : high[n] - high[c]) > DOWN) continue;
                // not across a corner
                if (q > 3 && (cost[j * NX + a] == 0 || cost[b * NX + i] == 0)) continue;
                int d = k + (q > 3 ? cost[n] * 14 / 10 : cost[n]);
                if (d < f[n] && many < heap.length - 1) { f[n] = d; push(d, n); }
            }
        }
    }

    /** Whether one gets to that square straight ahead, on foot all the way. */
    private boolean straight(float x, float z, int to) {
        float dx = X0 + (to % NX + 0.5f) * CELL - x, dz = Z0 + (to / NX + 0.5f) * CELL - z, l = (float) Math.sqrt(dx * dx + dz * dz), was = high[to];
        for (float s = l; s > 0f; s -= 0.7f) {
            int i = (int) ((x + dx * s / l - X0) / CELL), j = (int) ((z + dz * s / l - Z0) / CELL), k = j * NX + i;
            if (i < 0 || j < 0 || i >= NX || j >= NZ || cost[k] == 0) { if (s < 1.6f) continue; return false; }
            if (Solid.posted(x + dx * s / l, z + dz * s / l, 0.5f, high[k] + 0.45f, high[k] + 2f)) return false;
            // and as wide as one is
            for (int q = -1; q < 2 && s > 2.2f; q += 2) if (cost[(int) ((z + dz * s / l + q * dx / l * 0.7f - Z0) / CELL) * NX + (int) ((x + dx * s / l - q * dz / l * 0.7f - X0) / CELL)] == 0) return false;
            // from there back to here: what is lower farther on is dropped down to
            if (was - high[k] > UP || high[k] - was > DOWN) return false;
            was = high[k];
        }
        return true;
    }

    private static final int[] STEP = {1, 0, -1, 0, 0, 1, 0, -1, 1, 1, 1, -1, -1, 1, -1, -1};

    private void ask(final int to) {
        asked = to;
        if (!aside) { reckon(to, next, false); turn(); return; }
        busy = true;
        Thread t = new Thread(new Runnable() {
            public void run() { reckon(to, next, false); fresh = true; busy = false; }
        }, "paths");
        t.setPriority(Thread.MIN_PRIORITY + 1);
        t.start();
    }

    private void turn() {
        int[] was = field;
        field = next;
        next = was;
        goal = asked;
        fresh = false;
    }

    /**
     * The way from a spot to another: into o, the farthest place on it that is seen from here (x, y, z);
     * given back, how much farther it is from there, or less than 0, no way is known.
     */
    float route(float x, float z, float tx, float tz, float[] o) {
        if (fresh && !busy) turn();
        int to = cell(tx, tz);
        if (to < 0) return -1f;
        if (to != goal && !busy) {
            int dx = to % NX - goal % NX, dz = to / NX - goal / NX;
            if (goal < 0 || dx * dx + dz * dz > 9) ask(to);
        }
        if (goal < 0) return -1f;
        int c = near(x, z, field);
        if (c < 0) return -1f;
        if (!straight(x, z, c)) {
            // round a corner from here: the best of those one gets to
            int ci = (int) ((x - X0) / CELL), cj = (int) ((z - Z0) / CELL), least = FAR;
            for (int j = Math.max(0, cj - 4); j <= Math.min(NZ - 1, cj + 4); j++) for (int i = Math.max(0, ci - 4); i <= Math.min(NX - 1, ci + 4); i++) {
                int k = j * NX + i, far = 12 * Math.max(Math.abs(i - ci), Math.abs(j - cj));
                if (cost[k] > 0 && field[k] < FAR && field[k] + far < least && straight(x, z, k)) { least = field[k] + far; c = k; }
            }
        }
        float gone = 0f;
        int seen = c;
        for (int n = 0; n < 40 && field[c] > 0 && gone < SEEN; n++) {
            int i = c % NX, j = c / NX, go = -1, best = field[c];
            for (int q = 0; q < 8; q++) {
                int a = i + STEP[q * 2], b = j + STEP[q * 2 + 1], k = b * NX + a;
                if (a < 0 || b < 0 || a >= NX || b >= NZ || field[k] >= best || high[k] - high[c] > UP || high[c] - high[k] > DOWN) continue;
                if (q > 3 && (cost[j * NX + a] == 0 || cost[b * NX + i] == 0)) continue;
                best = field[k];
                go = k;
            }
            if (go < 0) break;
            gone += go % NX != c % NX && go / NX != c / NX ? CELL * 1.414f : CELL;
            c = go;
            if (gone <= 3.2f) seen = c;
            else if (n % 2 == 1) { if (!straight(x, z, c)) break; seen = c; }
        }
        o[0] = X0 + (seen % NX + 0.5f) * CELL;
        o[1] = high[seen];
        o[2] = Z0 + (seen / NX + 0.5f) * CELL;
        return field[seen] * CELL * 0.1f;
    }
}
