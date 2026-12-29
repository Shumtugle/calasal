package com.shumtugle.calasal;

/**
 * The cages that go up through the houses to the hut on the ridge. One steps in, brings the mallet
 * down on the button, the gate folds shut, the storeys go by; at the other end it folds open and
 * one is walked out. A cage waits at whichever end one is nearer to: there is one in the town that
 * can be seen at a time. A touch on the way, and one is there.
 */
final class Lift {
    private static final float FAST = 4.2f, SHUT = 0.75f, OUT = 0.55f;
    private final World w;
    /** The one ridden, or the nearest; null, none about. */
    Hall hall;
    /** How high its floor is over the house's; how far its gate stands open, 0 to 1. */
    float y, open = 1f;
    private float t, from, to, look, out;
    private int phase = -1;
    private boolean left = true;
    /** Its gate has fallen to, or its button was struck: how many times. How fast it goes, for the sound. */
    int clanks;
    float hum;
    /** Whether anyone has been up in one: it is told once how. */
    boolean known;

    Lift(World w) { this.w = w; }

    private float u() { return hall.inX(w.x, w.z); }

    private float v() { return hall.inZ(w.x, w.z); }

    /** Where the nearest is, and at which end; whether one has stepped into it. True, off it goes. */
    boolean take() {
        float best = 40f * 40f;
        Hall h = null;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall a = Hall.ALL.get(i);
            if (!a.lift) continue;
            float dx = a.lot.wx(a.kx, a.kz) - w.x, dz = a.lot.wz(a.kx, a.kz) - w.z, d = dx * dx + dz * dz;
            if (d < best) { best = d; h = a; }
        }
        if (h != hall) {
            hall = h;
            left = true;
            open = 1f;
        }
        hum = 0f;
        if (h == null) return false;
        y = w.y - h.lot.floor > h.level * 0.5f ? h.level : 0f;
        float a = Math.abs(u() - h.kx), b = Math.abs(v() - h.kz);
        if (a > 1.7f || b > 1.5f) left = true;
        // in the race over the roofs nobody is taken down who only runs through
        if (w.folder.phase == Folder.RACE && y > h.level * 0.5f && !w.feet.led()) return false;
        if (!left || a > 0.62f || b > 0.8f || Math.abs(w.y - h.lot.floor - y) > 0.5f) return false;
        left = false;
        from = y;
        to = y > 0f ? 0f : h.level;
        t = 0f;
        phase = 0;
        look = w.yaw;
        out = 0f;
        clanks++;
        w.feet.nod();
        return true;
    }

    /** Whether one is in a house with one, on the ground floor, a few steps from it. */
    boolean near() {
        if (hall == null || y > 0f || Hall.by(w.x, w.y, w.z) != hall) return false;
        return Math.abs(v() - hall.kz) < 4.5f;
    }

    /** Whether its sign is to be seen from here: at the way in from the street, at the cage from within, at the hut from the roof; where, into o. */
    boolean offered(float[] o) {
        Hall h = hall;
        if (h == null || !left) return false;
        float u = u(), v = v(), up = w.y - h.lot.floor, a, b, q;
        if (up > h.level * 0.5f) {
            if (Math.abs(up - h.level) > 2.6f) return false;
            a = h.kx - h.way * 0.9f; b = h.kz; q = h.level + 2.75f;
        } else if (Hall.by(w.x, w.y, w.z) == h) {
            a = h.kx - h.way * 0.9f; b = h.kz; q = 2.35f;
        } else {
            boolean behind = v > h.lot.deep * 0.5f;
            if (Math.abs(up) > 2f || behind && !h.through) return false;
            a = h.cx; b = behind ? h.lot.deep + 0.5f : -0.5f; q = 3.45f;
        }
        if ((u - a) * (u - a) + (v - b) * (v - b) > 11f * 11f) return false;
        o[0] = h.lot.wx(a, b);
        o[1] = h.lot.floor + q;
        o[2] = h.lot.wz(a, b);
        return true;
    }

    /** From here into the cage, place by place. */
    float[][] way() {
        Hall h = hall;
        float u = u(), v = v(), up = w.y - h.lot.floor;
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        if (up > h.level * 0.5f) l.add(new float[]{h.kx - h.way * 2.3f, h.kz});
        else {
            if (v < 0.4f) { l.add(new float[]{h.cx, -1.3f}); l.add(new float[]{h.cx, 1.2f}); }
            else if (v > h.lot.deep - 0.4f) { l.add(new float[]{h.cx, h.lot.deep + 1.3f}); l.add(new float[]{h.cx, h.lot.deep - 1.2f}); }
            l.add(new float[]{h.cx, h.kz});
        }
        l.add(new float[]{h.kx, h.kz});
        java.util.ArrayList<float[]> all = new java.util.ArrayList<float[]>();
        if (h.lot.loft) w.house.leave(all);
        for (float[] a : l) all.add(new float[]{h.lot.wx(a[0], a[1]), h.lot.wz(a[0], a[1])});
        return all.toArray(new float[0][]);
    }

    /** A place in the cage for a small one, beside the brum: x, y, z into o. */
    void corner(float[] o) {
        o[0] = hall.lot.wx(hall.kx - hall.way * 0.52f, hall.kz - 0.46f);
        o[1] = hall.lot.floor + y;
        o[2] = hall.lot.wz(hall.kx - hall.way * 0.52f, hall.kz - 0.46f);
    }

    /** Which way one looks who looks out of it. */
    float outward() { return hall.lot.yaw + (hall.way > 0f ? -1.5708f : 1.5708f); }

    /** On to the end of it at once. */
    void skip() {
        if (phase != 0 && phase != 1 || t < 0.3f && phase == 0) return;
        phase = 1;
        y = to;
        open = 0f;
    }

    /** One step of the ride; true, it is over and one stands before the gate. */
    boolean ride(float dt) {
        t += dt;
        float x = hall.lot.wx(hall.kx, hall.kz), z = hall.lot.wz(hall.kx, hall.kz);
        if (phase < 2) {
            w.x += (x - w.x) * Math.min(1f, dt * 6f);
            w.z += (z - w.z) * Math.min(1f, dt * 6f);
            // turned round on the way to face the gate
            float turn = (float) Math.IEEEremainder(outward() - w.yaw, 2 * Math.PI);
            if (t > 0.35f || phase > 0) w.yaw += turn * Math.min(1f, dt * 3.2f);
        }
        if (phase == 0) {
            open = Math.max(0f, 1f - t / 0.5f);
            w.speed = 0f;
            if (t > SHUT) { phase = 1; clanks++; }
        } else if (phase == 1) {
            float gone = Math.abs(y - from), rest = Math.abs(to - y), v = Math.min(FAST, Math.min(0.5f + 2.6f * gone, 0.35f + 2.4f * rest));
            y += Math.signum(to - y) * Math.min(rest, v * dt);
            hum = v / FAST;
            if (Math.abs(to - y) < 0.004f) {
                y = to;
                phase = 2;
                t = 0f;
                hum = 0f;
                clanks++;
                w.yaw = outward();
                w.x = x;
                w.z = z;
            }
        } else {
            open = Math.min(1f, t / OUT);
            if (t > OUT) {
                // out over the sill
                w.speed += (1.9f - w.speed) * Math.min(1f, dt * 6f);
                out += w.speed * dt;
                float a = -hall.way * out;
                w.x = hall.lot.wx(hall.kx + a, hall.kz);
                w.z = hall.lot.wz(hall.kx + a, hall.kz);
            }
        }
        w.y = hall.lot.floor + y;
        w.vx = w.vz = 0f;
        if (out > 1.75f) {
            phase = -1;
            known = true;
            return true;
        }
        return false;
    }

    private boolean above;

    /**
     * Where the eye is on the way, into o (x, y, z), and what it looks at (3 to 5): in the well, going
     * up beside the cage; for the last of it, on the roof before the hut. True: it was elsewhere just now.
     */
    boolean film(float[] o) {
        Hall h = hall;
        boolean up = y > h.level - 3.6f, cut = up != above;
        above = up;
        float s = h.way, u, v, q;
        if (up) {
            // (where rooms stand before it, from beside them)
            u = h.kx - s * (h.lot.loft ? 3.0f : 5.6f);
            v = h.kz - (h.lot.loft ? 5.0f : 2.4f);
            q = h.level + 2.7f;
        } else {
            u = h.cx + s * (Hall.HALF + 2.3f);
            v = h.w0 + 0.5f;
            q = Math.min(y + 2.05f, h.level - 2.32f - 0.7f);
        }
        o[0] = h.lot.wx(u, v);
        o[1] = h.lot.floor + q;
        o[2] = h.lot.wz(u, v);
        o[3] = up ? w.x : h.lot.wx(h.kx + s * 0.25f, h.kz);
        o[4] = up ? h.lot.floor + h.level + 1.3f : w.y + 1.45f;
        o[5] = up ? w.z : h.lot.wz(h.kx + s * 0.25f, h.kz);
        return cut;
    }

    /** Its film begins: from the side one stepped in at. */
    void begin() { above = !(y > hall.level - 3.6f); }
}
