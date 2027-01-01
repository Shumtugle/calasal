package com.shumtugle.calasal;

/**
 * She who plays: nobody else in the town is made so finely. Her gown lies on the boards, her arms are
 * bare. The bench is at the origin, 0.50 over the stage; the keys are before her, toward -z. Her trunk and
 * arms are one skin over a few joints of her own, the head and the hands are put on.
 */
final class Soloist {
    private static final int HIPS = 0, CHEST = 1, UP_L = 2, FORE_L = 3, UP_R = 4, FORE_R = 5;
    static final float[] SKIN = {0.58f, 0.355f, 0.245f}, HAIR = {0.060f, 0.026f, 0.013f}, LIPS = {0.34f, 0.035f, 0.040f}, IRIS = {0.10f, 0.13f, 0.075f}, GOWN = {0.78f, 0.42f, 0.045f};
    /** The light over the stage, as it comes to her. */
    private static final float LX = 0.57f, LY = 0.82f, LZ = -0.04f;

    final Cloth body;
    final Mesh head;
    final Mesh[] hand = new Mesh[2];
    private final Guest g;
    private final float[][] put = new float[6][16];
    private final float[] chest = new float[16], a = new float[16], b = new float[16];
    /** Where the head and either hand are, in her own frame. */
    final float[] top = new float[16];
    final float[][] grip = new float[2][16];
    /** Laid out anew since it was last handed on. */
    boolean fresh = true;

    private static Head.Face1 face() {
        return new Head.Face1().bones(0.985f, 0.96f, 0.05f, 1.04f, 0.05f).nose(0.98f, 0.93f, 0.35f).mouth(1.05f, 1.02f, 0.65f).eyes(1.0f, 0.45f, 0.26f, 0.55f);
    }

    Soloist() {
        Guest.Cut c = new Guest.Cut(false, 0.97f).gown(Mesh.SEQUIN, false, 0.500f, 0.330f, 9f).hands(-0.17f, 0.335f, -0.415f, 0f, 0f, -1f, 0.17f, 0.335f, -0.415f, 0f, 0f, -1f);
        c.floor = 0.50f;
        c.train = 0.13f;
        c.moves = true;
        g = new Guest(c);
        Mesh m = g.body(0.0105f).trim(), over = new Mesh();
        final Mesh sewn = m;
        over.of(0, 0, 1f, 0);
        over.stone(0f, g.headY + 0.015f, g.headZ - 0.03f, 0.072f, 0.12f, 0.095f, 2f, 0f, 1, 10);
        Clay.shade(m, over.trim(), 28, LX, LY, LZ);
        body = new Cloth(m, 6, new Cloth.Hang() {
            public void on(int i, float x, float y, float z, float[] w) {
                float up = Noise.step(0.10f, 0.34f, y), rest = 1f;
                int s = x < 0f ? 0 : 1;
                float[] p = g.sh[s], q = g.el[s], r = g.wr[s];
                float ux = q[0] - p[0], uy = q[1] - p[1], uz = q[2] - p[2], l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz), t = ((x - p[0]) * ux + (y - p[1]) * uy + (z - p[2]) * uz) / l;
                float vx = r[0] - q[0], vy = r[1] - q[1], vz = r[2] - q[2], k = (float) Math.sqrt(vx * vx + vy * vy + vz * vz), f = ((x - q[0]) * vx + (y - q[1]) * vy + (z - q[2]) * vz) / k;
                float near = Math.min(Clay.limb(x, y, z, p[0], p[1], p[2], 0f, q[0], q[1], q[2], 0f), Clay.limb(x, y, z, q[0], q[1], q[2], 0f, r[0], r[1], r[2], 0f));
                // the gown stays with the trunk
                float arm = sewn.v.get(i * Mesh.BYTES + 21) == Mesh.SEQUIN ? 0f : Noise.step(-0.045f, 0.055f, t) * Noise.step(0.085f, 0.058f, near) * Noise.step(0.085f, 0.115f, Math.abs(x)), fore = Noise.step(-0.03f, 0.035f, f);
                w[UP_L + s * 2] = arm * (1f - fore);
                w[FORE_L + s * 2] = arm * fore;
                rest -= arm;
                w[CHEST] = rest * up;
                w[HIPS] = rest * (1f - up);
            }
        });
        head = Audience.head(face(), Head.KNOT, 144, 0.0045f, true, LX, LY, LZ);
        for (int s = 0; s < 2; s++) hand[s] = hand(s);
        pose(0f, 0f, 0f);
    }

    /** A hand that plays, its wrist at the origin, pointing along -z, its back up. */
    private static Mesh hand(final int s) {
        final float[][] f = new float[5][];
        for (int i = 0; i < 5; i++) f[i] = Guest.bones(i, 0.97f, i == 4 ? 0f : 0.36f);
        // the fingers stand a little up from the knuckles before they come down
        for (int i = 0; i < 4; i++) for (int j = 1; j < 4; j++) f[i][j * 3 + 2] += 0.009f;
        final float g = s == 0 ? 1f : -1f;
        Clay c = new Clay() {
            @Override
            float at(float x, float y, float z) {
                // its frame: along, toward the thumb, out of the back
                float d = Guest.palm(-z, g * x, y, f, 0.95f, 0.90f);
                d = melt(d, limb(x, y, z, 0f, 0f, 0.008f, 0.0190f, 0f, 0f, 0.0f, 0.0200f), 0.01f);
                // sinews
                for (int i = 0; i < 4; i++) d -= 0.0009f * bell(g * x - f[i][1] * (0.35f + 0.65f * Math.min(1f, -z / 0.085f)), 0.0022f) * step(0.004f, 0.012f, y) * step(-0.02f, -0.045f, z) * step(-0.095f, -0.075f, z);
                return d;
            }

            @Override
            void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o) {
                float red = 0.14f, dark = 0f, lip = 0f;
                for (int i = 0; i < 5; i++) {
                    float[] b = f[i];
                    float px = -z - b[9], py = g * x - b[10], pz = y - b[11], tip = (float) Math.sqrt(px * px + py * py + pz * pz);
                    red = Math.max(red, 0.55f * step(0.026f, 0.008f, tip));
                    px = -z - b[3]; py = g * x - b[4]; pz = y - b[5];
                    red = Math.max(red, 0.45f * step(0.014f, 0.004f, (float) Math.sqrt(px * px + py * py + pz * pz)));
                    // the nails
                    float ex = b[9] - b[6], ey = b[10] - b[7], ez = b[11] - b[8], l = (float) Math.sqrt(ex * ex + ey * ey + ez * ez), along = ((-z - b[6]) * ex + (g * x - b[7]) * ey + (y - b[8]) * ez) / l, out = (-nz * -ez + ny * ex) / l;
                    if (tip < 0.016f && along > l - 0.010f && along < l + 0.0045f && out > 0.55f) lip = Math.max(lip, 0.85f * step(0.55f, 0.72f, out));
                }
                m.of(0, (int) (255f * red) << 16 | (int) (255f * dark) << 8 | (int) (255f * lip), 0.45f, Mesh.SKIN);
            }
        };
        Mesh m = new Mesh();
        c.net(m, -0.075f, -0.10f, -0.205f, 0.075f, 0.045f, 0.055f, 0.0030f);
        // a thin gold ring about the wrist
        if (s == 1) {
            m.of(0, 0xC99A3C, 0.2f, Mesh.GLOSS);
            float[] p = new float[21 * 4];
            for (int i = 0; i <= 20; i++) { float t = 0.314159f * i; p[i * 4] = 0.0262f * M4.cos(t); p[i * 4 + 1] = 0.0235f * M4.sin(t) - 0.001f; p[i * 4 + 2] = 0.004f + 0.006f * M4.cos(t); p[i * 4 + 3] = 0.0012f; }
            m.pipe(p, 6);
        }
        m.trim();
        Clay.shade(m, null, 24, LX, LY, LZ);
        return m;
    }

    private static final float[] LAP_L = {-0.075f, 0.175f, -0.255f}, LAP_R = {0.070f, 0.200f, -0.245f}, OVER_L = {-0.20f, 0.425f, -0.400f}, OVER_R = {0.22f, 0.445f, -0.400f}, KEYS_L = {-0.19f, 0.338f, -0.432f}, KEYS_R = {0.19f, 0.338f, -0.432f};

    private final float[][] to = new float[2][3];

    /** How she sits: the hands up from the lap to over the keys so far, and from there so far down; breathing by the time. */
    void pose(float time, float lift, float down) {
        float breath = M4.sin(time * 1.25f), in = 4f * lift * (1f - lift), lean = -0.05f + 0.013f * breath - 0.05f * in + 0.13f * down;
        for (int k = 0; k < 3; k++) for (int s = 0; s < 2; s++) {
            float[] p = s == 0 ? LAP_L : LAP_R, q = s == 0 ? OVER_L : OVER_R, r = s == 0 ? KEYS_L : KEYS_R;
            to[s][k] = p[k] + (q[k] - p[k]) * lift + (r[k] - q[k]) * down;
        }
        for (int s = 0; s < 2; s++) { to[s][1] += 0.05f * in + 0.003f * breath * (1f - lift); to[s][2] -= 0.05f * in; }
        // the chest about the small of the back
        M4.place(put[HIPS], 0f, 0f, 0f, 0f, 0f, 0f);
        M4.place(chest, 0f, 0.16f, 0.03f, 0f, -lean, 0.012f * M4.sin(time * 0.43f));
        for (int k = 0; k < 3; k++) chest[12 + k] -= chest[4 + k] * 0.16f + chest[8 + k] * 0.03f;
        System.arraycopy(chest, 0, put[CHEST], 0, 16);
        float nod = -0.20f - 0.14f * lift + 0.34f * in - 0.05f * down + 0.015f * breath;
        Audience.turned(top, chest, 0f, g.headY, g.headZ, 0.05f * M4.sin(time * 0.31f) * (1f - lift), nod, 0.02f * M4.sin(time * 0.27f));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1f : 1f;
            float[] p = g.sh[s], sh = new float[3], t = to[s];
            for (int k = 0; k < 3; k++) sh[k] = chest[k] * p[0] + chest[4 + k] * p[1] + chest[8 + k] * p[2] + chest[12 + k];
            sh[1] += 0.012f * in;
            float[] e = Guest.elbow(sh, t, 0.292f * g.k, 0.262f * g.k, side, 0.25f + 0.25f * lift, 0.55f - 0.25f * lift);
            bone(put[UP_L + 2 * s], p, g.el[s], g.wr[s], sh, e, t);
            bone(put[FORE_L + 2 * s], g.el[s], g.wr[s], p, e, t, sh);
            // the hand: along the keys, or folded in the lap
            float yaw = side * (-0.95f * (1f - lift) * (1f - lift) - 0.10f * lift), droop = (-0.28f) * (1f - lift) + lift * (1f - down) * -0.34f + down * -0.06f;
            M4.place(grip[s], t[0], t[1], t[2], yaw, droop, side * (0.10f - 0.05f * lift));
        }
        body.lay(put);
        fresh = true;
    }

    /** What carries a bone from where it was made to where it is: its two ends, and the third place that says how it is turned. */
    private void bone(float[] o, float[] p, float[] q, float[] r, float[] p1, float[] q1, float[] r1) {
        frame(a, p, q, r);
        frame(b, p1, q1, r1);
        M4.invert(a, a);
        M4.mul(o, b, a);
    }

    private static void frame(float[] o, float[] p, float[] q, float[] r) {
        float ax = q[0] - p[0], ay = q[1] - p[1], az = q[2] - p[2], l = (float) Math.sqrt(ax * ax + ay * ay + az * az), bx = r[0] - p[0], by = r[1] - p[1], bz = r[2] - p[2];
        ax /= l; ay /= l; az /= l;
        float cx = ay * bz - az * by, cy = az * bx - ax * bz, cz = ax * by - ay * bx, m = (float) Math.sqrt(cx * cx + cy * cy + cz * cz) + 1e-9f;
        cx /= m; cy /= m; cz /= m;
        o[0] = ax; o[1] = ay; o[2] = az; o[3] = 0f;
        o[4] = cy * az - cz * ay; o[5] = cz * ax - cx * az; o[6] = cx * ay - cy * ax; o[7] = 0f;
        o[8] = cx; o[9] = cy; o[10] = cz; o[11] = 0f;
        o[12] = p[0]; o[13] = p[1]; o[14] = p[2]; o[15] = 1f;
    }
}
