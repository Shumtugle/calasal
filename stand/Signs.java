package com.shumtugle.calasal;

/** The signs over the house, the sofa, the lifts and the ladders, touched from all round, every other time with a thumb on the glass. */
public final class Signs {
    static World w;

    static void one(String name, int what, float cx, float cz, float y, float from, float to, int n) {
        int ok = 0, no = 0, none = 0;
        for (int i = 0; i < n; i++) {
            double g = i * 2.399963, r = from + (to - from) * i / n;
            w.tale.step = Prologue.OVER;
            w.house.sits = false;
            w.put(cx + (float) (Math.sin(g) * r), cz + (float) (Math.cos(g) * r), (float) g);
            w.y = Solid.floor(w.x, w.z, y + 1f);
            w.feet.state = Foot.GROUND;
            w.feet.place();
            w.lift();
            for (int k = 0; k < 20; k++) w.update(1 / 60f);
            if (w.offer.what != what) { none++; continue; }
            float sx = w.x, sz = w.z;
            if (i % 2 == 1) w.press(500, 1200);
            w.offer.take();
            boolean done = false;
            for (int k = 0; k < 60 * 11 && !done; k++) {
                w.update(1 / 60f);
                done = what == Offer.HOUSE ? w.house.in() : what == Offer.SOFA ? w.house.sits : what == Offer.LIFT ? w.feet.state == Foot.LIFT : w.feet.state == Foot.CLIMB;
            }
            w.lift();
            if (done) ok++; else { no++; System.out.printf("  %s: from %.1f %.1f, ends %.1f %.1f %.1f state %d led %b thumb %b%n", name, sx - cx, sz - cz, w.x - cx, w.y, w.z - cz, w.feet.state, w.feet.led(), i % 2 == 1); }
            if (what == Offer.SOFA) { w.house.rise(); for (int k = 0; k < 90; k++) w.update(1 / 60f); }
        }
        if (no > 0 || n > 20) System.out.println(name + ": done " + ok + ", not " + no + ", not offered " + none);
        all[0] += ok; all[1] += no; all[2] += none;
    }

    static final int[] all = new int[3];

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets);
        w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = true; w.tale.pup.away = true; w.tale.step = Prologue.OVER;
        one("house", Offer.HOUSE, House.x(Loft.DOOR, -0.3f), House.z(Loft.DOOR, -0.3f), Loft.lot.floor, 1f, 14f, 240);
        one("sofa", Offer.SOFA, House.x(8.3f, 7f), House.z(8.3f, 7f), Loft.lot.floor, 0.3f, 4.5f, 120);
        all[0] = all[1] = all[2] = 0;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            if (h.lift) one("lift " + i, Offer.LIFT, h.lot.wx(h.cx + 3.5f, -4.5f), h.lot.wz(h.cx + 3.5f, -4.5f), h.lot.floor, 0.5f, 6f, 10);
        }
        System.out.println("lifts: done " + all[0] + ", not " + all[1] + ", not offered " + all[2]);
    }
}
