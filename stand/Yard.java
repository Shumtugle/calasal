package com.shumtugle.calasal;

/** About the last house: up the drive into either place of the garage and out again, over its roof; then the book, page by page, on and back and shut. */
public final class Yard {
    static World w;

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w;
        w.crowd.w = w;
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.tale.home = w.tale.rode = w.house.slept = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        int good = 0, all = 0;
        for (int k = 0; k < 2; k++) {
            put(Garage.BAY[k], -12f);
            good += to(Garage.BAY[k], 3.4f, "into place " + k); all++;
            System.out.printf("  floor %.2f of %.2f%n", w.y, Garage.floor);
            good += to(Garage.BAY[k], -9f, "out of it"); all++;
        }
        // from the side, onto the slope and off it
        put(-3f, -2.5f);
        good += to(4f, -2.5f, "aside onto the slope"); all++;
        good += to(12f, -2.5f, "and off its other side"); all++;
        // over the roof
        put(4f, 3f);
        w.x = Garage.wx(4f, 1.5f);
        w.z = Garage.wz(4f, 1.5f);
        w.y = Garage.floor + 5.2f;
        w.feet.place();
        run(1.5f);
        System.out.printf("roof: stands at %.2f over its floor%n", w.y - Garage.floor);
        good += to(4f, 7.0f, "down the roof"); all++;
        // the book
        w.house.put(false);
        w.x = House.x(9.0f, 3.6f); w.z = House.z(9.0f, 3.6f);
        w.feet.place();
        run(0.5f);
        System.out.println("offered " + w.offer.what);
        w.offer.take();
        run(3f);
        System.out.println("open " + w.book.open + ", pages " + w.book.pages() + ", free " + w.tale.free());
        int n = 0;
        while (w.book.open && n < 40) { String t = w.book.text(w.book.page); System.out.println("  " + (w.book.page + 1) + " " + t + " " + (t == null ? 0 : Lang.say(t).length())); w.tale.touch(); run(0.5f); n++; }
        System.out.println("shut after " + n + " touches, cam " + (w.tale.cam != null) + ", free " + w.tale.free());
        w.offer.take();
        run(3f);
        w.book.touch(1); run(0.5f); w.book.touch(-1); run(0.5f);
        System.out.println("on and back: page " + w.book.page);
        w.book.touch(-1); run(0.5f);
        System.out.println("back from the first: open " + w.book.open);
        System.out.println(good + "/" + all);
    }

    static void put(float u, float v) { w.house.sits = false; w.foot = true; w.put(Garage.wx(u, v), Garage.wz(u, v), 0f); w.feet.place(); run(0.3f); }

    static int to(float u, float v, String what) {
        w.feet.lead(new float[][]{{Garage.wx(u, v), Garage.wz(u, v)}});
        float t = 0f;
        while (t < 9f && w.feet.led()) { w.update(1 / 60f); t += 1 / 60f; }
        float d = (float) Math.hypot(w.x - Garage.wx(u, v), w.z - Garage.wz(u, v));
        System.out.printf("%s: %.1f s, %.1f m from it%n", what, t, d);
        return d < 1.6f ? 1 : 0;
    }

    static void run(float s) { for (float t = 0f; t < s; t += 1 / 60f) w.update(1 / 60f); }
}
