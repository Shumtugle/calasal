package com.shumtugle.calasal;

/**
 * The town's helicopter, made for the tall: a broad cabin all glass before, two motors on its roof,
 * a long boom, four blades. Its nose looks along -z. It goes round over the town and the sea by
 * itself, unless there is something for it to do; not in a storm.
 */
final class Copter {
    // along it: where, half its breadth, its belly, its back
    private static final float[][] LINE = {{-3.05f, 0.02f, 1.34f, 1.40f}, {-2.95f, 0.42f, 1.02f, 1.74f}, {-2.62f, 0.80f, 0.80f, 2.16f}, {-2.05f, 1.08f, 0.64f, 2.62f}, {-1.20f, 1.24f, 0.56f, 2.98f}, {0f, 1.27f, 0.55f, 3.10f}, {1.2f, 1.22f, 0.62f, 3.08f}, {2.0f, 1.02f, 0.94f, 3.00f}, {2.8f, 0.68f, 1.56f, 2.90f}, {3.6f, 0.42f, 2.02f, 2.78f}, {5.0f, 0.30f, 2.18f, 2.70f}, {8.4f, 0.16f, 2.38f, 2.68f}};
    private static final int CREAM = 0xF2E7CF, TEAL = 0x1F5F69, CORAL = 0xD8553A, IRON = 0x23282A;
    static final float MAST = 3.95f, REACH = 5.6f, TAIL_Z = 8.1f, TAIL_Y = 3.25f;

    private static void line(float z, float[] o) {
        int i = 0;
        while (i < LINE.length - 2 && z > LINE[i + 1][0]) i++;
        float[] a = LINE[Math.max(0, i - 1)], b = LINE[i], c = LINE[i + 1], d = LINE[Math.min(LINE.length - 1, i + 2)];
        float h = c[0] - b[0], t = Math.max(0f, Math.min(1f, (z - b[0]) / h)), t2 = t * t, t3 = t2 * t;
        for (int k = 1; k < 4; k++) {
            float mb = (c[k] - a[k]) / Math.max(0.1f, c[0] - a[0]) * h, mc = (d[k] - b[k]) / Math.max(0.1f, d[0] - b[0]) * h;
            o[k] = (2f * t3 - 3f * t2 + 1f) * b[k] + (t3 - 2f * t2 + t) * mb + (3f * t2 - 2f * t3) * c[k] + (t3 - t2) * mc;
        }
    }

    /** A band of the skin on one side: along from z0 to z1, up from one height to another as far as there is any; let out by so much. */
    private static void band(Mesh o, final int s, final float z0, final float z1, final float y0, final float y1, final float out, int n, int m) {
        final float[] l = new float[4];
        Mesh.Surf f = new Mesh.Surf() {
            public void at(float u, float v, float[] p) {
                float z = z0 + (z1 - z0) * (s > 0 ? 1f - u : u);
                line(z, l);
                float lo = Math.max(l[2], Math.min(l[3], y0)), hi = Math.max(l[2], Math.min(l[3], y1));
                // closer together where it closes over the top and under the belly
                float e = y1 > 90f ? M4.sin(1.5708f * v) : y0 < -90f ? 1f - M4.cos(1.5708f * v) : v, y = lo + (hi - lo) * e, q = Math.abs(2f * (y - l[2]) / Math.max(0.01f, l[3] - l[2]) - 1f);
                float x = l[1] * (float) Math.pow(Math.max(0f, 1f - Math.pow(q, 2.7)), 1 / 2.7);
                p[0] = s * (x + out * Math.min(1f, x * 4f));
                p[1] = y + out * (y > 2f || z < -2.2f && y > 1.5f ? Math.max(0f, q - 0.3f) * 1.4f : 0f);
                p[2] = z - (z < -2f ? out : 0f);
            }
        };
        o.skin(f, n, m, z1 - z0, 1f);
    }

    static Mesh build(boolean fine) {
        Mesh o = new Mesh();
        int n = fine ? 44 : 16, m = fine ? 9 : 4;
        for (int s = -1; s <= 1; s += 2) {
            o.of(Mesh.PLASTER, TEAL, 0.24f, Mesh.PAINT);
            band(o, s, -3.05f, 8.4f, -99f, 1.26f, 0f, n, m);
            o.of(Mesh.PLASTER, CORAL, 0.24f, Mesh.PAINT);
            band(o, s, -3.05f, 8.4f, 1.26f, 1.44f, 0f, n, 1);
            o.of(Mesh.PLASTER, CREAM, 0.24f, Mesh.PAINT);
            band(o, s, -3.05f, 8.4f, 1.44f, 99f, 0f, n, m);
            // glass: before, and in the sides
            o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
            band(o, s, -3.0f, -1.42f, 1.62f, 2.80f, 0.030f, fine ? 20 : 8, fine ? 9 : 3);
        }
        for (int s = -1; s <= 1; s += 2) {
            // the wide door slid back on this side; on the other a window in it
            if (s < 0) {
                o.of(Mesh.PLASTER, 0x14191B, 0.9f, Mesh.DULL);
                o.open = 0.25f;
                band(o, s, -1.18f, 0.28f, 0.86f, 2.78f, 0.022f, fine ? 8 : 3, fine ? 8 : 3);
                o.open = 1f;
            } else {
                o.of(Mesh.PLASTER, 0xFF3040, 0.06f, Mesh.GLASS);
                band(o, s, -1.12f, 0.22f, 1.72f, 2.66f, 0.022f, fine ? 8 : 3, fine ? 5 : 2);
            }
            // the motors, their mouths and pipes
            o.of(Mesh.PLASTER, CREAM, 0.26f, Mesh.PAINT);
            o.stone(s * 0.46f, 3.22f, 0.35f, 0.33f, 0.27f, 1.25f, 4f, 0f, 1, fine ? 12 : 5);
            o.of(Mesh.PLASTER, IRON, 0.5f, Mesh.METAL);
            o.stone(s * 0.46f, 3.22f, -0.86f, 0.21f, 0.17f, 0.10f, 4f, 0f, 1, fine ? 8 : 4);
            o.pipe(new float[]{s * 0.50f, 3.24f, 1.4f, 0.13f, s * 0.62f, 3.30f, 1.85f, 0.15f}, fine ? 10 : 5);
            // what it stands on
            o.pipe(new float[]{s * 1.28f, 0.20f, -2.25f, 0.045f, s * 1.30f, 0.07f, -1.95f, 0.055f, s * 1.30f, 0.055f, 1.5f, 0.055f}, fine ? 8 : 4);
            for (int e = -1; e <= 1; e += 2) o.pipe(new float[]{s * 0.72f, 0.72f, e * 0.95f, 0.05f, s * 1.10f, 0.50f, e * 0.98f, 0.05f, s * 1.30f, 0.07f, e * 1.0f, 0.045f}, fine ? 8 : 4);
            o.of(Mesh.WOOD, 0x8A6A48, 0.8f, Mesh.DULL);
            o.box(s * 1.36f - 0.16f, 0.50f, -1.2f, s * 1.36f + 0.16f, 0.55f, 0.5f);
            // the tailplane, an upright at its end
            o.of(Mesh.PLASTER, TEAL, 0.26f, Mesh.PAINT);
            o.stone(s * 0.85f, 2.60f, 6.7f, 0.78f, 0.035f, 0.32f, 6f, 0f, 1, fine ? 8 : 4);
            o.of(Mesh.PLASTER, CORAL, 0.26f, Mesh.PAINT);
            o.stone(s * 1.62f, 2.74f, 6.75f, 0.03f, 0.34f, 0.34f, 5f, 0f, 1, fine ? 8 : 4);
        }
        // the fin, swept back; the mast
        o.of(Mesh.PLASTER, TEAL, 0.26f, Mesh.PAINT);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.05f;
            if (s > 0) o.quad(x, 2.45f, 8.55f, x, 2.45f, 7.3f, x, 4.15f, 8.55f, x, 4.15f, 9.15f); else o.quad(x, 2.45f, 7.3f, x, 2.45f, 8.55f, x, 4.15f, 9.15f, x, 4.15f, 8.55f);
        }
        o.quad(0.05f, 2.45f, 7.3f, -0.05f, 2.45f, 7.3f, -0.05f, 4.15f, 8.55f, 0.05f, 4.15f, 8.55f);
        o.quad(-0.05f, 2.45f, 8.55f, 0.05f, 2.45f, 8.55f, 0.05f, 4.15f, 9.15f, -0.05f, 4.15f, 9.15f);
        o.quad(0.05f, 4.15f, 8.55f, -0.05f, 4.15f, 8.55f, -0.05f, 4.15f, 9.15f, 0.05f, 4.15f, 9.15f);
        o.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
        o.lathe(0f, 0f, new float[]{0.30f, 3.0f, 0.22f, 3.4f, 0.09f, 3.5f, 0.09f, MAST}, fine ? 12 : 6);
        // lamps: red under the belly, white at the tail
        o.of(Mesh.PLASTER, 0xFF4030, 0.3f, Mesh.LAMP);
        o.stone(0f, 0.50f, 0.6f, 0.09f, 0.06f, 0.09f, 2f, 0f, 1, 6);
        o.of(Mesh.PLASTER, 0xFFF1D0, 0.3f, Mesh.LAMP);
        o.stone(0f, 4.2f, 8.9f, 0.07f, 0.06f, 0.07f, 2f, 0f, 1, 6);
        // the town's crest on either side, behind the door
        if (fine) for (int s = -1; s <= 1; s += 2) {
            float[] at = new float[16];
            M4.place(at, s * 1.30f, 0f, 0f, s * 1.5708f, 0f, 0f);
            o.at = at;
            // in this frame what is along the machine goes along x
            Emblem.put(o, s * 1.02f, 2.20f, 0f, 1.0f);
            o.at = null;
        }
        return o.trim();
    }

    /** The blades about their hub at 0: four of them, long; or the two little ones at the tail, which turn about x. */
    static Mesh blades(boolean tail) {
        Mesh o = new Mesh();
        int n = tail ? 2 : 4;
        o.of(Mesh.PLASTER, IRON, 0.45f, Mesh.METAL);
        o.stone(0f, 0f, 0f, tail ? 0.07f : 0.26f, tail ? 0.08f : 0.12f, tail ? 0.08f : 0.26f, 3f, 0f, 1, 8);
        for (int k = 0; k < n; k++) {
            float[] at = new float[16];
            if (tail) M4.place(at, 0f, 0f, 0f, 0f, 3.14159f * k, 0f); else M4.place(at, 0f, 0f, 0f, 1.5708f * k, 0f, 0f);
            o.at = at;
            float w = tail ? 0.07f : 0.15f, r = tail ? 0.85f : REACH, e = tail ? 0.7f : 5.0f;
            o.of(Mesh.PLASTER, 0x2C3133, 0.5f, Mesh.PAINT);
            o.box(tail ? -0.012f : -w, tail ? -w : 0.0f, -e, tail ? 0.012f : w, tail ? w : 0.035f, -0.1f);
            o.of(Mesh.PLASTER, 0xE9B94A, 0.5f, Mesh.PAINT);
            o.box(tail ? -0.012f : -w, tail ? -w : 0.0f, -r, tail ? 0.012f : w, tail ? w : 0.035f, -e);
        }
        o.at = null;
        return o.trim();
    }

    // ---- where it is ----

    float x, y, z, yaw, pitch, roll, spin;
    /** Whether it is about at all; how loud, how near on the left or the right. */
    boolean up;
    float loud, pan;
    /** Someone else says where it is to go: a place in the air; and how fast it may. */
    boolean sent;
    float toX, toY, toZ, most = 18f;
    private float vx, vy, vz, along = 60f, jolt;
    private final World w;

    Copter(World w) { this.w = w; }

    // its round: over the villas, up along the boulevard, about the hills, down over the old town, out past the lighthouse
    private static final float[] ROUND = {-330f, 330f, -180f, 470f, -30f, 440f, 20f, 330f, 70f, 170f, 150f, 20f, 210f, -130f, 90f, -260f, -110f, -230f, -260f, -90f, -390f, 90f};

    private static float bend(int k, float t, int c) {
        int n = ROUND.length / 2;
        float a = ROUND[((k - 1 + n) % n) * 2 + c], b = ROUND[(k % n) * 2 + c], d = ROUND[((k + 1) % n) * 2 + c], e = ROUND[((k + 2) % n) * 2 + c];
        return 0.5f * (2f * b + (d - a) * t + (2f * a - 5f * b + 4f * d - e) * t * t + (3f * b - a - 3f * d + e) * t * t * t);
    }

    /** Put there at once, looking so. */
    void set(float ax, float ay, float az, float turned) {
        x = ax; y = ay; z = az; yaw = turned;
        vx = vy = vz = pitch = roll = 0f;
        up = true;
    }

    /** A gust takes it: a lurch, and it steadies itself. */
    void gust() { jolt = 1f; }

    void update(float dt) {
        spin += dt * 23f;
        if (spin > 6.2831853f) spin -= 6.2831853f;
        jolt = Math.max(0f, jolt - dt * 0.7f);
        boolean may = w.mood != World.STORM && (sent || w.tale.step == Prologue.OVER);
        if (!sent) {
            along += dt * 0.155f;
            int k = (int) Math.floor(along);
            float t = along - k, h = 0.02f;
            toX = bend(k, t, 0);
            toZ = bend(k, t, 1);
            toY = 78f + 7f * M4.sin(along * 1.7f);
            most = 26f;
            // out over the sea it may leave, and there it comes back
            if (!up && may) { set(toX, toY, toZ, 0f); vx = (bend(k, t + h, 0) - toX) / h * 0.155f; vz = (bend(k, t + h, 1) - toZ) / h * 0.155f; yaw = (float) Math.atan2(vx, -vz); }
        }
        if (!may) { up = false; loud = 0f; return; }
        up = true;
        float dx = toX - x, dy = toY - y, dz = toZ - z, d = (float) Math.sqrt(dx * dx + dz * dz), want = Math.min(most, d * 0.55f), ax = 0f, az = 0f;
        if (d > 0.01f) { ax = dx / d * want; az = dz / d * want; }
        float px = vx, pz = vz, g = Math.min(1f, dt * 0.95f);
        vx += (ax - vx) * g;
        vz += (az - vz) * g;
        vy += (Math.max(-6f, Math.min(6f, dy * 0.6f)) - vy) * Math.min(1f, dt * 1.4f);
        x += vx * dt;
        y += vy * dt;
        z += vz * dt;
        float fast = (float) Math.sqrt(vx * vx + vz * vz);
        if (fast > 2f) {
            float turn = (float) Math.IEEEremainder(Math.atan2(vx, -vz) - yaw, 2 * Math.PI);
            yaw += Math.max(-0.9f, Math.min(0.9f, turn * 1.6f)) * dt;
        }
        float s = M4.sin(yaw), c = M4.cos(yaw), gx = (vx - px) / Math.max(1e-3f, dt), gz = (vz - pz) / Math.max(1e-3f, dt);
        float ahead = gx * s - gz * c, aside = gx * c + gz * s;
        // nose down to go, up to stop; into its turns
        pitch += (Math.max(-0.3f, Math.min(0.3f, -0.0065f * (vx * s - vz * c) - 0.035f * ahead)) - pitch) * Math.min(1f, dt * 2.2f);
        roll += (Math.max(-0.4f, Math.min(0.4f, -0.055f * aside)) - roll) * Math.min(1f, dt * 2.2f);
        float ex = x - w.eyeX, ey = y - w.eyeY, ez = z - w.eyeZ, far = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
        loud = Math.min(1f, 34f / (18f + far)) * Math.max(0f, 1f - far / 620f);
        pan = (ex * M4.cos(w.eyeYaw) + ez * M4.sin(w.eyeYaw)) / Math.max(12f, far);
    }

    /** How it hangs, the shake of a gust in it. */
    float lean() { return roll + 0.34f * jolt * M4.sin(jolt * 11f); }

    float nose() { return pitch + 0.12f * jolt * M4.sin(jolt * 17f + 1f); }

    /** A place on it, into o: aside, up, ahead. */
    void spot(float a, float b, float c, float[] o) {
        float s = M4.sin(yaw), q = M4.cos(yaw);
        o[0] = x + a * q + c * s;
        o[1] = y + b;
        o[2] = z + a * s - c * q;
    }
}
