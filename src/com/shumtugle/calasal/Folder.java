package com.shumtugle.calasal;

/**
 * The second job. The helicopter carried a folder of old drawings; a gust, a door, and the sheets
 * lie on the roofs of the boulevard. Three of those who once ran because they could not stop run
 * now because they like to, each over roofs of its own. Some of the sheets lie along Freedie's way,
 * some along theirs; whoever comes by one that is another's takes it along, it goes into the same
 * folder. One no one else will touch: it lies at the town hall's corner, down on the pavement, and
 * waits. Nobody can lose, and nobody comes there with empty hands. There were twelve; there are
 * eleven. Of that nothing is said.
 */
final class Folder {
    static final int NONE = 0, CALL = 1, RACE = 2, BRING = 3, DONE = 4, ERRAND = 5, TRIP = 6, LEAF = 7;
    /** So many lie on the roofs; and one more there was. */
    static final int MANY = 11, ALL = 12, RUNNERS = 3;
    private static final float WAIT = 26f, LOOK = 8.2f, FALLS = 1.5f, BURST = 2.5f, SHOT = 4.1f;
    /** The first so many lie along Freedie's own way; the last of these is left to Freedie, whatever comes. */
    static final int OURS = 6, KEPT = OURS - 1;
    /** The houses they lie on, by about where these stand: x, z; first the one with the lift; Freedie's, then the three's. */
    private static final float[][] WHERE = {{17f, 459f}, {-3f, 428f}, {11f, 394f}, {-6f, 349f}, {-29f, 321f}, {-48f, 259f}, {-87f, 253f}, {-103f, 305f}, {-76f, 272f}, {38f, 383f}, {20f, 345f}, {-30f, 380f}};
    private final World w;
    int phase = NONE, page;
    float t;
    /** Done once; the last sheet found. */
    boolean done, found;
    Racer[] racers;
    /** Where each sheet lies; who has it: 0 nobody, 1 Freedie, 2 another. */
    final float[][] at = new float[ALL][3];
    final int[] has = new int[ALL];
    /** Which of the three brought it; 0, none of them. */
    private final int[] by = new int[ALL];
    /** Up in a hand just now: for how long. */
    final float[] taken = new float[ALL];
    int rustles;
    private float[][] place;
    private Hall up;
    private Lot hall;
    private float idle, sweep, horned, into;
    private int shown = -1, mine, passed;
    private boolean paid, leapt;
    private float angle = Float.NaN, side = Float.NaN;
    private final float[] film = new float[5], o3 = new float[3];
    // where the folder is while it falls, where it bursts
    final float[] thing = new float[3];
    private final float[] burst = new float[3];

    Folder(World w) { this.w = w; }

    /** Once the place is built: where the sheets lie, which way they go who run for them. */
    void bring(Brum[] b) {
        if (b == null || Quarter.hall == null) return;
        hall = Quarter.hall;
        float best = 1e9f;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            float dx = h.lot.mx - WHERE[0][0], dz = h.lot.mz - WHERE[0][1], d = dx * dx + dz * dz;
            if (h.lift && d < best) { best = d; up = h; }
        }
        if (up == null) return;
        place = new float[MANY + 2][2];
        for (int k = 1; k <= MANY; k++) {
            Lot a = null;
            best = 1e9f;
            for (Lot l : Town.lots) {
                float dx = l.mx - WHERE[k][0], dz = l.mz - WHERE[k][1], d = dx * dx + dz * dz;
                if (l.kind != Lot.FAR && d < best) { best = d; a = l; }
            }
            level(a, k);
            // down by the town hall's corner, where one comes by
            if (k == KEPT + 1) { place[k][0] = hall.wx(hall.wide * 0.10f, -3.6f); place[k][1] = hall.wz(hall.wide * 0.10f, -3.6f); }
            at[k - 1][0] = place[k][0];
            at[k - 1][2] = place[k][1];
            at[k - 1][1] = Solid.floor(place[k][0], place[k][1], k == KEPT + 1 ? hall.floor + 1.5f : 95f);
        }
        // from the roof with the lift; to before the town hall
        place[0][0] = up.lot.wx(up.kx - up.way * 3.4f, up.kz);
        place[0][1] = up.lot.wz(up.kx - up.way * 3.4f, up.kz);
        place[MANY + 1][0] = hall.wx(hall.wide * 0.5f, -7.5f);
        place[MANY + 1][1] = hall.wz(hall.wide * 0.5f, -7.5f);
        // the twelfth: far out, where the wind let go of it
        at[MANY][0] = Land.PIER_X + 1.1f;
        at[MANY][2] = Land.PIER_END + 1.0f;
        at[MANY][1] = Solid.floor(at[MANY][0], at[MANY][2], 8f);
        racers = new Racer[RUNNERS];
        for (int i = 0; i < RUNNERS; i++) {
            // from the roof of a house with a lift, near there; then from sheet to sheet, its own way round
            float[][] go = new float[COURSE[i].length + 1][];
            int[] lies = new int[go.length];
            go[0] = roof(FROM[i][0], FROM[i][1]);
            lies[0] = -1;
            for (int k = 1; k < go.length; k++) {
                int c = COURSE[i][k - 1];
                lies[k] = Math.max(-1, c);
                go[k] = c < -1 ? BY[-2 - c] : place[c < 0 ? MANY + 1 : c + 1];
            }
            racers[i] = new Racer(w, b[i], i, go, lies, (i - 1) * 1.1f);
        }
    }

    /** Roofs they only cross. */
    private static final float[][] BY = {{62f, 385f}, {30f, 407f}, {56f, 343f}, {8f, 345f}, {-18f, 316f}, {-36f, 285f}, {-75f, 351f}, {-42f, 357f}, {-66f, 296f}, {-73f, 283f}, {-49f, 376f}, {-76f, 412f}, {-36f, 417f}};
    /**
     * Where each of the three starts, about; what it goes by: a sheet by its number, -1 the town hall,
     * under that a roof to cross. The first comes toward Freedie, from the town hall's end; the second
     * keeps west of the boulevard, the third east.
     */
    private static final float[][] FROM = {{-67f, 296f}, {80f, 403f}, {-62f, 377f}};
    private static final int[][] COURSE = {{6, 7, 4, 3, 2, 1, -1}, {-2, 8, -3, 8, -4, 9, -5, 2, -6, -7, -1}, {-13, -14, -12, 10, -12, -8, -10, -11, -1}}, OWN = {{6, 7}, {8, 9}, {10}};
    private static final float[] OFF = {1.5f, 0.4f, 3f};
    /** Before that no one looks at what lies on Freedie's way; how far Freedie is then, at least; how many may go so, at most. */
    private static final float SOON = 75f, AWAY = 34f;
    private static final int KIND = 3;
    private int lent;

    /** Beside the hut of the lift on the roof nearest to a spot. */
    private static float[] roof(float x, float z) {
        Hall o = null;
        float best = 1e9f;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            float dx = h.lot.mx - x, dz = h.lot.mz - z, d = dx * dx + dz * dz;
            // Freedie's own terrace is nobody else's
            if (h.lift && !h.lot.loft && d < best) { best = d; o = h; }
        }
        return new float[]{o.lot.wx(o.kx - o.way * 3.4f, o.kz), o.lot.wz(o.kx - o.way * 3.4f, o.kz)};
    }

    /** On that house's roof the most level spot, off the chimneys, near its ridge. */
    private void level(Lot a, int k) {
        float best = -1e9f;
        for (int i = 1; i < 10; i++) for (int j = 1; j < 10; j++) {
            float x = a.wx(a.wide * i / 10f, a.deep * j / 10f), z = a.wz(a.wide * i / 10f, a.deep * j / 10f), y = Solid.floor(x, z, 95f), rough = 0f;
            for (int q = 0; q < 8; q++) rough = Math.max(rough, Math.abs(Solid.floor(x + 1.1f * M4.cos(q * 0.785f), z + 1.1f * M4.sin(q * 0.785f), 95f) - y));
            float good = -3f * rough - 0.12f * (Math.abs(i - 5f) + Math.abs(j - 5f));
            if (good > best) { best = good; place[k][0] = x; place[k][1] = z; }
        }
    }

    boolean on() { return phase != NONE; }

    boolean held() { return phase == CALL || phase == DONE || phase == TRIP || phase == LEAF; }

    int brought() { int n = 0; for (int i = 0; i < ALL; i++) if (has[i] > 0) n++; return n; }

    /** Whether it begins on Freedie's own terrace: nobody need drive there. */
    private boolean near() { return up != null && up.lot.loft; }

    private Duty duty() { return w.cars == null ? null : w.cars.duty; }

    /** For the stand. */
    Duty duty0() { return duty(); }

    void begin() {
        if (racers == null) return;
        w.release();
        w.tale.homing = false;
        for (int i = 0; i < ALL; i++) { has[i] = by[i] = 0; taken[i] = 0f; }
        for (Racer r : racers) r.stand();
        page = 0;
        phase = CALL;
        w.house.sits = false;
        if (w.cars != null && w.cars.fare.on()) w.cars.fare.off();
        w.comic.begin("folder", LONG_ONES, SOUNDS);
        w.tale.bells++;
        t = sweep = into = 0f;
        shown = -1;
        mine = passed = lent = 0;
        paid = leapt = false;
        w.tale.written = 0f;
    }

    private void errand() {
        phase = ERRAND;
        t = 0f;
        clear();
        w.tale.dark = 0.5f;
        if (near() && w.foot) {
            // the last picture was of the roofs, and there one is: no way to go before it begins
            w.put(place[0][0], place[0][1], (float) Math.atan2(at[0][0] - place[0][0], place[0][1] - at[0][2]));
            w.y = Solid.floor(place[0][0], place[0][1], 95f) + 0.02f;
            w.feet.place();
            w.eye.cut();
        }
        if (duty() != null && duty().state == Duty.WAITS) w.cars.horns++;
        for (Racer r : racers) r.stand();
        w.copter.sent = true;
        w.copter.toX = w.copter.x;
        w.copter.toZ = w.copter.z;
        w.copter.toY = 74f;
    }

    private void clear() {
        w.tale.cam = null;
        w.eye.cut();
    }

    private void there() {
        Duty d = duty();
        if (d != null) { if (d.aboard) { d.arrive(); d.off(); } else d.dismiss(); }
        phase = ERRAND;
        t = 0f;
        clear();
        w.release();
        w.tale.dark = 0.6f;
        w.log.say("at the workshop: the lift is near");
    }

    void end() {
        boolean last = phase == DONE;
        if (duty() != null) duty().dismiss();
        w.comic.shut();
        phase = NONE;
        idle = -60f;
        w.copter.sent = false;
        clear();
        for (int i = 0; racers != null && i < RUNNERS; i++) if (!last) racers[i].state = Racer.AWAY;
    }

    /** Past all that is left of it. */
    void skip() {
        if (phase == LEAF) { found = true; phase = NONE; clear(); return; }
        if (duty() != null && duty().aboard) { duty().arrive(); duty().off(); }
        done = true;
        phase = NONE;
        end();
    }

    void touch() {
        if (phase == CALL && w.comic.open) { w.comic.touch(); return; }
        if (t < 0.45f) return;
        if (phase == TRIP) { if (t > 0.6f) there(); return; }
        if (phase == DONE && t < SAID) { t = SAID; w.tale.dark = 0.5f; side = Float.NaN; return; }
        if (w.tale.written < 1f) { w.tale.written = 1f; return; }
        if (phase == CALL) errand();
        else if (phase == LEAF) { phase = NONE; clear(); }
        else end();
    }

    private void turn(int p) {
        page = p;
        w.tale.written = 0f;
        if (t < LOOK) t = LOOK;
    }

    String card() {
        if (phase == LEAF) return "leaf";
        return phase == CALL ? page == 0 ? null : "folder" : phase == DONE && t > SAID ? "folded" : null;
    }

    boolean waits() {
        if (phase != ERRAND || near() || duty() == null || duty().state != Duty.WAITS) return false;
        float dx = duty().car.x - w.x, dz = duty().car.z - w.z;
        return dx * dx + dz * dz < 60f * 60f;
    }

    /** The nearest still lying there of those along Freedie's own way, the kept one after all the rest; -1, none. */
    int next() {
        int o = -1;
        float best = 1e9f;
        for (int i = 0; i < KEPT; i++) if (has[i] == 0) {
            float dx = at[i][0] - w.x, dz = at[i][2] - w.z, d = dx * dx + dz * dz;
            if (d < best) { best = d; o = i; }
        }
        return o >= 0 ? o : has[KEPT] == 0 ? KEPT : -1;
    }

    /** Down in the street, and the sheet high over it. */
    boolean fell() {
        int k = next();
        return phase == RACE && k >= 0 && w.y < at[k][1] - 6.5f && (w.feet.state == Foot.GROUND || w.feet.state == Foot.LIFT || w.feet.state == Foot.CLIMB);
    }

    String hint() { return phase == RACE && !fell() && !leapt && passed >= 1 ? "hint.leap" : null; }

    /** Where to: the pickup, the lift, the next sheet, the town hall's door; which sign that is; -1, none. */
    int goal(float[] o) {
        if (phase == ERRAND && waits()) {
            Cars.Car c = duty().car;
            float dx = c.x - w.x, dz = c.z - w.z;
            if (dx * dx + dz * dz < 14f * 14f && !w.house.in() && !w.house.sits) return -1;
            o[0] = c.x; o[1] = c.y + 3.3f; o[2] = c.z;
            return 4;
        }
        if (phase == ERRAND && near() && w.house.in()) {
            // out at one's own door, and there one is
            o[0] = House.x(Loft.DOOR, -0.6f); o[1] = Loft.lot.floor + 3.2f; o[2] = House.z(Loft.DOOR, -0.6f);
            return 16;
        }
        if (phase == ERRAND) return lift(up, o);
        if (phase == BRING && Council.in(w.x, w.y, w.z)) {
            float u = Council.inX(w.x, w.z), v = Council.inZ(w.x, w.z), y = w.y - hall.floor;
            boolean papers = Council.papers(w.x, w.y, w.z);
            if (papers) { u = Council.DESK[0] + 0.4f; v = Council.CLERK_V; y = 2.35f; }
            // from up on the gallery: down by the stair
            else if (y > Council.UP - 0.5f && (v < 14.2f || Math.abs(u - Council.DOOR) > 6.2f)) { u = Council.DOOR + (u < Council.DOOR ? -6.6f : 6.6f); v = 15.3f; y = Council.UP + 1.9f; }
            else if (y > 0.4f && v > 8.2f && Math.abs(u - Council.DOOR) < 6.5f) { boolean arm = Math.abs(u - Council.DOOR) > 1.6f; u = Council.DOOR; v = arm ? 14.6f : 7.6f; y = arm ? 4.4f : 1.9f; }
            else { u = Council.LEFT - 0.2f; v = Council.CLERK_V; y = 2.6f; }
            o[0] = hall.wx(u, v); o[1] = hall.floor + y; o[2] = hall.wz(u, v);
            return 29;
        }
        if (phase == BRING) {
            // out before its steps, so that from its roof one is led over the edge
            float u = hall.wide * 0.5f, ax = hall.wx(1f, 0f) - hall.wx(0f, 0f), az = hall.wz(1f, 0f) - hall.wz(0f, 0f);
            // from up on its roof: straight over the front from where one is, not into the tower
            if (w.y > hall.floor + 8f && far(hall.mx, hall.mz) < 24f) u = Math.max(2f, Math.min(hall.wide - 2f, (w.x - hall.wx(0f, 0f)) * ax + (w.z - hall.wz(0f, 0f)) * az));
            float x = hall.wx(u, -6f), z = hall.wz(u, -6f);
            if (far(x, z) > 20f && w.y < hall.floor + 8f) { w.tale.streets(x, hall.floor + 2.4f, z, o); return 17; }
            // from the steps: the open door itself
            if (w.y < hall.floor + 3f && far(x, z) < 11f) { o[0] = hall.wx(hall.wide * 0.5f, 1.6f); o[1] = hall.floor + 2.5f; o[2] = hall.wz(hall.wide * 0.5f, 1.6f); return 17; }
            o[0] = x; o[1] = hall.floor + 4.5f; o[2] = z;
            return 17;
        }
        if (phase != RACE) return -1;
        if (near() && Loft.up(w.x, w.y, w.z) && w.y < Loft.lot.floor + 2f) {
            // out by the steps in the terrace's wall
            Lot b = Loft.base;
            o[0] = b.wx(-0.8f, Loft.GATE_V); o[1] = Loft.lot.floor + 1.6f; o[2] = b.wz(-0.8f, Loft.GATE_V);
            return 16;
        }
        if (fell()) {
            Hall h = null;
            float best = 1e9f;
            for (int i = 0; i < Hall.ALL.size(); i++) {
                Hall a = Hall.ALL.get(i);
                float dx = a.lot.mx - w.x, dz = a.lot.mz - w.z, d = dx * dx + dz * dz;
                if (a.lift && d < best) { best = d; h = a; }
            }
            return h == null ? -1 : lift(h, o);
        }
        int k = next();
        if (k < 0) return -1;
        if (k == KEPT && w.y < at[k][1] + 6f && far(at[k][0], at[k][2]) > 20f) w.tale.streets(at[k][0], at[k][1] + 1.6f, at[k][2], o);
        else if (far(at[k][0], at[k][2]) > 40f && w.tale.round(at[k][0], at[k][2]) && w.y < at[k][1] - 9f) w.tale.streets(at[k][0], w.y, at[k][2], o);
        else { o[0] = at[k][0]; o[1] = at[k][1] + 2.4f; o[2] = at[k][2]; }
        return 16;
    }

    private int lift(Hall h, float[] o) {
        if (w.offer.what == Offer.LIFT || w.feet.state == Foot.LIFT) return -1;
        float x = h.lot.wx(h.cx, -0.5f), z = h.lot.wz(h.cx, -0.5f), dx = x - w.x, dz = z - w.z;
        if (dx * dx + dz * dz > (w.y > h.lot.floor + 6f ? 45f * 45f : 12f * 12f)) w.tale.streets(x, h.lot.floor + 2.4f, z, o);
        else { o[0] = x; o[1] = h.lot.floor + 4.2f; o[2] = z; }
        return Offer.LIFT;
    }

    // ---- going ----

    void update(float dt) {
        if (racers == null) return;
        boolean walk = w.tale.step == Prologue.OVER;
        if (phase == NONE && walk && !done && w.hunt.done && !w.hunt.on() && w.house.slept && !w.tale.homing && w.tale.free()) {
            if (w.bell.flows && !w.rink.on && !(w.cars != null && w.cars.fare.on())) idle += dt * (w.rink.been && !Arena.in(w.x, w.y, w.z) ? 4f : w.house.in() || w.house.sits ? 1f : 0.6f);
            if (idle > WAIT) { idle = 0f; begin(); }
        }
        for (int i = 0; i < ALL; i++) if (has[i] > 0) taken[i] += dt;
        if (phase == NONE) {
            leaf();
            for (Racer r : racers) if (r.state != Racer.AWAY) {
                r.update(dt, 8f);
                r.pose(dt);
                float ex = r.x - w.eyeX, ez = r.z - w.eyeZ;
                if (ex * ex + ez * ez > 80f * 80f) r.state = Racer.AWAY;
            }
            return;
        }
        t += dt;
        if (!walk) return;
        if (phase == CALL) {
            call(dt);
            if (page == 0 && !w.comic.open) turn(1);
            if (page == 1) w.tale.written = Math.min(1f, w.tale.written + dt / 6.5f);
        } else if (phase == ERRAND && w.foot) {
            Duty d = duty();
            if (d != null && d.state == Duty.WAITS && (horned += dt) > 1.1f && horned < 50f) { w.cars.horns++; horned = 99f; }
            if (d != null && w.tale.free() && !w.cars.fare.on() && d.state == Duty.WAITS && d.boarded(dt)) {
                d.go();
                phase = TRIP;
                t = 0f;
                w.tale.dark = 0.7f;
            } else if ((w.feet.state == Foot.GROUND || w.feet.state == Foot.AIR) && !w.house.in()) {
                // up on any roof with a sheet not far off, by whatever way
                int k = next();
                if (w.y > up.lot.floor + up.level - 1.2f && far(place[0][0], place[0][1]) < 26f || k >= 0 && w.y > at[k][1] - 7f && far(at[k][0], at[k][2]) < 60f) race();
            }
        } else if (phase == TRIP) {
            Duty d = duty();
            System.arraycopy(d.trip(), 0, film, 0, 5);
            w.tale.cam = film;
            w.tale.lens = d.lens;
            w.hearts.drift(0.45f);
            if (d.state == Duty.DROPS && t > 1f) there();
        } else if (phase == RACE || phase == BRING) {
            if (phase == RACE) sheets(dt);
            others(dt);
            overhead();
            if (phase == BRING && Council.papers(w.x, w.y, w.z) && far(hall.wx(Council.STAND_U, Council.STAND_V), hall.wz(Council.STAND_U, Council.STAND_V)) < 1.6f && w.feet.state == Foot.GROUND && w.tale.free()) arrive();
        } else if (phase == DONE) {
            if (t < SAID) counted(dt); else over();
            if (t > SAID) w.tale.written = Math.min(1f, w.tale.written + dt / 4f);
        } else if (phase == LEAF) w.tale.written = Math.min(1f, w.tale.written + dt / 4f);
        for (Racer r : racers) if (r.state != Racer.AWAY && phase != BRING && phase != RACE) r.update(dt, 8f);
        for (Racer r : racers) if (r.state != Racer.AWAY && (r.x - w.eyeX) * (r.x - w.eyeX) + (r.z - w.eyeZ) * (r.z - w.eyeZ) < 220f * 220f) r.pose(dt);
    }

    private float far(float x, float z) { return (float) Math.hypot(x - w.x, z - w.z); }

    private void race() {
        phase = RACE;
        t = 0f;
        sweep = 0f;
        w.cars.horns++;
        w.log.say("on the roof: the race is on");
    }

    /** Whatever sheet one comes by is one's own. */
    private void sheets(float dt) {
        sweep += dt;
        for (int i = 0; i < MANY; i++) {
            float d = far(at[i][0], at[i][2]);
            if (i < OURS && d < 15f && Math.abs(w.y - at[i][1]) < 7f && i + 1 > passed) {
                passed = i + 1;
                // the first street crossed in the air
                if (i >= 1) leapt = true;
            }
            if (has[i] > 0 || !w.foot || d > 3.2f || Math.abs(w.y + 0.8f - at[i][1]) > 2.8f) continue;
            take(i, 0);
        }
        if (next() < 0) { phase = BRING; t = 0f; w.log.say("nothing more on the way: " + mine + " of " + MANY + " by Freedie, " + brought() + " in all"); }
    }

    /** Taken: by Freedie, 0, or by one of the three. */
    private void take(int i, int who) {
        has[i] = who == 0 ? 1 : 2;
        by[i] = who;
        taken[i] = 0f;
        rustles++;
        sweep = 0f;
        if (who == 0) { mine++; w.hearts.add(paid || done ? 0 : 10000, 24); }
        w.log.say("sheet " + (i + 1) + (who == 0 ? ": Freedie" : ": number " + who) + ", " + brought() + " of " + MANY);
    }

    /**
     * The three: each picks up what lies on its own way, in its own time. What lies on Freedie's they
     * leave for a good while; then, coming by, they take that along too, so long as Freedie is not
     * near; a few of them, and never the kept one.
     */
    private void others(float dt) {
        for (int i = 0; i < RUNNERS; i++) {
            Racer r = racers[i];
            if (r.state == Racer.AWAY) continue;
            r.update(dt, phase == BRING ? 10.5f : 7.6f + 0.4f * i);
            if (r.state != Racer.STANDS) continue;
            if (phase == BRING) { if (r.stood > 0.1f && !r.last()) r.go(); continue; }
            int k = r.here();
            if (t < OFF[i]) continue;
            boolean free = k >= 0 && has[k] == 0;
            if (free && k >= OURS && r.stood > 0.6f) { take(k, i + 1); continue; }
            if (free && k < KEPT) {
                // it has seen it; and looks about for who else is coming
                boolean near = far(at[k][0], at[k][2]) < AWAY;
                if (t > SOON && lent < KIND && !near && r.stood > 3f) { lent++; take(k, i + 1); continue; }
                if (i == 0 && lent < KIND && (near || r.stood < 9f || t < SOON)) continue;
            }
            // not down into the street before all is found; a look about at each place
            if (r.on() && r.stood > (k < 0 ? 0.5f : 2.4f)) r.go();
        }
        // hours up there, and nothing moves: they go back for the farthest
        if (phase == RACE && t > 180f && sweep > 45f) {
            int o = -1;
            for (int i = 0; i < KEPT; i++) if (has[i] == 0 && far(at[i][0], at[i][2]) > (o < 0 ? sweep > 80f ? 9f : AWAY : far(at[o][0], at[o][2]))) o = i;
            if (o >= 0) take(o, 1);
        }
    }

    /** The helicopter keeps by, a little ahead, over the street. */
    private void overhead() {
        int k = Math.min(OURS - 1, Math.max(0, passed + 1));
        w.copter.sent = true;
        w.copter.most = 13f;
        w.copter.toX = (at[k][0] + w.x) * 0.5f - 24f + 10f * M4.sin(w.time * 0.23f);
        w.copter.toZ = (at[k][2] + w.z) * 0.5f - 12f + 10f * M4.sin(w.time * 0.17f + 1f);
        w.copter.toY = 69f;
    }

    private void arrive() {
        side = Float.NaN;
        phase = DONE;
        // whatever they still had to pick up they have by now
        for (int i = 0; i < MANY; i++) if (has[i] == 0) { has[i] = 2; by[i] = 1 + i % RUNNERS; taken[i] = 9f; }
        t = 0f;
        w.release();
        w.tale.written = 0f;
        w.tale.dark = 0.5f;
        // they have come in too, and wait at the foot of the stair
        for (int i = 0; i < RUNNERS; i++) {
            Racer r = racers[i];
            r.halt();
            r.x = hall.wx(WAITS[i][0], WAITS[i][1]);
            r.z = hall.wz(WAITS[i][0], WAITS[i][1]);
            r.y = hall.floor;
            r.wants = r.yaw = (float) Math.atan2(hall.wx(Council.DOOR, 6.9f) - r.x, r.z - hall.wz(Council.DOOR, 6.9f));
        }
        w.hearts.add(done || paid ? 0 : 100000, 60);
        done = paid = true;
        w.log.say("at the counter with it");
    }

    /** Out at the end of the pier, after all that, something white. */
    private void leaf() {
        if (!done || found || w.tale.step != Prologue.OVER || !w.foot || !w.tale.free() || w.hunt.on()) return;
        if (far(at[MANY][0], at[MANY][2]) > 2.4f || Math.abs(w.y - at[MANY][1]) > 2.5f) return;
        found = true;
        has[MANY] = 1;
        taken[MANY] = 0f;
        rustles++;
        w.hearts.add(50000, 50);
        w.release();
        w.tale.written = 0f;
        phase = LEAF;
        t = 0f;
        w.log.say("the twelfth sheet");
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

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    /** Whether the folder is in the air, whole. */
    boolean falling() { return phase == CALL && t > FALLS && t < BURST; }

    private static final float[] LONG_ONES = {4.2f, 3.4f, 2.7f, 3.4f};
    private static final float[][] SOUNDS = {{0.76f, 0.80f, -0.08f, 0.5f, 1.05f, 1f, 0.95f, 0.72f, 0.16f}, {0.52f, 0.88f, 0.07f, 0.8f, 0.72f, 0f, 0.90f, 0.86f, 0.70f},
            {0.52f, 0.84f, -0.10f, 0.7f, 1.05f, 0f, 0.98f, 0.62f, 0.24f}, {0.74f, 0.24f, 0.07f, 0.5f, 1.15f, 0f, 0.95f, 0.93f, 0.84f}};

    /** The first two pictures of the page: over the ice hall goes the helicopter, with the papers; at the town hall one waits for them. */
    private void before(boolean next, float dt) {
        t = 0f;
        if (next) {
            into = 0f;
            w.tale.dark = shown < 0 ? 0.9f : 0.5f;
            shown = 7 + w.comic.live;
            if (w.mood != World.DAY) w.mood(World.DAY);
            if (w.comic.live == 1) w.tale.bells++;
        }
        into += dt;
        float k = ease(into / 4f);
        if (w.comic.live == 0) {
            Lot a = Arena.lot;
            Copter c = w.copter;
            if (next) c.set(a.wx(13f, 13f), a.floor + 31f, a.wz(13f, 13f), a.yaw - 1.5708f);
            c.sent = true;
            c.most = 7.5f;
            c.toX = a.wx(-70f, 4f);
            c.toZ = a.wz(-70f, 4f);
            c.toY = a.floor + 27f;
            float ex = a.wx(17.5f, -12.5f), ez = a.wz(17.5f, -12.5f);
            look(ex, a.floor + 1.7f, ez, a.wx(11.5f - 1.5f * k, 6f), a.floor + 11.5f, a.wz(11.5f - 1.5f * k, 6f), 1.15f);
        } else within(5.7f - 0.2f * k, 1.95f, 5.0f + 0.1f * k, Council.CLERK_U, 1.45f, Council.CLERK_V, 0.62f);
    }

    /** In the town hall's own frame: from a spot to a place. */
    private void within(float u, float y, float v, float tu, float ty, float tv, float lens) { look(hall.wx(u, v), hall.floor + y, hall.wz(u, v), hall.wx(tu, tv), hall.floor + ty, hall.wz(tu, tv), lens); }

    /** The town calls: over the boulevard a lurch, a door, a folder; sheets over the roofs, one of them out to sea; three on a roof who look up. */
    private void call(float dt) {
        boolean next = w.comic.update(dt);
        if (w.comic.open && w.comic.live < 0) { t = 0f; w.tale.cam = null; return; }
        if (w.comic.open && w.comic.live < 2) { before(next, dt); return; }
        // (while its picture is being taken the time stands)
        if (w.comic.open && next) { into = 0f; if (w.comic.live == 2) { t = 0.9f; shown = -1; } else if (t < BURST + 0.2f) t = BURST + 0.2f; }
        int shot = !w.comic.open ? 2 : w.comic.live == 2 ? 0 : 1;
        Copter c = w.copter;
        // it comes up from the sea, along the boulevard
        float mx = -42f, mz = 318f;
        if (shown != shot) {
            w.tale.dark = shown < 0 ? 0.9f : 0.5f;
            if (shot == 0 && w.mood != World.DAY) w.mood(World.DAY);
            if (shown < 0) c.set(mx - 15f, 60f, mz - 50f, 2.8f);
            shown = shot;
        }
        c.sent = true;
        c.most = 21f;
        c.toX = mx + 34f;
        c.toZ = mz + 120f;
        c.toY = 62f;
        if (t - dt < 1.0f && t >= 1.0f) c.gust();
        if (t < FALLS) { c.spot(-1.5f, 1.2f, 0f, thing); System.arraycopy(thing, 0, burst, 0, 3); }
        else if (t < BURST) {
            float s = t - FALLS;
            thing[0] = burst[0] + 6f * s;
            thing[1] = burst[1] + 1.2f * s - 6.5f * s * s;
            thing[2] = burst[2] + 11f * s;
            if (t + dt >= BURST) { System.arraycopy(thing, 0, burst, 0, 3); rustles++; }
        }
        if (shot == 0) {
            float k = t / SHOT;
            look(mx + 4f, 50.5f + 0.6f * k, mz + 2f, c.x + (thing[0] - c.x) * ease((t - FALLS) / 0.7f), c.y + 1f + (thing[1] - c.y - 1f) * ease((t - FALLS) / 0.7f), c.z + (thing[2] - c.z) * ease((t - FALLS) / 0.7f), w.comic.open ? 0.46f : 0.95f);
        } else if (shot == 1) {
            float k = ease((t - SHOT) / 3f);
            look(-27f + 2f * k, 57f - 1f * k, 341f - 3f * k, -50f, 46f - 2f * k, 290f, 1.05f);
        } else {
            float k = ease((t - LOOK + 1.4f) / 12f);
            Racer m = racers[1];
            if (angle != angle) {
                // from where all three are seen, their faces if it can be
                float good = -9f;
                for (int i = 0; i < 24; i++) {
                    float a = 0.2618f * i, x = m.x + 6.6f * M4.sin(a), z = m.z - 6.6f * M4.cos(a), v = 0.5f * M4.cos(a - m.yaw);
                    v += 2f * Solid.open(x, m.y + 2.5f, z, m.x, m.y + 1.6f, m.z, 0.3f);
                    if (v > good) { good = v; angle = a; }
                }
            }
            float a = angle + 0.10f * k, far = 6.6f + 0.5f * k;
            look(m.x + far * M4.sin(a), m.y + 2.5f, m.z - far * M4.cos(a), m.x, m.y + 1.4f, m.z, 0.95f);
        }
    }

    /** Where a sheet is now, how it is turned, into m; false, it is not to be seen. */
    boolean sheet(int i, float[] m) {
        float x = at[i][0], y = at[i][1] + 0.05f, z = at[i][2], a = i * 1.9f, pitch = 0f, roll = 0f, big = 1.25f;
        if (i == MANY && phase != CALL && (!done || found && taken[i] > 1.2f)) return false;
        if (phase == NONE && i != MANY) return false;
        if (phase == CALL) {
            float s = t - BURST - 0.02f * i;
            if (s < 0f) return false;
            float k = Math.min(1f, s / (3.2f + 0.16f * i)), e = 1f - (1f - k) * (1f - k), f = 1f - k;
            float tx = x, ty = y, tz = z;
            if (i == MANY) { tx = burst[0] + 30f; ty = 70f; tz = burst[2] - 190f; e = Math.min(1f, s / 9f); f = 1f; }
            x = burst[0] + (tx - burst[0]) * e + 1.6f * f * M4.sin(s * 2.3f + i * 2f);
            z = burst[2] + (tz - burst[2]) * e + 1.6f * f * M4.sin(s * 1.9f + i);
            y = burst[1] + (ty - burst[1]) * (i == MANY ? e : k * k * (2f - k)) + 0.9f * f * M4.sin(s * 3.1f + i * 1.3f);
            a += s * 1.7f * f;
            pitch = f * 1.1f * M4.sin(s * 3.7f + i);
            roll = f * 1.2f * M4.sin(s * 2.9f + i * 2f);
            // in a small picture they are drawn large
            big = (1.25f + 1.5f * f) * (w.comic.open ? 2.4f : 1f);
        } else if (has[i] > 0) {
            // up, round, and into the hand
            float s = taken[i] / 0.7f;
            if (s > 1f) return false;
            float who = has[i] == 1 ? 1f : 0f;
            x += who * (w.x - x) * ease(s);
            z += who * (w.z - z) * ease(s);
            y += 2.4f * ease(s * 1.4f) - 0.8f * ease(s * 2f - 1f);
            a += s * 7f;
            pitch = 0.9f * M4.sin(s * 3.14f);
            big = 1.25f * (1f - 0.7f * ease(s * 1.6f - 0.6f));
        } else {
            // held by one corner under a tile, it lifts and falls in the wind
            float g = 0.5f + 0.5f * M4.sin(w.time * 1.3f + i * 2.1f), f = g * (0.6f + 0.4f * M4.sin(w.time * 9f + i));
            pitch = 0.10f + 0.42f * f;
            y += 0.18f * f;
            roll = 0.12f * M4.sin(w.time * 7f + i * 3f) * g;
        }
        M4.place(m, x, y, z, a, pitch, roll);
        for (int k = 0; k < 11; k++) m[k] *= big;
        return true;
    }

    /** How long the one from the town hall is seen and heard; when it says it. */
    private static final float SAID = 6.6f, SAYS = 2.3f;

    private static final float[][] WAITS = {{12.0f, 7.4f}, {17.9f, 7.7f}, {19.6f, 6.6f}};

    /** At the counter: the folder goes over it, and she who keeps the papers has counted them before one has let go. */
    private void counted(float dt) {
        if (w.crowd == null) { t = SAID; return; }
        Folk f = w.crowd.clerk.f;
        if (side != side) {
            side = 1f;
            w.put(hall.wx(Council.STAND_U, 7.95f), hall.wz(Council.STAND_U, 7.95f), hall.yaw - 1.5708f - 0.35f);
            w.y = hall.floor + 0.02f;
            w.feet.place();
            w.crowd.clerk(hall.wx(Council.CLERK_U, Council.CLERK_V), hall.wz(Council.CLERK_U, Council.CLERK_V), hall.floor, hall.yaw + 1.5708f);
        }
        if (t - dt < 1.2f && t >= 1.2f || t - dt < 1.75f && t >= 1.75f || t - dt < 2.1f && t >= 2.1f) rustles++;
        f.live(dt, w.x, w.z);
        f.slack = false;
        if (t > SAYS && t < SAID - 0.5f) w.tale.says("counted", f.x, f.y + 1.9f, f.z, Math.min(1f, Math.min((t - SAYS) * 5f, (SAID - 0.5f - t) * 4f)));
        float k = ease(t / SAID);
        within(6.0f - 0.25f * k, 2.05f, 5.35f + 0.15f * k, 2.35f, 1.33f, 7.25f, 0.66f);
        if (t + dt >= SAID) { side = Float.NaN; w.tale.dark = 0.5f; }
    }

    /** Where the folder is then: from the giant's hands to the counter; false, it is not to be seen. */
    boolean given(float[] m) {
        if (phase != DONE || t > SAID) return false;
        float k = ease((t - 0.35f) / 0.8f), u = 3.98f + (3.02f - 3.98f) * k, y = 1.22f + (Council.DESK_HIGH + 0.05f - 1.22f) * k + 0.16f * k * (1f - k) * 4f;
        M4.place(m, hall.wx(u, Council.CLERK_V), hall.floor + y, hall.wz(u, Council.CLERK_V), hall.yaw + 1.5708f, -1.5708f * (0.35f + 0.65f * k), 0f);
        return true;
    }

    /** In the hall again: Freedie, the three, the stair, the light of the boulevard; the helicopter going off somewhere over it. */
    private void over() {
        w.copter.sent = true;
        w.copter.most = 17f;
        w.copter.toX = hall.wx(hall.wide * 0.5f - 40f, 90f);
        w.copter.toZ = hall.wz(hall.wide * 0.5f - 40f, 90f);
        w.copter.toY = 74f;
        if (side != side) {
            side = 1f;
            w.put(hall.wx(Council.DOOR, 6.9f), hall.wz(Council.DOOR, 6.9f), hall.yaw + 3.14159f - 0.3f);
            w.y = hall.floor + 0.02f;
            w.feet.place();
        }
        float k = ease(t / 12f);
        within(19.4f - 0.8f * k, 6.9f, 15.0f - 0.2f * k, 14.6f, 2.9f, 5.6f, 1.05f);
    }

    // ---- what is seen of it ----

    /** A sheet of drawing paper, a little curled, a street and a tower on it in blue. */
    static Mesh paper() {
        Mesh o = new Mesh();
        final float w = 0.42f, h = 0.30f;
        for (int s = 0; s < 2; s++) {
            final int side = s;
            o.of(Mesh.PLASTER, s == 0 ? 0xFBF3DD : 0xE9DFC4, 0.85f, Mesh.DULL);
            o.skin(new Mesh.Surf() {
                public void at(float u, float v, float[] p) {
                    float a = side == 0 ? u : 1f - u;
                    p[0] = (a * 2f - 1f) * w;
                    p[2] = (1f - v * 2f) * h;
                    p[1] = 0.10f * (a * 2f - 1f) * (a * 2f - 1f) * (a * 2f - 1f) + (side == 0 ? 0.002f : -0.002f);
                }
            }, 8, 2, w * 2f, h * 2f);
        }
        o.of(Mesh.PLASTER, 0x3C6E96, 0.8f, Mesh.PAINT);
        float[][] l = {{-0.34f, 0.20f, 0.34f, 0.20f}, {-0.30f, 0.20f, -0.30f, -0.04f}, {-0.30f, -0.04f, -0.12f, -0.04f}, {-0.12f, -0.04f, -0.12f, 0.20f}, {-0.05f, 0.20f, -0.02f, -0.20f}, {0.07f, 0.20f, 0.04f, -0.20f}, {-0.04f, -0.20f, 0.06f, -0.20f}, {0.14f, 0.20f, 0.14f, 0.04f}, {0.14f, 0.04f, 0.32f, 0.04f}, {0.32f, 0.04f, 0.32f, 0.20f}, {-0.34f, 0.24f, 0.10f, 0.24f}};
        for (float[] a : l) {
            float dx = a[2] - a[0], dz = a[3] - a[1], n = (float) Math.sqrt(dx * dx + dz * dz), px = -dz / n * 0.007f, pz = dx / n * 0.007f;
            float ya = 0.10f * cube(a[0] / w) + 0.006f, yb = 0.10f * cube(a[2] / w) + 0.006f;
            o.quad(a[0] + px, ya, a[1] + pz, a[2] + px, yb, a[3] + pz, a[2] - px, yb, a[3] - pz, a[0] - px, ya, a[1] - pz);
        }
        // in its corner an old seal: a gate with three towers, the sun in it
        o.of(Mesh.PLASTER, 0xA8503C, 0.8f, Mesh.PAINT);
        float[][] g = {{0.19f, -0.24f, 0.22f, -0.12f}, {0.29f, -0.24f, 0.32f, -0.12f}, {0.19f, -0.12f, 0.32f, -0.09f}, {0.19f, -0.09f, 0.215f, -0.07f}, {0.24f, -0.09f, 0.27f, -0.06f}, {0.295f, -0.09f, 0.32f, -0.07f}, {0.235f, -0.20f, 0.275f, -0.16f}, {0.17f, -0.26f, 0.34f, -0.25f}};
        for (float[] a : g) {
            float ya = 0.10f * cube(a[0] / w) + 0.007f, yb = 0.10f * cube(a[2] / w) + 0.007f;
            o.quad(a[0], ya, -a[1], a[2], yb, -a[1], a[2], yb, -a[3], a[0], ya, -a[3]);
        }
        return o.trim();
    }

    private static float cube(float a) { return a * a * a; }

    /** The folder itself, standing: red boards, paper between them, a string. */
    static Mesh boards() {
        Mesh o = new Mesh();
        o.of(Mesh.PLASTER, 0xA8322A, 0.7f, Mesh.DULL);
        o.box(-0.30f, 0f, -0.045f, 0.30f, 0.44f, -0.030f);
        o.box(-0.30f, 0f, 0.030f, 0.30f, 0.44f, 0.045f);
        o.box(-0.31f, 0f, -0.045f, -0.295f, 0.44f, 0.045f);
        o.of(Mesh.PLASTER, 0xF4EAD0, 0.9f, Mesh.DULL);
        o.box(-0.29f, 0.012f, -0.028f, 0.285f, 0.425f, 0.028f);
        o.of(Mesh.PLASTER, 0xE9D9A8, 0.8f, Mesh.DULL);
        o.box(-0.315f, 0.20f, -0.050f, 0.31f, 0.215f, 0.050f);
        o.box(0.06f, -0.004f, -0.050f, 0.075f, 0.445f, 0.050f);
        Emblem.put(o, -0.11f, 0.33f, -0.0465f, 0.15f);
        return o.trim();
    }
}
