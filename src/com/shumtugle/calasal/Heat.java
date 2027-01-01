package com.shumtugle.calasal;

/**
 * The brum runs hot when the phone does. The seams between its bricks begin to glow; too hot, it goes
 * at a walk and steams until it has cooled: soonest in water, sooner standing or under a roof than on
 * the move. Meanwhile the picture is kept light, so that the phone cools as well. A touch on the line
 * that tells of it, and it runs on.
 */
final class Heat {
    static final float SLOW = 4.4f;
    private static final float LONG = 34f, AGAIN = 100f;
    private final World w;
    /** How hot the phone would have it, 0 to 1: 1, no farther like this. */
    float want;
    /** How much the seams glow. */
    float glow;
    /** Whether it is too hot to run; how much of that is left, 1 to 0. */
    boolean over;
    float left;
    /** How loud it hisses, in water or in rain. */
    float hiss;
    private float again, puff, asked;
    /** How many times it has been so. */
    int times;

    Heat(World w) { this.w = w; }

    /** How fast it may run now. */
    float top() { return over ? SLOW : 99f; }

    /** Run on all the same. */
    void enough() {
        if (over) end(false);
    }

    private void end(boolean cooled) {
        over = false;
        again = AGAIN;
        if (cooled) {
            w.hearts.add(300, 8);
            for (int i = 0; i < 14; i++) w.spray.steam(1f);
        }
    }

    void update(float dt) {
        boolean may = !w.tale.filmed() && !w.room.open && w.tale.cam == null;
        again = Math.max(0f, again - dt);
        // not for one hot moment
        asked = Math.max(0f, Math.min(3f, asked + (want >= 1f ? dt : -2f * dt)));
        if (!over && may && w.foot && again <= 0f && asked >= 3f) {
            over = true;
            left = 1f;
            times++;
        }
        boolean wet = w.feet.state == Foot.SWIM || w.water(w.x, w.z) - w.y > 0.35f;
        if (over && may) {
            boolean still = w.speed < 0.6f, roofed = Hall.by(w.x, w.y + 1f, w.z) != null || Home.in(w.x, w.y + 1f, w.z) || Loft.in(w.x, w.y + 1f, w.z) || Arena.in(w.x, w.y + 1f, w.z) || Council.in(w.x, w.y + 1f, w.z) || Odeon.in(w.x, w.y + 1f, w.z);
            left -= dt / LONG * (!w.foot || wet ? 3.4f : roofed || still && w.mood == World.STORM ? 2.4f : still ? 1.9f : 1f);
            if (left <= 0f) end(true);
        }
        float to = over ? 0.30f + 0.70f * left : 0.34f * Math.min(1f, want) * (again > 0f ? 0.5f : 1f);
        glow += (to - glow) * Math.min(1f, dt * (to > glow ? 0.9f : 0.6f));
        boolean steams = w.foot && glow > 0.28f && may;
        float each = steams ? (over ? wet ? 16f : 9f : 1.5f) : 0f;
        hiss += ((steams ? wet ? 0.9f * glow : w.mood == World.STORM ? 0.45f * glow : 0.1f * glow : 0f) - hiss) * Math.min(1f, dt * 3f);
        puff += each * dt;
        while (puff >= 1f) {
            puff -= 1f;
            w.spray.steam(glow);
        }
    }
}
