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

    static float x(float u, float v) { return Home.lot.wx(u, v); }

    static float z(float u, float v) { return Home.lot.wz(u, v); }

    boolean in() { return w.foot && Home.in(w.x, w.y, w.z); }

    private float u() { return Home.inX(w.x, w.z); }

    private float v() { return Home.inZ(w.x, w.z); }

    // ---- where one is led ----

    /** From wherever one stands in it to a place: round the sofa, not over it. */
    float[][] way(float tu, float tv) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        float u = u(), v = v();
        // from aside: out past the beds before the wall first, then up to the door
        if (v < 0.5f && Math.abs(u - Home.DOOR) > 1.7f) {
            if (v > -2.6f) l.add(new float[]{u, -3.4f});
            l.add(new float[]{Home.DOOR, -3.4f});
        }
        if (v < 0.5f) { l.add(new float[]{Home.DOOR, -1.6f}); l.add(new float[]{Home.DOOR, 1.5f}); u = Home.DOOR; v = 1.5f; }
        // before the sofa and behind it are two rooms, as it were; between them one goes by its right end
        boolean front = v > Home.SOFA_Z + 0.6f, to = tv > Home.SOFA_Z + 0.6f, left = u < 1.8f && tu < 1.8f;
        if (front != to && !left) {
            l.add(new float[]{8.5f, front ? 5.9f : 3.0f});
            l.add(new float[]{8.5f, front ? 3.0f : 5.9f});
        }
        l.add(new float[]{tu, tv});
        float[][] o = new float[l.size()][];
        for (int i = 0; i < o.length; i++) o[i] = new float[]{x(l.get(i)[0], l.get(i)[1]), z(l.get(i)[0], l.get(i)[1])};
        return o;
    }

    void toSofa() {
        w.feet.lead(way(Home.SOFA_X + 0.2f, Home.SOFA_Z + 1.35f));
        goes = true;
    }

    void sit() {
        sits = true;
        goes = false;
        w.x = x(Home.SOFA_X + 0.1f, Home.SOFA_Z - 0.10f);
        w.z = z(Home.SOFA_X + 0.1f, Home.SOFA_Z - 0.10f);
        w.y = Home.lot.floor + Home.SEAT;
        // it looks to the hearth
        w.yaw = Home.lot.yaw + 3.14159f;
        w.speed = w.vx = w.vz = 0f;
        w.feet.sits();
        round = still = held = 0f;
    }

    void rise() {
        if (!sits) return;
        sits = false;
        w.x = x(Home.SOFA_X + 0.1f, Home.SOFA_Z + 1.25f);
        w.z = z(Home.SOFA_X + 0.1f, Home.SOFA_Z + 1.25f);
        w.y = Home.lot.floor + 0.02f;
        w.feet.place();
        w.eye.turned();
    }

    /** Set down there at once: on the sofa, or just within the door. */
    void put(boolean sofa) {
        w.foot = true;
        w.moor();
        sits = false;
        w.put(x(Home.DOOR, 1.6f), z(Home.DOOR, 1.6f), Home.lot.yaw + 3.14159f);
        w.y = Home.lot.floor + 0.02f;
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
        if (Home.lot == null) return;
        // one's own is put in its place while one is indoors
        if (in() && door < 0.05f && w.cars != null && w.cars.truck.there && !w.cars.truck.on() && !w.glass.on() && !w.cars.truck.kept()) w.cars.truck.garage();
        float dx = w.x - x(Home.DOOR, 0f), dz = w.z - z(Home.DOOR, 0f);
        boolean near = w.foot && dx * dx + dz * dz < 4.6f * 4.6f && Math.abs(w.y - Home.lot.floor) < 2.2f;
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
            float a = u() - Home.SOFA_X, b = v() - Home.SOFA_Z - 1.35f;
            if (w.feet.state == Foot.GROUND && a * a + b * b < 1.1f) sit();
        }
    }

    /** What stands before one there, told in a line: a shelf, a hearth; null, nothing. */
    String tells() {
        if (sits || !in() || w.speed > 0.4f) return null;
        float u = u(), v = v();
        if (by(u, v, Home.AT_SHELF, 1.7f)) { int k = kept(v); return k == 1 ? "hint.boards" : k == 2 ? "hint.pane" : w.hunt.done ? "hint.relic" : "hint.shelf"; }
        if (by(u, v, Home.AT_HEARTH, 1.3f)) return "hint.hearth";
        return null;
    }

    /** Which of the things on the shelf stands nearest there: 0 the board, 1 the folder, 2 the glass. */
    int kept(float v) {
        int n = 0;
        float best = Math.abs(v - Home.RELIC[2]);
        if (w.folder.done && Math.abs(v - Home.RELIC2[2]) < best) { best = Math.abs(v - Home.RELIC2[2]); n = 1; }
        if (w.glass.done && Math.abs(v - Home.RELIC3[2]) < best) n = 2;
        return n;
    }

    private static boolean by(float u, float v, float[] at, float r) { return (u - at[0]) * (u - at[0]) + (v - at[1]) * (v - at[1]) < r * r; }

    // ---- filmed ----

    private float[] look(float u, float y, float v, float tu, float ty, float tv) {
        float ax = x(u, v), az = z(u, v), dx = x(tu, tv) - ax, dz = z(tu, tv) - az;
        film[0] = ax;
        film[1] = Home.lot.floor + y;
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
            return look(9.4f - 0.6f * k, 1.05f + 0.25f * k, 8.1f - 0.2f * k, 1.0f, 0.75f + 0.25f * k, 4.2f);
        }
        float k = ease((t - 4.2f) / 9f);
        return look(7.9f - 0.5f * k, 2.45f - 0.1f * k, 8.45f - 0.1f * k, 3.5f, 0.10f + 0.15f * k, 3.4f);
    }

    /** From the window: out of it, and slowly from the sea over the town. */
    float[] window(float t) {
        float k = ease(t / 2.6f), s = ease((t - 1.8f) / 11f);
        look(3.35f, 2.3f + 1.0f * k, 2.4f - 3.1f * k, 3.35f, 2.2f + 0.6f * k, -8f);
        film[3] += -0.62f * k + 1.05f * s;
        film[4] -= 0.21f * k;
        return film;
    }
}
