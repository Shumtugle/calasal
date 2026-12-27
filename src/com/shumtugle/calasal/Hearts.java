package com.shumtugle.calasal;

import java.util.Random;

/**
 * Those who watch: the likes they send, as a thin fountain of red hearts up the right side of the
 * picture, and how many there have been. A moment worth it pours a burst; a quiet one worth
 * looking at lets a few drift up all the while. Plain numbers here; Render draws them.
 */
final class Hearts {
    static final int MOST = 64;
    private static final float POUR = 9f, POUR_MOST = 46f, LONG = 3.6f;

    private final float[] age = new float[MOST], life = new float[MOST], side = new float[MOST], sway = new float[MOST], phase = new float[MOST], size = new float[MOST];
    private int n;
    private final Random rnd = new Random(77);
    private float toPour, owed, drift, shown;
    private long total;
    /** How many reds there are; each heart's own, and how much of what is behind it shows through. */
    static final int REDS = 5;
    private final float[] red = new float[MOST], thin = new float[MOST];
    /** What is drawn: across (-1 to 1 of the column), how high of its way (0 to 1), how large; its red and, after the point, how much it covers. */
    final float[] out = new float[MOST * 4];
    int count;

    void start(long likes) {
        total = likes;
        shown = likes;
    }

    long total() { return total; }

    /** The sum as it is shown, running up to what it is. */
    long shown() { return Math.round(shown); }

    /** So many likes more, and so many hearts for them. */
    void add(long likes, int hearts) {
        total += likes;
        toPour = Math.min(POUR_MOST, toPour + hearts);
    }

    /** A few drifting up while this lasts, so many a second. */
    void drift(float each) { drift = Math.max(drift, each); }

    void update(float dt) {
        owed += ((toPour >= 1f ? POUR : 0f) + drift) * dt;
        if (toPour < 1f && drift <= 0f) owed = 0f;
        drift = 0f;
        while (owed >= 1f) {
            owed -= 1f;
            if (toPour >= 1f) toPour -= 1f;
            if (n == MOST) continue;
            age[n] = 0f;
            life[n] = LONG * (0.85f + 0.3f * rnd.nextFloat());
            side[n] = rnd.nextFloat() * 1.3f - 0.65f;
            sway[n] = 0.10f + 0.20f * rnd.nextFloat();
            phase[n] = 6.28f * rnd.nextFloat();
            // a few large, more of them small; some whole, some hardly there
            float k = rnd.nextFloat();
            size[n] = 0.55f + 0.85f * k * k;
            red[n] = rnd.nextInt(REDS);
            thin[n] = rnd.nextFloat() < 0.4f ? 0.95f : 0.30f + 0.50f * rnd.nextFloat();
            n++;
        }
        count = 0;
        for (int i = 0; i < n; i++) {
            age[i] += dt;
            if (age[i] >= life[i]) {
                n--;
                age[i] = age[n]; life[i] = life[n]; side[i] = side[n]; sway[i] = sway[n]; phase[i] = phase[n]; size[i] = size[n]; red[i] = red[n]; thin[i] = thin[n];
                i--;
                continue;
            }
            float t = age[i] / life[i];
            int o = count++ * 4;
            // quick at first, slower as it rises
            out[o] = side[i] + sway[i] * M4.sin(phase[i] + age[i] * 3.1f);
            out[o + 1] = 1.25f * t - 0.25f * t * t;
            // smaller as it goes up
            out[o + 2] = size[i] * Math.min(1f, age[i] / 0.14f) * (1.12f - 0.40f * t);
            out[o + 3] = red[i] + 0.98f * thin[i] * Math.min(1f, age[i] / 0.08f) * (float) Math.pow(1f - t, 0.6f);
        }
        shown += (total - shown) * Math.min(1f, 3.2f * dt);
        if (Math.abs(total - shown) < 1f) shown = total;
    }
}
