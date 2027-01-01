package com.shumtugle.calasal;

/**
 * What goes on in Freedie's house: its door opens to the brum alone; on the sofa one sits, looks
 * round, and lets the hours go by; at the window one looks out over the town, where work is called
 * from. The first evening ends here, and the game begins with the morning after it.
 */
final class House {
    private final World w;
    /** How far the door stands open, 0 to 1. */
    float door;
    /** Sitting on the sofa; how the eye is turned round it; how long since the finger did that. */
    boolean sits;
    float round, still;
    private float held;
    /** Slept here once: from then on it begins here. */
    boolean slept;
    private final float[] film = new float[5];
    /** How far from in front of the sofa the brum is led before it sits down. */
    private boolean goes;

    House(World w) { this.w = w; }

    static float x(float u, float v) { return Loft.lot.wx(u, v); }

    static float z(float u, float v) { return Loft.lot.wz(u, v); }

    boolean in() { return w.foot && Loft.in(w.x, w.y, w.z); }

    private float u() { return Loft.inX(w.x, w.z); }

    private float v() { return Loft.inZ(w.x, w.z); }

    // ---- where one is led ----

    /** Whether the way leads here now: a job is over, or the first evening is not. */
    boolean wanted() { return (w.tale.homing || w.tale.homebound()) && !in() && !sits; }

    /** The way home, seen from where one is: to the way in from the street, to the lift, to the door; true, there is somewhere to go. */
    boolean toward(float[] o) {
        if (Loft.lot == null || in() || sits) return false;
        Hall h = Loft.base.hall;
        if (Loft.up(w.x, w.y, w.z)) {
            // the sign on the door is close by, and says enough
            float dx = x(Loft.DOOR, 0f) - w.x, dz = z(Loft.DOOR, 0f) - w.z;
            if (dx * dx + dz * dz < 13f * 13f) return false;
            o[0] = x(Loft.DOOR, -0.3f); o[1] = Loft.lot.floor + 4.6f; o[2] = z(Loft.DOOR, -0.3f);
            return true;
        }
        if (Hall.by(w.x, w.y, w.z) == h) return false;
        float gx = Loft.base.wx(h.cx, -1.2f), gz = Loft.base.wz(h.cx, -1.2f), dx = gx - w.x, dz = gz - w.z;
        if (dx * dx + dz * dz < 10f * 10f && Math.abs(w.y - Loft.base.floor) < 2f) return false;
        w.tale.streets(gx, Loft.base.floor + 1.6f, gz, o);
        return true;
    }

    /** From wherever one stands in it to a place: round the sofa, from room to room. */
    float[][] way(float tu, float tv) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        float u = u(), v = v();
        if (!in()) {
            // on the terrace: from before the great window round the corner; past the lift; then in at the door
            if (u > Loft.WIDE - 0.2f && v > -1.2f) { l.add(new float[]{Loft.WIDE + 1.5f, v}); l.add(new float[]{Loft.WIDE + 1.5f, -1.5f}); u = Loft.WIDE; }
            if (Math.abs(u - Loft.DOOR) > 1.4f) l.add(new float[]{u > Loft.DOOR ? Loft.DOOR + 1.6f : Loft.DOOR - 1.6f, -1.5f});
            l.add(new float[]{Loft.DOOR, -1.2f});
            l.add(new float[]{Loft.DOOR - 0.2f, 1.4f});
            u = Loft.DOOR - 0.2f;
            v = 1.4f;
        }
        Loft.route(u, v, tu, tv, l);
        l.add(new float[]{tu, tv});
        float[][] o = new float[l.size()][];
        for (int i = 0; i < o.length; i++) o[i] = new float[]{x(l.get(i)[0], l.get(i)[1]), z(l.get(i)[0], l.get(i)[1])};
        return o;
    }

    /** Out of it, from wherever one stands there, to before its door: where to go by, in the world. */
    void leave(java.util.ArrayList<float[]> to) {
        if (!in()) return;
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        Loft.route(u(), v(), Loft.DOOR - 0.2f, 1.4f, l);
        l.add(new float[]{Loft.DOOR - 0.2f, 1.4f});
        l.add(new float[]{Loft.DOOR, -1.4f});
        for (float[] a : l) to.add(new float[]{x(a[0], a[1]), z(a[0], a[1])});
    }

    /** Whether one is up there while what one is out for is down in the town: then the way is the lift's; its place into o. */
    boolean down(float[] o) {
        if (!Loft.up(w.x, w.y, w.z)) return false;
        Hall h = Loft.base.hall;
        o[0] = h.lot.wx(h.kx, h.kz);
        o[1] = Loft.lot.floor + 3.4f;
        o[2] = h.lot.wz(h.kx, h.kz);
        return true;
    }

    void toSofa() {
        w.feet.lead(way(Loft.SOFA_X + 0.2f, Loft.SOFA_Z + 1.35f));
        goes = true;
    }

    void sit() {
        sits = true;
        goes = false;
        w.x = x(Loft.SOFA_X + 0.1f, Loft.SOFA_Z - 0.10f);
        w.z = z(Loft.SOFA_X + 0.1f, Loft.SOFA_Z - 0.10f);
        w.y = Loft.lot.floor + Loft.SEAT;
        // it looks to the hearth
        w.yaw = Loft.lot.yaw + 3.14159f;
        w.speed = w.vx = w.vz = 0f;
        w.feet.sits();
        round = still = held = 0f;
    }

    void rise() {
        if (!sits) return;
        sits = false;
        w.x = x(Loft.SOFA_X + 0.1f, Loft.SOFA_Z + 1.25f);
        w.z = z(Loft.SOFA_X + 0.1f, Loft.SOFA_Z + 1.25f);
        w.y = Loft.lot.floor + 0.02f;
        w.feet.place();
        w.eye.turned();
    }

    /** Set down there at once: on the sofa, or just within the door. */
    void put(boolean sofa) {
        w.foot = true;
        w.moor();
        sits = false;
        w.put(x(Loft.DOOR, 1.6f), z(Loft.DOOR, 1.6f), Loft.lot.yaw + 3.14159f);
        w.y = Loft.lot.floor + 0.02f;
        w.feet.place();
        if (sofa) sit();
        w.eye.cut();
    }

    /** The finger goes aside: the eye goes round. */
    void turn(float by) {
        round = Math.max(-1.9f, Math.min(1.9f, round + by * 1.4f));
        still = 0f;
        held = -9f;
    }

    void update(float dt) {
        if (Loft.lot == null) return;
        // one's own is put in its place while one is indoors
        if (in() && door < 0.05f && w.cars != null && w.cars.truck.there && !w.cars.truck.on() && !w.glass.on() && !w.cars.truck.kept()) w.cars.truck.garage();
        // whoever sits where there is nothing to sit on gets up
        if (w.feet.state == Foot.SITS && !sits && !w.rink.on && w.recital.phase != Recital.SEAT && w.foot && w.tale.step == Prologue.OVER) { w.log.say("sat on nothing: up"); w.feet.place(); }
        float dx = w.x - x(Loft.DOOR, 0f), dz = w.z - z(Loft.DOOR, 0f);
        boolean near = w.foot && dx * dx + dz * dz < 4.6f * 4.6f && Math.abs(w.y - Loft.lot.floor) < 2.2f;
        door += Math.max(-1.6f * dt, Math.min(2.2f * dt, (near ? 1f : 0f) - door));
        if (sits) {
            still += dt;
            if (w.feet.state != Foot.SITS) sits = false;
            // the finger held where it came down: up, and off
            else if (w.down && w.tale.free()) { held += dt; if (held > 0.32f) { rise(); w.press(w.atX, w.atY); } }
            else held = 0f;
            return;
        }
        if (goes) {
            if (w.feet.led()) return;
            goes = false;
            float a = u() - Loft.SOFA_X, b = v() - Loft.SOFA_Z - 1.35f;
            if (w.feet.state == Foot.GROUND && a * a + b * b < 1.1f) sit();
        }
    }

    /** What stands before one there, told in a line: a shelf, a hearth; null, nothing. */
    String tells() {
        if (sits || !in() || w.speed > 0.4f) return null;
        float u = u(), v = v();
        if (by(u, v, Loft.AT_SHELF, 1.7f)) { int k = kept(v); return k == 1 ? "hint.boards" : k == 2 ? "hint.pane" : k == 3 ? "hint.fuse" : w.hunt.done ? "hint.relic" : "hint.shelf"; }
        if (by(u, v, Loft.AT_HEARTH, 1.3f)) return "hint.hearth";
        return null;
    }

    /** Which of the things on the shelf stands nearest there: 0 the board, 1 the folder, 2 the glass, 3 the fuse. */
    int kept(float v) {
        int n = 0;
        float best = Math.abs(v - Loft.RELIC[2]);
        if (w.folder.done && Math.abs(v - Loft.RELIC2[2]) < best) { best = Math.abs(v - Loft.RELIC2[2]); n = 1; }
        if (w.glass.done && Math.abs(v - Loft.RELIC3[2]) < best) { best = Math.abs(v - Loft.RELIC3[2]); n = 2; }
        if (w.recital.done && Math.abs(v - Loft.RELIC4[2]) < best) n = 3;
        return n;
    }

    private static boolean by(float u, float v, float[] at, float r) { return (u - at[0]) * (u - at[0]) + (v - at[1]) * (v - at[1]) < r * r; }

    // ---- filmed ----

    private float[] look(float u, float y, float v, float tu, float ty, float tv) {
        float ax = x(u, v), az = z(u, v), dx = x(tu, tv) - ax, dz = z(tu, tv) - az;
        film[0] = ax;
        film[1] = Loft.lot.floor + y;
        film[2] = az;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.06f;
        return film;
    }

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    /** The first morning: the light on the floor; then the brum on the sofa, the town and the sea behind it. */
    float[] morning(float t) {
        if (t < 4.2f) {
            float k = ease(t / 5f);
            return look(6.1f + 0.3f * k, 1.05f + 0.25f * k, 8.3f - 0.4f * k, 11.6f, 0.65f + 0.25f * k, 3.6f);
        }
        float k = ease((t - 4.2f) / 9f);
        return look(7.1f + 0.4f * k, 2.35f - 0.1f * k, 8.3f - 0.2f * k, 11.2f, 0.75f + 0.1f * k, 3.4f);
    }

    /** From the window: out of it, and slowly over the town to the sea. */
    float[] window(float t) {
        float k = ease(t / 2.6f), s = ease((t - 1.8f) / 11f);
        look(10.9f + 5.5f * k, 2.0f + 0.9f * k, 5.4f - 0.6f * k, 24f, 1.6f + 0.6f * k, 5.0f);
        film[3] += 0.30f * k - 1.15f * s;
        film[4] -= 0.12f * k;
        return film;
    }

    /** How long the round of the rooms takes, once the car has stopped. */
    static final float ROUND = 21.5f;
    private static final float[] SHOTS = {0f, 4.6f, 9.0f, 12.4f, 15.4f, 18.4f};

    /** Shown for the first time: up the front of the house; the hall; the kitchen; the bath; the terrace; from over the ring on the roof. True: a new look. */
    boolean shows(float t, float[] o) {
        int k = SHOTS.length - 1;
        while (t < SHOTS[k]) k--;
        float s = t - SHOTS[k], e = ease(s / ((k + 1 < SHOTS.length ? SHOTS[k + 1] : ROUND) - SHOTS[k] + 0.6f));
        if (k == 0) {
            // from the pavement over the way, up it goes
            Lot b = Loft.base;
            float u = 9f - 4f * e, v = -16f + 1f * e, y = 1.8f + 31f * e, x = b.wx(u, v), z = b.wz(u, v), dx = b.wx(12.5f, 6f) - x, dz = b.wz(12.5f, 6f) - z;
            film[0] = x;
            film[1] = b.floor + y;
            film[2] = z;
            film[3] = (float) Math.atan2(dx, -dz);
            film[4] = (float) Math.atan2(5.5f + 19.5f * e - y, Math.sqrt(dx * dx + dz * dz)) - 0.05f;
        } else if (k == 1) look(7.0f - 0.7f * e, 2.0f, 0.9f + 0.9f * e, 11.2f, 1.35f, 7.4f);
        else if (k == 2) look(6.0f + 0.3f * e, 1.95f, 10.4f + 0.5f * e, 10.8f, 1.05f, 14.2f);
        else if (k == 3) look(4.3f - 0.2f * e, 1.9f, 9.5f - 0.2f * e, 1.7f, 1.15f, 6.6f);
        else if (k == 4) look(13.7f, 1.9f, 0.4f + 1.6f * e, 14.6f, 1.25f, 9.5f);
        else look(17.0f - 1.0f * e, 9.0f + 2.5f * e, -6.0f - 2.0f * e, 6.0f, 3.2f, 8.5f);
        System.arraycopy(film, 0, o, 0, 5);
        boolean cut = k != shown;
        shown = k;
        return cut;
    }

    private int shown = -1;
}
