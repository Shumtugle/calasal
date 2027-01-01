package com.shumtugle.calasal;

/**
 * The fourth job. The boulevard is alight again, and on it the five windows of the concert hall go
 * out one by one. Within, the rows are full and sit in the dark; one goes along them with a light on
 * one's brow to the board with the fuses, puts its wires together and throws the handle. The lamps
 * come on from the stage to the back, where a chair is kept that bears a ton. She at the piano lifts
 * her hands, and it is morning: the hall empty, the sun in at the doors, and the brum wakes in its chair.
 */
final class Recital {
    static final int NONE = 0, CALL = 1, ERRAND = 2, DARK = 3, BOARD = 4, LIGHT = 5, FREE = 6, SEAT = 7;
    /** Her hands; in her lap, up, on the keys. */
    private static final float WAIT = 28f, WAVE = 2.5f, SHOWN = 4.4f, FIRST = 3.4f, FACE = 6.5f, HANDS = 8.7f, SECOND = 11.4f, MORNING = 11.9f, NEARER = 17.2f, WAKES = 19.6f, CARD = 20.4f, FAR = Odeon.WIDE + 2f;
    private static final float[] LONG_ONES = {3.0f, 4.0f, 3.0f, 3.2f};
    private static final float[][] SOUNDS = {null, {0.50f, 0.84f, -0.09f, 0.9f, 0.70f, 1f, 0.95f, 0.72f, 0.16f}, null, {0.74f, 0.24f, 0.07f, 0.6f, 1.15f, 0f, 0.62f, 0.86f, 0.98f}};
    private final World w;
    int phase = NONE, page;
    float t;
    /** Done once. */
    boolean done;
    /** How far from the stage the lamps burn; how bright all of them are; how bright it is where they do not. */
    float reach = FAR, level = 1f;
    private static final float LOW = 0.06f;
    float low = LOW;
    /** A light with a way of its own: the one on the brow, the one over the piano; how bright, where, which way. */
    float beam;
    final float[] from = new float[3], way = new float[3];
    Panel panel;
    /** The handle: how far up, 0 to 1; how long since it was thrown; since the board was come up to. */
    float lever;
    private float thrown, at;
    /** How many times a piece was turned, a lamp clacked on or off, a spark jumped. */
    int clicks, clacks, sparks;
    /** What the board hums with. */
    float hum;
    /** The chair: in it, and in the morning still asleep. */
    boolean sits, sleeps, toChair, toBoard;
    private boolean paid, morning, play;
    private float idle, rang, into, spark, aim;
    private int shown = -1, lampsWere = 99;
    private final float[] film = new float[5], o = new float[4];

    Recital(World w) { this.w = w; }

    boolean on() { return phase != NONE && !play; }

    boolean held() { return phase == CALL || phase == BOARD || phase == LIGHT || phase == SEAT; }

    /** Whether the rows are full. */
    boolean full() { return !play && (phase == CALL && w.comic.live >= 1 || phase >= DARK && phase <= FREE || phase == SEAT && !morning); }

    /** How far she has shut her eyes, before the first of it. */
    float hushed() { return phase != SEAT ? 0f : ease((t - FACE - 0.9f) / 0.55f) * (1f - ease((t - SECOND + 0.9f) / 0.35f)); }

    /** How far her hands are up from the lap, and then down toward the keys. */
    float lift() { return phase != SEAT ? 0f : ease((t - SECOND + 2.6f) / 1.7f); }
    float down() { return phase != SEAT ? 0f : ease((t - SECOND + 0.42f) / 0.42f); }

    private static float ease(float u) { u = Math.max(0f, Math.min(1f, u)); return u * u * (3f - 2f * u); }

    /** Whether nobody has lit the lamps yet: in the mornings they are out, and the doors are enough. */
    boolean early() { return w.mood == World.MORNING && phase == NONE && !play; }

    /** How much of the lamps there is so far from the stage. */
    float shine(float u) { return early() ? 0.22f : level * (low + (1f - low) * ease((reach - u + 1.6f) / 3.2f)); }

    // ---- begun, ended ----

    void begin() {
        if (Odeon.lot == null) return;
        w.release();
        w.tale.homing = false;
        w.house.rise();
        if (w.cars != null && w.cars.fare.on()) w.cars.fare.off();
        if (w.wheeled()) w.cars.truck.off();
        phase = CALL;
        page = 0;
        t = into = rang = spark = 0f;
        shown = -1;
        reach = FAR;
        level = 1f;
        beam = lever = 0f;
        paid = morning = play = sits = sleeps = toChair = toBoard = false;
        panel = new Panel(System.nanoTime());
        w.comic.begin("hall", LONG_ONES, SOUNDS);
        w.tale.written = 0f;
    }

    /** Past the call and the way there: before the board in the dark, or into the chair with all of it alight. */
    void straight(boolean concert) {
        if (phase != CALL) return;
        w.comic.shut();
        clear();
        if (w.mood != World.NIGHT) w.mood(World.NIGHT);
        reach = concert ? FAR : -FAR;
        t = 0f;
        if (concert) { phase = FREE; paid = true; put(Odeon.CHAIR_FROM, Odeon.MID, 1.5708f); sit(); }
        else { phase = DARK; put(Odeon.BOARD_U, Odeon.AT_BOARD - 0.6f, 0f); }
    }

    private void clear() {
        w.tale.cam = null;
        w.eye.cut();
    }

    void end() {
        w.comic.shut();
        phase = NONE;
        play = sits = sleeps = toChair = toBoard = false;
        reach = FAR;
        low = LOW;
        level = 1f;
        beam = 0f;
        idle = -60f;
        clear();
    }

    /** Past all that is left of it: the lamps burn. */
    void skip() {
        if (phase == NONE) return;
        boolean within = Odeon.in(w.x, w.y, w.z), up = sits;
        if (!play) done = true;
        if (up) rise();
        else if (phase == BOARD && within) w.feet.place();
        end();
    }

    void touch() {
        if (phase == CALL && w.comic.open) { w.comic.touch(); return; }
        if (t < 0.45f) return;
        if (phase == BOARD) return;
        if (phase == LIGHT) { if (t < SHOWN - 0.3f) t = SHOWN - 0.3f; reach = FAR; return; }
        if (phase == SEAT && !morning) { t = Math.max(t, SECOND); return; }
        if (phase == SEAT && t < CARD) { t = CARD; sleeps = false; return; }
        if (w.tale.written < 1f) { w.tale.written = 1f; return; }
        if (phase == CALL) errand();
        else if (phase == SEAT) { rise(); end(); }
    }

    private void errand() {
        phase = ERRAND;
        t = 0f;
        clear();
        w.tale.dark = 0.5f;
        reach = -FAR;
        w.log.say("to the concert hall");
    }

    String card() { return phase == CALL && page == 1 ? "hall" : phase == SEAT && t > CARD ? "awake" : null; }

    // ---- where to ----

    private float far(float u, float v) { return (float) Math.hypot(Odeon.lot.wx(u, v) - w.x, Odeon.lot.wz(u, v) - w.z); }

    private void spot(float u, float y, float v, float[] g) { g[0] = Odeon.lot.wx(u, v); g[1] = Odeon.lot.floor + y; g[2] = Odeon.lot.wz(u, v); }

    int goal(float[] g) {
        if (phase != ERRAND && phase != DARK && phase != FREE) return -1;
        if (!Odeon.in(w.x, w.y, w.z)) {
            Lot a = Odeon.lot;
            float x = a.wx(Odeon.DOOR, 1f), z = a.wz(Odeon.DOOR, 1f);
            if (far(Odeon.DOOR, 1f) > 24f) w.tale.streets(x, a.floor + 2.4f, z, g); else if (far(Odeon.DOOR, 1f) > 9f) spot(Odeon.DOOR, 5.0f, 2.0f, g); else spot(Odeon.DOOR, 3.7f, 6.5f, g);
            return Offer.LYRE;
        }
        if (phase == FREE) { if (far(Odeon.CHAIR_FROM, Odeon.MID) < 9f) return -1; spot(Odeon.CHAIR_U, 3.4f, Odeon.MID, g); return Offer.SOFA; }
        if (far(Odeon.BOARD_U, Odeon.AT_BOARD) < 9f) return -1;
        // along before the first row, not over the heads
        float u = Odeon.inX(w.x, w.z), v = Odeon.inZ(w.x, w.z);
        if (u > Odeon.ROW - 1f && v < 20.5f && v < 8.3f) spot(10.2f, 2.6f, 7.0f, g); else spot(Odeon.BOARD_U, 3.5f, Odeon.END - 0.4f, g);
        return Offer.FUSE;
    }

    /** What is to be done close by, its sign's place into g: the board, the chair, a blow at the board; -1, nothing. */
    int offered(float[] g) {
        if (Odeon.lot == null) return -1;
        if (phase == BOARD) {
            if (thrown > 0f || at < 0.7f) return -1;
            spot(Odeon.BOARD_U - 0.58f, Odeon.LEVER_Y, Odeon.BOARD_V - 0.1f, g);
            return Offer.MALLET;
        }
        if (!w.foot || !Odeon.in(w.x, w.y, w.z)) return -1;
        if (phase == FREE) {
            if (far(Odeon.CHAIR_FROM, Odeon.MID) > 9f) return -1;
            spot(Odeon.CHAIR_U, 3.0f, Odeon.MID, g);
            return Offer.SOFA;
        }
        // (when all is done and there is nothing on, the board is there to be played with)
        if (phase != DARK && (phase != NONE || !done || w.busy()) || far(Odeon.BOARD_U, Odeon.AT_BOARD) > (phase == DARK ? 9f : 4.5f)) return -1;
        spot(Odeon.BOARD_U, 3.3f, Odeon.END - 0.4f, g);
        return Offer.FUSE;
    }

    void take(int what) {
        if (what == Offer.MALLET) { blow(); return; }
        float u = Odeon.inX(w.x, w.z), v = Odeon.inZ(w.x, w.z);
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        if (what == Offer.FUSE) { l.add(new float[]{Odeon.BOARD_U, Odeon.AT_BOARD}); toBoard = true; }
        else {
            // round the rows: by the aisle at the back or by the doors
            if (u < Odeon.ROW - 0.6f) { if (Math.abs(v - Odeon.MID) > 0.8f) l.add(new float[]{10.0f, Odeon.MID}); }
            else if (u < Odeon.CHAIR_FROM - 0.8f && Math.abs(v - Odeon.MID) > 1.3f) {
                float side = v > Odeon.MID ? 21.9f : 6.7f;
                l.add(new float[]{u, side});
                l.add(new float[]{Odeon.CHAIR_FROM, side});
            }
            l.add(new float[]{Odeon.CHAIR_FROM, Odeon.MID});
            toChair = true;
        }
        float[][] q = new float[l.size()][];
        for (int i = 0; i < q.length; i++) q[i] = new float[]{Odeon.lot.wx(l.get(i)[0], l.get(i)[1]), Odeon.lot.wz(l.get(i)[0], l.get(i)[1])};
        w.feet.lead(q);
    }

    // ---- the board ----

    /** Up to it, and its door is open. */
    void open() {
        if (Odeon.lot == null || phase != DARK && phase != NONE) return;
        play = phase == NONE;
        if (play) panel = new Panel(System.nanoTime());
        toBoard = false;
        w.release();
        // a step aside, out of one's own light
        put(Odeon.BOARD_U + 1.75f, Odeon.END - 1.0f, 0f);
        phase = BOARD;
        t = at = thrown = lever = 0f;
        lampsWere = 99;
        if (play) { reach = -FAR; clacks++; w.tale.dark = 0.4f; }
        w.tale.dark = Math.max(w.tale.dark, 0.35f);
        w.log.say(play ? "at the board, for nothing" : "at the board");
    }

    /** Set down in the hall, to look toward the board (turn 0) or so much round from there. */
    private void put(float u, float v, float turn) {
        Lot a = Odeon.lot;
        w.put(a.wx(u, v), a.wz(u, v), a.yaw + 3.14159f + turn);
        w.y = a.floor + 0.02f;
        w.feet.place();
    }

    /** Off it again as it is. */
    private void leave() {
        put(Odeon.BOARD_U, Odeon.AT_BOARD - 0.4f, 0f);
        toBoard = false;
        if (play) { end(); idle = 0f; return; }
        phase = DARK;
        t = 0f;
        clear();
    }

    /** One of its pieces touched. */
    void turn(int i) {
        if (phase != BOARD || thrown > 0f || i < 0 || i >= panel.wires.length || panel.whole) return;
        boolean was = panel.whole;
        panel.turn(i);
        clicks++;
        if (panel.whole && !was) { clacks++; w.log.say("the board whole after " + panel.turns); }
    }

    /** The handle. */
    void pull() {
        if (phase != BOARD || thrown > 0f) return;
        if (!panel.whole) { sparks++; lever = 0.35f; return; }
        thrown = 0.001f;
        clacks++;
    }

    /** With a fist: everything in it falls to where it ought to be. */
    private void blow() {
        if (phase != BOARD || thrown > 0f) return;
        w.log.say("the board struck after " + panel.turns);
        panel.mend();
        w.feet.clangs++;
        sparks++;
        thrown = 0.001f;
    }

    /** A finger on the picture while the board is before the eye: along this way from the eye; whether it was meant for that. */
    boolean press(float px, float py) {
        if (phase != BOARD) return false;
        if (at < 0.3f || thrown > 0f) return true;
        // where that goes through the board's own face
        Lot a = Odeon.lot;
        float[] s = w.sight;
        float h = (px / w.wide * 2f - 1f) * s[9] * s[10], k = (1f - py / w.tall * 2f) * s[9];
        float dx = s[0] * h + s[3] * k - s[6], dy = s[1] * h + s[4] * k - s[7], dz = s[2] * h + s[5] * k - s[8];
        float cu = M4.cos(a.yaw), su = M4.sin(a.yaw), dv = dz * cu - dx * su, v = Odeon.inZ(w.eyeX, w.eyeZ);
        if (dv < 0.01f) return true;
        float q = (Odeon.BOARD_V - v) / dv, u = Odeon.inX(w.eyeX, w.eyeZ) + q * (dx * cu + dz * su), y = w.eyeY - a.floor + q * dy;
        float right = Odeon.BOARD_U - u, up = y - Odeon.BOARD_Y, half = Panel.SIDE * Odeon.CELL * 0.5f;
        if (Math.abs(right) < half && Math.abs(up) < half) turn((int) ((half - up) / Odeon.CELL) * Panel.SIDE + (int) ((right + half) / Odeon.CELL));
        else if (Math.abs(right) < 0.34f && Math.abs(y - Odeon.LEVER_Y - 0.10f) < 0.30f) pull();
        else if (Math.abs(right) > 1.0f || y < 0.4f || y > 3.0f) leave();
        return true;
    }

    /** What a finger does there; what is still wanting. */
    String hint() { return thrown > 0f ? null : panel.whole ? "hint.lever" : panel.nearly() ? "hint.nearly" : panel.turns < 4 ? "hint.wires" : null; }

    // ---- the chair ----

    private void sit() {
        toChair = false;
        sits = true;
        sleeps = false;
        Lot a = Odeon.lot;
        w.release();
        w.x = a.wx(Odeon.CHAIR_U - 0.02f, Odeon.MID);
        w.z = a.wz(Odeon.CHAIR_U - 0.02f, Odeon.MID);
        w.y = a.floor + Odeon.CHAIR_SEAT + 0.05f;
        w.yaw = a.yaw - 1.5708f;
        w.speed = w.vx = w.vz = 0f;
        w.feet.sits();
        phase = SEAT;
        t = 0f;
        shown = -1;
        w.tale.written = 0f;
        w.log.say("in the chair");
    }

    private void rise() {
        if (!sits) return;
        sits = sleeps = false;
        put(Odeon.CHAIR_FROM, Odeon.MID, 1.5708f);
    }

    private float nods = 0f;
    private static final float[] ARM_L = {-0.52f, 0.22f, -0.30f}, ARM_R = {0.52f, 0.22f, -0.30f};

    /** In the chair, a hand on either arm of it; asleep, the chin on the breast. */
    void pose(Brum b, float dt) {
        float want = sleeps ? 1f : 0f;
        nods = dt <= 0f || morning && sleeps && t < MORNING + 0.3f ? want : nods + (want - nods) * Math.min(1f, dt * 2.2f);
        float breath = M4.sin(w.time * (1.3f - 0.4f * nods));
        // up with a start, then a look round
        float round = morning && !sleeps ? 0.55f * M4.sin(Math.min(6.28f, Math.max(0f, t - WAKES - 0.5f) * 2.0f)) : 0.05f * M4.sin(w.time * 0.43f);
        Poses.sit(b.moves, -0.06f + 0.20f * nods + 0.02f * breath, 1.30f, 1.30f, round * (1f - nods), 0.05f - 0.52f * nods, ARM_L, ARM_R, b.q, b.p);
        b.sway = 0.09f * nods;
        b.done(w.x, w.y + 0.10f, w.z, w.yaw, dt);
    }

    /** How loud the rows are; how many of them there are to be heard. */
    float cheer() { return play ? 0f : phase == LIGHT ? 1.1f * ease((t - 1.2f) / 0.8f) : phase == FREE ? Math.max(0f, 1f - t / 2.2f) : 0f; }

    float murmur() { return !full() ? 0f : phase == SEAT ? Math.max(0f, 0.8f - t / 2.2f) : phase == DARK || phase == BOARD ? 0.55f : 0.9f; }

    // ---- going ----

    void update(float dt) {
        if (Odeon.lot == null) return;
        boolean walk = w.tale.step == Prologue.OVER;
        if (phase == NONE) {
            if (walk && !done && w.glass.done && !w.busy() && w.house.slept && !w.tale.homing && w.tale.free()) {
                if (w.bell.flows && !w.rink.on && !(w.cars != null && (w.cars.fare.on() || w.cars.truck.on()))) idle += dt * (w.house.in() || w.house.sits ? 1f : 0.6f);
                if (idle > WAIT) { idle = 0f; begin(); return; }
            }
            hum = 0f;
            if (toBoard) come();
            return;
        }
        t += dt;
        if (!walk) return;
        if (panel != null) panel.update(dt);
        if (phase == CALL) {
            call(dt);
            if (page == 0 && !w.comic.open) { page = 1; t = 0f; w.tale.written = 0f; }
            if (page == 1) w.tale.written = Math.min(1f, w.tale.written + dt / 5f);
        } else if (phase == ERRAND) {
            if (w.foot && Odeon.in(w.x, w.y, w.z) && Odeon.inZ(w.x, w.z) > Odeon.FRONTS + 0.4f) { phase = DARK; t = 0f; w.log.say("in the dark"); }
        } else if (phase == DARK) {
            if (!Odeon.in(w.x, w.y, w.z)) { if (t > 1f) { phase = ERRAND; t = 0f; } }
            else {
                brow(dt);
                spark(dt);
                come();
                if (phase == DARK && w.feet.state == Foot.GROUND && w.tale.free() && !w.down && far(Odeon.BOARD_U, Odeon.AT_BOARD) < 1.1f && w.speed < 0.4f && t > 1.5f) open();
            }
        } else if (phase == BOARD) board(dt);
        else if (phase == LIGHT) light(dt);
        else if (phase == FREE) {
            if (toChair) {
                if (!w.feet.led()) {
                    toChair = false;
                    if (w.feet.state == Foot.GROUND && far(Odeon.CHAIR_FROM, Odeon.MID) < 1.3f) sit();
                }
            }
            // whoever goes out now has done what there was to do
            if (phase == FREE && !Odeon.near(w.x, w.z, 44f)) end();
        } else if (phase == SEAT) seat(dt);
        float want = phase == DARK && Odeon.in(w.x, w.y, w.z) || phase == BOARD ? 1f : phase == SEAT && !morning ? ease((t - 0.8f) / 1.6f) : 0f;
        beam += (want - beam) * Math.min(1f, dt * (want > beam ? 5f : 9f));
        hum = phase == DARK ? 0.35f : phase == BOARD ? 0.5f + 0.1f * panel.burning : 0f;
    }

    private void come() {
        if (!toBoard || w.feet.led()) return;
        toBoard = false;
        if (w.feet.state == Foot.GROUND && far(Odeon.BOARD_U, Odeon.AT_BOARD) < 1.2f && w.tale.free()) open();
    }

    /** The light on the brow goes where the brum looks, a little after it. */
    private void brow(float dt) {
        aim += (float) Math.IEEEremainder(w.yaw - aim, 2 * Math.PI) * Math.min(1f, dt * 8f);
        float s = M4.sin(aim), c = -M4.cos(aim);
        from[0] = w.x + 0.45f * s;
        from[1] = w.y + 2.25f;
        from[2] = w.z + 0.45f * c;
        way[0] = s;
        way[1] = -0.19f + 0.012f * M4.sin(w.time * 7f) * Math.min(1f, w.speed);
        way[2] = c;
    }

    /** Now and then one jumps in the open board: it is seen from across the room. */
    private void spark(float dt) {
        spark -= dt;
        if (spark > 0f) return;
        spark = 1.1f + 2.6f * Noise.hash((int) (w.time * 10f), 3, 19);
        sparks++;
        sparked = 0f;
    }

    /** How long ago. */
    float sparked = 9f;

    private void board(float dt) {
        at += dt;
        sparked += dt;
        Lot a = Odeon.lot;
        boolean tall = w.tall > w.wide;
        float k = ease(at / 0.7f), back = 2.75f - 0.75f * k;
        look(Odeon.BOARD_U, 1.72f, Odeon.BOARD_V - back, Odeon.BOARD_U, 1.72f, Odeon.BOARD_V, tall ? 0.92f : 1.12f);
        spot(Odeon.BOARD_U - 0.35f, 2.9f, Odeon.BOARD_V - 2.2f, from);
        float fx = a.wx(Odeon.BOARD_U, Odeon.BOARD_V) - from[0], fy = a.floor + 1.6f - from[1], fz = a.wz(Odeon.BOARD_U, Odeon.BOARD_V) - from[2], l = (float) Math.sqrt(fx * fx + fy * fy + fz * fz);
        way[0] = fx / l;
        way[1] = fy / l;
        way[2] = fz / l;
        if (thrown > 0f) {
            thrown += dt;
            // the pieces first, if it was a blow that put them right
            lever = ease((thrown - 0.35f) / 0.22f);
            if (thrown - dt < 0.5f && thrown >= 0.5f) { clacks++; w.feet.clangs++; }
            if (thrown > 1.0f) lights();
        } else lever += (0f - lever) * Math.min(1f, dt * 9f);
    }

    /** All at once it is no longer dark. */
    private void lights() {
        phase = LIGHT;
        t = 0f;
        reach = -2f;
        lampsWere = 0;
        w.tale.dark = 0.5f;
        if (play) return;
        w.hearts.add(done || paid ? 0 : 40000, 60);
        done = paid = true;
        w.log.say("the hall alight");
    }

    private void light(float dt) {
        float k = ease(t / SHOWN);
        // from behind the last row: the lamps come on toward whoever looks
        look(30.3f - 0.8f * k, 4.6f - 0.7f * k, Odeon.MID + 1.6f, 6f, 2.3f, Odeon.MID - 0.4f, 1.0f);
        reach = t < 0.35f ? -2f : -2f + (FAR + 2f) * (t - 0.35f) / WAVE;
        int n = 0;
        for (float u : new float[]{4.6f, 13.2f, 19.4f, 25.6f}) if (reach > u) n++;
        if (n > lampsWere) clacks++;
        lampsWere = n;
        if (t < SHOWN) return;
        reach = FAR;
        if (play) { put(Odeon.BOARD_U, Odeon.AT_BOARD - 0.4f, 0f); end(); return; }
        // before the stage, the aisle straight ahead and the chair at its end
        put(10.0f, Odeon.MID, -1.5708f);
        w.tale.dark = 0.45f;
        phase = FREE;
        t = 0f;
        clear();
    }

    private void seat(float dt) {
        int shot = morning ? t < NEARER ? 2 : 3 : t < FIRST ? 0 : t < FACE ? 1 : t < HANDS ? 4 : 5;
        if (shot != shown) { w.tale.dark = shown < 0 ? 0.4f : shot == 2 ? 1f : shot > 3 ? 0.12f : 0.35f; shown = shot; }
        if (!morning) {
            level = 1f - 0.72f * ease((t - 0.6f) / 1.8f);
            spot(Odeon.SPOT[0], Odeon.SPOT[1], Odeon.SPOT[2], from);
            Lot a = Odeon.lot;
            float x = a.wx(Odeon.PIANO_U, 15.4f) - from[0], y = a.floor + 1.5f - from[1], z = a.wz(Odeon.PIANO_U, 15.4f) - from[2], l = (float) Math.sqrt(x * x + y * y + z * z);
            way[0] = x / l;
            way[1] = y / l;
            way[2] = z / l;
            // a narrow one: its length says so
            for (int k = 0; k < 3; k++) way[k] *= 1.55f;
            if (shot == 0) { float k = ease(t / FIRST); look(30.3f - 0.3f * k, 4.0f - 0.15f * k, Odeon.MID + 0.8f - 0.2f * k, 11f, 0.9f, Odeon.MID + 0.1f, 0.90f); }
            // she and the instrument; her face over it, under the lid; her hands
            else if (shot == 1) { float k = (t - FIRST) / (FACE - FIRST); look(8.5f - 0.5f * k, 2.15f, 16.8f - 0.2f * k, 4.1f, 1.95f, 15.85f, 0.54f); }
            else if (shot == 4) { float k = (t - FACE) / (HANDS - FACE); look(5.25f + 0.10f * k, 2.42f, 14.35f + 0.12f * k, 4.12f, 2.28f, 16.10f, 0.27f); }
            else { float k = (t - HANDS) / (SECOND - HANDS); look(5.15f - 0.10f * k, 2.34f - 0.06f * k, 16.28f - 0.06f * k, 4.02f, 1.86f, 15.60f, 0.50f); }
            if (t >= SECOND) w.tale.dark = Math.max(w.tale.dark, ease((t - SECOND) / 0.12f));
            if (t < MORNING) return;
            morning = true;
            sleeps = true;
            level = 1f;
            beam = 0f;
            reach = -FAR;
            low = 0.22f;
            if (w.mood != World.MORNING) w.mood(World.MORNING);
            w.rain = Math.min(w.rain, 0.4f);
            return;
        }
        if (shot == 2) { float k = ease((t - MORNING) / (NEARER - MORNING)); look(9.6f + 1.2f * k, 2.9f - 0.3f * k, 19.6f - 0.6f * k, 25.5f, 1.25f, Odeon.MID - 1.5f, 0.92f); }
        else { float k = ease((t - NEARER) / 6f); look(23.0f + 0.3f * k, 1.85f, Odeon.MID + 2.3f - 0.3f * k, Odeon.CHAIR_U, 1.55f, Odeon.MID - 0.2f, 0.85f); }
        if (sleeps && t > WAKES) { sleeps = false; w.hearts.drift(0.6f); }
        if (t > CARD) w.tale.written = Math.min(1f, w.tale.written + dt / 4f);
    }

    // ---- filmed ----

    private void look(float u, float y, float v, float tu, float ty, float tv, float lens) {
        Lot a = Odeon.lot;
        float x = a.wx(u, v), z = a.wz(u, v), dx = a.wx(tu, tv) - x, dz = a.wz(tu, tv) - z;
        film[0] = x;
        film[1] = a.floor + y;
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.10f * Math.min(1f, lens) * (w.tall > w.wide ? 1f : 0f);
        w.tale.cam = film;
        w.tale.lens = lens;
    }

    /** The town calls: the boulevard with all its lamps; the hall's windows go out; those who sit within; the board. */
    private void call(float dt) {
        boolean next = w.comic.update(dt);
        if (!w.comic.open) { look(Odeon.BOARD_U, 1.8f, Odeon.BOARD_V - 1.55f, Odeon.BOARD_U, 1.8f, Odeon.BOARD_V, w.tall > w.wide ? 0.92f : 1.1f); torched(); return; }
        if (w.comic.live < 0) { w.tale.cam = null; return; }
        if (next || shown != w.comic.live) {
            shown = w.comic.live;
            into = 0f;
            w.tale.dark = 0.5f;
            if (shown == 0) { w.tale.bells++; if (w.mood != World.NIGHT) { w.mood(World.NIGHT); w.rain = Math.max(w.rain, 0.5f); } }
            if (shown == 1) lampsWere = 5;
            if (shown == 2) reach = -FAR;
        }
        into += dt;
        float k = ease(into / 4f);
        if (shown == 0) {
            Ways.at(Ways.BOULEVARD, 205f - 3f * into, o);
            float x = o[0], z = o[1], y = Ways.hill(x, z) + 7.5f;
            Ways.at(Ways.BOULEVARD, 110f, o);
            float dx = o[0] - x, dz = o[1] - z, ty = Ways.hill(o[0], o[1]) + 1f;
            film[0] = x; film[1] = y; film[2] = z;
            film[3] = (float) Math.atan2(dx, -dz);
            film[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.09f;
            w.tale.cam = film;
            w.tale.lens = 0.95f;
        } else if (shown == 1) {
            look(20.5f - 0.6f * k, 2.0f, -14.5f + 0.5f * k, 15.2f, 4.3f, 2f, 1.0f);
            reach = into < 0.8f ? FAR : FAR - (into - 0.8f) / 2.3f * (FAR + 4f);
            int n = 0;
            for (float u : Odeon.DOORS) if (reach > u) n++;
            if (n < lampsWere) { lampsWere = n; clacks++; }
        } else if (shown == 2) {
            // a light goes over them once, as somebody feels for the way
            look(9.3f, 2.4f, 12.6f + 0.4f * k, 16f, 1.15f, 16.8f, 0.80f);
            spot(8.9f, 2.6f, 9.5f, from);
            float a = -0.55f + 1.0f * ease(into / 2.8f), u = M4.cos(a), v = 0.25f + M4.sin(a);
            Lot l = Odeon.lot;
            way[0] = u * M4.cos(l.yaw) - v * M4.sin(l.yaw);
            way[1] = -0.16f;
            way[2] = u * M4.sin(l.yaw) + v * M4.cos(l.yaw);
            beam = 0.8f;
        } else {
            look(Odeon.BOARD_U, 1.8f, Odeon.BOARD_V - 2.3f + 0.75f * k, Odeon.BOARD_U, 1.8f, Odeon.BOARD_V, w.tall > w.wide ? 0.92f : 1.1f);
            torched();
            spark(dt * 2f);
        }
    }

    private void torched() {
        beam = 0.8f;
        sparked += 0.016f;
        Lot l = Odeon.lot;
        spot(Odeon.BOARD_U - 0.5f, 2.7f, Odeon.BOARD_V - 2.4f, from);
        float x = l.wx(Odeon.BOARD_U, Odeon.BOARD_V) - from[0], y = l.floor + 1.7f - from[1], z = l.wz(Odeon.BOARD_U, Odeon.BOARD_V) - from[2], d = (float) Math.sqrt(x * x + y * y + z * z);
        way[0] = x / d;
        way[1] = y / d;
        way[2] = z / d;
    }
}
