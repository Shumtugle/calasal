package com.shumtugle.calasal;

/**
 * On the ice: Freedie, a mallet, a puck as broad as a plate. Seen from over the ice, a little
 * aslant, the near goal at the bottom. The finger leads the brum from anywhere on the picture: at
 * the first touch it stays where it is, and then does as the finger does. With the black one there,
 * each keeps to a half. There is no board to count on: a puck that is in stays in its goal, and when
 * five lie in one of the two, all go down through the floor and it begins anew.
 * One comes on by the gate in the boards and goes off by it, in the middle of whatever it is.
 *
 * The table of it: x across, as the hall's front has it, z along, away from the doors, the
 * middle of the ice at the origin; so many meters to a unit (S).
 */
final class Rink {
    /** Meters to a unit; the ice's half width and half length, the round of its corners. */
    static final float S = 7f, B = 0.5f, L = 0.85f, RC = 0.09f;
    /** Half a goal's mouth; how large round the brum with its mallet is, and the puck. */
    static final float GOAL = B / 3f, MR = 0.065f, PR = 0.045f;
    /** The gate in the near boards: how far across, half its width. */
    static final float GATE_X = 0.29f, GATE_HALF = 0.108f;
    // what the boards give back, and a mallet held still; the fastest a puck goes; what the ice takes of its way
    private static final float RAIL_E = 0.90f, HIT_E = 0.80f, MAX_V = 2f * L / 0.5f, DRAG = 0.10f, MALLET_V = 4.5f;
    /** No quicker than that does the brum follow the finger. */
    private static final float SWIFT = 6.5f;
    /** How long the eye takes up to its place, and how long after a goal the next puck comes down. */
    private static final float RISE = 1.15f, NEXT = 1.5f, FALL_FROM = 5.2f;
    /** The scratches of the ice: so many to a meter, so many across and along. */
    static final int FINE = 48, WIDE = 352, LONG = 608;

    /** So many in a goal, and that is a game; how long until the pucks go down, until the next one comes. */
    static final int GAME = 5;
    private static final float SINKS = 1.7f, ANEW = 3.4f;

    private final World w;
    final Rival rival;
    /** The pucks that lie in the far goal and in the near one; whether a game was ever played to its end. */
    int mine, theirs;
    boolean played;
    // who taps the ice with the mallet for a goal well made, from when on: bits, 1 Freedie, 2 the other
    private int taps;
    /** On the ice; for how long. */
    boolean on;
    float t;
    // the brum: where, how fast; the finger that has it, and how far from the finger it is
    float mx, mz, mvx, mvz;
    private boolean held;
    private float grabX, grabZ, fingerX, fingerZ;
    /** The puck: where, how fast, how high over the ice, how it is turned; whether it is in play. */
    float px, pz, vx, vz, high, turn;
    private float spin, drop;
    boolean live;
    /** How long since a goal; -1, none. */
    float goal = -1f;
    private float now, railAt = -1f, hitAt = -1f, leaves, still;
    /** How the brum stands: which way, how low, how far a stroke has gone, which foot pushes off. */
    float yaw, low, stroke = 9f, strides, lean, reach;
    /** How far open the gate is. */
    float gate = 1f;
    /** For the ear: how many strokes of wood on the puck there were, of the puck on the boards, how hard the last; pucks come down; goals; how fast things go over the ice. */
    int knocks, bumps, drops, goals;
    float knock, bump, glide, slip;

    Rink(World w) {
        this.w = w;
        rival = new Rival(w, this);
    }

    // ---- where things are in the town ----

    static float x(float a, float b) { return Arena.lot.wx(Arena.ICE_U + a * S, Arena.ICE_V + b * S); }

    static float z(float a, float b) { return Arena.lot.wz(Arena.ICE_U + a * S, Arena.ICE_V + b * S); }

    static float top() { return Arena.lot.floor + Arena.ICE; }

    private static float inX(float x, float z) { return (Arena.inX(x, z) - Arena.ICE_U) / S; }

    private static float inZ(float x, float z) { return (Arena.inZ(x, z) - Arena.ICE_V) / S; }

    /** Which way in the town a way on the table is. */
    static float way(float a, float b) { return Arena.lot.yaw + (float) Math.atan2(a, -b); }

    // ---- the town calls ----

    /** The call to the ice goes on: a page. */
    boolean called;
    /** It was called to once: it is not called to twice. */
    boolean invited;
    private float idle;
    private int shown;
    private float into;
    /** How hot those on the bench are yet; under 0, nobody sits there. */
    private float warm = -1f;
    private static final int BLACK = 3;
    private static final float[] LONG_ONES = {3.6f, 3.0f, 3.2f, 2.8f};
    private static final float[][] SOUNDS = {{0.76f, 0.24f, -0.08f, 0.7f, 1.15f, 0f, 0.98f, 0.62f, 0.24f}, {0.50f, 0.88f, 0.08f, 0.6f, 0.80f, 1f, 0.95f, 0.72f, 0.16f},
            {0.52f, 0.86f, -0.10f, 0.6f, 0.95f, 0f, 0.62f, 0.86f, 0.98f}, {0.76f, 0.30f, 0.07f, 0.7f, 1.15f, 0f, 0.90f, 0.28f, 0.20f}};
    private final float[] film = new float[5];

    /** The five are caught and glow yet: here is ice. On a page, and its last picture is where one is then. */
    void call() {
        if (been || called || Arena.lot == null || w.hunt.all == null || !w.foot) return;
        called = invited = true;
        shown = -1;
        into = asked = 0f;
        nearest = 1e9f;
        w.release();
        w.tale.homing = false;
        if (w.cars != null && w.cars.fare.on()) w.cars.fare.off();
        w.comic.begin("ice", LONG_ONES, SOUNDS);
        w.folder.rustles++;
        w.log.say("called to the ice");
    }

    /** Set down in the hall, on foot. */
    private void stand(float u, float v) {
        w.put(Arena.lot.wx(u, v), Arena.lot.wz(u, v), Arena.lot.yaw + 3.14159f);
        w.y = Arena.lot.floor + 0.02f;
        w.feet.place();
    }

    private void bench() {
        warm = 1f;
        for (int i = 0; i < Hunt.MANY; i++) w.hunt.all[i].rests(Arena.lot.wx(BENCH_U, 11.0f + 1.55f * i), Arena.lot.floor + BENCH_Y, Arena.lot.wz(BENCH_U, 11.0f + 1.55f * i), Arena.lot.yaw + 1.5708f + 0.25f * M4.sin(i * 2.1f));
    }

    static final float BENCH_U = 4.05f, BENCH_Y = 0.30f;

    private void calls(float dt) {
        boolean next = w.comic.update(dt);
        if (!w.comic.open) {
            called = false;
            w.tale.cam = null;
            w.eye.cut();
            w.tale.dark = 0f;
            return;
        }
        if (w.comic.live < 0) { w.tale.cam = null; return; }
        if (next || shown != w.comic.live) {
            shown = w.comic.live;
            into = 0f;
            w.tale.dark = 0.5f;
            if (shown == 0) { stand(17.5f, 2.4f); bench(); }
            if (shown == 1) w.tale.bells++;
            if (shown == 2) { w.hunt.all[BLACK].state = Runaway.AWAY; rival.sets(0.30f, 0.35f); }
            if (shown == 3) { stand(13.0f, 5.2f); rival.sets(0f, 0.55f); }
        }
        float was = into, k = ease((into += dt) / 4f);
        if (shown == 0) look(6.75f, 1.75f, 9.0f + 0.5f * k, 3.9f, 0.95f, 14.2f, 0.78f);
        else if (shown == 1) look(14.2f - 0.8f * k, 1.6f, -10.5f + 0.8f * k, 11f, 4.9f, 0f, 0.92f);
        else if (shown == 2) { look(7.7f, 1.95f, 9.2f, Arena.ICE_U + rival.x * S, 1.25f, Arena.ICE_V + rival.z * S, 0.72f); glide = 0.8f; }
        else {
            look(12.2f - 0.5f * k, 2.0f, 7.0f + 0.5f * k, 11f, 1.35f, 19.8f, 0.72f);
            for (int i = 0; i < 2; i++) if (was < 0.75f + 0.28f * i && into >= 0.75f + 0.28f * i) { rival.stroke = 0f; knock = 0.4f; knocks++; }
        }
    }

    /** Enough of the page: there one is. */
    void skip() {
        if (!called) return;
        w.comic.shut();
        stand(13.0f, 5.2f);
        if (warm < 0f) bench();
        w.hunt.all[BLACK].state = Runaway.AWAY;
        rival.sets(0f, 0.55f);
        called = false;
        w.tale.cam = null;
        w.eye.cut();
    }

    /** In the hall's own frame: from a spot to a place. */
    private void look(float u, float y, float v, float tu, float ty, float tv, float lens) {
        Lot a = Arena.lot;
        float x = a.wx(u, v), z = a.wz(u, v), dx = a.wx(tu, tv) - x, dz = a.wz(tu, tv) - z;
        film[0] = x;
        film[1] = a.floor + y;
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.10f * lens;
        w.tale.cam = film;
        w.tale.lens = lens;
    }

    /** Those on the bench look on and cool, for three minutes or so, sooner with every goal; whoever goes away does not find them again. */
    private void benched(float dt) {
        if (warm < 0f) return;
        boolean gone = w.busy() || !Arena.near(w.x, w.z, 70f);
        if (!called) warm = Math.max(0f, warm - dt / 180f);
        for (int i = 0; i < Hunt.MANY; i++) {
            Runaway a = w.hunt.all[i];
            if (a.state != Runaway.SITS) continue;
            if (gone) a.state = Runaway.AWAY; else a.stays(0.85f * warm);
        }
        if (gone) warm = -1f;
    }

    // ---- on and off ----

    /** Been on it once; how long it has gone on asking in vain, how near one has come meanwhile. */
    boolean been;
    private float asked, nearest = 1e9f;
    private static final float ASKS = 75f;

    /** After the five are caught the ice is the next thing to see. It asks by a sign for a while, longer to one who is on the way, and then lets one be. */
    boolean asks() { return !been && !on && !called && Arena.lot != null && asked < ASKS && w.hunt.done && w.tale.step == Prologue.OVER && w.tale.rode && w.tale.free() && !w.busy() && !w.wheeled(); }

    private void ask(float dt) {
        if (!asks() || w.house.sits) return;
        if (!invited) {
            // the five were caught before anybody spoke of ice
            if (w.feet.state == Foot.GROUND && !Arena.in(w.x, w.y, w.z) && (idle += dt) > 2.5f) call();
            return;
        }
        float dx = Arena.lot.mx - w.x, dz = Arena.lot.mz - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
        if (d < nearest - 4f) { nearest = d; asked = Math.max(0f, asked - 12f); }
        asked += dt;
    }

    /** Along the streets to its doors; in the hall the gate has a sign of its own. */
    boolean toward(float[] o) {
        if (Arena.in(w.x, w.y, w.z)) return false;
        float x = Arena.lot.wx(Arena.DOOR, 1.2f), z = Arena.lot.wz(Arena.DOOR, 1.2f), dx = x - w.x, dz = z - w.z;
        if (dx * dx + dz * dz > 24f * 24f) w.tale.streets(x, Arena.lot.floor + 2.4f, z, o);
        else { o[0] = x; o[1] = Arena.lot.floor + 4.2f; o[2] = z; }
        return true;
    }

    /** Whether the gate is to be offered: close by it, in the hall, with nothing else to do. */
    boolean offered(float[] o) {
        if (Arena.lot == null || on || w.busy() || !Arena.in(w.x, w.y, w.z)) return false;
        sign(o);
        return true;
    }

    /** Where the gate's sign floats: over it from without, before it from over the ice. */
    void sign(float[] o) {
        float b = on ? -L - 0.155f : -L - 0.03f;
        o[0] = x(GATE_X, b);
        o[1] = Arena.lot.floor + (on ? 0.3f : 2.7f);
        o[2] = z(GATE_X, b);
    }

    /** To the gate and through it. */
    void go() {
        float u = Arena.inX(w.x, w.z), v = Arena.inZ(w.x, w.z), g = Arena.ICE_U + GATE_X * S, e = Arena.ICE_V - L * S;
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        if (v > e - 1f) {
            // from beside the ice: along the boards, round their corner
            float side = u < Arena.ICE_U ? Arena.ICE_U - B * S - 1.3f : Arena.ICE_U + B * S + 1.3f;
            l.add(new float[]{side, v});
            l.add(new float[]{side, e - 1.6f});
        }
        l.add(new float[]{g, e - 1.5f});
        l.add(new float[]{g, e + 0.6f});
        float[][] way = new float[l.size()][];
        for (int i = 0; i < way.length; i++) way[i] = new float[]{Arena.lot.wx(l.get(i)[0], l.get(i)[1]), Arena.lot.wz(l.get(i)[0], l.get(i)[1])};
        w.feet.lead(way);
    }

    private boolean stoodOn() {
        if (Arena.lot == null || !w.foot || !w.tale.free() || w.busy() || w.feet.state != Foot.GROUND || w.y > top() + 0.4f || !Arena.near(w.x, w.z, 40f)) return false;
        float a = inX(w.x, w.z), b = inZ(w.x, w.z);
        return Math.abs(a) < B - 0.02f && b > -L + 0.035f && b < L - 0.02f;
    }

    void begin() {
        on = been = true;
        t = 0f;
        mx = Math.max(-B + MR, Math.min(B - MR, inX(w.x, w.z)));
        mz = Math.max(-L + MR, Math.min(L - MR, inZ(w.x, w.z)));
        mvx = mvz = 0f;
        yaw = w.yaw;
        held = false;
        leaves = still = low = lean = 0f;
        stroke = 9f;
        goal = -1f;
        w.feet.sits();
        w.speed = w.vx = w.vz = 0f;
        w.release();
        serve(0.7f);
        from[0] = w.eyeX;
        from[1] = w.eyeY;
        from[2] = w.eyeZ;
        from[3] = w.eyeYaw;
        from[4] = w.eyePitch;
        w.log.say("onto the ice");
    }

    /** Off by the gate, there and then, whatever goes on. */
    void leave() {
        if (!on) return;
        on = false;
        live = false;
        held = false;
        w.x = x(GATE_X, -L - 0.24f);
        w.z = z(GATE_X, -L - 0.24f);
        w.yaw = way(0f, -1f);
        w.speed = 0f;
        w.y = Arena.lot.floor;
        w.release();
        w.feet.place();
        w.eye.cut();
        w.log.say("off the ice after " + Math.round(t) + " s, goals " + goals);
    }

    /** The next puck, let fall from the ribs onto the middle of the ice. */
    private void serve(float wait) {
        px = pz = vx = vz = 0f;
        rival.fresh();
        // not on the brum's own head
        if (mx * mx + mz * mz < 0.03f) pz = mz > 0f ? -0.35f * L : 0.35f * L;
        high = FALL_FROM;
        drop = 0f;
        fallsIn = wait;
        live = false;
        spin = 1.5f;
    }

    private float fallsIn;
    // to whom the next puck slides: whoever had the last one put in
    private float toward = -1f;

    // ---- the finger ----

    private float focal = 1f, midX, midY;
    private final float[] at = new float[2], cam = new float[5], from = new float[5];
    /** Where the eye comes to rest, from the middle of the ice, in meters: back, up; how far beyond that it looks; how much closer than elsewhere. */
    private static final float BACK = 5.3f, UP = 10.85f, ON = 4.65f, CLOSER = 0.80f;

    /** How the picture is made: its size in the finger's own pixels, how open it is upward but for lens(). */
    void lens(float wide, float tall, float open) {
        midX = wide * 0.5f;
        midY = tall * 0.5f;
        focal = midY / (open * closer());
    }

    /** Held upright, all of the ice's breadth fits; on its side, all of its length. */
    private float closer() { return midX > midY ? 1.10f : CLOSER; }

    /** The place on the ice under a finger, as the eye has it once at rest: whatever the eye does, the brum does not. */
    private void under(float sx, float sy, float[] o) {
        float u = (sx - midX) / focal, v = (midY - sy) / focal, l = (float) Math.sqrt(UP * UP + ON * ON), s = UP / l, c = ON / l;
        // it looks in from the doors: the hall's own right hand is its left
        float dy = Math.min(-0.08f, -s + c * v), k = (0.4f - UP) / dy;
        o[0] = -u * k / S;
        o[1] = (-BACK + (c + s * v) * k) / S;
    }

    void press(float sx, float sy) {
        under(sx, sy, at);
        held = true;
        fingerX = at[0];
        fingerZ = at[1];
        grabX = mx - at[0];
        grabZ = mz - at[1];
    }

    void move(float sx, float sy) {
        if (!held) { press(sx, sy); return; }
        under(sx, sy, at);
        fingerX = at[0];
        fingerZ = at[1];
        // a finger gone on past where the brum could follow does not have to come all the way back
        clamp(fingerX + grabX, fingerZ + grabZ, at);
        half(at);
        grabX += (at[0] - fingerX - grabX) * 0.5f;
        grabZ += (at[1] - fingerZ - grabZ) * 0.5f;
    }

    void lift() { held = false; }

    /** Not over the middle, with another one there. */
    private void half(float[] o) {
        if (rival.here()) o[1] = Math.min(o[1], Math.max(-MR, mz - 0.03f));
    }

    /** As a finger would that has it there: for the stand and its robots. */
    void to(float a, float b) {
        held = true;
        grabX = grabZ = 0f;
        fingerX = a;
        fingerZ = b;
    }

    // ---- the play ----

    void update(float dt) {
        if (Arena.lot == null) return;
        benched(dt);
        if (Arena.near(w.x, w.z, 60f)) gate += Math.max(-2.2f * dt, Math.min(2.2f * dt, (on ? leaves > 0f || t < 0.35f ? 0.55f : 0f : 1f) - gate));
        boolean two = rival.here() && Arena.near(w.x, w.z, 60f);
        if (!on) {
            glide = slip = 0f;
            if (two && dt > 0f) {
                rival.mind(dt);
                float ox = rival.x, oz = rival.z;
                step(rival.x + rival.vx * dt, rival.z + rival.vz * dt);
                feet(ox, oz, rival.x, rival.z, rival.yaw, dt);
                rival.stand(dt);
            }
            if (called) { calls(dt); return; }
            ask(dt);
            if (stoodOn()) begin();
            return;
        }
        if (w.feet.state != Foot.SITS) { on = false; return; }
        t += dt;
        now += dt;
        stroke += dt;
        if (dt <= 0f) return;
        if (goal >= 0f) goes(dt);
        if (!live && goal < 0f) fall(dt);
        // where the brum means to be
        float gx = held ? fingerX + grabX : mx, gz = held ? fingerZ + grabZ : mz, dx = gx - mx, dz = gz - mz, far = (float) Math.sqrt(dx * dx + dz * dz), most = SWIFT * dt;
        if (far > most) { dx *= most / far; dz *= most / far; }
        clamp(mx + dx, mz + dz, at);
        half(at);
        float tx = at[0], tz = at[1], ax = (tx - mx) / dt, az = (tz - mz) / dt, ox = rival.x, oz = rival.z;
        far = Math.max((float) Math.hypot(tx - mx, tz - mz), (float) Math.hypot(vx, vz) * dt);
        if (two) { rival.mind(dt); far = Math.max(far, (float) Math.hypot(rival.vx, rival.vz) * dt); }
        // in steps so small that nothing passes through anything
        int n = Math.max(4, Math.min(48, (int) Math.ceil(far / (PR * 0.5f))));
        float h = dt / n, sx = (tx - mx) / n, sz = (tz - mz) / n, k = (float) Math.hypot(ax, az), cap = k > MALLET_V ? MALLET_V / k : 1f, wasX = mx, wasZ = mz, wasPx = px, wasPz = pz;
        for (int i = 0; i < n; i++) {
            mx += sx;
            mz += sz;
            if (two) step(rival.x + rival.vx * h, rival.z + rival.vz * h);
            if (live) slide(h, ax * cap, az * cap, two);
            if (two && mz > -MR && wasZ <= -MR) mz = -MR;
        }
        mvx += ((mx - wasX) / dt - mvx) * Math.min(1f, dt * 22f);
        mvz += ((mz - wasZ) / dt - mvz) * Math.min(1f, dt * 22f);
        stand(dt);
        // what both leave on the ice
        float went = (float) Math.hypot(mx - wasX, mz - wasZ), ran = (float) Math.hypot(px - wasPx, pz - wasPz);
        if (held) led += went;
        feet(wasX, wasZ, mx, mz, yaw, dt);
        float his = 0f;
        if (two) {
            his = (float) Math.hypot(rival.x - ox, rival.z - oz);
            feet(ox, oz, rival.x, rival.z, rival.yaw, dt);
            rival.stand(dt);
        }
        if (live && ran > 1e-4f && ran < 0.5f) scratch(wasPx, wasPz, px, pz, 0.05f);
        glide += (Math.min(1f, Math.max(went, 0.7f * his) / dt / 2.2f) - glide) * Math.min(1f, dt * 14f);
        slip += ((live ? Math.min(1f, (float) Math.hypot(vx, vz) / 1.6f) : 0f) - slip) * Math.min(1f, dt * 14f);
        turn += spin * dt;
        spin *= (float) Math.exp(-0.5f * dt);
        w.x = x(mx, mz);
        w.z = z(mx, mz);
        w.y = top();
        w.yaw = yaw;
        // leant on the gate, with the finger going on through it: off; but not while it digs for the puck there
        boolean digs = live && Math.hypot(px - mx, pz - mz) < 0.26;
        leaves = held && !digs && t > RISE && Math.abs(mx - GATE_X) < 0.09f && mz < -L + MR + 0.012f && gz < mz - 0.008f ? leaves + dt : 0f;
        if (leaves > 0.45f) leave();
    }

    private void step(float a, float b) {
        at[0] = a;
        at[1] = b;
        rival.keep(at);
        rival.x = at[0];
        rival.z = at[1];
    }

    /** What two feet of stone leave on the ice, a little behind where the mallet is. */
    private void feet(float ax, float az, float bx, float bz, float turned, float dt) {
        float went = (float) Math.hypot(bx - ax, bz - az);
        if (went < 1e-4f) return;
        float c = M4.cos(turned - Arena.lot.yaw), d = M4.sin(turned - Arena.lot.yaw), much = 0.10f + 0.12f * Math.min(1f, went / dt / 2f);
        for (int i = -1; i <= 1; i += 2) { float a = i * 0.021f * c - 0.055f * d, b = i * 0.021f * d + 0.055f * c; scratch(ax + a, az + b, bx + a, bz + b, much); }
    }

    /** After a goal: the puck to where it is to lie; a mallet tapped on the ice; after the fifth, all of them down through the floor. */
    private void goes(float dt) {
        float before = goal;
        goal += dt;
        boolean over = Math.max(mine, theirs) >= GAME;
        int end = pz > 0f ? 1 : -1;
        slot((end > 0 ? mine : theirs) - 1, end, lies);
        float k = Math.min(1f, dt * 7f);
        px += (lies[0] - px) * k;
        pz += (lies[1] - pz) * k;
        high += (lies[2] - high) * k;
        for (int i = 0; i < (over ? 3 : 2); i++) {
            float when = 0.50f + 0.24f * i;
            if (taps != 0 && before < when && goal >= when) {
                if ((taps & 1) != 0) stroke = 0f;
                if ((taps & 2) != 0) rival.stroke = 0f;
                knock = 0.22f;
                knocks++;
            }
        }
        if (!over) { if (goal > NEXT) { goal = -1f; serve(0f); } return; }
        if (before < SINKS && goal >= SINKS) { bump = 0.5f; bumps++; }
        if (goal > ANEW) {
            goal = -1f;
            rival.after(mine >= GAME);
            mine = theirs = 0;
            serve(0f);
        }
    }

    private final float[] lies = new float[3];

    /** Where the k-th puck lies in a goal, the far (1) or the near (-1): across, along, how high; three stacks of them. */
    static void slot(int k, int end, float[] o) {
        o[0] = (k % 3 == 0 ? 0f : k % 3 == 1 ? -1f : 1f) * 0.105f + 0.012f * M4.sin(k * 2.3f);
        o[1] = end * (L + PR + 0.032f + 0.006f * M4.sin(k * 4.1f));
        o[2] = (k / 3) * 0.175f;
    }

    /** How far down through the floor the pucks in the goals are. */
    float sunk() { return Math.max(mine, theirs) >= GAME && goal > SINKS ? 0.75f * Math.min(1f, (goal - SINKS) / 0.45f) : 0f; }

    /** Whether the last of a goal's pucks is the one that is still on its way there. */
    boolean loose(int end) { return goal >= 0f && end * pz > 0f; }

    /** A stroke of the mallet as it goes, 0 at both its ends. */
    static float swing(float t) { return t < 0.34f ? M4.sin(3.1416f * Math.min(1f, t / 0.34f)) : 0f; }

    private void fall(float dt) {
        if ((fallsIn -= dt) > 0f) return;
        drop += 16f * dt;
        high -= drop * dt;
        if (high > 0f) return;
        high = 0f;
        if (drop > 1.6f) {
            bump = Math.min(1f, drop / 12f);
            drops++;
            chips(px, pz, 0f, 0f, drop > 6f ? 0.8f : 0.25f);
            if (drop > 6f) star(px, pz);
        }
        drop = drop > 1.6f ? -drop * 0.26f : 0f;
        if (drop == 0f) { live = true; vx = 0.10f; vz = rival.here() ? 0.12f * toward : mz > 0f ? 0.12f : -0.12f; }
    }

    /** Kept on the ice, inside the boards and their round corners. */
    static void clamp(float x, float z, float[] o) {
        x = Math.max(-B + MR, Math.min(B - MR, x));
        z = Math.max(-L + MR, Math.min(L - MR, z));
        float ox = B - RC, oz = L - RC;
        if (Math.abs(x) > ox && Math.abs(z) > oz) {
            float qx = Math.signum(x) * ox, qz = Math.signum(z) * oz, dx = x - qx, dz = z - qz, d = (float) Math.sqrt(dx * dx + dz * dz), r = RC - MR;
            if (d > r) { x = qx + dx / d * r; z = qz + dz / d * r; }
        }
        o[0] = x;
        o[1] = z;
    }

    private void slide(float h, float ax, float az, boolean two) {
        float k = (float) Math.exp(-DRAG * h);
        vx *= k;
        vz *= k;
        px += vx * h;
        pz += vz * h;
        walls();
        if (hit(mx, mz, ax, az)) stroke = 0f;
        if (two && hit(rival.x, rival.z, rival.vx, rival.vz)) rival.stroke = 0f;
        // held between the brum and the boards: the boards hold, the brum gives way
        walls();
        float dx = mx - px, dz = mz - pz, d2 = dx * dx + dz * dz, r = PR + MR;
        if (d2 < r * r && d2 > 1e-12f) {
            float d = (float) Math.sqrt(d2);
            mx = px + dx / d * r;
            mz = pz + dz / d * r;
        }
        dx = rival.x - px;
        dz = rival.z - pz;
        d2 = dx * dx + dz * dz;
        if (two && d2 < r * r && d2 > 1e-12f) {
            float d = (float) Math.sqrt(d2);
            step(px + dx / d * r, pz + dz / d * r);
        }
        float s = (float) Math.sqrt(vx * vx + vz * vz);
        if (s > MAX_V) { vx *= MAX_V / s; vz *= MAX_V / s; }
        if (Math.abs(pz) > L + PR) scored();
    }

    private void scored() {
        live = false;
        goal = 0f;
        goals++;
        if (pz > 0f) mine++; else theirs++;
        toward = pz > 0f ? 1f : -1f;
        if (warm > 0f) warm = Math.max(0f, warm - 0.12f);
        boolean two = rival.here(), over = Math.max(mine, theirs) >= GAME;
        taps = !two ? 0 : over ? 3 : pz > 0f ? 2 : 1;
        w.hearts.add(over && two && !played ? 25000 : 0, over ? 40 : 8);
        if (over && two) played = true;
        // against the net, and there it lies
        pz = Math.signum(pz) * (L + PR + 0.03f);
        for (int i = 0; i < 3; i++) chips(px, pz - Math.signum(pz) * 0.05f, 0f, -Math.signum(pz) * 2f, 1f);
        w.log.say("a goal, " + (pz > 0f ? "far" : "near") + ", " + Math.round(Math.hypot(vx, vz) * S) + " m/s, " + mine + ":" + theirs);
        vx = vz = 0f;
        still = 0f;
    }

    private void walls() {
        float ox = B - RC, oz = L - RC, ax = Math.abs(px), az = Math.abs(pz);
        if (ax > ox && az > oz && az < L + PR) {
            float qx = Math.signum(px) * ox, qz = Math.signum(pz) * oz, dx = px - qx, dz = pz - qz, d = (float) Math.sqrt(dx * dx + dz * dz), r = RC - PR;
            if (d > r) {
                px = qx + dx / d * r;
                pz = qz + dz / d * r;
                back(dx / d, dz / d);
            }
            return;
        }
        if (px > B - PR) { px = B - PR; back(1f, 0f); } else if (px < -B + PR) { px = -B + PR; back(-1f, 0f); }
        if (Math.abs(px) >= GOAL) {
            if (pz > L - PR) { pz = L - PR; back(0f, 1f); } else if (pz < -L + PR) { pz = -L + PR; back(0f, -1f); }
        } else if (az > L) {
            if (px > GOAL - PR) { px = GOAL - PR; if (vx > 0f) vx = -vx * RAIL_E; } else if (px < -GOAL + PR) { px = -GOAL + PR; if (vx < 0f) vx = -vx * RAIL_E; }
        }
        for (int e = -1; e <= 1; e += 2) for (int s = -1; s <= 1; s += 2) {
            // the four posts
            float dx = px - e * GOAL, dz = pz - s * L, d2 = dx * dx + dz * dz;
            if (d2 < PR * PR && d2 > 1e-12f) {
                float d = (float) Math.sqrt(d2);
                px = e * GOAL + dx / d * PR;
                pz = s * L + dz / d * PR;
                back(-dx / d, -dz / d);
            }
        }
    }

    /** Off something whose face looks the other way than (nx, nz). */
    private void back(float nx, float nz) {
        float v = vx * nx + vz * nz;
        if (v <= 0f) return;
        vx -= (1f + RAIL_E) * v * nx;
        vz -= (1f + RAIL_E) * v * nz;
        spin += (vx * nz - vz * nx) * 1.4f;
        if (v > 0.12f && now - railAt > 0.05f) {
            railAt = now;
            bump = Math.min(1f, 0.10f + v * 0.32f);
            bumps++;
            if (v > 0.9f) chips(px + nx * PR, pz + nz * PR, -nx, -nz, Math.min(1f, v * 0.35f));
        }
    }

    /** The mallet meets the puck: the puck out of its way, off it, with the mallet's own way added. Whether it was a stroke to be seen. */
    private boolean hit(float x, float z, float ax, float az) {
        float dx = px - x, dz = pz - z, d2 = dx * dx + dz * dz, r = PR + MR;
        if (d2 >= r * r || d2 < 1e-12f) return false;
        float d = (float) Math.sqrt(d2), nx = dx / d, nz = dz / d, v = (vx - ax) * nx + (vz - az) * nz;
        px = x + nx * r;
        pz = z + nz * r;
        if (v >= 0f) return false;
        vx -= (1f + HIT_E) * v * nx;
        vz -= (1f + HIT_E) * v * nz;
        spin += (ax * nz - az * nx) * 1.8f;
        if (now - hitAt > 0.06f) {
            hitAt = now;
            knock = Math.min(1f, 0.10f - v * 0.24f);
            knocks++;
            if (-v > 1.2f) chips(px, pz, nx, nz, Math.min(1f, -v * 0.25f));
            return -v > 0.5f;
        }
        return false;
    }

    /** How the brum holds itself: toward the puck, the lower the quicker, its weight into the turn. */
    private void stand(float dt) {
        float dx = px - mx, dz = pz - mz, v = (float) Math.sqrt(mvx * mvx + mvz * mvz);
        float want = goal < 0f && (live || high > 0f) ? way(dx, dz) : v > 0.15f ? way(mvx, mvz) : yaw;
        yaw += (float) Math.IEEEremainder(want - yaw, 2 * Math.PI) * Math.min(1f, dt * 9f);
        float ahead = M4.sin(yaw - Arena.lot.yaw) * mvx - M4.cos(yaw - Arena.lot.yaw) * mvz, aside = M4.cos(yaw - Arena.lot.yaw) * mvx + M4.sin(yaw - Arena.lot.yaw) * mvz;
        lean += (Math.max(-1f, Math.min(1f, aside * 0.45f)) - lean) * Math.min(1f, dt * 8f);
        reach += (Math.max(-1f, Math.min(1f, ahead * 0.45f)) - reach) * Math.min(1f, dt * 8f);
        still = v < 0.05f && !held ? still + dt : 0f;
        low += ((still > 3f ? 0.25f : 0.65f + 0.35f * Math.min(1f, v)) - low) * Math.min(1f, dt * 5f);
        strides += dt * (0.5f + 1.5f * Math.min(1f, v * 0.6f)) * Math.min(1f, v * 2.5f);
    }

    // ---- what is left on the ice ----

    /** How it is scratched: 0 smooth. What of it is new since it was last looked at: its rows, from and to. */
    final java.nio.ByteBuffer ice = java.nio.ByteBuffer.allocateDirect(WIDE * LONG);
    int row0 = 0, row1 = LONG - 1;

    private void mark(float qx, float qz, float much) {
        int i = (int) Math.floor(qx), j = (int) Math.floor(qz);
        if (i < 0 || j < 0 || i >= WIDE || j >= LONG) return;
        int o = j * WIDE + i, v = Math.min(235, (ice.get(o) & 255) + (int) (much * 255f));
        ice.put(o, (byte) v);
        if (j < row0) row0 = j;
        if (j > row1) row1 = j;
    }

    /** A thin line from a place to a place, a little broken. */
    private void scratch(float ax, float az, float bx, float bz, float much) {
        float x0 = ax * S * FINE + WIDE * 0.5f, z0 = az * S * FINE + LONG * 0.5f, x1 = bx * S * FINE + WIDE * 0.5f, z1 = bz * S * FINE + LONG * 0.5f, l = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
        int n = Math.max(1, Math.min(200, (int) Math.ceil(l)));
        for (int i = 0; i < n; i++) {
            float k = i / (float) n, x = x0 + (x1 - x0) * k, z = z0 + (z1 - z0) * k, r = Noise.hash((int) x, (int) z, 77);
            if (l / n < 0.2f && r > l) continue;
            if (r > 0.25f) mark(x, z, much * (0.4f + r));
        }
    }

    /** Where a puck came down from the ribs: a small star of cracks. */
    private void star(float x, float z) {
        for (int k = 0; k < 7; k++) {
            float a = 6.2832f * (k + 0.6f * Noise.hash(k, drops, 5)) / 7f, l = 0.02f + 0.05f * Noise.hash(k, drops, 9);
            scratch(x, z, x + l * M4.cos(a), z + l * M4.sin(a), 0.45f);
        }
    }

    private void chips(float a, float b, float ax, float az, float much) {
        float fx = x(a, b), fz = z(a, b), gx = x(a + ax * 0.1f, b + az * 0.1f) - fx, gz = z(a + ax * 0.1f, b + az * 0.1f) - fz;
        w.spray.chips(fx, top() + 0.05f, fz, gx * 3.2f, gz * 3.2f, much);
    }

    // ---- the eye ----

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    /** How open the picture is, to what it is elsewhere. */
    float lens() { return on ? 1f + (closer() - 1f) * ease(t / RISE) : 1f; }

    /** From behind the brum up under the ribs: all of the ice, the near goal at the bottom. Into the world's eye. */
    void film() {
        float k = ease(t / RISE);
        // after a goal a breath closer to it
        float a = goal >= 0f ? ease(goal / 0.35f) * (1f - ease((goal - 0.8f) / 0.7f)) : 0f;
        float ex = Arena.ICE_U + 0.10f * a * px * S, ev = Arena.ICE_V - BACK + 1.0f * a * Math.signum(pz), ey = UP + Arena.ICE - 1.3f * a;
        cam[0] = Arena.lot.wx(ex, ev);
        cam[1] = Arena.lot.floor + ey;
        cam[2] = Arena.lot.wz(ex, ev);
        cam[3] = Arena.lot.yaw + 3.14159f;
        cam[4] = -(float) Math.atan2(ey - Arena.ICE, ON + 0.6f * a * Math.signum(pz));
        // held upright, the picture looks a little higher of itself (see Render)
        if (midX < midY) cam[4] -= 0.10f;
        for (int i = 0; i < 3; i++) cam[i] = from[i] + (cam[i] - from[i]) * k;
        cam[3] = from[3] + (float) Math.IEEEremainder(cam[3] - from[3], 2 * Math.PI) * k;
        cam[4] = from[4] + (cam[4] - from[4]) * k;
        w.eyeX = cam[0];
        w.eyeY = cam[1];
        w.eyeZ = cam[2];
        w.eyeYaw = cam[3];
        w.eyePitch = cam[4];
        w.eyeRoll = 0f;
    }

    /** What a thumb is to do here, said until it has done it. */
    String hint() { return led < 0.6f && t > RISE ? "hint.ice" : null; }

    /** How far the finger has led the brum so far, on all the ice there was. */
    private float led;

    // ---- how it looks ----

    /** The figure on the ice: low on its legs, one pushing off, the mallet before it with its head down. */
    void pose(Brum b, float dt) {
        float s = M4.sin(strides * 6.2832f), v = Math.min(1f, (float) Math.sqrt(mvx * mvx + mvz * mvz)), hit = swing(stroke);
        Poses.skate(b.moves, 0.18f + 0.42f * low + 0.10f * hit + 0.10f * reach, 0.30f + 0.45f * low, s * v, lean, hit, b.q, b.p);
        b.hung(false, dt);
        // the mallet's head is where the puck is met, the brum behind it
        float back = 0.42f;
        b.done(w.x - M4.sin(yaw) * back, w.y, w.z + M4.cos(yaw) * back, yaw, dt);
    }
}
