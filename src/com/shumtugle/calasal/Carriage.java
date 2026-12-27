package com.shumtugle.calasal;

/**
 * The town's cars as bodies: pressed steel over the wheels, a cabin set on it with panes in it,
 * bumpers, lamps, a wheel. Each kind is drawn out of a few lines. Its middle on the ground at 0,
 * its nose to -z.
 */
final class Carriage {
    static final int SEDAN = 0, HATCH = 1, SMALL = 2, TAXI = 3, VAN = 4, PICKUP = 5;
    /** Half the length, half the width, the belt under the windows, the roof, a wheel's place and radius. */
    static final float[][] DIMS = {{2.25f, 0.90f, 0.86f, 1.36f, 1.38f, 0.33f}, {1.98f, 0.88f, 0.87f, 1.40f, 1.22f, 0.32f}, {1.68f, 0.80f, 0.84f, 1.50f, 1.05f, 0.29f}, {2.25f, 0.90f, 0.86f, 1.36f, 1.38f, 0.33f}, {2.42f, 0.95f, 1.08f, 2.06f, 1.60f, 0.34f}, {2.72f, 0.97f, 1.18f, 2.12f, 1.74f, 0.37f}};
    /** The pickup's bed: its floor's height, where it begins behind the cab and ends; where who drives sits. */
    static final float BED = 0.80f, BED_FROM = 0.52f, BED_TO = 2.60f, SEAT_X = -0.43f, SEAT_Y = 1.13f, SEAT_Z = -0.08f;
    // the cabin's foot, back and front, and its roof's, back and front; how high the bonnet stands at the nose, the boot at the tail
    private static final float[][] CAB = {{-1.42f, 1.02f, -0.88f, 0.36f}, {-1.86f, 0.98f, -1.52f, 0.34f}, {-1.52f, 0.86f, -1.18f, 0.30f}, {-1.42f, 1.02f, -0.88f, 0.36f}, {-2.38f, 1.78f, -2.34f, 1.16f}};
    private static final float[][] ENDS = {{0.70f, 0.80f}, {0.70f, 0.80f}, {0.70f, 0.80f}, {0.70f, 0.80f}, {0.88f, 1.06f}};

    private Carriage() { }

    private interface Skin {
        void at(float u, float v, float[] p);
    }

    private static float bent(float a, float p) { return Math.signum(a) * (float) Math.pow(Math.abs(a), p); }

    /** The body's skin at u along (-1 the tail, 1 the nose) and k round, from the sill on one side over the top to the other's. */
    private static void body(int kind, float u, float k, float[] p) {
        float[] m = DIMS[kind], c = CAB[kind], e = ENDS[kind];
        float l = m[0], z = u * l, end = Math.abs(u) < 0.86f ? 0f : (Math.abs(u) - 0.86f) / 0.14f, in = 1f - (float) Math.sqrt(Math.max(0f, 1f - end * end));
        float half = m[1] * (1f - 0.075f * Noise.step(0.45f, 1f, Math.abs(u)) - 0.17f * in);
        float deck = z > c[1] - 0.12f ? m[2] + (e[0] - m[2]) * Noise.step(c[1] - 0.12f, l, z) : z < c[0] ? m[2] + (e[1] - m[2]) * Noise.step(-c[0], l, -z) : m[2];
        deck -= 0.13f * in;
        float low = 0.27f + 0.10f * in, a = k * 2f - 1f, s = Math.signum(a), t = 1f - Math.abs(a), x, y;
        if (t < 0.55f) {
            float w = t / 0.55f, b;
            y = low + (deck - 0.075f - low) * w;
            b = (y - 0.60f) / 0.32f;
            x = half * (1f - 0.055f * b * b - 0.035f * Noise.step(0.5f, 1f, w));
        } else if (t < 0.72f) {
            float w = (t - 0.55f) / 0.17f;
            y = deck - 0.075f + 0.075f * (float) Math.sin(w * Math.PI / 2);
            x = half * 0.91f - 0.085f * (1f - (float) Math.cos(w * Math.PI / 2));
        } else {
            float w = (t - 0.72f) / 0.28f;
            x = (half * 0.91f - 0.085f) * (1f - w);
            y = deck + 0.035f * (1f - (1f - w) * (1f - w));
        }
        p[0] = -s * x;
        p[1] = y;
        p[2] = z;
    }

    /** The cabin's skin at k round it (0 the front, a half the back) and h up it: to 0.8 the sides, on over the roof to its middle; so far out from it. */
    private static void cabin(int kind, float k, float h, float out, float[] p) {
        float[] m = DIMS[kind], c = CAB[kind];
        float up = Math.min(1f, h / 0.8f), over = Math.max(0f, (h - 0.8f) / 0.2f), y0 = m[2] - 0.03f, y1 = m[3] - 0.055f;
        float r = (float) Math.sin(up * Math.PI / 2 * 0.96f), back = c[0] + (c[2] - c[0]) * up, front = c[1] + (c[3] - c[1]) * up;
        float wide = m[1] * (0.905f - (kind == VAN ? 0.06f : 0.17f) * up - 0.02f * r) + out, mz = (back + front) * 0.5f, hz = (front - back) * 0.5f + out;
        float a = (float) (k * 2 * Math.PI), ca = bent((float) Math.cos(a), 0.30f), sa = bent((float) Math.sin(a), 0.30f), shut = over > 0f ? (1f - over) * 0.999f : 1f;
        float edge = over > 0f ? (float) Math.sqrt(Math.max(0f, 1f - (1f - over) * (1f - over))) : 0f;
        p[0] = wide * sa * shut;
        p[2] = mz + hz * ca * shut;
        p[1] = over > 0f ? y1 + 0.055f * Math.min(1f, edge * 1.05f) : y0 + (y1 - y0) * up;
    }

    /** A skin in so many patches each way, its faces looking away from a point in it. */
    private static void skin(Mesh o, Skin s, float u0, float u1, int nu, float v0, float v1, int nv, float cx, float cy, float cz) {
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
            // the nose to -z
            o.corner(-p[0], p[1], -p[2], -nx, ny, -nz, p[2], p[1]);
        }
        for (int i = 0; i < nu; i++) for (int j = 0; j < nv; j++) {
            int q = first + i * (nv + 1) + j;
            o.tri(q, q + 1, q + nv + 2);
            o.tri(q, q + nv + 2, q + nv + 1);
        }
    }

    /**
     * The pickup: a long bonnet between round wings, a high cab with no glass in it, for a brum to
     * sit in; behind, an open bed with slatted sides, a bench across it. Nose to -z.
     */
    private static Mesh pickup(int color, boolean fine, boolean duty) {
        Mesh o = new Mesh();
        int n = fine ? 16 : 8;
        float w = 0.90f;
        // the frame underneath, its dark on the road
        o.of(Mesh.PLASTER, 0x0C0C0D, 0.9f, Mesh.DULL);
        o.open = 0.3f;
        o.box(-0.70f, 0.24f, -2.45f, 0.70f, 0.62f, 2.55f);
        o.open = 0.2f;
        o.quad(-w, 0.02f, 2.55f, w, 0.02f, 2.55f, w, 0.02f, -2.5f, -w, 0.02f, -2.5f);
        o.open = 1f;
        o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
        // bonnet, scuttle, the cab up to its windows
        o.stone(0f, 0.84f, -1.86f, 0.62f, 0.34f, 0.80f, 4.2f, 0f, 1, n);
        o.stone(0f, 1.10f, -1.86f, 0.40f, 0.14f, 0.78f, 3.2f, 0f, 1, n);
        o.stone(0f, 0.79f, -0.33f, w, 0.41f, 0.80f, 7f, 0f, 1, n);
        for (int s = -1; s <= 1; s += 2) {
            // the wings, a running board between them
            o.stone(s * 0.74f, 0.62f, -DIMS[PICKUP][4], 0.225f, 0.30f, 0.66f, 2.8f, 0f, 1, n);
            o.stone(s * 0.86f, 0.60f, DIMS[PICKUP][4], 0.13f, 0.28f, 0.62f, 2.8f, 0f, 1, n);
            o.stone(s * 0.86f, 0.42f, -0.20f, 0.13f, 0.045f, 0.96f, 6f, 0f, 1, n);
        }
        // the roof on its posts
        o.of(Mesh.PLASTER, duty ? 0xF3EAD6 : color, 0.24f, Mesh.PAINT);
        o.stone(0f, 2.06f, -0.27f, 0.88f, 0.085f, 0.74f, 5f, 0f, 1, n);
        o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
        for (int s = -1; s <= 1; s += 2) {
            o.pipe(new float[]{s * 0.82f, 1.14f, -1.02f, 0.045f, s * 0.80f, 1.60f, -0.93f, 0.042f, s * 0.77f, 2.03f, -0.84f, 0.045f}, fine ? 8 : 5);
            o.pipe(new float[]{s * 0.82f, 1.14f, 0.40f, 0.06f, s * 0.80f, 1.60f, 0.39f, 0.055f, s * 0.77f, 2.03f, 0.37f, 0.06f}, fine ? 8 : 5);
        }
        o.box(-0.80f, 1.14f, 0.38f, 0.80f, 1.34f, 0.44f);
        // within: the shelf before who drives, the seat's back, the dark of the floor
        o.of(Mesh.PLASTER, 0x17130F, 0.9f, Mesh.DULL);
        o.box(-0.80f, 1.19f, -0.98f, 0.80f, 1.212f, 0.38f);
        o.of(Mesh.PLASTER, 0x6A4426, 0.6f, Mesh.CLOTH);
        o.stone(0f, 1.36f, 0.30f, 0.74f, 0.24f, 0.075f, 4f, 0f, 1, n);
        o.of(Mesh.PLASTER, duty ? 0xF3EAD6 : 0x3A3430, 0.35f, Mesh.PAINT);
        o.stone(0f, 1.22f, -0.86f, 0.78f, 0.075f, 0.15f, 5f, 0f, 1, n);
        // the wheel
        o.of(Mesh.PLASTER, 0x1C1A18, 0.45f, Mesh.PAINT);
        ring(o, SEAT_X, 1.40f, -0.60f, 0.185f, 0.017f, 0.95f, fine ? 22 : 10);
        o.pipe(new float[]{SEAT_X, 1.40f, -0.60f, 0.022f, SEAT_X, 1.20f, -0.85f, 0.022f}, 6);
        o.pipe(new float[]{SEAT_X - 0.18f, 1.40f, -0.60f, 0.011f, SEAT_X + 0.18f, 1.40f, -0.60f, 0.011f}, 5);
        // the bed: a floor of planks, slats at its sides, the bench
        for (int k = 0; k < 6; k++) {
            float x = -0.83f + k * 0.277f;
            o.of(Mesh.WOOD, k % 2 == 0 ? 0x9A7148 : 0x8B6440, 0.8f, Mesh.DULL);
            o.box(x, BED - 0.05f, BED_FROM, x + 0.268f, BED, BED_TO);
        }
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
            o.box(s < 0 ? -0.90f : 0.84f, BED - 0.16f, BED_FROM - 0.04f, s < 0 ? -0.84f : 0.90f, BED + 0.12f, BED_TO + 0.03f);
            for (int k = 0; k < 2; k++) {
                o.of(Mesh.WOOD, k == 0 ? 0xA67C50 : 0x94693F, 0.8f, Mesh.DULL);
                float y = BED + 0.17f + 0.15f * k;
                o.box(s < 0 ? -0.89f : 0.855f, y, BED_FROM - 0.02f, s < 0 ? -0.855f : 0.89f, y + 0.10f, BED_TO);
            }
            o.of(Mesh.PLASTER, 0x3A3430, 0.5f, Mesh.METAL);
            for (int k = 0; k < 4; k++) {
                float z = BED_FROM + 0.05f + k * (BED_TO - BED_FROM - 0.12f) / 3f;
                o.box(s < 0 ? -0.905f : 0.885f, BED, z - 0.025f, s < 0 ? -0.885f : 0.905f, BED + 0.46f, z + 0.025f);
            }
        }
        o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
        o.box(-0.86f, BED - 0.16f, BED_FROM - 0.06f, 0.86f, BED + 0.44f, BED_FROM);
        // its tail let half down, striped on the one that is on duty
        for (int k = 0; k < 8; k++) {
            o.of(Mesh.PLASTER, !duty ? color : k % 2 == 0 ? 0x1E1C1A : 0xF0B428, 0.3f, Mesh.PAINT);
            float x = -0.86f + k * 0.215f;
            o.quad(x, BED - 0.14f, BED_TO + 0.05f, x + 0.215f, BED - 0.14f, BED_TO + 0.05f, x + 0.215f, BED + 0.06f, BED_TO + 0.05f, x, BED + 0.06f, BED_TO + 0.05f);
        }
        o.of(Mesh.PLASTER, color, 0.24f, Mesh.PAINT);
        o.box(-0.86f, BED - 0.14f, BED_TO, 0.86f, BED + 0.06f, BED_TO + 0.045f);
        o.of(Mesh.WOOD, 0xB08555, 0.75f, Mesh.DULL);
        o.box(-0.80f, BED + 0.36f, BED_FROM + 0.02f, 0.80f, BED + 0.42f, BED_FROM + 0.40f);
        for (int s = -1; s <= 1; s += 2) o.box(s * 0.62f - 0.03f, BED, BED_FROM + 0.06f, s * 0.62f + 0.03f, BED + 0.36f, BED_FROM + 0.34f);
        // the face: a grille of bars, lamps on the wings, bumpers
        o.of(Mesh.PLASTER, 0x141414, 0.6f, Mesh.DULL);
        o.stone(0f, 0.86f, -2.60f, 0.40f, 0.26f, 0.07f, 4f, 0f, 1, n);
        o.of(Mesh.PLASTER, 0xC9CED0, 0.2f, Mesh.METAL);
        for (int k = -3; k <= 3; k++) o.box(k * 0.105f - 0.016f, 0.64f, -2.69f, k * 0.105f + 0.016f, 1.08f, -2.655f);
        for (int s = -1; s <= 1; s += 2) {
            o.stone(s * 0.74f, 0.86f, -2.24f, 0.135f, 0.135f, 0.17f, 2f, 0f, 1, fine ? 10 : 6);
            o.stone(0f, 0.46f, s * 2.70f - (s < 0 ? 0.03f : 0f), 0.92f, 0.07f, 0.055f, 5f, 0f, 1, n);
        }
        o.of(Mesh.PLASTER, 0xFFF0CC, 0.2f, Mesh.LAMP);
        for (int s = -1; s <= 1; s += 2) o.stone(s * 0.74f, 0.86f, -2.335f, 0.11f, 0.11f, 0.09f, 2f, 0f, 1, fine ? 10 : 6);
        o.of(Mesh.PLASTER, 0xC01810, 0.2f, Mesh.LAMP).shade(0.6f);
        for (int s = -1; s <= 1; s += 2) o.stone(s * 0.80f, 0.74f, 2.66f, 0.05f, 0.075f, 0.035f, 2.6f, 0f, 1, 6);
        if (duty) {
            // the lamp on the roof; on the shelf, a book lying open, a ribbon in it, a round button by it; in the bed, a box and a small mallet
            o.of(Mesh.PLASTER, 0x3A3430, 0.5f, Mesh.METAL);
            o.stone(0f, 2.15f, -0.27f, 0.12f, 0.03f, 0.12f, 3f, 0f, 1, 9);
            o.of(Mesh.PLASTER, 0xFF9A20, 0.3f, Mesh.LAMP);
            o.stone(0f, 2.23f, -0.27f, 0.085f, 0.085f, 0.085f, 2.4f, 0f, 1, 10);
            for (int s = -1; s <= 1; s += 2) {
                o.of(Mesh.PLASTER, 0x6B1F24, 0.6f, Mesh.CLOTH);
                o.box(s < 0 ? 0.13f : 0.32f, 1.296f, -0.98f, s < 0 ? 0.32f : 0.51f, 1.306f, -0.72f);
                o.of(Mesh.PLASTER, 0xEFE4CB, 0.9f, Mesh.CLOTH);
                o.stone(0.32f + s * 0.087f, 1.312f, -0.85f, 0.084f, 0.017f, 0.117f, 5f, 0f, 1, 10);
            }
            o.of(Mesh.PLASTER, 0xD8902C, 0.8f, Mesh.CLOTH);
            o.box(0.312f, 1.31f, -0.98f, 0.328f, 1.331f, -0.66f);
            o.of(Mesh.PLASTER, 0xC9CED0, 0.25f, Mesh.METAL);
            o.stone(-0.03f, 1.30f, -0.80f, 0.052f, 0.014f, 0.052f, 2.6f, 0f, 1, 10);
            o.of(Mesh.PLASTER, 0xD03020, 0.25f, Mesh.PAINT);
            o.stone(-0.03f, 1.318f, -0.80f, 0.036f, 0.020f, 0.036f, 2.4f, 0f, 1, 10);
            o.of(Mesh.WOOD, 0x9A7148, 0.8f, Mesh.DULL);
            o.box(0.42f, BED, 1.95f, 0.80f, BED + 0.26f, 2.45f);
            o.pipe(new float[]{-0.62f, BED + 0.05f, 1.55f, 0.022f, -0.60f, BED + 0.05f, 2.15f, 0.022f}, 7);
            o.box(-0.72f, BED, 2.12f, -0.48f, BED + 0.17f, 2.46f);
        }
        return o.trim();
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

    /** One of a kind and a colour, near (fine) or far off; without its wheels. */
    static Mesh build(final int kind, int color, boolean fine) {
        if (kind == PICKUP) return pickup(color, fine, color == Cars.DUTY);
        final float[] m = DIMS[kind], c = CAB[kind];
        Mesh o = new Mesh();
        o.of(Mesh.PLASTER, color, 0.22f, Mesh.PAINT);
        int nz = fine ? 30 : 12, nk = fine ? 26 : 12;
        skin(o, new Skin() {
            public void at(float u, float w, float[] p) { body(kind, Math.signum(u) * (1f - (float) Math.pow(1f - Math.abs(u), 1.7)), w, p); }
        }, -1f, 1f, nz, 0f, 1f, nk, 0f, 0.5f, 0f);
        for (int s = -1; s <= 1; s += 2) {
            final int g = s;
            o.of(Mesh.PLASTER, color, 0.22f, Mesh.PAINT);
            skin(o, new Skin() {
                final float[] q = new float[3];
                public void at(float u, float w, float[] p) {
                    body(kind, g, w, q);
                    float k = 1f - u;
                    p[0] = q[0] * k;
                    p[1] = 0.37f + (q[1] - 0.37f) * k;
                    p[2] = q[2] + g * 0.03f * (1f - k * k);
                }
            }, 0f, 1f, 4, 0f, 1f, nk, 0f, 0.55f, 0f);
            o.of(Mesh.PLASTER, 0xC9CED0, 0.25f, Mesh.METAL);
            skin(o, new Skin() {
                public void at(float u, float w, float[] p) {
                    float a = u * 1.25f, co = (float) Math.cos(a), si = (float) Math.sin(a), b = (float) (w * 2 * Math.PI), out = 0.045f * (float) Math.cos(b);
                    p[0] = (m[1] - 0.02f) * bent(si / 0.949f, 0.62f) + out * si;
                    p[1] = 0.41f + 0.07f * (float) Math.sin(b);
                    p[2] = g * (m[0] - 0.13f + 0.16f * bent((co - 0.315f) / 0.685f, 0.55f) + out * co);
                }
            }, -1f, 1f, fine ? 16 : 6, 0f, 1f, fine ? 8 : 4, 0f, 0.41f, s * (m[0] - 0.4f));
        }
        o.of(Mesh.PLASTER, kind == TAXI ? 0xF4F2EC : color, 0.22f, Mesh.PAINT);
        skin(o, new Skin() {
            public void at(float u, float w, float[] p) { cabin(kind, u, w, 0f, p); }
        }, 0f, 1f, fine ? 44 : 20, 0f, 1f, fine ? 12 : 7, 0f, m[2], (c[0] + c[1]) * 0.5f);
        // the panes: the windscreen, the back, two or three a side, a hair out of the cabin
        float[][] panes = kind == VAN ? new float[][]{{-0.115f, 0.115f}, {0.145f, 0.19f}, {-0.19f, -0.145f}} : new float[][]{{-0.115f, 0.115f}, {0.40f, 0.60f}, {0.145f, 0.243f}, {0.257f, 0.355f}, {-0.243f, -0.145f}, {-0.355f, -0.257f}};
        for (int i = 0; i < panes.length; i++) {
            final float[] q = panes[i];
            o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
            skin(o, new Skin() {
                public void at(float u, float w, float[] p) { cabin(kind, u < 0f ? u + 1f : u, w, 0.006f, p); }
            }, q[0], q[1], fine ? 10 : 4, 0.09f, 0.70f, 3, 0f, m[2], (c[0] + c[1]) * 0.5f);
        }
        // the dark underneath, seen through the arches
        o.of(Mesh.PLASTER, 0x0C0C0D, 0.9f, Mesh.DULL);
        o.open = 0.3f;
        o.box(-m[1] * 0.74f, 0.17f, -m[0] * 0.92f, m[1] * 0.74f, 0.70f, m[0] * 0.92f);
        for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) {
            // an arch over each wheel: a dark round on the flank
            float x = s * m[1] * 0.985f, z = -e * m[4], r = m[5] + 0.065f;
            int mid = o.corner(x, m[5], z, s, 0f, 0f, 0f, 0f), last = -1;
            for (int i = 0; i <= 14; i++) {
                double a = -0.25 + (Math.PI + 0.5) * i / 14;
                int k = o.corner(x, m[5] + r * (float) Math.sin(a), z + r * (float) Math.cos(a), s, 0f, 0f, 0f, 0f);
                if (i > 0) o.tri(mid, last, k);
                last = k;
            }
        }
        // its own dark on the road under it
        o.open = 0.2f;
        o.quad(-m[1] * 0.92f, 0.02f, m[0] * 0.95f, m[1] * 0.92f, 0.02f, m[0] * 0.95f, m[1] * 0.92f, 0.02f, -m[0] * 0.95f, -m[1] * 0.92f, 0.02f, -m[0] * 0.95f);
        o.open = 1f;
        float nose = -m[0] + 0.05f, tail = m[0] - 0.05f, y = kind == VAN ? 0.72f : 0.60f;
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, 0xC9CED0, 0.2f, Mesh.METAL);
            o.stone(s * m[1] * 0.64f, y, nose + 0.05f, 0.125f, 0.125f, 0.09f, 2f, 0f, 1, fine ? 9 : 5);
            o.of(Mesh.PLASTER, 0xFFF0CC, 0.2f, Mesh.LAMP);
            o.stone(s * m[1] * 0.64f, y, nose + 0.01f, 0.10f, 0.10f, 0.085f, 2f, 0f, 1, fine ? 9 : 5);
            o.of(Mesh.PLASTER, 0xC01810, 0.2f, Mesh.LAMP).shade(0.6f);
            o.stone(s * m[1] * 0.72f, y + 0.04f, tail + 0.02f, 0.065f, 0.10f, 0.05f, 2.6f, 0f, 1, fine ? 8 : 5);
            if (!fine) continue;
            o.of(Mesh.PLASTER, color, 0.22f, Mesh.PAINT);
            o.stone(s * (m[1] + 0.07f), m[2] + 0.08f, -c[1] + 0.22f, 0.085f, 0.06f, 0.04f, 3f, 0f, 1, 7);
            // the handles, the doors' seams
            o.of(Mesh.PLASTER, 0xC9CED0, 0.2f, Mesh.METAL);
            o.box(s * m[1] * 0.965f - 0.02f, m[2] - 0.17f, 0.10f, s * m[1] * 0.965f + 0.02f, m[2] - 0.145f, 0.26f);
        }
        o.of(Mesh.PLASTER, 0x141414, 0.6f, Mesh.DULL);
        o.box(-m[1] * 0.42f, y - 0.09f, nose - 0.012f, m[1] * 0.42f, y + 0.06f, nose + 0.1f);
        o.of(Mesh.PLASTER, 0xF2F0E6, 0.5f, Mesh.DULL);
        o.box(-0.24f, 0.36f, -m[0] - 0.095f, 0.24f, 0.46f, -m[0] - 0.07f);
        o.box(-0.24f, 0.50f, tail + 0.03f, 0.24f, 0.60f, tail + 0.055f);
        if (kind == TAXI) {
            o.of(Mesh.PLASTER, 0xF2C230, 0.3f, Mesh.LAMP);
            o.box(-0.2f, m[3] - 0.02f, 0.18f, 0.2f, m[3] + 0.13f, 0.34f);
        }
        return o.trim();
    }

    /** A wheel turned out of one line, its middle at 0, its outer side to x (1) or away from it (-1). */
    static Mesh wheel(final float r, final int side) { return wheel(r, side, true); }

    static Mesh wheel(final float r, final int side, boolean fine) {
        Mesh o = new Mesh();
        final float[][] tyre = {{-0.10f, 0.80f}, {-0.095f, 0.97f}, {-0.06f, 1f}, {0.04f, 1f}, {0.078f, 0.965f}, {0.09f, 0.86f}, {0.086f, 0.70f}}, rim = {{0.086f, 0.70f}, {0.072f, 0.66f}, {0.045f, 0.62f}, {0.055f, 0.30f}, {0.068f, 0.16f}, {0.072f, 0f}};
        for (int k = 0; k < 2; k++) {
            final float[][] l = k == 0 ? tyre : rim;
            if (k == 0) o.of(Mesh.PLASTER, 0x1B1B1C, 0.9f, Mesh.DULL); else o.of(Mesh.PLASTER, 0xB9BEC2, 0.3f, Mesh.METAL);
            final int n = l.length - 1;
            skin(o, new Skin() {
                public void at(float u, float w, float[] p) {
                    float q = Math.min(w * n, n - 1e-4f);
                    int i = (int) q;
                    float f = q - i, a = (float) (u * 2 * Math.PI), rr = r * (l[i][1] + (l[i + 1][1] - l[i][1]) * f);
                    p[0] = -side * (l[i][0] + (l[i + 1][0] - l[i][0]) * f);
                    p[1] = rr * (float) Math.cos(a);
                    p[2] = rr * (float) Math.sin(a);
                }
            }, 0f, 1f, fine ? 16 : 9, 0f, 1f, fine ? n : k == 0 ? 3 : 1, side * 0.05f, 0f, 0f);
            if (!fine && k == 1) return o.trim();
        }
        // five holes in the disc, so that it is seen to turn
        o.of(Mesh.PLASTER, 0x202224, 0.8f, Mesh.DULL);
        for (int i = 0; i < 5; i++) {
            float a = 6.28318f * i / 5f;
            o.stone(side * 0.058f, r * 0.45f * M4.cos(a), r * 0.45f * M4.sin(a), 0.012f, r * 0.12f, r * 0.12f, 2f, 0f, 1, 5);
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
