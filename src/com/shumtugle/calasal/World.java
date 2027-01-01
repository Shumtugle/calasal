package com.shumtugle.calasal;

/**
 * The world as it goes: the brum on foot, the machine that is for the water only and waits by the
 * landing, a finger that drives either, the eye, the weather. A finger on the glass is the gas; moved aside, it steers; pulled down, it
 * brakes, then backs. Knows nothing of the platform.
 */
final class World {
    static final String VERSION = "0.32.1";
    static final int EVENING = 0, DAY = 1, STORM = 2, NIGHT = 3, MORNING = 4, MOODS = 5;
    /** What comes after each: evening, night, morning, day, storm. */
    static final int[] AFTER = {NIGHT, STORM, EVENING, MORNING, DAY};

    final Waves waves = new Waves();
    final Spray spray = new Spray(this);
    float time;
    int mood = EVENING;
    // the machine: where it is, how it lies, how it moves
    float x = Land.MOOR_X, y, z = Land.MOOR_Z, yaw = 0f, pitch, roll;
    float vx, vy, vz, turn, pitchV, rollV;
    float steer, gas;
    /** How far it is in the water (0 to 1), how hard it struck it just now, how wet the glass is. */
    float afloat, splash, wetGlass;
    float speed;                                 // along its nose, m/s
    float rev = 0.15f;                           // its engine, 0 to 1
    private boolean flying;
    private float airs;
    // the finger
    boolean down;
    float downX, downY, atX, atY, unit = 400f;
    // a flick up: from where, for how long
    private float flickX, flickY, flickAt, now;
    private boolean flicked;
    // the eye
    float eyeX, eyeY, eyeZ, eyeYaw, eyePitch, eyeRoll;
    private float headY, headV, lead, nod, shake;
    final float[] place = new float[16], bar = new float[16];
    // buoys: where each is, its lift and lean
    final float[] buoys;
    static final float LINE_Z = -262f;

    /** On foot: how the brum goes, and who films it; the machine left standing meanwhile. */
    boolean foot;
    Brum brum;
    /** The two at the vets' door; null, no one yet. */
    Folk[] folk;
    /** Those in the streets; null, none yet. */
    Crowd crowd;
    /** The traffic; null, none yet. */
    Cars cars;
    final Heat heat = new Heat(this);
    final Foot feet = new Foot(this);
    final Operator eye = new Operator(this);
    final Lift lift = new Lift(this);
    /** What may be done with a thing close by. */
    final Offer offer = new Offer(this);
    /** Freedie's own house, and what goes on in it. */
    final House house = new House(this);
    final Host host = new Host();
    final Comic comic = new Comic();
    final Book book = new Book(this);
    /** Those who run and cannot stop. */
    final Hunt hunt = new Hunt(this);
    final Folder folder = new Folder(this);
    final Copter copter = new Copter(this);
    final Glass glass = new Glass(this);
    final Recital recital = new Recital(this);
    /** The picture as it was last drawn: right, up, behind; how wide open, how broad for its height. For what is touched in it. */
    final float[] sight = new float[11];
    final Rink rink = new Rink(this);
    /** Those who look on there. */
    final Benches benches = new Benches(this);
    final Dream dream = new Dream(this);
    final Aloft aloft = new Aloft(this);
    final Gulls gulls = new Gulls(this);
    final Bell bell = new Bell(this);
    final Stay stay = new Stay(this);
    final Lamps lamps = new Lamps(this);

    /** Whether there is a job on, whichever. */
    boolean busy() { return hunt.on() || folder.on() || glass.on() || recital.on(); }

    /** Whether the brum is in its own pickup. */
    boolean wheeled() { return cars != null && cars.truck.on(); }

    /** Whether a place may be in the picture: ahead of the eye, that is. */
    boolean sees(float px, float py, float pz) { return (px - eyeX) * M4.sin(eyeYaw) - (pz - eyeZ) * M4.cos(eyeYaw) > 0f; }
    /** What happened, for whoever builds it. */
    final Journal log = new Journal(this);
    /** How it all begins. */
    final Prologue tale = new Prologue(this);
    /** The room behind the brow, the pause; and those who watch. */
    final Room room = new Room();
    final Hearts hearts = new Hearts();
    float leftX, leftY, leftZ, leftYaw, leftPitch, leftRoll;
    /** Headlamp: burning when it is dark and someone rides. */
    float lamp;
    /** The eye held somewhere by the stand: x, y, z, yaw, pitch; null, its own. */
    float[] held5;

    World() {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        for (float q = -210f; q < 300f; q += 30f) l.add(new float[]{q, LINE_Z - 6f * M4.sin(q / 40f)});
        for (int k = 0; k < 5; k++) l.add(new float[]{-62f, -112f - k * 26f});
        for (int k = 0; k < 5; k++) l.add(new float[]{-38f, -112f - k * 26f});
        buoys = new float[l.size() * 8];
        for (int i = 0; i < l.size(); i++) {
            buoys[i * 8] = l.get(i)[0];
            buoys[i * 8 + 2] = l.get(i)[1];
            buoys[i * 8 + 4] = 1f;
        }
        mood(EVENING);
        y = 0f;
        moor();
        headY = 0f;
        look(0f);
    }

    /** How wet the streets are, 0 to 1: with the rain, and a good while after it. */
    float rain;
    private static final float[] DRIES = {420f, 150f, 0f, 600f, 240f};

    void mood(int m) {
        // an hour passes at a leap: what the storm left has begun to dry, what was drying has dried
        rain = m == STORM ? 1f : mood == STORM ? Math.max(rain, 0.95f) : rain * 0.35f;
        mood = m;
        // by the next hour the town has set up again what was run down
        lamps.mend(false);
        waves.set(m == STORM ? 2.5f : m == DAY || m == MORNING ? 0.85f : m == NIGHT ? 0.75f : 1.1f);
    }

    // ---- the finger, in screen pixels ----

    void screen(int w, int h) {
        unit = Math.min(w, h) * 0.34f;
        wide = w;
        tall = h;
    }

    /** The screen, in its own dots. */
    float wide = 1096f, tall = 2560f;

    void press(float px, float py) {
        if (recital.press(px, py)) return;
        if (!tale.free()) {
            tale.touch();
            return;
        }
        if (rink.on) {
            rink.press(px, py);
            return;
        }
        down = true;
        pressed = now;
        wandered = 0f;
        downX = atX = px;
        downY = atY = py;
        feet.press();
        flickX = px;
        flickY = py;
        flickAt = now;
        flicked = false;
    }

    /** When a finger last came down to steer. */
    float pressed;
    private float wandered;

    /** A tap anywhere: while there is someone to stop, the mallet; whether it was that. */
    boolean tap() {
        if (!foot || !tale.free() || hunt.phase != Hunt.ON) return false;
        hunt.toss();
        return true;
    }

    /** A second finger's tap: the mallet if it would reach someone, else a leap. */
    void second() { if (hunt.target() == null || !tap()) jump(); }

    /** Up off the ground; the machine does not. */
    void jump() {
        // nobody leaps about in a full hall
        if (!foot || !tale.free() || rink.on || recital.full() && Odeon.in(x, y, z)) return;
        if (wheeled()) { if (cars.truck.drives()) cars.truck.horn(); } else if (cars != null && cars.fare.on()) cars.fare.off(); else if (house.sits) house.rise(); else feet.jump();
    }

    /** A flick: far enough up or down, quickly enough, more so than aside; one at a time. */
    private void flick(float px, float py) {
        if (flicked) {
            if (Math.abs(py - flickY) < unit * 0.01f) flicked = false;
        } else if (now - flickAt <= 0.16f) {
            float up = flickY - py;
            if (Math.abs(up) < unit * 0.28f || Math.abs(up) < Math.abs(px - flickX) * 1.2f) return;
            if (up > 0f) jump(); else feet.slide();
            flicked = true;
        }
        flickX = px;
        flickY = py;
        flickAt = now;
    }

    void move(float px, float py) {
        if (rink.on) {
            rink.move(px, py);
            return;
        }
        if (!down) return;
        if (foot && tale.free()) {
            feet.turn((px - atX) / unit);
            wandered += Math.abs(px - atX) + Math.abs(py - atY);
            flick(px, py);
        }
        atX = px;
        atY = py;
        // a steering wheel stays where the thumb came down
        if (wheeled()) return;
        // the middle follows a finger gone far aside, so the way back is short
        if (atX - downX > unit) downX = atX - unit;
        if (atX - downX < -unit) downX = atX + unit;
        if (atY < downY) downY = atY;
        if (atY - downY > unit * 1.2f) downY = atY - unit * 1.2f;
    }

    void release() {
        down = false;
        rink.lift();
    }

    /** The finger lifted, by the hand itself. */
    void lift() {
        rink.lift();
        // a tap, not a hold: the mallet
        if (down && now - pressed < 0.24f && wandered < unit * 0.10f) tap();
        if (down && foot) feet.lift();
        down = false;
    }

    // ---- the ride ----

    /** The place, once it is built: how far out from the water's edge a spot is. */
    Place shore;

    /** How high the waves break on the shore. */
    float breaks() { return mood == STORM ? 0.75f : 0.40f; }

    /** The water's top at a place now. */
    float water(float px, float pz) {
        float river = Ways.water(px, pz);
        if (river > -90f) return river;
        float depth = -Land.ground(px, pz);
        if (depth < -0.6f) return -1f;
        float h = waves.height(px, pz, time, Land.swell(depth));
        if (depth < 5f && shore != null) h += Waves.breaker(px, pz, shore.out(px, pz), time, breaks());
        return h;
    }

    void update(float dt) {
        try { log.update(Math.min(dt, 0.1f)); } catch (RuntimeException e) { log.say("the journal: " + e); }
        if (room.open) {
            // all stands still; seen from inside, through the eyes
            room.update(dt);
            eyeX = x;
            eyeZ = z;
            eyeY = y + (foot ? 2.18f : 1.62f);
            eyeYaw = yaw;
            eyePitch = Room.BENT;
            eyeRoll = 0f;
            return;
        }
        hearts.update(dt);
        dt = Math.min(dt, 0.05f);
        now += dt;
        int n = dt > 0.018f ? 3 : 2;
        for (int i = 0; i < n; i++) if (foot) feet.step(dt / n); else step(dt / n);
        if (foot) {
            rest(dt);
            // left somewhere, and the brum ashore and away from it: it is back where it belongs
            float dx = leftX - x, dz = leftZ - z;
            alone = feet.state != Foot.SWIM && dx * dx + dz * dz > 45f * 45f ? alone + dt : 0f;
            if (alone > 4f) moor();
        } else aground = Math.max(0f, aground - dt);
        lamps.update(dt);
        if (cars != null) {
            cars.truck.update(dt);
            cars.update(dt);
            tale.carry();
        }
        for (int o = 0; o < buoys.length; o += 8) {
            float bx = buoys[o], bz = buoys[o + 2];
            if (Math.abs(bx - x) + Math.abs(bz - z) > 150f && (o / 8 + turnOf) % 4 != 0) continue;
            float h = water(bx, bz);
            buoys[o + 1] = h;
            buoys[o + 5] = water(bx + 1f, bz) - h;
            buoys[o + 6] = water(bx, bz + 1f) - h;
        }
        turnOf++;
        heat.update(dt);
        rink.update(dt);
        benches.update(dt);
        spray.update(dt);
        look(dt);
        tale.update(dt);
        // what goes by who looks, goes by the film while there is one
        if (tale.cam != null) seat(tale.cam);
        if (crowd != null) crowd.update(dt);
        house.update(dt);
        host.update(this, dt);
        book.update(dt);
        hunt.update(dt);
        folder.update(dt);
        glass.update(dt);
        recital.update(dt);
        copter.update(dt);
        aloft.update(dt);
        gulls.update(dt);
        dream.update(dt);
        offer.update();
        bell.update(dt);
        if (tale.cam != null) seat(tale.cam);
        else if (held5 != null) seat(held5);
    }

    private int turnOf;

    /** Down again after so long in the air: worth a like or not. */
    void landed(float air, boolean roofs) {
        if (!tale.free()) return;
        if (foot) {
            if (air > 1.8f) hearts.add(Math.round(150f * air * air), 3 + Math.round(4f * air));
            if (roofs) hearts.add(500, 8);
        } else if (air > 0.7f) hearts.add(Math.min(4000, Math.round(400f * air * air)), 3 + Math.round(5f * air));
    }

    /** The eye put where the stand holds it, at once. */
    void look5() { seat(held5); }

    private void seat(float[] c) {
        eyeX = c[0];
        eyeY = c[1];
        eyeZ = c[2];
        eyeYaw = c[3];
        eyePitch = c[4];
        eyeRoll = 0f;
    }

    private float alone;
    /** Run up into the shallows just now: for so long yet it is told. */
    float aground;
    // help on the water near where one is going: the way there and how strongly it is held; no faster than that
    private float helm, cap = 99f;

    /** Near a spot on the water the machine goes no faster than so much, and turns toward it of itself, as far as the thumb does not say otherwise. */
    void eased(float tx, float tz, float most, float hold) {
        cap = most;
        float a = (float) Math.IEEEremainder(Math.atan2(tx - x, -(tz - z)) - yaw, 2 * Math.PI);
        helm = hold * Math.max(-1f, Math.min(1f, a * 1.6f));
    }


    /** The machine by the landing, made fast. */
    void moor() {
        leftX = Land.MOOR_X;
        leftZ = Land.MOOR_Z;
        leftY = -0.36f;
        leftYaw = leftPitch = leftRoll = 0f;
        alone = 0f;
    }

    /** The brum on the landing, on foot, the machine by it. */
    void landing() {
        foot = true;
        moor();
        x = Land.LAND_OUT - 2.2f;
        z = Land.MOOR_Z;
        y = Land.LAND_Y;
        yaw = -1.57f;
        speed = vx = vy = vz = 0f;
        feet.place();
        eye.cut();
    }

    /** The brum set down on foot, the machine where it waits. */
    void stand(float px, float pz, float turned) {
        foot = true;
        moor();
        put(px, pz, turned);
        look(0f);
    }

    /** Down from the machine, onto the landing if that is by, else into the water; or up on it, from close by. */
    void onFoot(boolean f) {
        if (!tale.free()) return;
        if (foot == f || !f && !mayRide()) return;
        if (f) {
            leftX = x;
            leftZ = z;
            leftY = y;
            leftYaw = yaw;
            leftPitch = leftRoll = 0f;
            foot = true;
            float qx = Math.max(Land.LAND_FOOT + 0.8f, Math.min(Land.LAND_OUT - 1f, x)), qz = Math.max(Land.LAND_END + 1f, Math.min(Land.LAND_GATE - 1f, z));
            // wherever the sign says one may get off by the landing, one gets off onto it, never beside it
            if (tale.moored() || Math.abs(qx - x) < 4.5f && Math.abs(qz - z) < 4.5f) {
                x = qx;
                z = qz;
                y = Land.LAND_Y;
            } else {
                // down beside it, on the side where it is shallower and there is room
                float side = Land.ground(x + M4.cos(yaw) * 3f, z + M4.sin(yaw) * 3f) >= Land.ground(x - M4.cos(yaw) * 3f, z - M4.sin(yaw) * 3f) ? 1f : -1f;
                for (int k = 0; k < 4; k++) {
                    float a = yaw + (k == 0 ? 1.5708f * side : k == 1 ? -1.5708f * side : k == 2 ? (float) Math.PI : 0f), d = k < 2 ? 1.7f : 2.4f;
                    float nx = leftX + M4.sin(a) * d, nz = leftZ - M4.cos(a) * d;
                    if (Solid.open(leftX, y + 1.6f, leftZ, nx, y + 1.6f, nz, 0.6f) < 1f && k < 3) continue;
                    x = nx;
                    z = nz;
                    break;
                }
            }
            speed = vx = vy = vz = 0f;
            feet.place();
            eye.cut();
        } else {
            foot = false;
            float at = leftY;
            put(leftX, leftZ, leftYaw);
            y = at;
        }
        look(1f);
    }

    /** Whether the machine is close enough to get on. */
    boolean mayRide() {
        float dx = leftX - x, dz = leftZ - z;
        return !foot || (feet.state == Foot.GROUND || feet.state == Foot.SWIM) && dx * dx + dz * dz < 5.5f * 5.5f && Math.abs(leftY - y) < 4.2f;
    }

    /** The machine left standing: down onto what is under it, or riding the waves. */
    private void rest(float dt) {
        float g = Land.ground(leftX, leftZ), sea = water(leftX, leftZ) - 0.32f;
        boolean swims = sea > g;
        leftY += ((swims ? sea : g) - leftY) * Math.min(1f, dt * 6f);
        float fx = M4.sin(leftYaw), fz = -M4.cos(leftYaw), wp = 0f, wr = 0f;
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? fx : -fz, b = k == 0 ? fz : fx, l = k == 0 ? 0.9f : 0.5f, p, q;
            if (swims) { p = water(leftX + a * l, leftZ + b * l); q = water(leftX - a * l, leftZ - b * l); }
            else { p = Land.ground(leftX + a * l, leftZ + b * l); q = Land.ground(leftX - a * l, leftZ - b * l); }
            if (k == 0) wp = (float) Math.atan2(p - q, 2f * l); else wr = (float) Math.atan2(p - q, 2f * l);
        }
        leftPitch += (wp - leftPitch) * Math.min(1f, dt * 5f);
        leftRoll += (wr * 0.85f - leftRoll) * Math.min(1f, dt * 5f);
    }

    /** Sets it down somewhere, still. */
    void put(float px, float pz, float turned) {
        x = px;
        z = pz;
        yaw = turned;
        vx = vy = vz = turn = pitchV = rollV = pitch = roll = steer = gas = speed = 0f;
        y = Math.max(Solid.floor(x, z, Math.max(Land.WALK, Ways.onBridge(x, z) ? Ways.deck(x, z) : 0f) + 0.2f), water(x, z) - 0.3f);
        if (foot) {
            feet.place();
            eye.cut();
        }
    }

    private void step(float dt) {
        time += dt;
        float want = 0f, go = 0f;
        if (down) {
            float s = (atX - downX) / unit;
            want = Math.signum(s) * Math.min(1f, (float) Math.pow(Math.abs(s), 1.25));
            float pull = (atY - downY) / unit;
            go = pull < 0.3f ? 1f : -Math.min(1f, (pull - 0.3f) / 0.45f);
            want += (1f - Math.abs(want)) * helm;
        }
        if (speed > cap) {
            float k = (float) Math.exp(-dt * 2.6f * Math.min(1f, (speed - cap) / 2f));
            vx *= k;
            vz *= k;
        }
        helm = 0f;
        cap = 99f;
        steer += (want - steer) * Math.min(1f, dt * 7f);
        gas += (go - gas) * Math.min(1f, dt * 6f);

        float fx = M4.sin(yaw), fz = -M4.cos(yaw), rx = -fz, rz = fx;
        speed = vx * fx + vz * fz;
        float slip = vx * rx + vz * rz;

        // what holds it up at its four corners
        float sum = 0f, wet = 0f, front = 0f, back = 0f, left = 0f, right = 0f;
        float plane = Math.min(1f, Math.abs(speed) / 14f), draft = 0.32f - 0.15f * plane;
        for (int k = 0; k < 4; k++) {
            float a = k < 2 ? 0.95f : -0.85f, b = (k & 1) == 0 ? -0.5f : 0.5f;
            float px = x + fx * a + rx * b, pz = z + fz * a + rz * b;
            // a corner does not hang over a wall its middle has not passed
            boolean slipway = Math.abs(x) < Land.SLIP && z > -36.5f && z < Land.PARAPET + 5f;
            boolean pier = Land.onPier(x, z) && y > Land.pier(z) - 0.6f;
            if (pier) px = Math.max(Land.PIER_X - Land.PIER_HALF, Math.min(Land.PIER_X + Land.PIER_HALF, px));
            else if (slipway) px = Math.max(-Land.SLIP + 0.05f, Math.min(Land.SLIP - 0.05f, px));
            else if (z > Land.PARAPET) pz = Math.max(pz, Math.abs(px) < Land.SLIP ? Land.SLIP_TOP : Land.PARAPET + 0.02f);
            else pz = Math.min(pz, Land.PARAPET - 0.02f);
            // at sea it is held up by the water alone, never by a deck under a wave
            float g = z < -36.5f ? Land.ground(px, pz) : Solid.floor(px, pz, y + 0.75f), h = g;
            if (g < 0.6f) {
                float w = water(px, pz) - draft;
                if (w > g) {
                    h = w;
                    wet += 0.25f;
                }
            }
            sum += h * 0.25f;
            if (k < 2) front += h * 0.5f; else back += h * 0.5f;
            if (b < 0f) left += h * 0.5f; else right += h * 0.5f;
        }
        float was = afloat;
        afloat += (wet - afloat) * Math.min(1f, dt * 9f);

        // up and down: a spring under it, soft on water; off it, it falls
        float off = sum - y, k = Noise.mix(210f, 62f, afloat), c = Noise.mix(19f, 8.5f, afloat);
        if (off > -0.03f) {
            if (flying && vy < -1.6f && wet > 0.4f) {
                splash = Math.min(1f, -vy / 5f);
                spray.burst(splash);
                if (-vy > 2.4f) wetGlass = Math.min(1f, wetGlass + 0.35f * splash);
            }
            if (flying) landed(airs, false);
            if (flying) shake += Math.min(0.5f, Math.abs(vy) * 0.1f);
            flying = false;
            vy += (off * k - vy * c) * dt;
        } else {
            vy -= 9.81f * dt;
            // near the top it is still drawn along the slope going away
            if (off > -0.22f) vy += (off * 38f - vy * 5f) * dt;
            else flying = true;
            airs = flying ? airs + dt : 0f;
        }
        y += vy * dt;
        if (y < sum - 0.25f) y = sum - 0.25f;

        // its lie: along the slope under it, nose up as it pulls and planes, leaning as it turns
        float wp = (float) Math.atan2(front - back, 1.8f) + 0.035f * gas + afloat * (0.05f * plane + 0.05f * gas * (1f - plane));
        float wr = (float) Math.atan2(right - left, 1.0f) * 0.85f - steer * Math.min(1f, Math.abs(speed) / 10f) * Noise.mix(-0.035f, 0.2f, afloat);
        if (flying) { wp = pitch * 0.9f + 0.02f; wr = roll * 0.95f; }
        float ks = Noise.mix(120f, 46f, afloat), cs = Noise.mix(15f, 8f, afloat);
        pitchV += ((wp - pitch) * ks - pitchV * cs) * dt;
        rollV += ((wr - roll) * ks - rollV * cs) * dt;
        pitch += pitchV * dt;
        roll += rollV * dt;

        // along: the wheels' pull or the jet's, the drag of what it goes through
        float sand = onSand() ? 1f : 0f;
        float top = Noise.mix(Noise.mix(26f, 19f, sand), 25f, afloat), pull = Noise.mix(9.5f, 8f, afloat);
        float acc = gas > 0f ? pull * gas : speed > 0.3f ? 14f * gas : 5f * gas;
        if (flying) acc *= 0.1f;
        if (gas < 0f && speed < 0f) top = 5.5f;
        float drag = pull / (top * top) * speed * Math.abs(speed) + speed * (Math.abs(gas) < 0.08f ? Noise.mix(0.55f, 0.42f, afloat) : 0.02f);
        // slowed by the water when it comes in fast from the beach, or out
        float wade = afloat * (1f - afloat) * 4f;
        drag += speed * 0.7f * wade;
        if (!flying) acc -= 9.81f * M4.sin(pitch) * (1f - afloat) * 0.7f;
        float along = speed + (acc - drag) * dt;
        if (Math.abs(along) < 0.05f && Math.abs(gas) < 0.05f && afloat < 0.5f) along = 0f;
        slip *= (float) Math.exp(-dt * (flying ? 0.2f : Noise.mix(Noise.mix(9f, 4.2f, sand), 1.9f, afloat)));
        float bite = Math.min(1f, Math.abs(speed) / 5f) * Math.signum(speed == 0f ? 1f : speed);
        // the jet turns it even when it stands against something
        if (afloat > 0.5f && gas > 0f && speed > -0.5f) bite = Math.max(bite, 0.35f * gas);
        float rate = steer * bite * Noise.mix(1.9f / (1f + Math.abs(speed) / 13f), 1.25f / (1f + Math.abs(speed) / 60f), afloat);
        turn += (rate - turn) * Math.min(1f, dt * (flying ? 0.5f : Noise.mix(9f, 3.6f, afloat)));
        yaw += turn * dt;
        fx = M4.sin(yaw); fz = -M4.cos(yaw); rx = -fz; rz = fx;
        vx = fx * along + rx * slip;
        vz = fz * along + rz * slip;

        // past the line of buoys the current sets back
        float push = 10f * dt;
        if (z < LINE_Z - 6f) vz += push * Math.min(1.5f, (LINE_Z - 6f - z) / 7f);
        if (x < Land.EAST) vx += push * Math.min(1.5f, (Land.EAST - x) / 5f);
        if (x > Land.WEST) vx -= push * Math.min(1.5f, (x - Land.WEST) / 5f);
        x += vx * dt;
        z += vz * dt;
        collide();

        if (was < 0.35f && afloat >= 0.35f && Math.abs(speed) > 4f) {
            spray.burst(Math.min(1f, Math.abs(speed) / 14f));
            splash = 1f;
            wetGlass = Math.min(1f, wetGlass + Math.abs(speed) / 40f);
        }
        splash *= (float) Math.exp(-dt * 3f);
        wetGlass *= (float) Math.exp(-dt * 0.45f);
        rev += ((0.14f + 0.55f * Math.abs(speed) / 26f + 0.32f * Math.max(gas, -0.6f * gas) + (flying ? 0.15f : 0f)) - rev) * Math.min(1f, dt * 5f);
        shake *= (float) Math.exp(-dt * 7f);
    }

    boolean onSand() { if (Land.onPier(x, z) && y > Land.pier(z) - 0.6f) return false;
        return afloat < 0.5f && z < Land.PARAPET && Math.abs(x) > Land.SLIP + 0.5f || afloat < 0.5f && z < -46f; }

    private final float[] body = new float[5];

    private void collide() {
        body[0] = x;
        body[1] = z;
        Solid.keepOut(body, 0.85f, z < -36.5f ? Math.min(0.5f, y + 0.3f) : y + 0.3f, y + 1.5f);
        shallows();
        if (body[4] == 0f) return;
        x = body[0];
        z = body[1];
        push(body[2], body[3], 0f);
    }

    private static final float KEEL = 0.8f;

    /** For the water only: where the bed comes up under it, it goes no farther. */
    private void shallows() {
        if (z > -36.5f) return;
        for (int k = -1; k <= 1; k++) {
            float px = x + M4.sin(yaw) * 1.1f * k, pz = z - M4.cos(yaw) * 1.1f * k, over = Land.drive(px, pz) + KEEL;
            if (over <= 0f) continue;
            float gx = Land.drive(px + 0.8f, pz) - Land.drive(px - 0.8f, pz), gz = Land.drive(px, pz + 0.8f) - Land.drive(px, pz - 0.8f), l = (float) Math.sqrt(gx * gx + gz * gz) + 1e-4f;
            // slowed by the sand before it is held by it
            vx *= 0.94f;
            vz *= 0.94f;
            push(-gx / l, -gz / l, Math.min(0.12f, over * 0.5f));
            aground = 3f;
        }
    }

    private void push(float nx, float nz, float by) {
        x += nx * by;
        z += nz * by;
        float v = vx * nx + vz * nz;
        if (v < 0f) {
            vx -= nx * v * 1.25f;
            vz -= nz * v * 1.25f;
            if (v < -2f) shake += Math.min(0.6f, -v * 0.05f);
        }
    }

    // ---- the eye ----

    private void look(float dt) {
        rain = mood == STORM ? Math.min(1f, rain + dt / 6f) : Math.max(0f, rain - dt / DRIES[mood]);
        lamp += ((!foot && mood == NIGHT ? 1f : 0f) - lamp) * Math.min(1f, dt * 4f);
        if (foot) {
            if (brum != null) {
                feet.pose(brum, dt);
                hunt.mallet(brum.put[0]);
            }
            if (shore != null && shore.rival != null && rink.rival.here() && Arena.near(x, z, 60f)) rink.rival.pose(shore.rival, dt);
            M4.place(place, leftX, leftY, leftZ, leftYaw, leftPitch, leftRoll);
            float[] straight = new float[16];
            M4.place(straight, 0f, Rig.BAR_Y, Rig.BAR_Z, 0.3f, 0f, 0f);
            M4.mul(bar, place, straight);
            if (rink.on) {
                rink.film();
                return;
            }
            eye.shoot(dt, feet);
            eyeX = eye.x;
            eyeY = eye.y;
            eyeZ = eye.z;
            eyeYaw = eye.yaw;
            eyePitch = eye.pitch;
            eyeRoll = eye.roll;
            return;
        }
        // the head rides on a softer spring than the saddle
        float target = -vy * 0.018f;
        headV += ((target - headY) * 90f - headV * 13f) * dt;
        headY += headV * dt;
        headY = Math.max(-0.14f, Math.min(0.14f, headY));
        lead += ((steer * 0.2f + turn * 0.09f) - lead) * Math.min(1f, dt * 4f);
        nod += ((pitch * 0.55f) - nod) * Math.min(1f, dt * 9f);
        float fast = Math.min(1f, Math.abs(speed) / 24f), rough = afloat < 0.5f ? (onSand() ? 1f : 0.35f) : 0.55f;
        float t = time;
        float jx = 0.0032f * fast * rough * (M4.sin(t * 41f) + 0.6f * M4.sin(t * 67f + 1f)) + shake * 0.03f * M4.sin(t * 52f);
        float jy = 0.0042f * fast * rough * (M4.sin(t * 47f + 2f) + 0.7f * M4.sin(t * 73f)) + shake * 0.05f * M4.sin(t * 44f + 1f);
        M4.place(place, x, y, z, yaw, pitch, roll);
        float[] p = new float[3];
        M4.point(p, place, 0f, 1.53f + headY, 0.24f);
        eyeX = p[0] + jx;
        eyeY = p[1] + jy;
        eyeZ = p[2];
        eyeYaw = yaw + lead + jx * 0.7f;
        eyePitch = nod - 0.165f + jy * 0.6f;
        eyeRoll = roll * 0.62f;
        // the bar, turned about its column
        float[] turned = new float[16];
        M4.place(turned, 0f, Rig.BAR_Y, Rig.BAR_Z, steer * 0.36f, 0f, 0f);
        M4.mul(bar, place, turned);
    }
}
