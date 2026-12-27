package com.shumtugle.calasal;

/** Smooth noise in space, and sums of it. */
final class Noise {
    private Noise() { }

    static float hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    /** From 0 to 1. */
    static float value(float x, float y, float z) {
        int i = floor(x), j = floor(y), k = floor(z);
        float u = x - i, v = y - j, w = z - k;
        u = u * u * u * (u * (u * 6f - 15f) + 10f);
        v = v * v * v * (v * (v * 6f - 15f) + 10f);
        w = w * w * w * (w * (w * 6f - 15f) + 10f);
        float a = mix(mix(hash(i, j, k), hash(i + 1, j, k), u), mix(hash(i, j + 1, k), hash(i + 1, j + 1, k), u), v);
        float b = mix(mix(hash(i, j, k + 1), hash(i + 1, j, k + 1), u), mix(hash(i, j + 1, k + 1), hash(i + 1, j + 1, k + 1), u), v);
        return mix(a, b, w);
    }

    /** So many octaves, about 0, within -1 to 1. */
    static float fbm(float x, float y, float z, int octaves) {
        float s = 0f, a = 0.5f;
        for (int i = 0; i < octaves; i++) {
            s += a * (value(x, y, z) * 2f - 1f);
            float t = x * 1.61f + z * 1.18f + 5.2f;
            z = z * 1.61f - x * 1.18f + 1.3f;
            x = t;
            y = y * 2.01f + 9.1f;
            a *= 0.5f;
        }
        return s;
    }

    /** Sharp ridges, 0 to 1. */
    static float ridge(float x, float y, float z, int octaves) {
        float s = 0f, a = 0.55f;
        for (int i = 0; i < octaves; i++) {
            float v = 1f - Math.abs(value(x, y, z) * 2f - 1f);
            s += a * v * v;
            x = x * 2.07f + 3.7f;
            y = y * 2.03f + 1.9f;
            z = z * 2.11f + 8.3f;
            a *= 0.45f;
        }
        return s;
    }

    static float mix(float a, float b, float t) { return a + (b - a) * t; }

    static float step(float a, float b, float v) {
        float t = (v - a) / (b - a);
        t = t < 0f ? 0f : t > 1f ? 1f : t;
        return t * t * (3f - 2f * t);
    }
}
