package com.shumtugle.calasal;

import java.util.Random;

/**
 * The cape east of the town, and the road round it: out along the shore, up over the cliffs with the sea on its
 * right hand all the way, down the other side past the pines to a small bay, and a round place to turn in.
 * No one lives here and nothing is asked; it is there to be driven along. The land is reckoned once, on a net
 * of two meters; the road lies on it at a height of its own, cut into the slope or banked up out of it.
 */
final class Cape {
    /** Where it begins, where it ends; to the north, as far as the country's own nets. */
    static final float SEAM = Land.CAPE, FAR = -825f, SOUTH = -344.5f, NORTH = 199.5f, INNER = -475f, COAST = 47.5f;
    /** Half the road; its shoulder's edge; how far from it one may stray; the round place: its middle, how wide, the green in it. */
    static final float HALF = 4.0f, EDGE = 6.6f, STRAY = 84f, END_X = -700f, END_Z = 118f, ROUND = 14.5f, GREEN = 5.2f;
    private static final float[] SHORE = {-200f, -51f, -262f, -51f, -300f, -51f, -330f, -62f, -353f, -90f, -371f, -128f, -392f, -170f, -422f, -214f, -468f, -254f, -522f, -275f, -575f, -274f, -624f, -254f, -662f, -214f, -678f, -168f, -678f, -122f,
            -660f, -78f, -640f, -36f, -632f, 6f, -643f, 38f, -676f, 62f, -716f, 72f, -760f, 66f, -796f, 32f, -826f, -20f, -860f, -50f, -930f, -51f};
    private static final float STEP = 2f;
    private static final int NX = 257, NZ = 272, ROW = NX + 1;
    /** The land's height at each knot of the net; how far each is from the road's middle; from the water's edge, inland. */
    private static final float[] Y = new float[ROW * (NZ + 1)], ASIDE = new float[ROW * (NZ + 1)], IN = new float[ROW * (NZ + 1)];
    /** The road's own height, every meter of it. */
    private static final float[] HIGH;

    static {
        float[] shore = Ways.through(SHORE);
        int n = shore.length / 20;
        float[] sx = new float[n + 3], sz = new float[n + 3];
        for (int i = 0; i < n; i++) { sx[i] = shore[i * 20]; sz[i] = shore[i * 20 + 1]; }
        // closed far inland, so that there is an inside
        sx[n] = -930f; sz[n] = -51f;
        sx[n + 1] = -930f; sz[n + 1] = 400f;
        sx[n + 2] = -200f; sz[n + 2] = 400f;
        float[] raw = new float[Y.length];
        for (int j = 0; j <= NZ; j++) for (int i = 0; i <= NX; i++) {
            float x = FAR + i * STEP, z = SOUTH + j * STEP, best = 1e9f;
            int o = j * ROW + i;
            boolean in = false;
            for (int k = 0, m = n + 3; k < m; k++) {
                int l = (k + 1) % m;
                float ax = sx[k], az = sz[k], dx = sx[l] - ax, dz = sz[l] - az;
                if (az > z != sz[l] > z && x < ax + dx * (z - az) / dz) in = !in;
                if (k >= n) continue;
                float ex = x - ax, ez = z - az, t = Math.max(0f, Math.min(1f, (ex * dx + ez * dz) / (dx * dx + dz * dz + 1e-6f)));
                ex -= dx * t;
                ez -= dz * t;
                best = Math.min(best, ex * ex + ez * ez);
            }
            IN[o] = (float) Math.sqrt(best) * (in ? 1f : -1f);
            raw[o] = wild(x, z, IN[o]);
        }
        // the road takes the land's height as it goes, evened out: no steeper than it must be
        int len = (int) Ways.length(Ways.CAPE) + 2;
        float[] h = new float[len], p = new float[4];
        for (int s = 0; s < len; s++) {
            Ways.at(Ways.CAPE, Math.min(s, Ways.length(Ways.CAPE)), p);
            h[s] = s < 24 ? Land.STREET : s > len - 40 ? 5.2f : Math.max(4.8f, net(raw, p[0], p[1]));
        }
        for (int turn = 0; turn < 40; turn++) {
            float[] was = h.clone();
            for (int s = 1; s < len - 1; s++) h[s] = s < 18 ? Land.STREET : s > len - 16 ? 5.2f : (was[Math.max(0, s - 7)] + was[s] + was[Math.min(len - 1, s + 7)]) / 3f;
        }
        for (int turn = 0; turn < 24; turn++) for (int s = 2; s < len - 2; s++) h[s] = (h[s - 1] + 2f * h[s] + h[s + 1]) * 0.25f;
        HIGH = h;
        BIG = new byte[Y.length];
        float[] along = new float[1];
        for (int j = 0; j <= NZ; j++) for (int i = 0; i <= NX; i++) {
            float x = FAR + i * STEP, z = SOUTH + j * STEP;
            int o = j * ROW + i;
            float a = Ways.from(Ways.CAPE, x, z, along), e = Math.max(0f, (float) Math.hypot(x - END_X, z - END_Z) - ROUND + HALF);
            if (e < a) { a = e; along[0] = Ways.length(Ways.CAPE); }
            ASIDE[o] = a;
            float road = high(along[0]);
            Y[o] = Noise.mix(road - 0.05f, raw[o], Noise.step(EDGE - 0.6f, EDGE + 9f + 0.9f * Math.abs(raw[o] - road), a));
        }
        even();
    }

    /** How large the piece is that a corner of the net begins, in steps: 1 by the road, 2, 4 farther off; 0, it lies in a larger one. */
    private static final byte[] BIG;

    /** Away from the road the net is wider: the knots between are laid level with those that stay, for the eye and the foot alike. */
    private static void even() {
        java.util.Arrays.fill(BIG, (byte) 1);
        for (int b = 4; b > 1; b /= 2) for (int j = 8; j + b <= NZ - 8; j += b) for (int i = 8; i + b <= NX - 8; i += b) {
            float x0 = FAR + i * STEP, z1 = SOUTH + (j + b) * STEP, near = 1e9f, low = 1e9f;
            boolean whole = true;
            for (int q = 0; q <= b; q++) for (int k = 0; k <= b; k++) {
                int o = (j + q) * ROW + i + k;
                near = Math.min(near, ASIDE[o]);
                low = Math.min(low, Y[o]);
                if (BIG[o] != 1 && q < b && k < b) whole = false;
                if (!Land.cape(FAR + (i + k) * STEP, SOUTH + (j + q) * STEP)) whole = false;
            }
            // whole, clear of the seams, not where the waves come up
            if (!whole || near < (b == 4 ? 46f : 21f) || low < (b == 4 ? 3f : 1f) || Math.abs(x0 - INNER) < 12f && z1 > COAST - 12f || x0 > INNER - 12f && z1 > COAST - 6f) continue;
            for (int q = 0; q < b; q++) for (int k = 0; k < b; k++) BIG[(j + q) * ROW + i + k] = 0;
            BIG[j * ROW + i] = (byte) b;
        }
        // the largest last: what they share with smaller ones goes by them
        for (int b = 2; b <= 4; b *= 2) for (int j = 0; j < NZ; j++) for (int i = 0; i < NX; i++) {
            int o = j * ROW + i;
            if (BIG[o] != b) continue;
            float p = Y[o], q = Y[o + b], r = Y[o + b * ROW], s = Y[o + b * ROW + b];
            for (int v = 0; v <= b; v++) for (int u = 0; u <= b; u++) {
                float f = u / (float) b, g = v / (float) b;
                Y[o + v * ROW + u] = (p * (1f - f) + q * f) * (1f - g) + (r * (1f - f) + s * f) * g;
            }
        }
    }

    private Cape() { }

    /** The road's height so far along it. */
    static float high(float s) {
        s = Math.max(0f, Math.min(HIGH.length - 1.001f, s));
        int i = (int) s;
        return HIGH[i] + (HIGH[i + 1] - HIGH[i]) * (s - i);
    }

    private static float net(float[] f, float x, float z) {
        float u = Math.max(0f, Math.min(NX - 0.001f, (x - FAR) / STEP)), v = Math.max(0f, Math.min(NZ - 0.001f, (z - SOUTH) / STEP));
        int i = (int) u, j = (int) v, o = j * ROW + i;
        u -= i;
        v -= j;
        return (f[o] * (1f - u) + f[o + 1] * u) * (1f - v) + (f[o + ROW] * (1f - u) + f[o + ROW + 1] * u) * v;
    }

    /** The land's height. */
    static float y(float x, float z) {
        if (net(ASIDE, x, z) < EDGE + 1.5f) {
            float[] s = new float[1];
            float a = Ways.from(Ways.CAPE, x, z, s), e = (float) Math.hypot(x - END_X, z - END_Z);
            if (e < ROUND) return e < GREEN ? 5.38f : 5.2f;
            if (a < EDGE - 0.6f) return high(s[0]);
        }
        return net(Y, x, z);
    }

    /** How far from the road's middle; how far from the water, inland. */
    static float aside(float x, float z) { return net(ASIDE, x, z); }

    static float inland(float x, float z) { return net(IN, x, z); }

    /** How far inside of what one may walk on. */
    static float open(float x, float z) {
        float o = STRAY - aside(x, z);
        return Math.min(o, x > INNER ? COAST - 0.5f - z : NORTH - 14f - z);
    }

    /** How near the cliffs are the cape's own: 1 at its end, 0 where there is a beach. */
    private static float cliff(float x, float z) { return 1f - Noise.step(70f, 175f, (float) Math.hypot(x + 552f, (z + 255f) * 0.9f)); }

    private static float dome(float x, float z, float cx, float cz, float rx, float rz) {
        x = (x - cx) / rx;
        z = (z - cz) / rz;
        return (float) Math.exp(-x * x - z * z);
    }

    /** The land before there was a road, so far in from the water. */
    private static float wild(float x, float z, float in) {
        float old = z > Land.PARAPET ? Land.WALK - 0.1f : Land.beach(x, z), seam = Noise.step(SEAM, SEAM - 22f, x);
        if (seam <= 0f) return old;
        float h = 5.4f + 31f * dome(x, z, -516f, -92f, 78f, 84f) + 15f * dome(x, z, -548f, -205f, 100f, 76f);
        h += 2.4f * Noise.fbm(x / 36f, 9.1f, z / 36f, 3) + 0.5f * Noise.fbm(x / 8f, 3.3f, z / 8f, 3);
        // to the north it is the country's own; round the bay it is level: something will stand there
        float w = Noise.step(-8f, COAST, z) * (1f - Noise.step(-INNER, -INNER + 36f, -x));
        if (x < INNER) {
            float bay = Math.min((float) Math.hypot(x + 690f, z - 128f), (float) Math.hypot(x + 622f, z - 66f));
            w = Math.max(w, Noise.step(20f, 150f, z) * Noise.step(40f, 130f, bay));
            w = Math.max(w, Math.max(Noise.step(NORTH - 40f, NORTH - 2f, z), Noise.step(FAR + 34f, FAR + 2f, x)));
        }
        if (w > 0f) h = Noise.mix(h, z < COAST && x < INNER ? Place.shore(x, z) : Place.country(x, Math.max(z, COAST)), w);
        float c = cliff(x, z), y;
        if (in > 0f) {
            float up = Math.min(in, 60f), low = 0.045f * up + 0.0011f * up * up + 0.10f * Noise.fbm(x / 7f, 0.3f, z / 7f, 3) * Noise.step(3f, 14f, up);
            // cliffs: fallen stone at the foot, then up, by ledges
            float edge = in + c * 5f * Noise.fbm(x / 17f, 1.7f, z / 17f, 3), t = Noise.step(9f - 5f * c, 50f - 22f * c, edge);
            y = Noise.mix(low + c * 0.9f, h, t) + c * 1.5f * Noise.ridge(x / 9f, 2.2f, z / 9f, 3) * Noise.step(1f, 9f, in) * (1f - t);
        } else {
            float out = -in;
            y = -0.055f * out - 0.9f * Noise.step(8f, 34f, out) - 5.5f * Noise.step(30f, 120f, out) - c * 1.6f * Noise.step(0f, 7f, out);
            y += (0.35f + c * 0.7f) * Noise.fbm(x / 11f, 1.3f, z / 11f, 3) * Noise.step(2f, 20f, out);
        }
        return Noise.mix(old, y, seam);
    }

    // ---- what is seen of it ----

    /** The land's skin; what is by the road and under it, a hair lower than the road. */
    static void land(Mesh m) {
        int[] id = new int[Y.length];
        java.util.Arrays.fill(id, -1);
        m.of(Mesh.SAND, 0xFFFFFF, 1f, Mesh.DULL);
        boolean[] on = new boolean[Y.length];
        for (int j = 0; j < NZ; j++) for (int i = 0; i < NX; i++) {
            int o = j * ROW + i;
            on[o] = Land.cape(FAR + (i + 0.5f) * STEP, SOUTH + (j + 0.5f) * STEP) && Math.max(Math.max(Y[o], Y[o + 1]), Math.max(Y[o + ROW], Y[o + ROW + 1])) > -2.6f;
        }
        for (int j = 0; j < NZ; j++) for (int i = 0; i < NX; i++) {
            int o = j * ROW + i;
            int big = BIG[o];
            if (!on[o] || big == 0) continue;
            int a = knot(m, id, i, j), b = knot(m, id, i + big, j), c = knot(m, id, i + big, j + big), d = knot(m, id, i, j + big);
            m.tri(a, d, c);
            m.tri(a, c, b);
        }
        // a hem hanging down where other nets begin, so that no light comes through between
        for (int j = 0; j < NZ; j++) for (int i = 0; i < NX; i++) {
            if (!on[j * ROW + i]) continue;
            if (i == 0) hem(m, i, j + 1, i, j);
            if (i == NX - 1 || SOUTH + (j + 0.5f) * STEP > COAST && !on[j * ROW + i + 1]) hem(m, i + 1, j, i + 1, j + 1);
            if (j == NZ - 1 || !on[(j + 1) * ROW + i] && SOUTH + (j + 1) * STEP > COAST - 1f) hem(m, i + 1, j + 1, i, j + 1);
        }
    }

    private static float at(int i, int j) {
        i = Math.max(0, Math.min(NX, i));
        j = Math.max(0, Math.min(NZ, j));
        return Y[j * ROW + i];
    }

    private static float skin(int i, int j) {
        float x = FAR + i * STEP, z = SOUTH + j * STEP;
        if (z > COAST + 1f && (i == 0 || Math.abs(x - INNER) < 1f) || j == NZ) return Place.coarse(x, Math.min(z, NORTH - 0.14f));
        return Y[j * ROW + i] - (ASIDE[j * ROW + i] < EDGE - 1.4f ? 0.4f : 0f);
    }

    private static int knot(Mesh m, int[] id, int i, int j) {
        int o = j * ROW + i;
        if (id[o] >= 0) return id[o];
        float x = FAR + i * STEP, z = SOUTH + j * STEP;
        // how much grows there: none on the beach, more and more behind it (see the land's shader)
        float grown = Noise.step(9f, 24f, IN[o] + 5f * Noise.fbm(x / 9f, 6f, z / 9f, 2)) * Noise.step(SEAM - 2f, SEAM - 26f, x) * (1f - (x < INNER ? Noise.step(96f, 186f, z) : Noise.step(26f, COAST, z)));
        m.tint(0xFF00FF | Math.round(255f * (1f - grown)) << 8);
        return id[o] = m.corner(x, skin(i, j), z, at(i - 1, j) - at(i + 1, j), 2f * STEP, at(i, j - 1) - at(i, j + 1), x, z);
    }

    private static void hem(Mesh m, int i0, int j0, int i1, int j1) {
        float ax = FAR + i0 * STEP, az = SOUTH + j0 * STEP, bx = FAR + i1 * STEP, bz = SOUTH + j1 * STEP, a = skin(i0, j0), b = skin(i1, j1);
        m.tint(0xFF00FF);
        int p = m.corner(ax, a, az, 0f, 1f, 0f, ax, az), q = m.corner(bx, b, bz, 0f, 1f, 0f, bx, bz), r = m.corner(bx, b - 2.4f, bz, 0f, 1f, 0f, bx, bz), s = m.corner(ax, a - 2.4f, az, 0f, 1f, 0f, ax, az);
        m.tri(p, q, r);
        m.tri(p, r, s);
        m.tri(p, r, q);
        m.tri(p, s, r);
    }

    /** The road itself, the wall along its cliffs, the poles with their wires, the stones that count the way, the watch tower; where trees stand. */
    static void lay(Mesh m) {
        float[] l = Ways.LINE[Ways.CAPE];
        int n = l.length / 5;
        float end = Ways.length(Ways.CAPE);
        asphalt(m, l, n, end);
        roundel(m);
        wall(m, end);
        poles(m, end);
        tower(m);
        fallen(m);
        plant(end);
    }

    private static final float[] ACROSS = {-EDGE, -HALF, -HALF, -2f, 0f, 2f, HALF, HALF, EDGE};

    private static void asphalt(Mesh m, float[] l, int n, float end) {
        int w = ACROSS.length;
        int[] was = new int[w], now = new int[w];
        for (int i = 0; i < n; i++) {
            float x = l[i * 5], z = l[i * 5 + 1], dx = l[i * 5 + 2], dz = l[i * 5 + 3], s = l[i * 5 + 4], y = high(s), up = (high(s + 1f) - high(s - 1f)) * 0.5f;
            if (x > SEAM + 2f) continue;
            // as broad as the shore's street where it leaves it
            float wide = Noise.mix(Land.ROAD, HALF, Noise.step(SEAM + 2f, SEAM - 34f, x)) / HALF;
            for (int k = 0; k < w; k++) {
                float a = ACROSS[k] * wide, px = x - dz * a, pz = z + dx * a;
                boolean verge = k < 2 || k > w - 3;
                if (k == 0 || k == 2 || k == w - 2) { if (verge) m.of(Mesh.SAND, 0xBFB49E, 0.95f, Mesh.DULL); else m.of(Mesh.ASPHALT, 0xB8ADA6, 0.88f, Mesh.DULL); }
                if (!verge) m.blue(Math.abs(ACROSS[k]) / HALF * Land.ROAD / 8f);
                float py = k == 0 || k == w - 1 ? Math.min(y, net(Y, px, pz)) - 0.12f : y;
                now[k] = m.corner(px, py, pz, -up * dx, 1f, -up * dz, px, pz);
            }
            if (i > 0 && l[i * 5 - 5] <= SEAM + 2f) for (int k = 0; k + 1 < w; k++) {
                if (k == 1 || k == w - 3) continue;
                m.tri(was[k], now[k + 1], now[k]);
                m.tri(was[k], was[k + 1], now[k + 1]);
            }
            int[] t = was;
            was = now;
            now = t;
        }
        // worn paint: a line at each edge, dashes down the middle
        m.of(Mesh.ASPHALT, 0xF2ECDC, 0.7f, Mesh.DULL);
        for (float s = 16f; s < end - ROUND - 2f; s += 1.5f) {
            Ways.at(Ways.CAPE, s, p);
            float wide = Noise.mix(Land.ROAD, HALF, Noise.step(SEAM + 2f, SEAM - 34f, p[0]));
            for (int e = -1; e <= 1; e += 2) stripe(m, s, s + 1.52f, e * (wide - 0.49f), 0.06f);
        }
        for (float s = 18f; s < end - ROUND - 4f; s += 6f) for (float q = 0f; q < 2.6f; q += 1.3f) stripe(m, s + q, s + q + 1.3f, 0f, 0.07f);
    }

    private static final float[] p = new float[4], q = new float[4];

    private static void stripe(Mesh m, float s0, float s1, float aside, float half) {
        Ways.at(Ways.CAPE, s0, p);
        Ways.at(Ways.CAPE, s1, q);
        float a = high(s0) + 0.014f, b = high(s1) + 0.014f, u = aside - half, v = aside + half;
        m.quad(p[0] - p[3] * u, a, p[1] + p[2] * u, p[0] - p[3] * v, a, p[1] + p[2] * v, q[0] - q[3] * v, b, q[1] + q[2] * v, q[0] - q[3] * u, b, q[1] + q[2] * u);
    }

    /** The round place at its end: asphalt, a verge, a green in the middle with a kerb. */
    private static void roundel(Mesh m) {
        int n = 56;
        float[] r = {GREEN, ROUND * 0.62f, ROUND, ROUND, ROUND + 2.6f};
        int[][] id = new int[r.length][n + 1];
        for (int k = 0; k < r.length; k++) for (int i = 0; i <= n; i++) {
            float a = 6.28319f * i / n, x = END_X + r[k] * M4.cos(a), z = END_Z + r[k] * M4.sin(a);
            if (k > 2) m.of(Mesh.SAND, 0xBFB49E, 0.95f, Mesh.DULL); else { m.of(Mesh.ASPHALT, 0xB8ADA6, 0.88f, Mesh.DULL); m.blue(k == 1 ? 0.3f : 0.62f); }
            id[k][i] = m.corner(x, k == 4 ? net(Y, x, z) - 0.12f : 5.204f, z, 0f, 1f, 0f, x, z);
        }
        for (int k = 0; k + 1 < r.length; k++) if (k != 2) for (int i = 0; i < n; i++) {
            m.tri(id[k][i], id[k][i + 1], id[k + 1][i + 1]);
            m.tri(id[k][i], id[k + 1][i + 1], id[k + 1][i]);
        }
        m.of(Mesh.GRANITE, 0xD9D2C4, 0.8f, Mesh.DULL);
        m.lathe(END_X, END_Z, new float[]{GREEN + 0.16f, 5.1f, GREEN + 0.16f, 5.40f, GREEN - 0.14f, 5.42f, GREEN - 0.14f, 5.2f}, 48);
        m.of(Mesh.GRASS, 0x9A9A58, 0.95f, Mesh.DULL);
        m.lathe(END_X, END_Z, new float[]{GREEN - 0.1f, 5.38f, 2.4f, 5.66f, 0.02f, 5.74f}, 32);
    }

    /** Along the cliffs, on the sea's side, a low wall of dry stone; one looks over it. Gone where there is a place to stand and look. */
    private static void wall(Mesh m, float end) {
        float step = 2.5f, a = EDGE - 1.0f;
        for (float s = 46f; s < end - 70f; s += step) {
            Ways.at(Ways.CAPE, s, p);
            Ways.at(Ways.CAPE, s + step, q);
            float ax = p[0] - a * p[3], az = p[1] + a * p[2], bx = q[0] - a * q[3], bz = q[1] + a * q[2], h = high(s);
            // only where it falls away beyond
            float off = h - net(Y, p[0] - (a + 13f) * p[3], p[1] + (a + 13f) * p[2]);
            if (off < 1.3f) {
                // elsewhere a white stone now and then
                if ((int) (s / step) % 5 == 0) {
                    m.of(Mesh.GRANITE, 0xF2EEE4, 0.85f, Mesh.DULL);
                    m.stone(ax, h + 0.18f, az, 0.24f, 0.34f, 0.22f, 2.6f, 0.12f, (int) s, 5);
                    Solid.post(ax, az, 0.22f, h - 0.5f, h + 0.5f);
                }
                continue;
            }
            m.of(Mesh.ROCK, 0xD3C09A, 0.9f, Mesh.DULL);
            float y0 = high(s) + 0.52f, y1 = high(s + step) + 0.52f;
            Quarter.wall(m, ax, az, bx, bz, y0 - 1.5f, y0, y1 - 1.5f, y1, 0.44f, true);
        }
    }

    /** Poles on the land's side, two wires from each to the next; white stones that count the way. */
    private static void poles(Mesh m, float end) {
        float each = 34f, a = -(EDGE + 1.1f), was = 0f;
        float[] last = null;
        for (float s = 34f; s < end - 24f; s += each) {
            Ways.at(Ways.CAPE, s, p);
            float x = p[0] - a * p[3], z = p[1] + a * p[2], y = net(Y, x, z), top = y + 7.2f, rx = -p[3], rz = p[2];
            m.of(Mesh.BARK, 0x7A6450, 0.95f, Mesh.DULL);
            m.pipe(new float[]{x, y - 0.6f, z, 0.13f, x, top, z, 0.09f}, 7);
            m.pipe(new float[]{x - rx * 0.8f, top - 0.5f, z - rz * 0.8f, 0.05f, x + rx * 0.8f, top - 0.5f, z + rz * 0.8f, 0.05f}, 5);
            m.of(Mesh.GRANITE, 0xE9E4DA, 0.3f, Mesh.PAINT);
            for (int e = -1; e <= 1; e += 2) m.pipe(new float[]{x + rx * 0.7f * e, top - 0.47f, z + rz * 0.7f * e, 0.03f, x + rx * 0.7f * e, top - 0.33f, z + rz * 0.7f * e, 0.03f}, 5);
            Solid.post(x, z, 0.16f, y - 1f, top);
            float[] now = {x + rx * 0.7f, top - 0.33f, z + rz * 0.7f, x - rx * 0.7f, top - 0.33f, z - rz * 0.7f};
            if (last != null) {
                m.of(Mesh.PLASTER, 0x2A2A2C, 0.6f, Mesh.DULL);
                for (int e = 0; e < 6; e += 3) {
                    float[] c = new float[9 * 4];
                    for (int k = 0; k < 9; k++) {
                        float t = k / 8f;
                        c[k * 4] = last[e] + (now[e] - last[e]) * t;
                        c[k * 4 + 1] = last[e + 1] + (now[e + 1] - last[e + 1]) * t - 0.75f * 4f * t * (1f - t);
                        c[k * 4 + 2] = last[e + 2] + (now[e + 2] - last[e + 2]) * t;
                        c[k * 4 + 3] = 0.016f;
                    }
                    m.pipe(c, 3);
                }
            }
            last = now;
        }
    }

    /** The old watch tower on the height: a round one, leaning in as it goes up, a crown on it; the door walled up long ago. */
    private static void tower(Mesh m) {
        float x = -536f, z = -168f, y = y(x, z), r = 4.1f, h = 12.5f;
        m.of(Mesh.ROCK, 0xD9C49A, 0.92f, Mesh.DULL);
        m.lathe(x, z, new float[]{r + 0.5f, y - 3f, r + 0.4f, y + 0.6f, r, y + 1.4f, r - 0.55f, y + h, r - 0.1f, y + h + 0.5f, r - 0.1f, y + h + 1.1f, r - 0.7f, y + h + 1.1f, r - 0.7f, y + h + 0.3f, 0.02f, y + h + 0.3f}, 28);
        for (int k = 0; k < 9; k++) {
            float a = k * 0.6981f, cx = x + (r - 0.4f) * M4.cos(a), cz = z + (r - 0.4f) * M4.sin(a);
            m.stone(cx, y + h + 1.4f, cz, 0.55f, 0.55f, 0.55f, 5f, 0.05f, k, 5);
        }
        // narrow windows, dark
        m.of(Mesh.ROCK, 0x2C241C, 0.95f, Mesh.DULL);
        for (int k = 0; k < 4; k++) {
            float a = 0.5f + k * 1.7f, w = y + 3.4f + 2.2f * k, d = r - 0.55f * (w - y) / h + 0.03f;
            m.stone(x + d * M4.cos(a), w, z + d * M4.sin(a), 0.20f, 0.52f, 0.20f, 5f, 0f, k, 5);
        }
        Solid.post(x, z, r + 0.3f, y - 3f, y + h + 1.1f);
    }

    /** What has come down off the cliffs: boulders at the water's edge and in it. */
    private static void fallen(Mesh m) {
        Random r = new Random(9);
        for (int k = 0, n = 0; k < 4000 && n < 130; k++) {
            float x = -400f - 290f * r.nextFloat(), z = -330f + 190f * r.nextFloat(), in = inland(x, z), c = cliff(x, z);
            if (in < -11f || in > 13f || r.nextFloat() > c * c) continue;
            float s = 0.5f + 2.3f * r.nextFloat() * r.nextFloat() * r.nextFloat() + (in < 0f ? 0.7f : 0f), y = net(Y, x, z);
            m.of(Mesh.ROCK, Town.mix(0xC9A878, 0x9A8468, r.nextFloat()), 0.95f, Mesh.DULL);
            m.stone(x, y + 0.25f * s, z, s, s * 0.8f, s * (0.7f + 0.5f * r.nextFloat()), 3f, 0.28f, k, 9);
            Solid.post(x, z, s * 0.9f, y - 1f, y + s * 0.8f);
            n++;
        }
    }

    /** Pines: x, y, z, size. */
    static final java.util.ArrayList<float[]> PINES = new java.util.ArrayList<float[]>();

    private static boolean clear(float x, float z, float by) {
        for (float[] a : PINES) if (Math.hypot(a[0] - x, a[2] - z) < by) return false;
        return Math.hypot(x + 536f, z + 168f) > 9f;
    }

    private static void pine(float x, float z, float size) {
        float y = net(Y, x, z);
        PINES.add(new float[]{x, y, z, size});
        Solid.post(x, z, 0.22f * size, y - 1f, y + 5f * size);
    }

    private static void cypress(float x, float z, float size) {
        float y = net(Y, x, z);
        Quarter.CYPRESSES.add(new float[]{x, y, z, size});
        Solid.post(x, z, 0.34f * size, y - 1f, y + 5.5f * size);
    }

    private static void plant(float end) {
        PINES.clear();
        Random r = new Random(41);
        // down the far side the road goes between two rows of cypresses, their shadows across it like steps
        for (float s = end - 262f; s < end - 96f; s += 8.5f) for (int e = -1; e <= 1; e += 2) {
            Ways.at(Ways.CAPE, s + (e > 0 ? 0f : 2f), p);
            float a = e * (EDGE + 1.6f + (e < 0 ? 1.4f : 0f));
            cypress(p[0] - a * p[3], p[1] + a * p[2], 1.0f + 0.3f * r.nextFloat());
        }
        cypress(END_X, END_Z, 1.35f);
        cypress(END_X + 1.7f, END_Z + 0.9f, 1.0f);
        cypress(END_X - 0.4f, END_Z + 1.9f, 1.1f);
        // pines leaning over the bends, on the land's side; then more of them up the hill
        for (float s = 60f; s < end - 275f; s += 13f) {
            if (Noise.hash((int) s, 8, 8) < 0.35f) continue;
            Ways.at(Ways.CAPE, s, p);
            float a = -(EDGE + 3.5f + 5f * r.nextFloat()), x = p[0] - a * p[3], z = p[1] + a * p[2];
            if (clear(x, z, 6f)) pine(x, z, 0.9f + 0.4f * r.nextFloat());
        }
        for (int k = 0; k < 1500 && PINES.size() < 88; k++) {
            float x = SEAM - 12f - 380f * r.nextFloat(), z = -262f + 420f * r.nextFloat();
            if (!Land.cape(x, z) || inland(x, z) < 26f || aside(x, z) < EDGE + 5f || Noise.fbm(x / 40f, 4f, z / 40f, 2) < 0.02f || !clear(x, z, 5f)) continue;
            if (Math.hypot(x + 690f, z - 128f) < 55f || Math.hypot(x + 622f, z - 66f) < 30f) continue;
            pine(x, z, 0.8f + 0.55f * r.nextFloat());
        }
    }

    /** Bushes over it, thick where it is wild, none on the beach. */
    static void bushes(java.util.ArrayList<float[]> l, Random r) {
        for (int k = 0, n = 0; k < 9000 && n < 360; k++) {
            float x = SEAM - 4f - 440f * r.nextFloat(), z = -272f + 440f * r.nextFloat();
            if (!Land.cape(x, z) || inland(x, z) < 15f || aside(x, z) < EDGE + 0.8f || aside(x, z) > 95f || Noise.fbm(x / 13f, 2f, z / 13f, 2) < 0.03f) continue;
            if (Math.hypot(x + 690f, z - 128f) < 40f || Math.hypot(x + 536f, z + 168f) < 6f) continue;
            l.add(new float[]{x, net(Y, x, z) - 0.1f, z, r.nextFloat() * 6.28f, 0.6f + 1.5f * r.nextFloat() * r.nextFloat() + 0.2f, 0.15f + r.nextFloat() * 0.7f, r.nextFloat() * 6f, 0f});
            n++;
        }
    }

    /** Dry grass by the road. */
    static void tufts(java.util.ArrayList<float[]> l, Random r) {
        float end = Ways.length(Ways.CAPE);
        for (int k = 0, n = 0; k < 9000 && n < 1500; k++) {
            Ways.at(Ways.CAPE, 24f + (end - 40f) * r.nextFloat(), p);
            float a = (EDGE - 0.6f + 9f * r.nextFloat() * r.nextFloat()) * (r.nextBoolean() ? 1f : -1f), x = p[0] - a * p[3], z = p[1] + a * p[2];
            if (!Land.cape(x, z) || aside(x, z) < EDGE - 0.8f || inland(x, z) < 8f || Noise.fbm(x / 6f, 1f, z / 6f, 2) < -0.04f) continue;
            l.add(new float[]{x, net(Y, x, z), z, r.nextFloat() * 6.28f, 0.7f + 0.9f * r.nextFloat(), 0.4f + 0.6f * r.nextFloat(), r.nextFloat() * 6f, 0f});
            n++;
        }
    }
}
