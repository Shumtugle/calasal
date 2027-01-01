package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * The room behind the brow. Where other brums have a number, Freedie has this: four walls of brick,
 * two windows, the eyes, with the world standing still in them, and between them and a shelf a
 * slate. On it, in chalk, what is being done and what may be: the game's pause, and all there is
 * to be set. Seen from its middle, looking out; the room's own frame: x right, y up, the front at -z.
 */
final class Room {
    static final int GO_ON = 0, ABOUT = 1, SKIP = 2, LEVELS = 3, WEATHER = 4, SOUND = 5, PICTURE = 6, LANGUAGE = 7, HOUSE = 8, JOURNAL = 9, PUDDLES = 10, RINK = 11;
    static final float FRONT = 2.2f;
    /** The head bent so far while within: the sea stands in the middle of the windows. */
    static final float BENT = -0.33f;
    // the slate: its half across, its top and foot
    static final float SLATE = 0.82f, TOP = 0.10f, FOOT = -1.72f;
    private static final float WIDE = 0.99f, SILL = 0.36f, HEAD = 1.30f, HIGH = 1.95f, LOW = -2.5f, BACK = 1.4f, PIER = 0.10f;

    boolean open;
    /** Whether the slate tells of the job now, not of what may be chosen. */
    boolean about;
    /** Whether it has every story on it, to begin any of them at once: for who tries the game out. */
    boolean levels;
    /** What stands there: the puppy and all of it from the start; each job; the board and the concert by themselves; back. */
    static final int LEVEL_BACK = 8, ALL = 9;
    /** How far the cut has cleared: 0 dark, 1 there. Its own time. */
    float in, time;

    void enter() {
        open = true;
        about = levels = false;
        in = 0f;
    }

    void leave() {
        open = false;
        in = 0f;
    }

    void update(float dt) {
        time += dt;
        in = Math.min(1f, in + dt * 5f);
    }

    /** What stands on the slate, top to bottom. */
    static int[] rows(Prologue tale) {
        boolean job = tale.step != Prologue.OVER || tale.w.busy();
        return job ? new int[]{GO_ON, ABOUT, SKIP, LEVELS, SOUND, PICTURE, PUDDLES, LANGUAGE, JOURNAL} : tale.housed() && tale.w.rink.been ? new int[]{GO_ON, HOUSE, RINK, LEVELS, WEATHER, SOUND, PICTURE, PUDDLES, LANGUAGE, JOURNAL} : tale.housed() ? new int[]{GO_ON, HOUSE, LEVELS, WEATHER, SOUND, PICTURE, PUDDLES, LANGUAGE, JOURNAL} : new int[]{GO_ON, LEVELS, WEATHER, SOUND, PICTURE, PUDDLES, LANGUAGE, JOURNAL};
    }

    static Mesh build() {
        Mesh m = new Mesh();
        java.util.Random r = new java.util.Random(19);
        int[] red = {0xC46A48, 0xB65C3E, 0xCF7852, 0xAA5438, 0xBE6E50, 0x96503A};
        // the mortar behind the bricks
        m.of(Mesh.PLASTER, 0x8F8475, 0.95f, Mesh.DULL);
        m.open = 0.34f;
        float z = -FRONT;
        wall(m, -WIDE - 0.4f, LOW, WIDE + 0.4f, SILL, z);
        wall(m, -WIDE - 0.4f, HEAD, WIDE + 0.4f, HIGH, z);
        wall(m, -WIDE - 0.4f, SILL, -0.84f, HEAD, z);
        wall(m, 0.84f, SILL, WIDE + 0.4f, HEAD, z);
        wall(m, -PIER, SILL, PIER, HEAD, z);
        // the sides, the back, over and under: seen little, but they keep the sun out
        m.quad(-WIDE, LOW, BACK, -WIDE, LOW, z, -WIDE, HIGH, z, -WIDE, HIGH, BACK);
        m.quad(WIDE, LOW, z, WIDE, LOW, BACK, WIDE, HIGH, BACK, WIDE, HIGH, z);
        m.quad(WIDE, LOW, BACK, -WIDE, LOW, BACK, -WIDE, HIGH, BACK, WIDE, HIGH, BACK);
        m.quad(-WIDE - 0.4f, HIGH, z - 0.3f, WIDE + 0.4f, HIGH, z - 0.3f, WIDE + 0.4f, HIGH, BACK, -WIDE - 0.4f, HIGH, BACK);
        // bricks, course on course, none quite like the next
        float hy = 0.082f, hx = 0.215f;
        int row = 0;
        for (float y = LOW + 0.3f; y < HIGH; y += hy, row++) {
            for (float x = -WIDE - 0.15f + (row % 2) * hx * 0.5f; x < WIDE + 0.15f; x += hx) {
                float a = x + 0.006f, b = x + hx - 0.006f;
                if (y > SILL - 0.05f && y < HEAD - 0.02f) {
                    if (a < -0.86f) b = Math.min(b, -0.86f);
                    else if (b > 0.86f) a = Math.max(a, 0.86f);
                    else continue;
                }
                if (b - a < 0.04f || y < TOP + 0.05f && y + hy > FOOT - 0.05f && a > -SLATE && b < SLATE) continue;
                m.of(Mesh.GRANITE, red[r.nextInt(red.length)], 0.88f, Mesh.DULL);
                m.shade(0.82f + 0.3f * r.nextFloat());
                m.open = 0.42f + 0.16f * r.nextFloat();
                brick(m, r, a, y + 0.005f, b, y + hy - 0.005f, z, 0.026f + 0.012f * r.nextFloat());
            }
        }
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j * hy + LOW + 0.3f < HIGH; j++) for (int i = 0; i < 6; i++) {
            m.of(Mesh.GRANITE, red[r.nextInt(red.length)], 0.88f, Mesh.DULL);
            m.shade(0.7f + 0.25f * r.nextFloat());
            m.open = 0.36f;
            float y = j * hy + LOW + 0.3f, c = z + hx * (i + (j % 2) * 0.5f), d = WIDE - 0.014f - 0.010f * r.nextFloat();
            m.box(s < 0 ? -WIDE : d, y + 0.005f, c + 0.006f, s < 0 ? -d : WIDE, y + hy - 0.005f, c + hx - 0.006f);
        }
        // the two windows: stones round them, a pillar between, a sill
        for (int e = -1; e <= 1; e += 2) {
            float x0 = e < 0 ? -0.84f : PIER, x1 = e < 0 ? -PIER : 0.84f;
            for (int k = 0; k < 5; k++) {
                float w = (x1 - x0) / 5;
                grey(m, r, x0 + w * (k + 0.5f), HEAD + 0.045f, z - 0.03f, w / 2 - 0.004f, 0.062f, 0.085f);
                grey(m, r, x0 + w * (k + 0.5f), SILL - 0.030f, z + 0.015f, w / 2 - 0.004f, 0.040f, 0.120f);
            }
            for (int k = 0; k < 6; k++) {
                float h = (HEAD - SILL) / 6;
                grey(m, r, e * 0.852f, SILL + h * (k + 0.5f), z - 0.03f, 0.048f, h / 2 - 0.004f, 0.085f);
            }
        }
        for (int k = 0; k < 5; k++) {
            float h = (HEAD - SILL) / 5;
            grey(m, r, 0f, SILL + h * (k + 0.5f), z - 0.03f, PIER + 0.008f, h / 2 - 0.004f, 0.085f);
        }
        // planks over it, as the cap is
        for (int k = 0; k < 9; k++) {
            m.of(Mesh.WOOD, 0x8A6240, 0.85f, Mesh.DULL);
            m.shade(0.75f + 0.35f * r.nextFloat());
            m.open = 0.4f;
            float w = 2f * WIDE / 9;
            m.box(-WIDE + w * k + 0.004f, HIGH - 0.07f - 0.01f * r.nextFloat(), z, -WIDE + w * (k + 1) - 0.004f, HIGH, BACK);
        }
        // the slate in its frame
        m.of(Mesh.PLASTER, 0x3A3B3A, 0.62f, Mesh.DULL);
        m.open = 0.75f;
        m.box(-SLATE, FOOT, z + 0.03f, SLATE, TOP, z + 0.055f);
        m.of(Mesh.WOOD, 0x9A7148, 0.7f, Mesh.DULL);
        m.open = 0.7f;
        float f = 0.05f, g = z + 0.085f;
        m.box(-SLATE - f, TOP, z, SLATE + f, TOP + f, g);
        m.box(-SLATE - f, FOOT - f, z, SLATE + f, FOOT, g);
        m.box(-SLATE - f, FOOT, z, -SLATE, TOP, g);
        m.box(SLATE, FOOT, z, SLATE + f, TOP, g);
        // the shelf under it: chalks, a rag, a lantern
        m.box(-WIDE, FOOT - 0.16f, z, WIDE, FOOT - 0.11f, z + 0.42f);
        float y = FOOT - 0.11f;
        m.of(Mesh.PLASTER, 0xF2EEE4, 0.95f, Mesh.CLOTH);
        m.open = 1f;
        for (int k = 0; k < 4; k++) {
            float cx = -0.18f + 0.13f * k + 0.03f * r.nextFloat(), cz = z + 0.24f + 0.05f * r.nextFloat(), a = 0.4f * (r.nextFloat() - 0.5f), l = 0.045f - 0.008f * k;
            m.pipe(new float[]{cx - l, y + 0.011f, cz - l * a, 0.010f, cx + l, y + 0.011f, cz + l * a, 0.0105f}, 9);
            m.stone(cx - l, y + 0.011f, cz - l * a, 0.003f, 0.010f, 0.010f, 2f, 0f, 1, 6);
            m.stone(cx + l, y + 0.011f, cz + l * a, 0.003f, 0.0105f, 0.0105f, 2f, 0f, 1, 6);
        }
        m.of(Mesh.PLASTER, 0xB9583E, 0.95f, Mesh.CLOTH);
        m.stone(0.44f, y + 0.022f, z + 0.25f, 0.095f, 0.024f, 0.06f, 3f, 0.35f, 7, 14);
        m.of(Mesh.PLASTER, 0x2B2F30, 0.45f, Mesh.METAL);
        m.lathe(-0.66f, z + 0.24f, new float[]{0.0f, y, 0.075f, y, 0.08f, y + 0.02f, 0.05f, y + 0.035f}, 20);
        m.lathe(-0.66f, z + 0.24f, new float[]{0.052f, y + 0.18f, 0.066f, y + 0.19f, 0.03f, y + 0.23f, 0.012f, y + 0.25f, 0f, y + 0.25f}, 20);
        for (int k = 0; k < 4; k++) {
            double a = Math.PI * (0.25 + 0.5 * k);
            m.pipe(new float[]{-0.66f + 0.052f * (float) Math.cos(a), y + 0.03f, z + 0.24f + 0.052f * (float) Math.sin(a), 0.004f, -0.66f + 0.052f * (float) Math.cos(a), y + 0.185f, z + 0.24f + 0.052f * (float) Math.sin(a), 0.004f}, 6);
        }
        m.of(Mesh.PLASTER, 0xFFB45E, 0.3f, 8);
        m.lathe(-0.66f, z + 0.24f, new float[]{0.0f, y + 0.055f, 0.016f, y + 0.075f, 0.012f, y + 0.11f, 0.0f, y + 0.15f}, 12);
        m.open = 1f;
        return m;
    }

    /** One brick in the wall, its edges worn off. */
    private static void brick(Mesh m, java.util.Random r, float x0, float y0, float x1, float y1, float z, float out) {
        float e = 0.006f + 0.004f * r.nextFloat(), f = z + out, g = f - e;
        float a = x0 + e, b = x1 - e, c = y0 + e, d = y1 - e;
        m.quad(a, c, f, b, c, f, b, d, f, a, d, f);
        m.quad(x0, y0, g, x1, y0, g, b, c, f, a, c, f);
        m.quad(a, d, f, b, d, f, x1, y1, g, x0, y1, g);
        m.quad(x0, y0, g, a, c, f, a, d, f, x0, y1, g);
        m.quad(b, c, f, x1, y0, g, x1, y1, g, b, d, f);
        m.quad(x0, y0, z, x1, y0, z, x1, y0, g, x0, y0, g);
        m.quad(x0, y1, g, x1, y1, g, x1, y1, z, x0, y1, z);
        m.quad(x0, y0, z, x0, y0, g, x0, y1, g, x0, y1, z);
        m.quad(x1, y0, g, x1, y0, z, x1, y1, z, x1, y1, g);
    }

    private static void grey(Mesh m, java.util.Random r, float x, float y, float z, float hx, float hy, float hz) {
        m.of(Mesh.GRANITE, 0xBDB2A4, 0.85f, Mesh.DULL);
        m.shade(0.82f + 0.24f * r.nextFloat());
        m.open = 0.62f;
        m.stone(x, y, z, hx, hy, hz, 9f, 0.03f, r.nextInt(99), 12);
    }

    private static void wall(Mesh m, float x0, float y0, float x1, float y1, float z) {
        m.quad(x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z);
    }
}
