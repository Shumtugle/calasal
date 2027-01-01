package com.shumtugle.calasal;

/**
 * Who holds the camera. It keeps behind the brum by its own will, not on a stick: it looks for a
 * place from which the brum is seen, goes round what stands between, rises where there is no room
 * behind, stands back for a jump, looks down for a landing, comes aside before a mirror, and, when
 * nothing has happened for a while, takes a slow walk round.
 */
final class Operator {
    private static final float[] ROUND = {0f, 0.35f, -0.35f, 0.75f, -0.75f, 1.2f, -1.2f}, UP = {0f, 0.32f, 0.75f};
    private static final float BALL = 0.32f, HEAD = 1.72f;

    private final World w;
    float x, y, z, yaw, pitch, roll;
    // where the eye is round the brum: its way (0 behind), its rise, how far; how fast each is going
    private float round, rise = 0.17f, far = 5f, roundV, riseV, farV;
    // the heading it goes by, following after; where it has chosen to stand; how long nothing has happened
    private float heading, atRound, atUp, idle, wait, look = 1.7f, dip, base, shoulder = 1f;
    private boolean fresh = true;

    Operator(World w) { this.w = w; }

    /** A cut: at once where it should be. */
    void cut() { fresh = true; }

    private static float wrap(float a) { return (float) Math.IEEEremainder(a, 2 * Math.PI); }

    private final float[] film = new float[6];
    private boolean rode;

    /** In a cage going up: not from behind, there is no room; from the well, and from the roof. */
    private void ride(float dt) {
        boolean cut = w.lift.film(film);
        float k = cut ? 1f : Math.min(1f, dt * 7f);
        x += (film[0] - x) * k;
        y += (film[1] - y) * k;
        z += (film[2] - z) * k;
        float dx = film[3] - x, dz = film[5] - z, l = (float) Math.sqrt(dx * dx + dz * dz);
        float to = (float) Math.atan2(dx, -dz), up = (float) Math.atan2(film[4] - y, Math.max(l, 0.3f));
        yaw = cut ? to : yaw + wrap(to - yaw) * Math.min(1f, dt * 8f);
        pitch = cut ? up : pitch + (up - pitch) * Math.min(1f, dt * 8f);
        rode = true;
    }

    /** With a car the brum sits in: round it where the finger has it, behind it at first; nearer where a wall comes. */
    private void along(float dt, Fare f) {
        Cars.Car c = f.car;
        float k = Math.min(1f, dt * 4f);
        if (!rode) { heading = (float) Math.atan2(c.x - x, z - c.z); round = 0f; far = (float) Math.sqrt((x - c.x) * (x - c.x) + (z - c.z) * (z - c.z)); rise = 0.2f; }
        heading += wrap(c.yaw + f.round - heading) * k;
        float a = 0.30f * M4.cos(f.round);
        far += (7.4f - far) * k;
        rise += (0.17f + 0.05f * Math.abs(M4.sin(f.round)) - rise) * k;
        float px = c.x, py = c.y + 2.35f, pz = c.z;
        put(px, py, pz, 0f, rise, far);
        float open = Solid.open(px, py, pz, at[0], at[1], at[2], BALL);
        if (open < 1f) put(px, py, pz, 0f, rise, Math.max(2.6f, open * far - 0.1f));
        x = at[0];
        z = at[2];
        y = Math.max(at[1], Land.drive(x, z) + 0.5f) + 0.012f * M4.sin(w.time * 1.7f);
        float tx = c.x + M4.sin(c.yaw) * 2.2f * a, tz = c.z - M4.cos(c.yaw) * 2.2f * a, dx = tx - x, dz = tz - z, l = (float) Math.sqrt(dx * dx + dz * dz);
        yaw = (float) Math.atan2(dx, -dz);
        pitch = (float) Math.atan2(c.y + 1.95f - y, Math.max(l, 0.3f));
        rode = true;
    }

    /** By the sofa: before it and to its left hand, the great window behind; round it where the finger has it. */
    private void by(float dt) {
        House h = w.house;
        float k = fresh ? 1f : Math.min(1f, dt * 3f), a = 0.76f - h.round + 0.05f * M4.sin(w.time * 0.21f), u = Loft.SOFA_X + 0.1f, v = Loft.SOFA_Z - 0.1f, d = 4.5f;
        // in the house's own frame, kept from its walls
        float eu = u + d * M4.sin(a), ev = v + d * M4.cos(a);
        eu = Math.max(0.95f, Math.min(Loft.WIDE - 1.5f, eu));
        ev = Math.max(0.75f, Math.min(Loft.DEEP - 1.7f, ev));
        float gx = House.x(eu, ev), gz = House.z(eu, ev), gy = Loft.lot.floor + 2.15f;
        x += (gx - x) * k;
        y += (gy - y) * k;
        z += (gz - z) * k;
        float tu = u - 0.55f, tx = House.x(tu, v), tz = House.z(tu, v), dx = tx - x, dz = tz - z;
        yaw = (float) Math.atan2(dx, -dz) + 0.003f * M4.sin(w.time * 0.83f);
        pitch = (float) Math.atan2(Loft.lot.floor + 1.15f - y, Math.sqrt(dx * dx + dz * dz));
        rode = true;
        fresh = false;
    }

    /** What it was taken along by has let the brum go. */
    void turned() { after(); }

    /** The ride over: it goes on from where it stands, round to behind. */
    private void after() {
        rode = false;
        heading = w.yaw;
        base = w.y;
        float dx = w.x - x, dz = z - w.z, dy = y - base - HEAD, l = (float) Math.sqrt(dx * dx + dz * dz);
        round = wrap((float) Math.atan2(dx, dz) - heading);
        rise = (float) Math.atan2(dy, l);
        far = (float) Math.sqrt(l * l + dy * dy);
        roundV = riseV = farV = atRound = atUp = idle = 0f;
    }

    /** At the wheel: through the brum's own eyes, or from behind the pickup. */
    private void wheel(float dt, Truck t) {
        if (t.cabin && t.drives()) {
            t.eye(film);
            x = film[0];
            y = film[1];
            z = film[2];
            yaw = film[3];
            pitch = film[4];
            roll = film[5];
            rode = true;
            behind = false;
            return;
        }
        Cars.Car c = t.car;
        if (!behind) { heading = c.yaw; far = 8.2f; rise = 0.24f; behind = true; }
        heading += wrap(c.yaw + (t.v < -0.5f ? 0.5f * t.steer : 0f) - heading) * Math.min(1f, dt * 3.2f);
        far += (7.6f + 0.13f * Math.abs(t.v) - far) * Math.min(1f, dt * 3f);
        float px = c.x, py = c.y + 2.3f, pz = c.z;
        put(px, py, pz, 0f, rise, far);
        float open = Solid.open(px, py, pz, at[0], at[1], at[2], BALL);
        if (open < 1f) put(px, py, pz, 0f, rise, Math.max(3.4f, open * far - 0.1f));
        x = at[0];
        z = at[2];
        y = Math.max(at[1], Land.drive(x, z) + 0.6f) + 0.02f * t.shake * M4.sin(w.time * 41f);
        float tx = c.x + M4.sin(c.yaw) * 3.2f, tz = c.z - M4.cos(c.yaw) * 3.2f, dx = tx - x, dz = tz - z;
        yaw = (float) Math.atan2(dx, -dz);
        pitch = (float) Math.atan2(c.y + 1.7f - y, Math.sqrt(dx * dx + dz * dz));
        rode = true;
    }

    private boolean behind;

    void shoot(float dt, Foot f) {
        roll = 0f;
        if (w.wheeled()) {
            wheel(dt, w.cars.truck);
            return;
        }
        behind = false;
        if (f.state == Foot.LIFT) {
            ride(dt);
            return;
        }
        if (w.cars != null && w.cars.fare.on()) {
            along(dt, w.cars.fare);
            return;
        }
        if (w.house.sits) {
            by(dt);
            return;
        }
        if (rode) after();
        float px = w.x, pz = w.z, py;
        if (fresh) {
            heading = w.yaw;
            round = roundV = riseV = farV = atRound = atUp = idle = 0f;
            rise = 0.17f;
            far = 5.6f;
            base = w.y;
        }
        // small steps up and down are not worth shaking the picture for
        base += (w.y - base) * Math.min(1f, dt * (f.state == Foot.GROUND ? 9f : 14f));
        py = base + HEAD;
        boolean air = f.state == Foot.AIR, climbs = f.state == Foot.CLIMB, swims = f.state == Foot.SWIM;
        heading += wrap(w.yaw - heading) * Math.min(1f, dt * (climbs ? 2f : 4.5f));

        // what this moment asks for
        float wantFar = 5.7f + 0.15f * Math.max(0f, w.speed - 1.9f), wantRise = 0.17f, wantRound = 0f, wantLook = 1.75f, ahead = 4f;
        if (air) {
            float high = Math.min(1f, f.above / 9f);
            wantFar = 7.2f + 1.8f * high;
            wantRise = 0.24f + 0.26f * high;
            wantLook = 1.5f - 1.6f * high;
        } else if (climbs) {
            wantFar = 6.6f;
            wantRise = -0.08f;
            wantRound = 0.62f;
            wantLook = 2.5f;
            ahead = 0.4f;
        } else if (swims) {
            wantFar = 5.2f;
            wantRise = 0.30f;
            wantLook = 0.9f;
        } else {
            // near an edge: over the shoulder, down at what is below
            float ex = px + M4.sin(w.yaw) * 2.4f, ez = pz - M4.cos(w.yaw) * 2.4f, drop = w.y - Math.max(Solid.floor(ex, ez, w.y + 0.5f), 0f);
            if (drop > 2.5f) {
                float k = Math.min(1f, (drop - 2.5f) / 5f);
                wantRise += 0.30f * k;
                wantLook -= 1.0f * k;
                wantFar += 0.8f * k;
            }
        }
        boolean indoors = !air && !climbs && Hall.by(px, w.y, pz) != null;
        if (indoors) {
            // under a ceiling: lower, closer
            wantFar = 4.1f + 0.08f * w.speed;
            wantRise = 0.07f;
            wantLook = 1.6f;
        }
        if (!air && !climbs && Loft.in(px, w.y, pz)) {
            // a high hall: a little closer than out of doors, a little higher
            wantFar = 4.7f;
            wantRise = 0.13f;
            wantLook = 1.65f;
            // between the sofa's back and the wall: over that back
            if (Loft.at(px, w.y, pz) == Loft.HALL && Loft.inZ(px, pz) < Loft.SOFA_Z - 0.9f && Loft.inX(px, pz) > Loft.SOFA_X - 2.4f) { wantFar = 3.2f; wantRise = 0.34f; }
        }
        if (!air && !climbs && Council.in(px, w.y, pz)) {
            boolean small = Council.papers(px, w.y, pz);
            wantFar = small ? 3.9f : 5.2f;
            wantRise = small ? 0.16f : 0.13f;
            wantLook = 1.7f;
            // over the shoulder: who sits behind the counter is not to be hidden by who stands before it
            if (small && Math.cos(w.yaw - Council.lot.yaw + 1.5708f) > 0.5f) { wantRound = 0.40f; wantFar = 2.9f; wantRise = 0.20f; }
        }
        if (!air && !climbs && Odeon.in(px, w.y, pz)) {
            wantFar = 5.0f;
            wantRise = 0.15f;
            wantLook = 1.7f;
        }
        boolean still = w.tale.step == Prologue.OVER && !w.down && f.state == Foot.GROUND && w.speed < 0.2f;
        idle = still ? idle + dt : 0f;
        float mx = w.x - Town.mirrorX, mz = Town.MIRROR_Z - w.z;
        boolean mirror = !air && mz > 0f && mz < 7f && Math.abs(mx) < 4f && -M4.cos(w.yaw) > 0.55f;
        // the one at home, over the basin: from its left hand, so that both faces are to be seen
        boolean basin = !air && Loft.at(px, w.y, pz) == Loft.BATH && Loft.inZ(px, pz) < Loft.MIRROR_V + 2.2f && M4.cos(w.yaw - Loft.lot.yaw) > 0.6f;
        if (basin) {
            wantRound = 0.62f;
            wantFar = 2.9f;
            wantRise = 0.10f;
            wantLook = 1.75f;
        } else if (mirror) {
            // out of the brum's own light
            wantRound = mx > 0f ? 0.42f : -0.42f;
            wantFar = 3.7f;
            wantRise = 0.10f;
            wantLook = 1.6f;
        } else if (idle > 8f) {
            // nothing to do: a slow walk round, a little nearer
            wantRound = wrap(round + 0.5f);
            wantFar = 4.5f;
            wantRise = 0.08f + 0.10f * (0.5f + 0.5f * M4.sin(idle * 0.11f));
            ahead = 0f;
        }

        Runaway prey = mirror || air || climbs || indoors ? null : w.hunt.quarry();
        if (prey != null) {
            // after someone: from beside, so that one's own back does not hide who is run after
            float off = wrap((float) Math.atan2(prey.x - px, pz - prey.z) - heading);
            if (Math.abs(off) < 0.9f) {
                if (Math.abs(off) > 0.12f) shoulder = off > 0f ? -1f : 1f;
                wantRound = 0.27f * shoulder;
                wantRise += 0.05f;
            }
        }

        // from where is the brum seen best? asked a few times a second
        wait -= dt;
        if (wait <= 0f || fresh) {
            wait = 0.10f;
            float best = -9f, r = atRound, u = atUp;
            for (int i = 0; i < ROUND.length; i++) for (int k = 0; k < UP.length; k++) {
                float a = wantRound + ROUND[i], e = wantRise + UP[k];
                put(px, py, pz, a, e, wantFar);
                float open = Solid.open(px, py, pz, at[0], at[1], at[2], BALL);
                float good = 3.2f * Math.min(1f, open * wantFar / (wantFar * 0.92f)) - 0.62f * Math.abs(ROUND[i]) - 0.8f * UP[k] - 0.7f * Solid.crossed(px, py, pz, at[0], at[1], at[2]) - hidden(px, py, pz);
                // what it has chosen it does not drop for a trifle
                if (ROUND[i] == atRound && UP[k] == atUp) good += 0.22f;
                if (good > best) { best = good; r = ROUND[i]; u = UP[k]; }
            }
            atRound = r;
            atUp = u;
        }
        float toRound = wantRound + atRound, toRise = Math.min(1.25f, wantRise + atUp);
        if (fresh) { round = toRound; rise = toRise; far = wantFar; look = wantLook; }
        // it walks there: sets off softly, comes to rest softly
        float quick = w.down && idle == 0f && Math.abs(wrap(round - toRound)) > 1f ? 5f : idle > 8f ? 0.55f : 3.4f;
        roundV += (wrap(toRound - round) * quick * quick - 2f * quick * roundV) * dt;
        round = wrap(round + roundV * dt);
        riseV += ((toRise - rise) * 12f - 7f * riseV) * dt;
        rise += riseV * dt;
        farV += ((wantFar - far) * 9f - 6f * farV) * dt;
        far += farV * dt;
        look += (wantLook - look) * Math.min(1f, dt * 2.6f);
        dip += (f.landed - dip) * Math.min(1f, dt * 14f);

        // never through anything, whatever it would like
        put(px, py, pz, round, rise, far);
        float open = Solid.open(px, py, pz, at[0], at[1], at[2], BALL * 0.8f);
        if (open < 1f) {
            float near = Math.max(0.9f, open * far - 0.05f);
            // in quickly, but as a step, not a cut
            if (near < far) { far = Math.max(near, far - 42f * dt); farV = 0f; }
            put(px, py, pz, round, rise, far);
        }
        x = at[0];
        z = at[2];
        float sea = Land.ground(x, z) < 0.3f ? w.water(x, z) + 0.55f : -9f;
        y = Math.max(at[1], Math.max(sea, Land.drive(x, z) + 0.35f)) - 0.16f * dip;
        // a hand holds it, not a rock
        y += 0.010f * M4.sin(w.time * 1.13f) + 0.006f * M4.sin(w.time * 2.31f + 1f);

        // it looks at the brum and a little on, the more so the straighter behind
        float on = ahead * Math.max(0f, M4.cos(round)) * Math.min(1f, far / 4f);
        float tx = px + M4.sin(heading) * on, tz = pz - M4.cos(heading) * on, ty = base + look;
        float dx = tx - x, dz = tz - z, l = (float) Math.sqrt(dx * dx + dz * dz);
        yaw = (float) Math.atan2(dx, -dz) + 0.004f * M4.sin(w.time * 0.83f);
        pitch = Math.max(-1.35f, Math.min(0.7f, (float) Math.atan2(ty - y, Math.max(l, 0.3f)))) + 0.003f * M4.sin(w.time * 1.01f + 2f);
        fresh = false;
    }

    private final float[] at = new float[3];

    /** A car where the eye would be, or between it and the brum. */
    private float hidden(float px, float py, float pz) {
        if (w.cars == null || w.feet.state != Foot.GROUND) return 0f;
        if (w.cars.within(at[0], at[1], at[2], 0.5f)) return 1.5f;
        return w.cars.within(px + (at[0] - px) * 0.6f, py + (at[1] - py) * 0.6f, pz + (at[2] - pz) * 0.6f, 0.05f) ? 1.1f : 0f;
    }

    private void put(float px, float py, float pz, float a, float e, float d) {
        float h = heading + a, c = M4.cos(e) * d;
        at[0] = px - M4.sin(h) * c;
        at[1] = py + M4.sin(e) * d;
        at[2] = pz + M4.cos(h) * c;
    }
}
