package com.shumtugle.calasal;

/** The puppy taken aboard, and the screen touched at any moment of it: the eye is to be back with the machine, whatever was touched when. */
public final class Haul {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
        w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.screen(1096, 2560); w.landing();
        int good = 0, runs = 14;
        for (int k = 0; k < runs; k++) {
            w.tale.begin();
            while (w.tale.step < Prologue.GO) { if (w.tale.step >= Prologue.CALL) w.tale.touch(); w.update(1f / 60f); }
            w.landing();
            w.update(1f / 60f);
            w.onFoot(false);
            Pup u = w.tale.pup;
            w.put(u.x - 3.5f * M4.sin(k), u.z + 3.5f * M4.cos(k), k);
            for (int n = 0; w.tale.step == Prologue.GO && n < 2000; n++) w.update(1f / 60f);
            // not at all; else so long after it began
            int at = k == 0 ? -1 : k * 16;
            float seen = -1f, low = 99f, off = 0f;
            for (int i = 0; i < 60 * 12; i++) {
                if (i == at) w.tale.touch();
                if (i == 300) w.press(548f, 1900f);
                if (i > 300) w.move(548f, 1900f);
                w.update(1f / 60f);
                if (w.tale.cam == null && seen < 0f) seen = i / 60f;
                low = Math.min(low, w.eyeY - w.water(w.eyeX, w.eyeZ));
                off = Math.max(off, (float) Math.hypot(w.eyeX - w.x, w.eyeZ - w.z));
            }
            w.release();
            boolean ok = w.tale.cam == null && off < 2.5f && low > 0.3f;
            if (ok) good++;
            System.out.printf("touched at %.2f s: the eye its own again after %.2f s, never more than %.1f m from the machine, %.2f m over the water at least, gone %.0f m %s%n", at / 60f, seen, off, low, Math.hypot(w.x - u.x, w.z - u.z), ok ? "ok" : "NO");
        }
        System.out.println(good + "/" + runs);
    }
}
