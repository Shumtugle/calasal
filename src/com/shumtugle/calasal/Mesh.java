package com.shumtugle.calasal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Triangles being put together: each corner its place, the way it faces, its colour with how open
 * to the sky it is, what it is made of, and where on that stuff it lies (in meters).
 */
final class Mesh {
    static final int BYTES = 32;
    // what things are made of: the layers of the painted textures, in the order they are painted
    static final int SAND = 0, ROCK = 1, PAVING = 2, PLASTER = 3, ASPHALT = 4, GRASS = 5, WOOD = 6, TILES = 7, BARK = 8, GRANITE = 9;
    // how a face takes the light
    static final int DULL = 0, GLASS = 1, LAMP = 2, DIAL = 3, PAINT = 4, LEAF = 5, METAL = 6, CLOTH = 7, ROOM = 10, BULB = 11, RIVER = 12, ICE = 13;
    // and for people seen from close by, drawn by a program of their own (people.frag)
    static final int SKIN = 14, HAIR = 15, EYE = 16, WOOL = 17, SILK = 18, SEQUIN = 19, GLOSS = 20, LINEN = 21;

    interface Surf {
        /** The point at (u, v), both 0 to 1, into p. */
        void at(float u, float v, float[] p);
    }

    ByteBuffer v = ByteBuffer.allocate(1 << 15).order(ByteOrder.nativeOrder());
    int[] idx = new int[1 << 12];
    int verts, count;
    /** For a face: where each corner goes as the eyes shut, and as it smiles; three numbers and a spare one each, 127 is REACH meters. */
    byte[] alive;
    static final float REACH = 0.016f;
    // the cell a triangle is counted to goes by its own middle, or, for all of a thing, by one spot
    private float[] spots = new float[1 << 11];
    private float spotX = Float.NaN, spotZ;
    /** Once cut: runs of triangles that lie together: where each begins, how many corners, its box, its cell's middle. */
    int[] first, many;
    float[] boxes, cells;
    // what is laid next
    int layer, flag;
    float rough = 0.8f;
    private float tr = 1f, tg = 1f, tb = 1f;
    float open = 1f;
    /** For what is indoors: how much of the day comes to it through a door. */
    float day;
    /** How finely skins are laid: 1, as asked. */
    float thin = 1f;
    float[] at;                                              // where it is put; null: as it is
    private final float[] p3 = new float[3];

    Mesh of(int layer, int color, float rough, int flag) {
        this.layer = layer;
        this.rough = rough;
        this.flag = flag;
        return tint(color);
    }

    Mesh tint(int c) {
        tr = ((c >> 16) & 255) / 255f;
        tg = ((c >> 8) & 255) / 255f;
        tb = (c & 255) / 255f;
        return this;
    }

    Mesh shade(float k) {
        tr = Math.min(1f, tr * k);
        tg = Math.min(1f, tg * k);
        tb = Math.min(1f, tb * k);
        return this;
    }

    /** The last of the colour's three numbers alone: some stuffs read something else there. */
    void blue(float k) { tb = k; }

    private static byte unit(float f) { return (byte) Math.round(Math.max(0f, Math.min(1f, f)) * 255f); }

    int corner(float x, float y, float z, float nx, float ny, float nz, float u, float w) {
        if (v.remaining() < BYTES) {
            ByteBuffer b = ByteBuffer.allocate(v.capacity() < 1 << 22 ? v.capacity() * 2 : v.capacity() / 64 * 80).order(ByteOrder.nativeOrder());
            v.flip();
            b.put(v);
            v = b;
        }
        if (at != null) {
            float[] m = at;
            float X = m[0] * x + m[4] * y + m[8] * z + m[12], Y = m[1] * x + m[5] * y + m[9] * z + m[13], Z = m[2] * x + m[6] * y + m[10] * z + m[14];
            float NX = m[0] * nx + m[4] * ny + m[8] * nz, NY = m[1] * nx + m[5] * ny + m[9] * nz, NZ = m[2] * nx + m[6] * ny + m[10] * nz;
            x = X; y = Y; z = Z; nx = NX; ny = NY; nz = NZ;
        }
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-9f) { ny = 1f; l = 1f; }
        v.putFloat(x).putFloat(y).putFloat(z);
        v.put((byte) Math.round(nx / l * 127f)).put((byte) Math.round(ny / l * 127f)).put((byte) Math.round(nz / l * 127f)).put((byte) 0);
        v.put(unit(tr)).put(unit(tg)).put(unit(tb)).put(unit(open));
        v.put((byte) layer).put((byte) flag).put(unit(rough)).put(unit(day));
        v.putFloat(u).putFloat(w);
        return verts++;
    }

    void tri(int a, int b, int c) {
        if (count + 3 > idx.length) idx = java.util.Arrays.copyOf(idx, idx.length < 1 << 20 ? idx.length * 2 : idx.length / 4 * 5);
        int t = count / 3 * 2;
        if (t + 2 > spots.length) spots = java.util.Arrays.copyOf(spots, spots.length < 1 << 20 ? spots.length * 2 : spots.length / 4 * 5);
        spots[t] = spotX;
        spots[t + 1] = spotZ;
        idx[count++] = a;
        idx[count++] = b;
        idx[count++] = c;
    }

    /** What is laid from here on belongs to one spot, whole; nowhere(): each triangle to its own. */
    void spot(float x, float z) {
        spotX = at == null ? x : at[0] * x + at[8] * z + at[12];
        spotZ = at == null ? z : at[2] * x + at[10] * z + at[14];
    }

    void nowhere() { spotX = Float.NaN; }

    private static int cellOf(float v, float size) { return (int) Math.floor(v / size); }

    /** Cuts it into cells so many meters wide, so that only those in view need be drawn. */
    Mesh cut(float size) {
        int n = count / 3;
        final long[] key = new long[n];
        float[] at = new float[verts * 3];
        for (int i = 0; i < verts; i++) for (int k = 0; k < 3; k++) at[i * 3 + k] = v.getFloat(i * BYTES + k * 4);
        for (int t = 0; t < n; t++) {
            float x = spots[t * 2], z = spots[t * 2 + 1];
            if (x != x) {
                int a = idx[t * 3] * 3, b = idx[t * 3 + 1] * 3, c = idx[t * 3 + 2] * 3;
                x = (at[a] + at[b] + at[c]) / 3f;
                z = (at[a + 2] + at[b + 2] + at[c + 2]) / 3f;
            }
            // the far country in larger pieces
            boolean far = Math.abs(x) > 450f || z > 560f;
            float s = far ? 420f : size;
            key[t] = ((far ? 1L : 0L) << 60) | ((long) (cellOf(x, s) + 4096) << 44) | ((long) (cellOf(z, s) + 4096) << 28) | t;
        }
        java.util.Arrays.sort(key);
        int[] out = new int[count];
        int parts = 0;
        for (int t = 0; t < n; t++) if (t == 0 || key[t] >> 28 != key[t - 1] >> 28) parts++;
        first = new int[parts];
        many = new int[parts];
        boxes = new float[parts * 6];
        cells = new float[parts * 2];
        int p = -1;
        for (int t = 0; t < n; t++) {
            if (t == 0 || key[t] >> 28 != key[t - 1] >> 28) {
                p++;
                first[p] = t * 3;
                float s = key[t] >> 60 != 0 ? 420f : size;
                cells[p * 2] = (((key[t] >> 44) & 0xFFFF) - 4096 + 0.5f) * s;
                cells[p * 2 + 1] = (((key[t] >> 28) & 0xFFFF) - 4096 + 0.5f) * s;
                for (int k = 0; k < 3; k++) { boxes[p * 6 + k] = 1e9f; boxes[p * 6 + 3 + k] = -1e9f; }
            }
            many[p] += 3;
            int o = (int) (key[t] & 0xFFFFFFF) * 3;
            for (int k = 0; k < 3; k++) {
                int c = idx[o + k];
                out[t * 3 + k] = c;
                for (int q = 0; q < 3; q++) {
                    boxes[p * 6 + q] = Math.min(boxes[p * 6 + q], at[c * 3 + q]);
                    boxes[p * 6 + 3 + q] = Math.max(boxes[p * 6 + 3 + q], at[c * 3 + q]);
                }
            }
        }
        idx = out;
        return trim();
    }

    /** Four corners counted round against the clock as seen from the face's front. */
    void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        float ux = bx - ax, uy = by - ay, uz = bz - az, wx = dx - ax, wy = dy - ay, wz = dz - az;
        float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
        float U = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), W = (float) Math.sqrt(wx * wx + wy * wy + wz * wz);
        // laid on the stuff by where it stands, so neighbours match
        float ou, ow;
        float X = Math.abs(nx), Y = Math.abs(ny), Z = Math.abs(nz);
        if (Y >= X && Y >= Z) { ou = ax; ow = az; } else if (X >= Z) { ou = az; ow = ay; } else { ou = ax; ow = ay; }
        int a = corner(ax, ay, az, nx, ny, nz, ou, ow), b = corner(bx, by, bz, nx, ny, nz, ou + U, ow);
        int c = corner(cx, cy, cz, nx, ny, nz, ou + U, ow + W), d = corner(dx, dy, dz, nx, ny, nz, ou, ow + W);
        tri(a, b, c);
        tri(a, c, d);
    }

    void box(float x0, float y0, float z0, float x1, float y1, float z1) {
        quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    /** A smooth skin of n by m patches over a surface; its front where u crossed with v points. */
    void skin(Surf s, int n, int m, float uLong, float vLong) {
        if (thin < 1f) {
            n = Math.max(Math.min(n, 4), Math.round(n * thin));
            m = Math.max(Math.min(m, 3), Math.round(m * thin));
        }
        int base = verts;
        float[] a = new float[3], b = new float[3], c = new float[3], d = new float[3];
        float e = 0.002f;
        for (int j = 0; j <= m; j++) {
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, w = j / (float) m;
                s.at(u, w, p3);
                float x = p3[0], y = p3[1], z = p3[2];
                s.at(Math.min(1f, u + e), w, a);
                s.at(Math.max(0f, u - e), w, b);
                s.at(u, Math.min(1f, w + e), c);
                s.at(u, Math.max(0f, w - e), d);
                float ux = a[0] - b[0], uy = a[1] - b[1], uz = a[2] - b[2], wx = c[0] - d[0], wy = c[1] - d[1], wz = c[2] - d[2];
                float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
                if (nx * nx + ny * ny + nz * nz < 1e-16f) {
                    // a pole: as its neighbours face
                    float w2 = w < 0.5f ? w + 0.02f : w - 0.02f;
                    s.at(Math.min(1f, u + e), w2, a);
                    s.at(Math.max(0f, u - e), w2, b);
                    s.at(u, w2 + e, c);
                    s.at(u, w2 - e, d);
                    ux = a[0] - b[0]; uy = a[1] - b[1]; uz = a[2] - b[2]; wx = c[0] - d[0]; wy = c[1] - d[1]; wz = c[2] - d[2];
                    nx = uy * wz - uz * wy; ny = uz * wx - ux * wz; nz = ux * wy - uy * wx;
                }
                corner(x, y, z, nx, ny, nz, u * uLong, w * vLong);
            }
        }
        for (int j = 0; j < m; j++)
            for (int i = 0; i < n; i++) {
                int q = base + j * (n + 1) + i;
                tri(q, q + 1, q + n + 2);
                tri(q, q + n + 2, q + n + 1);
            }
    }

    /** Turned on a wheel round an upright at (cx, cz): the outline as radius, height pairs from the bottom up. */
    void lathe(final float cx, final float cz, final float[] outline, int sides) {
        int n = outline.length / 2;
        for (int k = 0; k + 1 < n; k++) {
            float r0 = outline[k * 2], y0 = outline[k * 2 + 1], r1 = outline[k * 2 + 2], y1 = outline[k * 2 + 3];
            float dr = r1 - r0, dy = y1 - y0, l = (float) Math.sqrt(dr * dr + dy * dy);
            if (l < 1e-6f) continue;
            int base = verts;
            for (int i = 0; i <= sides; i++) {
                float a = (float) (2 * Math.PI * i / sides), c = M4.cos(a), s = M4.sin(a);
                corner(cx + r0 * c, y0, cz + r0 * s, c * dy, -dr, s * dy, a * Math.max(r0, r1), y0);
                corner(cx + r1 * c, y1, cz + r1 * s, c * dy, -dr, s * dy, a * Math.max(r0, r1), y0 + l);
            }
            for (int i = 0; i < sides; i++) {
                int q = base + i * 2;
                tri(q, q + 1, q + 3);
                tri(q, q + 3, q + 2);
            }
        }
    }

    /** A pipe through points (x, y, z, radius each). */
    void pipe(float[] pts, int sides) {
        int n = pts.length / 4, base = verts;
        float along = 0f;
        float px = 0f, py = 0f, pz = 1f;
        for (int k = 0; k < n; k++) {
            int p = Math.max(0, k - 1) * 4, q = Math.min(n - 1, k + 1) * 4, o = k * 4;
            float dx = pts[q] - pts[p], dy = pts[q + 1] - pts[p + 1], dz = pts[q + 2] - pts[p + 2];
            float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= l; dy /= l; dz /= l;
            if (k == 0 && Math.abs(dz) > 0.9f) { px = 1f; pz = 0f; }
            float dot = px * dx + py * dy + pz * dz;
            px -= dot * dx; py -= dot * dy; pz -= dot * dz;
            float m = (float) Math.sqrt(px * px + py * py + pz * pz);
            px /= m; py /= m; pz /= m;
            float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            if (k > 0) {
                float ex = pts[o] - pts[o - 4], ey = pts[o + 1] - pts[o - 3], ez = pts[o + 2] - pts[o - 2];
                along += (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
            }
            float r = pts[o + 3];
            for (int i = 0; i <= sides; i++) {
                float a = (float) (2 * Math.PI * i / sides), c = M4.cos(a), s = M4.sin(a);
                float nx = px * c + qx * s, ny = py * c + qy * s, nz = pz * c + qz * s;
                corner(pts[o] + nx * r, pts[o + 1] + ny * r, pts[o + 2] + nz * r, nx, ny, nz, a * Math.max(r, 0.02f), along);
            }
        }
        for (int k = 0; k + 1 < n; k++)
            for (int i = 0; i < sides; i++) {
                int q = base + k * (sides + 1) + i;
                tri(q, q + 1, q + sides + 2);
                tri(q, q + sides + 2, q + sides + 1);
            }
    }

    /** A block with its edges worn round: its middle, its halves; sharp 2 a ball, 8 near a box; bumps of its own. */
    void stone(final float cx, final float cy, final float cz, final float hx, final float hy, final float hz, final float sharp, final float bumps, final int seed, int n) {
        if (bumps == 0f) {
            smooth(cx, cy, cz, hx, hy, hz, sharp, n * 2, n);
            return;
        }
        skin(new Surf() {
            public void at(float u, float w, float[] p) {
                double a = -2 * Math.PI * u, b = Math.PI * (w - 0.5);
                double x = Math.cos(b) * Math.cos(a), y = Math.sin(b), z = Math.cos(b) * Math.sin(a);
                double k = Math.pow(Math.pow(Math.abs(x), sharp) + Math.pow(Math.abs(y), sharp) + Math.pow(Math.abs(z), sharp), -1.0 / sharp);
                x *= k; y *= k; z *= k;
                float f = 1f + bumps * Noise.fbm((float) x * 1.7f + seed, (float) y * 1.7f, (float) z * 1.7f, 3);
                p[0] = cx + (float) x * hx * f;
                p[1] = cy + (float) y * hy * f;
                p[2] = cz + (float) z * hz * f;
            }
        }, n * 2, n, (hx + hz) * 3f, hy * 2.4f);
    }

    /** The same without bumps, its faces' ways worked out exactly, so it shines without a seam. */
    private void smooth(float cx, float cy, float cz, float hx, float hy, float hz, float sharp, int n, int h) {
        int base = verts;
        for (int j = 0; j <= h; j++) for (int i = 0; i <= n; i++) {
            double a = -2 * Math.PI * i / n, b = Math.PI * (j / (double) h - 0.5);
            double x = Math.cos(b) * Math.cos(a), y = Math.sin(b), z = Math.cos(b) * Math.sin(a);
            double k = Math.pow(Math.pow(Math.abs(x), sharp) + Math.pow(Math.abs(y), sharp) + Math.pow(Math.abs(z), sharp), -1.0 / sharp);
            x *= k; y *= k; z *= k;
            double q = sharp - 1;
            corner(cx + (float) x * hx, cy + (float) y * hy, cz + (float) z * hz, (float) (Math.signum(x) * Math.pow(Math.abs(x), q) / hx),
                    (float) (Math.signum(y) * Math.pow(Math.abs(y), q) / hy), (float) (Math.signum(z) * Math.pow(Math.abs(z), q) / hz), (float) x * hx + 0.3f * (float) z * hz, (float) y * hy + (float) z * hz);
        }
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int o = base + j * (n + 1) + i;
            tri(o, o + 1, o + n + 2);
            tri(o, o + n + 2, o + n + 1);
        }
    }

    /** The same, put elsewhere: turned, carried, made larger or smaller alike all ways. */
    Mesh as(ByteBuffer now) {
        Mesh o = new Mesh();
        o.verts = verts;
        o.count = count;
        o.idx = idx;
        o.spots = null;
        o.v = ByteBuffer.allocate(verts * BYTES).order(ByteOrder.nativeOrder());
        for (int i = 0; i < verts * BYTES; i++) o.v.put(i, now.get(i));
        return o;
    }

    /** The same made out from afar: what lies in one small cube becomes one corner there, and what then has no breadth is left out. */
    Mesh coarse(float cell) {
        java.util.HashMap<Long, Integer> spot = new java.util.HashMap<Long, Integer>(), same = new java.util.HashMap<Long, Integer>();
        int[] to = new int[verts];
        Mesh o = new Mesh();
        o.v = ByteBuffer.allocate(verts * BYTES).order(ByteOrder.nativeOrder());
        byte[] one = new byte[BYTES];
        for (int i = 0, a = 0; i < verts; i++, a += BYTES) {
            long x = Math.round(v.getFloat(a) / cell) + 512, y = Math.round(v.getFloat(a + 4) / cell) + 512, z = Math.round(v.getFloat(a + 8) / cell) + 512, at = x << 40 | y << 20 | z;
            Integer first = spot.get(at);
            if (first == null) spot.put(at, first = i);
            // of one colour, and looking about the same way
            long way = (v.get(a + 12) > 40 ? 2 : v.get(a + 12) < -40 ? 1 : 0) * 9 + (v.get(a + 13) > 40 ? 2 : v.get(a + 13) < -40 ? 1 : 0) * 3 + (v.get(a + 14) > 40 ? 2 : v.get(a + 14) < -40 ? 1 : 0);
            long key = (long) first << 34 | (long) ((v.get(a + 16) & 0xF8) << 7 | (v.get(a + 17) & 0xF8) << 2 | (v.get(a + 18) & 0xF8) >> 3) << 8 | way;
            Integer k = same.get(key);
            if (k == null) {
                for (int b = 0; b < BYTES; b++) one[b] = b < 12 ? v.get(first * BYTES + b) : v.get(a + b);
                o.v.put(one);
                same.put(key, k = o.verts++);
            }
            to[i] = k;
        }
        for (int i = 0; i < count; i += 3) {
            int a = to[idx[i]] * BYTES, b = to[idx[i + 1]] * BYTES, c = to[idx[i + 2]] * BYTES;
            if (!o.met(a, b) && !o.met(b, c) && !o.met(a, c)) o.tri(a / BYTES, b / BYTES, c / BYTES);
        }
        return o.trim();
    }

    private boolean met(int a, int b) { return v.getFloat(a) == v.getFloat(b) && v.getFloat(a + 4) == v.getFloat(b + 4) && v.getFloat(a + 8) == v.getFloat(b + 8); }

    /** All of it put where a matrix says. */
    Mesh put(float[] m) {
        Mesh o = new Mesh();
        o.verts = verts;
        o.count = count;
        o.idx = java.util.Arrays.copyOf(idx, count);
        o.spots = null;
        o.v = ByteBuffer.allocate(verts * BYTES).order(ByteOrder.nativeOrder());
        o.v.put(v.array(), 0, verts * BYTES);
        for (int i = 0, a = 0; i < verts; i++, a += BYTES) {
            float x = o.v.getFloat(a), y = o.v.getFloat(a + 4), z = o.v.getFloat(a + 8), nx = o.v.get(a + 12), ny = o.v.get(a + 13), nz = o.v.get(a + 14);
            o.v.putFloat(a, m[0] * x + m[4] * y + m[8] * z + m[12]).putFloat(a + 4, m[1] * x + m[5] * y + m[9] * z + m[13]).putFloat(a + 8, m[2] * x + m[6] * y + m[10] * z + m[14]);
            float ax = m[0] * nx + m[4] * ny + m[8] * nz, ay = m[1] * nx + m[5] * ny + m[9] * nz, az = m[2] * nx + m[6] * ny + m[10] * nz, l = 127f / Math.max(1e-6f, (float) Math.sqrt(ax * ax + ay * ay + az * az));
            o.v.put(a + 12, (byte) Math.round(ax * l)).put(a + 13, (byte) Math.round(ay * l)).put(a + 14, (byte) Math.round(az * l));
        }
        return o;
    }

    /** Several in one, one after another. */
    static Mesh join(Mesh[] all) {
        Mesh o = new Mesh();
        for (int i = 0; i < all.length; i++) { o.verts += all[i].verts; o.count += all[i].count; }
        o.v = ByteBuffer.allocate(o.verts * BYTES).order(ByteOrder.nativeOrder());
        o.idx = new int[o.count];
        o.spots = null;
        int base = 0, at = 0;
        for (int i = 0; i < all.length; i++) {
            Mesh a = all[i];
            o.v.put(a.v.array(), 0, a.verts * BYTES);
            for (int k = 0; k < a.count; k++) o.idx[at++] = a.idx[k] + base;
            base += a.verts;
        }
        return o;
    }

    /** Done with: only what is in it is kept. */
    Mesh trim() {
        spots = null;
        if (idx.length > count) idx = java.util.Arrays.copyOf(idx, count);
        if (v.capacity() > verts * BYTES) {
            ByteBuffer b = ByteBuffer.allocate(verts * BYTES).order(ByteOrder.nativeOrder());
            v.flip();
            b.put(v);
            v = b;
        }
        return this;
    }

    /** So many bytes of its corners from there on into b, made ready to read. */
    void corners(ByteBuffer b, int from, int n) {
        b.clear();
        b.put(v.array(), from, n);
        b.flip();
    }

    /** So many of its triangles' corners from there on into b. */
    void order(ByteBuffer b, int from, int n) {
        b.clear();
        b.asIntBuffer().put(idx, from, n);
        b.limit(n * 4);
    }
}
