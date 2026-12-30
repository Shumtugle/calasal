package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * The street lamps, each a thing by itself: it burns, or has no glass and is dark; run into, it
 * leans, falls and goes out; somebody sets it up again, or the town does so by the next hour.
 */
final class Lamps {
    static final int UP = 0, FALLS = 1, LIES = 2, RISES = 3;
    static final float HEAD = 3.98f;
    private static final float DOWN = 1.49f, LONG = 0.9f;

    static final class One {
        float x, y, z;
        /** Which of the lights on the map of them it is; along the shore, none: those are told by where they stand. */
        int light = -1;
        /** The street it stands on, how far along; along the shore, whether it is the row by the houses. */
        int line = -1;
        float s;
        boolean inner;
        float[] post;
        /** Whether there is glass in it; how bright it burns, 0 to 1. */
        boolean glass = true;
        float lit = 1f;
        int state;
        /** How far it leans, how fast it goes on so, which way. */
        float tilt, way;
        private float fast, t = 9f;

        /** To be drawn by itself, not with all the rest. */
        boolean odd() { return state != UP || !glass || lit < 0.5f; }
    }

    static final ArrayList<One> ALL = new ArrayList<One>();
    private final World w;
    /** How many times one was struck, how many times glass rang in one. */
    int rings;

    Lamps(World w) { this.w = w; }

    static One add(float x, float y, float z, float[] post) {
        One a = new One();
        a.x = x;
        a.y = y;
        a.z = z;
        a.post = post;
        ALL.add(a);
        return a;
    }

    void update(float dt) {
        for (int i = 0; i < ALL.size(); i++) {
            One a = ALL.get(i);
            boolean burns = a.glass && a.state == UP;
            if (a.state == UP && a.lit == (burns ? 1f : 0f)) continue;
            a.t += dt;
            if (a.state == FALLS) {
                a.fast += (4.6f * M4.sin(a.tilt + 0.06f) - 0.5f * a.fast) * dt;
                a.tilt += a.fast * dt;
                if (a.tilt >= DOWN) {
                    a.tilt = DOWN;
                    if (a.fast > 1.1f) { a.fast *= -0.22f; w.feet.clangs++; } else { a.state = LIES; a.fast = 0f; }
                }
            } else if (a.state == RISES) {
                float k = Math.min(1f, a.t / LONG);
                a.tilt = DOWN * (1f - k * k * (3f - 2f * k));
                if (k >= 1f) { a.state = UP; a.tilt = 0f; a.t = 0f; solid(a, true); w.feet.clangs++; }
            }
            // it takes a moment to burn steadily
            a.lit = burns ? a.t > 0.75f ? 1f : a.t < 0.12f || M4.sin(a.t * 61f) > 0.1f ? 0f : 1f : a.state == FALLS && a.t < 0.6f && a.glass && M4.sin(a.t * 47f) > 0f ? 1f : 0f;
        }
    }

    private static void solid(One a, boolean on) { a.post[4] = on ? a.y + 4.6f : -99f; }

    /** One that stands within reach of a round body there; null, none. */
    One at(float x, float z, float y, float r) {
        for (int i = 0; i < ALL.size(); i++) {
            One a = ALL.get(i);
            float dx = a.x - x, dz = a.z - z;
            if (a.state == UP && dx * dx + dz * dz < (r + 0.18f) * (r + 0.18f) && Math.abs(a.y - y) < 2f) return a;
        }
        return null;
    }

    /** Run into: over it goes, the way it was struck. */
    void strike(One a, float dirX, float dirZ, float hard) {
        a.state = FALLS;
        a.way = (float) Math.atan2(dirX, -dirZ);
        a.tilt = 0.05f;
        a.fast = Math.min(2.6f, 0.5f + 0.16f * hard);
        a.t = 0f;
        solid(a, false);
        w.feet.clangs++;
        w.log.say("a street lamp run down");
    }

    /** One that lies close by; null, none. */
    One down(float x, float z, float y, float r) {
        One o = null;
        float best = r * r;
        for (int i = 0; i < ALL.size(); i++) {
            One a = ALL.get(i);
            float dx = a.x - x, dz = a.z - z, d = dx * dx + dz * dz;
            if (a.state == LIES && d < best && Math.abs(a.y - y) < 2f) { best = d; o = a; }
        }
        return o;
    }

    void raise(One a) {
        if (a.state != LIES) return;
        a.state = RISES;
        a.t = 0f;
        w.log.say("a street lamp set up again");
    }

    /** Glass put into one: it rings, and burns. */
    void glaze(One a) {
        a.glass = true;
        a.t = 0f;
        rings++;
    }

    /** All of them as they should be, at once: those that lie; with glass, all. */
    void mend(boolean glass) {
        for (int i = 0; i < ALL.size(); i++) {
            One a = ALL.get(i);
            if (glass) a.glass = true;
            if (a.state != UP) { a.state = UP; a.tilt = a.fast = 0f; solid(a, true); }
            a.t = 9f;
        }
    }

    /** Where one is and how it leans, into o. */
    static void put(One a, float[] o) { M4.place(o, a.x, a.y, a.z, a.way, -a.tilt, 0f); }

    // ---- of what it is made ----

    /** The post with its hood; the glass by itself, burning or not. */
    static Mesh post() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.lathe(0f, 0f, new float[]{0.2f, 0f, 0.2f, 0.12f, 0.13f, 0.2f, 0.12f, 0.8f, 0.08f, 0.95f, 0.06f, 1.1f, 0.05f, 3.6f, 0.1f, 3.66f, 0.04f, 3.75f}, 12);
        m.lathe(0f, 0f, new float[]{0.2f, 4.28f, 0.26f, 4.3f, 0.12f, 4.48f, 0.03f, 4.52f, 0.03f, 4.64f, 0.0f, 4.66f}, 12);
        // the hood's two thin bars, seen when there is no glass between them
        for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{s * 0.075f, 3.72f, 0f, 0.012f, s * 0.185f, 4.3f, 0f, 0.012f}, 5);
        return m.trim();
    }

    /** Post, hood and glass from so far off that they are strokes and a spark. */
    static Mesh far() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.pipe(new float[]{0f, 0f, 0f, 0.13f, 0f, 1f, 0f, 0.07f, 0f, 3.75f, 0f, 0.06f}, 4);
        m.lathe(0f, 0f, new float[]{0.26f, 4.28f, 0f, 4.6f}, 4);
        m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
        m.lathe(0f, 0f, new float[]{0.09f, 3.75f, 0.19f, 4.28f}, 4);
        return m.trim();
    }

    static Mesh glass(boolean burns) {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, burns ? 0xFFE2B0 : 0x8E8A7C, 0.3f, burns ? Mesh.LAMP : Mesh.PAINT);
        m.lathe(0f, 0f, new float[]{0.09f, 3.75f, 0.19f, 4.28f}, 12);
        return m.trim();
    }

    /** The same glass, off its post, its foot at nought. */
    static Mesh pane() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xFFE8C4, 0.2f, Mesh.PAINT);
        m.lathe(0f, 0f, new float[]{0f, 0f, 0.09f, 0f, 0.19f, 0.53f, 0.175f, 0.53f, 0.08f, 0.02f, 0f, 0.02f}, 14);
        return m.trim();
    }
}
