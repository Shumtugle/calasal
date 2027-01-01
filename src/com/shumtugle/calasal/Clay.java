package com.shumtugle.calasal;

/**
 * What is modelled as if of clay: a body given only by how far any place is from its surface, so that
 * one part runs into the next as flesh does. From that a skin of triangles is taken, as fine as asked,
 * which faces exactly the way the body does and so looks smooth even where it is coarse.
 */
abstract class Clay {
    /** How far a place is from the surface, meters; under 0, within. */
    abstract float at(float x, float y, float z);

    /** Its colour there, and how it takes the light: set on the mesh before the corner is laid. May give back where on its stuff that is, in o. */
    abstract void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o);

    // ---- lumps, and how they go together ----

    static float ball(float x, float y, float z, float cx, float cy, float cz, float rx, float ry, float rz) {
        x = (x - cx) / rx;
        y = (y - cy) / ry;
        z = (z - cz) / rz;
        float k = (float) Math.sqrt(x * x + y * y + z * z), a = x / rx, b = y / ry, c = z / rz, g = (float) Math.sqrt(a * a + b * b + c * c);
        return g < 1e-6f ? -Math.min(rx, Math.min(ry, rz)) : k * (k - 1f) / g;
    }

    /** From one place to another, so thick at either end. */
    static float limb(float x, float y, float z, float ax, float ay, float az, float ra, float bx, float by, float bz, float rb) {
        float ux = bx - ax, uy = by - ay, uz = bz - az, px = x - ax, py = y - ay, pz = z - az, t = (px * ux + py * uy + pz * uz) / (ux * ux + uy * uy + uz * uz);
        t = t < 0f ? 0f : t > 1f ? 1f : t;
        px -= ux * t;
        py -= uy * t;
        pz -= uz * t;
        return (float) Math.sqrt(px * px + py * py + pz * pz) - ra - (rb - ra) * t;
    }

    /** Two in one, running into each other over so much. */
    static float melt(float a, float b, float k) {
        float h = k - Math.abs(a - b);
        return h <= 0f ? Math.min(a, b) : Math.min(a, b) - h * h / (4f * k);
    }

    /** The first without the second. */
    static float carve(float a, float b, float k) { return -melt(-a, b, k); }

    static float bell(float d, float w) { d /= w; return d > 4f || d < -4f ? 0f : (float) Math.exp(-0.5f * d * d); }

    static float step(float a, float b, float x) { return Noise.step(a, b, x); }

    // ---- the skin ----

    private static final int BLOCK = 8;
    private final float[] way = new float[3], own = new float[2];

    private void facing(float x, float y, float z, float e) {
        float a = at(x + e, y, z) - at(x - e, y, z), b = at(x, y + e, z) - at(x, y - e, z), c = at(x, y, z + e) - at(x, y, z - e), l = (float) Math.sqrt(a * a + b * b + c * c);
        if (l < 1e-9f) { a = 0f; b = 1f; c = 0f; l = 1f; }
        way[0] = a / l;
        way[1] = b / l;
        way[2] = c / l;
    }

    /** A corner of its skin there, drawn onto the surface. */
    final int corner(Mesh m, float x, float y, float z, float e) {
        facing(x, y, z, e);
        float d = at(x, y, z), far = e * 2f;
        d = d > far ? far : d < -far ? -far : d;
        x -= way[0] * d;
        y -= way[1] * d;
        z -= way[2] * d;
        facing(x, y, z, e);
        float a = way[0], b = way[1], c = way[2];
        own[0] = own[1] = 0f;
        paint(m, x, y, z, a, b, c, own);
        return m.corner(x, y, z, a, b, c, own[0], own[1]);
    }

    /** All of its surface within a box, in cells of such a size. */
    final void net(Mesh m, float x0, float y0, float z0, float x1, float y1, float z1, float cell) {
        int nx = Math.max(2, (int) Math.ceil((x1 - x0) / cell)), ny = Math.max(2, (int) Math.ceil((y1 - y0) / cell)), nz = Math.max(2, (int) Math.ceil((z1 - z0) / cell)), sx = nx + 1, sy = ny + 1, sz = nz + 1;
        float[] d = new float[sx * sy * sz];
        java.util.Arrays.fill(d, Float.NaN);
        // whole blocks that are nowhere near the surface are not looked into
        for (int bz = 0; bz < nz; bz += BLOCK) for (int by = 0; by < ny; by += BLOCK) for (int bx = 0; bx < nx; bx += BLOCK) {
            float half = BLOCK * 0.5f * cell, far = at(x0 + bx * cell + half, y0 + by * cell + half, z0 + bz * cell + half);
            boolean skip = Math.abs(far) > half * 1.7321f * 1.25f + 0.004f;
            for (int k = bz; k <= Math.min(nz, bz + BLOCK); k++) for (int j = by; j <= Math.min(ny, by + BLOCK); j++) for (int i = bx; i <= Math.min(nx, bx + BLOCK); i++) {
                int o = (k * sy + j) * sx + i;
                if (skip) { if (d[o] != d[o]) d[o] = far > 0f ? 9f : -9f; }
                else if (d[o] != d[o] || d[o] == 9f || d[o] == -9f) d[o] = at(x0 + i * cell, y0 + j * cell, z0 + k * cell);
            }
        }
        int[] on = new int[nx * ny * nz];
        float e = Math.max(0.0006f, cell * 0.22f);
        for (int k = 0; k < nz; k++) for (int j = 0; j < ny; j++) for (int i = 0; i < nx; i++) {
            int o = (k * sy + j) * sx + i, in = 0;
            float ax = 0f, ay = 0f, az = 0f;
            int n = 0;
            for (int c = 0; c < 8; c++) if (d[o + (c & 1) + ((c >> 1) & 1) * sx + (c >> 2) * sx * sy] < 0f) in++;
            if (in == 0 || in == 8) continue;
            for (int c = 0; c < 8; c++) for (int b = 1; b < 8; b <<= 1) {
                if ((c & b) != 0) continue;
                int c2 = c | b;
                float p = d[o + (c & 1) + ((c >> 1) & 1) * sx + (c >> 2) * sx * sy], q = d[o + (c2 & 1) + ((c2 >> 1) & 1) * sx + (c2 >> 2) * sx * sy];
                if (p < 0f == q < 0f) continue;
                float t = Math.max(0.05f, Math.min(0.95f, p / (p - q)));
                ax += (c & 1) + (b == 1 ? t : 0f);
                ay += ((c >> 1) & 1) + (b == 2 ? t : 0f);
                az += (c >> 2) + (b == 4 ? t : 0f);
                n++;
            }
            on[(k * ny + j) * nx + i] = 1 + corner(m, x0 + (i + ax / n) * cell, y0 + (j + ay / n) * cell, z0 + (k + az / n) * cell, e);
        }
        for (int k = 0; k < nz; k++) for (int j = 0; j < ny; j++) for (int i = 0; i < nx; i++) {
            int o = (k * sy + j) * sx + i, c = (k * ny + j) * nx + i;
            boolean in = d[o] < 0f;
            if (j > 0 && k > 0 && in != d[o + 1] < 0f) four(m, in, on[c - nx - nx * ny], on[c - nx * ny], on[c], on[c - nx]);
            if (i > 0 && k > 0 && in != d[o + sx] < 0f) four(m, in, on[c - 1 - nx * ny], on[c - 1], on[c], on[c - nx * ny]);
            if (i > 0 && j > 0 && in != d[o + sx * sy] < 0f) four(m, in, on[c - 1 - nx], on[c - nx], on[c], on[c - 1]);
        }
    }

    private static void four(Mesh m, boolean out, int a, int b, int c, int d) {
        if (a == 0 || b == 0 || c == 0 || d == 0) return;
        a--; b--; c--; d--;
        if (!out) { int t = b; b = d; d = t; }
        if (apart(m, a, c) <= apart(m, b, d)) { m.tri(a, b, c); m.tri(a, c, d); } else { m.tri(a, b, d); m.tri(b, c, d); }
    }

    private static float apart(Mesh m, int a, int b) {
        float x = m.v.getFloat(a * Mesh.BYTES) - m.v.getFloat(b * Mesh.BYTES), y = m.v.getFloat(a * Mesh.BYTES + 4) - m.v.getFloat(b * Mesh.BYTES + 4), z = m.v.getFloat(a * Mesh.BYTES + 8) - m.v.getFloat(b * Mesh.BYTES + 8);
        return x * x + y * y + z * z;
    }

    // ---- how much light comes to each place of it past all the rest ----

    private static final int PIC = 144;

    /**
     * For every corner of a mesh, past the mesh itself and what else stands by it: how open it is to all
     * that lies over it and round it, into its tint's last number; whether one light from that way
     * comes to it, into its day.
     */
    static void shade(Mesh m, Mesh by, int looks, float lx, float ly, float lz) {
        float[] open = new float[m.verts], whole = new float[m.verts];
        // the one light is no point: five looks a little apart
        float[] sure = new float[m.verts];
        for (int k = 0; k < looks + 5; k++) {
            float y, r, x, z, w;
            if (k < looks) {
                // from above more than from below
                y = 1f - 1.35f * (k + 0.5f) / looks;
                r = (float) Math.sqrt(Math.max(0f, 1f - y * y));
                x = r * M4.cos(2.39996f * k);
                z = r * M4.sin(2.39996f * k);
                w = 0.75f + 0.45f * y;
            } else { float g = 1.2566f * k; x = lx + 0.05f * M4.cos(g); y = ly; z = lz + 0.05f * M4.sin(g); w = 0f; }
            float[] pic = new float[PIC * PIC];
            java.util.Arrays.fill(pic, -1e9f);
            float l = (float) Math.sqrt(x * x + y * y + z * z);
            x /= l; y /= l; z /= l;
            // right and up of a look that way
            float ax = Math.abs(y) > 0.95f ? 1f : -z, az = Math.abs(y) > 0.95f ? 0f : x, al = (float) Math.sqrt(ax * ax + az * az);
            ax /= al;
            az /= al;
            float bx = y * az, by1 = z * ax - x * az, bz = -y * ax;
            float[] box = {1e9f, 1e9f, -1e9f, -1e9f};
            float[][] at = {spots(m, ax, 0f, az, bx, by1, bz, x, y, z, box), by == null ? null : spots(by, ax, 0f, az, bx, by1, bz, x, y, z, box)};
            float size = Math.max(box[2] - box[0], box[3] - box[1]) / (PIC - 3f) + 1e-6f;
            cast(m, at[0], box, size, pic);
            if (by != null) cast(by, at[1], box, size, pic);
            for (int i = 0; i < m.verts; i++) {
                int o = i * Mesh.BYTES;
                float n = (m.v.get(o + 12) * x + m.v.get(o + 13) * y + m.v.get(o + 14) * z) / 127f;
                float e = size * 1.5f;
                float px = (at[0][i * 3] - box[0]) / size + 1f, py = (at[0][i * 3 + 1] - box[1]) / size + 1f, h = at[0][i * 3 + 2];
                // stand a little off the surface, sideways too
                px += (m.v.get(o + 12) * ax + m.v.get(o + 14) * az) / 127f * 1.2f;
                py += (m.v.get(o + 12) * bx + m.v.get(o + 13) * by1 + m.v.get(o + 14) * bz) / 127f * 1.2f;
                int ix = (int) px, iy = (int) py;
                float fx = px - ix, fy = py - iy, s = 0f;
                for (int c = 0; c < 4; c++) {
                    int qx = ix + (c & 1), qy = iy + (c >> 1);
                    float in = qx < 0 || qy < 0 || qx >= PIC || qy >= PIC || pic[qy * PIC + qx] < h + e * (1.2f + 1.5f * (1f - Math.max(0f, n))) ? 1f : 0f;
                    s += in * ((c & 1) == 0 ? 1f - fx : fx) * ((c >> 1) == 0 ? 1f - fy : fy);
                }
                if (k >= looks) sure[i] += 0.2f * s;
                else {
                    float g = w * Math.max(0f, n * 0.85f + 0.15f);
                    open[i] += g * s;
                    whole[i] += g;
                }
            }
        }
        for (int i = 0; i < m.verts; i++) m.v.put(i * Mesh.BYTES + 23, (byte) Math.round(255f * sure[i]));
        for (int i = 0; i < m.verts; i++) m.v.put(i * Mesh.BYTES + 19, (byte) Math.round(255f * Math.min(1f, whole[i] < 1e-5f ? 0.3f : open[i] / whole[i])));
    }

    private static float[] spots(Mesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float[] box) {
        float[] o = new float[m.verts * 3];
        for (int i = 0, a = 0; i < m.verts; i++, a += Mesh.BYTES) {
            float x = m.v.getFloat(a), y = m.v.getFloat(a + 4), z = m.v.getFloat(a + 8), p = x * ax + y * ay + z * az, q = x * bx + y * by + z * bz;
            o[i * 3] = p;
            o[i * 3 + 1] = q;
            o[i * 3 + 2] = x * cx + y * cy + z * cz;
            box[0] = Math.min(box[0], p);
            box[1] = Math.min(box[1], q);
            box[2] = Math.max(box[2], p);
            box[3] = Math.max(box[3], q);
        }
        return o;
    }

    private static void cast(Mesh m, float[] at, float[] box, float size, float[] pic) {
        for (int t = 0; t < m.count; t += 3) {
            int a = m.idx[t] * 3, b = m.idx[t + 1] * 3, c = m.idx[t + 2] * 3;
            float ax = (at[a] - box[0]) / size + 1f, ay = (at[a + 1] - box[1]) / size + 1f, bx = (at[b] - box[0]) / size + 1f, by = (at[b + 1] - box[1]) / size + 1f, cx = (at[c] - box[0]) / size + 1f, cy = (at[c + 1] - box[1]) / size + 1f;
            float all = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
            int x0 = (int) Math.ceil(Math.min(ax, Math.min(bx, cx))), x1 = (int) Math.max(ax, Math.max(bx, cx)), y0 = (int) Math.ceil(Math.min(ay, Math.min(by, cy))), y1 = (int) Math.max(ay, Math.max(by, cy));
            if (Math.abs(all) < 1e-9f) continue;
            for (int y = Math.max(0, y0); y <= y1 && y < PIC; y++) for (int x = Math.max(0, x0); x <= x1 && x < PIC; x++) {
                float u = ((bx - x) * (cy - y) - (by - y) * (cx - x)) / all, v = ((cx - x) * (ay - y) - (cy - y) * (ax - x)) / all, w = 1f - u - v;
                if (u < 0f || v < 0f || w < 0f) continue;
                float h = u * at[a + 2] + v * at[b + 2] + w * at[c + 2];
                if (h > pic[y * PIC + x]) pic[y * PIC + x] = h;
            }
        }
    }
}
