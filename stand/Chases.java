package com.shumtugle.calasal;

import java.util.Arrays;

/** The runaways: whether the streets they know hang together, whether any sticks, how long it takes to stop all five on foot. */
public final class Chases {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        Streets s = p.streets;
        int[] part = new int[s.at.length];
        int parts = 0, dead = 0, most = 0;
        for (int i = 0; i < part.length; i++) {
            if (s.next[i].length < 2) dead++;
            if (part[i] != 0) continue;
            parts++;
            int n = 0;
            java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<Integer>();
            q.add(i);
            part[i] = parts;
            while (!q.isEmpty()) { int k = q.poll(); n++; for (int e : s.next[k]) if (part[e] == 0) { part[e] = parts; q.add(e); } }
            if (n > 1) System.out.printf("a piece of %d from %.0f %.0f%n", n, s.at[i][0], s.at[i][2]);
            most = Math.max(most, n);
        }
        System.out.println(s.at.length + " places, " + parts + " pieces, the largest " + most + ", dead ends " + dead);
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w;
        w.crowd.w = w;
        w.tale.pup = p.pup;
        w.hunt.bring(p.runners, p.streets);
        w.screen(1096, 2560);
        w.landing();
        w.mood(World.MORNING);
        w.tale.home = w.tale.rode = w.house.slept = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        // none after them: do they keep going, and where they may
        w.put(600f, -100f, 0f);
        w.put(0f, 8f, 0f);
        w.feet.place();
        w.hunt.begin();
        w.hunt.phase = Hunt.ON;
        float[] stood = new float[5], x = new float[5], z = new float[5];
        for (int i = 0; i < 60 * 240; i++) {
            w.update(1 / 60f);
            w.hunt.phase = Hunt.ON;
            for (int k = 0; k < 5; k++) {
                Runaway r = w.hunt.all[k];
                r.waits = false;
                if (i % 60 == 0) { if (r.state == Runaway.RUNS && Math.hypot(r.x - x[k], r.z - z[k]) < 1.5) { stood[k]++; if (stood[k] < 4) System.out.printf("%d hardly moves at %.1f %.1f %.1f toward %s%n", k, r.x, r.y, r.z, r.told()); } x[k] = r.x; z[k] = r.z; }
            }
        }
        System.out.println("four minutes by themselves, seconds stood: " + Arrays.toString(stood));
        for (int run = 0; run < 8; run++) {
            w.put(0f, 8f, 0f);
            if (run % 2 == 0) w.house.put(false); else { w.put(-36f, 128f, 0f); w.feet.place(); }
            w.hunt.end();
            w.hunt.begin();
            for (int i = 0; i < 60 * 9; i++) w.update(1 / 60f);
            w.tale.touch();
            w.tale.touch();
            StringBuilder told = new StringBuilder();
            float t = 0f;
            int had = 0, tosses = 0;
            float stuck = 0f, px = 0f, pz = 0f;
            for (; t < 900f && w.hunt.phase == Hunt.ON; t += 1 / 60f) {
                Runaway r = w.hunt.next();
                if (r == null) { w.update(1 / 60f); continue; }
                float gx = r.x, gz = r.z;
                double d = Math.hypot(r.x - w.x, r.z - w.z);
                if (d > 16 || Solid.open(w.x, w.y + 1f, w.z, r.x, r.y + 1f, r.z, 0.5f) < 0.95f) {
                    int[] go = path(s, s.near(w.x, w.z), s.near(r.x, r.z));
                    int g = go[Math.min(go.length - 1, 1)];
                    gx = s.at[g][0]; gz = s.at[g][2];
                }
                float to = (float) Math.IEEEremainder(Math.atan2(gx - w.x, -(gz - w.z)) - w.yaw, 2 * Math.PI);
                if (!w.down) w.press(500f, 1500f);
                w.yaw += Math.max(-0.09f, Math.min(0.09f, to));
                if (w.offer.what == Offer.MALLET && run % 4 != 3 && (int) (t * 60) % 20 == 0) { w.offer.take(); tosses++; }
                w.update(1 / 60f);
                if ((int) (t * 60) % 120 == 0) { stuck = Math.hypot(w.x - px, w.z - pz) < 1 ? stuck + 2 : 0; if (stuck >= 4) { w.jump(); w.yaw += 1f; } px = w.x; pz = w.z; }
                if (w.hunt.caught() > had) { had = w.hunt.caught(); told.append(String.format(" %.0f", t)); }
            }
            w.lift();
            int burnt = 0;
            for (int k = 0; k < 5; k++) burnt += w.hunt.all[k].burns;
            for (int i = 0; i < 60 * 9; i++) w.update(1 / 60f);
            System.out.printf("run %d: caught at%s s; tossed %d, burnt out %d; card %s%n", run, told, tosses, burnt, w.tale.card());
            w.tale.touch();
            w.tale.touch();
            for (int i = 0; i < 60 * 45; i++) w.update(1 / 60f);
            int left = 0;
            for (int k = 0; k < 5; k++) if (w.hunt.all[k].state != Runaway.AWAY) left++;
            System.out.println("  after: phase " + w.hunt.phase + ", still about " + left + ", free " + w.tale.free());
        }
    }

    private static int[] path(Streets s, int a, int b) {
        int[] was = new int[s.at.length];
        Arrays.fill(was, -1);
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<Integer>();
        q.add(b);
        was[b] = b;
        while (!q.isEmpty()) { int k = q.poll(); if (k == a) break; for (int e : s.next[k]) if (was[e] < 0) { was[e] = k; q.add(e); } }
        if (was[a] < 0) return new int[]{b};
        int[] o = new int[]{a, was[a], was[was[a]]};
        return o;
    }
}
