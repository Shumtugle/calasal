package com.shumtugle.calasal;

import java.util.Random;

/**
 * The gulls. Some go along the streets, between the roofs and those who walk below, over the houses
 * at a street's end and down into another; some go round over the sea; some sit on the eaves and are
 * off over the edge when somebody tall comes too near, and after a while come back. None of them is
 * larger than a gull is: how small it looks says how far down it is.
 */
final class Gulls {
    /** How they are drawn: so many pictures to a beat; after them, the wings held out, and one that sits. */
    static final int BEAT = 12, GLIDE = BEAT, SITS = BEAT + 1, POSES = BEAT + 2;

    private static final int WHITE = 0xF6F4EE, GREY = 0x9BA6AE, BLACK = 0x23272A, YELLOW = 0xE2A52C;
    static final int PERCHED = 0, LOW = 1, UP = 2, OVER = 3, DOWN = 4, HOME = 5, SEA = 6;
    /** The streets they use: long enough to come down into and up out of again. */
    private static final int[] STREETS = {Ways.BOULEVARD, Ways.BOULEVARD, Ways.AVENUE, Ways.THIRD, Ways.SECOND, Ways.GATES};

    private final World w;
    private final Random rnd = new Random(11);
    One[] all = {};
    /** How many cries there have been; the last one's side and nearness. */
    int cries;
    float pan, loud;
    private float quiet = 4f;
    private boolean made;
    private final float[] p = new float[4];

    Gulls(World w) { this.w = w; }

    // ---- what one looks like ----

    /** All the pictures of one: its nose along -z, its middle (or, sitting, its feet) at the origin. */
    static Mesh[] build() {
        Mesh[] o = new Mesh[POSES];
        for (int i = 0; i < BEAT; i++) {
            float t = 6.2832f * i / BEAT;
            o[i] = one(0.10f + 0.62f * M4.cos(t), -0.10f + 0.62f * M4.cos(t) + 0.45f * M4.sin(t), false);
        }
        o[GLIDE] = one(0.20f, -0.16f, false);
        o[SITS] = one(0f, 0f, true);
        return o;
    }

    private static Mesh one(float inner, float outer, boolean sits) {
        Mesh m = new Mesh();
        float[] at = new float[16];
        if (sits) { M4.place(at, 0f, 0.20f, 0f, 0f, 0.22f, 0f); m.at = at; }
        m.of(Mesh.PLASTER, WHITE, 0.9f, Mesh.CLOTH);
        // along it: where, how thick
        final float[][] l = {{-0.30f, 0.012f, 0.045f}, {-0.27f, 0.038f, 0.040f}, {-0.22f, 0.048f, 0.030f}, {-0.16f, 0.050f, 0.012f}, {-0.06f, 0.078f, 0f}, {0.06f, 0.074f, 0f}, {0.18f, 0.045f, 0.006f}, {0.27f, 0.022f, 0.012f}};
        m.skin(new Mesh.Surf() {
            public void at(float u, float v, float[] q) {
                float k = v * (l.length - 1);
                int i = Math.min(l.length - 2, (int) k);
                k -= i;
                float r = l[i][1] + (l[i + 1][1] - l[i][1]) * k, a = 6.2832f * u;
                q[0] = r * M4.cos(a);
                q[1] = l[i][2] + (l[i + 1][2] - l[i][2]) * k + r * 0.92f * M4.sin(a);
                q[2] = l[i][0] + (l[i + 1][0] - l[i][0]) * k;
            }
        }, 10, 12, 1f, 1f);
        // the tail, spread a little
        m.open = 0.95f;
        for (int s = 0; s < 2; s++) {
            float h = s == 0 ? 0.004f : -0.004f;
            if (s == 0) m.quad(-0.065f, 0.012f + h, 0.40f, 0.065f, 0.012f + h, 0.40f, 0.022f, 0.016f + h, 0.24f, -0.022f, 0.016f + h, 0.24f);
            else m.quad(0.065f, 0.012f + h, 0.40f, -0.065f, 0.012f + h, 0.40f, -0.022f, 0.016f + h, 0.24f, 0.022f, 0.016f + h, 0.24f);
        }
        m.of(Mesh.PLASTER, YELLOW, 0.6f, Mesh.CLOTH);
        m.pipe(new float[]{0f, 0.045f, -0.29f, 0.014f, 0f, 0.040f, -0.345f, 0.010f, 0f, 0.026f, -0.365f, 0.003f}, 6);
        m.of(Mesh.PLASTER, BLACK, 0.4f, Mesh.CLOTH);
        for (int s = -1; s <= 1; s += 2) m.stone(s * 0.034f, 0.054f, -0.266f, 0.006f, 0.007f, 0.007f, 2f, 0f, 1, 4);
        for (int s = -1; s <= 1; s += 2) if (sits) folded(m, s); else wing(m, s, inner, outer);
        m.at = null;
        if (sits) {
            m.of(Mesh.PLASTER, YELLOW, 0.7f, Mesh.CLOTH);
            for (int s = -1; s <= 1; s += 2) {
                m.pipe(new float[]{s * 0.030f, 0.14f, 0.02f, 0.008f, s * 0.032f, 0.01f, 0.015f, 0.007f}, 5);
                m.box(s * 0.032f - 0.022f, 0f, -0.045f, s * 0.032f + 0.022f, 0.008f, 0.025f);
            }
        }
        return m.trim();
    }

    /** A wing shut along the body: grey, black where it ends past the tail. */
    private static void folded(Mesh m, int s) {
        m.of(Mesh.PLASTER, GREY, 0.9f, Mesh.CLOTH);
        m.stone(s * 0.056f, 0.022f, 0.05f, 0.030f, 0.055f, 0.20f, 2.2f, 0f, 1, 8);
        m.of(Mesh.PLASTER, BLACK, 0.9f, Mesh.CLOTH);
        m.stone(s * 0.036f, 0.030f, 0.30f, 0.014f, 0.020f, 0.12f, 2.2f, 0f, 1, 6);
    }

    /** A wing held out: from the shoulder up so steeply, from the wrist on so. Grey over, white under, its end black. */
    private static void wing(Mesh m, int s, float inner, float outer) {
        // how far out, where it begins and ends along the body
        float[][] l = {{0.05f, -0.105f, 0.085f}, {0.20f, -0.135f, 0.070f}, {0.34f, -0.125f, 0.060f}, {0.48f, -0.065f, 0.075f}, {0.60f, 0.000f, 0.085f}, {0.70f, 0.075f, 0.100f}};
        float[][] c = new float[l.length][];
        float x = 0.05f, y = 0.035f;
        for (int i = 0; i < l.length; i++) {
            if (i > 0) {
                float d = l[i][0] - l[i - 1][0], a = i <= 2 ? inner : outer;
                x += d * M4.cos(a);
                y += d * M4.sin(a);
            }
            c[i] = new float[]{x, y, l[i][1], l[i][2]};
        }
        for (int i = 0; i + 1 < c.length; i++) {
            float[] a = c[i], b = c[i + 1];
            float ax = s * a[0], bx = s * b[0];
            for (int k = 0; k < 2; k++) {
                m.of(Mesh.PLASTER, i >= 4 ? BLACK : k == 0 ? GREY : WHITE, 0.9f, Mesh.CLOTH);
                float h = k == 0 ? 0.004f : -0.004f;
                // over it, then under it, whichever side the wing is on
                if ((s > 0) == (k == 0)) m.quad(ax, a[1] + h, a[3], bx, b[1] + h, b[3], bx, b[1] + h, b[2], ax, a[1] + h, a[2]);
                else m.quad(bx, b[1] + h, b[3], ax, a[1] + h, a[3], ax, a[1] + h, a[2], bx, b[1] + h, b[2]);
            }
        }
    }

    // ---- where they are ----

    /** One of them: the four places its way is laid through, how far it is between the middle two. */
    final class One {
        int does, line, pose = GLIDE, left;
        float x, y, z, yaw, nose, lean, v = 9f;
        /** Where it sits when it does; which way is out over the street from there. */
        float[] perch;
        private final float[][] q = new float[4][3];
        private float t, s, dir, r1, r2, beat, flaps, back, turnTo, wait;
        private boolean beats;

        boolean sits() { return does == PERCHED; }

        private void push(float px, float py, float pz) {
            float[] f = q[0];
            q[0] = q[1];
            q[1] = q[2];
            q[2] = q[3];
            q[3] = f;
            f[0] = px;
            f[1] = py;
            f[2] = pz;
        }

        private void fill() { for (int i = 0; i < 4; i++) next(); t = 0f; }

        /** How high over the street it goes there: under the roofs, over the trees and the lamps. */
        private float over() { return 13.5f + 4f * M4.sin(s * 0.031f + r1); }

        private void along(float h) {
            Ways.at(line, Math.max(0f, Math.min(Ways.length(line), s)), p);
            float a = Math.max(0f, Ways.WIDE[line] - 3.4f) * M4.sin(s * 0.043f + r2);
            push(p[0] - p[3] * a, Ways.hill(p[0], p[1]) + h, p[1] + p[2] * a);
        }

        private void into() {
            // rather a street near whoever looks, and the end of it that lies well for coming in
            float best = 1e9f, x = q[3][0], z = q[3][2];
            int old = line;
            for (int i = 0; i < 6; i++) {
                int k = STREETS[rnd.nextInt(STREETS.length)];
                float way = i % 2 == 0 ? 1f : -1f, d = 0.7f * Ways.from(k, w.x, w.z, null) + 25f * rnd.nextFloat() + (k == old ? 40f : 0f);
                Ways.at(k, way > 0f ? 14f : Ways.length(k) - 14f, p);
                float dx = p[0] - x, dz = p[1] - z, l = (float) Math.sqrt(dx * dx + dz * dz) + 1f;
                d += 0.2f * l - 45f * (dx * p[2] + dz * p[3]) * way / l;
                if (d < best) { best = d; line = k; dir = way; }
            }
            s = dir > 0f ? 14f : Ways.length(line) - 14f;
            r1 = 6.28f * rnd.nextFloat();
            r2 = 6.28f * rnd.nextFloat();
            left = 0;
        }

        /** How high is clear of everything there. */
        private float free(float px, float pz) { return Math.max(Math.max(Ways.hill(px, pz), 0f) + Aloft.CLEAR, Solid.floor(px, pz, 300f) + 6f); }

        /** The next place on its way. */
        private void next() {
            float[] e = q[3];
            if (does == SEA) {
                s += 0.42f * dir;
                float[] c = Aloft.ROUNDS[line];
                float r = c[2] * (0.75f + 0.35f * M4.sin(s * 0.37f + r1)), px = c[0] + r * M4.cos(s), pz = c[1] + r * M4.sin(s);
                push(px, Math.max(c[3] + 5f * M4.sin(s * 0.23f + r2), Solid.floor(px, pz, 200f) + 5f), pz);
                return;
            }
            if (does == HOME) {
                left--;
                float d = left == 2 ? 10f : left == 1 ? 3.6f : 0f, h = left == 2 ? 5.5f : left == 1 ? 1.3f : 0.02f;
                if (left < 0) push(perch[0] - perch[3] * 0.8f, perch[1] + 0.02f, perch[2] - perch[4] * 0.8f); else push(perch[0] + perch[3] * d, perch[1] + h, perch[2] + perch[4] * d);
                return;
            }
            if (does == OVER) {
                // toward a place before the street's end, or out before the eaves: from there it is straight in
                float gx, gz;
                boolean home = perch != null && back <= 0f;
                if (home) { gx = perch[0] + perch[3] * 44f; gz = perch[2] + perch[4] * 44f; }
                else { Ways.at(line, s, p); gx = p[0] - p[2] * dir * 40f; gz = p[1] - p[3] * dir * 40f; }
                float dx = gx - e[0], dz = gz - e[2], d = (float) Math.sqrt(dx * dx + dz * dz), h = (float) Math.atan2(e[0] - q[2][0], q[2][2] - e[2]);
                if (d < 22f + left++) {
                    does = home ? HOME : DOWN;
                    left = home ? 3 : 4;
                    if (home) { float ox = perch[0] + perch[3] * 20f, oz = perch[2] + perch[4] * 20f; push(ox, Math.max(perch[1] + 12f, Solid.floor(ox, oz, 300f) + 5f), oz); }
                    else { Ways.at(line, s, p); push(p[0] - p[2] * dir * 8f, free(p[0], p[1]), p[1] - p[3] * dir * 8f); }
                    return;
                }
                // no sharper round than wings will take it
                h += Math.max(-0.75f, Math.min(0.75f, (float) Math.IEEEremainder(Math.atan2(dx, -dz) - h, 2 * Math.PI)));
                float px = e[0] + 18f * M4.sin(h), pz = e[2] - 18f * M4.cos(h);
                push(px, Math.max(Math.max(free(px, pz), free(px + 9f * M4.sin(h), pz - 9f * M4.cos(h))) + 2.5f * M4.sin(d * 0.05f + r1), e[1] - 5f), pz);
                return;
            }
            s += 12f * dir;
            if (does == DOWN) {
                left--;
                along(Math.max(over(), Aloft.CLEAR - 4.4f * (4 - left)));
                if (left <= 0) does = LOW;
                return;
            }
            if (does == LOW) {
                along(over());
                float rest = dir > 0f ? Ways.length(line) - s : s;
                if (rest < 78f) { does = UP; left = 5; }
                return;
            }
            // up, out of the street by its own length
            left--;
            float h = Aloft.CLEAR - 4f * left;
            along(Math.max(over(), h));
            if (left <= 0) { does = OVER; into(); }
        }

        /** Off the eaves: out, down past the edge, and away along the street. */
        void off() {
            does = LOW;
            back = 50f + 60f * rnd.nextFloat();
            v = 2.5f;
            flaps = 2.4f;
            beats = true;
            line = (int) perch[5];
            float[] o = new float[1];
            Ways.from(line, perch[0], perch[2], o);
            s = o[0];
            // the way there is more of
            dir = s < Ways.length(line) * 0.5f ? 1f : -1f;
            r1 = 6.28f * rnd.nextFloat();
            r2 = 0.9f * (2f * rnd.nextFloat() - 1f);
            wait = 0f;
            float a = perch[3], b = perch[4], l = 1.6f * (2f * rnd.nextFloat() - 1f);
            push(perch[0] - a, perch[1] - 0.2f, perch[2] - b);
            push(perch[0], perch[1] + 0.12f, perch[2]);
            push(perch[0] + a * 2.3f - b * l * 0.4f, perch[1] + 0.35f, perch[2] + b * 2.3f + a * l * 0.4f);
            push(perch[0] + a * 5.0f - b * l, perch[1] - 1.4f - rnd.nextFloat(), perch[2] + b * 5.0f + a * l);
            t = 0f;
        }

        void startle() { if (sits() && wait <= 0f) wait = 0.02f + 0.7f * rnd.nextFloat(); }

        void update(float dt) {
            if (sits()) {
                pose = SITS;
                x = perch[0];
                y = perch[1];
                z = perch[2];
                nose = lean = 0f;
                // it turns its whole self, now and then
                if (rnd.nextFloat() < dt * 0.22f) turnTo = (float) Math.atan2(perch[3], -perch[4]) + 1.1f * (2f * rnd.nextFloat() - 1f);
                yaw += (float) Math.IEEEremainder(turnTo - yaw, 2 * Math.PI) * Math.min(1f, dt * 5f);
                float dx = w.x - x, dy = w.y - y, dz = w.z - z, d = dx * dx + dz * dz;
                if (w.foot && Math.abs(dy) < 5f && d < Aloft.SHY * Aloft.SHY * (w.speed > 1.5f ? 1f : 0.35f)) startle();
                // one is quicker off than another
                if (wait > 0f && (wait -= dt) <= 0f) { off(); cry(this, 0.9f); }
                return;
            }
            back -= dt;
            float[] a = q[0], b = q[1], c = q[2], e = q[3];
            float t2 = t * t, t3 = t2 * t, vx = 0f, vy = 0f, vz = 0f;
            for (int k = 0; k < 3; k++) {
                float m0 = (c[k] - a[k]) * 0.5f, m1 = (e[k] - b[k]) * 0.5f;
                float at = (2 * t3 - 3 * t2 + 1) * b[k] + (t3 - 2 * t2 + t) * m0 + (3 * t2 - 2 * t3) * c[k] + (t3 - t2) * m1;
                float go = (6 * t2 - 6 * t) * b[k] + (3 * t2 - 4 * t + 1) * m0 + (6 * t - 6 * t2) * c[k] + (3 * t2 - 2 * t) * m1;
                if (k == 0) { x = at; vx = go; } else if (k == 1) { y = at; vy = go; } else { z = at; vz = go; }
            }
            float l = (float) Math.sqrt(vx * vx + vy * vy + vz * vz), flat = (float) Math.sqrt(vx * vx + vz * vz);
            float steep = vy / Math.max(0.01f, l);
            boolean lands = does == HOME && left < 0;
            float want = lands ? 2.6f : 9.6f - 4.5f * steep;
            v += (want - v) * Math.min(1f, dt * (lands ? 2.2f : 1.3f));
            t += Math.min(0.05f, v * dt / Math.max(0.5f, l));
            if (flat > 0.01f) {
                float to = (float) Math.atan2(vx, -vz), turn = (float) Math.IEEEremainder(to - yaw, 2 * Math.PI);
                yaw += Math.max(-dt * 5f, Math.min(dt * 5f, turn * Math.min(1f, dt * 9f)));
                float bank = Math.max(-0.9f, Math.min(0.9f, turn * 9f * v / 9.81f * 0.55f));
                lean += (bank - lean) * Math.min(1f, dt * 4f);
            }
            nose += ((float) Math.atan2(vy, Math.max(0.01f, flat)) * 0.8f + (lands ? 0.5f : 0f) - nose) * Math.min(1f, dt * 5f);
            // wings: beating up a slope and when slow; between whiles they are only held out
            flaps -= dt;
            if (steep > 0.10f || v < 7f) flaps = Math.max(flaps, 0.5f);
            if (flaps < -2.5f - 3f * r1 / 6.28f) flaps = 1.1f;
            beat += dt * (v < 6f ? 4.1f : 2.9f) * BEAT;
            int i = (int) beat % BEAT;
            // from the one to the other only where the two look alike
            if (beats != flaps > 0f && (i == 3 || i == 2)) beats = flaps > 0f;
            pose = beats ? i : GLIDE;
            if (t >= 1f) {
                t -= 1f;
                if (does == HOME && left < 0) { does = PERCHED; t = 0f; turnTo = yaw; return; }
                next();
            }
        }
    }

    /** Whether any fly at this hour: not in the storm, not by night; those on the eaves sit there all the same. */
    boolean there(One g) { return Aloft.on && !w.dream.on && (g.sits() || w.mood != World.STORM && w.mood != World.NIGHT); }

    private void make() {
        made = true;
        java.util.ArrayList<One> l = new java.util.ArrayList<One>();
        for (float[] e : Aloft.perches()) {
            One g = new One();
            g.perch = e;
            g.does = PERCHED;
            g.yaw = g.turnTo = (float) Math.atan2(e[3], -e[4]);
            l.add(g);
        }
        for (int i = 0; i < Aloft.IN_TOWN; i++) {
            One g = new One();
            g.does = LOW;
            g.line = -1;
            g.into();
            // somewhere in the middle of it, not all at one end
            g.s += g.dir * (Ways.length(g.line) - 120f) * rnd.nextFloat();
            g.fill();
            l.add(g);
        }
        for (int i = 0; i < Aloft.AT_SEA; i++) {
            One g = new One();
            g.does = SEA;
            g.line = i % Aloft.ROUNDS.length;
            g.dir = i % 2 == 0 ? 1f : -1f;
            g.s = 2.3f * i;
            g.r1 = 1.7f * i;
            g.r2 = 2.9f * i;
            g.fill();
            l.add(g);
        }
        all = l.toArray(new One[0]);
    }

    /** Something struck near there: they are off. */
    void scare(float x, float y, float z, float by) {
        for (One g : all) if (g.sits() && Math.abs(g.x - x) + Math.abs(g.y - y) + Math.abs(g.z - z) < by) g.startle();
    }

    private void cry(One g, float much) {
        float dx = g.x - w.eyeX, dy = g.y - w.eyeY, dz = g.z - w.eyeZ, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d > Aloft.HEARD) return;
        loud = much / (1f + d / 12f);
        pan = M4.sin((float) Math.atan2(dx, -dz) - w.eyeYaw);
        cries++;
    }

    void update(float dt) {
        if (!Aloft.on || Town.lots == null || w.shore == null) return;
        if (!made) make();
        boolean flies = w.mood != World.STORM && w.mood != World.NIGHT;
        for (One g : all) if (flies || g.sits()) g.update(dt);
        quiet -= dt;
        if (quiet < 0f && flies && all.length > 0) {
            quiet = 5f + 14f * rnd.nextFloat();
            // the nearest of a few
            One best = null;
            float least = 1e9f;
            for (int i = 0; i < 5; i++) {
                One g = all[rnd.nextInt(all.length)];
                float d = Math.abs(g.x - w.eyeX) + Math.abs(g.z - w.eyeZ);
                if (d < least) { least = d; best = g; }
            }
            cry(best, 0.55f + 0.3f * rnd.nextFloat());
        }
    }
}
