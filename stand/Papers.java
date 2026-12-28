package com.shumtugle.calasal;

/**
 * The second job, lived through: by the pickup or put there; over the roofs with a good thumb, a
 * poor one, one that never leaps, and one that does nothing at all; to the town hall; home; and
 * the sheet nobody speaks of.
 */
public final class Papers {
    static World w;
    static final float[] o = new float[3];

    static void step(int n) { for (int i = 0; i < n; i++) w.update(1 / 60f); }

    /** Toward the sign, leaping where the roof ends, if it is one who leaps. */
    static void steer(int kind, int f) {
        int g = w.tale.goal(o);
        if (g < 0 && w.offer.what == Offer.LIFT && !w.feet.led()) { w.lift(); w.offer.take(); return; }
        if (w.feet.led() || w.feet.state == Foot.LIFT) { w.lift(); return; }
        if (g < 0) { w.lift(); return; }
        if (!w.down) w.press(500f, 1500f);
        float to = (float) Math.IEEEremainder(Math.atan2(o[0] - w.x, -(o[2] - w.z)) - w.yaw, 2 * Math.PI), wobble = kind == 1 ? 0.35f * M4.sin(f * 0.021f) : 0f;
        w.yaw += Math.max(-0.08f, Math.min(0.08f, to + wobble));
        if (kind > 1) return;
        float s = M4.sin(w.yaw), c = M4.cos(w.yaw), under = Solid.floor(w.x + s * 2.6f, w.z - c * 2.6f, w.y + 1f), here = Solid.floor(w.x + s * 2.6f, w.z - c * 2.6f, w.y + 9f);
        if (w.feet.state == Foot.GROUND && g != Offer.LIFT && (under < w.y - 3f && o[1] > w.y - 12f && f % (kind == 1 ? 25 : 3) == 0 || here > w.y + 1.2f && f % 20 == 0)) w.jump();
        if (w.feet.state == Foot.AIR && under < w.y - 3f && f % (kind == 1 ? 34 : 24) == 0 && o[1] > w.y - 14f) w.jump();
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners);
        w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = true; w.tale.pup.away = true; w.tale.step = Prologue.OVER;
        Folder q = w.folder;
        for (int i = 0; i < Folder.ALL; i++) System.out.printf("sheet %d at %.0f %.1f %.0f%s", i + 1, q.at[i][0], q.at[i][1], q.at[i][2], i % 4 == 3 ? "\n" : "; ");
        String[] who = {"a good thumb", "a poor one", "one that never leaps", "nobody"};
        for (int run = 0; run < 4; run++) {
            int kind = run % 4;
            q.end();
            q.done = false;
            w.tale.homing = false;
            w.house.put(false);
            step(30);
            StringBuilder told = new StringBuilder("run " + run + ", " + who[kind] + ":");
            // the call comes by itself
            float t = 0f;
            for (; t < 90f && !q.on(); t += 1 / 60f) w.update(1 / 60f);
            told.append(String.format(" called after %.0f s;", t));
            for (int i = 0; i < 9000 && q.phase == Folder.CALL; i++) { w.update(1 / 60f); if (i % 40 == 39) { if (run == 1 && q.more() && i < 700) q.tell(); else w.tale.touch(); } }
            if (run % 2 == 0) {
                w.put(q.duty0().car.x + 2.2f, q.duty0().car.z + 2f, 0f);
                w.feet.place();
                for (int i = 0; i < 60 * 60 && q.phase == Folder.ERRAND && !(i > 60 && q.goal(o) == Offer.LIFT); i++) { if (w.offer.what == Offer.PICKUP && i % 60 == 30) w.offer.take(); w.update(1 / 60f); }
                int took = 0;
                for (; took < 60 * 60 && q.phase == Folder.TRIP; took++) w.update(1 / 60f);
                told.append(String.format(" rode %d s, set down at %.0f %.0f;", took / 60, w.x, w.z));
            } else { w.put(Quarter.workshop.wx(17f, -11f), Quarter.workshop.wz(17f, -11f), 0f); w.feet.place(); }
            int f = 0;
            for (; f < 60 * 120 && q.phase == Folder.ERRAND; f++) { steer(0, f); w.update(1 / 60f); }
            w.lift();
            told.append(String.format(" on the roof after %d s;", f / 60));
            float[] was = new float[9];
            float leap = 0f;
            int falls = 0, inside = 0;
            boolean low = false;
            int over = 0;
            for (int i = 0; i < 3; i++) { was[i * 3] = q.racers[i].x; was[i * 3 + 1] = q.racers[i].y; was[i * 3 + 2] = q.racers[i].z; }
            for (f = 0; f < 60 * 400 && q.phase != Folder.DONE; f++) {
                if (q.phase == Folder.BRING && kind == 3) break;
                if (kind < 3) steer(kind, f);
                w.update(1 / 60f);
                if (q.phase == Folder.RACE && f == 60 * 400 - 1) told.append(" NOT OVER");
                boolean now = w.y < 36f && q.phase == Folder.RACE;
                if (now && !low) { falls++; if (falls < 3) told.append(String.format(" (down at %.0f %.0f after %d s)", w.x, w.z, f / 60)); }
                if (over == 0 && q.phase == Folder.BRING) { over = f; told.append(String.format(" all found after %d s;", f / 60)); }
                low = now;
                for (int i = 0; i < 3; i++) {
                    Racer r = q.racers[i];
                    leap = Math.max(leap, (float) Math.sqrt((r.x - was[i * 3]) * (r.x - was[i * 3]) + (r.y - was[i * 3 + 1]) * (r.y - was[i * 3 + 1]) + (r.z - was[i * 3 + 2]) * (r.z - was[i * 3 + 2])));
                    was[i * 3] = r.x; was[i * 3 + 1] = r.y; was[i * 3 + 2] = r.z;
                    if (f % 6 == 0 && Solid.inside(r.x, r.z, r.y + 0.5f, r.y + 2f) && inside++ < 4 && run == 0) told.append(String.format(" [%d in a wall %.1f %.1f %.1f]", i, r.x, r.y, r.z));
                }
            }
            w.lift();
            int mine = 0;
            for (int i = 0; i < Folder.MANY; i++) if (q.has[i] == 1) mine++;
            told.append(String.format(" %s after %d s, own %d of %d, fell %d times; the three: farthest in a step %.2f m, in walls %d", q.phase == Folder.DONE ? "at the town hall" : "phase " + q.phase + " at " + Math.round(w.x) + " " + Math.round(w.y) + " " + Math.round(w.z), f / 60, mine, Folder.MANY, falls, leap, inside));
            step(60 * 8);
            told.append("; card " + w.tale.card());
            if (q.phase == Folder.DONE) { w.tale.touch(); w.tale.touch(); }
            step(60);
            told.append(", then phase " + q.phase + ", homing " + w.tale.homing + ", the pickup " + w.cars.duty.state);
            System.out.println(told);
            if (q.phase == Folder.NONE) step(60 * 70);
        }
        q.end();
        q.done = true;
        q.found = false;
        w.tale.homing = false;
        w.put(q.at[11][0] - 1f, q.at[11][2] + 7f, 0f);
        w.feet.place();
        step(20);
        for (int i = 0; i < 300 && !q.found; i++) { if (!w.down) w.press(500, 1500); w.yaw = (float) Math.atan2(q.at[11][0] - w.x, -(q.at[11][2] - w.z)); w.update(1 / 60f); }
        step(60 * 5);
        System.out.println("the twelfth: found " + q.found + ", card " + w.tale.card() + ", likes " + w.hearts.total());
        w.tale.touch();
        step(30);
        System.out.println("after it: phase " + q.phase + ", free " + w.tale.free());
        // round and round over the town: how fast it goes, how near a roof it comes
        w.copter.sent = false;
        float least = 1e9f, most = 0f, turn = 0f;
        for (int i = 0; i < 60 * 150; i++) { float y = w.copter.yaw; w.update(1 / 60f); if (i > 600) { least = Math.min(least, w.copter.y - Math.max(Solid.floor(w.copter.x, w.copter.z, 200f), Land.ground(w.copter.x, w.copter.z))); turn = Math.max(turn, Math.abs(w.copter.yaw - y) * 60f); } }
        System.out.printf("the helicopter: never lower than %.0f m over what is under it, turns %.2f at most%n", least, turn);
    }
}
