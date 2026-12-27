package com.shumtugle.calasal;

/**
 * How it begins. The name; then, filmed: a wind on the beach, a ball, a puppy after it, the ball
 * blown into the waves and the puppy in after it. Then the first message, and the job itself: to
 * the machine by the landing, out to the puppy, slowly up to it, and back ashore with it; then up
 * into the town with the puppy at the heels, to the vets' white house, where someone waits for it.
 * All of it may be skipped at any moment; the puppy then goes where the brum goes, until it is home.
 */
final class Prologue {
    static final int TITLE = 0, CHASE = 1, CALL = 2, GO = 3, BACK = 4, ASHORE = 5, WAY = 6, HAND = 7, GIVEN = 8, OVER = 9;
    /** The town calls: the bell, and the camera looks where the trouble is, so long before the words. */
    static final float LOOK = 5.2f;
    private static final float TITLE_LONG = 4.2f, CHASE_LONG = 21.5f;
    // the ball's way over the sand and into the sea: when, x, z
    private static final float[][] BALL_WAY = {{-2f, 90f, -26f}, {0f, 78f, -27f}, {2.5f, 66.5f, -29f}, {5f, 55f, -32.5f}, {7.5f, 45.5f, -37f}, {9f, 41f, -40.6f}, {10.2f, 38.6f, -44.6f}, {12f, 36.5f, -50f}, {16f, 31.5f, -59f}, {24f, 25f, -76f}};
    private static final float LAG = 1.25f, STOP = 10.1f, JUMP = 13.6f;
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
    private boolean paid;
    float heardPan, heardLoud;
    private float next, moved, wasX, wasZ, ridden, bolt = 6f, shook = 9f, wander;
    private boolean mounted, set;
    private final float[] film = new float[5], by = new float[16], one = new float[16];

    Prologue(World w) { this.w = w; }

    void begin() {
        w.mood(World.STORM);
        w.release();
        w.stand(-52f, -9.5f, -0.62f);
        carried = ballKept = mounted = home = false;
        moved = ridden = 0f;
        shook = 9f;
        to(TITLE);
    }

    private void to(int s) {
        step = s;
        t = 0f;
        written = 0f;
        cam = null;
        if (s == CALL || s == ASHORE || s == HAND || s == GIVEN) w.release();
        if (s == CALL) w.eye.cut();
        if (s == GO) {
            wasX = w.x;
            wasZ = w.z;
        }
    }

    /** Whether the one who plays has the brum in hand now. */
    boolean free() { return !reading && !w.room.open && (step == GO || step == BACK || step == WAY || step == OVER); }

    /** Whether it is being filmed: nothing but the picture. */
    boolean filmed() { return step == TITLE || step == CHASE; }

    /** A touch when it is not the brum's to hear: on with it. */
    void touch() {
        if (reading) {
            reading = false;
            return;
        }
        if (t < 0.45f) return;
        if (step == TITLE) to(CHASE);
        else if (step == CHASE) { float d = dark; to(CALL); dark = Math.max(d, 0.6f); }
        else if (step == CALL && t < LOOK) t = LOOK;
        else if (step == HAND) {
            // on to its end, everyone where they would be
            if (t < HAND_LONG - 0.4f) t = Math.max(t, HAND_LONG - 0.4f);
        } else if (step == CALL || step == ASHORE || step == GIVEN) {
            if (written < 1f) written = 1f;
            else to(step == CALL ? GO : step == ASHORE ? WAY : OVER);
        }
    }

    /** The button beside the others: past what is left of it; or, when it is over, all of it again. */
    void button() {
        if (step == OVER) { begin(); return; }
        if (step < GO) { to(GO); dark = 0f; return; }
        if (step == HAND || step == GIVEN) { settle(); to(OVER); return; }
        if (step >= ASHORE) { to(OVER); return; }
        carried = false;
        if (!w.foot || w.feet.state != Foot.GROUND) w.landing();
        beside();
        to(OVER);
    }

    /** The text on the screen now, by its name; null, none. And the line at the foot of it. */
    String card() { return reading ? about() : step == CALL && t > LOOK ? "call" : step == ASHORE ? "ashore" : step == GIVEN ? "given" : null; }

    /** Whether the puppy is still to be brought to the vets': on the job, or after, on a walk. */
    private boolean leads() { return step == WAY || step == OVER && !home && w.folk != null; }

    // the sign over the way there, going from place to place; and what is left of the way past it, in meters
    private final float[] led = new float[3];
    private float ledX = Float.NaN;
    float further;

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

    /** What the job is now, by its text's name. */
    String about() { return step >= ASHORE ? "ashore" : "call"; }

    /** The sign over the goal touched: what the job is, once more. */
    void again() {
        if (step != GO && step != BACK && !leads() || reading) return;
        reading = true;
        written = 1f;
        w.release();
    }

    String hint() {
        if (free() && !w.foot && w.aground > 0f) return "hint.aground";
        if (step == GO) {
            if (w.foot && w.feet.state != Foot.SWIM) return moved < 5f ? "hint.walk" : w.mayRide() ? "hint.mount" : "hint.machine";
            if (w.foot) return null;
            float d = away();
            if (d < 26f && Math.abs(w.speed) > 5.5f) return "hint.slow";
            if (d < 9f) return "hint.near";
            return ridden < 6f ? "hint.ride" : null;
        }
        if (leads()) {
            // which way to go: up from the shore; at the second crossing, to the right
            if (t < 7f) return step == WAY ? "hint.way" : "hint.vets";
            float dx = w.x + 35f, dz = w.z - 138f;
            return dx * dx + dz * dz < 22f * 22f ? "hint.turn" : null;
        }
        if (step != BACK) return null;
        if (!w.foot && Math.abs(w.x - Land.MOOR_X) < 7f && Math.abs(w.z - Land.MOOR_Z) < 8f) return "hint.leave";
        return t < 6f ? "hint.back" : null;
    }

    /** Where to: its place into o; what sign stands over it (0 the puppy, 1 the machine, 2 the shore); -1, nowhere. */
    int goal(float[] o) {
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
        further = 0f;
        if (leads()) {
            toVets();
            System.arraycopy(led, 0, o, 0, 3);
            return 0;
        }
        return -1;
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
            dark = Math.max(1f - t / 1.3f, ease((t - CHASE_LONG + 1.1f) / 1f));
            chase(dt);
            if (t > CHASE_LONG) to(CALL);
        } else {
            dark = Math.max(0f, dark - dt * 0.9f);
            if (step == CALL) call(dt);
            if (step == CALL && t > LOOK || step == ASHORE || step == GIVEN) written = Math.min(1f, written + dt / (step == CALL ? 5f : 3.6f));
            if (step == GO) go(dt);
            else if (step == CALL) adrift(dt);
            if (carried) aboard(dt);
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
            else if (home) stays(dt);
            else if (step >= ASHORE) {
                follow(dt);
                if ((step == WAY || step == OVER) && arrived()) to(HAND);
            }
        }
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
            p.wet = 0f;
            sands(dt, pv);
        } else {
            gx = STOP_X;
            gz = STOP_Z;
            p.run += (0f - p.run) * Math.min(1f, dt * 7f);
            way(t, p2);
            float to = (float) Math.atan2(p2[0] - gx, -(p2[1] - gz)), after = t - STOP - LAG;
            p.yaw += (to - p.yaw) * Math.min(1f, dt * 5f);
            // after the ball; back at whoever is not there; after the ball again
            p.look = -0.9f * ease((after - 0.7f) / 0.35f) * (1f - ease((after - 1.35f) / 0.3f));
            p.nod = 0.14f - 0.10f * ease((after - 0.7f) / 0.35f);
            p.blown = 0.85f;
            p.crouch = ease((t - JUMP + 0.55f) / 0.45f);
            p.wag = 0.15f + 0.6f * p.crouch;
            float j1 = (t - JUMP) / 0.55f, j2 = (t - JUMP - 0.62f) / 0.55f;
            if (j1 > 0f) {
                float a1 = Math.min(1f, j1), a2 = Math.max(0f, Math.min(1f, j2)), on = Math.max(0f, t - JUMP - 1.17f);
                gx = STOP_X - 0.9f * a1 - 1.0f * a2 - 0.62f * on;
                gz = STOP_Z - 2.6f * a1 - 2.7f * a2 - 1.55f * on;
                p.look = 0f;
                p.crouch *= 1f - Math.min(1f, j1 * 5f);
                float arc = a1 < 1f ? M4.sin(3.1416f * a1) : a2 > 0f && a2 < 1f ? 0.8f * M4.sin(3.1416f * a2) : 0f;
                p.leap = Math.min(1f, arc * 2.2f);
                p.pitch = 0.45f * (a1 < 1f ? M4.cos(3.1416f * a1) : a2 > 0f && a2 < 1f ? M4.cos(3.1416f * a2) : 0f);
                p.swim = j2 > 1f ? Math.min(1f, (j2 - 1f) * 3f) : 0f;
                p.wet = Math.min(1f, Math.max(0f, j1 - 0.9f) * 1.5f);
                height = 0.55f * arc;
                if (j1 >= 1f && splashes == 0) { splashes = 1; w.spray.burst(gx, w.water(gx, gz), gz, 0.30f); whines++; heardLoud = 0f; voice(0, gx, gz, 0.9f); }
                if (j2 >= 1f && splashes == 1) { splashes = 2; w.spray.burst(gx, w.water(gx, gz), gz, 0.42f); }
            }
        }
        if (t < JUMP) { height = 0f; splashes = 0; }
        p.x = gx;
        p.z = gz;
        ground(p, height);
        next -= dt;
        if (next < 0f) {
            next = t < 9f ? 1.1f + 0.7f * Noise.hash((int) (t * 7f), 1, 9) : 1.9f;
            voice(t > STOP + LAG && t < JUMP ? 1 : 0, p.x, p.z, 1f);
        }
        p.pose();
        film();
    }

    private float height;
    private int splashes;

    /** Its height: on the sand, or as deep in the water as it floats. */
    private void ground(Pup p, float up) {
        float g = Solid.floor(p.x, p.z, up + 9f < p.y ? p.y : Land.ground(p.x, p.z) + 0.3f), sea = w.water(p.x, p.z);
        float floats = sea - 0.33f;
        p.y = Math.max(g, floats) + up;
        if (floats > g + 0.02f && p.leap < 0.5f) p.swim = Math.max(p.swim, Math.min(1f, (floats - g) * 6f));
        if (p.swim > 0.4f) {
            float e = 0.35f, fx = M4.sin(p.yaw), fz = -M4.cos(p.yaw);
            p.pitch = 0.6f * tilt(w.water(p.x + fx * e, p.z + fz * e) - w.water(p.x - fx * e, p.z - fz * e), 2 * e);
            p.roll = 0.5f * tilt(w.water(p.x - fz * e, p.z + fx * e) - w.water(p.x + fz * e, p.z - fx * e), 2 * e);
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
        } else if (t < JUMP - 0.2f) {
            // from behind, from up the beach: it has stopped, the sea goes on
            lens = 0.68f;
            float k = ease((t - 9.6f) / (JUMP - 9.8f));
            at(STOP_X + 5.2f - 0.9f * k, 1.75f - 0.15f * k, STOP_Z + 9.0f - 1.0f * k, STOP_X - 0.6f, 0.75f, STOP_Z - 2.5f);
        } else {
            // from the side: in it goes; and up, and back: so small a head, so much sea
            lens = 0.66f;
            float k = ease((t - JUMP + 0.2f) / 7.6f);
            at(STOP_X + 7.0f + 3.0f * k, 1.35f + 4.6f * k, STOP_Z + 3.4f + 2.2f * k, Noise.mix(STOP_X - 1.5f, p.x - 1.0f, k), 0.5f - 0.2f * k, Noise.mix(STOP_Z - 2.0f, p.z - 2.0f, k));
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
        if (rung < 3 && t > 0.25f + 1.55f * rung) {
            rung++;
            bells++;
        }
        if (t > LOOK + 1f) { cam = null; return; }
        // there in a long breath, a while over it, and back
        float out = ease((t - 0.7f) / 1.9f) * (1f - ease((t - LOOK + 0.5f) / 1.4f));
        float x = w.eye.x, y = w.eye.y, z = w.eye.z, dx = pup.x - x, dz = pup.z - z, d = (float) Math.sqrt(dx * dx + dz * dz);
        float to = (float) Math.atan2(dx, -dz), turn = (float) Math.IEEEremainder(to - w.eye.yaw, 2 * Math.PI), go = Math.max(0f, d - 12f) / d * out;
        film[0] = x + dx * go;
        film[2] = z + dz * go;
        film[1] = Math.max(Noise.mix(y, 4.2f, out) + 9f * out * (1f - out), w.water(film[0], film[2]) + 1.4f);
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
        p.z = -196f - 22f * Math.min(1f, wander / 90f) + 2.0f * M4.sin(wander * 0.07f + 1f) + shoveZ;
        p.yaw = 3.14f + 0.5f * M4.sin(wander * 0.23f);
        p.look = 0.6f * M4.sin(wander * 0.6f);
        p.nod = 0.12f;
        ground(p, 0f);
        p.pose();
        next -= dt;
        if (next < 0f) {
            next = 2.4f + 2f * Noise.hash((int) (wander * 9f), 2, 9);
            voice(Noise.hash((int) (wander * 9f), 4, 9) < 0.3f ? 1 : 0, p.x, p.z, 1.3f);
        }
    }

    private float shoveX, shoveZ;

    private void go(float dt) {
        if (w.foot) moved += (float) Math.sqrt((w.x - wasX) * (w.x - wasX) + (w.z - wasZ) * (w.z - wasZ)) + Math.abs(w.feet.spin) * dt;
        else ridden += dt;
        wasX = w.x;
        wasZ = w.z;
        adrift(dt);
        float dx = pup.x - w.x, dz = pup.z - w.z, d = away();
        boolean wet = w.foot ? w.feet.state == Foot.SWIM : w.afloat > 0.5f;
        if (wet && d < (w.foot ? 1.9f : 2.6f) && Math.abs(w.speed) < 4.6f) {
            carried = true;
            voice(0, pup.x, pup.z, 1f);
            shook = -1.2f;
            w.hearts.add(liked ? 0 : 10000, 26);
            to(BACK);
            return;
        }
        // come at too fast, it is carried aside on the bow wave
        if (!w.foot && Math.abs(w.speed) >= 4.6f && d < 2.3f) {
            shoveX += dx / Math.max(d, 0.1f) * (2.3f - d);
            shoveZ += dz / Math.max(d, 0.1f) * (2.3f - d);
        }
        shoveX *= (float) Math.exp(-dt * 0.15f);
        shoveZ *= (float) Math.exp(-dt * 0.15f);
    }

    /** With the brum: on the nose of the machine, or on a stone shoulder. */
    private void aboard(float dt) {
        Pup p = pup;
        shook += dt;
        p.x = p.y = p.z = p.yaw = p.pitch = p.roll = p.run = p.swim = p.leap = p.crouch = 0f;
        p.sit = 1f;
        p.shake = shook > 0f && shook < 1.1f ? M4.sin(3.1416f * shook / 1.1f) : 0f;
        p.wet = Math.max(0.25f, 1f - Math.max(0f, shook) * 0.02f);
        p.look = 0.55f * M4.sin(w.time * 0.43f) * (0.5f + 0.5f * M4.sin(w.time * 0.17f));
        p.nod = 0.05f;
        p.blown = Math.min(1f, 0.25f + Math.abs(w.speed) / 16f);
        p.wag = 0.45f;
        p.pose();
        if (w.foot && w.brum != null) {
            M4.place(one, -0.27f, 1.60f, 0.02f, 0f, 0f, 0f);
            for (int i = 0; i < 12; i++) one[i] /= Brum.SIZE;
            M4.mul(by, w.brum.put[4], one);
        } else {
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
        pup.wet = 0.8f;
    }

    // where the brum went, every so far, for the puppy to come after: round corners, up steps
    private static final int CRUMBS = 128;
    private final float[] crumb = new float[CRUMBS * 3];
    private int crumbs;
    private float lost;

    private void drop() {
        if (!w.foot || w.feet.state != Foot.GROUND || w.y > Math.max(Land.drive(w.x, w.z), 0f) + 1.5f && !Land.onPier(w.x, w.z) || w.y < 0.3f) return;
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

    private final float[] body = new float[5];

    /** Its own way after the brum: runs up, sits, looks up; does not climb, does not swim out again. */
    private void follow(float dt) {
        if (carried) return;
        Pup p = pup;
        shook += dt;
        p.shake = shook < 1.3f ? M4.sin(3.1416f * shook / 1.3f) : 0f;
        p.wet = Math.max(0f, p.wet - dt * 0.02f);
        p.leap = p.crouch = 0f;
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

    private static final float HAND_LONG = 9.2f, CUT = 0.45f;
    private final float[] o2 = new float[2];
    private int greeted;

    /** Whether the brum is at the vets' door, on its feet, the puppy with it. */
    private boolean arrived() {
        if (w.folk == null || !w.foot || w.feet.state != Foot.GROUND || !free()) return false;
        Quarter.before(2.6f, 0f, o2);
        float dx = w.x - o2[0], dz = w.z - o2[1];
        return dx * dx + dz * dz < 4.6f * 4.6f && Math.abs(w.y - w.folk[0].y) < 1.2f;
    }

    /** Those by the door: they look down the street; at whoever comes near. */
    private void wait(float dt) {
        for (int i = 0; i < 2; i++) {
            Folk f = w.folk[i];
            float dx = w.x - f.x, dz = w.z - f.z, ex = f.x - w.eyeX, ez = f.z - w.eyeZ;
            if (ex * ex + ez * ez > 90f * 90f) continue;
            boolean near = dx * dx + dz * dz < 12f * 12f;
            f.stoop += (0f - f.stoop) * Math.min(1f, dt * 3f);
            float a = Quarter.vetsYaw + (i == 0 ? 0.12f : 0.75f * M4.sin(w.time * 0.21f));
            if (near) f.live(dt, w.x, w.z); else f.live(dt, f.x + M4.sin(a) * 5f, f.z - M4.cos(a) * 5f);
        }
    }

    /** Filmed: a cut; the puppy off to its own, who is down on her heels to meet it; the brum stands by, and nods. */
    private void hand(float dt) {
        Pup p = pup;
        Folk vet = w.folk[0], own = w.folk[1];
        if (t < CUT) {
            dark = Math.max(dark, Math.min(1f, t / (CUT - 0.1f)));
            wait(dt);
            follow(dt);
            greeted = 0;
            return;
        }
        if (greeted == 0) {
            greeted = 1;
            Quarter.before(5.6f, -0.55f, o2);
            w.put(o2[0], o2[1], Quarter.vetsYaw + 3.1416f + 0.22f);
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
        // the puppy: straight to her, a leap at the last of it, round her knees, then down on its tail
        Quarter.before(3.62f, 0.86f, o2);
        float dx = o2[0] - p.x, dz = o2[1] - p.z, d = (float) Math.sqrt(dx * dx + dz * dz), s = t - CUT;
        float want = d > 0.25f ? Math.min(5.2f, 1.1f + d * 2.2f) : 0f;
        pace += (want - pace) * Math.min(1f, dt * 7f);
        float look = d > 0.3f ? (float) Math.atan2(dx, -dz) : (float) Math.atan2(own.x - p.x, -(own.z - p.z));
        p.yaw += (float) Math.IEEEremainder(look - p.yaw, 2 * Math.PI) * Math.min(1f, dt * 7f);
        p.x += M4.sin(p.yaw) * pace * dt * (d > 0.25f ? 1f : 0f);
        p.z -= M4.cos(p.yaw) * pace * dt * (d > 0.25f ? 1f : 0f);
        if (d < 0.35f && greeted == 1) {
            greeted = 2;
            there = t;
            voice(0, p.x, p.z, 1.2f);
            w.hearts.add(liked ? 0 : 50000, 60);
            liked = true;
        }
        float with = greeted >= 2 ? t - there : 0f, hop = with > 0f && with < 1.5f ? Math.abs(M4.sin(with * 6.28f)) : 0f;
        p.y = Land.drive(p.x, p.z) + 0.16f * hop;
        p.leap = 0.5f * hop;
        p.run += (Math.min(1f, pace / 2.6f) - p.run) * Math.min(1f, dt * 8f);
        p.phase += dt * (7f + 3f * pace) * (pace > 0.25f ? 1f : 0f);
        p.sit += ((with > 2.1f ? 1f : 0f) - p.sit) * Math.min(1f, dt * 4f);
        p.wag = 1f;
        p.nod += ((with > 0f ? 0.42f : 0f) - p.nod) * Math.min(1f, dt * 4f);
        p.look = with > 2.6f ? 0.5f * M4.sin(with * 1.3f) : 0f;
        p.shake = p.crouch = p.swim = p.pitch = p.roll = 0f;
        p.blown = 0.2f;
        p.pose();
        next -= dt;
        if (next < 0f) { next = 1.3f; if (with < 3f) voice(0, p.x, p.z, 0.8f); }
        // she goes down to it; the vet turns to look
        own.stoop += ((s > 0.25f && t < HAND_LONG + 1f ? 0.92f : 0f) - own.stoop) * Math.min(1f, dt * 3.2f);
        own.live(dt, p.x, p.z);
        vet.live(dt, with > 1.2f && with < 4.6f ? p.x : w.x, with > 1.2f && with < 4.6f ? p.z : w.z);
        if (greeted == 2 && with > 3.4f) { greeted = 3; w.feet.nod(); }
        shot(s);
        if (t > HAND_LONG) {
            if (greeted < 2) {
                // touched past the best of it: it has been done all the same
                w.hearts.add(liked ? 0 : 50000, 60);
                liked = true;
                settle();
            }
            home = true;
            cam = null;
            to(GIVEN);
        }
    }

    private float there;

    /** The camera of it: from down the street, all of them before the white house; then from beside the door, past her, the giant over them. */
    private void shot(float s) {
        float y = w.folk[0].y, k;
        if (s < 4.3f) {
            k = ease(s / 4.6f);
            lens = 0.70f;
            Quarter.before(8.9f - 0.7f * k, 5.3f - 1.0f * k, o2);
            float x = o2[0], z = o2[1];
            Quarter.before(4.15f, -0.1f, o2);
            look(x, y + 1.35f, z, o2[0], y + 1.85f, o2[1]);
        } else {
            k = ease((s - 4.3f) / 4.6f);
            lens = 0.72f;
            Quarter.before(1.3f, 4.6f - 0.5f * k, o2);
            float x = o2[0], z = o2[1];
            Quarter.before(4.2f, 0.1f, o2);
            look(x, y + 1.15f + 0.25f * k, z, o2[0], y + 1.75f, o2[1]);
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

    /** Everyone where the end of it leaves them. */
    private void settle() {
        home = true;
        cam = null;
        dark = 0f;
        Quarter.before(3.62f, 0.86f, o2);
        pup.x = o2[0];
        pup.z = o2[1];
        pup.y = Land.drive(pup.x, pup.z);
        pup.run = pup.leap = 0f;
        pup.sit = 1f;
    }

    /** The puppy with its own: sits by the door, looks at who comes, is glad of the brum. */
    private void stays(float dt) {
        Pup p = pup;
        float dx = w.x - p.x, dz = w.z - p.z, d = (float) Math.sqrt(dx * dx + dz * dz);
        float turn = (float) Math.IEEEremainder((d < 14f ? (float) Math.atan2(dx, -dz) : Quarter.vetsYaw) - p.yaw, 2 * Math.PI);
        if (Math.abs(turn) > 0.8f) p.yaw += turn * Math.min(1f, dt * 1.6f);
        p.look += (Math.max(-1f, Math.min(1f, turn)) - p.look) * Math.min(1f, dt * 3f);
        p.nod += ((d < 5f ? 0.3f : 0.05f) - p.nod) * Math.min(1f, dt * 3f);
        p.wag = d < 9f ? 0.9f : 0.2f;
        p.sit += (1f - p.sit) * Math.min(1f, dt * 3f);
        p.run = p.leap = p.crouch = p.swim = p.pitch = p.roll = p.shake = 0f;
        p.blown = 0.1f;
        p.wet = Math.max(0f, p.wet - dt * 0.02f);
        p.y = Land.drive(p.x, p.z);
        p.pose();
    }

    /** The ball: after the film, out beyond the puppy, up and down with the waves. */
    private void floats(float dt) {
        ballX = 33f + 2f * M4.sin(w.time * 0.05f);
        ballZ = -236f + 2f * M4.sin(w.time * 0.07f);
        ballY = w.water(ballX, ballZ) + Pup.BALL * 0.45f;
        ballTurn += dt * 0.6f * M4.sin(w.time * 0.7f);
    }
}
