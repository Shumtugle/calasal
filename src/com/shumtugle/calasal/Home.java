package com.shumtugle.calasal;

/**
 * Freedie's own house at the end of the road: one hall as high as two storeys, made to a giant's
 * measure. Its windows are holes with glass in them: one sees the town and the sea through them,
 * and the morning comes in and lies on the floor. A sofa, a hearth no one has ever lit, a shelf
 * with nothing on it yet, a table with a book. All its places are in the house's own frame: along
 * the front, up from the floor, in from the street.
 */
final class Home {
    static final float WIDE = 12.4f, DEEP = 10f, WALL = 0.36f, HIGH = 6.55f, TOP = 7.0f, RAIL = 7.62f;
    static final int FRONT = 0, BACK = 1, EAST = 2, FAR = 3;
    /** The way in: its middle, half its width, its height. */
    static final float DOOR = 7.65f, DOOR_HALF = 1.05f, DOOR_HIGH = 3.0f;
    /** Every opening: in which wall, from where to where along it, from how high to how high. */
    static final float[][] OPEN = {
            {FRONT, DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH}, {FRONT, 0.95f, 5.75f, 0.62f, 5.35f}, {FRONT, 10.05f, 11.45f, 0.85f, 3.1f}, {FRONT, 6.95f, 8.35f, 4.15f, 5.95f}, {FRONT, 10.05f, 11.45f, 4.15f, 5.95f},
            {EAST, 1.7f, 3.2f, 0.95f, 5.35f}, {EAST, 5.2f, 6.7f, 0.95f, 5.35f}, {BACK, 8.7f, 10.1f, 1.0f, 3.2f}, {BACK, 8.7f, 10.1f, 4.15f, 5.95f}};
    private static final int VIEW = 1, BY_DOOR = 2;
    /** Where the plate with the name is, on the front. */
    static final float PLATE_X = 9.40f, PLATE_Y = 1.86f;
    /** The sofa: its middle, how high one sits; it looks to the hearth. The window over the town and the sea, the shelf, the table, the hearth: where one stands before each. */
    static final float SOFA_X = 5.0f, SOFA_Z = 4.75f, SEAT = 0.60f, HEARTH_X = 5.0f;
    static final float[] AT_WINDOW = {3.35f, 1.9f}, AT_SHELF = {10.6f, 5.6f}, AT_TABLE = {9.6f, 3.3f}, AT_HEARTH = {5.0f, 7.3f};
    /** Where on the shelf the first thing stands: in from the wall, how high, how far along. */
    static final float[] RELIC = {WIDE - WALL - 0.36f, 0.10f + 4.53f * 0.5f + 0.07f, 3.1f + 5.2f * 0.125f}, RELIC3 = {WIDE - WALL - 0.34f, 0.10f + 4.53f * 0.5f + 0.07f, 3.1f + 5.2f * 0.375f}, RELIC2 = {WIDE - WALL - 0.34f, 0.10f + 4.53f * 0.5f + 0.07f, 3.1f + 5.2f * 0.625f};
    private static final float F = Land.FRONT, W = Land.WALK;
    private static final int CREAM = 0xF1E6CF, STONE = 0xDCCFB6, CORAL = 0xE2735A, WHITE = 0xEFE8D8, OAK = 0xA97B4E, DARK = 0x5A3D28, SAGE = 0x9DB3A6;

    static Lot lot;

    private Home() { }

    // ---- where one is ----

    static float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    static float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    /** Whether a place is in it, or in its doorway. */
    static boolean in(float x, float y, float z) {
        if (lot == null) return false;
        float dx = x - lot.mx, dz = z - lot.mz;
        if (dx * dx + dz * dz > 90f || y < lot.floor - 0.5f || y > lot.floor + HIGH) return false;
        float u = inX(x, z), v = inZ(x, z);
        return u > 0.1f && u < WIDE - 0.1f && v > (Math.abs(u - DOOR) < DOOR_HALF ? -0.5f : 0.1f) && v < DEEP - 0.1f;
    }

    /** How far in out of the open a place in it is; how much of the day comes to it, into o. */
    static void light(float x, float y, float z, float[] o) {
        float u = inX(x, z), v = inZ(x, z), h = Math.max(0.8f, y - lot.floor), d = 0f;
        for (int k = 0; k < 4; k++) d += 0.25f * day(u, h, v, k == 0 ? -1f : k == 1 ? 1f : 0f, 0.3f, k == 2 ? -1f : k == 3 ? 1f : 0f);
        o[0] = Noise.step(-0.5f, 0.9f, v);
        o[1] = Math.min(1f, d * 1.25f);
    }

    // ---- what is solid of it ----

    private static void block(float x0, float z0, float x1, float z1, float y0, float y1) { Solid.block(Math.min(x0, x1), F + Math.min(z0, z1), Math.max(x0, x1), F + Math.max(z0, z1), W + y0, W + y1); }

    static void solid(Town t, float drop) {
        float low = -1f - drop;
        block(0f, 0f, WIDE, DEEP, low, 0f);
        block(0f, 0f, WIDE, DEEP, HIGH, TOP);
        block(0f, 0f, DOOR - DOOR_HALF, WALL, -0.1f, HIGH);
        block(DOOR + DOOR_HALF, 0f, WIDE, WALL, -0.1f, HIGH);
        block(DOOR - DOOR_HALF, 0f, DOOR + DOOR_HALF, WALL, DOOR_HIGH, HIGH);
        block(0f, DEEP - WALL, WIDE, DEEP, -0.1f, HIGH);
        block(0f, 0f, WALL, DEEP, -0.1f, HIGH);
        block(WIDE - WALL, 0f, WIDE, DEEP, -0.1f, HIGH);
        // round the roof, open where the ladder comes up
        block(0f, 0f, WIDE, 0.22f, TOP, RAIL);
        block(0f, DEEP - 0.22f, WIDE, DEEP, TOP, RAIL);
        block(0f, 0f, 0.22f, DEEP, TOP, RAIL);
        block(WIDE - 0.22f, 0f, WIDE, 1.9f, TOP, RAIL);
        block(WIDE - 0.22f, 3.3f, WIDE, DEEP, TOP, RAIL);
        block(HEARTH_X - 0.8f, DEEP - 1.0f, HEARTH_X + 0.8f, DEEP - 0.2f, TOP, TOP + 1.9f);
        // the sofa, the hearth, the shelf, the table and its stool; the lamp; the sill with the pots; the tall plant
        block(SOFA_X - 1.95f, SOFA_Z - 0.95f, SOFA_X + 1.95f, SOFA_Z - 0.55f, 0f, 1.42f);
        block(SOFA_X - 1.95f, SOFA_Z - 0.55f, SOFA_X + 1.95f, SOFA_Z + 0.55f, 0f, SEAT);
        for (int s = -1; s <= 1; s += 2) block(SOFA_X + s * 1.62f, SOFA_Z - 0.55f, SOFA_X + s * 1.95f, SOFA_Z + 0.55f, 0f, 0.98f);
        block(HEARTH_X - 1.95f, DEEP - WALL - 1.0f, HEARTH_X + 1.95f, DEEP - WALL, 0f, HIGH);
        block(WIDE - WALL - 0.62f, 3.1f, WIDE - WALL, 8.3f, 0f, 4.7f);
        Solid.post(10.7f, F + 2.0f, 0.86f, W, W + 1.02f);
        Solid.post(8.95f, F + 1.75f, 0.3f, W, W + 0.62f);
        Solid.post(7.45f, F + 4.4f, 0.2f, W, W + 2.6f);
        Solid.post(1.0f, F + 8.75f, 0.45f, W, W + 2.6f);
        block(OPEN[VIEW][1], WALL, OPEN[VIEW][2], WALL + 0.5f, 0f, 0.62f);
        t.steps(DOOR - 1.35f, DOOR + 1.35f, W, F);
        t.climb(WIDE, -1f, W + TOP - 1.38f + 0.02f);
        for (int s = -1; s <= 1; s += 2) block(s < 0 ? 0.2f : DOOR + 1.75f, -1.25f, s < 0 ? DOOR - 1.75f : WIDE - 0.2f, -0.55f, low, 0.42f);
    }

    // ---- the light in it, worked out when it is built ----

    // its lamps: x, y, z, how strong
    private static final float[][] LAMPS = {{5.4f, 4.55f, 5.9f, 3.6f}, {7.45f, 2.35f, 4.4f, 1.1f}, {11.0f, 3.1f, 4.6f, 0.5f}, {11.0f, 3.1f, 6.8f, 0.5f}, {10.7f, 2.3f, 2.0f, 0.55f}};

    private static float glow(float x, float y, float z, float nx, float ny, float nz) {
        float g = 0.07f;
        for (int i = 0; i < LAMPS.length; i++) {
            float dx = LAMPS[i][0] - x, dy = LAMPS[i][1] - y, dz = LAMPS[i][2] - z, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-3f;
            g += LAMPS[i][3] * 0.80f * (0.28f + 0.72f * Math.max(0f, (dx * nx + dy * ny + dz * nz) / d)) / (1f + 0.42f * d * d);
        }
        return Math.min(1f, g);
    }

    /** How much of the sky a face there sees through the windows, and a little of what the walls throw back. */
    private static float day(float x, float y, float z, float nx, float ny, float nz) {
        float all = 0f;
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int w = (int) o[0];
            float du = (o[2] - o[1]) / 3f, dy = (o[4] - o[3]) / 2f, area = du * dy;
            for (int k = 0; k < 6; k++) {
                float u = o[1] + du * (k % 3 + 0.5f), q = o[3] + dy * (k / 3 + 0.5f);
                float px = w < 2 ? u : w == EAST ? 0.1f : WIDE - 0.1f, pz = w == FRONT ? 0.1f : w == BACK ? DEEP - 0.1f : u;
                float dx = px - x, dh = q - y, dz = pz - z, d2 = dx * dx + dh * dh + dz * dz + 0.15f, d = (float) Math.sqrt(d2);
                float a = (dx * nx + dh * ny + dz * nz) / d, b = Math.abs(w < 2 ? dz : dx) / d;
                if (a > 0f) all += area * a * b / (3.1416f * d2);
            }
        }
        return Math.min(1f, 0.10f + 3.4f * all);
    }

    // ---- what is seen of it ----

    private Mesh m;

    private void stuff(int layer, int color, float rough) { m.of(layer, color, rough, Mesh.ROOM); }

    private void face(float ax, float ay, float az, float ux, float uy, float uz, float vx, float vy, float vz, float cell) {
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-6f) return;
        nx /= l; ny /= l; nz /= l;
        float U = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), V = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        int n = Math.max(1, (int) Math.ceil(U / cell)), k = Math.max(1, (int) Math.ceil(V / cell)), first = m.verts;
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float a = i / (float) n, b = j / (float) k, x = ax + ux * a + vx * b, y = ay + uy * a + vy * b, z = az + uz * a + vz * b;
            m.open = glow(x, y, z, nx, ny, nz);
            m.day = day(x, y, z, nx, ny, nz);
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
        float x = x1 - x0, y = y1 - y0, z = z1 - z0, c = 1.6f;
        face(x0, y0, z1, x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z0, -x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z1, 0f, 0f, -z, 0f, y, 0f, c);
        face(x0, y0, z0, 0f, 0f, z, 0f, y, 0f, c);
        face(x0, y1, z1, x, 0f, 0f, 0f, 0f, -z, c);
        if (y0 > 0.02f) face(x0, y0, z0, x, 0f, 0f, 0f, 0f, z, c);
    }

    /** A soft thing: rounded, lit as its middle is. */
    private void soft(float x, float y, float z, float hx, float hy, float hz, float sharp, int n) {
        lit(x, y + hy * 0.6f, z);
        m.stone(x, W + y, F + z, hx, hy, hz, sharp, 0f, 1, n);
        m.open = 1f;
        m.day = 0f;
    }

    private void lit(float x, float y, float z) {
        float g = 0f, d = 0f;
        for (int k = 0; k < 5; k++) {
            float a = k == 0 ? 1f : k == 1 ? -1f : 0f, b = k == 4 ? 1f : 0f, c = k == 2 ? 1f : k == 3 ? -1f : 0f;
            g += 0.2f * glow(x, y, z, a, b, c);
            d += 0.2f * day(x, y, z, a, b, c);
        }
        m.open = g;
        m.day = d;
    }

    /** A flat piece of the wall with that number: along it from u0 to u1, from y0 to y1, so deep in from its outer face; looking in, or out. */
    private void piece(int wall, float u0, float u1, float y0, float y1, float deep, boolean in, float cell) {
        float u = u1 - u0, h = y1 - y0;
        if (u < 0.01f || h < 0.01f) return;
        boolean turn = (wall == FRONT || wall == FAR) == in;
        if (wall < 2) {
            float z = wall == FRONT ? deep : DEEP - deep;
            if (turn) face(u0, y0, z, u, 0f, 0f, 0f, h, 0f, cell); else face(u1, y0, z, -u, 0f, 0f, 0f, h, 0f, cell);
        } else {
            float x = wall == EAST ? deep : WIDE - deep;
            if (turn) face(x, y0, u0, 0f, 0f, u, 0f, h, 0f, cell); else face(x, y0, u1, 0f, 0f, -u, 0f, h, 0f, cell);
        }
    }

    /** All of a wall that is not an opening, from so far to so far along it, up from y0 to y1. */
    private void pieces(int wall, float a, float b, float y0, float y1, float deep, boolean in, float cell) {
        float[] us = new float[OPEN.length * 2 + 2], ys = new float[OPEN.length * 2 + 2];
        int n = 0, k = 0;
        us[n++] = a;
        us[n++] = b;
        ys[k++] = y0;
        ys[k++] = y1;
        for (int i = 0; i < OPEN.length; i++) if (OPEN[i][0] == wall) {
            for (int e = 1; e < 3; e++) if (OPEN[i][e] > a && OPEN[i][e] < b) us[n++] = OPEN[i][e];
            for (int e = 3; e < 5; e++) if (OPEN[i][e] > y0 && OPEN[i][e] < y1) ys[k++] = OPEN[i][e];
        }
        java.util.Arrays.sort(us, 0, n);
        java.util.Arrays.sort(ys, 0, k);
        for (int j = 0; j + 1 < k; j++) {
            // as long pieces as may be between the holes
            float from = us[0];
            for (int i = 0; i + 1 < n; i++) {
                float u = (us[i] + us[i + 1]) * 0.5f, y = (ys[j] + ys[j + 1]) * 0.5f;
                boolean hole = false;
                for (int o = 0; o < OPEN.length && !hole; o++) hole = OPEN[o][0] == wall && u > OPEN[o][1] && u < OPEN[o][2] && y > OPEN[o][3] && y < OPEN[o][4];
                if (hole) { piece(wall, from, us[i], ys[j], ys[j + 1], deep, in, cell); from = us[i + 1]; }
            }
            piece(wall, from, us[n - 1], ys[j], ys[j + 1], deep, in, cell);
        }
    }

    /** A bar lying in the plane of a wall, so deep from its outer face, so thick. */
    private void bar(int wall, float u0, float u1, float y0, float y1, float d0, float d1) {
        if (wall == FRONT) box(u0, y0, d0, u1, y1, d1);
        else if (wall == BACK) box(u0, y0, DEEP - d1, u1, y1, DEEP - d0);
        else if (wall == EAST) box(d0, y0, u0, d1, y1, u1);
        else box(WIDE - d1, y0, u0, WIDE - d0, y1, u1);
    }

    /** All of it into t: from afar, whole, and what is only made out close by. */
    static void draw(Town t, float drop) {
        Home h = new Home();
        h.m = t.m;
        h.shell(t, drop);
        h.m = t.near;
        h.inside();
        h.things();
    }

    /** The walls, the roof, what is on them. */
    private void shell(Town t, float drop) {
        outside(1f);
        t.stands(0f, WIDE, W, F, CREAM);
        // the bands: at the foot, between the storeys, under the roof
        m.of(Mesh.PLASTER, WHITE, 0.85f, Mesh.DULL);
        for (int wall = 0; wall < 4; wall++) {
            float from = -0.09f, l = (wall < 2 ? WIDE : DEEP) + 0.09f;
            for (int i = 0; i < OPEN.length; i++) if (OPEN[i][0] == wall && OPEN[i][3] < 3.4f && OPEN[i][4] > 3.6f) { out(wall, from, OPEN[i][1] - 0.14f, 3.42f, 3.62f, 0.09f); from = OPEN[i][2] + 0.14f; }
            out(wall, from, l, 3.42f, 3.62f, 0.09f);
        }
        band(6.42f, 6.60f, 0.10f);
        band(6.86f, 7.06f, 0.30f);
        band(7.56f, 7.66f, 0.08f);
        m.of(Mesh.GRANITE, 0xD5CBB8, 0.8f, Mesh.DULL);
        m.quad(0.2f, W + TOP, F + DEEP - 0.2f, WIDE - 0.2f, W + TOP, F + DEEP - 0.2f, WIDE - 0.2f, W + TOP, F + 0.2f, 0.2f, W + TOP, F + 0.2f);
        // a ring on the roof, for something that is not there yet
        m.of(Mesh.PLASTER, 0xE9DFC8, 0.8f, Mesh.DULL);
        for (int i = 0; i < 40; i++) {
            float a = 6.2832f * i / 40f, b = 6.2832f * (i + 1) / 40f, cx = WIDE * 0.5f, cz = F + 4.3f, y = W + TOP + 0.006f;
            m.quad(cx + 3.1f * M4.cos(a), y, cz + 3.1f * M4.sin(a), cx + 2.8f * M4.cos(a), y, cz + 2.8f * M4.sin(a), cx + 2.8f * M4.cos(b), y, cz + 2.8f * M4.sin(b), cx + 3.1f * M4.cos(b), y, cz + 3.1f * M4.sin(b));
        }
        // the rail's inner side; the chimney
        t.plaster(Town.mix(CREAM, 0xBFA98C, 0.3f));
        solidBox(0.0f, TOP, 0.0f, 0.22f, RAIL, DEEP);
        solidBox(0.0f, TOP, 0.0f, WIDE, RAIL, 0.22f);
        solidBox(0.0f, TOP, DEEP - 0.22f, WIDE, RAIL, DEEP);
        solidBox(WIDE - 0.22f, TOP, 0.0f, WIDE, RAIL, 1.9f);
        solidBox(WIDE - 0.22f, TOP, 3.3f, WIDE, RAIL, DEEP);
        solidBox(HEARTH_X - 0.8f, TOP, DEEP - 1.0f, HEARTH_X + 0.8f, TOP + 1.7f, DEEP - 0.2f);
        m.of(Mesh.TILES, 0xC4643F, 0.8f, Mesh.DULL);
        solidBox(HEARTH_X - 0.92f, TOP + 1.7f, DEEP - 1.12f, HEARTH_X + 0.92f, TOP + 1.88f, DEEP - 0.08f);
        t.steps(DOOR - 1.35f, DOOR + 1.35f, W, F);
        t.climb(WIDE, -1f, W + TOP - 1.36f);
        // round each opening a frame of stone; shutters folded back beside those of the front and the back
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int wall = (int) o[0];
            float a = o[1], b = o[2], y0 = o[3], y1 = o[4], e = i == 0 ? 0.24f : 0.14f;
            m.of(Mesh.GRANITE, 0xE6DCC8, 0.8f, Mesh.DULL);
            out(wall, a - e, a, y0, y1 + e, 0.07f);
            out(wall, b, b + e, y0, y1 + e, 0.07f);
            out(wall, a, b, y1, y1 + e, 0.07f);
            if (i > 0) out(wall, a - e - 0.05f, b + e + 0.05f, y0 - 0.14f, y0, 0.16f);
            // by the door, where the plate is, no shutter
            if (i > 0 && i != VIEW) for (int s = i == BY_DOOR ? 1 : 0; s < 2; s++) {
                float u0 = s == 0 ? a - e - 0.68f : b + e + 0.03f, u1 = u0 + 0.65f;
                m.of(Mesh.WOOD, Town.TURQUOISE, 0.6f, Mesh.DULL);
                out(wall, u0, u1, y0, y1, 0.045f);
                m.shade(0.72f);
                Mesh all = m;
                m = t.near;
                m.of(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0x103A38, 0.3f), 0.6f, Mesh.DULL);
                for (float y = y0 + 0.10f; y < y1 - 0.12f; y += 0.13f) out(wall, u0 + 0.07f, u1 - 0.07f, y, y + 0.05f, 0.062f);
                m = all;
            }
        }
        // over the door, a coral awning on two iron arms; a lantern on either side
        m.of(Mesh.PLASTER, CORAL, 0.8f, Mesh.CLOTH);
        float ax = DOOR - 1.6f, bx = DOOR + 1.6f, ay = W + 3.95f, by = W + 3.42f, bz = F - 1.45f;
        m.quad(bx, by, bz, ax, by, bz, ax, ay, F - 0.02f, bx, ay, F - 0.02f);
        m.quad(ax, by - 0.02f, bz, bx, by - 0.02f, bz, bx, ay - 0.02f, F - 0.02f, ax, ay - 0.02f, F - 0.02f);
        m.shade(0.85f);
        m.quad(bx, by - 0.24f, bz, ax, by - 0.24f, bz, ax, by, bz, bx, by, bz);
        m.quad(ax, by - 0.24f, bz + 0.01f, bx, by - 0.24f, bz + 0.01f, bx, by, bz + 0.01f, ax, by, bz + 0.01f);
        for (int s = -1; s <= 1; s += 2) {
            float x = DOOR + s * 1.58f;
            m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
            m.pipe(new float[]{x, by, bz + 0.03f, 0.02f, x, W + 3.05f, F - 0.02f, 0.02f}, 5);
            float lx = DOOR + s * 1.72f, lz = F - 0.26f;
            m.box(lx - 0.02f, W + 2.62f, lz, lx + 0.02f, W + 2.66f, F);
            m.lathe(lx, lz, new float[]{0.13f, W + 2.56f, 0.04f, W + 2.68f, 0f, W + 2.69f}, 8);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(lx, lz, new float[]{0.0f, W + 2.26f, 0.07f, W + 2.28f, 0.095f, W + 2.56f}, 8);
        }
        // a bed of green along the front, a low edge of stone to it
        java.util.Random r = new java.util.Random(12);
        for (int s = -1; s <= 1; s += 2) {
            float a = s < 0 ? 0.2f : DOOR + 1.75f, b = s < 0 ? DOOR - 1.75f : WIDE - 0.2f, g = Math.min(t.ground(a, F - 1f), t.ground(b, F - 1f)) - W - 0.3f;
            m.of(Mesh.ROCK, 0xCFC4AE, 0.9f, Mesh.DULL);
            solidBox(a, g, -1.25f, b, 0.30f, -0.55f);
            m.of(Mesh.GRASS, 0x4E7A3C, 0.8f, Mesh.LEAF);
            for (float x = a + 0.3f; x < b - 0.2f; x += 0.42f) {
                m.shade(1f).tint(r.nextInt(3) == 0 ? 0x5E8A44 : 0x44703A);
                m.stone(x, W + 0.42f + 0.06f * r.nextFloat(), F - 0.9f, 0.30f, 0.27f, 0.32f, 2.2f, 0.18f, r.nextInt(99), 6);
            }
            Mesh all = m;
            m = t.near;
            for (float x = a + 0.3f; x < b - 0.2f; x += 0.17f) {
                m.of(Mesh.GRASS, r.nextInt(3) == 0 ? 0xF6EBDD : r.nextInt(2) == 0 ? CORAL : 0xF0B84A, 0.7f, Mesh.LEAF);
                m.stone(x, W + 0.64f + 0.12f * r.nextFloat(), F - 0.9f + 0.5f * (r.nextFloat() - 0.5f), 0.045f, 0.035f, 0.045f, 2f, 0f, 1, 4);
            }
            m = all;
        }
    }

    private void band(float y0, float y1, float out) {
        solidBox(-out, y0, -out, WIDE + out, y1, 0.01f);
        solidBox(-out, y0, DEEP - 0.01f, WIDE + out, y1, DEEP + out);
        solidBox(-out, y0, 0f, 0.01f, y1, DEEP);
        solidBox(WIDE - 0.01f, y0, 0f, WIDE + out, y1, DEEP);
    }

    private void solidBox(float x0, float y0, float z0, float x1, float y1, float z1) { m.box(x0, W + y0, F + z0, x1, W + y1, F + z1); }

    /** A slab on the outside of a wall. */
    private void out(int wall, float u0, float u1, float y0, float y1, float d) {
        if (wall == FRONT) solidBox(u0, y0, -d, u1, y1, 0.01f);
        else if (wall == BACK) solidBox(u0, y0, DEEP - 0.01f, u1, y1, DEEP + d);
        else if (wall == EAST) solidBox(-d, y0, u0, 0.01f, y1, u1);
        else solidBox(WIDE - 0.01f, y0, u0, WIDE + d, y1, u1);
    }

    /** Its outer faces with the holes in them, and the holes' depth. */
    private void outside(float far) {
        for (int wall = 0; wall < 4; wall++) {
            float l = wall < 2 ? WIDE : DEEP;
            for (int s = 0; s < 2; s++) {
                m.of(Mesh.PLASTER, s == 0 ? STONE : CREAM, 0.9f, Mesh.DULL);
                plain(wall, l, s == 0 ? 0f : 3.5f, s == 0 ? 3.5f : RAIL);
            }
        }
    }

    /** As pieces(), of a stuff for out of doors. */
    private void plain(int wall, float l, float y0, float y1) {
        int from = m.verts;
        pieces(wall, 0f, l, y0, y1, 0f, false, 99f);
        // out of doors nothing is kept from it
        for (int i = from; i < m.verts; i++) { m.v.put(i * Mesh.BYTES + 19, (byte) 255); m.v.put(i * Mesh.BYTES + 23, (byte) 0); }
    }

    /** The same house for afar, and what throws its shadow: with the windows open in it. */
    static void silhouette(Lot a, Mesh walls, Mesh cast) {
        Home h = new Home();
        h.m = walls;
        float[] at = new float[16], keep = walls.at;
        M4.place(at, a.x + M4.sin(a.yaw) * F, a.floor - W, a.z - M4.cos(a.yaw) * F, a.yaw, 0f, 0f);
        walls.at = cast.at = at;
        h.outside(0f);
        walls.of(Mesh.PLASTER, STONE, 0.9f, Mesh.DULL);
        float foot = a.low - a.floor - 0.8f;
        h.solidBox(0f, foot, 0f, WIDE, 0.005f, DEEP);
        walls.of(Mesh.GRANITE, 0xD5CBB8, 0.8f, Mesh.DULL);
        h.solidBox(0f, TOP - 0.05f, 0f, WIDE, TOP, DEEP);
        walls.of(Mesh.PLASTER, WHITE, 0.85f, Mesh.DULL);
        h.band(6.86f, 7.06f, 0.30f);
        walls.of(Mesh.PLASTER, Town.mix(CREAM, 0xBFA98C, 0.3f), 0.9f, Mesh.DULL);
        h.solidBox(HEARTH_X - 0.8f, TOP, DEEP - 1.0f, HEARTH_X + 0.8f, TOP + 1.8f, DEEP - 0.2f);
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int wall = (int) o[0];
            if (i == 0) walls.of(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0x3A2A1E, 0.25f), 0.55f, Mesh.DULL); else walls.of(Mesh.PLASTER, 0x60A040, 0.06f, Mesh.GLASS);
            h.piece(wall, o[1], o[2], o[3], o[4], 0.10f, false, 99f);
            if (i == 0 || i == VIEW) continue;
            walls.of(Mesh.WOOD, Town.TURQUOISE, 0.6f, Mesh.DULL);
            for (int s = i == BY_DOOR ? 1 : 0; s < 2; s++) h.out(wall, s == 0 ? o[1] - 0.82f : o[2] + 0.17f, s == 0 ? o[1] - 0.17f : o[2] + 0.82f, o[3], o[4], 0.045f);
        }
        walls.of(Mesh.PLASTER, CORAL, 0.8f, Mesh.CLOTH);
        walls.quad(DOOR + 1.6f, W + 3.42f, F - 1.45f, DOOR - 1.6f, W + 3.42f, F - 1.45f, DOOR - 1.6f, W + 3.95f, F, DOOR + 1.6f, W + 3.95f, F);
        h.m = cast;
        cast.of(Mesh.PLASTER, 0xFFFFFF, 1f, Mesh.DULL);
        for (int wall = 0; wall < 4; wall++) h.pieces(wall, 0f, wall < 2 ? WIDE : DEEP, 0f, RAIL, 0.2f, false, 99f);
        h.solidBox(0f, TOP - 0.1f, 0f, WIDE, TOP, DEEP);
        walls.at = cast.at = keep;
    }

    /** The panes in all its windows, where they are in the world. */
    static Mesh panes() {
        Home h = new Home();
        h.m = new Mesh();
        float[] at = new float[16];
        M4.place(at, lot.x + M4.sin(lot.yaw) * F, lot.floor - W, lot.z - M4.cos(lot.yaw) * F, lot.yaw, 0f, 0f);
        h.m.at = at;
        h.m.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
        for (int i = 1; i < OPEN.length; i++) h.piece((int) OPEN[i][0], OPEN[i][1], OPEN[i][2], OPEN[i][3], OPEN[i][4], 0.17f, false, 99f);
        return h.m.trim();
    }

    /** One of the two leaves of its door, hung at 0: to that side. */
    static Mesh leaf(float way) {
        Mesh m = new Mesh();
        float w = DOOR_HALF - 0.012f, p = Math.min(0f, way * w), q = Math.max(0f, way * w), l = DOOR_HIGH - 0.02f;
        m.of(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0x2A3A34, 0.25f), 0.55f, Mesh.DULL);
        m.box(p, 0.01f, -0.075f, q, l, 0f);
        m.shade(1.15f);
        for (int k = 0; k < 3; k++) m.box(p + 0.13f, 0.18f + 0.93f * k, -0.10f, q - 0.13f, 0.97f + 0.93f * k, 0.018f);
        m.of(Mesh.PLASTER, 0xB08A48, 0.35f, Mesh.METAL);
        float h = way * (w - 0.10f);
        m.box(h - 0.02f, 1.15f, -0.15f, h + 0.02f, 1.50f, -0.10f);
        m.box(h - 0.02f, 1.15f, 0.018f, h + 0.02f, 1.50f, 0.07f);
        return m.trim();
    }

    // ---- within ----

    private void inside() {
        float a = WALL, b = WIDE - WALL, c = WALL, d = DEEP - WALL;
        // the floor: broad boards, by turns
        java.util.Random r = new java.util.Random(5);
        int n = 26;
        for (int i = 0; i < n; i++) {
            float z0 = c + (d - c) * i / n, z = (d - c) / n - 0.008f, x = a;
            while (x < b - 0.01f) {
                float l = Math.min(b - x, 1.7f + 1.6f * r.nextFloat());
                if (b - x - l < 0.6f) l = b - x;
                stuff(Mesh.WOOD, Town.mix(0xB98A58, 0x8E6238, r.nextFloat() * 0.8f), 0.42f);
                face(x, 0.004f, z0 + z, l - 0.006f, 0f, 0f, 0f, 0f, -z, 0.8f);
                x += l;
            }
        }
        stuff(Mesh.WOOD, 0x3A2818, 0.9f);
        face(a, 0.001f, d, b - a, 0f, 0f, 0f, 0f, c - d, 1.5f);
        // the walls: sage to the height of a table, plaster over that; a rail between, a board at the foot
        for (int wall = 0; wall < 4; wall++) {
            float u0 = wall < 2 ? a : c, u1 = wall < 2 ? b : d;
            stuff(Mesh.PLASTER, SAGE, 0.6f);
            pieces(wall, u0, u1, 0f, 1.18f, WALL, true, 0.8f);
            stuff(Mesh.PLASTER, 0xF2E9D6, 0.9f);
            pieces(wall, u0, u1, 1.18f, HIGH, WALL, true, 0.9f);
            stuff(Mesh.WOOD, WHITE, 0.6f);
            for (int k = 0; k < 2; k++) {
                float y0 = k == 0 ? 0f : 1.15f, y1 = k == 0 ? 0.20f : 1.23f, from = u0;
                float[][] gaps = gaps(wall, y0, y1);
                for (int g = 0; g <= gaps.length; g++) {
                    float to = g < gaps.length ? gaps[g][1] : u1;
                    if (to - from > 0.02f) bar(wall, from, to, y0, y1, WALL, WALL + 0.035f);
                    if (g < gaps.length) from = gaps[g][2];
                }
            }
        }
        // how thick the walls are, in each opening; the frames; a board to stand things on
        for (int i = 0; i < OPEN.length; i++) {
            float[] o = OPEN[i];
            int wall = (int) o[0];
            float u0 = o[1], u1 = o[2], y0 = o[3], y1 = o[4];
            stuff(Mesh.PLASTER, 0xEFE6D4, 0.85f);
            depth(wall, u0, u1, y0, y1);
            if (i == 0) continue;
            stuff(Mesh.WOOD, WHITE, 0.55f);
            float f = i == VIEW ? 0.085f : 0.06f;
            bar(wall, u0, u0 + f, y0, y1, 0.12f, 0.22f);
            bar(wall, u1 - f, u1, y0, y1, 0.12f, 0.22f);
            bar(wall, u0, u1, y0, y0 + f, 0.12f, 0.22f);
            bar(wall, u0, u1, y1 - f, y1, 0.12f, 0.22f);
            int across = i == VIEW ? 3 : 2;
            for (int k = 1; k < across; k++) { float u = u0 + (u1 - u0) * k / across; bar(wall, u - 0.035f, u + 0.035f, y0, y1, 0.135f, 0.205f); }
            if (y1 - y0 > 4f) bar(wall, u0, u1, 3.95f, 4.03f, 0.13f, 0.21f); else bar(wall, u0, u1, y1 - 0.62f, y1 - 0.57f, 0.14f, 0.20f);
        }
        // the ceiling, its beams
        stuff(Mesh.PLASTER, 0xF5EEDF, 0.9f);
        face(a, HIGH, c, b - a, 0f, 0f, 0f, 0f, d - c, 1.0f);
        stuff(Mesh.WOOD, 0x8A6240, 0.7f);
        for (int k = 0; k < 5; k++) { float z = 1.5f + 1.75f * k; box(a, HIGH - 0.30f, z - 0.13f, b, HIGH, z + 0.13f); }
        box(a, HIGH - 0.42f, c, a + 0.12f, HIGH - 0.30f, d);
        box(b - 0.12f, HIGH - 0.42f, c, b, HIGH - 0.30f, d);
        // another door, to where one sleeps: shut
        stuff(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0x2A3A34, 0.35f), 0.55f);
        bar(FAR, 0.75f, 2.35f, 0f, 3.0f, WALL, WALL + 0.05f);
        stuff(Mesh.WOOD, WHITE, 0.6f);
        bar(FAR, 0.60f, 0.75f, 0f, 3.15f, WALL, WALL + 0.09f);
        bar(FAR, 2.35f, 2.50f, 0f, 3.15f, WALL, WALL + 0.09f);
        bar(FAR, 0.55f, 2.55f, 3.0f, 3.18f, WALL, WALL + 0.10f);
        stuff(Mesh.WOOD, Town.mix(Town.TURQUOISE, 0xFFFFFF, 0.10f), 0.55f);
        for (int k = 0; k < 3; k++) for (int s = 0; s < 2; s++) bar(FAR, 0.86f + 0.74f * s, 1.50f + 0.74f * s, 0.20f + 0.93f * k, 0.98f + 0.93f * k, WALL + 0.05f, WALL + 0.066f);
        stuff(Mesh.PLASTER, 0xC79A48, 0.35f);
        bar(FAR, 2.18f, 2.26f, 1.2f, 1.45f, WALL + 0.05f, WALL + 0.12f);
    }

    /** Where a strip along a wall is broken off: by its openings that reach so low, by the hearth; in order. */
    private static float[][] gaps(int wall, float y0, float y1) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        for (int i = 0; i < OPEN.length; i++) if (OPEN[i][0] == wall && OPEN[i][3] < y1 && OPEN[i][4] > y0) l.add(OPEN[i]);
        if (wall == BACK) l.add(new float[]{BACK, HEARTH_X - 1.95f, HEARTH_X + 1.95f});
        for (int i = 0; i < l.size(); i++) for (int k = i + 1; k < l.size(); k++) if (l.get(k)[1] < l.get(i)[1]) { float[] a = l.get(i); l.set(i, l.get(k)); l.set(k, a); }
        return l.toArray(new float[0][]);
    }

    /** The four sides of a hole through a wall. */
    private void depth(int wall, float u0, float u1, float y0, float y1) {
        float t = WALL, l = u1 - u0, h = y1 - y0;
        if (wall < 2) {
            float z0 = wall == FRONT ? 0f : DEEP - t;
            face(u0, y0, z0 + t, 0f, 0f, -t, 0f, h, 0f, 0.8f);
            face(u1, y0, z0, 0f, 0f, t, 0f, h, 0f, 0.8f);
            face(u0, y0 + 0.004f, z0 + t, l, 0f, 0f, 0f, 0f, -t, 0.8f);
            face(u0, y1, z0, l, 0f, 0f, 0f, 0f, t, 0.8f);
        } else {
            float x0 = wall == EAST ? 0f : WIDE - t;
            face(x0, y0, u0, t, 0f, 0f, 0f, h, 0f, 0.8f);
            face(x0 + t, y0, u1, -t, 0f, 0f, 0f, h, 0f, 0.8f);
            face(x0, y0, u1, t, 0f, 0f, 0f, 0f, -l, 0.8f);
            face(x0, y1, u0, t, 0f, 0f, 0f, 0f, l, 0.8f);
        }
    }

    private void lathe(float x, float z, float[] line, int n) {
        lit(x, line[1] + 0.2f, z);
        float[] l = line.clone();
        for (int i = 1; i < l.length; i += 2) l[i] += W;
        m.lathe(x, F + z, l, n);
        m.open = 1f;
        m.day = 0f;
    }

    private void things() {
        rug();
        sofa();
        hearth();
        shelf();
        table();
        sill();
        lamps();
        // a tall plant in the corner by the window
        stuff(Mesh.TILES, 0xB8623E, 0.8f);
        lathe(1.0f, 8.75f, new float[]{0.28f, 0f, 0.40f, 0.10f, 0.46f, 0.62f, 0.49f, 0.66f, 0.44f, 0.68f, 0.40f, 0.62f, 0f, 0.60f}, 16);
        java.util.Random r = new java.util.Random(31);
        for (int k = 0; k < 13; k++) leafy(1.0f, 0.6f, 8.75f, k * 2.4f, 0.9f + 1.5f * r.nextFloat(), 0.55f + 0.5f * r.nextFloat(), 0.17f, 0x4C7F46);
        // two pictures beside the table: the pier, the lighthouse, in flat colours
        for (int k = 0; k < 2; k++) {
            float u = k == 0 ? 6.18f : 9.27f, y = 2.15f;
            stuff(Mesh.WOOD, 0x6E4A2C, 0.5f);
            bar(FRONT, u - 0.30f, u + 0.30f, y - 0.42f, y + 0.42f, WALL, WALL + 0.04f);
            stuff(Mesh.PLASTER, 0xBFD8DC, 0.8f);
            bar(FRONT, u - 0.25f, u + 0.25f, y - 0.05f, y + 0.37f, WALL + 0.04f, WALL + 0.044f);
            stuff(Mesh.PLASTER, k == 0 ? 0x3E8C96 : 0xD9B777, 0.8f);
            bar(FRONT, u - 0.25f, u + 0.25f, y - 0.37f, y - 0.05f, WALL + 0.04f, WALL + 0.044f);
            stuff(Mesh.PLASTER, k == 0 ? 0xE2735A : 0xF5EEDF, 0.8f);
            if (k == 0) bar(FRONT, u - 0.12f, u + 0.10f, y - 0.09f, y - 0.03f, WALL + 0.044f, WALL + 0.047f); else bar(FRONT, u + 0.04f, u + 0.12f, y - 0.10f, y + 0.24f, WALL + 0.044f, WALL + 0.047f);
        }
    }

    /** A long leaf that rises and hangs over: from a place, that way round, so high, so far out. */
    private void leafy(float x, float y, float z, float way, float high, float out, float wide, int color) {
        float c = M4.cos(way), s = M4.sin(way);
        int n = 6, last = -1;
        stuff(Mesh.GRASS, color, 0.6f);
        for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {
            float u = i / (float) n, d = out * u * (0.35f + 0.65f * u), h = y + high * (float) Math.sin(1.9f * u) * 1.05f, w = wide * (float) Math.sin(3.0f * Math.min(1f, 0.12f + 0.9f * u));
            float px = x + c * d, pz = z + s * d, sg = side == 0 ? 1f : -1f;
            lit(px, h, pz);
            int a = m.corner(px - s * w, W + h + 0.02f, F + pz + c * w, c * 0.4f * sg, sg, s * 0.4f * sg, 0f, u * 3f);
            m.corner(px + s * w, W + h + 0.02f, F + pz - c * w, c * 0.4f * sg, sg, s * 0.4f * sg, 1f, u * 3f);
            if (i > 0) { m.tri(a - 2, a - 1, a + 1); m.tri(a - 2, a + 1, a); }
        }
        m.open = 1f;
        m.day = 0f;
    }

    private void rug() {
        float x0 = 3.1f, x1 = 6.9f, z0 = 5.0f, z1 = 7.9f;
        int[] c = {0x8C3E34, 0xE3D3B0, 0x2F6E74, 0xB9573F};
        for (int k = 0; k < 4; k++) {
            float e = 0.16f * k + (k == 3 ? 0.12f : 0f);
            stuff(Mesh.PLASTER, c[k], 0.95f);
            float y = 0.018f + 0.003f * k;
            face(x0 + e, y, z1 - e, x1 - x0 - 2 * e, 0f, 0f, 0f, 0f, z0 - z1 + 2 * e, 0.5f);
        }
        stuff(Mesh.PLASTER, 0xE3D3B0, 0.95f);
        for (int i = 0; i < 5; i++) {
            float x = x0 + 0.95f + i * 0.475f, z = 6.45f, y = 0.031f;
            float g = glow(x, y, z, 0f, 1f, 0f), d = day(x, y, z, 0f, 1f, 0f);
            m.open = g;
            m.day = d;
            int a = m.corner(x, W + y, F + z + 0.34f, 0f, 1f, 0f, 0f, 0f), b = m.corner(x + 0.18f, W + y, F + z, 0f, 1f, 0f, 1f, 0f), e = m.corner(x, W + y, F + z - 0.34f, 0f, 1f, 0f, 0f, 1f), f = m.corner(x - 0.18f, W + y, F + z, 0f, 1f, 0f, 1f, 1f);
            m.tri(a, b, e);
            m.tri(a, e, f);
        }
        m.open = 1f;
        m.day = 0f;
    }

    private void sofa() {
        float x = SOFA_X, z = SOFA_Z;
        int cloth = 0x3F6F72, worn = 0x4B7D7E;
        stuff(Mesh.WOOD, DARK, 0.6f);
        for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) box(x + s * 1.75f - 0.05f, 0f, z + e * 0.65f - 0.05f - 0.15f, x + s * 1.75f + 0.05f, 0.16f, z + e * 0.65f + 0.05f - 0.15f);
        stuff(Mesh.PLASTER, Town.mix(cloth, 0x101818, 0.25f), 0.95f);
        soft(x, 0.28f, z - 0.18f, 1.93f, 0.15f, 0.76f, 8f, 12);
        stuff(Mesh.PLASTER, cloth, 0.95f);
        soft(x, 0.86f, z - 0.78f, 1.93f, 0.60f, 0.20f, 5f, 12);
        for (int s = -1; s <= 1; s += 2) {
            soft(x + s * 1.79f, 0.62f, z - 0.16f, 0.19f, 0.37f, 0.74f, 4.5f, 11);
            stuff(Mesh.PLASTER, worn, 0.95f);
            soft(x + s * 0.79f, 0.48f, z - 0.02f, 0.785f, 0.125f, 0.58f, 5f, 12);
            soft(x + s * 0.79f, 0.98f, z - 0.55f, 0.76f, 0.40f, 0.13f, 4f, 12);
            stuff(Mesh.PLASTER, cloth, 0.95f);
        }
        // two cushions, a blanket thrown over an arm
        stuff(Mesh.PLASTER, CORAL, 0.95f);
        soft(x - 1.28f, 0.86f, z - 0.30f, 0.26f, 0.25f, 0.10f, 2.8f, 9);
        stuff(Mesh.PLASTER, 0xE7C66E, 0.95f);
        soft(x + 1.30f, 0.84f, z - 0.28f, 0.24f, 0.24f, 0.10f, 2.8f, 9);
        stuff(Mesh.PLASTER, 0xE9DDC4, 0.95f);
        soft(x + 1.80f, 0.80f, z + 0.10f, 0.225f, 0.225f, 0.30f, 6f, 9);
        stuff(Mesh.PLASTER, 0xB9573F, 0.95f);
        for (int k = 0; k < 2; k++) soft(x + 1.80f, 0.80f, z - 0.06f + 0.30f * k, 0.229f, 0.229f, 0.03f, 6f, 9);
    }

    private void hearth() {
        float x = HEARTH_X, z = DEEP - WALL, d = 1.0f;
        // the breast, up to the ceiling, narrower as it goes up
        stuff(Mesh.PLASTER, 0xEFE4CE, 0.9f);
        box(x - 1.55f, 2.75f, z - 0.72f, x + 1.55f, HIGH, z);
        // two piers and a head of cut stone, a mantel; within, dark brick
        stuff(Mesh.GRANITE, 0xD9CDB8, 0.75f);
        box(x - 1.95f, 0f, z - d, x - 1.25f, 2.35f, z);
        box(x + 1.25f, 0f, z - d, x + 1.95f, 2.35f, z);
        box(x - 1.95f, 2.0f, z - d, x + 1.95f, 2.62f, z);
        stuff(Mesh.GRANITE, 0xE6DCC8, 0.7f);
        box(x - 2.12f, 2.62f, z - d - 0.16f, x + 2.12f, 2.80f, z);
        box(x - 0.28f, 2.02f, z - d - 0.07f, x + 0.28f, 2.62f, z - d);
        stuff(Mesh.TILES, 0x9C5A42, 0.95f);
        face(x - 1.25f, 0f, z - 0.03f + 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f);
        face(x + 1.25f, 0.03f, z - 0.06f, -2.5f, 0f, 0f, 0f, 1.97f, 0f, 0.7f);
        face(x - 1.25f, 0.03f, z - 0.06f, 0f, 0f, 0.06f - d, 0f, 1.97f, 0f, 0.7f);
        face(x + 1.25f, 0.03f, z - d, 0f, 0f, d - 0.06f, 0f, 1.97f, 0f, 0.7f);
        stuff(Mesh.GRANITE, 0x8C8276, 0.8f);
        box(x - 2.05f, 0f, z - d - 0.55f, x + 2.05f, 0.06f, z);
        // laid ready, and never lit: clean logs on iron dogs, kindling, a basket of more
        stuff(Mesh.PLASTER, 0x24211F, 0.6f);
        for (int s = -1; s <= 1; s += 2) { box(x + s * 0.55f - 0.03f, 0.06f, z - 0.85f, x + s * 0.55f + 0.03f, 0.18f, z - 0.2f); box(x + s * 0.55f - 0.035f, 0.06f, z - 0.90f, x + s * 0.55f + 0.035f, 0.48f, z - 0.83f); }
        int[] bark = {0x9A7048, 0xB0865A, 0x86603C};
        for (int k = 0; k < 6; k++) {
            float y = k < 3 ? 0.28f : k < 5 ? 0.47f : 0.65f, q = z - 0.30f - (k < 3 ? 0.20f * k : k < 5 ? 0.10f + 0.20f * (k - 3) : 0.20f), l = 0.80f - 0.06f * (k % 3);
            stuff(Mesh.WOOD, bark[k % 3], 0.9f);
            lit(x, y, q - 0.5f);
            m.pipe(new float[]{x - l, W + y, F + q, 0.095f, x + l, W + y + 0.02f, F + q + 0.02f, 0.10f}, 9);
            stuff(Mesh.WOOD, 0xE0BD88, 0.9f);
            for (int s = -1; s <= 1; s += 2) soft(x + s * l, y + (s > 0 ? 0.02f : 0f), q, 0.012f, 0.088f, 0.088f, 2f, 7);
        }
        m.open = 1f;
        m.day = 0f;
        stuff(Mesh.WOOD, 0xA8834E, 0.9f);
        lathe(x + 2.45f, z - 0.55f, new float[]{0.28f, 0f, 0.34f, 0.22f, 0.36f, 0.44f, 0.33f, 0.45f, 0.30f, 0.25f, 0f, 0.2f}, 14);
        for (int k = 0; k < 5; k++) { stuff(Mesh.WOOD, bark[k % 3], 0.9f); lit(x + 2.45f, 0.8f, z - 0.6f); m.pipe(new float[]{x + 2.33f + 0.07f * k, W + 0.2f, F + z - 0.62f + 0.05f * (k % 3), 0.055f, x + 2.28f + 0.09f * k, W + 0.86f, F + z - 0.60f + 0.05f * (k % 3), 0.05f}, 7); }
        m.open = 1f;
        m.day = 0f;
        // on the mantel: a clock, two jugs
        stuff(Mesh.WOOD, 0x6E4A2C, 0.5f);
        soft(x, 3.06f, z - 0.88f, 0.26f, 0.26f, 0.09f, 3.2f, 12);
        stuff(Mesh.PLASTER, 0xF5EEDF, 0.6f);
        soft(x, 3.08f, z - 0.965f, 0.18f, 0.18f, 0.012f, 2f, 14);
        stuff(Mesh.PLASTER, 0x1E1B19, 0.6f);
        box(x - 0.008f, 3.08f, z - 0.985f, x + 0.008f, 3.21f, z - 0.978f);
        box(x - 0.10f, 3.072f, z - 0.985f, x + 0.0f, 3.088f, z - 0.978f);
        for (int s = -1; s <= 1; s += 2) {
            stuff(Mesh.PLASTER, s < 0 ? 0x2F7E86 : 0xD9B25C, 0.3f);
            lathe(x + s * 1.35f, z - 0.85f, new float[]{0.10f, 2.80f, 0.17f, 2.92f, 0.16f, 3.08f, 0.08f, 3.22f, 0.10f, 3.30f, 0.085f, 3.30f, 0.06f, 3.2f}, 14);
        }
    }

    /** The shelf: sixteen places, all of them empty; in one a little stand, a lamp over it. */
    private void shelf() {
        float x1 = WIDE - WALL, x0 = x1 - 0.60f, z0 = 3.1f, z1 = 8.3f, top = 4.7f;
        int n = 4, k = 4;
        stuff(Mesh.WOOD, 0x7E5636, 0.55f);
        face(x1 - 0.03f, 0.1f, z0, 0f, 0f, z1 - z0, 0f, top - 0.1f, 0f, 0.7f);
        stuff(Mesh.WOOD, OAK, 0.5f);
        for (int i = 0; i <= n; i++) { float z = z0 + (z1 - z0) * i / n; box(x0, 0f, z - 0.035f, x1, top, z + 0.035f); }
        for (int j = 0; j <= k; j++) { float y = 0.10f + (top - 0.17f) * j / k; box(x0 + 0.01f, y, z0, x1, y + 0.07f, z1); }
        stuff(Mesh.WOOD, 0x8E6440, 0.5f);
        box(x0 - 0.07f, top, z0 - 0.10f, x1, top + 0.12f, z1 + 0.10f);
        box(x0 + 0.05f, 0f, z0, x0 + 0.09f, 0.10f, z1);
        // the stand: three small claws of brass, waiting for something round
        float y = 0.10f + (top - 0.17f) * 2 / k + 0.07f, z = z0 + (z1 - z0) * 1.5f / n, x = x0 + 0.28f;
        stuff(Mesh.PLASTER, 0xC79A48, 0.3f);
        lathe(x, z, new float[]{0.17f, y, 0.17f, y + 0.03f, 0.05f, y + 0.05f, 0.03f, y + 0.12f, 0.10f, y + 0.17f, 0.09f, y + 0.18f, 0f, y + 0.13f}, 16);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        for (int i = 0; i < 2; i++) m.box(x0 + 0.06f, W + 0.10f + (top - 0.17f) * 3 / k - 0.03f, F + z0 + (z1 - z0) * (1.5f + i) / n - 0.22f, x0 + 0.10f, W + 0.10f + (top - 0.17f) * 3 / k - 0.005f, F + z0 + (z1 - z0) * (1.5f + i) / n + 0.22f);
    }

    /** A round table: a book open on it, one page of it written; a board for a game; a stool. */
    private void table() {
        float x = 10.7f, z = 2.0f, h = 1.02f;
        stuff(Mesh.WOOD, 0x8A5E3A, 0.45f);
        lathe(x, z, new float[]{0.42f, 0f, 0.42f, 0.05f, 0.12f, 0.12f, 0.09f, 0.5f, 0.14f, 0.88f, 0.30f, h - 0.07f, 0.84f, h - 0.06f, 0.86f, h - 0.03f, 0.84f, h, 0f, h}, 26);
        stuff(Mesh.PLASTER, 0x6B1F24, 0.6f);
        box(x - 0.62f, h, z - 0.05f, x - 0.02f, h + 0.02f, z + 0.40f);
        stuff(Mesh.PLASTER, 0xF1E8D2, 0.9f);
        box(x - 0.60f, h + 0.02f, z - 0.03f, x - 0.33f, h + 0.045f, z + 0.38f);
        box(x - 0.31f, h + 0.02f, z - 0.03f, x - 0.04f, h + 0.045f, z + 0.38f);
        stuff(Mesh.PLASTER, 0x4A4038, 0.9f);
        for (int k = 0; k < 9; k++) box(x - 0.575f, h + 0.0455f, z + 0.02f + 0.036f * k, x - (k == 8 ? 0.47f : 0.355f), h + 0.0465f, z + 0.030f + 0.036f * k);
        // the board, seven by seven
        for (int i = 0; i < 7; i++) for (int j = 0; j < 7; j++) {
            stuff(Mesh.WOOD, (i + j) % 2 == 0 ? 0xE3CBA0 : 0x7A5030, 0.5f);
            box(x + 0.12f + 0.066f * i, h, z - 0.42f + 0.066f * j, x + 0.182f + 0.066f * i, h + 0.03f, z - 0.358f + 0.066f * j);
        }
        for (int k = 0; k < 6; k++) {
            stuff(Mesh.PLASTER, k % 2 == 0 ? CORAL : 0x2F7E86, 0.35f);
            soft(x + 0.151f + 0.066f * (k * 3 % 7), h + 0.045f, z - 0.389f + 0.066f * (k * 5 % 7), 0.024f, 0.016f, 0.024f, 2.4f, 6);
        }
        // a jar of pencils
        stuff(Mesh.PLASTER, 0xE8DFCB, 0.3f);
        lathe(x - 0.30f, z - 0.42f, new float[]{0.075f, h, 0.085f, h + 0.02f, 0.085f, h + 0.18f, 0.07f, h + 0.18f, 0.07f, h + 0.05f, 0f, h + 0.05f}, 12);
        for (int k = 0; k < 4; k++) { stuff(Mesh.WOOD, k == 0 ? 0xE7B63A : k == 1 ? CORAL : k == 2 ? 0x2F7E86 : 0x5E8A44, 0.5f); lit(x, h + 0.4f, z); m.pipe(new float[]{x - 0.32f + 0.015f * k, W + h + 0.05f, F + z - 0.43f, 0.011f, x - 0.37f + 0.05f * k, W + h + 0.33f, F + z - 0.47f + 0.03f * (k % 3), 0.010f}, 5); }
        m.open = 1f;
        m.day = 0f;
        stuff(Mesh.WOOD, 0x8A5E3A, 0.5f);
        lathe(8.95f, 1.75f, new float[]{0.26f, 0f, 0.24f, 0.04f, 0.08f, 0.10f, 0.08f, 0.46f, 0.30f, 0.52f, 0.32f, 0.57f, 0.30f, 0.60f, 0f, 0.60f}, 16);
    }

    /** Before the great window: a deep board of a seat, pots of green on it, a spyglass on three legs. */
    private void sill() {
        float x0 = OPEN[VIEW][1], x1 = OPEN[VIEW][2], y = OPEN[VIEW][3];
        stuff(Mesh.WOOD, 0xD9CDB6, 0.6f);
        box(x0 - 0.05f, 0f, WALL, x1 + 0.05f, y - 0.05f, WALL + 0.48f);
        stuff(Mesh.WOOD, OAK, 0.45f);
        box(x0 - 0.08f, y - 0.05f, 0.23f, x1 + 0.08f, y + 0.012f, WALL + 0.54f);
        java.util.Random r = new java.util.Random(8);
        float[] at = {x0 + 0.35f, x0 + 0.95f, x1 - 0.95f, x1 - 0.35f};
        for (int k = 0; k < at.length; k++) {
            float s = 0.13f + 0.035f * (k % 2), z = 0.62f;
            stuff(Mesh.TILES, k % 2 == 0 ? 0xC4704A : 0x9FB9B0, 0.8f);
            lathe(at[k], z, new float[]{s * 0.7f, y + 0.012f, s, y + 0.05f + s * 1.3f, s * 1.08f, y + 0.07f + s * 1.3f, s * 0.9f, y + 0.07f + s * 1.3f, s * 0.8f, y + 0.02f + s * 1.3f, 0f, y + s * 1.3f}, 12);
            for (int i = 0; i < 9; i++) leafy(at[k], y + 0.03f + s * 1.2f, z, i * 2.4f + k, 0.16f + 0.24f * r.nextFloat(), 0.12f + 0.14f * r.nextFloat(), 0.035f, k == 1 ? 0x6E9A4E : 0x4C8048);
            if (k % 3 == 0) for (int i = 0; i < 5; i++) { stuff(Mesh.PLASTER, k == 0 ? CORAL : 0xF0B84A, 0.7f); soft(at[k] + 0.22f * (r.nextFloat() - 0.5f), y + 0.50f + 0.12f * r.nextFloat(), z + 0.10f * (r.nextFloat() - 0.5f), 0.035f, 0.03f, 0.035f, 2f, 5); }
        }
        // pillows on the seat
        for (int k = 0; k < 2; k++) { stuff(Mesh.PLASTER, k == 0 ? 0x3F6F72 : 0xE7C66E, 0.95f); soft((x0 + x1) * 0.5f + (k == 0 ? -0.55f : 0.60f), y + 0.17f, 0.62f, 0.27f, 0.17f, 0.12f, 2.8f, 9); }
        // the spyglass
        float x = 1.25f, z = 1.75f, h = 1.75f;
        stuff(Mesh.WOOD, DARK, 0.6f);
        for (int k = 0; k < 3; k++) { float a = 0.5f + 2.094f * k; lit(x, 1f, z); m.pipe(new float[]{x + 0.42f * M4.cos(a), W, F + z + 0.42f * M4.sin(a), 0.02f, x, W + h - 0.1f, F + z, 0.024f}, 6); }
        stuff(Mesh.PLASTER, 0xC79A48, 0.3f);
        lit(x, h, z);
        m.pipe(new float[]{x - 0.12f, W + h + 0.10f, F + z + 0.42f, 0.035f, x - 0.03f, W + h + 0.02f, F + z + 0.10f, 0.045f, x - 0.02f, W + h + 0.02f, F + z + 0.08f, 0.058f, x + 0.13f, W + h - 0.10f, F + z - 0.45f, 0.066f, x + 0.135f, W + h - 0.105f, F + z - 0.47f, 0.078f, x + 0.15f, W + h - 0.12f, F + z - 0.53f, 0.078f}, 14);
        m.open = 1f;
        m.day = 0f;
    }

    private void lamps() {
        // a ring of iron on chains, ten small globes round it
        float x = LAMPS[0][0], z = LAMPS[0][2], y = LAMPS[0][1], q = 1.05f;
        stuff(Mesh.PLASTER, 0x2B2F2C, 0.5f);
        lit(x, y, z);
        float[] ring = new float[25 * 4];
        for (int i = 0; i <= 24; i++) {
            float a = 6.28318f * i / 24f;
            ring[i * 4] = x + q * M4.cos(a);
            ring[i * 4 + 1] = W + y;
            ring[i * 4 + 2] = F + z + q * M4.sin(a);
            ring[i * 4 + 3] = 0.03f;
        }
        m.pipe(ring, 6);
        for (int i = 0; i < 4; i++) {
            float a = 1.5708f * i + 0.4f;
            m.pipe(new float[]{x + q * M4.cos(a), W + y, F + z + q * M4.sin(a), 0.010f, x, W + HIGH - 0.35f, F + z, 0.010f}, 4);
        }
        m.pipe(new float[]{x, W + HIGH - 0.4f, F + z, 0.03f, x, W + HIGH, F + z, 0.03f}, 6);
        for (int i = 0; i < 10; i++) {
            float a = 6.28318f * i / 10f, px = x + q * M4.cos(a), pz = z + q * M4.sin(a);
            m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
            m.lathe(px, F + pz, new float[]{0f, W + y + 0.03f, 0.05f, W + y + 0.05f, 0.085f, W + y + 0.12f, 0.05f, W + y + 0.20f, 0f, W + y + 0.215f}, 9);
        }
        // a standing lamp by the sofa, one hung over the table
        x = LAMPS[1][0];
        z = LAMPS[1][2];
        stuff(Mesh.PLASTER, 0x9C7A3E, 0.35f);
        lathe(x, z, new float[]{0.20f, 0f, 0.20f, 0.03f, 0.03f, 0.06f, 0.018f, 0.10f, 0.018f, 2.1f}, 10);
        m.of(Mesh.PLASTER, 0xFFD9A0, 0.6f, Mesh.BULB).shade(0.62f);
        m.lathe(x, F + z, new float[]{0.34f, W + 2.08f, 0.21f, W + 2.55f}, 18);
        x = LAMPS[4][0];
        z = LAMPS[4][2];
        stuff(Mesh.PLASTER, 0x2B2F2C, 0.5f);
        box(x - 0.008f, 2.62f, z - 0.008f, x + 0.008f, HIGH - 0.3f, z + 0.008f);
        stuff(Mesh.PLASTER, CORAL, 0.5f);
        lathe(x, z, new float[]{0.36f, 2.36f, 0.30f, 2.48f, 0.10f, 2.62f, 0.03f, 2.66f}, 18);
        m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.BULB);
        m.lathe(x, F + z, new float[]{0f, W + 2.34f, 0.07f, W + 2.38f, 0.06f, W + 2.48f, 0f, W + 2.5f}, 10);
    }
}
