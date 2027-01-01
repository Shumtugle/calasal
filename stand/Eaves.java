package com.shumtugle.calasal;

/** Up on the eaves: every loose bit of tile pushed off, where it comes down and when it is heard; the gulls for ten minutes, that none goes through a house; how much wind there is where. */
public final class Eaves {
    static World w;

    static void stand(float x, float z, float yaw, float y) {
        w.put(x, z, yaw);
        w.y = y;
        w.feet.place();
        w.y = y;
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
        w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.screen(2560, 1096); w.landing();
        w.mood(World.DAY);
        w.tale.step = Prologue.OVER; w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = w.rink.been = true; w.tale.pup.away = true;
        w.update(1f / 60f);
        int good = 0;
        for (int i = 0; i < w.aloft.bits.length; i++) {
            Aloft.Bit b = w.aloft.bits[i];
            float d = 2f, x = b.x - b.ox * d, z = b.z - b.oz * d;
            stand(x, z, (float) Math.atan2(b.ox, -b.oz), Solid.floor(x, z, b.y + 2f));
            int n = 0;
            while (n++ < 60 * 20 && w.offer.what != Offer.TILE) w.update(1f / 60f);
            if (w.offer.what != Offer.TILE) {
                // somebody stands where it would come down: then it stays where it is
                boolean under = false;
                for (Crowd.One o : w.crowd.all) if (!o.f.gone && Math.abs(o.f.x - b.x - b.ox * 3.4f) < 4.5f && Math.abs(o.f.z - b.z - b.oz * 3.4f) < 4.5f) under = true;
                System.out.printf("bit %d: no sign, somebody under it %b%n", i, under);
                if (under) good++;
                continue;
            }
            float sign = n / 60f, wind = w.aloft.wind;
            int was = w.aloft.knocks;
            if (w.offer.what == Offer.TILE) w.offer.take();
            for (n = 0; n < 240 && !w.aloft.falls; n++) w.update(1f / 60f);
            float off = n / 60f, hit = 0f, heard = 0f, low = 99f, far = 0f;
            for (n = 0; n < 480 && w.aloft.falls || heard == 0f && n < 480; n++) {
                float vy = w.aloft.y;
                w.update(1f / 60f);
                low = Math.min(low, w.aloft.y - Solid.floor(w.aloft.x, w.aloft.z, w.aloft.y + 0.1f));
                if (hit == 0f && w.aloft.y > vy && n > 20) { hit = n / 60f; far = (float) Math.sqrt(sq(w.aloft.x - w.eyeX) + sq(w.aloft.y - w.eyeY) + sq(w.aloft.z - w.eyeZ)); }
                if (heard == 0f && w.aloft.knocks != was) heard = n / 60f;
            }
            float down = b.y - w.aloft.y;
            boolean ok = w.aloft.lies && hit > 1f && heard > hit - 0.02f && heard < hit + 0.2f && down > 12f && low > -0.01f && Math.abs(w.y - b.y) < 2f;
            if (ok) good++;
            System.out.printf("bit %d: sign after %.1f, off %.1f s later, hit %.2f, %.0f m from the eye, heard %.2f (%.2f), down %.1f, lowest %.3f, Freedie off by %.2f, wind %.2f %s%n", i, sign, off, hit, far, heard, w.aloft.knock, down, low, w.y - b.y, wind, ok ? "ok" : "NO");
        }
        System.out.println(good + " of " + w.aloft.bits.length);
        float[][] at = {{-60f, 250f, 0f}, {-20f, 70f, 0f}, {-74f, -100f, 0f}, {Council.lot.wx(11f, 9f), Council.lot.wz(11f, 9f), 0f}};
        for (float[] q : at) {
            stand(q[0], q[1], 0f, Solid.floor(q[0], q[1], 30f));
            for (int i = 0; i < 600; i++) w.update(1f / 60f);
            System.out.printf("wind at %.0f %.0f, %.1f up: %.2f%n", w.x, w.z, w.y, w.aloft.wind);
        }
        // the gulls
        stand(-60f, 250f, 0f, Solid.floor(-60f, 250f, 30f));
        int in = 0, close = 0, cries = w.gulls.cries;
        float slow = 99f, fast = 0f, bend = 0f, jump = 0f;
        int[] of = new int[w.gulls.all.length];
        float[] was = new float[w.gulls.all.length * 4];
        for (int n = 0; n < 60 * 600; n++) {
            if (n % 3600 == 0) for (Gulls.One g : w.gulls.all) g.startle();
            w.update(1f / 60f);
            for (int i = 0; i < w.gulls.all.length; i++) {
                Gulls.One g = w.gulls.all[i];
                if (!g.sits() && n > 0) {
                    float v = 60f * (float) Math.sqrt(sq(g.x - was[i * 4]) + sq(g.y - was[i * 4 + 1]) + sq(g.z - was[i * 4 + 2]));
                    if (v > 16f && of[i] % 5 == 0) System.out.printf("  gull %d at %.1f m/s, does %d%n", i, v, g.does);
                    slow = Math.min(slow, v);
                    fast = Math.max(fast, v);
                    bend = Math.max(bend, 60f * Math.abs((float) Math.IEEEremainder(g.yaw - was[i * 4 + 3], 2 * Math.PI)));
                    if (g.perch != null && sq(g.x - g.perch[0]) + sq(g.z - g.perch[2]) < 1f && g.y > g.perch[1] - 0.05f) { was[i * 4] = g.x; was[i * 4 + 1] = g.y; was[i * 4 + 2] = g.z; was[i * 4 + 3] = g.yaw; continue; }
                    if (Solid.inside(g.x, g.z, g.y - 0.1f, g.y + 0.1f, false) || g.y < Solid.floor(g.x, g.z, g.y + 0.4f) - 0.02f || g.y < Ways.hill(g.x, g.z) + 1.5f && g.y > 0f && g.does != Gulls.SEA) {
                        in++;
                        if (of[i]++ == 0) System.out.printf("  gull %d in something at %.1f %.1f %.1f, does %d%n", i, g.x, g.y, g.z, g.does);
                    }
                    if (sq(g.x - w.eyeX) + sq(g.y - w.eyeY) + sq(g.z - w.eyeZ) < 9f) close++;
                }
                was[i * 4] = g.x; was[i * 4 + 1] = g.y; was[i * 4 + 2] = g.z; was[i * 4 + 3] = g.yaw;
            }
        }
        int sit = 0;
        for (Gulls.One g : w.gulls.all) if (g.sits()) sit++;
        System.out.printf("gulls %d, sitting %d; in something %d frames, by the eye %d; speed %.1f to %.1f, turn %.1f a second; cries %d in ten minutes%n", w.gulls.all.length, sit, in, close, slow, fast, bend, w.gulls.cries - cries);
    }

    static float sq(float v) { return v * v; }
}
