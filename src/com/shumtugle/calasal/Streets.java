package com.shumtugle.calasal;

import java.util.ArrayList;

/** The streets as places to run through: a place every few meters along each, and which lead to which. */
final class Streets {
    private static final float EACH = 7f, MEET = 8.5f;
    private static final int[] LINES = {Ways.AVENUE, Ways.SECOND, Ways.THIRD, Ways.LANE, Ways.BACK, Ways.BRIDGE, Ways.HOME, Ways.DOWN, Ways.CAPE, Ways.BOULEVARD, Ways.UPPER, Ways.GATES, Ways.HIGH, Ways.HALLS, Ways.GARDEN, Ways.COURT};
    /** Of each place: x, y, z, the way along its street there (x, z), how far aside one keeps. */
    final float[][] at;
    final int[][] next;

    Streets() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        ArrayList<int[]> joins = new ArrayList<int[]>();
        float[] o = new float[4];
        // the road by the sea first, straight
        int last = -1;
        for (float x = 96f; x > -300f; x -= EACH) last = put(l, joins, last, x, 0f, -1f, 0f, 3.4f);
        for (int k = 0; k < LINES.length; k++) {
            int line = LINES[k];
            float n = Ways.length(line), aside = Ways.HALF[line] > 0f ? Ways.HALF[line] - 1.15f : 0f;
            last = -1;
            for (float s = 1f; s < (line == Ways.HOME ? Ways.ROUNDEL_AT : n); s += EACH) {
                Ways.at(line, s, o);
                last = put(l, joins, last, o[0], o[1], o[2], o[3], aside);
            }
        }
        at = l.toArray(new float[0][]);
        // where two streets meet, one goes over from either to the other
        for (int i = 0; i < at.length; i++) for (int k = i + 1; k < at.length; k++) {
            float dx = at[i][0] - at[k][0], dz = at[i][2] - at[k][2];
            if (dx * dx + dz * dz < MEET * MEET && at[i][6] != at[k][6] && Math.abs(at[i][1] - at[k][1]) < 1.3f && clear(at[i], at[k])) joins.add(new int[]{i, k});
        }
        int[] many = new int[at.length];
        for (int[] j : joins) { many[j[0]]++; many[j[1]]++; }
        next = new int[at.length][];
        for (int i = 0; i < at.length; i++) next[i] = new int[many[i]];
        java.util.Arrays.fill(many, 0);
        for (int[] j : joins) { next[j[0]][many[j[0]]++] = j[1]; next[j[1]][many[j[1]]++] = j[0]; }
    }

    /** Whether it is out on the cape, where no one runs to. */
    boolean wild(int i) { return at[i][0] < Land.CAPE && at[i][2] < 47f; }

    private float line;

    private int put(ArrayList<float[]> l, ArrayList<int[]> joins, int last, float x, float z, float ax, float az, float aside) {
        if (last < 0) line++;
        // over a bridge one goes on as high as one came
        float y = Solid.floor(x, z, Math.max(Land.drive(x, z) + 0.5f, last < 0 ? -9f : l.get(last)[1] + 1.1f));
        if (Ways.open(x, z) < 4f || Solid.inside(x, z, y + 0.45f, y + 2.2f)) return -1;
        float[] p = {x, y, z, ax, az, aside, line};
        l.add(p);
        int i = l.size() - 1;
        if (last >= 0 && clear(l.get(last), p)) joins.add(new int[]{last, i});
        return i;
    }

    /** Whether nothing stands between two places. */
    private static boolean clear(float[] a, float[] b) { return Solid.open(a[0], a[1] + 1.1f, a[2], b[0], b[1] + 1.1f, b[2], 0.4f) > 0.98f; }

    /** The nearest place to a spot, of those not shut off from the rest. */
    int near(float x, float z) { return near(x, z, false); }

    private int near(float x, float z, boolean wheels) {
        float best = 1e9f;
        int o = 0;
        for (int i = 0; i < at.length; i++) {
            float dx = at[i][0] - x, dz = at[i][2] - z, d = dx * dx + dz * dz;
            if (d < best && next[i].length > 0 && !(wheels && at[i][5] == 0f)) { best = d; o = i; }
        }
        return o;
    }

    private float[] cost;
    private int[] back;

    /**
     * The way from one spot to another along the streets: into o, the place on it so far ahead (x, y, z);
     * given back, how much farther it is from there.
     */
    float route(float x, float z, float tx, float tz, float ahead, float[] o) { return route(x, z, tx, tz, ahead, o, false); }

    /** The same, on wheels: not by the lanes. */
    float route(float x, float z, float tx, float tz, float ahead, float[] o, boolean wheels) {
        int a = near(x, z, wheels), b = near(tx, tz, wheels), n = at.length;
        if (cost == null) { cost = new float[n]; back = new int[n]; }
        java.util.Arrays.fill(cost, 1e9f);
        boolean[] shut = new boolean[n];
        for (int i = 0; wheels && i < n; i++) shut[i] = at[i][5] == 0f;
        // from the end, so that the way is read from here on
        cost[b] = 0f;
        back[b] = -1;
        for (;;) {
            int k = -1;
            for (int i = 0; i < n; i++) if (!shut[i] && cost[i] < 1e8f && (k < 0 || cost[i] < cost[k])) k = i;
            if (k < 0 || k == a) break;
            shut[k] = true;
            for (int j : next[k]) {
                float dx = at[j][0] - at[k][0], dz = at[j][2] - at[k][2], c = cost[k] + (float) Math.sqrt(dx * dx + dz * dz);
                if (c < cost[j]) { cost[j] = c; back[j] = k; }
            }
        }
        int k = a;
        float gone = 0f;
        while (back[k] >= 0 && cost[k] < 1e8f && gone < ahead) { gone += cost[k] - cost[back[k]]; k = back[k]; }
        for (int i = 0; i < 3; i++) o[i] = at[k][i];
        return cost[k] < 1e8f ? cost[k] : 0f;
    }
}
