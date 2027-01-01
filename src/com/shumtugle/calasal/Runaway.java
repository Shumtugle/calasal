package com.shumtugle.calasal;

/**
 * One of those who run and cannot stop: a fault in the board on the brow. The hotter, the more of
 * it is seen: steam, then the seams alight, then sparks. The mallet knocks the board off; then the
 * legs are its own again, it sits down where it is and cools, gets up, and goes. Not caught in
 * time, it burns out: falls, lies till it is cool, and is off again.
 */
final class Runaway {
    static final int AWAY = 0, RUNS = 1, STRUCK = 2, SITS = 3, RISES = 4, WALKS = 5, FALLS = 6, LIES = 7, STANDS = 8;
    private static final float BOLT_NEAR = 9.5f, BOLT_LONG = 1.8f, BOLT_AGAIN = 6.5f, BURN = 85f, WAKE = 42f;
    final Brum b;
    final float pace;
    float x, y, z, yaw, speed, t;
    int state = AWAY;
    /** How hot, 0 to 1; how often it burnt out. */
    float hot;
    int burns;
    /** The board off the brow: where it lies or flies. */
    boolean bare;
    final float[] plate = new float[16];
    private float px, py, pz, pvx, pvy, pvz, turn, spin, spun;
    private final World w;
    private final Streets streets;
    private final java.util.Random r;
    private int from, to;
    private float bolt, rest, step, puff, spark, lick, homeX, homeZ;
    private final float[] body = new float[5];

    Runaway(World w, Streets streets, Brum b, float pace, int seed) {
        this.w = w;
        this.streets = streets;
        this.b = b;
        this.pace = pace;
        r = new java.util.Random(seed * 71L);
    }

    /** Set running somewhere, in the way away from a spot. */
    void start(float ax, float az, float awayX, float awayZ) {
        from = streets.near(ax, az);
        to = from;
        float best = -9f;
        float[] a = streets.at[from];
        for (int n : streets.next[from]) {
            float[] c = streets.at[n];
            float d = (float) (Math.hypot(c[0] - awayX, c[2] - awayZ) - Math.hypot(a[0] - awayX, a[2] - awayZ));
            if (d > best) { best = d; to = n; }
        }
        aim();
        x = homeX = a[0] + (goX - a[0]) * 0.05f;
        z = homeZ = a[2] + (goZ - a[2]) * 0.05f;
        y = a[1];
        yaw = (float) Math.atan2(goX - x, -(goZ - z));
        speed = pace;
        hot = 0.25f;
        burns = 0;
        bare = false;
        state = RUNS;
        t = 0f;
        bolt = rest = puff = spark = 0f;
        waits = true;
        speed = 0f;
    }

    /** Put somewhere, in its place in the workshop: cool, till it is lit. */
    void stand(float ax, float ay, float az, float turned) {
        x = wasX = ax;
        y = ay;
        z = wasZ = az;
        yaw = turned;
        speed = lit = hot = 0f;
        burns = 0;
        bare = waits = false;
        state = STANDS;
        t = bolt = rest = puff = spark = 0f;
    }

    /** How far it has caught fire while it stands there. */
    float lit;

    /** While it is filmed: stands and glows; or makes straight for a spot, and says when it is there. */
    boolean acts(float dt, float ax, float az, boolean go) {
        t += dt;
        seen = true;
        hot = 0.45f * lit;
        float dx = ax - x, dz = az - z, d = (float) Math.sqrt(dx * dx + dz * dz);
        speed += ((go ? pace + 1f : 0f) - speed) * Math.min(1f, dt * 3f);
        if (go) {
            yaw += (float) Math.IEEEremainder(Math.atan2(dx, -dz) - yaw, 2 * Math.PI) * Math.min(1f, dt * 7f);
            x += M4.sin(yaw) * speed * dt;
            z -= M4.cos(yaw) * speed * dt;
            y += (Solid.floor(x, z, y + 0.55f) - y) * Math.min(1f, dt * 14f);
        }
        step += speed * dt;
        if (lit > 0.05f) smoke(dt, 0f);
        return go && d < 1.6f;
    }

    /** Off through the streets from where it is now, at the pace it has. */
    void loose(float fx, float fz) {
        float ax = x, ay = y, az = z, turned = yaw, fast = speed;
        start(ax, az, fx, fz);
        x = ax;
        y = ay;
        z = az;
        yaw = turned;
        speed = fast;
        hot = 0.45f;
        waits = false;
    }

    /** Stands where it is and burns until someone comes near. */
    boolean waits;
    /** Whether nothing stands between it and the eye; asked now and then. */
    boolean seen;
    private float asked;

    /** How much of it is on fire, 0 to 1. */
    float burning() {
        if (state == RUNS) return Math.min(1f, 0.62f + 0.38f * hot);
        if (state == STRUCK) return Math.max(0f, 1f - t / 1.1f);
        if (state == FALLS) return 1f;
        if (state == STANDS) return 0.8f * lit;
        return state == LIES ? Math.max(0f, 1f - t / 2.5f) : 0f;
    }

    boolean caught() { return state >= STRUCK && state <= WALKS || state == AWAY && bare; }

    private float goX, goZ;

    /** The place it makes for next: on the right of the street, as it goes. */
    private void aim() {
        corner = false;
        float[] a = streets.at[from], c = streets.at[to];
        float dx = c[0] - a[0], dz = c[2] - a[2], l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz));
        goX = c[0] - dz / l * c[5];
        goZ = c[2] + dx / l * c[5];
        float g = Solid.floor(goX, goZ, c[1] + 0.5f);
        if (Solid.inside(goX, goZ, g + 0.45f, g + 2.1f)) { goX = c[0]; goZ = c[2]; }
    }

    /** At a place: on, or round a corner; away from who comes after it, not too far from where it began. */
    private void choose(float fx, float fz) {
        float[] a = streets.at[to];
        float ax = a[0] - fx, az = a[2] - fz, far = Math.max(0.1f, (float) Math.sqrt(ax * ax + az * az)), fear = far < 14f ? 2.6f : far < 45f ? 1.5f : 0.2f;
        float dx = M4.sin(yaw), dz = -M4.cos(yaw), best = -99f;
        int[] n = streets.next[to];
        int pick = from;
        for (int i = 0; i < n.length; i++) {
            if (streets.wild(n[i])) continue;
            float[] c = streets.at[n[i]];
            float ex = c[0] - a[0], ez = c[2] - a[2], l = Math.max(0.1f, (float) Math.sqrt(ex * ex + ez * ez));
            ex /= l;
            ez /= l;
            float good = fear * (ex * ax + ez * az) / far + 0.9f * (ex * dx + ez * dz) + 0.9f * r.nextFloat();
            if (n[i] == from) good -= 1.4f;
            // not round and round one crossing
            for (int k = 0; k < been.length; k++) if (been[k] == n[i]) { good -= 1.1f; break; }
            if (streets.next[n[i]].length < 2) good -= 1.6f;
            float hx = c[0] - homeX, hz = c[2] - homeZ;
            if (far > 60f && hx * hx + hz * hz > 90f * 90f) good -= 3f * ((hx * ex + hz * ez) > 0f ? 1f : -1f);
            if (good > best) { best = good; pick = n[i]; }
        }
        from = to;
        to = pick;
        been[beenAt = (beenAt + 1) % been.length] = from;
        aim();
    }

    void strike(float dirX, float dirZ) {
        if (state != RUNS) return;
        state = STRUCK;
        t = 0f;
        bare = true;
        b.part(0.10f);
        px = x + M4.sin(yaw) * 0.2f;
        py = y + 2.2f;
        pz = z - M4.cos(yaw) * 0.2f;
        pvx = dirX * 2.2f + M4.sin(yaw) * speed * 0.7f;
        pvz = dirZ * 2.2f - M4.cos(yaw) * speed * 0.7f;
        pvy = 5.2f;
        spin = 13f + 5f * r.nextFloat();
        turn = yaw;
        spun = 0f;
        for (int i = 0; i < 16; i++) w.spray.spark(px, py, pz, pvx * 0.5f, 2.5f, pvz * 0.5f, 3.2f);
        // off the roadway, if there is room beside it
        float[] c = streets.at[to];
        sideX = 0f;
        sideZ = 0f;
        for (int s = -1; s <= 1; s += 2) {
            float k = s * (c[5] > 0f ? 2.3f : 0.6f), qx = x + M4.cos(yaw) * k, qz = z + M4.sin(yaw) * k, g = Solid.floor(qx, qz, y + 0.6f);
            if (Math.abs(g - y) < 0.7f && !Solid.inside(qx, qz, g + 0.4f, g + 1.8f)) { sideX = M4.cos(yaw) * k; sideZ = M4.sin(yaw) * k; }
        }
    }

    private float sideX, sideZ, wasX, wasZ, wasT;
    private int held, beenAt;
    private final int[] been = {-1, -1, -1, -1, -1};
    /** Cut a corner too close: first to its middle, then on. */
    private boolean corner;

    void update(float dt, float fx, float fz) {
        if (state == AWAY || state == STANDS) return;
        t += dt;
        float dx = x - fx, dz = z - fz, d = (float) Math.sqrt(dx * dx + dz * dz);
        float fast = 0f;
        asked -= dt;
        if (asked < 0f) {
            asked = 0.22f;
            seen = Solid.open(w.eyeX, w.eyeY, w.eyeZ, x, y + 1.7f, z, 0.1f) > 0.93f;
        }
        if (state == RUNS && waits) {
            // no farther off than so it is heard and seen coming: away, and from now on it runs
            if (d < WAKE) {
                waits = false;
                to = from;
                choose(fx, fz);
                t = 0f;
            }
        } else if (state == RUNS) {
            // chased it burns up; left alone it only smoulders
            hot = d < 75f ? hot + dt / BURN * (0.7f + 0.3f * (1f + burns == 1 ? 1f : 0.7f)) : hot + (Math.min(hot, 0.45f) - hot) * Math.min(1f, dt * 0.1f);
            rest -= dt;
            if (bolt > 0f) bolt -= dt; else if (d < BOLT_NEAR && rest <= 0f) { bolt = BOLT_LONG; rest = BOLT_AGAIN; }
            fast = pace * (float) Math.pow(0.93, Math.min(4, burns)) + (bolt > 0f ? 1.7f : 0f);
            // far ahead it lets the other come up; lost altogether, it stands
            if (d > 55f) fast = Math.min(fast, 6.5f);
            if (d > 150f) waits = true;
            float gx = goX - x, gz = goZ - z, g = (float) Math.sqrt(gx * gx + gz * gz);
            if (corner && g < 0.8f) { corner = false; aim(); gx = goX - x; gz = goZ - z; }
            else if (!corner && g < 1.6f) { choose(fx, fz); gx = goX - x; gz = goZ - z; }
            // someone ahead in the same street: about, at once
            else if (d < 13f && (gx * -dx + gz * -dz) > 0.72f * g * d && t > 1.2f) { int was = from; from = to; to = was; aim(); t = 0f; gx = goX - x; gz = goZ - z; }
            yaw += (float) Math.IEEEremainder(Math.atan2(gx, -gz) - yaw, 2 * Math.PI) * Math.min(1f, dt * 6.5f);
            if (hot >= 1f) { state = FALLS; t = 0f; burns++; b.part(0.12f); for (int i = 0; i < 10; i++) w.spray.spark(x, y + 2.1f, z, 0f, 2f, 0f, 2.5f); }
        } else {
            hot += (0f - hot) * Math.min(1f, dt * (state == LIES || state == FALLS ? 0.45f : 0.30f));
            if (state == STRUCK) {
                fast = Math.max(0f, speed - 9f * dt);
                x += sideX * Math.min(dt / 0.8f, Math.max(0f, 0.8f - t + dt) / 0.8f);
                z += sideZ * Math.min(dt / 0.8f, Math.max(0f, 0.8f - t + dt) / 0.8f);
                if (t > 0.95f) { state = SITS; t = 0f; b.part(0.5f); }
            } else if (state == SITS && t > 15f && d > 6f && !guest) { state = RISES; t = 0f; b.part(0.7f); }
            else if (state == RISES && t > 1.6f) {
                state = WALKS;
                t = 0f;
                from = streets.near(x, z);
                to = from;
                choose(fx, fz);
            } else if (state == WALKS) {
                fast = 1.7f;
                float gx = goX - x, gz = goZ - z;
                if (gx * gx + gz * gz < 1.4f) { corner = false; choose(fx, fz); gx = goX - x; gz = goZ - z; }
                yaw += (float) Math.IEEEremainder(Math.atan2(gx, -gz) - yaw, 2 * Math.PI) * Math.min(1f, dt * 4f);
                float ex = x - w.eyeX, ez = z - w.eyeZ;
                if (t > 6f && (ex * ex + ez * ez > 70f * 70f || t > 20f && !w.sees(x, y + 1f, z))) { state = AWAY; return; }
            } else if (state == FALLS) {
                fast = Math.max(0f, speed - 7f * dt);
                if (t > 1.7f) { state = LIES; t = 0f; }
            } else if (state == LIES && t > 5f) { state = RUNS; t = 0f; hot = 0.35f; from = streets.near(x, z); to = from; choose(fx, fz); b.part(0.5f); }
        }
        speed += (fast - speed) * Math.min(1f, dt * (fast > speed ? 2.2f : 5f));
        if (state == STRUCK || state == FALLS) speed = fast;
        body[0] = x + M4.sin(yaw) * speed * dt;
        body[1] = z - M4.cos(yaw) * speed * dt;
        if (w.cars != null && (state == RUNS || state == WALKS)) w.cars.round(body, y, M4.sin(yaw), -M4.cos(yaw), dt);
        Solid.keepOut(body, 0.45f, y + 0.45f, y + 2.1f);
        float g = Solid.floor(body[0], body[1], y + 0.55f);
        x = body[0];
        z = body[1];
        y += (g - y) * Math.min(1f, dt * 14f);
        step += speed * dt;
        // held by something: round it, or back
        if (state == RUNS && !waits || state == WALKS) {
            wasT += dt;
            if (wasT > 0.35f) {
                float mx = x - wasX, mz = z - wasZ;
                if (mx * mx + mz * mz < (state == RUNS ? 0.45f : 0.025f) && t > 0.6f) {
                    if (++held % 3 == 0) { int was = from; from = to; to = was; aim(); }
                    else if (held % 3 == 1) { goX = streets.at[from][0]; goZ = streets.at[from][2]; corner = true; }
                    else { yaw -= 1.3f; goX = x + M4.sin(yaw) * 3.4f; goZ = z - M4.cos(yaw) * 3.4f; }
                } else held = 0;
                wasX = x;
                wasZ = z;
                wasT = 0f;
            }
        }
        smoke(dt, d);
        if (bare && !guest) flies(dt);
    }

    private void smoke(float dt, float d) {
        if (d > 120f || guest && state == SITS) return;
        float much = state == SITS || state == LIES ? 9f * Math.max(0f, 1f - t / 9f) + 0.8f : state == STANDS ? 12f * lit : state == RUNS ? 4f + 14f * hot : state == STRUCK || state == FALLS ? 14f : 0.3f;
        puff += much * dt;
        while (puff > 1f) { puff -= 1f; w.spray.steam(x, y, z, M4.sin(yaw) * speed, -M4.cos(yaw) * speed, 0.4f + 0.6f * hot, state == LIES ? 0.4f : state == SITS ? 0.8f : 1.2f); }
        if ((state == RUNS || state == STANDS && r.nextFloat() < lit || state == FALLS || state == STRUCK && t < 0.6f) && d < 70f) {
            lick += dt * 55f;
            while (lick > 1f) { lick -= 1f; w.spray.flame(x, y, z, M4.sin(yaw) * speed, -M4.cos(yaw) * speed); }
        }
        if (state == RUNS && hot > 0.6f) {
            spark += (hot - 0.6f) * 40f * dt;
            while (spark > 1f) { spark -= 1f; w.spray.spark(x + M4.sin(yaw) * 0.2f, y + 2.2f, z - M4.cos(yaw) * 0.2f, M4.sin(yaw) * speed * 0.6f, 1.6f, -M4.cos(yaw) * speed * 0.6f, 1.4f); }
        }
    }

    /** The board: through the air, over the stones, and still. */
    private void flies(float dt) {
        pvy -= 14f * dt;
        px += pvx * dt;
        py += pvy * dt;
        pz += pvz * dt;
        spun += spin * dt;
        float g = Solid.floor(px, pz, y + 0.8f) + 0.035f;
        if (py < g) {
            py = g;
            pvy = pvy < -1.2f ? -pvy * 0.35f : 0f;
            pvx *= 0.6f;
            pvz *= 0.6f;
            spin *= 0.4f;
            if (Math.abs(pvy) < 0.1f) spun += (float) Math.IEEEremainder(-1.5708 - spun, 2 * Math.PI) * Math.min(1f, dt * 14f);
        }
        M4.place(plate, px, py, pz, turn, spun, 0f);
    }

    /** Where it goes, for the stand. */
    String told() { return String.format("%.1f %.1f from %d to %d", goX, goZ, from, to); }

    /** One of the club, on a bench in the ice hall: it sits there as anybody would. How loud it is, which way the puck is. */
    boolean guest;
    private float joy, gaze;

    void rests(float x, float y, float z, float yaw) {
        state = SITS;
        bare = guest = true;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        speed = lit = hot = joy = 0f;
        t = 0f;
    }

    void looks(float cheer, float to) {
        joy = Math.min(1f, cheer);
        gaze = to;
    }

    /** Only to be looked at: stood there, alight. */
    void glows(float x, float y, float z, float yaw, int n) {
        state = STANDS;
        bare = false;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        speed = 0f;
        lit = 0.14f;
        hot = 0.85f;
        pose(1f);
        pose(1f);
    }

    void pose(float dt) {
        Moves v = b.moves;
        b.bow = b.sway = b.reach = 0f;
        b.hung(true, dt);
        if (state == STANDS && speed < 1f) {
            // cool, it stands and is charged; alight, it cannot keep still
            int k = v.motion("idle");
            b.stand(k, w.time * (1f + 1.6f * lit) + pace, k, w.time * (1f + 1.6f * lit) + pace, 0f);
            b.bow = (0.16f + 0.05f * M4.sin(w.time * 9f)) * lit;
            b.sway = 0.06f * lit * M4.sin(w.time * 6.3f + pace);
        } else if (state == RUNS && speed < 1f) {
            // it cannot keep still
            int k = v.motion("idle");
            b.stand(k, w.time * 2.6f, k, w.time * 2.6f, 0f);
            b.bow = 0.16f + 0.05f * M4.sin(w.time * 9f);
            b.sway = 0.05f * M4.sin(w.time * 6.3f + pace);
        } else if (state == RUNS || state == STANDS) {
            int run = v.motion("sprint"), jog = v.motion("jog");
            float s = step / 4.6f * (1f + 0.05f * hot);
            b.stand(run, s * v.length(run), jog, s * v.length(jog), 0.25f);
            // it does not hold itself: the head down, the arms too far
            b.bow = 0.10f + 0.10f * hot;
            b.sway = 0.07f * M4.sin(step * 0.9f);
        } else if (state == STRUCK) {
            int k = v.motion("knockback");
            b.stand(k, Math.min(t, v.length(k) - 0.02f), v.motion("idle"), w.time, 0f);
        } else if (state == SITS && guest) {
            // the hands on the knees; at a goal over the head, and down again, and up
            float much = joy > 0.3f ? joy * (0.75f + 0.25f * M4.sin(w.time * 9f + pace)) : 0f;
            lifts += (much - lifts) * Math.min(1f, dt * 9f);
            for (int i = 0; i < 3; i++) { handL[i] = KNEE_L[i] + (HIGH_L[i] - KNEE_L[i]) * lifts; handR[i] = KNEE_R[i] + (HIGH_R[i] - KNEE_R[i]) * lifts; }
            Poses.sit(v, 0.22f - 0.24f * lifts, 1.50f, 1.50f, gaze, 0.10f - 0.25f * lifts, handL, handR, b.q, b.p);
            b.done(x, y + 0.26f + 0.10f * lifts * Math.abs(M4.sin(w.time * 6f + pace)), z, yaw, dt);
            return;
        } else if (state == SITS) {
            Poses.sit(v, 0.30f, 1.95f, 1.75f, 0.10f * M4.sin(w.time * 0.7f), 0.42f * Math.max(0.2f, 1f - t / 14f), LEFT, RIGHT, b.q, b.p);
            b.done(x, y + 0.30f, z, yaw, dt);
            return;
        } else if (state == FALLS || state == LIES) {
            int k = v.motion("fall");
            float at = state == LIES ? v.length(k) - 0.02f : Math.min(v.length(k) - 0.02f, 0.45f + t * 1.15f);
            b.stand(k, at, k, at, 0f);
        } else {
            int walk = v.motion("walk"), idle = v.motion("idle");
            b.stand(walk, step / 1.75f * v.length(walk), idle, w.time, state == WALKS ? 1f - Math.min(1f, speed / 1.2f) : 1f);
            if (state == RISES) b.bow = 0.35f * Math.max(0f, 1f - t / 1.0f);
        }
        b.done(x, y, z, yaw, dt);
    }

    private static final float[] KNEE_L = {-0.24f, 0.16f, -0.42f}, KNEE_R = {0.24f, 0.16f, -0.42f}, HIGH_L = {-0.46f, 0.98f, -0.16f}, HIGH_R = {0.46f, 0.98f, -0.16f};
    private final float[] handL = new float[3], handR = new float[3];
    private float lifts;
    private static final float[] LEFT = {-0.30f, 0.20f, -0.42f}, RIGHT = {0.30f, 0.20f, -0.42f};
}
