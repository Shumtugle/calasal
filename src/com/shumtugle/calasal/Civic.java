package com.shumtugle.calasal;

/**
 * The three houses of the upper town that stand by themselves: the town hall with its arcade and
 * clock tower, the concert hall behind its columns, and the workshop where brums are put together
 * and charged, its three gates open to the street. Each in its lot's own frame: along the front,
 * up from the floor, in from the street.
 */
final class Civic {
    private static final int STONE = 0xEFE4CC, COPPER = 0x4B8C7E, IRON = 0x23302E, LIGHT = 0xFFE2B0;
    /** The workshop's gates: the middle of each, half its breadth, how high it is to where it begins to round; its walls, its eaves. */
    static final float[] GATES = {6.4f, 17f, 27.6f};
    static final float GATE = 2.7f, SPRING = 3.6f, WALL = 0.55f, EAVES = 8.6f;
    /** Where the five stand to be charged, along the back wall. */
    static final float[] BAYS = {4.2f, 10.6f, 17f, 23.4f, 29.8f};
    private final Mesh m;

    private Civic(Mesh m) { this.m = m; }

    static void build(Town t) {
        Civic c = new Civic(t.m);
        Council.lot = Quarter.hall;
        c.put(Quarter.hall);
        c.hall(Quarter.hall);
        Odeon.lot = Quarter.concert;
        c.put(Quarter.concert);
        c.concert(Quarter.concert);
        c.put(Quarter.workshop);
        c.workshop(Quarter.workshop);
        t.m.at = null;
        Solid.straight();
    }

    private void put(Lot a) {
        float[] at = new float[16];
        M4.place(at, a.x, a.floor, a.z, a.yaw, 0f, 0f);
        m.at = at;
        Solid.frame(a.yaw, a.x, a.floor, a.z);
    }

    // ---- what they are made of ----

    /** A flat that looks at the street (way -1) or away from it. */
    private void flat(float x0, float y0, float x1, float y1, float z, float way) {
        if (x1 - x0 < 1e-3f || y1 - y0 < 1e-3f) return;
        if (way < 0f) m.quad(x1, y0, z, x0, y0, z, x0, y1, z, x1, y1, z); else m.quad(x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z);
    }

    /**
     * A wall with round-headed openings in it: the middle of each, half its breadth, its foot, where
     * it begins to round; so thick, its reveals with it; looking at the street, and, if it is seen so, from within.
     */
    private void arches(float x0, float x1, float y0, float y1, float z, float thick, float[] mid, float half, float foot, float spring, boolean both) { arches(x0, x1, y0, y1, z, thick, mid, half, foot, spring, 0, both ? 1 : 0); }

    /** The same: of its two faces the first and the last there are, 0 the street's, 1 the inner. */
    private void arches(float x0, float x1, float y0, float y1, float z, float thick, float[] mid, float half, float foot, float spring, int one, int last) {
        int n = 12;
        for (int f = one; f <= last; f++) {
            float w = f == 0 ? -1f : 1f, q = f == 0 ? z : z + thick, from = x0;
            for (int i = 0; i <= mid.length; i++) {
                float to = i < mid.length ? mid[i] - half : x1;
                flat(from, y0, to, y1, q, w);
                from = i < mid.length ? mid[i] + half : x1;
            }
            for (int i = 0; i < mid.length; i++) {
                flat(mid[i] - half, y0, mid[i] + half, foot, q, w);
                for (int k = 0; k < n; k++) {
                    double a = Math.PI * (1 - k / (double) n), b = Math.PI * (1 - (k + 1) / (double) n);
                    float xa = mid[i] + half * (float) Math.cos(a), ya = spring + half * (float) Math.sin(a), xb = mid[i] + half * (float) Math.cos(b), yb = spring + half * (float) Math.sin(b);
                    if (w < 0f) m.quad(xb, yb, q, xa, ya, q, xa, y1, q, xb, y1, q); else m.quad(xa, ya, q, xb, yb, q, xb, y1, q, xa, y1, q);
                    if (f == one) m.quad(xa, ya, z, xb, yb, z, xb, yb, z + thick, xa, ya, z + thick);
                }
            }
        }
        for (int i = 0; i < mid.length; i++) {
            float a = mid[i] - half, b = mid[i] + half;
            m.quad(a, foot, z + thick, a, foot, z, a, spring, z, a, spring, z + thick);
            m.quad(b, foot, z, b, foot, z + thick, b, spring, z + thick, b, spring, z);
            if (foot > y0 + 0.01f) m.quad(a, foot, z, a, foot, z + thick, b, foot, z + thick, b, foot, z);
        }
    }

    /** The stones round such an opening, standing out a little. */
    private void ring(float mid, float half, float foot, float spring, float z, int color) {
        int n = 13;
        for (int k = 0; k < n; k++) {
            double a = Math.PI * k / n, b = Math.PI * (k + 1) / n;
            float r = half + (k == n / 2 ? 0.62f : 0.42f), o = z - (k == n / 2 ? 0.14f : 0.07f);
            float ax = mid + half * (float) Math.cos(a), ay = spring + half * (float) Math.sin(a), bx = mid + half * (float) Math.cos(b), by = spring + half * (float) Math.sin(b);
            float cx = mid + r * (float) Math.cos(a), cy = spring + r * (float) Math.sin(a), dx = mid + r * (float) Math.cos(b), dy = spring + r * (float) Math.sin(b);
            m.of(Mesh.GRANITE, color, 0.8f, Mesh.DULL).shade(k % 2 == 0 ? 1f : 0.93f);
            m.quad(ax, ay, o, bx, by, o, dx, dy, o, cx, cy, o);
            m.quad(cx, cy, o, dx, dy, o, dx, dy, z, cx, cy, z);
            m.quad(bx, by, o, ax, ay, o, ax, ay, z, bx, by, z);
        }
        m.of(Mesh.GRANITE, color, 0.8f, Mesh.DULL);
        m.box(mid - half - 0.42f, foot, z - 0.07f, mid - half, spring, z);
        m.box(mid + half, foot, z - 0.07f, mid + half + 0.42f, spring, z);
    }

    /** Glass in such an opening, with bars. */
    private void pane(float mid, float half, float foot, float spring, float z, int seed) {
        glass(mid, half, foot, spring, z, seed);
        bars(mid, half, foot, spring, z);
    }

    private void glass(float mid, float half, float foot, float spring, float z, int seed) {
        m.of(Mesh.PLASTER, seed * 7919 & 0xFFFFFF, 0.06f, Mesh.GLASS);
        m.open = 0.8f;
        flat(mid - half, foot, mid + half, spring, z, -1f);
        int n = 12, c = m.corner(mid, spring, z, 0f, 0f, -1f, mid, spring), last = -1;
        for (int k = 0; k <= n; k++) {
            double a = Math.PI * k / n;
            float x = mid + half * (float) Math.cos(a), y = spring + half * (float) Math.sin(a);
            int e = m.corner(x, y, z, 0f, 0f, -1f, x, y);
            if (k > 0) m.tri(c, e, last);
            last = e;
        }
        m.open = 1f;
    }

    /** Thinner ones, for a window that is seen through: from the hall they stand before the whole street. */
    private void lattice(float mid, float half, float foot, float spring, float z) {
        m.of(Mesh.WOOD, 0xE8E0CE, 0.6f, Mesh.DULL);
        m.box(mid - 0.03f, foot, z - 0.04f, mid + 0.03f, spring + half, z + 0.04f);
        m.box(mid - half, spring - 0.03f, z - 0.04f, mid + half, spring + 0.03f, z + 0.04f);
        for (int k = 1; k < 3; k++) m.box(mid - half, foot + (spring - foot) * k / 3f - 0.015f, z - 0.02f, mid + half, foot + (spring - foot) * k / 3f + 0.015f, z + 0.02f);
        for (int s = -1; s <= 1; s += 2) m.box(mid + s * half * 0.5f - 0.015f, foot, z - 0.02f, mid + s * half * 0.5f + 0.015f, spring + half * 0.86f, z + 0.02f);
        for (int s = -1; s <= 1; s += 2) m.box(Math.min(mid + s * half, mid + s * (half - 0.05f)), foot, z - 0.04f, Math.max(mid + s * half, mid + s * (half - 0.05f)), spring, z + 0.04f);
    }

    private void bars(float mid, float half, float foot, float spring, float z) {
        m.of(Mesh.WOOD, 0x5A4636, 0.6f, Mesh.DULL);
        for (int k = -1; k <= 1; k++) m.box(mid + k * half * 0.5f - 0.03f, foot, z - 0.05f, mid + k * half * 0.5f + 0.03f, spring + (k == 0 ? half : half * 0.86f), z - 0.01f);
        for (float y = foot + 0.9f; y < spring + 0.1f; y += 0.95f) m.box(mid - half, y - 0.03f, z - 0.05f, mid + half, y + 0.03f, z - 0.01f);
    }

    /** A window with a straight head: its stone round it, glass, bars. */
    private void window(float mid, float half, float y0, float y1, float z, int seed) {
        m.of(Mesh.PLASTER, seed * 7919 & 0xFFFFFF, 0.06f, Mesh.GLASS);
        float was = m.open;
        m.open = 0.8f;
        flat(mid - half, y0, mid + half, y1, z - 0.02f, -1f);
        m.open = was;
        sash(mid, half, y0, y1, z);
    }

    /** What is round such a window, and across it. */
    private void sash(float mid, float half, float y0, float y1, float z) {
        m.of(Mesh.GRANITE, STONE, 0.8f, Mesh.DULL);
        m.box(mid - half - 0.2f, y0 - 0.16f, z - 0.12f, mid + half + 0.2f, y0, z + 0.02f);
        m.box(mid - half - 0.2f, y1, z - 0.1f, mid + half + 0.2f, y1 + 0.22f, z + 0.02f);
        m.box(mid - half - 0.18f, y0, z - 0.06f, mid - half, y1, z + 0.02f);
        m.box(mid + half, y0, z - 0.06f, mid + half + 0.18f, y1, z + 0.02f);
        m.open = 1f;
        m.of(Mesh.PLASTER, 0xF2EBDC, 0.6f, Mesh.DULL);
        m.box(mid - 0.03f, y0, z - 0.05f, mid + 0.03f, y1, z - 0.02f);
        m.box(mid - half, y0 + (y1 - y0) * 0.62f, z - 0.05f, mid + half, y0 + (y1 - y0) * 0.62f + 0.06f, z - 0.02f);
    }

    private void lantern(float x, float y, float z) {
        m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
        m.box(x - 0.025f, y + 0.34f, z - 0.3f, x + 0.025f, y + 0.4f, z + 0.35f);
        m.lathe(x, z - 0.28f, new float[]{0.2f, y + 0.26f, 0.05f, y + 0.4f, 0f, y + 0.42f}, 10);
        m.of(Mesh.PLASTER, LIGHT, 0.3f, Mesh.LAMP);
        m.lathe(x, z - 0.28f, new float[]{0f, y - 0.2f, 0.1f, y - 0.18f, 0.16f, y + 0.26f}, 10);
    }

    /** Broad steps before a front, from its floor down to the ground. */
    private void steps(float x0, float x1, float down) {
        int n = Math.max(1, Math.round(down / 0.17f));
        m.of(Mesh.GRANITE, 0xD9CFBC, 0.8f, Mesh.DULL);
        for (int k = 0; k < n; k++) {
            float y = -down * (k + 1) / n, z = -0.36f * (k + 1);
            m.box(x0 - 0.12f * k, -down - 0.8f, z, x1 + 0.12f * k, y + down / n, z + 0.38f);
            Solid.block(x0 - 0.12f * k, z, x1 + 0.12f * k, z + 0.38f, -down - 0.8f, y + down / n);
        }
    }

    /** How far under its floor the ground is before its front, at the most. */
    private static float down(Lot a, float x0, float x1) {
        float d = 0.1f;
        for (float x = x0; x <= x1; x += 1f) d = Math.max(d, a.floor - Ways.hill(a.wx(x, -1.4f), a.wz(x, -1.4f)));
        return d;
    }

    /** What the walls go down to: under the lowest of the ground. */
    private static float under(Lot a) {
        float d = 0.5f;
        for (float u = 0f; u <= a.wide; u += 2f) for (float v = 0f; v <= a.deep; v += 2f) d = Math.max(d, a.floor - Ways.hill(a.wx(u, v), a.wz(u, v)));
        return d + 0.6f;
    }

    private void sides(float w, float d, float y0, float y1) {
        m.quad(0f, y0, 0f, 0f, y0, d, 0f, y1, d, 0f, y1, 0f);
        m.quad(w, y0, d, w, y0, 0f, w, y1, 0f, w, y1, d);
        flat(0f, y0, w, y1, d, 1f);
    }

    /** A roof with a ridge along the front, its gables with it. */
    private void roof(float x0, float x1, float z0, float z1, float y, float up, int tiles, int wall) {
        float mid = (z0 + z1) * 0.5f, o = 0.5f;
        m.of(Mesh.TILES, tiles, 0.8f, Mesh.DULL);
        m.quad(x1 + o, y, z0 - o, x0 - o, y, z0 - o, x0 - o, y + up, mid, x1 + o, y + up, mid);
        m.quad(x0 - o, y, z1 + o, x1 + o, y, z1 + o, x1 + o, y + up, mid, x0 - o, y + up, mid);
        m.of(Mesh.PLASTER, wall, 0.9f, Mesh.DULL);
        for (int k = 0; k < 2; k++) {
            float x = k == 0 ? x0 : x1, n = k == 0 ? -1f : 1f;
            int a = m.corner(x, y, z0, n, 0f, 0f, z0, y), b = m.corner(x, y, z1, n, 0f, 0f, z1, y), c = m.corner(x, y + up, mid, n, 0f, 0f, mid, y + up);
            if (k == 0) m.tri(a, b, c); else m.tri(a, c, b);
        }
        Solid.roof(x0 - o, x1 + o, z0 - o, z1 + o, y, y + up);
    }

    /** A clock's face on a wall that looks that way: its ring, twelve strokes, two hands. */
    private void clock(float x, float y, float z, float r, float yaw) {
        float[] was = m.at, at = new float[16], here = new float[16];
        M4.place(at, x, y, z, yaw, 0f, 0f);
        M4.mul(here, was, at);
        m.at = here;
        for (int k = 0; k < 2; k++) {
            float q = k == 0 ? r : r * 0.9f, o = -0.04f - 0.02f * k;
            m.of(Mesh.PLASTER, k == 0 ? 0x2C3A3C : 0xFBF6E8, 0.5f, Mesh.DULL);
            int c = m.corner(0f, 0f, o, 0f, 0f, -1f, 0f, 0f), last = -1;
            for (int i = 0; i <= 32; i++) {
                double a = 2 * Math.PI * i / 32;
                int e = m.corner(q * (float) Math.cos(a), q * (float) Math.sin(a), o, 0f, 0f, -1f, 0f, 0f);
                if (i > 0) m.tri(c, e, last);
                last = e;
            }
        }
        m.of(Mesh.PLASTER, 0x23302E, 0.5f, Mesh.DULL);
        for (int i = 0; i < 14; i++) {
            // twelve hours, then the two hands: ten past ten
            double a = i < 12 ? Math.PI * i / 6 : i == 12 ? 0.95 : -0.88;
            float in = i < 12 ? r * 0.70f : -r * 0.1f, out = i < 12 ? r * 0.84f : i == 12 ? r * 0.72f : r * 0.5f, w = i < 12 ? 0.035f * r : 0.05f * r, s = (float) Math.sin(a), c = (float) Math.cos(a);
            m.quad(-(in * s - w * c), in * c + w * s, -0.075f, -(in * s + w * c), in * c - w * s, -0.075f, -(out * s + w * c), out * c - w * s, -0.075f, -(out * s - w * c), out * c + w * s, -0.075f);
        }
        m.at = was;
    }

    // ---- the town hall ----

    private void hall(Lot a) {
        float w = a.wide, d = a.deep, low = -under(a), one = 5.2f, two = 11.2f, top = 14.6f, mid = w * 0.5f, deep = 3.2f;
        float[] five = new float[5];
        for (int i = 0; i < 5; i++) five[i] = mid + (i - 2) * 5.5f;
        steps(1f, w - 1f, down(a, 1f, w - 1f));
        // the arcade: open, one walks in it; behind it the wall with the doors
        m.of(Mesh.PLASTER, 0xEFD9AE, 0.88f, Mesh.DULL);
        arches(0f, w, 0f, one, 0f, 0.7f, five, 2.05f, 0f, 2.35f, true);
        flat(0f, low, w, 0f, 0f, -1f);
        for (int i = 0; i < 5; i++) ring(five[i], 2.05f, 0f, 2.35f, 0f, STONE);
        m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
        m.open = 0.55f;
        m.quad(0f, 0.01f, 0f, 0f, 0.01f, deep, w, 0.01f, deep, w, 0.01f, 0f);
        m.of(Mesh.PLASTER, 0xE8DCC0, 0.9f, Mesh.DULL);
        m.open = 0.45f;
        m.quad(0f, one - 0.4f, deep, 0f, one - 0.4f, 0.7f, w, one - 0.4f, 0.7f, w, one - 0.4f, deep);
        m.of(Mesh.PLASTER, 0xEFD9AE, 0.88f, Mesh.DULL);
        // that wall, but for its door and its windows
        float[][] gaps = {{five[0] - 0.9f, five[0] + 0.9f, 0.9f, 3.2f}, {five[1] - 0.9f, five[1] + 0.9f, 0.9f, 3.2f}, {mid - Council.DOOR_HALF, mid + Council.DOOR_HALF, 0f, Council.DOOR_HIGH}, {five[3] - 0.9f, five[3] + 0.9f, 0.9f, 3.2f}, {w, w, 0f, 0f}};
        float from = 0f;
        for (float[] g : gaps) {
            flat(from, 0f, g[0], one, deep, -1f);
            flat(g[0], 0f, g[1], g[2], deep, -1f);
            flat(g[0], g[3], g[1], one, deep, -1f);
            from = g[1];
        }
        m.quad(0.02f, 0f, deep, 0.02f, 0f, 0.7f, 0.02f, one, 0.7f, 0.02f, one, deep);
        m.quad(w - 0.02f, 0f, 0.7f, w - 0.02f, 0f, deep, w - 0.02f, one, deep, w - 0.02f, one, 0.7f);
        for (int i = 0; i < 5; i++) if (i == 2) {
            // the great door stands open: stone round it, a step of light on the floor before it
            m.of(Mesh.GRANITE, STONE, 0.8f, Mesh.DULL);
            m.open = 0.6f;
            float g = Council.DOOR_HALF, h = Council.DOOR_HIGH;
            m.box(mid - g - 0.24f, 0f, deep - 0.1f, mid - g, h + 0.26f, deep + 0.01f);
            m.box(mid + g, 0f, deep - 0.1f, mid + g + 0.24f, h + 0.26f, deep + 0.01f);
            m.box(mid - g, h, deep - 0.1f, mid + g, h + 0.26f, deep + 0.01f);
        } else {
            m.open = 0.6f;
            if (i == 4) window(five[i], 0.9f, 0.9f, 3.2f, deep, 40 + i); else sash(five[i], 0.9f, 0.9f, 3.2f, deep);
        }
        m.open = 1f;
        // the walls, the great windows over the arcade, a balcony before the three in the middle
        m.of(Mesh.PLASTER, 0xEFD9AE, 0.88f, Mesh.DULL);
        arches(0f, w, one, top, 0f, Council.WALL, Council.FRONTS, Council.ROUND, Council.SILL, Council.SPRING, 0, 0);
        m.quad(0f, low, 0f, 0f, low, d, 0f, top, d, 0f, top, 0f);
        m.quad(w, low, d, w, low, 0f, w, top, 0f, w, top, d);
        arches(0f, w, low, top, d - Council.WALL, Council.WALL, Council.BACKS, Council.B_ROUND, Council.B_SILL, Council.B_SPRING, 1, 1);
        for (float u : Council.BACKS) lattice(u, Council.B_ROUND, Council.B_SILL, Council.B_SPRING, d - 0.12f);
        m.of(Mesh.GRANITE, STONE, 0.8f, Mesh.DULL);
        for (float y : new float[]{one - 0.1f, two, top - 0.25f}) {
            // round it, not through it: there is a hall within
            m.box(-0.16f, y, -0.2f, w + 0.16f, y + 0.34f, 0.04f);
            m.box(-0.16f, y, d - 0.04f, w + 0.16f, y + 0.34f, d + 0.16f);
            m.box(-0.16f, y, 0f, 0.04f, y + 0.34f, d);
            m.box(w - 0.04f, y, 0f, w + 0.16f, y + 0.34f, d);
        }
        for (int i = 0; i <= 5; i++) {
            float x = mid + (i - 2.5f) * 5.5f;
            m.box(x - 0.32f, one + 0.24f, -0.13f, x + 0.32f, top - 0.25f, 0.02f);
        }
        for (int i = 0; i < 5; i++) {
            m.of(Mesh.PLASTER, 0x8A5A40, 0.88f, Mesh.DULL);
            if (i == 0 || i == 4) pane(five[i], 1.0f, one + 0.55f, one + 3.5f, -0.02f, 60 + i); else lattice(five[i], Council.ROUND, Council.SILL, Council.SPRING, 0.12f);
            ring(five[i], 1.0f, one + 0.55f, one + 3.5f, -0.01f, STONE);
            window(five[i], 0.75f, two + 0.95f, two + 2.45f, 0f, 80 + i);
        }
        balcony(mid - 8.0f, mid + 8.0f, one + 0.42f, 1.5f);
        // the town's crest: on the balcony, and high on the tower
        Emblem.put(m, mid, one + 1.05f, -1.62f, 1.75f);
        for (int s = -1; s <= 1; s += 2) {
            lantern(mid + s * 2.75f, 2.9f, -0.35f);
            // a flag on either side, let hang
            float x = mid + s * 8.25f, y = one + 1.8f;
            m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
            m.pipe(new float[]{x, y, 0f, 0.04f, x, y + 1.7f, -2.3f, 0.03f}, 8);
            int[] c = {0xF2EBDA, 0x2E8C98, 0xE8B64C};
            for (int k = 0; k < 3; k++) {
                m.of(Mesh.PLASTER, c[k], 0.9f, Mesh.CLOTH);
                float t0 = 0.28f + 0.22f * k, t1 = t0 + 0.22f, z0 = -2.3f * t0, z1 = -2.3f * t1, y0 = y + 1.7f * t0, y1 = y + 1.7f * t1;
                m.quad(x, y0 - 2.1f, z0, x, y1 - 2.3f, z1, x, y1, z1, x, y0, z0);
                m.quad(x, y1 - 2.3f, z1, x, y0 - 2.1f, z0, x, y0, z0, x, y1, z1);
            }
        }
        roof(0f, w, 0f, d, top + 0.1f, 3.4f, 0xC96242, 0xEFD9AE);
        // the tower: square, a clock on each side, a belfry open to the winds, a cap of copper
        float t = 2.7f, z0 = 1.2f, z1 = z0 + 2 * t, h = 24.5f, bell = h + 3.9f;
        m.of(Mesh.PLASTER, 0xEFD9AE, 0.88f, Mesh.DULL);
        m.box(mid - t, top - 0.5f, z0, mid + t, h, z1);
        m.of(Mesh.GRANITE, STONE, 0.8f, Mesh.DULL);
        m.box(mid - t - 0.25f, h - 0.1f, z0 - 0.25f, mid + t + 0.25f, h + 0.25f, z1 + 0.25f);
        m.box(mid - t - 0.18f, top + 3.1f, z0 - 0.18f, mid + t + 0.18f, top + 3.4f, z1 + 0.18f);
        for (int k = 0; k < 4; k++) {
            float x = k % 2 == 0 ? mid - t : mid + t - 0.9f, z = k < 2 ? z0 : z1 - 0.9f;
            m.box(x, h + 0.25f, z, x + 0.9f, bell, z + 0.9f);
        }
        m.box(mid - t - 0.3f, bell, z0 - 0.3f, mid + t + 0.3f, bell + 0.4f, z1 + 0.3f);
        m.of(Mesh.PLASTER, 0xB08A3C, 0.35f, Mesh.METAL);
        m.lathe(mid, z0 + t, new float[]{0.95f, h + 1.0f, 0.85f, h + 1.25f, 0.62f, h + 1.9f, 0.5f, h + 2.4f, 0.2f, h + 2.6f, 0.08f, h + 3.4f}, 18);
        m.of(Mesh.TILES, COPPER, 0.55f, Mesh.DULL);
        float[] cap = {3.3f, 0.4f, 2.5f, 1.5f, 1.3f, 2.5f, 0.75f, 3.8f, 0.02f, 7.2f};
        for (int k = 0; k + 3 < cap.length; k += 2) {
            float p = cap[k], q = cap[k + 2], y = bell + cap[k + 1], v = bell + cap[k + 3], z = z0 + t;
            m.quad(mid + p, y, z - p, mid - p, y, z - p, mid - q, v, z - q, mid + q, v, z - q);
            m.quad(mid - p, y, z + p, mid + p, y, z + p, mid + q, v, z + q, mid - q, v, z + q);
            m.quad(mid - p, y, z - p, mid - p, y, z + p, mid - q, v, z + q, mid - q, v, z - q);
            m.quad(mid + p, y, z + p, mid + p, y, z - p, mid + q, v, z - q, mid + q, v, z + q);
        }
        Emblem.put(m, mid, top + 4.45f, z0 - 0.02f, 2.0f);
        float cy = h - 2.6f;
        clock(mid, cy, z0, 1.75f, 0f);
        clock(mid, cy, z1, 1.75f, 3.14159f);
        clock(mid - t, cy, z0 + t, 1.75f, -1.5708f);
        clock(mid + t, cy, z0 + t, 1.75f, 1.5708f);
        // what is solid
        for (int i = 0; i <= 5; i++) {
            float x0 = i == 0 ? 0f : five[i - 1] + 2.05f, x1 = i == 5 ? w : five[i] - 2.05f;
            Solid.block(x0, 0f, x1, 0.7f, low, one);
        }
        // (what is behind the arcade and over it: see the hall within)
        Solid.block(0f, 0f, w, deep, one - 0.4f, one);
        Solid.block(-0.3f, 0f, 0f, deep, low, one);
        Solid.block(w, 0f, w + 0.3f, deep, low, one);
        Solid.block(mid - t, z0, mid + t, z1, top - 0.5f, bell + 0.4f);
        Solid.block(mid - 1.6f, z0 + t - 1.6f, mid + 1.6f, z0 + t + 1.6f, bell + 0.4f, bell + 2.4f);
    }

    /** A balcony on stone brackets, its rail of iron. */
    private void balcony(float x0, float x1, float y, float out) {
        m.of(Mesh.GRANITE, STONE, 0.8f, Mesh.DULL);
        m.box(x0, y - 0.22f, -out, x1, y, 0.02f);
        for (float x = x0 + 0.5f; x < x1; x += 2.75f) m.box(x - 0.16f, y - 0.8f, -out * 0.62f, x + 0.16f, y - 0.22f, 0f);
        m.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
        m.box(x0, y + 0.96f, -out + 0.03f, x1, y + 1.02f, -out + 0.09f);
        m.box(x0, y + 0.08f, -out + 0.04f, x1, y + 0.12f, -out + 0.08f);
        for (int k = 0; k < 2; k++) {
            float x = k == 0 ? x0 : x1 - 0.06f;
            m.box(x, y + 0.96f, -out + 0.03f, x + 0.06f, y + 1.02f, 0f);
            m.box(x, y, -out + 0.03f, x + 0.06f, y + 1.0f, -out + 0.09f);
        }
        for (float x = x0 + 0.16f; x < x1; x += 0.2f) m.box(x - 0.012f, y + 0.1f, -out + 0.05f, x + 0.012f, y + 0.97f, -out + 0.074f);
        Solid.block(x0, -out, x1, 0f, y - 0.22f, y);
        Solid.block(x0, -out, x1, -out + 0.1f, y, y + 1.0f);
    }

    // ---- the concert hall ----

    private void concert(Lot a) {
        float w = a.wide, d = a.deep, low = -under(a), mid = w * 0.5f, porch = 4.6f, col = 8.2f, top = 10.4f;
        int red = 0xA23E46;
        steps(1.2f, w - 1.2f, down(a, 1.2f, w - 1.2f));
        m.of(Mesh.PAVING, 0xE3D8C4, 0.7f, Mesh.DULL);
        m.open = 0.7f;
        m.quad(0f, 0.01f, 0f, 0f, 0.01f, porch, w, 0.01f, porch, w, 0.01f, 0f);
        m.open = 1f;
        m.of(Mesh.PLASTER, red, 0.88f, Mesh.DULL);
        flat(0f, low, w, 0f, 0f, -1f);
        float[] five = new float[5];
        for (int i = 0; i < 5; i++) five[i] = mid + (i - 2) * 5.1f;
        // the front behind the columns: five tall round-headed doors of glass
        arches(0f, w, 0f, top, porch, 0.5f, five, 1.45f, 0f, 4.2f, false);
        for (int i = 0; i < 5; i++) {
            // the one in the middle stands open; the others are glass from the knee up (the room behind: see there)
            if (i != 2) {
                lattice(five[i], 1.45f, 0.9f, 4.2f, porch + 0.25f);
                m.box(five[i] - 1.45f, 0f, porch + 0.2f, five[i] + 1.45f, 0.9f, porch + 0.3f);
                m.box(five[i] - 0.05f, 0.9f, porch + 0.2f, five[i] + 0.05f, 4.2f, porch + 0.3f);
            } else lattice(five[i], 1.45f, 4.2f, 4.2f, porch + 0.25f);
            ring(five[i], 1.45f, 0f, 4.2f, porch, 0xF3E9D6);
        }
        m.of(Mesh.PLASTER, red, 0.88f, Mesh.DULL);
        m.quad(0f, low, porch, 0f, low, d, 0f, top, d, 0f, top, porch);
        m.quad(w, low, d, w, low, porch, w, top, porch, w, top, d);
        flat(0f, low, w, top, d, 1f);
        // tall blind windows down the sides
        for (int s = 0; s < 2; s++) for (int i = 0; i < 4; i++) {
            float z = porch + 2.6f + 4.4f * i, x = s == 0 ? -0.03f : w + 0.03f;
            m.of(Mesh.PLASTER, 0xF3E9D6, 0.85f, Mesh.DULL);
            m.box(Math.min(x, x + (s == 0 ? -0.08f : 0.08f)), 1.6f, z - 1.05f, Math.max(x, x + (s == 0 ? -0.08f : 0.08f)), 7.2f, z + 1.05f);
            m.of(Mesh.PLASTER, 0x7F2C36, 0.9f, Mesh.DULL);
            float o = s == 0 ? -0.09f : 0.09f;
            m.box(Math.min(x, x + o * 1.2f), 1.85f, z - 0.8f, Math.max(x, x + o * 1.2f), 6.95f, z + 0.8f);
        }
        // eight columns, what they carry, the gable
        for (int i = 0; i < 8; i++) {
            float x = 1.6f + (w - 3.2f) * i / 7f, z = 1.15f;
            m.of(Mesh.PLASTER, 0xF6EEDC, 0.7f, Mesh.DULL);
            m.lathe(x, z, new float[]{0.78f, 0f, 0.78f, 0.24f, 0.62f, 0.34f, 0.56f, 0.5f, 0.55f, 3f, 0.48f, col - 0.7f, 0.52f, col - 0.62f, 0.66f, col - 0.36f, 0.72f, col - 0.3f}, 20);
            m.box(x - 0.78f, col - 0.3f, z - 0.78f, x + 0.78f, col, z + 0.78f);
            Solid.post(x, z, 0.6f, -0.2f, col);
        }
        m.of(Mesh.PLASTER, 0xF6EEDC, 0.75f, Mesh.DULL);
        m.box(0.3f, col, 0.2f, w - 0.3f, col + 1.2f, porch + 0.1f);
        m.box(0f, col + 1.2f, -0.1f, w, col + 1.6f, porch + 0.1f);
        float gable = 4.2f, y = col + 1.6f;
        for (int k = 0; k < 2; k++) {
            float z = k == 0 ? 0.25f : porch + 0.2f, n = k == 0 ? -1f : 1f;
            int p = m.corner(0.4f, y, z, 0f, 0f, n, 0f, y), q = m.corner(w - 0.4f, y, z, 0f, 0f, n, w, y), t = m.corner(mid, y + gable, z, 0f, 0f, n, mid, y + gable);
            if (k == 0) m.tri(q, p, t); else m.tri(p, q, t);
        }
        // its slopes, of copper, out over the edge
        m.of(Mesh.TILES, COPPER, 0.55f, Mesh.DULL);
        for (int s = -1; s <= 1; s += 2) {
            float x0 = mid + s * (mid + 0.2f), z0 = -0.3f, z1 = porch + 0.6f;
            if (s < 0) m.quad(x0, y, z1, x0, y, z0, mid, y + gable + 0.25f, z0, mid, y + gable + 0.25f, z1); else m.quad(x0, y, z0, x0, y, z1, mid, y + gable + 0.25f, z1, mid, y + gable + 0.25f, z0);
            m.of(Mesh.PLASTER, 0xF6EEDC, 0.75f, Mesh.DULL);
            if (s < 0) m.quad(mid, y + gable - 0.1f, z0, x0, y - 0.3f, z0, x0, y + 0.02f, z0, mid, y + gable + 0.27f, z0); else m.quad(x0, y - 0.3f, z0, mid, y + gable - 0.1f, z0, mid, y + gable + 0.27f, z0, x0, y + 0.02f, z0);
            m.of(Mesh.TILES, COPPER, 0.55f, Mesh.DULL);
        }
        // a lyre in the gable
        m.of(Mesh.PLASTER, 0xC9A24A, 0.3f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{mid + s * 0.16f, y + 0.6f, 0.12f, 0.08f, mid + s * 0.62f, y + 1.0f, 0.12f, 0.08f, mid + s * 0.72f, y + 1.5f, 0.12f, 0.07f, mid + s * 0.46f, y + 2.0f, 0.12f, 0.07f, mid + s * 0.66f, y + 2.5f, 0.12f, 0.05f}, 8);
        m.box(mid - 0.6f, y + 2.05f, 0.06f, mid + 0.6f, y + 2.15f, 0.18f);
        for (int k = -1; k <= 1; k++) m.box(mid + k * 0.16f - 0.012f, y + 0.6f, 0.1f, mid + k * 0.16f + 0.012f, y + 2.1f, 0.14f);
        // the house of the hall itself: higher, a round roof of copper
        float hz0 = porch + 3f, hz1 = d - 1.2f, hx = 13f, hy = top + 3.4f;
        m.of(Mesh.PLASTER, red, 0.88f, Mesh.DULL);
        m.box(mid - hx, top - 0.2f, hz0, mid + hx, hy, hz1);
        m.of(Mesh.PLASTER, 0xF3E9D6, 0.8f, Mesh.DULL);
        m.box(mid - hx - 0.2f, hy, hz0 - 0.2f, mid + hx + 0.2f, hy + 0.4f, hz1 + 0.2f);
        m.box(-0.2f, top, porch - 0.1f, w + 0.2f, top + 0.4f, d + 0.2f);
        m.of(Mesh.TILES, COPPER, 0.55f, Mesh.DULL);
        int n = 14;
        for (int k = 0; k < n; k++) {
            double p = Math.PI * k / n, q = Math.PI * (k + 1) / n;
            float xa = mid - hx * (float) Math.cos(p), ya = hy + 0.4f + 4.4f * (float) Math.sin(p), xb = mid - hx * (float) Math.cos(q), yb = hy + 0.4f + 4.4f * (float) Math.sin(q);
            m.quad(xb, yb, hz0, xa, ya, hz0, xa, ya, hz1, xb, yb, hz1);
            for (int e = 0; e < 2; e++) {
                float z = e == 0 ? hz0 : hz1, o = e == 0 ? -1f : 1f;
                int c = m.corner(mid, hy + 0.4f, z, 0f, 0f, o, mid, hy), u = m.corner(xa, ya, z, 0f, 0f, o, xa, ya), v = m.corner(xb, yb, z, 0f, 0f, o, xb, yb);
                if (e == 0) m.tri(c, u, v); else m.tri(c, v, u);
            }
        }
        for (int s = -1; s <= 1; s += 2) lantern(mid + s * 2.55f, 3.6f, porch - 0.05f);
        // two pillars of bills by the steps
        for (int s = -1; s <= 1; s += 2) {
            float x = mid + s * 14.4f, z = -3.4f, g = Ways.hill(a.wx(x, z), a.wz(x, z)) - a.floor;
            m.of(Mesh.PLASTER, 0x3F6B60, 0.6f, Mesh.PAINT);
            m.lathe(x, z, new float[]{0.72f, g - 0.3f, 0.72f, g + 0.3f, 0.62f, g + 0.34f}, 20);
            m.lathe(x, z, new float[]{0.62f, g + 2.5f, 0.82f, g + 2.56f, 0.5f, g + 2.95f, 0.1f, g + 3.2f, 0f, g + 3.4f}, 20);
            int[] bill = {0xE9DDBF, 0xC8503C, 0x4A7FA0, 0xE8B64C, 0xEDE4D0};
            for (int k = 0; k < 5; k++) {
                m.of(Mesh.PLASTER, bill[k], 0.9f, Mesh.DULL);
                for (int j = 0; j < 4; j++) {
                    double p = 2 * Math.PI * (k * 4 + j) / 20, q = 2 * Math.PI * (k * 4 + j + 1) / 20;
                    float r = 0.63f, xa = x + r * (float) Math.cos(p), za = z + r * (float) Math.sin(p), xb = x + r * (float) Math.cos(q), zb = z + r * (float) Math.sin(q);
                    m.quad(xb, g + 0.34f, zb, xa, g + 0.34f, za, xa, g + 2.5f, za, xb, g + 2.5f, zb);
                }
            }
            Solid.post(x, z, 0.72f, g - 0.3f, g + 3f);
        }
        Odeon.solid(low, top + 0.4f);
        Solid.block(0f, 0f, w, porch, col, y + 0.2f);
        Solid.block(mid - hx, hz0, mid + hx, hz1, top, hy + 0.4f);
        Solid.block(mid - hx * 0.72f, hz0, mid + hx * 0.72f, hz1, hy, hy + 3.4f);
        Solid.block(mid - hx * 0.36f, hz0, mid + hx * 0.36f, hz1, hy, hy + 4.5f);
        Solid.block(mid - 6f, 0.2f, mid + 6f, porch, y, y + 2f);
    }

    // ---- the workshop ----

    // how much light there is at a place within: from its lamps; from the gates
    private float in(float x, float y, float z) {
        float g = 0.30f;
        for (int i = 0; i < BAYS.length; i++) {
            float dx = BAYS[i] - x, dy = 4.4f - y, dz = 17.4f - z;
            g += 0.55f / (1f + 0.16f * (dx * dx + dy * dy + dz * dz));
        }
        for (int i = 0; i < 3; i++) {
            float dx = GATES[i] - x, dy = 6.0f - y, dz = 9f - z;
            g += 1.1f / (1f + 0.10f * (dx * dx + dy * dy + dz * dz));
        }
        return Math.min(1f, g);
    }

    private static float day(float x, float z) {
        float d = 0f;
        for (int i = 0; i < 3; i++) {
            float dx = Math.max(0f, Math.abs(GATES[i] - x) - 1.6f);
            d = Math.max(d, 1f / (1f + 0.10f * dx * dx + 0.045f * z * z));
        }
        return Math.min(1f, d) * 0.9f;
    }

    /** A flat within, in pieces, each corner with its own light: from one corner along two ways. */
    private void lit(float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int n, int k) {
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        int[] id = new int[(n + 1) * (k + 1)];
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float u = i / (float) n, v = j / (float) k, px = x + ax * u + bx * v, py = y + ay * u + by * v, pz = z + az * u + bz * v;
            m.open = in(px, py, pz);
            m.day = day(px, pz);
            id[j * (n + 1) + i] = m.corner(px, py, pz, nx, ny, nz, Math.abs(nx) > Math.abs(nz) + Math.abs(ny) ? pz : px, Math.abs(ny) > Math.abs(nx) + Math.abs(nz) ? pz : py);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int o = j * (n + 1) + i;
            m.tri(id[o], id[o + 1], id[o + n + 2]);
            m.tri(id[o], id[o + n + 2], id[o + n + 1]);
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** A thing within: a box, lit as its middle is. */
    private void thing(int layer, int color, float rough, float x0, float y0, float z0, float x1, float y1, float z1) {
        float x = (x0 + x1) * 0.5f, z = (z0 + z1) * 0.5f;
        m.of(layer, color, rough, Mesh.ROOM);
        m.open = in(x, (y0 + y1) * 0.5f, z);
        m.day = day(x, z0);
        m.box(x0, y0, z0, x1, y1, z1);
        m.open = 1f;
        m.day = 0f;
    }

    private void workshop(Lot a) {
        float w = a.wide, d = a.deep, low = -under(a), h = EAVES, t = WALL;
        int brick = 0xAE6347, dark = 0x8E4B38;
        steps(0.8f, w - 0.8f, down(a, 0.8f, w - 0.8f));
        m.of(Mesh.PLASTER, brick, 0.9f, Mesh.DULL);
        arches(0f, w, 0f, h, 0f, t, GATES, GATE, 0f, SPRING, false);
        flat(0f, low, w, 0f, 0f, -1f);
        sides(w, d, low, h);
        // courses of a darker brick, piers between the gates, a frieze under the eaves
        for (int i = 0; i < 3; i++) ring(GATES[i], GATE, 0f, SPRING, 0f, 0xE2D3B6);
        for (int k = 0; k < 4; k++) {
            float x = k == 0 ? 0.55f : k == 3 ? w - 0.55f : (GATES[k - 1] + GATES[k]) * 0.5f;
            m.of(Mesh.PLASTER, dark, 0.9f, Mesh.DULL);
            m.box(x - 0.55f, low, -0.22f, x + 0.55f, h + 0.5f, 0.02f);
            m.of(Mesh.GRANITE, 0xE2D3B6, 0.8f, Mesh.DULL);
            m.box(x - 0.68f, h + 0.5f, -0.34f, x + 0.68f, h + 0.82f, 0.3f);
            m.box(x - 0.66f, low, -0.3f, x + 0.66f, 0.7f, 0.02f);
            lantern(x, 4.3f, -0.45f);
        }
        m.of(Mesh.PLASTER, dark, 0.9f, Mesh.DULL);
        for (float x = 0.3f; x < w - 0.3f; x += 0.62f) m.box(x, h - 0.62f, -0.12f, x + 0.3f, h - 0.14f, 0.02f);
        m.of(Mesh.GRANITE, 0xE2D3B6, 0.8f, Mesh.DULL);
        m.box(-0.15f, h - 0.14f, -0.24f, w + 0.15f, h + 0.16f, d + 0.15f);
        for (int s = 0; s < 2; s++) for (float z = 2.4f; z < d - 1f; z += 3.8f) {
            m.of(Mesh.PLASTER, dark, 0.9f, Mesh.DULL);
            float x = s == 0 ? -0.2f : w;
            m.box(x, low, z - 0.45f, x + 0.2f, h - 0.14f, z + 0.45f);
        }
        // its sign over the middle gate: a disc, and on it a brick under a mallet
        sign(GATES[1], 7.55f, -0.2f);
        // the gates' leaves, folded back against the piers
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) {
            float x = GATES[i] + s * (GATE + 0.06f);
            m.of(Mesh.WOOD, 0x3E6B62, 0.6f, Mesh.DULL);
            float x0 = Math.min(x, x + s * 0.12f), x1 = Math.max(x, x + s * 0.12f);
            m.box(x0, 0.05f, t, x1, SPRING + 1.2f, t + 2.5f);
            m.of(Mesh.PLASTER, IRON, 0.5f, Mesh.METAL);
            for (int k = 0; k < 3; k++) m.box(x0 - 0.02f, 0.6f + 1.6f * k, t, x1 + 0.02f, 0.74f + 1.6f * k, t + 2.4f);
            Solid.block(x0, t, x1, t + 2.5f, 0f, SPRING + 1.2f);
        }
        within(w, d, h, t);
        // the roof: five teeth, glass to the north in each
        float step = d / 5f, up = 2.3f;
        for (int k = 0; k < 5; k++) {
            float z0 = step * k, z1 = z0 + step;
            m.of(Mesh.TILES, 0x8C5648, 0.8f, Mesh.DULL);
            m.quad(w + 0.2f, h + 0.16f, z0, -0.2f, h + 0.16f, z0, -0.2f, h + up, z1 - 0.5f, w + 0.2f, h + up, z1 - 0.5f);
            m.of(Mesh.PLASTER, k * 5113 + 77 & 0xFFFFFF, 0.06f, Mesh.GLASS);
            flat(0f, h + 0.3f, w, h + up - 0.1f, z1 - 0.44f, 1f);
            m.of(Mesh.PLASTER, IRON, 0.5f, Mesh.METAL);
            for (float x = 0f; x <= w; x += 1.7f) m.box(x - 0.04f, h + 0.16f, z1 - 0.5f, x + 0.04f, h + up, z1 - 0.38f);
            m.box(-0.2f, h + up - 0.1f, z1 - 0.56f, w + 0.2f, h + up + 0.06f, z1 - 0.36f);
            m.of(Mesh.PLASTER, brick, 0.9f, Mesh.DULL);
            for (int s = 0; s < 2; s++) {
                float x = s == 0 ? 0f : w, n = s == 0 ? -1f : 1f;
                int p = m.corner(x, h, z0, n, 0f, 0f, z0, h), q = m.corner(x, h, z1 - 0.46f, n, 0f, 0f, z1, h), r = m.corner(x, h + up, z1 - 0.46f, n, 0f, 0f, z1, h + up);
                if (s == 0) m.tri(p, q, r); else m.tri(p, r, q);
            }
            Solid.block(0f, z0 + step * 0.45f, w, z1 - 0.4f, h, h + up * 0.75f);
        }
        Solid.block(0f, 0f, w, d, h - 0.4f, h + 0.25f);
        // a chimney at the back, banded
        float cx = w - 4.2f, cz = d - 2.4f;
        m.of(Mesh.PLASTER, dark, 0.9f, Mesh.DULL);
        m.lathe(cx, cz, new float[]{1.25f, h, 1.2f, h + 2f, 0.86f, h + 12f}, 18);
        m.of(Mesh.GRANITE, 0xE2D3B6, 0.8f, Mesh.DULL);
        m.lathe(cx, cz, new float[]{0.9f, h + 11.2f, 1.02f, h + 11.3f, 1.02f, h + 11.7f, 0.9f, h + 11.8f}, 18);
        m.lathe(cx, cz, new float[]{0.86f, h + 12f, 1.05f, h + 12.1f, 1.05f, h + 12.5f, 0.6f, h + 12.5f, 0.6f, h + 11f}, 18);
        Solid.post(cx, cz, 1.2f, h, h + 12.5f);
        for (int i = 0; i <= 3; i++) Solid.block(i == 0 ? 0f : GATES[i - 1] + GATE, 0f, i == 3 ? w : GATES[i] - GATE, t, low, h);
        for (int i = 0; i < 3; i++) Solid.bar(GATES[i] - GATE, 0f, GATES[i] + GATE, t, SPRING + 1.9f, h);
        Solid.block(0f, 0f, t, d, low, h);
        Solid.block(w - t, 0f, w, d, low, h);
        Solid.block(0f, d - t, w, d, low, h);
        Solid.block(0f, 0f, w, d, low, 0f);
    }

    private void sign(float x, float y, float z) {
        int n = 32;
        for (int k = 0; k < 2; k++) {
            float r = k == 0 ? 1.0f : 0.88f, o = z - 0.03f * k;
            m.of(Mesh.PLASTER, k == 0 ? 0xE8C36A : 0x26454A, 0.5f, k == 0 ? Mesh.LAMP : Mesh.PAINT);
            int c = m.corner(x, y, o, 0f, 0f, -1f, x, y), last = -1;
            for (int i = 0; i <= n; i++) {
                double p = 2 * Math.PI * i / n;
                int e = m.corner(x + r * (float) Math.cos(p), y + r * (float) Math.sin(p), o, 0f, 0f, -1f, 0f, 0f);
                if (i > 0) m.tri(c, e, last);
                last = e;
            }
        }
        m.of(Mesh.PLASTER, 0x6A4A34, 0.6f, Mesh.DULL);
        m.lathe(x, z + 0.1f, new float[]{0f, y - 0.98f, 0.1f, y - 0.98f, 0.1f, y - 0.96f}, 6);
        // the brick, the handle, the head
        m.of(Mesh.GRANITE, 0xC46A48, 0.85f, Mesh.DULL);
        m.box(x - 0.42f, y - 0.52f, z - 0.16f, x + 0.42f, y - 0.2f, z - 0.03f);
        m.of(Mesh.WOOD, 0xE0B878, 0.7f, Mesh.DULL);
        m.box(x - 0.06f, y - 0.16f, z - 0.13f, x + 0.06f, y + 0.4f, z - 0.05f);
        m.box(x - 0.36f, y + 0.28f, z - 0.2f, x + 0.36f, y + 0.62f, z - 0.03f);
    }

    /** Within: a floor worn by feet of stone, five places to stand and be charged, a bench, a hoist. */
    private void within(float w, float d, float h, float t) {
        float a = t, b = w - t, z0 = t, z1 = d - t, y1 = h - 0.4f;
        m.of(Mesh.PAVING, 0xA39A8E, 0.75f, Mesh.ROOM);
        lit(a, 0.02f, z0, 0f, 0f, z1 - z0, b - a, 0f, 0f, 14, 24);
        m.of(Mesh.PLASTER, 0xC9A48C, 0.9f, Mesh.ROOM);
        lit(a, 0f, z1, 0f, y1, 0f, b - a, 0f, 0f, 8, 26);
        lit(a, 0f, z0, 0f, y1, 0f, 0f, 0f, z1 - z0, 6, 14);
        lit(b, 0f, z1, 0f, y1, 0f, 0f, 0f, z0 - z1, 6, 14);
        m.of(Mesh.WOOD, 0x8A6A4C, 0.85f, Mesh.ROOM);
        lit(a, y1, z0, b - a, 0f, 0f, 0f, 0f, z1 - z0, 20, 10);
        // the front's back, between and over the gates
        m.of(Mesh.PLASTER, 0xC9A48C, 0.9f, Mesh.ROOM);
        m.open = 0.6f;
        m.day = 0.2f;
        for (int i = 0; i <= 3; i++) flat(i == 0 ? a : GATES[i - 1] + GATE, 0f, i == 3 ? b : GATES[i] - GATE, y1, t + 0.01f, 1f);
        for (int i = 0; i < 3; i++) for (int k = 0; k < 12; k++) {
            double p = Math.PI * (1 - k / 12.0), q = Math.PI * (1 - (k + 1) / 12.0);
            float xa = GATES[i] + GATE * (float) Math.cos(p), ya = SPRING + GATE * (float) Math.sin(p), xb = GATES[i] + GATE * (float) Math.cos(q), yb = SPRING + GATE * (float) Math.sin(q);
            m.quad(xa, ya, t + 0.01f, xb, yb, t + 0.01f, xb, y1, t + 0.01f, xa, y1, t + 0.01f);
        }
        m.open = 1f;
        m.day = 0f;
        for (int k = 0; k < 5; k++) thing(Mesh.WOOD, 0x6E5138, 0.85f, a, y1 - 0.5f, 2.2f + 3.9f * k, b, y1, 2.55f + 3.9f * k);
        // the five places: a frame of stone against the wall, a step, a hose from over it, a lamp
        for (int i = 0; i < 5; i++) {
            float x = BAYS[i];
            thing(Mesh.GRANITE, 0xBFB29C, 0.8f, x - 1.7f, 0f, z1 - 0.7f, x - 1.25f, 4.2f, z1);
            thing(Mesh.GRANITE, 0xBFB29C, 0.8f, x + 1.25f, 0f, z1 - 0.7f, x + 1.7f, 4.2f, z1);
            thing(Mesh.GRANITE, 0xBFB29C, 0.8f, x - 1.85f, 4.2f, z1 - 0.85f, x + 1.85f, 4.75f, z1);
            thing(Mesh.GRANITE, 0x8F877A, 0.8f, x - 1.25f, 0f, z1 - 1.5f, x + 1.25f, 0.18f, z1);
            thing(Mesh.PLASTER, 0x2A3A3C, 0.5f, x - 1.25f, 0.18f, z1 - 0.12f, x + 1.25f, 4.2f, z1);
            Solid.block(x - 1.85f, z1 - 0.7f, x + 1.85f, z1, 0f, 4.75f);
            m.of(Mesh.PLASTER, 0x1E2426, 0.6f, Mesh.ROOM);
            m.open = 0.8f;
            for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{x + s * 0.6f, 4.2f, z1 - 0.35f, 0.07f, x + s * 0.7f, 3.4f, z1 - 0.75f, 0.07f, x + s * 0.52f, 2.7f, z1 - 0.95f, 0.065f, x + s * 0.8f, 2.0f, z1 - 0.7f, 0.06f, x + s * 0.75f, 1.75f, z1 - 0.6f, 0.09f}, 8);
            m.open = 1f;
            m.of(Mesh.PLASTER, i == 2 ? 0xFFD9A0 : 0xFF5A34, 0.4f, Mesh.LAMP);
            m.box(x - 0.45f, 4.38f, z1 - 0.92f, x + 0.45f, 4.56f, z1 - 0.84f);
        }
        // three lamps on their cords
        for (int i = 0; i < 3; i++) {
            m.of(Mesh.PLASTER, 0x1E2426, 0.6f, Mesh.ROOM);
            m.box(GATES[i] - 0.02f, 6.2f, 8.98f, GATES[i] + 0.02f, y1, 9.02f);
            m.of(Mesh.PLASTER, 0x3E6B62, 0.4f, Mesh.PAINT);
            m.lathe(GATES[i], 9f, new float[]{0.62f, 5.8f, 0.5f, 6.0f, 0.14f, 6.2f, 0f, 6.24f}, 16);
            m.of(Mesh.PLASTER, 0xFFE3B4, 0.3f, Mesh.LAMP);
            m.lathe(GATES[i], 9f, new float[]{0f, 5.7f, 0.2f, 5.74f, 0.26f, 5.9f, 0.1f, 6.05f}, 12);
        }
        // a hoist on a beam from wall to wall, its hook down
        thing(Mesh.PLASTER, 0xD9992E, 0.5f, a, 6.9f, 12.4f, b, 7.35f, 12.8f);
        thing(Mesh.PLASTER, 0x23302E, 0.5f, 12.2f, 6.4f, 12.2f, 13.2f, 6.95f, 13.0f);
        thing(Mesh.PLASTER, 0x23302E, 0.5f, 12.67f, 4.3f, 12.57f, 12.73f, 6.4f, 12.63f);
        thing(Mesh.PLASTER, 0x23302E, 0.5f, 12.5f, 3.9f, 12.5f, 12.9f, 4.3f, 12.7f);
        // along the side walls: a bench with a brick and a vice, a rack of boards, crates of brick and stone
        thing(Mesh.WOOD, 0x9A7148, 0.8f, a + 0.1f, 0.95f, 4.2f, a + 1.3f, 1.1f, 11.2f);
        for (int k = 0; k < 4; k++) thing(Mesh.WOOD, 0x7A5838, 0.8f, a + 0.2f, 0f, 4.4f + 2.1f * k, a + 1.2f, 0.95f, 4.6f + 2.1f * k);
        thing(Mesh.GRANITE, 0xC46A48, 0.85f, a + 0.5f, 1.1f, 5.4f, a + 0.95f, 1.32f, 6.2f);
        thing(Mesh.GRANITE, 0xBDB2A4, 0.85f, a + 0.4f, 1.1f, 7.6f, a + 1.05f, 1.6f, 8.3f);
        thing(Mesh.PLASTER, 0x2B3A38, 0.5f, a + 0.45f, 1.1f, 9.6f, a + 0.85f, 1.45f, 10.1f);
        Solid.block(a, 4.2f, a + 1.3f, 11.2f, 0f, 1.1f);
        for (int s = 0; s < 4; s++) {
            thing(Mesh.WOOD, 0x7A5838, 0.8f, b - 0.75f, 0.5f + 0.8f * s, 4.5f, b, 0.58f + 0.8f * s, 9.5f);
            for (int k = 0; k < 8; k++) thing(Mesh.PLASTER, (k + s) % 3 == 0 ? 0x2E8C98 : 0x3A6A5C, 0.5f, b - 0.62f, 0.6f + 0.8f * s, 4.72f + 0.6f * k, b - 0.1f, 0.92f + 0.8f * s, 4.8f + 0.6f * k);
        }
        Solid.block(b - 0.75f, 4.5f, b, 9.5f, 0f, 3.2f);
        for (int k = 0; k < 6; k++) {
            float x = b - 1.6f - 1.25f * (k % 2), y = 0.95f * (k / 4), z = 11.4f + 1.2f * (k / 2 % 2);
            thing(Mesh.WOOD, 0xA9824F, 0.85f, x - 0.55f, y, z - 0.5f, x + 0.55f, y + 0.85f, z + 0.5f);
            for (int j = 0; j < 6; j++) thing(Mesh.GRANITE, j % 2 == 0 ? 0xC46A48 : 0xBDB2A4, 0.85f, x - 0.46f + 0.31f * (j % 3), y + 0.78f, z - 0.4f + 0.4f * (j / 3), x - 0.2f + 0.31f * (j % 3), y + 0.98f, z - 0.05f + 0.4f * (j / 3));
        }
        Solid.block(b - 3.5f, 10.9f, b - 1f, 13.2f, 0f, 1.4f);
    }
}
