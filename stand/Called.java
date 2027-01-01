package com.shumtugle.calasal;

/** After the five are caught: the page that calls to the ice, watched, touched through, or left; where one is then, and what is there; a kept game, where nobody had called yet. */
public final class Called {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        int good = 0;
        for (int how = 0; how < 5; how++) {
            World w = new World();
            w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
            w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.screen(1096, 2560); w.landing();
            w.mood(World.EVENING);
            w.tale.step = Prologue.OVER; w.tale.home = w.tale.rode = true; w.tale.pup.away = true;
            w.put(-375f, 290f, 0f); w.feet.place();
            for (int i = 0; i < 30; i++) w.update(1f / 60f);
            if (how == 4) w.hunt.done = true;
            else if (how == 3) { w.hunt.begin(); for (int i = 0; i < 60; i++) w.update(1f / 60f); w.tale.button(); }
            else { w.hunt.done = true; w.hunt.phase = Hunt.NONE; w.rink.call(); }
            int n = 0;
            while (n++ < 400 && !w.rink.called) w.update(1f / 60f);
            float from = n / 60f;
            boolean was = w.rink.called;
            for (n = 0; n < 60 * 30 && w.rink.called; n++) {
                w.update(1f / 60f);
                if (how == 1 && n % 25 == 24) w.tale.touch();
                if (how == 2 && n == 200) w.tale.button();
            }
            float took = n / 60f;
            for (int i = 0; i < 90; i++) w.update(1f / 60f);
            int sit = 0;
            for (Runaway r : w.hunt.all) if (r.state == Runaway.SITS) sit++;
            boolean ok = was && !w.rink.called && w.tale.free() && w.tale.cam == null && Arena.in(w.x, w.y, w.z) && w.offer.what == Offer.PUCK && sit == 4 && w.rink.rival.here() && w.benches.there && w.mood == World.MORNING;
            System.out.printf("way %d: called after %.1f s, took %.1f s; in the hall %b, sign %d, on the bench %d, the black one %b, free %b, about %s%n", how, from, took, Arena.in(w.x, w.y, w.z), w.offer.what, sit, w.rink.rival.here(), w.tale.free(), w.tale.about());
            // and off again into the town: held by nothing
            w.put(Arena.lot.wx(11f, -30f), Arena.lot.wz(11f, -30f), 0f); w.feet.place();
            for (int i = 0; i < 60 * 10; i++) w.update(1f / 60f);
            ok &= !w.rink.called && w.tale.free();
            float[] o = new float[3];
            System.out.printf("  outside: sign to %d, called again %b%n", w.tale.goal(o), w.rink.called);
            int gone = 0;
            for (Runaway r : w.hunt.all) if (r.guest) gone++;
            // by the slate, from anywhere
            boolean row = false;
            w.rink.been = true;
            for (int k : Room.rows(w.tale)) row |= k == Room.RINK;
            w.rink.visit();
            for (int i = 0; i < 60; i++) w.update(1f / 60f);
            boolean back = row && Arena.in(w.x, w.y, w.z) && w.offer.what == Offer.PUCK;
            w.rink.been = false;
            w.put(Arena.lot.wx(11f, -30f), Arena.lot.wz(11f, -30f), 0f); w.feet.place();
            for (int i = 0; i < 60; i++) w.update(1f / 60f);
            System.out.println("  of the club left behind " + gone + ", by the slate " + back);
            ok &= back;
            w.tale.again();
            System.out.println("  touched: " + w.tale.card());
            ok &= "rink".equals(w.tale.card());
            if (ok) good++;
        }
        System.out.println(good + "/5");
    }
}
