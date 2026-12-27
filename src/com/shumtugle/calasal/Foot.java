package com.shumtugle.calasal;

/**
 * The brum on foot. The finger held: a walk, then a jog, then, straight on, a run; moved aside, a
 * turn; pulled down, a stop. A flick up, or a tap of a second finger: a jump; again in the air, a
 * higher one; again, a beat of the arms. High over what is below, the arms go out and the fall
 * becomes a glide. A ladder is climbed by walking into it; deep water is swum.
 */
final class Foot {
    static final int GROUND = 0, AIR = 1, SWIM = 2, CLIMB = 3;
    static final float GRAVITY = 22f, JUMP = 8.6f, LEAP = 12.8f, SINK = 2.1f, BEAT = 7.5f, GLIDE_ABOVE = 4f, STEP = 0.42f, TALL = 2.4f;
    private static final int BEATS = 4;
    private static final float WALK = 1.9f, JOG = 4.9f, RUN = 7.6f, GLIDE = 8.2f, SWIM_TOP = 3f, CLIMB_UP = 3.2f, LATE = 0.2f, DEEP = 1.35f, LOW = 0.36f;

    private final World w;
    int state;
    /** How long in this state; how high over what is below; how hard the last landing was, fading. */
    float since, above, landed;
    boolean gliding;
    private float vy, stepT, jog, sprint, held, jumpFrom, offEdge = 9f, beatAt = 9f, strokes, pulls, landT = 9f;
    private boolean boosted;
    private int beats;
    private float[] ladder;
    // turning where the brum stands: the finger went aside before setting off
    boolean standing, turning;
    float downFor, stillFor, wasAt, spin;
    private float aside;
    private float freeX, freeZ;
    private final float[] at = new float[5];

    Foot(World w) { this.w = w; }

    /** Set down here, still. */
    void place() {
        vy = jog = sprint = held = spin = aside = landed = 0f;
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
        float want = 0f, go = 0f, turned = 0f;
        if (w.down) {
            downFor += dt;
            float moved = w.atX - wasAt;
            wasAt = w.atX;
            stillFor = Math.abs(moved) > w.unit * 0.004f ? 0f : stillFor + dt;
            if (standing && state == GROUND) {
                // the finger down, the brum still standing: held a moment, off it goes; moved aside first,
                // a turn on the spot, with the finger, and off only once it has rested a while
                if (Math.abs(w.atX - w.downX) > w.unit * 0.06f) turning = true;
                if (turning) turned = moved / w.unit * 1.85f;
                if (turning ? stillFor > 0.45f && downFor > 0.45f : downFor > 0.16f) {
                    standing = turning = false;
                    w.downX = w.atX;
                    w.downY = w.atY;
                }
            } else {
                standing = turning = false;
                float s = (w.atX - w.downX) / w.unit;
                want = Math.signum(s) * Math.min(1f, (float) Math.pow(Math.abs(s), 1.25));
                go = w.atY - w.downY < 0.35f * w.unit ? 1f : -1f;
            }
        } else {
            standing = turning = false;
        }
        aside += turned;
        // a heavy one: round after the finger, not with it
        float turn = aside * Math.min(1f, dt * 11f);
        aside -= turn;
        w.yaw += turn;
        spin += (Math.min(1f, Math.abs(turn / dt) / 1.6f) - spin) * Math.min(1f, dt * 9f);
        stepT += Math.abs(turn) * 0.62f;
        w.steer += (want - w.steer) * Math.min(1f, dt * 7f);
        w.afloat = 0f;
        w.splash *= (float) Math.exp(-dt * 3f);
        w.wetGlass *= (float) Math.exp(-dt * 0.45f);
        w.rev = 0f;
        w.pitch = w.roll = 0f;

        if (state == CLIMB) { climb(dt, go); return; }

        // the pace
        float top;
        if (state == SWIM) top = go > 0f ? SWIM_TOP : 0f;
        else if (state == AIR) top = go > 0f ? (gliding ? GLIDE : Math.max(JOG, w.speed)) : go < 0f ? 1.2f : w.speed;
        else {
            held = go > 0f ? held + dt : 0f;
            if (Math.abs(w.steer) > 0.45f && held > 3.6f) held = 3.6f;
            top = go <= 0f ? 0f : held < 1.3f ? WALK : held < 4.2f ? JOG : RUN;
        }
        float rate = state == AIR ? (gliding ? 1.6f : top < w.speed ? 1.6f : 2.4f) : state == SWIM ? 1.8f : top > w.speed ? 2.2f : 6f;
        w.speed += (top - w.speed) * Math.min(1f, dt * rate);
        w.yaw += w.steer * dt * (state == AIR ? 1.5f : state == SWIM ? 1.6f : w.speed > 0.3f ? 1.7f : 2.4f);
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
        if (at[4] > 0f && (state == GROUND || state == SWIM) && go > 0f) mount();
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
        jog += ((w.speed > 2.9f ? 1f : 0f) - jog) * Math.min(1f, dt * 4f);
        sprint += ((w.speed > 6f ? 1f : 0f) - sprint) * Math.min(1f, dt * 4f);
        // the feet keep to the ground: the step's pace goes with the way made
        stepT += dt * (w.speed < 2.9f ? w.speed / 1.75f : w.speed < 6f ? w.speed / 4.6f : w.speed / 6.6f);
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
            if (Math.abs(w.z - l[1]) > 0.75f || Math.abs(w.x - l[0]) > 1.1f || w.y > l[3] - (state == SWIM ? 0.2f : 1f) || w.y < l[2] - 0.5f || M4.sin(w.yaw) * l[4] < 0.55f) continue;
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
        w.yaw = l[4] * 1.5708f;
        w.x += (l[0] - l[4] * 0.34f - w.x) * Math.min(1f, dt * 9f);
        w.z += (l[1] - w.z) * Math.min(1f, dt * 9f);
        float up = go * (go > 0f ? CLIMB_UP : 4.5f) * Math.min(1f, since * 3f);
        w.y += up * dt;
        pulls += up * dt / (Poses.PULL_RISE * Brum.SIZE);
        w.vx = w.vz = 0f;
        above = w.y - l[2];
        if (w.y >= l[3]) {
            // over the edge, onto the roof
            w.x = l[0] + l[4] * 1.0f;
            w.y = Solid.floor(w.x, w.z, l[3] + 2f);
            w.speed = 1.2f;
            held = 0f;
            ladder = null;
            down(GROUND);
        } else if (w.y < l[2]) {
            w.y = l[2];
            ladder = null;
            w.x = l[0] - l[4] * 1.2f;
            down(GROUND);
        }
    }

    /** The figure as it is now. */
    void pose(Brum b) {
        Moves v = b.moves;
        if (state == SWIM) {
            Poses.swim(v, strokes, b.q, b.p);
            b.set(w.x, w.y, w.z, w.yaw);
            return;
        }
        if (state == CLIMB) {
            Poses.pull(v, pulls, b.q, b.p);
            b.set(w.x, w.y - 0.15f, w.z, w.yaw);
            return;
        }
        int idle = v.motion("idle"), walk = v.motion("walk"), run = v.motion("jog");
        if (state == AIR) {
            int air = v.motion("leap_air"), out = v.motion("jump_air");
            float wide = gliding ? Math.min(1f, Math.max(0f, 1f - vy / 3f)) * Math.min(1f, beatAt * 3f) : 0f;
            if (since < 0.16f) b.stand(w.x, w.y, w.z, w.yaw, w.speed > 1f ? run : idle, stepT * v.length(run), air, 0.3f + since * 1.4f, since / 0.16f);
            else b.stand(w.x, w.y, w.z, w.yaw, air, 0.3f + Math.min(beatAt, since) * 1.4f, out, 1.2f + 0.05f * M4.sin(w.time * 1.7f), wide);
            return;
        }
        float m = Math.max(Math.min(1f, w.speed / 1.2f), 0.75f * spin), t = stepT;
        if (landT < 0.4f && w.speed < 2.5f) {
            b.stand(w.x, w.y, w.z, w.yaw, v.motion("jump_land"), 0.08f + landT * 1.3f, idle, w.time, Math.max(0f, landT / 0.4f * 1.4f - 0.4f));
            return;
        }
        if (sprint > 0.02f) b.stand(w.x, w.y, w.z, w.yaw, run, t * v.length(run), v.motion("sprint"), t * v.length(v.motion("sprint")), sprint);
        else if (jog > 0.02f) b.stand(w.x, w.y, w.z, w.yaw, walk, t * v.length(walk), run, t * v.length(run), jog);
        else b.stand(w.x, w.y, w.z, w.yaw, idle, w.time, walk, t * v.length(walk), m);
    }
}
