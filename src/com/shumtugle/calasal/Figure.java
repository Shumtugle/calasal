package com.shumtugle.calasal;

/**
 * A figure on the skeleton: on every bone what hangs on it, laid out round the rest pose; where each
 * bone is now, from the motions, one over another; how the whole of it leans.
 */
class Figure {
    final Moves moves;
    final Mesh[] on;                                          // what hangs on each bone; null, nothing
    final float[][] put;                                      // where each bone's things are now
    final float[] q, p;
    private final float size;

    Figure(Moves moves, float size) {
        this.moves = moves;
        this.size = size;
        on = new Mesh[moves.bone.length];
        put = new float[on.length][16];
        q = new float[on.length * 4];
        p = new float[on.length * 3];
    }

    private static void turn(float[] o, float[] q, int i, float x, float y, float z) {
        float a = q[i], b = q[i + 1], c = q[i + 2], w = q[i + 3];
        o[0] = 1 - 2 * (b * b + c * c); o[4] = 2 * (a * b - c * w); o[8] = 2 * (a * c + b * w);
        o[1] = 2 * (a * b + c * w); o[5] = 1 - 2 * (a * a + c * c); o[9] = 2 * (b * c - a * w);
        o[2] = 2 * (a * c - b * w); o[6] = 2 * (b * c + a * w); o[10] = 1 - 2 * (a * a + b * b);
        o[3] = o[7] = o[11] = 0f;
        o[12] = x; o[13] = y; o[14] = z; o[15] = 1f;
    }

    private final float[] world = new float[16], now = new float[16], rest = new float[16], q2 = new float[128], p2 = new float[96];

    /** Part of the way (0 to 1) from one motion's moment to another's. */
    void stand(int a, float ta, int b, float tb, float mix) {
        moves.pose(a, ta, q, p);
        if (mix > 0f) over(b, tb, mix);
    }

    /** And so much of a third over that. */
    void over(int a, float ta, float mix) {
        if (mix <= 0f) return;
        moves.pose(a, ta, q2, p2);
        mix(q2, p2, mix);
    }

    private void mix(float[] q2, float[] p2, float mix) {
        for (int i = 0; i < on.length; i++) {
            float dot = 0f, l = 0f;
            for (int k = 0; k < 4; k++) dot += q[i * 4 + k] * q2[i * 4 + k];
            float g = dot < 0f ? -mix : mix;
            for (int k = 0; k < 4; k++) {
                q[i * 4 + k] = q[i * 4 + k] * (1f - mix) + q2[i * 4 + k] * g;
                l += q[i * 4 + k] * q[i * 4 + k];
            }
            l = (float) Math.sqrt(l);
            for (int k = 0; k < 4; k++) q[i * 4 + k] /= l;
            for (int k = 0; k < 3; k++) p[i * 3 + k] += (p2[i * 3 + k] - p[i * 3 + k]) * mix;
        }
    }

    // the pose as it was last seen, and as it was when something else began: the one goes over into the other, never at once
    private final float[] qSeen = new float[128], pSeen = new float[96], qWas = new float[128], pWas = new float[96];
    private float part = 9f, partLong = 0.18f;

    /** Something else begins now: from the pose it is in, over so long. */
    void part(float seconds) {
        System.arraycopy(qSeen, 0, qWas, 0, q.length);
        System.arraycopy(pSeen, 0, pWas, 0, p.length);
        part = 0f;
        partLong = seconds;
    }

    /** How the weight of it goes: forward (back, under 0) and aside over the hips, the arms swung forward; radians. */
    float bow, sway, reach;

    private static final int SPINE = 2, ARM_L = 8, ARM_R = 12, THIGH_L = 15;

    /** The bones from one to another turned about a joint: over by so much, aside by so much. */
    void swing(int from, int to, int joint, float over, float aside) {
        float cx = M4.cos(over * 0.5f), sx = -M4.sin(over * 0.5f), cz = M4.cos(aside * 0.5f), sz = -M4.sin(aside * 0.5f);
        // about x, then about z
        float ax = sx * cz, ay = sx * sz, az = cx * sz, aw = cx * cz;
        float ox = p[joint * 3], oy = p[joint * 3 + 1], oz = p[joint * 3 + 2];
        for (int i = from; i <= to; i++) {
            int o = i * 4;
            float x = q[o], y = q[o + 1], z = q[o + 2], w = q[o + 3];
            q[o] = aw * x + ax * w + ay * z - az * y;
            q[o + 1] = aw * y - ax * z + ay * w + az * x;
            q[o + 2] = aw * z + ax * y - ay * x + az * w;
            q[o + 3] = aw * w - ax * x - ay * y - az * z;
            float dx = p[i * 3] - ox, dy = p[i * 3 + 1] - oy, dz = p[i * 3 + 2] - oz;
            float tx = 2f * (ay * dz - az * dy), ty = 2f * (az * dx - ax * dz), tz = 2f * (ax * dy - ay * dx);
            p[i * 3] = ox + dx + aw * tx + ay * tz - az * ty;
            p[i * 3 + 1] = oy + dy + aw * ty + az * tx - ax * tz;
            p[i * 3 + 2] = oz + dz + aw * tz + ax * ty - ay * tx;
        }
    }

    /** The pose finished: what was before still in it, its weight thrown as it goes; and the figure there, turned so (0 looks along -z). */
    void done(float x, float y, float z, float yaw, float dt) {
        if (part < partLong) {
            float k = part / partLong;
            mix(qWas, pWas, 1f - k * k * (3f - 2f * k));
        }
        part += dt;
        System.arraycopy(q, 0, qSeen, 0, q.length);
        System.arraycopy(p, 0, pSeen, 0, p.length);
        if (Math.abs(bow) + Math.abs(sway) > 1e-4f) {
            // a third in the small of the back, the rest a joint higher
            swing(SPINE, THIGH_L - 1, SPINE, bow * 0.35f, sway * 0.35f);
            swing(SPINE + 1, THIGH_L - 1, SPINE + 1, bow * 0.65f, sway * 0.65f);
        }
        if (Math.abs(reach) > 1e-4f) {
            swing(ARM_L, ARM_L + 2, ARM_L, -reach, 0f);
            swing(ARM_R, ARM_R + 2, ARM_R, -reach * 0.85f, 0f);
        }
        set(x, y, z, yaw);
    }

    /** Every bone is wanted, not only those something hangs on. */
    boolean every;

    /** What hangs on the bones put where the pose in q and p has them, the figure there and turned so. */
    void set(float x, float y, float z, float yaw) {
        int n = on.length;
        M4.place(world, x, y, z, yaw, 0f, 0f);
        for (int i = 0; i < 12; i++) world[i] *= size;
        for (int i = 0; i < n; i++) {
            if (on[i] == null && !every) continue;
            turn(now, q, i * 4, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]);
            turn(rest, moves.restQ, i * 4, moves.restP[i * 3], moves.restP[i * 3 + 1], moves.restP[i * 3 + 2]);
            M4.invert(rest, rest);
            M4.mul(put[i], now, rest);
            M4.mul(put[i], world, put[i]);
        }
    }

    int triangles() {
        int n = 0;
        for (Mesh x : on) if (x != null) n += x.count / 3;
        return n;
    }
}
