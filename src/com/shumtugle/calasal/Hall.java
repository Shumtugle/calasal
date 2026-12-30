package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * A way into a house, for those too tall for the ordinary doors: a portal near three meters high,
 * its leaves folded back, a passage behind it with lamps, letterboxes, someone's bicycle. Some go
 * right through to the other side; from some a stair goes up, for people; in some there is a well
 * as high as the house, with an iron cage in it, and a hut on the ridge where that comes out.
 * All its places are in the house's own frame: along the front, up from the floor, in from the street.
 */
final class Hall {
    /** Half its width, its height; half the portal's opening, how high that is; how thick the walls. */
    static final float HALF = 1.3f, HIGH = 3.1f, DOOR = 1.0f, DOOR_HIGH = 2.92f, WALL = 0.35f;
    /** The stair's opening, its rise, its run; the well's breadth. */
    static final float STAIR = 1.15f, UP = 2.6f, RUN = 3.05f, WELL = 4f, CAGE = 1.0f;
    static final ArrayList<Hall> ALL = new ArrayList<Hall>();

    final Lot lot;
    int bay;
    /** Its middle; whether it goes through, has a stair, a lift; on which side of it, -1 or 1. */
    float cx, way;
    boolean through, stair, lift;
    /** Shut at the back by a neighbour. */
    private boolean tight;
    /** Where the stair's opening begins; the well's ends; the cage's middle; how high the roof is it comes out on. */
    float a0, w0, w1, kx, kz, level;
    /** How far under its floor the ground is behind the house. */
    float down;

    private Hall(Lot a) { lot = a; }

    // ---- which houses have one ----

    private static float chance(Lot a, int n) { return Noise.hash(a.seed * 29 + a.kind, n, 133); }

    private static float middle(Lot a, int bay) { return (a.wide - Town.bays(a.wide) * Town.BAY) * 0.5f + (bay + 0.5f) * Town.BAY; }

    /** What could be made at that bay; null, nothing. */
    private static Hall at(Lot a, int bay, Quarter q) {
        Hall h = new Hall(a);
        h.bay = bay;
        h.cx = middle(a, bay);
        if (h.cx - HALF < 0.4f || h.cx + HALF > a.wide - 0.4f) return null;
        // where a street bends, two houses on the inside of it stand a little in one another: no passage where the other's wall would be in it
        for (float z = -0.6f; z <= a.deep + 1.4f; z += 0.4f) for (int s = -2; s <= 2; s++) if (q.taken(a, a.wx(h.cx + s * HALF * 0.5f, z), a.wz(h.cx + s * HALF * 0.5f, z), z > a.deep ? 0f : 0.05f)) { if (z > a.deep + 0.2f) h.tight = true; else return null; }
        // the ground may not come up through its floor
        for (float z = 0f; z <= a.deep; z += 0.5f) for (int s = -1; s <= 1; s++) if (Ways.hill(a.wx(h.cx + s * HALF, z), a.wz(h.cx + s * HALF, z)) > a.floor + 0.10f) return null;
        float g = 9f;
        for (int s = -1; s <= 1; s++) g = Math.min(g, a.floor - Ways.hill(a.wx(h.cx + s, a.deep + 1f), a.wz(h.cx + s, a.deep + 1f)));
        // as far down as the last step will come to, on ground that goes on falling
        for (int k = 0; k < 4; k++) {
            float z = a.deep + 0.6f + h.steps() * 0.3f;
            for (int s = -1; s <= 1; s++) h.down = Math.max(h.down, a.floor - Ways.hill(a.wx(h.cx + s, z), a.wz(h.cx + s, z)));
        }
        h.through = g > -0.16f && h.down < 1.5f && !h.tight;
        float out = h.steps() * 0.3f + 1.6f;
        for (float z = 0.5f; z < out && h.through; z += 0.4f) for (int s = -1; s <= 1; s++) {
            float x = a.wx(h.cx + s * 1.1f, a.deep + z), w = a.wz(h.cx + s * 1.1f, a.deep + z);
            if (!q.open(x, w, 0.35f) || w > 36f && Ways.open(x, w) < 1.5f || Ways.river(x, w) < 9.5f || a.kind != Lot.SHORE && w < Land.FRONT + Town.DEEP + 1.2f) h.through = false;
        }
        for (int i = 0; i < Quarter.TREES.size() && h.through; i++) {
            float[] t = Quarter.TREES.get(i);
            float dx = t[0] - a.wx(h.cx, a.deep + 1.6f), dz = t[2] - a.wz(h.cx, a.deep + 1.6f);
            if (dx * dx + dz * dz < 2.4f * 2.4f) h.through = false;
        }
        float left = h.cx - HALF, right = a.wide - h.cx - HALF;
        h.way = right > left ? 1f : -1f;
        h.stair = Math.max(left, right) > 4.35f;
        h.a0 = 2.3f;
        return h;
    }

    /** Whether the well and the cage would fit; if so, they are its. */
    private boolean raise() {
        Lot a = lot;
        if (a.storeys < 3 || a.deep < 9.9f || (way > 0f ? a.wide - cx : cx) - HALF < WELL + 0.25f) return false;
        lift = true;
        stair = false;
        kx = cx + way * (HALF + 0.12f + CAGE);
        kz = a.deep * 0.5f - 0.11f;
        w1 = kz + CAGE + 0.15f;
        w0 = kz - CAGE - 0.15f - 2.9f;
        level = a.loft ? Loft.level() : a.storeys * Town.STOREY + 0.5f + 2.32f;
        return true;
    }

    /** Which of all these houses have a way in, which of those a lift: spread out, so that none is far to seek. */
    static void choose(ArrayList<Lot> lots, Quarter q) {
        ALL.clear();
        // Freedie's before all others: the lift on the side away from its rooms
        for (int i = 0; i < lots.size(); i++) if (lots.get(i).loft) {
            Lot a = lots.get(i);
            Hall h = at(a, Loft.BAY, q);
            h.way = -1f;
            h.raise();
            a.hall = h;
            a.boxed();
            ALL.add(h);
        }
        for (int turn = 0; turn < 2; turn++) for (int o = 0; o < 64; o++) for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            // in an order of their own, not the street's
            if (a.kind != Lot.STREET && a.kind != Lot.SHORE || a.hall != null || a.mirror || (int) (chance(a, 1) * 63.99f) != o) continue;
            if (a.kind == Lot.SHORE && (a.mx < Ways.EAST - 40f || a.mx > Ways.WEST + 45f)) continue;
            // no use in one behind the planks a street is shut with
            if (a.kind == Lot.STREET && (a.line >= Ways.HALLS ? a.line == Ways.GARDEN || Ways.open(a.mx, a.mz) < 7f : a.line >= Ways.UPPER || a.line == Ways.BOULEVARD ? Ways.upper(a.mx, a.mz) < 7f : a.line >= Ways.BRIDGE ? Ways.east(a.mx, a.mz) < 7f || a.line == Ways.HOME : Ways.open(a.mx, a.mz) < 9f)) continue;
            float mine = turn == 0 ? 46f : 15f;
            boolean near = false;
            for (int k = 0; k < ALL.size() && !near; k++) {
                Hall h = ALL.get(k);
                float dx = h.lot.mx - a.mx, dz = h.lot.mz - a.mz;
                near = dx * dx + dz * dz < mine * mine;
            }
            if (near) continue;
            int n = Town.bays(a.wide), from = (int) (chance(a, 2) * 0.999f * n);
            Hall best = null;
            for (int b = 0; b < n; b++) {
                Hall h = at(a, (from + b) % n, q);
                if (h == null) continue;
                if (turn == 0) { if (h.raise() && (best == null || h.through && !best.through)) best = h; }
                else if (h.through && (best == null || h.stair && !best.stair)) best = h;
            }
            if (best == null) continue;
            a.hall = best;
            a.boxed();
            ALL.add(best);
        }
    }

    // ---- where one is, asked in the house's own frame ----

    float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    /** Which one a place is in, or in the doorway of; null, none. */
    static Hall by(float x, float y, float z) {
        for (int i = 0; i < ALL.size(); i++) {
            Hall h = ALL.get(i);
            float dx = x - h.lot.mx, dz = z - h.lot.mz;
            if (dx * dx + dz * dz > (h.lot.loft ? 260f : 170f)) continue;
            float u = h.inX(x, z), v = h.inZ(x, z), up = y - h.lot.floor;
            if (v < -0.8f || v > h.lot.deep + 0.8f || up < -0.5f || up > (h.lift ? h.level - 2.4f : HIGH)) continue;
            float a = h.cx - HALF - (h.lift && h.way < 0f ? WELL : 0f), b = h.cx + HALF + (h.lift && h.way > 0f ? WELL : 0f);
            if (u > a - 0.1f && u < b + 0.1f) return h;
        }
        return null;
    }

    /** The nearest whose house is close by; null, none. */
    static Hall close(float x, float z) {
        float best = 18f * 18f;
        Hall o = null;
        for (int i = 0; i < ALL.size(); i++) {
            Lot a = ALL.get(i).lot;
            float dx = a.mx - x, dz = a.mz - z, d = dx * dx + dz * dz;
            if (d < best) { best = d; o = ALL.get(i); }
        }
        return o;
    }

    /** How far in out of the open a place in it is, 0 to 1; how much of the day still comes to it, into o. */
    void light(float x, float z, float[] o) {
        float v = inZ(x, z), in = v, day = (float) Math.exp(-Math.max(0f, v) / 1.7f);
        if (through) {
            in = Math.min(in, lot.deep - v);
            day += (float) Math.exp(-Math.max(0f, lot.deep - v) / 1.7f);
        }
        o[0] = Noise.step(-0.5f, 0.9f, in);
        o[1] = Math.min(1f, day);
    }

    // ---- what is solid of it; the house's frame is set ----

    private static final float F = Land.FRONT, W = Land.WALK;

    int steps() { return Math.min(10, Math.max(0, (int) Math.ceil((down - 0.05f) / 0.16f))); }

    private static void block(float x0, float z0, float x1, float z1, float y0, float y1) { Solid.block(Math.min(x0, x1), F + z0, Math.max(x0, x1), F + z1, W + y0, W + y1); }

    private static void veil(float x0, float z0, float x1, float z1, float y0, float y1) { Solid.veil(Math.min(x0, x1), F + z0, Math.max(x0, x1), F + z1, W + y0, W + y1); }

    /** The house with this in it: from so far down up to its top. */
    void solid(float low, float top) {
        float c0 = cx - HALF, c1 = cx + HALF, d = lot.deep, wide = lot.wide, up = top + 0.1f;
        block(c0, 0f, c1, d, low, 0f);
        block(c0, 0f, c1, d, HIGH, up);
        for (int e = 0; e < 2; e++) {
            float z0 = e == 0 ? 0f : d - WALL, z1 = z0 + WALL;
            if (e == 1 && !through) { block(c0, z0, c1, z1, -0.1f, HIGH + 0.1f); continue; }
            block(c0, z0, cx - DOOR, z1, -0.1f, HIGH + 0.1f);
            block(cx + DOOR, z0, c1, z1, -0.1f, HIGH + 0.1f);
            block(cx - DOOR, z0, cx + DOOR, z1, DOOR_HIGH, HIGH + 0.1f);
        }
        for (int s = -1; s <= 1; s += 2) {
            float in = cx + s * HALF, out = s < 0 ? 0f : wide;
            if (!lift || s != way) { block(in, 0f, out, d, low, up); continue; }
            float far = in + s * WELL;
            block(far, 0f, out, d, low, up);
            block(in, 0f, far, w0, low, up);
            block(in, w1, far, d, low, up);
            block(in, w0, far, w1, low, 0f);
            block(in, w0, far, w1, top - 0.15f, up);
            block(in, w0, in + s * 0.15f, w1, HIGH - 0.12f, top);
            // the stair is not for such feet; the cage's sides, which the eye goes through
            veil(in + s * 2.85f, w0, far, w1, 0f, top);
            veil(in, kz - CAGE - 0.1f, in + s * 2.3f, kz - CAGE, 0f, top);
            veil(in, kz + CAGE, in + s * 2.3f, kz + CAGE + 0.1f, 0f, top);
            veil(in + s * 2.12f, kz - CAGE, in + s * 2.3f, kz + CAGE, 0f, top);
            // the hut on the ridge, open the way one came in below; a flat before it
            block(kx - CAGE, kz - CAGE, kx + CAGE, kz + CAGE, top + 0.1f, level);
            block(kx - s * 2.7f, kz - 0.95f, kx - s * CAGE, kz + 0.95f, top + 0.1f, level);
            block(kx + s * CAGE, kz - CAGE - 0.15f, kx + s * (CAGE + 0.15f), kz + CAGE + 0.15f, top + 0.1f, level + 3f);
            block(kx - CAGE, kz - CAGE - 0.15f, kx + CAGE, kz - CAGE, top + 0.1f, level + 3f);
            block(kx - CAGE, kz + CAGE, kx + CAGE, kz + CAGE + 0.15f, top + 0.1f, level + 3f);
            block(kx - CAGE - 0.25f, kz - CAGE - 0.3f, kx + CAGE + 0.25f, kz + CAGE + 0.3f, level + 2.95f, level + 3.15f);
        }
        int n = steps();
        if (through) for (int k = 0; k < n; k++) block(cx - 1.25f, d + 0.3f * k + 0.05f, cx + 1.25f, d + 0.3f * k + 0.35f, -down - 0.5f, -down * k / n - (k == 0 ? 0.02f : 0f));
    }

    // ---- what is seen of it ----

    private Mesh m;
    private final float[] lamps = new float[36];
    private int lit;

    private void lamp(float x, float y, float z) {
        lamps[lit++] = x;
        lamps[lit++] = y;
        lamps[lit++] = z;
    }

    /** How much of its lamps' light a face there has. */
    private float glow(float x, float y, float z, float nx, float ny, float nz) {
        float g = 0.09f;
        for (int i = 0; i < lit; i += 3) {
            float dx = lamps[i] - x, dy = lamps[i + 1] - y, dz = lamps[i + 2] - z, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-3f;
            g += 0.95f * (0.28f + 0.72f * Math.max(0f, (dx * nx + dy * ny + dz * nz) / d)) / (1f + 0.42f * d * d);
        }
        return Math.min(1f, g);
    }

    private float day(float z) { return Math.min(1f, 0.85f * (float) Math.exp(-Math.max(0f, z) / 1.5f) + (through ? 0.85f * (float) Math.exp(-Math.max(0f, lot.deep - z) / 1.5f) : 0f)); }

    private void stuff(int layer, int color, float rough) { m.of(layer, color, rough, Mesh.ROOM); }

    /** A flat face, cut small enough to be lit by its corners: from a corner along u and along v; it looks along u x v. */
    private void face(float ax, float ay, float az, float ux, float uy, float uz, float vx, float vy, float vz, float cell) {
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-6f) return;
        nx /= l; ny /= l; nz /= l;
        float U = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), V = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        int n = Math.max(1, (int) Math.ceil(U / cell)), k = Math.max(1, (int) Math.ceil(V / cell)), first = m.verts;
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float a = i / (float) n, b = j / (float) k, x = ax + ux * a + vx * b, y = ay + uy * a + vy * b, z = az + uz * a + vz * b;
            m.open = glow(x, y, z, nx, ny, nz);
            m.day = day(z);
            // the grain of wood runs the longer way
            if (m.layer == Mesh.WOOD && V > U) m.corner(x, W + y, F + z, nx, ny, nz, ay + V * b, ax + az + U * a);
            else m.corner(x, W + y, F + z, nx, ny, nz, ax + az + ay + U * a, ay + V * b);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int q = first + j * (n + 1) + i;
            m.tri(q, q + 1, q + n + 2);
            m.tri(q, q + n + 2, q + n + 1);
        }
        m.open = 1f;
        m.day = 0f;
    }

    private void box(float x0, float y0, float z0, float x1, float y1, float z1) {
        float x = x1 - x0, y = y1 - y0, z = z1 - z0, c = 2.5f;
        face(x0, y0, z1, x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z0, -x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z1, 0f, 0f, -z, 0f, y, 0f, c);
        face(x0, y0, z0, 0f, 0f, z, 0f, y, 0f, c);
        face(x0, y1, z1, x, 0f, 0f, 0f, 0f, -z, c);
        face(x0, y0, z0, x, 0f, 0f, 0f, 0f, z, c);
    }

    /** The same whichever way along x it was given. */
    private void bar(float x0, float y0, float z0, float x1, float y1, float z1) { box(Math.min(x0, x1), y0, Math.min(z0, z1), Math.max(x0, x1), y1, Math.max(z0, z1)); }

    /** A piece of wall square to x, looking along s: painted as high as a shoulder, white over that. */
    private void wall(float x, float z0, float z1, float y0, float y1, float s, int paint) {
        if (z1 - z0 < 0.02f) return;
        float edge = 1.38f;
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? y0 : Math.max(y0, edge), b = k == 0 ? Math.min(y1, edge) : y1;
            if (b - a < 0.01f) continue;
            stuff(Mesh.PLASTER, k == 0 ? paint : 0xEFE6D2, k == 0 ? 0.45f : 0.9f);
            if (s > 0f) face(x, a, z1, 0f, 0f, z0 - z1, 0f, b - a, 0f, 0.95f); else face(x, a, z0, 0f, 0f, z1 - z0, 0f, b - a, 0f, 0.95f);
        }
        if (y0 < edge && y1 > edge) {
            stuff(Mesh.PLASTER, Town.mix(paint, 0x2A2420, 0.6f), 0.5f);
            float o = x + s * 0.004f;
            if (s > 0f) face(o, edge - 0.02f, z1, 0f, 0f, z0 - z1, 0f, 0.04f, 0f, 3f); else face(o, edge - 0.02f, z0, 0f, 0f, z1 - z0, 0f, 0.04f, 0f, 3f);
        }
    }

    /** The same square to z, looking along s. */
    private void across(float z, float x0, float x1, float y0, float y1, float s, int paint) {
        if (x1 - x0 < 0.02f) return;
        float edge = 1.38f;
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? y0 : Math.max(y0, edge), b = k == 0 ? Math.min(y1, edge) : y1;
            if (b - a < 0.01f) continue;
            stuff(Mesh.PLASTER, k == 0 ? paint : 0xEFE6D2, k == 0 ? 0.45f : 0.9f);
            if (s > 0f) face(x0, a, z, x1 - x0, 0f, 0f, 0f, b - a, 0f, 0.95f); else face(x1, a, z, x0 - x1, 0f, 0f, 0f, b - a, 0f, 0.95f);
        }
    }

    private static final int[] PAINTS = {0x4F8E86, 0x7C9A66, 0xB56A50, 0x54799A, 0xA88A4C};

    /** All of it into t: the portal with the house, what is inside with the small things, a warm glow in the doorway for afar. */
    void draw(Town t, int stone, int shutter) {
        float c0 = cx - HALF, c1 = cx + HALF, d = lot.deep;
        int paint = PAINTS[(int) (chance(lot, 5) * 0.999f * PAINTS.length)], leaf = Town.mix(shutter, 0x3A2A1E, 0.35f);
        lit = 0;
        for (float z = 1.7f; z < d - 0.8f; z += 3.4f) lamp(cx, 2.62f, z);
        if (stair) lamp(cx + way * (HALF + RUN + 0.6f), UP + 1.9f, a0 + 1.5f);
        if (lift) for (int s = 0; s < lot.storeys; s++) lamp(cx + way * (HALF + 3.7f), s * Town.STOREY + 2.5f, s % 2 == 0 ? w1 - 0.35f : w0 + 0.35f);
        m = t.m;
        portal(0f, 1f, stone, leaf);
        if (through) portal(d, -1f, stone, leaf);
        m = t.far;
        stuff(Mesh.PLASTER, Town.mix(paint, 0xEFE6D2, 0.6f), 0.9f);
        glowing(0.5f, -1f);
        if (through) glowing(d - 0.5f, 1f);
        m = t.near;
        passage(c0, c1, d, paint, leaf);
        if (stair) stairs(paint);
        if (lift) well(paint, leaf);
        if (lift) hut(t);
        m = null;
    }

    /** A plain lit face across the passage: what is made out of it from far off. */
    private void glowing(float z, float s) {
        m.open = 0.55f;
        m.day = 0.2f;
        float x0 = cx - DOOR, x1 = cx + DOOR, y1 = DOOR_HIGH;
        int a = m.corner(s < 0f ? x1 : x0, W, F + z, 0f, 0f, s, 0f, 0f), b = m.corner(s < 0f ? x0 : x1, W, F + z, 0f, 0f, s, 2f, 0f), c = m.corner(s < 0f ? x0 : x1, W + y1, F + z, 0f, 0f, s, 2f, 3f), e = m.corner(s < 0f ? x1 : x0, W + y1, F + z, 0f, 0f, s, 0f, 3f);
        m.tri(a, b, c);
        m.tri(a, c, e);
        m.open = 1f;
        m.day = 0f;
    }

    private static void solid(Mesh m, float x0, float y0, float z0, float x1, float y1, float z1) { m.box(x0, W + y0, F + Math.min(z0, z1), x1, W + y1, F + Math.max(z0, z1)); }

    /** The doorway in the wall at z, looking out against s: its reveal, a frame of pale stone, a lantern over it. */
    private void portal(float z, float s, int stone, int leaf) {
        float x0 = cx - DOOR, x1 = cx + DOOR, y = DOOR_HIGH, in = z + s * WALL, a = Math.min(z, in), w = WALL;
        stuff(Mesh.PLASTER, stone, 0.9f);
        // through the thickness of the wall
        face(x0, 0f, a + w, 0f, 0f, -w, 0f, y, 0f, 1f);
        face(x1, 0f, a, 0f, 0f, w, 0f, y, 0f, 1f);
        face(x0, y, a, x1 - x0, 0f, 0f, 0f, 0f, w, 1f);
        stuff(Mesh.GRANITE, 0xCDC3B2, 0.8f);
        face(x0, floor(a + w), a + w, x1 - x0, 0f, 0f, 0f, floor(a) - floor(a + w), -w, 1f);
        m.of(Mesh.GRANITE, 0xE6DCC8, 0.8f, Mesh.DULL);
        float o = z - s * 0.13f, i = z + s * 0.02f;
        solid(m, x0 - 0.28f, 0f, o, x0, y, i);
        solid(m, x1, 0f, o, x1 + 0.28f, y, i);
        solid(m, x0 - 0.34f, 0f, z - s * 0.18f, x0 + 0.03f, 0.34f, i);
        solid(m, x1 - 0.03f, 0f, z - s * 0.18f, x1 + 0.34f, 0.34f, i);
        solid(m, x0 - 0.34f, y, z - s * 0.19f, x1 + 0.34f, y + 0.13f, i);
        solid(m, x0 - 0.42f, y + 0.13f, z - s * 0.30f, x1 + 0.42f, y + 0.24f, i);
        solid(m, cx - 0.13f, y - 0.10f, z - s * 0.24f, cx + 0.13f, y + 0.13f, i);
        // a lantern on either side
        for (int e = -1; e <= 1; e += 2) {
            float x = cx + e * (DOOR + 0.14f), v = F + z - s * 0.30f;
            m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
            solid(m, x - 0.02f, 2.36f, z - s * 0.32f, x + 0.02f, 2.40f, z - s * 0.12f);
            m.lathe(x, v, new float[]{0.12f, W + 2.32f, 0.03f, W + 2.42f, 0f, W + 2.43f}, 8);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(x, v, new float[]{0.0f, W + 2.06f, 0.06f, W + 2.08f, 0.085f, W + 2.32f}, 8);
        }
        // the leaves, folded back along the passage's walls
        float l0 = in + s * 0.02f, l1 = in + s * 0.96f;
        for (int e = -1; e <= 1; e += 2) {
            float x = cx + e * (HALF - 0.02f), q = cx + e * (HALF - 0.075f), r = cx + e * (HALF - 0.098f);
            stuff(Mesh.WOOD, leaf, 0.55f);
            bar(x, 0.02f, l0, q, y - 0.03f, l1);
            stuff(Mesh.WOOD, Town.mix(leaf, 0xFFFFFF, 0.12f), 0.55f);
            for (int k = 0; k < 3; k++) bar(q, 0.16f + k * 0.92f, l0 + s * 0.12f, r, 0.94f + k * 0.92f, l1 - s * 0.12f);
            stuff(Mesh.PLASTER, 0xC79A48, 0.35f);
            bar(q, 1.05f, l1 - s * 0.09f, q - e * 0.06f, 1.30f, l1 - s * 0.06f);
        }
        int n = steps();
        if (s < 0f) for (int k = 0; k < n; k++) {
            m.of(Mesh.GRANITE, 0xCDC3B2, 0.8f, Mesh.DULL);
            solid(m, cx - 1.25f, -down - 0.5f, lot.deep + 0.3f * k + (k == 0 ? -0.02f : 0.05f), cx + 1.25f, -down * k / n - (k == 0 ? 0.004f : 0f), lot.deep + 0.3f * k + 0.35f);
        }
    }

    /** The floor's height there: level, but never under the ground, where that comes up a hand's breadth. */
    private float floor(float z) {
        float g = 0f;
        for (int s = -1; s <= 1; s++) g = Math.max(g, Ways.hill(lot.wx(cx + s * HALF, z), lot.wz(cx + s * HALF, z)) - lot.floor + 0.012f);
        return Math.max(0.004f, g);
    }

    private void passage(float c0, float c1, float d, int paint, int leaf) {
        float z0 = WALL, z1 = d - WALL;
        // tiles, two and two
        int nx = 4, nz = Math.round((z1 - z0) / 0.65f);
        int dark = Town.mix(paint, 0x4A3A34, 0.55f);
        for (int j = 0; j < nz; j++) for (int i = 0; i < nx; i++) {
            float x = c0 + (c1 - c0) * i / nx, z = z0 + (z1 - z0) * j / nz;
            stuff(Mesh.GRANITE, (i + j) % 2 == 0 ? 0xE6DCC6 : dark, 0.35f);
            float w = (z1 - z0) / nz, a = floor(z + w), b = floor(z);
            face(x, a, z + w, (c1 - c0) / nx, 0f, 0f, 0f, b - a, -w, 1f);
        }
        stuff(Mesh.PLASTER, 0xF3EBDA, 0.9f);
        face(c0, HIGH, z0, c1 - c0, 0f, 0f, 0f, 0f, z1 - z0, 0.95f);
        for (int s = -1; s <= 1; s += 2) {
            float x = cx + s * HALF;
            if (s == way && stair) {
                wall(x, z0, a0, 0f, HIGH, -s, paint);
                wall(x, a0 + STAIR, z1, 0f, HIGH, -s, paint);
                wall(x, a0, a0 + STAIR, 2.5f, HIGH, -s, paint);
            } else if (s == way && lift) {
                wall(x, z0, w0, 0f, HIGH, -s, paint);
                wall(x, w1, z1, 0f, HIGH, -s, paint);
                wall(x, w0, w1, HIGH - 0.12f, HIGH, -s, paint);
            } else wall(x, z0, z1, 0f, HIGH, -s, paint);
            // a moulding under the ceiling
            stuff(Mesh.PLASTER, 0xF7F1E2, 0.9f);
            bar(x, HIGH - 0.1f, z0, x - s * 0.07f, HIGH - 0.002f, z1);
        }
        // the inner side of the front, and of the back
        for (int e = 0; e < 2; e++) {
            float z = e == 0 ? z0 : z1, s = e == 0 ? 1f : -1f;
            if (e == 1 && !through) {
                across(z, c0, c1, 0f, HIGH, s, paint);
                // a tall window, the yard's green behind it
                stuff(Mesh.WOOD, 0xEDE6D6, 0.6f);
                box(cx - 0.62f, 0.95f, z - 0.05f, cx + 0.62f, 2.6f, z);
                m.of(Mesh.PLASTER, 0x40A060, 0.06f, Mesh.GLASS);
                for (int k = 0; k < 2; k++) m.quad(cx + 0.02f + 0.55f * k - 0.03f, W + 1.02f, F + z - 0.055f, cx - 0.55f + 0.55f * k, W + 1.02f, F + z - 0.055f, cx - 0.55f + 0.55f * k, W + 2.53f, F + z - 0.055f, cx + 0.02f + 0.55f * k - 0.03f, W + 2.53f, F + z - 0.055f);
                continue;
            }
            across(z, c0, cx - DOOR, 0f, HIGH, s, paint);
            across(z, cx + DOOR, c1, 0f, HIGH, s, paint);
            across(z, cx - DOOR, cx + DOOR, DOOR_HIGH, HIGH, s, paint);
        }
        // lamps: a globe on a stem
        for (float z = 1.7f; z < d - 0.8f; z += 3.4f) {
            stuff(Mesh.PLASTER, 0xC79A48, 0.35f);
            box(cx - 0.012f, 2.80f, z - 0.012f, cx + 0.012f, HIGH, z + 0.012f);
            m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
            m.lathe(cx, F + z, new float[]{0f, W + 2.57f, 0.07f, W + 2.59f, 0.115f, W + 2.67f, 0.115f, W + 2.71f, 0.07f, W + 2.79f, 0f, W + 2.81f}, 14);
        }
        // letterboxes; a neighbour's door, its mat; a bicycle against the wall
        float o = -way, x = cx + o * HALF, z = 1.75f;
        stuff(Mesh.PLASTER, 0x6E8C94, 0.4f);
        bar(x, 1.05f, z, x - o * 0.15f, 1.72f, z + 1.0f);
        for (int j = 0; j < 3; j++) for (int i = 0; i < 4; i++) {
            stuff(Mesh.PLASTER, (i * 5 + j * 3 + lot.seed) % 7 == 0 ? 0xC98F3E : 0x7F9EA6, 0.35f);
            bar(x - o * 0.15f, 1.075f + 0.215f * j, z + 0.025f + 0.245f * i, x - o * 0.162f, 1.265f + 0.215f * j, z + 0.24f + 0.245f * i);
            stuff(Mesh.PLASTER, 0x2C3A3E, 0.6f);
            bar(x - o * 0.162f, 1.215f + 0.215f * j, z + 0.07f + 0.245f * i, x - o * 0.166f, 1.23f + 0.215f * j, z + 0.195f + 0.245f * i);
        }
        flat(x, 4.3f, o, leaf);
        if (d > 9.5f && chance(lot, 6) < 0.6f) bicycle(x - o * 0.17f, 6.4f, chance(lot, 7));
        if (!lift && !stair) flat(cx + way * HALF, 6.6f, way, leaf);
        else if (stair && d > 9f) flat(cx + way * HALF, 5.6f, way, leaf);
    }

    /** An ordinary door in a wall square to x, a number on it, a mat before it: that wide, from z on. */
    private void flat(float x, float z, float s, int leaf) {
        stuff(Mesh.WOOD, 0xEDE4D2, 0.6f);
        bar(x, 0f, z - 0.1f, x - s * 0.05f, 2.12f, z);
        bar(x, 0f, z + 0.9f, x - s * 0.05f, 2.12f, z + 1.0f);
        bar(x, 2.05f, z - 0.1f, x - s * 0.06f, 2.17f, z + 1.0f);
        stuff(Mesh.WOOD, leaf, 0.5f);
        bar(x, 0.01f, z, x - s * 0.03f, 2.05f, z + 0.9f);
        stuff(Mesh.WOOD, Town.mix(leaf, 0xFFFFFF, 0.13f), 0.5f);
        bar(x - s * 0.03f, 0.18f, z + 0.12f, x - s * 0.045f, 0.92f, z + 0.78f);
        bar(x - s * 0.03f, 1.06f, z + 0.12f, x - s * 0.045f, 1.92f, z + 0.78f);
        stuff(Mesh.PLASTER, 0xD2A650, 0.3f);
        bar(x - s * 0.03f, 1.00f, z + 0.80f, x - s * 0.085f, 1.04f, z + 0.86f);
        bar(x - s * 0.045f, 1.60f, z + 0.38f, x - s * 0.052f, 1.70f, z + 0.52f);
        stuff(Mesh.GRASS, 0x8A6A44, 0.95f);
        bar(x - s * 0.10f, 0.004f, z + 0.1f, x - s * 0.55f, 0.022f, z + 0.8f);
    }

    /** Someone's bicycle, leant along a wall at x, its middle at z. */
    private void bicycle(float x, float z, float c) {
        int frame = c < 0.33f ? 0xB8402E : c < 0.66f ? 0x2F6F78 : 0xD9A93A;
        float y = 0.34f;
        for (int e = -1; e <= 1; e += 2) {
            float[] p = new float[21 * 4], q = p.clone();
            for (int i = 0; i <= 20; i++) {
                double a = 2 * Math.PI * i / 20;
                p[i * 4] = x;
                p[i * 4 + 1] = W + y + 0.32f * (float) Math.sin(a);
                p[i * 4 + 2] = F + z + e * 0.52f + 0.32f * (float) Math.cos(a);
                p[i * 4 + 3] = 0.018f;
            }
            m.open = 0.35f;
            stuff(Mesh.PLASTER, 0x23211F, 0.7f);
            m.pipe(p, 6);
            stuff(Mesh.PLASTER, 0xB9BFC2, 0.3f);
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * i / 8;
                float u = 0.31f * (float) Math.cos(a), v = 0.31f * (float) Math.sin(a);
                m.pipe(new float[]{x, W + y - v, F + z + e * 0.52f - u, 0.003f, x, W + y + v, F + z + e * 0.52f + u, 0.003f}, 3);
            }
        }
        stuff(Mesh.PLASTER, frame, 0.35f);
        float[][] tubes = {{0.34f, -0.52f, 0.30f, -0.08f}, {0.34f, -0.52f, 0.78f, -0.16f}, {0.30f, -0.08f, 0.88f, -0.20f}, {0.30f, -0.08f, 0.80f, 0.36f}, {0.78f, -0.16f, 0.86f, 0.34f}, {0.34f, 0.52f, 0.98f, 0.30f}};
        for (int i = 0; i < tubes.length; i++) m.pipe(new float[]{x, W + tubes[i][0], F + z + tubes[i][1], 0.015f, x, W + tubes[i][2], F + z + tubes[i][3], 0.015f}, 6);
        stuff(Mesh.PLASTER, 0x3A2A20, 0.8f);
        m.pipe(new float[]{x, W + 0.90f, F + z - 0.30f, 0.045f, x, W + 0.905f, F + z - 0.12f, 0.03f, x, W + 0.90f, F + z - 0.04f, 0.012f}, 7);
        stuff(Mesh.PLASTER, 0xB9BFC2, 0.3f);
        m.pipe(new float[]{x - 0.06f, W + 1.0f, F + z + 0.20f, 0.011f, x, W + 1.02f, F + z + 0.30f, 0.011f, x + 0.06f, W + 1.0f, F + z + 0.20f, 0.011f}, 6);
        m.open = 1f;
    }

    /** The stair up out of the passage: steps, walls, a slope of ceiling, a turn at the top out of sight. */
    private void stairs(int paint) {
        float s = way, x0 = cx + s * HALF, z0 = a0, z1 = a0 + STAIR, end = RUN + 1.1f;
        int n = 13;
        for (int k = 0; k < n; k++) {
            float a = x0 + s * RUN * k / n, b = x0 + s * RUN * (k + 1) / n, y = UP * (k + 1) / n;
            stuff(Mesh.GRANITE, 0xD9CFBB, 0.6f);
            // the riser, the tread
            if (s > 0f) face(a, y - UP / n, z0, 0f, 0f, STAIR, 0f, UP / n, 0f, 2f); else face(a, y - UP / n, z1, 0f, 0f, -STAIR, 0f, UP / n, 0f, 2f);
            face(Math.min(a, b), y, z1, Math.abs(b - a), 0f, 0f, 0f, 0f, -STAIR, 2f);
        }
        float xe = x0 + s * end, xr = x0 + s * RUN;
        stuff(Mesh.GRANITE, 0xD9CFBB, 0.6f);
        face(Math.min(xr, xe), UP, z1 + 1.2f, 1.1f, 0f, 0f, 0f, 0f, -STAIR - 1.2f, 1f);
        // its walls follow it up
        for (int k = 0; k < 4; k++) {
            float a = x0 + s * end * k / 4f, b = x0 + s * end * (k + 1) / 4f, ya = Math.min(UP, UP * end * k / 4f / RUN), yb = Math.min(UP, UP * end * (k + 1) / 4f / RUN);
            for (int e = 0; e < 2; e++) {
                float z = e == 0 ? z0 : z1;
                if (e == 1 && k == 3) continue;
                stuff(Mesh.PLASTER, 0xEFE6D2, 0.9f);
                if (e == 0 == s > 0f) face(a, Math.max(0f, ya - 0.2f), z, b - a, yb - ya, 0f, 0f, 2.6f, 0f, 1f); else face(b, Math.max(0f, yb - 0.2f), z, a - b, ya - yb, 0f, 0f, 2.6f, 0f, 1f);
                stuff(Mesh.PLASTER, paint, 0.45f);
                float o = z + (e == 0 ? 0.004f : -0.004f);
                if (e == 0 == s > 0f) face(a, Math.max(0f, ya - 0.2f), o, b - a, yb - ya, 0f, 0f, 1.25f, 0f, 1f); else face(b, Math.max(0f, yb - 0.2f), o, a - b, ya - yb, 0f, 0f, 1.25f, 0f, 1f);
            }
        }
        // the far end, and round the corner
        if (s > 0f) face(xe, UP, z0, 0f, 0f, STAIR + 1.2f, 0f, 2.5f, 0f, 1f); else face(xe, UP, z1 + 1.2f, 0f, 0f, -STAIR - 1.2f, 0f, 2.5f, 0f, 1f);
        stuff(Mesh.PLASTER, 0xF3EBDA, 0.9f);
        // the sloping ceiling
        for (int k = 0; k < 3; k++) {
            float a = x0 + s * RUN * k / 3f, b = x0 + s * RUN * (k + 1) / 3f, ya = 2.5f + 2.5f * k / 3f, yb = 2.5f + 2.5f * (k + 1) / 3f;
            if (s > 0f) face(a, ya, z0, b - a, yb - ya, 0f, 0f, 0f, STAIR, 1f); else face(b, yb, z0, a - b, ya - yb, 0f, 0f, 0f, STAIR, 1f);
        }
        stuff(Mesh.PLASTER, 0xC79A48, 0.3f);
        m.open = 0.5f;
        m.pipe(new float[]{x0 + s * 0.1f, W + 0.98f, F + z0 + 0.07f, 0.022f, xr, W + UP + 0.9f, F + z0 + 0.07f, 0.022f}, 7);
        m.open = 1f;
        // its frame in the passage
        stuff(Mesh.WOOD, 0xEDE4D2, 0.6f);
        bar(x0, 0f, z0 - 0.09f, x0 - s * 0.04f, 2.58f, z0 + 0.01f);
        bar(x0, 0f, z1 - 0.01f, x0 - s * 0.04f, 2.58f, z1 + 0.09f);
        bar(x0, 2.48f, z0 - 0.09f, x0 - s * 0.05f, 2.60f, z1 + 0.09f);
    }

    /** The well: as high as the house, a stair zigzag up its far side, doors at its turns, the cage's iron. */
    private void well(int paint, int leaf) {
        float s = way, in = cx + s * HALF, far = in + s * WELL, st = in + s * 2.92f, top = lot.storeys * Town.STOREY + 0.35f, d = w1 - w0;
        float lo = Math.min(in, far), hi = Math.max(in, far);
        stuff(Mesh.GRANITE, 0xD8CCB4, 0.4f);
        face(lo, floor(w1), w1, WELL, 0f, 0f, 0f, floor(w0) - floor(w1), -d, 1f);
        for (int k = 0; k < lot.storeys; k++) {
            float y = k * Town.STOREY, u = k == lot.storeys - 1 ? top : y + Town.STOREY;
            tall(far, w0, w1, y, u, -s, paint);
            storey(w0, lo, hi, y, u, 1f, paint);
            storey(w1, lo, hi, y, u, -1f, paint);
            if (k > 0) tall(in + s * 0.15f, w0, w1, y, u, s, paint);
            else tall(in + s * 0.15f, w0, w1, HIGH - 0.12f, u, s, 0xEFE6D2);
        }
        stuff(Mesh.PLASTER, 0xEFE6D2, 0.9f);
        face(Math.min(in, in + s * 0.15f), HIGH - 0.12f, w0, 0.15f, 0f, 0f, 0f, 0f, d, 1f);
        stuff(Mesh.PLASTER, 0xF3EBDA, 0.9f);
        face(lo, top, w0, WELL, 0f, 0f, 0f, 0f, d, 1f);
        // the stair: a flight a storey, there and back
        int n = 15;
        float deep = 0.95f, run = d - 2 * deep, rise = Town.STOREY / n;
        for (int k = 0; k < lot.storeys - 1; k++) {
            boolean back = k % 2 == 0;
            float y0 = k * Town.STOREY;
            for (int i = 0; i < n; i++) {
                float a = back ? w1 - deep - run * i / n : w0 + deep + run * i / n, b = back ? a - run / n : a + run / n, y = y0 + rise * (i + 1);
                stuff(Mesh.GRANITE, 0xD9CFBB, 0.6f);
                bar(st, y - 0.05f, a, far, y, b);
                stuff(Mesh.PLASTER, 0x7A6E60, 0.8f);
                bar(st, y - rise - 0.06f, a, far, y - 0.05f, a + (b - a) * 0.14f);
            }
            // the landing it comes to, a door there
            float l0 = back ? w0 : w1 - deep, l1 = l0 + deep, y = y0 + Town.STOREY;
            stuff(Mesh.GRANITE, 0xD9CFBB, 0.6f);
            box(Math.min(st, far), y - 0.14f, l0, Math.max(st, far), y, l1);
            stuff(Mesh.WOOD, leaf, 0.5f);
            bar(far, y, l0 + 0.08f, far - s * 0.04f, y + 2.0f, l1 - 0.08f);
            stuff(Mesh.PLASTER, 0xD2A650, 0.3f);
            bar(far - s * 0.04f, y + 1.45f, l0 + 0.42f, far - s * 0.05f, y + 1.55f, l0 + 0.54f);
            stuff(Mesh.PLASTER, 0x23302E, 0.45f);
            // the rail: along the flight, along the landing
            float fa = back ? w1 - deep : w0 + deep, fb = back ? w0 + deep : w1 - deep;
            m.open = 0.45f;
            m.pipe(new float[]{st, W + y0 + 1.0f, F + fa, 0.022f, st, W + y + 1.0f, F + fb, 0.022f}, 6);
            m.pipe(new float[]{st, W + y + 1.0f, F + l0, 0.022f, st, W + y + 1.0f, F + l1, 0.022f}, 6);
            for (int i = 0; i <= n; i += 2) {
                float z = fa + (fb - fa) * i / n, v = y0 + rise * i;
                m.pipe(new float[]{st, W + v, F + z, 0.011f, st, W + v + 1.0f, F + z, 0.011f}, 4);
            }
            m.open = 1f;
        }
        // lamps at its turns
        for (int k = 0; k < lot.storeys; k++) {
            float x = cx + s * (HALF + 3.7f), y = k * Town.STOREY + 2.5f, z = k % 2 == 0 ? w1 - 0.2f : w0 + 0.2f;
            m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
            m.lathe(x, F + z, new float[]{0f, W + y - 0.1f, 0.07f, W + y - 0.07f, 0.1f, W + y, 0.07f, W + y + 0.07f, 0f, W + y + 0.1f}, 12);
        }
        // the shaft: four posts, rings, bars on three sides
        stuff(Mesh.PLASTER, 0x2B3A38, 0.45f);
        float r = CAGE + 0.05f, q0 = kx - s * r, q1 = kx + s * r;
        m.open = 0.42f;
        for (int e = -1; e <= 1; e += 2) {
            bar(q0 - 0.03f, 0f, kz + e * r - 0.03f, q0 + 0.03f, top, kz + e * r + 0.03f);
            bar(q1 - 0.03f, 0f, kz + e * r - 0.03f, q1 + 0.03f, top, kz + e * r + 0.03f);
            for (int i = 1; i < 7; i++) {
                float x = q0 + (q1 - q0) * i / 7f;
                bar(x - 0.007f, 0f, kz + e * r - 0.007f, x + 0.007f, top, kz + e * r + 0.007f);
            }
        }
        for (int i = 1; i < 7; i++) bar(q1 - 0.007f, 0f, kz - r + 2f * r * i / 7f - 0.007f, q1 + 0.007f, top, kz - r + 2f * r * i / 7f + 0.007f);
        for (float y = 0.08f; y < top; y += 1.1f) {
            for (int e = -1; e <= 1; e += 2) bar(q0, y, kz + e * r - 0.02f, q1, y + 0.045f, kz + e * r + 0.02f);
            bar(q1 - 0.02f, y, kz - r, q1 + 0.02f, y + 0.045f, kz + r);
        }
        // the frame of its gate in the passage, a round number plate over it
        stuff(Mesh.PLASTER, 0xC79A48, 0.35f);
        for (int e = -1; e <= 1; e += 2) bar(in - s * 0.03f, 0f, kz + e * CAGE - 0.05f, in + s * 0.14f, HIGH - 0.12f, kz + e * CAGE + 0.05f);
        m.open = 1f;
    }

    private void tall(float x, float z0, float z1, float y0, float y1, float s, int paint) {
        band(Mesh.PLASTER, 0xEFE6D2, 0.9f, x, z0, z1, y0, y1, s);
        if (paint != 0xEFE6D2) band(Mesh.PLASTER, paint, 0.45f, x + s * 0.004f, z0, z1, y0, y0 + 1.25f, s);
    }

    private void band(int layer, int color, float rough, float x, float z0, float z1, float y0, float y1, float s) {
        stuff(layer, color, rough);
        if (s > 0f) face(x, y0, z1, 0f, 0f, z0 - z1, 0f, y1 - y0, 0f, 1.1f); else face(x, y0, z0, 0f, 0f, z1 - z0, 0f, y1 - y0, 0f, 1.1f);
    }

    private void storey(float z, float x0, float x1, float y0, float y1, float s, int paint) {
        for (int k = 0; k < 2; k++) {
            stuff(Mesh.PLASTER, k == 0 ? 0xEFE6D2 : paint, k == 0 ? 0.9f : 0.45f);
            float h = k == 0 ? y1 - y0 : 1.25f, q = z + s * 0.004f * k;
            if (s > 0f) face(x0, y0, q, x1 - x0, 0f, 0f, 0f, h, 0f, 1.1f); else face(x1, y0, q, x0 - x1, 0f, 0f, 0f, h, 0f, 1.1f);
        }
    }

    /** The hut on the ridge: plastered, a copper cap, a flat of planks before its door, a lamp. */
    private void hut(Town t) {
        float s = way, r = CAGE + 0.15f, y0 = level - 2.4f, y1 = level + 2.95f;
        Mesh n = t.m;
        n.of(Mesh.PLASTER, 0xE9DEC8, 0.9f, Mesh.DULL);
        solid(n, Math.min(kx + s * CAGE, kx + s * r), y0, kz - r, Math.max(kx + s * CAGE, kx + s * r), y1, kz + r);
        for (int e = -1; e <= 1; e += 2) solid(n, kx - CAGE, y0, kz + e * CAGE, kx + CAGE, y1, kz + e * r);
        n.of(Mesh.WOOD, 0xA08A6E, 0.85f, Mesh.DULL);
        float a = kx - s * 2.7f, b = kx + s * CAGE;
        solid(n, Math.min(a, b), level - 0.12f, kz - 0.95f, Math.max(a, b), level + 0.004f, kz + 0.95f);
        solid(n, Math.min(a, a + s * 0.12f), level - 1.1f, kz - 0.9f, Math.max(a, a + s * 0.12f), level - 0.1f, kz - 0.78f);
        solid(n, Math.min(a, a + s * 0.12f), level - 1.1f, kz + 0.78f, Math.max(a, a + s * 0.12f), level - 0.1f, kz + 0.9f);
        n.of(Mesh.TILES, 0x4B8C7E, 0.55f, Mesh.DULL);
        solid(n, kx - CAGE - 0.25f, y1, kz - r - 0.15f, kx + CAGE + 0.25f, y1 + 0.12f, kz + r + 0.15f);
        solid(n, kx - 0.7f, y1 + 0.12f, kz - 0.7f, kx + 0.7f, y1 + 0.55f, kz + 0.7f);
        // the lamp over its door
        float x = kx - s * (CAGE + 0.12f);
        n.of(Mesh.PLASTER, 0xFFDDA8, 0.3f, Mesh.LAMP);
        n.lathe(x, F + kz, new float[]{0f, W + y1 - 0.24f, 0.09f, W + y1 - 0.2f, 0.11f, W + y1 - 0.02f}, 10);
    }

    // ---- the cage itself, its middle at 0, its gate looking to -x ----

    /** The cage: a floor of planks, panels, bars, a mirror at its back, a button of brass, a lamp. */
    static Mesh cage() {
        Mesh m = new Mesh();
        float r = 0.93f, h = 2.86f;
        m.of(Mesh.WOOD, 0x8A6A48, 0.6f, Mesh.DULL);
        m.box(-r - 0.05f, -0.10f, -r, r, 0f, r);
        m.of(Mesh.WOOD, 0x6E4630, 0.45f, Mesh.DULL);
        m.box(-r, h, -r, r, h + 0.10f, r);
        for (int e = -1; e <= 1; e += 2) m.box(-r + 0.05f, 0f, e * r - 0.02f, r, 1.0f, e * r + 0.02f);
        m.box(r - 0.03f, 0f, -r, r + 0.01f, 1.0f, r);
        m.of(Mesh.PLASTER, 0xC79A48, 0.3f, Mesh.METAL);
        for (int e = -1; e <= 1; e += 2) {
            m.box(-r, 0f, e * r - 0.03f, -r + 0.06f, h, e * r + 0.03f);
            m.box(r - 0.06f, 0f, e * r - 0.03f, r, h, e * r + 0.03f);
            m.box(-r, 1.0f, e * r - 0.03f, r, 1.05f, e * r + 0.03f);
            m.box(-r, 2.1f, e * r - 0.02f, r, 2.14f, e * r + 0.02f);
            for (int i = 1; i < 8; i++) m.box(-r + 2f * r * i / 8f - 0.008f, 1.05f, e * r - 0.008f, -r + 2f * r * i / 8f + 0.008f, h, e * r + 0.008f);
        }
        for (int i = 1; i < 8; i++) if (i < 3 || i > 5) m.box(r - 0.016f, 1.05f, -r + 2f * r * i / 8f - 0.008f, r, h, -r + 2f * r * i / 8f + 0.008f);
        // the button on its post by the gate: large, for a mallet
        m.box(-r + 0.06f, 1.05f, r - 0.16f, -r + 0.30f, 1.42f, r - 0.05f);
        m.of(Mesh.PLASTER, 0xC23A28, 0.3f, Mesh.PAINT);
        m.stone(-r + 0.18f, 1.24f, r - 0.17f, 0.07f, 0.07f, 0.035f, 2.4f, 0f, 1, 10);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        m.lathe(0f, 0f, new float[]{0f, h - 0.13f, 0.13f, h - 0.11f, 0.16f, h - 0.02f}, 14);
        return m;
    }

    /** Its gate, shut: crossed bars that fold; from its hinge at 0 along z, a hand over a meter and a half. */
    static final float GATE = 1.8f;

    static Mesh gate() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xC79A48, 0.3f, Mesh.METAL);
        int n = 9;
        for (int i = 0; i <= n; i++) m.box(-0.012f, 0.04f, GATE * i / n - 0.012f, 0.012f, 2.6f, GATE * i / n + 0.012f);
        for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) {
            float z0 = GATE * i / n, z1 = GATE * (i + 1) / n, y = 0.12f + 0.62f * k;
            m.pipe(new float[]{0.012f, y, z0, 0.008f, 0.012f, y + 0.58f, z1, 0.008f}, 4);
            m.pipe(new float[]{-0.012f, y + 0.58f, z0, 0.008f, -0.012f, y, z1, 0.008f}, 4);
        }
        return m;
    }
}
