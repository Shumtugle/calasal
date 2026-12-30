package com.shumtugle.calasal;

/**
 * Freedie, built as a mason and a seamstress would: every brick laid by itself, in courses bound
 * one over another, mortar between; shoulders and fists of worn boulders; planks and iron bands;
 * a dress of cloth, in pleats, over its lace, an apron tied behind. The same giant the game knows,
 * piece for piece where each was, each piece hung on its bone of the same skeleton.
 *
 * Laid out round the skeleton's rest pose, arms held out, facing -z, a meter and three quarters tall.
 */
final class Brum extends Figure {
    static final int BRICK = 0xAA5640, BRICK_DARK = 0x8E4A3A, STONE = 0xB9AEA2, STONE_DARK = 0x958B82, FACE = 0xCBBCAF, PLANK = 0x8F6241, YOKE = 0x84624A,
            CAP = 0x99602F, STAKE = 0x74482A, IRON = 0x57504C, DRESS = 0x24222B, WHITE = 0xEDE6DE, LACE = 0xE9E1D6, MORTAR = 0x8F857B, EYES = 0xFF9430;
    static final float SIZE = 1.12f;

    private Mesh m;
    private int seed = 1;

    private final float thin;
    /** Whose it is: Freedie's bricks and dress, or another's: in a belt and a scarf. Green there is one, the oldest; violet are most; some yellow, some black. */
    static final int FREEDIE = 0, GREEN = 1, SLATE = 2, OCHRE = 3, PLUM = 4, MAUVE = 5, ROSE = 6;
    private static final int[][] CLAY = {{BRICK, BRICK_DARK, 0}, {0x4F8A5E, 0x3E6E4C, 0xD8902C}, {0x2F2F37, 0x222229, 0xA83A2C}, {0xCE9A3A, 0xA67A2C, 0x2F5D73}, {0x6F4E8C, 0x553A6E, 0xD0A24A}, {0x54508E, 0x3F3B6E, 0xC8573A}, {0x8D70A8, 0x6E5488, 0x3E6E66}};
    private final int look, brick, dark;
    private final boolean armed;

    /** How finely it is cut: 1, for near by. */
    Brum(Moves moves, float thin) { this(moves, thin, SIZE, FREEDIE); }

    Brum(Moves moves, float thin, float size, int look) { this(moves, thin, size, look, look == FREEDIE); }

    /** With a mallet in its fist, or without. */
    Brum(Moves moves, float thin, float size, int look, boolean armed) {
        super(moves, size);
        this.armed = armed;
        this.thin = thin;
        this.look = look;
        brick = CLAY[look][0];
        dark = CLAY[look][1];
        seed = 1 + look * 911;
        legs();
        if (look == FREEDIE) dress(); else belt();
        body();
        arms();
        head();
        for (Mesh x : on) if (x != null) { x.at = null; x.trim(); }
    }

    private void bone(String name) {
        int b = moves.bone(name);
        if (on[b] == null) {
            on[b] = new Mesh();
            on[b].thin = thin;
        }
        m = on[b];
        m.at = null;
    }

    private static float sq(double a, double k) { return (float) (Math.signum(a) * Math.pow(Math.abs(a), k)); }

    private float chance() { return Noise.hash(seed++ * 17, seed * 31, 5); }

    // ---- masonry ----

    /** A point of a rounded oblong's outline, so far round it (0 to 1), and which way is out there: x, z, nx, nz. */
    private static void round(double u, float hx, float hz, float k, float[] o) {
        double a = 2 * Math.PI * u, c = Math.cos(a), s = Math.sin(a);
        o[0] = hx * sq(c, k);
        o[1] = hz * sq(s, k);
        double nx = sq(c, 2 - k) / hx, nz = sq(s, 2 - k) / hz, l = Math.sqrt(nx * nx + nz * nz) + 1e-9;
        o[2] = (float) (nx / l);
        o[3] = (float) (nz / l);
    }

    /**
     * A block of brickwork about the point m.at puts at the origin: half sizes, so many courses, the
     * top's width to the foot's; each brick bent round the block as it goes, chipped its own way.
     */
    private void masonry(final float hx, final float hy, final float hz, int courses, final float top, int color, float brick) {
        m.of(Mesh.GRANITE, look == SLATE ? 0x565860 : MORTAR, 0.95f, Mesh.DULL);
        m.stone(0f, 0f, 0f, hx * Math.min(1f, top) - 0.010f, hy + 0.006f, hz * Math.min(1f, top) - 0.010f, 5f, 0.03f, seed++, 12);
        final float k = 0.42f, h = 2 * hy / courses;
        // the way round, measured, so that the bricks come out alike
        final int N = 180;
        final float[] along = new float[N + 1];
        float[] a = new float[4], b = new float[4];
        round(0, hx, hz, k, a);
        for (int i = 1; i <= N; i++) {
            round(i / (double) N, hx, hz, k, b);
            along[i] = along[i - 1] + (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
            System.arraycopy(b, 0, a, 0, 4);
        }
        final float all = along[N];
        int n = Math.max(4, Math.round(all / brick));
        for (int c = 0; c < courses; c++) for (int i = 0; i < n; i++) {
            final float y0 = -hy + h * c, len = all / n, from = (i + (c % 2) * 0.5f + 0.06f * (chance() - 0.5f)) * len;
            final float out = 0.008f * (chance() - 0.35f), lean = 0.05f * (chance() - 0.5f), deep = 0.030f, gap = 0.0042f;
            final int s = seed++;
            final float w = top + (1f - top) * (1f - (c + 0.5f) / courses);
            float d = 0.74f + 0.44f * chance(), burnt = chance();
            int col = burnt > 0.88f ? mix(color, look == SLATE ? 0x15151A : 0x4A2A24, 0.55f) : burnt < 0.16f ? look == SLATE ? mix(color, 0x7A8492, 0.30f) : mix(color, 0xD98A5C, 0.38f) : color;
            m.of(Mesh.GRANITE, col, 0.88f, Mesh.DULL).shade(d);
            m.skin(new Mesh.Surf() {
                final float[] o = new float[4];
                public void at(float u, float v, float[] r) {
                    double e = -2 * Math.PI * u, f = Math.PI * (v - 0.5), x = Math.cos(f) * Math.cos(e), y = Math.sin(f), z = Math.cos(f) * Math.sin(e);
                    double g = Math.pow(Math.pow(Math.abs(x), 9) + Math.pow(Math.abs(y), 9) + Math.pow(Math.abs(z), 9), -1.0 / 9);
                    x *= g; y *= g; z *= g;
                    // worn at the corners, a chip off here and there
                    double rim = Math.max(0, Math.abs(x) + Math.abs(y) + Math.abs(z) - 2.2) / 0.8;
                    float chip = Noise.fbm((float) x * 2.1f + s * 3.7f, (float) y * 1.6f, (float) z * 1.6f + s, 3);
                    double t = from + (x * (0.5 * len - gap) * (1 - 0.05 * rim * rim)) + y * lean * h;
                    t = ((t % all) + all) % all;
                    int i0 = (int) (t / all * N);
                    while (i0 > 0 && along[i0] > t) i0--;
                    while (i0 < N - 1 && along[i0 + 1] < t) i0++;
                    round((i0 + (t - along[i0]) / Math.max(1e-6, along[i0 + 1] - along[i0])) / N, hx * w, hz * w, k, o);
                    double r2 = out - deep * 0.5 + z * deep * 0.5 - Math.max(0, z) * (0.011 * rim * (0.4 + 2.2 * Math.max(0, chip)) - 0.003 * chip);
                    r[0] = (float) (o[0] + o[2] * r2);
                    r[1] = (float) (y0 + h * 0.5 + y * (h * 0.5 - gap * 0.8) * (1 - 0.05 * rim * rim));
                    r[2] = (float) (o[1] + o[3] * r2);
                }
            }, 14, 7, len * 2f, h);
        }
    }

    private static int mix(int a, int b, float t) {
        int o = 0;
        for (int s = 0; s <= 16; s += 8) o |= Math.round(((a >> s) & 255) + (((b >> s) & 255) - ((a >> s) & 255)) * t) << s;
        return o;
    }

    private void at(float x, float y, float z) { at(x, y, z, 0f, 0f, 0f); }

    private void at(float x, float y, float z, float yaw, float pitch, float roll) {
        m.at = new float[16];
        M4.place(m.at, x, y, z, yaw, pitch, roll);
    }

    private void rock(int color, float x, float y, float z, float hx, float hy, float hz, float sharp, float bumps, int n) {
        m.of(Mesh.GRANITE, color, 0.86f, Mesh.DULL);
        m.stone(x, y, z, hx, hy, hz, sharp, bumps, seed++ * 7, n);
    }

    /** A plank, its long way along x, y or z (0, 1, 2), its edges worn. */
    private void plank(int color, float x, float y, float z, float hx, float hy, float hz) {
        final float[] h = {hx, hy, hz}, c = {x, y, z};
        final int l = hx >= hy && hx >= hz ? 0 : hy >= hz ? 1 : 2, a = (l + 1) % 3, b = (l + 2) % 3, s = seed++;
        m.of(Mesh.WOOD, color, 0.75f, Mesh.DULL).shade(0.82f + 0.36f * chance());
        for (int end = -1; end <= 1; end++) {
            final int e = end;
            m.layer = e == 0 ? Mesh.WOOD : Mesh.GRANITE;          // the sawn ends show no grain along them
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double t = 2 * Math.PI * w, k = 0.22;
                    float r = e == 0 ? 1f : 1f - u, f = e == 0 ? u * 2f - 1f : e;
                    float bow = 0.05f * Noise.fbm(f * 2.3f + s, 1.7f, s * 0.7f, 2), nick = 1f - 0.05f * Math.max(0f, Noise.fbm(f * 9f + s, (float) Math.cos(t) * 2f, (float) Math.sin(t) * 2f, 2));
                    float shut = Math.abs(f) > 0.97f && e == 0 ? 1f - 0.12f * (Math.abs(f) - 0.97f) / 0.03f : e == 0 ? 1f : 0.88f;
                    p[l] = c[l] + f * h[l];
                    p[a] = c[a] + (sq(Math.cos(t), k) * r * nick * shut + bow) * h[a];
                    p[b] = c[b] + (sq(Math.sin(t), k) * r * nick * shut) * h[b];
                    if (e < 0) { p[b] = 2 * c[b] - p[b]; }
                }
            }, e == 0 ? 14 : 3, 20, h[l] * 2f, (h[a] + h[b]) * 4f);
        }
    }

    /** An iron band round a rounded oblong lying level at y, its rivets. */
    private void band(float y, float hx, float hz, float wide, int rivets) {
        final float X = hx, Z = hz, Y = y, W = wide;
        m.of(Mesh.GRANITE, IRON, 0.5f, Mesh.METAL);
        m.skin(new Mesh.Surf() {
            final float[] o = new float[4];
            public void at(float u, float w, float[] p) {
                round(-u, X, Z, 0.42f, o);
                double t = 2 * Math.PI * w;
                float in = 0.006f * sq(Math.cos(t), 0.5), up = W * sq(Math.sin(t), 0.35);
                p[0] = o[0] + o[2] * in;
                p[1] = Y + up;
                p[2] = o[1] + o[3] * in;
            }
        }, 40, 10, 1f, 0.1f);
        float[] o = new float[4];
        for (int i = 0; i < rivets; i++) {
            round((i + 0.5) / rivets, hx, hz, 0.42f, o);
            m.stone(o[0] + o[2] * 0.007f, y, o[1] + o[3] * 0.007f, 0.006f, 0.006f, 0.006f, 2f, 0f, 1, 6);
        }
    }

    // ---- the parts ----

    private void legs() {
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_l" : "_r";
            bone("foot" + side);
            at(s * 0.1f, 0.066f, -0.035f);
            masonry(0.112f, 0.064f, 0.152f, 2, 0.93f, brick, 0.115f);
            bone("calf" + side);
            rock(STONE, s * 0.095f, 0.165f, 0f, 0.104f, 0.042f, 0.106f, 5f, 0.05f, 18);
            at(s * 0.095f, 0f, 0f);
            band(0.166f, 0.106f, 0.108f, 0.013f, 8);
            at(s * 0.095f, 0.362f, 0f);
            masonry(0.102f, 0.168f, 0.104f, 5, 1.05f, dark, 0.105f);
            bone("thigh" + side);
            rock(STONE_DARK, s * 0.098f, 0.545f, 0f, 0.092f, 0.055f, 0.094f, 3f, 0.05f, 16);
            at(s * 0.1f, 0.74f, 0f);
            masonry(0.098f, 0.17f, 0.100f, 5, 1.02f, dark, 0.102f);
        }
    }

    /** The skirt's cloth at an angle round it (0 the front) and so far down its fall. */
    private static void fall(double a, float w, float y0, float y1, float x0, float z0, float x1, float z1, int pleats, float deep, int s, float[] p) {
        double e = Math.pow(w, 0.82), hx = x0 + (x1 - x0) * e, hz = z0 + (z1 - z0) * e;
        double f = pleats * a + 1.1 * Noise.fbm((float) Math.cos(a) * 1.6f + s, 2.1f, (float) Math.sin(a) * 1.6f, 2);
        double r = 1 + deep * Math.pow(w, 0.7) * (Math.cos(f) + 0.28 * Math.cos(2 * f + 0.7)) + 0.05 * w * Noise.fbm((float) Math.cos(a) * 1.1f, s, (float) Math.sin(a) * 1.1f, 2);
        p[0] = (float) (-Math.sin(a) * hx * r);
        p[1] = (float) (y0 + (y1 - y0) * w - 0.0045 * w * Math.cos(f));
        p[2] = (float) (-Math.cos(a) * hz * r);
    }

    private void tier(final float y0, final float y1, final float x0, final float z0, final float x1, final float z1, final int pleats, final float deep, int color, int down) {
        final int s = seed++;
        m.of(Mesh.PLASTER, color, 0.9f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                // the hem turned in, so the cloth has an edge
                float t = Math.min(1f, w / 0.94f), in = Math.max(0f, (w - 0.94f) / 0.06f);
                fall(-2 * Math.PI * u, t, y0, y1, x0, z0, x1, z1, pleats, deep, s, p);
                p[0] *= 1f - 0.035f * in;
                p[2] *= 1f - 0.035f * in;
                p[1] += 0.006f * in;
            }
        }, pleats * 8, down, 2f, 0.4f);
    }

    /** A piece of cloth laid on the skirt's front: how far round it goes at so far down. */
    private void dress() {
        bone("pelvis");
        // lace over lace, then the black, three deep
        tier(0.80f, 0.655f, 0.27f, 0.205f, 0.366f, 0.300f, 34, 0.026f, LACE, 6);
        tier(0.82f, 0.690f, 0.25f, 0.195f, 0.357f, 0.289f, 30, 0.026f, WHITE, 6);
        tier(0.90f, 0.725f, 0.255f, 0.190f, 0.358f, 0.290f, 22, 0.034f, DRESS, 10);
        tier(0.97f, 0.810f, 0.235f, 0.175f, 0.312f, 0.246f, 20, 0.032f, DRESS, 10);
        tier(1.035f, 0.900f, 0.196f, 0.148f, 0.272f, 0.206f, 18, 0.030f, DRESS, 10);
        // the apron
        final int s = seed++;
        for (int part = 0; part < 2; part++) {
            final boolean ruffle = part == 1;
            m.of(Mesh.PLASTER, ruffle ? LACE : WHITE, 0.92f, Mesh.CLOTH);
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double t = u * 2 - 1, y, x;
                    // a tongue of cloth, wider below, its corners round
                    if (!ruffle) {
                        double d = w, half = 0.62 * (0.62 + 0.38 * Math.pow(d, 0.8)) * Math.pow(1 - Math.pow(Math.max(0, (d - 0.72) / 0.28), 3.2) * 0.42, 1);
                        lay(t * half, 1.03 - 0.262 * d, 0.012 + 0.005 * Math.cos(t * 9 + 1) * d, p);
                    } else {
                        // the lace along its edge: down one side, round, up the other
                        double q = u, e = q < 0.36 ? q / 0.36 : q > 0.64 ? (1 - q) / 0.36 : 1, round = q < 0.36 ? -1 : q > 0.64 ? 1 : (q - 0.5) / 0.14;
                        double half = 0.62 * (0.62 + 0.38 * Math.pow(e, 0.8)) * (e >= 1 ? 0.58 + 0.42 * Math.pow(1 - Math.pow(Math.abs(round), 6), 0.4) * 0 + 0.42 * (Math.abs(round) > 0.9 ? (1 - Math.abs(round)) * 0 : 0) : 1 - Math.pow(Math.max(0, (e - 0.72) / 0.28), 3.2) * 0.42);
                        double a = round * half, h = 1.03 - 0.262 * e, wave = Math.cos(q * 210);
                        double ox = e < 1 ? round * w * 0.075 : round * w * 0.03, oy = e < 1 ? -w * 0.03 * Math.pow(e, 6) : -w * 0.034;
                        lay(a + ox, h + oy, 0.013 + 0.007 * w * wave, p);
                    }
                }
            }, ruffle ? 150 : 28, ruffle ? 3 : 18, 0.6f, 0.4f);
        }
        // its pocket
        m.of(Mesh.PLASTER, 0xE2D9CF, 0.92f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double t = u * 2 - 1, k = w > 0.7 ? 1 - Math.pow((w - 0.7) / 0.3, 2.4) * 0.45 : 1;
                lay(-0.24 + t * 0.15 * k, 0.945 - 0.088 * w, 0.020 + 0.012 * (1 - t * t) * (1 - w * 0.5), p);
            }
        }, 12, 10, 0.2f, 0.2f);
    }

    /** A point on the skirt's front as it stands out over its tiers, so far off it. */
    private static void lay(double a, double y, double off, float[] p) {
        double t = Math.max(0, Math.min(1, (1.035 - y) / 0.31)), e = Math.pow(t, 0.62);
        double hx = 0.202 + 0.162 * e + off, hz = 0.154 + 0.148 * e + off;
        p[0] = (float) (-Math.sin(a) * hx);
        p[1] = (float) y;
        p[2] = (float) (-Math.cos(a) * hz);
    }

    /** The chest's own outline: how wide and deep the brickwork is at a height. */
    private static void chest(double a, double y, double off, float[] p) {
        double t = Math.max(0, Math.min(1, (y - 1.02) / 0.34)), hx = 0.192 + 0.062 * t + off, hz = 0.142 + 0.026 * t + off, k = 0.42;
        p[0] = (float) -(hx * sq(Math.sin(a), k));
        p[1] = (float) y;
        p[2] = (float) -(hz * sq(Math.cos(a), k));
    }

    /** A strip of cloth down the back, straight from one place to another, so wide, lying on the brick. */
    private void strap(final float x0, final float y0, final float x1, final float y1, final float wide, final float off, int color) {
        m.of(Mesh.PLASTER, color, 0.92f, Mesh.CLOTH);
        final double l = Math.hypot(x1 - x0, y1 - y0);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double k = (u - 0.5) * wide, x = x0 + (x1 - x0) * w + k * (y1 - y0) / l, y = y0 + (y1 - y0) * w - k * (x1 - x0) / l;
                double t = Math.max(0, Math.min(1, (y - 1.02) / 0.34)), over = Math.max(0, (y - 1.335) / 0.05);
                p[0] = (float) x;
                p[1] = (float) y;
                // out over the yoke's planks, then in over the shoulder
                p[2] = (float) (0.146 + 0.030 * t + off + 0.024 * Math.min(1, over) + 0.003 * Math.sin(Math.PI * u) + 0.0012 * Math.cos(w * 23 + u * 5));
            }
        }, 5, 30, 0.1f, 0.5f);
    }

    private void body() {
        // the waist, the sash round it, its bow behind
        bone("spine_01");
        at(0f, 1.075f, 0.004f);
        masonry(0.190f, 0.064f, 0.142f, 2, 1.04f, brick, 0.118f);
        m.at = null;
        if (look == FREEDIE) sash();
        trunk();
    }

    private void sash() {
        m.of(Mesh.PLASTER, WHITE, 0.92f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double a = 2 * Math.PI * u, t = w * 2 - 1, r = 0.012 * (1 - t * t) + 0.003 * Math.cos(9 * t + 3 * Math.sin(a * 3));
                chest(a, 1.022 - t * 0.026, 0.008 + r, p);
            }
        }, 60, 10, 1.2f, 0.1f);
        for (int s = -1; s <= 1; s += 2) {
            final int g = s;
            m.of(Mesh.PLASTER, WHITE, 0.92f, Mesh.CLOTH);
            // a loop of it, pinched at the knot
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double a = -2 * Math.PI * u * g, t = w, fat = Math.pow(Math.sin(Math.PI * Math.min(1, 0.06 + 0.94 * t)), 0.55) * (0.35 + 0.65 * t);
                    double fold = 1 + 0.10 * Math.cos(5 * a) * (1 - t);
                    p[0] = (float) (g * (0.012 + 0.128 * t));
                    p[1] = (float) (1.030 + 0.030 * t + 0.052 * fat * Math.sin(a) * fold);
                    p[2] = (float) (0.176 + 0.020 * fat * Math.cos(a) + 0.018 * t * t);
                }
            }, 24, 14, 0.3f, 0.2f);
            // and an end of it hanging
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double t = (u * 2 - 1) * g, d = w;
                    p[0] = (float) (g * (0.018 + 0.052 * d) + t * (0.014 + 0.018 * d));
                    p[1] = (float) (1.022 - 0.205 * d + (d > 0.96 ? 0.02 * Math.abs(t) : 0));
                    p[2] = (float) (0.180 + 0.075 * Math.pow(d, 0.7) + 0.007 * Math.cos(t * 3 + d * 7));
                }
            }, 8, 14, 0.1f, 0.3f);
        }
        m.of(Mesh.PLASTER, WHITE, 0.92f, Mesh.CLOTH);
        m.stone(0f, 1.03f, 0.186f, 0.022f, 0.024f, 0.018f, 2.6f, 0.06f, 3, 10);
    }

    private void trunk() {
        bone("spine_02");
        at(0f, 1.20f, 0.004f);
        masonry(0.212f, 0.078f, 0.152f, 2, 1.06f, brick, 0.124f);
        bone("spine_03");
        at(0f, 1.375f, 0.004f);
        masonry(0.250f, 0.105f, 0.167f, 3, 0.98f, brick, 0.128f);
        at(0f, 1.508f, 0.004f);
        masonry(0.196f, 0.032f, 0.130f, 1, 0.80f, brick, 0.12f);
        m.at = null;
        rock(STONE, 0f, 1.545f, -0.004f, 0.088f, 0.030f, 0.076f, 3f, 0.06f, 16);
        m.at = null;
        // the yoke of planks, before and behind, bolted through
        for (int k = 0; k < 3; k++) for (int f = -1; f <= 1; f += 2) {
            float y = 1.372f + k * 0.047f;
            plank(k == 1 ? mix(YOKE, 0x40302A, 0.25f) : YOKE, 0.006f * (chance() - 0.5f), y, f * 0.186f, 0.258f + 0.01f * (chance() - 0.5f), 0.0215f, 0.012f);
            m.of(Mesh.GRANITE, IRON, 0.45f, Mesh.METAL);
            for (int e = -1; e <= 1; e += 2) m.stone(e * 0.226f, y, f * 0.200f, 0.0095f, 0.0095f, 0.006f, 2.2f, 0f, 1, 8);
        }
        if (look == FREEDIE) bib(); else scarf();
        stakes();
    }

    /** What the others wear instead: bricks down to the hips, a leather belt with a buckle, a mason's apron before. */
    private void belt() {
        bone("pelvis");
        at(0f, 0.945f, 0.004f);
        masonry(0.186f, 0.066f, 0.140f, 2, 1.0f, dark, 0.118f);
        at(0f, 0f, 0.004f);
        m.of(Mesh.PLASTER, 0x5A3A22, 0.6f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            final float[] o = new float[4];
            public void at(float u, float w, float[] p) {
                round(-u, 0.196f, 0.150f, 0.42f, o);
                double t = 2 * Math.PI * w;
                p[0] = o[0] + o[2] * 0.008f * sq(Math.cos(t), 0.5);
                p[1] = 1.012f + 0.022f * sq(Math.sin(t), 0.35);
                p[2] = o[1] + o[3] * 0.008f * sq(Math.cos(t), 0.5);
            }
        }, 40, 8, 1f, 0.1f);
        m.of(Mesh.GRANITE, 0xC8A050, 0.35f, Mesh.METAL);
        m.stone(0f, 1.012f, -0.164f, 0.030f, 0.024f, 0.006f, 4f, 0f, 1, 10);
        m.of(Mesh.PLASTER, 0x7A5231, 0.75f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double t = u * 2 - 1;
                p[0] = (float) (-t * (0.125 + 0.02 * w));
                p[1] = (float) (1.000 - 0.215 * w);
                p[2] = (float) (-0.158 - 0.030 * w - 0.004 * Math.cos(t * 7) * w);
            }
        }, 14, 10, 0.3f, 0.3f);
        m.at = null;
    }

    /** A scarf round the neck, its end over the chest. */
    private void scarf() {
        m.of(Mesh.PLASTER, CLAY[look][2], 0.92f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double a = 2 * Math.PI * u, t = 2 * Math.PI * w, r = 0.030 + 0.005 * Math.cos(a * 7 + 2 * w);
                p[0] = (float) (-Math.sin(a) * (0.120 + r * Math.cos(t)));
                p[1] = (float) (1.556 - 0.018 * Math.cos(a) + r * 0.85 * Math.sin(t));
                p[2] = (float) (-Math.cos(a) * (0.108 + r * Math.cos(t)) - 0.006);
            }
        }, 30, 10, 0.6f, 0.2f);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double t = u * 2 - 1;
                p[0] = (float) (0.055 - t * (0.030 + 0.012 * w) + 0.03 * w);
                p[1] = (float) (1.545 - 0.20 * w);
                p[2] = (float) (-0.140 - 0.066 * Math.min(1, w * 1.7) - 0.004 * Math.cos(t * 5 + 3 * w));
            }
        }, 8, 14, 0.1f, 0.3f);
    }

    private void bib() {
        // the straps crossing behind
        for (int s = -1; s <= 1; s += 2) strap(s * 0.135f, 1.045f, -s * 0.150f, 1.515f, 0.040f, 0.010f + s * 0.0025f, WHITE);
        // the bib, its buttons, its lace, the bow at the collar
        m.of(Mesh.PLASTER, WHITE, 0.92f, Mesh.CLOTH);
        m.skin(new Mesh.Surf() {
            public void at(float u, float w, float[] p) {
                double t = u * 2 - 1;
                p[0] = (float) (-t * (0.112 + 0.018 * (1 - w)));
                p[1] = (float) (1.418 - 0.215 * w);
                p[2] = (float) (-0.204 + 0.012 * Math.pow(w, 2) * 2 - 0.004 * (1 - t * t) + 0.0025 * Math.cos(t * 11 + 2) * w);
            }
        }, 20, 14, 0.4f, 0.4f);
        for (int s = -1; s <= 1; s += 2) {
            final int g = s;
            m.of(Mesh.PLASTER, LACE, 0.92f, Mesh.CLOTH);
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double t = g > 0 ? 1 - u : u;
                    p[0] = (float) (-g * (0.108 + 0.018 * (1 - w) + 0.036 * t));
                    p[1] = (float) (1.426 - 0.215 * w);
                    p[2] = (float) (-0.206 + 0.024 * w * w - 0.009 * t * Math.cos(w * 62) - 0.006 * t);
                }
            }, 4, 70, 0.1f, 0.5f);
        }
        m.of(Mesh.PLASTER, DRESS, 0.35f, Mesh.PAINT);
        for (int b = 0; b < 3; b++) m.stone(0f, 1.352f - b * 0.05f, -0.211f + 0.004f * b, 0.0115f, 0.0115f, 0.005f, 2.4f, 0f, 1, 10);
        m.of(Mesh.PLASTER, DRESS, 0.9f, Mesh.CLOTH);
        m.stone(0f, 1.440f, -0.217f, 0.016f, 0.017f, 0.012f, 2.6f, 0.05f, 4, 10);
        for (int s = -1; s <= 1; s += 2) {
            final int g = s;
            m.skin(new Mesh.Surf() {
                public void at(float u, float w, float[] p) {
                    double a = 2 * Math.PI * u * g, t = w, fat = Math.pow(Math.sin(Math.PI * Math.min(1, 0.08 + 0.92 * t)), 0.5) * (0.4 + 0.6 * t);
                    p[0] = (float) (g * (0.008 + 0.082 * t));
                    p[1] = (float) (1.440 + 0.008 * t + 0.032 * fat * Math.sin(a) * (1 + 0.1 * Math.cos(5 * a)));
                    p[2] = (float) (-0.216 - 0.012 * fat * Math.cos(a));
                }
            }, 20, 10, 0.2f, 0.1f);
        }
    }

    private void stakes() {
        // two stakes up behind the head
        for (int s = -1; s <= 1; s += 2) {
            at(s * 0.112f, 1.60f, 0.075f, 0f, 0f, s * 0.26f);
            plank(STAKE, 0f, 0f, 0f, 0.0125f, 0.105f, 0.0125f);
        }
        m.at = null;
    }

    private void arms() {
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_l" : "_r";
            bone("clavicle" + side);
            rock(STONE, s * 0.302f, 1.505f, 0.005f, 0.132f, 0.112f, 0.137f, 5.5f, 0.085f, 30);
            at(s * 0.30f, 0f, 0.005f);
            band(1.400f, 0.131f, 0.136f, 0.013f, 10);
            at(s * 0.262f, 1.642f, 0.030f, 0f, 0f, -s * 0.05f);
            masonry(0.090f, 0.032f, 0.084f, 1, 0.97f, brick, 0.13f);
            bone("upperarm" + side);
            rock(STONE_DARK, s * 0.335f, 1.44f, 0.065f, 0.125f, 0.064f, 0.064f, 3.2f, 0.06f, 18);
            for (int k = 0; k < 6; k++) {
                double a = Math.PI * (k + 0.5) / 3;
                m.at = new float[16];
                M4.place(m.at, s * 0.345f, 1.44f + 0.072f * (float) Math.sin(a), 0.065f + 0.072f * (float) Math.cos(a), 0f, 0f, 0f);
                float[] turned = new float[16], put = new float[16];
                M4.place(turned, 0f, 0f, 0f, 0f, (float) (-a), 0f);
                M4.mul(put, m.at, turned);
                m.at = put;
                plank(k % 2 == 0 ? PLANK : YOKE, 0f, 0f, 0f, 0.128f, 0.027f, 0.0095f);
            }
            float[] lie = new float[16];
            // brickwork laid along the arm: its own up is the arm's way out
            bone("lowerarm" + side);
            along(lie, s, s * 0.6f, 1.44f, 0.066f);
            m.at = lie;
            masonry(0.112f, 0.132f, 0.112f, 4, 1.04f, brick, 0.112f);
            float[] cuff = new float[16];
            along(cuff, s, s * 0.738f, 1.44f, 0.066f);
            m.at = cuff;
            band(0f, 0.116f, 0.116f, 0.015f, 8);
            band(-0.262f, 0.108f, 0.108f, 0.010f, 0);
            m.at = null;
            bone("hand" + side);
            rock(STONE_DARK, s * 0.822f, 1.44f, 0.072f, 0.080f, 0.092f, 0.082f, 3.6f, 0.07f, 22);
            for (int k = 0; k < 3; k++) {
                float y = 1.383f + k * 0.057f, far = k == 1 ? 0f : 0.006f;
                rock(STONE, s * (0.888f - far), y, 0.050f, 0.036f, 0.0285f, 0.054f, 3.6f, 0.07f, 12);
                rock(STONE, s * (0.862f - far), y, -0.014f, 0.040f, 0.0270f, 0.026f, 3.2f, 0.07f, 12);
            }
            rock(STONE, s * 0.800f, 1.462f, -0.030f, 0.060f, 0.026f, 0.028f, 2.8f, 0.06f, 14);
        }
        mallet();
    }

    /** A frame lying along the arm: up is out along it. */
    private static void along(float[] o, int s, float x, float y, float z) {
        java.util.Arrays.fill(o, 0f);
        o[1] = -s;                                            // its x: down or up
        o[4] = s;                                             // its up: out along the arm
        o[10] = 1f;
        o[12] = x;
        o[13] = y;
        o[14] = z;
        o[15] = 1f;
    }

    /** The mallet in the left fist: four baulks bound with two hoops, on an ash handle. */
    private void mallet() {
        fist = moves.bone("hand_l");
        hip = moves.bone("pelvis");
        if (!armed) return;
        // on no bone of the hand: it can be hung at the hip as well (see set)
        bone("root");
        float[] o = new float[16];
        java.util.Arrays.fill(o, 0f);
        o[0] = -1f; o[5] = 1f; o[10] = -1f; o[12] = -0.80f; o[13] = 1.44f; o[14] = 0.02f; o[15] = 1f;
        m.at = o;
        m.of(Mesh.WOOD, 0xB98A54, 0.7f, Mesh.DULL);
        m.pipe(new float[]{-0.172f, 0f, 0f, 0.0f, -0.17f, 0f, 0f, 0.030f, -0.10f, 0f, 0f, 0.031f, 0.02f, 0f, 0f, 0.026f, 0.2f, 0f, 0f, 0.027f, 0.40f, 0f, 0f, 0.030f}, 14);
        for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2)
            plank(look != FREEDIE ? b > 0 ? 0xB8402E : 0xA83A2C : b > 0 ? 0xCFA068 : 0xC29156, 0.43f + a * 0.056f, b * 0.052f, 0.004f * a, 0.055f, 0.051f, 0.215f);
        for (int e = -1; e <= 1; e += 2) {
            float[] h = new float[16], t = new float[16];
            M4.place(t, 0.43f, 0f, e * 0.128f, 0f, (float) Math.PI / 2, 0f);
            M4.mul(h, o, t);
            m.at = h;
            band(0f, 0.113f, 0.105f, 0.022f, 10);
        }
        m.at = null;
        // at the hip its head is down, by the knee
        float[] t = new float[16], back = new float[16];
        t[1] = -1f; t[4] = 1f; t[10] = 1f; t[12] = 0.43f; t[13] = 1.02f; t[14] = 0.03f; t[15] = 1f;
        M4.invert(back, o);
        M4.mul(atHip, t, back);
    }

    private int fist, hip;
    private final float[] atHip = new float[16], hangs = new float[16];
    private float hung;

    /** The mallet hung at the hip, both hands free; or in the fist again. */
    void hung(boolean on, float dt) { hung += ((on ? 1f : 0f) - hung) * Math.min(1f, dt * 14f); }

    @Override
    void set(float x, float y, float z, float yaw) {
        super.set(x, y, z, yaw);
        M4.mul(hangs, put[hip], atHip);
        for (int i = 0; i < 16; i++) put[0][i] = put[fist][i] + (hangs[i] - put[fist][i]) * hung;
    }

    private void head() {
        bone("Head");
        at(0f, 1.602f, -0.040f);
        masonry(0.088f, 0.036f, 0.082f, 1, 1.0f, brick, 0.088f);
        m.at = null;
        // a stone face: the cheeks, the brow over the eyes' hollows
        rock(FACE, 0f, 1.664f, -0.032f, 0.084f, 0.036f, 0.080f, 4.5f, 0.05f, 24);
        rock(FACE, 0f, 1.703f, -0.044f, 0.089f, 0.0145f, 0.082f, 5f, 0.05f, 20);
        rock(FACE, 0f, 1.668f, -0.110f, 0.013f, 0.021f, 0.013f, 2.6f, 0.08f, 12);
        for (int s = -1; s <= 1; s += 2) {
            m.of(Mesh.GRANITE, 0x1A1412, 0.95f, Mesh.DULL);
            m.stone(s * 0.039f, 1.681f, -0.107f, 0.025f, 0.0115f, 0.008f, 3f, 0f, 1, 12);
            m.of(Mesh.GRANITE, EYES, 0.9f, EMBER);
            m.stone(s * 0.038f, 1.680f, -0.1135f, 0.0165f, 0.0072f, 0.005f, 2.4f, 0.08f, 5 + s, 12);
        }
        // the cap: three boards and a slab to keep them down
        for (int k = -1; k <= 1; k++) plank(CAP, k * 0.069f, 1.730f, -0.036f + 0.004f * k, 0.0335f, 0.0125f, 0.106f);
        plank(mix(CAP, 0x40302A, 0.3f), 0f, 1.7475f, 0.030f, 0.100f, 0.0075f, 0.017f);
        rock(STONE, 0f, 1.761f, -0.040f, 0.078f, 0.0135f, 0.070f, 4f, 0.09f, 18);
    }

    /** The board on a brow, as it lies in the figure at rest: a slip of dark stuff, bright lines on it; alight, or gone out. By itself, about its own middle. */
    static Mesh board(boolean hot, boolean alone) {
        Mesh o = new Mesh();
        float x = 0f, y = alone ? 0f : 1.722f, z = alone ? 0f : -0.134f, k = alone ? SIZE : 1f;
        o.of(Mesh.PLASTER, hot ? 0x5A2414 : 0x23312C, 0.5f, Mesh.PAINT);
        o.box(x - 0.088f * k, y - 0.030f * k, z - 0.009f * k, x + 0.088f * k, y + 0.030f * k, z + 0.009f * k);
        if (hot) o.of(Mesh.GRANITE, 0xFF7A20, 0.9f, EMBER); else o.of(Mesh.PLASTER, 0xB08A48, 0.35f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) {
            float f = z + s * 0.0098f * k;
            for (int i = 0; i < 4; i++) { float q = y + (-0.019f + 0.0125f * i) * k; o.box(x + (-0.076f + 0.012f * i) * k, q, f - 0.0012f, x + (0.03f - 0.01f * i) * k, q + 0.0045f * k, f + 0.0012f); }
            o.box(x + 0.040f * k, y - 0.016f * k, f - 0.002f, x + 0.072f * k, y + 0.016f * k, f + 0.002f);
        }
        return o.trim();
    }

    /** One at a pickup's wheel as it is made out from afar: a dozen blocks. */
    static Mesh far(int look) {
        Mesh o = new Mesh();
        float x = Carriage.SEAT_X, y = Carriage.SEAT_Y, z = Carriage.SEAT_Z;
        o.of(Mesh.GRANITE, CLAY[look][0], 0.88f, Mesh.DULL);
        o.box(x - 0.20f, y - 0.06f, z - 0.15f, x + 0.20f, y + 0.30f, z + 0.15f);
        o.box(x - 0.25f, y + 0.28f, z - 0.17f, x + 0.25f, y + 0.56f, z + 0.17f);
        o.box(x - 0.08f, y + 0.62f, z - 0.12f, x + 0.08f, y + 0.70f, z + 0.05f);
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.GRANITE, STONE, 0.88f, Mesh.DULL);
            o.box(x + s * 0.31f - 0.12f, y + 0.42f, z - 0.13f, x + s * 0.31f + 0.12f, y + 0.66f, z + 0.13f);
            o.of(Mesh.GRANITE, CLAY[look][1], 0.88f, Mesh.DULL);
            o.pipe(new float[]{x + s * 0.34f, y + 0.46f, z - 0.04f, 0.09f, x + s * 0.36f, y + 0.22f, z - 0.16f, 0.10f, x + s * 0.17f, y + 0.26f, z - 0.44f, 0.09f}, 5);
        }
        o.of(Mesh.GRANITE, FACE, 0.88f, Mesh.DULL);
        o.box(x - 0.085f, y + 0.68f, z - 0.12f, x + 0.085f, y + 0.79f, z + 0.05f);
        o.of(Mesh.WOOD, CAP, 0.8f, Mesh.DULL);
        o.box(x - 0.10f, y + 0.79f, z - 0.15f, x + 0.10f, y + 0.84f, z + 0.07f);
        return o.trim();
    }

    /** All of it as it sits or stands now, one piece. */
    Mesh whole() {
        java.util.ArrayList<Mesh> l = new java.util.ArrayList<Mesh>();
        for (int i = 0; i < on.length; i++) if (on[i] != null) l.add(on[i].put(put[i]));
        return Mesh.join(l.toArray(new Mesh[0]));
    }

    static final int EMBER = 8;
}
