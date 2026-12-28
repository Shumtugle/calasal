package com.shumtugle.calasal;
/** The sign over the duty pickup touched from everywhere round it, in each of the three states in which it is offered. */
public final class Hail {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.tale.home = w.tale.rode = true; w.tale.pup.away = true; w.tale.step = Prologue.OVER; w.cars.fare.clear();
        for (int k = 0; k < 60; k++) w.update(1/60f);
        w.house.slept = true; w.hunt.begin(); for (int k = 0; k < 9000 && w.hunt.phase == Hunt.CALL; k++) { w.update(1/60f); if (k % 40 == 39) w.tale.touch(); }
        for (int mode = 0; mode < 3; mode++) {
            int ok = 0, no = 0, none = 0; float worst = 0;
            for (int i = 0; i < 160; i++) {
                double ang = i * Math.PI * 2 / 20, r = 2.2 + (i / 20) * 1.1;
                Duty d = w.cars.duty;
                w.hunt.phase = Hunt.NONE; w.tale.step = Prologue.OVER; d.aboard = false; w.tale.cam = null; w.tale.homing = true; w.tale.written = 0; w.hunt.done = true;
                w.feet.state = Foot.GROUND; w.cars.fare.clear();
                if (mode == 0) { w.hunt.phase = Hunt.ERRAND; d.fetch(); }
                if (mode == 1) { w.put(-402, 232, 0); w.feet.place(); d.state = Duty.ROUND; d.attend(); if (d.state != Duty.ATTENDS) { System.out.println("no attend " + d.state); break; } }
                if (mode == 2) { d.state = Duty.BACK; java.lang.reflect.Method m = Duty.class.getDeclaredMethod("stand"); m.setAccessible(true); m.invoke(d); }
                Cars.Car c = d.car;
                float x = c.x + (float)(Math.sin(ang) * r), z = c.z + (float)(Math.cos(ang) * r);
                w.put(x, z, (float) ang); w.feet.place();
                for (int k = 0; k < 6; k++) w.update(1/60f);
                if (w.offer.what != Offer.PICKUP || w.offer.car != c) { none++; continue; }
                float sx = w.x, sz = w.z; w.press(500, 1200); w.lift();
                if (i % 2 == 1) w.press(500, 1200); w.offer.take();
                float t = 0; for (; t < 10 && !d.aboard; t += 1/60f) w.update(1/60f);
                float dx = sx - c.x, dz = sz - c.z, q = M4.cos(c.yaw), s = M4.sin(c.yaw);
                w.lift(); if (d.aboard) { ok++; worst = Math.max(worst, t); } else { no++; float ex = w.x - c.x, ez = w.z - c.z; System.out.printf("mode %d from u %.1f v %.1f ends u %.2f v %.2f up %.2f state %d led %b phase %d duty %d%n", mode, dx*q+dz*s, dz*q-dx*s, ex*q+ez*s, ez*q-ex*s, w.y - c.y, w.feet.state, w.feet.led(), w.hunt.phase, d.state); }
            }
            System.out.printf("mode %d: aboard %d, not %d, not offered %d, longest %.1f s%n", mode, ok, no, none, worst);
        }
    }
}
