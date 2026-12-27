package com.shumtugle.calasal;

/**
 * The long waves of the sea: a few trains of rounded, sharp-crested swell, each with its way, its
 * length and its height. The same sum moves the water's surface on the screen (water.vert) and
 * lifts what floats. The small ripples are drawn only.
 */
final class Waves {
    static final int N = 9;
    /** Each train: its way (x, z), its wave number, its height; its pace, its steepness. */
    final float[] shape = new float[N * 4], pace = new float[N * 4];
    private static final float[] LENGTH = {58f, 39f, 27f, 19f, 13.5f, 9.6f, 6.9f, 5.1f, 3.9f};
    private static final float[] TURN = {0.05f, -0.42f, 0.33f, -0.16f, 0.71f, -0.8f, 0.22f, 1.05f, -0.55f};
    private static final float[] SHARE = {0.30f, 0.25f, 0.2f, 0.15f, 0.105f, 0.075f, 0.052f, 0.038f, 0.028f};
    float size;

    Waves() {
        set(1f);
    }

    /** So high a sea: 1 a fair one. */
    void set(float s) {
        size = s;
        for (int i = 0; i < N; i++) {
            double way = Math.PI * 0.5 + 0.25 + TURN[i];
            float k = (float) (2 * Math.PI / LENGTH[i]);
            shape[i * 4] = (float) Math.cos(way);
            shape[i * 4 + 1] = (float) Math.sin(way);
            shape[i * 4 + 2] = k;
            shape[i * 4 + 3] = SHARE[i] * s;
            pace[i * 4] = (float) Math.sqrt(9.81 * k);
            pace[i * 4 + 1] = Math.min(0.85f / (k * SHARE[i] * s * N * 0.55f + 1e-4f), 1.25f);
            pace[i * 4 + 2] = i * 1.7f;
        }
    }

    /** How high the water stands at (x, z) at a time, where the waves have so much of their height. */
    float height(float x, float z, float t, float much) {
        // the crests lean in from the sides: look back for the point that came here
        float px = x, pz = z, h = 0f;
        for (int turn = 0; turn < 2; turn++) {
            float dx = 0f, dz = 0f;
            h = 0f;
            for (int i = 0; i < N; i++) {
                int o = i * 4;
                float a = shape[o + 3] * much;
                float ph = shape[o + 2] * (shape[o] * px + shape[o + 1] * pz) - pace[o] * t + pace[o + 2];
                float c = (float) Math.cos(ph), s = (float) Math.sin(ph);
                h += a * s;
                dx += pace[o + 1] * a * shape[o] * c;
                dz += pace[o + 1] * a * shape[o + 1] * c;
            }
            px = x - dx;
            pz = z - dz;
        }
        return h;
    }

    // ---- the waves that break on the shore: as the water's shader has them (water.glsl) ----

    /** The block of chance numbers the shaders look into; the same one here. */
    static final byte[] CHANCE = new byte[64 * 64 * 64];

    static { new java.util.Random(12).nextBytes(CHANCE); }

    private static float dot(int x, int y, int z) { return (CHANCE[(z & 63) << 12 | (y & 63) << 6 | x & 63] & 255) / 255f; }

    private static float smooth(float x, float y) {
        int i = (int) Math.floor(x), j = (int) Math.floor(y);
        float f = x - i, g = y - j, h = 0f;
        f = f * f * (3f - 2f * f);
        g = g * g * (3f - 2f * g);
        for (int k = 0; k < 2; k++) h += 0.5f * Noise.mix(Noise.mix(dot(i, j, k), dot(i + 1, j, k), f), Noise.mix(dot(i, j + 1, k), dot(i + 1, j + 1, k), f), g);
        return h;
    }

    private static float hash(int x, int y, int z) {
        int n = x * 374761393 + y * 668265263 + z * 1442695041;
        n = (n ^ 61) ^ (n >>> 16);
        n *= 9;
        n = n ^ (n >>> 4);
        n *= 0x27d4eb2d;
        n = n ^ (n >>> 15);
        return (n & 0xffffff) / 16777215f;
    }

    /** How much higher a breaker makes the water, so far out from its edge (meters), where they break so high. */
    static float breaker(float x, float z, float out, float t, float high) {
        float ph = out / 8.5f + t * 0.135f + 0.55f * smooth(x * 0.045f, z * 0.045f) + 0.16f * smooth(x * 0.21f, z * 0.21f);
        int id = (int) Math.floor(ph);
        float f = ph - id, tall = 0.45f + 0.75f * hash(id, 7, 17);
        float big = (float) Math.exp(-Math.max(out - 5f, 0f) / 13f) * Noise.step(-2f, 5f, out) * tall;
        return Noise.step(0f, 0.10f, f) * (float) Math.pow(1f - f, 3) * 1.6f * big * high + 0.05f * M4.sin(t * 0.85f + x * 0.05f) * (float) Math.exp(-Math.max(out, 0f) / 5f);
    }
}
