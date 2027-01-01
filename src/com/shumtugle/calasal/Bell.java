package com.shumtugle.calasal;

/**
 * The town's bell. When one has been about for a while with nothing on hand, it hangs at the
 * picture's side with the name of what comes next under it; a touch, and that begins. It waits for
 * as long as one likes: whatever there is to be done is never lost, and never forced on anybody.
 */
final class Bell {
    static final int NONE = -1, HUNT = 0, ICE = 1, FOLDER = 2, GLASS = 3, HALL = 4;
    /** How long one is left alone first; how long it swings then. */
    private static final float WAITS = 5f, SWINGS = 2.6f;

    private final World w;
    /** What it calls to; how much of it is there, 0 to 1; how far it is swung. */
    int what = NONE;
    float shown, swing;
    /** Whether one thing comes by itself after another, as on a day when something has just been done. Come back to after a while, the town waits to be asked. */
    boolean flows = true;
    private float quiet;
    private int did = -1;

    Bell(World w) { this.w = w; }

    /** What has not been done yet, in its order; or nothing any more. */
    int next() { return !w.hunt.done ? HUNT : !w.rink.been ? ICE : !w.folder.done ? FOLDER : !w.glass.done ? GLASS : !w.recital.done ? HALL : NONE; }

    private boolean idle() {
        return w.tale.step == Prologue.OVER && w.tale.home && w.tale.free() && w.tale.cam == null && w.foot && !w.busy() && !w.rink.on && !w.comic.open && !w.wheeled() && !(w.cars != null && w.cars.fare.on());
    }

    void update(float dt) {
        int done = (w.hunt.done ? 1 : 0) + (w.rink.been ? 2 : 0) + (w.folder.done ? 4 : 0) + (w.glass.done ? 8 : 0) + (w.recital.done ? 16 : 0);
        if (did >= 0 && done > did) flows = true;
        did = done;
        boolean was = quiet > WAITS;
        quiet = idle() && next() != NONE ? quiet + dt : 0f;
        boolean now = quiet > WAITS;
        if (now) what = next();
        if (now && !was) { w.tale.bells++; w.log.say("the bell: " + what); }
        shown += ((now ? 1f : 0f) - shown) * Math.min(1f, dt * 6f);
        // a few swings, then still; again after a good while, for who has forgotten it
        float t = (quiet - WAITS) % 40f;
        swing = now && t < SWINGS ? 0.42f * M4.sin(t * 7.2f) * (1f - t / SWINGS) : 0f;
    }

    /** Touched: what it calls to begins, from wherever one is. */
    void take() {
        int k = next();
        if (k == NONE || !idle()) return;
        quiet = 0f;
        w.release();
        // up from the sofa on one's own feet, not in name only
        w.house.rise();
        // who goes straight out to work needs no drive home first
        w.tale.rode = true;
        w.log.say("the bell touched: " + k);
        if (k == HUNT) w.hunt.begin();
        else if (k == ICE) { if (w.rink.invited) w.rink.visit(); else w.rink.call(); }
        else if (k == FOLDER) w.folder.begin();
        else if (k == GLASS) w.glass.begin();
        else w.recital.begin();
    }
}
