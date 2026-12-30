package com.shumtugle.calasal;

/**
 * A pickup of one's own, with one at the wheel. Where the thumb comes down, there the steering
 * wheel is: drawn aside it turns it, gently near the middle, full over at the edge; drawn up it is
 * the gas, the higher the faster; down the brake, and held so standing, it backs. Let go, it rolls
 * on and slows, the wheel comes back straight, and the pickup settles along the street. It goes
 * where its nose points, hard over it slows by itself to make the corner. It will not run anyone
 * down: before whoever is in the way it stops. A lamp by the kerb it may knock over.
 */
final class Truck {
    private static final int NONE = 0, UP = 1, DRIVES = 2, DOWN = 3;
    private static final float HOP = 0.55f, TOP = 22f, ROUND = 0.96f;
    // how hard it pulls, brakes, brakes with the thumb right down; how it slows let go; how fast it backs, and after how long
    private static final float PULL = 9f, BRAKE = 22f, HARD = 30f, LET_GO = 4f, BACK = 8f, BACK_AFTER = 0.2f, EASE = 15f;
    // the wheel follows the thumb so fast; the tightest turn; how fast it may turn round slow, and at a speed it never has; what the wheel full over takes off its top
    private static final float WHEEL = 9f, TIGHTEST = 4.5f, ROUND_SLOW = 2.4f, ROUND_FAST = 0.9f, FAR_TOP = 36f, SLOWS = 0.55f;
    // the thumb: nothing within so far aside, so steep a curve; nothing within so far up or down; barely touched, so much of the top
    private static final float DEAD = 0.08f, CURVE = 1.4f, PULL_DEAD = 0.2f, CRAWL = 0.2f;
    /** So near the street's own way, with the wheel let be, it settles along it, so fast. */
    private static final float SETTLE = 0.2f, SETTLES = 3.5f;
    private static final float BASE = 2f * 1.74f;
    private static final float[] ALONG = {1.76f, 0f, -1.76f};
    private final Cars cars;
    final Cars.Car car;
    /** Whether there is one at all. */
    boolean there;
    /** Seen from within, over the wheel; or from behind. */
    boolean cabin = true;
    float v, steer, gas;
    /** How hard it struck something just now; how many times. */
    float struck;
    int thuds;
    /** The driver's head: turned toward where it goes, nodding; how the picture shakes. */
    float lead, nod, shake;
    private int state;
    private float t, vy, turn, fromX, fromY, fromZ, toX, toY, toZ, waits, heading = Float.NaN;
    private boolean called;
    private float still;
    /** How long there has been gas on it in all: whether one knows how, by now. */
    float driven;
    /** The thumb as it was last read: aside, and up (or down, less than 0). */
    float aside, pull;

    /** How far the thumb goes from the middle to full over, in the screen's own dots. */
    float hand() { return cars.w.unit * 0.537f; }

    /** Where the middle of the wheel is while the thumb is down: where it came down, but with room to go every way. */
    float midX() { float m = hand() * 1.12f; return Math.max(m, Math.min(cars.w.wide - m, cars.w.downX)); }

    float midY() { float m = hand() * 1.12f; return Math.max(m, Math.min(cars.w.tall - m, cars.w.downY)); }

    private void thumb() {
        World w = cars.w;
        aside = pull = 0f;
        if (state != DRIVES || !w.down || !w.tale.free()) return;
        float a = Math.max(-1f, Math.min(1f, (w.atX - midX()) / hand())), b = Math.max(-1f, Math.min(1f, (midY() - w.atY) / hand()));
        if (Math.abs(a) > DEAD) aside = Math.signum(a) * (float) Math.pow((Math.abs(a) - DEAD) / (1f - DEAD), CURVE);
        if (Math.abs(b) > PULL_DEAD) pull = Math.signum(b) * (Math.abs(b) - PULL_DEAD) / (1f - PULL_DEAD);
    }
    private final float[] put = new float[16], p = new float[3], body = new float[5], o = new float[4], s = new float[1];

    Truck(Cars cars, Cars.Car car) {
        this.cars = cars;
        this.car = car;
        car.duty = true;
        car.kind = Carriage.PICKUP;
        car.look = Cars.OWN;
        car.y = -90f;
        car.yaw = 0f;
    }

    /** Whether the brum is in it, or on the way in or out. */
    boolean on() { return state != NONE; }

    boolean drives() { return state == DRIVES; }

    // ---- set down somewhere ----

    void put(float x, float z, float yaw) {
        there = true;
        car.x = x;
        car.z = z;
        car.y = Solid.floor(x, z, 95f);
        // under a roof, on its floor
        if (car.y > Land.drive(x, z) + 2.4f) car.y = Solid.floor(x, z, Land.drive(x, z) + 2f);
        car.yaw = yaw;
        car.pitch = car.roll = car.dip = car.was = 0f;
        v = steer = gas = vy = turn = 0f;
        for (int k = 0; k < 6; k++) stand(0.1f);
        cars.solids(car);
    }

    /** Into its place at home, nose to the drive. */
    void garage() { put(Garage.wx(Garage.BAY[0], 3.75f), Garage.wz(Garage.BAY[0], 3.75f), Garage.yaw); }

    void gone() {
        if (on()) leave();
        there = false;
        car.y = -90f;
        cars.solids(car);
    }

    /** Whether it stands on its place at home. */
    boolean kept() {
        if (!there || Math.abs(v) > 0.3f) return false;
        float dx = car.x - Garage.wx(Garage.BAY[0], 3.6f), dz = car.z - Garage.wz(Garage.BAY[0], 3.6f);
        return dx * dx + dz * dz < 1.7f * 1.7f;
    }

    // ---- in and out ----

    /** By its door, on the side nearer to the brum. */
    private void door(float out) {
        World w = cars.w;
        float u = (w.x - car.x) * M4.cos(car.yaw) + (w.z - car.z) * M4.sin(car.yaw);
        M4.place(put, car.x, car.y, car.z, car.yaw, car.was, 0f);
        M4.point(p, put, u < 0f ? -out : out, 0f, -0.2f);
    }

    /** Its sign was touched: the brum goes to the door. */
    void call() {
        door(1.75f);
        cars.w.feet.lead(new float[][]{{p[0], p[2]}});
        called = true;
        t = 0f;
    }

    private void seat() {
        M4.place(put, car.x, car.y + car.dip, car.z, car.yaw, car.was + car.pitch, car.roll);
        M4.point(p, put, Carriage.SEAT_X, Carriage.SEAT_Y - 0.55f, Carriage.SEAT_Z);
    }

    /** At its wheel at once. */
    void enter() {
        World w = cars.w;
        state = DRIVES;
        called = false;
        w.release();
        w.feet.sits();
        waits = 0f;
        seat();
        w.x = p[0];
        w.y = p[1];
        w.z = p[2];
        w.yaw = car.yaw;
        w.eye.turned();
        w.log.say("at the wheel");
    }

    private void leave() {
        World w = cars.w;
        state = NONE;
        w.feet.place();
        w.eye.turned();
    }

    /** Out of it, on the side where there is room. */
    void off() {
        if (state != DRIVES) return;
        World w = cars.w;
        for (int i = 0; i < 4; i++) {
            float u = i == 0 ? -1.9f : i == 1 ? 1.9f : 0f, q = i < 2 ? -0.2f : i == 2 ? 4.0f : -4.0f;
            M4.place(put, car.x, car.y, car.z, car.yaw, 0f, 0f);
            M4.point(p, put, u, 0f, q);
            float g = Solid.floor(p[0], p[2], car.y + 0.7f);
            if (i < 3 && (Math.abs(g - car.y) > 1f || Solid.inside(p[0], p[2], g + 0.5f, g + 2.2f))) continue;
            toX = p[0];
            toY = g;
            toZ = p[2];
            break;
        }
        from();
        state = DOWN;
        w.release();
        w.yaw = car.yaw;
        w.log.say("out of the pickup");
    }

    private void from() {
        t = 0f;
        fromX = cars.w.x;
        fromY = cars.w.y;
        fromZ = cars.w.z;
    }

    private void arc(float x, float y, float z, float k, float high) {
        World w = cars.w;
        w.x = fromX + (x - fromX) * k;
        w.z = fromZ + (z - fromZ) * k;
        w.y = fromY + (y - fromY) * k + 4f * high * k * (1f - k);
    }

    void horn() { cars.horns++; }

    // ---- going ----

    void update(float dt) {
        if (!there) return;
        World w = cars.w;
        t += dt;
        struck = 0f;
        shake *= (float) Math.exp(-dt * 6f);
        if (called && state == NONE) {
            float dx = w.x - car.x, dz = w.z - car.z;
            if (t > 9f || dx * dx + dz * dz > 20f * 20f || w.feet.state != Foot.GROUND && w.feet.state != Foot.AIR) called = false;
            else if (!w.feet.led()) {
                // come as near as one can, or called off by a finger
                called = false;
                if (dx * dx + dz * dz < 4.2f * 4.2f && !w.down) { from(); state = UP; w.feet.sits(); v = 0f; }
            }
        }
        thumb();
        float want = aside, go = pull;
        if (go > 0f) driven += dt;
        if (state == DRIVES || Math.abs(v) > 0.01f) {
            int n = dt > 0.02f ? 3 : 2;
            for (int i = 0; i < n; i++) step(dt / n, want, go);
        } else gas = steer = 0f;
        stand(dt);
        cars.solids(car);
        if (state == NONE) return;
        w.speed = state == DRIVES ? Math.abs(v) : 0f;
        w.vx = w.vz = 0f;
        w.rev = state == DRIVES ? 0.10f + 0.030f * Math.abs(v) + 0.14f * Math.abs(gas) : 0f;
        if (state == UP) {
            seat();
            float k = Math.min(1f, t / HOP);
            arc(p[0], p[1], p[2], k, 0.45f);
            w.yaw += (float) Math.IEEEremainder(car.yaw - w.yaw, 2 * Math.PI) * Math.min(1f, dt * 9f);
            if (k >= 1f) enter();
            return;
        }
        if (state == DOWN) {
            float k = Math.min(1f, t / HOP);
            arc(toX, toY, toZ, k, 0.35f);
            if (k >= 1f) { w.y = toY + 0.03f; leave(); }
            return;
        }
        seat();
        w.x = p[0];
        w.y = p[1];
        w.z = p[2];
        w.yaw = car.yaw;
        held(dt, go);
        lead += (steer * 0.14f * (v < -0.3f ? 0f : 1f) + turn * 0.04f - lead) * Math.min(1f, dt * 5f);
        nod += (0.012f * (gas * 3f) - nod) * Math.min(1f, dt * 4f);
        if (v > 5f) w.hearts.drift(0.22f);
    }

    private float heldX, heldZ, heldFor;

    /** Gas, and it gets nowhere, for a good while: it is in some corner. The town sets it back on the road. */
    private void held(float dt, float go) {
        if (Math.abs(car.x - heldX) + Math.abs(car.z - heldZ) > 2.2f) { heldX = car.x; heldZ = car.z; heldFor = 0f; return; }
        if (go != 0f) heldFor += dt;
        if (heldFor < 9f) return;
        heldFor = 0f;
        float best = 1e9f, bx = 0f, bz = 0f, yaw = 0f;
        for (int k = 0; k < Ways.LINE.length; k++) {
            if (Ways.HALF[k] <= 0f) continue;
            Ways.from(k, car.x, car.z, s);
            for (int i = -3; i <= 3; i++) {
                float at = s[0] + 7f * i;
                if (at < 6f || at > Ways.length(k) - 6f) continue;
                Ways.at(k, at, o);
                float side = Math.min(2.8f, Ways.HALF[k] * 0.47f), x = o[0] - side * o[3], z = o[1] + side * o[2], d = (float) Math.hypot(x - car.x, z - car.z) + 2f * Math.abs(i);
                if (d >= best || d < 3f || !free(x, z, o[2], o[3])) continue;
                best = d;
                bx = x;
                bz = z;
                yaw = (float) Math.atan2(o[2], -o[3]);
            }
        }
        if (best > 90f) return;
        cars.w.tale.dark = 0.6f;
        put(bx, bz, yaw);
        cars.w.log.say("set back on the road");
    }

    /** Whether it has room there, that way. */
    private boolean free(float x, float z, float dx, float dz) {
        float y = Land.drive(x, z);
        for (int i = -2; i <= 2; i++) if (Solid.inside(x + dx * i * 1.4f, z + dz * i * 1.4f, y + 0.6f, y + 2f)) return false;
        for (Cars.Car c : cars.all) if (c != car && Math.abs(c.x - x) + Math.abs(c.z - z) < 9f) return false;
        return Math.abs(cars.duty.car.x - x) + Math.abs(cars.duty.car.z - z) > 9f;
    }

    /** Which way the street goes here, if one is on it: into heading; else no number. */
    private void street() {
        heading = Float.NaN;
        float best = 1.2f;
        if (Math.abs(car.z) < Land.ROAD && car.z < 6f && car.x > Land.CAPE) { heading = Math.abs((float) Math.IEEEremainder(car.yaw - 1.5708f, 2 * Math.PI)) < 1.5708f ? 1.5708f : -1.5708f; return; }
        for (int k = 0; k < Ways.LINE.length; k++) {
            if (Ways.HALF[k] <= 0f) continue;
            float d = Ways.from(k, car.x, car.z, s) - Ways.HALF[k];
            if (d >= best || s[0] < 3f || s[0] > Ways.length(k) - 3f) continue;
            best = d;
            Ways.at(k, s[0], o);
            heading = (float) Math.atan2(o[2], -o[3]);
            float way = 1f;
            if (Math.abs((float) Math.IEEEremainder(car.yaw - heading, 2 * Math.PI)) > 1.5708f) { heading += 3.14159f; way = -1f; }
            // by itself it draws over to the right half
            float right = ((car.x - o[0]) * -o[3] + (car.z - o[1]) * o[2]) * way;
            heading += Math.max(-0.05f, Math.min(0.17f, (Math.min(2.8f, Ways.HALF[k] * 0.47f) - right) * 0.06f));
        }
    }

    /** How far there is to go before someone stands in the way; far, nobody. */
    private float before() {
        World w = cars.w;
        float best = 99f;
        if (w.crowd != null) for (int i = 0; i < w.crowd.all.size(); i++) best = Math.min(best, to(w.crowd.all.get(i).f.x, w.crowd.all.get(i).f.z, w.crowd.all.get(i).f.y));
        if (w.tale.pup != null && !w.tale.pup.away) best = Math.min(best, to(w.tale.pup.x, w.tale.pup.z, w.tale.pup.y));
        if (w.hunt.all != null) for (Runaway a : w.hunt.all) if (a.state != Runaway.AWAY) best = Math.min(best, to(a.x, a.z, a.y));
        return best;
    }

    private float to(float x, float z, float y) {
        float dx = x - car.x, dz = z - car.z;
        if (dx * dx + dz * dz > 34f * 34f || Math.abs(y - car.y) > 2f) return 99f;
        float c = M4.cos(car.yaw), q = M4.sin(car.yaw), u = dx * c + dz * q, a = dx * q - dz * c, way = v < -0.1f ? -1f : 1f;
        // where the wheels are turned to it goes round
        u -= way * 0.5f * a * a * turn / Math.max(3f, Math.abs(v)) * Math.signum(v == 0f ? 1f : v);
        return a * way > 1f && Math.abs(u) < 1.45f ? a * way - 3.1f : 99f;
    }

    private void step(float dt, float want, float go) {
        steer += (want - steer) * Math.min(1f, dt * WHEEL);
        gas += (go - gas) * Math.min(1f, dt * 7f);
        float was = v, brake = Math.max(0f, -go);
        if (brake > 0.05f) {
            if (v > 0.3f) {
                v = Math.max(0f, v - (brake > 0.6f ? HARD : BRAKE) * brake * dt);
                still = 0f;
            } else {
                // held, standing: it backs, as fast as the thumb is held down hard
                still += dt;
                if (still > BACK_AFTER) v = Math.max(-BACK * Math.max(0.35f, brake), v - PULL * 0.5f * dt);
            }
        } else {
            still = 0f;
            if (go > 0f && v < 0f) v = Math.min(0f, v + HARD * dt);
            else if (go > 0f) {
                float top = Math.min(TOP * (CRAWL + (1f - CRAWL) * go), wise());
                if (v < top) v = Math.min(top, v + PULL * (1.15f - 0.55f * v / TOP) * dt);
                else v = Math.max(top, v - (v - top > 1.5f ? EASE : LET_GO * 1.5f) * dt);
            } else if (v > 0f) v = Math.max(0f, v - (state == DRIVES ? LET_GO : 6f) * dt);
            else v = Math.min(0f, v + 6f * dt);
        }
        // before anyone it stands
        float room = before();
        if (room < 60f) {
            float most = (float) Math.sqrt(Math.max(0f, 2f * 11f * (room - 0.6f)));
            if (Math.abs(v) > most) v = Math.signum(v) * Math.max(most, Math.abs(v) - 24f * dt);
            waits = Math.abs(v) < 0.2f && go > 0f ? waits + dt : 0f;
            if (waits > 0.8f) { waits = -4f; horn(); }
        }
        float a = (v - was) / Math.max(dt, 1e-4f), fast = Math.abs(v);
        // as tight as the tightest turn when slow, less and less the faster; only as it goes, backing the other way round
        float rate = steer * Math.min(fast / TIGHTEST, ROUND_SLOW + (ROUND_FAST - ROUND_SLOW) * Math.min(1f, fast / FAR_TOP)) * Math.signum(v);
        turn += (rate - turn) * Math.min(1f, dt * 18f);
        car.yaw += turn * dt;
        // the wheel let be, or held in its middle: along the street; anything more is the driver's
        float let = 1f - Math.min(1f, Math.abs(steer) / 0.05f);
        if (state == DRIVES && let > 0f && v > 3f) {
            street();
            float d = heading == heading ? (float) Math.IEEEremainder(heading - car.yaw, 2 * Math.PI) : 9f;
            if (Math.abs(d) < SETTLE) car.yaw += d * Math.min(1f, dt * SETTLES * let);
        }
        car.steer = steer * 0.55f;
        car.spin += v * dt / Carriage.DIMS[Carriage.PICKUP][5];
        float px = car.x, pz = car.z;
        car.x += M4.sin(car.yaw) * v * dt;
        car.z -= M4.cos(car.yaw) * v * dt;
        collide(dt, px, pz);
        // it leans out of a bend, dips braking
        car.roll += (Math.max(-0.07f, Math.min(0.07f, -0.006f * turn * v)) - car.roll) * Math.min(1f, dt * 5f);
        car.pitch += (Math.max(-0.07f, Math.min(0.05f, 0.0045f * a)) - car.pitch) * Math.min(1f, dt * 5f);
    }

    /** As fast as one with sense would go: less into a hard turn; less with a wall ahead. */
    private float wise() {
        float t = TOP * (1f - SLOWS * Math.abs(steer)), fx = M4.sin(car.yaw), fz = -M4.cos(car.yaw);
        // behind a car: at its pace, a length off, until one goes round it
        for (Cars.Car o : cars.all) if (o != car) t = Math.min(t, behind(o, fx, fz));
        t = Math.min(t, behind(cars.duty.car, fx, fz));
        for (float d = 4f; d <= 16f; d += 3f) if (Solid.inside(car.x + fx * d, car.z + fz * d, car.y + 0.9f, car.y + 1.9f)) return Math.max(1.5f, Math.min(t, (float) Math.sqrt(2f * BRAKE * Math.max(0f, d - 3.5f))));
        return t;
    }

    private float behind(Cars.Car o, float fx, float fz) {
        float dx = o.x - car.x, dz = o.z - car.z, a = dx * fx + dz * fz;
        if (a < 3f || a > 42f || Math.abs(o.y - car.y) > 2.5f) return 99f;
        float u = dz * fx - dx * fz - 0.5f * a * a * turn / Math.max(4f, Math.abs(v));
        if (Math.abs(u) > 1.75f) return 99f;
        float runs = o.v * (M4.sin(o.yaw) * fx - M4.cos(o.yaw) * fz);
        return Math.max(1f, Math.max(-3f, runs) + (float) Math.sqrt(2f * 8f * Math.max(0f, a - 6.4f)));
    }

    /** Kept out of what is solid by three rounds along it; what it loses by that, and how it is turned. */
    private void collide(float dt, float px, float pz) {
        World w = cars.w;
        float fx = M4.sin(car.yaw), fz = -M4.cos(car.yaw), mx = 0f, mz = 0f, round = 0f, hit = 0f, nx = 0f, nz = 0f;
        for (float a : ALONG) {
            float x = car.x + fx * a, z = car.z + fz * a;
            if (a * v > 0f || a == 0f) {
                Lamps.One l = w.lamps.at(x + fx * 0.35f * Math.signum(v), z + fz * 0.35f * Math.signum(v), car.y, ROUND);
                if (l != null && Math.abs(v) > 2.6f) {
                    w.lamps.strike(l, fx * Math.signum(v) + 0.35f * (l.x - car.x) * 0.3f, fz * Math.signum(v) + 0.35f * (l.z - car.z) * 0.3f, Math.abs(v));
                    bump(Math.abs(v) * 0.6f);
                    v *= 0.90f;
                }
            }
            body[0] = x;
            body[1] = z;
            Solid.keepOut(body, ROUND, car.y + 0.55f, car.y + 2.1f);
            edges(body);
            float dx = body[0] - x, dz = body[1] - z, d = (float) Math.sqrt(dx * dx + dz * dz);
            if (d < 1e-4f) continue;
            if (d > Math.abs(hit)) { hit = d; mx = dx; mz = dz; nx = dx / d; nz = dz / d; }
            // pushed at one end, it swings about the other
            round += a * (fx * dz - fz * dx) / (BASE * 0.9f);
        }
        if (hit == 0f) { drop(px, pz); return; }
        car.x += mx;
        car.z += mz;
        car.yaw += Math.max(-1.6f * dt, Math.min(1.6f * dt, round));
        float into = v * (fx * nx + fz * nz);
        if (into < 0f) {
            float head = Math.abs(fx * nx + fz * nz);
            if (-into > 1.8f) bump(-into);
            v -= Math.signum(v) * Math.min(Math.abs(v), Math.abs(into) * (0.35f + 0.75f * head));
            if (head > 0.8f && -into > 3f) v = -Math.signum(v == 0f ? 1f : v) * 0.4f;
        }
        drop(px, pz);
    }

    private void bump(float hard) {
        struck = Math.max(struck, hard);
        thuds++;
        shake = Math.min(1f, shake + 0.08f * hard);
        car.dipV -= Math.min(1.2f, 0.16f * hard);
    }

    /** No farther than the town is done; not over the promenade's wall, nor into the river. */
    private static void edges(float[] q) {
        if (q[0] > Land.CAPE && q[1] < Land.PARAPET + 1.5f) q[1] = Land.PARAPET + 1.5f;
        q[0] = Math.max(q[1] > 47f && q[0] > Cape.INNER ? -440f : Cape.FAR + 20f, Math.min(Land.WEST - 1f, q[0]));
        float in = Ways.open(q[0], q[1]) - 0.8f;
        if (in >= 0f) return;
        float e = 0.4f, gx = Ways.open(q[0] + e, q[1]) - Ways.open(q[0] - e, q[1]), gz = Ways.open(q[0], q[1] + e) - Ways.open(q[0], q[1] - e), l = (float) Math.sqrt(gx * gx + gz * gz) + 1e-5f;
        q[0] += gx / l * Math.min(-in, 0.6f);
        q[1] += gz / l * Math.min(-in, 0.6f);
    }

    /** Where the ground falls away before a wheel, or goes up like a wall, it does not go. */
    private void drop(float px, float pz) {
        float a = Math.signum(v) * 2.1f, x = car.x + M4.sin(car.yaw) * a, z = car.z - M4.cos(car.yaw) * a, g = Solid.floor(x, z, car.y + 1.0f);
        if (g > car.y - 1.5f && Land.drive(x, z) < car.y + 1.4f) return;
        car.x = px;
        car.z = pz;
        if (Math.abs(v) > 2f) bump(Math.abs(v) * 0.5f);
        v = -Math.signum(v) * Math.min(1f, Math.abs(v) * 0.3f);
    }

    /** On its four wheels, on whatever is under them; on its springs. */
    private void stand(float dt) {
        float c = M4.cos(car.yaw), q = M4.sin(car.yaw), h = 1.74f, b = 0.85f, sum = 0f, front = 0f, back = 0f, left = 0f, right = 0f;
        for (int k = 0; k < 4; k++) {
            float a = k < 2 ? -h : h, u = (k & 1) == 0 ? -b : b, g = Solid.floor(car.x + u * c - a * q, car.z + u * q + a * c, car.y + 0.6f);
            g = Math.max(g, car.y - 0.9f);
            sum += g * 0.25f;
            if (k < 2) front += g * 0.5f; else back += g * 0.5f;
            if (u < 0f) left += g * 0.5f; else right += g * 0.5f;
        }
        float was = car.y;
        if (sum < car.y - 0.12f) { vy -= 14f * dt; car.y = Math.max(sum, car.y + vy * dt); if (car.y == sum) { car.dipV += vy * 0.5f; vy = 0f; } }
        else { vy = 0f; car.y += (sum - car.y) * Math.min(1f, dt * 16f); }
        float rise = (car.y - was) / Math.max(dt, 1e-3f);
        car.dipV += (-car.dip * 110f - car.dipV * 8f - rise * 3.2f) * Math.min(dt, 0.03f);
        car.dip = Math.max(-0.16f, Math.min(0.12f, car.dip + car.dipV * Math.min(dt, 0.03f)));
        car.was += ((float) Math.atan2(front - back, 2f * h) - car.was) * Math.min(1f, dt * 11f);
        lean += ((float) Math.atan2(right - left, 2f * b) - lean) * Math.min(1f, dt * 9f);
        car.lean = lean;
    }

    private float lean;

    /** The eye of who drives: where, which way, into f. */
    void eye(float[] f) {
        World w = cars.w;
        M4.place(put, car.x, car.y + car.dip, car.z, car.yaw, car.was + car.pitch, car.roll + car.lean);
        float fast = Math.min(1f, Math.abs(v) / TOP), k = w.time;
        float jx = 0.0022f * fast * (M4.sin(k * 37f) + 0.6f * M4.sin(k * 61f + 1f)) + 0.03f * shake * M4.sin(k * 49f), jy = 0.0030f * fast * (M4.sin(k * 43f + 2f) + 0.7f * M4.sin(k * 71f)) + 0.04f * shake * M4.sin(k * 41f + 1f);
        M4.point(p, put, Carriage.SEAT_X + 0.02f + jx, 2.10f + jy, -0.30f);
        f[0] = p[0];
        f[1] = p[1];
        f[2] = p[2];
        f[3] = car.yaw + lead + jx;
        f[4] = (car.was + car.pitch) * 0.75f - 0.12f + nod + jy;
        f[5] = (car.roll + car.lean) * 0.7f;
    }
}
