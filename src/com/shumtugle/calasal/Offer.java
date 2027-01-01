package com.shumtugle.calasal;

/**
 * What may be done with a thing close by: its sign floats over it, and a touch on the sign does it.
 * The brum goes there by itself, however it stood. One at a time, the nearest. Whatever can be
 * climbed, entered, ridden or sat on shows itself this way.
 */
final class Offer {
    static final int NONE = -1, LADDER = 3, PICKUP = 4, LIFT = 5, SOFA = 6, HOUR = 7, HOUSE = 8, WINDOW = 9, MALLET = 11, AGAIN = 12, BOOK = 18, WHEEL = 19, LAMP = 20, CRATE = 21, PUCK = 22, TILE = 30, GATE = 23, LYRE = 32, FUSE = 33;
    private final World w;
    /** What it is, by the number of its sign; where the sign floats. */
    int what = NONE;
    float x, y, z;
    private float[] ladder;
    /** Which of the things on the shelf: the first, the second, the third. */
    private int kept;
    private Lamps.One lamp;
    private Aloft.Bit bit;
    /** The pickup, if it is one. */
    Cars.Car car;
    private final float[] o = new float[3];
    private float best;
    /** How much of it is shown: 1, large and green, to be touched; 0, small and quiet, as one runs by. */
    float calm = 1f;
    private float stood, was;

    Offer(World w) { this.w = w; }

    /** Whether this very thing is what one is out for. */
    private boolean meant() {
        if (what == LIFT) return w.folder.phase == Folder.ERRAND || w.folder.fell() || w.lift.hall != null && w.lift.hall.lot.loft && (Loft.up(w.x, w.y, w.z) ? w.busy() && !w.folder.on() : w.house.wanted());
        if (what == PICKUP) return car != null && car.duty && (w.hunt.phase == Hunt.ERRAND || w.folder.phase == Folder.ERRAND || w.glass.phase == Glass.ERRAND || w.tale.homing || !w.tale.rode);
        if (what == HOUSE) return !w.busy() && (w.tale.homing || !w.house.slept);
        if (what == WHEEL) return w.glass.on();
        return what != LADDER && what != TILE;
    }

    /** Whether nothing that is merely by the way is to be offered to one who runs. */
    private boolean hurried() { return w.hunt.phase == Hunt.ON || w.folder.phase == Folder.RACE || w.folder.phase == Folder.BRING; }

    void update() {
        float dt = Math.max(0f, Math.min(0.1f, w.time - was));
        was = w.time;
        look();
        stood = w.speed < 1.6f ? stood + dt : 0f;
        boolean loud = what >= 0 && (meant() || stood > 0.35f);
        calm = Math.max(0f, Math.min(1f, calm + (loud ? 5f : -7f) * dt));
        if (what >= 0 && !loud && calm < 0.05f && hurried()) what = NONE;
    }

    private boolean nearer(int kind, float px, float py, float pz, float d) {
        if (d >= best) return false;
        best = d;
        what = kind;
        x = px;
        y = py;
        z = pz;
        return true;
    }

    // the lamp gone to, to be set up again
    private Lamps.One up;

    private void raise() {
        if (up == null) return;
        float dx = up.x - w.x, dz = up.z - w.z;
        if (up.state == Lamps.LIES && dx * dx + dz * dz < 1.9f * 1.9f) {
            w.lamps.raise(up);
            w.feet.nod();
            w.hearts.add(500, 10);
            up = null;
        } else if (!w.feet.led()) up = null;
    }

    private void look() {
        what = NONE;
        best = 99f;
        raise();
        int h = w.recital.phase == Recital.BOARD ? w.recital.offered(o) : NONE;
        if (h >= 0) { nearer(h, o[0], o[1], o[2], 0f); return; }
        if (w.foot && w.tale.free()) {
            // the mallet before all else, from the bed of a pickup or in the middle of a leap too
            Runaway a = w.hunt.target();
            if (a != null) { nearer(MALLET, a.x, a.y + 3.1f, a.z, 0f); return; }
        }
        if (w.rink.on) {
            // off the ice, at any time
            w.rink.sign(o);
            if (w.rink.t > 1f) nearer(GATE, o[0], o[1], o[2], 0f);
            return;
        }
        if (w.house.sits && w.tale.free()) {
            // the window, from the sofa: the hours go by
            if (w.house.slept && w.house.still > 1.2f && !w.busy()) nearer(HOUR, House.x(Loft.PANE[0], Loft.PANE[1]), Loft.lot.floor + 3.0f, House.z(Loft.PANE[0], Loft.PANE[1]), 1f);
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
        if (!(w.folder.phase == Folder.RACE && !w.folder.fell()) && (!w.house.in() || w.busy() && !w.folder.on()) && w.lift.offered(o)) {
            float dx = o[0] - w.x, dz = o[2] - w.z;
            // out on an errand down in the street, the way up can wait
            boolean later = w.busy() && !w.folder.on() && w.lift.y < 1f && w.y < w.lift.hall.lot.floor + 3f;
            nearer(LIFT, o[0], o[1], o[2], (float) Math.sqrt(dx * dx + dz * dz) * (later ? 2f : 0.5f) + (later ? 2f : 0f));
        }
        bit = w.aloft.near(o);
        if (bit != null) nearer(TILE, o[0], o[1], o[2], 1.6f);
        int hall = w.recital.offered(o);
        if (hall >= 0) nearer(hall, o[0], o[1], o[2], 0.1f);
        if (w.rink.offered(o)) nearer(PUCK, o[0], o[1], o[2], 0.1f);
        if (w.glass.phase == Glass.LOAD) {
            int k = w.glass.next();
            if (w.glass.carries()) {
                Cars.Car c = w.cars.truck.car;
                nearer(CRATE, c.x - 2.9f * M4.sin(c.yaw), c.y + 2.2f, c.z + 2.9f * M4.cos(c.yaw), 0.1f);
            } else if (k >= 0) {
                float[] c = w.glass.crate[k];
                float dx = c[0] - w.x, dz = c[2] - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
                if (d < 14f) nearer(CRATE, c[0], c[1] + 1.35f, c[2], 0.1f);
            }
        }
        lamp = w.lamps.down(w.x, w.z, w.y, 10f);
        if (lamp != null) nearer(LAMP, lamp.x, lamp.y + 1.7f, lamp.z, 0.25f * (float) Math.hypot(lamp.x - w.x, lamp.z - w.z));
        if (w.cars != null && w.cars.truck.there && w.glass.phase != Glass.LOAD && !w.house.in()) {
            Cars.Car c = w.cars.truck.car;
            float dx = c.x - w.x, dz = c.z - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d < 14f && Math.abs(c.y - w.y) < 2f) nearer(WHEEL, c.x, c.y + 3.0f, c.z, d * (w.glass.on() ? 0.2f : 0.55f));
        }
        if (Loft.lot != null && w.tale.rode) {
            if (w.house.in()) {
                float u = Loft.inX(w.x, w.z), v = Loft.inZ(w.x, w.z), a = u - Loft.AT_WINDOW[0], b = v - Loft.AT_WINDOW[1];
                if (a * a + b * b < 2.6f * 2.6f) nearer(WINDOW, House.x(Loft.PANE[0], Loft.PANE[1]), Loft.lot.floor + 2.9f, House.z(Loft.PANE[0], Loft.PANE[1]), 0.5f);
                else if (w.hunt.done && !w.busy() && (u - Loft.AT_SHELF[0]) * (u - Loft.AT_SHELF[0]) + (v - Loft.AT_SHELF[1]) * (v - Loft.AT_SHELF[1]) < 1.9f * 1.9f) {
                    // which of the things on the shelf one stands before
                    kept = w.house.kept(v);
                    float[] r = kept == 1 ? Loft.RELIC2 : kept == 2 ? Loft.RELIC3 : kept == 3 ? Loft.RELIC4 : Loft.RELIC;
                    nearer(AGAIN, House.x(r[0], r[2]), Loft.lot.floor + r[1] + 0.85f, House.z(r[0], r[2]), 0.5f);
                }
                else if (!w.busy() && (u - Loft.AT_TABLE[0]) * (u - Loft.AT_TABLE[0]) + (v - Loft.AT_TABLE[1]) * (v - Loft.AT_TABLE[1]) < 1.9f * 1.9f) nearer(BOOK, House.x(Loft.TABLE_X - 0.3f, Loft.TABLE_Z + 0.17f), Loft.lot.floor + 1.85f, House.z(Loft.TABLE_X - 0.3f, Loft.TABLE_Z + 0.17f), 0.5f);
                else if (!w.busy() && (Loft.at(w.x, w.y, w.z) == 0 || !w.house.slept)) nearer(SOFA, House.x(Loft.SOFA_X, Loft.SOFA_Z), Loft.lot.floor + 2.15f, House.z(Loft.SOFA_X, Loft.SOFA_Z), 1f);
            } else {
                float dx = w.x - House.x(Loft.DOOR, 0f), dz = w.z - House.z(Loft.DOOR, 0f), d = dx * dx + dz * dz;
                if (d < 14f * 14f && Loft.up(w.x, w.y, w.z) && w.y < Loft.lot.floor + 1.5f) nearer(HOUSE, House.x(Loft.DOOR, -0.3f), Loft.lot.floor + 4.3f, House.z(Loft.DOOR, -0.3f), (float) Math.sqrt(d) * (w.house.wanted() ? 0.1f : 0.6f));
            }
        }
        if (w.cars != null) {
            Cars.Car c = w.cars.fare.offered();
            if (c != null) {
                float dx = c.x - w.x, dz = c.z - w.z, s = M4.sin(c.yaw), q = M4.cos(c.yaw);
                if (nearer(PICKUP, c.x - 1.4f * s, c.y + 3.1f, c.z + 1.4f * q, (float) Math.sqrt(dx * dx + dz * dz) * (c.duty && (w.hunt.phase == Hunt.ERRAND || w.folder.phase == Folder.ERRAND || w.glass.phase == Glass.ERRAND || w.tale.homing) ? 0.25f : 0.7f))) car = c;
            }
        }
    }

    /** Its sign was touched. */
    void take() {
        if (w.recital.phase == Recital.BOARD || what == FUSE || what == SOFA && w.recital.phase == Recital.FREE) { w.recital.take(what); what = NONE; return; }
        if (what == GATE) w.rink.leave();
        else if (what == PUCK) w.rink.go();
        else if (what == TILE) w.aloft.toward(bit);
        else if (what == LADDER) w.feet.lead(ladder);
        else if (what == LIFT) w.feet.lead(w.lift.way());
        else if (what == PICKUP) w.cars.fare.hail(car);
        else if (what == MALLET) w.hunt.toss();
        else if (what == AGAIN) { if (kept == 1) w.folder.begin(); else if (kept == 2) w.glass.begin(); else if (kept == 3) w.recital.begin(); else w.hunt.begin(); }
        else if (what == WHEEL) w.cars.truck.call();
        else if (what == LAMP) { up = lamp; w.feet.lead(new float[][]{{lamp.x - 0.9f * M4.sin(lamp.way), lamp.z + 0.9f * M4.cos(lamp.way)}}); }
        else if (what == CRATE) { if (w.glass.carries()) w.glass.bear(); else w.glass.take(); }
        else if (what == SOFA) w.house.toSofa();
        else if (what == BOOK) w.book.go();
        else if (what == HOUSE) w.feet.lead(w.house.way(Loft.DOOR - 1.1f, 2.4f));
        else if (what == WINDOW) w.tale.out();
        else if (what == HOUR) w.tale.later();
        what = NONE;
    }
}
