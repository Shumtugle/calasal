package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * One of those who were run down and are cool again: over the roofs of its own free will, along a
 * way laid out beforehand from place to place. Where there is roof it runs, where there is none it
 * leaps, a street if need be.
 */
final class Racer {
    static final int AWAY = 0, STANDS = 1, RUNS = 2, LEAPS = 3;
    private static final float CELL = 0.35f, HIGH = 95f;
    final Brum b;
    /** Which of the five it is. */
    final int who;
    float x, y, z, yaw, speed;
    int state = AWAY;
    /** The leg it is on: toward place number leg; that, once it stands there. */
    int leg;
    float stood;
    private final World w;
    /** What lies at each of its places; -1, nothing: where it starts, before the town hall. */
    private final int[] sheet;
    private final float[][][] way;
    private int at;
    private float t, long0, high, step, fx, fy, fz, land = 9f;

    /** Places: x, z each, in order; the last one down on the street. Aside of them by so much. */
    Racer(World w, Brum b, int who, float[][] place, int[] sheet, float aside) {
        this.w = w;
        this.sheet = sheet;
        this.b = b;
        this.who = who;
        way = new float[place.length][][];
        float[] was = null;
        for (int i = 0; i < place.length; i++) {
            float[] a = place[Math.max(0, i - 1)], c = place[Math.min(place.length - 1, i + 1)];
            float dx = c[0] - a[0], dz = c[1] - a[1], l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz));
            float[] here = {place[i][0] - dz / l * aside, place[i][1] + dx / l * aside};
            way[i] = i == 0 ? new float[][]{{here[0], Solid.floor(here[0], here[1], HIGH), here[1], 0f}} : leg(was, here, sheet[i] < 0);
            was = here;
        }
    }

    /** From one place to another in small steps over what there is; a step marked 1 is a leap. */
    private static float[][] leg(float[] a, float[] c, boolean down) {
        float dx = c[0] - a[0], dz = c[1] - a[1], l = (float) Math.sqrt(dx * dx + dz * dz);
        int n = Math.max(4, (int) Math.ceil(l / CELL));
        float[] h = new float[n + 1];
        for (int i = 0; i <= n; i++) h[i] = Solid.floor(a[0] + dx * i / n, a[1] + dz * i / n, HIGH);
        ArrayList<float[]> o = new ArrayList<float[]>();
        int i = 0;
        while (i < n) {
            int to = i + 1;
            boolean leap = false;
            if (Math.abs(h[to] - h[i]) > 0.5f) {
                // over whatever it is: to where it is level again and not far below, else to the end
                leap = true;
                int j = i + 2;
                for (; j < n; j++) {
                    boolean good = h[j] > h[i] - (down ? 60f : 9f);
                    for (int k = 1; k < 4 && good; k++) good = Math.abs(h[Math.min(n, j + k)] - h[Math.min(n, j + k - 1)]) < 0.5f;
                    if (good) break;
                }
                to = Math.min(n, j);
            }
            float up = 0f;
            for (int k = i + 1; leap && k < to; k++) {
                float u = (k - i) / (float) (to - i), over = h[k] + 0.7f - (h[i] + (h[to] - h[i]) * u);
                up = Math.max(up, over / (4f * u * (1f - u)));
            }
            o.add(new float[]{a[0] + dx * to / n, h[to], a[1] + dz * to / n, leap ? Math.max(1.1f + 0.09f * (to - i) * CELL, Math.min(up, 9f)) : 0f});
            i = to;
        }
        return o.toArray(new float[0][]);
    }

    /** At the first place, looking to the second. */
    void stand() {
        float[] a = way[0][0];
        x = a[0]; y = a[1]; z = a[2];
        speed = stood = 0f;
        leg = 0;
        at = 0;
        state = STANDS;
        turnTo(1);
        yaw = wants;
    }

    /** At any of them at once. */
    void put(int k) {
        k = Math.min(k, way.length - 1);
        float[] a = way[k][way[k].length - 1];
        x = a[0]; y = a[1]; z = a[2];
        leg = k;
        speed = stood = 0f;
        state = STANDS;
        wants = yaw;
    }

    float wants;

    private void turnTo(int k) {
        if (k >= way.length) return;
        float[] a = way[k][way[k].length - 1];
        wants = (float) Math.atan2(a[0] - x, -(a[2] - z));
    }

    /** On to the next place. */
    void go() {
        if (state != STANDS || leg >= way.length - 1) return;
        leg++;
        at = 0;
        state = RUNS;
        stood = 0f;
        fx = x; fy = y; fz = z;
    }

    /** Whether the next place is still up on the roofs. */
    boolean on() { return leg < way.length - 2; }

    boolean last() { return leg >= way.length - 1; }

    /** The sheet of the place it is at; -1 none. The next one's. */
    int here() { return sheet[leg]; }

    int after() { return last() ? -1 : sheet[leg + 1]; }

    /** At the end of its way, standing. */
    void halt() { leg = way.length - 1; at = 0; speed = stood = 0f; state = STANDS; }

    void update(float dt, float fast) {
        if (state == AWAY) return;
        land += dt;
        if (state == STANDS) {
            stood += dt;
            speed += (0f - speed) * Math.min(1f, dt * 8f);
            yaw += (float) Math.IEEEremainder(wants - yaw, 2 * Math.PI) * Math.min(1f, dt * 4f);
            return;
        }
        speed += (fast - speed) * Math.min(1f, dt * 3f);
        float left = speed * dt;
        step += speed * dt;
        while (left > 0f) {
            float[] a = way[leg][at];
            float dx = a[0] - fx, dy = a[1] - fy, dz = a[2] - fz, l = (float) Math.sqrt(dx * dx + dz * dz);
            if (l > 0.05f) yaw += (float) Math.IEEEremainder(Math.atan2(dx, -dz) - yaw, 2 * Math.PI) * Math.min(1f, dt * 9f);
            if (a[3] > 0f) {
                if (state != LEAPS) {
                    state = LEAPS;
                    t = 0f;
                    // as long as it takes to go up so high and come down from there
                    long0 = Math.max(l / (speed + 3f), (float) (Math.sqrt(2f * a[3] / 20f) + Math.sqrt(2f * Math.max(0.3f, a[3] - dy) / 20f)));
                    high = a[3];
                }
                t += dt;
                float u = Math.min(1f, t / long0);
                x = fx + dx * u;
                z = fz + dz * u;
                y = fy + dy * u + 4f * high * u * (1f - u);
                left = 0f;
                if (u < 1f) return;
                state = RUNS;
                land = 0f;
            } else {
                float gone = (float) Math.sqrt((x - fx) * (x - fx) + (z - fz) * (z - fz)), rest = l - gone;
                if (rest > left) {
                    float u = (gone + left) / Math.max(1e-4f, l);
                    x = fx + dx * u;
                    z = fz + dz * u;
                    y = fy + dy * u;
                    return;
                }
                left -= Math.max(0.001f, rest);
                x = a[0]; y = a[1]; z = a[2];
            }
            fx = a[0]; fy = a[1]; fz = a[2];
            if (++at >= way[leg].length) {
                state = STANDS;
                stood = 0f;
                at = 0;
                turnTo(leg + 1);
                return;
            }
        }
    }

    void pose(float dt) {
        Moves v = b.moves;
        b.bow = b.sway = b.reach = 0f;
        b.hung(true, dt);
        int idle = v.motion("idle");
        if (state == LEAPS) {
            float u = Math.min(1f, t / Math.max(0.1f, long0));
            b.stand(v.motion("leap_air"), 0.3f + Math.min(t, 1.2f) * 1.2f, v.motion("jump_air"), 1.2f + 0.05f * M4.sin(w.time * 1.7f), long0 > 1.3f && u > 0.35f ? Math.min(1f, (u - 0.35f) * 6f) : 0f);
        } else if (speed > 1f) {
            int run = v.motion("sprint"), jog = v.motion("jog");
            float s = step / 4.6f;
            b.stand(run, s * v.length(run), jog, s * v.length(jog), Math.max(0f, 1f - speed / 8f));
        } else b.stand(idle, w.time + who * 1.3f, idle, w.time + who * 1.3f, 0f);
        float l = land < 0.45f ? 1f - land / 0.45f : 0f;
        if (state != LEAPS && l > 0f) b.over(v.motion("jump_land"), 0.08f + land * 1.3f, l * 0.7f);
        b.done(x, y, z, yaw, dt);
    }
}
