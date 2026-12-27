package com.shumtugle.calasal;

/**
 * What may be done with a thing close by: its sign floats over it, and a touch on the sign does it.
 * The brum goes there by itself, however it stood. One at a time, the nearest. Whatever can be
 * climbed, entered, ridden or sat on shows itself this way.
 */
final class Offer {
    static final int NONE = -1, LADDER = 3, PICKUP = 4, LIFT = 5;
    private final World w;
    /** What it is, by the number of its sign; where the sign floats. */
    int what = NONE;
    float x, y, z;
    private float[] ladder;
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
        if (!w.foot || !w.tale.free() || w.feet.state != Foot.GROUND || w.feet.led()) return;
        float[] l = w.feet.offered(o);
        if (l != null) {
            float dx = l[0] - w.x, dz = l[1] - w.z;
            nearer(LADDER, o[0], o[1], o[2], (float) Math.sqrt(dx * dx + dz * dz));
            ladder = l;
        }
        if (w.lift.offered(o)) {
            float dx = o[0] - w.x, dz = o[2] - w.z;
            nearer(LIFT, o[0], o[1], o[2], (float) Math.sqrt(dx * dx + dz * dz) * 0.5f);
        }
        if (w.cars != null) {
            Cars.Car c = w.cars.fare.offered();
            if (c != null) {
                float dx = c.x - w.x, dz = c.z - w.z, s = M4.sin(c.yaw), q = M4.cos(c.yaw);
                if (nearer(PICKUP, c.x - 1.4f * s, c.y + 3.1f, c.z + 1.4f * q, (float) Math.sqrt(dx * dx + dz * dz) * 0.7f)) car = c;
            }
        }
    }

    /** Its sign was touched. */
    void take() {
        if (what == LADDER) w.feet.lead(ladder);
        else if (what == LIFT) w.feet.lead(w.lift.way());
        else if (what == PICKUP) w.cars.fare.hail(car);
        what = NONE;
    }
}
