package com.shumtugle.calasal;

/**
 * The first real job. Five brums with a fault in the board on the brow, too hot to stop. The town
 * calls in the morning: a living picture, what is to be done, and, for who asks, the whole story.
 * Then to the workshop in the upper town, in the pickup that waits at the door or on foot; from
 * there the last of them breaks out, and the run begins. One goes after them, on foot or in the bed of any pickup, and the mallet does the
 * rest: thrown at the touch of its sign, or brought down on one close enough. No clock runs; how
 * it stands with each is seen on it. None is lost: one that burns out is up again.
 */
final class Hunt {
    static final int NONE = 0, CALL = 1, ON = 2, LAST = 3, DONE = 4, ERRAND = 5, TRIP = 6, BREAKS = 7;
    static final int MANY = 5;
    private static final float REACH = 20f, CLOSE = 4.5f, AHEAD = 0.6f, WAIT = 14f, ENTERS = 1.8f, LOOSE = 6.6f;
    /** Whose clay, how fast; where each is found, so far on through the town: x, z. */
    static final int[] CLAY = {Brum.PLUM, Brum.ROSE, Brum.MAUVE, Brum.SLATE, Brum.OCHRE};
    private static final float[] PACE = {8.1f, 8.5f, 8.8f, 9.0f, 9.3f};
    private static final float[][] WHERE = {{150f, 380f}, {60f, 333f}, {-60f, 214f}, {-300f, 340f}, null};
    /** The one of them still in the workshop when one comes there. */
    private static final int STAYS = 4;
    private final World w;
    int phase = NONE;
    float t;
    /** Done once: from then on the first thing stands on the shelf. */
    boolean done;
    Runaway[] all;
    private boolean paid;
    private float idle, rang;
    // the page of the call: how long each panel lives; what is heard in it: where, how it leans, when, how large, in a burst or not, its colour
    private static final float[] LONG = {3.6f, 3.9f, 2.8f, 2.8f};
    private static final float[][] SOUNDS = {{0.745f, 0.76f, 0.10f, 0.45f, 1.12f, 1f, 0.95f, 0.72f, 0.16f}, {0.56f, 0.83f, -0.10f, 1.5f, 1.05f, 0f, 0.98f, 0.62f, 0.24f}, {0.50f, 0.88f, 0.09f, 0.5f, 0.86f, 0f, 0.93f, 0.30f, 0.20f}, null};
    private final float[] film = new float[5];
    private float shotX, shotY, shotZ;
    private int shown = -1;

    Hunt(World w) { this.w = w; }

    /** The brums that run, once the place is built. */
    void bring(Brum[] b, Streets s) {
        all = new Runaway[MANY];
        for (int i = 0; i < MANY; i++) all[i] = new Runaway(w, s, b[i], PACE[i], i + 3);
    }

    boolean on() { return phase != NONE; }

    /** Whether it is filmed or read just now, not played. */
    boolean held() { return phase == CALL || phase == DONE || phase == TRIP || phase == BREAKS; }

    /** Which page of the call is up: the picture with its two lines, the task, the story behind it. */
    int page;

    int caught() {
        int n = 0;
        for (int i = 0; all != null && i < MANY; i++) if (all[i].caught()) n++;
        return n;
    }

    void begin() {
        if (all == null) return;
        w.release();
        w.tale.homing = false;
        home();
        if (duty() != null) duty().fetch();
        page = 0;
        phase = CALL;
        t = 0f;
        shown = -1;
        rang = 0f;
        paid = false;
        flying = false;
        w.tale.written = 0f;
        w.comic.begin("hunt", LONG, SOUNDS);
        w.folder.rustles++;
    }

    /** All five in their places in the workshop. */
    private void home() {
        Lot a = Quarter.workshop;
        for (int i = 0; i < MANY; i++) {
            float u = Civic.BAYS[i], v = 17.3f;
            all[i].stand(a.wx(u, v), a.floor + 0.02f, a.wz(u, v), a.yaw);
        }
    }

    private Duty duty() { return w.cars == null ? null : w.cars.duty; }

    /** The call is over: four of them are out in the town, the fifth still stands there; and someone is to go. */
    private void errand() {
        home();
        for (int i = 0; i < MANY; i++) if (i != STAYS) all[i].state = Runaway.AWAY;
        all[STAYS].lit = 0.8f;
        if (w.mood != hour(false)) w.mood(hour(false));
        phase = ERRAND;
        t = 0f;
        w.tale.cam = null;
        w.eye.cut();
        w.tale.dark = 0.5f;
        if (duty() != null && duty().state == Duty.WAITS) w.cars.horns++;
        horned = 0f;
    }

    private float horned;

    /** When it happens: the first time all on one evening; told again, by night and in the morning. */
    private int hour(boolean before) { return !w.house.slept ? World.EVENING : before ? World.NIGHT : World.MORNING; }

    /** There: the last of them breaks out. */
    private void breaks() {
        if (duty() != null) { if (duty().aboard) { duty().arrive(); duty().off(); } else duty().dismiss(); }
        phase = BREAKS;
        t = 0f;
        gone = 0;
        w.release();
        w.tale.dark = 0.6f;
        w.log.say("at the workshop: the last one breaks out");
    }

    // how far the one that is filmed has come on its way out
    private int gone;

    /** After them. */
    private void after(boolean cut) {
        for (int i = 0; i < MANY; i++) if (i != STAYS) {
            // none of them right where one stands
            float x = WHERE[i][0], z = WHERE[i][1], dx = x - w.x, dz = z - w.z;
            if (dx * dx + dz * dz < 30f * 30f) { x += dx < 0f ? -40f : 40f; }
            all[i].start(x, z, w.x, w.z);
        }
        Runaway a = all[STAYS];
        // wherever the film was broken off, it is out on the street
        if (cut) while (gone < 3) spot(a, gone++);
        a.lit = 1f;
        a.loose(w.x, w.z);
        phase = ON;
        t = 0f;
        w.tale.cam = null;
        w.eye.cut();
        w.tale.dark = 0.4f;
        w.yaw = (float) Math.atan2(a.x - w.x, -(a.z - w.z));
        w.eye.cut();
    }

    /** Set down at once at the next spot of the way out. */
    private void spot(Runaway a, int k) {
        way(STAYS, k);
        a.x = toX;
        a.z = toZ;
        a.y = Solid.floor(toX, toZ, Quarter.workshop.floor + 0.6f);
    }

    private float toX, toZ;
    private final float[] spot = new float[4];

    /** The way out of the workshop for each: through its gate, over the forecourt, off along the street. */
    private void way(int i, int k) {
        Lot a = Quarter.workshop;
        float g = Civic.GATES[i == 0 ? 0 : i < 3 ? 1 : 2], u = k == 0 ? g : i % 2 == 0 ? g + 9f : g - 9f, v = k == 0 ? -0.5f : -9f;
        if (i == STAYS && k == 1) { u = g + 3f; v = -10f; }
        if (i == STAYS && k > 1) { Ways.at(Ways.GATES, a.along - 40f, spot); toX = spot[0]; toZ = spot[1]; return; }
        toX = a.wx(u, v);
        toZ = a.wz(u, v);
    }

    void end() {
        boolean last = phase == DONE;
        if (duty() != null) duty().dismiss();
        w.comic.shut();
        phase = NONE;
        flying = false;
        idle = -60f;
        w.tale.cam = null;
        w.eye.cut();
        w.tale.homing = done;
        if (last && duty() != null) duty().attend();
        for (int i = 0; all != null && i < MANY; i++) if (all[i].state == Runaway.RUNS || all[i].state >= Runaway.FALLS || all[i].state == Runaway.STANDS) { all[i].state = Runaway.AWAY; }
    }

    /** Past all that is left of it. */
    void skip() {
        if (duty() != null && duty().aboard) { duty().arrive(); duty().off(); }
        done = true;
        end();
        for (int i = 0; all != null && i < MANY; i++) all[i].state = Runaway.AWAY;
    }

    void touch() {
        if (t < 0.45f) return;
        if (phase == TRIP) { if (t > 0.6f) breaks(); return; }
        if (phase == BREAKS) { if (t > 0.6f) after(true); return; }
        if (phase == CALL && page == 0) {
            w.comic.touch();
            return;
        }
        if (phase == DONE && t < 2.6f) { t = 2.6f; return; }
        if (w.tale.written < 1f) { w.tale.written = 1f; return; }
        if (phase == CALL && page == 2) { turn(1); w.tale.written = 1f; }
        else if (phase == CALL) errand();
        else end();
    }

    private void turn(int p) {
        page = p;
        w.tale.written = 0f;
    }

    /** Whether there is more to be told; and that it be told. */
    boolean more() { return phase == CALL && page == 1; }

    void tell() { if (more()) turn(2); }

    String card() { return phase == CALL ? page == 0 ? null : page == 1 ? "hunt" : "story" : phase == DONE && t > 2.6f ? "caught" : null; }

    /** Whether the one on duty waits near enough to be the way there. */
    boolean waits() {
        if (phase != ERRAND || duty() == null || duty().state != Duty.WAITS) return false;
        float dx = duty().car.x - w.x, dz = duty().car.z - w.z;
        return dx * dx + dz * dz < 60f * 60f;
    }

    String hint() {
        if (phase != ON) return null;
        int burnt = 0;
        for (int i = 0; i < MANY; i++) burnt += all[i].burns;
        if (target() != null && caught() == 0) return "hint.mallet";
        return burnt >= 3 && t % 40f < 6f ? "hint.skip" : null;
    }

    /** The nearest to the eye that is on fire; null, none. */
    Runaway blaze() {
        Runaway o = null;
        float best = 80f * 80f;
        for (int i = 0; phase != NONE && all != null && i < MANY; i++) {
            float dx = all[i].x - w.eyeX, dz = all[i].z - w.eyeZ, d = dx * dx + dz * dz;
            if (d < best && all[i].burning() > 0.02f) { best = d; o = all[i]; }
        }
        return o;
    }

    private float near(Runaway a) { return (float) Math.hypot(a.x - w.x, a.z - w.z); }

    /** The nearest that still runs; null, none. */
    Runaway next() {
        Runaway o = null;
        float best = 1e9f;
        for (int i = 0; all != null && i < MANY; i++) if (all[i].state != Runaway.AWAY && !all[i].caught() && near(all[i]) < best) { best = near(all[i]); o = all[i]; }
        return o;
    }

    /** The one run after, near enough to be looked at; null, none. */
    Runaway quarry() {
        if (phase != ON) return null;
        Runaway a = next();
        return a != null && near(a) < 45f && Math.abs(a.y - w.y) < 8f ? a : null;
    }

    /** One the mallet would reach from here; null, none. */
    Runaway target() {
        if (phase != ON || flying) return null;
        Runaway o = null;
        float best = REACH;
        for (int i = 0; i < MANY; i++) {
            Runaway a = all[i];
            float d = near(a);
            if (a.state != Runaway.RUNS || d > best || Math.abs(a.y - w.y) > 6f) continue;
            // not one behind the eye, nor behind a house
            float ex = a.x - w.eyeX, ez = a.z - w.eyeZ;
            if (ex * M4.sin(w.eyeYaw) - ez * M4.cos(w.eyeYaw) < (d < 5f ? 0f : AHEAD * (float) Math.sqrt(ex * ex + ez * ez)) || Solid.open(w.x, w.y + 1.9f, w.z, a.x, a.y + 1.7f, a.z, 0.15f) < 0.9f) continue;
            best = d;
            o = a;
        }
        return o;
    }

    // ---- the mallet ----

    /** It is in the air, out or back; and the arm that threw it. */
    boolean flying;
    float thrown = 9f;
    private boolean back;
    private Runaway after;
    private float mx, my, mz, air, spin, farX, farY, farZ;
    int throwsN;
    int clangs;

    void toss() {
        if (phase != ON || flying) return;
        // nobody within reach: straight on, and back
        after = target();
        farX = w.x + M4.sin(w.eyeYaw) * 14f;
        farY = w.y + 1.7f;
        farZ = w.z - M4.cos(w.eyeYaw) * 14f;
        throwsN++;
        w.log.say(after == null ? "throws the mallet at nothing" : "throws the mallet, " + Math.round(near(after)) + " m");
        flying = true;
        back = false;
        air = thrown = 0f;
        spin = 0f;
        mx = w.x + M4.sin(w.yaw) * 0.5f;
        mz = w.z - M4.cos(w.yaw) * 0.5f;
        my = w.y + 2.2f;
    }

    private void fly(float dt) {
        thrown += dt;
        if (!flying) return;
        air += dt;
        spin += dt * 21f;
        float hx = w.x - M4.cos(w.yaw) * 0.7f, hy = w.y + 1.5f, hz = w.z - M4.sin(w.yaw) * 0.7f;
        float tx = back ? hx : after == null ? farX : after.x, ty = back ? hy : after == null ? farY : after.y + 2.1f, tz = back ? hz : after == null ? farZ : after.z, dx = tx - mx, dy = ty - my, dz = tz - mz, d = Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), go = (back ? 27f : 31f) * dt;
        if (d < Math.max(0.6f, go)) {
            if (back) { flying = false; thrown = 9f; return; }
            if (after != null && after.state == Runaway.RUNS) hit(after, dx / d, dz / d);
            back = true;
            air = 0f;
            return;
        }
        float nx = mx + dx / d * go, ny = my + dy / d * go, nz = mz + dz / d * go;
        if (!back && (air > 1.4f || after != null && after.state != Runaway.RUNS || Solid.open(mx, my, mz, nx, ny, nz, 0.1f) < 1f)) { back = true; air = 0f; clangs++; w.log.say("the mallet strikes something"); return; }
        mx = nx;
        my = ny;
        mz = nz;
        if (back && air > 2.5f) flying = false;
    }

    private void hit(Runaway a, float dx, float dz) {
        a.strike(dx, dz);
        clangs++;
        w.hearts.add(paid || done ? 0 : 1000, 24);
        if (caught() == MANY) { phase = LAST; t = 0f; last = a; }
    }

    private Runaway last;

    /** Where the mallet is while it flies, over what the brum has it at: its own place in the figure, moved. */
    void mallet(float[] put) {
        if (!flying) return;
        // about the middle of it, as it lies in the figure at rest
        float cx = -1.07f, cy = 1.44f, cz = 0.02f, s = Brum.SIZE, c = M4.cos(spin) * s, q = M4.sin(spin) * s, a = M4.cos(w.yaw), b = M4.sin(w.yaw);
        // turned over and over across the way it goes
        put[0] = b * c; put[1] = -q; put[2] = -a * c; put[3] = 0f;
        put[4] = b * q; put[5] = c; put[6] = -a * q; put[7] = 0f;
        put[8] = a * s; put[9] = 0f; put[10] = b * s; put[11] = 0f;
        put[12] = mx - (put[0] * cx + put[4] * cy + put[8] * cz);
        put[13] = my - (put[1] * cx + put[5] * cy + put[9] * cz);
        put[14] = mz - (put[2] * cx + put[6] * cy + put[10] * cz);
        put[15] = 1f;
    }

    // ---- going ----

    void update(float dt) {
        if (all == null) return;
        boolean walk = w.tale.step == Prologue.OVER;
        if (phase == NONE && !done && walk && !w.house.slept && w.tale.rode && w.tale.free()) {
            // the first call comes as soon as one is in one's own house
            idle = w.house.in() ? Math.max(0f, idle) + dt : 0f;
            if (idle > ENTERS) { idle = 0f; begin(); }
        } else if (phase == NONE && !done && walk && w.house.slept && !w.folder.on() && !w.glass.on() && w.tale.free()) {
            // put off till another day, it comes once one has had a look about
            if (!(w.cars != null && w.cars.fare.on())) idle += dt * (w.house.in() || w.house.sits ? 1f : 2f);
            if (idle > WAIT) { idle = 0f; begin(); }
        }
        boolean some = false;
        for (int i = 0; i < MANY; i++) {
            Runaway a = all[i];
            if (a.state == Runaway.AWAY) continue;
            if (a.state == Runaway.STANDS && phase == ERRAND) a.acts(dt, a.x, a.z, false);
            if (walk || a.state != Runaway.RUNS) a.update(dt, w.x, w.z);
            float ex = a.x - w.eyeX, ez = a.z - w.eyeZ;
            if (ex * ex + ez * ez < 190f * 190f) a.pose(dt);
            some = true;
        }
        if (phase == NONE && !some) { thrown = 9f; return; }
        t += dt;
        fly(dt);
        if (!walk) return;
        if (phase == CALL) {
            if (rang < 3f && t > 0.2f + 1.3f * rang) { rang++; w.tale.bells++; }
            call(dt);
            if (t > 0.5f) w.tale.written = Math.min(1f, w.tale.written + dt / (page == 0 ? 6.5f : page == 1 ? 4.5f : 9f));
            if (page == 0 && !w.comic.open) turn(1);
        } else if (phase == ERRAND && w.foot) {
            Duty d = duty();
            float dx = Quarter.workshop.mx - w.x, dz = Quarter.workshop.mz - w.z;
            if (d != null && d.state == Duty.WAITS && (horned += dt) > 1.1f && horned < 50f) { w.cars.horns++; horned = 99f; }
            if (d != null && w.tale.free() && !w.cars.fare.on() && d.state == Duty.WAITS && d.boarded(dt)) {
                d.go();
                phase = TRIP;
                t = 0f;
                w.tale.dark = 0.7f;
            } else if (dx * dx + dz * dz < 31f * 31f && w.tale.free() && (w.feet.state == Foot.GROUND || w.cars != null && w.cars.fare.on())) {
                if (w.cars != null && w.cars.fare.on()) { if (!w.cars.fare.wants) w.cars.fare.off(); } else breaks();
            }
        } else if (phase == TRIP) {
            Duty d = duty();
            float[] c = d.trip();
            System.arraycopy(c, 0, film, 0, 5);
            w.tale.cam = film;
            w.tale.lens = d.lens;
            w.hearts.drift(0.45f);
            if (d.state == Duty.DROPS && t > 1f) breaks();
        } else if (phase == BREAKS) {
            out(dt);
        } else if (phase == ON && w.foot) {
            // run down: thrown at by itself
            for (int i = 0; i < MANY; i++) if (all[i].state == Runaway.RUNS && near(all[i]) < CLOSE && Math.abs(all[i].y - w.y) < 2.4f && !flying && target() != null) {
                toss();
                break;
            }
        } else if (phase == LAST && t > 1.5f && !flying) {
            phase = DONE;
            t = 0f;
            w.release();
            w.tale.written = 0f;
            w.hearts.add(done ? 0 : 20000, 60);
            done = paid = true;
            shotX = Float.NaN;
        } else if (phase == DONE) {
            around();
            if (t > 2.6f) w.tale.written = Math.min(1f, w.tale.written + dt / 4f);
        }
    }

    /** From a spot to a place: into the film's camera. */
    private void look(float x, float y, float z, float tx, float ty, float tz, float lens) {
        float dx = tx - x, dz = tz - z;
        film[0] = x;
        film[1] = Math.max(y, Land.drive(x, z) + 0.5f);
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - film[1], Math.sqrt(dx * dx + dz * dz)) - 0.10f * lens;
        w.tale.cam = film;
        w.tale.lens = lens;
    }

    /** In the workshop's own frame: from a spot to a place. */
    private void in(float u, float y, float v, float tu, float ty, float tv, float lens) {
        Lot a = Quarter.workshop;
        float x = a.wx(u, v), z = a.wz(u, v), dx = a.wx(tu, tv) - x, dz = a.wz(tu, tv) - z;
        film[0] = x;
        film[1] = a.floor + y;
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

    // of each that breaks out, how far it has come
    private final int[] runs = new int[MANY];

    /** The town calls, on a page: its clock; the five in the workshop, one after another alight; out they break; and the last of them, alone. */
    private void call(float dt) {
        boolean next = w.comic.update(dt);
        if (w.comic.open && w.comic.live < 0) { w.tale.cam = null; return; }
        int shot = w.comic.open ? w.comic.live : 3;
        if (next || shown != shot) {
            w.tale.dark = 0.5f;
            if (w.mood != hour(shot < 2)) w.mood(hour(shot < 2));
            if (shown < 1) { home(); java.util.Arrays.fill(runs, 0); }
            if (shot == 2) clangs++;
            if (shot == 3) for (int i = 0; i < MANY; i++) all[i].state = i == STAYS ? Runaway.STANDS : Runaway.AWAY;
            shown = shot;
            into = 0f;
        }
        into += dt;
        for (int i = 0; i < MANY; i++) {
            Runaway a = all[i];
            if (a.state != Runaway.STANDS) continue;
            if (shot < 2) a.lit = shot == 0 ? 0f : ease((into - 0.7f - 0.45f * ((i * 3 + 2) % MANY)) / 0.7f); else a.lit = i == STAYS ? 0.8f : 1f;
            boolean go = shot == 2 && i != STAYS && into > 0.1f + 0.22f * i;
            if (go) way(i, runs[i]);
            if (a.acts(dt, toX, toZ, go) && ++runs[i] > 1) { runs[i] = 1; a.state = Runaway.AWAY; }
        }
        if (shot == 0) {
            // up at the town hall's clock, from over the roofs
            Lot h = Quarter.hall;
            float k = ease(into / 4f), u = 23f - 1.5f * k, v = -14f, x = h.wx(u, v), z = h.wz(u, v), rung = t % 1.3f;
            look(x, h.floor + 23f + k, z, h.wx(11.5f, 6f), h.floor + 24.5f, h.wz(11.5f, 6f), 0.80f);
            // the stroke goes through all there is
            film[4] += 0.008f * M4.sin(60f * rung) * (float) Math.exp(-5f * rung);
        } else if (shot == 1) {
            float k = ease(into / 4f);
            in(8.3f + 0.5f * k, 2.0f, 12.9f + 0.7f * k, 10.9f, 2.35f, 17.3f, 0.92f);
        } else if (shot == 2) {
            float k = ease(into / 3.4f);
            in(20.0f - 0.6f * k, 1.0f + 0.2f * k, -7.2f, 16.6f, 2.7f, 1.0f, 0.90f);
        } else {
            float k = ease(into / 12f);
            in(25.8f + 0.5f * k, 1.75f, 10.8f + 2.0f * k, 29.2f, 1.75f, 17.3f, 0.72f);
        }
    }

    // how long this shot is on
    private float into;

    /** The last of them: it stands alone among the empty places; then it sees who has come, and is off, past the eye. */
    private void out(float dt) {
        Runaway a = all[STAYS];
        a.lit = Math.min(1f, a.lit + dt * 0.3f);
        boolean go = t > 2.7f;
        if (go) way(STAYS, gone);
        if (a.acts(dt, toX, toZ, go) && ++gone > 2 || t > LOOSE) { after(false); return; }
        if (t < 3.5f) {
            float k = ease(t / 3.5f);
            in(19.5f + 0.6f * k, 1.7f, 6.4f + 1.6f * k, 28.4f, 1.6f, 17.3f, 0.66f);
        } else {
            // it goes by, and the eye after it
            Lot h = Quarter.workshop;
            look(h.wx(37.5f, -4.0f), h.floor + 1.3f, h.wz(37.5f, -4.0f), a.x, a.y + 1.75f, a.z, 0.85f);
        }
    }

    /** Slowly round the last of them, where it sits. */
    private void around() {
        if (shotX != shotX) {
            // from before it, with the other behind and to a side, and nothing between
            float front = 3.1416f - last.yaw, other = (float) Math.atan2(w.x - last.x, w.z - last.z), best = -99f;
            for (int k = 0; k < 16; k++) {
                float c = 0.3927f * k, x = last.x + 4.6f * M4.sin(c), z = last.z + 4.6f * M4.cos(c);
                float apart = Math.abs((float) Math.IEEEremainder(c - other, 2 * Math.PI));
                float good = 4f * Solid.open(last.x, last.y + 1.2f, last.z, x, last.y + 1.7f, z, 0.35f) + 0.8f * M4.cos(c - front) - 0.7f * Math.abs(apart - 2.3f);
                if (good > best) { best = good; shotX = c; }
            }
        }
        float a = shotX + 0.05f * t;
        look(last.x + 4.6f * M4.sin(a), last.y + 1.75f, last.z + 4.6f * M4.cos(a), last.x, last.y + 0.55f, last.z, 0.85f);
    }
}
