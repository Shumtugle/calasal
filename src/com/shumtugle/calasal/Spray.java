package com.shumtugle.calasal;

import java.util.Random;

/** What the machine throws up: sheets and drops of water at its sides and behind, sand off its wheels. */
final class Spray {
    static final int MOST = 520, EACH = 8, MIST = 46;
    private final World w;
    private final Random rnd = new Random(4);
    private final float[] px = new float[MOST], py = new float[MOST], pz = new float[MOST];
    private final float[] vx = new float[MOST], vy = new float[MOST], vz = new float[MOST];
    private final float[] age = new float[MOST], life = new float[MOST], size = new float[MOST], kind = new float[MOST];
    private int next;
    private float owed, owedSand;
    /** What is drawn, far ones first: place, size; how much shows, kind (0 mist, 1 drops, 2 sand, 3 steam), its turn, its age. */
    final float[] out = new float[(MOST + MIST) * EACH];
    int count;
    private final Integer[] order = new Integer[MOST];
    private final float[] far = new float[MOST];

    Spray(World w) {
        this.w = w;
        for (int i = 0; i < MOST; i++) order[i] = i;
    }

    private float r() { return rnd.nextFloat() * 2f - 1f; }

    private void add(float x, float y, float z, float ax, float ay, float az, float l, float s, int k) {
        int i = next;
        next = (next + 1) % MOST;
        px[i] = x; py[i] = y; pz[i] = z;
        vx[i] = ax; vy[i] = ay; vz[i] = az;
        age[i] = 0f;
        life[i] = l;
        size[i] = s;
        kind[i] = k;
    }

    /** One great splash, as it lands or runs in. */
    void burst(float hard) {
        float fx = M4.sin(w.yaw), fz = -M4.cos(w.yaw), rx = -fz, rz = fx;
        for (int i = 0; i < 70 * hard; i++) {
            float s = (i & 1) == 0 ? -1f : 1f, a = 0.9f - 1.4f * rnd.nextFloat(), out = 2f + 4f * rnd.nextFloat();
            add(w.x + fx * a + rx * s * 0.55f, w.y + 0.3f, w.z + fz * a + rz * s * 0.55f,
                    w.vx * 0.72f + rx * s * out + r() * 0.6f, 1.8f + 4f * hard * rnd.nextFloat(), w.vz * 0.72f + rz * s * out + r() * 0.6f,
                    0.6f + 0.7f * rnd.nextFloat(), 0.12f + 0.32f * rnd.nextFloat(), i % 3 == 0 ? 0 : 1);
        }
    }

    /** A splash of its own somewhere, small. */
    void burst(float x, float y, float z, float hard) {
        for (int i = 0; i < 90 * hard; i++) {
            float a = 6.283f * rnd.nextFloat(), out = (0.6f + 2.2f * rnd.nextFloat()) * (0.5f + hard);
            add(x + 0.15f * M4.cos(a), y + 0.05f, z + 0.15f * M4.sin(a), out * M4.cos(a), (1.2f + 2.6f * rnd.nextFloat()) * (0.6f + hard), out * M4.sin(a) - 0.6f,
                    0.4f + 0.4f * rnd.nextFloat(), 0.05f + 0.13f * rnd.nextFloat(), i % 3 == 0 ? 0 : 1);
        }
    }

    /** What a stone foot throws up out of a wet street. */
    void tread(float x, float y, float z, float ax, float az, float hard) {
        for (int i = 0, n = Math.round(9f * hard); i < n; i++) add(x + 0.12f * r(), y + 0.04f, z + 0.12f * r(), ax * (0.3f + rnd.nextFloat()) + 1.1f * r(), hard * (0.8f + 1.5f * rnd.nextFloat()), az * (0.3f + rnd.nextFloat()) + 1.1f * r(),
                0.24f + 0.22f * rnd.nextFloat(), 0.020f + 0.045f * rnd.nextFloat(), i % 4 == 0 ? 0 : 1);
    }

    /** What a small paw throws up: a few drops, ahead and to its side. */
    void paw(float x, float y, float z, float ax, float az, float hard) {
        for (int i = 0; i < 5; i++) add(x + 0.05f * r(), y + 0.02f, z + 0.05f * r(), ax * (0.4f + rnd.nextFloat()) + 0.35f * r(), hard * (0.7f + 0.9f * rnd.nextFloat()), az * (0.4f + rnd.nextFloat()) + 0.35f * r(),
                0.28f + 0.22f * rnd.nextFloat(), 0.018f + 0.040f * rnd.nextFloat(), i == 0 ? 0 : 1);
    }

    /** A drop off a wet coat, straight down. */
    void drip(float x, float y, float z) { add(x + 0.10f * r(), y, z + 0.10f * r(), w.vx * 0.8f + 0.15f * r(), -0.2f, w.vz * 0.8f + 0.15f * r(), 0.45f, 0.012f + 0.014f * rnd.nextFloat(), 1); }

    /** One flung off all round. */
    void fling(float x, float y, float z) {
        float a = 6.283f * rnd.nextFloat(), out = 1.2f + 2.2f * rnd.nextFloat();
        add(x + 0.12f * M4.cos(a), y + 0.10f * r(), z + 0.12f * M4.sin(a), w.vx + out * M4.cos(a), 0.6f + 1.6f * rnd.nextFloat(), w.vz + out * M4.sin(a), 0.45f, 0.010f + 0.016f * rnd.nextFloat(), 1);
    }

    /** A little sand thrown up. */
    void kick(float x, float y, float z, float ax, float az, float s) {
        add(x + 0.08f * r(), y, z + 0.08f * r(), ax + 0.3f * r(), 0.5f + 0.8f * rnd.nextFloat(), az + 0.3f * r(), 0.35f + 0.25f * rnd.nextFloat(), s * (0.6f + rnd.nextFloat()), 2);
    }

    /** Chips of ice off a hard blow: white, small, soon down. */
    void chips(float x, float y, float z, float ax, float az, float much) {
        for (int i = 0; i < 26 * much; i++) add(x + 0.08f * r(), y, z + 0.08f * r(), ax * rnd.nextFloat() + (0.4f + 1.1f * much) * r(), (0.6f + 1.9f * rnd.nextFloat()) * (0.5f + 0.7f * much), az * rnd.nextFloat() + (0.4f + 1.1f * much) * r(), 0.30f + 0.35f * rnd.nextFloat(), 0.018f + 0.030f * rnd.nextFloat(), i % 7 == 0 ? 0 : 1);
    }

    /** A puff of steam off the brum, from somewhere about its shoulders and back. */
    void steam(float much) {
        float a = 6.283f * rnd.nextFloat();
        add(w.x + 0.45f * M4.cos(a), w.y + 0.9f + 1.4f * rnd.nextFloat(), w.z + 0.45f * M4.sin(a), w.vx * 0.5f + 0.3f * r(), 0.9f + 0.8f * rnd.nextFloat(), w.vz * 0.5f + 0.3f * r(),
                1.3f + 1.1f * rnd.nextFloat(), (0.20f + 0.20f * rnd.nextFloat()) * (0.6f + 0.6f * much), 3);
    }

    /** A puff off another, so high about it, that goes so. */
    void steam(float x, float y, float z, float ax, float az, float much, float high) {
        float a = 6.283f * rnd.nextFloat();
        add(x + 0.35f * M4.cos(a), y + high + 0.9f * rnd.nextFloat(), z + 0.35f * M4.sin(a), ax * 0.45f + 0.3f * r(), 0.8f + 0.8f * rnd.nextFloat(), az * 0.45f + 0.3f * r(),
                1.0f + 1.0f * rnd.nextFloat(), (0.24f + 0.24f * rnd.nextFloat()) * (0.6f + 0.7f * much), 5);
    }

    /** A tongue of fire off one that burns, going with it. */
    void flame(float x, float y, float z, float ax, float az) {
        float a = 6.283f * rnd.nextFloat(), d = 0.15f + 0.35f * rnd.nextFloat();
        add(x + d * M4.cos(a), y + 0.4f + 2.0f * rnd.nextFloat(), z + d * M4.sin(a), ax * 0.8f, 1.5f + 1.3f * rnd.nextFloat(), az * 0.8f, 0.30f + 0.25f * rnd.nextFloat(), 0.11f + 0.11f * rnd.nextFloat(), 6);
    }

    /** A spark from somewhere, flung about that way as hard. */
    void spark(float x, float y, float z, float ax, float ay, float az, float hard) { add(x, y, z, ax + hard * r(), ay + hard * 0.8f * rnd.nextFloat(), az + hard * r(), 0.45f + 0.5f * rnd.nextFloat(), 0.030f + 0.03f * rnd.nextFloat(), 4); }

    void update(float dt) {
        float v = Math.abs(w.speed), fx = M4.sin(w.yaw), fz = -M4.cos(w.yaw), rx = -fz, rz = fx;
        if (w.afloat > 0.4f && v > 3f) {
            owed += dt * (30f + 15f * v) * Math.min(1f, v / 10f);
            while (owed > 1f) {
                owed -= 1f;
                float s = rnd.nextBoolean() ? 1f : -1f, lean = 1f + 0.8f * s * w.steer;
                float a = 1.45f - 1.3f * rnd.nextFloat(), side = (1.6f + 0.15f * v) * lean * (0.45f + rnd.nextFloat()), go = 0.72f + 0.2f * rnd.nextFloat();
                boolean mist = rnd.nextInt(2) == 0;
                add(w.x + fx * a + rx * s * 0.58f, w.y + 0.2f, w.z + fz * a + rz * s * 0.58f,
                        w.vx * go + rx * s * side, 0.9f + 0.13f * v * lean * rnd.nextFloat(), w.vz * go + rz * s * side,
                        mist ? 0.9f + 0.6f * rnd.nextFloat() : 0.45f + 0.4f * rnd.nextFloat(), mist ? 0.13f + 0.17f * rnd.nextFloat() : 0.09f + 0.16f * rnd.nextFloat(), mist ? 0 : 1);
            }
        } else owed = 0f;
        if (w.onSand() && v > 4f) {
            owedSand += dt * 3.2f * v;
            while (owedSand > 1f) {
                owedSand -= 1f;
                float s = rnd.nextBoolean() ? 1f : -1f, a = rnd.nextInt(3) == 0 ? 0.9f : -0.9f;
                add(w.x + fx * a + rx * s * 0.6f, w.y + 0.08f, w.z + fz * a + rz * s * 0.6f,
                        w.vx * 0.35f + rx * s * rnd.nextFloat() * 1.4f, 0.5f + 1.4f * rnd.nextFloat(), w.vz * 0.35f + rz * s * rnd.nextFloat() * 1.4f,
                        0.7f + 0.8f * rnd.nextFloat(), 0.22f + 0.4f * rnd.nextFloat(), 2);
            }
        }
        for (int i = 0; i < MOST; i++) {
            if (life[i] <= 0f) continue;
            age[i] += dt;
            if (age[i] >= life[i]) { life[i] = 0f; continue; }
            float air = kind[i] == 1f ? 0.5f : kind[i] == 4f ? 0.9f : 2.4f, fall = kind[i] == 4f ? 8f : kind[i] == 1f ? 9.8f : kind[i] == 0f ? 3.4f : kind[i] == 3f || kind[i] >= 5f ? -1.9f : 2.2f;
            float k = (float) Math.exp(-air * dt);
            vx[i] *= k; vz[i] *= k;
            vy[i] = vy[i] * k - fall * dt;
            px[i] += vx[i] * dt; py[i] += vy[i] * dt; pz[i] += vz[i] * dt;
        }
        count = 0;
        for (int i = 0; i < MOST; i++) {
            float dx = px[i] - w.eyeX, dy = py[i] - w.eyeY, dz = pz[i] - w.eyeZ;
            far[i] = life[i] <= 0f ? -1f : dx * dx + dy * dy + dz * dz;
        }
        java.util.Arrays.sort(order, new java.util.Comparator<Integer>() {
            public int compare(Integer a, Integer b) { return Float.compare(far[b], far[a]); }
        });
        fall();
        for (int n = 0; n < MOST; n++) {
            int i = order[n];
            if (far[i] < 0f) break;
            float t = age[i] / life[i];
            int o = count++ * EACH;
            out[o] = px[i]; out[o + 1] = py[i]; out[o + 2] = pz[i];
            out[o + 3] = size[i] * (kind[i] == 4f ? 1f - 0.4f * t : kind[i] == 6f ? 1.15f - 0.6f * t : 0.55f + (kind[i] == 1f ? 1.1f : 2.6f) * t);
            float show = Math.min(1f, t * 9f) * (1f - t) * (1f - t);
            // not in the rider's face
            out[o + 4] = show * Math.min(1f, Math.max(0f, far[i] - 0.35f) / 1.6f) * (kind[i] == 4f || kind[i] == 6f ? 1f : kind[i] == 0f ? 0.42f : kind[i] == 1f ? 0.85f : kind[i] == 3f || kind[i] == 5f ? 0.85f : 0.28f);
            out[o + 5] = kind[i];
            out[o + 6] = i * 2.4f;
            out[o + 7] = t;
        }
    }

    /** The mist where the falling water strikes the sea: puffs that rise and drift, each round and round. */
    private void fall() {
        for (int i = 0; i < MIST; i++) {
            float t = w.time * (0.16f + 0.1f * Noise.hash(i, 1, 1)) + Noise.hash(i, 2, 1);
            int turn = (int) t;
            t -= turn;
            float a = 6.283f * Noise.hash(i, 3, turn), d = 5.5f * Noise.hash(i, 4, turn);
            int o = count++ * EACH;
            out[o] = Rocks.fallX + M4.cos(a) * d * (0.5f + t) - 1.5f - 5f * t;
            out[o + 1] = 0.4f + 8.5f * t * Noise.hash(i, 5, turn);
            out[o + 2] = Rocks.fallZ + M4.sin(a) * d * (0.5f + t) - 3f * t;
            out[o + 3] = 1.8f + 4.6f * t;
            out[o + 4] = 0.30f * Math.min(1f, t * 5f) * (1f - t);
            out[o + 5] = 0f;
            out[o + 6] = i * 1.9f;
            out[o + 7] = t;
        }
    }
}
