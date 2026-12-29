package com.shumtugle.calasal;

import static android.opengl.GLES30.*;

/**
 * The trial: how long a frame takes, whole and with one thing after another left out, in three
 * places, each beside a whole one of the same moment; so that what is slow is known, not guessed. One line of it a call; the ride waits.
 */
final class Trial {
    // what may be left out
    static final int MIRROR = 1, PLANTS = 2, TOWN = 4, ROCK = 8, SEA = 16, GLOW = 32, RIDER = 64, PUDDLES = 128;
    private static final Object[][] LINES = {
            {"full, 4 samples", 1f, 4, 0}, {"full, no smoothing", 1f, 0, 0}, {"0.5, 2 samples", 0.5f, 2, 0},
            {"- mirror", 1f, 2, MIRROR}, {"- plants", 1f, 2, PLANTS}, {"- town", 1f, 2, TOWN}, {"- rock, sand", 1f, 2, ROCK}, {"- sea", 1f, 2, SEA},
            {"- glow", 1f, 2, GLOW}, {"- rider", 1f, 2, RIDER}, {"- puddles", 1f, 2, PUDDLES}, {"bare", 1f, 2, 255}};
    private static final float[][] SPOTS = {{-14f, 74f, 3.40f}, {-74f, -60f, 2.75f}, {92f, -112f, 1.35f}};
    private static final String[] NAMES = {"avenue", "pier, to the town", "sea by the falls"};
    private static final int WARM = 5, RUNS = 14;

    private final World w;
    private final Render r;
    private final StringBuilder out = new StringBuilder();
    private final float x, z, yaw;
    private int at;

    Trial(World w, Render r, String room, String walk) {
        this.w = w;
        this.r = r;
        x = w.x;
        z = w.z;
        yaw = w.yaw;
        out.append("Calasal ").append(World.VERSION).append('\n').append(glGetString(GL_RENDERER)).append('\n');
        out.append("before: ").append(r.fps).append(" fps, ").append(r.percent()).append("%").append(r.pace.half ? ", at 30" : "").append(", heat ").append(r.pace.hot < 0 ? "?" : "" + r.pace.hot).append(room).append('\n').append(walk);
        out.append(String.format(java.util.Locale.ROOT, "opening: programs %.1f s, place ready %.1f s (took %.1f), open %.1f s\n", r.programs, r.waited, r.built(), r.opened));
    }

    /** The next line; true when all are done. */
    boolean next() {
        int spot = at / LINES.length;
        if (spot >= SPOTS.length) {
            r.without = 0;
            r.patient = false;
            r.hold(0f, 0);
            r.pace.anew();
            w.put(x, z, yaw);
            return true;
        }
        Object[] l = LINES[at % LINES.length];
        if (at % LINES.length == 0) out.append("\n").append(NAMES[spot]).append(": ms (whole beside it) / ms to order it, thousands of triangles, calls\n");
        w.put(SPOTS[spot][0], SPOTS[spot][1], SPOTS[spot][2]);
        r.patient = true;
        float dt = 1f / 60f;
        boolean same = (Float) l[1] == 1f && (Integer) l[2] == 2;
        long[] whole = new long[RUNS], order = new long[RUNS], beside = new long[RUNS];
        if (same) {
            // a whole frame and one without the thing by turns: the machine tires as it goes, and tires for both
            r.hold(1f, 2);
            for (int i = -WARM; i < RUNS; i++) {
                r.without = 0;
                long a = one(dt, null);
                r.without = (Integer) l[3];
                long c = one(dt, took);
                if (i >= 0) { beside[i] = a; whole[i] = c; order[i] = took[0]; }
            }
        } else {
            r.without = 0;
            r.hold(1f, 2);
            for (int i = -WARM; i < RUNS; i++) { long a = one(dt, null); if (i >= 0) beside[i] = a; }
            r.hold((Float) l[1], (Integer) l[2]);
            for (int i = -WARM; i < RUNS; i++) { long c = one(dt, took); if (i >= 0) { whole[i] = c; order[i] = took[0]; } }
        }
        java.util.Arrays.sort(whole);
        java.util.Arrays.sort(order);
        java.util.Arrays.sort(beside);
        out.append(String.format(java.util.Locale.ROOT, "%-18s %5.1f (%5.1f) / %4.1f  %4d %4d\n", l[0], whole[RUNS / 2] / 1e6, beside[RUNS / 2] / 1e6, order[RUNS / 2] / 1e6, r.sent / 1000, r.calls));
        at++;
        return false;
    }

    private final long[] took = new long[1];

    private long one(float dt, long[] ordering) {
        w.update(dt);
        glFinish();
        long a = System.nanoTime();
        r.frame(dt);
        if (ordering != null) ordering[0] = System.nanoTime() - a;
        glFinish();
        return System.nanoTime() - a;
    }

    String told() { return out.toString(); }
}
