package com.shumtugle.calasal;

/**
 * How it begins. The name; then, filmed: a wind on the beach, a ball, a puppy after it, the ball
 * blown into the waves and the puppy in after it. Then the first message, and the job itself: to
 * the machine by the landing, out to the puppy, slowly up to it, and back ashore with it; then up
 * into the town with the puppy at the heels, to the vets' white house, where someone waits for it.
 * All of it may be skipped at any moment; the puppy then goes where the brum goes, until it is home.
 */
final class Prologue {
    static final int TITLE = 0, CHASE = 1, CALL = 2, GO = 3, BACK = 4, ASHORE = 5, WAY = 6, HAND = 7, GIVEN = 8, OVER = 9, CALLED = 10, RIDE = 11, HOME = 12, MORNING = 13, WINDOW = 14;
    /** The town calls: the bell, and the camera looks where the trouble is, so long before the words. */
    static final float LOOK = 4.4f;
    /** The one on duty sounds its horn, and the camera looks there, so long; by the last house, a look back. */
    private static final float HORN = 2.8f, GAZE = 2.1f, LIGHT = 7.5f, OUT = 13f;
    private static final float TITLE_LONG = 2.58f, CHASE_LONG = 12.5f;
    // the ball's way over the sand and into the sea: when, x, z
    private static final float[][] BALL_WAY = {{-2f, 90f, -26f}, {0f, 78f, -27f}, {2.5f, 66.5f, -29f}, {5f, 55f, -32.5f}, {7.5f, 45.5f, -37f}, {9f, 41f, -40.6f}, {10.2f, 38.6f, -44.6f}, {12f, 36.5f, -50f}, {16f, 31.5f, -59f}, {24f, 25f, -76f}};
    private static final float LAG = 1.25f, STOP = 10.1f;
    private static final float STOP_X = 40.4f, STOP_Z = -41.1f;

    final World w;
    Pup pup;
    int step = OVER;
    /** How long in this step; how dark the picture is (1 black); a flash of lightning; how much of a text is written. */
    float t, dark, flash, written;
    /** The film's camera: x, y, z, yaw, pitch; null, the operator's own. */
    float[] cam;
    /** The film's lens: how much of the usual width it takes in. */
    float lens = 1f;
    float ballX, ballY, ballZ, ballTurn, ballYaw;
    boolean carried, ballKept;
    /** What is to be heard now: a yap, a whine, thunder; taken by whoever plays it. */
    int yaps, whines, thunders, bells;
    /** The card asked for again, in the middle of the job. */
    boolean reading;
    /** Done before, once: the likes for it have come. */
    boolean liked;
    /** The puppy is with its own, and stays there. */
    boolean home;
    /** Taken home once, or got there by itself. */
    boolean rode;
    private boolean paid;
    float heardPan, heardLoud;
    private float next, moved, wasX, wasZ, ridden, bolt = 6f, shook = 9f, wander, ballGone;
    private boolean mounted, set;
    private final float[] film = new float[5], by = new float[16], one = new float[16];

    /** Leads by the hand, this once. */
    final Coach coach;

    Prologue(World w) { this.w = w; coach = new Coach(w); }

    // on coming back to it: which card tells where one is
    private String back;

    /** Come back to: where one was last, or else where the next thing to do is; and, after a good while, a word on what that is. */
    void resume(String where, boolean told) {
        if (step != OVER) return;
        w.bell.flows = false;
        boolean house = home && rode && Loft.lot != null, there = w.stay.back(where);
        if (there) { /* so it is */ } else if (!w.house.slept && house) {
            // on the pavement before one's own door
            Lot a = Loft.base;
            float u = a.hall.cx + 1.2f, v = -4.6f;
            w.put(a.wx(u, v), a.wz(u, v), a.yaw + 3.14159f);
        } else if (home && !rode && Quarter.vetsX != 0f) {
            Quarter.before(9.5f, 3.2f, o2);
            w.put(o2[0], o2[1], Quarter.vetsYaw + 3.14159f);
        }
        w.eye.cut();
        int n = w.bell.next();
        back = "back." + (!home ? "vets" : !rode ? "pickup" : !w.house.slept && !w.hunt.done ? there ? "home" : "there" : n < 0 ? "free" : String.valueOf(n));
        w.log.say("come back: " + back + (there ? ", where it was" : ""));
        reading = told;
        written = 1f;
        if (!told) back = null;
    }

    void begin() {
        back = null;
        reading = false;
        w.mood(World.STORM);
        w.release();
        coach.begin();
        w.stand(-17f, -10.5f, -1.42f);
        carried = ballKept = mounted = home = rode = false;
        w.hunt.skip();
        w.hunt.done = w.rink.been = w.rink.invited = false;
        w.folder.skip();
        w.folder.done = w.folder.found = false;
        w.glass.skip();
        w.glass.done = false;
        w.recital.skip();
        w.recital.done = false;
        if (w.cars != null) w.cars.truck.gone();
        w.house.slept = w.house.sits = false;
        shut = 0;
        if (pup != null) waiting();
        moved = ridden = 0f;
        shook = 9f;
        to(TITLE);
    }

    private void to(int s) {
        step = s;
        t = 0f;
        written = 0f;
        cam = null;
        if (s == CALL || s == ASHORE || s == HAND || s == GIVEN || s >= CALLED) w.release();
        if (s == CALL) w.eye.cut();
        if (s == GO) {
            wasX = w.x;
            wasZ = w.z;
        }
    }

    /** Whether the one who plays has the brum in hand now. */
    boolean free() { return !reading && !w.book.open && !w.dream.on && !w.rink.called && !w.hunt.held() && !w.folder.held() && !w.glass.held() && !w.recital.held() && shut == 0 && !hauls() && !w.room.open && (step == GO || step == BACK || step == WAY || step == OVER); }

    /** The name has been seen already, while things got ready: on to the film. */
    void titled() { if (step == TITLE) to(CHASE); }

    /** Whether it is being filmed: nothing but the picture. */
    boolean filmed() { return step == TITLE || step == CHASE; }

    private Duty duty() { return w.cars == null ? null : w.cars.duty; }

    /** Whether the one on duty waits to take the brum home. */
    boolean waits() { return step == OVER && home && !rode && duty() != null && duty().state == Duty.STANDS; }

    /** Shown the house, and not in it yet; or the first job done, and the evening nearly so. Whatever job is on comes before that. */
    boolean homebound() { return step == OVER && rode && !w.house.slept && Loft.lot != null && !w.busy(); }

    /** All of the day is behind: it is time to go in and sit down. */
    boolean tired() { return homebound() && w.hunt.done; }

    /** Whether one may be at home by a word. */
    boolean housed() { return step == OVER && (w.house.slept || rode && w.hunt.done); }

    // the picture goes dark, something is done meanwhile, and it comes back: what; for how long
    private static final int SLEEP = 1, HOUR = 2, HOMEWARD = 3;
    private int shut;
    private float shutT;

    private void shut(int what) {
        shut = what;
        shutT = 0f;
        w.release();
    }

    /** An hour or a few later, on the sofa. */
    void later() { shut(HOUR); }

    /** Home, from wherever it is. */
    void homeward() { shut(HOMEWARD); }

    /** A look out of the window. */
    void out() {
        w.release();
        to(WINDOW);
    }

    private void dims(float dt) {
        shutT += dt;
        dark = Math.min(1f, shutT / (shut == SLEEP ? 1.1f : 0.45f));
        if (shutT < (shut == SLEEP ? 1.7f : 0.55f)) return;
        int what = shut;
        shut = 0;
        dark = 1f;
        if (what == HOUR && w.mood == World.NIGHT) w.dream.begin();
        else if (what == HOUR) { w.mood(World.AFTER[w.mood]); w.house.still = 0f; }
        else if (what == HOMEWARD) { if (w.cars != null) { if (w.wheeled()) w.cars.truck.gone(); w.cars.fare.clear(); if (w.glass.done) w.cars.truck.garage(); } w.book.shut(); w.house.put(false); }
        else {
            w.house.slept = true;
            if (w.mood != World.MORNING) w.mood(World.MORNING);
            to(MORNING);
        }
    }

    /** A touch when it is not the brum's to hear: on with it. */
    void touch() {
        if (w.dream.on) { w.dream.touch(); return; }
        if (w.rink.called) { w.comic.touch(); return; }
        if (w.book.open) { w.book.touch(1); return; }
        if (reading) {
            reading = false;
            back = null;
            return;
        }
        if (hauls()) {
            // a finger that was steering is not one that is in a hurry
            if (hauled < 1.2f) return;
            hauled = HAUL;
            shook = -0.35f;
            cam = null;
            return;
        }
        if (w.hunt.held()) { w.hunt.touch(); return; }
        if (w.folder.held()) { w.folder.touch(); return; }
        if (w.glass.held()) { w.glass.touch(); return; }
        if (w.recital.held()) { w.recital.touch(); return; }
        if (t < 0.45f) return;
        if (step == TITLE) to(CHASE);
        else if (step == CHASE) { float d = dark; to(CALL); dark = Math.max(d, 0.6f); }
        else if (step == CALL && t < LOOK) t = LOOK;
        else if (step == HAND) {
            // on to its end, everyone where they would be
            if (t < HAND_LONG - 0.4f) t = Math.max(t, HAND_LONG - 0.4f);
        } else if (step == CALLED && t < HORN) t = HORN;
        else if (step == HOME && round) t = House.ROUND;
        else if (step == HOME && t < GAZE) t = GAZE;
        else if (step == MORNING && t < LIGHT) t = LIGHT;
        else if (step == WINDOW) { dark = 0.6f; to(OVER); w.eye.cut(); }
        else if (step == RIDE) { if (t > 0.6f) { duty().skip(); dark = 0.7f; } }
        else if (step == CALL || step == ASHORE || step == CALLED || step == HOME || step == MORNING) {
            if (written < 1f) written = 1f;
            else to(step == CALL ? GO : step == ASHORE ? WAY : OVER);
        }
    }

    /** The button beside the others: past what is left of it; or, when it is over, all of it again. */
    void button() {
        w.book.shut();
        if (w.rink.called) { w.rink.skip(); return; }
        if (w.hunt.on()) { w.hunt.skip(); return; }
        if (w.folder.on()) { w.folder.skip(); return; }
        if (w.glass.on()) { w.glass.skip(); return; }
        if (w.recital.phase != Recital.NONE) { w.recital.skip(); return; }
        if (step == OVER) { begin(); return; }
        if (step < GO) { to(GO); dark = 0f; return; }
        if (step == HAND || step == GIVEN) { settle(); to(OVER); return; }
        if (step == CALLED || step == HOME || step == MORNING || step == WINDOW) { to(OVER); w.eye.cut(); return; }
        if (step == RIDE) { duty().skip(); return; }
        if (step >= ASHORE) { to(OVER); return; }
        carried = false;
        if (!w.foot || w.feet.state != Foot.GROUND) w.landing();
        beside();
        to(OVER);
    }

    /**
     * Straight to any of the stories, from wherever one is, by the list on the slate: 0, all from the
     * start; 1 the runaways, 2 the ice, 3 the folder, 4 the glass, 5 the hall, 6 its board, 7 the
     * concert. What comes before it counts as done; what one breaks off stays as it was.
     */
    void jump(int k) {
        w.book.shut();
        w.release();
        boolean[] d = {w.hunt.done, w.rink.been, w.folder.done, w.glass.done, w.recital.done};
        if (w.hunt.on()) w.hunt.skip();
        if (w.rink.called) w.rink.skip();
        if (w.rink.on) w.rink.leave();
        if (w.folder.on()) w.folder.skip();
        if (w.glass.on()) w.glass.skip();
        if (w.recital.on()) w.recital.skip();
        w.log.say("by the list: " + k);
        if (k == 0) { begin(); return; }
        if (w.cars != null) { if (w.wheeled()) w.cars.truck.gone(); w.cars.fare.clear(); }
        if (step == RIDE) duty().skip();
        if (step != OVER || !home) { settle(); to(OVER); }
        home = rode = w.house.slept = w.rink.invited = true;
        homing = reading = carried = false;
        back = null;
        shut = 0;
        w.hunt.done = d[0] || k > 1;
        w.rink.been = d[1] || k > 2;
        w.folder.done = d[2] || k > 3;
        w.glass.done = d[3] || k > 4;
        w.recital.done = d[4];
        if (w.mood == World.STORM) w.mood(World.DAY);
        w.rain = Math.min(w.rain, 0.4f);
        w.house.put(false);
        if (w.glass.done && w.cars != null) w.cars.truck.garage();
        dark = 0.6f;
        if (k == 1) w.hunt.begin();
        else if (k == 2) { if (w.rink.been) w.rink.visit(); else w.rink.call(); }
        else if (k == 3) w.folder.begin();
        else if (k == 4) w.glass.begin();
        else { w.recital.begin(); if (k > 5) w.recital.straight(k == 7); }
    }

    /** What somebody says aloud in this frame, by its text's name; null, nobody; over whose head, how plainly. */
    String said;
    final float[] mouth = new float[4];

    void says(String what, float x, float y, float z, float much) {
        if (heard != what) { heard = what; w.log.say("said: " + what); }
        said = what;
        mouth[0] = x;
        mouth[1] = y;
        mouth[2] = z;
        mouth[3] = much;
    }

    private String heard;

    /** The text on the screen now, by its name; null, none. And the line at the foot of it. */
    String card() { return reading ? back != null ? back : about() : w.hunt.held() ? w.hunt.card() : w.folder.held() ? w.folder.card() : w.glass.held() ? w.glass.card() : w.recital.held() ? w.recital.card() : step == CALL && t > LOOK ? "call" : step == ASHORE ? "ashore" : step == CALLED && t > HORN ? "pickup" : step == MORNING && t > LIGHT ? "morning" : step == HOME && !round && t > GAZE ? "there" : null; }

    /** What the slate has at its head. */
    String head() { return w.hunt.on() ? "hunt.head" : w.folder.on() ? "folder.head" : w.glass.on() ? "glass.head" : w.recital.on() ? "hall.head" : icy() ? "rink.head" : step == OVER ? "slate.walk" : step >= CALLED ? "pickup.head" : "call.head"; }

    /** Whether the puppy is still to be brought to the vets': on the job, or after, on a walk. */
    private boolean leads() { return step == WAY || step == OVER && !home && w.folk != null; }

    // the sign over the way there, going from place to place; and what is left of the way past it, in meters
    private final float[] led = new float[3];
    private float ledX = Float.NaN;
    float further;
    /** After a job: the sign of the house leads home, until one is there. */
    boolean homing;
    private final float[] lead = new float[3];
    float askedAt = -9f, rest;

    /**
     * Where the way to the vets' goes on from here, along the streets, not through the houses: to the
     * avenue's foot, up it to the second crossing, then to the door. From a yard or a roof, straight.
     */
    private void toVets() {
        float up = Ways.from(Ways.AVENUE, w.x, w.z, null), along = Ways.from(Ways.THIRD, w.x, w.z, null);
        float cx = w.x + 36f, cz = w.z - 142f, dx = w.x - Quarter.vetsX, dz = w.z - Quarter.vetsZ;
        boolean high = w.y > Math.max(Land.drive(w.x, w.z), 0f) + 4f;
        float x = Quarter.vetsX, y = Quarter.vetsY + 5.4f, z = Quarter.vetsZ, more = 0f;
        if (!high && cx * cx + cz * cz > 15f * 15f && along > 8f && dx * dx + dz * dz > 40f * 40f) {
            if (w.z < 15f && up > 13f) { x = -1f; z = 13f; y = Land.WALK + 4.5f; more = 232f; }
            else if (w.z < 44f || up < 14f) { x = -36f; z = 142f; y = Ways.hill(x, z) + 5f; more = 92f; }
        }
        further = more;
        if (ledX != ledX) { led[0] = x; led[1] = y; led[2] = z; }
        for (int i = 0; i < 3; i++) led[i] += ((i == 0 ? x : i == 1 ? y : z) - led[i]) * 0.07f;
        ledX = x;
    }

    /** The ice is what one is out for. */
    private boolean icy() { return !w.rink.been && w.hunt.done && step == OVER && rode && !w.busy() && !w.folder.done; }

    /** What the job is now, by its text's name. */
    String about() { return w.hunt.on() ? "hunt" : w.folder.on() ? "folder" : w.glass.on() ? "glass" : w.recital.on() ? "hall" : icy() ? "rink" : rode && !w.house.slept ? "there" : step >= CALLED || step == OVER && home ? "pickup" : step >= ASHORE ? "ashore" : "call"; }

    /** The sign over the goal touched: what the job is, once more. */
    /** On the machine, right by the landing. */
    boolean moored() { return Math.abs(w.x - Land.MOOR_X) < 7f && Math.abs(w.z - Land.MOOR_Z) < 8f; }

    void again() {
        // over the machine, close by: up on it; over the landing: off
        if (free() && (step == GO && w.foot && w.mayRide() || step == BACK && !w.foot && moored())) { w.onFoot(!w.foot); return; }
        if (w.rink.asks()) {
            reading = true;
            written = 1f;
            w.release();
            return;
        }
        if (step != GO && step != BACK && !leads() && !waits() && !homebound() && w.hunt.phase != Hunt.ON && w.hunt.phase != Hunt.ERRAND && !w.folder.on() && !w.glass.on() && !w.recital.on() || reading) return;
        reading = true;
        written = 1f;
        w.release();
    }

    /** The line as last shown; for the journal. */
    String lined;

    String hint() { return lined = line(); }

    private String line() {
        if (free() && coach.line() != null) return coach.line();
        if (w.recital.phase == Recital.BOARD) return w.recital.hint();
        if (step != OVER) return null;
        if (w.wheeled()) return w.cars.truck.drives() && w.cars.truck.driven < 2.5f ? "hint.wheel" : null;
        if (homebound()) return null;
        if (w.hunt.on() && w.hunt.hint() != null) return w.hunt.hint();
        if (w.folder.on() && w.folder.hint() != null) return w.folder.hint();
        return w.house.tells();
    }

    /** Where to: its place into o; what sign stands over it (0 the puppy, 1 the machine, 2 the shore); -1, nowhere. */
    int goal(float[] o) {
        int k = aim(o);
        // from up at home the way to anything goes by the lift
        if (k >= 0 && k != 8 && step == OVER && Loft.lot != null && o[1] < Loft.lot.floor - 8f && w.folder.phase != Folder.RACE && w.folder.phase != Folder.BRING) w.house.down(o);
        return k;
    }

    private int aim(float[] o) {
        further = 0f;
        if (step == GO && w.foot && coach.hops(o)) return 15;
        if (step == GO && w.foot && w.feet.state != Foot.SWIM) {
            o[0] = w.leftX; o[1] = w.leftY + 1.9f; o[2] = w.leftZ;
            return 1;
        }
        if (step == GO) {
            o[0] = pup.x; o[1] = pup.y + 1.5f; o[2] = pup.z;
            return 0;
        }
        if (step == BACK) {
            if (w.foot) { o[0] = w.x; o[2] = Land.edge(w.x) + 13f; o[1] = 2.9f; }
            else { o[0] = Land.LAND_OUT - 1.5f; o[1] = Land.LAND_Y + 2.4f; o[2] = Land.MOOR_Z; }
            return 2;
        }
        if (leads()) {
            toVets();
            System.arraycopy(led, 0, o, 0, 3);
            return 0;
        }
        if (w.rink.asks()) return w.rink.toward(o) ? Offer.PUCK : -1;
        if (homebound()) return w.house.toward(o) ? 8 : -1;
        if (step == OVER && w.hunt.phase == Hunt.ON) return -1;
        if (step == OVER && w.folder.on()) return w.folder.goal(o);
        if (step == OVER && w.glass.on()) return w.glass.goal(o);
        if (step == OVER && w.recital.on()) return w.recital.goal(o);
        if (homing && step == OVER && w.wheeled()) {
            // home with it: up its own drive
            float gx = Garage.wx(Garage.BAY[0], -1f), gz = Garage.wz(Garage.BAY[0], -1f), ax = gx - w.x, az = gz - w.z;
            if (w.cars.truck.kept()) return -1;
            if (ax * ax + az * az > 40f * 40f) streets(gx, Garage.floor + 0.6f, gz, o); else { o[0] = gx; o[1] = Garage.floor + 5.2f; o[2] = gz; }
            return 8;
        }
        if (step == OVER && w.hunt.phase == Hunt.ERRAND) {
            if (w.hunt.waits()) {
                Cars.Car c = duty().car;
                float dx = c.x - w.x, dz = c.z - w.z;
                if (dx * dx + dz * dz < 14f * 14f && !w.house.in() && !w.house.sits) return -1;
                o[0] = c.x; o[1] = c.y + 3.3f; o[2] = c.z;
                return 4;
            }
            Lot a = Quarter.workshop;
            streets(a.wx(17f, -4f), a.floor + 2.4f, a.wz(17f, -4f), o);
            return 13;
        }
        if (homing && step == OVER && w.shore != null && w.shore.streets != null && Loft.lot != null) {
            // after a job: the way home, along the streets
            if (attended()) {
                Cars.Car c = duty().car;
                float ex = c.x - w.x, ez = c.z - w.z;
                if (ex * ex + ez * ez < 14f * 14f) return -1;
                o[0] = c.x; o[1] = c.y + 3.3f; o[2] = c.z;
                return 4;
            }
            if (w.house.in() || w.house.sits) { homing = false; return -1; }
            return w.house.toward(o) ? 8 : -1;
        }
        if (waits()) {
            Cars.Car c = duty().car;
            float dx = c.x - w.x, dz = c.z - w.z;
            // close by, the sign on it is one to be touched
            if (dx * dx + dz * dz < 14f * 14f) return -1;
            if (dx * dx + dz * dz > 50f * 50f) {
                // far off: along the streets, as before
                toVets();
                System.arraycopy(led, 0, o, 0, 3);
                return 4;
            }
            o[0] = c.x; o[1] = c.y + 3.3f; o[2] = c.z;
            return 4;
        }
        return -1;
    }

    /** Whether the one on duty has drawn up to take the brum home. */
    private boolean attended() { return homing && duty() != null && duty().state == Duty.ATTENDS; }

    /** Along the streets to a spot: the place on the way a little ahead, into o. */
    void streets(float x, float y, float z, float[] o) {
        if (w.shore == null || w.shore.streets == null) { o[0] = x; o[1] = y + 2.8f; o[2] = z; return; }
        float dx = x - w.x, dz = z - w.z;
        if (w.time - askedAt > 0.6f || w.time < askedAt) {
            askedAt = w.time;
            rest = w.shore.paths == null || !w.foot || w.wheeled() ? -1f : w.shore.paths.route(w.x, w.z, x, z, lead);
            boolean known = rest >= 0f;
            if (!known) rest = w.shore.streets.route(w.x, w.z, x, z, 32f, lead, !w.foot || w.wheeled());
            // down in the river: first to a ladder up out of it
            float[] up = w.foot && !w.wheeled() && Ways.river(w.x, w.z) < Ways.CHANNEL && w.y < Ways.hill(w.x, w.z) - 2.5f ? Solid.out(w.x, w.y, w.z) : null;
            if (up != null) { lead[0] = up[0] + up[4] * 0.6f; lead[1] = up[2]; lead[2] = up[1] + up[5] * 0.6f; rest = Math.max(rest, 0f) + 30f; } else
            if (known ? rest < 4f : dx * dx + dz * dz < 34f * 34f) { lead[0] = x; lead[1] = y; lead[2] = z; rest = 0f; }
        }
        for (int i = 0; i < 3; i++) led[i] = ledX != ledX || Math.abs(lead[i] - led[i]) > 60f ? lead[i] : led[i] + (lead[i] - led[i]) * 0.14f;
        ledX = 0f;
        o[0] = led[0]; o[1] = led[1] + 2.8f; o[2] = led[2];
        further = rest;
    }

    /** Whether the straight way to a spot leads out of what is done of the town, or is long: then it is gone round by the streets. */
    boolean round(float x, float z) {
        float dx = x - w.x, dz = z - w.z, l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 14f) return false;
        for (float s = 4f; s < l - 3f; s += 4f) if (Ways.open(w.x + dx * s / l, w.z + dz * s / l) < 0.6f) return true;
        return w.y < Solid.floor(x, z, 95f) + 3f && l > 40f;
    }

    private float away() {
        float dx = pup.x - w.x, dz = pup.z - w.z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    private static float ease(float u) {
        u = Math.max(0f, Math.min(1f, u));
        return u * u * (3f - 2f * u);
    }

    /** The way at a time, into o (x, z), smooth through its points. */
    private static void way(float at, float[] o) {
        int n = BALL_WAY.length, s = 0;
        at = Math.max(BALL_WAY[0][0], Math.min(BALL_WAY[n - 1][0], at));
        while (s < n - 2 && at > BALL_WAY[s + 1][0]) s++;
        float[] a = BALL_WAY[Math.max(0, s - 1)], b = BALL_WAY[s], c = BALL_WAY[s + 1], d = BALL_WAY[Math.min(n - 1, s + 2)];
        float h = c[0] - b[0], u = (at - b[0]) / h, u2 = u * u, u3 = u2 * u;
        for (int k = 1; k < 3; k++) {
            float m0 = (c[k] - a[k]) / Math.max(1e-3f, c[0] - a[0]) * h, m1 = (d[k] - b[k]) / Math.max(1e-3f, d[0] - b[0]) * h;
            o[k - 1] = (2 * u3 - 3 * u2 + 1) * b[k] + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * c[k] + (u3 - u2) * m1;
        }
    }

    private final float[] p2 = new float[2], q2 = new float[2];

    void update(float dt) {
        said = null;
        if (pup == null) return;
        t += dt;
        pup.time = w.time;
        if (step == CHASE) w.hearts.drift(0.7f);
        else if (step == BACK) w.hearts.drift(0.5f);
        flash *= (float) Math.exp(-dt * 7f);
        if (w.mood == World.STORM) {
            bolt -= dt;
            if (bolt < 0f) {
                bolt = 9f + 9f * Noise.hash((int) (w.time * 10f), 3, 3);
                flash = 1f;
                thunders++;
            }
        }
        if (step == TITLE) {
            dark = 1f;
            if (t > TITLE_LONG) to(CHASE);
        } else if (step == CHASE) {
            // about to leap: and there it is among the waves already
            dark = Math.max(1f - t / 1.3f, ease((t - CHASE_LONG + 0.25f) / 0.22f));
            chase(dt);
            if (t > CHASE_LONG) { to(CALL); dark = 0.3f; }
        } else {
            dark = Math.max(0f, dark - dt * 0.9f);
            if (step == CALL) call(dt);
            if (step == CALLED) called(dt);
            if (step == RIDE) ride(dt);
            if (step == HOME) arrived(dt);
            if (step == HOME && !round && (w.house.slept || w.hunt.done) && t > GAZE) { to(OVER); w.eye.cut(); }
            if (step == MORNING) cam = w.house.morning(t);
            if (step == WINDOW) {
                cam = w.house.window(t);
                if (t > OUT) { dark = 0.6f; to(OVER); w.eye.cut(); }
            }
            if (step == MORNING || step == WINDOW) lens = 1f;
            if (tired() && shut == 0 && w.house.sits && w.house.still > 2.4f && !reading) shut(SLEEP);
            if (shut != 0) dims(dt);
            if (step == OVER && home && duty() != null) {
                if (free() && !w.busy() && duty().boarded(dt)) { if (duty().state == Duty.ATTENDS) duty().homeward(); else if (duty().state == Duty.STANDS) duty().take(); to(RIDE); dark = 0.8f; homing = false; }
                // there by its own feet: that is as good
                float hx = w.x - Loft.base.mx, hz = w.z - Loft.base.mz;
                if (!rode && hx * hx + hz * hz < 19f * 19f) rode = true;
            }
            if (step == CALLED && t > HORN || step == HOME && !round && t > GAZE || step == MORNING && t > LIGHT || step == CALL && t > LOOK || step == ASHORE || step == GIVEN) written = Math.min(1f, written + dt / (step == CALL ? 5f : 3.6f));
            if (step == GO) go(dt);
            else if (step == CALL) adrift(dt);
            if (carried) aboard(dt);
            if (step == BACK && !w.foot) {
                // the last of the way in to the landing goes gently, too
                float mx = Land.MOOR_X - w.x, mz = Land.MOOR_Z - w.z, d = (float) Math.sqrt(mx * mx + mz * mz);
                if (d < 45f) w.eased(Land.MOOR_X, Land.MOOR_Z, d < 5f ? 1.2f : 2.6f + 0.42f * (d - 5f), d < 3f ? 0f : 0.75f);
            }
            if (step == BACK && w.foot && w.feet.state == Foot.GROUND && w.y > 0.35f && w.y > w.water(w.x, w.z) + 0.3f && Math.abs(w.speed) < 3.2f) {
                carried = false;
                beside();
                shook = 0f;
                w.hearts.add(liked || paid ? 0 : 20000, 30);
                paid = true;
                to(ASHORE);
            }
            if (step == OVER && !set) { if (home) { settle(); set = true; } else beside(); }
            if (step == HAND) hand(dt);
            else if (step >= ASHORE && !home) {
                follow(dt);
                if ((step == WAY || step == OVER) && arrived()) to(HAND);
            }
        }
        coach.update(dt);
        if (step != CHASE) floats(dt);
        if (w.folk != null && step != HAND) wait(dt);
    }

    private void voice(int kind, float x, float z, float loud) {
        float dx = x - w.eyeX, dz = z - w.eyeZ, d = (float) Math.sqrt(dx * dx + dz * dz) + 0.01f;
        heardPan = (dx * M4.cos(w.eyeYaw) + dz * M4.sin(w.eyeYaw)) / d * Math.min(1f, d / 3f);
        heardLoud = loud / (1f + d / 22f);
        if (kind == 0) yaps++; else whines++;
    }

    // ---- the film ----

    private void chase(float dt) {
        Pup p = pup;
        p.swim = p.leap = p.crouch = p.sit = p.roll = p.pitch = 0f;
        // the ball: bowled along by the wind, in hops, longer in the gusts; then the water has it
        way(t, p2);
        way(t + 0.05f, q2);
        float vx = (q2[0] - p2[0]) / 0.05f, vz = (q2[1] - p2[1]) / 0.05f, v = (float) Math.sqrt(vx * vx + vz * vz);
        ballX = p2[0];
        ballZ = p2[1];
        float g = Land.ground(ballX, ballZ), sea = Math.max(w.water(ballX, ballZ), -9f), hop = Math.abs(M4.sin(t * 3.3f + 0.7f * M4.sin(t * 0.9f))) * (0.22f + 0.22f * M4.sin(t * 1.1f));
        if (sea > g + 0.04f) ballY += (sea + Pup.BALL * 0.45f - ballY) * Math.min(1f, dt * 9f);
        else ballY = g + Pup.BALL + Math.max(0f, hop);
        ballTurn += v / Pup.BALL * dt * (sea > g ? 0.25f : 0.8f);
        ballYaw = (float) Math.atan2(vx, -vz);

        // the puppy after it, flat out; stops short at the water; looks; goes in
        float gx, gz;
        if (t < STOP + LAG) {
            float at = Math.min(t - LAG, STOP - 1.2f), k = ease((t - LAG - 7.9f) / 2.2f);
            way(at, p2);
            way(at + 0.08f, q2);
            gx = Noise.mix(p2[0], STOP_X, k);
            gz = Noise.mix(p2[1] + 0.35f * M4.sin(t * 1.7f), STOP_Z, k);
            float pv = (float) Math.sqrt((gx - p.x) * (gx - p.x) + (gz - p.z) * (gz - p.z)) / Math.max(dt, 1e-3f);
            if (t < 0.1f) pv = 4.5f;
            p.run += (Math.min(1f, pv / 2.6f) - p.run) * Math.min(1f, dt * 8f);
            p.phase += dt * (7f + 3.4f * Math.min(pv, 5f)) * (pv > 0.3f ? 1f : 0f);
            p.yaw = (float) Math.atan2(q2[0] - p2[0], -(q2[1] - p2[1]));
            p.crouch = 0.5f * ease((t - LAG - 8.2f) / 0.5f) * (1f - ease((t - LAG - 9.1f) / 0.5f));
            p.look = p.nod = 0f;
            p.blown = 0.4f;
            p.wag = 0.35f;
            p.wet = 0.55f;
            sands(dt, pv);
        } else {
            gx = STOP_X;
            gz = STOP_Z;
            p.run += (0f - p.run) * Math.min(1f, dt * 7f);
            way(t, p2);
            float to = (float) Math.atan2(p2[0] - gx, -(p2[1] - gz)), after = t - STOP - LAG;
            p.yaw += (to - p.yaw) * Math.min(1f, dt * 5f);
            // after the ball
            p.look = 0f;
            p.nod = 0.14f;
            p.blown = 0.85f;
            p.crouch = ease((t - CHASE_LONG + 0.5f) / 0.45f);
            p.wag = 0.15f + 0.6f * p.crouch;
            p.wet = 0.6f;
        }
        p.x = gx;
        p.z = gz;
        ground(p, 0f);
        next -= dt;
        if (next < 0f) {
            next = t < 9f ? 1.1f + 0.7f * Noise.hash((int) (t * 7f), 1, 9) : 1.9f;
            voice(t > STOP + LAG ? 1 : 0, p.x, p.z, 1f);
        }
        p.pose();
        film();
    }


    /** Its height: on the sand, or as deep in the water as it floats. */
    private void ground(Pup p, float up) {
        float g = Solid.floor(p.x, p.z, up + 9f < p.y ? p.y : Land.ground(p.x, p.z) + 0.3f), sea = w.water(p.x, p.z);
        float floats = sea - 0.33f;
        p.y = Math.max(g, floats) + up;
        if (floats > g + 0.02f && p.leap < 0.5f) p.swim = Math.max(p.swim, Math.min(1f, (floats - g) * 6f));
        if (p.swim > 0.4f) {
            float e = 0.35f, fx = M4.sin(p.yaw), fz = -M4.cos(p.yaw);
            p.pitch = 0.95f * tilt(w.water(p.x + fx * e, p.z + fz * e) - w.water(p.x - fx * e, p.z - fz * e), 2 * e);
            p.roll = 0.5f * tilt(w.water(p.x - fz * e, p.z + fx * e) - w.water(p.x + fz * e, p.z - fx * e), 2 * e);
            // on a steep face of a wave it lies lower, not hung out over it
            p.y -= 0.16f * Math.min(1f, Math.abs(p.pitch) + Math.abs(p.roll));
        }
    }

    /** The lean of the water under it, never on end. */
    private static float tilt(float a, float b) { return Math.max(-0.7f, Math.min(0.7f, (float) Math.atan2(a, b))); }

    private float sandOwed;

    private void sands(float dt, float v) {
        if (v < 2f) return;
        sandOwed += dt * 16f;
        while (sandOwed > 1f) {
            sandOwed -= 1f;
            w.spray.kick(pup.x, Land.ground(pup.x, pup.z) + 0.03f, pup.z, -M4.sin(pup.yaw) * v * 0.25f, M4.cos(pup.yaw) * v * 0.25f, 0.045f);
        }
    }

    private void film() {
        Pup p = pup;
        // always from some way off: a small thing on a wide shore, never a face
        if (t < 4.7f) {
            // on the sand, the ball bowls by; far behind it something comes running
            lens = 0.62f;
            float k = ease(t / 4.7f), tx = Noise.mix(ballX, p.x, 0.35f + 0.25f * k), tz = Noise.mix(ballZ, p.z, 0.35f + 0.25f * k);
            at(51.5f - 1.2f * k, Land.ground(51f, -29.6f) + 0.62f + 0.25f * k, -29.6f, tx, Land.ground(tx, tz) + 0.45f, tz);
        } else if (t < 9.6f) {
            // from up by the balustrade: both of them along the edge of the surf
            lens = 0.50f;
            float k = ease((t - 4.7f) / 4.9f), tx = Noise.mix(ballX, p.x, 0.5f), tz = Noise.mix(ballZ, p.z, 0.5f);
            at(47.5f - 5.5f * k, Land.WALK + 2.9f - 0.5f * k, -17.0f, tx, 0.3f, tz - 1.5f);
        } else {
            // from behind, from up the beach: it has stopped, the ball is out there among the waves
            lens = 0.68f;
            float k = ease((t - 9.6f) / (CHASE_LONG - 9.6f));
            at(STOP_X + 5.2f - 0.9f * k, 1.75f - 0.15f * k, STOP_Z + 9.0f - 1.0f * k, STOP_X - 0.6f, 0.75f, STOP_Z - 2.5f);
        }
        // held in the hand, in a wind
        film[3] += 0.006f * M4.sin(t * 2.3f) + 0.003f * M4.sin(t * 5.9f);
        film[4] += 0.005f * M4.sin(t * 1.9f + 1f) + 0.003f * M4.sin(t * 6.7f);
        cam = film;
    }

    private void at(float x, float y, float z, float tx, float ty, float tz) {
        float dx = tx - x, dz = tz - z;
        film[0] = x;
        film[1] = Math.max(y, Math.max(Land.ground(x, z), w.water(x, z)) + 0.22f);
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - film[1], Math.sqrt(dx * dx + dz * dz)) - 0.10f;
    }

    private int rung;

    /** The bell; and the eye goes out along the slipway, over the breakers, to a small head among the waves. */
    private void call(float dt) {
        if (t < 0.1f) rung = 0;
        if (rung < 3 && t > 0.6f + 1.45f * rung) {
            rung++;
            bells++;
        }
        if (t > LOOK + 1f) { cam = null; return; }
        // far out already, close to it; then back, over all that water
        float out = 1f - ease((t - 2.9f) / 1.7f);
        float x = w.eye.x, y = w.eye.y, z = w.eye.z, dx = pup.x - x, dz = pup.z - z, d = (float) Math.sqrt(dx * dx + dz * dz);
        float to = (float) Math.atan2(dx, -dz), turn = (float) Math.IEEEremainder(to - w.eye.yaw, 2 * Math.PI), go = Math.max(0f, d - 10f) / d * out;
        film[0] = x + dx * go;
        film[2] = z + dz * go;
        film[1] = Math.max(Noise.mix(y, 4.4f, out) + 14f * out * (1f - out), w.water(film[0], film[2]) + 2.2f);
        // turned toward it before the way is half gone
        film[3] = w.eye.yaw + turn * Math.min(1f, out * 2.2f);
        lens = Noise.mix(1f, 0.44f, out);
        film[4] = Noise.mix(w.eye.pitch, (float) Math.atan2(0.4f - film[1], d * (1f - go)) - 0.04f, out);
        cam = film;
    }

    // ---- the job ----

    private void adrift(float dt) {
        Pup p = pup;
        wander += dt;
        p.run = p.sit = p.leap = p.crouch = p.shake = 0f;
        p.swim = p.wet = 1f;
        p.blown = 0.2f;
        p.wag = 0f;
        // out there, going up and down with the waves, always toward the shore, never nearer it
        p.x = 24f + 3.5f * M4.sin(wander * 0.11f) + shoveX;
        p.z = -194f - 12f * Math.min(1f, wander / 90f) + 2.0f * M4.sin(wander * 0.07f + 1f) + shoveZ;
        p.yaw = 3.14f + 0.5f * M4.sin(wander * 0.23f);
        p.look = 0.6f * M4.sin(wander * 0.6f);
        p.nod = 0.12f;
        // now and then a crest goes over it: under to the eyes, up again, its head shaken
        float round = wander % 6.4f - 3.6f, under = round > 0f && round < 0.9f ? M4.sin(3.1416f * round / 0.9f) : 0f, after = round > 0.75f && round < 1.6f ? M4.sin(3.1416f * (round - 0.75f) / 0.85f) : 0f;
        ground(p, -0.15f * under);
        p.nod += 0.42f * under;
        p.shake = 0.55f * after;
        paddles(under, round - dt <= 0.62f && round > 0.62f, after);
        ballGone += dt;
        ballX = p.x + 2.6f + 0.2f * ballGone;
        ballZ = p.z - 5.5f - 0.9f * ballGone;
        ballY = w.water(ballX, ballZ) + Pup.BALL * 0.45f;
        ballTurn += dt * 0.5f;
        p.pose();
        next -= dt;
        if (next < 0f) {
            next = 2.4f + 2f * Noise.hash((int) (wander * 9f), 2, 9);
            voice(Noise.hash((int) (wander * 9f), 4, 9) < 0.3f ? 1 : 0, p.x, p.z, 1.3f);
        }
    }

    private float shoveX, shoveZ;
    private int strokes;

    /** What the water shows of it: a splash for each stroke, a greater one as it comes up. */
    private void paddles(float under, boolean up, float after) {
        Pup p = pup;
        float dx = p.x - w.eyeX, dz = p.z - w.eyeZ;
        if (dx * dx + dz * dz > 60f * 60f) return;
        float fx = M4.sin(p.yaw), fz = -M4.cos(p.yaw);
        int n = (int) Math.floor(p.time * Pup.STROKE / 3.1416f);
        if (n != strokes) {
            strokes = n;
            float s = (n & 1) == 0 ? -1f : 1f, x = p.x + 0.30f * fx - 0.13f * s * fz, z = p.z + 0.30f * fz + 0.13f * s * fx;
            w.spray.paw(x, w.water(x, z), z, 0.5f * fx - 0.5f * s * fz, 0.5f * fz + 0.5f * s * fx, 0.9f);
        }
        if (up) w.spray.burst(p.x + 0.1f * fx, w.water(p.x, p.z), p.z + 0.1f * fz, 0.16f);
        if (after > 0.3f && w.time % 0.05f < 0.02f) w.spray.fling(p.x + 0.2f * fx, w.water(p.x, p.z) + 0.25f, p.z + 0.2f * fz);
    }

    private void go(float dt) {
        if (w.foot) moved += (float) Math.sqrt((w.x - wasX) * (w.x - wasX) + (w.z - wasZ) * (w.z - wasZ)) + Math.abs(w.feet.spin) * dt;
        else ridden += dt;
        wasX = w.x;
        wasZ = w.z;
        adrift(dt);
        float dx = pup.x - w.x, dz = pup.z - w.z, d = away();
        boolean wet = w.foot ? w.feet.state == Foot.SWIM : w.afloat > 0.5f;
        if (!w.foot && d < 45f) w.eased(pup.x, pup.z, 3.4f + 0.42f * Math.max(0f, d - 5f), 0.65f);
        if (wet && d < (w.foot ? 2.6f : 4.0f) && Math.abs(w.speed) < 9f) {
            carried = true;
            fromX = pup.x;
            fromY = pup.y;
            fromZ = pup.z;
            fromYaw = pup.yaw;
            voice(1, pup.x, pup.z, 1f);
            hauled = 0f;
            shook = -HAUL - 0.35f;
            w.release();
            w.hearts.add(liked ? 0 : 10000, 26);
            to(BACK);
            return;
        }
        // whoever comes for it is seen: it paddles to meet them
        if (wet && d < 26f) {
            float pull = dt * 2.0f / Math.max(d, 0.1f);
            shoveX -= dx * pull;
            shoveZ -= dz * pull;
            pup.yaw = (float) Math.atan2(-dx, dz);
            return;
        }
        shoveX *= (float) Math.exp(-dt * 0.15f);
        shoveZ *= (float) Math.exp(-dt * 0.15f);
    }

    // where in the water it was when it leapt aboard
    private float fromX, fromY, fromZ;

    // ---- out of the water, over the side, by hand ----

    /** How long that takes; how far on it is. */
    private static final float SWIMS = 0.7f, HAUL = 2.9f + SWIMS;
    float hauled = HAUL;
    private float fromYaw, dripped;
    /** The left hand while it is off the bar: where it is, whole. */
    final float[] hand = new float[16], upper = new float[16];
    private final float[] side = new float[3], rail = new float[3];

    boolean hauls() { return carried && hauled < HAUL; }

    /** How far the eye has gone down over the side after it, 0 to 1. */
    private float bent() { return ease((hauled - 0.15f) / 1.05f) * (1f - ease((hauled - SWIMS - 1.62f) / 0.85f)); }

    /**
     * It paddles up to the side; its paws come up on the edge; the hand leaves the bar, goes under
     * its chest, and it is lifted, dripping, its legs hanging, and set down in front.
     */
    private void haul(float dt) {
        Pup p = pup;
        hauled += dt;
        float h = hauled - SWIMS, near = ease(hauled / (1.0f + SWIMS)), paws = ease((h - 0.75f) / 0.45f), lift = ease((h - 1.45f) / 0.85f), set = ease((h - 2.2f) / 0.35f);
        w.speed *= (float) Math.exp(-2.6f * dt);
        // beside the hull, as the water has it there
        M4.point(side, w.place, -0.70f, 0f, -0.56f);
        // round to that side, not under the hull
        float wide = 2f * near * (1f - near), first = (1f - near) * (1f - near), last = near * near, c = M4.cos(w.yaw), s = M4.sin(w.yaw);
        float x = first * fromX + wide * (side[0] - 1.7f * c + 0.9f * s) + last * side[0], z = first * fromZ + wide * (side[2] - 1.7f * s - 0.9f * c) + last * side[2];
        float y = w.water(x, z) - 0.02f + 0.24f * paws;
        // from there over the edge to its place
        M4.point(rail, w.place, 0f, 0.98f, -1.02f);
        x += (rail[0] - x) * lift;
        z += (rail[2] - z) * lift;
        y += (rail[1] - y) * lift + 0.42f * 4f * lift * (1f - lift) * (1f - 0.5f * lift);
        // nose to the hull, then on end against it, then hanging, then as it sits
        float hull = w.yaw + 1.5708f - 0.5f, turned = fromYaw + (float) Math.IEEEremainder(hull - fromYaw, 2 * Math.PI) * near;
        turned += (float) Math.IEEEremainder(w.yaw - turned, 2 * Math.PI) * lift;
        p.sit = set;
        p.swim = 1f - lift;
        p.leap = 0f;
        p.crouch = 0f;
        p.look = -0.25f * (1f - set);
        p.nod = 0.22f * paws * (1f - set);
        p.wet = 1f;
        p.shake = 0f;
        p.blown = 0f;
        p.wag = 0.1f + 0.3f * set;
        p.pose();
        M4.place(by, x, y - 0.31f * (1f - set), z, turned, 0.72f * paws * (1f - set) + w.pitch * set, w.roll * set);
        // the hand: held out to it over the side while it swims; then under its chest, and with it
        float reach = ease((hauled - 0.2f) / 0.8f) * (1f - ease((h - 2.35f) / 0.55f)), under = ease((h - 0.8f) / 0.5f);
        M4.point(rail, w.place, -0.70f, 0.78f, -0.84f);
        hold(reach, Noise.mix(rail[0], x, under), Noise.mix(rail[1], y, under), Noise.mix(rail[2], z, under));
        dripped += dt * (h > 1.5f ? 46f : h > 0.8f ? 16f : 0f);
        while (dripped > 1f) { dripped -= 1f; w.spray.drip(x, y - 0.05f, z); }
        if (h > 1.45f && h - dt <= 1.45f) { w.spray.burst(side[0], w.water(side[0], side[2]), side[2], 0.32f); voice(0, x, z, 0.8f); }
        // the eye goes after it
        float b = bent();
        film[0] = w.eyeX - 0.26f * b * M4.cos(w.yaw) + 0.10f * b * M4.sin(w.yaw);
        film[1] = w.eyeY - 0.10f * b;
        film[2] = w.eyeZ - 0.26f * b * M4.sin(w.yaw) - 0.10f * b * M4.cos(w.yaw);
        film[3] = w.eyeYaw - 0.62f * b;
        film[4] = w.eyePitch - 0.50f * b;
        lens = 1f;
        cam = hauled < HAUL ? film : null;
        shoulder();
    }

    /** The rest of that arm: from the shoulder, beside and under the eye, to wherever the elbow has got to. */
    private void shoulder() {
        float c = M4.cos(w.yaw), s = M4.sin(w.yaw);
        float x = film[0] - 0.36f * c - 0.10f * s, y = film[1] - 0.40f, z = film[2] - 0.36f * s + 0.10f * c;
        M4.point(side, hand, Rig.ELBOW[0], Rig.ELBOW[1], Rig.ELBOW[2]);
        float dx = side[0] - x, dy = side[1] - y, dz = side[2] - z, l = Math.max(0.05f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        M4.place(upper, x, y, z, (float) Math.atan2(-dx, dz), (float) Math.asin(-dy / l), 0f);
        for (int i = 8; i < 11; i++) upper[i] *= l / Rig.REACH;
    }

    /** The left hand so far from the bar to under it: the grip's place moved over to there. */
    private void hold(float k, float x, float y, float z) {
        System.arraycopy(w.bar, 0, hand, 0, 16);
        if (k <= 0f) return;
        // where the fingers are on the bar, in the world; where they are to be
        M4.point(side, w.bar, -0.345f, 0.078f, 0.10f);
        float dx = x + 0.04f * M4.cos(w.yaw) - side[0], dy = y - 0.05f - side[1], dz = z + 0.04f * M4.sin(w.yaw) - side[2];
        // the forearm comes round after it: turned in the wrist about the fingers
        M4.place(one, 0f, 0f, 0f, -0.55f * k, -0.35f * k, 0.75f * k);
        float[] about = new float[16], off = new float[16];
        M4.place(off, 0.345f, -0.078f, -0.10f, 0f, 0f, 0f);
        M4.mul(about, one, off);
        about[12] -= 0.345f;
        about[13] += 0.078f;
        about[14] += 0.10f;
        M4.mul(hand, w.bar, about);
        hand[12] += dx * k;
        hand[13] += dy * k;
        hand[14] += dz * k;
    }

    /** What flies off a coat that is shaken. */
    private void drops(float dt) {
        dripped += dt * 150f;
        M4.point(side, by, 0f, 0.25f, 0f);
        while (dripped > 1f) { dripped -= 1f; w.spray.fling(side[0], side[1], side[2]); }
    }

    /** With the brum: on the nose of the machine, or on a stone shoulder. */
    private void aboard(float dt) {
        Pup p = pup;
        shook += dt;
        p.x = p.y = p.z = p.yaw = p.pitch = p.roll = p.run = p.swim = p.leap = p.crouch = 0f;
        p.sit = 1f;
        p.shake = shook > 0f && shook < 1.1f ? M4.sin(3.1416f * shook / 1.1f) : 0f;
        p.wet = Math.max(0.7f, 1f - 0.12f * ease(shook) - Math.max(0f, shook) * 0.004f);
        if (p.shake > 0.3f && by[15] > 0f) drops(dt);
        p.look = 0.55f * M4.sin(w.time * 0.43f) * (0.5f + 0.5f * M4.sin(w.time * 0.17f));
        p.nod = 0.05f;
        p.blown = Math.min(1f, 0.25f + Math.abs(w.speed) / 16f);
        p.wag = 0.45f;
        p.pose();
        if (w.foot && w.brum != null) {
            M4.place(one, -0.27f, 1.60f, 0.02f, 0f, 0f, 0f);
            for (int i = 0; i < 12; i++) one[i] /= Brum.SIZE;
            M4.mul(by, w.brum.put[4], one);
            hauled = Math.min(HAUL, hauled + dt);
            float k = 1f - ease(hauled / HAUL);
            if (k > 0f) {
                // swimming, it scrambles up over the arm onto the shoulder
                by[12] += (fromX - by[12]) * k;
                by[13] += (fromY + 0.31f - by[13]) * k + 0.25f * k * (1f - k) * 4f;
                by[14] += (fromZ - by[14]) * k;
            }
        } else if (hauled < HAUL) {
            haul(dt);
        } else {
            // however that came to its end, the eye is its own again
            if (cam == film) cam = null;
            M4.place(one, 0f, 0.98f, -1.02f, 0f, 0f, 0f);
            M4.mul(by, w.place, one);
        }
        p.carry(by);
    }

    /** Down on the ground, by the brum's feet, on a side where there is some. */
    private void beside() {
        set = true;
        crumbs = 0;
        pup.x = w.x;
        pup.z = w.z;
        for (int k = 0; k < 8; k++) {
            float a = w.yaw + 0.7f + 0.785f * k, px = w.x + M4.sin(a) * 1.5f, pz = w.z - M4.cos(a) * 1.5f, g = Solid.floor(px, pz, w.y + 0.4f);
            if (g < 0.3f || Math.abs(g - w.y) > 0.5f || Solid.inside(px, pz, w.y + 0.3f, w.y + 0.6f)) continue;
            pup.x = px;
            pup.z = pz;
            break;
        }
        pup.yaw = w.yaw + 3.14f;
        pup.y = Solid.floor(pup.x, pup.z, w.y + 0.5f);
        pup.run = pup.sit = pup.swim = 0f;
        pup.wet = 0.85f;
    }

    // where the brum went, every so far, for the puppy to come after: round corners, up steps
    private static final int CRUMBS = 128;
    private final float[] crumb = new float[CRUMBS * 3];
    private int crumbs;
    private float lost;

    private void drop() {
        if (!w.foot || w.feet.state != Foot.GROUND || w.y > Math.max(Land.drive(w.x, w.z), 0f) + 1.5f && !Land.onPier(w.x, w.z) || w.y < 0.3f || w.water(w.x, w.z) > w.y + 0.3f) return;
        int o = (crumbs - 1) * 3;
        if (crumbs > 0) {
            float dx = w.x - crumb[o], dz = w.z - crumb[o + 2];
            if (dx * dx + dz * dz < 0.5f) return;
        }
        if (crumbs == CRUMBS) eat(1);
        o = crumbs++ * 3;
        crumb[o] = w.x;
        crumb[o + 1] = w.y;
        crumb[o + 2] = w.z;
    }

    private void eat(int n) {
        System.arraycopy(crumb, n * 3, crumb, 0, (crumbs - n) * 3);
        crumbs -= n;
    }

    private boolean rides;
    private final float[] body = new float[5], cage = new float[3];

    /** The car on whose roof it is; how long it has been leaping up there or down, from where. */
    private Cars.Car on;
    private float hop = 9f, hopX, hopY, hopZ;
    private boolean downward;

    /** Up on a car's roof behind the brum, if it was near; off it again when the brum is off. */
    private boolean roofed(float dt) {
        if (w.cars == null) return false;
        Pup p = pup;
        Cars.Car c = w.cars.riding;
        float dx = w.x - p.x, dz = w.z - p.z, d = (float) Math.sqrt(dx * dx + dz * dz);
        if (on == null) {
            if (c == null || d > 10f) return false;
            on = c;
            leap(false);
        } else if (!downward && c != on && (w.feet.state != Foot.AIR && d > 0.5f || d > 14f || !w.foot)) leap(true);
        hop += dt;
        p.sit += ((hop < 0.6f ? 0f : 1f) - p.sit) * Math.min(1f, dt * 6f);
        p.leap = hop < HOP ? 1f : 0f;
        p.nod = hop < 0.6f ? 0f : 0.2f;
        p.wag = 0.7f;
        p.blown = Math.min(1f, on.v / 9f);
        p.look = p.swim = p.pitch = p.roll = p.run = 0f;
        pace = 0f;
        crumbs = 0;
        if (downward && hop >= HOP) {
            on = null;
            p.leap = 0f;
        }
        p.pose();
        return true;
    }

    private static final float HOP = 0.42f;

    private void leap(boolean down) {
        downward = down;
        hop = 0f;
        hopX = pup.x;
        hopY = pup.y;
        hopZ = pup.z;
    }

    /** The cars have gone on by a frame: it with its own. */
    void carry() {
        if (on == null || carried) return;
        Pup p = pup;
        // behind the brum or before it, where the roof has more room
        float s = M4.sin(on.yaw), c = M4.cos(on.yaw), v = (w.z - on.z) * c - (w.x - on.x) * s, k = Math.min(1f, hop / HOP);
        if (!downward) {
            // and to the side of its legs, to be seen
            float u = (w.x - on.x) * c + (w.z - on.z) * s;
            if (w.cars.riding == on) {
                seat = v > 0.75f ? v - 0.85f : Math.min(1.2f, Math.max(v, -0.2f) + 0.62f);
                if (Math.abs(u) > 0.12f || aside == 0f) aside = u > 0f ? -0.42f : 0.42f;
            }
            float x = on.x - seat * s + aside * c, z = on.z + seat * c + aside * s, y = on.y + Carriage.DIMS[on.kind][3] + on.dip;
            p.x = hopX + (x - hopX) * k;
            p.z = hopZ + (z - hopZ) * k;
            p.y = hopY + (y - hopY) * k + 1.9f * k * (1f - k);
            p.yaw += (float) Math.IEEEremainder(on.yaw - p.yaw, 2 * Math.PI) * 0.2f;
        } else {
            // down to its own right, onto the pavement's side
            float side = Carriage.DIMS[on.kind][1] + 0.7f;
            if (hop < 0.03f) { hopToX = hopX + side * c; hopToZ = hopZ + side * s; }
            p.x = hopX + (hopToX - hopX) * k;
            p.z = hopZ + (hopToZ - hopZ) * k;
            p.y = hopY + (Solid.floor(hopToX, hopToZ, hopY - 0.6f) - hopY) * k + 1.2f * k * (1f - k);
        }
    }

    private float seat, aside, hopToX, hopToZ;

    /** Its own way after the brum: runs up, sits, looks up; does not climb, does not swim out again. */
    private void follow(float dt) {
        if (carried) return;
        Pup p = pup;
        shook += dt;
        p.shake = shook < 1.3f ? M4.sin(3.1416f * shook / 1.3f) : 0f;
        p.wet = Math.max(w.mood == World.STORM ? 0.5f : 0f, p.wet - dt * 0.008f);
        p.leap = p.crouch = 0f;
        if (w.foot && w.feet.state == Foot.LIFT) {
            // into the cage with the brum, if it was close behind; up sitting
            w.lift.corner(cage);
            float ax = cage[0] - p.x, az = cage[2] - p.z, a = (float) Math.sqrt(ax * ax + az * az);
            if (a < 7f && (rides || Math.abs(cage[1] - p.y) < 3.5f)) {
                rides = true;
                float k = Math.min(1f, dt * 7f);
                p.x += ax * k;
                p.z += az * k;
                p.y = cage[1];
                p.yaw += (float) Math.IEEEremainder((a > 0.25f ? (float) Math.atan2(ax, -az) : w.lift.outward()) - p.yaw, 2 * Math.PI) * k;
                p.run += ((a > 0.25f ? 1f : 0f) - p.run) * Math.min(1f, dt * 8f);
                p.phase += dt * (a > 0.25f ? 16f : 0f);
                p.sit += ((a > 0.25f ? 0f : 1f) - p.sit) * Math.min(1f, dt * 5f);
                p.nod = 0.3f;
                p.wag = 0.6f;
                p.look = p.swim = p.pitch = p.roll = 0f;
                crumbs = 0;
                pace = 0f;
                p.pose();
                return;
            }
        }
        rides = false;
        if (roofed(dt)) return;
        drop();
        float dx = w.x - p.x, dz = w.z - p.z, d = (float) Math.sqrt(dx * dx + dz * dz), near = 2.4f;
        boolean go = shook > 1.3f && crumbs > 0 && (p.run > 0.05f ? d > near : d > near + 1.4f);
        if (go) {
            // the last of them it can go straight to, among the next few
            float cx = 0f, cz = 0f;
            for (;;) {
                cx = crumb[0] - p.x;
                cz = crumb[2] - p.z;
                if (cx * cx + cz * cz > 0.8f || crumbs == 1) break;
                eat(1);
                lost = 0f;
            }
            if (cx * cx + cz * cz < 0.04f) go = false;
            else { dx = cx; dz = cz; }
            lost += dt;
            // no way on, or left far behind: there, when no one is looking
            float ex = p.x - w.eyeX, ez = p.z - w.eyeZ, seen = ex * M4.sin(w.eyeYaw) - ez * M4.cos(w.eyeYaw);
            if (lost > 2.5f && (seen < 0f || d > 18f)) {
                p.x = crumb[0];
                p.y = crumb[1];
                p.z = crumb[2];
                lost = 0f;
            }
        }
        float want = go ? Math.min(11.8f, 1.2f + (d - near) * 1.5f) : 0f;
        pace += (want - pace) * Math.min(1f, dt * 5f);
        p.run += (Math.min(1f, pace / 2.6f) - p.run) * Math.min(1f, dt * 8f);
        float to = (float) Math.atan2(dx, -dz), turn = (float) Math.IEEEremainder(to - p.yaw, 2 * Math.PI);
        if (go || Math.abs(turn) > 0.9f) p.yaw += turn * Math.min(1f, dt * (go ? 5f : 2f));
        body[0] = p.x + M4.sin(p.yaw) * pace * dt;
        body[1] = p.z - M4.cos(p.yaw) * pace * dt;
        Solid.keepOut(body, 0.22f, p.y + 0.25f, p.y + 0.6f);
        float g = Solid.floor(body[0], body[1], p.y + 0.4f);
        if (g > 0.15f && g > p.y - 0.9f) {
            p.x = body[0];
            p.z = body[1];
            p.y += (g - p.y) * Math.min(1f, dt * 14f);
        }
        p.phase += dt * (7f + 3f * pace) * (pace > 0.25f ? 1f : 0f);
        rests = go ? 0f : rests + dt;
        p.sit += ((rests > 1.6f && shook > 2f ? 1f : 0f) - p.sit) * Math.min(1f, dt * 4f);
        float up = (float) Math.atan2(w.foot ? 1.9f : 1f, Math.max(d, 0.8f));
        p.look += ((go ? 0f : Math.max(-1f, Math.min(1f, turn))) - p.look) * Math.min(1f, dt * 4f);
        p.nod += ((go ? 0f : Math.min(0.55f, up * 0.8f)) - p.nod) * Math.min(1f, dt * 3f);
        p.wag = go ? 0.35f : 0.8f;
        p.blown += ((go ? 0.5f : 0.1f) - p.blown) * Math.min(1f, dt * 4f);
        p.swim = p.pitch = p.roll = 0f;
        p.pose();
    }

    private float pace, rests;

    // ---- at the vets' ----

    private static final float HAND_LONG = 21f, CUT = 0.45f, UP = 2.7f, SPOKE = 6.0f;
    // from where they wait to the door and in: so far out from it, so far aside
    private static final float[][] VET_IN = {{1.9f, -0.35f}, {0.9f, 0f}, {-2.7f, 0f}}, OWNER_IN = {{2.2f, 0.25f}, {0.9f, 0f}, {-2.7f, 0f}};
    private final float[] o2 = new float[2];
    private int greeted, vetAt, ownAt;
    private float there, shutAt;
    /** How far the vets' door stands open, 0 to 1. */
    float door;

    /** Whether the brum is before the vets' door, on its feet, the puppy with it. */
    private boolean arrived() {
        if (w.folk == null || !w.foot || w.feet.state != Foot.GROUND || !free()) return false;
        Quarter.before(2.6f, 0f, o2);
        float dx = w.x - o2[0], dz = w.z - o2[1];
        return dx * dx + dz * dz < 7f * 7f && Math.abs(w.y - w.folk[0].y) < 1.4f;
    }

    /** Those by the door look out for it up and down the street, not at whoever comes: small figures in the rain. */
    private void wait(float dt) {
        for (int i = 0; i < 2; i++) {
            Folk f = w.folk[i];
            float ex = f.x - w.eyeX, ez = f.z - w.eyeZ;
            if (f.gone || ex * ex + ez * ez > 90f * 90f) continue;
            f.stoop += (0f - f.stoop) * Math.min(1f, dt * 3f);
            float a = Quarter.vetsYaw + (i == 0 ? -1.25f + 0.2f * M4.sin(w.time * 0.17f) : 1.25f + 0.45f * M4.sin(w.time * 0.23f));
            f.live(dt, f.x + M4.sin(a) * 5f, f.z - M4.cos(a) * 5f);
        }
    }

    /** How high the ground, the steps and the floor within are there. */
    private float under(Folk f, float x, float z) {
        float out = (x - Quarter.vetsX) * M4.sin(Quarter.vetsYaw) - (z - Quarter.vetsZ) * M4.cos(Quarter.vetsYaw);
        return out < 0.12f ? Quarter.vetsY : Solid.floor(x, z, f.y + 0.5f);
    }

    private int goes(Folk f, float[][] way, int at, float dt, float fast) {
        Quarter.before(way[at][0], way[at][1], o2);
        if (f.walk(dt, o2[0], o2[1], fast) && at < way.length - 1) at++;
        f.y += (under(f, f.x, f.z) - f.y) * Math.min(1f, dt * 9f);
        return at;
    }

    /**
     * Filmed: a cut; the puppy off to its own, who is down to meet it. Then up, the vet holds the
     * door, and all of them go in, seen from behind; it closes on them. The brum stands by, and nods.
     */
    private void hand(float dt) {
        Pup p = pup;
        Folk vet = w.folk[0], own = w.folk[1];
        if (t < CUT) {
            dark = Math.max(dark, Math.min(1f, t / (CUT - 0.1f)));
            wait(dt);
            follow(dt);
            greeted = vetAt = ownAt = 0;
            shutAt = 0f;
            return;
        }
        if (greeted == 0) {
            greeted = 1;
            Quarter.before(5.6f, -0.55f, o2);
            w.put(o2[0], o2[1], Quarter.vetsYaw + 3.1416f + 0.12f);
            w.feet.place();
            Quarter.before(8.2f, 1.5f, o2);
            p.x = o2[0];
            p.z = o2[1];
            p.y = Land.drive(p.x, p.z);
            p.yaw = Quarter.vetsYaw + 3.1416f;
            p.run = 1f;
            p.sit = 0f;
            pace = 5f;
        }
        dark = Math.max(0f, 1f - (t - CUT) / 0.45f);
        float with = greeted >= 2 ? t - there : 0f, s = t - CUT;
        boolean in = with > SPOKE;
        // straight to its own, a leap at the last of it; then in at the heels
        if (in) {
            o2[0] = own.x - M4.sin(own.yaw) * 0.85f + M4.cos(own.yaw) * 0.22f;
            o2[1] = own.z + M4.cos(own.yaw) * 0.85f + M4.sin(own.yaw) * 0.22f;
        } else Quarter.before(3.62f, 0.86f, o2);
        float dx = o2[0] - p.x, dz = o2[1] - p.z, d = (float) Math.sqrt(dx * dx + dz * dz), near = in ? 0.12f : 0.25f;
        float want = d > near ? Math.min(5.2f, (in ? 0.7f : 1.1f) + d * 2.2f) : 0f;
        pace += (want - pace) * Math.min(1f, dt * 7f);
        float look = d > 0.3f ? (float) Math.atan2(dx, -dz) : in ? own.yaw : (float) Math.atan2(own.x - p.x, -(own.z - p.z));
        p.yaw += (float) Math.IEEEremainder(look - p.yaw, 2 * Math.PI) * Math.min(1f, dt * 7f);
        float go = d > near ? Math.min(d, pace * dt) : 0f;
        p.x += (in ? dx / Math.max(d, 1e-3f) : M4.sin(p.yaw)) * go;
        p.z += (in ? dz / Math.max(d, 1e-3f) : -M4.cos(p.yaw)) * go;
        if (d < 0.35f && greeted == 1) {
            greeted = 2;
            there = t;
            voice(0, p.x, p.z, 1.2f);
            w.hearts.add(liked ? 0 : 50000, 60);
            liked = true;
        }
        float hop = with > 0f && with < 1.5f ? Math.abs(M4.sin(with * 6.28f)) : 0f;
        float ground = in ? own.y + (under(own, p.x, p.z) - own.y) : Land.drive(p.x, p.z);
        p.y += (ground - p.y) * Math.min(1f, dt * 14f);
        float low = p.y;
        p.y += 0.16f * hop;
        p.leap = 0.5f * hop;
        p.run += (Math.min(1f, pace / 2.6f) - p.run) * Math.min(1f, dt * 8f);
        p.phase += dt * (7f + 3f * pace) * (pace > 0.25f ? 1f : 0f);
        p.sit += ((with > 2.0f && !in ? 1f : 0f) - p.sit) * Math.min(1f, dt * 5f);
        p.wag = 1f;
        p.nod += ((with > 0f && !in ? 0.42f : 0f) - p.nod) * Math.min(1f, dt * 4f);
        p.look = p.shake = p.crouch = p.swim = p.pitch = p.roll = 0f;
        p.blown = 0.2f;
        p.pose();
        p.y = low;
        next -= dt;
        if (next < 0f) { next = 1.3f; if (with < UP) voice(0, p.x, p.z, 0.8f); }
        // down to meet it; up; and in, after the vet
        if (with < UP) {
            own.stoop += ((s > 0.25f ? 0.92f : 0f) - own.stoop) * Math.min(1f, dt * 3.2f);
            own.live(dt, p.x, p.z);
        } else if (with < SPOKE) {
            // up, and to the giant: two words
            own.stoop += (0f - own.stoop) * Math.min(1f, dt * 4.5f);
            own.live(dt, w.x, w.z);
            float s0 = with - UP - 0.5f, s1 = SPOKE - 0.15f - with;
            if (s0 > 0f && s1 > 0f) says("found", own.x, own.y + 1.70f, own.z, Math.min(1f, Math.min(s0 * 5f, s1 * 4f)));
        } else ownAt = goes(own, OWNER_IN, ownAt, dt, 1.35f);
        if (with < 1.7f) vet.live(dt, own.x, own.z); else vetAt = goes(vet, VET_IN, vetAt, dt, 1.3f);
        boolean all = ownAt == 2 && Math.hypot(p.x - Quarter.vetsX, p.z - Quarter.vetsZ) > 1.7 && inside(p.x, p.z) && inside(own.x, own.z);
        if (all && shutAt == 0f) shutAt = t;
        door += ((shutAt > 0f ? 0f : with > 1.7f ? 1f : 0f) - door) * Math.min(1f, dt * (shutAt > 0f ? 4.5f : 3f));
        if (greeted == 2 && with > SPOKE - 0.9f) { greeted = 3; w.feet.nod(); }
        shot(s, with);
        if (t > HAND_LONG || shutAt > 0f && t > shutAt + 1.7f) {
            if (greeted < 2) {
                // touched past the best of it: it has been done all the same
                w.hearts.add(liked ? 0 : 50000, 60);
                liked = true;
            }
            settle();
            to(!rode && duty() != null && duty().state == Duty.STANDS ? CALLED : OVER);
        }
    }

    private static boolean inside(float x, float z) { return (x - Quarter.vetsX) * M4.sin(Quarter.vetsYaw) - (z - Quarter.vetsZ) * M4.cos(Quarter.vetsYaw) < -1.0f; }

    /** Its horn, and a look at it over the brum's shoulder. */
    private void called(float dt) {
        if (rang == 0 && t > 0.35f) { rang = 1; w.cars.horns++; }
        if (rang == 1 && t > 0.95f) { rang = 2; w.cars.horns++; }
        Cars.Car c = duty().car;
        float k = ease(t / 6f);
        lens = 0.80f - 0.06f * k;
        Quarter.before(8.3f - 0.5f * k, 3.4f - 0.9f * k, o2);
        look(o2[0], w.folk[0].post[3] + 0.5f > -90f ? Quarter.vetsY + 1.35f : c.y + 1.7f, o2[1], c.x, c.y + 1.25f, c.z);
        cam = film;
        if (t > HORN + 0.1f && written >= 1f) rang = 0;
    }

    private int rang;

    private void ride(float dt) {
        Duty d = duty();
        w.hearts.drift(0.45f);
        if (d.state == Duty.TAKES || d.state == Duty.HOMES) {
            float[] c = d.state == Duty.TAKES ? d.film() : d.trip();
            System.arraycopy(c, 0, film, 0, 5);
            lens = d.lens;
            cam = film;
            return;
        }
        d.off();
        w.hearts.add(rode ? 0 : 20000, 40);
        rode = true;
        dark = Math.max(dark, 0.6f);
        to(HOME);
        round = !w.house.slept && !w.hunt.done;
        arrived(dt);
    }

    // the round of the rooms, once: whether it goes on
    private boolean round;

    /** Before the house: shown all of it, from the pavement to the roof; then a look from the one who drove. */
    private void arrived(float dt) {
        if (round) {
            w.hearts.drift(0.5f);
            if (w.house.shows(t, film)) dark = t < 0.3f ? dark : 0.75f;
            lens = 1f;
            cam = film;
            if (t < House.ROUND) return;
            round = false;
            t = 0f;
            dark = 0.7f;
        }
        float[] c = duty().window();
        System.arraycopy(c, 0, film, 0, 5);
        lens = duty().lens;
        cam = film;
    }

    /** The camera of it: from down the street, all of them before the white house; then from behind the giant, who sees them in. */
    private void shot(float s, float with) {
        float y = w.folk[0].post[3] + 0.5f, k;
        if (with < 2.6f) {
            k = ease(s / 4.6f);
            lens = 0.72f;
            Quarter.before(9.3f - 0.7f * k, 5.0f - 1.0f * k, o2);
            float x = o2[0], z = o2[1];
            Quarter.before(4.15f, -0.1f, o2);
            look(x, y + 1.45f, z, o2[0], y + 1.85f, o2[1]);
        } else {
            k = ease((with - 2.6f) / 8f);
            lens = 0.74f - 0.06f * k;
            Quarter.before(11.0f - 0.9f * k, 1.35f - 0.3f * k, o2);
            float x = o2[0], z = o2[1];
            Quarter.before(1.0f, 0.15f, o2);
            look(x, y + 2.3f + 0.25f * k, z, o2[0], y + 1.75f, o2[1]);
        }
        film[3] += 0.004f * M4.sin(t * 1.7f);
        film[4] += 0.003f * M4.sin(t * 1.3f + 1f);
        cam = film;
    }

    private void look(float x, float y, float z, float tx, float ty, float tz) {
        float dx = tx - x, dz = tz - z;
        film[0] = x;
        film[1] = Math.max(y, Land.drive(x, z) + 0.4f);
        film[2] = z;
        film[3] = (float) Math.atan2(dx, -dz);
        film[4] = (float) Math.atan2(ty - film[1], Math.sqrt(dx * dx + dz * dz)) - 0.10f;
    }

    /** Indoors, all three, the door shut. */
    private void settle() {
        home = true;
        cam = null;
        dark = door = 0f;
        pup.away = true;
        for (int i = 0; w.folk != null && i < 2; i++) {
            w.folk[i].gone = true;
            w.folk[i].post[4] = -99f;
        }
    }

    /** As it was: they wait at the door again. */
    private void waiting() {
        door = 0f;
        pup.away = false;
        for (int i = 0; w.folk != null && i < 2; i++) {
            Folk f = w.folk[i];
            f.gone = false;
            f.x = f.x0;
            f.z = f.z0;
            f.y = Land.drive(f.x, f.z);
            f.stoop = 0f;
            f.post[4] = f.y + 1.7f;
        }
    }

    /** The ball: after the film, out beyond the puppy, up and down with the waves. */
    private void floats(float dt) {
        ballX = 33f + 2f * M4.sin(w.time * 0.05f);
        ballZ = -236f + 2f * M4.sin(w.time * 0.07f);
        ballY = w.water(ballX, ballZ) + Pup.BALL * 0.45f;
        ballTurn += dt * 0.6f * M4.sin(w.time * 0.7f);
    }
}
