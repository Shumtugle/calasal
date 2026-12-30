package com.shumtugle.calasal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * What a brum dreams. It has cameras and a lidar for eyes, so what it keeps of a street is not a
 * picture but a cloud of points; and that is what comes to it at night: the lane behind its own
 * house after rain, walked through once more, spot by spot. The lane is looked at a dozen times
 * while the picture is dark; every spot seen is put down where it is, as broad as it was seen, and
 * the walk goes through what was put down. In the middle of it the lane folds along its length and
 * is its own mirror for a while. How it ends hangs on what the night is before: those who burn and
 * follow; or a hole no larger than a cherry that takes all of it in.
 */
final class Dream {
    static final int HEADS = 0, CHERRY = 1;
    /** How many looks, how far from one to the next, how far before each what it is for begins; how many spots across a look; how open the eye is for it. */
    static final int LOOKS = 11, SIDE = 336;
    private static final float FROM = 33f, STEP = 6.2f, AHEAD = 2.3f, TALL = 2.12f;
    static final float OPEN = 1.05f;
    /** How long it is; when the lane folds, how long that takes, when it is plain again. */
    static final float LONG = 23.5f, FOLDS = 7.6f, FOLDED = 10.4f, OPENS = 12.4f, PLAIN = 15.2f;
    /** Where it ends: turned round to those behind; at the hole. */
    static final float TURNS = 17.6f;
    static final int MANY = 15;
    private static final int MOST = 420000, EACH = 24, RAIN = 900, JET = 700;

    private final World w;
    boolean on;
    int which = HEADS;
    /** How far in it is; which look comes next, all of them done: LOOKS. */
    float t;
    int look;
    /** The eye, for a look and for the walk. */
    final float[] cam = new float[5];
    /** The spots: where, how broad (four floats); their light (three bytes and a scale); a number of its own, what it is, whose. */
    ByteBuffer spots;
    int count;
    /** New spots to be handed over. */
    boolean fresh;
    /** Each of those who stand there: where it stood, how it is turned from that, how far it has gone; how hot. */
    final float[] stood = new float[MANY * 4], gone = new float[MANY * 4];
    private final float[] along = new float[MANY], aside = new float[MANY];
    /** The fold: how far aside of the eye its edge is; nothing folded, over FAR. The hole: where, how much it has taken. */
    static final float FAR = 14f;
    float fold = FAR + 1f, taken;
    final float[] hole = new float[3];
    /** The paving as a plane: its height by x, by z, and at nought; what is wet is a mirror there. */
    final float[] floor = new float[3];
    /** How dark the picture is; how white. For the ear: how near those are who tick, how loud the hole is. */
    float dark, tick, roar;
    private float toll = -1f, wetness;
    private int told;
    private final java.util.Random chance = new java.util.Random(3);
    private final float[] p = new float[4], q = new float[4];

    Dream(World w) { this.w = w; }

    /** The street is being looked at, unseen; or it is walked through. */
    boolean looks() { return on && look < LOOKS; }

    boolean walks() { return on && look >= LOOKS; }

    void begin() {
        on = true;
        t = 0f;
        look = 0;
        count = 0;
        fold = FAR + 1f;
        taken = 0f;
        dark = 1f;
        told = 0;
        toll = -1f;
        if (spots == null) spots = ByteBuffer.allocateDirect((MOST + RAIN + JET + 1) * EACH).order(ByteOrder.nativeOrder());
        spots.clear();
        wetness = w.rain;
        w.rain = 1f;
        chance.setSeed(3);
        for (int i = 0; i < MANY; i++) {
            along[i] = FROM + 11f + i * 2.75f;
            aside[i] = (i % 2 == 0 ? 1f : -1f) * (1.45f + 0.25f * chance.nextFloat());
            at(along[i], aside[i], p);
            stood[i * 4] = p[0];
            stood[i * 4 + 1] = p[1];
            stood[i * 4 + 2] = Solid.floor(p[0], p[1], Ways.hill(p[0], p[1]) + 1.2f);
            // turned to where the walk comes from
            at(along[i] - 5f, 0f, q);
            stood[i * 4 + 3] = (float) Math.atan2(q[0] - p[0], -(q[1] - p[1]));
            for (int k = 0; k < 4; k++) gone[i * 4 + k] = 0f;
        }
        at(FROM + 2f, 0f, p);
        at(FROM + 62f, 0f, q);
        float dx = q[0] - p[0], dz = q[1] - p[1], y0 = Ways.hill(p[0], p[1]), up = (Ways.hill(q[0], q[1]) - y0) / (dx * dx + dz * dz);
        floor[0] = up * dx;
        floor[1] = up * dz;
        floor[2] = y0 - floor[0] * p[0] - floor[1] * p[1];
        at(FROM + 59f, 0f, p);
        hole[0] = p[0];
        hole[2] = p[1];
        hole[1] = Ways.hill(p[0], p[1]) + 2.5f;
        w.log.say("a dream, " + (which == HEADS ? "of those who burn" : "of the cherry"));
        aim(FROM);
    }

    /** A place so far along the lane, so far to the right of its middle: x, z, which way it goes. */
    private void at(float s, float by, float[] o) {
        Ways.at(Ways.COURT, s, o);
        float dx = o[2], dz = o[3];
        o[0] -= dz * by;
        o[1] += dx * by;
    }

    private void aim(float s) {
        at(s, 0f, p);
        at(s + 5f, 0f, q);
        cam[0] = p[0];
        cam[1] = Ways.hill(p[0], p[1]) + TALL;
        cam[2] = p[1];
        cam[3] = (float) Math.atan2(q[0] - p[0], -(q[1] - p[1]));
        cam[4] = 0f;
    }

    /** On with it: all that is left of it is waking up. */
    void touch() { if (walks() && t > 0.6f && t < LONG - 0.7f) t = LONG - 0.7f; }

    /** Gone, whatever it was at. */
    void stop() {
        if (!on) return;
        on = false;
        away();
        w.rain = wetness;
        w.tale.cam = null;
        w.tale.dark = 1f;
        w.house.still = 0f;
        w.mood(World.MORNING);
        w.eye.cut();
        tick = roar = 0f;
        // the next night the other one
        which = 1 - which;
        toll = 0f;
        w.log.say("awake");
    }

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    void update(float dt) {
        if (toll >= 0f) {
            // the bell over the town, struck fast
            float was = toll;
            toll += dt;
            for (int i = 0; i < 7; i++) if (was < 0.9f + 0.62f * i && toll >= 0.9f + 0.62f * i) w.tale.bells++;
            if (toll > 6f) toll = -1f;
        }
        if (!on) return;
        w.tale.cam = cam;
        if (look < LOOKS) {
            dark = 1f;
            aim(FROM + STEP * look);
            if (which == HEADS) stand(look);
            return;
        }
        t += dt;
        if (t >= LONG) { stop(); return; }
        dark = Math.max(1f - ease(t / 1.6f), ease((t - LONG + 0.55f) / 0.5f));
        fold = t < FOLDS || t > PLAIN ? FAR + 1f : t < FOLDED ? FAR * (1f - ease((t - FOLDS) / (FOLDED - FOLDS))) : t < OPENS ? 0f : FAR * ease((t - OPENS) / (PLAIN - OPENS));
        // the walk: a brum's, a little slow; past the fold it goes on
        float all = which == HEADS ? 48f : 45f, s = Math.min(FROM + 3f + all, FROM + 3f + all * (0.86f * t / TURNS + 0.14f * ease(t / TURNS)));
        aim(s);
        float going = t < TURNS ? 1f : Math.max(0f, 1f - (t - TURNS) / 0.8f);
        cam[1] += 0.045f * going * M4.sin(t * 6.2f);
        cam[3] += 0.10f * M4.sin(t * 0.55f) + 0.012f * going * M4.sin(t * 3.1f);
        cam[4] = 0.05f * M4.sin(t * 0.4f + 1f);
        if (which == HEADS) {
            float back = ease((t - TURNS) / 2.4f);
            // round by the right, to where they are
            at(s - 7f, 0f, q);
            float to = (float) (Math.atan2(q[0] - cam[0], -(q[1] - cam[2])) - cam[3]);
            while (to < 0.5f) to += 6.28319f;
            while (to > 6.7f) to -= 6.28319f;
            cam[3] += to * back;
            cam[4] -= 0.04f * back;
            follow(s, dt);
        } else {
            taken = Math.max(0f, (t - TURNS + 3.0f) / (LONG - 0.6f - TURNS + 3.0f));
            float dx = hole[0] - cam[0], dz = hole[2] - cam[2], k = ease((t - TURNS + 4f) / 3f);
            cam[3] += k * (float) Math.IEEEremainder(Math.atan2(dx, -dz) - cam[3], 2 * Math.PI);
            cam[4] += k * ((float) Math.atan2(hole[1] - cam[1], Math.sqrt(dx * dx + dz * dz)) - cam[4]);
            roar = Math.min(1f, taken * 1.1f);
        }
    }

    /** They see who goes by, turn, and come after. */
    private void follow(float s, float dt) {
        float near = 0f;
        for (int i = 0; i < MANY; i++) {
            float x = stood[i * 4] + gone[i * 4 + 1], z = stood[i * 4 + 1] + gone[i * 4 + 2], ex = cam[0] - x, ez = cam[2] - z, d = (float) Math.sqrt(ex * ex + ez * ez);
            if (d < 10f || along[i] < s) {
                float to = (float) Math.IEEEremainder(Math.atan2(ex, -ez) - stood[i * 4 + 3] - gone[i * 4], 2 * Math.PI);
                gone[i * 4] += to * Math.min(1f, dt * 2.2f);
            }
            if (along[i] < s - 1.2f) {
                // each to a place of its own behind, three abreast
                int rank = 0;
                for (int k = i + 1; k < MANY; k++) if (along[k] < s - 1.2f) rank++;
                at(s - 4.3f - 1.75f * (rank / 3) - 0.3f * (rank % 2), (rank % 3 - 1) * 1.08f, q);
                float gx = q[0] - x, gz = q[1] - z, l = (float) Math.sqrt(gx * gx + gz * gz), v = Math.min(4.6f * dt, l * Math.min(1f, dt * 3.5f));
                if (l > 1e-3f) { gone[i * 4 + 1] += gx / l * v; gone[i * 4 + 2] += gz / l * v; }
                gone[i * 4 + 3] = Math.min(1f, gone[i * 4 + 3] + dt * 0.35f);
            }
            near = Math.max(near, 1f - d / 14f);
        }
        tick += (Math.max(0f, near) - tick) * Math.min(1f, dt * 2f);
    }

    // ---- what is put down ----

    /** Those who stand within what a look is for: borrowed from the run for as long as it takes. */
    private void stand(int k) {
        away();
        float a = FROM + STEP * k + AHEAD - 0.4f, b = a + STEP + 0.8f;
        for (int i = 0, n = 0; i < MANY && n < Hunt.MANY; i++) if (along[i] >= a && along[i] < b) w.hunt.all[n++].glows(stood[i * 4], stood[i * 4 + 2], stood[i * 4 + 1], stood[i * 4 + 3], i);
    }

    private void away() { if (w.hunt.all != null) for (Runaway r : w.hunt.all) r.state = Runaway.AWAY; }

    private static float side(float x, float z, float[] o) { return (x - o[0]) * o[2] + (z - o[1]) * o[3]; }

    /** One look, as it was seen: four numbers a spot, its light and how far off it is, the lowest row first; the way back from the picture into the world. */
    void put(FloatBuffer seen, float[] back, float[] eye) {
        float[] a = new float[4], b = new float[4], row = new float[SIDE * 4], c = new float[3], pos = new float[SIDE * SIDE * 3];
        float[] far = new float[SIDE * SIDE];
        at(FROM + STEP * look + AHEAD, 0f, a);
        at(FROM + STEP * (look + 1) + AHEAD, 0f, b);
        boolean first = look == 0, last = look == LOOKS - 1;
        for (int j = 0; j < SIDE; j++) {
            seen.position(j * SIDE * 4);
            seen.get(row);
            for (int i = 0; i < SIDE; i++) {
                float f = far[j * SIDE + i] = row[i * 4 + 3];
                if (f < 0.4f || f > 130f) { far[j * SIDE + i] = 0f; continue; }
                float u = (i + 0.5f) / SIDE * 2f - 1f, v = (j + 0.5f) / SIDE * 2f - 1f, o = back[3] * u + back[7] * v + back[11] + back[15];
                float l = 0f;
                for (int k = 0; k < 3; k++) { c[k] = (back[k] * u + back[4 + k] * v + back[8 + k] + back[12 + k]) / o - eye[k]; l += c[k] * c[k]; }
                l = f / (float) Math.sqrt(l);
                for (int k = 0; k < 3; k++) pos[(j * SIDE + i) * 3 + k] = eye[k] + c[k] * l;
            }
        }
        for (int j = 0; j < SIDE - 1; j++) {
            seen.position(j * SIDE * 4);
            seen.get(row);
            for (int i = 0; i < SIDE - 1; i++) {
                int n = j * SIDE + i;
                float f = far[n];
                if (f == 0f || count >= MOST) continue;
                float x = pos[n * 3], y = pos[n * 3 + 1], z = pos[n * 3 + 2];
                if (!first && side(x, z, a) < 0f || !last && side(x, z, b) >= 0f) continue;
                // how much of the wall there is between this spot and the next ones
                float wide = 2f * OPEN * f / SIDE, area = wide * wide * 1.4f;
                float f1 = far[n + 1], f2 = far[n + SIDE];
                if (f1 > 0f && f2 > 0f && Math.abs(f1 - f) < 0.12f * f && Math.abs(f2 - f) < 0.25f * f) {
                    float ax = pos[n * 3 + 3] - x, ay = pos[n * 3 + 4] - y, az = pos[n * 3 + 5] - z, bx = pos[(n + SIDE) * 3] - x, by = pos[(n + SIDE) * 3 + 1] - y, bz = pos[(n + SIDE) * 3 + 2] - z;
                    float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
                    area = Math.min(0.2f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
                }
                int whose = 0;
                if (which == HEADS) for (int k = 0; k < MANY; k++) {
                    float gx = x - stood[k * 4], gz = z - stood[k * 4 + 1], gy = y - stood[k * 4 + 2];
                    if (gx * gx + gz * gz < 0.95f && gy > 0.05f && gy < 3f && Math.max(row[i * 4], 0f) >= 0f) whose = k + 1;
                }
                // finer below, where one looks, and on those who stand there; coarse high up
                float high = Math.max(0f, y - eye[1]), r = (whose > 0 ? 0.021f : 0.046f + 0.0105f * high) * (0.75f + 0.7f * chance.nextFloat() * chance.nextFloat()), each = (whose > 0 ? 3.0f : 2.0f) * area / (3.14159f * r * r);
                if (each < 1f) { if (chance.nextFloat() > each) continue; } else r = Math.min(y < eye[1] ? 0.11f : 0.26f, r * (float) Math.sqrt(each));
                add(x, y, z, r, row[i * 4], row[i * 4 + 1], row[i * 4 + 2], whose == 0 && Math.abs(y - floor[0] * x - floor[1] * z - floor[2]) < 0.14f ? 4 : 0, whose);
            }
        }
        look++;
        if (look == LOOKS) {
            away();
            for (int i = 0; i < RAIN; i++) add(chance.nextFloat() * 14f, chance.nextFloat() * 11f, chance.nextFloat() * 14f, 0.010f + 0.016f * chance.nextFloat(), 0.10f, 0.115f, 0.14f, 1, i % 5 == 0 ? 1 : 0);
            if (which == CHERRY) {
                for (int i = 0; i < JET; i++) add(i / (float) JET, chance.nextFloat() - 0.5f, chance.nextFloat() - 0.5f, 0.020f + 0.02f * chance.nextFloat(), 1.6f, 0.5f, 4.5f, 2, 0);
                add(0f, 0f, 0f, 0.1f, 0f, 0f, 0f, 3, 0);
            }
            spots.position(0).limit(count * EACH);
            fresh = true;
            t = 0f;
            w.log.say("the lane in " + count + " spots");
        }
    }

    private void add(float x, float y, float z, float r, float cr, float cg, float cb, int kind, int whose) {
        int o = count++ * EACH;
        spots.putFloat(o, x).putFloat(o + 4, y).putFloat(o + 8, z).putFloat(o + 12, r);
        float most = Math.max(0.02f, Math.min(24f, Math.max(cr, Math.max(cg, cb)))), up = (float) Math.ceil(255f * Math.sqrt(most / 24f)) / 255f, by = up * up * 24f;
        spots.put(o + 16, root(cr / by)).put(o + 17, root(cg / by)).put(o + 18, root(cb / by)).put(o + 19, (byte) Math.round(up * 255f));
        spots.put(o + 20, (byte) chance.nextInt(256)).put(o + 21, (byte) kind).put(o + 22, (byte) whose).put(o + 23, (byte) chance.nextInt(256));
    }

    private static byte root(float v) { return (byte) Math.round(255f * (float) Math.sqrt(Math.max(0f, Math.min(1f, v)))); }
}
