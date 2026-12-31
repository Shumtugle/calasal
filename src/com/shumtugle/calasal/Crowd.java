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
    private static final int STANDS = 0, GOES = 1, CLERK = 2;
    private static final float SEEN = 75f;

    static final Folk.Look[] LOOKS = {
            // six who are known in the town: a lean one who mends things; one with a helmet; a big one in a bright vest; one with a paper bag, out of the rain; a stout one with a beard; a young one with a bag over the shoulder
            new Folk.Look(1.01f, 1.0f, 0f, 0.94f).face(0xC08A66, 0x6E6660, Folk.CURLY, 0.95f, 0.8f, 1.2f).coat(0x92764F, 0.90f, 0.55f, true).legs(0x3F3E3C, 0x3B3837, 1.04f, true, 0x5E493B, 0.17f).with(Folk.GLOVES, 0x8D7C65),
            new Folk.Look(0.96f, 0.96f, 0f, 0.93f).face(0xD8A684, 0x2A1C16, Folk.WAVY, 0.96f, 0.4f, 0.95f).coat(0x61393C, 0.92f, 0.60f, false).legs(0x343334, 0x39393B, 1.04f, true, 0x312F2D, 0.24f).with(Folk.HELMET, 0xD3CCBE),
            new Folk.Look(1.05f, 1.17f, 0.35f, 1.14f).face(0x5A3A2A, 0x16110F, Folk.SHAVED, 1.08f, 0.5f, 1.3f).coat(-1, 0f, 0f, true).legs(0x777775, 0x383D48, 1.05f, true, 0x443930, 0.18f).vest(0xB8905D).with(Folk.RADIO, 0),
            new Folk.Look(0.95f, 0.97f, 0.15f, 1.02f).face(0xD9AE92, 0x8E8A86, Folk.BOB, 1.0f, 1.0f, 1.1f).coat(0x353C4A, 0.40f, 0.30f, false).legs(0x483C3A, 0x353537, 1.35f, false, 0x503B32, 0.13f).wet(false).scarf(0x705549).with(Folk.PAPER, 0xB38C5E),
            new Folk.Look(0.99f, 1.08f, 1.0f, 1.10f).face(0xCF9A78, 0x4A3222, Folk.SHORT, 1.12f, 0.6f, 1.25f).coat(0x595A47, 0.86f, 0.75f, true).legs(0x998257, 0x4A525C, 1.05f, false, 0x58493F, 0.17f).beard(),
            new Folk.Look(0.94f, 0.94f, 0f, 0.92f).face(0x9A6444, 0x1E1412, Folk.BUN, 0.95f, 0.1f, 0.95f).coat(0x895B4B, 0.93f, 0.50f, false).legs(0xDDD8CD, 0x424347, 1.38f, false, 0x533F35, 0.13f).with(Folk.SATCHEL, 0x5F4738),
            // and others like them
            new Folk.Look(1.03f, 1.05f, 0.1f, 1.0f).face(0xE0B090, 0x7A5A38, Folk.SHORT, 1.0f, 0.3f, 1.05f).coat(0x454D52, 0.84f, 0f, false).legs(0x38383A, 0x4B4741, 1.06f, true, 0x3E3732, 0.18f),
            new Folk.Look(0.92f, 1.0f, 0.45f, 1.10f).face(0xC79274, 0xA8A29A, Folk.BOB, 1.06f, 0.9f, 1.1f).coat(0x654A4F, 0.62f, 0f, false).legs(0x38383A, 0x3B393B, 1.10f, false, 0x3F332F, 0.15f).scarf(0x838067).with(Folk.PAPER, 0xB38C5E),
            new Folk.Look(0.98f, 1.02f, 0f, 0.96f).face(0x7A4E36, 0x1A1412, Folk.CURLY, 0.98f, 0.2f, 1.1f).coat(-1, 0f, 0f, true).legs(0x7A4F48, 0x3E454F, 1.06f, false, 0x6E6763, 0.13f).with(Folk.SATCHEL, 0x4A4741),
            new Folk.Look(0.97f, 0.98f, 0f, 0.97f).face(0xE6BC9E, 0x8A5A30, Folk.WAVY, 0.97f, 0.3f, 1.0f).coat(0x978351, 0.55f, 0f, false).legs(0x38383A, 0x414A56, 1.0f, false, 0x5F3E38, 0.36f).wet(true),
            new Folk.Look(1.02f, 1.10f, 0.6f, 1.06f).face(0xD2A080, 0x9A9690, Folk.SHORT, 1.08f, 0.9f, 1.3f).coat(0x4A4441, 0.80f, 0.45f, false).legs(0x93968E, 0x423F3B, 1.06f, false, 0x39322C, 0.17f).beard(),
            new Folk.Look(1.00f, 1.04f, 0f, 1.0f).face(0xA8714E, 0x201612, Folk.SHORT, 1.0f, 0.4f, 1.15f).coat(-1, 0f, 0f, true).legs(0x58645D, 0x46423E, 1.05f, true, 0x514137, 0.18f).with(Folk.GLOVES, 0x665D4F)};
    /** The one who keeps the papers at the town hall, in a lilac cardigan. */
    private static final Folk.Look PAPERS = new Folk.Look(0.96f, 0.96f, 0.1f, 0.97f).face(0xDDAB8A, 0x5A3426, Folk.BUN, 0.97f, 0.55f, 1.0f).coat(0x9C82BE, 0.80f, 0.40f, false).legs(0xF0EAE0, 0x35343E, 1.30f, false, 0x3A2C2C, 0.12f);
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

        /** The clerk: seen only when it is called for. */
        One(Moves moves) {
            kind = CLERK;
            hood = false;
            f = new Folk(new Folk(moves, Folk.TOWN, PAPERS));
            f.gone = true;
            f.y = -90f;
        }

        One(int kind, int look, Moves moves) {
            this.kind = kind;
            int l = look % LOOKS.length;
            if (first[l] == null) first[l] = new Folk(moves, Folk.TOWN, LOOKS[l]);
            f = new Folk(first[l]);
            sway = look * 2.1f;
            hood = LOOKS[look % LOOKS.length].hood;
        }
    }

    // the first of each look, whom the others who look so are like
    private final Folk[] first = new Folk[LOOKS.length];
    final ArrayList<One> all = new ArrayList<One>();
    final One clerk;
    World w;
    private int count;
    private final float[] body = new float[5], light = new float[2];

    /** The clerk is there from now on, till seen off. */
    void clerk(float x, float z, float y, float yaw) {
        clerk.f.x = x;
        clerk.f.y = y;
        clerk.f.z = z;
        clerk.f.yaw = yaw;
        clerk.f.gone = false;
    }

    Crowd(Moves moves) {
        clerk = new One(moves);
        all.add(clerk);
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
            if (a.kind != Lot.SHORE && (a.kind != Lot.STREET || a.line != Ways.AVENUE && a.line != Ways.SECOND && a.line != Ways.BRIDGE && a.line != Ways.BOULEVARD && a.line != Ways.UPPER && a.line != Ways.HALLS) || a.hall != null && a.hall.lot == a && (a.seed & 1) == 0) continue;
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

    /** One who looks so, at the wheel of a car: from near by, and from afar. */
    Mesh[] driving(Moves moves, int look, float[] seat) {
        if (first[look] == null) first[look] = new Folk(moves, Folk.TOWN, LOOKS[look]);
        return new Mesh[]{first[look].seated(seat), first[look].speck(seat)};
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
            if (o.kind == CLERK) { keeps(f, dt); continue; }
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

    // how long one has been before the counter; what is said to one who comes for nothing
    private float before;
    private String line;

    /** She who keeps the papers: at her counter, whenever one is near enough to see it. */
    private void keeps(Folk f, float dt) {
        if (Council.lot == null || Math.abs(Council.lot.mx - w.eyeX) + Math.abs(Council.lot.mz - w.eyeZ) > 70f) { f.gone = true; before = 0f; return; }
        // the folder is given her: that is told elsewhere
        if (w.folder.phase == Folder.DONE) { before = 99f; return; }
        Lot a = Council.lot;
        if (f.gone) clerk(a.wx(Council.CLERK_U, Council.CLERK_V), a.wz(Council.CLERK_U, Council.CLERK_V), a.floor, a.yaw + 1.5708f);
        f.slack = false;
        boolean here = w.foot && Council.papers(w.x, w.y, w.z);
        // whoever comes in is looked at; else there is something to read on the counter
        if (here) f.live(dt, w.x, w.z); else f.live(dt, a.wx(3f, Council.CLERK_V + 0.5f * M4.sin(w.time * 0.13f)), a.wz(3f, Council.CLERK_V + 0.5f * M4.sin(w.time * 0.13f)));
        if (!here || w.folder.phase == Folder.BRING || !w.tale.free() || w.tale.cam != null) { if (!here && before > 0f) before = Math.max(0f, Math.min(4.5f, before) - dt * 0.4f); return; }
        if (before == 0f) line = !w.folder.done ? "sophia.hello" : w.folder.found ? "sophia.found" : "sophia.twelve";
        before += dt;
        if (line != null && before > 0.7f && before < 4.4f) w.tale.says(line, f.x, f.y + 1.9f, f.z, Math.min(1f, Math.min((before - 0.7f) * 5f, (4.4f - before) * 4f)));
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
        // round a pickup that stands there; out of the way of one that comes
        Truck c = w.cars == null ? null : w.cars.truck;
        if (c != null && c.there && p[2] != p[2] && Math.abs(c.car.y - f.y) < 2f) {
            float cx = f.x - c.car.x, cz = f.z - c.car.z, cs = M4.cos(c.car.yaw), sn = M4.sin(c.car.yaw), u = cx * cs + cz * sn, v = cx * sn - cz * cs;
            float ahead = c.drives() ? 8f + 1.4f * Math.abs(c.v) : 4.4f, wide = c.drives() ? 1.95f : 1.4f;
            if (v < ahead && v > -4.4f && Math.abs(u) < wide) {
                float side = u < 0f ? -1f : 1f, go = Math.min(wide - Math.abs(u), 2.9f * dt);
                body[0] = f.x + side * go * cs;
                body[1] = f.z + side * go * sn;
                Solid.keepOut(body, 0.28f, f.y + 0.45f, f.y + 1.7f);
                // by a wall it goes on the way it was going, and is past the sooner
                f.x = body[0];
                f.z = body[1];
            }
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
