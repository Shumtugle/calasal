package com.shumtugle.calasal;

/**
 * The concert hall from within: one room behind the five doors of its front. The stage is at one end
 * of it, so that the doors stand along its side; nine rows in two halves look that way, and behind
 * the last of them, in the middle, stands a chair that is not for people. On the back wall by the
 * stage is the board with the fuses. All of it is a piece by itself, laid where it is in the world:
 * its lamps go on and off one after another, from the stage to the back, and the rest of the town's do not.
 */
final class Odeon extends Rooms {
    static final float WIDE = 32f, DEEP = 24f, PORCH = 4.6f, WALL = 0.5f, HIGH = 9.4f;
    /** The room: from side to side, from the doors to the back. */
    static final float LEFT = WALL, RIGHT = WIDE - WALL, FRONTS = PORCH + WALL, END = DEEP - WALL;
    /** The doors in the front: the middle of each, half its breadth, where it begins to round. The one in the middle stands open. */
    static final float[] DOORS = {5.8f, 10.9f, 16f, 21.1f, 26.2f};
    static final float DOOR = 16f, HALF = 1.45f, SPRING = 4.2f;
    /** The stage: how far it comes, how high it is; the middle of the room, and of the aisle. */
    static final float STAGE = 8.0f, UP = 1.0f, MID = 14.3f;
    /** The rows: the first, from one to the next, how many; the seats of one, from the doors to the back. */
    static final float ROW = 12.2f, STEP = 1.42f;
    static final int ROWS = 9;
    static final float[] SEATS = {8.75f, 9.57f, 10.39f, 11.21f, 12.03f, 12.85f, 15.75f, 16.57f, 17.39f, 18.21f, 19.03f, 19.85f};
    static final float SEAT = 0.47f;
    /** The chair: where, how high its seat is. Where one comes up to it from; the instrument; she who plays it. */
    static final float CHAIR_U = 27.0f, CHAIR_SEAT = 0.62f, CHAIR_FROM = 25.4f, PIANO_U = 4.1f, PIANO_V = 14.0f, BENCH_V = 16.27f;
    /** The board on the back wall: its middle, how high that is, one of its pieces; where one stands before it; its handle. */
    static final float BOARD_U = 9.9f, BOARD_Y = 1.98f, CELL = 0.27f, BOARD_V = END - 0.20f, AT_BOARD = END - 1.5f, LEVER_Y = 0.98f;
    private static final float[][] OPEN = new float[5][], LAMPS = new float[11][];
    static {
        for (int i = 0; i < 5; i++) OPEN[i] = new float[]{FRONT, DOORS[i] - HALF, DOORS[i] + HALF, 0f, SPRING + HALF * 0.8f};
        for (int i = 0; i < 3; i++) LAMPS[i] = new float[]{13.2f + 6.2f * i, 6.9f, MID, 7.2f};
        for (int i = 0; i < 2; i++) LAMPS[3 + i] = new float[]{4.6f, 7.6f, 10.4f + 7.8f * i, 5.0f};
        for (int i = 0; i < 4; i++) LAMPS[5 + i] = new float[]{13.2f + 4.9f * i, 3.3f, END - 0.35f, 1.5f};
        LAMPS[9] = new float[]{RIGHT - 0.35f, 3.3f, 9.6f, 1.5f};
        LAMPS[10] = new float[]{RIGHT - 0.35f, 3.3f, 19.0f, 1.5f};
    }
    private static final int CREAM = 0xEBDCBB, WHITE = 0xF4EFE2, GILT = 0xC2A566, RED = 0x7C3436, VELVET = 0x8A3A3C, CURTAIN = 0x7E3034, WALNUT = 0x5E3F29, OAK = 0x9A6B3E, BLACK = 0x0E0E11, STEEL = 0x59636A;

    static Lot lot;

    private Odeon() { super(WIDE, DEEP, WALL, HIGH, OPEN, LAMPS); }

    private static final Odeon IT = new Odeon();

    // ---- where one is ----

    static float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    static float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    static boolean near(float x, float z, float by) { return lot != null && Math.abs(x - lot.mx) + Math.abs(z - lot.mz) < by; }

    /** Whether a place is in it, or in its doorway. */
    static boolean in(float x, float y, float z) {
        if (!near(x, z, 40f) || y < lot.floor - 0.5f || y > lot.floor + HIGH) return false;
        float u = inX(x, z), v = inZ(x, z);
        return u > 0.1f && u < WIDE - 0.1f && v < DEEP - 0.1f && v > (Math.abs(u - DOOR) < HALF ? PORCH - 0.3f : PORCH + 0.1f);
    }

    /** How far in out of the open a place in it is; how much of the day comes to it, into o. */
    static void light(float x, float y, float z, float[] o) {
        float u = inX(x, z), v = inZ(x, z), h = Math.max(0.8f, y - lot.floor), d = 0f;
        for (int k = 0; k < 4; k++) d += 0.25f * IT.day(u, h, v, k == 0 ? -1f : k == 1 ? 1f : 0f, 0.3f, k == 2 ? -1f : k == 3 ? 1f : 0f);
        o[0] = Noise.step(PORCH - 0.4f, PORCH + 1.2f, v);
        o[1] = Math.min(1f, d * 1.1f);
    }

    @Override
    float front(float[] o) { return PORCH; }

    // ---- what is solid of it: put down in the lot's own frame ----

    static void solid(float low, float top) {
        Solid.block(0f, 0f, WIDE, DEEP, low, 0f);
        Solid.block(0f, PORCH, LEFT, DEEP, low, top);
        Solid.block(RIGHT, PORCH, WIDE, DEEP, low, top);
        Solid.block(0f, END, WIDE, DEEP, low, top);
        // the front: shut doors are as good as a wall
        Solid.block(0f, PORCH, DOOR - HALF, FRONTS, -0.1f, top);
        Solid.block(DOOR + HALF, PORCH, WIDE, FRONTS, -0.1f, top);
        Solid.block(DOOR - HALF, PORCH, DOOR + HALF, FRONTS, SPRING + 0.5f, top);
        Solid.block(0f, PORCH, WIDE, DEEP, HIGH, top);
        // the stage, three steps up to it by the doors
        Solid.block(LEFT, FRONTS, STAGE, END, 0f, UP);
        for (int k = 0; k < 2; k++) Solid.block(STAGE, 5.6f, STAGE + 0.38f * (k + 1), 7.6f, 0f, UP * (2 - k) / 3f);
        Solid.block(LEFT, FRONTS, LEFT + 0.8f, END, UP, HIGH);
        Solid.block(STAGE - 0.6f, FRONTS, STAGE - 0.3f, FRONTS + 1.5f, UP, HIGH);
        Solid.block(STAGE - 0.6f, END - 1.5f, STAGE - 0.3f, END, UP, HIGH);
        // the rows, the chair, the instrument, the bench
        for (int s = 0; s < 2; s++) Solid.block(ROW - 0.45f, SEATS[s * 6] - 0.45f, ROW + STEP * (ROWS - 1) + 0.5f, SEATS[s * 6 + 5] + 0.45f, 0f, 1.25f);
        Solid.block(CHAIR_U - 0.75f, MID - 1.1f, CHAIR_U + 0.9f, MID + 1.1f, 0f, 1.95f);
        Solid.block(PIANO_U - 0.8f, PIANO_V - 1.5f, PIANO_U + 0.8f, PIANO_V + 1.9f, UP, UP + 1.05f);
        Solid.block(PIANO_U - 0.5f, BENCH_V - 0.3f, PIANO_U + 0.5f, BENCH_V + 0.3f, UP, UP + 1.3f);
        Solid.block(BOARD_U - 0.9f, END - 0.24f, BOARD_U + 0.9f, END, 0.45f, 2.95f);
        for (int s = -1; s <= 1; s += 2) Solid.block(Math.min(DOOR + s * HALF, DOOR + s * (HALF + 0.08f)), FRONTS, Math.max(DOOR + s * HALF, DOOR + s * (HALF + 0.08f)), FRONTS + 1.4f, 0f, SPRING);
    }

    // ---- what is seen of it ----

    /** All of it in one, where it is in the world. */
    static Mesh build() {
        Odeon h = new Odeon();
        h.m = new Mesh();
        h.m.at = placed();
        h.floors();
        h.walls();
        h.above();
        h.seats();
        h.stage();
        h.piano();
        h.chair();
        h.box();
        h.lamps();
        h.m.at = null;
        return h.m.trim();
    }

    /** From the frame things in here are laid in to the world. */
    private static float[] placed() {
        float[] a = new float[16], b = new float[16], o = new float[16];
        M4.place(a, lot.x, lot.floor, lot.z, lot.yaw, 0f, 0f);
        M4.place(b, 0f, -W, -F, 0f, 0f, 0f);
        M4.mul(o, a, b);
        return o;
    }

    private void floors() {
        // boards across the room
        int n = 24;
        for (int i = 0; i < n; i++) {
            float v0 = FRONTS + (END - FRONTS) * i / n, v1 = FRONTS + (END - FRONTS) * (i + 1) / n - 0.01f;
            stuff(Mesh.WOOD, Town.mix(0x9A6B3E, 0x7C5330, Noise.hash(i, 3, 61)), 0.30f);
            y(0.004f, true, STAGE, v0, RIGHT, v1, 1.0f);
        }
        stuff(Mesh.WOOD, 0x35241A, 0.9f);
        y(0.001f, true, STAGE, FRONTS, RIGHT, END, 3f);
        y(0.002f, true, DOOR - HALF, PORCH, DOOR + HALF, FRONTS, 0.7f);
        // red cloth where one walks
        cloth(STAGE + 1.5f, MID - 0.8f, CHAIR_U - 0.9f, MID + 0.8f);
        cloth(STAGE + 1.5f, 5.9f, 29.5f, 7.5f);
        cloth(DOOR - 0.9f, FRONTS, DOOR + 0.9f, 5.9f);
    }

    private void cloth(float u0, float v0, float u1, float v1) {
        stuff(Mesh.PLASTER, RED, 1f);
        y(0.012f, true, u0, v0, u1, v1, 0.9f);
        stuff(Mesh.PLASTER, 0xC39A4C, 0.8f);
        if (u1 - u0 > v1 - v0) { y(0.015f, true, u0, v0 + 0.08f, u1, v0 + 0.14f, 0.9f); y(0.015f, true, u0, v1 - 0.14f, u1, v1 - 0.08f, 0.9f); }
    }

    private void walls() {
        float[][] gaps = new float[5][];
        for (int i = 0; i < 5; i++) gaps[i] = new float[]{DOORS[i] - HALF, DOORS[i] + HALF, 0f, 1.4f};
        // wood to the breast, over it plaster; the front with its doors
        rounds(FRONTS, 1, LEFT, RIGHT, 0f, HIGH, DOORS, HALF, 0f, SPRING, FRONTS - 0.01f, CREAM);
        for (int i = 0; i <= 5; i++) {
            float a = i == 0 ? LEFT : DOORS[i - 1] + HALF + 0.18f, b = i == 5 ? RIGHT : DOORS[i] - HALF - 0.18f;
            panelled(true, FRONTS, 1, a, b);
        }
        stuff(Mesh.PLASTER, CREAM, 0.9f);
        z(END, -1, LEFT, RIGHT, 1.4f, HIGH);
        x(RIGHT, -1, FRONTS, END, 1.4f, HIGH);
        panelled(true, END, -1, STAGE, RIGHT);
        panelled(false, RIGHT, -1, FRONTS, END);
        // flat pillars, a gilt line under the ceiling
        for (float u : new float[]{8.35f, 13.45f, 18.55f, 23.65f, 28.9f}) for (int s = 0; s < 2; s++) {
            float v = s == 0 ? FRONTS : END - 0.12f;
            stuff(Mesh.PLASTER, WHITE, 0.7f);
            box(u - 0.28f, 1.4f, v, u + 0.28f, HIGH - 0.6f, v + 0.12f);
            stuff(Mesh.PLASTER, GILT, 0.4f);
            box(u - 0.34f, HIGH - 0.85f, v - (s == 0 ? 0f : 0.05f), u + 0.34f, HIGH - 0.6f, v + 0.12f + (s == 0 ? 0.05f : 0f));
        }
        // the open door's two leaves, back against the sides of their way in
        for (int s = -1; s <= 1; s += 2) {
            float a = DOOR + s * HALF, l = Math.min(a, a + s * 0.07f), r = Math.max(a, a + s * 0.07f);
            stuff(Mesh.WOOD, 0xD9CDB4, 0.5f);
            box(l, 0.02f, FRONTS + 0.02f, r, 0.95f, FRONTS + 1.38f);
            box(l, SPRING - 0.16f, FRONTS + 0.02f, r, SPRING, FRONTS + 1.38f);
            for (int k = 0; k < 3; k++) box(l, 0.95f, FRONTS + 0.02f + 0.64f * k, r, SPRING - 0.16f, FRONTS + 0.10f + 0.64f * k);
            for (int k = 1; k < 3; k++) box(l, 0.95f + 1.03f * k, FRONTS + 0.02f, r, 1.0f + 1.03f * k, FRONTS + 1.38f);
            stuff(Mesh.PLASTER, GILT, 0.3f);
            box(a - 0.10f, 1.3f, FRONTS + 1.18f, a + 0.10f, 1.5f, FRONTS + 1.22f);
        }
    }

    /** Wood along the foot of a wall, in fields, a rail over it. */
    private void panelled(boolean alongU, float at, int way, float a, float b) {
        if (b - a < 0.1f) return;
        stuff(Mesh.WOOD, WALNUT, 0.45f);
        if (alongU) z(at + way * 0.02f, way, a, b, 0f, 1.36f); else x(at + way * 0.02f, way, a, b, 0f, 1.36f);
        float d0 = Math.min(at, at + way * 0.07f), d1 = Math.max(at, at + way * 0.07f);
        stuff(Mesh.WOOD, 0x75502F, 0.4f);
        if (alongU) { box(a, 1.32f, d0, b, 1.42f, d1); box(a, 0f, d0, b, 0.20f, d1); } else { box(d0, 1.32f, a, d1, 1.42f, b); box(d0, 0f, a, d1, 0.20f, b); }
        int n = Math.max(1, Math.round((b - a) / 1.3f));
        float e0 = Math.min(at, at + way * 0.045f), e1 = Math.max(at, at + way * 0.045f);
        for (int i = 0; i <= n; i++) {
            float c = a + (b - a) * i / n, l = Math.max(a, c - 0.07f), r = Math.min(b, c + 0.07f);
            if (alongU) box(l, 0.20f, e0, r, 1.32f, e1); else box(e0, 0.20f, l, e1, 1.32f, r);
        }
    }

    private void above() {
        stuff(Mesh.PLASTER, 0xE9DDBE, 0.9f);
        y(HIGH, false, LEFT, FRONTS, RIGHT, END, 1.1f);
        stuff(Mesh.PLASTER, WHITE, 0.8f);
        for (float u : new float[]{10.1f, 16.3f, 22.5f, 28.7f}) box(u - 0.25f, HIGH - 0.45f, FRONTS, u + 0.25f, HIGH, END);
        for (float v : new float[]{FRONTS, 9.6f, 18.6f, END - 0.4f}) box(STAGE, HIGH - 0.38f, v, RIGHT, HIGH, v + 0.4f);
        stuff(Mesh.PLASTER, GILT, 0.4f);
        box(STAGE, HIGH - 0.52f, FRONTS, RIGHT, HIGH - 0.45f, FRONTS + 0.46f);
        box(STAGE, HIGH - 0.52f, END - 0.46f, RIGHT, HIGH - 0.45f, END);
    }

    private void seats() {
        for (int r = 0; r < ROWS; r++) for (int s = 0; s < SEATS.length; s++) {
            float u = ROW + STEP * r, v = SEATS[s];
            // the seat, the back toward the chair behind, a gilt number on that
            stuff(Mesh.PLASTER, VELVET, 1f);
            one(u - 0.27f, SEAT - 0.13f, v - 0.34f, u + 0.20f, SEAT, v + 0.34f);
            one(u + 0.17f, SEAT - 0.02f, v - 0.35f, u + 0.27f, 1.00f, v + 0.35f);
            stuff(Mesh.WOOD, WALNUT, 0.4f);
            one(u + 0.27f, SEAT - 0.08f, v - 0.37f, u + 0.31f, 1.05f, v + 0.37f);
            stuff(Mesh.PLASTER, GILT, 0.4f);
            one(u + 0.31f, 0.86f, v - 0.05f, u + 0.315f, 0.94f, v + 0.05f);
            // the arm between it and the next, its foot of iron
            for (int e = 0; e < 2; e++) {
                if (e == 1 && s % 6 != 5) continue;
                float a = v + (e == 0 ? -0.41f : 0.41f);
                stuff(Mesh.WOOD, 0x75502F, 0.35f);
                one(u - 0.26f, 0.66f, a - 0.035f, u + 0.28f, 0.71f, a + 0.035f);
                stuff(Mesh.PLASTER, 0x23201F, 0.5f);
                one(u - 0.12f, 0f, a - 0.025f, u + 0.24f, 0.66f, a + 0.025f);
            }
        }
    }

    /** A small box lit as its middle is: there are very many of them. */
    private void one(float x0, float y0, float z0, float x1, float y1, float z1) {
        float x = (x0 + x1) * 0.5f, y = (y0 + y1) * 0.5f, z = (z0 + z1) * 0.5f, g = glow(x, y1, z, 0f, 1f, 0f), d = day(x, y1, z, 0f, 1f, 0f);
        float e = glow(x1, y, z, 1f, 0f, 0f), f = glow(x0, y, z, -1f, 0f, 0f), side = (e + f) * 0.35f, ds = d * 0.6f;
        float a = F + z0, b = F + z1, lo = W + y0, hi = W + y1;
        m.open = g; m.day = d;
        m.quad(x0, hi, b, x1, hi, b, x1, hi, a, x0, hi, a);
        m.open = e; m.day = ds;
        m.quad(x1, lo, b, x1, lo, a, x1, hi, a, x1, hi, b);
        m.open = f;
        m.quad(x0, lo, a, x0, lo, b, x0, hi, b, x0, hi, a);
        m.open = side; m.day = d;
        m.quad(x1, lo, a, x0, lo, a, x0, hi, a, x1, hi, a);
        m.day = ds * 0.5f;
        m.quad(x0, lo, b, x1, lo, b, x1, hi, b, x0, hi, b);
        m.open = 1f; m.day = 0f;
    }

    private void stage() {
        int n = 20;
        for (int i = 0; i < n; i++) {
            float v0 = FRONTS + (END - FRONTS) * i / n, v1 = FRONTS + (END - FRONTS) * (i + 1) / n - 0.01f;
            stuff(Mesh.WOOD, Town.mix(0xB98A58, 0x9C7044, Noise.hash(i, 5, 62)), 0.22f);
            y(UP, true, LEFT, v0, STAGE + 0.08f, v1, 0.9f);
        }
        stuff(Mesh.WOOD, WALNUT, 0.45f);
        x(STAGE, 1, FRONTS, END, 0f, UP - 0.08f);
        stuff(Mesh.PLASTER, GILT, 0.4f);
        box(STAGE, UP - 0.10f, FRONTS, STAGE + 0.08f, UP - 0.005f, END);
        for (float v = FRONTS + 0.9f; v < END - 0.5f; v += 1.84f) if (v > 7.7f) box(STAGE, 0.18f, v, STAGE + 0.02f, 0.78f, v + 0.05f);
        for (int k = 0; k < 2; k++) {
            stuff(Mesh.WOOD, OAK, 0.4f);
            box(STAGE + 0.38f * k, 0f, 5.6f, STAGE + 0.38f * (k + 1), UP * (2 - k) / 3f, 7.6f);
        }
        // the cloth behind it, in folds; two more beside it, drawn back; a short one across
        folds(LEFT + 0.30f, FRONTS, END, UP, HIGH, 0.30f, 0.17f, 0);
        folds(STAGE - 0.55f, FRONTS, FRONTS + 1.5f, UP, HIGH - 1.3f, 0.21f, 0.13f, 7);
        folds(STAGE - 0.55f, END - 1.5f, END, UP, HIGH - 1.3f, 0.21f, 0.13f, 9);
        folds(STAGE - 0.35f, FRONTS, END, HIGH - 1.5f, HIGH, 0.33f, 0.10f, 5);
        stuff(Mesh.PLASTER, GILT, 0.5f);
        box(STAGE - 0.30f, HIGH - 1.60f, FRONTS, STAGE - 0.20f, HIGH - 1.46f, END);
    }

    /** Cloth hung across the room at u, its folds so broad, so deep: round ones, no two alike. */
    private void folds(float u, float v0, float v1, float y0, float y1, float broad, float deep, int seed) {
        int n = Math.max(1, Math.round((v1 - v0) / broad)) * 6, k = Math.max(1, Math.round((y1 - y0) / 1.3f)), first = m.verts;
        stuff(Mesh.PLASTER, CURTAIN, 1f);
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float y = y0 + (y1 - y0) * j / k, a = 6.28318f * i / 6f, h = deep * (0.7f + 0.6f * Noise.hash((i + 1) / 6, seed, 63)), q = 0.5f + 0.5f * M4.sin(a);
            float slope = 0.5f * h * M4.cos(a) * 6.28318f / broad, l = (float) Math.sqrt(1f + slope * slope), nx = 1f / l, nz = -slope / l, v = v0 + (v1 - v0) * i / n;
            // down in a fold it is darker
            m.open = glow(u + h * q, y, v, nx, 0f, nz) * (0.45f + 0.55f * q);
            m.day = day(u + h * q, y, v, nx, 0f, nz) * (0.45f + 0.55f * q);
            m.corner(u + h * q, W + y, F + v, nx, 0f, nz, v, y);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int q = first + j * (n + 1) + i;
            m.tri(q, q + n + 2, q + 1);
            m.tri(q, q + n + 1, q + n + 2);
        }
        m.open = 1f;
        m.day = 0f;
    }

    // the instrument seen from over it: its keys toward the back of the room, its long side to the stage's depth
    private static final float[][] GRAND = {{-0.76f, 1.55f}, {-0.76f, -0.95f}, {-0.70f, -1.22f}, {-0.52f, -1.38f}, {-0.28f, -1.34f}, {-0.10f, -1.12f}, {0.04f, -0.72f}, {0.22f, -0.30f}, {0.46f, 0.02f}, {0.66f, 0.32f}, {0.76f, 0.72f}, {0.76f, 1.55f}};

    private void piano() {
        float y0 = UP + 0.68f, y1 = UP + 0.98f, a = PIANO_U, b = PIANO_V;
        // its body, its own inside under the lid: gold and strings
        for (int i = 0; i < GRAND.length; i++) {
            float[] p = GRAND[i], q = GRAND[(i + 1) % GRAND.length];
            stuff(Mesh.PLASTER, BLACK, 0.10f);
            face(a + p[0], y0, b + p[1], q[0] - p[0], 0f, q[1] - p[1], 0f, y1 - y0, 0f, 0.5f);
        }
        flat(GRAND, y1 - 0.10f, 0xA8803A, 0.35f, 0f);
        flat(GRAND, y0, BLACK, 0.3f, 0f);
        for (int k = 0; k < 15; k++) {
            float u = -0.62f + 0.085f * k, end = k < 6 ? -1.15f : -1.15f + 0.155f * (k - 5);
            stuff(Mesh.PLASTER, 0xE8D9A8, 0.25f);
            box(a + u, y1 - 0.095f, b + end, a + u + 0.008f, y1 - 0.085f, b + 1.0f);
        }
        // the lid: held up, its hinge on the far side from the rows
        flat(GRAND, y1 + 0.02f, BLACK, 0.07f, 0.66f);
        rod(a + 0.52f, y1 - 0.05f, b + 0.35f, 0.014f, a + 0.16f, y1 + 0.66f, b + 0.30f, 0.014f);
        // where the keys are
        stuff(Mesh.PLASTER, BLACK, 0.10f);
        box(a - 0.76f, y0, b + 1.55f, a + 0.76f, y0 + 0.07f, b + 1.86f);
        box(a - 0.76f, y0, b + 1.50f, a - 0.66f, y1 - 0.06f, b + 1.86f);
        box(a + 0.66f, y0, b + 1.50f, a + 0.76f, y1 - 0.06f, b + 1.86f);
        stuff(Mesh.PLASTER, 0xF3EEE2, 0.25f);
        box(a - 0.65f, y0 + 0.07f, b + 1.56f, a + 0.65f, y0 + 0.095f, b + 1.78f);
        for (int k = 0; k < 51; k++) {
            float u = a + 0.65f - 1.30f * (k + 1) / 52f;
            stuff(Mesh.PLASTER, 0x8E887C, 0.5f);
            box(u - 0.001f, y0 + 0.096f, b + 1.56f, u + 0.001f, y0 + 0.097f, b + 1.78f);
            if (k % 7 == 2 || k % 7 == 6) continue;
            stuff(Mesh.PLASTER, BLACK, 0.3f);
            box(u - 0.007f, y0 + 0.095f, b + 1.56f, u + 0.007f, y0 + 0.108f, b + 1.69f);
        }
        // the stand for the notes, and some
        stuff(Mesh.PLASTER, BLACK, 0.15f);
        face(a + 0.36f, y1 + 0.02f, b + 1.38f, -0.72f, 0f, 0f, 0f, 0.27f, -0.10f, 0.5f);
        stuff(Mesh.PLASTER, 0xF4EEDC, 0.9f);
        for (int s = 0; s < 2; s++) face(a + 0.23f - 0.235f * s, y1 + 0.03f, b + 1.385f, -0.225f, 0f, 0f, 0f, 0.29f, -0.105f, 0.5f);
        // three legs on wheels, the pedals
        for (float[] p : new float[][]{{-0.62f, 1.30f}, {0.62f, 1.30f}, {-0.40f, -1.05f}}) {
            stuff(Mesh.PLASTER, BLACK, 0.12f);
            lathe(a + p[0], b + p[1], new float[]{0.045f, UP + 0.06f, 0.05f, UP + 0.20f, 0.085f, UP + 0.52f, 0.095f, UP + 0.68f}, 10);
            stuff(Mesh.PLASTER, GILT, 0.3f);
            lathe(a + p[0], b + p[1], new float[]{0.03f, UP, 0.045f, UP + 0.03f, 0.03f, UP + 0.06f}, 8);
        }
        rod(a - 0.10f, UP + 0.68f, b + 1.35f, 0.014f, a - 0.10f, UP + 0.14f, b + 1.42f, 0.014f);
        rod(a + 0.10f, UP + 0.68f, b + 1.35f, 0.014f, a + 0.10f, UP + 0.14f, b + 1.42f, 0.014f);
        stuff(Mesh.PLASTER, BLACK, 0.12f);
        box(a - 0.16f, UP + 0.07f, b + 1.38f, a + 0.16f, UP + 0.16f, b + 1.48f);
        // the bench
        stuff(Mesh.PLASTER, 0x1B1517, 0.8f);
        box(a - 0.40f, UP + 0.42f, BENCH_V - 0.18f, a + 0.40f, UP + 0.50f, BENCH_V + 0.18f);
        stuff(Mesh.PLASTER, BLACK, 0.15f);
        for (int s = 0; s < 4; s++) { float u = a + (s % 2 == 0 ? -0.36f : 0.32f), v = BENCH_V + (s < 2 ? -0.16f : 0.12f); box(u, UP, v, u + 0.04f, UP + 0.42f, v + 0.04f); }
    }

    /** A flat of such an outline, seen from both sides; raised about its hinge by so much. */
    private void flat(float[][] p, float y, int color, float rough, float up) {
        float c = M4.cos(up), s = M4.sin(up);
        for (int side = 0; side < 2; side++) {
            float w = side == 0 ? 1f : -1f, nx = -s * w, ny = c * w, g = y + 0.25f;
            stuff(Mesh.PLASTER, color, rough);
            int first = m.verts;
            for (float[] q : p) {
                float d = q[0] + 0.76f, u = PIANO_U - 0.76f + d * c, h = y + d * s + side * -0.02f;
                m.open = glow(u, h + 0.05f * ny, PIANO_V + q[1], nx, ny, 0f);
                m.day = day(u, h + 0.05f * ny, PIANO_V + q[1], nx, ny, 0f);
                m.corner(u, W + h, F + PIANO_V + q[1], nx, ny, 0f, u, q[1]);
            }
            // about the corner from which all the others are seen
            int hub = 0;
            for (int i = 1; i + 1 < p.length; i++) { int k = first + i, l = first + i + 1; if (side == 0) m.tri(first + hub, l, k); else m.tri(first + hub, k, l); }
        }
        m.open = 1f;
        m.day = 0f;
    }

    private void chair() {
        // for one who weighs a ton: a frame of thick oak, a cushion, a high back, gilt on the arms
        float u = CHAIR_U, s = CHAIR_SEAT;
        stuff(Mesh.WOOD, WALNUT, 0.4f);
        box(u - 0.62f, 0f, MID - 1.02f, u + 0.66f, s + 0.34f, MID - 0.80f);
        box(u - 0.62f, 0f, MID + 0.80f, u + 0.66f, s + 0.34f, MID + 1.02f);
        box(u - 0.58f, 0.10f, MID - 0.80f, u + 0.60f, s - 0.14f, MID + 0.80f);
        box(u + 0.58f, 0f, MID - 1.02f, u + 0.80f, s + 1.25f, MID + 1.02f);
        stuff(Mesh.PLASTER, VELVET, 1f);
        soft(u - 0.02f, s - 0.05f, MID, 0.62f, 0.12f, 0.80f, 6f, 12);
        soft(u + 0.50f, s + 0.62f, MID, 0.13f, 0.56f, 0.86f, 6f, 12);
        stuff(Mesh.PLASTER, GILT, 0.35f);
        box(u - 0.66f, s + 0.34f, MID - 1.06f, u + 0.66f, s + 0.40f, MID - 0.76f);
        box(u - 0.66f, s + 0.34f, MID + 0.76f, u + 0.66f, s + 0.40f, MID + 1.06f);
        box(u + 0.54f, s + 1.25f, MID - 1.06f, u + 0.84f, s + 1.33f, MID + 1.06f);
    }

    /** The steel box of the board; its door stands open to the side. What is in it moves, and is drawn apart. */
    private void box() {
        float a = BOARD_U, h = 0.84f, y0 = 0.56f, y1 = 2.86f, v = END - 0.22f;
        stuff(Mesh.PLASTER, STEEL, 0.5f);
        box(a - h, y0, v, a - h + 0.05f, y1, END);
        box(a + h - 0.05f, y0, v, a + h, y1, END);
        box(a - h, y0, v, a + h, y0 + 0.05f, END);
        box(a - h, y1 - 0.05f, v, a + h, y1, END);
        stuff(Mesh.PLASTER, 0x2A3034, 0.8f);
        z(END - 0.16f, -1, a - h, a + h, y0, y1);
        // the door, on the side away from the stage, a little drawn to
        stuff(Mesh.PLASTER, STEEL, 0.5f);
        face(a + h, y0, v, 0.62f, 0f, -1.45f, 0f, y1 - y0, 0f, 0.8f);
        // the pipe the wires come by
        rod(a, y1, END - 0.12f, 0.05f, a, HIGH - 0.4f, END - 0.12f, 0.05f);
    }

    private void rod(float... p) {
        for (int i = 0; i < p.length; i += 4) { p[i + 1] += W; p[i + 2] += F; }
        stuff(Mesh.PLASTER, GILT, 0.35f);
        m.open = 0.55f;
        m.day = 0.05f;
        m.pipe(p, 6);
        m.open = 1f;
        m.day = 0f;
    }

    private void bulb(float u, float y, float v, float r) {
        m.of(Mesh.PLASTER, 0xFFF1DC, 0.3f, Mesh.BULB);
        m.lathe(u, F + v, new float[]{0f, W + y - r, r * 0.4f, W + y - r * 0.92f, r * 0.75f, W + y - r * 0.66f, r * 0.96f, W + y - r * 0.28f, r, W + y, r * 0.92f, W + y + r * 0.4f, r * 0.7f, W + y + r * 0.7f, 0f, W + y + r}, r > 0.15f ? 14 : 8);
    }

    private void lamps() {
        for (int i = 0; i < 3; i++) {
            float u = LAMPS[i][0], y = LAMPS[i][1];
            rod(u, y - 0.5f, MID, 0.05f, u, HIGH - 0.3f, MID, 0.03f);
            for (int ring = 0; ring < 2; ring++) {
                float r = ring == 0 ? 1.5f : 0.85f, at = y - 0.2f + 0.62f * ring;
                int n = ring == 0 ? 12 : 7;
                float[] round = new float[25 * 4];
                for (int k = 0; k <= 24; k++) { round[k * 4] = u + r * M4.cos(0.2618f * k); round[k * 4 + 1] = at; round[k * 4 + 2] = MID + r * M4.sin(0.2618f * k); round[k * 4 + 3] = 0.03f; }
                rod(round);
                for (int k = 0; k < n; k++) {
                    float a = 6.2832f * k / n, c = M4.cos(a), s = M4.sin(a);
                    if (k % 3 == 0) rod(u, at - 0.1f, MID, 0.018f, u + r * 0.5f * c, at - 0.22f, MID + r * 0.5f * s, 0.018f, u + r * c, at, MID + r * s, 0.022f);
                    bulb(u + r * c, at + 0.15f, MID + r * s, 0.10f);
                }
            }
        }
        for (int i = 3; i < 5; i++) for (int k = -1; k <= 1; k++) {
            // over the stage: three in a hood, behind the short cloth
            stuff(Mesh.PLASTER, 0x23201F, 0.5f);
            box(LAMPS[i][0] - 0.2f, LAMPS[i][1] + 0.16f, LAMPS[i][2] + k * 0.55f - 0.2f, LAMPS[i][0] + 0.2f, LAMPS[i][1] + 0.5f, LAMPS[i][2] + k * 0.55f + 0.2f);
            bulb(LAMPS[i][0], LAMPS[i][1] + 0.1f, LAMPS[i][2] + k * 0.55f, 0.13f);
        }
        for (int i = 5; i < LAMPS.length; i++) {
            float[] l = LAMPS[i];
            float bu = i > 8 ? RIGHT : l[0], bv = i > 8 ? l[2] : END;
            rod(bu, l[1] - 0.25f, bv, 0.03f, l[0], l[1] - 0.25f, l[2], 0.025f, l[0], l[1] - 0.10f, l[2], 0.045f);
            bulb(l[0], l[1], l[2], 0.13f);
        }
    }

    /** The glass in the four doors that are shut, where it is in the world. */
    static Mesh panes() {
        Mesh m = new Mesh();
        float[] at = new float[16];
        M4.place(at, lot.x, lot.floor, lot.z, lot.yaw, 0f, 0f);
        m.at = at;
        m.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
        for (float u : DOORS) if (u != DOOR) Council.round(m, u, HALF, 0.9f, SPRING, PORCH + 0.25f, -1f);
        Council.round(m, DOOR, HALF, SPRING, SPRING, PORCH + 0.25f, -1f);
        m.at = null;
        return m.trim();
    }

    // ---- what moves in the board: each piece in its own frame, right, up, out to whoever looks ----

    /** A piece of wire on its plate; its plate apart. Dead it is copper, alive it burns. */
    static Mesh piece(int kind, boolean live) {
        Mesh m = new Mesh();
        if (live) m.of(Mesh.PLASTER, 0xFFC257, 0.3f, Mesh.BULB); else m.of(Mesh.PLASTER, 0xA8623A, 0.38f, Mesh.PAINT);
        float h = CELL * 0.5f - 0.004f, r = 0.022f, z = 0.022f;
        float[][] arms = {{0f, h}, {h, 0f}, {0f, -h}, {-h, 0f}};
        int[] has = kind == Panel.END ? new int[]{0} : kind == Panel.STRAIGHT ? new int[]{0, 2} : kind == Panel.CORNER ? new int[]{0, 1} : new int[]{0, 1, 3};
        for (int k : has) m.pipe(new float[]{0f, 0f, z, r, arms[k][0], arms[k][1], z, r}, 8);
        m.stone(0f, 0f, z, kind == Panel.END ? 0.046f : 0.030f, kind == Panel.END ? 0.046f : 0.030f, 0.026f, 2f, 0f, 1, 8);
        return m.trim();
    }

    static Mesh plate() {
        Mesh m = new Mesh();
        float h = CELL * 0.5f - 0.007f;
        m.of(Mesh.PLASTER, 0x39424A, 0.55f, Mesh.PAINT);
        m.box(-h, -h, -0.02f, h, h, 0f);
        m.of(Mesh.PLASTER, 0x23282C, 0.5f, Mesh.DULL);
        for (int k = 0; k < 4; k++) m.stone((k % 2 == 0 ? -1f : 1f) * h * 0.80f, (k < 2 ? -1f : 1f) * h * 0.80f, 0f, 0.008f, 0.008f, 0.005f, 2f, 0f, 1, 5);
        return m.trim();
    }

    /** One of the three lamps, out or burning; the feed in the middle; the handle, its foot at nought. */
    static Mesh lamp(boolean live) {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, live ? 0xFFF0C8 : 0x77786E, 0.12f, live ? Mesh.BULB : Mesh.PAINT);
        m.stone(0f, 0f, 0.055f, 0.062f, 0.062f, 0.05f, 2f, 0f, 1, 12);
        return m.trim();
    }

    static Mesh feed() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xCFC8B6, 0.30f, Mesh.PAINT);
        m.stone(0f, 0f, 0.03f, 0.082f, 0.082f, 0.045f, 5f, 0f, 1, 12);
        // the flash on it
        m.of(Mesh.PLASTER, 0xB02A18, 0.5f, Mesh.PAINT);
        float z = 0.077f;
        m.quad(0.030f, 0.055f, z, -0.030f, -0.010f, z, 0.004f, -0.010f, z, 0.052f, 0.055f, z);
        m.quad(-0.030f, -0.055f, z, -0.006f, -0.055f, z, 0.034f, 0.010f, z, -0.004f, 0.010f, z);
        return m.trim();
    }

    static Mesh lever() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0x9AA3A8, 0.30f, Mesh.PAINT);
        m.pipe(new float[]{-0.10f, 0f, 0.03f, 0.016f, -0.10f, 0.22f, 0.05f, 0.014f}, 8);
        m.pipe(new float[]{0.10f, 0f, 0.03f, 0.016f, 0.10f, 0.22f, 0.05f, 0.014f}, 8);
        m.of(Mesh.PLASTER, 0xA81F14, 0.30f, Mesh.PAINT);
        m.pipe(new float[]{-0.17f, 0.23f, 0.055f, 0.030f, 0.17f, 0.23f, 0.055f, 0.030f}, 12);
        m.stone(-0.17f, 0.23f, 0.055f, 0.02f, 0.03f, 0.03f, 2f, 0f, 1, 8);
        m.stone(0.17f, 0.23f, 0.055f, 0.02f, 0.03f, 0.03f, 2f, 0f, 1, 8);
        return m.trim();
    }

    /** What stays on the shelf from that evening: a fuse of white clay, burnt black at one end. */
    static Mesh fuse() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xEFE9DB, 0.25f, Mesh.DULL);
        m.lathe(0f, 0f, new float[]{0f, 0.04f, 0.055f, 0.04f, 0.055f, 0.10f, 0.046f, 0.12f, 0.046f, 0.22f, 0.055f, 0.24f, 0.055f, 0.28f, 0f, 0.28f}, 14);
        m.of(Mesh.PLASTER, 0x1B1715, 0.9f, Mesh.DULL);
        m.lathe(0f, 0f, new float[]{0.047f, 0.155f, 0.0475f, 0.21f, 0.047f, 0.222f}, 14);
        m.of(Mesh.PLASTER, 0xB08A3C, 0.35f, Mesh.METAL);
        m.lathe(0f, 0f, new float[]{0f, 0f, 0.030f, 0f, 0.030f, 0.04f, 0f, 0.041f}, 12);
        m.lathe(0f, 0f, new float[]{0f, 0.28f, 0.030f, 0.28f, 0.030f, 0.32f, 0f, 0.321f}, 12);
        return m.trim();
    }

    // ---- who is there ----

    /** Whether there is somebody in a seat: about three of five, and the same ones all evening. */
    static boolean taken(int i) { return Noise.hash(i, 11, 77) < 0.58f; }

    static final int MANY = ROWS * 12;

    /** Where the i-th of them sits, into m: the feet to the stage. */
    static void place(int i, float time, float[] m) {
        float u = ROW + STEP * (i / 12) - 0.03f, v = SEATS[i % 12], r = Noise.hash(i, 3, 41);
        M4.place(m, lot.wx(u, v), lot.floor + SEAT, lot.wz(u, v), lot.yaw - 1.5708f + 0.10f * (r - 0.5f) + 0.05f * M4.sin(time * 0.31f + 20f * r), 0.03f * M4.sin(time * 0.6f + 9f * r), 0.03f * M4.sin(time * 0.37f + 14f * r));
    }

    static int look(int i) { return (int) (Noise.hash(i, 7, 79) * LOOKS.length) % LOOKS.length; }

    /** For an evening out. */
    static final Folk.Look[] LOOKS = {
            new Folk.Look(0.97f, 0.98f, 0f, 0.96f).face(0xE0B090, 0x4A2A1C, Folk.BUN, 0.97f, 0.4f, 1.0f).coat(0x2E5E78, 0.60f, 0f, false).legs(0xEDE6D4, 0x2B2D33, 1.0f, false, 0x1E1818, 0.13f),
            new Folk.Look(1.03f, 1.06f, 0.3f, 1.04f).face(0xC08A66, 0x8E8A86, Folk.SHORT, 1.05f, 0.8f, 1.2f).coat(0x23252C, 0.84f, 0.45f, false).legs(0xF0EAE0, 0x23252C, 1.05f, false, 0x1A1614, 0.13f),
            new Folk.Look(0.94f, 0.95f, 0f, 0.94f).face(0xD9AE92, 0x2A1C16, Folk.BOB, 0.97f, 0.2f, 0.95f).coat(0xB8862E, 0.58f, 0f, false).legs(0xEDE6D4, 0x2B2D33, 1.0f, false, 0x3E2A22, 0.13f),
            new Folk.Look(1.02f, 1.10f, 0.5f, 1.08f).face(0x5A3A2A, 0x16110F, Folk.SHAVED, 1.06f, 0.4f, 1.2f).coat(0x4A3A56, 0.84f, 0.40f, false).legs(0xE9DFC6, 0x2A2730, 1.05f, false, 0x1A1614, 0.13f),
            new Folk.Look(0.95f, 1.00f, 0.3f, 1.05f).face(0xE6BC9E, 0xB8B2AA, Folk.BUN, 1.03f, 0.9f, 1.1f).coat(0x6E3A5A, 0.56f, 0f, false).legs(0x38383A, 0x2B2D33, 1.0f, false, 0x2A2022, 0.13f),
            new Folk.Look(1.00f, 1.02f, 0.1f, 1.0f).face(0x9A6444, 0x1E1412, Folk.CURLY, 0.98f, 0.3f, 1.05f).coat(0x35614E, 0.84f, 0.35f, false).legs(0xF0EAE0, 0x2F3030, 1.05f, false, 0x241C18, 0.13f),
            new Folk.Look(0.98f, 1.04f, 0.6f, 1.06f).face(0xCF9A78, 0x5A4434, Folk.SHORT, 1.10f, 0.6f, 1.25f).coat(0x6B4630, 0.82f, 0.50f, false).legs(0xE9DFC6, 0x3A332C, 1.06f, false, 0x2A211B, 0.13f).beard()};
    /** She who plays: a gown the colour of old gold, down to the boards. */
    static final Folk.Look PLAYS = new Folk.Look(0.97f, 0.94f, 0f, 0.92f).face(0xE3B592, 0x1B1214, Folk.BUN, 0.95f, 0.35f, 1.0f).coat(0x8C6A2C, 0.42f, 0f, false).legs(0x8C6A2C, 0x7A5B26, 1.5f, false, 0x1A1414, 0.12f);

    private static final float[] LAP_L = {-0.10f, 0.12f, -0.30f}, LAP_R = {0.08f, 0.13f, -0.31f};

    /** One who looks so, sitting still with its hands in its lap, the seat at the origin; the same from afar. */
    static Mesh[] sits(Folk f, Moves v) {
        Mesh a = posed(f, v, 0.02f, 0f, LAP_L, LAP_R);
        return new Mesh[]{a.coarse(0.020f), a.coarse(0.062f)};
    }

    /** She on the bench: waiting; the hands up; the hands on their way down to the keys. */
    static Mesh[] plays(Moves v) {
        Folk f = new Folk(v, Folk.TOWN, PLAYS);
        return new Mesh[]{posed(f, v, 0.02f, 0.10f, LAP_L, LAP_R), posed(f, v, 0.10f, -0.06f, new float[]{-0.24f, 0.44f, -0.46f}, new float[]{0.24f, 0.46f, -0.46f}), posed(f, v, 0.16f, 0.12f, new float[]{-0.22f, 0.25f, -0.52f}, new float[]{0.22f, 0.25f, -0.52f})};
    }

    private static Mesh posed(Folk f, Moves v, float lean, float nod, float[] left, float[] right) {
        Folk a = new Folk(f);
        Poses.sit(v, lean, 1.45f, 1.42f, 0f, nod, left, right, a.q, a.p);
        a.set(0f, 0.10f, 0f, 0f);
        a.cloth.lay(a.put);
        return f.cloth.mesh.as(a.cloth.now);
    }
}
