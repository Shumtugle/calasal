package com.shumtugle.calasal;

/**
 * The town's cars as bodies, plain and used: flat flanks, arches standing out over the wheels, black
 * bumpers, square lamps, dust along the sills; a cabin of posts and a roof, with seats in it and
 * someone at the wheel to be seen through the glass. The pickup stands high on big tyres. Each
 * has its middle on the ground at 0, its nose to -z.
 */
final class Carriage {
    static final int SEDAN = 0, HATCH = 1, SMALL = 2, TAXI = 3, VAN = 4, PICKUP = 5;
    /** Half the length, half the width, the belt under the windows, the roof, a wheel's place and radius. */
    static final float[][] DIMS = {{2.32f, 0.88f, 0.93f, 1.43f, 1.36f, 0.34f}, {1.92f, 0.85f, 0.91f, 1.43f, 1.21f, 0.33f}, {1.76f, 0.80f, 0.90f, 1.45f, 1.10f, 0.31f}, {2.32f, 0.88f, 0.93f, 1.43f, 1.36f, 0.34f}, {2.18f, 0.89f, 1.10f, 2.00f, 1.42f, 0.34f}, {2.72f, 1.02f, 1.36f, 2.39f, 1.74f, 0.47f}};
    /** The pickup's bed: its floor's height, where it begins behind the cab and ends; where who drives sits. */
    static final float BED = 0.98f, BED_FROM = 0.52f, BED_TO = 2.60f, SEAT_X = -0.43f, SEAT_Y = 1.21f, SEAT_Z = -0.08f;
    // the cabin: where its glass stands on the belt, before and behind, and where on the roof
    private static final float[][] CAB = {{-0.98f, 1.52f, -0.34f, 0.98f}, {-0.86f, 1.76f, -0.24f, 1.30f}, {-0.84f, 1.62f, -0.30f, 1.34f}, {-0.98f, 1.52f, -0.34f, 0.98f}, {-1.62f, 2.08f, -1.06f, 2.02f}};
    // how high the bonnet is at the nose and by the glass, the boot by the glass and at the tail
    private static final float[][] DECK = {{0.72f, 0.92f, 0.95f, 0.90f}, {0.70f, 0.90f, 0.92f, 0.88f}, {0.72f, 0.90f, 0.92f, 0.88f}, {0.72f, 0.92f, 0.95f, 0.90f}, {0.84f, 1.08f, 1.10f, 1.10f}};
    private static final int BLACK = 0x201F20, CHROME = 0xBFC4C6, DUST = 0x8A7A64;

    private Carriage() { }

    /** How far from the middle a wheel stands. */
    static float track(int kind) { return DIMS[kind][1] - (kind == PICKUP ? 0.115f : 0.066f); }

    private interface Skin {
        void at(float u, float v, float[] p);
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * Math.max(0f, Math.min(1f, t)); }

    /** The top of the body so far along it. */
    private static float deck(int kind, float z) {
        float[] d = DECK[kind], c = CAB[kind], m = DIMS[kind];
        if (z < c[0]) return mix(d[0], d[1], (float) Math.pow((z + m[0]) / (c[0] + m[0]), 0.72));
        if (z > c[1]) return mix(d[2], d[3], (z - c[1]) / Math.max(0.01f, m[0] - c[1]));
        return m[2];
    }

    /** The body's skin: along it at z, and round it at k, from the sill on one side over the top to the other's. */
    private static void hull(int kind, float z, float k, float[] p) {
        float[] m = DIMS[kind];
        float e = Math.max(0f, (Math.abs(z) - m[0] + 0.30f) / 0.30f), half = m[1] * (1f - 0.075f * e * e), top = deck(kind, z) - 0.035f * e * e, low = 0.25f + 0.04f * e;
        float a = k * 2f - 1f, s = Math.signum(a), t = 1f - Math.abs(a), x, y;
        if (t < 0.52f) {
            // the flank: a waist of its own at two thirds, drawn in below
            float w = t / 0.52f, b = (w - 0.62f) / 0.62f;
            y = low + (top - 0.07f - low) * w;
            x = half * (1f - 0.050f * b * b);
        } else if (t < 0.66f) {
            float w = (t - 0.52f) / 0.14f * 1.5708f;
            x = half * 0.981f - 0.09f * (1f - M4.cos(w));
            y = top - 0.07f + 0.07f * M4.sin(w);
        } else {
            float w = (t - 0.66f) / 0.34f;
            x = (half * 0.981f - 0.09f) * (1f - w);
            y = top + 0.030f * w * (2f - w);
        }
        p[0] = -s * x;
        p[1] = y;
        p[2] = z;
    }

    private static int dusty(int color, float y) { return Town.mix(color, DUST, 0.42f * Noise.step(0.62f, 0.22f, y)); }

    /** A skin in so many patches each way, its faces looking away from a point in it. */
    private static void skin(Mesh o, int color, Skin s, float u0, float u1, int nu, float v0, float v1, int nv, float cx, float cy, float cz) {
        float[] p = new float[3], a = new float[3], b = new float[3], c = new float[3], d = new float[3];
        int first = o.verts;
        float e = 0.004f;
        for (int i = 0; i <= nu; i++) for (int j = 0; j <= nv; j++) {
            float u = u0 + (u1 - u0) * i / nu, w = v0 + (v1 - v0) * j / nv;
            s.at(u, w, p);
            s.at(Math.min(u1, u + e), w, a);
            s.at(Math.max(u0, u - e), w, b);
            s.at(u, Math.min(v1, w + e), c);
            s.at(u, Math.max(v0, w - e), d);
            float ax = a[0] - b[0], ay = a[1] - b[1], az = a[2] - b[2], bx = c[0] - d[0], by = c[1] - d[1], bz = c[2] - d[2];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            if (nx * nx + ny * ny + nz * nz < 1e-14f) { nx = 0f; ny = 1f; nz = 0f; }
            if (nx * (p[0] - cx) + ny * (p[1] - cy) + nz * (p[2] - cz) < 0f) { nx = -nx; ny = -ny; nz = -nz; }
            // dust lies thicker the lower it is
            if (color >= 0) o.tint(dusty(color, p[1]));
            o.corner(p[0], p[1], p[2], nx, ny, nz, p[2], p[1]);
        }
        for (int i = 0; i < nu; i++) for (int j = 0; j < nv; j++) {
            int q = first + i * (nv + 1) + j;
            o.tri(q, q + 1, q + nv + 2);
            o.tri(q, q + nv + 2, q + nv + 1);
        }
    }

    /** A flat piece between four places. */
    private static void pane(Mesh o, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        o.quad(ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz);
    }

    /** The panes of a kind: to be seen through, near by; a mirror of the sky, from afar. */
    static Mesh glass(int kind) {
        Mesh o = new Mesh();
        o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
        glass(o, kind);
        return o.trim();
    }

    private static void glass(Mesh o, int kind) {
        float[] m = DIMS[kind];
        if (kind == PICKUP) {
            pane(o, -0.80f, 1.36f, -1.00f, 0.80f, 1.36f, -1.00f, 0.75f, 2.23f, -0.80f, -0.75f, 2.23f, -0.80f);
            // who drives has the window down
            pane(o, 0.90f, 1.36f, -0.94f, 0.90f, 1.36f, 0.33f, 0.80f, 2.23f, 0.31f, 0.80f, 2.23f, -0.76f);
            return;
        }
        float[] c = CAB[kind];
        float w = m[1] - 0.075f, r = m[1] - (kind == VAN ? 0.13f : 0.21f), y0 = m[2] + 0.005f, y1 = m[3] - 0.045f, mid = post(kind);
        pane(o, -w + 0.06f, y0, c[0] + 0.02f, w - 0.06f, y0, c[0] + 0.02f, r - 0.05f, y1, c[2], -r + 0.05f, y1, c[2]);
        if (kind != VAN) pane(o, w - 0.06f, y0, c[1] - 0.02f, -w + 0.06f, y0, c[1] - 0.02f, -r + 0.05f, y1, c[3], r - 0.05f, y1, c[3]);
        for (int s = -1; s <= 1; s += 2) {
            pane(o, s * w, y0, c[0] + 0.10f, s * w, y0, mid - 0.03f, s * r, y1, mid - 0.03f, s * r, y1, c[2] + 0.05f);
            if (kind != VAN) pane(o, s * w, y0, mid + 0.03f, s * w, y0, c[1] - 0.12f, s * r, y1, c[3] - 0.06f, s * r, y1, mid + 0.03f);
        }
    }

    /** Where the post between the doors stands. */
    private static float post(int kind) { return kind == VAN ? -0.36f : kind == SEDAN || kind == TAXI ? 0.26f : 0.42f; }

    /** Where who drives sits: the hips. */
    static float[] seat(int kind) {
        if (kind == PICKUP) return new float[]{SEAT_X, SEAT_Y, SEAT_Z};
        return new float[]{-DIMS[kind][1] * 0.43f, kind == VAN ? 0.74f : 0.42f, kind == VAN ? -0.62f : 0.12f};
    }

    /** A bar along a line, so thick each way: a post, a seam, a strip. */
    private static void bar(Mesh o, float ax, float ay, float az, float bx, float by, float bz, float r, boolean fine) { o.pipe(new float[]{ax, ay, az, r, bx, by, bz, r}, fine ? 6 : 4); }

    /** One of a kind and a colour, near (fine, its glass apart) or far off; without its wheels. */
    static Mesh build(final int kind, final int color, final boolean fine) {
        if (kind == PICKUP) return pickup(color, fine, color == Cars.DUTY, color == Cars.MINE, false);
        final float[] m = DIMS[kind], c = CAB[kind];
        final Mesh o = new Mesh();
        final float l = m[0], w = m[1];
        int nk = fine ? 28 : 12;
        final boolean two = kind == VAN;
        final int upper = two ? 0xE6DCC0 : kind == TAXI ? color : color;
        o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
        skin(o, two ? -1 : color, new Skin() {
            public void at(float u, float k, float[] p) {
                if (two) {
                    // of two colours, one over the other: two rings lie close by where they meet
                    float a = k * 2f - 1f, t = 1f - Math.abs(a), low = 0.25f, at = Math.min(0.49f, 0.52f * (0.80f - low) / (deck(kind, u * l) - 0.07f - low)), e = 0.006f, j = fine ? 4f / 14f : 2f / 6f, q = fine ? 5f / 14f : 3f / 6f;
                    t = t <= j ? t / j * (at - e) : t <= q ? at - e + (t - j) / (q - j) * 2f * e : at + e + (t - q) / (1f - q) * (1f - at - e);
                    k = (Math.signum(a) * (1f - t) + 1f) * 0.5f;
                    hull(kind, u * l, k, p);
                    o.tint(t > at ? dusty(upper, p[1] - 0.2f) : dusty(color, p[1]));
                } else hull(kind, u * l, k, p);
            }
        }, -1f, 1f, fine ? 30 : 12, 0f, 1f, nk, 0f, 0.55f, 0f);
        for (int s = -1; s <= 1; s += 2) {
            final int g = s;
            // the nose and the tail, near enough upright
            skin(o, two ? -1 : color, new Skin() {
                final float[] q = new float[3];
                public void at(float u, float k, float[] p) {
                    hull(kind, g * l, k, q);
                    float in = 1f - u;
                    p[0] = q[0] * in;
                    p[1] = 0.45f + (q[1] - 0.45f) * in;
                    p[2] = q[2] + (two && g > 0 ? 0f : g * 0.05f * (1f - in * in));
                    if (two) o.tint(dusty(color, p[1]));
                }
            }, 0f, 1f, 4, 0f, 1f, nk, 0f, 0.55f, 0f);
            // bumpers of black stuff, wrapped round the corners
            o.of(Mesh.PLASTER, BLACK, 0.72f, Mesh.DULL);
            o.stone(0f, 0.43f, s * (l - 0.02f), w * 0.985f, 0.125f, 0.15f, 5f, 0f, 1, fine ? 11 : 6);
        }
        // arches over the wheels: a lip that stands out, the dark within
        for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) {
            float z = e * m[4], r = m[5] + 0.075f, x = s * w * 0.996f;
            o.of(Mesh.PLASTER, 0x0C0C0D, 0.95f, Mesh.DULL);
            int mid = o.corner(x + s * 0.004f, m[5], z, s, 0f, 0f, 0f, 0f), last = -1, n = fine ? 16 : 9;
            for (int i = 0; i <= n; i++) {
                double a = -0.30 + (Math.PI + 0.60) * i / n;
                int k = o.corner(x + s * 0.004f, m[5] + r * (float) Math.sin(a), z + r * (float) Math.cos(a), s, 0f, 0f, 0f, 0f);
                if (i > 0) { o.tri(mid, last, k); o.tri(mid, k, last); }
                last = k;
            }
            o.of(Mesh.PLASTER, dusty(color, 0.45f), 0.3f, Mesh.PAINT);
            float[] lip = new float[(n + 1) * 4];
            for (int i = 0; i <= n; i++) {
                double a = -0.22 + (Math.PI + 0.44) * i / n;
                lip[i * 4] = x - s * 0.004f;
                lip[i * 4 + 1] = m[5] + (r + 0.012f) * (float) Math.sin(a);
                lip[i * 4 + 2] = z + (r + 0.012f) * (float) Math.cos(a);
                lip[i * 4 + 3] = 0.030f;
            }
            o.pipe(lip, fine ? 7 : 4);
        }
        // the cabin: dark within, posts, a roof
        float y0 = m[2] - 0.01f, y1 = m[3] - 0.05f, x0 = w - 0.075f, x1 = w - (two ? 0.13f : 0.21f), mid = post(kind);
        o.of(Mesh.PLASTER, 0x1A1817, 0.95f, Mesh.DULL);
        o.box(-x0, m[2], c[0] + 0.04f, x0, m[2] + 0.028f, two ? mid : c[1] - 0.04f);
        int top = kind == TAXI ? 0xEDE6D2 : upper;
        o.of(Mesh.PLASTER, top, 0.24f, Mesh.PAINT);
        for (int s = -1; s <= 1; s += 2) {
            bar(o, s * x0, y0, c[0], s * x1, y1, c[2], 0.044f, fine);
            bar(o, s * x0, y0, mid, s * x1, y1, mid, 0.042f, fine);
            if (!two) o.pipe(new float[]{s * x0, y0, c[1] - 0.06f, 0.115f, s * (x0 + x1) * 0.5f, (y0 + y1) * 0.5f, (c[1] + c[3]) * 0.5f - 0.03f, 0.085f, s * x1, y1 - 0.02f, c[3], 0.062f}, fine ? 9 : 5);
            // the rail over the windows
            bar(o, s * x1, y1 - 0.004f, c[2], s * x1, y1 - 0.004f, two ? -0.30f : c[3], 0.046f, fine);
        }
        if (two) {
            // a box behind the doors, up to the roof
            skin(o, -1, new Skin() {
                public void at(float u, float k, float[] p) {
                    float z = mid(u), a = k * 2f - 1f, s = Math.signum(a), t = 1f - Math.abs(a), e = Math.max(0f, (z - l + 0.25f) / 0.25f), half = w * (1f - 0.05f * e * e), y;
                    if (t < 0.6f) { y = 1.04f + 0.84f * t / 0.6f; p[0] = -s * (half * 0.985f - 0.055f * (t / 0.6f) * (t / 0.6f)); }
                    else { float q = (t - 0.6f) / 0.4f, b = Math.min(1f, q / 0.3f) * 1.5708f; y = 1.88f + 0.09f * M4.sin(b) + 0.02f * q; p[0] = -s * (half * 0.985f - 0.055f - 0.09f * (1f - M4.cos(b)) - (half - 0.16f) * Math.max(0f, (q - 0.3f) / 0.7f)); }
                    p[1] = y - 0.03f * e * e;
                    p[2] = z;
                }
                private float mid(float u) { return -0.36f + (l + 0.36f) * u; }
            }, 0f, 1f, fine ? 12 : 5, 0f, 1f, nk, 0f, 1.4f, 0.8f);
            pane(o, -w * 0.930f, 0.80f, l + 0.022f, w * 0.930f, 0.80f, l + 0.022f, w * 0.880f, 1.93f, l + 0.004f, -w * 0.880f, 1.93f, l + 0.004f);
            // its two doors behind, their handle
            o.of(Mesh.PLASTER, 0x15110F, 0.8f, Mesh.DULL);
            bar(o, 0f, 0.62f, l + 0.022f, 0f, 1.92f, l + 0.004f, 0.006f, false);
            if (fine) o.box(0.05f, 1.16f, l + 0.012f, 0.20f, 1.20f, l + 0.034f);
            o.of(Mesh.PLASTER, top, 0.24f, Mesh.PAINT);
            pane(o, w * 0.94f, 1.04f, -0.35f, -w * 0.94f, 1.04f, -0.35f, -w * 0.86f, 1.92f, -0.35f, w * 0.86f, 1.92f, -0.35f);
            o.stone(0f, m[3] - 0.045f, -0.70f, x1 + 0.04f, 0.055f, 0.44f, 4f, 0f, 1, fine ? 11 : 6);
        } else o.stone(0f, m[3] - 0.045f, (c[2] + c[3]) * 0.5f, x1 + 0.045f, 0.068f, (c[3] - c[2]) * 0.5f + 0.08f, 3.2f, 0f, 1, fine ? 15 : 7);
        // the frame underneath, its dark on the road
        o.of(Mesh.PLASTER, 0x0C0C0D, 0.95f, Mesh.DULL);
        o.open = 0.3f;
        o.box(-w * 0.80f, 0.19f, -l * 0.93f, w * 0.80f, 0.60f, l * 0.93f);
        o.open = 0.2f;
        o.quad(-w * 0.95f, 0.02f, l * 0.95f, w * 0.95f, 0.02f, l * 0.95f, w * 0.95f, 0.02f, -l * 0.95f, -w * 0.95f, 0.02f, -l * 0.95f);
        o.open = 1f;
        // the face: square lamps, turn lights at the corners, a grille of slats between
        float nose = -l - 0.035f, tail = l + 0.035f, y = DECK[kind][0] - 0.115f, h = two ? 0.095f : 0.070f;
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, kind == SEDAN || kind == TAXI ? CHROME : 0x2A2828, 0.35f, kind == SEDAN || kind == TAXI ? Mesh.METAL : Mesh.DULL);
            o.stone(s * w * 0.70f, y, nose + 0.045f, 0.225f, h + 0.016f, 0.040f, 7f, 0f, 1, fine ? 8 : 5);
            o.of(Mesh.PLASTER, 0xFFF3D8, 0.2f, Mesh.LAMP);
            o.stone(s * w * 0.63f, y, nose + 0.02f, 0.155f, h, 0.035f, 6f, 0f, 1, fine ? 8 : 5);
            o.of(Mesh.PLASTER, 0xE07818, 0.3f, Mesh.LAMP).shade(0.7f);
            o.stone(s * w * 0.875f, y, nose + 0.075f, 0.050f, h, 0.055f, 5f, 0f, 1, 5);
            o.of(Mesh.PLASTER, 0xB01810, 0.25f, Mesh.LAMP).shade(0.6f);
            o.stone(s * w * 0.80f, two ? 0.98f : DECK[kind][3] - 0.14f, tail - 0.03f, 0.10f, two ? 0.17f : 0.085f, 0.035f, 6f, 0f, 1, 5);
        }
        o.of(Mesh.PLASTER, 0x141415, 0.6f, Mesh.DULL);
        o.box(-w * 0.43f, y - h * 0.9f, nose - 0.004f, w * 0.43f, y + h * 0.95f, nose + 0.06f);
        o.of(Mesh.PLASTER, 0xEFEDE2, 0.5f, Mesh.DULL);
        o.box(-0.25f, 0.38f, -l - 0.185f, 0.25f, 0.48f, -l - 0.165f);
        o.box(-0.25f, 0.56f, tail + 0.018f, 0.25f, 0.66f, tail + 0.034f);
        if (!fine) glass(o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS), kind);
        else {
            o.of(Mesh.PLASTER, two || kind == HATCH ? 0x2E2C2C : CHROME, 0.4f, two || kind == HATCH ? Mesh.DULL : Mesh.METAL);
            for (int k = -1; k <= 1; k++) o.box(-w * 0.43f, y + k * h * 0.55f - 0.006f, nose - 0.016f, w * 0.43f, y + k * h * 0.55f + 0.006f, nose);
            o.of(Mesh.PLASTER, 0x15110F, 0.8f, Mesh.DULL);
            for (int s = -1; s <= 1; s += 2) {
                // the seams of the doors, a strip along them, the handles, the mirrors
                float x = s * w * 0.992f, b0 = c[0] + 0.16f, b1 = two ? 0.56f : kind == HATCH || kind == SMALL ? mid + 0.02f : c[1] - 0.42f;
                float[] seams = {b0, mid, b1};
                for (int k = 0; k < 3; k++) bar(o, s * w * 0.975f, 0.34f, seams[k], s * w * 0.968f, m[2] - 0.05f, seams[k], 0.0055f, true);
                bar(o, s * w * 0.972f, 0.33f, b0, s * w * 0.972f, 0.33f, b1, 0.0055f, true);
                o.of(Mesh.PLASTER, BLACK, 0.7f, Mesh.DULL);
                if (!two) o.stone(s * w * 0.985f, 0.60f, 0f, 0.018f, 0.030f, m[4] - m[5] - 0.13f, 6f, 0f, 1, 7);
                o.stone(s * (w + 0.075f), m[2] + 0.10f, c[0] + 0.30f, 0.085f, 0.068f, 0.045f, 4.5f, 0f, 1, 8);
                o.box(Math.min(x, x * 1.02f) - 0.008f, m[2] - 0.17f, mid - 0.22f, Math.max(x, x * 1.02f) + 0.008f, m[2] - 0.135f, mid - 0.07f);
                o.of(Mesh.PLASTER, 0x15110F, 0.8f, Mesh.DULL);
            }
            // wipers; the seats; the wheel
            bar(o, -0.40f, m[2] + 0.02f, c[0] - 0.02f, 0.06f, m[2] + 0.045f, c[0] + 0.02f, 0.008f, true);
            bar(o, 0.10f, m[2] + 0.02f, c[0] - 0.02f, 0.52f, m[2] + 0.045f, c[0] + 0.02f, 0.008f, true);
            float[] at = seat(kind);
            int cloth = two ? 0x4A4038 : 0x3A3634;
            for (int s = -1; s <= 1; s += 2) {
                o.of(Mesh.PLASTER, cloth, 0.9f, Mesh.CLOTH);
                o.stone(s * at[0], at[1] + 0.34f, at[2] + 0.20f, 0.21f, 0.34f, 0.055f, 4f, 0f, 1, 9);
                o.stone(s * at[0], at[1] + 0.77f, at[2] + 0.23f, 0.11f, 0.075f, 0.035f, 3.5f, 0f, 1, 8);
            }
            if (!two) o.stone(0f, m[2] + 0.02f, c[1] - 0.38f, w - 0.20f, 0.20f, 0.07f, 4f, 0f, 1, 10);
            o.of(Mesh.PLASTER, 0x1C1A18, 0.6f, Mesh.DULL);
            ring(o, at[0], at[1] + (two ? 0.42f : 0.50f), at[2] - 0.40f, 0.165f, 0.013f, 0.75f, 16);
        }
        if (kind == TAXI) {
            o.of(Mesh.PLASTER, 0xF2C230, 0.3f, Mesh.LAMP);
            o.stone(0f, m[3] + 0.065f, 0.18f, 0.20f, 0.065f, 0.075f, 5f, 0f, 1, fine ? 9 : 5);
        }
        if (two) {
            // a rack on the roof, a ladder strapped to it
            o.of(Mesh.PLASTER, 0x2A2A2C, 0.6f, Mesh.METAL);
            float r = m[3] + 0.09f;
            for (int s = -1; s <= 1; s += 2) {
                bar(o, s * 0.68f, r, -0.60f, s * 0.68f, r, 1.85f, 0.016f, fine);
                bar(o, s * 0.68f, r + 0.09f, -0.60f, s * 0.68f, r + 0.09f, 1.85f, 0.014f, fine);
                for (int k = 0; k < 4; k++) bar(o, s * 0.68f, m[3] - 0.03f, -0.58f + k * 0.80f, s * 0.68f, r + 0.09f, -0.58f + k * 0.80f, 0.014f, fine);
            }
            for (int k = 0; k < (fine ? 6 : 3); k++) { float z = -0.60f + 2.45f * k / (fine ? 5f : 2f); bar(o, -0.68f, r, z, 0.68f, r, z, 0.014f, fine); }
            o.of(Mesh.PLASTER, 0xB4B8BA, 0.4f, Mesh.METAL);
            for (int s = 0; s < 2; s++) o.box(-0.06f + s * 0.36f, r + 0.02f, -0.75f, 0f + s * 0.36f, r + 0.10f, 1.95f);
            if (fine) for (int k = 0; k < 9; k++) bar(o, 0f, r + 0.06f, -0.60f + k * 0.29f, 0.30f, r + 0.06f, -0.60f + k * 0.29f, 0.013f, false);
            o.of(Mesh.PLASTER, 0xC04A20, 0.8f, Mesh.CLOTH);
            for (int k = 0; k < 2; k++) o.box(-0.08f, r + 0.10f, 0.0f + k * 1.2f, 0.38f, r + 0.112f, 0.04f + k * 1.2f);
        }
        return o.trim();
    }

    /**
     * The pickup: high on its springs, a long bonnet with a hump on it between wings that stand
     * wide over big tyres; a black grille from lamp to lamp, a bumper with a winch; a high cab;
     * behind, an open bed with black rails, a bench across it.
     */
    /** One's own as who drives has it round about: a thin roof high over the eyes, a slender frame to the windscreen. */
    static Mesh cabin() { return pickup(Cars.MINE, true, false, true, true); }

    private static Mesh pickup(final int color, boolean fine, boolean duty, boolean mine, boolean within) {
        final Mesh o = new Mesh();
        int n = fine ? 14 : 7;
        float f = DIMS[PICKUP][4], r = DIMS[PICKUP][5];
        o.of(Mesh.PLASTER, 0x0C0C0D, 0.95f, Mesh.DULL);
        o.open = 0.3f;
        o.box(-0.60f, 0.42f, -2.40f, 0.60f, 0.78f, 2.55f);
        o.box(-0.86f, r - 0.05f, -f - 0.05f, 0.86f, r + 0.05f, -f + 0.05f);
        o.box(-0.86f, r - 0.05f, f - 0.05f, 0.86f, r + 0.05f, f + 0.05f);
        o.open = 0.2f;
        o.quad(-0.95f, 0.02f, 2.55f, 0.95f, 0.02f, 2.55f, 0.95f, 0.02f, -2.6f, -0.95f, 0.02f, -2.6f);
        o.open = 1f;
        o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
        // the bonnet, the hump on it, the scuttle; the cab up to its windows
        o.stone(0f, 1.02f, -1.84f, 0.74f, 0.29f, 0.84f, 5f, 0f, 1, n);
        o.stone(0f, 1.24f, -1.70f, 0.37f, 0.13f, 0.72f, 4.5f, 0f, 1, n);
        o.stone(0f, 0.98f, -0.30f, 0.93f, 0.39f, 0.80f, 8f, 0f, 1, n);
        for (int s = -1; s <= 1; s += 2) {
            // what holds the lamps, between the bonnet and the wing
            o.stone(s * 0.79f, 1.00f, -2.22f, 0.24f, 0.27f, 0.42f, 3.6f, 0f, 1, n);
            // the wings: an arch each, thick, over the tyre and down before and behind it
            wing(o, color, s, -f, r, 0.30f, fine);
            wing(o, color, s, f, r, 0.24f, fine);
            // flaps behind the wheels, a running board between them
            o.of(Mesh.PLASTER, BLACK, 0.7f, Mesh.DULL);
            for (int e = -1; e <= 1; e += 2) o.box(s * 0.92f - 0.155f, r - 0.16f, e * f + r + 0.075f, s * 0.92f + 0.155f, r + 0.10f, e * f + r + 0.205f);
            o.stone(s * 0.95f, 0.58f, -0.05f, 0.13f, 0.035f, 1.02f, 8f, 0f, 1, n);
            o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
        }
        if (duty && fine) for (int s = -1; s <= 1; s += 2) {
            // the town's crest on its doors
            float[] at = new float[16];
            M4.place(at, s * 0.938f, 0f, 0f, s * 1.5708f, 0f, 0f);
            o.at = at;
            Emblem.put(o, s * -0.30f, 1.03f, 0f, 0.46f);
            o.at = null;
        }
        // the roof on its posts
        o.of(Mesh.PLASTER, duty || mine ? 0xEFE4CA : color, 0.26f, Mesh.PAINT);
        if (within) {
            o.pipe(new float[]{-0.86f, 2.62f, -0.74f, 0.034f, 0.86f, 2.62f, -0.74f, 0.034f}, 8);
            o.of(Mesh.PLASTER, 0xD9CDB4, 0.9f, Mesh.CLOTH);
            o.open = 0.5f;
            o.quad(-0.90f, 2.65f, -0.73f, 0.90f, 2.65f, -0.73f, 0.90f, 2.65f, 0.60f, -0.90f, 2.65f, 0.60f);
            o.open = 1f;
        } else o.stone(0f, 2.285f, -0.23f, 0.895f, 0.125f, 0.70f, 3.6f, 0f, 1, n);
        o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
        for (int s = -1; s <= 1; s += 2) {
            o.pipe(new float[]{s * 0.86f, 1.32f, -1.01f, within ? 0.040f : 0.058f, s * (within ? 0.86f : 0.80f), within ? 2.62f : 2.25f, within ? -0.74f : -0.82f, within ? 0.040f : 0.058f}, fine ? 8 : 5);
            if (!within) o.pipe(new float[]{s * 0.87f, 1.32f, 0.38f, 0.105f, s * 0.80f, 2.25f, 0.33f, 0.095f}, fine ? 9 : 5);
            if (!within) bar(o, s * 0.80f, 2.205f, -0.80f, s * 0.80f, 2.205f, 0.33f, 0.050f, fine);
        }
        o.box(-0.84f, 1.32f, 0.39f, 0.84f, 1.50f, 0.45f);
        // within: the dark of the floor, the seat's back, the shelf before who drives, the wheel
        o.of(Mesh.PLASTER, 0x17130F, 0.95f, Mesh.DULL);
        o.box(-0.84f, 1.35f, -0.98f, 0.84f, 1.385f, 0.38f);
        o.of(Mesh.PLASTER, 0x5E3A22, 0.6f, Mesh.CLOTH);
        o.stone(0f, 1.54f, 0.30f, 0.76f, 0.24f, 0.075f, 4f, 0f, 1, n);
        o.of(Mesh.PLASTER, duty || mine ? 0xEFE4CA : 0x3A3430, 0.35f, Mesh.PAINT);
        o.stone(0f, 1.40f, -0.86f, 0.80f, 0.075f, 0.15f, 5f, 0f, 1, n);
        o.of(Mesh.PLASTER, 0x1C1A18, 0.45f, Mesh.PAINT);
        o.pipe(new float[]{SEAT_X, 1.58f, -0.60f, 0.022f, SEAT_X, 1.38f, -0.85f, 0.022f}, 6);
        if (!mine || !fine) {
            ring(o, SEAT_X, 1.58f, -0.60f, 0.185f, 0.017f, -LEANT, fine ? 22 : 10);
            o.pipe(new float[]{SEAT_X - 0.18f, 1.58f, -0.60f, 0.011f, SEAT_X + 0.18f, 1.58f, -0.60f, 0.011f}, 5);
        }
        if (mine && fine) dash(o);
        // the bed: a floor of planks, flanks of steel with ribs, a black rail over them, the bench
        for (int k = 0; k < 6; k++) {
            float x = -0.86f + k * 0.287f;
            o.of(Mesh.WOOD, k % 2 == 0 ? 0x8E6843 : 0x7F5C3C, 0.8f, Mesh.DULL);
            o.box(x, BED - 0.05f, BED_FROM, x + 0.278f, BED, BED_TO);
        }
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, dusty(color, 0.42f), 0.3f, Mesh.PAINT);
            o.box(s < 0 ? -0.94f : 0.87f, BED - 0.24f, BED_FROM - 0.04f, s < 0 ? -0.87f : 0.94f, BED + 0.34f, BED_TO + 0.03f);
            o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
            for (int k = 0; k < 5; k++) { float z = BED_FROM + 0.03f + k * (BED_TO - BED_FROM - 0.06f) / 4f; o.box(s < 0 ? -0.965f : 0.935f, BED - 0.22f, z - 0.03f, s < 0 ? -0.935f : 0.965f, BED + 0.33f, z + 0.03f); }
            o.box(s < 0 ? -0.965f : 0.86f, BED + 0.33f, BED_FROM - 0.04f, s < 0 ? -0.86f : 0.965f, BED + 0.37f, BED_TO + 0.03f);
            o.of(Mesh.PLASTER, 0x242322, 0.55f, Mesh.METAL);
            for (int k = 0; k < 4; k++) { float z = BED_FROM + 0.06f + k * (BED_TO - BED_FROM - 0.12f) / 3f; o.box(s * 0.91f - 0.028f, BED + 0.34f, z - 0.035f, s * 0.91f + 0.028f, BED + 0.68f, z + 0.035f); }
            for (int k = 0; k < 2; k++) bar(o, s * 0.91f, BED + 0.48f + 0.14f * k, BED_FROM + 0.02f, s * 0.91f, BED + 0.48f + 0.14f * k, BED_TO - 0.02f, 0.030f, fine);
        }
        o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
        o.box(-0.90f, BED - 0.24f, BED_FROM - 0.06f, 0.90f, BED + 0.44f, BED_FROM);
        // its tail, striped on the one that is on duty
        o.box(-0.90f, BED - 0.24f, BED_TO, 0.90f, BED + 0.10f, BED_TO + 0.045f);
        for (int k = 0; k < 8; k++) {
            o.of(Mesh.PLASTER, !duty ? color : k % 2 == 0 ? 0x1E1C1A : 0xD9A02A, 0.3f, Mesh.PAINT);
            float x = -0.90f + k * 0.225f;
            o.quad(x, BED - 0.20f, BED_TO + 0.05f, x + 0.225f, BED - 0.20f, BED_TO + 0.05f, x + 0.225f, BED + 0.08f, BED_TO + 0.05f, x, BED + 0.08f, BED_TO + 0.05f);
        }
        o.of(Mesh.WOOD, 0xA27A4E, 0.75f, Mesh.DULL);
        o.box(-0.82f, BED + 0.36f, BED_FROM + 0.02f, 0.82f, BED + 0.42f, BED_FROM + 0.40f);
        for (int s = -1; s <= 1; s += 2) o.box(s * 0.62f - 0.03f, BED, BED_FROM + 0.06f, s * 0.62f + 0.03f, BED + 0.36f, BED_FROM + 0.34f);
        // the face: the grille, round lamps in black rims, the bumper with its winch, hooks
        o.of(Mesh.PLASTER, 0x121212, 0.7f, Mesh.DULL);
        o.stone(0f, 0.98f, -2.64f, 0.56f, 0.20f, 0.07f, 6f, 0f, 1, n);
        o.of(Mesh.PLASTER, 0x34302D, 0.5f, Mesh.METAL);
        for (int k = 0; k < 4; k++) o.box(-0.54f, 0.84f + k * 0.088f, -2.735f, 0.54f, 0.868f + k * 0.088f, -2.69f);
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, CHROME, 0.35f, Mesh.METAL);
            o.stone(s * 0.77f, 1.06f, -2.61f, 0.160f, 0.160f, 0.050f, 2f, 0f, 1, fine ? 11 : 6);
            o.of(Mesh.PLASTER, 0xFFF0CC, 0.2f, Mesh.LAMP);
            o.stone(s * 0.77f, 1.06f, -2.630f, 0.138f, 0.138f, 0.055f, 2f, 0f, 1, fine ? 12 : 7);
            o.of(Mesh.PLASTER, 0xB01810, 0.25f, Mesh.LAMP).shade(0.6f);
            o.stone(s * 0.83f, BED - 0.06f, 2.665f, 0.05f, 0.085f, 0.035f, 3f, 0f, 1, 6);
        }
        o.of(Mesh.PLASTER, 0x2B2826, 0.62f, Mesh.METAL);
        o.stone(0f, 0.66f, -2.74f, 1.00f, 0.125f, 0.13f, 8f, 0f, 1, n);
        o.stone(0f, 0.62f, 2.72f, 0.96f, 0.085f, 0.07f, 8f, 0f, 1, n);
        o.stone(0f, 0.79f, -2.76f, 0.27f, 0.055f, 0.11f, 7f, 0f, 1, n);
        if (fine) {
            o.of(Mesh.PLASTER, 0x8E8A80, 0.5f, Mesh.METAL);
            for (int k = 0; k < 9; k++) o.pipe(new float[]{-0.17f + k * 0.0425f, 0.67f, -2.885f, 0.046f, -0.132f + k * 0.0425f, 0.67f, -2.885f, 0.046f}, 8);
            for (int s = -1; s <= 1; s += 2) {
                ring(o, s * 0.62f, 0.55f, -2.89f, 0.055f, 0.016f, 0f, 12);
                o.of(Mesh.PLASTER, BLACK, 0.6f, Mesh.DULL);
                o.stone(s * 1.03f, 1.62f, -0.92f, 0.055f, 0.095f, 0.03f, 3f, 0f, 1, 8);
                bar(o, s * 0.90f, 1.44f, -0.94f, s * 1.02f, 1.60f, -0.92f, 0.012f, true);
                o.box(s * 0.945f - 0.012f, 1.22f, 0.12f, s * 0.945f + 0.012f, 1.25f, 0.28f);
                bar(o, s * 0.930f, 0.66f, -0.96f, s * 0.930f, 1.33f, -0.96f, 0.006f, true);
                bar(o, s * 0.930f, 0.66f, 0.38f, s * 0.930f, 1.33f, 0.38f, 0.006f, true);
                o.of(Mesh.PLASTER, 0x8E8A80, 0.5f, Mesh.METAL);
            }
            o.of(Mesh.PLASTER, 0x15110F, 0.8f, Mesh.DULL);
            bar(o, -0.52f, 1.385f, -1.05f, -0.02f, 1.42f, -1.03f, 0.009f, true);
            bar(o, 0.10f, 1.385f, -1.05f, 0.60f, 1.42f, -1.03f, 0.009f, true);
        } else glass(o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS), PICKUP);
        if (duty) {
            // the lamp on the roof; on the shelf, a book lying open, a ribbon in it, a round button by it; in the bed, a box and a small mallet
            o.of(Mesh.PLASTER, 0x3A3430, 0.5f, Mesh.METAL);
            o.stone(0f, 2.40f, -0.24f, 0.13f, 0.03f, 0.13f, 3f, 0f, 1, 9);
            o.of(Mesh.PLASTER, 0xFF9A20, 0.3f, Mesh.LAMP);
            o.stone(0f, 2.495f, -0.24f, 0.095f, 0.105f, 0.095f, 2.4f, 0f, 1, 10);
            for (int s = -1; s <= 1; s += 2) {
                o.of(Mesh.PLASTER, 0x6B1F24, 0.6f, Mesh.CLOTH);
                o.box(s < 0 ? 0.13f : 0.32f, 1.476f, -0.98f, s < 0 ? 0.32f : 0.51f, 1.486f, -0.72f);
                o.of(Mesh.PLASTER, 0xEFE4CB, 0.9f, Mesh.CLOTH);
                o.stone(0.32f + s * 0.087f, 1.492f, -0.85f, 0.084f, 0.017f, 0.117f, 5f, 0f, 1, 10);
            }
            o.of(Mesh.PLASTER, 0xD8902C, 0.8f, Mesh.CLOTH);
            o.box(0.312f, 1.49f, -0.98f, 0.328f, 1.511f, -0.66f);
            o.of(Mesh.PLASTER, 0xC9CED0, 0.25f, Mesh.METAL);
            o.stone(-0.03f, 1.48f, -0.80f, 0.052f, 0.014f, 0.052f, 2.6f, 0f, 1, 10);
            o.of(Mesh.PLASTER, 0xD03020, 0.25f, Mesh.PAINT);
            o.stone(-0.03f, 1.498f, -0.80f, 0.036f, 0.020f, 0.036f, 2.4f, 0f, 1, 10);
            o.of(Mesh.WOOD, 0x9A7148, 0.8f, Mesh.DULL);
            o.box(0.42f, BED, 1.95f, 0.80f, BED + 0.26f, 2.45f);
            o.pipe(new float[]{-0.62f, BED + 0.05f, 1.55f, 0.022f, -0.60f, BED + 0.05f, 2.15f, 0.022f}, 7);
            o.box(-0.72f, BED, 2.12f, -0.48f, BED + 0.17f, 2.46f);
        }
        return o.trim();
    }

    /** How far a steering wheel leans from upright. */
    static final float LEANT = 0.95f, RIM = 0.235f;

    /** One's own wheel, to be turned: about its middle, flat; two spokes and the third, a boss with a button. */
    static Mesh rim() {
        Mesh o = new Mesh();
        o.of(Mesh.PLASTER, 0x2A211B, 0.42f, Mesh.PAINT);
        ring(o, 0f, 0f, 0f, RIM, 0.0165f, 0f, 40);
        o.of(Mesh.PLASTER, CHROME, 0.3f, Mesh.METAL);
        o.pipe(new float[]{-RIM, 0f, 0f, 0.0095f, 0f, 0f, -0.012f, 0.013f, RIM, 0f, 0f, 0.0095f}, 8);
        o.pipe(new float[]{0f, 0f, -0.012f, 0.013f, 0f, -RIM, 0f, 0.0095f}, 8);
        o.of(Mesh.PLASTER, 0x2A211B, 0.4f, Mesh.PAINT);
        o.stone(0f, 0f, 0.004f, 0.052f, 0.052f, 0.020f, 2.6f, 0f, 1, 16);
        o.of(Mesh.PLASTER, 0xC8452C, 0.3f, Mesh.PAINT);
        o.stone(0f, 0f, 0.022f, 0.028f, 0.028f, 0.010f, 2.4f, 0f, 1, 14);
        return o.trim();
    }

    /** What who drives has before the eyes: how fast, two round clocks, knobs, a strip of wood; a mirror under the roof with something hung on it. */
    private static void dash(Mesh o) {
        o.of(Mesh.WOOD, 0x8A5E3A, 0.45f, Mesh.DULL);
        o.box(-0.78f, 1.385f, -0.735f, 0.78f, 1.445f, -0.705f);
        float[] at = new float[16];
        M4.place(at, SEAT_X, 1.60f, -0.80f, 0f, 0.30f, 0f);
        o.at = at;
        o.of(Mesh.PLASTER, 0x1A1816, 0.5f, Mesh.PAINT);
        o.stone(0f, 0f, -0.030f, 0.150f, 0.066f, 0.034f, 5f, 0f, 1, 14);
        o.pipe(new float[]{0f, -0.05f, -0.03f, 0.02f, 0f, -0.16f, -0.03f, 0.026f}, 8);
        o.of(Mesh.PLASTER, 0x101215, 0.2f, Mesh.DIAL);
        int a = o.corner(-0.115f, -0.047f, 0.0125f, 0f, 0f, 1f, 0f, 0f), b = o.corner(0.115f, -0.047f, 0.0125f, 0f, 0f, 1f, 1f, 0f), c = o.corner(0.115f, 0.047f, 0.0125f, 0f, 0f, 1f, 1f, 1f), d = o.corner(-0.115f, 0.047f, 0.0125f, 0f, 0f, 1f, 0f, 1f);
        o.tri(a, b, c);
        o.tri(a, c, d);
        o.at = null;
        for (int k = 0; k < 4; k++) {
            o.of(Mesh.PLASTER, k == 1 ? 0xC8452C : 0xE8DFCB, 0.35f, Mesh.PAINT);
            o.stone(-0.14f + 0.075f * k, 1.415f, -0.695f, 0.017f, 0.017f, 0.014f, 2.4f, 0f, 1, 10);
        }
        // the mirror; from it, on a thread, a small brass key
        o.of(Mesh.PLASTER, 0x1C1A18, 0.45f, Mesh.PAINT);
        o.stone(0.02f, 2.52f, -0.72f, 0.135f, 0.036f, 0.018f, 4.5f, 0f, 1, 12);
        o.of(Mesh.PLASTER, 0x3C4650, 0.05f, Mesh.METAL);
        o.box(-0.10f, 2.492f, -0.7015f, 0.14f, 2.548f, -0.7005f);
        o.of(Mesh.PLASTER, 0x1C1A18, 0.45f, Mesh.PAINT);
        o.pipe(new float[]{0.02f, 2.54f, -0.725f, 0.008f, 0.02f, 2.62f, -0.735f, 0.008f}, 6);
    }

    /** A wing over a wheel: a thick half round, flat outside, coming down before and behind the tyre. */
    private static void wing(Mesh o, final int color, final int s, final float z, final float r, final float wide, boolean fine) {
        final float out = r + 0.20f, in = r + 0.075f;
        o.of(Mesh.PLASTER, color, 0.26f, Mesh.PAINT);
        skin(o, color, new Skin() {
            public void at(float u, float v, float[] p) {
                // round the wheel, and across: the lip, the outer face, the crown, back in to the body
                double a = Math.PI * (1.10 * u - 0.05);
                float d, x, end = 1f - 0.30f * (float) Math.pow(Math.abs(u * 2f - 1f), 5);
                if (v < 0.25f) { d = in + (out - 0.07f - in) * v / 0.25f; x = 1.08f; }
                else if (v < 0.55f) { double b = (v - 0.25) / 0.30 * Math.PI / 2; d = out - 0.07f + 0.07f * (float) Math.sin(b); x = 1.08f - 0.09f * (1f - (float) Math.cos(b)); }
                else { d = out + 0.01f; x = 0.99f - (wide + 0.10f) * (v - 0.55f) / 0.45f; }
                p[0] = s * (1f - (1f - x) * 1f) * (0.94f + 0.06f * end);
                p[1] = r + d * (float) Math.sin(a) * (d > in ? 0.98f : 1f);
                p[2] = z - d * (float) Math.cos(a) * 1.04f;
            }
        }, 0f, 1f, fine ? 20 : 10, 0f, 1f, fine ? 10 : 5, s * 0.8f, r, z);
        o.of(Mesh.PLASTER, 0x0C0C0D, 0.95f, Mesh.DULL);
        int n = fine ? 16 : 9, mid = o.corner(s * 0.93f, r, z, s, 0f, 0f, 0f, 0f), last = -1;
        for (int i = 0; i <= n; i++) {
            double a = -0.15 + (Math.PI + 0.30) * i / n;
            int k = o.corner(s * 0.93f, r + (in + 0.03f) * (float) Math.sin(a), z + (in + 0.03f) * (float) Math.cos(a), s, 0f, 0f, 0f, 0f);
            if (i > 0) { o.tri(mid, last, k); o.tri(mid, k, last); }
            last = k;
        }
    }

    /** A thin ring about a place, leant back so far. */
    private static void ring(Mesh o, final float x, final float y, final float z, final float r, final float thick, final float lean, int n) {
        final float c = (float) Math.cos(lean), s = (float) Math.sin(lean);
        o.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double a = 2 * Math.PI * u, b = 2 * Math.PI * w, d = r + thick * Math.cos(b);
                double px = d * Math.cos(a), py = d * Math.sin(a), pz = thick * Math.sin(b);
                p[0] = (float) (x + px);
                p[1] = (float) (y + py * c - pz * s);
                p[2] = (float) (z + py * s + pz * c);
            }
        }, n, 6, 1f, 0.1f);
    }

    /** A wheel turned out of one line, its middle at 0, its outer side to x (1) or away from it (-1); the pickup's is broad, with blocks round it. */
    static Mesh wheel(float r, int side) { return wheel(r, side, true); }

    static Mesh wheel(final float r, final int side, boolean fine) {
        Mesh o = new Mesh();
        final boolean big = r > 0.4f;
        final float b = big ? 1.55f : 1f, d = big ? 0.60f : 0.68f;
        final float[][] tyre = {{-0.10f, 0.80f}, {-0.095f, 0.97f}, {-0.06f, 1f}, {0.04f, 1f}, {0.078f, 0.965f}, {0.09f, 0.86f}, {0.086f, d + 0.02f}}, rim = {{0.086f, d + 0.02f}, {0.080f, d - 0.03f}, {0.045f, d - 0.07f}, {0.052f, 0.34f}, {0.070f, 0.20f}, {0.074f, 0f}};
        for (int k = 0; k < 2; k++) {
            final float[][] l = k == 0 ? tyre : rim;
            if (k == 0) o.of(Mesh.PLASTER, 0x19181A, 0.95f, Mesh.DULL); else o.of(Mesh.PLASTER, big ? 0x2C2A29 : 0xA9ADAF, big ? 0.6f : 0.35f, Mesh.METAL);
            final int n = l.length - 1;
            skin(o, -1, new Skin() {
                public void at(float u, float w, float[] p) {
                    float q = Math.min(w * n, n - 1e-4f);
                    int i = (int) q;
                    float f = q - i, a = (float) (u * 2 * Math.PI), rr = r * (l[i][1] + (l[i + 1][1] - l[i][1]) * f);
                    p[0] = side * b * (l[i][0] + (l[i + 1][0] - l[i][0]) * f);
                    p[1] = rr * (float) Math.cos(a);
                    p[2] = rr * (float) Math.sin(a);
                }
            }, 0f, 1f, fine ? 18 : 9, 0f, 1f, fine ? n : k == 0 ? 3 : 1, side * 0.05f, 0f, 0f);
            if (!fine && k == 1) return o.trim();
        }
        // holes in the disc, so that it is seen to turn; the nuts' cap
        o.of(Mesh.PLASTER, 0x121213, 0.9f, Mesh.DULL);
        int holes = big ? 10 : 8;
        for (int i = 0; i < holes; i++) {
            float a = 6.28318f * i / holes;
            o.stone(side * b * 0.056f, r * 0.43f * M4.cos(a), r * 0.43f * M4.sin(a), 0.012f, r * 0.075f, r * 0.075f, 2f, 0f, 1, 5);
        }
        o.of(Mesh.PLASTER, big ? 0x6A6258 : 0x8E9294, 0.4f, Mesh.METAL);
        o.stone(side * b * 0.078f, 0f, 0f, 0.022f, r * 0.13f, r * 0.13f, 3f, 0f, 1, 7);
        if (big) {
            // the tread: blocks in two rows, one between the other
            o.of(Mesh.PLASTER, 0x141315, 0.95f, Mesh.DULL);
            for (int k = 0; k < 2; k++) for (int i = 0; i < 18; i++) {
                float a = 6.28318f * (i + 0.5f * k) / 18f;
                o.at = new float[16];
                M4.place(o.at, 0f, 0f, 0f, 0f, a, 0f);
                float x = (k == 0 ? -1f : 1f) * 0.075f;
                o.box(x - 0.062f, r * 0.985f, -0.052f, x + 0.062f, r * 1.03f, 0.052f);
            }
            o.at = null;
        }
        return o.trim();
    }

    /** A barrier's arm, a meter of it along x from its hinge at 0, striped; to be drawn out as long as the road is wide. */
    static Mesh arm() {
        Mesh o = new Mesh();
        int n = 9;
        for (int i = 0; i < n; i++) {
            o.of(Mesh.PLASTER, i % 2 == 0 ? 0xC23A28 : 0xF2EEE4, 0.45f, Mesh.PAINT);
            o.box(i / (float) n, -0.06f, -0.03f, (i + 1) / (float) n, 0.06f, 0.03f);
        }
        return o.trim();
    }

    /** What the arm hangs on: a cast iron box on the kerb, a red lamp on it. */
    static Mesh post() {
        Mesh o = new Mesh();
        o.of(Mesh.PLASTER, 0x2C4A3E, 0.5f, Mesh.PAINT);
        o.box(-0.16f, 0f, -0.30f, 0.16f, 1.06f, -0.06f);
        o.box(-0.20f, 0f, -0.34f, 0.20f, 0.14f, -0.02f);
        o.box(-0.19f, 1.06f, -0.33f, 0.19f, 1.12f, -0.03f);
        o.of(Mesh.PLASTER, 0xE0402A, 0.4f, Mesh.LAMP);
        o.box(-0.05f, 1.12f, -0.23f, 0.05f, 1.24f, -0.13f);
        return o.trim();
    }
}
