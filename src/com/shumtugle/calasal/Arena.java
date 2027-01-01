package com.shumtugle.calasal;

/**
 * The ice hall on the boulevard: a long room under a round roof on wooden ribs, benches down both
 * sides, and in the middle of it the ice in its boards, two goals, a gate. Its doors have no leaves:
 * whoever likes walks in. The hall is of the town; the boards, the goals and the ice are pieces of
 * their own, about the middle of the ice, so that they can be drawn once more, upside down, in it.
 */
final class Arena extends Rooms {
    static final float WIDE = 22f, DEEP = 28f, WALL = 0.45f, SPRING = 6.2f, RISE = 5.9f;
    /** The way in: its middle, half its width, its height. */
    static final float DOOR = 11f, DOOR_HALF = 2.1f, DOOR_HIGH = 3.5f;
    /** Where the middle of the ice is; how high it lies over the floor. */
    static final float ICE_U = 11f, ICE_V = 15.6f, ICE = 0.06f;
    /** The boards: how thick, how high. */
    static final float THICK = 0.30f, HIGH = 1.12f;
    /** How high the lamps hang; where, across and along from the middle of the ice. */
    static final float LAMP = 7.5f, LAMP_X = 4.8f;
    static final float[] LAMP_Z = {-7.5f, -2.5f, 2.5f, 7.5f};
    private static final float FAN = 7.6f, FAN_RISE = 4.3f;
    private static final float[][] OPEN = {{FRONT, DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH}, {FRONT, DOOR - 6f, DOOR + 6f, SPRING + 0.2f, SPRING + 3.4f}, {BACK, DOOR - 6f, DOOR + 6f, SPRING + 0.2f, SPRING + 3.4f}};
    private static final int CHALK = 0xDDE8E4, NAVY = 0x23424F, CORAL = 0xE2735A, COPPER = 0x4B8C7E, PINE = 0xC79B62, WHITE = 0xF3F1EA, IRON = 0x23302E;

    static Lot lot;

    private static float[][] bulbs() {
        float[][] o = new float[LAMP_Z.length * 2 + 4][];
        for (int i = 0; i < LAMP_Z.length; i++) for (int s = 0; s < 2; s++) o[i * 2 + s] = new float[]{ICE_U + (s == 0 ? -LAMP_X : LAMP_X), LAMP - 0.2f, ICE_V + LAMP_Z[i], 5.2f};
        o[LAMP_Z.length * 2] = new float[]{DOOR, 4.6f, 3.2f, 1.6f};
        // over the far stand, on the wall behind it
        for (int i = 0; i < 3; i++) o[LAMP_Z.length * 2 + 1 + i] = new float[]{DOOR - 4.2f + 4.2f * i, 4.1f, DEEP - 1.1f, 3.6f};
        return o;
    }

    private Arena() { super(WIDE, DEEP, WALL, SPRING + RISE, OPEN, bulbs()); }

    private static final Arena IT = new Arena();

    // ---- where one is ----

    static float inX(float x, float z) { return (x - lot.x) * M4.cos(lot.yaw) + (z - lot.z) * M4.sin(lot.yaw); }

    static float inZ(float x, float z) { return (z - lot.z) * M4.cos(lot.yaw) - (x - lot.x) * M4.sin(lot.yaw); }

    static boolean near(float x, float z, float by) { return lot != null && Math.abs(x - lot.mx) + Math.abs(z - lot.mz) < by; }

    /** Whether a place is in it, or in its doorway. */
    static boolean in(float x, float y, float z) {
        if (!near(x, z, 40f) || y < lot.floor - 0.5f || y > lot.floor + SPRING + RISE) return false;
        float u = inX(x, z), v = inZ(x, z);
        return u > 0.1f && u < WIDE - 0.1f && v > (Math.abs(u - DOOR) < DOOR_HALF ? -0.4f : 0.1f) && v < DEEP - 0.1f;
    }

    /** How far in out of the open a place in it is; how much of the day comes to it, into o. */
    static void light(float x, float y, float z, float[] o) {
        float u = inX(x, z), v = inZ(x, z), h = Math.max(0.8f, y - lot.floor), d = 0f;
        for (int k = 0; k < 4; k++) d += 0.25f * IT.day(u, h, v, k == 0 ? -1f : k == 1 ? 1f : 0f, 0.3f, k == 2 ? -1f : k == 3 ? 1f : 0f);
        o[0] = Noise.step(-0.4f, 1.6f, v);
        o[1] = Math.min(1f, d * 1.1f);
    }

    // ---- what is solid of it ----

    static void solid(Town t) {
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        IT.stone(t);
    }

    static void draw(Town t) {
        t.frame(lot.yaw, lot.x, lot.floor, lot.z);
        Arena h = new Arena();
        h.m = t.m;
        h.outside(t);
        h.inside();
        h.stands();
        h.farStand();
        h.lamps();
        h.m = null;
    }

    private void stone(Town t) {
        float low = lot.low - lot.floor - 0.6f, l = DOOR - DOOR_HALF, r = DOOR + DOOR_HALF;
        block(0f, 0f, WIDE, DEEP, low, 0f);
        block(0f, 0f, l, WALL, -0.1f, SPRING);
        block(r, 0f, WIDE, WALL, -0.1f, SPRING);
        block(l, 0f, r, WALL, DOOR_HIGH, SPRING);
        block(0f, DEEP - WALL, WIDE, DEEP, -0.1f, SPRING);
        block(0f, 0f, WALL, DEEP, -0.1f, SPRING);
        block(WIDE - WALL, 0f, WIDE, DEEP, -0.1f, SPRING);
        // the round roof, in steps low enough to be climbed; the walls under its two ends
        int n = 12;
        for (int i = 0; i < n; i++) {
            float a = (float) Math.PI * (i + 0.5f) / n, x0 = 11f - 11.1f * M4.cos((float) Math.PI * i / n), x1 = 11f - 11.1f * M4.cos((float) Math.PI * (i + 1) / n), y = SPRING + (RISE + 0.4f) * M4.sin(a);
            block(x0, 0f, x1, DEEP, y - 0.7f, y);
            for (int e = 0; e < 2; e++) if (Math.abs((x0 + x1) * 0.5f - 11f) > FAN) block(x0, e == 0 ? 0f : DEEP - WALL, x1, e == 0 ? WALL : DEEP, SPRING - 0.1f, y);
        }
        // the ice, the boards round it but for the gate, the benches
        float b = Rink.B * Rink.S, d = Rink.L * Rink.S, g = Rink.GATE_X * Rink.S, h = Rink.GATE_HALF * Rink.S;
        block(ICE_U - b, ICE_V - d, ICE_U + b, ICE_V + d, 0f, ICE);
        for (int s = -1; s <= 1; s += 2) block(ICE_U + s * b, ICE_V - d - THICK, ICE_U + s * (b + THICK), ICE_V + d + THICK, 0f, HIGH);
        block(ICE_U - b, ICE_V + d, ICE_U + b, ICE_V + d + THICK, 0f, HIGH);
        block(ICE_U - b, ICE_V - d - THICK, ICE_U + g - h, ICE_V - d, 0f, HIGH);
        block(ICE_U + g + h, ICE_V - d - THICK, ICE_U + b, ICE_V - d, 0f, HIGH);
        for (int s = 0; s < 2; s++) for (int k = 0; k < 3; k++) {
            float u0 = WALL, u1 = WALL + 1.35f * (3 - k);
            block(s == 0 ? u0 : WIDE - u1, 7.6f, s == 0 ? u1 : WIDE - u0, 24.2f, 0f, 0.46f * (k + 1));
            if (s == 0) block(Benches.LEFT, Benches.FAR + Benches.ROW * k, Benches.RIGHT, DEEP, 0f, Benches.STEP * (k + 1));
        }
        t.steps(DOOR - 2.6f, DOOR + 2.6f, W, F);
    }

    // ---- from without ----

    private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        m.quad(ax, W + ay, F + az, bx, W + by, F + bz, cx, W + cy, F + cz, dx, W + dy, F + dz);
    }

    private static float bent(float a, float half, float rise, boolean up) { return up ? SPRING + rise * M4.sin(a) : 11f - half * M4.cos(a); }

    private void outside(Town t) {
        float low = lot.low - lot.floor - 0.4f;
        m.of(Mesh.PLASTER, CHALK, 0.9f, Mesh.DULL);
        plain(FRONT, WIDE, 0f, SPRING);
        plain(BACK, WIDE, 0f, SPRING);
        plain(EAST, DEEP, 0f, SPRING);
        plain(FAR, DEEP, 0f, SPRING);
        // its two ends over the walls, round the fan of the great window
        int n = 36;
        for (int e = 0; e < 2; e++) for (int i = 0; i < n; i++) {
            float a = (float) Math.PI * i / n, b = (float) Math.PI * (i + 1) / n, z = e == 0 ? 0f : DEEP;
            float ax = bent(a, 11f, RISE + 0.3f, false), ay = bent(a, 11f, RISE + 0.3f, true), bx = bent(b, 11f, RISE + 0.3f, false), by = bent(b, 11f, RISE + 0.3f, true);
            float cx = bent(b, FAN, FAN_RISE, false), cy = bent(b, FAN, FAN_RISE, true), dx = bent(a, FAN, FAN_RISE, false), dy = bent(a, FAN, FAN_RISE, true);
            m.of(Mesh.PLASTER, CHALK, 0.9f, Mesh.DULL);
            if (e == 0) quad(ax, ay, z, bx, by, z, cx, cy, z, dx, dy, z); else quad(bx, by, z, ax, ay, z, dx, dy, z, cx, cy, z);
            // a stone edge to the window, standing out a little
            m.of(Mesh.GRANITE, 0xF0EADB, 0.8f, Mesh.DULL);
            float ox = bent(b, FAN + 0.32f, FAN_RISE + 0.32f, false), oy = bent(b, FAN + 0.32f, FAN_RISE + 0.32f, true), px = bent(a, FAN + 0.32f, FAN_RISE + 0.32f, false), py = bent(a, FAN + 0.32f, FAN_RISE + 0.32f, true), y = e == 0 ? -0.07f : DEEP + 0.07f;
            if (e == 0) { quad(px, py, y, ox, oy, y, cx, cy, y, dx, dy, y); quad(ox, oy, y, px, py, y, px, py, 0f, ox, oy, 0f); }
            else { quad(ox, oy, y, px, py, y, dx, dy, y, cx, cy, y); quad(px, py, y, ox, oy, y, ox, oy, z, px, py, z); }
        }
        // the foot of it, a band where the roof springs, piers down the sides
        m.of(Mesh.GRANITE, 0x8FA3A6, 0.85f, Mesh.DULL);
        solidBox(-0.10f, low, -0.10f, DOOR - DOOR_HALF - 0.3f, 0.75f, 0.02f);
        solidBox(DOOR + DOOR_HALF + 0.3f, low, -0.10f, WIDE + 0.10f, 0.75f, 0.02f);
        solidBox(-0.10f, low, DEEP - 0.02f, WIDE + 0.10f, 0.75f, DEEP + 0.10f);
        solidBox(-0.10f, low, 0f, 0.02f, 0.75f, DEEP);
        solidBox(WIDE - 0.02f, low, 0f, WIDE + 0.10f, 0.75f, DEEP);
        solidBox(DOOR - DOOR_HALF - 0.3f, low, -0.02f, DOOR + DOOR_HALF + 0.3f, 0f, 0.02f);
        m.of(Mesh.PLASTER, NAVY, 0.7f, Mesh.DULL);
        band(SPRING - 0.42f, SPRING - 0.02f, 0.09f);
        m.of(Mesh.GRANITE, 0xF0EADB, 0.8f, Mesh.DULL);
        band(SPRING - 0.02f, SPRING + 0.10f, 0.22f);
        for (int s = 0; s < 2; s++) for (int k = 0; k <= 7; k++) {
            m.of(Mesh.PLASTER, CHALK, 0.9f, Mesh.DULL);
            float x = s == 0 ? -0.26f : WIDE, z = Math.max(0f, Math.min(DEEP - 0.7f, k * 4f - 0.35f));
            solidBox(x, low, z, x + 0.26f, SPRING - 0.4f, z + 0.7f);
        }
        // the roof: sheets of copper, a seam on each two meters
        float half = 11.35f, rise = RISE + 0.62f;
        int first = m.verts, wide = 40;
        m.of(Mesh.PLASTER, COPPER, 0.55f, Mesh.DULL);
        for (int j = 0; j < 2; j++) for (int i = 0; i <= wide; i++) {
            float a = (float) Math.PI * i / wide, nx = -M4.cos(a) / half, ny = M4.sin(a) / rise, l = (float) Math.sqrt(nx * nx + ny * ny);
            m.corner(bent(a, half, rise, false), W + bent(a, half, rise, true), F + (j == 0 ? -0.35f : DEEP + 0.35f), nx / l, ny / l, 0f, i * 0.6f, j * 28f);
        }
        for (int i = 0; i < wide; i++) { int a = first + i, b = a + wide + 1; m.tri(a, b, b + 1); m.tri(a, b + 1, a + 1); }
        m.of(Mesh.PLASTER, Town.mix(COPPER, 0xBFE0D2, 0.25f), 0.55f, Mesh.DULL);
        for (int k = 0; k <= 14; k++) {
            float[] pts = new float[25 * 4];
            for (int i = 0; i <= 24; i++) {
                float a = (float) Math.PI * i / 24f;
                pts[i * 4] = bent(a, half + 0.02f, rise + 0.02f, false);
                pts[i * 4 + 1] = W + bent(a, half + 0.02f, rise + 0.02f, true);
                pts[i * 4 + 2] = F + (k == 0 ? -0.35f : k == 14 ? DEEP + 0.35f : k * 2f);
                pts[i * 4 + 3] = k == 0 || k == 14 ? 0.13f : 0.045f;
            }
            m.pipe(pts, 5);
        }
        // what closes it to the wall under its edge
        for (int e = 0; e < 2; e++) for (int i = 0; i < wide; i++) {
            float a = (float) Math.PI * i / wide, b = (float) Math.PI * (i + 1) / wide, z = e == 0 ? -0.30f : DEEP + 0.30f;
            float ax = bent(a, half, rise, false), ay = bent(a, half, rise, true), bx = bent(b, half, rise, false), by = bent(b, half, rise, true);
            float cx = bent(b, 10.85f, RISE + 0.16f, false), cy = bent(b, 10.85f, RISE + 0.16f, true), dx = bent(a, 10.85f, RISE + 0.16f, false), dy = bent(a, 10.85f, RISE + 0.16f, true), wall = e == 0 ? 0f : DEEP;
            m.of(Mesh.PLASTER, NAVY, 0.7f, Mesh.DULL);
            if (e == 0) { quad(ax, ay, z, bx, by, z, cx, cy, z, dx, dy, z); quad(dx, dy, z, cx, cy, z, cx, cy, wall, dx, dy, wall); }
            else { quad(bx, by, z, ax, ay, z, dx, dy, z, cx, cy, z); quad(cx, cy, z, dx, dy, z, dx, dy, wall, cx, cy, wall); }
        }
        fan();
        // the way in: stone round it, a short awning, two lanterns; over it a puck as big as a brum
        float l = DOOR - DOOR_HALF, r = DOOR + DOOR_HALF;
        m.of(Mesh.GRANITE, 0xF0EADB, 0.8f, Mesh.DULL);
        out(FRONT, l - 0.3f, l, 0f, DOOR_HIGH + 0.3f, 0.12f);
        out(FRONT, r, r + 0.3f, 0f, DOOR_HIGH + 0.3f, 0.12f);
        out(FRONT, l, r, DOOR_HIGH, DOOR_HIGH + 0.3f, 0.12f);
        m.of(Mesh.PLASTER, CORAL, 0.8f, Mesh.CLOTH);
        quad(r + 0.5f, 3.95f, -1.7f, l - 0.5f, 3.95f, -1.7f, l - 0.5f, 4.45f, -0.02f, r + 0.5f, 4.45f, -0.02f);
        quad(l - 0.5f, 3.93f, -1.7f, r + 0.5f, 3.93f, -1.7f, r + 0.5f, 4.43f, -0.02f, l - 0.5f, 4.43f, -0.02f);
        for (int k = 0; k < 13; k++) {
            m.of(Mesh.PLASTER, k % 2 == 0 ? CORAL : WHITE, 0.8f, Mesh.CLOTH);
            float x0 = l - 0.5f + 5.2f * k / 13f, x1 = l - 0.5f + 5.2f * (k + 1) / 13f;
            quad(x1, 3.62f, -1.71f, x0, 3.62f, -1.71f, x0, 3.95f, -1.70f, x1, 3.95f, -1.70f);
            quad(x0, 3.62f, -1.69f, x1, 3.62f, -1.69f, x1, 3.95f, -1.70f, x0, 3.95f, -1.70f);
        }
        for (int s = -1; s <= 1; s += 2) {
            float x = DOOR + s * 3.4f;
            m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
            solidBox(x - 0.025f, 3.18f, -0.32f, x + 0.025f, 3.24f, 0f);
            m.lathe(x, F - 0.28f, new float[]{0.2f, W + 3.10f, 0.05f, W + 3.24f, 0f, W + 3.26f}, 10);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(x, F - 0.28f, new float[]{0f, W + 2.64f, 0.1f, W + 2.66f, 0.16f, W + 3.10f}, 10);
        }
        sign();
        t.steps(DOOR - 2.6f, DOOR + 2.6f, W, F);
    }

    /** The bars of the two great windows; nothing is between them but air. */
    private void fan() {
        m.of(Mesh.PLASTER, NAVY, 0.45f, Mesh.METAL);
        for (int e = 0; e < 2; e++) {
            float z = e == 0 ? 0.22f : DEEP - 0.22f;
            solidBox(11f - FAN, SPRING - 0.01f, z - 0.08f, 11f + FAN, SPRING + 0.12f, z + 0.08f);
            for (int k = 1; k < 10; k++) {
                float a = (float) Math.PI * k / 10f;
                m.pipe(new float[]{bent(a, 2.0f, 1.2f, false), W + bent(a, 2.0f, 1.2f, true), F + z, 0.045f, bent(a, FAN, FAN_RISE, false), W + bent(a, FAN, FAN_RISE, true), F + z, 0.045f}, 5);
            }
            for (int q = 0; q < 2; q++) {
                float hx = q == 0 ? 2.0f : 5.0f, hy = q == 0 ? 1.2f : 2.85f;
                float[] pts = new float[21 * 4];
                for (int i = 0; i <= 20; i++) {
                    float a = (float) Math.PI * i / 20f;
                    pts[i * 4] = bent(a, hx, hy, false);
                    pts[i * 4 + 1] = W + bent(a, hx, hy, true);
                    pts[i * 4 + 2] = F + z;
                    pts[i * 4 + 3] = 0.045f;
                }
                m.pipe(pts, 5);
            }
        }
    }

    /** A black puck, a mallet laid across it, over the way in. */
    private void sign() {
        float x = DOOR, y = W + 5.25f, z = F - 0.34f, r = 0.86f;
        int n = 40;
        for (int k = 0; k < 2; k++) {
            float q = k == 0 ? r : r * 0.80f, o = z - 0.012f * k;
            m.of(Mesh.PLASTER, k == 0 ? 0x1B1E22 : 0x2C3138, 0.45f, Mesh.PAINT);
            int c = m.corner(x, y, o, 0f, 0f, -1f, x, y), last = -1;
            for (int i = 0; i <= n; i++) {
                double p = 2 * Math.PI * i / n;
                int e = m.corner(x + q * (float) Math.cos(p), y + q * (float) Math.sin(p), o, 0f, 0f, -1f, 0f, 0f);
                if (i > 0) m.tri(c, e, last);
                last = e;
            }
        }
        m.of(Mesh.PLASTER, 0x1B1E22, 0.5f, Mesh.PAINT);
        for (int i = 0; i < n; i++) {
            float a = 6.2832f * i / n, b = 6.2832f * (i + 1) / n;
            m.quad(x + r * M4.cos(b), y + r * M4.sin(b), z, x + r * M4.cos(a), y + r * M4.sin(a), z, x + r * M4.cos(a), y + r * M4.sin(a), F, x + r * M4.cos(b), y + r * M4.sin(b), F);
        }
        m.of(Mesh.WOOD, 0xE0B878, 0.7f, Mesh.DULL);
        m.pipe(new float[]{x - 0.72f, y - 0.72f, z - 0.09f, 0.055f, x + 0.42f, y + 0.42f, z - 0.09f, 0.055f}, 8);
        float c = 0.7071f, hx = x + 0.50f, hy = y + 0.50f;
        float[] keep = m.at;
        float[] turn = new float[16], all = new float[16];
        M4.place(turn, hx, hy, z - 0.10f, 0f, 0f, 0.7854f);
        M4.mul(all, keep, turn);
        m.at = all;
        m.box(-0.19f, -0.46f, -0.14f, 0.19f, 0.46f, 0.10f);
        m.of(Mesh.PLASTER, 0x57504C, 0.5f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) m.box(-0.205f, s * 0.28f - 0.04f, -0.155f, 0.205f, s * 0.28f + 0.04f, 0.10f);
        m.at = keep;
    }

    // ---- from within ----

    private void inside() {
        float t = WALL;
        // the walls: pine as high as one reaches, chalk over it
        stuff(Mesh.WOOD, PINE, 0.7f);
        pieces(FRONT, t, WIDE - t, 0f, 2.6f, t, true, 1.6f);
        pieces(BACK, t, WIDE - t, 0f, 2.6f, t, true, 1.6f);
        pieces(EAST, t, DEEP - t, 0f, 2.6f, t, true, 1.6f);
        pieces(FAR, t, DEEP - t, 0f, 2.6f, t, true, 1.6f);
        stuff(Mesh.PLASTER, 0xE6ECE6, 0.9f);
        pieces(FRONT, t, WIDE - t, 2.6f, SPRING, t, true, 1.8f);
        pieces(BACK, t, WIDE - t, 2.6f, SPRING, t, true, 1.8f);
        pieces(EAST, t, DEEP - t, 2.6f, SPRING, t, true, 1.8f);
        pieces(FAR, t, DEEP - t, 2.6f, SPRING, t, true, 1.8f);
        stuff(Mesh.WOOD, NAVY, 0.6f);
        for (int w = 0; w < 4; w++) {
            float l = w < 2 ? WIDE : DEEP;
            if (w == FRONT) { bar(w, t, DOOR - DOOR_HALF, 2.56f, 2.70f, t, t + 0.05f); bar(w, DOOR + DOOR_HALF, l - t, 2.56f, 2.70f, t, t + 0.05f); } else bar(w, t, l - t, 2.56f, 2.70f, t, t + 0.05f);
        }
        stuff(Mesh.PLASTER, 0xDDE3DC, 0.9f);
        depth(FRONT, DOOR - DOOR_HALF, DOOR + DOOR_HALF, 0f, DOOR_HIGH);
        // the ends under the roof
        int n = 24;
        float half = 11f - t, rise = RISE;
        for (int e = 0; e < 2; e++) for (int i = 0; i < n; i++) {
            float a = (float) Math.PI * i / n, b = (float) Math.PI * (i + 1) / n, z = e == 0 ? t : DEEP - t, o = e == 0 ? 0f : DEEP;
            float ax = bent(a, half, rise, false), ay = bent(a, half, rise, true), bx = bent(b, half, rise, false), by = bent(b, half, rise, true);
            float cx = bent(b, FAN, FAN_RISE, false), cy = bent(b, FAN, FAN_RISE, true), dx = bent(a, FAN, FAN_RISE, false), dy = bent(a, FAN, FAN_RISE, true);
            stuff(Mesh.PLASTER, 0xE6ECE6, 0.9f);
            corners(e == 0 ? 1f : -1f, ax, ay, z, bx, by, z, cx, cy, z, dx, dy, z);
            // the wall's thickness round the window
            face(dx, dy, Math.min(o, z), cx - dx, cy - dy, 0f, 0f, 0f, t, 9f);
        }
        // the round of the roof, boarded; ribs of wood under it
        for (int i = 0; i < n; i++) {
            float a = (float) Math.PI * i / n, b = (float) Math.PI * (i + 1) / n;
            float ax = bent(a, half, rise, false), ay = bent(a, half, rise, true), bx = bent(b, half, rise, false), by = bent(b, half, rise, true);
            stuff(Mesh.WOOD, i % 2 == 0 ? 0xD0A56C : 0xC99C62, 0.75f);
            face(ax, ay, t, bx - ax, by - ay, 0f, 0f, 0f, DEEP - 2f * t, 2.2f);
        }
        for (int k = 0; k < 7; k++) {
            float z = 2f + 4f * k, w = 0.13f, deep = 0.46f;
            stuff(Mesh.WOOD, 0x8E5F36, 0.65f);
            int parts = 22;
            for (int i = 0; i < parts; i++) {
                float a = (float) Math.PI * i / parts, b = (float) Math.PI * (i + 1) / parts;
                float ax = bent(a, half, rise, false), ay = bent(a, half, rise, true), bx = bent(b, half, rise, false), by = bent(b, half, rise, true);
                float cx = bent(a, half - deep, rise - deep, false), cy = bent(a, half - deep, rise - deep, true), dx = bent(b, half - deep, rise - deep, false), dy = bent(b, half - deep, rise - deep, true);
                face(cx, cy, z - w, dx - cx, dy - cy, 0f, 0f, 0f, 2f * w, 9f);
                corners(-1f, ax, ay, z - w, bx, by, z - w, dx, dy, z - w, cx, cy, z - w);
                corners(1f, ax, ay, z + w, bx, by, z + w, dx, dy, z + w, cx, cy, z + w);
            }
            // down the wall, to a foot of stone
            for (int s = 0; s < 2; s++) {
                float x0 = s == 0 ? t : WIDE - t - deep, x1 = x0 + deep;
                box(x0, 1.38f, z - w, x1, SPRING + 0.05f, z + w);
            }
        }
        // the floor, but for where the ice is: planks, by the door stone
        float b = Rink.B * Rink.S + 0.12f, d = Rink.L * Rink.S + 0.12f, i0 = ICE_V - d, i1 = ICE_V + d;
        stuff(Mesh.PAVING, 0xB9C2C0, 0.6f);
        face(t, 0f, 5.6f, WIDE - 2f * t, 0f, 0f, 0f, 0f, t - 5.6f, 1.2f);
        face(DOOR - DOOR_HALF, 0.004f, t, 2f * DOOR_HALF, 0f, 0f, 0f, 0f, -t, 1.2f);
        stuff(Mesh.WOOD, 0x8A6A4A, 0.6f);
        face(t, 0f, i0, WIDE - 2f * t, 0f, 0f, 0f, 0f, 5.6f - i0, 1.2f);
        face(t, 0f, i1, ICE_U - b - t, 0f, 0f, 0f, 0f, i0 - i1, 1.2f);
        face(ICE_U + b, 0f, i1, WIDE - t - ICE_U - b, 0f, 0f, 0f, 0f, i0 - i1, 1.2f);
        face(t, 0f, DEEP - t, WIDE - 2f * t, 0f, 0f, 0f, 0f, i1 - DEEP + t, 1.2f);
        // under the corners of the ice, that nothing shows through
        stuff(Mesh.PLASTER, 0x9FB4BC, 0.8f);
        face(ICE_U - b, -0.01f, i1, 2f * b, 0f, 0f, 0f, 0f, i0 - i1, 3f);
        // a runner of coral cloth from the doors to the gate
        stuff(Mesh.PLASTER, 0xB9503C, 0.95f);
        float g = ICE_U + Rink.GATE_X * Rink.S;
        face(DOOR - 0.8f, 0.012f, 4.6f, 1.6f + g - DOOR, 0f, 0f, 0f, 0f, -4.0f, 0.8f);
        face(g - 0.8f, 0.012f, i0 - 0.35f, 1.6f, 0f, 0f, 0f, 0f, 4.6f - i0 + 0.35f, 0.8f);
        // small flags on lines from rib to rib, one of each brum's colour
        int[] flags = {0x6F4E8C, 0xAA5640, 0x4F8A5E, 0xCE9A3A, 0x3B3A40, 0x54508E, 0xF0EADB};
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 6; k++) for (int f = 0; f < 7; f++) {
            float z = 2f + 4f * k + 4f * (f + 0.5f) / 7f, x = 11f + s * 7.6f, sag = 0.5f * M4.sin(3.1416f * (f + 0.5f) / 7f), y = 8.35f - sag;
            stuff(Mesh.PLASTER, flags[(k * 7 + f * 3 + (s < 0 ? 0 : 2)) % flags.length], 0.9f);
            float g0 = glow(x, y, z, -s, 0f, 0f), g1 = day(x, y, z, -s, 0f, 0f);
            for (int e = -1; e <= 1; e += 2) {
                m.open = g0;
                m.day = g1;
                int p = m.corner(x, W + y, F + z - 0.23f, e, 0f, 0f, 0f, 0f), q = m.corner(x, W + y, F + z + 0.23f, e, 0f, 0f, 0.46f, 0f), r = m.corner(x, W + y - 0.55f, F + z, e, 0f, 0f, 0.23f, 0.55f);
                if (e > 0) m.tri(p, q, r); else m.tri(p, r, q);
            }
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** At the far end, over the goal, three rows more, across. */
    private void farStand() {
        for (int k = 0; k < Benches.ROWS; k++) {
            float d0 = Benches.FAR + Benches.ROW * k, y = Benches.STEP * (k + 1);
            stuff(Mesh.WOOD, 0xB8925F, 0.7f);
            box(Benches.LEFT, 0f, d0, Benches.RIGHT, y - 0.07f, k == Benches.ROWS - 1 ? DEEP - WALL : d0 + Benches.ROW);
            for (int b = 0; b < 3; b++) {
                stuff(Mesh.WOOD, b == 1 ? 0xEBCB94 : 0xDDB67C, 0.55f);
                float in = d0 + 0.17f * b + 0.02f * b;
                box(Benches.LEFT - 0.04f, y - 0.06f, in, Benches.RIGHT + 0.04f, y, in + 0.17f);
            }
        }
    }

    /** Three rows of benches down each side; of boards, on boxes. */
    private void stands() {
        for (int s = 0; s < 2; s++) for (int k = 0; k < 3; k++) {
            float d0 = WALL + 1.35f * (2 - k), d1 = d0 + 1.35f, y = 0.46f * (k + 1);
            float x0 = s == 0 ? d0 : WIDE - d1, x1 = s == 0 ? d1 : WIDE - d0;
            stuff(Mesh.WOOD, 0x9C7A54, 0.7f);
            box(x0, 0f, 7.6f, x1, y - 0.07f, 24.2f);
            // the seat of each: three boards
            for (int b = 0; b < 3; b++) {
                stuff(Mesh.WOOD, b == 1 ? 0xD6B07A : 0xCBA36C, 0.55f);
                float in = s == 0 ? x1 - 0.17f * (b + 1) - 0.02f * b : x0 + 0.17f * b + 0.02f * b;
                box(in, y - 0.06f, 7.55f, in + 0.17f, y, 24.25f);
            }
        }
    }

    private void lamps() {
        for (int i = 0; i < bulbs.length; i++) {
            float x = bulbs[i][0], z = bulbs[i][2], y = bulbs[i][1] + 0.2f, r = 0.52f;
            if (z > DEEP - 2f) {
                m.of(Mesh.PLASTER, IRON, 0.5f, Mesh.METAL);
                m.pipe(new float[]{x, W + y - 0.55f, F + DEEP - WALL, 0.03f, x, W + y - 0.52f, F + z + 0.2f, 0.03f, x, W + y - 0.34f, F + z, 0.03f}, 6);
                m.of(Mesh.PLASTER, 0xFFF1DC, 0.3f, Mesh.BULB);
                m.lathe(x, F + z, new float[]{0f, W + y - 0.36f, 0.12f, W + y - 0.32f, 0.19f, W + y - 0.18f, 0.15f, W + y - 0.05f, 0f, W + y + 0.01f}, 14);
                continue;
            }
            float a = (x - 11f) / (11f - WALL), top = SPRING + RISE * (float) Math.sqrt(1f - a * a);
            m.of(Mesh.PLASTER, IRON, 0.5f, Mesh.METAL);
            m.pipe(new float[]{x, W + y + 0.3f, F + z, 0.018f, x, W + top, F + z, 0.018f}, 5);
            stuff(Mesh.PLASTER, 0x2F5D5A, 0.4f);
            m.open = 0.55f;
            m.lathe(x, F + z, new float[]{r, W + y - 0.02f, r * 0.86f, W + y + 0.12f, 0.16f, W + y + 0.30f, 0.05f, W + y + 0.42f, 0f, W + y + 0.42f}, 20);
            m.open = 1f;
            m.of(Mesh.PLASTER, 0xFFF1DC, 0.3f, Mesh.BULB);
            m.lathe(x, F + z, new float[]{0f, W + y - 0.10f, r * 0.55f, W + y - 0.07f, r * 0.92f, W + y, 0f, W + y + 0.01f}, 20);
        }
    }

    // ---- what stands on the ice, about its middle ----

    private static Arena apart() {
        Arena h = new Arena();
        h.m = new Mesh();
        h.m.at = new float[16];
        M4.place(h.m.at, -ICE_U, -W - ICE, -F - ICE_V, 0f, 0f, 0f);
        return h;
    }

    /** The outline of the ice, so far out from where the puck is turned back: points, x and z, round it, from the middle of the far end. */
    private static float[] outline(float out) {
        float b = Rink.B * Rink.S, l = Rink.L * Rink.S, r = Rink.RC * Rink.S;
        int n = 7;
        float[] o = new float[4 * (n + 1) * 2];
        int k = 0;
        for (int q = 0; q < 4; q++) for (int i = 0; i <= n; i++) {
            float a = 1.5708f * (q + i / (float) n), sx = q == 0 || q == 3 ? 1f : -1f, sz = q < 2 ? 1f : -1f;
            o[k++] = sx * (b - r) + (r + out) * M4.cos(a);
            o[k++] = sz * (l - r) + (r + out) * M4.sin(a);
        }
        return o;
    }

    /** The boards, but for the goals' mouths and the gate; the goals; what frames the gate. */
    static Mesh boards() {
        Arena h = apart();
        float[] in = outline(0f), out = outline(THICK), lip = outline(-0.03f), rim = outline(THICK + 0.03f);
        int n = in.length / 2;
        float g = Rink.GOAL * Rink.S, gx = Rink.GATE_X * Rink.S, gh = Rink.GATE_HALF * Rink.S, l = Rink.L * Rink.S;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ax = in[i * 2], az = in[i * 2 + 1], bx = in[j * 2], bz = in[j * 2 + 1];
            boolean end = Math.abs(az - bz) < 1e-3f && Math.abs(Math.abs(az) - l) < 1e-3f;
            if (!end) { h.board(in, out, lip, rim, i, j, 0f, 1f); continue; }
            // an end: a goal in the middle of it; in the near one, the gate
            float[] cuts = az > 0f ? new float[]{-g, g} : new float[]{-g, g, gx - gh, gx + gh};
            java.util.Arrays.sort(cuts);
            boolean back = bx < ax;
            float from = 0f;
            for (int c = 0; c < cuts.length; c += 2) {
                int p = back ? cuts.length - 1 - c : c, q = back ? p - 1 : p + 1;
                float t0 = (cuts[p] - ax) / (bx - ax), t1 = (cuts[q] - ax) / (bx - ax);
                h.board(in, out, lip, rim, i, j, from, t0);
                from = t1;
            }
            h.board(in, out, lip, rim, i, j, from, 1f);
        }
        for (int e = -1; e <= 1; e += 2) h.goal(e, g, l);
        // two posts to the gate
        h.stuff(Mesh.PLASTER, CORAL, 0.5f);
        for (int s = -1; s <= 1; s += 2) {
            float x = ICE_U + gx + s * (gh + 0.06f), z = ICE_V - l - THICK * 0.5f;
            h.box(x - 0.07f, 0f, z - THICK * 0.5f - 0.05f, x + 0.07f, HIGH + 0.22f, z + THICK * 0.5f + 0.05f);
        }
        h.m.at = null;
        return h.m.trim();
    }

    /** One length of the boards, a part of the way from a point of the outline to the next: a yellow foot, white, a coral rail on top. */
    private void board(float[] in, float[] out, float[] lip, float[] rim, int i, int j, float t0, float t1) {
        if (t1 - t0 < 1e-3f) return;
        for (int k = 0; k < 3; k++) {
            float y0 = k == 0 ? 0f : k == 1 ? 0.20f : HIGH - 0.10f, y1 = k == 0 ? 0.20f : k == 1 ? HIGH - 0.10f : HIGH;
            stuff(k == 2 ? Mesh.WOOD : Mesh.PLASTER, k == 0 ? 0xE9BE4C : k == 1 ? WHITE : CORAL, k == 1 ? 0.35f : 0.5f);
            float[] a = k == 2 ? lip : in, b = k == 2 ? rim : out;
            float ax = ICE_U + a[i * 2] + (a[j * 2] - a[i * 2]) * t0, az = ICE_V + a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * t0, bx = ICE_U + a[i * 2] + (a[j * 2] - a[i * 2]) * t1, bz = ICE_V + a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * t1;
            float cx = ICE_U + b[i * 2] + (b[j * 2] - b[i * 2]) * t0, cz = ICE_V + b[i * 2 + 1] + (b[j * 2 + 1] - b[i * 2 + 1]) * t0, dx = ICE_U + b[i * 2] + (b[j * 2] - b[i * 2]) * t1, dz = ICE_V + b[i * 2 + 1] + (b[j * 2 + 1] - b[i * 2 + 1]) * t1;
            // round it goes with the ice on its left
            face(ax, y0, az, bx - ax, 0f, bz - az, 0f, y1 - y0, 0f, 1.2f);
            face(dx, y0, dz, cx - dx, 0f, cz - dz, 0f, y1 - y0, 0f, 1.2f);
            if (t0 > 0f) face(cx, y0, cz, ax - cx, 0f, az - cz, 0f, y1 - y0, 0f, 1.2f);
            if (t1 < 1f) face(bx, y0, bz, dx - bx, 0f, dz - bz, 0f, y1 - y0, 0f, 1.2f);
            if (k == 2) {
                // its top, not quite square where it goes round
                int first = m.verts;
                float[] p = {ax, az, bx, bz, dx, dz, cx, cz};
                for (int c = 0; c < 4; c++) {
                    m.open = glow(p[c * 2], y1, p[c * 2 + 1], 0f, 1f, 0f);
                    m.day = day(p[c * 2], y1, p[c * 2 + 1], 0f, 1f, 0f);
                    m.corner(p[c * 2], W + y1, F + p[c * 2 + 1], 0f, 1f, 0f, p[c * 2], p[c * 2 + 1]);
                }
                m.open = 1f;
                m.day = 0f;
                m.tri(first, first + 1, first + 2);
                m.tri(first, first + 2, first + 3);
            }
        }
    }

    /** A goal at an end: red pipes, a net of cord behind them. */
    private void goal(int e, float half, float l) {
        float z0 = ICE_V + e * l, z1 = ICE_V + e * (l + 0.95f), top = 0.95f;
        m.of(Mesh.PLASTER, 0xC8352B, 0.35f, Mesh.ROOM);
        lit(ICE_U, 1.4f, z0);
        float a = m.open, d = m.day;
        m.open = a;
        m.day = d;
        for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{ICE_U + s * half, W, F + z0, 0.055f, ICE_U + s * half, W + top, F + z0, 0.055f}, 8);
        m.pipe(new float[]{ICE_U - half, W + top, F + z0, 0.055f, ICE_U + half, W + top, F + z0, 0.055f}, 8);
        m.pipe(new float[]{ICE_U - half, W + 0.05f, F + z0, 0.045f, ICE_U - half + 0.15f, W + 0.05f, F + z1, 0.045f, ICE_U + half - 0.15f, W + 0.05f, F + z1, 0.045f, ICE_U + half, W + 0.05f, F + z0, 0.045f}, 8);
        m.of(Mesh.PLASTER, 0xEDEFEA, 0.9f, Mesh.ROOM);
        for (int i = 0; i <= 12; i++) {
            float u = i / 12f, x = ICE_U - half + 2f * half * u, x1 = ICE_U - (half - 0.15f) + 2f * (half - 0.15f) * u;
            m.pipe(new float[]{x, W + top, F + z0, 0.011f, x1, W + top * 0.62f, F + z0 + (z1 - z0) * 0.62f, 0.011f, x1, W + 0.05f, F + z1, 0.011f}, 4);
        }
        for (int i = 1; i <= 7; i++) {
            float u = i / 7f, y = u < 0.62f ? top * (1f - 0.38f * u / 0.62f) : top * 0.62f * (1f - (u - 0.62f) / 0.38f) + 0.05f, z = z0 + (z1 - z0) * Math.min(1f, u < 0.62f ? u : 0.62f + 0.38f * (u - 0.62f) / 0.38f);
            m.pipe(new float[]{ICE_U - half + 0.1f * u, W + 0.05f, F + z, 0.011f, ICE_U - half + 0.05f, W + y, F + z, 0.011f, ICE_U + half - 0.05f, W + y, F + z, 0.011f, ICE_U + half - 0.1f * u, W + 0.05f, F + z, 0.011f}, 4);
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** The gate's leaf, about its hinge: along x, as high as the boards. */
    static Mesh leaf() {
        Mesh o = new Mesh();
        float l = 2f * Rink.GATE_HALF * Rink.S;
        float[][] part = {{0f, 0.20f}, {0.20f, HIGH - 0.10f}, {HIGH - 0.10f, HIGH}};
        for (int k = 0; k < 3; k++) {
            o.of(k == 2 ? Mesh.WOOD : Mesh.PLASTER, k == 0 ? 0xE9BE4C : k == 1 ? WHITE : CORAL, 0.45f, Mesh.ROOM);
            o.open = 0.62f;
            o.box(0f, part[k][0], -0.10f, l, part[k][1], 0.10f);
        }
        return o.trim();
    }

    /** The ice itself: a sheet as the boards bound it, with a tongue into each goal. */
    static Mesh ice() {
        Arena h = apart();
        h.m.of(Mesh.PLASTER, 0xFFFFFF, 0.1f, Mesh.ICE);
        float b = Rink.B * Rink.S + 0.10f, l = Rink.L * Rink.S + 0.10f, r = Rink.RC * Rink.S + 0.10f, g = Rink.GOAL * Rink.S;
        h.sheet(-b, -l, b, l, 20, 34, b, l, r);
        for (int e = -1; e <= 1; e += 2) h.sheet(-g, e < 0 ? -l - 0.85f : l, g, e < 0 ? -l : l + 0.85f, 6, 3, 99f, 99f, 0f);
        h.m.at = null;
        return h.m.trim();
    }

    private void sheet(float x0, float z0, float x1, float z1, int n, int k, float b, float l, float r) {
        int first = m.verts;
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float x = x0 + (x1 - x0) * i / n, z = z0 + (z1 - z0) * j / k, ox = Math.abs(x) - (b - r), oz = Math.abs(z) - (l - r);
            if (ox > 0f && oz > 0f) {
                // into the round of the corner
                float d = (float) Math.sqrt(ox * ox + oz * oz), q = Math.max(ox, oz) / Math.max(1e-5f, d);
                x = Math.signum(x) * (b - r + ox * q);
                z = Math.signum(z) * (l - r + oz * q);
            }
            m.open = glow(ICE_U + x, ICE, ICE_V + z, 0f, 1f, 0f);
            m.day = day(ICE_U + x, ICE, ICE_V + z, 0f, 1f, 0f);
            m.corner(ICE_U + x, W + ICE, F + ICE_V + z, 0f, 1f, 0f, x, z);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int a = first + j * (n + 1) + i, c = a + n + 1;
            m.tri(a, c + 1, a + 1);
            m.tri(a, c, c + 1);
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** The puck, about the middle of its foot. */
    static Mesh puck() {
        Mesh o = new Mesh();
        float r = Rink.PR * Rink.S, h = 0.17f;
        o.of(Mesh.PLASTER, 0x1C1F24, 0.38f, Mesh.PAINT);
        o.lathe(0f, 0f, new float[]{r - 0.02f, 0f, r, 0.02f, r, h - 0.025f, r - 0.025f, h, 0f, h}, 30);
        o.of(Mesh.PLASTER, 0xE8743C, 0.5f, Mesh.PAINT);
        o.lathe(0f, 0f, new float[]{r * 0.62f, h + 0.001f, r * 0.62f, h + 0.005f, r * 0.40f, h + 0.005f, r * 0.40f, h + 0.001f}, 26);
        return o.trim();
    }
}
