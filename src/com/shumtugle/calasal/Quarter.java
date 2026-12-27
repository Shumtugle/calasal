package com.shumtugle.calasal;

import java.util.ArrayList;
import java.util.Random;

/**
 * The quarter up from the sea: the ground of its streets, the houses along them, each turned to its
 * own street and standing on its own piece of the slope, what fills the yards behind, the vets'
 * house at the end of the way, and the rest of the town farther off, which is only to be looked at.
 */
final class Quarter {
    private static final int STREET = 0, YARD = 1;

    /** One house: where its first corner is, its turn, its size; its floor and the lowest of the ground by it. */
    private static final class Lot {
        float x, z, yaw, wide, deep, floor, low;
        int storeys, kind, seed;
        boolean left, right, climbLeft, climbRight;
        float shops;
    }

    private final Town t;
    private final Random r = new Random(1207);
    private final ArrayList<Lot> lots = new ArrayList<Lot>();
    private final float[] p = new float[4], q = new float[4];
    /** Every lamp of these streets: x, y, z of its light. */
    static float[] lights = new float[0];
    /** The vets' house: its door, and which way that looks. */
    static float vetsX, vetsY, vetsZ, vetsYaw;
    /** Where trees stand: x, y, z, size. */
    static final ArrayList<float[]> TREES = new ArrayList<float[]>();

    Quarter(Town t) { this.t = t; }

    void build() {
        TREES.clear();
        vets();
        along(Ways.AVENUE, 1f, 46f, 3, 5, 0.8f);
        along(Ways.AVENUE, -1f, 46f, 3, 5, 0.8f);
        along(Ways.THIRD, -1f, 0f, 2, 4, 0.25f);
        along(Ways.THIRD, 1f, 0f, 2, 4, 0.25f);
        along(Ways.SECOND, 1f, 0f, 3, 4, 0.4f);
        along(Ways.SECOND, -1f, 0f, 3, 4, 0.4f);
        back();
        along(Ways.LANE, 1f, 8f, 2, 3, 0f);
        along(Ways.LANE, -1f, 8f, 2, 3, 0f);
        yards();
        ground();
        for (int i = 0; i < lots.size(); i++) raise(lots.get(i));
        clinic();
        lamps();
        lines();
        washing();
        closed(Ways.AVENUE, Ways.NORTH - 3f, false);
        closed(Ways.SECOND, Ways.EAST + 3f, true);
        closed(Ways.SECOND, Ways.WEST - 3f, true);
        closed(Ways.THIRD, Ways.EAST + 3f, true);
        closed(Ways.THIRD, Ways.WEST - 3f, true);
        beyond();
    }

    // ---- where the houses go ----

    private static float wx(Lot a, float x, float z) { return a.x + x * M4.cos(a.yaw) - z * M4.sin(a.yaw); }

    private static float wz(Lot a, float x, float z) { return a.z + x * M4.sin(a.yaw) + z * M4.cos(a.yaw); }

    /** Whether two of them, one let out by so much, touch. */
    private static boolean meet(Lot a, Lot b, float by) {
        for (int k = 0; k < 2; k++) {
            Lot u = k == 0 ? a : b, v = k == 0 ? b : a;
            float g = k == 0 ? by : 0f, h = k == 0 ? 0f : by, c = M4.cos(u.yaw), s = M4.sin(u.yaw);
            float x0 = 1e9f, x1 = -1e9f, z0 = 1e9f, z1 = -1e9f;
            for (int i = 0; i < 4; i++) {
                float ex = (i & 1) == 0 ? -h : v.wide + h, ez = (i & 2) == 0 ? -h : v.deep + h, dx = wx(v, ex, ez) - u.x, dz = wz(v, ex, ez) - u.z;
                float lx = dx * c + dz * s, lz = dz * c - dx * s;
                x0 = Math.min(x0, lx);
                x1 = Math.max(x1, lx);
                z0 = Math.min(z0, lz);
                z1 = Math.max(z1, lz);
            }
            if (x1 < -g || x0 > u.wide + g || z1 < -g || z0 > u.deep + g) return false;
        }
        return true;
    }

    /** Whether it keeps off the streets and the shore's row, by so much. */
    private boolean clear(Lot a, float by) {
        int nx = Math.max(2, Math.round(a.wide / 2f)), nz = Math.max(2, Math.round(a.deep / 2f));
        for (int i = 0; i <= nx; i++) for (int j = 0; j <= nz; j++) {
            if (i > 0 && i < nx && j > 0 && j < nz) continue;
            float x = wx(a, a.wide * i / nx, a.deep * j / nz), z = wz(a, a.wide * i / nx, a.deep * j / nz);
            if (z < Land.FRONT + Town.DEEP + 8f || Ways.front(x, z) < by) return false;
        }
        return true;
    }

    private boolean fits(Lot a, Lot but, float by, float off) {
        for (int i = 0; i < lots.size(); i++) if (lots.get(i) != but && meet(a, lots.get(i), by)) return false;
        return clear(a, off);
    }

    private void stand(Lot a) {
        float hi = -1e9f, lo = 1e9f;
        for (int i = 0; i <= 6; i++) {
            hi = Math.max(hi, Ways.hill(wx(a, a.wide * i / 6f, -0.3f), wz(a, a.wide * i / 6f, -0.3f)));
            lo = Math.min(lo, Math.min(Ways.hill(wx(a, a.wide * i / 6f, -0.3f), wz(a, a.wide * i / 6f, -0.3f)), Ways.hill(wx(a, a.wide * i / 6f, a.deep), wz(a, a.wide * i / 6f, a.deep))));
        }
        a.floor = hi + 0.05f;
        a.low = lo;
    }

    /** Houses side by side along one side of a street, now and then a passage between them. */
    private void along(int line, float side, float from, int least, int most, float shops) { along(line, side, from, Ways.length(line), least, most, shops, 4); }

    /** The far side of the lane behind the shore's row. Where the quarter ends it is shut: house by house, no way between. */
    private void back() {
        float west = Ways.WEST + 236f + 4f, east = Ways.EAST + 237f - 4f;
        along(Ways.BACK, 1f, 0f, east, 2, 3, 0.1f, 99);
        along(Ways.BACK, 1f, east, west, 2, 4, 0.2f, 3);
        along(Ways.BACK, 1f, west, Ways.length(Ways.BACK), 2, 3, 0.1f, 99);
    }

    private void along(int line, float side, float from, float all, int least, int most, float shops, int row0) {
        float w = Ways.WIDE[line], s = from;
        Lot last = null;
        int row = 0;
        while (s < all - 6f) {
            Lot a = null;
            float next = s;
            int bays = 3 + r.nextInt(3);
            for (int b = bays; b >= 2 && a == null; b--) {
                float wide = b * Town.BAY + 0.8f, e = s;
                Ways.at(line, s, p);
                float ax = p[0] - side * p[3] * w, az = p[1] + side * p[2] * w, bx = ax, bz = az;
                while (e < all && Math.hypot(bx - ax, bz - az) < wide) {
                    e += 0.1f;
                    Ways.at(line, Math.min(e, all), p);
                    bx = p[0] - side * p[3] * w;
                    bz = p[1] + side * p[2] * w;
                }
                if (e >= all) continue;
                // its front looks at the street: the way there, square to the front
                float dx = (bx - ax) / wide, dz = (bz - az) / wide, fx = side * dz, fz = -side * dx;
                for (float deep = line == Ways.LANE ? 9f : line == Ways.BACK ? 10f : 11.5f; deep > 6.9f && a == null; deep -= 1.5f) {
                    Lot h = new Lot();
                    h.yaw = (float) Math.atan2(fx, -fz);
                    // across the front from its own left: x grows that way
                    boolean fwd = dx * M4.cos(h.yaw) + dz * M4.sin(h.yaw) > 0f;
                    h.x = fwd ? ax : bx;
                    h.z = fwd ? az : bz;
                    h.wide = wide;
                    h.deep = deep;
                    if (!fits(h, last, -0.12f, -0.45f)) continue;
                    if (last != null && meet(h, last, -1.6f)) continue;
                    h.storeys = least + r.nextInt(most - least + 1);
                    h.kind = STREET;
                    h.shops = shops;
                    h.seed = lots.size();
                    a = h;
                    next = e;
                    if (last != null && row % row0 == 0 && row > 0) {
                        // a passage was left before this one: a way up to the roofs from it
                        if (fwd) h.climbLeft = true; else h.climbRight = true;
                    }
                }
            }
            if (a == null) {
                s += 1.5f;
                last = null;
                continue;
            }
            stand(a);
            lots.add(a);
            last = a;
            row++;
            s = next + (row % row0 == 0 ? 3.4f : 0.02f);
        }
    }

    /** What stands behind the streets: smaller houses, each its own way, room to go round them. */
    private void yards() {
        for (int k = 0; k < 6000; k++) {
            Lot a = new Lot();
            a.wide = 9f + 5f * r.nextFloat();
            a.deep = 7.5f + 2f * r.nextFloat();
            a.x = Ways.EAST - 14f + (Ways.WEST - Ways.EAST + 28f) * r.nextFloat();
            a.z = 44f + (Ways.NORTH - 34f) * r.nextFloat();
            Ways.at(a.z < 118f ? Ways.SECOND : Ways.THIRD, 20f + (a.x + 150f) * 0.9f < 0f ? 0f : Math.min(170f, 20f + (a.x + 150f) * 0.9f), p);
            a.yaw = (float) Math.atan2(p[3], -p[2]) + (r.nextInt(3) == 0 ? 1.5708f : 0f) + (r.nextInt(2) == 0 ? 3.1416f : 0f) + 0.3f * (r.nextFloat() - 0.5f) + 1.5708f;
            if (!fits(a, null, 2.2f + 2.5f * r.nextFloat(), 1.5f)) continue;
            a.kind = YARD;
            a.storeys = 2 + r.nextInt(2);
            a.seed = lots.size();
            stand(a);
            for (int i = 0; i < 4; i++) a.floor = Math.max(a.floor, Ways.hill(wx(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep), wz(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep)) + 0.05f);
            lots.add(a);
        }
        // whose sides no one stands by; and trees where there is room left
        for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            a.left = free(a, -0.9f);
            a.right = free(a, a.wide + 0.9f);
        }
        for (int k = 0; k < 900 && TREES.size() < 70; k++) {
            float x = Ways.EAST + (Ways.WEST - Ways.EAST) * r.nextFloat(), z = Land.YARD + 3f + (Ways.NORTH - Land.YARD - 6f) * r.nextFloat();
            if (Ways.front(x, z) < 1.2f || !open(x, z, 2.1f)) continue;
            tree(x, z, 0.9f + 0.5f * r.nextFloat());
        }
    }

    private boolean free(Lot a, float x) { return open(wx(a, x, a.deep * 0.3f), wz(a, x, a.deep * 0.3f), 0.1f) && open(wx(a, x, a.deep * 0.7f), wz(a, x, a.deep * 0.7f), 0.1f); }

    private boolean open(float x, float z, float by) {
        for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            float c = M4.cos(a.yaw), s = M4.sin(a.yaw), dx = x - a.x, dz = z - a.z, lx = dx * c + dz * s, lz = dz * c - dx * s;
            if (lx > -by && lx < a.wide + by && lz > -by && lz < a.deep + by) return false;
        }
        for (int i = 0; i < TREES.size(); i++) {
            float dx = TREES.get(i)[0] - x, dz = TREES.get(i)[2] - z;
            if (by > 1f && dx * dx + dz * dz < 9f) return false;
        }
        return true;
    }

    private void tree(float x, float z, float size) {
        float y = Ways.hill(x, z);
        TREES.add(new float[]{x, y, z, size});
        Solid.post(x, z, 0.16f * size, y - 1f, y + 1.9f * size);
    }

    // ---- the houses ----

    private void raise(Lot a) {
        if (a.kind < 0) return;
        t.frame(a.yaw, a.x, a.floor, a.z);
        t.deep = a.deep;
        t.drop = Math.max(0.05f, a.floor - a.low);
        t.rnd = new Random(a.seed * 77L + 5);
        int wall = Town.WALLS[(a.seed * 7 + t.rnd.nextInt(3)) % Town.WALLS.length];
        if (a.kind == STREET) {
            t.leftBare = a.left;
            t.rightBare = a.right;
            t.shops = a.shops;
            t.doorBay = t.rnd.nextInt((int) ((a.wide - 0.3f) / Town.BAY));
            t.house(0f, a.wide, a.storeys, wall, a.seed);
            if (a.climbLeft && a.left) t.ladder(0f, 1f, t.lastTop);
            if (a.climbRight && a.right) t.ladder(a.wide, -1f, t.lastTop);
        } else plain(a, wall);
        t.drop = 0f;
        t.deep = Town.DEEP;
        t.straight();
    }

    /** A yard's house: flush windows on all its sides, a roof. */
    private void plain(Lot a, int wall) {
        int shutter = Town.SHUTTERS[t.rnd.nextInt(Town.SHUTTERS.length)];
        t.plainHouse(a.wide, a.storeys, wall, shutter, a.seed);
    }

    // ---- the ground ----

    // a piece of the ground being cut up: x, z of its corners
    private final float[][] cut = new float[8][16];
    private final int[] many = new int[8];

    /** The part of a piece where what f says is over 0 (keep 1) or under it (keep -1); so much at each corner, on along the edges. */
    private void part(int from, int to, float[] f, float keep) {
        int n = many[from], o = 0;
        float[] a = cut[from], b = cut[to];
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float u = f[i] * keep, v = f[j] * keep;
            if (u >= 0f) {
                b[o * 2] = a[i * 2];
                b[o++ * 2 + 1] = a[i * 2 + 1];
            }
            if (u >= 0f != v >= 0f) {
                float k = u / (u - v);
                b[o * 2] = a[i * 2] + (a[j * 2] - a[i * 2]) * k;
                b[o++ * 2 + 1] = a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * k;
            }
        }
        many[to] = o;
    }

    private void lay(int from, float down, boolean road) {
        int n = many[from];
        if (n < 3) return;
        Mesh m = t.m;
        int first = -1, last = -1;
        for (int i = 0; i < n; i++) {
            float x = cut[from][i * 2], z = cut[from][i * 2 + 1], e = 0.8f;
            if (road) m.blue(Math.min(1f, Ways.aside(x, z) / 8f));
            int c = m.corner(x, Ways.hill(x, z) - down, z, Ways.hill(x - e, z) - Ways.hill(x + e, z), 2 * e, Ways.hill(x, z - e) - Ways.hill(x, z + e), x, z);
            if (i == 0) first = c;
            if (i > 1) m.tri(first, last, c);
            last = c;
        }
    }

    /** Asphalt, pavement and yards, cut along the kerbs' true lines out of a coarse net. */
    private void ground() {
        float x0 = Land.TOWN_EAST - 90f, x1 = Land.STREET_END, z0 = 4f, z1 = 214f, step = 2f;
        int nx = (int) ((x1 - x0) / step), nz = (int) ((z1 - z0) / step);
        float[] road = new float[(nx + 1) * 2], yard = new float[(nx + 1) * 2], f = new float[8], g = new float[8];
        for (int j = 0; j <= nz; j++) {
            System.arraycopy(road, nx + 1, road, 0, nx + 1);
            System.arraycopy(yard, nx + 1, yard, 0, nx + 1);
            float z = z0 + j * step;
            for (int i = 0; i <= nx; i++) {
                float x = x0 + i * step;
                boolean by = x > -190f && x < 90f || z < 56f;
                road[nx + 1 + i] = by ? Ways.road(x, z) : 9f;
                yard[nx + 1 + i] = z < Land.FRONT + 6f ? -9f : by ? Math.min(z - Land.FRONT - 6f, Math.min(Ways.front(x, z) - 0.4f, court(x, z))) : 9f;
            }
            if (j == 0) continue;
            for (int i = 0; i < nx; i++) {
                float x = x0 + i * step, zb = z - step;
                if ((x < -196f || x > 100f) && z > 52f) continue;
                for (int k = 0; k < 2; k++) {
                    // corners going round so that they face up
                    int[] cx = k == 0 ? new int[]{0, 0, 1} : new int[]{0, 1, 1}, cz = k == 0 ? new int[]{0, 1, 1} : new int[]{0, 1, 0};
                    many[0] = 3;
                    for (int c = 0; c < 3; c++) {
                        cut[0][c * 2] = x + cx[c] * step;
                        cut[0][c * 2 + 1] = zb + cz[c] * step;
                        f[c] = road[cz[c] * (nx + 1) + i + cx[c]];
                        g[c] = yard[cz[c] * (nx + 1) + i + cx[c]];
                    }
                    if (f[0] > 0f && f[1] > 0f && f[2] > 0f && g[0] > 0f && g[1] > 0f && g[2] > 0f) {
                        t.m.of(Mesh.SAND, 0xC9B48E, 0.95f, Mesh.DULL);
                        lay(0, 0.02f, false);
                        continue;
                    }
                    part(0, 1, f, -1f);
                    part(0, 2, f, 1f);
                    t.m.of(Mesh.ASPHALT, 0x8C8A88, 0.88f, Mesh.DULL);
                    lay(1, Land.WALK - Land.STREET, true);
                    if (many[1] >= 3 && many[2] >= 3) kerb(f);
                    for (int c = 0; c < many[2]; c++) g[c] = many[2] == 3 && many[1] < 3 ? g[c] : -1f;
                    part(2, 3, g, -1f);
                    t.m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
                    lay(3, 0f, false);
                    part(2, 4, g, 1f);
                    t.m.of(Mesh.SAND, 0xC9B48E, 0.95f, Mesh.DULL);
                    lay(4, 0.02f, false);
                }
            }
        }
    }

    /** How far from the vets' forecourt; under 0, on it. */
    private float court(float x, float z) {
        float c = M4.cos(house.yaw), s = M4.sin(house.yaw), dx = x - house.x, dz = z - house.z, lx = dx * c + dz * s, lz = dz * c - dx * s;
        return Math.max(Math.abs(lx - house.wide * 0.5f) - house.wide * 0.5f - 1.2f, Math.max(-6f - lz, lz - 1f));
    }

    /** Along where the roadway is cut from the pavement in the piece in hand: a face of granite, and its top. */
    private void kerb(float[] f) {
        float[] a = cut[0], e = new float[4];
        int n = 0;
        for (int i = 0; i < 3 && n < 2; i++) {
            int j = (i + 1) % 3;
            if (f[i] >= 0f == f[j] >= 0f) continue;
            float k = f[i] / (f[i] - f[j]);
            e[n * 2] = a[i * 2] + (a[j * 2] - a[i * 2]) * k;
            e[n++ * 2 + 1] = a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * k;
        }
        if (n < 2) return;
        float dx = e[2] - e[0], dz = e[3] - e[1], l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 0.01f) return;
        // out, onto the pavement
        float ox = -dz / l, oz = dx / l, w = 0.16f;
        if (Ways.road(e[0] + ox * 0.3f, e[1] + oz * 0.3f) < Ways.road(e[0] - ox * 0.3f, e[1] - oz * 0.3f)) { ox = -ox; oz = -oz; }
        // the pair so ordered that the face looks at the road
        if ((dx * oz - dz * ox) > 0f) {
            float s = e[0]; e[0] = e[2]; e[2] = s;
            s = e[1]; e[1] = e[3]; e[3] = s;
        }
        float ha = Ways.hill(e[0], e[1]), hb = Ways.hill(e[2], e[3]), up = 0.012f, d = Land.WALK - Land.STREET + 0.05f;
        Mesh m = t.m;
        m.of(Mesh.GRANITE, 0xB9B4AA, 0.75f, Mesh.DULL);
        m.open = 0.8f;
        m.quad(e[0], ha - d, e[1], e[2], hb - d, e[3], e[2], hb + up, e[3], e[0], ha + up, e[1]);
        m.open = 1f;
        m.quad(e[0], ha + up, e[1], e[2], hb + up, e[3], e[2] + ox * w, hb + up, e[3] + oz * w, e[0] + ox * w, ha + up, e[1] + oz * w);
    }

    // ---- what is in the streets ----

    /** A flat strip on the roadway: along a line from a to b, so far aside, so wide. */
    private void strip(int line, float a, float b, float aside, float wide) {
        Ways.at(line, a, p);
        Ways.at(line, b, q);
        float w = wide * 0.5f, up = 0.010f - (Land.WALK - Land.STREET);
        float ax = p[0] - p[3] * aside, az = p[1] + p[2] * aside, bx = q[0] - q[3] * aside, bz = q[1] + q[2] * aside;
        float[] x = {ax - p[3] * w, ax + p[3] * w, bx + q[3] * w, bx - q[3] * w}, z = {az + p[2] * w, az - p[2] * w, bz - q[2] * w, bz + q[2] * w};
        Mesh m = t.m;
        int[] c = new int[4];
        for (int i = 0; i < 4; i++) c[i] = m.corner(x[i], Ways.hill(x[i], z[i]) + up, z[i], 0f, 1f, 0f, x[i], z[i]);
        m.tri(c[0], c[2], c[1]);
        m.tri(c[0], c[3], c[2]);
        m.tri(c[0], c[1], c[2]);
        m.tri(c[0], c[2], c[3]);
    }

    private void lines() {
        t.m.of(Mesh.ASPHALT, 0xF2ECDC, 0.7f, Mesh.DULL);
        float all = Ways.length(Ways.AVENUE);
        for (float s = 34f; s < all - 3f; s += 6f) {
            Ways.at(Ways.AVENUE, s + 1.3f, p);
            if (Ways.from(Ways.SECOND, p[0], p[1], null) < 8f || Ways.from(Ways.THIRD, p[0], p[1], null) < 8f) continue;
            strip(Ways.AVENUE, s, s + 1.3f, 0f, 0.13f);
            strip(Ways.AVENUE, s + 1.3f, s + 2.6f, 0f, 0.13f);
        }
        // crossings: by the shore, and on the avenue below each of the two streets
        float[] o = new float[1];
        Ways.from(Ways.AVENUE, -1f, 11.4f, o);
        zebra(Ways.AVENUE, o[0]);
        for (int k = Ways.SECOND; k <= Ways.THIRD; k++) {
            float best = 0f, d = 1e9f;
            for (float s = 0f; s < all; s += 0.5f) {
                Ways.at(Ways.AVENUE, s, p);
                float e = Ways.from(k, p[0], p[1], null);
                if (e < d) { d = e; best = s; }
            }
            zebra(Ways.AVENUE, best - 8.2f);
        }
        // the lane: a long step every meter and a half
        t.m.of(Mesh.GRANITE, 0xC9BFAE, 0.8f, Mesh.DULL);
        for (float s = 7f; s < Ways.length(Ways.LANE) - 7f; s += 1.55f) {
            Ways.at(Ways.LANE, s, p);
            float w = Ways.WIDE[Ways.LANE], y = Ways.hill(p[0], p[1]);
            float[] at = new float[16];
            M4.place(at, p[0], y, p[1], (float) Math.atan2(p[2], -p[3]), 0f, 0f);
            t.m.at = at;
            t.m.box(-w, -0.2f, -0.16f, w, 0.085f, 0.16f);
            t.m.at = null;
        }
    }

    private void zebra(int line, float s) {
        for (float a = -Ways.HALF[line] + 0.5f; a < Ways.HALF[line] - 0.3f; a += 1.02f) strip(line, s - 1.7f, s + 1.7f, a + 0.1f, 0.5f);
    }

    private void lamps() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        for (int k = 0; k <= Ways.BACK; k++) {
            if (k == Ways.LANE) continue;
            float all = Ways.length(k), side = 1f;
            for (float s = k == Ways.AVENUE ? 40f : 8f; s < all - 2f; s += k == Ways.AVENUE ? 15f : k == Ways.BACK ? 26f : 17f, side = -side) {
                Ways.at(k, s, p);
                float d = k == Ways.BACK ? Ways.WIDE[k] - 0.55f : Ways.HALF[k] + 0.55f, x = p[0] - side * p[3] * d, z = p[1] + side * p[2] * d;
                if (Ways.road(x, z) < 0.35f) continue;
                float y = Ways.hill(x, z);
                t.lampAt(x, y, z);
                l.add(new float[]{x, y + 3.98f, z});
            }
            // trees along the avenue, between the lamps
            if (k == Ways.AVENUE) for (float s = 47.5f; s < all - 6f; s += 7.5f) for (int e = -1; e <= 1; e += 2) {
                Ways.at(k, s, p);
                float d = Ways.HALF[k] + 0.95f, x = p[0] - e * p[3] * d, z = p[1] + e * p[2] * d;
                if (Ways.road(x, z) < 0.6f || Ways.from(Ways.SECOND, x, z, null) < 9f || Ways.from(Ways.THIRD, x, z, null) < 9f) continue;
                boolean lit = false;
                for (int i = 0; i < l.size(); i++) if (Math.hypot(l.get(i)[0] - x, l.get(i)[2] - z) < 2.6f) lit = true;
                if (lit) continue;
                tree(x, z, 1.15f + 0.2f * r.nextFloat());
            }
        }
        // the lanterns by the vets' door, as one
        l.add(new float[]{vetsX + M4.sin(vetsYaw) * 0.7f, vetsY + 2.5f, vetsZ - M4.cos(vetsYaw) * 0.7f});
        lights = new float[l.size() * 3];
        for (int i = 0; i < l.size(); i++) System.arraycopy(l.get(i), 0, lights, i * 3, 3);
    }

    /** Across the narrow streets, from house to house: a line, and what was washed. */
    private void washing() {
        int[] colors = {0xF1EBDD, 0xD8E2E4, 0xC8503C, 0xF1EBDD, 0x4A7FA0, 0xE8B64C, 0xEDE4D0, 0x6E9A8C};
        for (int k = Ways.SECOND; k <= Ways.BACK; k++) for (float s = 22f; s < Ways.length(k) - 12f; s += k == Ways.LANE ? 19f : 31f + 8f * r.nextFloat()) {
            Ways.at(k, s, p);
            float w = Ways.WIDE[k] - 0.1f, ax = p[0] - p[3] * w, az = p[1] + p[2] * w, bx = p[0] + p[3] * w, bz = p[1] - p[2] * w;
            // a house to tie it to on either side
            if (open(ax - p[3] * 0.8f, az + p[2] * 0.8f, 0f) || open(bx + p[3] * 0.8f, bz - p[2] * 0.8f, 0f) || Ways.from(Ways.AVENUE, p[0], p[1], null) < 12f) continue;
            float y = Ways.hill(p[0], p[1]) + 6.4f;
            Mesh m = t.m;
            m.of(Mesh.GRANITE, 0xCFC6B4, 0.9f, Mesh.CLOTH);
            int n = 9;
            float[] l = new float[n * 4];
            for (int i = 0; i < n; i++) {
                float u = i / (n - 1f);
                l[i * 4] = ax + (bx - ax) * u;
                l[i * 4 + 1] = y - 0.45f * 4f * u * (1f - u);
                l[i * 4 + 2] = az + (bz - az) * u;
                l[i * 4 + 3] = 0.012f;
            }
            m.pipe(l, 5);
            float u = 0.12f;
            while (u < 0.84f) {
                float len = (0.5f + 0.9f * r.nextFloat()) / (2f * w), v = Math.min(u + len, 0.9f), h = 0.55f + 0.75f * r.nextFloat();
                m.of(Mesh.PLASTER, colors[r.nextInt(colors.length)], 0.95f, Mesh.CLOTH);
                float x0 = ax + (bx - ax) * u, z0 = az + (bz - az) * u, x1 = ax + (bx - ax) * v, z1 = az + (bz - az) * v, y0 = y - 1.8f * u * (1f - u), y1 = y - 1.8f * v * (1f - v), sw = 0.10f * (r.nextFloat() - 0.3f);
                m.quad(x0, y0 - h, z0 + sw, x1, y1 - h, z1 + sw, x1, y1, z1, x0, y0, z0);
                m.quad(x1, y1 - h, z1 + sw, x0, y0 - h, z0 + sw, x0, y0, z0, x1, y1, z1);
                u = v + 0.02f + 0.05f * r.nextFloat();
            }
        }
    }

    /** Where a street is shut: the paving up, planks across it, red lamps on them. */
    private void closed(int line, float where, boolean byX) {
        float best = 0f, d = 1e9f;
        for (float s = 0f; s < Ways.length(line); s += 0.25f) {
            Ways.at(line, s, p);
            float e = Math.abs((byX ? p[0] : p[1]) - where);
            if (e < d) { d = e; best = s; }
        }
        Ways.at(line, best, p);
        // from the open side: its front looks back down the street
        boolean on = byX ? where < 0f == p[2] < 0f : p[3] > 0f;
        float dx = on ? -p[2] : p[2], dz = on ? -p[3] : p[3], w = Ways.WIDE[line] - 0.15f, y = Ways.hill(p[0], p[1]);
        t.frame((float) Math.atan2(dx, -dz), p[0], y, p[1]);
        Mesh m = t.m;
        float z = Land.FRONT, g = Land.WALK - 0.14f;
        for (float x = -w + 0.2f; x < w; x += (2 * w - 0.4f) / 4f) {
            m.of(Mesh.WOOD, 0x9C7A52, 0.85f, Mesh.DULL);
            m.box(x - 0.05f, g - 0.4f, z - 0.05f, x + 0.05f, g + 1.35f, z + 0.05f);
            m.box(x - 0.04f, g - 0.4f, z + 0.5f, x + 0.04f, g + 0.12f, z + 0.6f);
            m.quad(x + 0.04f, g + 0.02f, z + 0.6f, x + 0.04f, g + 1.0f, z + 0.05f, x - 0.04f, g + 1.0f, z + 0.05f, x - 0.04f, g + 0.02f, z + 0.6f);
        }
        for (int k = 0; k < 2; k++) {
            float y0 = g + 0.42f + 0.5f * k;
            int n = (int) (2 * w / 0.42f);
            for (int i = 0; i < n; i++) {
                m.of(Mesh.WOOD, (i + k) % 2 == 0 ? 0xC23A28 : 0xEFE8DA, 0.6f, Mesh.DULL);
                m.box(-w + 2 * w * i / n, y0, z - 0.09f, -w + 2 * w * (i + 1) / n, y0 + 0.24f, z - 0.05f);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
            m.lathe(s * w * 0.5f + 0.1f, z, new float[]{0.09f, g + 1.35f, 0.09f, g + 1.4f, 0.0f, g + 1.41f}, 10);
            m.of(Mesh.PLASTER, 0xFF5A30, 0.3f, Mesh.LAMP);
            m.lathe(s * w * 0.5f + 0.1f, z, new float[]{0.07f, g + 1.4f, 0.075f, g + 1.56f, 0.0f, g + 1.6f}, 10);
        }
        // sand to lay it in, stones in a heap
        m.of(Mesh.SAND, 0xE2C894, 0.95f, Mesh.DULL);
        m.stone(-1.4f, g - 0.1f, z + 2.6f, 1.7f, 0.95f, 1.5f, 1.6f, 0.12f, 5, 14);
        Random h = new Random(line * 31 + (byX ? 1 : 0));
        m.of(Mesh.GRANITE, 0xA7A096, 0.85f, Mesh.DULL);
        for (int i = 0; i < 46; i++) {
            float a = h.nextFloat() * 6.28f, e = 1.1f * (float) Math.sqrt(h.nextFloat());
            m.stone(1.9f + e * M4.cos(a), g + 0.08f + Math.max(0f, 0.75f - 0.7f * e) * h.nextFloat(), z + 2.4f + e * M4.sin(a), 0.11f, 0.09f, 0.13f, 4.5f, 0.1f, i, 5);
        }
        Solid.bar(-w - 0.4f, z - 0.12f, w + 0.4f, z + 0.12f, g - 0.5f, g + 1.3f);
        Solid.veil(-w - 0.4f, z - 0.12f, w + 0.4f, z + 0.12f, g + 1.3f, 90f);
        t.straight();
    }

    /** More of the town, up the hill and to both sides: plain, only seen from afar. */
    private void beyond() {
        Random h = new Random(5);
        for (float row = 50f; row < 350f; row += 19f) {
            float x = -330f - 20f * h.nextFloat();
            while (x < 230f) {
                float w = 11f + 11f * h.nextFloat(), z = row + 7f * M4.sin(x / 37f + row) + 5f * h.nextFloat(), yaw = 0.35f * M4.sin(x / 61f + row / 40f) + 0.2f * (h.nextFloat() - 0.5f), at = x + w * 0.5f;
                float keep = x;
                x += w + (h.nextInt(3) == 0 ? 8f * h.nextFloat() : 0.6f);
                boolean mine = at > Ways.EAST - 40f && at < Ways.WEST + 40f && z < Ways.NORTH + 30f;
                if (mine) {
                    // only where nothing of the quarter's own is
                    Lot a = new Lot();
                    a.x = keep;
                    a.z = z;
                    a.yaw = yaw;
                    a.wide = w;
                    a.deep = 10f;
                    if (keep > Ways.EAST - 6f - w && keep < Ways.WEST + 4f && z < Ways.NORTH + 4f || !fits(a, null, 0.6f, 0.6f)) continue;
                }
                if (Land.inHead(at, z) > -14f || at > 100f && z < 70f || h.nextFloat() > 1.25f - Math.max(0f, z - 150f) / 260f) continue;
                far(keep, z, yaw, w, 9f + 3.3f * h.nextInt(3), Town.WALLS[h.nextInt(Town.WALLS.length)], h);
            }
        }
        // a clock tower and a dome over them
        float y = Ways.hill(-196f, 128f), z = 128f;
        Mesh m = t.m;
        t.plaster(0xE8CDA0);
        m.box(-200f, y - 6f, z - 4f, -192f, y + 30f, z + 4f);
        m.of(Mesh.TILES, 0x3E7F74, 0.6f, Mesh.DULL);
        m.lathe(-196f, z, new float[]{5.6f, y + 30f, 4.2f, y + 33f, 1.2f, y + 39f, 0.05f, y + 43f}, 4);
        y = Ways.hill(78f, 168f);
        t.plaster(0xEAD9BC);
        m.lathe(78f, 168f, new float[]{9f, y - 6f, 9f, y + 15f, 9.6f, y + 15.4f, 9.6f, y + 16.2f}, 32);
        m.of(Mesh.TILES, 0x4B8C7E, 0.55f, Mesh.DULL);
        m.lathe(78f, 168f, new float[]{9f, y + 16.2f, 8.6f, y + 19f, 7.4f, y + 21.6f, 5.4f, y + 23.8f, 2.8f, y + 25.2f, 0.7f, y + 25.8f, 0.6f, y + 28f, 0.02f, y + 28.4f}, 32);
    }

    private void far(float x, float z, float yaw, float w, float high, int wall, Random h) {
        float y = Place.country(x + w * 0.5f, z);
        t.frame(yaw, x, y, z);
        Mesh m = t.m;
        float f = Land.FRONT, b = Land.WALK - 4f, e = Land.WALK + high, d = 10f;
        t.plaster(wall);
        t.front(0f, b, w, e, f);
        m.quad(0f, b, f, 0f, b, f + d, 0f, e, f + d, 0f, e, f);
        m.quad(w, b, f + d, w, b, f, w, e, f, w, e, f + d);
        m.quad(0f, b, f + d, w, b, f + d, w, e, f + d, 0f, e, f + d);
        for (float q = 1f; q < w - 1.4f; q += 2.7f) for (float u = Land.WALK + 1f; u < e - 1.9f; u += 3.3f) {
            t.glass(q, u, q + 0.95f, u + 1.8f, f - 0.02f);
        }
        m.of(Mesh.TILES, h.nextInt(2) == 0 ? 0xCF6A46 : 0xC05C3C, 0.85f, Mesh.DULL);
        m.quad(w + 0.3f, e, f - 0.5f, -0.3f, e, f - 0.5f, -0.3f, e + 2.2f, f + d * 0.5f, w + 0.3f, e + 2.2f, f + d * 0.5f);
        m.quad(-0.3f, e, f + d + 0.5f, w + 0.3f, e, f + d + 0.5f, w + 0.3f, e + 2.2f, f + d * 0.5f, -0.3f, e + 2.2f, f + d * 0.5f);
        t.straight();
    }

    // ---- the vets' ----

    private Lot house;

    /** Its place is taken first: a little back from the third street, a forecourt before it. */
    private void vets() {
        float best = 0f, d = 1e9f;
        for (float s = 0f; s < Ways.length(Ways.THIRD); s += 0.25f) {
            Ways.at(Ways.THIRD, s, p);
            float e = Math.abs(p[0] + 116f);
            if (e < d) { d = e; best = s; }
        }
        Ways.at(Ways.THIRD, best, p);
        // the uphill side of the street; its front looks down at it
        float fx = p[3], fz = -p[2];
        if (fz > 0f) { fx = -fx; fz = -fz; }
        house = new Lot();
        house.kind = -1;
        house.yaw = (float) Math.atan2(fx, -fz);
        house.wide = 5 * Town.BAY + 0.8f;
        house.deep = 11f;
        float back = Ways.WIDE[Ways.THIRD] + 5.2f, cx = p[0] - fx * back, cz = p[1] - fz * back;
        house.x = cx - house.wide * 0.5f * M4.cos(house.yaw);
        house.z = cz - house.wide * 0.5f * M4.sin(house.yaw);
        stand(house);
        lots.add(house);
        // no one builds on the forecourt
        Lot yard = new Lot();
        yard.kind = -2;
        yard.yaw = house.yaw;
        yard.wide = house.wide + 4f;
        yard.deep = 5.0f;
        yard.x = wx(house, -2f, -5.1f);
        yard.z = wz(house, -2f, -5.1f);
        lots.add(yard);
        vetsX = cx;
        vetsY = house.floor;
        vetsZ = cz;
        vetsYaw = house.yaw;
    }

    /** A place before the vets' door: so far out from it, so far to the side. */
    static void before(float out, float aside, float[] o) {
        o[0] = vetsX + M4.sin(vetsYaw) * out + M4.cos(vetsYaw) * aside;
        o[1] = vetsZ - M4.cos(vetsYaw) * out + M4.sin(vetsYaw) * aside;
    }

    private void clinic() {
        t.frame(house.yaw, house.x, house.floor, house.z);
        t.deep = house.deep;
        t.drop = Math.max(0.05f, house.floor - house.low);
        t.rnd = new Random(12);
        t.vets(house.wide);
        t.drop = 0f;
        t.deep = Town.DEEP;
        t.straight();
    }
}
