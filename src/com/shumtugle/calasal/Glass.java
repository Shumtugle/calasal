package com.shumtugle.calasal;

/**
 * The third job. The storm has broken the glass in the lamps of the boulevard, and it is dark. At
 * the workshop stand a pickup and three crates; loaded, one drives, and one who once ran and could
 * not stop rides behind and puts a glass on each lamp in passing. Whoever drives too fast is past
 * before it is done. The street comes alight lamp by lamp; the pickup is kept.
 */
final class Glass {
    static final int NONE = 0, CALL = 1, ERRAND = 2, TRIP = 3, LOAD = 4, DRIVE = 5, DONE = 6;
    static final int CRATES = 3;
    private static final float WAIT = 28f, LOOK = 9.2f, SHOT = 4.8f, FAST = 11.5f, REACH = 10.5f, FLIES = 0.55f;
    private final World w;
    int phase = NONE, page;
    float t;
    /** Done once. */
    boolean done;
    /** Who rides behind: one of those who ran. */
    Brum helper;
    int who = 1;
    /** Where the crates are: x, y, z, turn; 0 on the ground, 1 in the arms, 2 on the way up, 3 in the bed. */
    final float[][] crate = new float[CRATES][4];
    final int[] at = new int[CRATES];
    private final float[] moved = new float[CRATES], up = new float[3];
    /** The lamps it is about, from the workshop's end down; the glass in the air: which lamp it goes to, from where, how long. */
    private Lamps.One[] row;
    Lamps.One goes;
    private float flown, fx, fy, fz, idle, rang, horned, turnedTo, helperT, threw = 9f;
    private int carried = -1, wanted = -1, shown = -1, broken;
    /** How many times glass clinked. */
    int clinks;
    private boolean paid;
    private final float[] film = new float[5], o = new float[4], p = new float[3], put = new float[16];

    Glass(World w) { this.w = w; }

    void bring(Brum[] b) {
        if (b == null || Quarter.workshop == null) return;
        helper = b[who];
        java.util.ArrayList<Lamps.One> l = new java.util.ArrayList<Lamps.One>();
        float end = Ways.from(Ways.BOULEVARD, 6f, 414f, o) + 0f;
        end = o[0] + 6f;
        for (Lamps.One a : Lamps.ALL) if (a.line == Ways.BOULEVARD && a.s < end) l.add(0, a);
        row = l.toArray(new Lamps.One[0]);
    }

    boolean on() { return phase != NONE; }

    boolean held() { return phase == CALL || phase == TRIP || phase == DONE; }

    /** Whether the brum has a crate in its arms. */
    boolean carries() { return carried >= 0; }

    /** Whether the one who helps is to be seen. */
    boolean helps() { return helper != null && (phase == LOAD || phase == DRIVE || phase == DONE || phase == CALL && page >= 1); }

    private Duty duty() { return w.cars == null ? null : w.cars.duty; }

    private Truck truck() { return w.cars.truck; }

    int dark() { int n = 0; for (Lamps.One a : row) if (!a.glass) n++; return n; }

    int many() { return row == null ? 0 : row.length; }

    // ---- begun, ended ----

    void begin() {
        if (row == null || w.cars == null) return;
        w.release();
        w.tale.homing = false;
        if (truck().on()) truck().gone();
        if (duty() != null) duty().fetch();
        w.lamps.mend(true);
        for (Lamps.One a : row) a.glass = false;
        Lot a = Quarter.workshop;
        truck().put(a.wx(20.5f, -6.4f), a.wz(20.5f, -6.4f), a.yaw - 1.5708f);
        for (int i = 0; i < CRATES; i++) {
            at[i] = 0;
            moved[i] = 0f;
            float u = 20.9f + 1.25f * i, v = -1.15f;
            crate[i][0] = a.wx(u, v);
            crate[i][2] = a.wz(u, v);
            crate[i][1] = Solid.floor(crate[i][0], crate[i][2], a.floor + 0.6f);
            crate[i][3] = a.yaw + 0.12f * (i - 1);
        }
        phase = CALL;
        page = 0;
        t = rang = horned = helperT = 0f;
        shown = carried = wanted = -1;
        broken = 0;
        goes = null;
        paid = false;
        w.tale.written = 0f;
    }

    private void clear() {
        w.tale.cam = null;
        w.eye.cut();
    }

    private void errand() {
        phase = ERRAND;
        t = 0f;
        clear();
        w.tale.dark = 0.5f;
        if (duty() != null && duty().state == Duty.WAITS) w.cars.horns++;
    }

    private void there() {
        Duty d = duty();
        if (d != null) { if (d.aboard) { d.arrive(); d.off(); } else d.dismiss(); }
        phase = LOAD;
        t = 0f;
        clear();
        w.release();
        w.tale.dark = 0.6f;
        w.log.say("at the workshop: three crates");
    }

    void end() {
        boolean last = phase == DONE;
        if (duty() != null && !last) duty().dismiss();
        phase = NONE;
        idle = -60f;
        carried = -1;
        goes = null;
        clear();
        if (!last) w.lamps.mend(true);
        w.tale.homing = last;
    }

    /** Past all that is left of it: the street alight, the pickup at home. */
    void skip() {
        if (phase == NONE) return;
        if (duty() != null && duty().aboard) { duty().arrive(); duty().off(); }
        if (truck().on()) truck().off();
        done = true;
        phase = DRIVE;
        end();
        if (!truck().on()) truck().garage();
    }

    void touch() {
        if (t < 0.45f) return;
        if (phase == TRIP) { if (t > 0.6f) there(); return; }
        if (phase == CALL && page == 0) {
            if (w.tale.written < 1f) { w.tale.written = 1f; if (t < SHOT) return; }
            turn(1);
            return;
        }
        if (phase == DONE && t < 4f) { t = 4f; return; }
        if (w.tale.written < 1f) { w.tale.written = 1f; return; }
        if (phase == CALL) errand(); else end();
    }

    private void turn(int k) {
        page = k;
        w.tale.written = 0f;
        if (t < LOOK) t = LOOK;
    }

    String card() { return phase == CALL ? page == 0 ? t > 0.5f ? "dark" : null : "glass" : phase == DONE && t > 4f ? broken == 0 ? "glazed.whole" : "glazed" : null; }

    boolean waits() {
        if (phase != ERRAND || duty() == null || duty().state != Duty.WAITS) return false;
        float dx = duty().car.x - w.x, dz = duty().car.z - w.z;
        return dx * dx + dz * dz < 60f * 60f;
    }

    // ---- where to ----

    private float far(float x, float z) { return (float) Math.hypot(x - w.x, z - w.z); }

    /** The nearest crate still on the ground; -1, none. */
    int next() {
        int n = -1;
        float best = 1e9f;
        for (int i = 0; i < CRATES; i++) if (at[i] == 0 && far(crate[i][0], crate[i][2]) < best) { best = far(crate[i][0], crate[i][2]); n = i; }
        return n;
    }

    /** The dark lamp to go to: the nearest, rather one ahead. */
    Lamps.One lamp() {
        Lamps.One n = null;
        float best = 1e9f;
        for (Lamps.One a : row) if (!a.glass && a != goes) {
            float dx = a.x - w.x, dz = a.z - w.z, d = (float) Math.sqrt(dx * dx + dz * dz), ahead = (dx * M4.sin(w.yaw) - dz * M4.cos(w.yaw)) / Math.max(1f, d);
            d += d > 8f && ahead < -0.2f ? 45f : 0f;
            if (d < best) { best = d; n = a; }
        }
        return n;
    }

    /** Whether one goes too fast to be served by the lamp ahead. */
    boolean hurried() {
        Lamps.One a = phase == DRIVE ? lamp() : null;
        return a != null && truck().drives() && Math.abs(truck().v) > FAST && far(a.x, a.z) < 34f;
    }

    int goal(float[] g) {
        if (phase == ERRAND) {
            if (waits()) {
                Cars.Car c = duty().car;
                if (far(c.x, c.z) < 14f && !w.house.in() && !w.house.sits) return -1;
                g[0] = c.x; g[1] = c.y + 3.3f; g[2] = c.z;
                return 4;
            }
            Cars.Car c = truck().car;
            w.tale.streets(c.x, c.y + 0.4f, c.z, g);
            return Offer.WHEEL;
        }
        if (phase == LOAD || phase == DRIVE && !truck().on()) {
            Cars.Car c = truck().car;
            if (phase == LOAD && carried < 0 && next() >= 0) {
                float[] a = crate[next()];
                if (far(a[0], a[2]) < 13f) return -1;
                w.tale.streets(a[0], a[1], a[2], g);
                return Offer.CRATE;
            }
            if (far(c.x, c.z) < 14f) return -1;
            w.tale.streets(c.x, c.y + 0.4f, c.z, g);
            return Offer.WHEEL;
        }
        if (phase != DRIVE) return -1;
        Lamps.One a = lamp();
        if (a == null) return -1;
        if (far(a.x, a.z) > 42f) w.tale.streets(a.x, a.y + 1.2f, a.z, g); else { g[0] = a.x; g[1] = a.y + 5.3f; g[2] = a.z; }
        return Offer.LAMP;
    }

    // ---- the crates ----

    /** Where in the bed one stands. */
    private void slot(int i, float[] q) {
        Cars.Car c = truck().car;
        M4.place(put, c.x, c.y + c.dip, c.z, c.yaw, c.was + c.pitch, c.roll + c.lean);
        M4.point(q, put, i == 2 ? 0f : i == 0 ? -0.43f : 0.43f, Carriage.BED + 0.01f, i == 2 ? 2.22f : 1.42f);
    }

    /** Its sign touched: there, up with it, and to the tail. */
    void take() {
        int i = next();
        if (phase != LOAD || i < 0 || carried >= 0) return;
        Lot a = Quarter.workshop;
        wanted = i;
        moved[i] = 0f;
        w.feet.lead(new float[][]{{crate[i][0] + 1.25f * M4.sin(a.yaw), crate[i][2] - 1.25f * M4.cos(a.yaw)}});
    }

    /** With it to the pickup's tail. */
    void bear() {
        Cars.Car c = truck().car;
        M4.place(put, c.x, c.y, c.z, c.yaw, 0f, 0f);
        M4.point(p, put, 0f, 0f, 3.75f);
        w.feet.lead(new float[][]{{p[0], p[2]}});
    }

    private void load(float dt) {
        if (wanted >= 0 && carried < 0) {
            float d = far(crate[wanted][0], crate[wanted][2]);
            if (d < 1.75f) {
                carried = wanted;
                wanted = -1;
                at[carried] = 1;
                moved[carried] = 0f;
                clinks++;
                bear();
            } else if (!w.feet.led()) wanted = -1;
        }
        for (int i = 0; i < CRATES; i++) {
            float[] a = crate[i];
            if (at[i] == 0) continue;
            moved[i] += dt;
            if (at[i] == 1) {
                // before the breast, the arms round it
                float k = Math.min(1f, moved[i] / 0.35f), x = w.x + 0.86f * M4.sin(w.yaw), y = w.y + 0.98f + 0.03f * M4.sin(w.time * 7f) * Math.min(1f, w.speed), z = w.z - 0.86f * M4.cos(w.yaw);
                a[0] += (x - a[0]) * k;
                a[1] += (y - a[1]) * k;
                a[2] += (z - a[2]) * k;
                a[3] += (float) Math.IEEEremainder(w.yaw - a[3], Math.PI) * k;
                Cars.Car c = truck().car;
                M4.place(put, c.x, c.y, c.z, c.yaw, 0f, 0f);
                M4.point(p, put, 0f, 0f, 3.3f);
                if (moved[i] > 0.4f && far(p[0], p[2]) < 1.7f) {
                    at[i] = 2;
                    moved[i] = 0f;
                    carried = -1;
                    System.arraycopy(a, 0, up, 0, 3);
                }
            } else {
                slot(i, p);
                float k = at[i] == 2 ? Math.min(1f, moved[i] / 0.5f) : 1f;
                a[0] = up[0] + (p[0] - up[0]) * k;
                a[1] = up[1] + (p[1] - up[1]) * k + 2.2f * k * (1f - k);
                a[2] = up[2] + (p[2] - up[2]) * k;
                a[3] += (float) Math.IEEEremainder(truck().car.yaw + (i == 2 ? 1.5708f : 0f) - a[3], Math.PI) * (at[i] == 3 ? 1f : Math.min(1f, dt * 8f));
                if (at[i] == 2 && k >= 1f) { at[i] = 3; clinks++; w.hearts.add(0, 6); }
            }
        }
    }

    private boolean loaded() { for (int k : at) if (k < 3) return false; return true; }

    // ---- going ----

    void update(float dt) {
        if (row == null || w.cars == null) return;
        boolean walk = w.tale.step == Prologue.OVER;
        if (phase == NONE) {
            if (walk && !done && w.folder.done && !w.busy() && w.house.slept && !w.tale.homing && w.tale.free()) {
                if (!w.cars.fare.on() && !w.cars.truck.on()) idle += dt * (w.house.in() || w.house.sits ? 1f : 0.6f);
                if (idle > WAIT) { idle = 0f; begin(); }
            }
            return;
        }
        t += dt;
        if (!walk) return;
        if (phase == CALL) {
            if (rang < 3f && t > 0.2f + 1.3f * rang) { rang++; w.tale.bells++; }
            call();
            if (t > 0.5f) w.tale.written = Math.min(1f, w.tale.written + dt / (page == 0 ? 5f : 4.5f));
            if (page == 0 && t > LOOK + 0.8f) turn(1);
        } else if (phase == ERRAND && w.foot) {
            Duty d = duty();
            if (d != null && d.state == Duty.WAITS && (horned += dt) > 1.1f && horned < 50f) { w.cars.horns++; horned = 99f; }
            if (d != null && w.tale.free() && !w.cars.fare.on() && d.state == Duty.WAITS && d.boarded(dt)) {
                d.go();
                phase = TRIP;
                t = 0f;
                w.tale.dark = 0.7f;
            } else if (far(truck().car.x, truck().car.z) < 24f && w.feet.state == Foot.GROUND) there();
        } else if (phase == TRIP) {
            Duty d = duty();
            System.arraycopy(d.trip(), 0, film, 0, 5);
            w.tale.cam = film;
            w.tale.lens = d.lens;
            w.hearts.drift(0.45f);
            if (d.state == Duty.DROPS && t > 1f) there();
        } else if (phase == LOAD) {
            load(dt);
            if (loaded()) { phase = DRIVE; t = helperT = 0f; w.log.say("loaded"); }
        } else if (phase == DRIVE) {
            load(dt);
            helperT += dt;
            if (truck().struck > 3.4f) { broken++; clinks += 2; w.log.say("glass broken"); }
            serve(dt);
            if (dark() == 0 && goes == null) finish();
        } else if (phase == DONE) {
            load(dt);
            helperT += dt;
            after();
            if (t > 4f) w.tale.written = Math.min(1f, w.tale.written + dt / 4f);
        }
        help(dt);
    }

    /** A lamp within reach, and not gone by too fast: a glass goes over to it. */
    private void serve(float dt) {
        threw += dt;
        if (goes != null) {
            flown += dt / FLIES;
            if (flown >= 1f) {
                w.lamps.glaze(goes);
                w.hearts.add(done || paid ? 0 : 5000, 14);
                w.log.say("a lamp alight, " + dark() + " left");
                goes = null;
            }
            return;
        }
        if (!truck().drives() || Math.abs(truck().v) > FAST || helperT < 1.6f || threw < 0.25f) return;
        Cars.Car c = truck().car;
        Lamps.One n = null;
        float best = REACH;
        for (Lamps.One a : row) if (!a.glass && a.state == Lamps.UP) {
            float d = (float) Math.hypot(a.x - c.x, a.z - c.z);
            if (d < best) { best = d; n = a; }
        }
        if (n == null) return;
        goes = n;
        flown = threw = 0f;
        hand(p);
        fx = p[0];
        fy = p[1];
        fz = p[2];
        turnedTo = (float) Math.atan2(n.x - fx, -(n.z - fz));
    }

    /** The glass in the air, into m; false, there is none. */
    boolean pane(float[] m) {
        if (goes == null) return false;
        float k = Math.min(1f, flown), e = 1f - (1f - k) * (1f - k), x = fx + (goes.x - fx) * e, z = fz + (goes.z - fz) * e, y = fy + (goes.y + 3.75f - fy) * e + 1.5f * 4f * k * (1f - k) * 0.5f;
        M4.place(m, x, y, z, flown * 3f, 0.7f * (1f - k) * M4.sin(flown * 9f), 0f);
        return true;
    }

    // ---- who rides behind ----

    private void stood(float[] q) {
        Cars.Car c = truck().car;
        M4.place(put, c.x, c.y + c.dip, c.z, c.yaw, c.was + c.pitch, c.roll + c.lean);
        M4.point(q, put, 0.36f, Carriage.BED, 1.98f);
    }

    private void hand(float[] q) {
        stood(q);
        q[1] += 2.5f;
    }

    private float hx, hy, hz, hyaw;

    private void help(float dt) {
        if (!helps()) return;
        Lot a = Quarter.workshop;
        Moves v = helper.moves;
        helper.bow = helper.sway = helper.reach = 0f;
        helper.hung(true, dt);
        int idle = v.motion("idle");
        float gx = a.wx(24.9f, -2.2f), gz = a.wz(24.9f, -2.2f);
        if (phase == DRIVE || phase == DONE) {
            stood(p);
            // up over the tail at a leap, once all is loaded
            float k = phase == DONE ? 1f : Math.max(0f, Math.min(1f, (helperT - 0.5f) / 0.9f));
            hx = gx + (p[0] - gx) * k;
            hz = gz + (p[2] - gz) * k;
            float g = Solid.floor(gx, gz, a.floor + 0.5f);
            hy = g + (p[1] - g) * k + 6.4f * k * (1f - k);
            float want = goes != null || threw < 0.6f ? turnedTo : k < 1f ? (float) Math.atan2(p[0] - gx, -(p[2] - gz)) : truck().car.yaw;
            hyaw += (float) Math.IEEEremainder(want - hyaw, 2 * Math.PI) * Math.min(1f, dt * 10f);
            if (k > 0f && k < 1f) helper.stand(v.motion("leap_air"), 0.3f + k, v.motion("jump_air"), 1.2f, 0f);
            else {
                helper.stand(idle, w.time, idle, w.time, 0f);
                // the knees give with the road, the arm goes up with the glass
                helper.sway = 0.9f * truck().car.roll;
                helper.bow = -0.03f * truck().gas;
                float u = threw < 0.5f ? M4.sin(threw / 0.5f * 3.14159f) : 0f;
                if (u > 0f) helper.swing(8, 10, 8, 2.6f * u, 0.2f * u);
            }
        } else {
            hx = gx;
            hz = gz;
            hy = Solid.floor(gx, gz, a.floor + 0.5f);
            float want = (float) Math.atan2(w.x - hx, -(w.z - hz));
            if (phase == CALL) want = a.yaw;
            hyaw += (float) Math.IEEEremainder(want - hyaw, 2 * Math.PI) * Math.min(1f, dt * 3f);
            helper.stand(idle, w.time, idle, w.time, 0f);
        }
        helper.done(hx, hy, hz, hyaw, dt);
    }

    float helperX() { return hx; }

    float helperZ() { return hz; }

    float helperY() { return hy; }

    // ---- done ----

    private void finish() {
        phase = DONE;
        t = 0f;
        shown = -1;
        w.release();
        w.tale.written = 0f;
        w.tale.dark = 0.5f;
        w.hearts.add(done || paid ? 0 : broken == 0 ? 150000 : 100000, 60);
        done = paid = true;
        w.log.say("the boulevard is alight, " + broken + " broken");
    }

    // ---- filmed ----

    private void look(float x, float y, float z, float tx, float ty, float tz, float lens) {
        float dx = tx - x, dz = tz - z;
        film[0] = x;
        film[1] = y;
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.10f * lens;
        w.tale.cam = film;
        w.tale.lens = lens;
    }

    private void along(float s, float up, float to, float toUp, float lens) {
        Ways.at(Ways.BOULEVARD, s, o);
        float x = o[0], z = o[1], y = Ways.hill(x, z) + up;
        Ways.at(Ways.BOULEVARD, to, o);
        look(x, y, z, o[0], Ways.hill(o[0], o[1]) + toUp, o[1], lens);
    }

    /** The town calls: the boulevard at night, and no light in it; the workshop, a pickup, crates. */
    private void call() {
        int shot = t < SHOT ? 0 : t < LOOK - 0.4f ? 1 : 2;
        if (shown != shot) {
            w.tale.dark = shown < 0 ? 0.9f : 0.5f;
            if (shot == 0) {
                if (w.mood != World.NIGHT) w.mood(World.NIGHT);
                // the storm that broke the lamps is hardly over
                w.rain = 1f;
            }
            shown = shot;
        }
        if (shot == 0) along(222f - 5f * t, 9f - 0.5f * t, 110f, 3f, 1f);
        else if (shot == 1) along(120f - 3f * (t - SHOT), 1.9f, 60f, 4.2f, 0.95f);
        else {
            Lot a = Quarter.workshop;
            float k = Math.min(1f, (t - LOOK + 0.4f) / 9f);
            look(a.wx(32.0f - 1.2f * k, -8.6f), a.floor + 2.3f, a.wz(32.0f - 1.2f * k, -8.6f), a.wx(22.4f, -3.4f), a.floor + 1.0f, a.wz(22.4f, -3.4f), 0.95f);
        }
    }

    /** The very look it began with, down the boulevard to the clock: every lamp burns. */
    private void after() {
        float k = Math.min(1f, t / 16f);
        along(222f - 34f * k, 9f + 2f * k, 110f, -7f, 1f);
    }

    /** A crate of glass: slats, straw, the rims of glasses in two rows; its foot at nought. */
    static Mesh box() {
        Mesh m = new Mesh();
        m.of(Mesh.WOOD, 0xB98E58, 0.8f, Mesh.DULL);
        float a = 0.40f, b = 0.27f, h = 0.46f;
        m.box(-a, 0f, -b, a, 0.035f, b);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {
            m.shade(k == 1 ? 0.9f : 1f);
            float y = 0.04f + 0.145f * k;
            m.box(-a, y, s > 0 ? b - 0.022f : -b, a, y + 0.115f, s > 0 ? b : -b + 0.022f);
            m.box(s > 0 ? a - 0.022f : -a, y, -b + 0.022f, s > 0 ? a : -a + 0.022f, y + 0.115f, b - 0.022f);
        }
        m.tint(0x8A6238);
        for (int i = 0; i < 4; i++) m.box((i % 2 == 0 ? -a - 0.012f : a - 0.03f), 0f, i < 2 ? -b - 0.012f : b - 0.03f, (i % 2 == 0 ? -a + 0.03f : a + 0.012f), h + 0.02f, i < 2 ? -b + 0.03f : b + 0.012f);
        m.of(Mesh.GRASS, 0xD8BE72, 0.95f, Mesh.CLOTH);
        m.box(-a + 0.02f, 0.04f, -b + 0.02f, a - 0.02f, 0.33f, b - 0.02f);
        m.of(Mesh.PLASTER, 0xEADFC4, 0.15f, Mesh.PAINT);
        for (int i = 0; i < 6; i++) m.lathe(-0.25f + 0.25f * (i % 3), i < 3 ? -0.12f : 0.12f, new float[]{0.05f, 0.32f, 0.105f, 0.60f, 0.095f, 0.60f, 0.04f, 0.34f}, 10);
        return m.trim();
    }
}
