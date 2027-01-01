package com.shumtugle.calasal;

/** Come back to at every point of the story: where one is then, what one is told, where the sign leads; that nothing begins by itself, that the bell hangs there in time, and that what it calls to begins. */
public final class Back {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        int good = 0, runs = 0;
        // home, rode, slept, hunt, ice, folder, glass
        int[][] was = {{0, 0, 0, 0, 0, 0, 0}, {1, 0, 0, 0, 0, 0, 0}, {1, 1, 0, 0, 0, 0, 0}, {1, 1, 0, 1, 0, 0, 0}, {1, 1, 0, 1, 1, 0, 0}, {1, 1, 1, 0, 0, 0, 0}, {1, 1, 1, 1, 0, 0, 0}, {1, 1, 1, 1, 1, 0, 0}, {1, 1, 1, 1, 1, 1, 0}, {1, 1, 1, 1, 1, 1, 1}};
        for (int[] d : was) for (int ring = 0; ring < 2; ring++) {
            World w = new World();
            w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
            w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.glass.bring(p.runners); w.screen(1096, 2560);
            w.stand(-17f, -10.5f, -1.42f);
            w.mood(World.EVENING);
            w.tale.home = d[0] == 1; w.tale.rode = d[1] == 1; w.house.slept = d[2] == 1; w.hunt.done = d[3] == 1; w.rink.been = w.rink.invited = d[4] == 1; w.folder.done = d[5] == 1; w.glass.done = d[6] == 1;
            if (w.house.slept) w.house.put(true);
            w.update(1f / 60f);
            w.cars.duty.stand();
            w.tale.resume();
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
                boolean on = next == 0 ? w.hunt.phase == Hunt.CALL : next == 1 ? w.rink.called || Arena.in(w.x, w.y, w.z) : next == 2 ? w.folder.phase == Folder.CALL : w.glass.phase == Glass.CALL;
                // through its page, to where it is one's own to play
                float t = 0f;
                while (!w.tale.free() && t < 200f) { for (int i = 0; i < 48; i++) w.update(1f / 60f); t += 0.8f; if (!w.tale.free()) w.tale.touch(); }
                for (int i = 0; i < 30; i++) w.update(1f / 60f);
                int g = w.tale.goal(o);
                began = "called " + on + ", in hand after " + Math.round(t) + " s, phase " + (next == 0 ? w.hunt.phase : next == 2 ? w.folder.phase : next == 3 ? w.glass.phase : -1) + ", sign " + g + (g < 0 ? "" : " " + Math.round(Math.hypot(o[0] - w.x, o[2] - w.z) + w.tale.further) + " m off") + ", bell again " + (w.bell.shown > 0.5f);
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
        System.out.println(good + "/" + runs);
    }
}
