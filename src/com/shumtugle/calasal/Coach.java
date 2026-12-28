package com.shumtugle.calasal;

/**
 * Leads by the hand through the first story: few things, one at a time, each said once. A line at
 * the top of the picture, where no thumb is; a hand that shows it; a ring round the button or the
 * sign that is meant, which stays when the line has gone. Whoever does it before being told is told
 * no more. It never holds anything up.
 */
final class Coach {
    // what the hand does; what the light falls on
    static final int NONE = 0, HOLD = 1, SIDES = 2, UP = 5, TAP = 6, LOOK = 7;
    static final int BUTTON = 1, SIGN = 2, OFFER = 5;

    private static final int RUN = 0, JUMP = 1, HOP = 2, WHERE = 3, MOUNT = 4, GAS = 5, NEAR = 6, SHORE = 7, LEAVE = 8, AGROUND = 9, SWIM = 10, VETS = 11, BED = 12, DOOR = 13, SOFA = 14, MANY = 15;
    private static final String[] LINES = {"run", "jump", "hop", "where", "mount", "gas", "near", "shore", "leave", "aground", "swim", "vets", "bed", "door", "sofa"};
    private static final int[] HANDS = {SIDES, UP, UP, LOOK, TAP, HOLD, NONE, LOOK, TAP, TAP, NONE, LOOK, TAP, TAP, TAP};
    private static final int[] LIGHTS = {0, 0, SIGN, SIGN, BUTTON, 0, 0, SIGN, BUTTON, BUTTON, 0, SIGN, OFFER, OFFER, OFFER};
    /** How long a line stays, if what it says is not done before. */
    private static final float SAID = 7f;

    private final World w;
    private final boolean[] known = new boolean[MANY], said = new boolean[MANY];
    private int now = -1, step = -1;
    /** How long this one has been told. */
    float t;
    private boolean leapt;
    private float gone, turned, lastX, lastZ, lastYaw, benchX;
    private final float[] o = new float[3];

    Coach(World w) { this.w = w; }

    void begin() {
        java.util.Arrays.fill(known, false);
        java.util.Arrays.fill(said, false);
        now = step = -1;
        t = gone = turned = 0f;
        leapt = false;
    }

    /** The line for it, by its name; null, nothing is to be told, or it has been. */
    String line() { return now < 0 || !fresh || t > (now == RUN ? 60f : now == HOP ? 14f : SAID) ? null : "coach." + LINES[now]; }

    // whether the line up now is there for the first time
    private boolean fresh;

    int hand() { return now < 0 || HANDS[now] != TAP && !fresh ? NONE : HANDS[now]; }

    int light() { return now < 0 || HANDS[now] == LOOK && (!fresh || t > SAID) ? NONE : LIGHTS[now]; }

    /** The bench one is to get up on: its place into o; false, that is not the matter now. */
    boolean hops(float[] o) {
        if (now != HOP) return false;
        o[0] = benchX;
        o[1] = Land.WALK + 1.7f;
        o[2] = Land.PARAPET + 3.2f;
        return true;
    }

    /** It has been done: those who watch are pleased. */
    private void learned(int k) {
        if (known[k]) return;
        known[k] = true;
        if (HANDS[k] != LOOK && HANDS[k] != NONE) w.hearts.add(0, 4);
    }

    void update(float dt) {
        Prologue q = w.tale;
        if (step != q.step) {
            step = q.step;
            lastX = w.x;
            lastZ = w.z;
            lastYaw = w.yaw;
        }
        if (!q.free()) { now = -1; return; }
        float dx = w.x - lastX, dz = w.z - lastZ, d = (float) Math.sqrt(dx * dx + dz * dz);
        if (d < 3f) gone += d;
        if (w.down) turned += Math.abs((float) Math.IEEEremainder(w.yaw - lastYaw, 2 * Math.PI));
        lastX = w.x;
        lastZ = w.z;
        lastYaw = w.yaw;
        int next = q.step == Prologue.GO ? w.foot ? walk() : ride() : q.step == Prologue.BACK ? w.foot ? -1 : back() : q.step == Prologue.WAY ? way() : after();
        if (next != now) {
            now = next;
            t = gone = turned = 0f;
            fresh = now >= 0 && !said[now];
            if (now >= 0) said[now] = true;
        }
        t += dt;
        if (now == HOP && w.feet.state == Foot.AIR) {
            // a bench is narrow: whoever leaps for it comes down on it
            float bx = benchX - w.x, bz = Land.PARAPET + 3.2f - w.z, off = (float) Math.sqrt(bx * bx + bz * bz), k = Math.min(1f, dt * 7f);
            if (off < 3.2f && w.y > Land.WALK + 0.5f) {
                w.x += bx * k;
                w.z += bz * k;
                w.speed *= 1f - k;
            }
        }
    }

    /** On foot to the machine: a run with a turn, a leap, up on a bench, the sign; then along to it, and on. */
    private int walk() {
        if (w.mayRide()) return MOUNT;
        if (w.feet.state == Foot.SWIM) return SWIM;
        // out on the pier it is too late for the benches
        boolean street = w.z > Land.PARAPET - 1.2f;
        // long enough to be read, however quickly it is done
        if (!known[RUN]) { if (t > 2.4f && (gone > 5f && turned > 0.3f || gone > 13f)) learned(RUN); else return RUN; }
        leapt |= now == JUMP && w.feet.state == Foot.AIR;
        if (!known[JUMP] && street) { if (now == JUMP && (leapt && t > 2.4f && w.feet.state != Foot.AIR || t > 11f)) learned(JUMP); else return JUMP; }
        if (!known[HOP] && street) {
            if (now != HOP) benchX = bench(w.x + 9f * M4.sin(w.yaw));
            float dx = w.x - benchX, dz = w.z - Land.PARAPET - 3.2f;
            if (now == HOP && w.feet.state == Foot.GROUND && w.y > Land.WALK + 0.4f && dx * dx + dz * dz < 4f || now == HOP && (t > 15f || dx * dx + dz * dz > 26f * 26f)) learned(HOP); else return HOP;
        }
        if (!known[WHERE]) { if (now == WHERE && t > 5.5f) learned(WHERE); else return WHERE; }
        return -1;
    }

    /** The nearest of the benches along the promenade to a place ahead; none stands before the pier. */
    private static float bench(float x) {
        float best = 1e9f, at = 0f;
        for (float b = Land.TOWN_EAST + 16f; b < 128f; b += 24f) if (Math.abs(b) > 8f && Math.abs(b - Land.PIER_X) > 6f && Math.abs(b - x) < best) { best = Math.abs(b - x); at = b; }
        return at;
    }

    /** On the machine to the puppy: away; and once close, gently. */
    private int ride() {
        learned(MOUNT);
        if (w.aground > 0f) return AGROUND;
        float dx = w.tale.pup.x - w.x, dz = w.tale.pup.z - w.z;
        if (dx * dx + dz * dz < 42f * 42f) return NEAR;
        if (!known[GAS]) { if (now == GAS && t > 3.5f && Math.abs(w.speed) > 4f) learned(GAS); else return GAS; }
        return -1;
    }

    /** Back with it: where the shore is, and off at the landing. */
    private int back() {
        if (w.tale.moored()) return LEAVE;
        if (w.aground > 0f) return AGROUND;
        // first the leap aboard, with nothing over it
        if (w.tale.t < 1.3f) return -1;
        if (!known[SHORE]) { if (now == SHORE && t > 5.5f) learned(SHORE); else return SHORE; }
        return -1;
    }

    /** Up into the town after the sign. */
    private int way() {
        if (!known[VETS]) { if (now == VETS && t > 6f) learned(VETS); else return VETS; }
        return -1;
    }

    /** The first evening: the signs that are there to be touched. */
    private int after() {
        if (w.offer.what == Offer.PICKUP && w.offer.car != null && w.offer.car.duty && w.tale.waits()) return BED;
        if (!w.tale.tired()) return -1;
        return w.offer.what == Offer.HOUSE ? DOOR : w.offer.what == Offer.SOFA ? SOFA : -1;
    }
}
