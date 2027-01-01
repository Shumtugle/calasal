package com.shumtugle.calasal;

/**
 * The book on the table in Freedie's house. The first of its pages are printed: the town, the brums,
 * the day the house was made ready. After them somebody writes by hand: a page for each story that
 * is over, and each writes itself out before the eye the first time it is come to. The last is bare.
 */
final class Book {
    /** Printed ones there are always. */
    static final int PRINTED = 3;
    private static final String[] STORIES = {"book.puppy", "book.hunt", "book.rink", "book.folder", "book.leaf", "book.glass", "book.hall"};
    private static final float COMES = 0.75f, TURNS = 0.34f;
    private final World w;
    boolean open;
    /** The page looked at; the one there was before it, while that turns; how far it has: 0 to 1, there. */
    int page, last;
    float turned = 1f;
    /** How long it is open; how long this page is looked at. */
    float t, looked;
    private boolean goes;
    private final boolean[] read = new boolean[STORIES.length];
    private final float[] film = new float[5], from = new float[5];

    Book(World w) { this.w = w; }

    /** Up to the table, and it is open. */
    void go() {
        w.feet.lead(w.house.way(Loft.AT_TABLE[0], Loft.AT_TABLE[1]));
        goes = true;
    }

    void shut() {
        if (open) { w.tale.cam = null; w.tale.dark = 0.45f; w.eye.cut(); }
        open = goes = false;
    }

    private void begin() {
        w.release();
        open = true;
        goes = false;
        page = last = 0;
        turned = 1f;
        t = looked = 0f;
        from[0] = w.eyeX;
        from[1] = w.eyeY;
        from[2] = w.eyeZ;
        from[3] = w.eyeYaw;
        from[4] = w.eyePitch;
        w.log.say("the book, " + pages() + " pages");
    }

    private boolean over(int story) { return story == 0 ? w.tale.home : story == 1 ? w.hunt.done : story == 2 ? w.rink.been : story == 3 ? w.folder.done : story == 4 ? w.folder.found : story == 5 ? w.glass.done : w.recital.done; }

    /** How many there are to be turned, the bare one with them. */
    int pages() {
        int n = PRINTED + 1;
        for (int i = 0; i < STORIES.length; i++) if (over(i)) n++;
        return n;
    }

    private int story(int k) {
        k -= PRINTED;
        for (int i = 0; i < STORIES.length; i++) if (over(i) && k-- == 0) return i;
        return -1;
    }

    /** What stands on a page, by its text's name; null, nothing. */
    String text(int k) {
        if (k < PRINTED) return "book." + (k + 1);
        int s = story(k);
        return s < 0 ? null : STORIES[s];
    }

    /** Whether it is written by hand; how much of it there is by now. */
    boolean hand(int k) { return k >= PRINTED; }

    float written(int k) {
        int s = k < PRINTED ? -1 : story(k);
        return s < 0 || read[s] || k != page ? 1f : Math.min(1f, Math.max(0f, looked - 0.5f) / 3.2f);
    }

    /** How much of the paper is to be seen over the picture. */
    float seen() { return open ? Math.max(0f, Math.min(1f, (t - COMES) / 0.25f)) : 0f; }

    /** Touched: 1 on, -1 back, 0 enough of it. */
    void touch(int way) {
        if (t < COMES * 0.6f || turned < 0.5f) return;
        if (way > 0 && written(page) < 1f) { read[story(page)] = true; return; }
        int to = page + way;
        if (way == 0 || to < 0 || to >= pages()) { shut(); return; }
        if (page >= PRINTED && story(page) >= 0) read[story(page)] = true;
        last = page;
        page = to;
        turned = looked = 0f;
    }

    void update(float dt) {
        if (goes) {
            if (w.feet.led()) return;
            goes = false;
            float a = Loft.inX(w.x, w.z) - Loft.AT_TABLE[0], b = Loft.inZ(w.x, w.z) - Loft.AT_TABLE[1];
            if (w.tale.free() && w.house.in() && a * a + b * b < 1.2f) begin();
        }
        if (!open) return;
        t += dt;
        turned = Math.min(1f, turned + dt / TURNS);
        if (turned >= 1f) looked += dt;
        // the eye goes down over it
        float k = Math.min(1f, t / COMES), ex = Loft.TABLE_X - 0.36f, ez = Loft.TABLE_Z + 0.98f, tx = Loft.TABLE_X - 0.325f, tz = Loft.TABLE_Z + 0.17f, ey = 2.02f, ty = 1.06f;
        k = k * k * (3f - 2f * k);
        float ax = House.x(ex, ez), az = House.z(ex, ez), dx = House.x(tx, tz) - ax, dz = House.z(tx, tz) - az;
        float yaw = (float) Math.atan2(dx, -dz), pitch = (float) Math.atan2(ty - ey, Math.sqrt(dx * dx + dz * dz));
        film[0] = from[0] + (ax - from[0]) * k;
        film[1] = from[1] + (Loft.lot.floor + ey - from[1]) * k;
        film[2] = from[2] + (az - from[2]) * k;
        film[3] = from[3] + (float) Math.IEEEremainder(yaw - from[3], 2 * Math.PI) * k;
        film[4] = from[4] + (pitch - from[4]) * k;
        w.tale.cam = film;
        w.tale.lens = 1f;
    }
}
