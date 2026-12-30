package com.shumtugle.calasal;

/** Poses worked out on the skeleton instead of played from a motion: swimming, up a ladder hand over hand. */
final class Poses {
    private Poses() { }

    // the bones, by their places in the skeleton
    private static final int PELVIS = 1, SPINE2 = 3, SPINE3 = 4, NECK = 5, HEAD = 6,
            ARM_L = 8, FORE_L = 9, HAND_L = 10, ARM_R = 12, FORE_R = 13, HAND_R = 14,
            THIGH_L = 15, CALF_L = 16, FOOT_L = 17, THIGH_R = 19, CALF_R = 20, FOOT_R = 21;

    private static float[] turn, g, pos;
    private static final float[] out = new float[3], tmp = new float[4];
    private static final float[] dir = new float[3], pole = new float[3], elbow = new float[3], hand = new float[3];

    /** How far the body rises in one pull, on the skeleton, meters. */
    static final float PULL_RISE = 0.75f;
    private static final float PULL_PART = 0.55f;          // of each pull, the share the body rises in
    // a hand at a rung: so far out from the middle, so far before the shoulders; how low it holds
    private static final float GRIP_OUT = 0.18f, GRIP_FORE = 0.27f, GRIP_LOW = -0.3f;
    // swimming: how far the body leans into the way ahead (radians); the hands, so far under the shoulders
    private static final float SWIM_LEAN = 0.3f, SWIM_HANDS = -0.24f;

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    /**
     * Down the bones from the root: each one's turn added to its parent's (into g), its joint
     * carried (into pos); the pelvis swayed so far along x.
     */
    private static void chain(Moves mv, float sway) {
        int n = mv.bone.length;
        for (int b = 0; b < n; b++) {
            int par = mv.parent[b];
            if (par < 0) {
                copy(turn, b, g, b);
                pos[b * 3] = mv.restP[b * 3];
                pos[b * 3 + 1] = mv.restP[b * 3 + 1];
                pos[b * 3 + 2] = mv.restP[b * 3 + 2];
                continue;
            }
            mul(g, par, turn, b, g, b);
            float dx = mv.restP[b * 3] - mv.restP[par * 3], dy = mv.restP[b * 3 + 1] - mv.restP[par * 3 + 1],
                    dz = mv.restP[b * 3 + 2] - mv.restP[par * 3 + 2];
            rotate(g, par, dx, dy, dz);
            pos[b * 3] = pos[par * 3] + out[0];
            pos[b * 3 + 1] = pos[par * 3 + 1] + out[1];
            pos[b * 3 + 2] = pos[par * 3 + 2] + out[2];
            // the hips swaying over the leg that bears the weight
            if (b == PELVIS) pos[b * 3] += 0.018f * sway;
        }
    }

    /**
     * Hanging from a ladder and pulling up hand over hand, the legs hanging still: at
     * pulls (one a pull; the left hand pulls first), for every bone its turn into q and its place
     * into p, as pose() gives them. The figure rises a pull's height in jerks, still while the
     * free hand reaches up and quick while the other pulls; over a whole pull it rises no more
     * than evenly, so it is put where an even climb puts it.
     */
    static void pull(Moves mv, float pulls, float[] q, float[] p) {
        int n = mv.bone.length;
        if (turn == null || turn.length != n * 4) {
            turn = new float[n * 4];
            g = new float[n * 4];
            pos = new float[n * 3];
        }
        for (int b = 0; b < n; b++) set(b, 0f, 0f, 0f, 1f);
        int k = (int) Math.floor(pulls);
        float u = pulls - k;
        boolean leftPulls = (k & 1) == 0;
        float rise = ease(u / PULL_PART), reach = ease((u - PULL_PART) / (1f - PULL_PART));
        // the pulling hand comes down as the body goes up past it; the other reaches up after
        float hl = leftPulls ? 1f - rise : reach, hr = leftPulls ? reach : 1f - rise;
        float sw = leftPulls ? 1f : -1f;
        // the legs hang, a little bent, the toes down, swinging a little with the pulls
        float swing = 0.07f * (float) Math.sin(Math.PI * pulls);
        for (int e = 0; e < 2; e++) {
            int thigh = e == 0 ? THIGH_L : THIGH_R, calf = e == 0 ? CALF_L : CALF_R, foot = e == 0 ? FOOT_L : FOOT_R;
            axis(thigh, 1f, 0f, 0f, 0.1f + swing);
            then(thigh, 0f, 0f, 1f, (e == 0 ? 1f : -1f) * 0.03f);
            axis(calf, 1f, 0f, 0f, -0.18f - 0.5f * swing);
            axis(foot, 1f, 0f, 0f, -0.55f);
        }
        // the body hangs from the hands, turned a little toward the one pulling; the head up
        axis(PELVIS, 0f, 0f, 1f, 0.05f * sw * (rise - reach));
        axis(SPINE2, 0f, 1f, 0f, 0.08f * sw * (1f - reach));
        axis(SPINE3, 1f, 0f, 0f, -0.06f);
        axis(NECK, 1f, 0f, 0f, -0.25f);
        axis(HEAD, 1f, 0f, 0f, -0.2f);
        chain(mv, 0f);
        // the arms reach the rungs: each hand where it holds on, the elbow out to the side
        arm(mv, ARM_L, FORE_L, HAND_L, -1f, hl);
        arm(mv, ARM_R, FORE_R, HAND_R, 1f, hr);
        // up in jerks: ahead of an even climb while pulling, back to it by the end of the pull
        float lift = PULL_RISE * (rise - u);
        for (int b = 0; b < n; b++) {
            mul(g, b, mv.restQ, b, q, b);
            p[b * 3] = pos[b * 3];
            p[b * 3 + 1] = pos[b * 3 + 1] + lift;
            p[b * 3 + 2] = pos[b * 3 + 2];
        }
    }

    /**
     * Swimming, high in the water: air enough in the shoulders to float upright, the head, the
     * shoulders and the top of the chest out, leaning a little into the way ahead. The hands at the
     * water's top, together, sweep out round and back to the chest, then push forward again; under
     * the water the legs draw up and kick out, slowly. In strokes (t, one a stroke). For every bone
     * its turn into q and its place into p, as pose() gives them, the pelvis at the figure's origin.
     */
    static void swim(Moves mv, float strokes, float[] q, float[] p) {
        int n = mv.bone.length;
        if (turn == null || turn.length != n * 4) {
            turn = new float[n * 4];
            g = new float[n * 4];
            pos = new float[n * 3];
        }
        for (int b = 0; b < n; b++) set(b, 0f, 0f, 0f, 1f);
        float u = strokes - (float) Math.floor(strokes);
        // the sweep out and round (the hands) the first half, the kick the second
        float pull = (float) Math.sin(Math.PI * Math.min(1f, u * 2f)), kick = u < 0.5f ? 0f : (float) Math.sin(Math.PI * (u - 0.5f) * 2f);
        float draw = u < 0.5f ? u * 2f : 1f - (u - 0.5f) * 2f;
        axis(PELVIS, 1f, 0f, 0f, SWIM_LEAN + 0.05f * pull);
        axis(SPINE3, 1f, 0f, 0f, 0.04f);
        axis(NECK, 1f, 0f, 0f, -0.18f);
        axis(HEAD, 1f, 0f, 0f, -0.12f - 0.04f * pull);
        for (int e = 0; e < 2; e++) {
            int thigh = e == 0 ? THIGH_L : THIGH_R, calf = e == 0 ? CALF_L : CALF_R, foot = e == 0 ? FOOT_L : FOOT_R;
            float side = e == 0 ? 1f : -1f;
            axis(thigh, 1f, 0f, 0f, 0.3f + 0.5f * draw * (1f - kick));
            then(thigh, 0f, 0f, 1f, side * (0.12f + 0.3f * draw));
            axis(calf, 1f, 0f, 0f, -0.35f - 1.0f * draw * (1f - kick));
            axis(foot, 1f, 0f, 0f, -0.7f);
        }
        chain(mv, 0f);
        // the hands at the water's top: pushed forward together, out and round, back to the chest
        for (int e = -1; e <= 1; e += 2) {
            int up = e < 0 ? ARM_L : ARM_R;
            float sx = pos[up * 3], sy = pos[up * 3 + 1], sz = pos[up * 3 + 2];
            float spread = 0.14f + 0.42f * pull, ahead = 0.5f - 0.32f * draw, low = SWIM_HANDS - 0.04f * pull;
            if (e < 0) reach(mv, ARM_L, FORE_L, HAND_L, -1f, sx - spread, sy + low, sz - ahead);
            else reach(mv, ARM_R, FORE_R, HAND_R, 1f, sx + spread, sy + low, sz - ahead);
        }
        float py = pos[PELVIS * 3 + 1];
        for (int b = 0; b < n; b++) {
            mul(g, b, mv.restQ, b, q, b);
            p[b * 3] = pos[b * 3];
            p[b * 3 + 1] = pos[b * 3 + 1] - py;
            p[b * 3 + 2] = pos[b * 3 + 2];
        }
    }

    /**
     * Sitting, the pelvis at the figure's origin: the back so far forward, the knees so high, the
     * shins so far under; the head turned and bent; each hand where it is asked to be, from the pelvis.
     */
    static void sit(Moves mv, float lean, float knees, float shins, float look, float nod, float[] left, float[] right, float[] q, float[] p) {
        int n = mv.bone.length;
        if (turn == null || turn.length != n * 4) {
            turn = new float[n * 4];
            g = new float[n * 4];
            pos = new float[n * 3];
        }
        for (int b = 0; b < n; b++) set(b, 0f, 0f, 0f, 1f);
        axis(SPINE2, 1f, 0f, 0f, -lean * 0.5f);
        axis(SPINE3, 1f, 0f, 0f, -lean * 0.5f);
        axis(NECK, 0f, 1f, 0f, look * 0.4f);
        axis(HEAD, 0f, 1f, 0f, look * 0.6f);
        then(HEAD, 1f, 0f, 0f, nod);
        for (int e = 0; e < 2; e++) {
            int thigh = e == 0 ? THIGH_L : THIGH_R, calf = e == 0 ? CALF_L : CALF_R, foot = e == 0 ? FOOT_L : FOOT_R;
            axis(thigh, 1f, 0f, 0f, knees);
            then(thigh, 0f, 0f, 1f, (e == 0 ? 1f : -1f) * 0.10f);
            axis(calf, 1f, 0f, 0f, -shins);
            axis(foot, 1f, 0f, 0f, shins - knees);
        }
        chain(mv, 0f);
        float py = pos[PELVIS * 3 + 1], pz = pos[PELVIS * 3 + 2];
        reach(mv, ARM_L, FORE_L, HAND_L, -1f, left[0], left[1] + py, left[2] + pz);
        reach(mv, ARM_R, FORE_R, HAND_R, 1f, right[0], right[1] + py, right[2] + pz);
        for (int b = 0; b < n; b++) {
            mul(g, b, mv.restQ, b, q, b);
            p[b * 3] = pos[b * 3];
            p[b * 3 + 1] = pos[b * 3 + 1] - py;
            p[b * 3 + 2] = pos[b * 3 + 2] - pz;
        }
    }

    /**
     * On the ice: the back bent so far, the knees too, one leg pushing off aside and back (push,
     * -1 to 1: which and how far), the weight into the turn; the left hand down before it with what
     * it holds, thrown forward by a stroke; the right out aside for balance. The feet at the origin.
     */
    static void skate(Moves mv, float bent, float knees, float push, float turnIn, float stroke, float[] q, float[] p) {
        int n = mv.bone.length;
        if (turn == null || turn.length != n * 4) {
            turn = new float[n * 4];
            g = new float[n * 4];
            pos = new float[n * 3];
        }
        for (int b = 0; b < n; b++) set(b, 0f, 0f, 0f, 1f);
        axis(PELVIS, 1f, 0f, 0f, -bent * 0.35f);
        then(PELVIS, 0f, 0f, 1f, -0.22f * turnIn);
        axis(SPINE2, 1f, 0f, 0f, -bent * 0.45f);
        axis(SPINE3, 1f, 0f, 0f, -bent * 0.35f);
        then(SPINE3, 0f, 1f, 0f, -0.30f * stroke);
        axis(NECK, 1f, 0f, 0f, bent * 0.45f);
        axis(HEAD, 1f, 0f, 0f, bent * 0.35f);
        for (int e = 0; e < 2; e++) {
            int thigh = e == 0 ? THIGH_L : THIGH_R, calf = e == 0 ? CALF_L : CALF_R, foot = e == 0 ? FOOT_L : FOOT_R;
            float side = e == 0 ? 1f : -1f, off = Math.max(0f, push * side), bend = knees * (1f - 0.65f * off), back = 0.55f * off;
            axis(thigh, 1f, 0f, 0f, bent * 0.35f + bend - back);
            then(thigh, 0f, 0f, 1f, -side * (0.15f + 0.42f * off));
            axis(calf, 1f, 0f, 0f, -1.75f * bend - 0.15f * off);
            axis(foot, 1f, 0f, 0f, 0.75f * bend + back * 0.6f);
        }
        chain(mv, 0f);
        float sx = pos[ARM_L * 3], sy = pos[ARM_L * 3 + 1], sz = pos[ARM_L * 3 + 2];
        reach(mv, ARM_L, FORE_L, HAND_L, -1f, sx + 0.02f + 0.10f * stroke, sy - 0.40f + 0.10f * stroke, sz - 0.42f - 0.08f * stroke);
        sx = pos[ARM_R * 3];
        sy = pos[ARM_R * 3 + 1];
        sz = pos[ARM_R * 3 + 2];
        reach(mv, ARM_R, FORE_R, HAND_R, 1f, sx + 0.34f + 0.08f * push, sy - 0.24f, sz + 0.02f - 0.22f * push);
        // stood on the lower foot
        float foot = Math.min(pos[FOOT_L * 3 + 1] - mv.restP[FOOT_L * 3 + 1], pos[FOOT_R * 3 + 1] - mv.restP[FOOT_R * 3 + 1]), px = (pos[FOOT_L * 3] + pos[FOOT_R * 3]) * 0.25f;
        for (int b = 0; b < n; b++) {
            mul(g, b, mv.restQ, b, q, b);
            p[b * 3] = pos[b * 3] - px;
            p[b * 3 + 1] = pos[b * 3 + 1] - foot;
            p[b * 3 + 2] = pos[b * 3 + 2];
        }
    }

    /**
     * An arm (side -1 left, 1 right) reaching to its hold, high (1, over the head) or low (0, at
     * the chest): the shoulder where the body put it, the hand at the hold or as near as the arm
     * reaches, the elbow bent out and down; the upper arm and forearm turned from rest to point so.
     */
    private static void arm(Moves mv, int upper, int fore, int handBone, float side, float high) {
        float sy = pos[upper * 3 + 1];
        reach(mv, upper, fore, handBone, side, side * GRIP_OUT, sy + GRIP_LOW + PULL_RISE * high, -GRIP_FORE);
    }

    /** An arm (side -1 left, 1 right) reaching for (tx, ty, tz) in the figure, or as near as it reaches. */
    private static void reach(Moves mv, int upper, int fore, int handBone, float side, float tx, float ty, float tz) {
        float sx = pos[upper * 3], sy = pos[upper * 3 + 1], sz = pos[upper * 3 + 2];
        float a = len(mv, upper, fore), b = len(mv, fore, handBone);
        float dx = tx - sx, dy = ty - sy, dz = tz - sz, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dir[0] = dx / d;
        dir[1] = dy / d;
        dir[2] = dz / d;
        d = Math.min(d, (a + b) * 0.999f);
        // the elbow: off the line to the hand, out to the side and down
        pole[0] = side;
        pole[1] = -0.6f;
        pole[2] = 0.3f;
        float pd = pole[0] * dir[0] + pole[1] * dir[1] + pole[2] * dir[2];
        for (int k = 0; k < 3; k++) pole[k] -= dir[k] * pd;
        float pl = Math.max(1e-4f, (float) Math.sqrt(pole[0] * pole[0] + pole[1] * pole[1] + pole[2] * pole[2]));
        float ca = Math.max(-1f, Math.min(1f, (a * a + d * d - b * b) / (2f * a * d)));
        float sa = (float) Math.sqrt(1f - ca * ca);
        for (int k = 0; k < 3; k++) elbow[k] = pos[upper * 3 + k] + a * (ca * dir[k] + sa * pole[k] / pl);
        for (int k = 0; k < 3; k++) hand[k] = pos[upper * 3 + k] + d * dir[k];
        aim(mv, upper, fore, elbow[0] - sx, elbow[1] - sy, elbow[2] - sz);
        aim(mv, fore, handBone, hand[0] - elbow[0], hand[1] - elbow[1], hand[2] - elbow[2]);
        pos[fore * 3] = elbow[0];
        pos[fore * 3 + 1] = elbow[1];
        pos[fore * 3 + 2] = elbow[2];
        pos[handBone * 3] = hand[0];
        pos[handBone * 3 + 1] = hand[1];
        pos[handBone * 3 + 2] = hand[2];
        copy(g, fore, g, handBone);
    }

    private static float len(Moves mv, int from, int to) {
        float dx = mv.restP[to * 3] - mv.restP[from * 3], dy = mv.restP[to * 3 + 1] - mv.restP[from * 3 + 1],
                dz = mv.restP[to * 3 + 2] - mv.restP[from * 3 + 2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Bone b's turn in the figure: the shortest turn from its rest way (toward its child c) to (x, y, z). */
    private static void aim(Moves mv, int b, int c, float x, float y, float z) {
        float rx = mv.restP[c * 3] - mv.restP[b * 3], ry = mv.restP[c * 3 + 1] - mv.restP[b * 3 + 1],
                rz = mv.restP[c * 3 + 2] - mv.restP[b * 3 + 2];
        float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz), l = (float) Math.sqrt(x * x + y * y + z * z);
        rx /= rl;
        ry /= rl;
        rz /= rl;
        x /= l;
        y /= l;
        z /= l;
        float cx = ry * z - rz * y, cy = rz * x - rx * z, cz = rx * y - ry * x, w = 1f + rx * x + ry * y + rz * z;
        float ql = (float) Math.sqrt(cx * cx + cy * cy + cz * cz + w * w);
        g[b * 4] = cx / ql;
        g[b * 4 + 1] = cy / ql;
        g[b * 4 + 2] = cz / ql;
        g[b * 4 + 3] = w / ql;
    }

    private static void set(int b, float x, float y, float z, float w) {
        turn[b * 4] = x;
        turn[b * 4 + 1] = y;
        turn[b * 4 + 2] = z;
        turn[b * 4 + 3] = w;
    }

    /** Bone b's own turn: so much about an axis. */
    private static void axis(int b, float x, float y, float z, float angle) {
        float s = (float) Math.sin(angle * 0.5f);
        set(b, x * s, y * s, z * s, (float) Math.cos(angle * 0.5f));
    }

    /** Bone b's own turn with so much about an axis done first. */
    private static void then(int b, float x, float y, float z, float angle) {
        float s = (float) Math.sin(angle * 0.5f);
        tmp[0] = x * s;
        tmp[1] = y * s;
        tmp[2] = z * s;
        tmp[3] = (float) Math.cos(angle * 0.5f);
        mul(turn, b, tmp, 0, turn, b);
    }

    private static void copy(float[] a, int ia, float[] o, int io) {
        System.arraycopy(a, ia * 4, o, io * 4, 4);
    }

    /** o[io] = a[ia] times b[ib] (b first); o may be a or b. */
    private static void mul(float[] a, int ia, float[] b, int ib, float[] o, int io) {
        float ax = a[ia * 4], ay = a[ia * 4 + 1], az = a[ia * 4 + 2], aw = a[ia * 4 + 3];
        float bx = b[ib * 4], by = b[ib * 4 + 1], bz = b[ib * 4 + 2], bw = b[ib * 4 + 3];
        o[io * 4] = aw * bx + ax * bw + ay * bz - az * by;
        o[io * 4 + 1] = aw * by - ax * bz + ay * bw + az * bx;
        o[io * 4 + 2] = aw * bz + ax * by - ay * bx + az * bw;
        o[io * 4 + 3] = aw * bw - ax * bx - ay * by - az * bz;
    }

    /** (x, y, z) turned by q[i], into out. */
    private static void rotate(float[] q, int i, float x, float y, float z) {
        float qx = q[i * 4], qy = q[i * 4 + 1], qz = q[i * 4 + 2], qw = q[i * 4 + 3];
        float cx = qy * z - qz * y + qw * x, cy = qz * x - qx * z + qw * y, cz = qx * y - qy * x + qw * z;
        out[0] = x + 2f * (qy * cz - qz * cy);
        out[1] = y + 2f * (qz * cx - qx * cz);
        out[2] = z + 2f * (qx * cy - qy * cx);
    }
}
