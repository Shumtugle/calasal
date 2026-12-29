package com.shumtugle.calasal;

/** The last of the first evening: from the ride's end into the house, onto the sofa, and the morning after; then about the rooms, to see that nothing holds one. */
public final class Housed {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w;
        w.crowd.w = w;
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.tale.home = w.tale.rode = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        w.put(-385f, 220f, 1f);
        w.feet.place();
        run(w, 1f);
        float[] o = new float[3];
        System.out.println("the way there: goal " + w.tale.goal(o) + ", offered " + w.offer.what + ", said " + w.tale.hint());
        w.put(House.x(Home.DOOR + 4f, -9f), House.z(Home.DOOR + 4f, -9f), 2f);
        w.feet.place();
        run(w, 0.2f);
        System.out.println("before it: offered " + w.offer.what);
        w.offer.take();
        run(w, 7f);
        System.out.println("in: " + w.house.in() + ", door " + w.house.door + ", offered " + w.offer.what + ", said " + w.tale.hint());
        w.offer.take();
        float t = 0f;
        for (; t < 12f && !w.house.sits; t += 1 / 60f) w.update(1 / 60f);
        System.out.printf("sits: %b after %.1f s%n", w.house.sits, t);
        run(w, 6f);
        System.out.println("step " + w.tale.step + ", slept " + w.house.slept + ", hour " + w.mood);
        run(w, 8f);
        System.out.println("card " + w.tale.card());
        run(w, 4f);
        w.tale.touch();
        run(w, 1.6f);
        System.out.println("step " + w.tale.step + ", offered " + w.offer.what + ", still sits " + w.house.sits);
        w.offer.take();
        run(w, 1.5f);
        System.out.println("hour " + w.mood);
        w.press(500f, 1500f);
        run(w, 0.6f);
        w.lift();
        run(w, 0.5f);
        System.out.println("up: " + !w.house.sits + ", state " + w.feet.state);
        // to the window by its sign, from in front of the sofa
        w.feet.lead(w.house.way(Home.AT_WINDOW[0], Home.AT_WINDOW[1] + 0.4f));
        run(w, 6f);
        System.out.println("offered " + w.offer.what);
        w.offer.take();
        run(w, 3f);
        System.out.println("step " + w.tale.step);
        run(w, 12f);
        System.out.println("step " + w.tale.step);
        w.put(0f, 8f, 0f);
        w.feet.place();
        w.tale.homeward();
        run(w, 1.5f);
        System.out.println("homeward: in " + w.house.in());
        // about in there, any way at all
        java.util.Random r = new java.util.Random(4);
        int out = 0, stuck = 0;
        for (int k = 0; k < 400; k++) {
            float x = w.x, z = w.z;
            w.press(500f, 1500f);
            for (int i = 0; i < 90; i++) { w.move(500f + (r.nextFloat() - 0.5f) * 900f, 1500f); w.update(1 / 60f); if (r.nextInt(70) == 0) w.jump(); if (w.house.sits) break; }
            w.lift();
            if (Math.hypot(w.x - x, w.z - z) < 0.05 && Solid.inside(w.x, w.z, w.y + 0.45f, w.y + Foot.TALL)) stuck++;
            if (!w.house.in()) { out++; if (w.y > Home.lot.floor + 5f || w.y < Home.lot.floor - 3f) System.out.printf("at %.1f %.1f %.1f%n", w.x, w.y, w.z); w.house.put(false); }
        }
        System.out.println("ten minutes about: went out " + out + " times, stuck " + stuck);
        // up the ladder
        for (int i = 0; i < Solid.LADDERS.size(); i++) { float[] l = Solid.LADDERS.get(i); if (Math.hypot(l[0] - Home.lot.mx, l[1] - Home.lot.mz) < 9) { w.put(l[0] - l[4] * 3f, l[1] - l[5] * 3f, 0f); w.feet.place(); w.feet.lead(l); run(w, 12f); System.out.printf("on the roof: %.1f over the floor, inside %b%n", w.y - Home.lot.floor, Solid.inside(w.x, w.z, w.y + 0.45f, w.y + 2f)); } }
    }

    private static void run(World w, float s) { for (int i = 0; i < s * 60; i++) w.update(1 / 60f); }
}
