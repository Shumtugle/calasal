package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * The pickup on duty and who drives it: a violet one, as most of them are. It stands before the
 * vets' house from the first, whoever may need it; once the puppy is in, it takes Freedie home: up
 * the avenue, past the town hall, up the boulevard to the tall house; then it goes back by itself
 * and stands there again. When the town calls, it waits before the house instead, takes Freedie
 * round to the workshop, and comes back the long way; the job done, it draws up near Freedie. It is
 * a car among the others all the while: it keeps to the right, brakes, and is braked for.
 */
final class Duty {
    static final int STANDS = 0, TAKES = 1, THERE = 2, BACK = 3, WAITS = 4, GOES = 5, DROPS = 6, ROUND = 7, ATTENDS = 8, HOMES = 9;
    /** Where one sits in the bed: on its bench, back to the cab. */
    private static final float BENCH_X = 0.26f, BENCH_Y = Carriage.BED + 0.42f, BENCH_Z = Carriage.BED_FROM + 0.24f;
    private static final float FAST = 9.6f, PICK = 2.0f, BRAKE = 4.2f, LANE = 1.45f;
    final Cars.Car car;
    int state;
    /** Freedie is in the bed. */
    boolean aboard;
    /** Its sign was touched: whoever comes up to it means it. */
    boolean called;
    // for how long it has been, and when
    private float calledFor, calledAt;

    /** The sign over it was touched: Freedie comes to its side, and up. */
    void call() {
        called = true;
        calledFor = 0f;
        calledAt = w.pressed;
        w.log.say("the pickup's sign touched");
    }
    /** How far the one at the wheel has the head turned, bent; how far the right hand is off to the button. */
    float look, nod, press;
    /** How white the picture is: the button struck. */
    float white;
    float t;
    private final Cars cars;
    private World w;
    private Cars.Ring way, home, work, west;
    // along the other way: where it has turned about, the corner, the workshop; which piece is filmed now
    private float about, foot, shop;
    private int leg;
    private static final float[][] RETURN = new float[2][2];
    // along the way: off from the clinic, the avenue's corner, half up it, before the town hall; what is left out, from where to where; the last crossing, the house
    float turned, corner, middle, square, skipFrom, skipTo, last, house;
    private boolean struck;
    float waited;
    /** The crossings where it goes first. */
    final float[][] cross = new float[4][2];
    private float touching, horned = 9f;
    private int shot = -1;
    private final float[] put = new float[16], p3 = new float[3], cam = new float[5], o = new float[4];
    float lens = 1f;

    Duty(Cars cars, Cars.Car car) {
        this.cars = cars;
        this.car = car;
        car.duty = true;
        car.kind = Carriage.PICKUP;
        car.look = Cars.LOOKS;
        car.y = -90f;
    }

    // ---- its way ----

    private static void door(ArrayList<float[]> l, float out, float aside) {
        float[] p = new float[2];
        Quarter.before(out, aside, p);
        l.add(p);
    }

    private void lay() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        // from its place, nose to the avenue, straight on
        door(l, 4.4f, -5.0f);
        door(l, 4.4f, -4.4f);
        door(l, 4.4f, -2.0f);
        float by = along(Ways.THIRD, Quarter.vetsX, Quarter.vetsZ), up = Ways.length(Ways.AVENUE), r = 9f, end = top();
        float third = along(Ways.THIRD, -36f, 142f), avenue = along(Ways.AVENUE, -36f, 142f);
        into(l, Ways.THIRD, by + 6f, third - r, LANE);
        into(l, Ways.AVENUE, avenue + r, up - 3f, 1.9f);
        into(l, Ways.BOULEVARD, 4f, end, 3f);
        turn(l, end);
        into(l, Ways.BOULEVARD, end - 1f, 4f, 3f);
        into(l, Ways.AVENUE, up - 3f, avenue + r, 1.9f);
        into(l, Ways.THIRD, third - r, by - 9f, LANE);
        // round in the street, back to its place
        for (int i = 0; i <= 10; i++) {
            double a = Math.PI * i / 10;
            door(l, 7.7f + 3.0f * (float) Math.cos(a), -12.5f - 3.0f * (float) Math.sin(a));
        }
        door(l, 4.6f, -9f);
        door(l, 4.45f, -6.6f);
        way = home = Cars.lay(l, FAST);
        int half = home.n / 2;
        turned = on(Ways.THIRD, by + 16f, LANE, 0, half);
        corner = on(Ways.THIRD, third - 14f, LANE, 0, half);
        middle = on(Ways.AVENUE, up - 14f, 1.9f, 0, half);
        square = on(Ways.BOULEVARD, 30f, 3f, 0, half);
        skipFrom = on(Ways.BOULEVARD, 66f, 3f, 0, half);
        skipTo = on(Ways.BOULEVARD, 176f, 3f, 0, half);
        Lot b = Loft.base;
        float s = along(Ways.BOULEVARD, b.wx(b.hall.cx, -4f), b.wz(b.hall.cx, -4f));
        last = on(Ways.BOULEVARD, s - 30f, 3f, 0, half);
        house = on(Ways.BOULEVARD, s, 3f, 0, half);
        float[][] at = {{-36f, 142f}, {-60f, 208f}, {-36f, 342f}, {6f, 414f}};
        for (int i = 0; i < at.length; i++) { cross[i][0] = at[i][0]; cross[i][1] = at[i][1]; }
    }

    /** How far up the boulevard it turns about: a little past the house. */
    private static float top() { return along(Ways.BOULEVARD, Loft.base.mx, Loft.base.mz) + 26f; }

    /** About, at a place on the boulevard, from one side of it to the other. */
    private static void turn(ArrayList<float[]> l, float s) {
        float[] p = new float[4];
        Ways.at(Ways.BOULEVARD, s, p);
        for (int i = 1; i < 14; i++) {
            double a = Math.PI * (-0.12 + 1.24 * i / 14);
            float aside = 4.1f * (float) Math.cos(a), on = 4.1f * (float) Math.sin(a) + 1.5f;
            l.add(new float[]{p[0] - p[3] * aside + p[2] * on, p[1] + p[2] * aside + p[3] * on});
        }
    }

    /** On along a street, round the corner into it; from where on it to where, so far aside. */
    private static void into(ArrayList<float[]> l, int line, float from, float to, float aside) {
        float[] p = new float[4], a = l.get(l.size() - 2), e = l.get(l.size() - 1);
        int n = Math.max(1, Math.round(Math.abs(to - from) / 2f));
        float g = Math.signum(to - from), ex = e[0] - a[0], ez = e[1] - a[1];
        Ways.at(line, from, p);
        float fx = p[0] - p[3] * g * aside, fz = p[1] + p[2] * g * aside, dx = p[2] * g, dz = p[3] * g, cross = ex * dz - ez * dx, len = (float) Math.sqrt(ex * ex + ez * ez);
        if (Math.abs(cross) > 0.35f * len) {
            float t = ((fx - e[0]) * dz - (fz - e[1]) * dx) / cross, mx = e[0] + ex * t, mz = e[1] + ez * t;
            for (int i = 1; i < 10; i++) {
                float u = i / 10f, v = 1f - u;
                l.add(new float[]{v * v * e[0] + 2 * u * v * mx + u * u * fx, v * v * e[1] + 2 * u * v * mz + u * u * fz});
            }
        }
        for (int i = 0; i <= n; i++) {
            Ways.at(line, from + (to - from) * i / n, p);
            l.add(new float[]{p[0] - p[3] * g * aside, p[1] + p[2] * g * aside});
        }
    }

    private static float along(int line, float x, float z) {
        float[] s = new float[1];
        Ways.from(line, x, z, s);
        return s[0];
    }

    /** The way to the workshop, from before the house, and round by the upper street back to it. */
    private void upper() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        float r = 11f, end = top(), at = along(Ways.BOULEVARD, 6f, 414f), up = along(Ways.BOULEVARD, -36f, 342f);
        int h = Math.round(house) % home.n;
        l.add(new float[]{home.x[h], home.z[h]});
        l.add(new float[]{home.x[(h + 1) % home.n], home.z[(h + 1) % home.n]});
        into(l, Ways.BOULEVARD, along(Ways.BOULEVARD, home.x[h], home.z[h]) + 3f, end, 3f);
        turn(l, end);
        into(l, Ways.BOULEVARD, end - 1f, at + r, 3f);
        into(l, Ways.GATES, along(Ways.GATES, 6f, 414f) - r, 9f, 2f);
        into(l, Ways.UPPER, 9f, along(Ways.UPPER, -36f, 342f) - r, 2.5f);
        into(l, Ways.BOULEVARD, up + r, along(Ways.BOULEVARD, home.x[h], home.z[h]) - 2f, 3f);
        way = work = Cars.lay(l, FAST);
        Lot a = Quarter.workshop;
        shop = close(a.wx(a.wide * 0.5f - 4f, -9f), a.wz(a.wide * 0.5f - 4f, -9f), 0, work.n);
        about = 2f * (end - along(Ways.BOULEVARD, home.x[h], home.z[h])) + 6f;
        foot = on(Ways.GATES, along(Ways.GATES, 6f, 414f) - r - 6f, 2f, 0, work.n / 2);
    }

    /** The long way round, over the river and by the terrace: only to be met on. */
    private void round() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        float r = 11f, up = along(Ways.BOULEVARD, -36f, 342f), third = along(Ways.THIRD, -36f, 142f), avenue = along(Ways.AVENUE, -36f, 142f), top = Ways.length(Ways.AVENUE);
        float[] p = new float[4];
        Ways.at(Ways.AVENUE, avenue + 9f, p);
        Ways.at(Ways.AVENUE, avenue + 8f, o);
        l.add(new float[]{o[0] - o[3] * 1.9f, o[1] + o[2] * 1.9f});
        l.add(new float[]{p[0] - p[3] * 1.9f, p[1] + p[2] * 1.9f});
        into(l, Ways.AVENUE, avenue + 11f, top - 3f, 1.9f);
        into(l, Ways.BOULEVARD, 4f, up - r, 3f);
        into(l, Ways.UPPER, along(Ways.UPPER, -36f, 342f) + r, Ways.length(Ways.UPPER) - 5f, 2.5f);
        into(l, Ways.HIGH, 5f, Ways.length(Ways.HIGH) - 7f, LANE);
        into(l, Ways.HOME, Ways.ROUNDEL_AT - 9f, 6f, LANE);
        into(l, Ways.BRIDGE, Ways.length(Ways.BRIDGE) - 6f, 4f, LANE);
        into(l, Ways.THIRD, 4f, third - 9f, LANE);
        west = Cars.lay(l, FAST);
    }

    /** How far along the way now laid it is at a place on a line, so far to its right as that runs. */
    private float on(int line, float s, float aside, int from, int to) {
        Ways.at(line, s, o);
        return close(o[0] - o[3] * aside, o[1] + o[2] * aside, from, to);
    }

    private float close(float x, float z) { return close(x, z, 0, way.n); }

    private float close(float x, float z, int from, int to) {
        float best = 1e9f;
        int at = 0;
        for (int i = from; i < to; i++) {
            float dx = way.x[i] - x, dz = way.z[i] - z, d = dx * dx + dz * dz;
            if (d < best) { best = d; at = i; }
        }
        return at;
    }

    // ---- going ----

    void update(float dt) {
        w = cars.w;
        if (way == null) {
            if (Quarter.vetsX == 0f) return;
            lay();
            upper();
            round();
            way = home;
            car.ring = way;
            car.s = 0f;
        }
        t += dt;
        float stop = 99f, dx = w.x - car.x, dz = w.z - car.z;
        if (state == STANDS) stop = 0f;
        else if (state == TAKES) stop = house - car.s;
        else if (state == THERE) stop = 0f;
        else if (state == BACK || state == ROUND) stop = way.n - 0.5f - car.s;
        else if (state == GOES) stop = shop - car.s;
        else if (state == HOMES) stop = end() - car.s;
        boolean moves = state == TAKES || state == BACK || state == GOES || state == ROUND || state == HOMES;
        if (state == ROUND) stop += 9f;
        if (moves) {
            for (int i = 0; i < Cars.MANY; i++) {
                Cars.Car c = cars.all[i];
                if (Math.abs(c.x - car.x) + Math.abs(c.z - car.z) > 40f) continue;
                for (int e = -1; e <= 1; e += 2) stop = Math.min(stop, waited > 5f ? 99f : cars.clear(car, c.x + 1.3f * e * M4.sin(c.yaw), c.y, c.z - 1.3f * e * M4.cos(c.yaw), 0.95f) - 2.4f);
            }
            if (cars.truck.there) {
                // one's own, left standing or going before it
                Cars.Car c = cars.truck.car;
                float d = 99f;
                for (int e = -1; e <= 1; e++) d = Math.min(d, cars.clear(car, c.x + 1.9f * e * M4.sin(c.yaw), c.y, c.z - 1.9f * e * M4.cos(c.yaw), 0.95f));
                stop = Math.min(stop, d - 2.6f);
                if (d < 5f && waited > 2.5f && car.wantAside == 0f) car.wantAside = 2.7f;
                else if (car.wantAside > 2f && d > 40f && !cars.by(car, c.x, c.z)) car.wantAside = 0f;
            }
            if (!aboard && w.foot && !cars.truck.on()) {
                float d = cars.clear(car, w.x, w.y, w.z, 0.8f) - 3.5f;
                stop = Math.min(stop, d);
                if (d < 5f && waited > 2.5f && horned > 4.5f) { horned = 0f; cars.horns++; }
                // stood before for long: round
                if (d < 5f && waited > 4.5f && car.wantAside == 0f) car.wantAside = cars.room(car, -0.8f, w.x, w.y, w.z) ? -0.8f : 2.7f;
                else if (car.wantAside != 0f && d > 40f && !cars.by(car, w.x, w.z)) car.wantAside = 0f;
            }
            horned += dt;
        }
        float want = Math.min(way.fast[(int) car.s % way.n], (float) Math.sqrt(Math.max(0f, 2f * BRAKE * 0.6f * stop))), was = car.v;
        if (!moves) want = 0f;
        if (car.wantAside != car.aside) want = Math.min(want, 3f);
        car.aside += Math.max(-1.6f * dt, Math.min(1.6f * dt, car.wantAside - car.aside)) * Math.min(1f, car.v);
        car.v = want > car.v ? Math.min(want, car.v + PICK * dt) : Math.max(want, car.v - BRAKE * dt);
        waited = car.v < 0.1f && moves ? waited + dt : waited > 5f && car.v < 3f ? waited : 0f;
        car.s = Math.min(way.n - 0.01f, car.s + car.v * dt);
        float acc = (car.v - was) / Math.max(dt, 1e-3f);
        car.pitch += (0.006f * acc - car.pitch) * Math.min(1f, dt * 4f);
        car.dip += ((aboard ? -0.07f : 0f) - car.dip) * Math.min(1f, dt * 5f);
        car.spin += car.v * dt / Carriage.DIMS[car.kind][5];
        cars.place(car, dt);
        if (state == TAKES) {
            if (car.s > skipFrom && car.s < skipTo) {
                // over what lies between: the picture goes dark for a moment
                car.s = skipTo;
                car.v = FAST;
                sweep(home.x[(int) car.s + 8], home.z[(int) car.s + 8]);
                w.tale.dark = 0.7f;
            }
            if (aboard) seat();
            if (car.s > house - 0.4f && car.v < 0.15f) { state = THERE; t = 0f; }
        } else if (state == THERE) {
            // off again once there is no one in the bed and none too near
            if (!aboard && w.tale.cam == null && (t > 3f && dx * dx + dz * dz > 3.2f * 3.2f || t > 9f)) {
                state = BACK;
                t = 0f;
                cars.horns++;
            }
        } else if (state == GOES) {
            if (aboard) seat();
            if (car.s > shop - 0.4f && car.v < 0.15f) { state = DROPS; t = 0f; }
        } else if (state == DROPS) {
            if (!aboard && !w.hunt.held() && !w.folder.held() && !w.glass.held() && !w.recital.held() && t > 6f && dx * dx + dz * dz > 5f * 5f) { state = ROUND; t = 0f; }
        } else if (state == ATTENDS) {
            if (dx * dx + dz * dz > 60f * 60f || t > 60f) { state = ROUND; t = 0f; }
        } else if (state == HOMES) {
            seat();
            if (car.s > RETURN[leg][1] && leg < 1) {
                leg++;
                if (way == west) { way = car.ring = home; car.s = 0f; }
                if (RETURN[leg][0] > car.s) {
                    car.s = RETURN[leg][0];
                    car.v = FAST;
                    sweep(way.x[((int) car.s + 8) % way.n], way.z[((int) car.s + 8) % way.n]);
                    w.tale.dark = 0.7f;
                }
            } else if (car.s > end() - 1.5f && car.v < 0.3f) {
                way = car.ring = home;
                car.s = house;
                state = THERE;
                t = 0f;
            }
        } else if (state == ROUND) {
            float ex = car.x - w.eyeX, ez = car.z - w.eyeZ, vx = Quarter.vetsX - w.eyeX, vz = Quarter.vetsZ - w.eyeZ;
            if (ex * ex + ez * ez > 130f * 130f && vx * vx + vz * vz > 110f * 110f) stand();
            else if (way == home) state = BACK;
            else if (way == west) { if (t > 40f && ex * ex + ez * ez > 60f * 60f) stand(); }
            else if (car.s > way.n - 1.2f) back();
        } else if (state == BACK && car.s > way.n - 1.2f && car.v < 0.2f) {
            state = STANDS;
            car.s = 0f;
            t = 0f;
        } else if (state == BACK) {
            // out of anyone's sight it need not go all the way
            float ex = car.x - w.eyeX, ez = car.z - w.eyeZ, vx = Quarter.vetsX - w.eyeX, vz = Quarter.vetsZ - w.eyeZ;
            if (ex * ex + ez * ez > 130f * 130f && vx * vx + vz * vz > 110f * 110f) stand();
        }
        // who drives: looks at who comes near, else ahead
        float lookTo = 0f, nodTo = 0.04f, pressTo = 0f;
        if ((state == STANDS || state == WAITS) && dx * dx + dz * dz < 144f) {
            float a = (float) Math.IEEEremainder(Math.atan2(dx, -dz) - car.yaw, 2 * Math.PI);
            lookTo = Math.max(-1.3f, Math.min(1.3f, a));
        } else if (state == STANDS || state == WAITS) lookTo = 0.5f * M4.sin(w.time * 0.31f);      // up the street, down the street
        else if (w.tale.step == Prologue.HOME && w.tale.t > 0.7f && w.tale.t < 1.35f) lookTo = -1.25f;
        if (state == TAKES && car.s > square - 20f && car.s < square + 6f) nodTo = -0.12f;          // up at the clock
        look += (lookTo - look) * Math.min(1f, dt * 7f);
        nod += (nodTo - nod) * Math.min(1f, dt * 4f);
        press += (pressTo - press) * Math.min(1f, dt * (pressTo > press ? 5f : 3f));
        // the clock of the town hall strikes: and the storm is over
        if (state == TAKES && !struck && car.s > square) {
            struck = true;
            if (w.mood == World.STORM) {
                white = 1f;
                w.tale.bells++;
            }
        }
        if (white > 0f) {
            if (white == 1f) w.mood(World.EVENING);
            white = Math.max(0f, white - dt * 0.55f);
        }
    }

    /** Before the vets' house again. */
    void stand() {
        way = car.ring = home;
        state = STANDS;
        car.s = car.v = t = 0f;
        cars.place(car, 0.02f);
    }

    /** Where along its way the house is. */
    private float end() { return way == home ? house : way.n - 0.5f; }

    /** From before the house down to where it stands. */
    private void back() {
        way = car.ring = home;
        car.s = house;
        state = BACK;
        t = 0f;
    }

    /** The town has called: it waits before the house. */
    void fetch() {
        if (work == null || aboard) return;
        way = car.ring = work;
        car.s = car.v = 0f;
        car.aside = car.wantAside = 0f;
        state = WAITS;
        t = 0f;
        cars.place(car, 0.02f);
    }

    /** The job is done: it draws up by the roadside not far from Freedie, if a street it knows is near. */
    void attend() {
        if (work == null || aboard || w == null) return;
        float best = 1e9f;
        int at = -1;
        Cars.Ring ring = work;
        for (int k = 0; k < 3; k++) {
            Cars.Ring q = k == 0 ? work : k == 1 ? home : west;
            // the long way round only where no other goes
            if (k == 2 && best < 40f) break;
            for (int i = k == 1 ? 20 : 0; i < (k == 0 ? work.n - 40 : k == 1 ? house - 50f : west.n - 70); i += 2) {
                float dx = q.x[i] - w.x, dz = q.z[i] - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
                // rather in sight than close, and not right in the way
                float good = Math.abs(d - 11f) + (Math.abs(q.y[i] - w.y) > 4f ? 99f : 0f) + (Solid.open(w.x, w.y + 1.6f, w.z, q.x[i], q.y[i] + 1.6f, q.z[i], 0.2f) < 0.95f ? 40f : 0f);
                if (d > 7f && d < 45f && good < best) { best = good; at = i; ring = q; }
            }
        }
        if (at < 0) { if (state == DROPS) { state = ROUND; t = 0f; } return; }
        way = car.ring = ring;
        car.s = at;
        car.v = car.aside = car.wantAside = 0f;
        sweep(way.x[at], way.z[at]);
        cars.place(car, 0.02f);
        state = ATTENDS;
        t = 0f;
        cars.horns++;
    }

    /** Freedie up on the bench, and home. */
    void homeward() {
        aboard = true;
        called = false;
        state = HOMES;
        leg = 0;
        t = waited = 0f;
        float end = way == west ? house : end();
        RETURN[0][0] = car.s; RETURN[0][1] = way == west ? car.s + 60f : Math.min(car.s + 60f, end - 70f);
        RETURN[1][0] = end - 66f; RETURN[1][1] = end;
        w.release();
        w.feet.sits();
        seat();
    }

    /** Not needed there after all. */
    void dismiss() { if (state == WAITS) back(); }

    /** Freedie up on the bench, and off to the workshop. */
    void go() {
        aboard = true;
        called = false;
        state = GOES;
        leg = 0;
        t = waited = 0f;
        w.release();
        w.feet.sits();
        seat();
    }

    /** At the workshop at once. */
    void arrive() {
        if (state != GOES) return;
        car.s = shop;
        car.v = 0f;
        cars.place(car, 0.02f);
        seat();
        state = DROPS;
        t = 0f;
    }

    /** Whether the brum is by the bed, or in it, for long enough to mean it. */
    boolean boarded(float dt) {
        if (way == null || state != STANDS && state != WAITS && state != ATTENDS || !w.foot || w.feet.state != Foot.GROUND && w.feet.state != Foot.AIR) { touching = 0f; return false; }
        float dx = w.x - car.x, dz = w.z - car.z, c = M4.cos(car.yaw), s = M4.sin(car.yaw), u = dx * c + dz * s, v = dz * c - dx * s, up = w.y - car.y;
        if (called) {
            calledFor += dt;
            // a finger set down since: somewhere else, after all
            if (w.pressed > calledAt || u * u + v * v > 18f * 18f) called = false;
            // come as near as the way there lets one, or on the way for long enough
            else if (!w.feet.led() && calledFor > 0.15f || calledFor > 5f) return true;
        }
        boolean in = Math.abs(u) < 1.0f && v > Carriage.BED_FROM - 0.1f && v < Carriage.BED_TO + 0.2f && up > 0.5f && up < 1.6f;
        boolean by = Math.abs(u) < 1.95f && v > -3.7f && v < Carriage.BED_TO + 1.2f && up < 1.7f && w.down;
        touching = in || by ? touching + dt : 0f;
        return in && touching > 0.1f || touching > 0.45f;
    }

    /** Freedie up on the bench, and away. */
    void take() {
        aboard = true;
        called = false;
        state = TAKES;
        struck = false;
        t = waited = 0f;
        shot = -1;
        car.s = car.v = 0f;
        sweep(Quarter.vetsX - 8f, Quarter.vetsZ - 10f);
        w.release();
        w.feet.sits();
        seat();
    }

    /** No car in the way at a place: each ring moved on by so much that there is none. */
    private void sweep(float x, float z) {
        for (int k = 0; k < cars.rings.length; k++) {
            Cars.Ring r = cars.rings[k];
            float best = -1f, by = 0f;
            for (int m = 0; m < 12; m++) {
                float least = 1e9f;
                for (int i = 0; i < Cars.COUNT[k]; i++) {
                    r.at(cars.all[Cars.FROM[k] + i].s + m * 9f, 0f, o);
                    least = Math.min(least, Math.abs(o[0] - x) + Math.abs(o[2] - z));
                }
                if (least > best) { best = least; by = m * 9f; }
            }
            for (int i = 0; i < Cars.COUNT[k]; i++) {
                Cars.Car c = cars.all[Cars.FROM[k] + i];
                c.s = (c.s + by) % r.n;
            }
        }
    }

    /** All the rest of the way at once. */
    void skip() {
        if (state != TAKES && state != HOMES) return;
        way = car.ring = home;
        car.s = house;
        car.v = 0f;
        cars.place(car, 0.02f);
        struck = true;
        if (w.mood == World.STORM) w.mood(World.EVENING);
        seat();
        state = THERE;
        t = 0f;
    }

    private void frame() {
        float a = Cars.slope(car);
        M4.place(put, car.x, car.y + car.dip, car.z, car.yaw, a, 0f);
    }

    private void seat() {
        frame();
        M4.point(p3, put, BENCH_X, BENCH_Y, BENCH_Z);
        w.x = p3[0];
        w.y = p3[1];
        w.z = p3[2];
        w.yaw = car.yaw + 3.14159f;
        w.speed = 0f;
    }

    /** Down from the bed, by its side, to the house. */
    void off() {
        aboard = false;
        frame();
        M4.point(p3, put, 1.95f, 0f, 1.4f);
        w.put(p3[0], p3[2], car.yaw + 1.5708f);
        w.y = Solid.floor(p3[0], p3[2], car.y + 1f);
        w.feet.place();
        w.eye.cut();
    }

    // ---- filmed ----

    private void held(float x, float y, float z, float tx, float ty, float tz, float wide) {
        float dx = tx - x, dz = tz - z;
        cam[0] = x;
        cam[1] = y;
        cam[2] = z;
        cam[3] = (float) Math.atan2(dx, -dz);
        cam[4] = (float) Math.atan2(ty - y, Math.sqrt(dx * dx + dz * dz)) - 0.10f * Math.min(1f, wide);
        lens = wide;
    }

    /** From a place that goes with the car to another that does. */
    private void with(float x, float y, float z, float tx, float ty, float tz, float wide) {
        frame();
        M4.point(p3, put, x, y, z);
        float ax = p3[0], ay = p3[1], az = p3[2];
        M4.point(p3, put, tx, ty, tz);
        held(ax, Math.max(ay, Land.drive(ax, az) + 0.5f), az, p3[0], p3[1], p3[2], wide);
    }

    /** By the roadside: so far along a line, so far to the right of it, so high, looking at the car. */
    private void by(int line, float s, float aside, float high, float up, float wide) {
        Ways.at(line, s, o);
        float x = o[0] - o[3] * aside, z = o[1] + o[2] * aside;
        held(x, Ways.hill(x, z) + high, z, car.x, car.y + up, car.z, wide);
    }

    private static float houseAt() { return along(Ways.BOULEVARD, Loft.base.wx(Loft.base.hall.cx, -4f), Loft.base.wz(Loft.base.hall.cx, -4f)); }

    /** The camera for where it is now: by the clinic; beside the bed; the one who drives; before the town hall, whose clock strikes; back over the town and the sea; from up the street, the house over it. */
    float[] film() {
        float s = car.s, x = car.x, y = car.y + 1.4f, z = car.z, sway = 0.05f * M4.sin(w.time * 1.1f);
        if (s < turned) {
            Quarter.before(13.6f, 5.5f, p3);
            held(p3[0], Quarter.vetsY + 0.7f, p3[1], x, y, z, 0.92f);
        } else if (s < corner) with(-2.9f, 2.15f + sway, 5.2f, 0f, 1.85f, 0.2f, 0.95f);
        else if (s < middle) with(-1.9f + sway, 1.75f, -6.6f, 0.1f, 1.62f, 0f, 0.80f);
        else if (s < skipTo) by(Ways.BOULEVARD, 74f, -4.4f, 1.5f, 3.2f, 0.95f);
        else if (s < last) with(0.02f, 3.34f + sway, -0.10f, -0.16f, 2.23f, 3.6f, 1.15f);
        else by(Ways.BOULEVARD, houseAt() + 13f, -6.4f, 1.3f, 3.4f, 1.15f);
        return cam;
    }

    /** The camera of the other way: before the house; beside the cab; from the workshop's forecourt; and home again. */
    float[] trip() {
        float s = car.s, y = car.y + 1.4f, sway = 0.05f * M4.sin(w.time * 1.1f);
        if (state == HOMES && leg == 1) by(Ways.BOULEVARD, houseAt() + 13f, -6.4f, 1.3f, 3.4f, 1.15f);
        else if (state == HOMES) with(0.7f, 3.3f + sway, 5.4f, -0.1f, 3.1f, -6f, 1.05f);
        else if (s < about) by(Ways.BOULEVARD, houseAt() - 9f, -6.8f, 1.6f, 1.8f, 0.95f);
        else if (s < foot) with(-3.4f - 1.2f * M4.sin((s - about) * 0.02f), 2.7f + sway, -7.2f, 0.4f, 1.6f, 1.5f, 1.0f);
        else if (s < shop - 34f) with(0.7f, 3.3f + sway, 5.4f, -0.1f, 3.1f, -6f, 1.05f);
        else {
            Lot a = Quarter.workshop;
            held(a.wx(18f, -6.2f), a.floor + 1.7f, a.wz(18f, -6.2f), car.x, y, car.z, 0.9f);
        }
        return cam;
    }

    /** By the driver's open window. */
    float[] window() {
        with(Carriage.SEAT_X - 1.42f, 1.98f, -1.10f, Carriage.SEAT_X - 0.02f, 1.98f, Carriage.SEAT_Z - 0.10f, 0.50f);
        return cam;
    }

    // ---- who drives ----

    static final float[] LEFT = new float[3], RIGHT = new float[3];

    /** The one at the wheel as it sits now: into its bones, on the car as it stands. */
    void pose(Brum b) {
        frame();
        sit(b.moves, -look, nod, press, car.steer, b.q, b.p);
        M4.point(p3, put, Carriage.SEAT_X, Carriage.SEAT_Y, Carriage.SEAT_Z);
        b.set(p3[0], p3[1], p3[2], car.yaw);
    }

    /** The same at one's own wheel, which is wider: the hands go round with its rim. */
    static void hold(Moves v, float look, float nod, float turn, float[] q, float[] p) {
        float r = Carriage.RIM - 0.01f, c = r * M4.cos(turn), s = r * M4.sin(turn), up = M4.cos(Carriage.LEANT), on = M4.sin(Carriage.LEANT);
        LEFT[0] = -c; LEFT[1] = 0.40f - s * up; LEFT[2] = -0.50f + s * on;
        RIGHT[0] = c; RIGHT[1] = 0.40f + s * up; RIGHT[2] = -0.50f - s * on;
        Poses.sit(v, 0.06f, 1.35f, 1.0f, look, nod, LEFT, RIGHT, q, p);
    }

    static void sit(Moves v, float look, float nod, float press, float steer, float[] q, float[] p) {
        float a = steer * 0.9f;
        LEFT[0] = -0.17f * M4.cos(a); LEFT[1] = 0.37f - 0.12f * M4.sin(a); LEFT[2] = -0.47f;
        RIGHT[0] = 0.17f * M4.cos(a) + (0.38f - 0.17f * M4.cos(a)) * press;
        RIGHT[1] = 0.37f + 0.12f * M4.sin(a) - 0.05f * press;
        RIGHT[2] = -0.47f - 0.18f * press;
        Poses.sit(v, 0.06f, 1.35f, 1.0f, look, nod, LEFT, RIGHT, q, p);
    }
}
