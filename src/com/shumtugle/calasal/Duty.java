package com.shumtugle.calasal;

import java.util.ArrayList;

/**
 * The pickup on duty and who drives it. It stands before the vets' house from the first, whoever
 * may need it; once the puppy is in, it takes Freedie home: round in the street, over the bridge,
 * up to the terrace and the last house; then it goes back by itself and stands there again. It is
 * a car among the others all the while: it keeps to the right, brakes, and is braked for.
 */
final class Duty {
    static final int STANDS = 0, TAKES = 1, THERE = 2, BACK = 3;
    /** Where one sits in the bed: on its bench, back to the cab. */
    private static final float BENCH_X = 0.26f, BENCH_Y = Carriage.BED + 0.42f, BENCH_Z = Carriage.BED_FROM + 0.24f;
    private static final float FAST = 9.6f, PICK = 2.0f, BRAKE = 4.2f, LANE = 1.45f;
    final Cars.Car car;
    int state;
    /** Freedie is in the bed. */
    boolean aboard;
    /** Its sign was touched: whoever comes up to it means it. */
    boolean called;
    /** How far the one at the wheel has the head turned, bent; how far the right hand is off to the button. */
    float look, nod, press;
    /** How white the picture is: the button struck. */
    float white;
    float t;
    private final Cars cars;
    private World w;
    private Cars.Ring way;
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
        way = Cars.lay(l, FAST);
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

    /** How far along its way it is at a place on a line, going out. */
    private float near(int line, float s, float aside) {
        Ways.at(line, s, o);
        // the lane out is the first of the two
        float x = o[0] + o[3] * LANE * (line == Ways.THIRD ? 1f : -1f), z = o[1] - o[2] * LANE * (line == Ways.THIRD ? 1f : -1f);
        return close(x, z);
    }

    private float close(float x, float z) {
        float best = 1e9f;
        int at = 0;
        for (int i = 0; i < way.n; i++) {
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
            car.ring = way;
            car.s = 0f;
        }
        t += dt;
        float stop = 99f, dx = w.x - car.x, dz = w.z - car.z;
        if (state == STANDS) stop = 0f;
        else if (state == TAKES) stop = house - car.s;
        else if (state == THERE) stop = 0f;
        else if (state == BACK) stop = way.n - 0.5f - car.s;
        if (state == TAKES || state == BACK) {
            for (int i = 0; i < Cars.MANY; i++) {
                Cars.Car c = cars.all[i];
                if (Math.abs(c.x - car.x) + Math.abs(c.z - car.z) > 40f) continue;
                for (int e = -1; e <= 1; e += 2) stop = Math.min(stop, waited > 5f ? 99f : cars.clear(car, c.x + 1.3f * e * M4.sin(c.yaw), c.y, c.z - 1.3f * e * M4.cos(c.yaw), 0.95f) - 2.4f);
            }
            if (!aboard && w.foot) {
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
        if (state == STANDS || state == THERE) want = 0f;
        if (car.wantAside != car.aside) want = Math.min(want, 3f);
        car.aside += Math.max(-1.6f * dt, Math.min(1.6f * dt, car.wantAside - car.aside)) * Math.min(1f, car.v);
        car.v = want > car.v ? Math.min(want, car.v + PICK * dt) : Math.max(want, car.v - BRAKE * dt);
        waited = car.v < 0.1f && (state == TAKES || state == BACK) ? waited + dt : waited > 5f && car.v < 3f ? waited : 0f;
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
        } else if (state == BACK && car.s > way.n - 1.2f && car.v < 0.2f) {
            state = STANDS;
            car.s = 0f;
            t = 0f;
        } else if (state == BACK) {
            // out of anyone's sight it need not go all the way
            float ex = car.x - w.eyeX, ez = car.z - w.eyeZ, vx = Quarter.vetsX - w.eyeX, vz = Quarter.vetsZ - w.eyeZ;
            if (ex * ex + ez * ez > 130f * 130f && vx * vx + vz * vz > 110f * 110f) { state = STANDS; car.s = car.v = 0f; }
        }
        // who drives: looks at who comes near, else ahead
        float lookTo = 0f, nodTo = 0.04f, pressTo = 0f;
        if (state == STANDS && dx * dx + dz * dz < 144f) {
            float a = (float) Math.IEEEremainder(Math.atan2(dx, -dz) - car.yaw, 2 * Math.PI);
            lookTo = Math.max(-1.3f, Math.min(1.3f, a));
        } else if (state == STANDS) nodTo = 0.45f;                              // reading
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

    /** Whether the brum is by the bed, or in it, for long enough to mean it. */
    boolean boarded(float dt) {
        if (way == null || state != STANDS || !w.foot || w.feet.state != Foot.GROUND && w.feet.state != Foot.AIR) { touching = 0f; return false; }
        float dx = w.x - car.x, dz = w.z - car.z, c = M4.cos(car.yaw), s = M4.sin(car.yaw), u = dx * c + dz * s, v = dz * c - dx * s, up = w.y - car.y;
        boolean in = Math.abs(u) < 1.0f && v > Carriage.BED_FROM - 0.1f && v < Carriage.BED_TO + 0.2f && up > 0.5f && up < 1.6f;
        boolean by = Math.abs(u) < 1.95f && v > -3.7f && v < Carriage.BED_TO + 1.2f && up < 1.7f && (w.down || called);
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
        sweep();
        w.release();
        w.feet.sits();
        seat();
    }

    /** No car in the way of the turn: each ring moved on by so much that there is none. */
    private void sweep() {
        for (int k = 0; k < 2; k++) {
            Cars.Ring r = cars.rings[k];
            float best = -1f, by = 0f;
            for (int m = 0; m < 12; m++) {
                float least = 1e9f;
                for (int i = 0; i < Cars.EACH; i++) {
                    r.at(cars.all[k * Cars.EACH + i].s + m * 9f, 0f, o);
                    least = Math.min(least, Math.abs(o[0] - Quarter.vetsX + 8f) + Math.abs(o[2] - Quarter.vetsZ + 10f));
                }
                if (least > best) { best = least; by = m * 9f; }
            }
            for (int i = 0; i < Cars.EACH; i++) {
                Cars.Car c = cars.all[k * Cars.EACH + i];
                c.s = (c.s + by) % r.n;
            }
        }
    }

    /** All the rest of the way at once. */
    void skip() {
        if (state != TAKES) return;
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

    /** By the driver's open window. */
    float[] window() {
        with(Carriage.SEAT_X - 1.42f, 1.98f, -1.10f, Carriage.SEAT_X - 0.02f, 1.98f, Carriage.SEAT_Z - 0.10f, 0.50f);
        return cam;
    }

    // ---- who drives ----

    private static final float[] LEFT = new float[3], RIGHT = new float[3];

    /** The one at the wheel as it sits now: into its bones, on the car as it stands. */
    void pose(Brum b) {
        frame();
        sit(b.moves, -look, nod, press, car.steer, b.q, b.p);
        M4.point(p3, put, Carriage.SEAT_X, Carriage.SEAT_Y, Carriage.SEAT_Z);
        b.set(p3[0], p3[1], p3[2], car.yaw);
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
