package com.shumtugle.calasal;

/**
 * Beside the last house: two places under one roof, with nothing in them yet. What is to stand
 * there is drawn on the floor; by the way in, three pegs for keys, all bare. Its places are in a
 * frame of its own: along the front, up from the floor, in from the drive.
 */
final class Garage {
    static final float WIDE = 8.4f, DEEP = 7.2f, HIGH = 4.3f, LOW = 3.45f, WALL = 0.34f;
    /** The two ways in: the middle of each, half its breadth, its height. */
    static final float[] BAY = {2.15f, 6.25f};
    static final float HALF = 1.7f, GATE = 3.2f;
    /** Where it is in the house's frame; how far the drive slopes down before it. */
    private static final float AT_V = 0.4f, SLOPE = 5.2f;
    private static final int CREAM = 0xF1E6CF, STONE = 0xDCCFB6, LINE = 0xFFF6DA, IRON = 0x23302E, OAK = 0xA97B4E;
    static float x, z, yaw, floor;
    /** All there are, the same but for the place: by the last house of the road, by Freedie's; the last is Freedie's. */
    private static final java.util.ArrayList<float[]> SPOTS = new java.util.ArrayList<float[]>();

    static void none() { SPOTS.clear(); }

    private static void turn(float[] s) { x = s[0]; z = s[1]; yaw = s[2]; floor = s[3]; }

    private final Mesh m;
    private final Town t;

    private Garage(Town t, Mesh m) {
        this.t = t;
        this.m = m;
    }

    /** Where it goes, once the house stands. */
    static void place(Lot home, float at) {
        yaw = home.yaw;
        x = home.wx(at, AT_V);
        z = home.wz(at, AT_V);
        floor = -99f;
        for (float u = -0.3f; u <= WIDE + 0.3f; u += 0.3f) for (float v = -0.1f; v <= DEEP + 0.3f; v += 0.3f) floor = Math.max(floor, Ways.hill(wx(u, v), wz(u, v)) + 0.07f);
        SPOTS.add(new float[]{x, z, yaw, floor});
    }

    static float wx(float u, float v) { return x + u * M4.cos(yaw) - v * M4.sin(yaw); }

    static float wz(float u, float v) { return z + u * M4.sin(yaw) + v * M4.cos(yaw); }

    static float inX(float px, float pz) { return (px - x) * M4.cos(yaw) + (pz - z) * M4.sin(yaw); }

    static float inZ(float px, float pz) { return (pz - z) * M4.cos(yaw) - (px - x) * M4.sin(yaw); }

    /** How far a place is from its drive, which goes as far as the road; under 0, on it. */
    static float drive(float px, float pz) {
        float d = 99f;
        for (float[] s : SPOTS) {
            if (Math.abs(px - s[0]) + Math.abs(pz - s[1]) > 60f) continue;
            float c = M4.cos(s[2]), e = M4.sin(s[2]), u = (px - s[0]) * c + (pz - s[1]) * e, v = (pz - s[1]) * c - (px - s[0]) * e;
            d = Math.min(d, Math.max(Math.abs(u - WIDE * 0.5f) - 3.7f, Math.max((s == SPOTS.get(0) ? -19f : -9f) - v, v - 0.3f)));
        }
        return d;
    }

    /** Whether a place is to be kept free for it: under its roof, by its walls, on its drive. */
    static boolean over(float px, float pz, float by) {
        for (float[] s : SPOTS) {
            float c = M4.cos(s[2]), e = M4.sin(s[2]), u = (px - s[0]) * c + (pz - s[1]) * e, v = (pz - s[1]) * c - (px - s[0]) * e;
            if (u > -by && u < WIDE + by && v > -0.1f && v < DEEP + by) return true;
        }
        return drive(px, pz) < by * 0.6f;
    }

    static void build(Town t, Mesh whole, Mesh near) {
        for (float[] s : SPOTS) { turn(s); one(t, whole, near); }
    }

    private static void one(Town t, Mesh whole, Mesh near) {
        float[] at = new float[16];
        M4.place(at, x, floor, z, yaw, 0f, 0f);
        whole.at = near.at = at;
        Solid.frame(yaw, x, floor, z);
        Garage g = new Garage(t, whole);
        g.solid();
        g.shell();
        g.slope();
        new Garage(t, near).things();
        whole.at = near.at = null;
        whole.open = near.open = 1f;
        Solid.straight();
    }

    private static float ground(float u, float v) { return Ways.hill(wx(u, v), wz(u, v)) - floor; }

    private void solid() {
        float d = DEEP, w = WIDE;
        Solid.block(0f, 0f, w, d, -2.2f, 0f);
        Solid.block(0f, 0f, WALL, d, -0.1f, LOW);
        Solid.block(w - WALL, 0f, w, d, -0.1f, LOW);
        Solid.block(0f, d - WALL, w, d, -0.1f, LOW);
        Solid.block(0f, 0f, BAY[0] - HALF, WALL, -0.1f, HIGH);
        Solid.block(BAY[0] + HALF, 0f, BAY[1] - HALF, WALL, -0.1f, HIGH);
        Solid.block(BAY[1] + HALF, 0f, w, WALL, -0.1f, HIGH);
        Solid.block(0f, 0f, w, WALL, GATE, HIGH);
        // the roof, in steps low enough to walk up
        int n = 10;
        for (int i = 0; i < n; i++) {
            float a = -0.45f + (d + 0.8f) * i / n, b = a + (d + 0.8f) / n, y = roof((a + b) * 0.5f);
            Solid.block(-0.3f, a, w + 0.3f, b, y - 0.22f, y);
        }
        // the bench at the back, the wheels in the corner
        Solid.block(5.2f, d - WALL - 0.7f, 7.7f, d - WALL, 0f, 0.98f);
        Solid.post(0.85f, d - 0.95f, 0.46f, 0f, 0.95f);
    }

    private static float roof(float v) { return HIGH + 0.10f - (HIGH - LOW) * v / DEEP; }

    /** A face of it, lit less the farther in under the roof it is: four corners, how open the first two are and the last two. */
    private void face(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        // cut across, so that the light may fall off along it
        float l = Math.max(Math.abs(bz - az), Math.abs(cz - bz));
        int n = Math.max(1, Math.round(l / 1.2f));
        boolean along = Math.abs(bz - az) > Math.abs(cz - bz);
        for (int i = 0; i < n; i++) {
            float p = i / (float) n, q = (i + 1f) / n;
            float mid = az + ((along ? bz : dz) - az) * (p + q) * 0.5f;
            m.open = dusk(mid);
            if (along) m.quad(ax + (bx - ax) * p, ay + (by - ay) * p, az + (bz - az) * p, ax + (bx - ax) * q, ay + (by - ay) * q, az + (bz - az) * q, dx + (cx - dx) * q, dy + (cy - dy) * q, dz + (cz - dz) * q, dx + (cx - dx) * p, dy + (cy - dy) * p, dz + (cz - dz) * p);
            else m.quad(ax + (dx - ax) * p, ay + (dy - ay) * p, az + (dz - az) * p, bx + (cx - bx) * p, by + (cy - by) * p, bz + (cz - bz) * p, bx + (cx - bx) * q, by + (cy - by) * q, bz + (cz - bz) * q, ax + (dx - ax) * q, ay + (dy - ay) * q, az + (dz - az) * q);
        }
        m.open = 1f;
    }

    private static float dusk(float v) { return v < 0.05f ? 1f : Math.max(0.24f, 0.82f - 0.105f * v); }

    /** The front's wall from one height to another, but for the ways in; looking out (way -1) or in. */
    private void front(float y0, float y1, float v, float way) {
        float from = 0f;
        for (int i = 0; i <= BAY.length; i++) {
            float to = i < BAY.length ? BAY[i] - HALF : WIDE;
            flat(from, to, y0, Math.min(y1, GATE), v, way);
            from = i < BAY.length ? BAY[i] + HALF : WIDE;
        }
        flat(0f, WIDE, Math.max(y0, GATE), y1, v, way);
    }

    private void flat(float a, float b, float y0, float y1, float v, float way) {
        if (b - a < 0.01f || y1 - y0 < 0.01f) return;
        if (way < 0f) m.quad(b, y0, v, a, y0, v, a, y1, v, b, y1, v); else m.quad(a, y0, v, b, y0, v, b, y1, v, a, y1, v);
    }

    private void shell() {
        float w = WIDE, d = DEEP, i = WALL, foot = -2f;
        // without: a foot of stone, cream over it
        for (int s = 0; s < 2; s++) {
            float y0 = s == 0 ? 0f : 0.9f, y1 = s == 0 ? 0.9f : HIGH;
            m.of(Mesh.PLASTER, s == 0 ? STONE : CREAM, 0.9f, Mesh.DULL);
            front(y0, y1, 0f, -1f);
            m.quad(w, y0, d, w, y0, 0f, w, s == 0 ? y1 : HIGH, 0f, w, s == 0 ? y1 : LOW, d);
            m.quad(0f, y0, 0f, 0f, y0, d, 0f, s == 0 ? y1 : LOW, d, 0f, s == 0 ? y1 : HIGH, 0f);
            m.quad(0f, y0, d, w, y0, d, w, s == 0 ? y1 : LOW, d, 0f, s == 0 ? y1 : LOW, d);
        }
        m.of(Mesh.ROCK, 0xCDBFA4, 0.9f, Mesh.DULL);
        float e = 0.05f;
        m.quad(w + e, foot, d + e, w + e, foot, -e, w + e, 0f, -e, w + e, 0f, d + e);
        m.quad(-e, foot, -e, -e, foot, d + e, -e, 0f, d + e, -e, 0f, -e);
        m.quad(-e, foot, d + e, w + e, foot, d + e, w + e, 0f, d + e, -e, 0f, d + e);
        // within: lime-washed, a floor of pale stone rubbed smooth
        m.of(Mesh.PLASTER, 0xEDE4D2, 0.9f, Mesh.DULL);
        m.open = 0.62f;
        front(0f, HIGH - 0.1f, i, 1f);
        m.open = 1f;
        face(i, 0f, d - i, i, 0f, i, i, HIGH - 0.02f, i, i, LOW + 0.02f, d - i);
        face(w - i, 0f, i, w - i, 0f, d - i, w - i, LOW + 0.02f, d - i, w - i, HIGH - 0.02f, i);
        m.open = dusk(d);
        flat(i, w - i, 0f, LOW + 0.05f, d - i, -1f);
        m.of(Mesh.GRANITE, 0xBDB4A4, 0.62f, Mesh.DULL);
        face(0f, 0f, d, w, 0f, d, w, 0f, 0f, 0f, 0f, 0f);
        // the ways in: a frame of stone, the shutter rolled up in its box
        for (float b : BAY) {
            m.of(Mesh.GRANITE, 0xE6DCC8, 0.8f, Mesh.DULL);
            for (int s = -1; s <= 1; s += 2) m.box(Math.min(b + s * HALF, b + s * (HALF + 0.16f)), 0f, -0.07f, Math.max(b + s * HALF, b + s * (HALF + 0.16f)), GATE, 0f);
            m.box(b - HALF - 0.16f, GATE, -0.09f, b + HALF + 0.16f, GATE + 0.2f, 0f);
            m.of(Mesh.PLASTER, STONE, 0.9f, Mesh.DULL);
            m.open = 0.8f;
            m.quad(b - HALF, 0f, i, b - HALF, 0f, 0f, b - HALF, GATE, 0f, b - HALF, GATE, i);
            m.quad(b + HALF, 0f, 0f, b + HALF, 0f, i, b + HALF, GATE, i, b + HALF, GATE, 0f);
            m.quad(b - HALF, GATE, 0f, b + HALF, GATE, 0f, b + HALF, GATE, i, b - HALF, GATE, i);
            m.of(Mesh.WOOD, Town.TURQUOISE, 0.55f, Mesh.DULL);
            m.box(b - HALF, GATE - 0.34f, 0.05f, b + HALF, GATE, i + 0.10f);
            m.shade(0.7f);
            for (int k = 0; k < 3; k++) m.box(b - HALF, GATE - 0.31f + 0.10f * k, 0.035f, b + HALF, GATE - 0.29f + 0.10f * k, 0.06f);
            m.open = 1f;
        }
        // the roof: tiles that slope to the back, boards and beams under them, a gutter
        float a0 = -0.45f, a1 = d + 0.35f, u0 = -0.3f, u1 = w + 0.3f, y0 = roof(a0), y1 = roof(a1);
        m.of(Mesh.TILES, 0xC4643F, 0.8f, Mesh.DULL);
        m.quad(u0, y1, a1, u1, y1, a1, u1, y0, a0, u0, y0, a0);
        m.of(Mesh.WOOD, 0x8A6240, 0.7f, Mesh.DULL);
        m.quad(u1, y0 - 0.16f, a0, u0, y0 - 0.16f, a0, u0, y0, a0, u1, y0, a0);
        m.quad(u0, y1 - 0.16f, a1, u1, y1 - 0.16f, a1, u1, y1, a1, u0, y1, a1);
        m.quad(u0, y0 - 0.16f, a0, u0, y1 - 0.16f, a1, u0, y1, a1, u0, y0, a0);
        m.quad(u1, y1 - 0.16f, a1, u1, y0 - 0.16f, a0, u1, y0, a0, u1, y1, a1);
        face(u0, y0 - 0.16f, a0, u1, y0 - 0.16f, a0, u1, y1 - 0.16f, a1, u0, y1 - 0.16f, a1);
        for (int k = 0; k < 5; k++) {
            float u = 0.5f + (w - 1f) * k / 4f;
            m.of(Mesh.WOOD, 0x6E4A2C, 0.6f, Mesh.DULL);
            for (int s = -1; s <= 1; s += 2) {
                float q = u + s * 0.08f;
                if (s < 0) face(q, roof(a0) - 0.36f, a0 + 0.1f, q, roof(d) - 0.36f, d, q, roof(d) - 0.16f, d, q, roof(a0) - 0.16f, a0 + 0.1f); else face(q, roof(d) - 0.36f, d, q, roof(a0) - 0.36f, a0 + 0.1f, q, roof(a0) - 0.16f, a0 + 0.1f, q, roof(d) - 0.16f, d);
            }
            face(u - 0.08f, roof(a0) - 0.36f, a0 + 0.1f, u + 0.08f, roof(a0) - 0.36f, a0 + 0.1f, u + 0.08f, roof(d) - 0.36f, d, u - 0.08f, roof(d) - 0.36f, d);
            m.quad(u + 0.08f, roof(a0) - 0.36f, a0 + 0.1f, u - 0.08f, roof(a0) - 0.36f, a0 + 0.1f, u - 0.08f, roof(a0) - 0.16f, a0 + 0.1f, u + 0.08f, roof(a0) - 0.16f, a0 + 0.1f);
        }
        // a lantern between the two ways in
        float mid = (BAY[0] + BAY[1]) * 0.5f;
        m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
        m.box(mid - 0.02f, 2.62f, -0.26f, mid + 0.02f, 2.66f, 0f);
        m.lathe(mid, -0.26f, new float[]{0.13f, 2.56f, 0.04f, 2.68f, 0f, 2.69f}, 8);
        m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
        m.lathe(mid, -0.26f, new float[]{0.0f, 2.26f, 0.07f, 2.28f, 0.095f, 2.56f}, 8);
    }

    /** Where its lantern is: in the world. */
    static float[] lantern() { float mid = (BAY[0] + BAY[1]) * 0.5f; return new float[]{wx(mid, -1.4f), floor + 2.5f, wz(mid, -1.4f)}; }

    /** From its floor down to the ground before it: slabs, each a little lower than the last. */
    private void slope() {
        int n = 18, k = 6;
        float a = 0.25f, b = WIDE - 0.25f;
        for (int j = 0; j < n; j++) for (int i = 0; i < k; i++) {
            float u0 = a + (b - a) * i / k, u1 = a + (b - a) * (i + 1) / k, v0 = -SLOPE * j / n, v1 = -SLOPE * (j + 1) / n;
            float y00 = down(u0, v0), y10 = down(u1, v0), y01 = down(u0, v1), y11 = down(u1, v1);
            m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
            m.quad(u0, y00, v0, u1, y10, v0, u1, y11, v1, u0, y01, v1);
            Solid.block(u0, v1, u1, v0, -2.4f, (y00 + y10 + y01 + y11) * 0.25f);
            m.of(Mesh.ROCK, 0xCDBFA4, 0.9f, Mesh.DULL);
            if (i == 0) m.quad(u0, y01 - 1.4f, v1, u0, y00 - 1.4f, v0, u0, y00, v0, u0, y01, v1);
            if (i == k - 1) m.quad(u1, y10 - 1.4f, v0, u1, y11 - 1.4f, v1, u1, y11, v1, u1, y10, v0);
        }
    }

    private static float down(float u, float v) {
        float k = -v / SLOPE, g = ground(u, v) + 0.03f, e = ground(u, -SLOPE) + 0.03f;
        k = k * k * (3f - 2f * k);
        return Math.max(g, e * k);
    }

    /** Where the first peg is, in the world; which way it looks. */
    static void peg(float[] o) { M4.place(o, wx(1.88f, DEEP - WALL - 0.135f), floor + 1.80f, wz(1.88f, DEEP - WALL - 0.135f), yaw, 0f, 0f); }

    /** A key on a ring with a tag, hung from nought. */
    static Mesh key() {
        final Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xC79A48, 0.28f, Mesh.METAL);
        float[] ring = new float[13 * 4];
        for (int i = 0; i <= 12; i++) { ring[i * 4] = 0.042f * M4.cos(i * 0.5236f); ring[i * 4 + 1] = -0.042f + 0.042f * M4.sin(i * 0.5236f); ring[i * 4 + 2] = 0f; ring[i * 4 + 3] = 0.006f; }
        m.pipe(ring, 6);
        m.pipe(new float[]{0f, -0.08f, 0f, 0.012f, 0.015f, -0.26f, 0f, 0.012f}, 7);
        m.box(0.015f, -0.26f, -0.007f, 0.070f, -0.235f, 0.007f);
        m.box(0.013f, -0.225f, -0.007f, 0.055f, -0.205f, 0.007f);
        m.of(Mesh.PLASTER, 0x2C8A82, 0.5f, Mesh.PAINT);
        m.box(-0.075f, -0.215f, -0.006f, -0.020f, -0.085f, 0.006f);
        return m.trim();
    }

    // ---- what is in it ----

    /** A stripe of paint on the floor from one place to another, so broad. */
    private void line(float ax, float az, float bx, float bz, float w) {
        float dx = bx - ax, dz = bz - az, l = (float) Math.sqrt(dx * dx + dz * dz), y = 0.006f;
        if (l < 1e-3f) return;
        dx *= w * 0.5f / l;
        dz *= w * 0.5f / l;
        ax -= dx; az -= dz; bx += dx; bz += dz;
        int n = Math.max(1, Math.round(Math.abs(bz - az) / 1.2f));
        for (int i = 0; i < n; i++) {
            float p = i / (float) n, q = (i + 1f) / n, px = ax + (bx - ax) * p, pz = az + (bz - az) * p, qx = ax + (bx - ax) * q, qz = az + (bz - az) * q;
            m.open = dusk((pz + qz) * 0.5f);
            m.quad(px - dz, y, pz + dx, qx - dz, y, qz + dx, qx + dz, y, qz - dx, px + dz, y, pz - dx);
        }
    }

    /** A shape in paint: places one after another, two numbers each, joined; round to the first again, or not. */
    private void lines(float cx, float cz, float w, boolean shut, float... p) {
        int n = p.length / 2;
        for (int i = 0; i < (shut ? n : n - 1); i++) { int j = (i + 1) % n; line(cx + p[i * 2], cz + p[i * 2 + 1], cx + p[j * 2], cz + p[j * 2 + 1], w); }
    }

    /** A frame round (cx, cz) with its corners cut. */
    private void frame(float cx, float cz, float hx, float hz, float c, float w) { lines(cx, cz, w, true, -hx + c, -hz, hx - c, -hz, hx, -hz + c, hx, hz - c, hx - c, hz, -hx + c, hz, -hx, hz - c, -hx, -hz + c); }

    private void patch(float x0, float z0, float x1, float z1) { line((x0 + x1) * 0.5f, z0 + (x1 - x0) * 0.5f, (x0 + x1) * 0.5f, z1 - (x1 - x0) * 0.5f, x1 - x0); }

    private void things() {
        // what is to stand here, from above: a pickup; something with four fat wheels and a bar to hold
        m.of(Mesh.PLASTER, LINE, 0.75f, Mesh.DULL);
        float c = 3.7f, b = BAY[0];
        frame(b, c, 1.05f, 2.7f, 0.28f, 0.07f);
        lines(b, c, 0.06f, false, -0.86f, -0.95f, -0.66f, -1.18f, 0.66f, -1.18f, 0.86f, -0.95f);
        lines(b, c, 0.06f, true, -0.80f, 0.32f, 0.80f, 0.32f, 0.80f, -0.62f, -0.80f, -0.62f);
        frame(b, c + 1.52f, 0.86f, 0.98f, 0.05f, 0.06f);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { float u = b + s * 1.20f, v = c + (k == 0 ? -1.55f : 1.55f); patch(u - 0.10f, v - 0.36f, u + 0.10f, v + 0.36f); }
        b = BAY[1];
        c = 3.2f;
        frame(b, c, 0.34f, 1.05f, 0.14f, 0.07f);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) {
            float u = b + s * 0.78f, v = c + (k == 0 ? -0.80f : 0.80f);
            patch(u - 0.18f, v - 0.36f, u + 0.18f, v + 0.36f);
            line(b + s * 0.34f, v, b + s * 0.60f, v, 0.08f);
        }
        lines(b, c, 0.07f, false, -0.66f, -0.18f, -0.42f, -0.34f, 0.42f, -0.34f, 0.66f, -0.18f);
        lines(b, c, 0.06f, true, -0.20f, 0.10f, 0.20f, 0.10f, 0.20f, 0.78f, -0.20f, 0.78f);
        // round either, the place itself
        for (float q : BAY) lines(q, 3.45f, 0.10f, false, -1.55f, -2.9f, -1.55f, 2.75f, 1.55f, 2.75f, 1.55f, -2.9f);
        float back = DEEP - WALL;
        m.open = 0.42f;
        bench(back);
        keys(back);
        // two old wheels lying one on the other; a broom beside them
        for (int k = 0; k < 2; k++) {
            float y = 0.30f * k;
            m.of(Mesh.PLASTER, 0x2A2826, 0.85f, Mesh.DULL);
            m.lathe(0.85f + 0.05f * k, DEEP - 0.95f, new float[]{0.22f, y + 0.03f, 0.38f, y, 0.46f, y + 0.07f, 0.47f, y + 0.22f, 0.38f, y + 0.29f, 0.24f, y + 0.26f, 0.22f, y + 0.20f, 0f, y + 0.18f}, 18);
        }
        m.of(Mesh.WOOD, OAK, 0.6f, Mesh.DULL);
        m.pipe(new float[]{0.62f, 0.12f, 4.9f, 0.016f, 0.40f, 1.75f, 4.95f, 0.016f}, 6);
        m.of(Mesh.WOOD, 0xC9A24E, 0.9f, Mesh.DULL);
        m.box(0.44f, 0f, 4.72f, 0.80f, 0.17f, 5.08f);
        // a lamp under a tin shade over each
        for (float q : BAY) {
            float y = roof(3.4f) - 0.4f;
            m.of(Mesh.PLASTER, IRON, 0.5f, Mesh.DULL);
            m.box(q - 0.008f, y - 0.5f, 3.392f, q + 0.008f, y + 0.24f, 3.408f);
            m.of(Mesh.PLASTER, 0xE2735A, 0.5f, Mesh.DULL);
            m.lathe(q, 3.4f, new float[]{0.32f, y - 0.72f, 0.27f, y - 0.62f, 0.07f, y - 0.5f, 0f, y - 0.48f}, 16);
            m.lathe(q, 3.4f, new float[]{0f, y - 0.52f, 0.06f, y - 0.54f, 0.26f, y - 0.64f, 0.315f, y - 0.725f}, 16);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(q, 3.4f, new float[]{0f, y - 0.76f, 0.07f, y - 0.72f, 0.06f, y - 0.62f, 0f, y - 0.58f}, 10);
        }
        m.open = 1f;
    }

    /** A bench of thick boards; over it, on a board, the outline of each tool, and only one of them there. */
    private void bench(float back) {
        m.of(Mesh.WOOD, OAK, 0.6f, Mesh.DULL);
        m.box(5.2f, 0.88f, back - 0.7f, 7.7f, 0.98f, back);
        m.of(Mesh.WOOD, 0x6E4A2C, 0.6f, Mesh.DULL);
        for (float u : new float[]{5.28f, 7.5f}) for (float v : new float[]{back - 0.66f, back - 0.14f}) m.box(u, 0f, v, u + 0.12f, 0.88f, v + 0.12f);
        m.box(5.3f, 0.26f, back - 0.62f, 7.6f, 0.31f, back - 0.05f);
        m.of(Mesh.WOOD, 0x9A8462, 0.7f, Mesh.DULL);
        for (int k = 0; k < 3; k++) { m.shade(k == 1 ? 0.8f : 1f); m.box(5.45f + 0.62f * k, 0.31f, back - 0.55f, 5.95f + 0.62f * k, 0.62f + 0.05f * (k % 2), back - 0.12f); }
        m.of(Mesh.PLASTER, 0x3F6F72, 0.5f, Mesh.DULL);
        m.lathe(7.35f, back - 0.4f, new float[]{0.09f, 0.98f, 0.10f, 1.0f, 0.10f, 1.22f, 0.085f, 1.23f, 0f, 1.23f}, 12);
        m.of(Mesh.PLASTER, 0xE2735A, 0.5f, Mesh.DULL);
        m.lathe(7.12f, back - 0.3f, new float[]{0.07f, 0.98f, 0.075f, 1.0f, 0.075f, 1.14f, 0.065f, 1.15f, 0f, 1.15f}, 12);
        // the board
        float v = back - 0.05f;
        m.of(Mesh.WOOD, 0x5E8078, 0.8f, Mesh.DULL);
        m.box(5.3f, 1.42f, v, 7.6f, 2.55f, back);
        m.of(Mesh.PLASTER, LINE, 0.8f, Mesh.DULL);
        // a saw, a spanner, a square, a plane: painted
        on(v, 5.45f, 2.15f, 5.62f, 2.38f);
        on(v, 5.62f, 2.20f, 6.30f, 2.34f);
        on(v, 5.55f, 1.58f, 5.62f, 1.98f);
        on(v, 5.49f, 1.94f, 5.54f, 2.05f);
        on(v, 5.63f, 1.94f, 5.68f, 2.05f);
        on(v, 5.49f, 1.94f, 5.68f, 1.98f);
        on(v, 5.95f, 1.58f, 6.02f, 2.05f);
        on(v, 6.02f, 1.58f, 6.30f, 1.65f);
        // the mallet: head and handle, painted, and the thing itself on its peg
        on(v, 6.62f, 2.10f, 7.14f, 2.40f);
        on(v, 6.83f, 1.55f, 6.93f, 2.10f);
        m.of(Mesh.WOOD, OAK, 0.6f, Mesh.DULL);
        m.box(6.845f, 1.58f, v - 0.10f, 6.915f, 2.12f, v - 0.03f);
        m.of(Mesh.WOOD, 0x8A5A34, 0.55f, Mesh.DULL);
        m.box(6.65f, 2.12f, v - 0.17f, 7.11f, 2.37f, v - 0.01f);
    }

    /** Something flat on the back wall's board. */
    private void on(float v, float a, float y0, float b, float y1) { m.quad(b, y0, v - 0.004f, a, y0, v - 0.004f, a, y1, v - 0.004f, b, y1, v - 0.004f); }

    /** Three pegs for keys, each with a little picture over it: a pickup, a four-wheeled thing, a helicopter. */
    private void keys(float back) {
        float x0 = 1.55f, y0 = 1.62f, v = back - 0.05f;
        m.of(Mesh.WOOD, 0x6E4A2C, 0.6f, Mesh.DULL);
        m.box(x0, y0, v, x0 + 1.95f, y0 + 0.80f, back);
        for (int k = 0; k < 3; k++) {
            float c = x0 + 0.33f + 0.645f * k, y = y0 + 0.50f;
            m.of(Mesh.PLASTER, 0x0F2F3A, 0.6f, Mesh.DULL);
            on(v, c - 0.27f, y0 + 0.30f, c + 0.27f, y0 + 0.73f);
            m.of(Mesh.PLASTER, LINE, 0.7f, Mesh.DULL);
            float q = v - 0.003f;
            if (k == 0) {
                on(q, c - 0.20f, y - 0.03f, c + 0.20f, y + 0.04f);
                on(q, c - 0.10f, y + 0.04f, c + 0.03f, y + 0.12f);
                dot(q, c - 0.12f, y - 0.05f, 0.045f);
                dot(q, c + 0.12f, y - 0.05f, 0.045f);
            } else if (k == 1) {
                on(q, c - 0.11f, y, c + 0.12f, y + 0.045f);
                on(q, c - 0.12f, y + 0.045f, c - 0.09f, y + 0.12f);
                on(q, c - 0.15f, y + 0.10f, c - 0.07f, y + 0.125f);
                dot(q, c - 0.12f, y - 0.03f, 0.07f);
                dot(q, c + 0.12f, y - 0.03f, 0.07f);
            } else {
                dot(q, c - 0.05f, y, 0.08f);
                on(q, c - 0.02f, y - 0.01f, c + 0.20f, y + 0.02f);
                on(q, c + 0.17f, y - 0.03f, c + 0.20f, y + 0.07f);
                on(q, c - 0.21f, y + 0.105f, c + 0.11f, y + 0.125f);
                on(q, c - 0.06f, y + 0.07f, c - 0.04f, y + 0.11f);
                on(q, c - 0.14f, y - 0.115f, c + 0.05f, y - 0.095f);
            }
            m.of(Mesh.PLASTER, 0xC79A48, 0.3f, Mesh.METAL);
            m.pipe(new float[]{c, y0 + 0.17f, v, 0.013f, c, y0 + 0.155f, v - 0.07f, 0.013f, c, y0 + 0.20f, v - 0.09f, 0.013f}, 6);
        }
    }

    private void dot(float v, float cx, float cy, float r) {
        int n = 14, c = m.corner(cx, cy, v - 0.004f, 0f, 0f, -1f, cx, cy), last = -1;
        for (int i = 0; i <= n; i++) {
            float a = 6.28318f * i / n;
            int e = m.corner(cx + r * M4.cos(a), cy + r * M4.sin(a), v - 0.004f, 0f, 0f, -1f, cx, cy);
            if (i > 0) m.tri(c, e, last);
            last = e;
        }
    }
}
