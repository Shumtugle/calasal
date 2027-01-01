package com.shumtugle.calasal;

/**
 * What the houses one can be in are built with: walls with holes in them, seen from within and
 * from without; things of wood and cloth; the light on it all, worked out when it is built, from
 * its lamps and through its windows, room by room. All places are in the house's own frame: along
 * the front, up from the floor, in from the front.
 */
abstract class Rooms {
    static final int FRONT = 0, BACK = 1, EAST = 2, FAR = 3;
    static final float F = Land.FRONT, W = Land.WALK;
    /** How broad it is, how deep, how thick its walls are, how high it is within. */
    final float across, back, thick, tall;
    /** Every opening: in which wall, from where to where along it, from how high to how high; whose room's, if there are several. */
    final float[][] holes;
    /** Its lamps: x, y, z, how strong; whose room's. */
    final float[][] bulbs;
    Mesh m;

    Rooms(float across, float back, float thick, float tall, float[][] holes, float[][] bulbs) {
        this.across = across;
        this.back = back;
        this.thick = thick;
        this.tall = tall;
        this.holes = holes;
        this.bulbs = bulbs;
    }

    /** Which room a place is in. */
    int room(float x, float z) { return 0; }

    /** How much of a lamp, or of an opening, comes to a place at all: of those of other rooms next to nothing. */
    float part(float[] o, boolean lamp, int in, float x, float y, float z) {
        int at = lamp ? 4 : 5;
        return o.length <= at || (int) o[at] == in ? 1f : lamp ? 0.10f : 0.12f;
    }

    /** How far in from the front an opening in it is. */
    float front(float[] o) { return 0f; }

    /** What else breaks off the strips along a wall: which wall, from where to where; null, nothing. */
    float[] kept(int wall) { return null; }

    final void block(float x0, float z0, float x1, float z1, float y0, float y1) { Solid.block(Math.min(x0, x1), F + Math.min(z0, z1), Math.max(x0, x1), F + Math.max(z0, z1), W + y0, W + y1); }

    final float glow(float x, float y, float z, float nx, float ny, float nz) {
        float g = 0.07f, ax = x + nx * 0.06f, ay = y + ny * 0.06f, az = z + nz * 0.06f;
        int in = room(x + nx * 0.12f, z + nz * 0.12f);
        for (int i = 0; i < bulbs.length; i++) {
            float dx = bulbs[i][0] - x, dy = bulbs[i][1] - y, dz = bulbs[i][2] - z, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-3f;
            g += part(bulbs[i], true, in, ax, ay, az) * bulbs[i][3] * 0.80f * (0.28f + 0.72f * Math.max(0f, (dx * nx + dy * ny + dz * nz) / d)) / (1f + 0.42f * d * d);
        }
        return Math.min(1f, g);
    }

    /** How much of the sky a face there sees through the windows, and a little of what the walls throw back. */
    final float day(float x, float y, float z, float nx, float ny, float nz) {
        float all = 0f;
        int in = room(x + nx * 0.12f, z + nz * 0.12f);
        for (int i = 0; i < holes.length; i++) {
            float[] o = holes[i];
            float part = part(o, false, in, x + nx * 0.06f, y + ny * 0.06f, z + nz * 0.06f);
            int w = (int) o[0];
            float du = (o[2] - o[1]) / 3f, dy = (o[4] - o[3]) / 2f, area = du * dy;
            for (int k = 0; k < 6; k++) {
                float u = o[1] + du * (k % 3 + 0.5f), q = o[3] + dy * (k / 3 + 0.5f);
                float px = w < 2 ? u : w == EAST ? 0.1f : across - 0.1f, pz = w == FRONT ? front(o) + 0.1f : w == BACK ? back - 0.1f : u;
                float dx = px - x, dh = q - y, dz = pz - z, d2 = dx * dx + dh * dh + dz * dz + 0.15f, d = (float) Math.sqrt(d2);
                float a = (dx * nx + dh * ny + dz * nz) / d, b = Math.abs(w < 2 ? dz : dx) / d;
                if (a > 0f) all += part * area * a * b / (3.1416f * d2);
            }
        }
        return Math.min(1f, 0.10f + 3.4f * all);
    }

    final void stuff(int layer, int color, float rough) { m.of(layer, color, rough, Mesh.ROOM); }

    final void face(float ax, float ay, float az, float ux, float uy, float uz, float vx, float vy, float vz, float cell) {
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-6f) return;
        nx /= l; ny /= l; nz /= l;
        float U = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), V = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        int n = Math.max(1, (int) Math.ceil(U / cell)), k = Math.max(1, (int) Math.ceil(V / cell)), first = m.verts;
        for (int j = 0; j <= k; j++) for (int i = 0; i <= n; i++) {
            float a = i / (float) n, b = j / (float) k, x = ax + ux * a + vx * b, y = ay + uy * a + vy * b, z = az + uz * a + vz * b;
            m.open = glow(x, y, z, nx, ny, nz);
            m.day = day(x, y, z, nx, ny, nz);
            if (m.layer == Mesh.WOOD && V > U) m.corner(x, W + y, F + z, nx, ny, nz, ay + V * b, ax + az + U * a);
            else m.corner(x, W + y, F + z, nx, ny, nz, ax + az + ay + U * a, ay + V * b);
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int q = first + j * (n + 1) + i;
            m.tri(q, q + 1, q + n + 2);
            m.tri(q, q + n + 2, q + n + 1);
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** Four corners in a plane across the house, seen from the side the way points along it. */
    final void corners(float way, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        float[] p = {ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz};
        int first = m.verts;
        for (int i = 0; i < 4; i++) {
            m.open = glow(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], 0f, 0f, way);
            m.day = day(p[i * 3], p[i * 3 + 1], p[i * 3 + 2], 0f, 0f, way);
            m.corner(p[i * 3], W + p[i * 3 + 1], F + p[i * 3 + 2], 0f, 0f, way, p[i * 3], p[i * 3 + 1]);
        }
        m.open = 1f;
        m.day = 0f;
        // which way round they are given decides which way the triangles go
        float turn = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
        if (turn * way > 0f) { m.tri(first, first + 1, first + 2); m.tri(first, first + 2, first + 3); }
        else { m.tri(first, first + 2, first + 1); m.tri(first, first + 3, first + 2); }
    }

    final void box(float x0, float y0, float z0, float x1, float y1, float z1) {
        float x = x1 - x0, y = y1 - y0, z = z1 - z0, c = 1.6f;
        face(x0, y0, z1, x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z0, -x, 0f, 0f, 0f, y, 0f, c);
        face(x1, y0, z1, 0f, 0f, -z, 0f, y, 0f, c);
        face(x0, y0, z0, 0f, 0f, z, 0f, y, 0f, c);
        face(x0, y1, z1, x, 0f, 0f, 0f, 0f, -z, c);
        if (y0 > 0.02f) face(x0, y0, z0, x, 0f, 0f, 0f, 0f, z, c);
    }

    /** A soft thing: rounded, lit as its middle is. */
    final void soft(float x, float y, float z, float hx, float hy, float hz, float sharp, int n) {
        lit(x, y + hy * 0.6f, z);
        m.stone(x, W + y, F + z, hx, hy, hz, sharp, 0f, 1, n);
        m.open = 1f;
        m.day = 0f;
    }

    final void lit(float x, float y, float z) {
        float g = 0f, d = 0f;
        for (int k = 0; k < 5; k++) {
            float a = k == 0 ? 1f : k == 1 ? -1f : 0f, b = k == 4 ? 1f : 0f, c = k == 2 ? 1f : k == 3 ? -1f : 0f;
            g += 0.2f * glow(x, y, z, a, b, c);
            d += 0.2f * day(x, y, z, a, b, c);
        }
        m.open = g;
        m.day = d;
    }

    /** A flat piece of the wall with that number: along it from u0 to u1, from y0 to y1, so deep in from its outer face; looking in, or out. */
    final void piece(int wall, float u0, float u1, float y0, float y1, float deep, boolean in, float cell) {
        float u = u1 - u0, h = y1 - y0;
        if (u < 0.01f || h < 0.01f) return;
        boolean turn = (wall == FRONT || wall == FAR) == in;
        if (wall < 2) {
            float z = wall == FRONT ? deep : back - deep;
            if (turn) face(u0, y0, z, u, 0f, 0f, 0f, h, 0f, cell); else face(u1, y0, z, -u, 0f, 0f, 0f, h, 0f, cell);
        } else {
            float x = wall == EAST ? deep : across - deep;
            if (turn) face(x, y0, u0, 0f, 0f, u, 0f, h, 0f, cell); else face(x, y0, u1, 0f, 0f, -u, 0f, h, 0f, cell);
        }
    }

    /** All of a wall that is not an opening, from so far to so far along it, up from y0 to y1. */
    final void pieces(int wall, float a, float b, float y0, float y1, float deep, boolean in, float cell) {
        float[] us = new float[holes.length * 2 + 2], ys = new float[holes.length * 2 + 2];
        int n = 0, k = 0;
        us[n++] = a;
        us[n++] = b;
        ys[k++] = y0;
        ys[k++] = y1;
        for (int i = 0; i < holes.length; i++) if (holes[i][0] == wall) {
            for (int e = 1; e < 3; e++) if (holes[i][e] > a && holes[i][e] < b) us[n++] = holes[i][e];
            for (int e = 3; e < 5; e++) if (holes[i][e] > y0 && holes[i][e] < y1) ys[k++] = holes[i][e];
        }
        java.util.Arrays.sort(us, 0, n);
        java.util.Arrays.sort(ys, 0, k);
        for (int j = 0; j + 1 < k; j++) {
            // as long pieces as may be between the holes
            float from = us[0];
            for (int i = 0; i + 1 < n; i++) {
                float u = (us[i] + us[i + 1]) * 0.5f, y = (ys[j] + ys[j + 1]) * 0.5f;
                boolean hole = false;
                for (int o = 0; o < holes.length && !hole; o++) hole = holes[o][0] == wall && u > holes[o][1] && u < holes[o][2] && y > holes[o][3] && y < holes[o][4];
                if (hole) { piece(wall, from, us[i], ys[j], ys[j + 1], deep, in, cell); from = us[i + 1]; }
            }
            piece(wall, from, us[n - 1], ys[j], ys[j + 1], deep, in, cell);
        }
    }

    /** A bar lying in the plane of a wall, so deep from its outer face, so thick. */
    final void bar(int wall, float u0, float u1, float y0, float y1, float d0, float d1) {
        if (wall == FRONT) box(u0, y0, d0, u1, y1, d1);
        else if (wall == BACK) box(u0, y0, back - d1, u1, y1, back - d0);
        else if (wall == EAST) box(d0, y0, u0, d1, y1, u1);
        else box(across - d1, y0, u0, across - d0, y1, u1);
    }

    final void band(float y0, float y1, float out) {
        solidBox(-out, y0, -out, across + out, y1, 0.01f);
        solidBox(-out, y0, back - 0.01f, across + out, y1, back + out);
        solidBox(-out, y0, 0f, 0.01f, y1, back);
        solidBox(across - 0.01f, y0, 0f, across + out, y1, back);
    }

    final void solidBox(float x0, float y0, float z0, float x1, float y1, float z1) { m.box(x0, W + y0, F + z0, x1, W + y1, F + z1); }

    /** A slab on the outside of a wall. */
    final void out(int wall, float u0, float u1, float y0, float y1, float d) {
        if (wall == FRONT) solidBox(u0, y0, -d, u1, y1, 0.01f);
        else if (wall == BACK) solidBox(u0, y0, back - 0.01f, u1, y1, back + d);
        else if (wall == EAST) solidBox(-d, y0, u0, 0.01f, y1, u1);
        else solidBox(across - 0.01f, y0, u0, across + d, y1, u1);
    }

    /** As pieces(), of a stuff for out of doors. */
    final void plain(int wall, float l, float y0, float y1) {
        int from = m.verts;
        pieces(wall, 0f, l, y0, y1, 0f, false, 99f);
        // out of doors nothing is kept from it
        for (int i = from; i < m.verts; i++) { m.v.put(i * Mesh.BYTES + 19, (byte) 255); m.v.put(i * Mesh.BYTES + 23, (byte) 0); }
    }

    /** Where a strip along a wall is broken off: by its openings that reach so low, by the hearth; in order. */
    final float[][] gaps(int wall, float y0, float y1) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        for (int i = 0; i < holes.length; i++) if (holes[i][0] == wall && holes[i][3] < y1 && holes[i][4] > y0) l.add(holes[i]);
        float[] more = kept(wall);
        if (more != null) l.add(more);
        for (int i = 0; i < l.size(); i++) for (int k = i + 1; k < l.size(); k++) if (l.get(k)[1] < l.get(i)[1]) { float[] a = l.get(i); l.set(i, l.get(k)); l.set(k, a); }
        return l.toArray(new float[0][]);
    }

    /** The four sides of a hole through a wall. */
    final void depth(int wall, float u0, float u1, float y0, float y1) {
        float t = thick, l = u1 - u0, h = y1 - y0;
        if (wall < 2) {
            float z0 = wall == FRONT ? 0f : back - t;
            face(u0, y0, z0 + t, 0f, 0f, -t, 0f, h, 0f, 0.8f);
            face(u1, y0, z0, 0f, 0f, t, 0f, h, 0f, 0.8f);
            face(u0, y0 + 0.004f, z0 + t, l, 0f, 0f, 0f, 0f, -t, 0.8f);
            face(u0, y1, z0, l, 0f, 0f, 0f, 0f, t, 0.8f);
        } else {
            float x0 = wall == EAST ? 0f : across - t;
            face(x0, y0, u0, t, 0f, 0f, 0f, h, 0f, 0.8f);
            face(x0 + t, y0, u1, -t, 0f, 0f, 0f, h, 0f, 0.8f);
            face(x0, y0, u1, t, 0f, 0f, 0f, 0f, -l, 0.8f);
            face(x0, y1, u0, t, 0f, 0f, 0f, 0f, l, 0.8f);
        }
    }

    final void lathe(float x, float z, float[] line, int n) {
        lit(x, line[1] + 0.2f, z);
        float[] l = line.clone();
        for (int i = 1; i < l.length; i += 2) l[i] += W;
        m.lathe(x, F + z, l, n);
        m.open = 1f;
        m.day = 0f;
    }

    /** A long leaf that rises and hangs over: from a place, that way round, so high, so far out. */
    final void leafy(float x, float y, float z, float way, float high, float out, float wide, int color) {
        float c = M4.cos(way), s = M4.sin(way);
        int n = 6, last = -1;
        stuff(Mesh.GRASS, color, 0.6f);
        for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {
            float u = i / (float) n, d = out * u * (0.35f + 0.65f * u), h = y + high * (float) Math.sin(1.9f * u) * 1.05f, w = wide * (float) Math.sin(3.0f * Math.min(1f, 0.12f + 0.9f * u));
            float px = x + c * d, pz = z + s * d, sg = side == 0 ? 1f : -1f;
            lit(px, h, pz);
            int a = m.corner(px - s * w, W + h + 0.02f, F + pz + c * w, c * 0.4f * sg, sg, s * 0.4f * sg, 0f, u * 3f);
            m.corner(px + s * w, W + h + 0.02f, F + pz - c * w, c * 0.4f * sg, sg, s * 0.4f * sg, 1f, u * 3f);
            if (i > 0) { m.tri(a - 2, a - 1, a + 1); m.tri(a - 2, a + 1, a); }
        }
        m.open = 1f;
        m.day = 0f;
    }

    /** In the plane v, looking that way along it: from u0 to u1, from y0 to y1. */
    final void z(float v, int way, float u0, float u1, float y0, float y1) {
        if (u1 - u0 < 0.005f || y1 - y0 < 0.005f) return;
        if (way > 0) face(u0, y0, v, u1 - u0, 0f, 0f, 0f, y1 - y0, 0f, 0.9f); else face(u1, y0, v, u0 - u1, 0f, 0f, 0f, y1 - y0, 0f, 0.9f);
    }

    /** In the plane u, likewise. */
    final void x(float u, int way, float v0, float v1, float y0, float y1) {
        if (v1 - v0 < 0.005f || y1 - y0 < 0.005f) return;
        if (way < 0) face(u, y0, v0, 0f, 0f, v1 - v0, 0f, y1 - y0, 0f, 0.9f); else face(u, y0, v1, 0f, 0f, v0 - v1, 0f, y1 - y0, 0f, 0.9f);
    }

    /** Level, looking up or down. */
    final void y(float y, boolean up, float u0, float v0, float u1, float v1, float cell) {
        if (up) face(u0, y, v1, u1 - u0, 0f, 0f, 0f, 0f, v0 - v1, cell); else face(u0, y, v0, u1 - u0, 0f, 0f, 0f, 0f, v1 - v0, cell);
    }

    /** Such a wall with holes in it, each from u to u, from y to y, in order. */
    final void holed(boolean alongU, float at, int way, float a, float b, float y0, float y1, float[]... holes) {
        float from = a;
        for (int i = 0; i <= holes.length; i++) {
            float to = i < holes.length ? holes[i][0] : b;
            if (alongU) z(at, way, from, to, y0, y1); else x(at, way, from, to, y0, y1);
            if (i == holes.length) return;
            float[] h = holes[i];
            if (alongU) { z(at, way, h[0], h[1], y0, Math.min(y1, h[2])); z(at, way, h[0], h[1], Math.max(y0, h[3]), y1); }
            else { x(at, way, h[0], h[1], y0, Math.min(y1, h[2])); x(at, way, h[0], h[1], Math.max(y0, h[3]), y1); }
            from = h[1];
        }
    }

    /** The upper part of a wall with round-headed windows in it, its stuff in hand; how deep they are, their sides with them. */
    final void rounds(float v, int way, float a, float b, float y0, float y1, float[] mid, float half, float foot, float spring, float out, int color) {
        float[][] h = new float[mid.length][];
        for (int i = 0; i < h.length; i++) h[i] = new float[]{mid[i] - half, mid[i] + half, foot, y1};
        stuff(Mesh.PLASTER, color, 0.9f);
        holed(true, v, way, a, b, y0, y1, h);
        int n = 12;
        for (float c : mid) {
            for (int k = 0; k < n; k++) {
                float p = 3.14159f * (1f - k / (float) n), q = 3.14159f * (1f - (k + 1) / (float) n);
                float ax = c + half * M4.cos(p), ay = spring + half * M4.sin(p), bx = c + half * M4.cos(q), by = spring + half * M4.sin(q);
                stuff(Mesh.PLASTER, color, 0.9f);
                corners(way, ax, ay, v, bx, by, v, bx, y1, v, ax, y1, v);
                stuff(Mesh.PLASTER, 0xF4EFE2, 0.8f);
                // a moulding round it, and its depth
                float r = half + 0.17f, cx = c + r * M4.cos(p), cy = spring + r * M4.sin(p), dx = c + r * M4.cos(q), dy = spring + r * M4.sin(q), o = v + way * 0.06f;
                corners(way, ax, ay, o, bx, by, o, dx, dy, o, cx, cy, o);
                if (way > 0) face(cx, cy, v, dx - cx, dy - cy, 0f, 0f, 0f, 0.06f, 1f); else face(dx, dy, v, cx - dx, cy - dy, 0f, 0f, 0f, -0.06f, 1f);
                if (way > 0) face(bx, by, out, ax - bx, ay - by, 0f, 0f, 0f, o - out, 1f); else face(ax, ay, out, bx - ax, by - ay, 0f, 0f, 0f, o - out, 1f);
            }
            float n0 = Math.min(v, out), n1 = Math.max(v, out);
            x(c - half, 1, n0, n1, foot, spring);
            x(c + half, -1, n0, n1, foot, spring);
            y(foot, true, c - half, n0, c + half, n1, 0.7f);
            for (int s = -1; s <= 1; s += 2) box(Math.min(c + s * half, c + s * (half + 0.17f)), foot, Math.min(v, v + way * 0.06f), Math.max(c + s * half, c + s * (half + 0.17f)), spring, Math.max(v, v + way * 0.06f));
            box(c - half - 0.25f, foot - 0.12f, Math.min(v, v + way * 0.16f), c + half + 0.25f, foot, Math.max(v, v + way * 0.16f));
        }
    }
}
