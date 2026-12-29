package com.shumtugle.calasal;

/**
 * A page of a comic book over the picture, and the town alive in it: a sheet of paper comes up, and
 * in its panels, one after another, things go on; each that is over stays as it last was. A line is
 * told in a box in its corner, and what is to be heard is written large across it as well. The last
 * of the panels grows till it is all there is, and one is in it. What is shown in each, and from
 * where, is the job's own affair.
 */
final class Comic {
    /** Where each is on the page, from its upper left corner: held upright; lying. */
    private static final float[][] TALL = {{0.040f, 0.050f, 0.960f, 0.318f}, {0.040f, 0.334f, 0.484f, 0.634f}, {0.516f, 0.334f, 0.960f, 0.634f}, {0.040f, 0.650f, 0.960f, 0.950f}};
    private static final float[][] WIDE = {{0.022f, 0.042f, 0.486f, 0.490f}, {0.500f, 0.042f, 0.732f, 0.490f}, {0.746f, 0.042f, 0.978f, 0.490f}, {0.022f, 0.516f, 0.978f, 0.958f}};
    static final int MANY = 4;
    private static final float ENTERS = 0.55f, GROWS = 0.75f;
    boolean open;
    /** Whose page: its texts are called by that name, and a number. */
    String name;
    /** Which panel is alive; -1, the page is still on its way up. How long that has been so. */
    int live = -1;
    float s;
    /** How far the page is up; how far the last panel has grown. */
    float in, grow;
    /** The picture of this very moment is the one that stays. */
    boolean take;
    private float[] longs;
    /** Where in its panel each sound is written, how it leans, when it is heard, how large. */
    float[][] sounds;

    void begin(String name, float[] longs, float[][] sounds) {
        this.name = name;
        this.longs = longs;
        this.sounds = sounds;
        open = true;
        live = -1;
        s = in = grow = 0f;
        take = false;
    }

    void shut() { open = take = false; live = -1; }

    /** On by so much; true: another panel has come to life. */
    boolean update(float dt) {
        if (!open) return false;
        if (live < 0) {
            in = Math.min(1f, in + dt / ENTERS);
            if (in < 1f) return false;
            live = 0;
            s = 0f;
            return true;
        }
        if (take) {
            take = false;
            live++;
            s = 0f;
            return true;
        }
        s += dt;
        if (s < longs[live]) return false;
        if (live < MANY - 1) take = true;
        else {
            grow = Math.min(1f, grow + dt / GROWS);
            if (grow >= 1f) shut();
        }
        return false;
    }

    /** A touch: on to the next of them. */
    void touch() { if (open && live >= 0 && s > 0.25f) s = Math.max(s, longs[live]); }

    /** Where one of them is on the screen, in dots from the upper left: from, to. */
    void at(int k, int sw, int sh, int[] o) {
        float[] r = (sw < sh ? TALL : WIDE)[k];
        float g = k == MANY - 1 ? grow * grow * (3f - 2f * grow) : 0f;
        o[0] = Math.round(sw * r[0] * (1f - g));
        o[1] = Math.round(sh * r[1] * (1f - g));
        o[2] = Math.round(sw * (r[2] + (1f - r[2]) * g));
        o[3] = Math.round(sh * (r[3] + (1f - r[3]) * g));
    }
}
