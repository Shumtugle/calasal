package com.shumtugle.calasal;

/** What the floating signs do: up in every lift from the street and down again; along with the pickups, and off them. */
public final class Fares {
    private static World world(Place p) {
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w;
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.mood(World.DAY);
        w.tale.home = w.tale.rode = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        w.cars.fare.clear();
        return w;
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = world(p);
        int lifts = 0, up = 0, down = 0;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            if (!h.lift) continue;
            lifts++;
            w.put(h.lot.wx(h.cx + 3.5f, -4.5f), h.lot.wz(h.cx + 3.5f, -4.5f), h.lot.yaw + 1f);
            w.feet.place();
            for (int k = 0; k < 20; k++) w.update(1 / 60f);
            if (w.offer.what != Offer.LIFT) { System.out.println("lift " + i + ": not offered, " + w.offer.what); continue; }
            w.offer.take();
            for (int k = 0; k < 60 * 25 && !(w.feet.state == Foot.GROUND && w.y > h.lot.floor + h.level - 1.5f); k++) w.update(1 / 60f);
            if (w.y < h.lot.floor + h.level - 1.5f) { System.out.printf("lift %d: not up, at %.1f %.1f %.1f state %d%n", i, w.x, w.y, w.z, w.feet.state); continue; }
            up++;
            for (int k = 0; k < 90; k++) w.update(1 / 60f);
            if (w.offer.what != Offer.LIFT) { System.out.println("lift " + i + ": not offered on the roof, " + w.offer.what); continue; }
            w.offer.take();
            for (int k = 0; k < 60 * 25 && !(w.feet.state == Foot.GROUND && w.y < h.lot.floor + 1f); k++) w.update(1 / 60f);
            if (w.y < h.lot.floor + 1f) down++;
        }
        System.out.println("lifts by their signs: up " + up + ", down " + down + " of " + lifts);
        int tried = 0, on = 0, off = 0;
        float most = 0f, long1 = 0f;
        for (int run = 0; run < 24; run++) {
            // before a pickup, somewhere on its way
            for (int k = 0; k < 400; k++) w.update(1 / 30f);
            Cars.Car c = null;
            for (int i = 0, n = 0; i < Cars.MANY; i++) if (w.cars.all[i].kind == Carriage.PICKUP && !w.cars.shut(w.cars.all[i]) && n++ >= run % 3) { c = w.cars.all[i]; break; }
            if (c == null) continue;
            float s = M4.sin(c.yaw), q = M4.cos(c.yaw);
            w.put(c.x + s * 9f + q * 4.6f, c.z - q * 9f + s * 4.6f, c.yaw + run);
            w.feet.place();
            w.update(1 / 60f);
            if (w.offer.what != Offer.PICKUP) { System.out.printf("run %d: at %.0f %.0f offered %d%n", run, c.x, c.z, w.offer.what); continue; }
            // the one on duty takes one home, and that is another tale
            if (w.cars.fare.offered() == null || w.cars.fare.offered().duty) { System.out.println("run " + run + ": the duty one is nearer"); continue; }
            tried++;
            w.offer.take();
            float t = 0f;
            for (; t < 14f && !(w.cars.fare.on() && w.cars.fare.mayLeave()) ; t += 1 / 60f) w.update(1 / 60f);
            if (!w.cars.fare.on()) { System.out.printf("run %d: not taken up; at %.1f %.1f, the car %.1f %.1f v %.1f%n", run, w.x, w.z, c.x, c.z, c.v); continue; }
            on++;
            most = Math.max(most, t);
            float x = w.x, z = w.z, far = 0f;
            int ride = run % 4 == 3 ? 60 * 130 : 60 * 12;
            for (int k = 0; k < ride; k++) { w.update(1 / 60f); far += Math.hypot(w.x - x, w.z - z); x = w.x; z = w.z; if (!w.cars.fare.on()) { System.out.println("run " + run + ": fell off"); break; } }
            long1 = Math.max(long1, far);
            for (int k = 0; k < 60 * 60 && !w.cars.fare.mayLeave(); k++) w.update(1 / 60f);
            w.cars.fare.off();
            for (int k = 0; k < 120; k++) w.update(1 / 60f);
            boolean good = !w.cars.fare.on() && w.feet.state == Foot.GROUND && !Solid.inside(w.x, w.z, w.y + 0.5f, w.y + 2f);
            if (good) off++; else System.out.printf("run %d: off at %.1f %.1f %.1f state %d%n", run, w.x, w.y, w.z, w.feet.state);
        }
        System.out.printf("pickups by their signs: up %d, down %d of %d; no longer than %.1f s to get on; the longest ride %.0f m%n", on, off, tried, most, long1);
    }
}
