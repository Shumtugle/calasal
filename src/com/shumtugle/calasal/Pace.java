package com.shumtugle.calasal;

/**
 * How large the picture is drawn, and how often. Sixty frames a second as long as the phone gives
 * them; the picture smaller when they come late; and when that is not enough, or the phone is hot,
 * an even thirty, which is half the work, instead of a ragged fifteen. What it could not hold is
 * remembered, for the trial to tell.
 */
final class Pace {
    static final float[] SIZES = {1f, 1f, 0.9f, 0.8f, 0.7f, 0.62f, 0.55f, 0.48f};
    static final int[] SAMPLES = {4, 2, 2, 2, 2, 2, 2, 2};
    /** The phone's own word for how hot it is: 0 not at all, 1 a little, 2 it holds itself back, 3 and over, a lot; under 0, it does not tell. */
    int hot = -1;
    /** How many steps down the picture is; whether it is thirty now. */
    int down;
    boolean half;
    /** Kept light whatever the frames say: the one in the picture is cooling, and the phone with it. */
    boolean rest;
    /** How long frames have been so late that it is no game any more, 0 to 1. */
    float strain;
    /** The step has changed. */
    boolean changed;
    private float settle = 1f, span, calm, patience = 5f, tried = 99f, before, stubborn, halved;
    private int spanned, stepped, late;

    void anew() {
        down = 0;
        half = false;
        patience = 5f;
        stubborn = calm = strain = halved = 0f;
        stepped = late = 0;
        tried = 99f;
        settle = 1f;
        span = 0f;
        spanned = 0;
        changed = true;
    }

    /** So long a frame has taken, its waiting included. */
    void frame(float dt) {
        if (dt > 0.6f) return;
        if (rest && !half) thirty();
        if (settle > 0f) { settle -= dt; return; }
        span += dt;
        spanned++;
        if (span < 1f) return;
        float each = span / spanned, due = half ? 1f / 30f : 1f / 60f;
        tried += span;
        halved += span;
        stubborn = Math.max(0f, stubborn - span);
        // under some twenty a second it is seen by anyone
        strain = Math.max(0f, Math.min(1f, strain + (each > 0.048f ? 0.25f : each > 0.040f ? 0f : -0.2f) * span));
        span = 0f;
        spanned = 0;
        if (each > due * 1.116f) {
            calm = 0f;
            late++;
            if (stepped > 0 && each > before * 0.95f && each < 0.024f && !half) {
                // a smaller picture that takes as long is only a worse one; so near to sixty it may stay large
                step(-stepped);
                stepped = 0;
                stubborn = 40f;
                return;
            }
            stepped = 0;
            if (stubborn > 0f && each < 0.024f) return;
            // smaller first; what that does not mend is too much for sixty
            if (!half && (down >= 4 && each > 0.028f || down >= 5 && each > 0.021f || late > 3 && hot >= 2)) {
                thirty();
                return;
            }
            if (down < SIZES.length - 1) {
                if (tried < 6f) patience = Math.min(120f, patience * 2f);
                int was = down;
                step(each > due * 2f ? 4 : each > due * 1.6f ? 2 : 1);
                before = each;
                stepped = down - was;
            }
            return;
        }
        late = 0;
        stepped = 0;
        if (rest || each > due * 1.045f) return;
        calm += 1f;
        if (calm < patience) return;
        calm = 0f;
        if (half) {
            // larger first; then, no longer hot, sixty again, and small to begin with
            if (down > 2) { tried = 0f; step(-1); }
            else if (hot < 2 && halved > 20f) {
                half = false;
                tried = 0f;
                down = Math.max(down, 4);
                step(0);
            }
        } else if (down > 0) {
            tried = 0f;
            step(-1);
        }
    }

    private void thirty() {
        if (halved < 60f && tried < 10f) patience = Math.min(120f, patience * 2f);
        half = true;
        halved = 0f;
        late = 0;
        calm = 0f;
        tried = 99f;
        down = Math.max(down, 3);
        step(0);
    }

    private void step(int by) {
        down = Math.max(0, Math.min(SIZES.length - 1, down + by));
        settle = 0.4f;
        span = 0f;
        spanned = 0;
        changed = true;
    }
}
