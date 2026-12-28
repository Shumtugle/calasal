package com.shumtugle.calasal;

/**
 * What may be done with a thing close by: its sign floats over it, and a touch on the sign does it.
 * The brum goes there by itself, however it stood. One at a time, the nearest. Whatever can be
 * climbed, entered, ridden or sat on shows itself this way.
 */
final class Offer {
    static final int NONE = -1, LADDER = 3, PICKUP = 4, LIFT = 5, SOFA = 6, HOUR = 7, HOUSE = 8, WINDOW = 9, MALLET = 11, AGAIN = 12, BOOK = 18;
    private final World w;
    /** What it is, by the number of its sign; where the sign floats. */
    int what = NONE;
    float x, y, z;
    private float[] ladder;
    /** The second thing on the shelf, not the first. */
    private boolean second;
    /** The pickup, if it is one. */
    Cars.Car car;
    private final float[] o = new float[3];
    private float best;

    Offer(World w) { this.w = w; }

    private boolean nearer(int kind, float px, float py, float pz, float d) {
        if (d >= best) return false;
        best = d;
        what = kind;
        x = px;
        y = py;
        z = pz;
        return true;
    }

    void update() {
        what = NONE;
        best = 99f;
        if (w.foot && w.tale.free()) {
            // the mallet before all else, from the bed of a pickup or in the middle of a leap too
            Runaway a = w.hunt.target();
            if (a != null) { nearer(MALLET, a.x, a.y + 3.1f, a.z, 0f); return; }
        }
        if (w.house.sits && w.tale.free()) {
            // the window, from the sofa: the hours go by
            if (w.house.slept && w.house.still > 1.2f && !w.busy()) nearer(HOUR, House.x(3.35f, 0.4f), Home.lot.floor + 3.6f, House.z(3.35f, 0.4f), 1f);
            return;
        }
        if (!w.foot || !w.tale.free() || w.feet.state != Foot.GROUND || w.feet.led()) return;
        float[] l = w.feet.offered(o);
        if (l != null) {
            float dx = l[0] - w.x, dz = l[1] - w.z;
            nearer(LADDER, o[0], o[1], o[2], (float) Math.sqrt(dx * dx + dz * dz));
            ladder = l;
        }
        // in the race over the roofs nobody wants down; from the street, up
        if (!(w.folder.phase == Folder.RACE && !w.folder.fell()) && w.lift.offered(o)) {
            float dx = o[0] - w.x, dz = o[2] - w.z;
            nearer(LIFT, o[0], o[1], o[2], (float) Math.sqrt(dx * dx + dz * dz) * 0.5f);
        }
        if (Home.lot != null && w.tale.rode) {
            if (w.house.in()) {
                float u = Home.inX(w.x, w.z), v = Home.inZ(w.x, w.z), a = u - Home.AT_WINDOW[0], b = v - Home.AT_WINDOW[1];
                if (a * a + b * b < 2.6f * 2.6f) nearer(WINDOW, House.x(3.35f, 0.4f), Home.lot.floor + 2.9f, House.z(3.35f, 0.4f), 0.5f);
                else if (w.hunt.done && !w.busy() && (u - Home.AT_SHELF[0]) * (u - Home.AT_SHELF[0]) + (v - Home.AT_SHELF[1]) * (v - Home.AT_SHELF[1]) < 1.9f * 1.9f) {
                    // which of the things on the shelf one stands before
                    second = w.folder.done && v > (Home.RELIC[2] + Home.RELIC2[2]) * 0.5f;
                    float[] r = second ? Home.RELIC2 : Home.RELIC;
                    nearer(AGAIN, House.x(r[0], r[2]), Home.lot.floor + r[1] + 0.85f, House.z(r[0], r[2]), 0.5f);
                }
                else if (!w.busy() && (u - Home.AT_TABLE[0]) * (u - Home.AT_TABLE[0]) + (v - Home.AT_TABLE[1]) * (v - Home.AT_TABLE[1]) < 1.9f * 1.9f) nearer(BOOK, House.x(10.4f, 2.17f), Home.lot.floor + 1.85f, House.z(10.4f, 2.17f), 0.5f);
                else nearer(SOFA, House.x(Home.SOFA_X, Home.SOFA_Z), Home.lot.floor + 2.15f, House.z(Home.SOFA_X, Home.SOFA_Z), 1f);
            } else {
                float dx = w.x - House.x(Home.DOOR, 0f), dz = w.z - House.z(Home.DOOR, 0f), d = dx * dx + dz * dz;
                if (d < 14f * 14f && Home.inZ(w.x, w.z) < 0.3f) nearer(HOUSE, House.x(Home.DOOR, -0.3f), Home.lot.floor + 4.5f, House.z(Home.DOOR, -0.3f), (float) Math.sqrt(d) * 0.6f);
            }
        }
        if (w.cars != null) {
            Cars.Car c = w.cars.fare.offered();
            if (c != null) {
                float dx = c.x - w.x, dz = c.z - w.z, s = M4.sin(c.yaw), q = M4.cos(c.yaw);
                if (nearer(PICKUP, c.x - 1.4f * s, c.y + 3.1f, c.z + 1.4f * q, (float) Math.sqrt(dx * dx + dz * dz) * (c.duty && (w.hunt.phase == Hunt.ERRAND || w.folder.phase == Folder.ERRAND || w.tale.homing) ? 0.25f : 0.7f))) car = c;
            }
        }
    }

    /** Its sign was touched. */
    void take() {
        if (what == LADDER) w.feet.lead(ladder);
        else if (what == LIFT) w.feet.lead(w.lift.way());
        else if (what == PICKUP) w.cars.fare.hail(car);
        else if (what == MALLET) w.hunt.toss();
        else if (what == AGAIN) { if (second) w.folder.begin(); else w.hunt.begin(); }
        else if (what == SOFA) w.house.toSofa();
        else if (what == BOOK) w.book.go();
        else if (what == HOUSE) w.feet.lead(w.house.way(Home.DOOR, 2.6f));
        else if (what == WINDOW) w.tale.out();
        else if (what == HOUR) w.tale.later();
        what = NONE;
    }
}
