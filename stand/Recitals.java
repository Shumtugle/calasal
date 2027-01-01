package com.shumtugle.calasal;

/** The fourth job lived through: on foot from home to the hall, the board mended by hand and by a blow, a finger on each of its pieces; the chair, the morning; skipped and touched at any moment; left halfway; the board for nothing afterwards. */
public final class Recitals {
    static World w;
    static int inside, frames;

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.glass.bring(p.runners);
        w.screen(1096, 2560); w.landing();
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = w.glass.done = w.rink.been = w.rink.invited = true;
        w.tale.pup.away = true; w.tale.step = Prologue.OVER;
        System.out.println("the hall: " + p.odeon.count / 3 + " triangles, a listener " + p.listeners[0][0].count / 3 + "/" + p.listeners[0][1].count / 3);
        int good = 0, runs = 0;
        // the boards: how many turns they want; whether the blow mends them
        int least = 99, most = 0, all = 0, bad = 0;
        for (int s = 0; s < 3000; s++) {
            Panel q = new Panel(s);
            int n = 0, lamps = 0;
            for (int i = 0; i < q.wires.length; i++) { n += q.wants(i); if (q.lamp[i]) lamps++; }
            least = Math.min(least, n); most = Math.max(most, n); all += n;
            if (q.whole || lamps != Panel.LAMPS) bad++;
            if (s % 2 == 0) q.mend(); else for (int i = 0; i < q.wires.length; i++) for (int k = q.wants(i); k > 0; k--) q.turn(i);
            if (!q.whole || q.burning != Panel.LAMPS) bad++;
        }
        System.out.printf("3000 boards: %d to %d turns, %.1f as a rule, bad %d%n", least, most, all / 3000f, bad);
        runs++; if (bad == 0) good++;
        for (int k = 0; k < 2; k++) { runs++; if (whole(k == 1)) good++; }
        // skipped, and touched, at any moment
        for (int k = 0; k < 24; k++) {
            runs++;
            w.recital.done = false; w.mood(World.EVENING); w.house.put(false); run(0.5f);
            w.recital.begin();
            float at = 0.7f + 2.1f * k;
            for (float t = 0f; t < at; t += 1f / 60f) { step(); if (w.recital.phase == Recital.ERRAND || w.recital.phase == Recital.DARK) { inhall(Odeon.BOARD_U, Odeon.AT_BOARD); run(0.2f); w.recital.open(); } else if (w.recital.phase == Recital.BOARD && t % 3f < 0.02f) w.recital.take(Offer.MALLET); else if (w.recital.phase == Recital.FREE && !w.recital.toChair) w.recital.take(Offer.SOFA); if (k % 3 == 2 && frames % 37 == 0) w.tale.touch(); }
            int was = w.recital.phase;
            if (was != Recital.NONE) w.tale.button();
            run(1f);
            boolean ok = w.recital.phase == Recital.NONE && w.recital.done && w.tale.free() && w.tale.cam == null && !w.busy() && w.feet.state == Foot.GROUND && !Solid.inside(w.x, w.z, w.y + 0.5f, w.y + 2f) && w.recital.shine(20f) > 0.2f;
            if (ok) good++; else System.out.printf("  skipped in %d after %.1f s: phase %d free %b feet %d at %.1f %.1f %.1f NO%n", was, at, w.recital.phase, w.tale.free(), w.feet.state, Odeon.inX(w.x, w.z), Odeon.inZ(w.x, w.z), w.y - Odeon.lot.floor);
        }
        // the board when there is nothing on
        runs++;
        inhall(Odeon.BOARD_U + 1f, 20f); run(1f);
        boolean offered = w.offer.what == Offer.FUSE;
        w.offer.take(); for (int i = 0; i < 400 && w.recital.phase != Recital.BOARD; i++) step();
        run(1f); boolean busy = w.busy(); w.recital.take(Offer.MALLET); run(8f);
        boolean toy = offered && !busy && w.recital.phase == Recital.NONE && w.tale.free();
        System.out.println("the board for nothing: offered " + offered + ", a job " + busy + ", over " + toy);
        if (toy) good++;
        System.out.println("the eye in something in " + inside + " of " + frames + " frames");
        System.out.println(good + "/" + runs);
    }

    static void inhall(float u, float v) { w.put(Odeon.lot.wx(u, v), Odeon.lot.wz(u, v), Odeon.lot.yaw + 3.14159f); w.y = Odeon.lot.floor + 0.02f; w.feet.place(); w.eye.cut(); }

    static boolean whole(boolean blow) {
        w.recital.done = false;
        w.mood(World.NIGHT);
        w.house.put(false);
        run(1f);
        long likes = w.hearts.total();
        float clock = 0f;
        w.bell.take();
        if (w.recital.phase != Recital.CALL) w.recital.begin();
        while (w.recital.phase == Recital.CALL && clock < 60f) { run(0.5f); clock += 0.5f; if (clock > 16f) w.tale.touch(); }
        System.out.printf("called %.0f s, card after it, mood %d%n", clock, w.mood);
        // out of the house the robot is set on the street: the way from there is the thing
        w.put(Quarter.workshop.wx(17f, -14f), Quarter.workshop.wz(17f, -14f), 0f); w.feet.place(); w.eye.cut(); run(0.5f);
        float[] g = new float[3];
        float t = 0f, still = 0f, sx = w.x, sz = w.z;
        int stuck = 0;
        for (; t < 120f && w.recital.phase != Recital.BOARD; t += 1f / 60f) {
            if (w.offer.what == Offer.FUSE && !w.feet.led()) { w.release(); w.offer.take(); }
            if (!w.feet.led()) {
                int k = w.tale.goal(g);
                if (k >= 0) {
                    if (!w.down) w.press(500f, 1500f);
                    float to = (float) Math.IEEEremainder(Math.atan2(g[0] - w.x, -(g[2] - w.z)) - w.yaw, 2 * Math.PI);
                    w.yaw += Math.max(-0.07f, Math.min(0.07f, to));
                }
            }
            step();
            if (Math.hypot(w.x - sx, w.z - sz) > 1f) { sx = w.x; sz = w.z; still = 0f; } else still += 1f / 60f;
            if (Boolean.getBoolean("tell") && frames % 300 == 0) System.out.printf("   %.0f %.0f %.0f goal %d %.0f %.0f offer %d led %b free %b%n", w.x, w.y, w.z, w.tale.goal(g), g[0], g[2], w.offer.what, w.feet.led(), w.tale.free());
            if (still > 4f) { stuck++; still = 0f; w.yaw += 1.5f; }
        }
        w.release();
        System.out.printf("  at the board after %.0f s on foot, stuck %d, phase %d%n", t, stuck, w.recital.phase);
        if (w.recital.phase != Recital.BOARD) return false;
        run(1.2f);
        int missed = 0;
        Panel q = w.recital.panel;
        if (blow) { if (w.offer.what != Offer.MALLET) missed++; w.offer.take(); }
        else {
            // a finger on every piece that wants it, where it is on the glass
            for (int i = 0; i < q.wires.length; i++) for (int k = q.wants(i); k > 0; k--) {
                int was = q.quarters[i];
                tap((i % 5 - 2) * Odeon.CELL, Odeon.BOARD_Y + (2 - i / 5) * Odeon.CELL);
                if (q.quarters[i] != was + 1) missed++;
                run(0.1f);
            }
            if (!q.whole) return false;
            tap(0f, Odeon.LEVER_Y);
        }
        for (t = 0f; t < 10f && w.recital.phase != Recital.FREE; t += 0.1f) run(0.1f);
        System.out.printf("  light after %.1f s, missed %d, done %b, likes %d%n", t, missed, w.recital.done, w.hearts.total() - likes);
        run(1f);
        boolean seen = false;
        for (t = 0f; t < 20f && w.recital.phase != Recital.SEAT; t += 1f / 60f) {
            if (w.offer.what == Offer.SOFA && !w.feet.led()) { w.release(); w.offer.take(); seen = true; }
            else if (!w.feet.led() && w.tale.goal(g) >= 0) { if (!w.down) w.press(500f, 1500f); w.yaw += Math.max(-0.07f, Math.min(0.07f, (float) Math.IEEEremainder(Math.atan2(g[0] - w.x, -(g[2] - w.z)) - w.yaw, 2 * Math.PI))); }
            step();
        }
        System.out.printf("  in the chair after %.1f s, offered %b%n", t, seen);
        if (w.recital.phase != Recital.SEAT) return false;
        for (t = 0f; t < 60f && w.tale.card() == null; t += 0.1f) run(0.1f);
        for (int i = 0; i < 20 && w.recital.on(); i++) { w.tale.touch(); run(0.6f); }
        boolean ok = missed == 0 && !w.recital.on() && w.mood == World.MORNING && w.tale.free() && w.feet.state == Foot.GROUND && Odeon.in(w.x, w.y, w.z) && !w.tale.homing && w.bell.next() < 0 && w.hearts.total() - likes >= (blow ? 0 : 40000);
        // and out by the door on one's own feet
        float[][] way = {{Odeon.CHAIR_FROM, 7f}, {Odeon.DOOR, 6.7f}, {Odeon.DOOR, 1f}};
        for (float[] s : way) for (t = 0f; t < 14f && Math.hypot(Odeon.lot.wx(s[0], s[1]) - w.x, Odeon.lot.wz(s[0], s[1]) - w.z) > 0.8f; t += 1f / 60f) { if (!w.down) w.press(500f, 1500f); w.yaw += Math.max(-0.07f, Math.min(0.07f, (float) Math.IEEEremainder(Math.atan2(Odeon.lot.wx(s[0], s[1]) - w.x, -(Odeon.lot.wz(s[0], s[1]) - w.z)) - w.yaw, 2 * Math.PI))); step(); }
        w.release();
        ok &= !Odeon.in(w.x, w.y, w.z);
        System.out.printf("  morning after %.0f s, out in the street %b: %s%n", t, !Odeon.in(w.x, w.y, w.z), ok ? "ok" : "NO");
        return ok;
    }

    /** A finger on the board: so far to the right of its middle, so high. */
    static void tap(float right, float y) {
        float tan = 1.0f, c = M4.cos(w.eyeYaw), s = M4.sin(w.eyeYaw), cp = M4.cos(w.eyePitch), sp = M4.sin(w.eyePitch), aspect = 1096f / 2560f;
        float[] put = new float[16];
        M4.place(put, 0f, 0f, 0f, w.eyeYaw, w.eyePitch, 0f);
        for (int i = 0; i < 3; i++) { w.sight[i] = put[i]; w.sight[3 + i] = put[4 + i]; w.sight[6 + i] = put[8 + i]; }
        w.sight[9] = tan; w.sight[10] = aspect;
        float x = Odeon.lot.wx(Odeon.BOARD_U - right, Odeon.BOARD_V) - w.eyeX, h = Odeon.lot.floor + y - w.eyeY, z = Odeon.lot.wz(Odeon.BOARD_U - right, Odeon.BOARD_V) - w.eyeZ;
        float ahead = -(x * put[8] + h * put[9] + z * put[10]), a = x * put[0] + h * put[1] + z * put[2], b = x * put[4] + h * put[5] + z * put[6];
        w.press((a / ahead / tan / aspect * 0.5f + 0.5f) * w.wide, (0.5f - b / ahead / tan * 0.5f) * w.tall);
    }

    static void step() {
        w.update(1f / 60f);
        frames++;
        if (w.foot && Solid.inside(w.eyeX, w.eyeZ, w.eyeY - 0.05f, w.eyeY + 0.05f)) inside++;
    }

    static void run(float s) { for (float t = 0f; t < s; t += 1 / 60f) step(); }
}
