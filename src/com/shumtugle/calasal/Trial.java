package com.shumtugle.calasal;

import static android.opengl.GLES30.*;

/**
 * The trial: how long a frame takes, whole and with one thing after another left out, in two
 * places; so that what is slow is known, not guessed. One line of it a call; the ride waits.
 */
final class Trial {
    // what may be left out
    static final int MIRROR = 1, PLANTS = 2, TOWN = 4, ROCK = 8, SEA = 16, GLOW = 32, RIDER = 64;
    private static final Object[][] LINES = {
            {"full, 4 samples", 1f, 4, 0}, {"full, 2 samples", 1f, 2, 0}, {"full, no smoothing", 1f, 0, 0}, {"0.7, 2 samples", 0.7f, 2, 0}, {"0.5, 2 samples", 0.5f, 2, 0},
            {"- mirror", 1f, 2, MIRROR}, {"- plants", 1f, 2, PLANTS}, {"- town", 1f, 2, TOWN}, {"- rock, sand", 1f, 2, ROCK}, {"- sea", 1f, 2, SEA},
            {"- glow", 1f, 2, GLOW}, {"- rider", 1f, 2, RIDER}, {"bare", 1f, 2, 127}};
    private static final float[][] SPOTS = {{-14f, 74f, 3.40f}, {-74f, -60f, 2.75f}, {92f, -112f, 1.35f}};
    private static final String[] NAMES = {"avenue", "pier, to the town", "sea by the falls"};
    private static final int WARM = 5, RUNS = 18;

    private final World w;
    private final Render r;
    private final StringBuilder out = new StringBuilder();
    private final float x, z, yaw;
    private int at;

    Trial(World w, Render r) {
        this.w = w;
        this.r = r;
        x = w.x;
        z = w.z;
        yaw = w.yaw;
        out.append("Calasal ").append(World.VERSION).append('\n').append(glGetString(GL_RENDERER)).append('\n');
        out.append("before: ").append(r.fps).append(" fps, ").append(r.percent()).append("%\n");
    }

    /** The next line; true when all are done. */
    boolean next() {
        int spot = at / LINES.length;
        if (spot >= SPOTS.length) {
            r.without = 0;
            r.hold(0f, 0);
            w.put(x, z, yaw);
            return true;
        }
        Object[] l = LINES[at % LINES.length];
        if (at % LINES.length == 0) out.append("\n").append(NAMES[spot]).append(": ms whole / ms to order it, thousands of triangles\n");
        w.put(SPOTS[spot][0], SPOTS[spot][1], SPOTS[spot][2]);
        r.hold((Float) l[1], (Integer) l[2]);
        r.without = (Integer) l[3];
        long[] whole = new long[RUNS], order = new long[RUNS];
        float dt = 1f / 60f;
        for (int i = -WARM; i < RUNS; i++) {
            w.update(dt);
            glFinish();
            long a = System.nanoTime();
            r.frame(dt);
            long b = System.nanoTime();
            glFinish();
            long c = System.nanoTime();
            if (i >= 0) { whole[i] = c - a; order[i] = b - a; }
        }
        java.util.Arrays.sort(whole);
        java.util.Arrays.sort(order);
        out.append(String.format(java.util.Locale.ROOT, "%-18s %5.1f / %4.1f  %5d\n", l[0], whole[RUNS / 2] / 1e6, order[RUNS / 2] / 1e6, r.sent / 1000));
        at++;
        return false;
    }

    String told() { return out.toString(); }
}
