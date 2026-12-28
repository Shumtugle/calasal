package com.shumtugle.calasal;

/**
 * Freedie as a passenger: any pickup in the streets takes one along. Its sign touched, it pulls up,
 * the brum runs to it and is up on the bench; then the town goes by, and the finger only turns the
 * eye. Down again by the button, or by a leap: the driver need not stop for it.
 */
final class Fare {
    private static final int NONE = 0, HAILED = 1, UP = 2, RIDES = 3, DOWN = 4;
    private static final float HOP = 0.55f, NEAR = 15f;
    private static final float BENCH_X = 0.26f, BENCH_Y = Carriage.BED + 0.42f, BENCH_Z = Carriage.BED_FROM + 0.24f;
    private final Cars cars;
    /** The one that takes the brum along; null, none. */
    Cars.Car car;
    private int state;
    // the last touch to steer before its sign was touched: one after that calls it off, a thumb that lies there all along does not
    private float since;
    private float t, fromX, fromY, fromZ, toX, toY, toZ;
    /** The eye's way round the car: 0, behind it; how long it has been left alone. */
    float round, left;
    private final float[] put = new float[16], p = new float[3];

    Fare(Cars cars) { this.cars = cars; }

    /** Whether the brum sits in it, or is on the way up or down. */
    boolean on() { return state >= UP; }

    /** Whether one may get down here: not on the stretch behind the barriers. */
    boolean mayLeave() { return state == RIDES && !cars.shut(car); }

    /** The pickup close by that would stop for one; null, none. */
    Cars.Car offered() {
        World w = cars.w;
        if (state != NONE || !w.tale.home || cars.riding != null || cars.truck.on()) return null;
        float best = NEAR * NEAR;
        Cars.Car o = null;
        for (int i = 0; i < cars.all.length; i++) {
            Cars.Car c = cars.all[i];
            if (c == cars.truck.car) continue;
            if (c.kind != Carriage.PICKUP || c.duty && !(cars.duty.state == Duty.STANDS && !cars.w.busy() || cars.duty.state == Duty.ATTENDS || cars.duty.state == Duty.WAITS && (cars.w.hunt.phase == Hunt.ERRAND || cars.w.folder.phase == Folder.ERRAND || cars.w.glass.phase == Glass.ERRAND)) || !c.duty && cars.shut(c)) continue;
            float dx = c.x - w.x, dz = c.z - w.z, d = dx * dx + dz * dz;
            if (d < best && Math.abs(c.y - w.y) < 1.6f) { best = d; o = c; }
        }
        return o;
    }

    void hail(Cars.Car c) {
        if (c.duty) {
            // that one has its own way
            cars.duty.call();
            side(c, 1.75f);
            cars.w.feet.lead(new float[][]{{p[0], p[2]}});
            return;
        }
        car = c;
        state = HAILED;
        t = 0f;
        since = cars.w.pressed;
        cars.w.log.say("a pickup's sign touched");
    }

    /** It is held for the brum. */
    boolean holds(Cars.Car c) { return c == car && (state == HAILED || state == UP); }

    /** Asked to be let down, on a stretch where one cannot be. */
    boolean wants;

    private World w0() { return cars.w; }

    void clear() {
        wants = false;
        state = NONE;
        car = null;
    }

    /** A place beside the bed, on the side the brum is, so far out. */
    private void side(Cars.Car c, float out) {
        World w = cars.w;
        float u = (w.x - c.x) * M4.cos(c.yaw) + (w.z - c.z) * M4.sin(c.yaw);
        M4.place(put, c.x, c.y, c.z, c.yaw, Cars.slope(c), 0f);
        M4.point(p, put, u < 0f ? -out : out, 0f, 1.5f);
    }

    private void bench() {
        M4.place(put, car.x, car.y + car.dip, car.z, car.yaw, Cars.slope(car), 0f);
        M4.point(p, put, BENCH_X, BENCH_Y, BENCH_Z);
    }

    /** The cars have gone on by a frame. */
    void update(float dt) {
        if (state == NONE) return;
        World w = cars.w;
        t += dt;
        if (!w.foot || w.tale.step != Prologue.OVER || state != HAILED && w.feet.state != Foot.SITS || state == HAILED && (w.feet.state != Foot.GROUND && w.feet.state != Foot.AIR || t > 9f || w.pressed > since)) {
            clear();
            return;
        }
        if (state == HAILED) {
            side(car, 1.75f);
            float dx = p[0] - w.x, dz = p[2] - w.z, d = dx * dx + dz * dz;
            if ((d < 1.3f * 1.3f || t > 3f && d < 3.4f * 3.4f) && car.v < 1.5f) {
                state = UP;
                from();
                w.feet.sits();
                cars.horns++;
                round = left = 0f;
            } else w.feet.lead(new float[][]{{p[0], p[2]}});
            return;
        }
        w.speed = w.vx = w.vz = 0f;
        if (state == DOWN) {
            float k = Math.min(1f, t / HOP);
            arc(toX, toY, toZ, k);
            if (k < 1f) return;
            clear();
            w.y = toY + 0.05f;
            w.feet.place();
            w.eye.turned();
            return;
        }
        bench();
        float k = state == UP ? Math.min(1f, t / HOP) : 1f;
        arc(p[0], p[1], p[2], k);
        float want = car.yaw + 3.14159f;
        w.yaw += (float) Math.IEEEremainder(want - w.yaw, 2 * Math.PI) * (k < 1f ? Math.min(1f, dt * 9f) : 1f);
        if (state == UP && k >= 1f) { state = RIDES; t = 0f; }
        if (wants && mayLeave()) { off(); return; }
        if (car.v > 3f) w.hearts.drift(0.2f);
        left += dt;
    }

    private void from() {
        World w = cars.w;
        t = 0f;
        fromX = w.x;
        fromY = w.y;
        fromZ = w.z;
    }

    private void arc(float x, float y, float z, float k) {
        World w = cars.w;
        w.x = fromX + (x - fromX) * k;
        w.z = fromZ + (z - fromZ) * k;
        w.y = fromY + (y - fromY) * k + 3.2f * k * (1f - k);
    }

    /** Down, on the pavement's side if there is room, a little on in the way it goes. */
    void off() {
        if (!on() || state == DOWN) return;
        // where one cannot be let down, at the first place one can
        if (!mayLeave()) { wants = !wants; w0().log.say(wants ? "asks to be let down, as soon as it can be" : "rides on after all"); return; }
        wants = false;
        World w = cars.w;
        float on = car.v * HOP * 0.8f;
        for (int i = 0; i < 4; i++) {
            float u = i == 0 ? 2.1f : i == 1 ? -2.1f : i == 2 ? 2.9f : 0f, v = i == 3 ? 4.2f : 1.4f;
            M4.place(put, car.x, car.y, car.z, car.yaw, 0f, 0f);
            M4.point(p, put, u, 0f, v - on);
            float g = Solid.floor(p[0], p[2], car.y + 0.6f);
            if (i < 3 && (Math.abs(g - car.y) > 0.9f || Solid.inside(p[0], p[2], g + 0.5f, g + 2.2f))) continue;
            toX = p[0];
            toY = g;
            toZ = p[2];
            break;
        }
        state = DOWN;
        from();
        w.yaw = car.yaw + (car.v > 1f ? 0f : 0.9f);
    }

    /** The finger goes aside: the eye goes round. */
    void turn(float by) {
        round = (float) Math.IEEEremainder(round + by * 1.6f, 2 * Math.PI);
        left = 0f;
    }
}
