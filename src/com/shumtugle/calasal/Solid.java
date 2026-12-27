package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * What is solid in the place, once for all who ask: what one bumps into, what one stands on, what
 * the eye cannot see through. Boxes, round posts, pitched roofs, ladders, and the land under them.
 */
final class Solid {
    /** Boxes: x0, z0, x1, z1, y0, y1; a seventh number, 1, for one that is no floor. */
    static final ArrayList<float[]> BLOCKS = new ArrayList<float[]>();
    /** Posts: x, z, radius, y0, y1. */
    static final ArrayList<float[]> POSTS = new ArrayList<float[]>();
    /** Roofs: x0, x1, the eaves' z before and behind, the eaves' height, the ridge's. */
    static final ArrayList<float[]> ROOFS = new ArrayList<float[]>();
    /** Ladders: x, z, foot, top; the way from the ladder to its wall along x (-1 or 1). */
    static final ArrayList<float[]> LADDERS = new ArrayList<float[]>();

    private Solid() { }

    static void clear() {
        BLOCKS.clear();
        POSTS.clear();
        ROOFS.clear();
        LADDERS.clear();
    }

    static void block(float x0, float z0, float x1, float z1, float y0, float y1) { BLOCKS.add(new float[]{x0, z0, x1, z1, y0, y1}); }

    /** The same, but nothing stands on it. */
    static void bar(float x0, float z0, float x1, float z1, float y0, float y1) { BLOCKS.add(new float[]{x0, z0, x1, z1, y0, y1, 1f}); }

    static void post(float x, float z, float r, float y0, float y1) { POSTS.add(new float[]{x, z, r, y0, y1}); }

    private static float roof(float[] r, float z) {
        float mid = (r[2] + r[3]) * 0.5f, half = (r[3] - r[2]) * 0.5f;
        return r[5] - (r[5] - r[4]) * Math.abs(z - mid) / half;
    }

    /** Which roof one stands on there; -1, none. */
    static int roofAt(float x, float z, float y) {
        for (int i = 0; i < ROOFS.size(); i++) {
            float[] r = ROOFS.get(i);
            if (x >= r[0] && x <= r[1] && z >= r[2] && z <= r[3] && Math.abs(roof(r, z) - y) < 0.9f) return i;
        }
        return -1;
    }

    /** The highest thing to stand on at (x, z) that is no higher than so. */
    static float floor(float x, float z, float from) {
        float h = Land.drive(x, z);
        if (Land.onPier(x, z)) {
            float d = Land.pier(z);
            if (d <= from) h = Math.max(h, d);
        }
        for (int i = 0; i < BLOCKS.size(); i++) {
            float[] b = BLOCKS.get(i);
            if (b.length > 6 || b[5] > from || b[5] <= h) continue;
            if (x >= b[0] - 0.12f && x <= b[2] + 0.12f && z >= b[1] - 0.12f && z <= b[3] + 0.12f) h = b[5];
        }
        for (int i = 0; i < ROOFS.size(); i++) {
            float[] r = ROOFS.get(i);
            if (x < r[0] || x > r[1] || z < r[2] || z > r[3]) continue;
            float y = roof(r, z);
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
            for (int i = 0; i < BLOCKS.size(); i++) {
                float[] b = BLOCKS.get(i);
                if (b[5] <= y0 || b[4] >= y1) continue;
                float qx = Math.max(b[0], Math.min(b[2], p[0])), qz = Math.max(b[1], Math.min(b[3], p[1]));
                float dx = p[0] - qx, dz = p[1] - qz, d = dx * dx + dz * dz;
                if (d >= r * r) continue;
                if (d < 1e-6f) {
                    // inside it: out by the nearest side
                    float w = p[0] - b[0], e = b[2] - p[0], s = p[1] - b[1], n = b[3] - p[1], m = Math.min(Math.min(w, e), Math.min(s, n));
                    if (m == s) push(p, 0f, -1f, s + r);
                    else if (m == n) push(p, 0f, 1f, n + r);
                    else if (m == w) push(p, -1f, 0f, w + r);
                    else push(p, 1f, 0f, e + r);
                    continue;
                }
                d = (float) Math.sqrt(d);
                push(p, dx / d, dz / d, r - d);
            }
            for (int i = 0; i < POSTS.size(); i++) {
                float[] s = POSTS.get(i);
                if (s[4] <= y0 || s[3] >= y1) continue;
                round(p, s[0], s[1], s[2] + r * 0.8f);
            }
            for (int i = 0; i < Land.STACKS.length; i++) {
                float[] s = Land.STACKS[i];
                round(p, s[0], s[1], s[2] * 1.12f + 2f);
            }
            float in = Land.inHead(p[0], p[1]) + 5.5f;
            if (in > 0f) {
                float e = 0.5f, gx = Land.inHead(p[0] + e, p[1]) - Land.inHead(p[0] - e, p[1]), gz = Land.inHead(p[0], p[1] + e) - Land.inHead(p[0], p[1] - e);
                float l = (float) Math.sqrt(gx * gx + gz * gz) + 1e-5f;
                push(p, -gx / l, -gz / l, Math.min(in, 2f));
            }
        }
    }

    /** Whether the middle of a body, from y0 to y1, is inside a box. */
    static boolean inside(float x, float z, float y0, float y1) {
        for (int i = 0; i < BLOCKS.size(); i++) {
            float[] b = BLOCKS.get(i);
            if (b[5] > y0 && b[4] < y1 && x > b[0] && x < b[2] && z > b[1] && z < b[3]) return true;
        }
        return false;
    }

    private static void round(float[] p, float x, float z, float q) {
        float dx = p[0] - x, dz = p[1] - z, d = dx * dx + dz * dz;
        if (d >= q * q || d < 1e-6f) return;
        d = (float) Math.sqrt(d);
        push(p, dx / d, dz / d, q - d);
    }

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
        for (int i = 0; i < BLOCKS.size(); i++) {
            float[] b = BLOCKS.get(i);
            t = slab(ax, ay, az, dx, dy, dz, b[0] - r, b[4] - r, b[1] - r, b[2] + r, b[5] + r, b[3] + r, t);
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
            float[] s = Land.STACKS[i];
            float ex = x - s[0], ez = z - s[1], q = s[2] * 1.12f + 0.6f;
            if (y < s[3] && ex * ex + ez * ez < q * q) return true;
        }
        for (int i = 0; i < ROOFS.size(); i++) {
            float[] r = ROOFS.get(i);
            if (x > r[0] && x < r[1] && z > r[2] && z < r[3] && y > r[4] - 0.5f && y < roof(r, z)) return true;
        }
        return false;
    }

    /** Whether a post stands across the way from a to b (seen from above), so near it: 0 none, 1 right across. */
    static float crossed(float ax, float ay, float az, float bx, float by, float bz) {
        float dx = bx - ax, dz = bz - az, l = dx * dx + dz * dz, most = 0f;
        if (l < 1e-4f) return 0f;
        for (int i = 0; i < POSTS.size(); i++) {
            float[] s = POSTS.get(i);
            float t = ((s[0] - ax) * dx + (s[1] - az) * dz) / l;
            if (t < 0.12f || t > 1.04f) continue;
            float y = ay + (by - ay) * t;
            if (y > s[4] || y < s[3]) continue;
            float ex = ax + dx * t - s[0], ez = az + dz * t - s[1], d = (float) Math.sqrt(ex * ex + ez * ez);
            most = Math.max(most, 1f - (d - s[2]) / 0.55f);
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
            if (p > q) { float s = p; p = q; q = s; }
            in = Math.max(in, p);
            out = Math.min(out, q);
            if (in > out) return t;
        }
        return Math.min(t, in);
    }
}
