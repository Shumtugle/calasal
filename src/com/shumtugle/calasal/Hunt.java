package com.shumtugle.calasal;

/**
 * The first real job. Five brums with a fault in the board on the brow run through the town, too
 * hot to stop. One goes after them, on foot or in the bed of any pickup, and the mallet does the
 * rest: thrown at the touch of its sign, or brought down on one close enough. No clock runs; how
 * it stands with each is seen on it. None is lost: one that burns out is up again.
 */
final class Hunt {
    static final int NONE = 0, CALL = 1, ON = 2, LAST = 3, DONE = 4;
    static final int MANY = 5;
    private static final float REACH = 20f, CLOSE = 4.5f, AHEAD = 0.6f, LOOK = 6.6f, WAIT = 14f;
    /** Whose clay, how fast; where each is found, so far on through the town: x, z. */
    static final int[] CLAY = {Brum.OCHRE, Brum.PLUM, Brum.SAND, Brum.SLATE, Brum.ROSE};
    private static final float[] PACE = {8.1f, 8.5f, 8.8f, 9.0f, 9.3f};
    private static final float[][] WHERE = {{-372f, 212f}, {-215f, 151f}, {-92f, 156f}, {-10f, 58f}, {-110f, 0f}};
    private final World w;
    int phase = NONE;
    float t;
    /** Done once: from then on the first thing stands on the shelf. */
    boolean done;
    Runaway[] all;
    private boolean paid;
    private float idle, rang;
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
    boolean held() { return phase == CALL || phase == DONE; }

    int caught() {
        int n = 0;
        for (int i = 0; all != null && i < MANY; i++) if (all[i].caught()) n++;
        return n;
    }

    void begin() {
        if (all == null) return;
        w.release();
        for (int i = 0; i < MANY; i++) {
            // none of them right where one stands
            float x = WHERE[i][0], z = WHERE[i][1], dx = x - w.x, dz = z - w.z;
            if (dx * dx + dz * dz < 30f * 30f) { x += dx < 0f ? -40f : 40f; }
            all[i].start(x, z, w.x, w.z);
        }
        phase = CALL;
        t = 0f;
        shown = -1;
        rang = 0f;
        paid = false;
        flying = false;
        w.tale.written = 0f;
    }

    void end() {
        phase = NONE;
        flying = false;
        idle = -60f;
        w.tale.cam = null;
        w.eye.cut();
        w.tale.homing = done;
        for (int i = 0; all != null && i < MANY; i++) if (all[i].state == Runaway.RUNS || all[i].state >= Runaway.FALLS) { all[i].state = Runaway.AWAY; }
    }

    /** Past all that is left of it. */
    void skip() {
        done = true;
        end();
        for (int i = 0; all != null && i < MANY; i++) all[i].state = Runaway.AWAY;
    }

    void touch() {
        if (t < 0.45f) return;
        if (phase == CALL && t < LOOK) { t = LOOK; return; }
        if (phase == DONE && t < 2.6f) { t = 2.6f; return; }
        if (w.tale.written < 1f) { w.tale.written = 1f; return; }
        if (phase == CALL) { phase = ON; t = 0f; w.tale.cam = null; w.eye.cut(); w.tale.dark = 0.5f; }
        else end();
    }

    String card() { return phase == CALL && t > LOOK ? "hunt" : phase == DONE && t > 2.6f ? "caught" : null; }

    String hint() {
        if (phase != ON) return null;
        int burnt = 0;
        for (int i = 0; i < MANY; i++) {
            burnt += all[i].burns;
            if (all[i].state == Runaway.LIES && near(all[i]) < 40f) return "hint.burnt";
        }
        if (target() != null && caught() == 0) return "hint.mallet";
        if (t < 8f) return "hint.hunt";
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
        if (phase == NONE && !done && walk && w.house.slept && w.tale.free()) {
            // the first call comes by itself, once one has had a look about
            if (!(w.cars != null && w.cars.fare.on())) idle += dt * (w.house.in() || w.house.sits ? 1f : 2f);
            if (idle > WAIT) { idle = 0f; begin(); }
        }
        boolean some = false;
        for (int i = 0; i < MANY; i++) {
            Runaway a = all[i];
            if (a.state == Runaway.AWAY) continue;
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
            call();
            if (t > LOOK) w.tale.written = Math.min(1f, w.tale.written + dt / 5f);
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

    /** The town calls: one of them goes by, close; another, seen from over the street. */
    private void call() {
        int shot = t < 3.4f ? 0 : 1;
        if (shown != shot) {
            shown = shot;
            last = all[order(shot)];
            Runaway a = last;
            float s = M4.sin(a.yaw), c = M4.cos(a.yaw), on = shot == 0 ? 20f : 25f, side = shot == 0 ? -3.2f : 2.4f, y = shot == 0 ? 1.0f : 4.2f;
            for (int k = 0; k < 6; k++) {
                shotX = a.x + s * on - c * side;
                shotZ = a.z - c * on - s * side;
                shotY = Land.drive(shotX, shotZ) + y;
                if (!Solid.inside(shotX, shotZ, shotY - 0.3f, shotY + 0.3f) && Solid.open(shotX, shotY, shotZ, a.x, a.y + 1.6f, a.z, 0.3f) > 0.95f) break;
                on -= 2.2f;
                if (k == 2) side = -side;
            }
            w.tale.dark = 0.4f;
        }
        look(shotX, shotY, shotZ, last.x, last.y + 1.5f, last.z, shot == 0 ? 0.80f : 0.50f);
    }

    /** The nearest, or the one after it. */
    private int order(int n) {
        int first = 0, second = -1;
        for (int i = 1; i < MANY; i++) if (near(all[i]) < near(all[first])) first = i;
        for (int i = 0; i < MANY; i++) if (i != first && (second < 0 || near(all[i]) < near(all[second]))) second = i;
        return n == 0 ? first : second;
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
