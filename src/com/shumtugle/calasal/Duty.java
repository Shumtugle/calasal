package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * The pickup on duty and who drives it. It stands before the vets' house from the first, whoever
 * may need it; once the puppy is in, it takes Freedie home: round in the street, over the bridge,
 * up to the terrace and the last house; then it goes back by itself and stands there again. When
 * the town calls, it waits before the last house instead, takes Freedie over the other bridge to
 * the workshop, and comes home the long way round; the job done, it draws up near Freedie. It is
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
    private Cars.Ring way, home, work;
    // along the other way: the middle of the bridge, the boulevard's foot, the workshop; which piece of it is filmed now
    private float over, foot, shop;
    private int leg;
    private static final float[][] LEGS = new float[4][2], RETURN = new float[3][2];
    private float again;
    // along the way: out of the turn before the clinic, onto the bridge's street, the middle of the river, up the hill, the last house
    float turned, street, river, hill, house;
    private boolean struck;
    float waited, crossX, crossZ;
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

    private static void lane(ArrayList<float[]> l, int line, float from, float to) {
        float[] p = new float[4];
        int n = Math.max(1, Math.round(Math.abs(to - from) / 2f));
        float g = Math.signum(to - from);
        for (int i = 0; i <= n; i++) {
            Ways.at(line, from + (to - from) * i / n, p);
            l.add(new float[]{p[0] - p[3] * g * LANE, p[1] + p[2] * g * LANE});
        }
    }

    private static void door(ArrayList<float[]> l, float out, float aside) {
        float[] p = new float[2];
        Quarter.before(out, aside, p);
        l.add(p);
    }

    private void lay() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        float[] s = new float[1];
        // from its place, nose to the avenue, round to the left over the street
        door(l, 4.4f, -5.0f);
        door(l, 4.4f, -4.4f);
        for (int i = 1; i <= 9; i++) {
            double a = Math.PI * i / 10;
            door(l, 8.25f - 3.85f * (float) Math.cos(a), -4.2f + 3.2f * (float) Math.sin(a));
        }
        Ways.from(Ways.THIRD, Quarter.vetsX, Quarter.vetsZ, s);
        float by = s[0];
        lane(l, Ways.THIRD, by - 7f, 0f);
        lane(l, Ways.BRIDGE, 2f, Ways.length(Ways.BRIDGE) - 5f);
        lane(l, Ways.HOME, 5f, Ways.ROUNDEL_AT - 9f);
        // round before the last house
        float[] p = new float[4];
        Ways.at(Ways.HOME, Ways.ROUNDEL_AT, p);
        for (int i = 0; i <= 12; i++) {
            double a = Math.PI * (-0.12 + 1.24 * i / 12);
            float aside = 3.8f * (float) Math.cos(a), on = 3.8f * (float) Math.sin(a);
            l.add(new float[]{p[0] - p[3] * aside + p[2] * on, p[1] + p[2] * aside + p[3] * on});
        }
        lane(l, Ways.HOME, Ways.ROUNDEL_AT - 9f, 5f);
        lane(l, Ways.BRIDGE, Ways.length(Ways.BRIDGE) - 5f, 2f);
        lane(l, Ways.THIRD, 0f, by - 17f);
        door(l, 8.3f, -13.5f);
        door(l, 7.2f, -10.5f);
        door(l, 5.8f, -8.2f);
        door(l, 4.7f, -6.3f);
        way = home = Cars.lay(l, FAST);
        Ways.at(Ways.BRIDGE, Ways.length(Ways.BRIDGE), p);
        crossX = p[0];
        crossZ = p[1];
        turned = near(Ways.THIRD, by - 12f, 0f);
        street = near(Ways.BRIDGE, 2f, 0f);
        Ways.from(Ways.BRIDGE, -257f, 157f, s);
        river = near(Ways.BRIDGE, s[0], 0f);
        hill = near(Ways.HOME, 6f, 0f);
        Ways.at(Ways.HOME, Ways.ROUNDEL_AT + 3.8f, p);
        house = close(p[0], p[1]);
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

    /** The way to the workshop, from before the last house and, round the upper town, back to it. */
    private void upper() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        float[] p = new float[4];
        float high = Ways.length(Ways.HIGH), u = Ways.length(Ways.UPPER), r = 11f;
        int h = Math.round(house) % home.n;
        l.add(new float[]{home.x[h], home.z[h]});
        l.add(new float[]{home.x[(h + 1) % home.n], home.z[(h + 1) % home.n]});
        into(l, Ways.HIGH, high - 7f, 4f, LANE);
        into(l, Ways.UPPER, u - 8f, along(Ways.UPPER, -36f, 342f) + r, 2.5f);
        into(l, Ways.BOULEVARD, along(Ways.BOULEVARD, -36f, 342f) + r, along(Ways.BOULEVARD, 6f, 414f) - r, 3f);
        into(l, Ways.GATES, along(Ways.GATES, 6f, 414f) - r, 9f, 2f);
        into(l, Ways.UPPER, 9f, u - 6f, 2.5f);
        into(l, Ways.HIGH, 6f, high - 7f, LANE);
        Ways.at(Ways.HOME, Ways.ROUNDEL_AT, p);
        for (int i = 0; i <= 12; i++) {
            double a = Math.PI * (1.2 + 1.24 * i / 12);
            float aside = 3.8f * (float) Math.cos(a), on = 3.8f * (float) Math.sin(a);
            l.add(new float[]{p[0] - p[3] * aside + p[2] * on, p[1] + p[2] * aside + p[3] * on});
        }
        way = work = Cars.lay(l, FAST);
        over = close(-209f, 309f, 0, work.n / 2);
        Lot a = Quarter.workshop;
        shop = close(a.wx(a.wide * 0.5f - 4f, -9f), a.wz(a.wide * 0.5f - 4f, -9f), 0, work.n);
        Ways.at(Ways.BOULEVARD, along(Ways.BOULEVARD, -36f, 342f) + 12f, p);
        foot = close(p[0], p[1], 0, work.n / 2);
        again = close(-209f, 309f, work.n / 2, work.n);
        LEGS[0][0] = 0f; LEGS[0][1] = 34f;
        LEGS[1][0] = over - 34f; LEGS[1][1] = over + 30f;
        LEGS[2][0] = foot - 16f; LEGS[2][1] = foot + 62f;
        LEGS[3][0] = shop - 52f; LEGS[3][1] = shop;
    }

    /** How far along its way it is at a place on a line, going out. */
    private float near(int line, float s, float aside) {
        Ways.at(line, s, o);
        // the lane out is the first of the two
        float x = o[0] + o[3] * LANE * (line == Ways.THIRD ? 1f : -1f), z = o[1] - o[2] * LANE * (line == Ways.THIRD ? 1f : -1f);
        return close(x, z);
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
        else if (state == HOMES) stop = way.n - 0.5f - car.s;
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
            if (car.s > LEGS[leg][1] && leg < 3) {
                // over what lies between: the picture goes dark for a moment
                leg++;
                car.s = LEGS[leg][0];
                car.v = FAST;
                sweep(work.x[(int) car.s + 8], work.z[(int) car.s + 8]);
                w.tale.dark = 0.7f;
            } else if (car.s > shop - 0.4f && car.v < 0.15f) { state = DROPS; t = 0f; }
        } else if (state == DROPS) {
            if (!aboard && !w.hunt.held() && !w.folder.held() && !w.glass.held() && t > 6f && dx * dx + dz * dz > 5f * 5f) { state = ROUND; t = 0f; }
        } else if (state == ATTENDS) {
            if (dx * dx + dz * dz > 60f * 60f || t > 60f) { state = ROUND; t = 0f; }
        } else if (state == HOMES) {
            seat();
            if (car.s > RETURN[leg][1] && leg < 2) {
                leg++;
                if (RETURN[leg][0] > car.s) {
                    car.s = RETURN[leg][0];
                    car.v = FAST;
                    sweep(work.x[((int) car.s + 8) % work.n], work.z[((int) car.s + 8) % work.n]);
                    w.tale.dark = 0.7f;
                }
            } else if (car.s > way.n - 1.5f && car.v < 0.3f) {
                way = car.ring = home;
                car.s = house;
                state = THERE;
                t = 0f;
            }
        } else if (state == ROUND) {
            float ex = car.x - w.eyeX, ez = car.z - w.eyeZ, vx = Quarter.vetsX - w.eyeX, vz = Quarter.vetsZ - w.eyeZ;
            if (ex * ex + ez * ez > 130f * 130f && vx * vx + vz * vz > 110f * 110f) stand();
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
        } else if (state == STANDS || state == WAITS) nodTo = 0.45f;                              // reading
        else if (w.tale.step == Prologue.HOME && w.tale.t > 0.7f && w.tale.t < 1.35f) lookTo = -1.25f;
        if (state == TAKES && car.s > river - 14f && car.s < river + 3f) pressTo = 1f;
        look += (lookTo - look) * Math.min(1f, dt * 7f);
        nod += (nodTo - nod) * Math.min(1f, dt * 4f);
        press += (pressTo - press) * Math.min(1f, dt * (pressTo > press ? 5f : 3f));
        // the button, on the bridge: and the storm is over
        if (state == TAKES && !struck && car.s > river - 5f) {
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
    private void stand() {
        way = car.ring = home;
        state = STANDS;
        car.s = car.v = t = 0f;
        cars.place(car, 0.02f);
    }

    /** From before the last house down to where it stands. */
    private void back() {
        way = car.ring = home;
        car.s = house;
        state = BACK;
        t = 0f;
    }

    /** The town has called: it waits before the last house. */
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
        for (int i = 0; i < work.n - 40; i += 2) {
            float dx = work.x[i] - w.x, dz = work.z[i] - w.z, d = (float) Math.sqrt(dx * dx + dz * dz);
            // rather in sight than close, and not right in the way
            float good = Math.abs(d - 11f) + (Math.abs(work.y[i] - w.y) > 4f ? 99f : 0f) + (Solid.open(w.x, w.y + 1.6f, w.z, work.x[i], work.y[i] + 1.6f, work.z[i], 0.2f) < 0.95f ? 40f : 0f);
            if (d > 7f && d < 45f && good < best) { best = good; at = i; }
        }
        if (at < 0) { if (state == DROPS) { state = ROUND; t = 0f; } return; }
        way = car.ring = work;
        car.s = at;
        car.v = car.aside = car.wantAside = 0f;
        sweep(work.x[at], work.z[at]);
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
        float end = work.n;
        RETURN[0][0] = car.s; RETURN[0][1] = Math.min(car.s + 55f, end - 45f);
        RETURN[1][0] = again - 34f; RETURN[1][1] = again + 30f;
        RETURN[2][0] = end - 42f; RETURN[2][1] = end;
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
        leg = 3;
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

    /** The camera for where it is now: by the clinic; beside the bed; the one who drives; within, over the book; from the river; back over the town; from the house. */
    float[] film() {
        float s = car.s, x = car.x, y = car.y + 1.4f, z = car.z, sway = 0.05f * M4.sin(w.time * 1.1f);
        if (s < turned) {
            Quarter.before(13.6f, 5.5f, p3);
            held(p3[0], Quarter.vetsY + 0.7f, p3[1], x, y, z, 0.92f);
        } else if (s < street - 6f) {
            with(-2.9f, 2.15f + sway, 5.2f, 0f, 1.85f, 0.2f, 0.95f);
        } else if (s < river - 24f) {
            with(-1.9f + sway, 1.75f, -6.6f, 0.1f, 1.62f, 0f, 0.80f);
        } else if (s < river + 1.5f) {
            with(0.74f, 1.92f + 0.2f * sway, -1.50f, -0.20f, 1.70f, 0.5f, 1.02f);
        } else if (s < river + 46f) {
            Ways.at(Ways.BRIDGE, 0f, o);
            Ways.from(Ways.BRIDGE, -257f, 157f, p3);
            Ways.at(Ways.BRIDGE, p3[0] + 13f, o);
            held(o[0] - o[3] * 4.6f, Ways.hill(o[0], o[1]) + 1.5f, o[1] + o[2] * 4.6f, x, y + 0.4f, z, 0.9f);
        } else if (s < hill + 38f) {
            with(0.02f, 3.34f + sway, -0.10f, -0.16f, 2.23f, 3.6f, 1.15f);
        } else {
            Ways.at(Ways.HOME, Ways.ROUNDEL_AT + 6.8f, o);
            held(o[0] + o[3] * 4.6f, Ways.hill(o[0], o[1]) + 2.3f, o[1] - o[2] * 4.6f, x, y, z, 0.95f);
        }
        return cam;
    }

    /** The camera of the other way: before the house; by the river; behind the cab, up the boulevard; from the workshop's forecourt. */
    float[] trip() {
        float s = car.s, y = car.y + 1.4f, sway = 0.05f * M4.sin(w.time * 1.1f);
        if (state == HOMES && leg == 2) {
            Ways.at(Ways.HOME, Ways.ROUNDEL_AT - 15f, o);
            held(o[0] - o[3] * 3.6f, Ways.hill(o[0], o[1]) + 1.7f, o[1] + o[2] * 3.6f, car.x, y, car.z, 0.95f);
        } else if (state == HOMES && leg == 0) {
            with(0.7f, 3.3f + sway, 5.4f, -0.1f, 3.1f, -6f, 1.05f);
        } else if (state == HOMES) {
            with(3.4f + 1.2f * M4.sin((s - again) * 0.02f), 2.7f + sway, -7.2f, -0.4f, 1.6f, 1.5f, 1.0f);
        } else if (leg == 0) {
            Ways.at(Ways.HIGH, Ways.length(Ways.HIGH) - 24f, o);
            held(o[0] - o[3] * 4.2f, Ways.hill(o[0], o[1]) + 1.5f, o[1] + o[2] * 4.2f, car.x, y, car.z, 0.66f);
        } else if (leg == 1) {
            with(-3.4f - 1.2f * M4.sin((s - over) * 0.02f), 2.7f + sway, -7.2f, 0.4f, 1.6f, 1.5f, 1.0f);
        } else if (leg == 2) {
            with(0.7f, 3.3f + sway, 5.4f, -0.1f, 3.1f, -6f, 1.05f);
        } else {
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
