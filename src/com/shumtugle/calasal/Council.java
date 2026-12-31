package com.shumtugle.calasal;

/**
 * The town hall from within. Behind the arcade, under a low ceiling, one comes in, and then there is
 * no ceiling for eleven meters: a broad stair goes up the middle and parts, a gallery goes round,
 * and over the arcade the great windows let the boulevard in. To the left a door in a gilt frame,
 * and the counter where the town's papers are kept. The doors stand open.
 */
final class Council extends Rooms {
    static final float WIDE = 30f, DEEP = 17f, WALL = 0.45f, HIGH = 10.9f;
    /** The wall between the arcade and the hall; the door in it: its middle, half its width, its height. */
    static final float ARCADE = 3.2f, IN = ARCADE + WALL, DOOR = 15f, DOOR_HALF = 1.35f, DOOR_HIGH = 3.3f;
    /** The hall, from side to side, to its back; the gallery: how high, how thick, how far it reaches in from each side and from the front. */
    static final float LEFT = 6.6f, RIGHT = 23.4f, END = DEEP - WALL, UP = 5.2f, SLAB = 0.35f, SIDE = 2.3f, FORE = 6.0f;
    /** The room of the papers: its walls, its ceiling; the way in to it. */
    static final float P0 = WALL, P1 = LEFT - 0.25f, Q0 = IN, Q1 = 10.5f, LOW = 4.6f, GATE0 = 5.9f, GATE1 = 8.5f, GATE_HIGH = 3.4f;
    /** The counter: from where to where, how high. Where the one behind it stands; where one stands before it. */
    static final float[] DESK = {2.75f, 5.7f, 3.55f, 8.7f};
    static final float DESK_HIGH = 1.04f, CLERK_U = 2.1f, CLERK_V = 7.2f, STAND_U = 4.75f, STAND_V = 7.2f;
    /** The stair: its half breadth, where it begins, where the landing does, how high that is; where the two arms of it begin. */
    private static final float BROAD = 2.1f, FOOT = 8.4f, TREAD = 0.28f, LAND = 12.6f, HALF = UP * 0.5f, ARM = 14.15f;
    private static final int STEPS = 15;
    /** The great round-headed windows: half their breadth, their foot, where they begin to round. In front, over the arcade; behind, over the landing. */
    static final float[] FRONTS = {9.5f, 15f, 20.5f}, BACKS = {11.4f, 15f, 18.6f};
    static final float ROUND = 1.0f, SILL = 5.75f, SPRING = 8.7f, B_ROUND = 0.95f, B_SILL = 6.1f, B_SPRING = 8.5f;
    private static final float[][] LOWS = {{8.6f, 10.4f, 0.9f, 3.2f}, {19.6f, 21.4f, 0.9f, 3.2f}};
    private static final float[][] OPEN = {{FRONT, 8.6f, 10.4f, 5.8f, 9.4f}, {FRONT, 14.1f, 15.9f, 5.8f, 9.4f}, {FRONT, 19.6f, 21.4f, 5.8f, 9.4f},
            {BACK, 10.5f, 12.3f, 6.1f, 9.2f}, {BACK, 14.1f, 15.9f, 6.1f, 9.2f}, {BACK, 17.7f, 19.5f, 6.1f, 9.2f},
            {FRONT, DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH, 0f, ARCADE}, {FRONT, 8.6f, 10.4f, 0.9f, 3.2f, 0f, ARCADE}, {FRONT, 19.6f, 21.4f, 0.9f, 3.2f, 0f, ARCADE},
            {FRONT, 3.1f, 4.9f, 0.9f, 3.2f, 0f, ARCADE}};
    private static final float CROWN = 7.3f, CROWN_V = 9.6f;
    private static final float[][] LAMPS = {{15f, CROWN, CROWN_V, 7.0f}, {11.2f, 3.9f, 4.8f, 1.5f}, {18.8f, 3.9f, 4.8f, 1.5f}, {7.75f, 3.9f, 11.4f, 1.2f}, {22.25f, 3.9f, 11.4f, 1.3f},
            {8.3f, 8.0f, 2.6f, 1.6f}, {21.7f, 8.0f, 2.6f, 1.6f}, {4.6f, 3.5f, 7.2f, 2.3f}, {3.1f, 1.62f, 8.25f, 0.8f}};
    /** What keeps the light off: from corner to corner, x, y, z. */
    private static final float[][] DARK = {{LEFT, UP - SLAB, WALL, RIGHT, UP, FORE}, {LEFT, UP - SLAB, FORE, LEFT + SIDE, UP, END}, {RIGHT - SIDE, UP - SLAB, FORE, RIGHT, UP, END},
            {DOOR - BROAD, 0f, 10.6f, DOOR + BROAD, 1.4f, LAND}, {DOOR - BROAD, 0f, LAND, DOOR + BROAD, HALF, END}, {LEFT + SIDE, 0f, ARM, DOOR - BROAD, 3.4f, END}, {DOOR + BROAD, 0f, ARM, RIGHT - SIDE, 3.4f, END},
            {P1, 0f, Q0, LEFT, HIGH, GATE0}, {P1, 0f, GATE1, LEFT, HIGH, END}, {P1, GATE_HIGH, GATE0, LEFT, HIGH, GATE1}, {0f, LOW, 0f, P1, HIGH, DEEP}, {LEFT, 0f, ARCADE, DOOR - DOOR_HALF, UP, IN - 0.1f}};
    private static final int STONE = 0xE9DFC8, CREAM = 0xF1E6CC, SAGE = 0xAFC0AC, WHITE = 0xF4EFE2, GILT = 0xC9A24A, RED = 0x9C2F2B, OAK = 0x9A6B3E, WALNUT = 0x5E3F29, IRON = 0x2A3432, GREEN = 0x2F6B55;

    static Lot lot;

    private Council() { super(WIDE, DEEP, WALL, HIGH, OPEN, LAMPS); }

    private static final Council IT = new Council();

    // ---- where one is ----

    static float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    static float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    static boolean near(float x, float z, float by) { return lot != null && Math.abs(x - lot.mx) + Math.abs(z - lot.mz) < by; }

    /** Whether a place is in it, or in its doorway. */
    static boolean in(float x, float y, float z) {
        if (!near(x, z, 40f) || y < lot.floor - 0.5f || y > lot.floor + HIGH) return false;
        float u = inX(x, z), v = inZ(x, z);
        if (u < 0.1f || u > WIDE - 0.1f || v > DEEP - 0.1f) return false;
        return v > (y > lot.floor + UP - 0.6f ? 0.1f : Math.abs(u - DOOR) < DOOR_HALF ? ARCADE - 0.4f : ARCADE + 0.1f);
    }

    /** Whether it is the room of the papers. */
    static boolean papers(float x, float y, float z) { return in(x, y, z) && y < lot.floor + LOW && inX(x, z) < LEFT && inZ(x, z) < Q1; }

    /** How far in out of the open a place in it is; how much of the day comes to it, into o. */
    static void light(float x, float y, float z, float[] o) {
        float u = inX(x, z), v = inZ(x, z), h = Math.max(0.8f, y - lot.floor), d = 0f;
        for (int k = 0; k < 4; k++) d += 0.25f * IT.day(u, h, v, k == 0 ? -1f : k == 1 ? 1f : 0f, 0.3f, k == 2 ? -1f : k == 3 ? 1f : 0f);
        o[0] = h > UP - 0.6f ? 1f : Noise.step(ARCADE - 0.6f, ARCADE + 1.4f, v);
        o[1] = Math.min(1f, d * 1.1f);
    }

    @Override
    float part(float[] o, boolean lamp, int in, float x, float y, float z) {
        float tx, ty, tz;
        if (lamp) { tx = o[0]; ty = o[1]; tz = o[2]; }
        else { tx = (o[1] + o[2]) * 0.5f; ty = (o[3] + o[4]) * 0.5f; tz = o[0] == BACK ? DEEP - 0.1f : front(o) + WALL; }
        float dx = tx - x, dy = ty - y, dz = tz - z;
        for (float[] b : DARK) if (crosses(b, x, y, z, dx, dy, dz)) return 0.10f;
        return 1f;
    }

    private static boolean crosses(float[] b, float x, float y, float z, float dx, float dy, float dz) {
        float a = 0f, e = 1f;
        for (int i = 0; i < 3; i++) {
            float p = i == 0 ? x : i == 1 ? y : z, d = i == 0 ? dx : i == 1 ? dy : dz, l = b[i] + 0.04f, h = b[i + 3] - 0.04f;
            if (Math.abs(d) < 1e-5f) { if (p < l || p > h) return false; continue; }
            float s = (l - p) / d, t = (h - p) / d;
            a = Math.max(a, Math.min(s, t));
            e = Math.min(e, Math.max(s, t));
            if (a >= e) return false;
        }
        return true;
    }

    @Override
    float front(float[] o) { return o.length > 6 ? o[6] : 0f; }

    // ---- what is solid of it ----

    static void solid(Town t) {
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        IT.stone();
    }

    private void stone() {
        float low = lot.low - lot.floor - 0.6f, top = 14.6f;
        block(0f, 0f, WIDE, DEEP, low, 0f);
        // the arcade's back wall, but for the door; the front over it; the back; what is on either side of the hall
        block(0f, ARCADE, DOOR - DOOR_HALF, IN, -0.1f, UP);
        block(DOOR + DOOR_HALF, ARCADE, WIDE, IN, -0.1f, UP);
        block(DOOR - DOOR_HALF, ARCADE, DOOR + DOOR_HALF, IN, DOOR_HIGH, UP);
        block(0f, 0f, WIDE, WALL, UP - 0.4f, top);
        block(0f, END, WIDE, DEEP, -0.1f, top);
        block(RIGHT, ARCADE, WIDE, DEEP, -0.1f, top);
        block(RIGHT, 0f, WIDE, ARCADE, UP - 0.4f, top);
        block(0f, 0f, LEFT, DEEP, LOW, top);
        block(0f, ARCADE, P0, DEEP, -0.1f, LOW);
        block(0f, Q1, LEFT, DEEP, -0.1f, LOW);
        block(P1, Q0, LEFT, GATE0, -0.1f, LOW);
        block(P1, GATE1, LEFT, Q1, -0.1f, LOW);
        block(P1, GATE0, LEFT, GATE1, GATE_HIGH, LOW);
        block(0f, 0f, WIDE, DEEP, HIGH, top);
        // the gallery and its rails
        block(LEFT, 0f, RIGHT, FORE, UP - SLAB, UP);
        for (int s = -1; s <= 1; s += 2) {
            float a = DOOR + s * (DOOR - LEFT), b = a - s * SIDE;
            block(a, FORE, b, END, UP - SLAB, UP);
            rail(b, FORE, b - s * 0.16f, ARM, UP);
        }
        rail(LEFT + SIDE, FORE, RIGHT - SIDE, FORE + 0.16f, UP);
        // the stair
        for (int k = 0; k < STEPS; k++) {
            float y = HALF * (k + 1) / STEPS;
            block(DOOR - BROAD - 0.3f, FOOT + TREAD * k, DOOR + BROAD + 0.3f, k == STEPS - 1 ? END : FOOT + TREAD * (k + 1), 0f, y);
            for (int s = -1; s <= 1; s += 2) {
                rail(DOOR + s * BROAD, FOOT + TREAD * k, DOOR + s * (BROAD + 0.3f), FOOT + TREAD * (k + 1), y);
                float w = (DOOR - BROAD - LEFT - SIDE) / STEPS, a = DOOR + s * (BROAD + w * k), b = DOOR + s * (BROAD + w * (k + 1));
                block(a, ARM, b, END, 0f, HALF + y);
                rail(a, ARM, b, ARM + 0.16f, HALF + y);
            }
        }
        for (int s = -1; s <= 1; s += 2) rail(DOOR + s * BROAD, LAND, DOOR + s * (BROAD + 0.3f), ARM, HALF);
        // the columns, the counter, what stands along the walls
        for (float[] c : COLUMNS) Solid.post(c[0], F + c[1], 0.34f, W, W + UP - SLAB);
        block(DESK[0], DESK[1], DESK[2], DESK[3], 0f, DESK_HIGH);
        block(P0, 4.6f, P0 + 0.62f, 9.9f, 0f, 2.9f);
        block(1.3f, Q1 - 0.5f, 5.6f, Q1, 0f, 2.2f);
        block(RIGHT - 0.62f, 8.2f, RIGHT, 12.4f, 0f, 0.48f);
    }

    /** A rail as high as one's hip, on a floor so high: no one steps up on it by walking. */
    private void rail(float u0, float v0, float u1, float v1, float y) { block(u0, v0, u1, v1, y, y + 1.0f); }

    private static final float[][] COLUMNS = {{LEFT + SIDE - 0.1f, FORE - 0.1f}, {12.1f, FORE - 0.1f}, {17.9f, FORE - 0.1f}, {RIGHT - SIDE + 0.1f, FORE - 0.1f}, {LEFT + SIDE - 0.1f, 12.95f}, {RIGHT - SIDE + 0.1f, 12.95f}};

    // ---- what is seen of it ----

    // the town's houses, for the map
    private java.util.List<Lot> houses;

    static void draw(Town t, java.util.List<Lot> all) {
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        Council h = new Council();
        h.m = t.m;
        h.houses = all;
        h.floors();
        h.walls();
        h.above();
        h.stair();
        h.gallery();
        h.lamps();
        h.map();
        h.papers();
        h.doors();
        h.m = null;
    }

    /** In the plane v, looking that way along it: from u0 to u1, from y0 to y1. */
    private void z(float v, int way, float u0, float u1, float y0, float y1) {
        if (u1 - u0 < 0.005f || y1 - y0 < 0.005f) return;
        if (way > 0) face(u0, y0, v, u1 - u0, 0f, 0f, 0f, y1 - y0, 0f, 0.9f); else face(u1, y0, v, u0 - u1, 0f, 0f, 0f, y1 - y0, 0f, 0.9f);
    }

    /** In the plane u, likewise. */
    private void x(float u, int way, float v0, float v1, float y0, float y1) {
        if (v1 - v0 < 0.005f || y1 - y0 < 0.005f) return;
        if (way < 0) face(u, y0, v0, 0f, 0f, v1 - v0, 0f, y1 - y0, 0f, 0.9f); else face(u, y0, v1, 0f, 0f, v0 - v1, 0f, y1 - y0, 0f, 0.9f);
    }

    /** Level, looking up or down. */
    private void y(float y, boolean up, float u0, float v0, float u1, float v1, float cell) {
        if (up) face(u0, y, v1, u1 - u0, 0f, 0f, 0f, 0f, v0 - v1, cell); else face(u0, y, v0, u1 - u0, 0f, 0f, 0f, 0f, v1 - v0, cell);
    }

    /** Such a wall with holes in it, each from u to u, from y to y, in order. */
    private void holed(boolean alongU, float at, int way, float a, float b, float y0, float y1, float[]... holes) {
        float from = a;
        for (int i = 0; i <= holes.length; i++) {
            float to = i < holes.length ? holes[i][0] : b;
            if (alongU) z(at, way, from, to, y0, y1); else x(at, way, from, to, y0, y1);
            if (i == holes.length) return;
            float[] h = holes[i];
            if (alongU) { z(at, way, h[0], h[1], y0, Math.min(y1, h[2])); z(at, way, h[0], h[1], Math.max(y0, h[3]), y1); }
            else { x(at, way, h[0], h[1], y0, Math.min(y1, h[2])); x(at, way, h[0], h[1], Math.max(y0, h[3]), y1); }
            from = h[1];
        }
    }

    /** The upper part of a wall with round-headed windows in it, its stuff in hand; how deep they are, their sides with them. */
    private void rounds(float v, int way, float a, float b, float y0, float y1, float[] mid, float half, float foot, float spring, float out, int color) {
        float[][] h = new float[mid.length][];
        for (int i = 0; i < h.length; i++) h[i] = new float[]{mid[i] - half, mid[i] + half, foot, y1};
        stuff(Mesh.PLASTER, color, 0.9f);
        holed(true, v, way, a, b, y0, y1, h);
        int n = 12;
        for (float c : mid) {
            for (int k = 0; k < n; k++) {
                float p = 3.14159f * (1f - k / (float) n), q = 3.14159f * (1f - (k + 1) / (float) n);
                float ax = c + half * M4.cos(p), ay = spring + half * M4.sin(p), bx = c + half * M4.cos(q), by = spring + half * M4.sin(q);
                stuff(Mesh.PLASTER, color, 0.9f);
                corners(way, ax, ay, v, bx, by, v, bx, y1, v, ax, y1, v);
                stuff(Mesh.PLASTER, WHITE, 0.8f);
                // a moulding round it, and its depth
                float r = half + 0.17f, cx = c + r * M4.cos(p), cy = spring + r * M4.sin(p), dx = c + r * M4.cos(q), dy = spring + r * M4.sin(q), o = v + way * 0.06f;
                corners(way, ax, ay, o, bx, by, o, dx, dy, o, cx, cy, o);
                if (way > 0) face(cx, cy, v, dx - cx, dy - cy, 0f, 0f, 0f, 0.06f, 1f); else face(dx, dy, v, cx - dx, cy - dy, 0f, 0f, 0f, -0.06f, 1f);
                if (way > 0) face(bx, by, out, ax - bx, ay - by, 0f, 0f, 0f, o - out, 1f); else face(ax, ay, out, bx - ax, by - ay, 0f, 0f, 0f, o - out, 1f);
            }
            float n0 = Math.min(v, out), n1 = Math.max(v, out);
            x(c - half, 1, n0, n1, foot, spring);
            x(c + half, -1, n0, n1, foot, spring);
            y(foot, true, c - half, n0, c + half, n1, 0.7f);
            for (int s = -1; s <= 1; s += 2) box(Math.min(c + s * half, c + s * (half + 0.17f)), foot, Math.min(v, v + way * 0.06f), Math.max(c + s * half, c + s * (half + 0.17f)), spring, Math.max(v, v + way * 0.06f));
            box(c - half - 0.25f, foot - 0.12f, Math.min(v, v + way * 0.16f), c + half + 0.25f, foot, Math.max(v, v + way * 0.16f));
        }
    }

    private void floors() {
        // the hall: stone, light and dark by turns, a border round; under the stair none
        int nu = 14, nv = 11;
        float a = LEFT + 0.35f, b = RIGHT - 0.35f, c = IN + 0.35f, d = END - 0.3f, du = (b - a) / nu, dv = (d - c) / nv;
        stuff(Mesh.PLASTER, 0x6F5B4B, 0.30f);
        y(0f, true, LEFT, IN, RIGHT, c, 0.9f);
        y(0f, true, LEFT, d, LEFT + SIDE, END, 0.9f);
        y(0f, true, RIGHT - SIDE, d, RIGHT, END, 0.9f);
        y(0f, true, LEFT, c, a, d, 0.9f);
        y(0f, true, b, c, RIGHT, d, 0.9f);
        for (int i = 0; i < nu; i++) for (int k = 0; k < nv; k++) {
            float u = a + du * i, v = c + dv * k;
            if (u + du * 0.5f > DOOR - BROAD && u + du * 0.5f < DOOR + BROAD && v > FOOT + 0.6f || v > ARM + 0.2f && u > LEFT + SIDE + 0.3f && u + du < RIGHT - SIDE - 0.3f) continue;
            stuff(Mesh.PLASTER, (i + k) % 2 == 0 ? 0xE6DAC1 : 0xB08C6C, 0.24f);
            y(0f, true, u, v, u + du, v + dv, 0.62f);
        }
        // through the door; the runner from it to the stair
        stuff(Mesh.GRANITE, 0xCDC3B2, 0.7f);
        y(0.004f, true, DOOR - DOOR_HALF, ARCADE, DOOR + DOOR_HALF, IN, 0.7f);
        runner(DOOR - 0.95f, IN + 0.55f, DOOR + 0.95f, FOOT - 0.02f, 0.012f);
        // the room of the papers: boards
        int n = 16;
        for (int i = 0; i < n; i++) {
            float u0 = P0 + (P1 - P0) * i / n, u1 = P0 + (P1 - P0) * (i + 1) / n - 0.007f, at = Q0;
            for (int k = 0; at < Q1 - 0.01f; k++) {
                float l = Math.min(Q1 - at, 1.5f + 1.5f * Noise.hash(i, k, 71));
                if (Q1 - at - l < 0.6f) l = Q1 - at;
                stuff(Mesh.WOOD, Town.mix(0x9C6F43, 0x7C5433, Noise.hash(i, k, 72)), 0.42f);
                y(0.004f, true, u0, at, u1, at + l - 0.006f, 0.8f);
                at += l;
            }
        }
        stuff(Mesh.WOOD, 0x3A2818, 0.9f);
        y(0.001f, true, P0, Q0, P1, Q1, 1.5f);
        stuff(Mesh.WOOD, 0x7C5433, 0.5f);
        y(0.004f, true, P1, GATE0, LEFT, GATE1, 0.7f);
    }

    /** Red cloth on a floor, gilt along its two sides. */
    private void runner(float u0, float v0, float u1, float v1, float at) {
        stuff(Mesh.PLASTER, RED, 1f);
        y(at, true, u0, v0, u1, v1, 0.7f);
        stuff(Mesh.PLASTER, 0xC39A4C, 0.8f);
        y(at + 0.003f, true, u0 + 0.08f, v0, u0 + 0.14f, v1, 0.7f);
        y(at + 0.003f, true, u1 - 0.14f, v0, u1 - 0.08f, v1, 0.7f);
    }

    /** A wall of the lower floor: stone to the hip, a rail, plaster over it. */
    private void low(boolean alongU, float at, int way, float a, float b, float top, float[]... holes) {
        stuff(Mesh.PLASTER, STONE, 0.75f);
        holed(alongU, at, way, a, b, 0f, 1.05f, holes);
        stuff(Mesh.PLASTER, CREAM, 0.9f);
        holed(alongU, at, way, a, b, 1.05f, top, holes);
        float from = a;
        for (int i = 0; i <= holes.length; i++) {
            boolean broken = i < holes.length && holes[i][2] < 1.05f;
            if (i < holes.length && !broken) continue;
            float to = i < holes.length ? holes[i][0] : b, d0 = Math.min(at, at + way * 0.05f), d1 = Math.max(at, at + way * 0.05f);
            stuff(Mesh.PLASTER, WHITE, 0.6f);
            if (alongU) { box(from, 1.02f, d0, to, 1.12f, d1); box(from, 0f, d0, to, 0.2f, d1); } else { box(d0, 1.02f, from, d1, 1.12f, to); box(d0, 0f, from, d1, 0.2f, to); }
            if (broken) from = holes[i][1];
        }
    }

    private void walls() {
        float lid = UP - SLAB;
        float[] door = {DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH}, gate = {GATE0, GATE1, 0f, GATE_HIGH}, pane = {3.1f, 4.9f, 0.9f, 3.2f};
        low(true, IN, 1, LEFT, RIGHT, lid, LOWS[0], door, LOWS[1]);
        low(false, LEFT, 1, IN, END, lid, gate);
        low(false, RIGHT, -1, IN, END, lid);
        low(true, END, -1, LEFT, LEFT + SIDE, lid);
        low(true, END, -1, RIGHT - SIDE, RIGHT, lid);
        // round the windows and the door in the front wall
        for (int i = 0; i < 4; i++) {
            float[] h = i < 2 ? LOWS[i] : i == 2 ? door : pane;
            stuff(Mesh.PLASTER, WHITE, 0.8f);
            x(h[0], 1, ARCADE, IN, h[2], h[3]);
            x(h[1], -1, ARCADE, IN, h[2], h[3]);
            y(h[3], false, h[0], ARCADE, h[1], IN, 0.7f);
            if (h[2] > 0f) y(h[2], true, h[0], ARCADE, h[1], IN, 0.7f);
            for (int s = 0; s < 2; s++) box(s == 0 ? h[0] - 0.16f : h[1], h[2], IN, s == 0 ? h[0] : h[1] + 0.16f, h[3] + 0.16f, IN + 0.05f);
            box(h[0], h[3], IN, h[1], h[3] + 0.16f, IN + 0.05f);
            if (h[2] > 0f) box(h[0] - 0.22f, h[2] - 0.1f, IN, h[1] + 0.22f, h[2], IN + 0.14f);
        }
        // the gate to the papers, gilt
        stuff(Mesh.WOOD, WALNUT, 0.5f);
        z(GATE0, 1, P1, LEFT, 0f, GATE_HIGH);
        z(GATE1, -1, P1, LEFT, 0f, GATE_HIGH);
        y(GATE_HIGH, false, P1, GATE0, LEFT, GATE1, 0.7f);
        for (int side = 0; side < 2; side++) for (int k = 0; k < 2; k++) {
            float w = k == 0 ? 0.26f : 0.10f, deep = k == 0 ? 0.05f : 0.085f, a = side == 0 ? LEFT : P1 - deep, b = a + deep;
            stuff(Mesh.PLASTER, k == 0 ? WALNUT : GILT, k == 0 ? 0.5f : 0.35f);
            float e = k == 0 ? 0f : 0.08f;
            box(a, 0f, GATE0 - e - w, b, GATE_HIGH + e + w, GATE0 - e);
            box(a, 0f, GATE1 + e, b, GATE_HIGH + e + w, GATE1 + e + w);
            box(a, GATE_HIGH + e, GATE0 - e, b, GATE_HIGH + e + w, GATE1 + e);
        }
        // a sheet of paper in a gilt round over it, for those who do not read
        stuff(Mesh.PLASTER, GILT, 0.35f);
        box(LEFT, GATE_HIGH + 0.42f, 6.80f, LEFT + 0.05f, GATE_HIGH + 1.22f, 7.60f);
        stuff(Mesh.PLASTER, 0x2E6E78, 0.6f);
        box(LEFT + 0.05f, GATE_HIGH + 0.47f, 6.85f, LEFT + 0.06f, GATE_HIGH + 1.17f, 7.55f);
        stuff(Mesh.PLASTER, 0xFBF3DD, 0.8f);
        box(LEFT + 0.06f, GATE_HIGH + 0.56f, 7.00f, LEFT + 0.075f, GATE_HIGH + 1.09f, 7.40f);
        stuff(Mesh.PLASTER, 0x3C6E96, 0.8f);
        for (int k = 0; k < 4; k++) box(LEFT + 0.075f, GATE_HIGH + 0.66f + 0.1f * k, 7.06f, LEFT + 0.08f, GATE_HIGH + 0.69f + 0.1f * k, k == 0 ? 7.22f : 7.34f);
        // the back wall behind the stair, the landing's part of it
        stuff(Mesh.PLASTER, CREAM, 0.9f);
        z(END, -1, LEFT + SIDE, RIGHT - SIDE, HALF, UP);
        // upstairs
        stuff(Mesh.PLASTER, STONE, 0.75f);
        holed(true, WALL, 1, LEFT, RIGHT, UP, 5.45f);
        holed(false, LEFT, 1, WALL, END, UP, 6.2f);
        holed(false, RIGHT, -1, WALL, END, UP, 6.2f);
        rounds(WALL, 1, LEFT, RIGHT, 5.45f, HIGH, FRONTS, ROUND, SILL, SPRING, 0f, SAGE);
        rounds(END, -1, LEFT, RIGHT, UP, HIGH, BACKS, B_ROUND, B_SILL, B_SPRING, DEEP, SAGE);
        stuff(Mesh.PLASTER, SAGE, 0.9f);
        x(LEFT, 1, WALL, END, 6.2f, HIGH);
        x(RIGHT, -1, WALL, END, 6.2f, HIGH);
        stuff(Mesh.PLASTER, WHITE, 0.6f);
        for (int s = 0; s < 2; s++) {
            float a = s == 0 ? LEFT : RIGHT - 0.06f;
            box(a, 6.14f, WALL, a + 0.06f, 6.26f, END);
            // flat pillars up to the ceiling
            for (float v : new float[]{3.2f, 6.0f, 10.1f, 14.15f}) {
                float w = 0.26f, b = s == 0 ? LEFT : RIGHT - 0.12f;
                stuff(Mesh.PLASTER, WHITE, 0.7f);
                box(b, UP, v - w, b + 0.12f, HIGH - 0.5f, v + w);
                stuff(Mesh.PLASTER, GILT, 0.4f);
                box(b - (s == 0 ? 0f : 0.04f), HIGH - 0.72f, v - w - 0.05f, b + 0.12f + (s == 0 ? 0.04f : 0f), HIGH - 0.5f, v + w + 0.05f);
            }
        }
        for (int e = 0; e < 2; e++) for (float u : e == 0 ? new float[]{LEFT + 0.6f, 12.25f, 17.75f, RIGHT - 0.6f} : new float[]{9.6f, 13.2f, 16.8f, 20.4f}) {
            float v = e == 0 ? WALL : END - 0.12f;
            stuff(Mesh.PLASTER, WHITE, 0.7f);
            box(u - 0.26f, UP, v, u + 0.26f, HIGH - 0.5f, v + 0.12f);
            stuff(Mesh.PLASTER, GILT, 0.4f);
            box(u - 0.31f, HIGH - 0.72f, v - (e == 0 ? 0f : 0.04f), u + 0.31f, HIGH - 0.5f, v + 0.12f + (e == 0 ? 0.04f : 0f));
        }
        // the crest over the landing
        int from = m.verts;
        m.open = glow(DOOR, 4.2f, END - 0.3f, 0f, 0f, -1f);
        m.day = day(DOOR, 4.2f, END - 0.3f, 0f, 0f, -1f);
        float g = m.open, q = m.day;
        Emblem.put(m, DOOR, W + 4.32f, F + END - 0.03f, 2.1f);
        indoors(from, g, q);
        m.open = 1f;
        m.day = 0f;
        // the room of the papers
        low(true, IN, 1, P0, P1, LOW, pane);
        low(true, Q1, -1, P0, P1, LOW);
        low(false, P0, 1, Q0, Q1, LOW);
        low(false, P1, -1, Q0, Q1, LOW, gate);
        stuff(Mesh.PLASTER, WHITE, 0.9f);
        y(LOW, false, P0, Q0, P1, Q1, 1f);
    }

    /** What was put down by others, for out of doors, is lit as things in here are. */
    private void indoors(int from, float glow, float day) {
        for (int i = from; i < m.verts; i++) m.v.put(i * Mesh.BYTES + 21, (byte) Mesh.ROOM);
        for (int i = from; i < m.verts; i++) { m.v.put(i * Mesh.BYTES + 19, (byte) Math.round(255f * glow)); m.v.put(i * Mesh.BYTES + 23, (byte) Math.round(255f * day)); }
    }

    /** The ceilings: under the gallery flat, over the hall in coffers. */
    private void above() {
        float lid = UP - SLAB;
        stuff(Mesh.PLASTER, WHITE, 0.9f);
        y(lid, false, LEFT, IN, RIGHT, FORE, 0.9f);
        y(lid, false, LEFT, FORE, LEFT + SIDE, END, 0.9f);
        y(lid, false, RIGHT - SIDE, FORE, RIGHT, END, 0.9f);
        stuff(Mesh.PLASTER, 0xE9DDBE, 0.9f);
        y(HIGH, false, LEFT, WALL, RIGHT, END, 1.0f);
        stuff(Mesh.PLASTER, WHITE, 0.8f);
        box(LEFT, HIGH - 0.5f, WALL, RIGHT, HIGH, WALL + 0.3f);
        box(LEFT, HIGH - 0.5f, END - 0.3f, RIGHT, HIGH, END);
        box(LEFT, HIGH - 0.5f, WALL, LEFT + 0.3f, HIGH, END);
        box(RIGHT - 0.3f, HIGH - 0.5f, WALL, RIGHT, HIGH, END);
        for (float v : new float[]{3.2f, 6.0f, 10.1f, 14.15f}) box(LEFT, HIGH - 0.34f, v - 0.2f, RIGHT, HIGH, v + 0.2f);
        for (float u : new float[]{12.25f, 17.75f}) box(u - 0.2f, HIGH - 0.32f, WALL, u + 0.2f, HIGH, END);
        stuff(Mesh.PLASTER, GILT, 0.4f);
        box(LEFT, HIGH - 0.56f, WALL, RIGHT, HIGH - 0.5f, WALL + 0.34f);
        box(LEFT, HIGH - 0.56f, END - 0.34f, RIGHT, HIGH - 0.5f, END);
        box(LEFT, HIGH - 0.56f, WALL, LEFT + 0.34f, HIGH - 0.5f, END);
        box(RIGHT - 0.34f, HIGH - 0.56f, WALL, RIGHT, HIGH - 0.5f, END);
    }

    /** One of the little pillars under a rail, its foot so high. */
    private void baluster(float u, float v, float y, float high) {
        stuff(Mesh.PLASTER, 0xF0E8D6, 0.7f);
        lathe(u, v, new float[]{0.062f, y, 0.062f, y + 0.07f, 0.035f, y + 0.12f, 0.078f, y + high * 0.36f, 0.034f, y + high * 0.80f, 0.06f, y + high}, 7);
    }

    /** Balusters and a rail over them, level or rising, from one spot to another. */
    private void balustrade(float u0, float v0, float y0, float u1, float v1, float y1, int n) {
        float hi = 0.86f;
        for (int i = 0; i < n; i++) {
            float k = (i + 0.5f) / n;
            baluster(u0 + (u1 - u0) * k, v0 + (v1 - v0) * k, y0 + (y1 - y0) * k, hi);
        }
        // the rail: four long sides of it
        float du = u1 - u0, dv = v1 - v0, l = (float) Math.sqrt(du * du + dv * dv), pu = -dv / l * 0.10f, pv = du / l * 0.10f, dy = y1 - y0;
        stuff(Mesh.WOOD, WALNUT, 0.35f);
        float a = y0 + hi, t = 0.12f;
        face(u0 + pu, a + t, v0 + pv, du, dy, dv, -2f * pu, 0f, -2f * pv, 0.9f);
        face(u0 - pu, a, v0 - pv, du, dy, dv, 2f * pu, 0f, 2f * pv, 0.9f);
        face(u0 + pu, a, v0 + pv, du, dy, dv, 0f, t, 0f, 0.9f);
        face(u0 - pu, a + t, v0 - pv, du, dy, dv, 0f, -t, 0f, 0.9f);
    }

    /** A square pillar where rails meet, a ball on it. */
    private void newel(float u, float v, float y, boolean ball) {
        stuff(Mesh.PLASTER, WHITE, 0.6f);
        box(u - 0.15f, y, v - 0.15f, u + 0.15f, y + 1.06f, v + 0.15f);
        box(u - 0.19f, y + 1.06f, v - 0.19f, u + 0.19f, y + 1.14f, v + 0.19f);
        if (!ball) return;
        stuff(Mesh.PLASTER, GILT, 0.35f);
        lathe(u, v, new float[]{0.05f, y + 1.14f, 0.12f, y + 1.20f, 0.15f, y + 1.30f, 0.12f, y + 1.40f, 0.05f, y + 1.46f, 0f, y + 1.47f}, 12);
    }

    private void stair() {
        float a = DOOR - BROAD, b = DOOR + BROAD, out = 0.3f, w = (a - LEFT - SIDE) / STEPS;
        for (int k = 0; k < STEPS; k++) {
            float y0 = HALF * k / STEPS, y1 = HALF * (k + 1) / STEPS, v = FOOT + TREAD * k;
            stuff(Mesh.PLASTER, 0xEDE4D2, 0.32f);
            z(v, -1, a - out, b + out, y0, y1);
            y(y1, true, a - out, v - 0.03f, b + out, v + TREAD, 0.7f);
            stuff(Mesh.PLASTER, RED, 1f);
            z(v - 0.036f, -1, DOOR - 0.95f, DOOR + 0.95f, y0, y1 + 0.008f);
            y(y1 + 0.010f, true, DOOR - 0.95f, v - 0.036f, DOOR + 0.95f, v + TREAD, 0.7f);
            stuff(Mesh.PLASTER, 0xC39A4C, 0.8f);
            for (int s = -1; s <= 1; s += 2) {
                y(y1 + 0.013f, true, DOOR + s * 0.84f - 0.03f, v - 0.039f, DOOR + s * 0.84f + 0.03f, v + TREAD, 0.7f);
                z(v - 0.039f, -1, DOOR + s * 0.84f - 0.03f, DOOR + s * 0.84f + 0.03f, y0, y1 + 0.013f);
            }
            stuff(Mesh.PLASTER, STONE, 0.8f);
            x(a - out, -1, v, v + TREAD, 0f, y1);
            x(b + out, 1, v, v + TREAD, 0f, y1);
            // the two arms
            for (int s = -1; s <= 1; s += 2) {
                float u0 = DOOR + s * (BROAD + w * k), u1 = DOOR + s * (BROAD + w * (k + 1)), l = Math.min(u0, u1), r = Math.max(u0, u1), h0 = HALF + y0, h1 = HALF + y1;
                stuff(Mesh.PLASTER, 0xEDE4D2, 0.32f);
                x(u0, -s, ARM, END, h0, h1);
                y(h1, true, l, ARM, r, END, 0.7f);
                stuff(Mesh.PLASTER, RED, 1f);
                x(u0 - s * 0.006f, -s, ARM + 0.4f, END - 0.35f, h0, h1);
                y(h1 + 0.010f, true, l, ARM + 0.4f, r, END - 0.35f, 0.7f);
                stuff(Mesh.PLASTER, STONE, 0.8f);
                z(ARM, -1, l, r, 0f, h1);
            }
        }
        // the landing; its sides; what is under the arms' upper ends
        stuff(Mesh.PLASTER, 0xEDE4D2, 0.32f);
        y(HALF + 0.001f, true, a - out, LAND - 0.02f, b + out, END, 0.7f);
        stuff(Mesh.PLASTER, RED, 1f);
        y(HALF + 0.012f, true, DOOR - 0.95f, LAND - 0.02f, DOOR + 0.95f, ARM + 0.4f, 0.7f);
        y(HALF + 0.012f, true, a, ARM + 0.4f, b, END - 0.35f, 0.7f);
        stuff(Mesh.PLASTER, STONE, 0.8f);
        x(a - out, -1, LAND, ARM, 0f, HALF);
        x(b + out, 1, LAND, ARM, 0f, HALF);
        x(LEFT + SIDE, -1, ARM, END, 0f, UP);
        x(RIGHT - SIDE, 1, ARM, END, 0f, UP);
        for (int s = -1; s <= 1; s += 2) {
            float u = DOOR + s * (BROAD + 0.15f);
            newel(u, FOOT + 0.10f, 0.0f, true);
            balustrade(u, FOOT + 0.25f, HALF / STEPS, u, LAND - 0.12f, HALF, 15);
            newel(u, LAND + 0.05f, HALF, false);
            balustrade(u, LAND + 0.2f, HALF, u, ARM - 0.05f, HALF, 5);
            newel(u, ARM + 0.10f, HALF, true);
            float e = DOOR + s * (DOOR - LEFT - SIDE);
            balustrade(DOOR + s * (BROAD + 0.30f), ARM + 0.10f, HALF + 0.12f, e + s * -0.05f, ARM + 0.10f, UP, 14);
        }
    }

    private void gallery() {
        float a = LEFT + SIDE, b = RIGHT - SIDE;
        // its floor: boards across; a runner round
        for (int part = 0; part < 3; part++) {
            float u0 = part == 0 ? LEFT : part == 1 ? LEFT : b, u1 = part == 0 ? RIGHT : part == 1 ? a : RIGHT, v0 = part == 0 ? WALL : FORE, v1 = part == 0 ? FORE : END;
            int n = Math.round((v1 - v0) / 0.42f);
            for (int i = 0; i < n; i++) {
                float z0 = v0 + (v1 - v0) * i / n, z1 = v0 + (v1 - v0) * (i + 1) / n - 0.008f, at = u0;
                for (int k = 0; at < u1 - 0.01f; k++) {
                    float l = Math.min(u1 - at, 2.0f + 1.4f * Noise.hash(i, k, 80 + part));
                    if (u1 - at - l < 0.7f) l = u1 - at;
                    stuff(Mesh.WOOD, Town.mix(0xB98A58, 0x9A6E42, Noise.hash(i, k, 83 + part)), 0.38f);
                    y(UP + 0.004f, true, at, z0, at + l - 0.006f, z1, 1.0f);
                    at += l;
                }
            }
            stuff(Mesh.WOOD, 0x4A3420, 0.9f);
            y(UP + 0.001f, true, u0, v0, u1, v1, 2f);
        }
        // its edge, a gilt line on it
        for (int k = 0; k < 2; k++) {
            float lo = k == 0 ? UP - SLAB : UP - 0.10f, hi = k == 0 ? UP + 0.02f : UP - 0.05f, o = k == 0 ? 0f : 0.03f;
            stuff(Mesh.PLASTER, k == 0 ? WHITE : GILT, k == 0 ? 0.8f : 0.4f);
            z(FORE + o, 1, a, b, lo, hi);
            x(a + o, 1, FORE, ARM, lo, hi);
            x(b - o, -1, FORE, ARM, lo, hi);
        }
        balustrade(a + 0.2f, FORE - 0.1f, UP, b - 0.2f, FORE - 0.1f, UP, 38);
        balustrade(a - 0.1f, FORE + 0.1f, UP, a - 0.1f, ARM - 0.1f, UP, 25);
        balustrade(b + 0.1f, ARM - 0.1f, UP, b + 0.1f, FORE + 0.1f, UP, 25);
        newel(a - 0.1f, FORE - 0.1f, UP, false);
        newel(b + 0.1f, FORE - 0.1f, UP, false);
        newel(a - 0.1f, ARM + 0.10f, UP, true);
        newel(b + 0.1f, ARM + 0.10f, UP, true);
        for (float[] c : COLUMNS) {
            stuff(Mesh.PLASTER, 0xF3EAD8, 0.5f);
            lathe(c[0], c[1], new float[]{0.36f, 0f, 0.36f, 0.12f, 0.30f, 0.20f, 0.27f, 0.30f, 0.26f, 1.6f, 0.23f, UP - SLAB - 0.34f, 0.25f, UP - SLAB - 0.30f}, 16);
            stuff(Mesh.PLASTER, GILT, 0.4f);
            lathe(c[0], c[1], new float[]{0.25f, UP - SLAB - 0.30f, 0.36f, UP - SLAB - 0.10f}, 16);
            stuff(Mesh.PLASTER, WHITE, 0.7f);
            box(c[0] - 0.36f, UP - SLAB - 0.10f, c[1] - 0.36f, c[0] + 0.36f, UP - SLAB, c[1] + 0.36f);
        }
        // green things in tubs by the great windows and at the stair's foot
        plant(12.25f, 1.15f, UP, 1.5f);
        plant(17.75f, 1.15f, UP, 1.7f);
        plant(LEFT + 0.75f, IN + 0.75f, 0f, 1.6f);
        plant(RIGHT - 0.75f, IN + 0.75f, 0f, 1.7f);
    }

    private void plant(float u, float v, float y, float high) {
        stuff(Mesh.PLASTER, 0x3F7F86, 0.35f);
        lathe(u, v, new float[]{0.20f, y, 0.30f, y + 0.36f, 0.33f, y + 0.46f, 0.29f, y + 0.46f, 0f, y + 0.42f}, 14);
        for (int k = 0; k < 13; k++) {
            float r = Noise.hash(k, (int) (u * 10f), 91);
            leafy(u, y + 0.42f, v, 2.4f * k, high * (0.55f + 0.45f * r), 0.45f + 0.5f * r, 0.075f, Town.mix(0x5F9A48, 0xA2D06A, r));
        }
    }

    private void bulb(float u, float y, float v, float r) {
        m.of(Mesh.PLASTER, 0xFFF1DC, 0.3f, Mesh.BULB);
        m.lathe(u, F + v, new float[]{0f, W + y - r, r * 0.4f, W + y - r * 0.92f, r * 0.75f, W + y - r * 0.66f, r * 0.96f, W + y - r * 0.28f, r, W + y, r * 0.92f, W + y + r * 0.4f, r * 0.7f, W + y + r * 0.7f, 0f, W + y + r}, r > 0.15f ? 16 : 10);
    }

    private void rod(float... p) {
        for (int i = 0; i < p.length; i += 4) { p[i + 1] += W; p[i + 2] += F; }
        stuff(Mesh.PLASTER, GILT, 0.35f);
        m.open = 0.75f;
        m.day = 0.05f;
        m.pipe(p, 6);
        m.open = 1f;
        m.day = 0f;
    }

    private void lamps() {
        // the great one: two rounds of lights on a stem
        rod(DOOR, CROWN - 0.55f, CROWN_V, 0.05f, DOOR, HIGH - 0.3f, CROWN_V, 0.03f);
        for (int ring = 0; ring < 2; ring++) {
            float r = ring == 0 ? 1.45f : 0.85f, y = CROWN - 0.3f + 0.62f * ring;
            int n = ring == 0 ? 12 : 8;
            float[] round = new float[25 * 4];
            for (int i = 0; i <= 24; i++) { round[i * 4] = DOOR + r * M4.cos(0.2618f * i); round[i * 4 + 1] = y; round[i * 4 + 2] = CROWN_V + r * M4.sin(0.2618f * i); round[i * 4 + 3] = 0.03f; }
            rod(round);
            for (int i = 0; i < n; i++) {
                float a = 6.2832f * i / n, c = M4.cos(a), s = M4.sin(a);
                rod(DOOR, y - 0.12f, CROWN_V, 0.018f, DOOR + r * 0.5f * c, y - 0.24f, CROWN_V + r * 0.5f * s, 0.018f, DOOR + r * c, y, CROWN_V + r * s, 0.022f, DOOR + r * c, y + 0.13f, CROWN_V + r * s, 0.035f);
                bulb(DOOR + r * c, y + 0.23f, CROWN_V + r * s, 0.105f);
            }
        }
        // globes under the gallery and by the great windows; the one in the room of the papers
        for (int i = 1; i < 8; i++) {
            float[] l = LAMPS[i];
            float top = i < 5 ? UP - SLAB : i < 7 ? HIGH : LOW;
            rod(l[0], l[1] + 0.2f, l[2], 0.03f, l[0], top, l[2], 0.015f);
            bulb(l[0], l[1], l[2], i < 7 ? 0.20f : 0.24f);
        }
        // on the counter: brass, a green shade
        float[] l = LAMPS[8];
        stuff(Mesh.PLASTER, GILT, 0.35f);
        lathe(l[0], l[2], new float[]{0.11f, DESK_HIGH, 0.10f, DESK_HIGH + 0.03f, 0.02f, DESK_HIGH + 0.05f, 0.018f, l[1] - 0.06f}, 12);
        stuff(Mesh.PLASTER, 0x2E7A55, 0.3f);
        m.open = 0.85f;
        m.lathe(l[0], F + l[2], new float[]{0.19f, W + l[1] - 0.06f, 0.15f, W + l[1] + 0.04f, 0.05f, W + l[1] + 0.09f, 0f, W + l[1] + 0.09f}, 14);
        m.open = 1f;
        bulb(l[0], l[1] - 0.05f, l[2], 0.05f);
    }

    /** The town as it is, on the wall to the right: the sea, the land, its streets; under it a bench. */
    private void map() {
        float v0 = 8.5f, v1 = 12.1f, y0 = 1.05f, y1 = 4.60f, u = RIGHT - 0.02f;
        stuff(Mesh.PLASTER, WALNUT, 0.5f);
        box(u - 0.07f, y0 - 0.12f, v0 - 0.12f, u, y1 + 0.12f, v1 + 0.12f);
        stuff(Mesh.PLASTER, GILT, 0.35f);
        box(u - 0.085f, y0 - 0.04f, v0 - 0.04f, u - 0.06f, y1 + 0.04f, v1 + 0.04f);
        stuff(Mesh.PLASTER, 0x6FA3AC, 0.8f);
        x(u - 0.09f, -1, v0, v1, y0, y1);
        // from the pier's end to the last street of the upper town; seen from the hall, west is to the left
        float x0 = -430f, x1 = 200f, z0 = -145f, k = (v1 - v0) / (x1 - x0), z1 = z0 + (y1 - y0) / k;
        int rows = 72, cols = 72;
        for (int r = 0; r < rows; r++) {
            float wz = z0 + (z1 - z0) * (r + 0.5f) / rows, a = y0 + (y1 - y0) * r / rows, b = y0 + (y1 - y0) * (r + 1) / rows;
            int from = -1, kind = 0;
            for (int c = 0; c <= cols; c++) {
                float wx = x1 + (x0 - x1) * (c + 0.5f) / cols, g = c == cols ? -9f : Land.ground(wx, wz);
                int now = g < 0.05f ? 0 : g < 1.1f ? 1 : 2;
                if (now == kind) continue;
                if (kind > 0) {
                    stuff(Mesh.PLASTER, kind == 1 ? 0xEBD9A8 : 0xC9CF9E, 0.85f);
                    x(u - 0.110f, -1, v0 + (v1 - v0) * from / cols, v0 + (v1 - v0) * c / cols, a, b);
                }
                kind = now;
                from = c;
            }
        }
        float[] p = new float[4];
        for (int l = 0; l < Ways.LINE.length; l++) {
            if (l == Ways.CAPE && Ways.LINE[l] == null) continue;
            boolean river = l == Ways.RIVER;
            float half = river ? 0.050f : l == Ways.BOULEVARD || l == Ways.AVENUE ? 0.036f : 0.020f, long0 = Ways.length(l), e = river ? 0.125f : 0.135f;
            int n = Math.max(1, Math.round(long0 / 9f));
            float pv = 0f, py = 0f;
            for (int i = 0; i <= n; i++) {
                Ways.at(l, long0 * i / n, p);
                float v = v0 + (x1 - p[0]) * k, y = y0 + (p[1] - z0) * k;
                boolean on = v > v0 + 0.05f && v < v1 - 0.05f && y > y0 + 0.05f && y < y1 - 0.05f;
                if (i > 0 && on && pv > v0 + 0.05f && pv < v1 - 0.05f && py > y0 + 0.05f && py < y1 - 0.05f) {
                    float dv = v - pv, dy = y - py, d = (float) Math.sqrt(dv * dv + dy * dy);
                    if (d > 1e-4f) {
                        float nv = -dy / d * half, ny = dv / d * half;
                        stuff(Mesh.PLASTER, river ? 0x6FA3AC : 0xFBF6E8, 0.8f);
                        face(u - e, py - ny, pv - nv, 0f, dy, dv, 0f, 2f * ny, 2f * nv, 9f);
                    }
                }
                pv = v;
                py = y;
            }
        }
        // the houses, each where it stands
        for (Lot a : houses) {
            float[] q = new float[6];
            for (int i = 0; i < 3; i++) {
                float hx = a.wx(i == 1 ? a.wide : 0f, i == 2 ? a.deep : 0f), hz = a.wz(i == 1 ? a.wide : 0f, i == 2 ? a.deep : 0f);
                q[i * 2] = v0 + (x1 - hx) * k;
                q[i * 2 + 1] = y0 + (hz - z0) * k;
            }
            if (Math.min(q[0], q[2]) < v0 + 0.05f || Math.max(q[0], q[2]) > v1 - 0.05f || Math.min(q[1], q[5]) < y0 + 0.05f || Math.max(q[1], q[5]) > y1 - 0.05f) continue;
            stuff(Mesh.PLASTER, 0xC2694A, 0.8f);
            face(u - 0.150f, q[1], q[0], 0f, q[5] - q[1], q[4] - q[0], 0f, q[3] - q[1], q[2] - q[0], 9f);
        }
        // where one is: a red round
        float v = v0 + (x1 - lot.mx) * k, y = y0 + (lot.mz - z0) * k;
        stuff(Mesh.PLASTER, 0xC23A30, 0.5f);
        box(u - 0.170f, y - 0.045f, v - 0.045f, u - 0.09f, y + 0.045f, v + 0.045f);
        stuff(Mesh.WOOD, OAK, 0.45f);
        box(RIGHT - 0.62f, 0.40f, 8.2f, RIGHT, 0.48f, 12.4f);
        for (float at : new float[]{8.4f, 10.2f, 12.0f}) box(RIGHT - 0.56f, 0f, at, RIGHT - 0.06f, 0.40f, at + 0.2f);
    }

    /** The counter, what lies on it; the drawers and the folders behind; a clock. */
    private void papers() {
        float a = DESK[0], b = DESK[2], c = DESK[1], d = DESK[3], h = DESK_HIGH;
        stuff(Mesh.WOOD, WALNUT, 0.45f);
        box(a + 0.06f, 0f, c + 0.06f, b - 0.06f, h - 0.06f, d - 0.06f);
        stuff(Mesh.WOOD, 0x7A5434, 0.35f);
        box(a, h - 0.06f, c, b, h, d);
        box(a + 0.03f, 0f, c + 0.03f, b - 0.03f, 0.12f, d - 0.03f);
        for (int i = 0; i < 4; i++) {
            float v = c + 0.16f + (d - c - 0.32f) * i / 4f, l = (d - c - 0.32f) / 4f - 0.08f;
            stuff(Mesh.WOOD, 0x7A5434, 0.45f);
            box(b - 0.06f, 0.22f, v + 0.04f, b - 0.03f, h - 0.16f, v + l);
        }
        // green leather to write on, papers in stacks, a bell
        stuff(Mesh.PLASTER, GREEN, 0.7f);
        box(a + 0.08f, h, CLERK_V - 0.42f, b - 0.12f, h + 0.006f, CLERK_V + 0.42f);
        int[] paper = {0xFBF3DD, 0xF2E6C6, 0xF7EFD9, 0xE8D8B0};
        for (int s = 0; s < 3; s++) {
            float v = s == 0 ? c + 0.20f : s == 1 ? c + 0.62f : d - 0.30f, u = s == 1 ? a + 0.22f : a + 0.26f, y = h;
            for (int i = 0; i < 4 + s * 2; i++) {
                float o = 0.02f * (Noise.hash(i, s, 95) - 0.5f), t = 0.018f + 0.02f * Noise.hash(i, s, 96);
                stuff(Mesh.PLASTER, i % 5 == 3 ? 0x3C6E96 : paper[(i + s) % 4], 0.85f);
                box(u - 0.11f + o, y, v - 0.15f + o, u + 0.11f + o, y + t, v + 0.15f - o);
                y += t;
            }
        }
        stuff(Mesh.PLASTER, GILT, 0.3f);
        lathe(b - 0.16f, c + 0.30f, new float[]{0.075f, h, 0.072f, h + 0.012f, 0.060f, h + 0.035f, 0.035f, h + 0.058f, 0.008f, h + 0.066f, 0.010f, h + 0.080f, 0f, h + 0.086f}, 12);
        // behind her: small drawers with brass knobs to the shoulder, folders over them in rows
        float w0 = P0, w1 = P0 + 0.6f, e0 = 4.6f, e1 = 9.9f;
        stuff(Mesh.WOOD, 0x6B4A2E, 0.5f);
        box(w0, 0f, e0, w1, 1.32f, e1);
        box(w0, 2.82f, e0, w1 - 0.1f, 2.90f, e1);
        for (int i = 0; i <= 5; i++) box(w0, 1.32f, e0 + (e1 - e0 - 0.05f) * i / 5f, w1 - 0.1f, 2.82f, e0 + (e1 - e0 - 0.05f) * i / 5f + 0.05f);
        box(w0, 2.05f, e0, w1 - 0.1f, 2.09f, e1);
        for (int i = 0; i < 14; i++) for (int k = 0; k < 5; k++) {
            float v = e0 + 0.06f + (e1 - e0 - 0.12f) * i / 14f, l = (e1 - e0 - 0.12f) / 14f - 0.03f, y = 0.10f + 0.24f * k;
            stuff(Mesh.WOOD, Town.mix(0x8A6138, 0xA67A4A, Noise.hash(i, k, 97)), 0.45f);
            box(w1, y, v, w1 + 0.018f, y + 0.21f, v + l);
            stuff(Mesh.PLASTER, GILT, 0.35f);
            box(w1 + 0.018f, y + 0.085f, v + l * 0.5f - 0.03f, w1 + 0.036f, y + 0.115f, v + l * 0.5f + 0.03f);
        }
        int[] spine = {0xA8322A, 0x2E6E78, 0xCE9A3A, 0x4F8A5E, 0x54508E, 0xE9DDBF, 0x7A4E36};
        for (int row = 0; row < 2; row++) for (int bay = 0; bay < 5; bay++) {
            float v = e0 + (e1 - e0 - 0.05f) * bay / 5f + 0.07f, end = e0 + (e1 - e0 - 0.05f) * (bay + 1) / 5f - 0.02f, y = row == 0 ? 1.32f : 2.09f;
            for (int i = 0; ; i++) {
                float r = Noise.hash(i, bay * 2 + row, 98), t = 0.045f + 0.06f * r;
                // one place in it is empty
                if (row == 0 && bay == 2 && i == 5) { v += 0.14f; continue; }
                if (v + t > end) break;
                stuff(Mesh.PLASTER, Town.mix(spine[(int) (Noise.hash(i, bay * 2 + row, 99) * 6.99f)], 0x5A4636, 0.12f), 0.75f);
                box(w0 + 0.04f, y, v, w1 - 0.16f - 0.04f * r, y + 0.52f + 0.10f * Noise.hash(i, bay, 100), v + t - 0.006f);
                v += t;
            }
        }
        // along the back wall long shallow drawers for drawings, rolls on them
        stuff(Mesh.WOOD, 0x6B4A2E, 0.5f);
        box(1.3f, 0f, Q1 - 0.5f, 5.6f, 1.2f, Q1);
        for (int i = 0; i < 2; i++) for (int k = 0; k < 6; k++) {
            stuff(Mesh.WOOD, k % 2 == 0 ? 0x94683E : 0x8A6138, 0.45f);
            box(1.36f + 2.12f * i, 0.10f + 0.18f * k, Q1 - 0.52f, 3.42f + 2.12f * i, 0.26f + 0.18f * k, Q1 - 0.5f);
        }
        for (int i = 0; i < 5; i++) {
            float y = 1.26f + (i > 2 ? 0.105f : 0f), v = Q1 - 0.36f + 0.12f * (i % 3) + (i > 2 ? 0.06f : 0f), u = 1.7f + 0.25f * Noise.hash(i, 3, 101);
            stuff(Mesh.PLASTER, paper[i % 4], 0.85f);
            lit(u + 0.6f, y, v);
            m.pipe(new float[]{u, W + y, F + v, 0.06f, u + 1.2f, W + y, F + v, 0.06f}, 8);
            m.open = 1f;
            m.day = 0f;
        }
        // a clock over them, that shows ten past ten as the ones on the tower do
        float cu = 3.45f, cy = 2.95f, cv = Q1 - 0.02f;
        for (int k = 0; k < 2; k++) {
            stuff(Mesh.PLASTER, k == 0 ? WALNUT : 0xFBF6E8, 0.5f);
            float r = k == 0 ? 0.42f : 0.36f, o = cv - 0.03f - 0.02f * k;
            for (int i = 0; i < 24; i++) {
                float p = 0.2618f * i, q = 0.2618f * (i + 1);
                corners(-1f, cu, cy, o, cu + r * M4.cos(p), cy + r * M4.sin(p), o, cu + r * M4.cos(q), cy + r * M4.sin(q), o, cu, cy, o);
            }
        }
        stuff(Mesh.PLASTER, IRON, 0.5f);
        for (int i = 0; i < 14; i++) {
            float p = i < 12 ? 0.5236f * i : i == 12 ? -0.95f : 0.88f, in = i < 12 ? 0.27f : 0f, out = i < 12 ? 0.32f : i == 12 ? 0.28f : 0.18f, s = M4.sin(p), t = M4.cos(p), w = 0.012f, o = cv - 0.06f;
            corners(-1f, cu + in * s - w * t, cy + in * t + w * s, o, cu + in * s + w * t, cy + in * t - w * s, o, cu + out * s + w * t, cy + out * t - w * s, o, cu + out * s - w * t, cy + out * t + w * s, o);
        }
        plant(5.75f, Q0 + 0.6f, 0f, 1.5f);
    }

    /** The two leaves of the great door, folded back flat against the wall. */
    private void doors() {
        for (int s = -1; s <= 1; s += 2) {
            float a = DOOR + s * (DOOR_HALF + 0.02f), b = a + s * 1.26f, l = Math.min(a, b), r = Math.max(a, b), v0 = IN + 0.06f, v1 = v0 + 0.08f;
            stuff(Mesh.WOOD, 0x3F5B55, 0.5f);
            box(l, 0.02f, v0, r, DOOR_HIGH - 0.03f, v1);
            for (int k = 0; k < 3; k++) {
                stuff(Mesh.WOOD, 0x4C6B64, 0.5f);
                box(l + 0.2f, 0.35f + k, v1, r - 0.2f, 1.15f + k, v1 + 0.03f);
            }
            stuff(Mesh.PLASTER, GILT, 0.3f);
            box(b - s * 0.11f - 0.03f, 1.38f, v1, b - s * 0.11f + 0.03f, 1.50f, v1 + 0.07f);
        }
    }

    // ---- its panes ----

    /** The glass in all its windows, where it is in the world. */
    static Mesh panes() {
        Mesh m = new Mesh();
        float[] at = new float[16];
        M4.place(at, lot.x, lot.floor, lot.z, lot.yaw, 0f, 0f);
        m.at = at;
        m.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
        for (float u : FRONTS) round(m, u, ROUND, SILL, SPRING, 0.12f, -1f);
        for (float u : BACKS) round(m, u, B_ROUND, B_SILL, B_SPRING, DEEP - 0.12f, 1f);
        for (float[] h : new float[][]{LOWS[0], LOWS[1], {3.1f, 4.9f, 0.9f, 3.2f}}) m.quad(h[1], h[2], ARCADE + 0.1f, h[0], h[2], ARCADE + 0.1f, h[0], h[3], ARCADE + 0.1f, h[1], h[3], ARCADE + 0.1f);
        m.at = null;
        return m.trim();
    }

    private static void round(Mesh m, float mid, float half, float foot, float spring, float z, float way) {
        if (way < 0f) m.quad(mid + half, foot, z, mid - half, foot, z, mid - half, spring, z, mid + half, spring, z); else m.quad(mid - half, foot, z, mid + half, foot, z, mid + half, spring, z, mid - half, spring, z);
        int c = m.corner(mid, spring, z, 0f, 0f, way, mid, spring), last = -1;
        for (int k = 0; k <= 14; k++) {
            float a = 3.14159f * k / 14f, x = mid + half * M4.cos(a), y = spring + half * M4.sin(a);
            int e = m.corner(x, y, z, 0f, 0f, way, x, y);
            if (k > 0) { if (way < 0f) m.tri(c, e, last); else m.tri(c, last, e); }
            last = e;
        }
    }
}
