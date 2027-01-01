package com.shumtugle.calasal;

/**
 * The brum on foot. The finger held: off at a run, picking up; let go, a stop in a step or two.
 * Moved aside, the brum turns by just as much as the finger moved, at once: the hand has the way,
 * not a wheel. Standing, a move aside turns it where it stands. A flick up, or a tap of a second
 * finger: a jump; again in the air, a higher one; again, a beat of the arms. A flick down at a run:
 * a slide. High over what is below, the arms go out and the fall becomes a glide. A ladder is taken
 * by running at it, by standing at its foot, by its sign, or out of the air; the way up is then the
 * brum's own affair, until a flick: off it, up or down. Deep water is swum.
 */
final class Foot {
    static final int GROUND = 0, AIR = 1, SWIM = 2, CLIMB = 3, LIFT = 4;
    static final float GRAVITY = 22f, JUMP = 8.6f, LEAP = 12.8f, SINK = 3.2f, BEAT = 7.5f, GLIDE_ABOVE = 4f, STEP = 0.42f, TALL = 2.1f;
    /** How fast a run is, how it picks up (a share of what is wanting, a second), how it stops (m/s a second). */
    static final float RUN = 11.5f, PICK_UP = 1.1f, BRAKE = 12f;
    // the finger, in parts of the hand's reach on the glass: how far it goes for a quarter turn; how still is still
    private static final float QUARTER = 1.18f, STILL = 0.086f;
    // standing, the finger down: held still so long, off; moved aside first, a turn on the spot, and only
    // held on so long off; let go, on for so long yet, so that the thumb may be set down again
    private static final float STILL_GO = 0.15f, TURN_GO = 0.45f, GRACE = 0.3f, SLIDE_LONG = 0.9f;
    private static final int BEATS = 1;
    private static final float SWIM_TOP = 3.4f, WADE = 2.6f, CLIMB_UP = 3.2f, LATE = 0.2f, DEEP = 1.35f, LOW = 0.36f;

    private final World w;
    int state;
    /** How long in this state; how high over what is below; how hard the last landing was, fading. */
    float since, above, landed;
    boolean gliding;
    private float vy, stepT, jumpFrom, offEdge = 9f, beatAt = 9f, strokes, pulls, landT = 9f;
    private boolean boosted;
    private int beats;
    /** What it goes over unasked: so high; how long it has run on the spot against something. */
    private static final float HOP = 1.9f;
    private float stuck;
    /** Before a lamp, a trunk, the end of a wall: which way one steps aside, how much longer. */
    private float past, pastT;
    /** Where one was the last time: a car that is leant on gives one back what one made. */
    private float wasX, wasZ;
    private float[] ladder;
    // off a ladder: how long ago; how long it has stood at the foot of one; led to one: to which, for how long
    private float letGoT = 9f, stoodBy, ledT;
    // led somewhere and something in the way: for how long, and where it was
    private float balked, balkX, balkZ;
    private float[] ledTo;
    // or led along a way of its own: x, z, x, z; which of them is next
    private float[][] way;
    private int wayAt;
    // dropped off one on purpose: not taken again in this fall, until the finger is set down anew
    private boolean shy;
    static final float GRAB = 1.3f, AGAIN = 0.8f, STAND_BY = 0.35f;
    /** How many times a ladder was taken hold of; whoever plays the sound of it asks. */
    int clangs;
    // the finger down and the brum still standing: for how long, how far aside it went; how long since it was let go
    private boolean standing;
    private float downFor, aside, upFor = 9f, wasYaw, slides = 9f;
    /** How fast it turns where it stands, 0 to 1. */
    float spin;
    private float freeX, freeZ;
    private final float[] at = new float[5];

    Foot(World w) { this.w = w; }

    /** Set down here, still. */
    void place() {
        vy = spin = landed = 0f;
        slides = upFor = 9f;
        wasYaw = w.yaw;
        gliding = boosted = false;
        beats = 0;
        ladder = ledTo = null;
        stoodBy = 0f;
        letGoT = 9f;
        since = 0f;
        state = GROUND;
        w.y = Solid.floor(w.x, w.z, w.y + STEP);
        float sea = w.water(w.x, w.z);
        if (sea - w.y > DEEP) {
            state = SWIM;
            w.y = sea - LOW;
        }
    }

    /** Carried, sitting: nothing of its own is done. */
    static final int SITS = 5;

    void sits() {
        ledTo = null;
        ladder = null;
        to(SITS);
    }

    /** The roof last stood on, before the leap; -1 none. */
    private int from = -1;

    private void to(int s) {
        if (s == AIR) from = Solid.roofAt(w.x, w.z, w.y);
        state = s;
        since = 0f;
    }

    /** The finger comes down. */
    void press() {
        if (state == SITS) return;
        if (state == LIFT) w.lift.skip();
        ledTo = null;
        shy = false;
        downFor = aside = 0f;
        standing = state == GROUND && w.speed < 1f;
    }

    /** The finger moves aside by so much: the brum turns by as much, there and then. */
    void turn(float by) {
        if (state == CLIMB || state == LIFT) return;
        if (state == SITS) {
            if (w.wheeled()) return;
            if (w.cars != null && w.cars.fare.on()) w.cars.fare.turn(by); else if (w.house.sits) w.house.turn(by);
            return;
        }
        w.yaw += by / QUARTER * 1.5708f;
        aside += Math.abs(by);
    }

    /** The finger lifted. */
    void lift() { upFor = standing ? 9f : 0f; }

    /** Down on one side at a run, and on a little way so. */
    void slide() {
        if (state == LIFT) return;
        if (state == CLIMB) {
            letGo(0f, 0f);
            shy = true;
            return;
        }
        if (state == GROUND && w.speed > 3f && slides > SLIDE_LONG) slides = 0f;
    }

    /** Up; in the air, on up; that spent, a beat of the arms. */
    void jump() {
        if (state == LIFT || state == SITS) return;
        if (state == SWIM) {
            // out of the water as far as the waist: enough for a low edge
            to(AIR);
            vy = 7.2f;
            jumpFrom = w.y;
            boosted = true;
            gliding = false;
            return;
        }
        if (state == CLIMB) {
            // off the ladder at a leap: straight back from it, or to the side the finger has gone
            letGo(5.5f, 6.5f);
            return;
        }
        if (state == AIR) {
            if (offEdge < LATE) {
                offEdge = 9f;
                jumpFrom = w.y;
                boosted = false;
                vy = Math.max(vy, JUMP);
            } else if (!boosted) {
                boosted = true;
                vy = Math.max(vy, (float) Math.sqrt(Math.max(0f, LEAP * LEAP - 2f * GRAVITY * Math.max(0f, w.y - jumpFrom))));
                beatAt = 0f;
            } else if (beats < BEATS && beatAt > 0.3f) {
                beats++;
                gliding = true;
                vy = Math.max(vy, BEAT);
                beatAt = 0f;
            }
            return;
        }
        to(AIR);
        jumpFrom = w.y;
        boosted = false;
        offEdge = 9f;
        vy = JUMP;
    }

    /** Off the ladder in the middle of it: so fast away from the wall, so fast up. */
    private void letGo(float away, float up) {
        float aside = w.down ? Math.max(-1.2f, Math.min(1.2f, (w.atX - w.downX) / w.unit * 1.5f)) : 0f;
        w.x -= ladder[4] * 0.4f;
        w.z -= ladder[5] * 0.4f;
        to(AIR);
        vy = up;
        jumpFrom = w.y;
        boosted = false;
        beats = 0;
        if (up > 0f) {
            // turned from the wall, the finger's side of straight away
            w.yaw = wrap(w.yaw + 3.14159f - aside);
            wasYaw = w.yaw;
        }
        w.speed = up > 0f ? away : 0f;
        offEdge = 9f;
        letGoT = 0f;
        ladder = null;
    }

    void step(float dt) {
        w.time += dt;
        letGoT += dt;
        since += dt;
        offEdge += dt;
        beatAt += dt;
        landT += dt;
        landed *= (float) Math.exp(-dt * 5f);
        upFor += dt;
        slides += dt;
        if (w.down) {
            downFor += dt;
            if (state != GROUND || downFor > (aside < STILL ? STILL_GO : TURN_GO)) standing = false;
        }
        boolean runs = w.down ? !standing : upFor < GRACE;
        float turned = Math.abs(wrap(w.yaw - wasYaw));
        wasYaw = w.yaw;
        spin += (Math.min(1f, turned / dt / 2.2f) - spin) * Math.min(1f, dt * 9f);
        if (w.speed < 0.5f) stepT += turned * 0.62f;
        w.steer = 0f;
        w.afloat = 0f;
        w.splash *= (float) Math.exp(-dt * 3f);
        w.wetGlass *= (float) Math.exp(-dt * 0.45f);
        w.rev = 0f;
        w.pitch = w.roll = 0f;

        if (state == SITS) return;
        if (state == CLIMB) {
            // up of itself; pulled down and held, down
            climb(dt, w.down && w.atY - w.downY > 0.35f * w.unit ? -1f : 1f);
            return;
        }
        if (state == LIFT) {
            if (w.lift.ride(dt)) {
                down(GROUND);
                w.y = Solid.floor(w.x, w.z, w.y + STEP);
                freeX = w.x;
                freeZ = w.z;
                wasYaw = w.yaw;
                // a finger held all the way is set down anew
                standing = w.down;
                downFor = aside = 0f;
            }
            if (w.speed > 0f) stepT += dt * Math.max(w.speed / 1.7f, 0.6f);
            return;
        }
        if (ledTo != null) runs = lead(dt) || runs;

        // the pace; in the air it is kept
        if (slides < SLIDE_LONG && state == GROUND) w.speed = Math.max(w.speed - 3f * dt, 2f);
        else if (runs) w.speed += (Math.min(Council.in(w.x, w.y, w.z) ? Council.papers(w.x, w.y, w.z) ? 3.6f : 6.2f : Odeon.in(w.x, w.y, w.z) ? 5.6f : RUN, w.heat.top()) - w.speed) * Math.min(1f, dt * PICK_UP);
        else if (state != AIR) w.speed = Math.max(0f, w.speed - BRAKE * dt);
        if (state == SWIM) w.speed = Math.min(w.speed, SWIM_TOP);
        else if (state == GROUND && w.speed > WADE && w.water(w.x, w.z) - w.y > 0.5f) w.speed += (WADE - w.speed) * Math.min(1f, dt * 6f);
        w.vx = M4.sin(w.yaw) * w.speed;
        w.vz = -M4.cos(w.yaw) * w.speed;
        if (pastT > 0f) {
            pastT -= dt;
            if (state == GROUND && w.down) {
                w.vx += M4.cos(w.yaw) * past * 4f;
                w.vz += M4.sin(w.yaw) * past * 4f;
            }
        }
        float px = w.x, pz = w.z;
        at[0] = w.x + w.vx * dt;
        at[1] = w.z + w.vz * dt;
        // on a stair the body comes up after the feet: what is a step and what a wall is asked from where they stand
        float stood = state == GROUND ? Math.max(w.y, Solid.floor(px, pz, w.y + STEP)) : w.y;
        Solid.keepOut(at, 0.6f, stood + STEP, w.y + TALL);
        // no farther than the machine may go; and what rises too high to step up onto is a wall
        at[0] = Math.max(at[1] > 47f && at[0] > Cape.INNER ? -440f : Cape.FAR + 20f, Math.min(Land.WEST, at[0]));
        edge(at);
        at[1] = Math.max(at[0] < Land.CAPE ? Cape.SOUTH + 4f : World.LINE_Z, at[1]);
        float g = Solid.floor(at[0], at[1], stood + STEP);
        if (Land.drive(at[0], at[1]) > w.y + STEP + 0.5f) {
            at[0] = px;
            at[1] = pz;
            g = Solid.floor(px, pz, w.y + STEP);
        }
        if (at[4] > 0f && Solid.inside(at[0], at[1], w.y + STEP, w.y + TALL)) {
            // squeezed between two things: back where there was room; no room there either, up
            at[0] = px;
            at[1] = pz;
            if (Solid.inside(px, pz, w.y + STEP, w.y + TALL)) {
                float dx = freeX - px, dz = freeZ - pz;
                if (dx * dx + dz * dz < 36f) {
                    // the head under something the ground rises to: back to where one last stood free
                    at[0] = freeX;
                    at[1] = freeZ;
                } else w.y += 3f * dt;
            }
            g = Solid.floor(at[0], at[1], w.y + STEP);
        } else if (at[4] == 0f) {
            freeX = at[0];
            freeZ = at[1];
        }
        // a roof come at from beside it is a wall as far up as its slope; under it already, up through it
        float over = Solid.tiles(at[0], at[1], w.y + STEP);
        if (over == over) {
            float here = Solid.tiles(px, pz, w.y + STEP);
            if (here == here) {
                w.y = here;
                if (state == AIR) down(GROUND);
                at[0] = px;
                at[1] = pz;
            } else {
                // along it, if there is a way along it
                float n = Solid.tiles(at[0], pz, w.y + STEP), e = Solid.tiles(px, at[1], w.y + STEP);
                if (n != n) at[1] = pz; else if (e != e) at[0] = px; else { at[0] = px; at[1] = pz; }
            }
            g = Solid.floor(at[0], at[1], w.y + STEP);
        }
        w.x = at[0];
        w.z = at[1];
        if (take(dt)) return;
        if (state == GROUND && w.lift.take()) {
            ledTo = null;
            way = null;
            to(LIFT);
            w.lift.begin();
            w.speed = 0f;
            return;
        }
        float made = (float) Math.sqrt((w.x - px) * (w.x - px) + (w.z - pz) * (w.z - pz)) / Math.max(dt, 1e-4f);
        if (state != AIR && made < w.speed * 0.6f) w.speed = Math.max(made, w.speed * (1f - 5f * dt));

        // run up against something no higher than the chest, a parapet, a chimney, a low wall: over it by itself
        float hx = w.x - wasX, hz = w.z - wasZ, held = dt * 1.4f;
        wasX = w.x;
        wasZ = w.z;
        stuck = w.down && state == GROUND && ledTo == null && runs && (made < 1.4f || hx * hx + hz * hz < held * held) ? stuck + dt : 0f;
        if (stuck > 0.16f) {
            stuck = 0f;
            float high = 0f;
            for (float d = 0.6f; d < 1.8f && high < STEP * 0.8f; d += 0.12f) high = Math.max(high, Solid.floor(w.x + M4.sin(w.yaw) * d, w.z - M4.cos(w.yaw) * d, w.y + 3f) - w.y);
            if (high > STEP * 0.8f && high < HOP) {
                to(AIR);
                jumpFrom = w.y;
                boosted = false;
                offEdge = 9f;
                vy = (float) Math.sqrt(2f * GRAVITY * (high + 0.35f));
                w.speed = Math.max(w.speed, 5f);
            } else {
                // round it, if there is a way hard by
                for (int i = 0, k = past < 0f ? -1 : 1; i < 2 && pastT <= 0f; i++, k = -k) if (passes(0.7f * k) && passes(1.0f * k) || passes(1.5f * k)) {
                    past = k;
                    pastT = 0.32f;
                }
            }
        }

        // in a cleft too narrow to walk in: up it, hands and feet against its two sides
        cleft = w.down && state != SWIM && at[4] > 0f && made < 1.2f && tight() ? cleft + dt : 0f;
        if (cleft > 0.5f) {
            if (state == GROUND) to(AIR);
            vy = 5f;
            boosted = true;
            gliding = false;
            jumpFrom = w.y;
            clung = 0f;
        } else if ((clung += dt) < 0.5f && state == AIR && out()) return;

        float sea = w.water(w.x, w.z);
        if (state == SWIM) {
            strokes += dt * (0.32f + 0.12f * w.speed);
            w.y += (sea - LOW - w.y) * Math.min(1f, dt * 7f);
            above = 0f;
            if (sea - g < DEEP - 0.15f) to(GROUND);
            return;
        }
        if (state == AIR) {
            vy -= GRAVITY * dt;
            if (gliding && vy < -SINK) vy += (-SINK - vy) * Math.min(1f, dt * 9f);
            float was = w.y;
            w.y += vy * dt;
            if (vy > 0f && Solid.inside(w.x, w.z, w.y + STEP, w.y + TALL)) {
                // the head against something: no higher
                w.y = was;
                vy = 0f;
            }
            // come at a roof's slope from beside it: onto it, not in under the tiles
            int slope = Solid.roofAt(w.x, w.z, w.y);
            float on = slope < 0 ? -9f : Solid.floor(w.x, w.z, w.y + 0.9f);
            if (on > w.y) {
                w.y = was = on;
                if (vy > 0f) vy = Math.min(vy, 3f);
            }
            g = Solid.floor(w.x, w.z, was + 0.05f);
            above = w.y - Math.max(g, sea);
            if (vy < 0f && above > GLIDE_ABOVE) gliding = true;
            if (sea - g > DEEP && w.y < sea - LOW) {
                w.splash = Math.min(1f, 0.35f - vy * 0.09f);
                w.spray.burst(0.7f * w.splash);
                down(SWIM);
            } else if (vy <= 0f && w.y <= g) {
                landed = Math.min(1f, -vy / 9f);
                if (w.rain > 0.25f && landed > 0.2f && open()) for (int i = 0; i < 4; i++) w.spray.tread(w.x, w.y, w.z, 2.4f * M4.cos(i * 1.57f), 2.4f * M4.sin(i * 1.57f), w.rain * landed);
                landT = 0f;
                w.y = g;
                int roof = Solid.roofAt(w.x, w.z, w.y);
                w.landed(since, roof >= 0 && from >= 0 && roof != from);
                down(GROUND);
            }
            return;
        }
        above = 0f;
        if (sea - g > DEEP) { to(SWIM); return; }
        if (g < w.y - 0.7f) {
            // off an edge
            to(AIR);
            vy = 0f;
            jumpFrom = w.y;
            boosted = false;
            offEdge = 0f;
            return;
        }
        w.y += (g - w.y) * Math.min(1f, dt * 16f);
        // the feet keep to the ground: the step's pace goes with the way made; the last one is finished, not left in the air
        float step = 1.7f + 2.6f * ease(1.9f, 3.4f, w.speed) + 2.3f * ease(4.8f, 7.6f, w.speed);
        float before = stepT;
        stepT += dt * Math.max(w.speed / step, 1.15f * gait * (1f - ease(0.8f, 2f, w.speed)));
        if (w.rain > 0.25f && state == GROUND && w.speed > 2.5f && (int) (stepT * 2f) != (int) (before * 2f) && open()) {
            // a wet street answers every step
            float side = ((int) (stepT * 2f) & 1) == 0 ? 0.24f : -0.24f, c = M4.cos(w.yaw), s = M4.sin(w.yaw);
            w.spray.tread(w.x + c * side, w.y, w.z + s * side, s * w.speed * 0.45f, -c * w.speed * 0.45f, w.rain * Math.min(1f, w.speed / 9f));
        }
    }

    // how long it is squeezed there; how long ago it last went up so
    private float cleft, clung = 9f;

    /** At the top of a cleft: onto whichever of its sides may be stood on. */
    private boolean out() {
        for (int k = 0; k < 24; k++) {
            float a = w.yaw + (k % 8) * 0.7854f, d = 0.8f + 0.5f * (k / 8), x = w.x + M4.sin(a) * d, z = w.z - M4.cos(a) * d, f = Solid.floor(x, z, w.y + 2.4f);
            if (f < w.y - 1.2f || Solid.inside(x, z, f + STEP, f + TALL)) continue;
            w.x = freeX = x;
            w.z = freeZ = z;
            w.y = f;
            clung = 9f;
            down(GROUND);
            return true;
        }
        return false;
    }

    private final float[] probe = new float[5];

    /** Whether there is nowhere near to stand with room on every side. */
    private boolean tight() {
        int walls = 0;
        for (int k = 0; k < 8; k++) if (Solid.inside(w.x + M4.sin(k * 0.7854f) * 0.95f, w.z + M4.cos(k * 0.7854f) * 0.95f, w.y + STEP, w.y + TALL, false)) walls++;
        if (walls < 3) return false;
        for (int k = 0; k < 16; k++) {
            float a = k * 0.7854f, d = k < 8 ? 0.45f : 1.1f;
            probe[0] = w.x + M4.sin(a) * d;
            probe[1] = w.z + M4.cos(a) * d;
            Solid.keepOut(probe, 0.6f, w.y + STEP, w.y + TALL);
            if (probe[4] == 0f) return false;
        }
        return true;
    }

    /** Whether the sky is over one. */
    private boolean open() { return Hall.by(w.x, w.y + 1f, w.z) == null && !Home.in(w.x, w.y + 1f, w.z) && !Loft.in(w.x, w.y + 1f, w.z) && !Arena.in(w.x, w.y + 1f, w.z) && !Council.in(w.x, w.y + 1f, w.z) && !Odeon.in(w.x, w.y + 1f, w.z); }

    /** Whether there is room for one ahead, so far to the right of straight on. */
    private boolean passes(float turn) {
        float a = w.yaw + turn, d = 1.1f, x = w.x + M4.sin(a) * d, z = w.z - M4.cos(a) * d;
        probe[0] = x;
        probe[1] = z;
        Solid.keepOut(probe, 0.6f, w.y + STEP, w.y + TALL);
        float dx = probe[0] - x, dz = probe[1] - z;
        return dx * dx + dz * dz < 0.06f && Math.abs(Solid.floor(x, z, w.y + STEP) - w.y) < 0.9f;
    }

    /** Where the town is done no farther, one goes along the edge of it. */
    private static void edge(float[] p) {
        float in = Ways.open(p[0], p[1]);
        if (in >= 0f) return;
        float e = 0.4f, gx = Ways.open(p[0] + e, p[1]) - Ways.open(p[0] - e, p[1]), gz = Ways.open(p[0], p[1] + e) - Ways.open(p[0], p[1] - e), l = (float) Math.sqrt(gx * gx + gz * gz) + 1e-5f;
        p[0] += gx / l * Math.min(-in, 1.5f);
        p[1] += gz / l * Math.min(-in, 1.5f);
    }

    private void down(int s) {
        gliding = boosted = shy = false;
        beats = 0;
        vy = 0f;
        to(s);
    }

    /** So far along a ladder's way to its wall, and so far beside it. */
    private float before(float[] l) { return (l[0] - w.x) * l[4] + (l[1] - w.z) * l[5]; }

    private float beside(float[] l) { return Math.abs((w.z - l[1]) * l[4] - (w.x - l[0]) * l[5]); }

    /** A ladder within reach is taken: run at, or stood by for a moment; in the air, come at from anywhere along it. */
    private boolean take(float dt) {
        boolean by = false;
        for (int i = 0; i < Solid.LADDERS.size(); i++) {
            float[] l = Solid.LADDERS.get(i);
            float off = before(l), into = M4.sin(w.yaw) * l[4] - M4.cos(w.yaw) * l[5];
            if (state == AIR) {
                if (shy || letGoT < AGAIN || off < -0.5f || off > GRAB + 0.3f || beside(l) > GRAB || w.y < l[2] - 0.6f || w.y > l[3] - 0.6f || into < 0.3f) continue;
                hold(l);
                return true;
            }
            if (off < -0.4f || off > 1.35f || beside(l) > 0.85f || w.y > l[3] - (state == SWIM ? 0.2f : 1f) || w.y < l[2] - 0.6f || w.y > l[2] + (state == SWIM ? 9f : 1.3f)) continue;
            by = true;
            boolean at = at(l, into);
            if (at || stoodBy > STAND_BY) {
                hold(l);
                return true;
            }
        }
        stoodBy = by && w.speed < 1.2f && letGoT > 1.6f ? stoodBy + dt : 0f;
        return false;
    }

    /** Whether it is being run at. */
    private boolean at(float[] l, float into) { return into > 0.5f && w.speed > 0.5f && (ledTo == null || ledTo == l) && letGoT > 0.3f; }

    private void hold(float[] l) {
        ladder = l;
        ledTo = null;
        pulls = 0f;
        stoodBy = 0f;
        w.speed = 0f;
        vy = 0f;
        gliding = boosted = false;
        beats = 0;
        slides = 9f;
        w.y = Math.max(w.y, l[2]);
        // the finger that brought it here starts afresh: only pulled down from here is it down
        w.downX = w.atX;
        w.downY = w.atY;
        clangs++;
        to(CLIMB);
    }

    /** Which ladder's sign may be touched here: a foot of one in sight, not far, on this level; its place into o. Null, none. */
    float[] offered(float[] o) {
        if (state != GROUND || ledTo != null) return null;
        float best = 16f;
        float[] found = null;
        for (int i = 0; i < Solid.LADDERS.size(); i++) {
            float[] l = Solid.LADDERS.get(i);
            if (Math.abs(w.y - l[2]) > 2.2f) continue;
            float dx = l[0] - w.x, dz = l[1] - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d >= best || d < 0.9f || (w.eyeX - l[0]) * l[4] + (w.eyeZ - l[1]) * l[5] > -0.2f) continue;
            float x = l[0] - l[4] * 0.7f, z = l[1] - l[5] * 0.7f;
            if (Solid.open(w.x, w.y + 1f, w.z, x, l[2] + 1.2f, z, 0.35f) < 0.95f) continue;
            best = d;
            found = l;
            o[0] = x;
            o[1] = l[2] + 2.7f;
            o[2] = z;
        }
        return found;
    }

    /** Whether it goes somewhere by itself now. */
    boolean led() { return ledTo != null; }

    /** Off along a way by itself, to the end of it. */
    void lead(float[][] to) {
        way = to;
        wayAt = 0;
        balked = 0f;
        if (ledTo == null) { ledT = 0f; standing = false; }
        ledTo = new float[]{to[0][0], to[0][1], 0f, 0f, 0f, 0f};
    }

    /** Off to a ladder by itself, and up it. */
    void lead(float[] l) {
        way = null;
        ledTo = l;
        ledT = 0f;
        standing = false;
    }

    /** On the way to it: turned to its foot, slower close by. Whether it still runs. */
    private boolean lead(float dt) {
        ledT += dt;
        float dx = ledTo[0] - ledTo[4] * 0.6f - w.x, dz = ledTo[1] - ledTo[5] * 0.6f - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
        if (way != null && d < (wayAt < way.length - 1 ? 0.75f : 0.35f)) {
            if (++wayAt >= way.length) { ledTo = null; way = null; return false; }
            ledTo[0] = way[wayAt][0];
            ledTo[1] = way[wayAt][1];
            ledT = 0f;
        }
        // off a kerb or over something, it still knows where it was going
        if (ledT > 8f || state != GROUND && !(way != null && state == AIR)) {
            ledTo = null;
            way = null;
            return false;
        }
        // held up by something: over it
        if (way != null && state == GROUND) {
            float bx = w.x - balkX, bz = w.z - balkZ;
            if (bx * bx + bz * bz > 0.25f * 0.25f) { balkX = w.x; balkZ = w.z; balked = 0f; } else balked += dt;
            if (balked > 0.45f) { balked = 0f; jump(); }
        }
        float to = way == null && d < 0.7f ? (float) Math.atan2(ledTo[4], -ledTo[5]) : (float) Math.atan2(dx, -dz);
        float by = wrap(to - w.yaw);
        w.yaw += by * Math.min(1f, dt * 9f);
        w.speed = Math.min(w.speed, Math.max(1.4f, d * 2.4f) * Math.max(0.25f, M4.cos(Math.min(1.4f, Math.abs(by)))));
        return true;
    }

    private void climb(float dt, float go) {
        float[] l = ladder;
        w.steer = 0f;
        w.yaw = (float) Math.atan2(l[4], -l[5]);
        w.x += (l[0] - l[4] * 0.34f - w.x) * Math.min(1f, dt * 9f);
        w.z += (l[1] - l[5] * 0.34f - w.z) * Math.min(1f, dt * 9f);
        float up = go * (go > 0f ? CLIMB_UP : 4.5f) * Math.min(1f, since * 3f);
        w.y += up * dt;
        pulls += up * dt / (Poses.PULL_RISE * Brum.SIZE);
        w.vx = w.vz = 0f;
        above = w.y - l[2];
        if (w.y >= l[3]) {
            // over the edge, onto the roof
            w.x = l[0] + l[4];
            w.z = l[1] + l[5];
            w.y = Solid.floor(w.x, w.z, l[3] + 2f);
            w.speed = 1.2f;
            ladder = null;
            down(GROUND);
        } else if (w.y < l[2]) {
            w.y = l[2];
            ladder = null;
            letGoT = 0f;
            w.x = l[0] - l[4] * 1.2f;
            w.z = l[1] - l[5] * 1.2f;
            down(GROUND);
        }
    }

    private static float wrap(float a) { return (float) Math.IEEEremainder(a, 2 * Math.PI); }

    // the gait as it is seen: the pace it goes by, how much of it there is over standing; what the last pose was of
    private float pace, gait, wasPace;
    private int seen = -1;
    // the weight thrown about: forward, aside, the arms; each on its own spring
    private float bow, bowV, sway, swayV, reach, reachV, push;

    private static float ease(float a, float b, float x) {
        x = Math.max(0f, Math.min(1f, (x - a) / (b - a)));
        return x * x * (3f - 2f * x);
    }

    /** What is heavy goes on when the feet have stopped, and comes back past where it was. */
    private void weigh(float dt) {
        float speed = state == GROUND || state == AIR ? w.speed : 0f, a = Math.max(-14f, Math.min(9f, (speed - wasPace) / Math.max(dt, 1e-3f)));
        wasPace = speed;
        push += (a - push) * Math.min(1f, dt * 14f);
        float on = state == GROUND && slides > SLIDE_LONG ? 1f : 0f, round = wrap(w.yaw - bent) / Math.max(dt, 1e-3f);
        bent = w.yaw;
        roundV += (Math.max(-3f, Math.min(3f, round)) - roundV) * Math.min(1f, dt * 8f);
        // slowing, it leans back against it; stopped, it nods forward, and stands
        float wantBow = on * (push < 0f ? 0.0165f : 0.010f) * push, wantSway = on * roundV * Math.min(1f, w.speed / 8f) * 0.06f, wantReach = on * Math.max(0f, -push) * 0.022f;
        float h = Math.min(dt, 0.05f) / 2f;
        for (int k = 0; k < 2; k++) {
            bowV += ((wantBow - bow) * 74f - bowV * 7.6f) * h;
            bow += bowV * h;
            swayV += ((wantSway - sway) * 60f - swayV * 10f) * h;
            sway += swayV * h;
            reachV += ((wantReach - reach) * 46f - reachV * 5.2f) * h;
            reach += reachV * h;
        }
    }

    /** A nod: with the whole of its weight. */
    void nod() { bowV += 2.4f; }

    private float bent, roundV, beatSeen, spread;

    private static final float[] SEAT_L = {-0.46f, 0.06f, -0.02f}, SEAT_R = {0.17f, 0.10f, -0.40f};

    /** The left arm up and over, with what it throws or brings down. */
    private void cast(Brum b) {
        float t = w.hunt.thrown;
        if (t > 0.62f) return;
        float up = ease(0f, 0.10f, t) * (1f - ease(0.16f, 0.34f, t)), on = ease(0.14f, 0.30f, t) * (1f - ease(0.36f, 0.62f, t));
        b.swing(8, 10, 8, 2.5f * up + 1.1f * on, 0.25f * up);
    }

    /** The figure as it is now, so long after it was last asked. */
    void pose(Brum b, float dt) {
        Moves v = b.moves;
        weigh(dt);
        b.bow = b.sway = b.reach = 0f;
        int what = state == GROUND && slides < SLIDE_LONG ? 9 : state;
        if (what == AIR && seen == AIR && beatAt < beatSeen) b.part(0.14f);
        beatSeen = beatAt;
        if (what != seen) {
            // into the water and the air it goes quickly, out of them with weight
            if (seen >= 0) b.part(what == AIR ? 0.13f : what == 9 ? 0.2f : 0.24f);
            seen = what;
        }
        if (state == SWIM) {
            Poses.swim(v, strokes, b.q, b.p);
            b.done(w.x, w.y, w.z, w.yaw, dt);
            return;
        }
        if (state == SITS && w.rink.on) {
            w.rink.pose(b, dt);
            return;
        }
        if (state == SITS) {
            b.hung(true, dt);
            if (w.wheeled() && w.cars.truck.drives()) {
                Truck c = w.cars.truck;
                Duty.hold(v, -1.4f * c.lead, c.nod, Math.max(-1.1f, Math.min(1.1f, c.car.steer * 2.6f)), b.q, b.p);
                b.set(w.x, w.y + 0.55f, w.z, w.yaw);
                return;
            }
            if (w.recital.sits) { w.recital.pose(b, dt); return; }
            float a = 0.05f * M4.sin(w.time * 0.9f);
            Poses.sit(v, -0.05f + 0.03f * M4.sin(w.time * 1.3f), 1.25f, 1.05f, 0.35f * M4.sin(w.time * 0.43f), 0.05f, SEAT_L, SEAT_R, b.q, b.p);
            cast(b);
            b.sway = a;
            b.done(w.x, w.y + 0.10f, w.z, w.yaw, dt);
            return;
        }
        if (state == CLIMB) {
            b.hung(true, dt);
            Poses.pull(v, pulls, b.q, b.p);
            b.done(w.x, w.y - 0.15f, w.z, w.yaw, dt);
            return;
        }
        b.hung(false, dt);
        if (state != AIR) spread = 0f;
        int idle = v.motion("idle"), walk = v.motion("walk"), run = v.motion("jog"), sprint = v.motion("sprint");
        if (state == AIR) {
            int air = v.motion("leap_air"), out = v.motion("jump_air");
            float wide = gliding ? Math.min(1f, Math.max(0f, 1f - vy / 3f)) * Math.min(1f, beatAt * 3f) : 0f;
            spread += (wide - spread) * Math.min(1f, dt * 9f);
            b.stand(air, 0.3f + Math.min(beatAt, since) * 1.4f, out, 1.2f + 0.05f * M4.sin(w.time * 1.7f), spread);
            b.done(w.x, w.y, w.z, w.yaw, dt);
            return;
        }
        if (what == 9) {
            int in = v.motion("slide_start"), on = v.motion("slide"), up = v.motion("slide_end");
            float t = slides;
            if (t < 0.45f) b.stand(in, t * 1.7f, on, t, ease(0.12f, 0.40f, t));
            else b.stand(on, t, up, Math.max(0f, t - 0.55f) * 1.4f, ease(0.52f, 0.86f, t));
            b.done(w.x, w.y, w.z, w.yaw, dt);
            return;
        }
        // on its feet: which gait is the pace's own affair; from it to standing it takes as long as a last step
        pace += (w.speed - pace) * Math.min(1f, dt * 9f);
        float want = Math.max(ease(0.1f, 1.5f, pace), 0.75f * spin);
        gait += (want - gait) * Math.min(1f, dt * (want > gait ? 11f : 6.5f));
        float t = stepT;
        if (pace < 3.4f) b.stand(walk, t * v.length(walk), run, t * v.length(run), ease(1.9f, 3.4f, pace));
        else b.stand(run, t * v.length(run), sprint, t * v.length(sprint), ease(4.8f, 7.6f, pace));
        b.over(idle, w.time, 1f - gait);
        // down from a height, or from a run: into the knees, and up
        float land = landT < 0.45f ? (1f - ease(0.2f, 0.45f, landT)) * (1f - ease(1.5f, 4.5f, w.speed)) : 0f;
        b.over(v.motion("jump_land"), 0.08f + landT * 1.3f, land);
        cast(b);
        if (w.glass.carries()) { b.swing(8, 10, 8, 1.15f, 0.12f); b.swing(12, 14, 12, 1.15f, -0.12f); }
        b.bow = bow;
        b.sway = sway;
        b.reach = reach;
        b.done(w.x, w.y, w.z, w.yaw, dt);
    }
}
