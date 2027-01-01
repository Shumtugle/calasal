package com.shumtugle.calasal;

/**
 * The list of all levels on the slate: to any of them from anywhere, in the middle of the storm, on the
 * machine, off the sofa, out of any other story halfway. Each begins, comes into one's hand, and the
 * brum goes where the finger wants it; what was broken off is not thereby done.
 */
public final class Levels {
    private static World w;

    private static void run(float s) { for (float t = 0f; t < s; t += 1 / 60f) w.update(1 / 60f); }

    private static boolean[] done() { return new boolean[]{w.hunt.done, w.rink.been, w.folder.done, w.glass.done, w.recital.done}; }

    private static boolean on(int k) { return k == 0 ? w.tale.step < Prologue.GO : k == 1 ? w.hunt.on() : k == 2 ? w.rink.called || w.rink.on || Arena.in(w.x, w.y, w.z) : k == 3 ? w.folder.on() : k == 4 ? w.glass.on() : k == 5 ? w.recital.phase == Recital.CALL : k == 6 ? w.recital.phase == Recital.DARK || w.recital.phase == Recital.BOARD : w.recital.phase == Recital.SEAT; }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        int good = 0, all = 0;
        String[] from = {"the storm's film", "the machine", "the sofa", "the wheel", "the lift home"};
        for (int s = 0; s < from.length + 7; s++) for (int k = 0; k < 8; k++) {
            w = Back.world(p);
            w.tale.begin();
            run(0.5f);
            if (s == 1) { w.tale.button(); run(2f); }
            else if (s > 1) {
                w.tale.jump(s < from.length ? 1 : s - from.length + 1);
                run(4f);
                if (s < from.length) { w.hunt.skip(); w.rink.skip(); w.house.put(s == 2); run(1f); if (s == 3) { w.glass.done = true; w.cars.truck.garage(); w.house.put(false); w.put(w.cars.truck.car.x + 2f, w.cars.truck.car.z, 0f); w.feet.place(); w.cars.truck.call(); run(4f); } if (s == 4) { w.tale.homeward(); run(0.3f); } }
                else { for (int i = 0; i < 20 && !w.tale.free(); i++) { w.tale.touch(); run(0.8f); } run(2f); }
            }
            boolean[] was = done();
            w.room.enter(); run(0.1f); w.room.leave();
            w.tale.jump(k);
            boolean begun = on(k);
            boolean[] now = done();
            boolean kept = k == 0;
            if (k > 0) { kept = true; for (int i = 0; i < 5; i++) kept &= now[i] == (was[i] || i < Math.min(k, 5) - 1); }
            float t = 0f;
            for (; t < 200f && (!w.tale.free() || w.recital.phase == Recital.SEAT); t += 0.8f) { run(0.8f); if (!w.tale.free() || w.recital.phase == Recital.SEAT) w.tale.touch(); }
            run(0.5f);
            // does it go where the finger wants it
            float best = 0f;
            for (int way = 0; way < 4 && best < 1.5f; way++) {
                float x = w.x, z = w.z;
                w.press(500f, 1500f);
                w.move(500f + (way == 1 ? 300f : way == 2 ? -300f : 0f), way == 3 ? 1900f : 1100f);
                run(2.5f);
                best = Math.max(best, (float) Math.hypot(w.x - x, w.z - z));
                w.lift();
                run(0.3f);
            }
            boolean ok = begun && kept && t < 200f && best > 1.5f;
            all++;
            if (ok) good++; else System.out.printf("from %s to %d: begun %s, what was done kept %s, in hand after %.0f s, went %.1f m; state %d, free %s NO%n", s < from.length ? from[s] : "story " + (s - from.length + 1), k, begun, kept, t, best, w.feet.state, w.tale.free());
        }
        System.out.println(good + "/" + all);
        System.exit(0);
    }
}
