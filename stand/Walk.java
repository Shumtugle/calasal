package com.shumtugle.calasal;

import java.util.Random;

/** A hundred yards, from each on foot to the workshop, the town hall or home: only the way shown and a run, no leaps. */
public final class Walk {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        long t = System.nanoTime(); Paths q = new Paths(); System.out.println("built " + (System.nanoTime() - t) / 1000000 + " ms");
        int[] n = q.count(-114f, 166f); System.out.println("places " + n[0] + ", reached from the clinic " + n[1]);
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners);
        w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = w.glass.done = w.recital.done = true; w.tale.pup.away = true; w.tale.step = Prologue.OVER; w.house.put(false);
        // set down in a hundred yards; led to the workshop, the town hall, home; no leaps
        float[][] to = {{Quarter.workshop.wx(17f, -4f), Quarter.workshop.wz(17f, -4f)}, {Quarter.hall.wx(14f, -6f), Quarter.hall.wz(14f, -6f)}, {Loft.base.mx + 6f, Loft.base.mz}};
        Random r = new Random(3); int there = 0, lost = 0; float[] o = new float[3]; double all = 0;
        for (int i = 0; i < 100; i++) {
            float x, z;
            do { x = -430f + 580f * r.nextFloat(); z = 50f + 430f * r.nextFloat(); } while (Ways.open(x, z) < 2f || Solid.roofAt(x, z, 200f) >= 0 || Ways.river(x, z) < 10f);
            w.put(x, z, 0f); w.feet.place(); w.tale.askedAt = -9f;
            float[] g = to[i % 3]; int f = 0;
            for (; f < 60 * 150; f++) {
                if (i == 0 && f % 600 == 0) System.out.printf("  %.1f %.1f -> %.1f %.1f (%.0f)%n", w.x, w.z, o[0], o[2], w.tale.further);
                if ((w.x - g[0]) * (w.x - g[0]) + (w.z - g[1]) * (w.z - g[1]) < 49f) break;
                w.tale.streets(g[0], 0f, g[1], o);
                if (!w.down) w.press(500f, 1500f);
                float turn = (float) Math.IEEEremainder(Math.atan2(o[0] - w.x, -(o[2] - w.z)) - w.yaw, 2 * Math.PI);
                w.yaw += Math.max(-0.1f, Math.min(0.1f, turn));
                w.update(1 / 60f);
            }
            w.release();
            if (f < 60 * 150) { there++; all += f / 60.0; } else { lost++; if (lost < 9) System.out.printf("lost: from %.0f %.0f to %d, stands at %.0f %.0f, led to %.0f %.0f%n", x, z, i % 3, w.x, w.z, o[0], o[2]); }
        }
        System.out.printf("there %d, lost %d, %.0f s each%n", there, lost, all / Math.max(1, there));
    }
}
