package com.shumtugle.calasal;

import java.util.Random;

/** What grows: palms on the promenade, bushes and grass; each drawn many times over, moved by the wind. */
final class Plants {
    private Plants() { }

    /**
     * A palm, its foot at 0: a trunk leaning a little and ringed, a crown of arching fronds, the old
     * ones hanging brown. On a leaf, the second of the two along-the-stuff numbers is how far the
     * wind takes it, the first when.
     */
    static Mesh palm(int seed, float high, boolean coarse) {
        Random r = new Random(seed);
        Mesh m = new Mesh();
        float lean = 0.5f + r.nextFloat() * 0.9f, way = r.nextFloat() * 6.28f, lx = M4.cos(way) * lean, lz = M4.sin(way) * lean;
        int n = coarse ? 9 : 34;
        float[] t = new float[n * 4];
        for (int i = 0; i < n; i++) {
            float k = i / (float) (n - 1);
            t[i * 4] = lx * k * k;
            t[i * 4 + 1] = high * k - 0.2f;
            t[i * 4 + 2] = lz * k * k;
            t[i * 4 + 3] = (0.21f - 0.07f * k + 0.17f * (float) Math.exp(-k * 14f) + 0.06f * Noise.step(0.93f, 1f, k)) * (coarse ? 1f : (i & 1) == 0 ? 1.05f : 0.95f);
        }
        m.of(Mesh.BARK, 0xA38D72, 0.95f, Mesh.DULL);
        m.pipe(t, coarse ? 6 : 11);
        float cy = high - 0.15f;
        // the boot of cut stalks under the crown
        m.of(Mesh.BARK, 0x8F6F48, 0.95f, Mesh.DULL);
        m.open = 0.6f;
        m.stone(lx, cy - 0.15f, lz, 0.3f, 0.42f, 0.3f, 2.2f, 0.25f, seed, coarse ? 4 : 10);
        int fronds = 34;
        for (int f = 0; f < fronds; f++) {
            float k = f / (float) fronds, a = f * 2.39996f + r.nextFloat() * 0.3f;
            float up = 1.25f - 1.95f * k + r.nextFloat() * 0.18f, len = 2.7f + r.nextFloat() * 0.7f - 0.5f * Math.abs(k - 0.5f);
            boolean old = k > 0.9f;
            int c = old ? 0x9C7E48 : Town.mix(0x86A03C, 0x4E7A2C, r.nextFloat());
            frond(m, r, lx, cy, lz, a, up, len, c, old, 0.55f + 0.45f * (1f - k), coarse);
        }
        m.open = 1f;
        return m;
    }

    /** The same from so far off that no leaflet is made out: a stem, and each frond two narrow blades bent over. */
    static Mesh palmLast(int seed, float high) {
        Random r = new Random(seed);
        Mesh m = new Mesh();
        float lean = 0.5f + r.nextFloat() * 0.9f, way = r.nextFloat() * 6.28f, lx = M4.cos(way) * lean, lz = M4.sin(way) * lean;
        m.of(Mesh.BARK, 0xA38D72, 0.95f, Mesh.DULL);
        float[] t = new float[12];
        for (int i = 0; i < 3; i++) { float k = i * 0.5f; t[i * 4] = lx * k * k; t[i * 4 + 1] = high * k - 0.2f; t[i * 4 + 2] = lz * k * k; t[i * 4 + 3] = 0.25f - 0.09f * k; }
        m.pipe(t, 4);
        int fronds = 24, n = 4;
        for (int f = 0; f < fronds; f++) {
            float k = f / (float) fronds, a = f * 2.39996f, e = 1.2f - 1.9f * k, len = 3.0f, ca = M4.cos(a), sa = M4.sin(a), px = lx, py = high - 0.15f, pz = lz;
            m.of(Mesh.GRASS, k > 0.9f ? 0x8A7444 : Town.mix(0x7C963A, 0x47702A, r.nextFloat()), 0.5f, Mesh.LEAF);
            m.open = 0.5f + 0.45f * (1f - k);
            int was = -1;
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, w = 0.30f * M4.sin(3.1416f * (0.12f + 0.86f * g)) + 0.02f, drop = 0.35f * w;
                int c = m.corner(px + sa * w, py - drop, pz - ca * w, sa * 0.5f, 0.8f, -ca * 0.5f, a, g * g);
                m.corner(px, py, pz, 0f, 1f, 0f, a, g * g);
                m.corner(px - sa * w, py - drop, pz + ca * w, -sa * 0.5f, 0.8f, ca * 0.5f, a, g * g);
                if (i > 0) for (int q = 0; q < 2; q++) { m.tri(was + q, c + q, c + q + 1); m.tri(was + q, c + q + 1, was + q + 1); }
                was = c;
                px += ca * M4.cos(e) * len / n;
                py += M4.sin(e) * len / n;
                pz += sa * M4.cos(e) * len / n;
                e -= 0.42f + 0.35f * k;
            }
        }
        m.open = 1f;
        return m;
    }

    private static void frond(Mesh m, Random r, float x, float y, float z, float a, float up, float len, int c, boolean old, float open, boolean coarse) {
        float ca = M4.cos(a), sa = M4.sin(a);
        int n = coarse ? 11 : 34;
        float px = x + ca * 0.12f, py = y, pz = z + sa * 0.12f, e = up, step = len / n, phase = r.nextFloat() * 6.28f;
        float[] rib = new float[(n + 1) * 4];
        float bend = (0.055f + 0.02f * r.nextFloat()) * (old ? 1.25f : 1f) * (coarse ? 3.1f : 1f), twist = (r.nextFloat() - 0.5f) * 0.8f;
        m.open = open;
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            rib[i * 4] = px; rib[i * 4 + 1] = py; rib[i * 4 + 2] = pz;
            float dx = ca * M4.cos(e), dy = M4.sin(e), dz = sa * M4.cos(e);
            if (i > (coarse ? 0 : 3)) {
                float w = 0.62f * (float) Math.pow(Math.sin(Math.PI * Math.min(1f, 0.1f + k * 0.93f)), 0.7) * (0.9f + r.nextFloat() * 0.2f) + 0.05f;
                for (int s = -1; s <= 1; s += 2) {
                    // leaflets slant to the tip and droop, the more so the older
                    float sx = -sa * s, sz = ca * s, tw = twist * k;
                    float ux = -M4.sin(e) * ca, uy = M4.cos(e), uz = -M4.sin(e) * sa;         // up off the rib
                    float lift = (old ? -0.75f : 0.28f - 0.75f * k) + s * tw + (r.nextFloat() - 0.5f) * 0.22f, fwd = 0.62f + 0.4f * k;
                    float ox = sx * M4.cos(lift) + ux * M4.sin(lift) + dx * fwd, oy = uy * M4.sin(lift) + dy * fwd, oz = sz * M4.cos(lift) + uz * M4.sin(lift) + dz * fwd;
                    float l = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
                    ox /= l; oy /= l; oz /= l;
                    float nx = uy * oz - uz * oy, ny = uz * ox - ux * oz, nz = ux * oy - uy * ox;   // across the leaflet
                    // its blade: broad at a third, a point at its end, hanging
                    float half = coarse ? 0.055f : 0.021f;
                    float mx = px + ox * w * 0.45f, my = py + oy * w * 0.45f, mz = pz + oz * w * 0.45f;
                    float tx = px + ox * w, ty = py + oy * w - 0.1f * w - (old ? 0.12f : 0.05f), tz = pz + oz * w;
                    float fx = oy * nz - oz * ny, fy = oz * nx - ox * nz, fz = ox * ny - oy * nx;
                    if (fy < 0f) { fx = -fx; fy = -fy; fz = -fz; }
                    m.of(Mesh.GRASS, c, 0.5f, Mesh.LEAF).shade(0.82f + 0.36f * r.nextFloat());
                    float sway = k * k;
                    int q0 = m.corner(px, py, pz, fx, fy, fz, phase, sway);
                    int q1 = m.corner(mx - nx * half, my - ny * half, mz - nz * half, fx, fy, fz, phase, sway + 0.04f);
                    int q2 = m.corner(mx + nx * half, my + ny * half, mz + nz * half, fx, fy, fz, phase, sway + 0.04f);
                    int q3 = m.corner(tx, ty, tz, fx, fy, fz, phase + 0.5f, sway + 0.12f);
                    m.tri(q0, q1, q2);
                    m.tri(q1, q3, q2);
                }
            }
            px += dx * step; py += dy * step; pz += dz * step;
            e -= bend * (0.6f + 1.1f * k);
        }
        // the rib itself, thin: two crossed strips
        m.of(Mesh.GRASS, old ? 0x8F7444 : 0xA9A254, 0.5f, Mesh.LEAF);
        for (int i = 0; i < n; i++) {
            int o = i * 4;
            float w0 = 0.028f * (1f - i / (float) n) + 0.004f, w1 = 0.028f * (1f - (i + 1) / (float) n) + 0.004f;
            float s0 = (i / (float) n) * (i / (float) n), s1 = ((i + 1) / (float) n) * ((i + 1) / (float) n);
            int a0 = m.corner(rib[o] - sa * w0, rib[o + 1], rib[o + 2] + ca * w0, 0f, 1f, 0f, phase, s0);
            int a1 = m.corner(rib[o] + sa * w0, rib[o + 1], rib[o + 2] - ca * w0, 0f, 1f, 0f, phase, s0);
            int b0 = m.corner(rib[o + 4] - sa * w1, rib[o + 5], rib[o + 6] + ca * w1, 0f, 1f, 0f, phase, s1);
            int b1 = m.corner(rib[o + 4] + sa * w1, rib[o + 5], rib[o + 6] - ca * w1, 0f, 1f, 0f, phase, s1);
            m.tri(a0, a1, b1);
            m.tri(a0, b1, b0);
        }
    }

    /** So many small leaves within a ball, lit as the ball is, darker inside. */
    static void leaves(Mesh m, Random r, float x, float y, float z, float rx, float ry, float rz, int n, float size, int c) {
        for (int i = 0; i < n; i++) {
            float a = r.nextFloat() * 6.283f, h = r.nextFloat() * 1.7f - 0.7f, q = (float) Math.sqrt(Math.max(0f, 1f - h * h));
            float in = 0.55f + 0.45f * (float) Math.sqrt(r.nextFloat());
            float ox = q * M4.cos(a), oy = h, oz = q * M4.sin(a);
            float bump = 0.85f + 0.3f * Noise.value(ox * 2.3f + x, oy * 2.3f + 7f, oz * 2.3f + z);
            float cx = x + ox * rx * in * bump, cy = y + oy * ry * in * bump, cz = z + oz * rz * in * bump;
            // the leaf's own way: outward, thrown about
            float ax = ox + r.nextFloat() - 0.5f, ay = oy + 0.35f + r.nextFloat() - 0.5f, az = oz + r.nextFloat() - 0.5f;
            float l = (float) Math.sqrt(ax * ax + ay * ay + az * az) + 1e-4f;
            ax /= l; ay /= l; az /= l;
            float bx = az * 0.9f + 0.1f, by = 0.2f * r.nextFloat(), bz = -ax;
            l = (float) Math.sqrt(bx * bx + by * by + bz * bz) + 1e-4f;
            float s = size * (0.6f + 0.6f * r.nextFloat()), w = s * 0.34f / l;
            m.of(Mesh.GRASS, c, 0.55f, Mesh.LEAF).shade(0.75f + 0.45f * r.nextFloat());
            m.open = 0.3f + 0.7f * (in - 0.55f) / 0.45f * Math.min(1f, 0.6f + 0.5f * oy);
            float nx = ox + 0.4f * by, ny = oy + 0.5f, nz = oz;
            float sway = 0.12f, ph = a;
            int k0 = m.corner(cx, cy, cz, nx, ny, nz, ph, sway * 0.6f);
            int k1 = m.corner(cx + ax * s * 0.5f - bx * w, cy + ay * s * 0.5f - by * w, cz + az * s * 0.5f - bz * w, nx, ny, nz, ph, sway * 0.8f);
            int k2 = m.corner(cx + ax * s * 0.5f + bx * w, cy + ay * s * 0.5f + by * w, cz + az * s * 0.5f + bz * w, nx, ny, nz, ph, sway * 0.8f);
            int k3 = m.corner(cx + ax * s, cy + ay * s, cz + az * s, nx, ny, nz, ph, sway);
            m.tri(k0, k1, k2);
            m.tri(k1, k3, k2);
        }
        m.open = 1f;
    }

    /** A small orange tree: a trunk as high as one can reach, a round crown, the fruit in it; plain 1, plainer 2 from afar. */
    static Mesh tree(int seed, int plain) {
        boolean coarse = plain > 0;
        Random r = new Random(seed);
        Mesh m = new Mesh();
        int n = plain > 1 ? 3 : coarse ? 5 : 9;
        m.of(Mesh.BARK, 0x7C6A55, 0.95f, Mesh.DULL);
        m.pipe(new float[]{0f, -0.3f, 0f, 0.12f, 0.03f, 0.7f, 0.02f, 0.085f, -0.02f, 1.5f, 0.05f, 0.075f, 0.03f, 2.1f, 0.02f, 0.06f, 0.05f, 2.9f, 0f, 0.02f}, n);
        for (int k = 0; k < 4 && plain < 2; k++) {
            float a = k * 1.7f + 0.4f, c = M4.cos(a), s = M4.sin(a), y = 1.45f + 0.15f * k;
            m.pipe(new float[]{0f, y, 0.03f, 0.05f, 0.35f * c, y + 0.4f, 0.35f * s, 0.035f, 0.75f * c, y + 0.95f, 0.75f * s, 0.012f}, coarse ? 4 : 7);
        }
        for (int k = 0; k < 6; k++) {
            float a = k * 1.2566f, d = k == 5 ? 0f : 0.55f, y = k == 5 ? 3.0f : 2.35f + 0.25f * r.nextFloat();
            leaves(m, r, d * M4.cos(a), y, d * M4.sin(a), 0.72f, 0.66f, 0.72f, plain > 1 ? 9 : coarse ? 34 : 210, plain > 1 ? 0.85f : coarse ? 0.44f : 0.20f, k % 2 == 0 ? 0x4C7A2E : 0x5A8634);
        }
        for (int k = 0; k < 26 && plain < 2; k++) {
            float a = r.nextFloat() * 6.283f, h = r.nextFloat() * 1.5f - 0.8f, q = (float) Math.sqrt(Math.max(0f, 1f - h * h)), d = 1.12f;
            m.of(Mesh.GRANITE, k % 3 == 0 ? 0xF0A030 : 0xF08A1E, 0.6f, Mesh.LEAF);
            m.open = 0.9f;
            m.stone(q * d * M4.cos(a), 2.5f + 0.78f * h, q * d * M4.sin(a), 0.055f, 0.055f, 0.055f, 2f, 0f, k, coarse ? 3 : 5);
        }
        m.open = 1f;
        return m;
    }

    /** A cypress: a dark flame seven meters high; plain 1, plainer 2 from afar. */
    static Mesh cypress(int seed, int plain) {
        Random r = new Random(seed);
        Mesh m = new Mesh();
        m.of(Mesh.BARK, 0x6E5C48, 0.95f, Mesh.DULL);
        m.pipe(new float[]{0f, -0.4f, 0f, 0.14f, 0f, 0.9f, 0f, 0.11f}, plain > 1 ? 4 : 7);
        // a core that lets no light through, leaves standing up along it
        m.of(Mesh.GRASS, 0x4A6636, 0.9f, Mesh.DULL);
        m.open = 0.35f;
        m.lathe(0f, 0f, new float[]{0.10f, 0.45f, 0.46f, 1.1f, 0.62f, 2.4f, 0.55f, 4.0f, 0.34f, 5.6f, 0.05f, 6.9f}, plain > 1 ? 6 : 10);
        m.open = 1f;
        int n = plain > 1 ? 40 : plain > 0 ? 330 : 620;
        for (int i = 0; i < n; i++) {
            float t = r.nextFloat(), y = 0.5f + 6.3f * t, a = r.nextFloat() * 6.283f, q = (y < 2.4f ? 0.25f + 0.42f * (y - 0.5f) / 1.9f : 0.67f * (float) Math.sqrt(Math.max(0f, 1f - (y - 2.4f) / 4.6f))) * (0.9f + 0.2f * r.nextFloat());
            float c = M4.cos(a), s = M4.sin(a), x = q * c, z = q * s, h = (plain > 1 ? 0.95f : plain > 0 ? 0.40f : 0.30f) * (0.7f + 0.6f * r.nextFloat()), w = h * 0.22f;
            m.of(Mesh.GRASS, i % 3 == 0 ? 0x46602F : 0x385228, 0.6f, Mesh.LEAF).shade(0.8f + 0.4f * r.nextFloat());
            m.open = 0.45f + 0.5f * t;
            float up = 0.03f * y;
            int k0 = m.corner(x, y, z, c, 0.4f, s, a, up * 0.1f), k1 = m.corner(x + 0.10f * c * h + s * w, y + h * 0.5f, z + 0.10f * s * h - c * w, c, 0.4f, s, a, up * 0.12f);
            int k2 = m.corner(x + 0.10f * c * h - s * w, y + h * 0.5f, z + 0.10f * s * h + c * w, c, 0.4f, s, a, up * 0.12f), k3 = m.corner(x + 0.02f * c, y + h, z + 0.02f * s, c, 0.4f, s, a, up * 0.14f);
            m.tri(k0, k1, k2);
            m.tri(k1, k3, k2);
        }
        m.open = 1f;
        return m;
    }

    /** A pine of the shore: a bare stem leaning a little, at its top a few boughs, on them a flat dark cloud; plain 1, plainer 2 from afar. */
    static Mesh pine(int seed, int plain) {
        Random r = new Random(seed);
        Mesh m = new Mesh();
        int n = plain > 1 ? 4 : plain > 0 ? 5 : 9;
        m.of(Mesh.BARK, 0x8A6A52, 0.95f, Mesh.DULL);
        m.pipe(new float[]{0f, -0.5f, 0f, 0.24f, 0.05f, 0.9f, 0.02f, 0.19f, 0.28f, 2.8f, 0.06f, 0.16f, 0.62f, 4.8f, 0f, 0.13f, 0.78f, 6.2f, -0.05f, 0.08f}, n);
        for (int k = 0; k < 6 && plain < 2; k++) {
            float a = k * 1.047f + 0.3f, c = M4.cos(a), s = M4.sin(a), y = 4.4f + 0.12f * k, l = 1.5f + 0.5f * r.nextFloat();
            m.pipe(new float[]{0.58f, y, 0f, 0.08f, 0.6f + c * l * 0.5f, y + 0.75f, s * l * 0.5f, 0.06f, 0.65f + c * l, y + 1.25f, s * l, 0.025f}, plain > 0 ? 4 : 6);
        }
        for (int k = 0; k < 9; k++) {
            float a = k * 0.785f, d = k == 8 ? 0f : 1.55f + 0.35f * r.nextFloat(), y = k == 8 ? 6.75f : 6.1f + 0.35f * r.nextFloat(), w = k == 8 ? 1.75f : 1.3f;
            leaves(m, r, 0.65f + d * M4.cos(a), y, d * M4.sin(a), w, 0.52f, w, plain > 1 ? 14 : plain > 0 ? 52 : 260, plain > 1 ? 1.45f : plain > 0 ? 0.80f : 0.34f, k % 2 == 0 ? 0x4A6A34 : 0x567A3C);
        }
        return m;
    }

    /** A bush about a meter and a half across. */
    static Mesh bush(int seed, boolean coarse) {
        Mesh m = new Mesh();
        Random r = new Random(seed);
        int c = seed % 2 == 0 ? 0x5C7434 : 0x748044;
        for (int k = 0; k < 4; k++) {
            float a = k * 1.7f + seed, d = k == 0 ? 0f : 0.42f;
            leaves(m, r, d * M4.cos(a), 0.38f + 0.12f * r.nextFloat(), d * M4.sin(a), 0.5f, 0.45f, 0.5f, coarse ? 30 : 120, coarse ? 0.42f : 0.21f, c);
        }
        return m;
    }

    /** A tuft of shore grass. */
    static Mesh tuft(int seed) {
        Mesh m = new Mesh();
        Random r = new Random(seed);
        for (int i = 0; i < 38; i++) {
            float a = r.nextFloat() * 6.283f, d = 0.2f * (float) Math.sqrt(r.nextFloat()), x = d * M4.cos(a), z = d * M4.sin(a);
            float h = 0.3f + 0.4f * r.nextFloat(), out = 0.12f + 0.3f * r.nextFloat(), w = 0.006f + 0.005f * r.nextFloat();
            float cx = M4.cos(a), cz = M4.sin(a), sx = -cz, sz = cx;
            m.of(Mesh.GRASS, Town.mix(0xB7A766, 0x7F8C46, r.nextFloat()), 0.6f, Mesh.LEAF);
            int last0 = -1, last1 = -1;
            for (int k = 0; k <= 3; k++) {
                float t = k / 3f, hw = w * (1f - t * t * 0.95f);
                float px = x + cx * out * t * t, py = h * (t - 0.18f * t * t * t) - 0.03f, pz = z + cz * out * t * t;
                m.open = 0.35f + 0.65f * t;
                int q0 = m.corner(px - sx * hw, py, pz - sz * hw, cx * 0.4f, 0.9f, cz * 0.4f, a, t * t * 0.35f);
                int q1 = m.corner(px + sx * hw, py, pz + sz * hw, cx * 0.4f, 0.9f, cz * 0.4f, a, t * t * 0.35f);
                if (k > 0) {
                    m.tri(last0, last1, q1);
                    m.tri(last0, q1, q0);
                }
                last0 = q0;
                last1 = q1;
            }
        }
        return m;
    }

    /** Where each stands: x, y, z, its turn, its size, how brown, when it sways, spare. */
    static float[] palms(int kind) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        int k = 0;
        for (float x = Land.TOWN_EAST - 64f; x < Land.STREET_END - 2f; x += 12f, k++) {
            if (Math.abs(x) < 7f) continue;
            float z = Land.PARAPET + 5.6f;
            if (k % 3 != kind) continue;
            l.add(new float[]{x, Land.WALK, z, k * 2.1f, 0.94f + 0.2f * Noise.hash(k, 2, 3), 0f, k * 1.3f, 0f});
            Solid.post(x, z, 0.32f, Land.WALK - 1f, Land.WALK + 7.5f);
        }
        return flat(l);
    }

    static float[] bushes(int kind) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        Random r = new Random(31 + kind);
        for (int i = 0; i < 2600 && l.size() < 330; i++) {
            float x = Land.HEAD_X - 100f + 130f * r.nextFloat(), z = Land.HEAD_Z - 105f + 190f * r.nextFloat(), in = Land.inHead(x, z);
            float dx = x - Land.LIGHT_X, dz = z - Land.LIGHT_Z;
            if (in < 5.5f || in > 45f || dx * dx + dz * dz < 200f) continue;
            if (Noise.fbm(x / 14f, 3f, z / 14f, 2) < -0.05f) continue;
            l.add(new float[]{x, Land.headTop(x, z) - 0.1f, z, r.nextFloat() * 6.28f, 1f + 1.9f * r.nextFloat(), r.nextFloat() * 0.5f, r.nextFloat() * 6f, 0f});
        }
        // along the foot of the wall by the beach
        for (int i = 0; i < 60; i++) {
            float x = Land.TOWN_EAST + (Land.TOWN_WEST - Land.TOWN_EAST + 20f) * r.nextFloat(), z = Land.PARAPET - 0.9f - 1.2f * r.nextFloat();
            if (Math.abs(x) < 7f || Math.abs(x - Land.PIER_X) < 4f) continue;
            l.add(new float[]{x, Land.ground(x, z) - 0.05f, z, r.nextFloat() * 6.28f, 0.6f + 0.7f * r.nextFloat(), r.nextFloat() * 0.7f, r.nextFloat() * 6f, 0f});
        }
        // in the yards of the quarter up the hill
        for (int i = 0; i < 700; i++) {
            float x = Ways.EAST + (Ways.WEST - Ways.EAST) * r.nextFloat(), z = Land.YARD + 1.5f + (Ways.NORTH - Land.YARD) * r.nextFloat();
            if (Ways.front(x, z) < 0.9f || Solid.inside(x, z, Land.WALK, 60f) || Noise.fbm(x / 9f, 2f, z / 9f, 2) < 0.02f) continue;
            float dx = x - Quarter.vetsX, dz = z - Quarter.vetsZ;
            if (dx * dx + dz * dz < 110f) continue;
            l.add(new float[]{x, Ways.hill(x, z) - 0.08f, z, r.nextFloat() * 6.28f, 0.5f + 0.8f * r.nextFloat(), r.nextFloat() * 0.5f, r.nextFloat() * 6f, 0f});
        }
        // in the gardens past the river, at the foot of their walls
        for (int i = 0; i < 1400 && l.size() < 700; i++) {
            float x = -442f + 262f * r.nextFloat(), z = 94f + 184f * r.nextFloat();
            if (Ways.east(x, z) < -6f || Ways.front(x, z) < 0.8f || Ways.river(x, z) < 13f || Solid.inside(x, z, Land.WALK, 60f) || Noise.fbm(x / 9f, 2f, z / 9f, 2) < 0.02f) continue;
            l.add(new float[]{x, Ways.hill(x, z) - 0.08f, z, r.nextFloat() * 6.28f, 0.5f + 0.9f * r.nextFloat(), r.nextFloat() * 0.5f, r.nextFloat() * 6f, 0f});
        }
        // where the street ends and the headland has not begun
        for (int i = 0; i < 90; i++) {
            float x = Land.STREET_END + 3f + 120f * r.nextFloat(), z = Land.PARAPET + 3f + 50f * r.nextFloat();
            if (Land.inHead(x, z) > -2f) continue;
            l.add(new float[]{x, Land.ground(x, z) - 0.05f, z, r.nextFloat() * 6.28f, 0.8f + 1.6f * r.nextFloat(), r.nextFloat() * 0.6f, r.nextFloat() * 6f, 0f});
        }
        Cape.bushes(l, r);
        return flat(l);
    }

    static float[] tufts(int kind) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        Random r = new Random(77 + kind);
        for (int i = 0; i < 30000 && l.size() < 1100; i++) {
            float x = -170f + 310f * r.nextFloat(), z = Land.PARAPET - 0.6f - 13f * r.nextFloat() * r.nextFloat();
            if (Math.abs(x) < 6.4f || Noise.fbm(x / 6f, 1f, z / 5f, 2) < 0.08f || Land.inHead(x, z) > -4f) continue;
            l.add(new float[]{x, Land.ground(x, z), z, r.nextFloat() * 6.28f, 0.7f + 0.8f * r.nextFloat(), r.nextFloat(), r.nextFloat() * 6f, 0f});
        }
        Cape.tufts(l, r);
        return flat(l);
    }

    private static float[] flat(java.util.ArrayList<float[]> l) {
        float[] o = new float[l.size() * 8];
        for (int i = 0; i < l.size(); i++) System.arraycopy(l.get(i), 0, o, i * 8, 8);
        return o;
    }
}
