package com.shumtugle.calasal;

/** Come back to at every point of the story: where one is then, what one is told, where the sign leads; that nothing begins by itself, that the bell hangs there in time, and that what it calls to begins. */
public final class Back {
    static World world(Place p) {
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
        w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.glass.bring(p.runners); w.screen(1096, 2560);
        w.stand(-17f, -10.5f, -1.42f);
        w.mood(World.EVENING);
        return w;
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        int good = 0, runs = 0;
        // home, rode, slept, hunt, ice, folder, glass, hall
        int[][] was = {{0, 0, 0, 0, 0, 0, 0}, {1, 0, 0, 0, 0, 0, 0}, {1, 1, 0, 0, 0, 0, 0}, {1, 1, 0, 1, 0, 0, 0}, {1, 1, 0, 1, 1, 0, 0}, {1, 1, 1, 0, 0, 0, 0}, {1, 1, 1, 1, 0, 0, 0}, {1, 1, 1, 1, 1, 0, 0}, {1, 1, 1, 1, 1, 1, 0}, {1, 1, 1, 1, 1, 1, 1}, {1, 1, 1, 1, 1, 1, 1, 1}};
        for (int[] d : was) for (int ring = 0; ring < 2; ring++) {
            World w = world(p);
            w.tale.home = d[0] == 1; w.tale.rode = d[1] == 1; w.house.slept = d[2] == 1; w.hunt.done = d[3] == 1; w.rink.been = w.rink.invited = d[4] == 1; w.folder.done = d[5] == 1; w.glass.done = d[6] == 1; w.recital.done = d.length > 7;
            if (w.house.slept) w.house.put(true);
            w.update(1f / 60f);
            w.cars.duty.stand();
            w.tale.resume(null, true);
            w.update(1f / 60f);
            String card = w.tale.card();
            float[] o = new float[3];
            for (int i = 0; i < 60; i++) w.update(1f / 60f);
            w.tale.touch();
            w.update(1f / 60f);
            int goal = w.tale.goal(o);
            double far = goal < 0 ? 0 : Math.hypot(o[0] - w.x, o[2] - w.z) + w.tale.further;
            boolean free = w.tale.free();
            float bell = -1f;
            String began = "nothing";
            int long1 = ring == 1 ? 60 * 9 : 60 * 100;
            for (int i = 0; i < long1; i++) {
                w.update(1f / 60f);
                if (bell < 0f && w.bell.shown > 0.5f) bell = i / 60f;
                if (w.busy() || w.rink.called || w.rink.on) { began = "by itself after " + i / 60; break; }
            }
            int next = w.bell.next();
            boolean ok = free && began.equals("nothing") && (next < 0 || d[0] == 0 ? bell < 0f : bell > 4.5f && bell < 6f);
            if (ring == 1 && bell > 0f) {
                w.bell.take();
                w.update(1f / 60f);
                boolean on = next == 0 ? w.hunt.phase == Hunt.CALL : next == 1 ? w.rink.called || Arena.in(w.x, w.y, w.z) : next == 2 ? w.folder.phase == Folder.CALL : next == 3 ? w.glass.phase == Glass.CALL : w.recital.phase == Recital.CALL;
                // through its page, to where it is one's own to play
                float t = 0f;
                while (!w.tale.free() && t < 200f) { for (int i = 0; i < 48; i++) w.update(1f / 60f); t += 0.8f; if (!w.tale.free()) w.tale.touch(); }
                for (int i = 0; i < 30; i++) w.update(1f / 60f);
                int g = w.tale.goal(o);
                began = "called " + on + ", in hand after " + Math.round(t) + " s, phase " + (next == 0 ? w.hunt.phase : next == 2 ? w.folder.phase : next == 3 ? w.glass.phase : next == 4 ? w.recital.phase : -1) + ", sign " + g + (g < 0 ? "" : " " + Math.round(Math.hypot(o[0] - w.x, o[2] - w.z) + w.tale.further) + " m off") + ", bell again " + (w.bell.shown > 0.5f);
                ok &= on && w.tale.free() && (next == 1 || w.busy());
                if (next == 0) {
                    // and as far as the workshop, and all of them out
                    w.put(Quarter.workshop.wx(17f, -14f), Quarter.workshop.wz(17f, -14f), 0f);
                    for (int i = 0; i < 60 * 40 && w.hunt.phase != Hunt.ON; i++) { w.update(1f / 60f); if (i % 60 == 59 && !w.tale.free()) w.tale.touch(); }
                    began += "; out on the street " + (w.hunt.phase == Hunt.ON);
                    ok &= w.hunt.phase == Hunt.ON;
                }
            }
            runs++;
            if (ok) good++;
            System.out.printf("%s %s: card %s, at %.0f %.0f %.0f, sign %d %.0f m off; bell after %.1f s; %s %s%n", java.util.Arrays.toString(d), ring == 1 ? "rung" : "left alone", card, w.x, w.y, w.z, goal, far, bell, began, ok ? "ok" : "NO");
        }
        // places one may have left it at: x, z, yaw, from how high up; how
        float[][] at = {{-62f, 250f, 1f, 95f}, {-74f, -100f, 3f, 12f}, {-215f, 66f, 2f, 9f}, {-74.5f, 226.8f, 0.5f, 95f}, {10f, 300f, 0f, 40f}, {Council.lot.wx(11f, 9f), Council.lot.wz(11f, 9f), 1f, 0f}};
        for (int k = 0; k < at.length + 3; k++) {
            World w = world(p);
            boolean sea = k == at.length, sofa = k == at.length + 1, wheels = k == at.length + 2;
            { World q = w; q.tale.home = q.tale.rode = q.house.slept = q.hunt.done = q.rink.been = q.rink.invited = q.folder.done = q.glass.done = q.recital.done = true; q.update(1f / 60f); }
            if (sea) { w.landing(); w.update(1f / 60f); w.onFoot(false); w.put(40f, -150f, 2f); }
            else if (sofa) w.house.put(true);
            else if (wheels) { w.cars.truck.put(0f, 0f, 0f); float[] o = new float[4]; Ways.at(Ways.BOULEVARD, 120f, o); w.cars.truck.put(o[0], o[1], 0.4f); w.put(o[0] + 2.6f, o[1], 0f); w.update(1f / 60f); w.cars.truck.call(); for (int i = 0; i < 60 * 8 && !w.cars.truck.drives(); i++) w.update(1f / 60f); }
            else { float[] q = at[k]; w.put(q[0], q[1], q[2]); w.y = q[3] == 0f ? Council.lot.floor + 0.02f : Solid.floor(q[0], q[1], q[3]); w.feet.place(); }
            w.mood(World.NIGHT);
            for (int i = 0; i < 40; i++) w.update(1f / 60f);
            String s = w.stay.take();
            // the cars are one and the same: whoever comes back finds his own in the garage
            if (w.cars.truck.on()) w.cars.truck.gone();
            World v = world(p);
            v.tale.home = v.tale.rode = v.house.slept = v.hunt.done = v.rink.been = v.rink.invited = v.folder.done = v.glass.done = v.recital.done = true;
            v.update(1f / 60f);
            v.cars.truck.garage();
            float wx = w.x, wy = w.y, wz = w.z;
            v.tale.resume(s, false);
            for (int i = 0; i < 90; i++) v.update(1f / 60f);
            double off = Math.hypot(v.x - w.x, v.z - w.z), up = Math.abs(v.y - w.y);
            boolean ok = s != null && off < (wheels ? 4f : sea ? 8f : 0.5f) && up < (sea ? 2.5f : wheels ? 2f : 0.3f) && v.mood == World.NIGHT && v.tale.free() && v.foot == !sea && v.house.sits == sofa;
            runs++;
            if (ok) good++;
            System.out.printf("left at \"%s\": back %.1f m off, %.2f up, foot %b, sits %b, own pickup %.1f m off, free %b %s%n", s, off, up, v.foot, v.house.sits, Math.hypot(v.cars.truck.car.x - v.x, v.cars.truck.car.z - v.z), v.tale.free(), ok ? "ok" : "NO");
        }
        // in the midst of a job there is no such place
        World w = world(p);
        w.tale.home = w.tale.rode = w.house.slept = true;
        w.update(1f / 60f);
        w.hunt.begin();
        int kept = 0;
        for (int i = 0; i < 60 * 30; i++) { w.update(1f / 60f); if (i % 50 == 49 && !w.tale.free()) w.tale.touch(); if (w.hunt.on() && w.stay.take() != null) kept++; }
        runs++;
        if (kept == 0 && w.hunt.on()) good++;
        System.out.println("in the midst of the chase: kept " + kept);
        System.out.println(good + "/" + runs);
    }
}
