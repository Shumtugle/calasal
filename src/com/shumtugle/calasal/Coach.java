package com.shumtugle.calasal;

/**
 * Leads by the hand through the first story: one thing at a time, a line that says it, a hand that
 * shows it, a light on the button or the sign that is meant. The next comes when this one has been
 * done, not when so many seconds are over; whoever does it before being told is told no more. It
 * never holds anything up.
 */
final class Coach {
    // what the hand does; what the light falls on
    static final int NONE = 0, HOLD = 1, SIDES = 2, LIFT = 3, DOWN = 4, UP = 5, TAP = 6, LOOK = 7;
    static final int BUTTON = 1, SIGN = 2, COMPASS = 3, PAUSE = 4, OFFER = 5;

    private static final int RUN = 0, TURN = 1, STOP = 2, WHERE = 3, FOLLOW = 4, MOUNT = 5, SWIM = 6, GAS = 7, STEER = 8, PAW = 9, AIM = 10, BRAKE = 11, NEAR = 12,
        SHORE = 13, HOMEWARD = 14, NORTH = 15, SLOWER = 16, BERTH = 17, LEAVE = 18, WADE = 19, VETS = 20, JUMP = 21, STILL = 22, AGROUND = 23, BED = 24, DOOR = 25, SOFA = 26, MANY = 27;
    private static final String[] LINES = {"run", "turn", "stop", "where", "follow", "mount", "swim", "gas", "steer", "paw", "aim", "brake", "near",
        "shore", "homeward", "north", "slower", "berth", "leave", "wade", "vets", "jump", "still", "aground", "bed", "door", "sofa"};
    private static final int[] HANDS = {HOLD, SIDES, LIFT, LOOK, NONE, TAP, NONE, HOLD, SIDES, LOOK, SIDES, DOWN, NONE,
        LOOK, SIDES, LOOK, DOWN, NONE, TAP, NONE, LOOK, UP, LOOK, TAP, TAP, TAP, TAP};
    private static final int[] LIGHTS = {0, 0, 0, SIGN, 0, BUTTON, 0, 0, 0, SIGN, 0, 0, 0,
        SIGN, 0, COMPASS, 0, 0, BUTTON, 0, SIGN, 0, PAUSE, BUTTON, OFFER, OFFER, OFFER};

    private final World w;
    private final boolean[] known = new boolean[MANY];
    private int now = -1, step = -1;
    /** How long this one has been told. */
    float t;
    private float gone, turned, aimed, held, lastX, lastZ, lastYaw, from;
    private final float[] o = new float[3];

    Coach(World w) { this.w = w; }

    void begin() {
        java.util.Arrays.fill(known, false);
        now = step = -1;
        t = gone = turned = aimed = held = 0f;
    }

    /** The line for it, by its name; null, nothing is to be told. */
    String line() { return now < 0 ? null : "coach." + LINES[now]; }

    int hand() { return now < 0 ? NONE : HANDS[now]; }

    int light() { return now < 0 ? NONE : LIGHTS[now]; }

    /** It has been done: those who watch are pleased. */
    private void learned(int k) {
        if (known[k]) return;
        known[k] = true;
        if (HANDS[k] != LOOK && HANDS[k] != NONE) w.hearts.add(0, 4);
    }

    /** How far aside of straight ahead the goal is; how far off. */
    private float aside, far;

    private void goal() {
        if (w.tale.goal(o) < 0) { aside = far = 0f; return; }
        float dx = o[0] - w.x, dz = o[2] - w.z;
        far = (float) Math.sqrt(dx * dx + dz * dz);
        aside = Math.abs((float) Math.IEEEremainder(Math.atan2(dx, -dz) - w.yaw, 2 * Math.PI));
    }

    void update(float dt) {
        Prologue q = w.tale;
        if (step != q.step) {
            step = q.step;
            gone = turned = aimed = held = 0f;
            lastX = w.x;
            lastZ = w.z;
            lastYaw = w.yaw;
        }
        if (!q.free()) { now = -1; return; }
        float dx = w.x - lastX, dz = w.z - lastZ, d = (float) Math.sqrt(dx * dx + dz * dz);
        if (d < 3f) gone += d;
        if (w.down) { turned += Math.abs((float) Math.IEEEremainder(w.yaw - lastYaw, 2 * Math.PI)); held += dt; }
        lastX = w.x;
        lastZ = w.z;
        lastYaw = w.yaw;
        goal();
        aimed = aside < 0.30f ? aimed + dt : 0f;
        int next = q.step == Prologue.GO ? w.foot ? walk() : ride() : q.step == Prologue.BACK ? w.foot ? wade() : back() : q.step == Prologue.WAY ? way() : after();
        if (next != now) {
            now = next;
            t = 0f;
            from = far;
            gone = turned = held = 0f;
        }
        t += dt;
    }

    /** On foot to the machine: a run, a turn, a stop, the sign; then along to it, and up. */
    private int walk() {
        if (w.feet.state == Foot.SWIM) return SWIM;
        if (w.mayRide()) return MOUNT;
        if (!known[RUN]) { if (now == RUN && gone > 4f) learned(RUN); else return RUN; }
        if (!known[TURN]) { if (now == TURN && turned > 0.4f) learned(TURN); else return TURN; }
        if (!known[STOP]) { if (now == STOP && (!w.down && Math.abs(w.speed) < 0.6f || t > 14f)) learned(STOP); else return STOP; }
        if (!known[WHERE]) { if (now == WHERE && (t > 5.5f || t > 2f && from - far > 9f)) learned(WHERE); else return WHERE; }
        return FOLLOW;
    }

    /** On the machine to the puppy: the paw, away, a turn, the brake, and close. */
    private int ride() {
        if (known[MOUNT] || now == MOUNT) learned(MOUNT);
        if (w.aground > 0f) return AGROUND;
        float v = Math.abs(w.speed);
        if (far < 60f) return v > (now == BRAKE ? 5.0f : 6.5f) && aside < 1.8f ? BRAKE : far < 34f ? NEAR : aside > 0.5f ? AIM : NEAR;
        if (now == BRAKE) learned(BRAKE);
        if (!known[PAW]) { if (now == PAW && (t > 5f || t > 3f && v > 3f)) learned(PAW); else return PAW; }
        if (!known[GAS]) { if (v > 3f && (now != GAS || held > 1f)) learned(GAS); else return GAS; }
        if (!known[STEER]) { if (now == STEER && turned > 0.45f) learned(STEER); else return STEER; }
        if (!known[AIM]) { if (now == AIM && aimed > 1f) learned(AIM); else return AIM; }
        // off again some other way: shown once more
        return aside > (now == AIM ? 0.30f : 0.95f) ? AIM : -1;
    }

    /** Back with it: where the shore is, round to it, the compass, the brake, and off. */
    private int back() {
        float v = Math.abs(w.speed);
        if (Math.abs(w.x - Land.MOOR_X) < 7f && Math.abs(w.z - Land.MOOR_Z) < 8f) return v > 6.5f ? SLOWER : LEAVE;
        if (w.aground > 0f) return AGROUND;
        if (far < 55f) return v > (now == SLOWER ? 5.0f : 6.5f) && aside < 1.8f ? SLOWER : BERTH;
        if (!known[SHORE]) { if (now == SHORE && t > 4.5f) learned(SHORE); else return SHORE; }
        if (!known[HOMEWARD]) { if (now == HOMEWARD && aimed > 1f) learned(HOMEWARD); else return HOMEWARD; }
        if (!known[NORTH]) { if (now == NORTH && t > 5.5f) learned(NORTH); else return NORTH; }
        return aside > (now == HOMEWARD ? 0.30f : 0.95f) ? HOMEWARD : -1;
    }

    private int wade() { return w.feet.state == Foot.SWIM || w.y < 0.35f ? WADE : -1; }

    /** Up into the town: the sign goes along the streets; the compass, if there was no time for it on the water; a leap; where all stands still. */
    private int way() {
        if (!known[VETS]) { if (now == VETS && t > 6f) learned(VETS); else return VETS; }
        if (!known[NORTH]) { if (now == NORTH && t > 5.5f) learned(NORTH); else return NORTH; }
        // not on the pier: there it would be into the water
        if (!known[JUMP]) { if (now == JUMP && (w.feet.state == Foot.AIR || t > 12f)) learned(JUMP); else if (now == JUMP || w.z > -14f) return JUMP; else return -1; }
        if (!known[STILL]) { if (now == STILL && t > 5.5f) learned(STILL); else return STILL; }
        return -1;
    }

    /** The first evening: the signs that are there to be touched. */
    private int after() {
        if (q() == Offer.PICKUP && w.offer.car != null && w.offer.car.duty && w.tale.waits()) return BED;
        if (!w.tale.tired()) return -1;
        return q() == Offer.HOUSE ? DOOR : q() == Offer.SOFA ? SOFA : -1;
    }

    private int q() { return w.offer.what; }
}
