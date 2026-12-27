package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * Those who live in the houses. In a storm the streets are empty, and one can see why: they stand
 * in the doorways and under the awnings and look out, or run with an umbrella from one house to the
 * next, and go up the stair at home. No one comes out of nowhere: out of a door, and in at a door.
 * They make way for a giant; those who have seen what it did for a puppy wave.
 */
final class Crowd {
    /** Standing somewhere out of the rain; on the way between two houses. */
    private static final int STANDS = 0, GOES = 1;
    private static final float SEEN = 75f;

    private static final Folk.Look[] LOOKS = {
            new Folk.Look(0x3A4E6B, 0.55f, 0x2B2D33, 0x2A2320, 0x3A2A20, 0xE0AC86, Folk.BRIM, 1.0f),
            new Folk.Look(0x7E8B4A, 0.60f, 0x4A3B30, 0x5A2F22, 0x7A4A28, 0xF0C6A4, Folk.HOOD, 0.94f),
            new Folk.Look(0xA23B34, 0.50f, 0x23262B, 0x1E1C1B, 0x201815, 0xB98058, Folk.BERET, 0.93f),
            new Folk.Look(0x8C8F94, 0.66f, 0x3C5878, 0x3A2A20, 0x9A9A98, 0xE9BC98, Folk.BRIM, 0.98f),
            new Folk.Look(0x2F6F78, 0.62f, 0x2B2D33, 0x7A2E22, 0x4A3020, 0xF0CDAE, Folk.HOOD, 0.91f),
            new Folk.Look(0xC79A6A, 0.48f, 0x3A3A40, 0x2A2320, 0x161311, 0x7E5236, Folk.BARE, 1.02f),
            new Folk.Look(0x5A4560, 0.44f, 0x1F2024, 0x1E1C1B, 0xB8895A, 0xEFC3A0, Folk.BERET, 0.92f),
            new Folk.Look(0xD07A3A, 0.64f, 0x54704A, 0x3A2A20, 0x2E2118, 0xD69F7A, Folk.HOOD, 0.88f)};
    static final int[] UMBRELLAS = {0xC23A30, 0x2C6E9A, 0xE0A92E, 0x25282E, 0x3E8C62};

    /** One of them. */
    final class One {
        final Folk f;
        final int kind;
        /** The colour of its umbrella; how far that is open, 0 to 1; where it is held. */
        int umbrella;
        float open;
        final float[] at = new float[3];
        // where it stands and which way out is; its post; or its way: x, z, and how high, or nothing for as high as the ground
        private float x, z, y, out, wave, waved = 9f, wait, sway;
        private float[] post;
        private float[][] way;
        private int to, back;
        private final boolean hood;

        One(int kind, int look, Moves moves) {
            this.kind = kind;
            int l = look % LOOKS.length;
            if (first[l] == null) first[l] = new Folk(moves, Folk.TOWN, LOOKS[l]);
            f = new Folk(first[l]);
            sway = look * 2.1f;
            hood = LOOKS[look % LOOKS.length].head == Folk.HOOD;
        }
    }

    // the first of each look, whom the others who look so are like
    private final Folk[] first = new Folk[LOOKS.length];
    final ArrayList<One> all = new ArrayList<One>();
    World w;
    private int count;
    private final float[] body = new float[5], light = new float[2];

    Crowd(Moves moves) {
        // in the doorways: a step in, by the wall, out of the way
        int look = 0;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            if ((h.lot.seed * 7 + h.lot.kind) % 5 > 2) continue;
            stand(moves, look++, h.lot, h.cx + (look % 2 == 0 ? 0.86f : -0.86f), look % 3 == 0 ? 1.55f : 1.15f);
        }
        // under the awnings, where there is no doorway close by
        float[] bays = new float[8];
        for (int i = 0; i < Town.lots.length; i++) {
            Lot a = Town.lots[i];
            if (a.kind != Lot.SHORE && (a.kind != Lot.STREET || a.line != Ways.AVENUE && a.line != Ways.SECOND && a.line != Ways.BRIDGE) || a.hall != null && a.hall.lot == a && (a.seed & 1) == 0) continue;
            int n = Town.awnings(a, bays);
            if (n == 0 || (a.seed * 3 + a.kind) % 4 > 1) continue;
            stand(moves, look++, a, bays[a.seed % n] + 0.45f, -0.72f);
            if (a.seed % 3 == 0) stand(moves, look++, a, bays[a.seed % n] - 0.42f, -0.66f);
        }
        // from house to house
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall a = Hall.ALL.get(i), best = null;
            if (!a.stair) continue;
            float d = 85f;
            for (int k = i + 1; k < Hall.ALL.size(); k++) {
                Hall b = Hall.ALL.get(k);
                if (!b.stair || b.lot.kind != a.lot.kind || b.lot.line != a.lot.line || b.lot.hand != a.lot.hand) continue;
                float e = Math.abs(along(a) - along(b));
                if (e < d && e > 14f) { d = e; best = b; }
            }
            if (best == null) continue;
            One o = new One(GOES, look++, moves);
            o.umbrella = i % UMBRELLAS.length;
            o.way = way(a, best);
            o.wait = 1f + (i * 37 % 11);
            o.to = 0;
            o.back = i % 2 == 0 ? 1 : -1;
            home(o);
            all.add(o);
        }
    }

    private void stand(Moves moves, int look, Lot a, float u, float v) {
        float x = a.wx(u, v), z = a.wz(u, v);
        if (a.kind == Lot.STREET ? Ways.open(x, z) < 2f : Math.abs(x + 58f) > 120f) return;
        One o = new One(STANDS, look, moves);
        o.x = a.wx(u, v);
        o.z = a.wz(u, v);
        o.y = Solid.floor(o.x, o.z, a.floor + 0.3f);
        o.out = a.yaw;
        o.f.x = o.x;
        o.f.y = o.y;
        o.f.z = o.z;
        o.f.yaw = a.yaw;
        all.add(o);
    }

    /** Those who stand are walked round, not through: once all else that is solid is down. */
    void settle() {
        for (int i = 0; i < all.size(); i++) {
            One o = all.get(i);
            if (o.kind != STANDS) continue;
            Solid.post(o.x, o.z, 0.2f, o.y - 0.3f, o.y + 1.7f);
            o.post = Solid.POSTS.get(Solid.POSTS.size() - 1);
        }
    }

    private static float along(Hall h) { return h.lot.kind == Lot.SHORE ? h.lot.wx(h.cx, 0f) : h.lot.along; }

    /** From the top of one house's stair down, out, along the housefronts, in at the other's and up. */
    private static float[][] way(Hall a, Hall b) {
        ArrayList<float[]> l = new ArrayList<float[]>();
        in(a, l, false);
        int n = l.size();
        float[] first = l.get(n - 1);
        ArrayList<float[]> end = new ArrayList<float[]>();
        in(b, end, true);
        float[] last = end.get(0);
        if (a.lot.kind == Lot.STREET) {
            float s0 = a.lot.along, s1 = b.lot.along, w = Ways.WIDE[a.lot.line] - 1.15f;
            float[] p = new float[4];
            int k = Math.max(2, Math.round(Math.abs(s1 - s0) / 3f));
            for (int i = 1; i < k; i++) {
                Ways.at(a.lot.line, s0 + (s1 - s0) * i / k, p);
                float x = p[0] - a.lot.hand * p[3] * w, z = p[1] + a.lot.hand * p[2] * w;
                // not back past where it came out
                if (Math.hypot(x - first[0], z - first[1]) < 2f || Math.hypot(x - last[0], z - last[1]) < 2f) continue;
                l.add(new float[]{x, z, Float.NaN});
            }
        }
        l.addAll(end);
        return l.toArray(new float[0][]);
    }

    private static void in(Hall h, ArrayList<float[]> l, boolean turned) {
        float s = h.way, x = h.cx + s * Hall.HALF, m = h.a0 + Hall.STAIR * 0.5f, f = h.lot.floor;
        float[][] p = {{x + s * (Hall.RUN + 0.62f), h.a0 + Hall.STAIR + 0.75f, f + Hall.UP}, {x + s * (Hall.RUN + 0.55f), m, f + Hall.UP}, {x + s * (Hall.RUN + 0.05f), m, f + Hall.UP}, {x + s * 0.02f, m, f}, {h.cx + s * 0.45f, h.a0, f}, {h.cx + s * 0.3f, 0.2f, f}, {h.cx, -1.15f, Float.NaN}};
        for (int i = 0; i < p.length; i++) {
            float[] q = p[turned ? p.length - 1 - i : i];
            l.add(new float[]{h.lot.wx(q[0], q[1]), h.lot.wz(q[0], q[1]), q[2]});
        }
    }

    private void home(One o) {
        float[] p = o.way[o.to];
        o.f.x = p[0];
        o.f.z = p[1];
        o.f.y = p[2];
        o.f.gone = true;
    }

    /** Whether one of these is about in such weather. */
    private boolean about(int i) { return w.mood == World.STORM || (w.mood == World.NIGHT ? i % 6 == 0 : i % 2 == 0); }

    void update(float dt) {
        count++;
        boolean storm = w.mood == World.STORM, thanks = w.tale.step >= Prologue.ASHORE && (w.tale.home || !w.tale.carried);
        for (int i = 0; i < all.size(); i++) {
            One o = all.get(i);
            Folk f = o.f;
            float ex = f.x - w.eyeX, ez = f.z - w.eyeZ, d2 = ex * ex + ez * ez;
            // a hood is for the rain
            boolean on = about(i) && (storm || !o.hood);
            float before = ex * M4.sin(w.eyeYaw) - ez * M4.cos(w.eyeYaw);
            // far off, or behind, or not its turn: it goes on, but is not laid out anew
            f.slack = d2 > SEEN * SEEN || before < -3f || d2 > 45f * 45f && (count + i) % 4 != 0 || d2 > 20f * 20f && (count + i) % 2 != 0;
            float dx = w.x - f.x, dz = w.z - f.z, d = (float) Math.sqrt(dx * dx + dz * dz);
            // a hand up for the one who went into the sea for a puppy: once as it comes by
            o.waved += dt;
            if (thanks && w.foot && d < 9f && d > 1.5f && Math.abs(w.y - f.y) < 3f && o.waved > 20f && o.kind == STANDS) o.waved = 0f;
            float up = o.waved < 2.4f ? 1f : 0f;
            f.waves += (up - f.waves) * Math.min(1f, dt * 5f);
            if (o.kind == STANDS) {
                f.gone = !on;
                o.post[4] = on ? o.y + 1.7f : -99f;
                if (!on || d2 > SEEN * SEEN) continue;
                float a = o.out + 0.55f * M4.sin(w.time * 0.21f + o.sway) + 0.25f * M4.sin(w.time * 0.57f + o.sway * 2f);
                boolean looks = d < 8f && Math.abs(w.y - f.y) < 3f;
                if (looks) f.live(dt, w.x, w.z); else f.live(dt, f.x + M4.sin(a) * 5f, f.z - M4.cos(a) * 5f);
                continue;
            }
            go(o, dt, storm, on, d2);
        }
    }

    private void go(One o, float dt, boolean storm, boolean on, float d2) {
        Folk f = o.f;
        if (f.gone) {
            if (d2 > 110f * 110f) return;
            o.wait -= dt;
            if (o.wait > 0f || !on) return;
            f.gone = false;
            o.back = o.to == 0 ? 1 : -1;
            f.y = o.way[o.to][2];
            f.yaw = (float) Math.atan2(o.way[o.to + o.back][0] - f.x, -(o.way[o.to + o.back][1] - f.z));
        }
        int next = o.to + o.back;
        float[] p = o.way[next], q = o.way[o.to];
        // to one side of the giant's way: toward the houses, or wherever there is room
        float gx = p[0], gz = p[1], dx = f.x - w.x, dz = f.z - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
        float shy = w.foot && Math.abs(w.y - f.y) < 2.5f ? Math.max(0f, 1f - d / 2.4f) : 0f;
        float fast = (storm ? 2.5f : 1.25f) * (1f - 0.55f * shy);
        // on a stair, slower
        if (p[2] == p[2] && q[2] == q[2] && Math.abs(p[2] - q[2]) > 0.5f) fast *= 0.55f;
        boolean there = f.walk(dt, gx, gz, fast);
        if (shy > 0f && p[2] != p[2]) {
            body[0] = f.x + dx / Math.max(d, 0.1f) * shy * 3.2f * dt;
            body[1] = f.z + dz / Math.max(d, 0.1f) * shy * 3.2f * dt;
            Solid.keepOut(body, 0.28f, f.y + 0.45f, f.y + 1.7f);
            f.x = body[0];
            f.z = body[1];
        }
        float rx = p[0] - q[0], rz = p[1] - q[1], l = rx * rx + rz * rz, k = l < 1e-4f ? 1f : Math.max(0f, Math.min(1f, ((f.x - q[0]) * rx + (f.z - q[1]) * rz) / l));
        float y = p[2] == p[2] && q[2] == q[2] ? q[2] + (p[2] - q[2]) * k : Solid.floor(f.x, f.z, f.y + 0.5f);
        f.y += (y - f.y) * Math.min(1f, dt * 14f);
        // near enough goes for there, on a street
        float ex = p[0] - f.x, ez = p[1] - f.z;
        if (there || p[2] != p[2] && ex * ex + ez * ez < 0.5f) {
            o.to = next;
            if (next == 0 || next == o.way.length - 1) {
                f.gone = true;
                o.wait = 4f + 9f * Noise.hash((int) (w.time * 3f), next, 17);
                f.pace = 0f;
            }
        }
        // the umbrella: up in the rain, folded indoors
        Hall h = Hall.by(f.x, f.y, f.z);
        light[0] = p[2] == p[2] && q[2] == q[2] ? 1f : 0f;
        if (h != null) h.light(f.x, f.z, light);
        float want = storm && light[0] < 0.75f ? 1f : 0f;
        o.open += (want - o.open) * Math.min(1f, dt * 5f);
        f.holds += ((storm ? 0.35f + 0.65f * want : 0f) - f.holds) * Math.min(1f, dt * 6f);
        if (!f.slack) f.hand(o.at);
    }

    /** An umbrella, its handle in the hand at 0: eight ribs, a skin between them, a point. */
    static Mesh umbrella(int color) {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0x2A2522, 0.4f, Mesh.PAINT);
        m.pipe(new float[]{0f, -0.16f, 0f, 0.012f, 0f, 0.80f, 0f, 0.007f}, 5);
        m.of(Mesh.PLASTER, 0x7A4A2A, 0.4f, Mesh.PAINT);
        m.pipe(new float[]{0f, -0.05f, 0f, 0.017f, 0f, -0.16f, 0f, 0.017f, 0.02f, -0.20f, 0f, 0.016f, 0.05f, -0.20f, 0f, 0.014f, 0.065f, -0.17f, 0f, 0.012f}, 6);
        int ribs = 8, rings = 4;
        float r = 0.62f;
        for (int i = 0; i < ribs; i++) {
            m.of(Mesh.PLASTER, i % 4 == 0 ? Town.mix(color, 0xFFFFFF, 0.10f) : color, 0.6f, Mesh.CLOTH);
            int first = m.verts, side = 4;
            for (int k = 0; k <= rings; k++) for (int j = 0; j <= side; j++) {
                float u = k / (float) rings, v = j / (float) side, a = 6.28318f * (i + v) / ribs;
                // drawn in between the ribs, the more the nearer the rim
                float sag = 4f * v * (1f - v) * u * u, q = r * u * (1f - 0.075f * sag), y = 0.78f - 0.30f * u * u - 0.02f * u + 0.035f * sag;
                m.corner(q * M4.cos(a), y, q * M4.sin(a), 0.75f * u * M4.cos(a), 1f, 0.75f * u * M4.sin(a), v, u);
            }
            for (int k = 0; k < rings; k++) for (int j = 0; j < side; j++) {
                int o = first + k * (side + 1) + j;
                m.tri(o, o + 1, o + side + 2);
                m.tri(o, o + side + 2, o + side + 1);
            }
        }
        return m.trim();
    }
}
