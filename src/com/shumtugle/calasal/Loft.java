package com.shumtugle.calasal;

import java.util.Random;

/**
 * Freedie's own house: the top of a tall one where the boulevard begins. A lift comes up to a
 * terrace over the roofs, and there, behind much glass, are five rooms: a hall with a sofa and a
 * hearth, a kitchen beyond it, a bedroom, a bath with a mirror, and one nobody has found a use for
 * yet. On its roof a ring is painted. The door is at the terrace's side by the lift; all places are
 * in the frame of the wall it is in: along that wall, toward the boulevard; up from the terrace; in.
 */
final class Loft extends Rooms {
    /** The house it is on: how broad, how deep, how many storeys; which bay is the way in. */
    static final float BASE_WIDE = 23f, BASE_DEEP = 16f, SLAB = 0.14f;
    static final int STOREYS = 7, BAY = 1;
    /** Where on that house's roof it begins: along its front, in from the street. */
    static final float AT_U = 7.2f, FRONT_AT = 3.4f;
    static final float WIDE = BASE_DEEP - FRONT_AT, DEEP = BASE_WIDE - AT_U, WALL = 0.32f, HIGH = 4.3f, TOP = 4.65f, RAIL = 1.05f;
    /** The way in: its middle, half its width, its height. */
    static final float DOOR = 8.1f, DOOR_HALF = 1.05f, DOOR_HIGH = 3.0f;
    static final int HALL = 0, KITCHEN = 1, BED = 2, BATH = 3, SPARE = 4;
    /** The walls between the rooms: the long one, and those from it to the back; the hearth's. */
    private static final float LONG = 4.9f, CROSS = 9.4f, ONE = 6.2f, TWO = 10.2f, THIN = 0.1f, LINTEL = 2.95f;
    /** The doors in the long wall, the way from the hall to the kitchen: from where to where. */
    private static final float[][] DOORS = {{0.75f, 2.25f}, {7.35f, 8.85f}, {11.5f, 13.0f}};
    private static final float[] PASS = {5.2f, 8.1f};
    static final float[][] OPEN = {
            {FRONT, DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH, HALL}, {FAR, 0.9f, 8.5f, 0.30f, 3.75f, HALL}, {FRONT, 9.75f, 12.0f, 0.55f, 3.75f, HALL}, {FRONT, 1.6f, 4.2f, 0.95f, 3.3f, BED},
            {FAR, 10.3f, 15.0f, 0.95f, 3.75f, KITCHEN}, {BACK, 5.7f, 7.2f, 0.95f, 3.3f, KITCHEN}, {BACK, 8.9f, 11.7f, 1.45f, 3.3f, KITCHEN},
            {EAST, 1.6f, 4.4f, 0.95f, 3.3f, BED}, {EAST, 7.1f, 8.1f, 2.15f, 3.3f, BATH}, {EAST, 11.6f, 14.2f, 0.95f, 3.3f, SPARE}, {BACK, 1.2f, 3.8f, 0.95f, 3.3f, SPARE}};
    private static final int VIEW = 1;
    static final float PLATE_X = 6.30f, PLATE_Y = 1.86f;
    static final float SOFA_X = 10.0f, SOFA_Z = 4.6f, SEAT = 0.60f, HEARTH_X = 10.2f;
    /** The table's middle; the great window's, a little within. */
    static final float TABLE_X = 11.25f, TABLE_Z = 1.55f;
    static final float[] PANE = {12.1f, 4.7f};
    static final float[] AT_WINDOW = {11.5f, 7.0f}, AT_SHELF = {6.4f, 4.7f}, AT_TABLE = {10.15f, 2.85f}, AT_HEARTH = {10.0f, 7.2f}, AT_MIRROR = {2.55f, 7.35f}, AT_STOVE = {10.4f, 14.1f};
    /** Where on the shelf the first thing stands: out from the wall, how high, how far along; which way it is turned. */
    private static final float SHELF0 = 2.6f, SHELF1 = 7.0f, SHELF_TOP = 3.75f, CELL = (SHELF1 - SHELF0) / 4f;
    static final float RELIC_Y = 0.10f + (SHELF_TOP - 0.17f) * 0.5f + 0.07f, RELIC_TURN = 1.5708f;
    static final float[] RELIC = {LONG + THIN + 0.34f, RELIC_Y, SHELF0 + CELL * 0.5f}, RELIC3 = {LONG + THIN + 0.32f, RELIC_Y, SHELF0 + CELL * 1.5f}, RELIC2 = {LONG + THIN + 0.32f, RELIC_Y, SHELF0 + CELL * 2.5f}, RELIC4 = {LONG + THIN + 0.32f, RELIC_Y, SHELF0 + CELL * 3.5f};
    private static final float[][] LAMPS = {{8.9f, 3.3f, 5.0f, 3.4f, HALL}, {6.2f, 2.35f, 1.0f, 0.8f, HALL}, {5.9f, 2.9f, 4.8f, 0.6f, HALL}, {9.4f, 2.5f, 12.7f, 2.4f, KITCHEN}, {10.2f, 2.2f, 15.0f, 0.9f, KITCHEN}, {6.4f, 3.2f, 13.6f, 1.0f, KITCHEN},
            {2.5f, 3.2f, 3.3f, 1.7f, BED}, {0.8f, 1.5f, 4.9f, 0.5f, BED}, {2.55f, 2.95f, 6.6f, 1.6f, BATH}, {1.1f, 3.4f, 9.2f, 0.9f, BATH}, {2.4f, 3.2f, 12.9f, 1.8f, SPARE}};
    private static final int CREAM = 0xF4EDDF, STONE = 0xDCCFB6, CORAL = 0xE2735A, WHITE = 0xF3EEE2, OAK = 0xB98A58, DARK = 0x5A3D28, SAGE = 0x9DB3A6, IRON = 0x2A3432, BRASS = 0xC79A48;

    /** Its own place, up there; the house under it. */
    static Lot lot, base;
    private static final Loft IT = new Loft();

    private Loft() { super(WIDE, DEEP, WALL, HIGH, OPEN, LAMPS); }

    @Override
    int room(float u, float v) { return u < LONG ? v < ONE ? BED : v < TWO ? BATH : SPARE : v < CROSS ? HALL : KITCHEN; }

    /** Its place worked out, once the house under it stands. */
    static void crown(Lot b) {
        base = b;
        Lot a = new Lot();
        a.kind = Lot.KEPT;
        a.yaw = b.yaw - 1.5707963f;
        a.x = b.wx(AT_U, BASE_DEEP);
        a.z = b.wz(AT_U, BASE_DEEP);
        a.wide = WIDE;
        a.deep = DEEP;
        a.storeys = 1;
        a.floor = b.floor + level();
        a.low = a.floor;
        a.boxed();
        lot = a;
    }

    /** How high the terrace is over the house's floor. */
    static float level() { return STOREYS * Town.STOREY + 0.5f + SLAB; }

    // ---- where one is ----

    static float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    static float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    /** Whether a place is in it, or in its doorway. */
    static boolean in(float x, float y, float z) {
        if (lot == null || y < lot.floor - 0.5f || y > lot.floor + HIGH) return false;
        float u = inX(x, z), v = inZ(x, z);
        return u > 0.1f && u < WIDE - 0.1f && v > (Math.abs(u - DOOR) < DOOR_HALF ? -0.5f : 0.1f) && v < DEEP - 0.1f;
    }

    /** Whether one is up there at all: within, or on the terrace, or over it. */
    static boolean up(float x, float y, float z) {
        if (base == null || y < lot.floor - 1.5f) return false;
        float dx = x - base.x, dz = z - base.z, u = dx * M4.cos(base.yaw) + dz * M4.sin(base.yaw), v = dz * M4.cos(base.yaw) - dx * M4.sin(base.yaw);
        return u > -0.5f && u < BASE_WIDE + 0.5f && v > -0.8f && v < BASE_DEEP + 0.5f;
    }

    /** Which room that is; the terrace, -1. */
    static int at(float x, float y, float z) { return in(x, y, z) ? IT.room(inX(x, z), inZ(x, z)) : -1; }

    /** How far in out of the open a place in it is; how much of the day comes to it, into o. */
    static void light(float x, float y, float z, float[] o) {
        float u = inX(x, z), v = inZ(x, z), h = Math.max(0.8f, y - lot.floor), d = 0f;
        for (int k = 0; k < 4; k++) d += 0.25f * IT.day(u, h, v, k == 0 ? -1f : k == 1 ? 1f : 0f, 0.3f, k == 2 ? -1f : k == 3 ? 1f : 0f);
        o[0] = Noise.step(-0.5f, 0.9f, v);
        o[1] = Math.min(1f, d * 1.25f);
    }

    // ---- from room to room ----

    /** The doorways: between which two rooms, where one stands on either side of each. */
    private static final float[][] THROUGH = {
            {HALL, BED, 6.1f, 1.5f, 3.9f, 1.5f}, {HALL, BATH, 6.1f, 8.1f, 3.9f, 8.1f}, {KITCHEN, SPARE, 6.1f, 12.25f, 3.9f, 12.25f}, {HALL, KITCHEN, 6.65f, 8.3f, 6.65f, 10.6f}};

    /** From a place in one room to a place in another: where to go by, one after another. */
    static void route(float u, float v, float tu, float tv, java.util.ArrayList<float[]> l) {
        int a = IT.room(u, v), b = IT.room(tu, tv);
        for (int n = 0; n < 4 && a != b; n++) {
            float[] best = null;
            boolean turned = false;
            for (float[] d : THROUGH) for (int s = 0; s < 2; s++) {
                int from = (int) d[s], to = (int) d[1 - s];
                if (from != a) continue;
                // straight there, or by the hall, or by the kitchen, whichever leads on
                boolean leads = to == b || to == HALL && b != SPARE || to == KITCHEN && (b == SPARE || a == SPARE);
                if (leads && (best == null || to == b)) { best = d; turned = s == 1; }
            }
            if (best == null) return;
            // round the sofa first, if that is in the way
            if (a == HALL && u > 7.6f && v < SOFA_Z + 1f && v > 2.6f) l.add(new float[]{7.0f, v});
            l.add(new float[]{best[turned ? 4 : 2], best[turned ? 5 : 3]});
            l.add(new float[]{best[turned ? 2 : 4], best[turned ? 3 : 5]});
            u = l.get(l.size() - 1)[0];
            v = l.get(l.size() - 1)[1];
            a = (int) best[turned ? 0 : 1];
        }
        if (b == HALL) {
            // before the sofa and behind it are two rooms, as it were; between them one goes by the shelf
            boolean front = v > SOFA_Z + 0.6f, to = tv > SOFA_Z + 0.6f;
            if (front != to) {
                if (u > 7.4f) l.add(new float[]{6.9f, front ? 6.6f : 2.3f});
                if (tu > 7.4f) l.add(new float[]{6.9f, front ? 2.3f : 6.6f});
            }
        } else if (b == KITCHEN && Math.abs(tv - 14.1f) < 0.8f && tu > 8.4f && u < 8f) l.add(new float[]{7.4f, 14.1f});
    }

    // ---- what is solid of it ----

    static void solid(Town t) {
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        IT.stone(t);
        t.frame(base.yaw, base.x, base.floor, base.z);
        IT.rim(t, true);
    }

    private void partition(float x0, float z0, float x1, float z1) { block(x0, z0, x1, z1, -0.1f, HIGH); }

    private void stone(Town t) {
        block(0f, 0f, WIDE, DEEP, HIGH, TOP);
        block(0f, 0f, DOOR - DOOR_HALF, WALL, -0.1f, HIGH);
        block(DOOR + DOOR_HALF, 0f, WIDE, WALL, -0.1f, HIGH);
        block(DOOR - DOOR_HALF, 0f, DOOR + DOOR_HALF, WALL, DOOR_HIGH, HIGH);
        block(0f, DEEP - WALL, WIDE, DEEP, -0.1f, HIGH);
        block(0f, 0f, WALL, DEEP, -0.1f, HIGH);
        block(WIDE - WALL, 0f, WIDE, DEEP, -0.1f, HIGH);
        // the long wall and its doors; the short ones; the hearth's
        float from = 0f;
        for (int i = 0; i <= DOORS.length; i++) {
            float to = i < DOORS.length ? DOORS[i][0] : DEEP;
            partition(LONG - THIN, from, LONG + THIN, to);
            if (i < DOORS.length) { block(LONG - THIN, DOORS[i][0], LONG + THIN, DOORS[i][1], LINTEL, HIGH); from = DOORS[i][1]; }
        }
        partition(0f, ONE - THIN, LONG, ONE + THIN);
        partition(0f, TWO - THIN, LONG, TWO + THIN);
        partition(LONG, CROSS - THIN, PASS[0], CROSS + THIN);
        partition(PASS[1], CROSS - THIN, WIDE, CROSS + THIN);
        block(PASS[0], CROSS - THIN, PASS[1], CROSS + THIN, 3.4f, HIGH);
        block(HEARTH_X - 1.7f, CROSS - 0.95f, HEARTH_X + 1.7f, CROSS, 0f, 2.7f);
        // round the roof, open where the ladder comes up
        block(0f, 0f, WIDE, 0.2f, TOP, TOP + 0.3f);
        block(0f, DEEP - 0.2f, WIDE, DEEP, TOP, TOP + 0.3f);
        block(0f, 0f, 0.2f, DEEP, TOP, TOP + 0.3f);
        block(WIDE - 0.2f, 0f, WIDE, DEEP, TOP, TOP + 0.3f);
        block(HEARTH_X - 0.6f, CROSS - 0.8f, HEARTH_X + 0.6f, CROSS, TOP, TOP + 1.5f);
        // the hall: sofa, shelf, table, the seat before the great window
        block(SOFA_X - 1.95f, SOFA_Z - 0.95f, SOFA_X + 1.95f, SOFA_Z - 0.55f, 0f, 1.42f);
        block(SOFA_X - 1.95f, SOFA_Z - 0.55f, SOFA_X + 1.95f, SOFA_Z + 0.55f, 0f, SEAT);
        for (int s = -1; s <= 1; s += 2) block(SOFA_X + s * 1.62f, SOFA_Z - 0.55f, SOFA_X + s * 1.95f, SOFA_Z + 0.55f, 0f, 0.98f);
        block(LONG, SHELF0, LONG + THIN + 0.55f, SHELF1, 0f, SHELF_TOP);
        Solid.post(TABLE_X, F + TABLE_Z, 0.8f, W, W + 1.02f);
        Solid.post(5.6f, F + 1.0f - 0.35f, 0.35f, W, W + 1.9f);
        // the kitchen: along the back, the tall one, the island and its stools
        block(8.3f, DEEP - WALL - 0.68f, WIDE - WALL, DEEP - WALL, 0f, 1.05f);
        block(7.4f, DEEP - WALL - 0.74f, 8.3f, DEEP - WALL, 0f, 2.6f);
        block(8.3f, 12.15f, 10.9f, 13.15f, 0f, 1.08f);
        for (int k = 0; k < 3; k++) Solid.post(8.8f + 0.8f * k, F + 11.75f, 0.2f, W, W + 0.72f);
        // the bedroom
        block(WALL, 2.0f, 2.95f, 4.3f, 0f, 0.62f);
        block(1.2f, ONE - THIN - 0.62f, 4.0f, ONE - THIN, 0f, 2.7f);
        // the bath: behind glass, the seat, the basin under the mirror
        block(1.85f, TWO - THIN - 1.7f, 1.92f, TWO - THIN - 0.55f, 0f, 2.6f);
        block(WALL, TWO - THIN - 1.75f, 1.2f, TWO - THIN - 1.68f, 0f, 2.6f);
        block(WALL, ONE + THIN + 0.45f, WALL + 0.72f, ONE + THIN + 0.98f, 0f, 0.62f);
        block(1.6f, ONE + THIN, 3.5f, ONE + THIN + 0.55f, 0f, 1.0f);
        // the spare one: what has not been unpacked
        block(0.6f, 13.9f, 1.7f, 15.0f, 0f, 1.0f);
        block(1.85f, 14.2f, 2.8f, 15.1f, 0f, 0.8f);
        block(0.75f, 14.05f, 1.55f, 14.85f, 1.0f, 1.65f);
    }

    /** The way out over the roofs: where in the terrace's wall it is, half its width; wooden steps go down from it onto the next house. */
    static final float GATE_V = 3.2f, GATE_HALF = 0.95f;
    private static final int GATE_STEPS = 4;

    /** What goes round the terrace, in the house's own frame: solid of it, or what is seen. */
    private void rim(Town t, boolean laying) {
        float y0 = level(), y1 = y0 + RAIL;
        float[][] r = {{0f, 0f, BASE_WIDE, 0.18f}, {0f, 0f, 0.18f, GATE_V - GATE_HALF}, {0f, GATE_V + GATE_HALF, 0.18f, BASE_DEEP}, {BASE_WIDE - 0.18f, 0f, BASE_WIDE, FRONT_AT}, {0f, BASE_DEEP - 0.18f, AT_U, BASE_DEEP}};
        rungs(t, laying);
        gate(t, laying);
        if (laying) {
            Solid.block(0f, F, BASE_WIDE, F + BASE_DEEP, W + y0 - SLAB, W + y0);
            for (float[] a : r) Solid.block(a[0], F + a[1], a[2], F + a[3], W + y0, W + y1);
            // the troughs with green in them; a long table, its benches; two chairs to lie in
            for (float[] a : TROUGHS) Solid.block(a[0], F + a[1], a[2], F + a[3], W + y0, W + y0 + 0.55f);
            Solid.block(10.6f, F + 1.25f, 13.4f, F + 2.15f, W + y0, W + y0 + 0.86f);
            for (int k = 0; k < 2; k++) Solid.block(17.4f + 1.5f * k, F + 0.9f, 18.3f + 1.5f * k, F + 2.7f, W + y0, W + y0 + 0.42f);
            return;
        }
        Mesh q = t.m;
        for (float[] a : r) {
            q.of(Mesh.PLASTER, CREAM, 0.9f, Mesh.DULL);
            q.box(a[0], W + y0 - 0.1f, F + a[1], a[2], W + y1 - 0.08f, F + a[3]);
            q.of(Mesh.GRANITE, 0xE6DCC8, 0.75f, Mesh.DULL);
            q.box(a[0] - 0.05f, W + y1 - 0.08f, F + a[1] - 0.05f, a[2] + 0.05f, W + y1, F + a[3] + 0.05f);
        }
    }

    private void gate(Town t, boolean laying) {
        float y0 = W + level(), a = F + GATE_V - GATE_HALF, b = F + GATE_V + GATE_HALF;
        for (int k = 0; k < GATE_STEPS; k++) {
            float x1 = -0.55f * k, x0 = x1 - 0.62f, y = y0 - 0.46f * (k + 1);
            if (laying) { Solid.block(x0, a, x1, b, y - 0.5f, y); continue; }
            t.near.of(Mesh.WOOD, k % 2 == 0 ? 0xC79C68 : 0xB48A5A, 0.8f, Mesh.DULL);
            t.near.box(x0, y - 0.08f, a, x1, y, b);
            t.m.of(Mesh.WOOD, 0x7A5636, 0.8f, Mesh.DULL);
            for (int s = 0; s < 2; s++) t.m.box(x0 + 0.05f, y - 1.6f, s == 0 ? a : b - 0.10f, x0 + 0.15f, y - 0.08f, s == 0 ? a + 0.10f : b);
        }
        if (laying) return;
        // two posts, a rope let down from each beside the steps
        for (int s = 0; s < 2; s++) {
            float z = s == 0 ? a - 0.06f : b + 0.06f;
            t.m.of(Mesh.WOOD, 0x7A5636, 0.7f, Mesh.DULL);
            t.m.box(0f, y0, z - 0.09f, 0.18f, y0 + 1.55f, z + 0.09f);
            t.m.of(Mesh.PLASTER, 0xD9C7A0, 0.9f, Mesh.DULL);
            float x = -0.55f * GATE_STEPS;
            t.m.pipe(new float[]{0.09f, y0 + 1.35f, z, 0.022f, x * 0.35f, y0 + 0.62f, z, 0.022f, x * 0.7f, y0 - 0.25f, z, 0.022f, x, y0 - 0.46f * GATE_STEPS + 0.75f, z, 0.022f, x, y0 - 0.46f * GATE_STEPS - 0.4f, z, 0.022f}, 6);
        }
    }

    /** Up to the ring on its roof, by the wall the door is in; in the frame of the house below. */
    private void rungs(Town t, boolean laying) {
        float x = AT_U - 0.26f, z = F + BASE_DEEP - 1.30f, y0 = W + level(), y1 = y0 + TOP + 0.34f, w = 0.27f;
        if (laying) { Solid.ladder(x, z, y0, y1, 1f); return; }
        Mesh q = t.m;
        q.of(Mesh.PLASTER, 0x2B3A38, 0.45f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) {
            q.box(x - 0.025f, y0 + 0.02f, z + s * w - 0.025f, x + 0.025f, y1 + 0.95f, z + s * w + 0.025f);
            for (float y = y0 + 1.2f; y < y1; y += 1.6f) q.box(x, y, z + s * w - 0.02f, AT_U, y + 0.04f, z + s * w + 0.02f);
            q.box(x, y1 + 0.90f, z + s * w - 0.025f, x + 0.85f, y1 + 0.95f, z + s * w + 0.025f);
            q.box(x + 0.80f, y1 - 0.3f, z + s * w - 0.025f, x + 0.85f, y1 + 0.95f, z + s * w + 0.025f);
        }
        for (float y = y0 + 0.35f; y < y1; y += 0.32f) q.box(x - 0.016f, y, z - w, x + 0.016f, y + 0.032f, z + w);
    }

    private static final float[][] TROUGHS = {{7.5f, 0.24f, 10.2f, 0.72f}, {13.8f, 0.24f, 16.9f, 0.72f}, {20.6f, 0.24f, 22.7f, 0.72f}, {0.24f, 4.7f, 0.72f, 6.6f}, {0.24f, 10.6f, 0.72f, 14.8f}, {1.2f, 15.28f, 5.6f, 15.76f}};

    // ---- what is seen of it ----

    /** All of it into t, whose frame is the house's under it. */
    static void draw(Town t) {
        Loft h = new Loft();
        h.deck(t);
        h.rim(t, false);
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        h.m = t.m;
        h.shell(t);
        h.m = t.near;
        h.inside();
        h.things();
        t.frame(base.yaw, base.x, base.floor, base.z);
    }

    /** The terrace: its boards, its green, a table for more than one, two chairs to lie in, lamps on a string. */
    private void deck(Town t) {
        float y = W + level();
        Mesh q = t.m;
        q.of(Mesh.PAVING, 0xE4D8C2, 0.8f, Mesh.DULL);
        q.quad(0f, y, F + BASE_DEEP, AT_U, y, F + BASE_DEEP, AT_U, y, F, 0f, y, F);
        q.quad(AT_U, y, F + FRONT_AT, BASE_WIDE, y, F + FRONT_AT, BASE_WIDE, y, F, AT_U, y, F);
        q = t.near;
        // boards laid under the table and the chairs
        for (int i = 0; i < 17; i++) {
            q.of(Mesh.WOOD, Town.mix(0xD2B48C, 0xB4946A, (i * 7 % 5) / 5f), 0.8f, Mesh.DULL);
            q.box(9.9f, y, F + 0.85f + 0.145f * i, 20.6f, y + 0.02f, F + 0.985f + 0.145f * i);
        }
        Random r = new Random(77);
        for (float[] a : TROUGHS) {
            Mesh w = t.m;
            w.of(Mesh.GRANITE, 0xCBBFA8, 0.8f, Mesh.DULL);
            w.box(a[0], y, F + a[1], a[2], y + 0.48f, F + a[3]);
            boolean along = a[2] - a[0] > a[3] - a[1];
            float l = along ? a[2] - a[0] : a[3] - a[1];
            for (float s = 0.22f; s < l - 0.1f; s += 0.38f) {
                float cx = along ? a[0] + s : (a[0] + a[2]) * 0.5f, cz = along ? (a[1] + a[3]) * 0.5f : a[1] + s;
                w.of(Mesh.GRASS, r.nextInt(3) == 0 ? 0x6E9A4E : 0x4C7F46, 0.8f, Mesh.LEAF);
                w.stone(cx, y + 0.58f + 0.10f * r.nextFloat(), F + cz, 0.26f, 0.24f + 0.10f * r.nextFloat(), 0.24f, 2.2f, 0.2f, r.nextInt(99), 6);
                for (int k = 0; k < 4; k++) {
                    q.of(Mesh.GRASS, r.nextInt(3) == 0 ? 0xF6EBDD : r.nextInt(2) == 0 ? CORAL : 0xE58BA0, 0.7f, Mesh.LEAF);
                    q.stone(cx + 0.36f * (r.nextFloat() - 0.5f), y + 0.78f + 0.14f * r.nextFloat(), F + cz + 0.36f * (r.nextFloat() - 0.5f), 0.05f, 0.04f, 0.05f, 2f, 0f, 1, 4);
                }
            }
        }
        // the table, a bench on either side, a bowl of lemons
        q.of(Mesh.WOOD, OAK, 0.6f, Mesh.DULL);
        q.box(10.6f, y + 0.80f, F + 1.25f, 13.4f, y + 0.86f, F + 2.15f);
        for (int s = 0; s < 2; s++) for (int e = 0; e < 2; e++) q.box(10.75f + 2.4f * s, y, F + 1.35f + 0.6f * e, 10.87f + 2.4f * s, y + 0.8f, F + 1.47f + 0.6f * e);
        for (int e = 0; e < 2; e++) { float z = e == 0 ? 0.92f : 2.38f; q.box(10.9f, y + 0.46f, F + z - 0.14f, 13.1f, y + 0.51f, F + z + 0.14f); q.box(11.0f, y, F + z - 0.1f, 11.1f, y + 0.46f, F + z + 0.1f); q.box(12.9f, y, F + z - 0.1f, 13.0f, y + 0.46f, F + z + 0.1f); }
        q.of(Mesh.PLASTER, 0x3F6F8E, 0.35f, Mesh.PAINT);
        q.lathe(12.0f, F + 1.7f, new float[]{0.08f, y + 0.86f, 0.20f, y + 0.95f, 0.19f, y + 0.96f, 0.07f, y + 0.89f, 0f, y + 0.89f}, 14);
        for (int k = 0; k < 5; k++) { q.of(Mesh.GRASS, 0xF0C43A, 0.5f, Mesh.DULL); q.stone(12.0f + 0.09f * M4.cos(k * 1.4f), y + 0.96f + 0.02f * (k % 2), F + 1.7f + 0.09f * M4.sin(k * 1.4f), 0.055f, 0.045f, 0.045f, 2f, 0f, 1, 6); }
        for (int k = 0; k < 2; k++) {
            float x = 17.4f + 1.5f * k;
            q.of(Mesh.WOOD, 0x9A7148, 0.6f, Mesh.DULL);
            q.box(x, y + 0.26f, F + 0.9f, x + 0.9f, y + 0.32f, F + 2.7f);
            for (int s = 0; s < 2; s++) for (int e = 0; e < 2; e++) q.box(x + 0.04f + 0.74f * s, y, F + 1.0f + 1.5f * e, x + 0.12f + 0.74f * s, y + 0.26f, F + 1.08f + 1.5f * e);
            q.of(Mesh.PLASTER, k == 0 ? CORAL : Town.TURQUOISE, 0.9f, Mesh.CLOTH);
            q.stone(x + 0.45f, y + 0.37f, F + 1.65f, 0.42f, 0.07f, 0.72f, 6f, 0f, 1, 10);
            q.stone(x + 0.45f, y + 0.58f, F + 2.52f, 0.42f, 0.26f, 0.08f, 5f, 0f, 1, 9);
        }
        // from post to post along the front, small lamps on a string
        for (int k = 0; k < 4; k++) {
            float x = 7.4f + 5.1f * k;
            t.m.of(Mesh.WOOD, 0x6E4A2C, 0.6f, Mesh.DULL);
            t.m.box(x - 0.05f, y, F + 0.02f, x + 0.05f, y + 3.1f, F + 0.12f);
            if (k == 3) break;
            float px = x, py = y + 3.05f;
            for (int i = 1; i <= 8; i++) {
                float c = i / 8f, nx = x + 5.1f * c, ny = y + 3.05f - 0.55f * 4f * c * (1f - c);
                q.of(Mesh.PLASTER, IRON, 0.6f, Mesh.DULL);
                q.pipe(new float[]{px, py, F + 0.07f, 0.008f, nx, ny, F + 0.07f, 0.008f}, 4);
                q.of(Mesh.PLASTER, i % 2 == 0 ? 0xFFE2B0 : 0xFFD08C, 0.3f, Mesh.LAMP);
                if (i < 8) q.lathe(nx, F + 0.07f, new float[]{0f, ny - 0.16f, 0.045f, ny - 0.12f, 0.03f, ny - 0.03f, 0f, ny - 0.02f}, 7);
                px = nx;
                py = ny;
            }
        }
    }

    private void shell(Town t) {
        outer();
        // under the roof a broad white edge that throws its shade on the glass
        m.of(Mesh.PLASTER, WHITE, 0.85f, Mesh.DULL);
        solidBox(-0.02f, HIGH + 0.02f, -0.22f, WIDE + 0.7f, TOP + 0.02f, DEEP + 0.02f);
        m.of(Mesh.PLASTER, Town.mix(WHITE, 0xBFA98C, 0.35f), 0.9f, Mesh.DULL);
        solidBox(0f, TOP, 0f, 0.2f, TOP + 0.3f, DEEP);
        solidBox(WIDE - 0.2f, TOP, 0f, WIDE, TOP + 0.3f, DEEP);
        solidBox(0f, TOP, 0f, WIDE, TOP + 0.3f, 0.2f);
        solidBox(0f, TOP, DEEP - 0.2f, WIDE, TOP + 0.3f, DEEP);
        // for something that is not there yet: a ring, a bar across it and two along, lamps let in round it
        float cx = WIDE * 0.42f, cz = F + DEEP * 0.62f, y = W + TOP + 0.03f;
        m.of(Mesh.PLASTER, 0xF2C84A, 0.8f, Mesh.DULL);
        for (int i = 0; i < 48; i++) {
            float a = 6.2832f * i / 48f, b = 6.2832f * (i + 1) / 48f, r0 = 3.7f, r1 = 4.05f;
            m.quad(cx + r1 * M4.cos(a), y, cz + r1 * M4.sin(a), cx + r0 * M4.cos(a), y, cz + r0 * M4.sin(a), cx + r0 * M4.cos(b), y, cz + r0 * M4.sin(b), cx + r1 * M4.cos(b), y, cz + r1 * M4.sin(b));
        }
        m.of(Mesh.PLASTER, 0xF6F0E0, 0.8f, Mesh.DULL);
        for (int s = -1; s <= 1; s += 2) m.quad(cx + s * 1.15f - 0.22f, y, cz + 1.7f, cx + s * 1.15f + 0.22f, y, cz + 1.7f, cx + s * 1.15f + 0.22f, y, cz - 1.7f, cx + s * 1.15f - 0.22f, y, cz - 1.7f);
        m.quad(cx - 1.15f, y, cz + 0.22f, cx + 1.15f, y, cz + 0.22f, cx + 1.15f, y, cz - 0.22f, cx - 1.15f, y, cz - 0.22f);
        for (int i = 0; i < 12; i++) {
            float a = 6.2832f * i / 12f;
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(cx + 4.45f * M4.cos(a), cz + 4.45f * M4.sin(a), new float[]{0.09f, y - 0.02f, 0.07f, y + 0.05f, 0f, y + 0.06f}, 8);
        }
        // the chimney; a sock for the wind
        m.of(Mesh.PLASTER, CREAM, 0.9f, Mesh.DULL);
        solidBox(HEARTH_X - 0.6f, TOP, CROSS - 0.8f, HEARTH_X + 0.6f, TOP + 1.4f, CROSS);
        m.of(Mesh.TILES, 0xC4643F, 0.8f, Mesh.DULL);
        solidBox(HEARTH_X - 0.7f, TOP + 1.4f, CROSS - 0.9f, HEARTH_X + 0.7f, TOP + 1.52f, CROSS + 0.1f);
        m.of(Mesh.PLASTER, 0xE9E4DA, 0.5f, Mesh.METAL);
        m.pipe(new float[]{WIDE - 0.6f, W + TOP, F + DEEP - 0.6f, 0.03f, WIDE - 0.6f, W + TOP + 2.4f, F + DEEP - 0.6f, 0.025f}, 6);
        for (int k = 0; k < 4; k++) {
            m.of(Mesh.PLASTER, k % 2 == 0 ? CORAL : 0xF6F0E0, 0.9f, Mesh.CLOTH);
            m.pipe(new float[]{WIDE - 0.6f - 0.32f * k, W + TOP + 2.3f - 0.05f * k, F + DEEP - 0.6f, 0.17f - 0.025f * k, WIDE - 0.6f - 0.32f * (k + 1), W + TOP + 2.3f - 0.05f * (k + 1), F + DEEP - 0.6f, 0.17f - 0.025f * (k + 1)}, 10);
        }
        // the frames of its openings: thin, dark, but for the door's
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int wall = (int) o[0];
            m.of(Mesh.WOOD, 0x8A6240, 0.6f, Mesh.DULL);
            float e = i == 0 ? 0.16f : 0.09f;
            out(wall, o[1] - e, o[1], o[3] - (i == 0 ? 0f : e), o[4] + e, 0.06f);
            out(wall, o[2], o[2] + e, o[3] - (i == 0 ? 0f : e), o[4] + e, 0.06f);
            out(wall, o[1], o[2], o[4], o[4] + e, 0.06f);
            if (i > 0) out(wall, o[1], o[2], o[3] - e, o[3], 0.10f);
        }
        m.of(Mesh.PLASTER, CORAL, 0.8f, Mesh.CLOTH);
        float ax = DOOR - 1.5f, bx = DOOR + 1.5f, ay = W + 3.85f, by = W + 3.40f, bz = F - 1.25f;
        m.quad(bx, by, bz, ax, by, bz, ax, ay, F - 0.02f, bx, ay, F - 0.02f);
        m.quad(ax, by - 0.02f, bz, bx, by - 0.02f, bz, bx, ay - 0.02f, F - 0.02f, ax, ay - 0.02f, F - 0.02f);
        m.quad(bx, by - 0.2f, bz, ax, by - 0.2f, bz, ax, by, bz, bx, by, bz);
        m.quad(ax, by - 0.2f, bz + 0.01f, bx, by - 0.2f, bz + 0.01f, bx, by, bz + 0.01f, ax, by, bz + 0.01f);
        // a mat, a lantern on either side of the door
        t.near.of(Mesh.PLASTER, 0x7A5A3A, 0.95f, Mesh.CLOTH);
        t.near.box(DOOR - 0.75f, W + 0.002f, F - 1.15f, DOOR + 0.75f, W + 0.03f, F - 0.25f);
        for (int s = -1; s <= 1; s += 2) {
            float lx = DOOR + s * 1.42f, lz = F - 0.24f;
            m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
            m.box(lx - 0.02f, W + 2.62f, lz, lx + 0.02f, W + 2.66f, F);
            m.lathe(lx, lz, new float[]{0.13f, W + 2.56f, 0.04f, W + 2.68f, 0f, W + 2.69f}, 8);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(lx, lz, new float[]{0.0f, W + 2.26f, 0.07f, W + 2.28f, 0.095f, W + 2.56f}, 8);
        }
    }

    private void outer() {
        for (int wall = 0; wall < 4; wall++) {
            m.of(Mesh.PLASTER, CREAM, 0.9f, Mesh.DULL);
            plain(wall, wall < 2 ? WIDE : DEEP, 0f, HIGH + 0.03f);
        }
    }

    /** From afar, and what throws its shadow, its windows open in that. */
    static void silhouette(Mesh walls, Mesh cast) {
        Loft h = new Loft();
        float[] at = new float[16], keep = walls.at;
        // the terrace and what goes round it, in the lower house's frame
        M4.place(at, base.x + M4.sin(base.yaw) * F, base.floor - W, base.z - M4.cos(base.yaw) * F, base.yaw, 0f, 0f);
        for (int k = 0; k < 2; k++) {
            Mesh q = k == 0 ? walls : cast;
            q.at = at;
            q.of(Mesh.PAVING, 0xE4D8C2, 0.8f, Mesh.DULL);
            q.box(0f, W + level() - 0.3f, F, BASE_WIDE, W + level(), F + BASE_DEEP);
            q.of(Mesh.PLASTER, CREAM, 0.9f, Mesh.DULL);
            float y0 = W + level(), y1 = y0 + RAIL;
            q.box(0f, y0, F, BASE_WIDE, y1, F + 0.18f);
            q.box(0f, y0, F, 0.18f, y1, F + BASE_DEEP);
            q.box(0f, y0, F + BASE_DEEP - 0.18f, AT_U, y1, F + BASE_DEEP);
            q.box(BASE_WIDE - 0.18f, y0, F, BASE_WIDE, y1, F + FRONT_AT);
        }
        float[] up = new float[16];
        M4.place(up, lot.x + M4.sin(lot.yaw) * F, lot.floor - W, lot.z - M4.cos(lot.yaw) * F, lot.yaw, 0f, 0f);
        walls.at = cast.at = up;
        h.m = walls;
        h.outer();
        walls.of(Mesh.PLASTER, WHITE, 0.85f, Mesh.DULL);
        h.solidBox(-0.02f, HIGH + 0.02f, -0.22f, WIDE + 0.7f, TOP + 0.02f, DEEP + 0.02f);
        walls.of(Mesh.PLASTER, CREAM, 0.9f, Mesh.DULL);
        h.solidBox(HEARTH_X - 0.6f, TOP, CROSS - 0.8f, HEARTH_X + 0.6f, TOP + 1.5f, CROSS);
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            if (i == 0) walls.of(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0x3A2A1E, 0.25f), 0.55f, Mesh.DULL); else walls.of(Mesh.PLASTER, 0x60A040, 0.06f, Mesh.GLASS);
            h.piece((int) o[0], o[1], o[2], o[3], o[4], 0.10f, false, 99f);
        }
        h.m = cast;
        cast.of(Mesh.PLASTER, 0xFFFFFF, 1f, Mesh.DULL);
        for (int wall = 0; wall < 4; wall++) h.pieces(wall, 0f, wall < 2 ? WIDE : DEEP, 0f, 4.3f, 0.2f, false, 99f);
        h.solidBox(-0.02f, HIGH + 0.02f, -0.22f, WIDE + 0.7f, TOP, DEEP);
        walls.at = cast.at = keep;
    }

    /** The panes in all its windows, where they are in the world. */
    static Mesh panes() {
        Loft h = new Loft();
        h.m = new Mesh();
        float[] at = new float[16];
        M4.place(at, lot.x + M4.sin(lot.yaw) * F, lot.floor - W, lot.z - M4.cos(lot.yaw) * F, lot.yaw, 0f, 0f);
        h.m.at = at;
        h.m.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
        for (int i = 1; i < OPEN.length; i++) h.piece((int) OPEN[i][0], OPEN[i][1], OPEN[i][2], OPEN[i][3], OPEN[i][4], 0.15f, false, 99f);
        // the bath's glass
        h.box(1.86f, 0.06f, TWO - THIN - 1.72f, 1.88f, 2.6f, TWO - THIN - 0.55f);
        h.box(WALL, 0.06f, TWO - THIN - 1.74f, 1.2f, 2.6f, TWO - THIN - 1.72f);
        return h.m.trim();
    }

    // ---- within ----

    /** Boards from end to end of a room, or tiles by turns. */
    private void floor(float u0, float v0, float u1, float v1, boolean tiles, int a, int b, Random r) {
        if (tiles) {
            float s = 0.62f;
            for (int i = 0; u0 + i * s < u1 - 0.01f; i++) for (int j = 0; v0 + j * s < v1 - 0.01f; j++) {
                float x0 = u0 + i * s, z0 = v0 + j * s, x1 = Math.min(u1, x0 + s), z1 = Math.min(v1, z0 + s);
                stuff(Mesh.PLASTER, (i + j) % 2 == 0 ? a : b, 0.26f);
                face(x0 + 0.004f, 0.004f, z1 - 0.004f, x1 - x0 - 0.008f, 0f, 0f, 0f, 0f, z0 - z1 + 0.008f, 0.7f);
            }
        } else {
            int n = Math.round((u1 - u0) / 0.36f);
            for (int i = 0; i < n; i++) {
                float x0 = u0 + (u1 - u0) * i / n, w = (u1 - u0) / n - 0.008f, z = v0;
                while (z < v1 - 0.01f) {
                    float l = Math.min(v1 - z, 1.7f + 1.6f * r.nextFloat());
                    if (v1 - z - l < 0.6f) l = v1 - z;
                    stuff(Mesh.WOOD, Town.mix(a, b, r.nextFloat() * 0.8f), 0.40f);
                    face(x0, 0.004f, z + l - 0.006f, w, 0f, 0f, 0f, 0f, 0.006f - l, 0.8f);
                    z += l;
                }
            }
        }
        stuff(Mesh.WOOD, 0x3A2818, 0.9f);
        face(u0, 0.001f, v1, u1 - u0, 0f, 0f, 0f, 0f, v0 - v1, 1.5f);
    }

    /** A wall between two rooms, both its faces and the ends of its doorways: along u (how = 0) or along v; the places it is broken at. */
    private void between(boolean alongV, float at, float from, float to, float[][] doors, float head, int left, int right) {
        for (int i = 0; i <= doors.length; i++) {
            float a = i == 0 ? from : doors[i - 1][1], b = i < doors.length ? doors[i][0] : to;
            slab(alongV, at, a, b, 0f, HIGH, left, right);
            if (i == doors.length) break;
            float d0 = doors[i][0], d1 = doors[i][1];
            slab(alongV, at, d0, d1, head, HIGH, left, right);
            stuff(Mesh.WOOD, WHITE, 0.55f);
            // its frame, a hand broad, right through
            float t = THIN + 0.03f;
            if (alongV) {
                box(at - t, 0f, d0, at + t, head, d0 + 0.07f);
                box(at - t, 0f, d1 - 0.07f, at + t, head, d1);
                box(at - t, head - 0.07f, d0, at + t, head, d1);
            } else {
                box(d0, 0f, at - t, d0 + 0.07f, head, at + t);
                box(d1 - 0.07f, 0f, at - t, d1, head, at + t);
                box(d0, head - 0.07f, at - t, d1, head, at + t);
            }
        }
    }

    private void slab(boolean alongV, float at, float a, float b, float y0, float y1, int left, int right) {
        if (b - a < 0.01f) return;
        stuff(Mesh.PLASTER, left, 0.85f);
        if (alongV) face(at - THIN, y0, a, 0f, 0f, b - a, 0f, y1 - y0, 0f, 0.9f); else face(b, y0, at - THIN, a - b, 0f, 0f, 0f, y1 - y0, 0f, 0.9f);
        stuff(Mesh.PLASTER, right, 0.85f);
        if (alongV) face(at + THIN, y0, b, 0f, 0f, a - b, 0f, y1 - y0, 0f, 0.9f); else face(a, y0, at + THIN, b - a, 0f, 0f, 0f, y1 - y0, 0f, 0.9f);
        stuff(Mesh.WOOD, WHITE, 0.6f);
        if (y0 < 0.01f) for (int s = -1; s <= 1; s += 2) {
            float q0 = at + s * THIN, q1 = q0 + s * 0.025f;
            if (alongV) box(Math.min(q0, q1), 0f, a, Math.max(q0, q1), 0.16f, b); else box(a, 0f, Math.min(q0, q1), b, 0.16f, Math.max(q0, q1));
        }
    }

    // each room's own colour on its outer walls: from where to where along a wall
    private static final float[][] PAINT = {{FRONT, 0f, LONG, BED}, {FRONT, LONG, WIDE, HALL}, {BACK, 0f, LONG, SPARE}, {BACK, LONG, WIDE, KITCHEN}, {EAST, 0f, ONE, BED}, {EAST, ONE, TWO, BATH}, {EAST, TWO, DEEP, SPARE}, {FAR, 0f, CROSS, HALL}, {FAR, CROSS, DEEP, KITCHEN}};
    private static final int[] ROOM = {0xF4EBDA, 0xEFE3C8, 0xC9D6CB, 0xBFD9D6, 0xE6CDB6};

    private void inside() {
        Random r = new Random(5);
        float a = WALL, b = WIDE - WALL, c = WALL, d = DEEP - WALL, e = THIN;
        floor(LONG + e, c, b, CROSS - e, false, 0xC79C68, 0x9C7044, r);
        floor(LONG + e, CROSS - e, b, d, true, 0xE9E0CE, 0xB9694A, r);
        floor(a, c, LONG + e, ONE - e, false, 0xC79C68, 0x9C7044, r);
        floor(a, ONE + e, LONG + e, TWO - e, true, 0xEDF1EE, 0x4E8F92, r);
        floor(a, TWO + e, LONG + e, d, false, 0xC79C68, 0x9C7044, r);
        for (float[] p : PAINT) {
            int wall = (int) p[0];
            float l = wall < 2 ? WIDE : DEEP, u0 = Math.max(p[1], WALL), u1 = Math.min(p[2], l - WALL);
            stuff(Mesh.PLASTER, ROOM[(int) p[3]], 0.88f);
            pieces(wall, u0, u1, 0f, HIGH, WALL, true, 0.9f);
            stuff(Mesh.WOOD, WHITE, 0.6f);
            float from = u0;
            float[][] gaps = gaps(wall, 0f, 0.16f);
            for (int g = 0; g <= gaps.length; g++) {
                float to = g < gaps.length ? gaps[g][1] : u1;
                if (to > u1) to = u1;
                if (to - from > 0.02f) bar(wall, from, to, 0f, 0.16f, WALL, WALL + 0.025f);
                if (g < gaps.length) from = Math.max(from, gaps[g][2]);
            }
        }
        between(true, LONG, WALL, ONE, new float[][]{DOORS[0]}, LINTEL, ROOM[BED], ROOM[HALL]);
        between(true, LONG, ONE, CROSS, new float[][]{DOORS[1]}, LINTEL, ROOM[BATH], ROOM[HALL]);
        between(true, LONG, CROSS, TWO, new float[0][], LINTEL, ROOM[BATH], ROOM[KITCHEN]);
        between(true, LONG, TWO, DEEP - WALL, new float[][]{DOORS[2]}, LINTEL, ROOM[SPARE], ROOM[KITCHEN]);
        between(false, ONE, WALL, LONG - e, new float[0][], LINTEL, ROOM[BED], ROOM[BATH]);
        between(false, TWO, WALL, LONG - e, new float[0][], LINTEL, ROOM[BATH], ROOM[SPARE]);
        between(false, CROSS, LONG + e, WIDE - WALL, new float[][]{PASS}, 3.4f, ROOM[HALL], ROOM[KITCHEN]);
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int wall = (int) o[0];
            float u0 = o[1], u1 = o[2], y0 = o[3], y1 = o[4];
            stuff(Mesh.PLASTER, 0xF3EBDC, 0.85f);
            depth(wall, u0, u1, y0, y1);
            if (i == 0) continue;
            stuff(Mesh.WOOD, 0x7A5636, 0.5f);
            float f = 0.055f;
            bar(wall, u0, u0 + f, y0, y1, 0.10f, 0.20f);
            bar(wall, u1 - f, u1, y0, y1, 0.10f, 0.20f);
            bar(wall, u0, u1, y0, y0 + f, 0.10f, 0.20f);
            bar(wall, u0, u1, y1 - f, y1, 0.10f, 0.20f);
            int n = Math.max(1, Math.round((u1 - u0) / 1.5f));
            for (int k = 1; k < n; k++) { float u = u0 + (u1 - u0) * k / n; bar(wall, u - 0.025f, u + 0.025f, y0, y1, 0.115f, 0.185f); }
        }
        // the ceiling; beams over the hall and the kitchen
        stuff(Mesh.PLASTER, 0xF8F3E8, 0.9f);
        face(a, HIGH, c, b - a, 0f, 0f, 0f, 0f, d - c, 1.0f);
        stuff(Mesh.WOOD, 0xA47C50, 0.7f);
        for (int k = 0; k < 7; k++) { float z = 1.35f + 2.2f * k; if (Math.abs(z - CROSS) > 0.5f) box(LONG + e, HIGH - 0.22f, z - 0.09f, b, HIGH, z + 0.09f); }
    }

    private void things() {
        sofa();
        hearth();
        shelf();
        table();
        kitchen();
        bed();
        bath();
        spare();
        lamps();
        Random r = new Random(31);
        pot(5.6f, 0.65f, 1.9f, 11, r);
        pot(11.9f, 8.75f, 1.5f, 10, r);
        pot(4.45f, 0.75f, 1.2f, 8, r);
        rug(8.3f, 5.6f, 11.7f, 7.9f, 0x8C3E34, 0xE3D3B0, 0x2F6E74);
        // before the great window a spyglass on three legs
        float x = 11.75f, z = 5.9f;
        stuff(Mesh.WOOD, DARK, 0.5f);
        lit(x, 1f, z);
        for (int k = 0; k < 3; k++) m.pipe(new float[]{x, W + 1.45f, F + z, 0.022f, x + 0.36f * M4.cos(k * 2.0944f), W, F + z + 0.36f * M4.sin(k * 2.0944f), 0.018f}, 6);
        stuff(Mesh.PLASTER, BRASS, 0.3f);
        lit(x, 1.6f, z);
        m.pipe(new float[]{x - 0.42f, W + 1.46f, F + z + 0.10f, 0.035f, x - 0.05f, W + 1.55f, F + z, 0.045f, x + 0.38f, W + 1.65f, F + z - 0.11f, 0.06f}, 12);
        m.open = 1f;
        m.day = 0f;
    }

    private void pot(float x, float z, float high, int n, Random r) {
        stuff(Mesh.TILES, 0xB8623E, 0.8f);
        lathe(x, z, new float[]{0.22f, 0f, 0.30f, 0.08f, 0.34f, 0.50f, 0.36f, 0.54f, 0.32f, 0.55f, 0.29f, 0.50f, 0f, 0.48f}, 14);
        for (int k = 0; k < n; k++) leafy(x, 0.48f, z, k * 2.4f, high * (0.5f + 0.5f * r.nextFloat()), 0.35f + 0.35f * r.nextFloat(), 0.13f, k % 3 == 0 ? 0x5E9A4E : 0x3F7A46);
    }

    private void rug(float x0, float z0, float x1, float z1, int... c) {
        for (int k = 0; k < c.length; k++) {
            float e = 0.17f * k;
            stuff(Mesh.PLASTER, c[k], 0.95f);
            face(x0 + e, 0.014f + 0.003f * k, z1 - e, x1 - x0 - 2 * e, 0f, 0f, 0f, 0f, z0 - z1 + 2 * e, 0.5f);
        }
    }

    private void sofa() {
        float x = SOFA_X, z = SOFA_Z;
        int cloth = 0xD9C7A4, worn = 0xE4D5B6;
        stuff(Mesh.WOOD, DARK, 0.6f);
        for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) box(x + s * 1.75f - 0.05f, 0f, z + e * 0.65f - 0.2f, x + s * 1.75f + 0.05f, 0.16f, z + e * 0.65f - 0.1f);
        stuff(Mesh.PLASTER, Town.mix(cloth, 0x3A3020, 0.2f), 0.95f);
        soft(x, 0.28f, z - 0.18f, 1.93f, 0.15f, 0.76f, 8f, 12);
        stuff(Mesh.PLASTER, cloth, 0.95f);
        soft(x, 0.86f, z - 0.78f, 1.93f, 0.60f, 0.20f, 5f, 12);
        for (int s = -1; s <= 1; s += 2) {
            stuff(Mesh.PLASTER, cloth, 0.95f);
            soft(x + s * 1.79f, 0.62f, z - 0.16f, 0.19f, 0.37f, 0.74f, 4.5f, 11);
            stuff(Mesh.PLASTER, worn, 0.95f);
            soft(x + s * 0.79f, 0.48f, z - 0.02f, 0.785f, 0.125f, 0.58f, 5f, 12);
            soft(x + s * 0.79f, 0.98f, z - 0.55f, 0.76f, 0.40f, 0.13f, 4f, 12);
        }
        int[] c = {CORAL, 0x2F7E86, 0xE7C66E};
        float[] at = {-1.32f, -0.92f, 1.30f};
        for (int k = 0; k < 3; k++) { stuff(Mesh.PLASTER, c[k], 0.95f); soft(x + at[k], 0.85f, z - 0.30f + 0.08f * (k % 2), 0.25f, 0.25f, 0.10f, 2.8f, 9); }
    }

    private void hearth() {
        float x = HEARTH_X, z = CROSS - THIN, d = 0.85f;
        stuff(Mesh.PLASTER, 0xFAF5EA, 0.9f);
        box(x - 0.95f, 2.45f, z - 0.55f, x + 0.95f, HIGH, z);
        stuff(Mesh.GRANITE, 0xD9CDB8, 0.75f);
        box(x - 1.7f, 0f, z - d, x - 1.0f, 1.85f, z);
        box(x + 1.0f, 0f, z - d, x + 1.7f, 1.85f, z);
        box(x - 1.7f, 1.75f, z - d, x + 1.7f, 2.25f, z);
        stuff(Mesh.WOOD, 0x8A5E3A, 0.5f);
        box(x - 1.85f, 2.25f, z - d - 0.12f, x + 1.85f, 2.42f, z);
        stuff(Mesh.TILES, 0x9C5A42, 0.95f);
        face(x + 1.0f, 0.03f, z - 0.04f, -2.0f, 0f, 0f, 0f, 1.72f, 0f, 0.7f);
        face(x - 1.0f, 0.03f, z - 0.04f, 0f, 0f, 0.04f - d, 0f, 1.72f, 0f, 0.7f);
        face(x + 1.0f, 0.03f, z - d, 0f, 0f, d - 0.04f, 0f, 1.72f, 0f, 0.7f);
        stuff(Mesh.GRANITE, 0x8C8276, 0.8f);
        box(x - 1.8f, 0f, z - d - 0.4f, x + 1.8f, 0.05f, z);
        // laid ready, and never lit
        int[] bark = {0x9A7048, 0xB0865A, 0x86603C};
        for (int k = 0; k < 6; k++) {
            float y = k < 3 ? 0.18f : k < 5 ? 0.36f : 0.53f, q = z - 0.25f - (k < 3 ? 0.20f * k : k < 5 ? 0.10f + 0.20f * (k - 3) : 0.20f), l = 0.72f - 0.05f * (k % 3);
            stuff(Mesh.WOOD, bark[k % 3], 0.9f);
            lit(x, y, q - 0.5f);
            m.pipe(new float[]{x - l, W + y, F + q, 0.09f, x + l, W + y + 0.02f, F + q + 0.02f, 0.095f}, 9);
            stuff(Mesh.WOOD, 0xE0BD88, 0.9f);
            for (int s = -1; s <= 1; s += 2) soft(x + s * l, y + (s > 0 ? 0.02f : 0f), q, 0.012f, 0.083f, 0.083f, 2f, 7);
        }
        // on the mantel a clock and two jugs
        stuff(Mesh.WOOD, 0x6E4A2C, 0.5f);
        soft(x, 2.66f, z - 0.72f, 0.24f, 0.24f, 0.08f, 3.2f, 12);
        stuff(Mesh.PLASTER, 0xF5EEDF, 0.6f);
        soft(x, 2.68f, z - 0.795f, 0.17f, 0.17f, 0.012f, 2f, 14);
        stuff(Mesh.PLASTER, 0x1E1B19, 0.6f);
        box(x - 0.008f, 2.68f, z - 0.815f, x + 0.008f, 2.80f, z - 0.808f);
        box(x - 0.09f, 2.672f, z - 0.815f, x, 2.688f, z - 0.808f);
        for (int s = -1; s <= 1; s += 2) {
            stuff(Mesh.PLASTER, s < 0 ? 0x2F7E86 : 0xD9B25C, 0.3f);
            lathe(x + s * 1.4f, z - 0.6f, new float[]{0.10f, 2.42f, 0.17f, 2.54f, 0.16f, 2.70f, 0.08f, 2.84f, 0.10f, 2.92f, 0.085f, 2.92f, 0.06f, 2.82f}, 14);
        }
    }

    /** The shelf: sixteen places, all of them empty; in one a little stand, a lamp over it. */
    private void shelf() {
        float x0 = LONG + THIN, x1 = x0 + 0.55f;
        int n = 4;
        stuff(Mesh.WOOD, 0x8E6440, 0.55f);
        face(x0 + 0.03f, 0.1f, SHELF1, 0f, 0f, SHELF0 - SHELF1, 0f, SHELF_TOP - 0.1f, 0f, 0.7f);
        stuff(Mesh.WOOD, OAK, 0.5f);
        for (int i = 0; i <= n; i++) { float z = SHELF0 + CELL * i; box(x0, 0f, z - 0.035f, x1, SHELF_TOP, z + 0.035f); }
        for (int j = 0; j <= n; j++) { float y = 0.10f + (SHELF_TOP - 0.17f) * j / n; box(x0, y, SHELF0, x1 - 0.01f, y + 0.07f, SHELF1); }
        stuff(Mesh.WOOD, 0x9C7044, 0.5f);
        box(x0, SHELF_TOP, SHELF0 - 0.08f, x1 + 0.07f, SHELF_TOP + 0.10f, SHELF1 + 0.08f);
        // the stand: three small claws of brass, waiting for something round
        float y = RELIC_Y, z = SHELF0 + CELL * 1.5f, x = x1 - 0.26f;
        stuff(Mesh.PLASTER, BRASS, 0.3f);
        lathe(x, SHELF0 + CELL * 3.5f, new float[]{0.17f, y, 0.17f, y + 0.03f, 0.05f, y + 0.05f, 0.03f, y + 0.12f, 0.10f, y + 0.17f, 0.09f, y + 0.18f, 0f, y + 0.13f}, 16);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        float o = 0.10f + (SHELF_TOP - 0.17f) * 0.75f;
        for (int i = 0; i < n; i++) m.box(x1 - 0.10f, W + o - 0.03f, F + SHELF0 + CELL * (i + 0.5f) - 0.2f, x1 - 0.06f, W + o - 0.005f, F + SHELF0 + CELL * (i + 0.5f) + 0.2f);
    }

    /** A round table: a book open on it, one page of it written; a board for a game. */
    private void table() {
        float x = TABLE_X, z = TABLE_Z, h = 1.02f;
        stuff(Mesh.WOOD, 0x9A6C44, 0.45f);
        lathe(x, z, new float[]{0.40f, 0f, 0.40f, 0.05f, 0.11f, 0.12f, 0.08f, 0.5f, 0.13f, 0.88f, 0.28f, h - 0.07f, 0.78f, h - 0.06f, 0.80f, h - 0.03f, 0.78f, h, 0f, h}, 26);
        stuff(Mesh.PLASTER, 0x6B1F24, 0.6f);
        box(x - 0.62f, h, z - 0.05f, x - 0.02f, h + 0.02f, z + 0.40f);
        stuff(Mesh.PLASTER, 0xF1E8D2, 0.9f);
        box(x - 0.60f, h + 0.02f, z - 0.03f, x - 0.33f, h + 0.045f, z + 0.38f);
        box(x - 0.31f, h + 0.02f, z - 0.03f, x - 0.04f, h + 0.045f, z + 0.38f);
        stuff(Mesh.PLASTER, 0x4A4038, 0.9f);
        for (int k = 0; k < 9; k++) box(x - 0.575f, h + 0.0455f, z + 0.02f + 0.036f * k, x - (k == 8 ? 0.47f : 0.355f), h + 0.0465f, z + 0.030f + 0.036f * k);
        for (int i = 0; i < 7; i++) for (int j = 0; j < 7; j++) {
            stuff(Mesh.WOOD, (i + j) % 2 == 0 ? 0xE3CBA0 : 0x7A5030, 0.5f);
            box(x + 0.10f + 0.066f * i, h, z - 0.42f + 0.066f * j, x + 0.162f + 0.066f * i, h + 0.03f, z - 0.358f + 0.066f * j);
        }
        for (int k = 0; k < 6; k++) {
            stuff(Mesh.PLASTER, k % 2 == 0 ? CORAL : 0x2F7E86, 0.35f);
            soft(x + 0.131f + 0.066f * (k * 3 % 7), h + 0.045f, z - 0.389f + 0.066f * (k * 5 % 7), 0.024f, 0.016f, 0.024f, 2.4f, 6);
        }
    }

    private void kitchen() {
        float z1 = DEEP - WALL, z0 = z1 - 0.65f;
        // along the back: doors below, a stone top, a sink under the window, a stove
        for (int k = 0; k < 5; k++) {
            float x0 = 8.3f + 0.795f * k, x1 = x0 + 0.785f;
            stuff(Mesh.WOOD, k == 3 ? 0x2E3A3A : 0x5E8F88, 0.5f);
            box(x0, 0.10f, z0 + 0.03f, x1, 0.98f, z1);
            stuff(Mesh.PLASTER, BRASS, 0.3f);
            box(x0 + 0.22f, k == 3 ? 0.86f : 0.82f, z0, x1 - 0.22f, k == 3 ? 0.88f : 0.84f, z0 + 0.025f);
            if (k == 3) { stuff(Mesh.PLASTER, 0x101414, 0.15f); box(x0 + 0.12f, 0.28f, z0 + 0.018f, x1 - 0.12f, 0.74f, z0 + 0.03f); }
        }
        stuff(Mesh.WOOD, 0x2A2A28, 0.8f);
        box(8.3f, 0f, z0 + 0.1f, WIDE - WALL, 0.10f, z1);
        stuff(Mesh.GRANITE, 0xEDE7DA, 0.35f);
        box(8.28f, 0.98f, z0 - 0.02f, WIDE - WALL, 1.05f, z1);
        stuff(Mesh.PLASTER, 0x1C2020, 0.25f);
        box(10.76f, 1.05f, z0 + 0.06f, 11.40f, 1.062f, z1 - 0.08f);
        for (int k = 0; k < 4; k++) { stuff(Mesh.PLASTER, 0x3A4040, 0.4f); lathe(10.92f + 0.32f * (k % 2), z0 + 0.2f + 0.26f * (k / 2), new float[]{0.10f, 1.062f, 0.10f, 1.075f, 0.07f, 1.078f, 0f, 1.07f}, 12); }
        stuff(Mesh.PLASTER, 0xB9C2C2, 0.25f);
        box(9.30f, 1.052f, z0 + 0.09f, 9.95f, 1.056f, z1 - 0.12f);
        stuff(Mesh.PLASTER, 0x5A6262, 0.3f);
        box(9.34f, 1.056f, z0 + 0.12f, 9.91f, 1.058f, z1 - 0.15f);
        stuff(Mesh.PLASTER, BRASS, 0.25f);
        lit(9.6f, 1.3f, z1 - 0.1f);
        m.pipe(new float[]{9.62f, W + 1.05f, F + z1 - 0.07f, 0.018f, 9.62f, W + 1.34f, F + z1 - 0.07f, 0.018f, 9.62f, W + 1.40f, F + z1 - 0.16f, 0.017f, 9.62f, W + 1.32f, F + z1 - 0.26f, 0.016f}, 8);
        // a kettle on the stove, the only thing used so far; a row of jars
        stuff(Mesh.PLASTER, CORAL, 0.25f);
        lathe(11.24f, z0 + 0.2f, new float[]{0.12f, 1.075f, 0.13f, 1.10f, 0.12f, 1.22f, 0.05f, 1.28f, 0.02f, 1.29f, 0.025f, 1.32f, 0f, 1.33f}, 14);
        for (int k = 0; k < 4; k++) { stuff(Mesh.PLASTER, k % 2 == 0 ? 0xF4EEE0 : 0x7FA9A2, 0.35f); lathe(11.75f + 0.17f * (k % 3), z1 - 0.12f - 0.17f * (k / 3), new float[]{0.07f, 1.05f, 0.075f, 1.07f, 0.075f, 1.22f + 0.03f * (k % 2), 0.06f, 1.24f + 0.03f * (k % 2), 0f, 1.25f + 0.03f * (k % 2)}, 10); }
        // the tall cold one, sea-green, round at its edges
        stuff(Mesh.PLASTER, 0x9CCFC4, 0.25f);
        soft(7.85f, 1.32f, z1 - 0.37f, 0.44f, 1.30f, 0.36f, 9f, 14);
        stuff(Mesh.PLASTER, 0x6FA59A, 0.3f);
        box(7.42f, 1.78f, z1 - 0.745f, 8.28f, 1.795f, z1 - 0.70f);
        stuff(Mesh.PLASTER, 0xD8DEDC, 0.2f);
        box(8.12f, 1.25f, z1 - 0.80f, 8.16f, 1.70f, z1 - 0.74f);
        box(8.12f, 1.88f, z1 - 0.80f, 8.16f, 2.15f, z1 - 0.74f);
        // two boards on the wall with cups, on the side of the hearth's wall
        for (int j = 0; j < 2; j++) {
            float y = 1.55f + 0.62f * j;
            stuff(Mesh.WOOD, OAK, 0.5f);
            box(8.9f, y, CROSS + THIN, 11.9f, y + 0.05f, CROSS + THIN + 0.28f);
            for (int k = 0; k < 9; k++) {
                float x = 9.1f + 0.32f * k, h = 0.09f + 0.05f * ((k * 5 + j) % 3);
                stuff(Mesh.PLASTER, new int[]{0xF4EEE0, 0x2F7E86, CORAL, 0xE7C66E}[(k * 3 + j) % 4], 0.3f);
                lathe(x, CROSS + THIN + 0.14f, new float[]{0.05f, y + 0.05f, 0.07f, y + 0.07f, 0.075f, y + 0.05f + h, 0.065f, y + 0.05f + h, 0.055f, y + 0.07f, 0f, y + 0.07f}, 10);
            }
        }
        // the island, three stools, a bowl of oranges
        stuff(Mesh.WOOD, WHITE, 0.6f);
        box(8.4f, 0f, 12.25f, 10.8f, 1.0f, 13.05f);
        stuff(Mesh.WOOD, OAK, 0.4f);
        box(8.3f, 1.0f, 12.12f, 10.9f, 1.08f, 13.17f);
        for (int k = 0; k < 3; k++) {
            stuff(Mesh.WOOD, 0x8A5E3A, 0.5f);
            lathe(8.8f + 0.8f * k, 11.75f, new float[]{0.20f, 0f, 0.19f, 0.03f, 0.04f, 0.06f, 0.04f, 0.62f, 0.20f, 0.67f, 0.21f, 0.71f, 0.19f, 0.73f, 0f, 0.73f}, 14);
        }
        stuff(Mesh.PLASTER, 0xF4EEE0, 0.3f);
        lathe(9.9f, 12.65f, new float[]{0.09f, 1.08f, 0.24f, 1.20f, 0.23f, 1.21f, 0.08f, 1.11f, 0f, 1.11f}, 16);
        for (int k = 0; k < 7; k++) { stuff(Mesh.PLASTER, 0xEE8A2A, 0.5f); float a = k * 1.05f, q = k == 6 ? 0f : 0.11f; soft(9.9f + q * M4.cos(a), k == 6 ? 1.29f : 1.20f, 12.65f + q * M4.sin(a), 0.062f, 0.06f, 0.062f, 2f, 8); }
    }

    private void bed() {
        // the bed, made; its head to the outer wall
        stuff(Mesh.WOOD, 0x9A6C44, 0.5f);
        box(WALL, 0.12f, 2.0f, 2.95f, 0.34f, 4.3f);
        box(WALL, 0f, 1.95f, WALL + 0.10f, 1.35f, 4.35f);
        stuff(Mesh.PLASTER, 0xF6F1E6, 0.95f);
        soft(1.68f, 0.46f, 3.15f, 1.24f, 0.17f, 1.12f, 7f, 14);
        stuff(Mesh.PLASTER, 0x3F6F8E, 0.95f);
        soft(2.0f, 0.52f, 3.15f, 0.93f, 0.16f, 1.17f, 7f, 14);
        stuff(Mesh.PLASTER, 0xE3D3B0, 0.95f);
        soft(1.25f, 0.56f, 3.15f, 0.17f, 0.135f, 1.18f, 6f, 10);
        for (int s = -1; s <= 1; s += 2) { stuff(Mesh.PLASTER, 0xFBF8F0, 0.95f); soft(0.74f, 0.72f, 3.15f + s * 0.53f, 0.24f, 0.13f, 0.44f, 3f, 10); }
        // beside it a small chest, a lamp; at its foot a mat
        stuff(Mesh.WOOD, 0x8A5E3A, 0.5f);
        box(WALL, 0f, 4.55f, 0.95f, 0.62f, 5.2f);
        stuff(Mesh.PLASTER, 0x2F7E86, 0.35f);
        lathe(0.68f, 4.88f, new float[]{0.08f, 0.62f, 0.10f, 0.66f, 0.06f, 0.86f, 0.015f, 0.92f, 0.015f, 1.0f, 0f, 1.0f}, 12);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.6f, Mesh.BULB);
        m.lathe(0.68f, F + 4.88f, new float[]{0.17f, W + 0.98f, 0.11f, W + 1.24f, 0f, W + 1.24f}, 14);
        rug(3.1f, 2.2f, 4.5f, 4.1f, 0xE3D3B0, 0x7C9A66);
        // the wardrobe: two doors, one a hand's breadth open; an apron like the one worn, and another
        float z1 = ONE - THIN, z0 = z1 - 0.6f;
        stuff(Mesh.WOOD, 0xB98A58, 0.5f);
        box(1.2f, 0f, z0, 1.26f, 2.7f, z1);
        box(3.94f, 0f, z0, 4.0f, 2.7f, z1);
        box(1.2f, 2.62f, z0, 4.0f, 2.7f, z1);
        box(1.2f, 0f, z0, 4.0f, 0.12f, z1);
        stuff(Mesh.WOOD, 0x6E4A2C, 0.7f);
        face(4.0f, 0.12f, z1 - 0.02f, -2.8f, 0f, 0f, 0f, 2.5f, 0f, 0.8f);
        stuff(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0xF3EEE2, 0.45f), 0.5f);
        box(1.28f, 0.14f, z0 - 0.03f, 2.18f, 2.60f, z0 + 0.01f);
        box(3.02f, 0.14f, z0 - 0.03f, 3.92f, 2.60f, z0 + 0.01f);
        stuff(Mesh.PLASTER, BRASS, 0.3f);
        box(2.08f, 1.2f, z0 - 0.07f, 2.12f, 1.5f, z0 - 0.03f);
        box(3.08f, 1.2f, z0 - 0.07f, 3.12f, 1.5f, z0 - 0.03f);
        for (int k = 0; k < 2; k++) {
            float x = 2.42f + 0.34f * k;
            stuff(Mesh.PLASTER, k == 0 ? 0x1B1F2C : 0x7A2E28, 0.95f);
            soft(x, 1.55f, z0 + 0.32f, 0.10f, 0.52f, 0.22f, 3f, 9);
            stuff(Mesh.PLASTER, 0xF6F1E6, 0.95f);
            soft(x, 1.06f, z0 + 0.32f, 0.11f, 0.05f, 0.235f, 3f, 9);
        }
    }

    private void bath() {
        float z0 = ONE + THIN, z1 = TWO - THIN;
        // tiles as high as a hand reaches
        stuff(Mesh.PLASTER, 0xEEF3F0, 0.16f);
        face(WALL + 0.012f, 0f, z1, 0f, 0f, z0 - z1, 0f, 2.1f, 0f, 0.8f);
        face(LONG - THIN - 0.0f, 0f, z1 - 0.012f, WALL - LONG + THIN, 0f, 0f, 0f, 2.1f, 0f, 0.8f);
        stuff(Mesh.PLASTER, 0x2F7E86, 0.3f);
        box(WALL, 2.1f, z0, WALL + 0.03f, 2.16f, z1);
        box(WALL, 2.1f, z1 - 0.03f, LONG - THIN, 2.16f, z1);
        // the shower: a tray, a rose on a bent pipe
        stuff(Mesh.PLASTER, 0xFBFCFA, 0.25f);
        box(WALL, 0f, z1 - 1.72f, 1.88f, 0.06f, z1);
        stuff(Mesh.PLASTER, 0xD8DEDC, 0.15f);
        lit(1.0f, 2.4f, z1 - 0.4f);
        m.pipe(new float[]{1.1f, W + 1.1f, F + z1 - 0.06f, 0.018f, 1.1f, W + 3.0f, F + z1 - 0.06f, 0.018f, 1.1f, W + 3.12f, F + z1 - 0.2f, 0.018f, 1.1f, W + 3.12f, F + z1 - 0.8f, 0.018f}, 8);
        lathe(1.1f, z1 - 0.8f, new float[]{0.0f, 3.0f, 0.24f, 3.0f, 0.24f, 3.03f, 0.05f, 3.07f, 0.03f, 3.14f, 0f, 3.14f}, 18);
        for (int s = -1; s <= 1; s += 2) lathe(1.1f + s * 0.14f, z1 - 0.06f, new float[]{0.0f, 1.08f, 0.045f, 1.09f, 0.045f, 1.15f, 0f, 1.16f}, 10);
        stuff(Mesh.PLASTER, 0xC9D2D0, 0.15f);
        for (float y : new float[]{0.06f, 2.58f}) { box(1.855f, y, z1 - 1.74f, 1.885f, y + 0.03f, z1 - 0.55f); box(WALL, y, z1 - 1.745f, 1.2f, y + 0.03f, z1 - 1.715f); }
        // the seat, by a giant's measure; what hangs beside it
        stuff(Mesh.PLASTER, 0xFBFCFA, 0.18f);
        float q = z0 + 0.72f;
        box(WALL, 0.72f, q - 0.30f, WALL + 0.20f, 1.35f, q + 0.30f);
        soft(WALL + 0.48f, 0.42f, q, 0.32f, 0.16f, 0.25f, 2.6f, 14);
        soft(WALL + 0.42f, 0.18f, q, 0.20f, 0.20f, 0.17f, 3f, 12);
        stuff(Mesh.WOOD, 0xB98A58, 0.35f);
        soft(WALL + 0.48f, 0.60f, q, 0.335f, 0.03f, 0.265f, 2.6f, 14);
        stuff(Mesh.PLASTER, BRASS, 0.25f);
        box(WALL + 0.06f, 1.35f, q - 0.05f, WALL + 0.14f, 1.38f, q + 0.05f);
        stuff(Mesh.PLASTER, 0xFBF8F0, 0.95f);
        lit(1.35f, 0.9f, z0 + 0.1f);
        m.pipe(new float[]{1.28f, W + 0.88f, F + z0 + 0.10f, 0.07f, 1.42f, W + 0.88f, F + z0 + 0.10f, 0.07f}, 12);
        // a chest under the basin; the basin; towels
        stuff(Mesh.WOOD, OAK, 0.45f);
        box(1.6f, 0.14f, z0, 3.5f, 0.88f, z0 + 0.50f);
        stuff(Mesh.WOOD, 0x8E6440, 0.5f);
        for (int k = 1; k < 3; k++) box(1.6f + 0.633f * k - 0.006f, 0.18f, z0 + 0.50f, 1.6f + 0.633f * k + 0.006f, 0.84f, z0 + 0.505f);
        stuff(Mesh.GRANITE, 0xF1F5F2, 0.2f);
        box(1.55f, 0.88f, z0, 3.55f, 0.94f, z0 + 0.55f);
        stuff(Mesh.PLASTER, 0xFBFCFA, 0.15f);
        lathe(2.55f, z0 + 0.29f, new float[]{0.14f, 0.94f, 0.27f, 1.08f, 0.26f, 1.09f, 0.10f, 0.98f, 0f, 0.98f}, 20);
        stuff(Mesh.PLASTER, BRASS, 0.2f);
        lit(2.55f, 1.2f, z0 + 0.1f);
        m.pipe(new float[]{2.55f, W + 0.94f, F + z0 + 0.05f, 0.017f, 2.55f, W + 1.20f, F + z0 + 0.05f, 0.017f, 2.55f, W + 1.24f, F + z0 + 0.12f, 0.016f, 2.55f, W + 1.18f, F + z0 + 0.20f, 0.015f}, 8);
        for (int k = 0; k < 3; k++) { stuff(Mesh.PLASTER, k == 0 ? CORAL : k == 1 ? 0xF4EEE0 : 0x7FA9A2, 0.95f); soft(3.28f, 0.99f + 0.085f * k, z0 + 0.27f, 0.17f, 0.045f, 0.13f, 4f, 9); }
        // the mirror's frame; the glass itself is another matter
        stuff(Mesh.WOOD, 0x8A5E3A, 0.4f);
        float y0 = MIRROR[1], y1 = MIRROR[3], x0 = MIRROR[0], x1 = MIRROR[2];
        box(x0 - 0.08f, y0 - 0.08f, z0, x1 + 0.08f, y0, z0 + 0.05f);
        box(x0 - 0.08f, y1, z0, x1 + 0.08f, y1 + 0.08f, z0 + 0.05f);
        box(x0 - 0.08f, y0, z0, x0, y1, z0 + 0.05f);
        box(x1, y0, z0, x1 + 0.08f, y1, z0 + 0.05f);
        m.of(Mesh.PLASTER, 0xB8C8CC, 0.05f, MIRRORED);
        m.quad(x0, W + y0, F + z0 + 0.03f, x1, W + y0, F + z0 + 0.03f, x1, W + y1, F + z0 + 0.03f, x0, W + y1, F + z0 + 0.03f);
        m.of(Mesh.PLASTER, 0xFFE9C8, 0.3f, Mesh.BULB);
        for (int k = 0; k < 3; k++) m.lathe(1.75f + 0.8f * k, F + z0 + 0.13f, new float[]{0f, W + y1 + 0.16f, 0.07f, W + y1 + 0.20f, 0.09f, W + y1 + 0.28f, 0.05f, W + y1 + 0.35f, 0f, W + y1 + 0.36f}, 12);
        rug(2.1f, z0 + 0.85f, 3.4f, z0 + 1.6f, 0xF4EEE0, 0x7FA9A2);
    }

    /** The mirror: from where to where along its wall, from how high to how high; what a mirror is made of; the plane it is in. */
    static final float[] MIRROR = {1.55f, 1.35f, 3.55f, 2.65f};
    static final int MIRRORED = 9;
    static final float MIRROR_V = ONE + THIN + 0.03f;

    /** The room no one has a use for: boxes, a ladder, a pot of paint, a bare lamp. */
    private void spare() {
        float[][] b = {{0.6f, 0f, 13.9f, 1.7f, 1.0f, 15.0f}, {1.85f, 0f, 14.2f, 2.8f, 0.8f, 15.1f}, {0.75f, 1.0f, 14.05f, 1.55f, 1.65f, 14.85f}, {3.3f, 0f, 14.5f, 3.95f, 0.5f, 15.1f}};
        for (int i = 0; i < b.length; i++) {
            float[] o = b[i];
            stuff(Mesh.PLASTER, i % 2 == 0 ? 0xC39A66 : 0xB48A58, 0.95f);
            box(o[0], o[1], o[2], o[3], o[4], o[5]);
            stuff(Mesh.PLASTER, 0xE2CFA6, 0.6f);
            float c = (o[0] + o[3]) * 0.5f;
            box(c - 0.05f, o[4], o[2] - 0.003f, c + 0.05f, o[4] + 0.004f, o[5]);
            box(c - 0.05f, o[4] - 0.22f, o[2] - 0.006f, c + 0.05f, o[4], o[2]);
        }
        stuff(Mesh.WOOD, 0xC79C68, 0.7f);
        for (int s = 0; s < 2; s++) { lit(3.8f, 1.4f, 10.7f); m.pipe(new float[]{3.3f + 0.5f * s, W, F + 11.0f, 0.03f, 3.35f + 0.4f * s, W + 2.6f, F + TWO + THIN + 0.05f, 0.03f}, 6); }
        for (int k = 0; k < 7; k++) { float c = (k + 0.7f) / 7.6f; box(3.33f + 0.03f * c, 2.6f * c - 0.02f, 11.0f - 0.65f * c - 0.03f, 3.82f - 0.04f * c, 2.6f * c + 0.02f, 11.0f - 0.65f * c + 0.03f); }
        for (int k = 0; k < 2; k++) {
            stuff(Mesh.PLASTER, 0xD8DEDC, 0.4f);
            lathe(2.6f + 0.42f * k, 10.75f, new float[]{0.15f, 0f, 0.15f, 0.02f, 0.15f, 0.30f, 0.16f, 0.31f, 0.13f, 0.31f, 0.13f, 0.27f, 0f, 0.27f}, 14);
            stuff(Mesh.PLASTER, k == 0 ? CORAL : 0x2F7E86, 0.5f);
            lathe(2.6f + 0.42f * k, 10.75f, new float[]{0.13f, 0.272f, 0f, 0.274f}, 14);
        }
        // three patches of colour tried on the wall, none of them chosen
        int[] c = {0xE2A48C, 0x8FB7B2, 0xE7C66E};
        for (int k = 0; k < 3; k++) { stuff(Mesh.PLASTER, c[k], 0.7f); box(1.0f + 0.62f * k, 1.35f, TWO + THIN, 1.45f + 0.62f * k, 2.0f + 0.08f * (k % 2), TWO + THIN + 0.004f); }
    }

    private void hang(float x, float z, float y, float r, int shade) {
        stuff(Mesh.PLASTER, IRON, 0.6f);
        box(x - 0.008f, y + 0.2f, z - 0.008f, x + 0.008f, HIGH, z + 0.008f);
        stuff(Mesh.PLASTER, shade, 0.5f);
        lathe(x, z, new float[]{r, y, r * 0.86f, y + 0.12f, r * 0.25f, y + 0.24f, 0f, y + 0.25f}, 18);
        lathe(x, z, new float[]{0f, y + 0.22f, r * 0.24f, y + 0.21f, r * 0.84f, y + 0.10f, r - 0.005f, y - 0.004f}, 18);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        m.lathe(x, F + z, new float[]{0f, W + y - 0.03f, 0.075f, W + y + 0.02f, 0.06f, W + y + 0.12f, 0f, W + y + 0.16f}, 12);
    }

    private void lamps() {
        // over the hall a ring of brass with eight lights
        float x = 8.9f, z = 5.0f, y = 3.3f, r = 0.95f;
        stuff(Mesh.PLASTER, BRASS, 0.3f);
        float[] ring = new float[25 * 4];
        for (int i = 0; i <= 24; i++) { ring[i * 4] = x + r * M4.cos(i * 0.2618f); ring[i * 4 + 1] = W + y; ring[i * 4 + 2] = F + z + r * M4.sin(i * 0.2618f); ring[i * 4 + 3] = 0.022f; }
        lit(x, y, z);
        m.pipe(ring, 7);
        for (int k = 0; k < 4; k++) m.pipe(new float[]{x + r * M4.cos(k * 1.5708f), W + y, F + z + r * M4.sin(k * 1.5708f), 0.008f, x, W + HIGH - 0.02f, F + z, 0.008f}, 4);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        for (int k = 0; k < 8; k++) m.lathe(x + r * M4.cos(k * 0.7854f + 0.39f), F + z + r * M4.sin(k * 0.7854f + 0.39f), new float[]{0f, W + y + 0.02f, 0.05f, W + y + 0.06f, 0.065f, W + y + 0.12f, 0.04f, W + y + 0.18f, 0f, W + y + 0.19f}, 10);
        for (int k = 0; k < 3; k++) hang(8.8f + 0.8f * k, 12.65f, 2.35f, 0.24f, k == 1 ? 0xE2735A : 0x2F7E86);
        hang(2.5f, 3.3f, 3.1f, 0.34f, 0xF3EEE2);
        hang(6.4f, 13.6f, 3.1f, 0.26f, 0xF3EEE2);
        // the spare room's: only a bulb
        stuff(Mesh.PLASTER, IRON, 0.6f);
        box(2.392f, 3.25f, 12.892f, 2.408f, HIGH, 12.908f);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        m.lathe(2.4f, F + 12.9f, new float[]{0f, W + 3.08f, 0.055f, W + 3.12f, 0.06f, W + 3.18f, 0.025f, W + 3.26f, 0f, W + 3.26f}, 12);
    }
}
