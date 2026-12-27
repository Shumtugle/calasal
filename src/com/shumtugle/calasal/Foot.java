package com.shumtugle.calasal;

/**
 * The brum on foot. The finger held: off at a run, picking up; let go, a stop in a step or two.
 * Moved aside, the brum turns by just as much as the finger moved, at once: the hand has the way,
 * not a wheel. Standing, a move aside turns it where it stands. A flick up, or a tap of a second
 * finger: a jump; again in the air, a higher one; again, a beat of the arms. A flick down at a run:
 * a slide. High over what is below, the arms go out and the fall becomes a glide. A ladder is
 * climbed by running into it; deep water is swum.
 */
final class Foot {
    static final int GROUND = 0, AIR = 1, SWIM = 2, CLIMB = 3;
    static final float GRAVITY = 22f, JUMP = 8.6f, LEAP = 12.8f, SINK = 2.1f, BEAT = 7.5f, GLIDE_ABOVE = 4f, STEP = 0.42f, TALL = 2.4f;
    /** How fast a run is, how it picks up (a share of what is wanting, a second), how it stops (m/s a second). */
    static final float RUN = 11.5f, PICK_UP = 1.1f, BRAKE = 12f;
    // the finger, in parts of the hand's reach on the glass: how far it goes for a quarter turn; how still is still
    private static final float QUARTER = 1.18f, STILL = 0.086f;
    // standing, the finger down: held still so long, off; moved aside first, a turn on the spot, and only
    // held on so long off; let go, on for so long yet, so that the thumb may be set down again
    private static final float STILL_GO = 0.15f, TURN_GO = 0.45f, GRACE = 0.3f, SLIDE_LONG = 0.9f;
    private static final int BEATS = 4;
    private static final float SWIM_TOP = 3.4f, WADE = 2.6f, CLIMB_UP = 3.2f, LATE = 0.2f, DEEP = 1.35f, LOW = 0.36f;

    private final World w;
    int state;
    /** How long in this state; how high over what is below; how hard the last landing was, fading. */
    float since, above, landed;
    boolean gliding;
    private float vy, stepT, jumpFrom, offEdge = 9f, beatAt = 9f, strokes, pulls, landT = 9f;
    private boolean boosted;
    private int beats;
    private float[] ladder;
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
        ladder = null;
        since = 0f;
        state = GROUND;
        w.y = Solid.floor(w.x, w.z, w.y + STEP);
        float sea = w.water(w.x, w.z);
        if (sea - w.y > DEEP) {
            state = SWIM;
            w.y = sea - LOW;
        }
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
        downFor = aside = 0f;
        standing = state == GROUND && w.speed < 1f;
    }

    /** The finger moves aside by so much: the brum turns by as much, there and then. */
    void turn(float by) {
        if (state == CLIMB) return;
        w.yaw += by / QUARTER * 1.5708f;
        aside += Math.abs(by);
    }

    /** The finger lifted. */
    void lift() { upFor = standing ? 9f : 0f; }

    /** Down on one side at a run, and on a little way so. */
    void slide() {
        if (state == GROUND && w.speed > 3f && slides > SLIDE_LONG) slides = 0f;
    }

    /** Up; in the air, on up; that spent, a beat of the arms. */
    void jump() {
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
            // off the ladder, backwards
            to(AIR);
            vy = 5f;
            jumpFrom = w.y;
            boosted = false;
            w.x -= ladder[4] * 0.6f;
            w.z -= ladder[5] * 0.6f;
            w.yaw += Math.PI;
            w.speed = 4f;
            ladder = null;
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

    void step(float dt) {
        w.time += dt;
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

        if (state == CLIMB) { climb(dt, !w.down ? 0f : w.atY - w.downY < 0.35f * w.unit ? 1f : -1f); return; }

        // the pace; in the air it is kept
        if (slides < SLIDE_LONG && state == GROUND) w.speed = Math.max(w.speed - 3f * dt, 2f);
        else if (runs) w.speed += (RUN - w.speed) * Math.min(1f, dt * PICK_UP);
        else if (state != AIR) w.speed = Math.max(0f, w.speed - BRAKE * dt);
        if (state == SWIM) w.speed = Math.min(w.speed, SWIM_TOP);
        else if (state == GROUND && w.speed > WADE && w.water(w.x, w.z) - w.y > 0.5f) w.speed += (WADE - w.speed) * Math.min(1f, dt * 6f);
        w.vx = M4.sin(w.yaw) * w.speed;
        w.vz = -M4.cos(w.yaw) * w.speed;
        float px = w.x, pz = w.z;
        at[0] = w.x + w.vx * dt;
        at[1] = w.z + w.vz * dt;
        Solid.keepOut(at, 0.6f, w.y + STEP, w.y + TALL);
        // no farther than the machine may go; and what rises too high to step up onto is a wall
        at[0] = Math.max(Land.EAST - 34f, Math.min(Land.WEST, at[0]));
        at[1] = Math.max(World.LINE_Z, at[1]);
        float g = Solid.floor(at[0], at[1], w.y + STEP);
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
                if (dx * dx + dz * dz < 9f) {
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
        w.x = at[0];
        w.z = at[1];
        if (at[4] > 0f && (state == GROUND || state == SWIM) && runs) mount();
        if (state == CLIMB) return;
        float made = (float) Math.sqrt((w.x - px) * (w.x - px) + (w.z - pz) * (w.z - pz)) / Math.max(dt, 1e-4f);
        if (state != AIR && made < w.speed * 0.6f) w.speed = Math.max(made, w.speed * (1f - 5f * dt));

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
            g = Solid.floor(w.x, w.z, was + 0.05f);
            above = w.y - Math.max(g, sea);
            if (vy < 0f && above > GLIDE_ABOVE) gliding = true;
            if (sea - g > DEEP && w.y < sea - LOW) {
                w.splash = Math.min(1f, 0.35f - vy * 0.09f);
                w.spray.burst(0.7f * w.splash);
                down(SWIM);
            } else if (vy <= 0f && w.y <= g) {
                landed = Math.min(1f, -vy / 9f);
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
        stepT += dt * Math.max(w.speed / step, 1.15f * gait * (1f - ease(0.8f, 2f, w.speed)));
    }

    private void down(int s) {
        gliding = boosted = false;
        beats = 0;
        vy = 0f;
        to(s);
    }

    /** Pressed on toward a ladder's wall, by its foot: up. */
    private void mount() {
        for (int i = 0; i < Solid.LADDERS.size(); i++) {
            float[] l = Solid.LADDERS.get(i);
            float dx = w.x - l[0], dz = w.z - l[1];
            if (Math.abs(dz * l[4] - dx * l[5]) > 0.75f || Math.abs(dx * l[4] + dz * l[5]) > 1.1f || w.y > l[3] - (state == SWIM ? 0.2f : 1f) || w.y < l[2] - 0.5f || M4.sin(w.yaw) * l[4] - M4.cos(w.yaw) * l[5] < 0.55f) continue;
            ladder = l;
            pulls = 0f;
            w.speed = 0f;
            to(CLIMB);
            return;
        }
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
        if (state == CLIMB) {
            Poses.pull(v, pulls, b.q, b.p);
            b.done(w.x, w.y - 0.15f, w.z, w.yaw, dt);
            return;
        }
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
        b.bow = bow;
        b.sway = sway;
        b.reach = reach;
        b.done(w.x, w.y, w.z, w.yaw, dt);
    }
}
