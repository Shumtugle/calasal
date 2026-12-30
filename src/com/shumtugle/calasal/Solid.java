package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * What is solid in the place, once for all who ask: what one bumps into, what one stands on, what
 * the eye cannot see through. Boxes, round posts, pitched roofs, ladders, and the land under them.
 * Boxes and roofs may stand turned: each keeps the frame it was put down in. Whoever asks is shown
 * only what stands round about, out of a coarse grid.
 */
final class Solid {
    /** Boxes: x0, z0, x1, z1 in their frame, y0, y1; 1 for one that is no floor, 2 for one only bodies feel; the frame: cosine, sine, where its 0 is, x and z. */
    static final ArrayList<float[]> BLOCKS = new ArrayList<float[]>();
    /** Posts: x, z, radius, y0, y1. */
    static final ArrayList<float[]> POSTS = new ArrayList<float[]>();
    /** Roofs: x0, x1, the eaves' z before and behind, the eaves' height, the ridge's; 0; the frame. */
    static final ArrayList<float[]> ROOFS = new ArrayList<float[]>();
    /** Ladders: x, z, foot, top; the way from the ladder to its wall, x and z. */
    static final ArrayList<float[]> LADDERS = new ArrayList<float[]>();

    // the grid: what is by each cell, a list of numbers with their count in front
    private static final float CELL = 16f, MARGIN = 2.6f;
    private static final int SIDE = 108;
    private static final int[][] BLOCKS_BY = new int[SIDE * SIDE][], POSTS_BY = new int[SIDE * SIDE][], ROOFS_BY = new int[SIDE * SIDE][];
    private static final int[] NONE = {0};
    // the frame things are put down in now
    private static float c = 1f, s, ox, oz, up;

    private Solid() { }

    static void clear() {
        BLOCKS.clear();
        POSTS.clear();
        ROOFS.clear();
        LADDERS.clear();
        for (int i = 0; i < SIDE * SIDE; i++) BLOCKS_BY[i] = POSTS_BY[i] = ROOFS_BY[i] = null;
        straight();
    }

    /** What comes next is put down turned so, its 0 there, so much higher. */
    static void frame(float yaw, float x, float y, float z) {
        up = y;
        c = M4.cos(yaw);
        s = M4.sin(yaw);
        ox = x;
        oz = z;
    }

    static void straight() {
        c = 1f;
        s = ox = oz = up = 0f;
    }

    static void block(float x0, float z0, float x1, float z1, float y0, float y1) { box(x0, z0, x1, z1, y0, y1, 0f); }

    /** The same, but nothing stands on it. */
    static void bar(float x0, float z0, float x1, float z1, float y0, float y1) { box(x0, z0, x1, z1, y0, y1, 1f); }

    /** Where the world ends: no body goes through, but the eye does. */
    static void veil(float x0, float z0, float x1, float z1, float y0, float y1) { box(x0, z0, x1, z1, y0, y1, 2f); }

    private static void box(float x0, float z0, float x1, float z1, float y0, float y1, float bar) {
        BLOCKS.add(new float[]{x0, z0, x1, z1, y0 + up, y1 + up, bar, c, s, ox, oz});
        file(BLOCKS_BY, BLOCKS.size() - 1, x0, z0, x1, z1);
    }

    static void post(float x, float z, float r, float y0, float y1) {
        float wx = ox + x * c - z * s, wz = oz + x * s + z * c;
        POSTS.add(new float[]{wx, wz, r, y0 + up, y1 + up});
        file(POSTS_BY, POSTS.size() - 1, x - r, z - r, x + r, z + r);
    }

    static void roof(float x0, float x1, float z0, float z1, float eaves, float ridge) {
        ROOFS.add(new float[]{x0, x1, z0, z1, eaves + up, ridge + up, 0f, c, s, ox, oz});
        file(ROOFS_BY, ROOFS.size() - 1, x0, z0, x1, z1);
    }

    /** A ladder, from foot to top; its wall is to the way (-1 or 1) of it along the frame's x. */
    static void ladder(float x, float z, float foot, float top, float way) {
        LADDERS.add(new float[]{ox + x * c - z * s, oz + x * s + z * c, foot + up, top + up, way * c, way * s});
    }

    private static int cell(float v) { return Math.max(0, Math.min(SIDE - 1, (int) Math.floor(v / CELL) + SIDE / 2)); }

    private static void file(int[][] by, int n, float x0, float z0, float x1, float z1) {
        float a = 1e9f, b = 1e9f, d = -1e9f, e = -1e9f;
        for (int i = 0; i < 4; i++) {
            float x = (i & 1) == 0 ? x0 : x1, z = (i & 2) == 0 ? z0 : z1, wx = ox + x * c - z * s, wz = oz + x * s + z * c;
            a = Math.min(a, wx);
            d = Math.max(d, wx);
            b = Math.min(b, wz);
            e = Math.max(e, wz);
        }
        for (int j = cell(b - MARGIN); j <= cell(e + MARGIN); j++) for (int i = cell(a - MARGIN); i <= cell(d + MARGIN); i++) {
            int o = j * SIDE + i;
            int[] l = by[o];
            if (l == null) l = by[o] = new int[8];
            if (l[0] + 1 >= l.length) l = by[o] = java.util.Arrays.copyOf(l, l.length * 2);
            l[++l[0]] = n;
        }
    }

    private static int[] by(int[][] by, float x, float z) {
        int[] l = by[cell(z) * SIDE + cell(x)];
        return l == null ? NONE : l;
    }

    private static float inX(float[] b, float x, float z) { return (x - b[9]) * b[7] + (z - b[10]) * b[8]; }

    private static float inZ(float[] b, float x, float z) { return (z - b[10]) * b[7] - (x - b[9]) * b[8]; }

    private static float roof(float[] r, float z) {
        float mid = (r[2] + r[3]) * 0.5f, half = (r[3] - r[2]) * 0.5f;
        return r[5] - (r[5] - r[4]) * Math.abs(z - mid) / half;
    }

    /** Which roof one stands on there; -1, none. */
    static int roofAt(float x, float z, float y) {
        int[] l = by(ROOFS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] r = ROOFS.get(l[i]);
            float a = inX(r, x, z), b = inZ(r, x, z);
            if (a >= r[0] && a <= r[1] && b >= r[2] && b <= r[3] && Math.abs(roof(r, b) - y) < 0.9f) return l[i];
        }
        return -1;
    }

    /** Under the tiles there is a loft, and no way into it: how high the roof is over one who is between its eaves and its slope; else no number. */
    static float tiles(float x, float z, float y) {
        int[] l = by(ROOFS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] r = ROOFS.get(l[i]);
            if (y < r[4] - 0.7f || y > r[5]) continue;
            float a = inX(r, x, z), b = inZ(r, x, z);
            if (a < r[0] || a > r[1] || b < r[2] || b > r[3]) continue;
            float t = roof(r, b);
            if (t > y) return t;
        }
        return Float.NaN;
    }

    /** The highest thing to stand on at (x, z) that is no higher than so. */
    static float floor(float x, float z, float from) {
        float h = Land.drive(x, z);
        if (Land.onPier(x, z)) {
            float d = Land.pier(z);
            if (d <= from) h = Math.max(h, d);
        }
        if (Ways.onBridge(x, z)) {
            float d = Ways.deck(x, z);
            if (d <= from) h = Math.max(h, d);
        }
        for (int i = 0; i < MOVERS.length; i++) {
            float[] b = MOVERS[i];
            if (b[5] > from || b[5] <= h) continue;
            float px = inX(b, x, z), pz = inZ(b, x, z);
            if (px >= b[0] - 0.1f && px <= b[2] + 0.1f && pz >= b[1] - 0.1f && pz <= b[3] + 0.1f) h = b[5];
        }
        int[] l = by(BLOCKS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] b = BLOCKS.get(l[i]);
            if (b[6] > 0f || b[5] > from || b[5] <= h) continue;
            float px = inX(b, x, z), pz = inZ(b, x, z);
            if (px >= b[0] - 0.12f && px <= b[2] + 0.12f && pz >= b[1] - 0.12f && pz <= b[3] + 0.12f) h = b[5];
        }
        l = by(ROOFS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] r = ROOFS.get(l[i]);
            float px = inX(r, x, z), pz = inZ(r, x, z);
            if (px < r[0] || px > r[1] || pz < r[2] || pz > r[3]) continue;
            float y = roof(r, pz);
            if (y <= from && y > h) h = y;
        }
        return h;
    }

    /**
     * Keeps a round body (its middle in p, x and z; so wide; from y0 to y1) out of what stands. What
     * it was turned by is left in p too: the last push's way, 2 and 3; whether there was one, 4.
     */
    static void keepOut(float[] p, float r, float y0, float y1) {
        p[4] = 0f;
        for (int turn = 0; turn < 2; turn++) {
            int[] l = by(BLOCKS_BY, p[0], p[1]);
            for (int i = 1; i <= l[0]; i++) {
                float[] b = BLOCKS.get(l[i]);
                if (b[5] <= y0 || b[4] >= y1) continue;
                float px = inX(b, p[0], p[1]), pz = inZ(b, p[0], p[1]);
                float qx = Math.max(b[0], Math.min(b[2], px)), qz = Math.max(b[1], Math.min(b[3], pz));
                float dx = px - qx, dz = pz - qz, d = dx * dx + dz * dz;
                if (d >= r * r) continue;
                if (d < 1e-6f) {
                    // inside it: out by the nearest side
                    float w = px - b[0], e = b[2] - px, so = pz - b[1], n = b[3] - pz, m = Math.min(Math.min(w, e), Math.min(so, n));
                    if (m == so) push(b, p, 0f, -1f, so + r);
                    else if (m == n) push(b, p, 0f, 1f, n + r);
                    else if (m == w) push(b, p, -1f, 0f, w + r);
                    else push(b, p, 1f, 0f, e + r);
                    continue;
                }
                d = (float) Math.sqrt(d);
                push(b, p, dx / d, dz / d, r - d);
            }
            l = by(POSTS_BY, p[0], p[1]);
            for (int i = 1; i <= l[0]; i++) {
                float[] q = POSTS.get(l[i]);
                if (q[4] <= y0 || q[3] >= y1) continue;
                round(p, q[0], q[1], q[2] + r * 0.8f);
            }
            for (int i = 0; i < MOVERS.length; i++) {
                float[] b = MOVERS[i];
                if (b[5] <= y0 || b[4] >= y1) continue;
                float px = inX(b, p[0], p[1]), pz = inZ(b, p[0], p[1]), qx = Math.max(b[0], Math.min(b[2], px)), qz = Math.max(b[1], Math.min(b[3], pz)), dx = px - qx, dz = pz - qz, d = (float) Math.sqrt(dx * dx + dz * dz);
                if (d >= r) continue;
                if (d < 1e-3f) push(b, p, px < 0f ? -1f : 1f, 0f, (px < 0f ? px - b[0] : b[2] - px) + r);
                else push(b, p, dx / d, dz / d, r - d);
            }
            bank(p, r, y0);
            for (int i = 0; i < Land.STACKS.length; i++) {
                float[] q = Land.STACKS[i];
                round(p, q[0], q[1], q[2] * 1.12f + 2f);
            }
            float in = Land.inHead(p[0], p[1]) + 5.5f;
            if (in > 0f) {
                float e = 0.5f, gx = Land.inHead(p[0] + e, p[1]) - Land.inHead(p[0] - e, p[1]), gz = Land.inHead(p[0], p[1] + e) - Land.inHead(p[0], p[1] - e);
                float len = (float) Math.sqrt(gx * gx + gz * gz) + 1e-5f;
                push(p, -gx / len, -gz / len, Math.min(in, 2f));
            }
        }
    }

    /** Down in the river's channel its walls are not to be gone through. */
    private static void bank(float[] p, float r, float y0) {
        float d = Ways.river(p[0], p[1]);
        if (d < Ways.CHANNEL - r || d > Ways.CHANNEL + 2.5f || y0 > Ways.hill(p[0], p[1]) - 0.05f) return;
        float e = 0.3f, gx = Ways.river(p[0] + e, p[1]) - Ways.river(p[0] - e, p[1]), gz = Ways.river(p[0], p[1] + e) - Ways.river(p[0], p[1] - e), l = (float) Math.sqrt(gx * gx + gz * gz) + 1e-5f;
        push(p, -gx / l, -gz / l, d - Ways.CHANNEL + r);
    }

    /** What is solid and moves: boxes as the others, their frames where they are now; set anew every step by whoever moves them. */
    static float[][] MOVERS = {};

    /** Whether a post, a lamp, a trunk stands so near, between two heights. */
    static boolean posted(float x, float z, float r, float y0, float y1) {
        int[] l = by(POSTS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] q = POSTS.get(l[i]);
            float dx = q[0] - x, dz = q[1] - z, d = q[2] + r;
            if (q[4] > y0 && q[3] < y1 && dx * dx + dz * dz < d * d) return true;
        }
        return false;
    }

    /** The nearest ladder up out of the river, of those whose foot is about as low as that; null, there is none. */
    static float[] out(float x, float y, float z) {
        float[] o = null;
        float best = 1e9f;
        for (int i = 0; i < LADDERS.size(); i++) {
            float[] l = LADDERS.get(i);
            float dx = l[0] - x, dz = l[1] - z, d = dx * dx + dz * dz;
            if (d > best || Math.abs(l[2] - y) > 2.6f || Ways.river(l[0], l[1]) > Ways.CHANNEL + 0.5f) continue;
            best = d;
            o = l;
        }
        return o;
    }

    /** Whether the middle of a body, from y0 to y1, is inside a box. */
    static boolean inside(float x, float z, float y0, float y1) { return inside(x, z, y0, y1, true); }

    /** The same; whether the world's ends count too. */
    static boolean inside(float x, float z, float y0, float y1, boolean ends) {
        int[] l = by(BLOCKS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] b = BLOCKS.get(l[i]);
            if (b[5] <= y0 || b[4] >= y1 || !ends && b[6] == 2f) continue;
            float px = inX(b, x, z), pz = inZ(b, x, z);
            if (px > b[0] && px < b[2] && pz > b[1] && pz < b[3]) return true;
        }
        return false;
    }

    private static void round(float[] p, float x, float z, float q) {
        float dx = p[0] - x, dz = p[1] - z, d = dx * dx + dz * dz;
        if (d >= q * q || d < 1e-6f) return;
        d = (float) Math.sqrt(d);
        push(p, dx / d, dz / d, q - d);
    }

    private static void push(float[] b, float[] p, float nx, float nz, float by) { push(p, nx * b[7] - nz * b[8], nx * b[8] + nz * b[7], by); }

    private static void push(float[] p, float nx, float nz, float by) {
        p[0] += nx * by;
        p[1] += nz * by;
        p[2] = nx;
        p[3] = nz;
        p[4] = 1f;
    }

    /** How much of the way from a to b is open, 0 to 1, for a ball so wide. */
    static float open(float ax, float ay, float az, float bx, float by, float bz, float r) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, t = 1f;
        int i0 = cell(Math.min(ax, bx)), i1 = cell(Math.max(ax, bx)), j0 = cell(Math.min(az, bz)), j1 = cell(Math.max(az, bz));
        for (int j = j0; j <= j1; j++) for (int i = i0; i <= i1; i++) {
            int[] l = BLOCKS_BY[j * SIDE + i];
            if (l == null) continue;
            for (int k = 1; k <= l[0]; k++) {
                float[] b = BLOCKS.get(l[k]);
                if (b[6] > 1.5f) continue;
                float px = inX(b, ax, az), pz = inZ(b, ax, az), ex = dx * b[7] + dz * b[8], ez = dz * b[7] - dx * b[8];
                t = slab(px, ay, pz, ex, dy, ez, b[0] - r, b[4] - r, b[1] - r, b[2] + r, b[5] + r, b[3] + r, t);
            }
        }
        // the land and the roofs: felt for along the way
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        int n = Math.max(3, (int) (l / 0.5f));
        for (int i = 1; i <= n; i++) {
            float k = i / (float) n;
            if (k >= t) break;
            float x = ax + dx * k, y = ay + dy * k, z = az + dz * k;
            if (under(x, y - r, z)) return Math.max(0f, (i - 1) / (float) n);
        }
        return t;
    }

    /** Whether a place is under the ground, in a cliff or in a roof. */
    static boolean under(float x, float y, float z) {
        if (y < Land.drive(x, z)) return true;
        if (y < Land.HEAD_TOP && Land.inHead(x, z) > -3f) return true;
        for (int i = 0; i < Land.STACKS.length; i++) {
            float[] q = Land.STACKS[i];
            float ex = x - q[0], ez = z - q[1], w = q[2] * 1.12f + 0.6f;
            if (y < q[3] && ex * ex + ez * ez < w * w) return true;
        }
        int[] l = by(ROOFS_BY, x, z);
        for (int i = 1; i <= l[0]; i++) {
            float[] r = ROOFS.get(l[i]);
            float px = inX(r, x, z), pz = inZ(r, x, z);
            if (px > r[0] && px < r[1] && pz > r[2] && pz < r[3] && y > r[4] - 0.5f && y < roof(r, pz)) return true;
        }
        return false;
    }

    /** Whether a post stands across the way from a to b (seen from above), so near it: 0 none, 1 right across. */
    static float crossed(float ax, float ay, float az, float bx, float by, float bz) {
        float dx = bx - ax, dz = bz - az, l = dx * dx + dz * dz, most = 0f;
        if (l < 1e-4f) return 0f;
        int i0 = cell(Math.min(ax, bx)), i1 = cell(Math.max(ax, bx)), j0 = cell(Math.min(az, bz)), j1 = cell(Math.max(az, bz));
        for (int j = j0; j <= j1; j++) for (int i = i0; i <= i1; i++) {
            int[] n = POSTS_BY[j * SIDE + i];
            if (n == null) continue;
            for (int k = 1; k <= n[0]; k++) {
                float[] q = POSTS.get(n[k]);
                float t = ((q[0] - ax) * dx + (q[1] - az) * dz) / l;
                if (t < 0.12f || t > 1.04f) continue;
                float y = ay + (by - ay) * t;
                if (y > q[4] || y < q[3]) continue;
                float ex = ax + dx * t - q[0], ez = az + dz * t - q[1], d = (float) Math.sqrt(ex * ex + ez * ez);
                most = Math.max(most, 1f - (d - q[2]) / 0.55f);
            }
        }
        return Math.min(1f, most);
    }

    private static float slab(float ax, float ay, float az, float dx, float dy, float dz, float x0, float y0, float z0, float x1, float y1, float z1, float t) {
        float in = 0f, out = t;
        for (int k = 0; k < 3; k++) {
            float a = k == 0 ? ax : k == 1 ? ay : az, d = k == 0 ? dx : k == 1 ? dy : dz, lo = k == 0 ? x0 : k == 1 ? y0 : z0, hi = k == 0 ? x1 : k == 1 ? y1 : z1;
            if (Math.abs(d) < 1e-6f) {
                if (a < lo || a > hi) return t;
                continue;
            }
            float p = (lo - a) / d, q = (hi - a) / d;
            if (p > q) { float e = p; p = q; q = e; }
            in = Math.max(in, p);
            out = Math.min(out, q);
            if (in > out) return t;
        }
        return Math.min(t, in);
    }
}
