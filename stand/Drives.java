package com.shumtugle.calasal;

/** One's own pickup: the third job from the call to the last lamp, driven with care and without; lamps run down and set up; the traffic about a pickup left in the road; home with it. */
public final class Drives {
    static World w;
    static float clock;

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w;
        w.crowd.w = w;
        w.folder.bring(p.runners);
        w.glass.bring(p.runners);
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        w.house.put(true);
        run(2f);
        System.out.println("lamps of the job: " + w.glass.many());
        job(9f, true);
        System.out.println("kept at home " + w.cars.truck.kept() + ", busy " + w.busy());
        job(99f, false);
        lamps();
        parked();
        roam(Integer.getInteger("min", 6));
    }

    static void job(float most, boolean ridden) {
        clock = 0f;
        w.glass.begin();
        w.house.sits = false;
        int guard = 0;
        while (w.glass.phase == Glass.CALL && guard++ < 60) { run(1f); if (guard % 3 == 0) w.tale.touch(); }
        System.out.printf("called %.0f s, mood %d, dark %d%n", clock, w.mood, w.glass.dark());
        if (ridden) {
            // by the duty pickup
            if (w.house.in()) { w.offer.update(); w.house.put(false); }
            for (guard = 0; guard < 240 && w.glass.phase == Glass.ERRAND; guard++) { run(0.5f); if (w.offer.what == Offer.PICKUP || w.offer.what == Offer.NONE && guard % 8 == 0 && w.glass.waits()) { if (w.offer.what == Offer.PICKUP) w.offer.take(); else w.feet.lead(new float[][]{{w.cars.duty.car.x + 3f, w.cars.duty.car.z}}); } }
            System.out.printf("trip at %.0f s, phase %d%n", clock, w.glass.phase);
            for (guard = 0; guard < 200 && w.glass.phase == Glass.TRIP; guard++) run(0.5f);
        }
        if (w.glass.phase != Glass.LOAD) { w.house.put(false); w.put(Quarter.workshop.wx(27f, -6f), Quarter.workshop.wz(27f, -6f), 0f); w.feet.place(); run(1f); }
        System.out.printf("loading at %.0f s, phase %d%n", clock, w.glass.phase);
        for (guard = 0; guard < 80 && w.glass.phase == Glass.LOAD; guard++) { run(0.5f); if (w.offer.what == Offer.CRATE) w.offer.take(); }
        System.out.printf("loaded at %.0f s%n", clock);
        for (guard = 0; guard < 40 && !w.cars.truck.drives(); guard++) { run(0.4f); if (w.offer.what == Offer.WHEEL) w.offer.take(); }
        System.out.printf("at the wheel at %.0f s: %s%n", clock, w.cars.truck.drives());
        int th = w.cars.truck.thuds;
        float[] g = new float[3];
        float back = 0f, still = 0f, top = 0f;
        for (float t = 0f; t < 400f && w.glass.phase == Glass.DRIVE; t += 1 / 60f) {
            if (!w.cars.truck.drives()) { System.out.println("fell out"); break; }
            drive(most, back > 0f);
            back -= 1 / 60f;
            still = Math.abs(w.cars.truck.v) < 0.4f ? still + 1 / 60f : 0f;
            if (still > 1.5f) { back = 1.4f + 1.6f * (tries++ % 3); still = 0f; }
            top = Math.max(top, w.cars.truck.v);
            if (Boolean.getBoolean("tell") && ((int) (t * 60f)) % 120 == 0) System.out.printf("   %.0f: %.0f %.0f v %.1f back %.1f, lamp %s, dark %d thuds %d%n", t, w.x, w.z, w.cars.truck.v, back, w.glass.lamp() == null ? null : w.glass.lamp().s, w.glass.dark(), w.cars.truck.thuds);
            step();
        }
        w.release();
        System.out.printf("driven by %.0f s, fastest %.0f km/h, thuds %d, dark %d, phase %d%n", clock, top * 3.6f, w.cars.truck.thuds - th, w.glass.dark(), w.glass.phase);
        run(6f);
        System.out.println("card " + w.tale.card());
        for (guard = 0; guard < 20 && w.glass.on(); guard++) { w.tale.touch(); run(0.7f); }
        System.out.printf("over: busy %s, in it %s, homing %s%n", w.busy(), w.wheeled(), w.tale.homing);
        w.tale.homing = false;
        w.cars.truck.garage();
        run(1f);
    }

    static int tries;
    static final float[] at = new float[4];

    /** Along the boulevard on the right of it, toward the next lamp. */
    static void drive(float most, boolean back) {
        Truck t = w.cars.truck;
        Lamps.One n = w.glass.lamp();
        float s = Ways.from(Ways.BOULEVARD, t.car.x, t.car.z, at) * 0f + at[0], off;
        float to = n == null ? s - 10f : n.s, way = to > s + 2f ? 1f : -1f;
        float x, z;
        Ways.at(Ways.BOULEVARD, Math.max(4f, s + way * 11f), at);
        x = at[0] - 2.8f * at[3] * way * 1f;
        z = at[1] + 2.8f * at[2] * way * 1f;
        if (Ways.from(Ways.BOULEVARD, t.car.x, t.car.z, at) > 8f) { float[] g = new float[3]; w.glass.goal(g); if (Math.hypot(g[0] - t.car.x, g[2] - t.car.z) > 9f) { x = g[0]; z = g[2]; } }
        float want = (float) Math.atan2(x - t.car.x, -(z - t.car.z)), d = (float) Math.IEEEremainder(want - t.car.yaw, 2 * Math.PI);
        float side = Math.max(-1f, Math.min(1f, d * 1.6f)) * (back ? -1f : 1f);
        if (t.v > most && !back) { if (w.down) w.release(); return; }
        if (!w.down) w.press(500f, 1500f);
        w.move(500f + t.hand() * bend(side), 1500f + t.hand() * (back ? 0.8f : -1f));
    }

    /** How far aside the thumb goes for so much of the wheel. */
    static float bend(float k) { return Math.abs(k) < 0.02f ? 0f : Math.signum(k) * (0.08f + 0.92f * (float) Math.pow(Math.min(1f, Math.abs(k)), 1 / 1.4)); }

    static void lamps() {
        int n = 0, fell = 0, up = 0;
        for (int i = 0; i < Lamps.ALL.size(); i += 9) {
            Lamps.One a = Lamps.ALL.get(i);
            if (a.line < 0 && a.light < 0 && i % 2 == 1) continue;
            float yaw = 0f;
            boolean ok = false;
            for (int k = 0; k < 12 && !ok; k++) {
                yaw = k * 0.5236f;
                float x = a.x - 9f * M4.sin(yaw), z = a.z + 9f * M4.cos(yaw);
                ok = Ways.open(x, z) > 3f && Math.abs(Solid.floor(x, z, a.y + 2f) - a.y) < 1.2f && !Solid.inside(x, z, a.y + 0.7f, a.y + 2f);
                if (ok) for (float q = 1.2f; q < 9f; q += 0.5f) for (int s = -1; s <= 1; s++) if (Solid.inside(a.x - q * M4.sin(yaw) + s * M4.cos(yaw), a.z + q * M4.cos(yaw) + s * M4.sin(yaw), a.y + 0.7f, a.y + 2f)) ok = false;
            }
            if (!ok) continue;
            n++;
            w.house.put(false);
            w.cars.truck.put(a.x - 9f * M4.sin(yaw), a.z + 9f * M4.cos(yaw), yaw);
            w.cars.truck.enter();
            w.press(500f, 1500f);
            for (float t = 0f; t < 6f && a.state == Lamps.UP; t += 1 / 60f) {
                Cars.Car c = w.cars.truck.car;
                float d = (float) Math.IEEEremainder(Math.atan2(a.x - c.x, -(a.z - c.z)) - c.yaw, 2 * Math.PI);
                w.move(500f + w.cars.truck.hand() * bend(Math.max(-1f, Math.min(1f, d * 3f))), 1500f - w.cars.truck.hand());
                step();
            }
            w.release();
            run(1.4f);
            run(1.6f);
            boolean f = a.state == Lamps.LIES;
            if (f) fell++;
            w.cars.truck.off();
            run(1.2f);
            w.put(a.x + 3f * M4.sin(a.way + 1.57f), a.z - 3f * M4.cos(a.way + 1.57f), 0f);
            w.feet.place();
            run(0.5f);
            if (w.offer.what == Offer.LAMP) w.offer.take();
            run(4f);
            if (a.state == Lamps.UP && a.lit == 1f) up++;
            else System.out.printf("  lamp %d at %.0f %.0f: fell %s, state %d, lit %.0f, offered %d%n", i, a.x, a.z, f, a.state, a.lit, w.offer.what);
        }
        System.out.println("lamps run at " + n + ", fell " + fell + ", set up " + up);
        w.lamps.mend(true);
    }

    static void parked() {
        float[] o = new float[4];
        Ways.at(Ways.BOULEVARD, 150f, o);
        w.cars.truck.put(o[0] + 2.8f * o[3], o[1] - 2.8f * o[2], (float) Math.atan2(-o[2], o[3]));
        w.put(o[0] - 9f * o[3], o[1] + 9f * o[2], 0f);
        w.feet.place();
        float[] still = new float[w.cars.all.length];
        float worst = 0f;
        int moving = 0, many = 0;
        for (float t = 0f; t < 150f; t += 1 / 60f) {
            step();
            for (int i = 0; i < w.cars.all.length; i++) { Cars.Car c = w.cars.all[i]; if (c.duty) continue; still[i] = c.v < 0.3f ? still[i] + 1 / 60f : 0f; if (still[i] > worst) worst = still[i]; }
        }
        for (Cars.Car c : w.cars.all) if (!c.duty) { many++; if (c.v > 0.3f) moving++; }
        System.out.printf("a pickup left in the road for 150 s: %d of %d cars go, the longest wait %.0f s, thuds %d%n", moving, many, worst, w.cars.truck.thuds);
    }

    /** At random about the town. */
    static void roam(int minutes) {
        java.util.Random r = new java.util.Random(5);
        int under = 0, stuck = 0, jump = 0;
        for (int m = 0; m < minutes; m++) {
            float[] o = new float[4];
            int k = m % Ways.LINE.length;
            Ways.at(k, Ways.length(k) * (0.2f + 0.6f * r.nextFloat()), o);
            w.cars.truck.put(o[0], o[1], r.nextFloat() * 6f);
            w.cars.truck.enter();
            float still = 0f, y = w.cars.truck.car.y, sx = 0f, sz = 0f;
            for (float t = 0f; t < 60f; ) {
                if (w.down) w.release();
                w.press(500f, 1500f);
                w.move(500f + w.unit * (r.nextFloat() * 2f - 1f) * (r.nextInt(3) == 0 ? 1.4f : 0.4f), 1500f + (r.nextInt(6) == 0 ? w.unit : -w.unit));
                float l = 0.4f + 2f * r.nextFloat();
                for (float q = 0f; q < l; q += 1 / 60f) {
                    step();
                    t += 1 / 60f;
                    Cars.Car c = w.cars.truck.car;
                    if (c.y < Land.drive(c.x, c.z) - 1.2f) under++;
                    if (Math.abs(c.y - y) > 0.5f) jump++;
                    y = c.y;
                    if (Math.hypot(c.x - sx, c.z - sz) > 2f) { sx = c.x; sz = c.z; still = 0f; } else still += 1 / 60f;
                    if (still > 14f) { stuck++; still = 0f; System.out.printf("  held at %.0f %.0f %.1f yaw %.1f on way %d%n", c.x, c.z, c.y, c.yaw, k); }
                }
            }
            w.release();
            w.cars.truck.off();
            run(1f);
            if (Solid.inside(w.x, w.z, w.y + 0.5f, w.y + 2f) || w.wheeled()) System.out.println("  got out into something");
        }
        System.out.println("roamed " + minutes + " min: under the ground " + under + ", leaps " + jump + ", held " + stuck);
    }

    static void step() { w.update(1 / 60f); clock += 1 / 60f; }

    static void run(float s) { for (float t = 0f; t < s; t += 1 / 60f) step(); }
}
