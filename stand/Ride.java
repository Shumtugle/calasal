package com.shumtugle.calasal;

/** The way home on the duty pickup: from the puppy's card to the last house, watched, skipped, walked; whether the traffic lets it by; that it comes back. */
public final class Ride {
    private static Place p;

    private static World world() {
        World w = new World();
        w.shore = p;
        w.brum = p.brum;
        w.folk = p.folk;
        w.crowd = p.crowd;
        w.crowd.w = w;
        w.cars = p.cars;
        w.cars.w = w;
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.hunt.bring(p.runners, p.streets);
        w.mood(World.STORM);
        w.foot = true;
        return w;
    }

    private static float far(float ax, float az, float bx, float bz) { return (float) Math.hypot(ax - bx, az - bz); }

    public static void main(String[] a) throws Exception {
        p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        float dt = 1f / 60f;
        for (int run = 0; run < 12; run++) {
            World w = world();
            Duty d = w.cars.duty;
            if (run == 0) w.update(dt);
            for (int i = 0; i < 60 * run * 9; i++) w.cars.update(dt);
            d.stand();
            d.aboard = false;
            d.car.s = d.car.v = 0f;
            Quarter.before(5.6f, -0.5f, new float[2]);
            float[] o = new float[2];
            Quarter.before(6.5f, 1.5f, o);
            w.put(o[0], o[1], 0f);
            w.tale.home = true;
            w.tale.pup.away = true;
            w.tale.step = Prologue.GIVEN;
            w.tale.t = 1f;
            w.tale.written = 1f;
            float t = 0f, near = 99f, stood = 0f, card = -1f, on = -1f, there = -1f;
            boolean jammed = false;
            String way = "GIVEN";
            for (int i = 0; i < 60 * 150 && there < 0f; i++) {
                int was = w.tale.step;
                if (was == Prologue.GIVEN && i == 30 || was == Prologue.CALLED && i % 90 == 0) w.press(400, 900);
                if (was == Prologue.CALLED && w.tale.card() != null && card < 0f) card = t;
                if (was == Prologue.OVER && !w.tale.rode) {
                    w.yaw = (float) Math.atan2(d.car.x - w.x, -(d.car.z - w.z));
                    if (!w.down) w.press(500, 500);
                    if (run % 3 == 1 && i % 50 == 0) w.jump();
                }
                if (was == Prologue.RIDE && run % 4 == 3 && t > on + 8f) w.press(400, 900);
                if (was == Prologue.HOME && w.tale.card() != null && i % 70 == 0) w.press(400, 900);
                w.update(dt);
                t += dt;
                if (w.tale.step != was) way += "," + w.tale.step;
                if (w.tale.step == Prologue.RIDE) {
                    if (on < 0f) on = t;
                    if (d.car.v < 0.1f && t > on + 1f) stood += dt;
                    for (int k = 0; k < Cars.MANY; k++) near = Math.min(near, far(w.cars.all[k].x, w.cars.all[k].z, d.car.x, d.car.z));
                    if (Float.isNaN(w.eyeX + w.eyeY + w.eyeYaw)) System.out.println("no eye");
                }
                if (w.tale.step == Prologue.OVER && w.tale.rode) there = t;
            }
            boolean in = Solid.inside(w.x, w.z, w.y + 0.45f, w.y + 2.2f);
            System.out.printf("%d: %s; card %.0f s, aboard %.1f, home %.0f; stood %.1f s, others %.1f m; mood %d; %.0f m from the house%s, foot %d%n", run, way, card, on, there, stood, near, w.mood, far(w.x, w.z, Loft.base.mx, Loft.base.mz), in ? " IN A WALL" : "", w.feet.state);
            // on, by the signs: in, up, in at the door, till the town calls
            float[] g = new float[3];
            String saw = "";
            float home = t, top = -99f;
            for (int i = 0; i < 60 * 90 && w.hunt.phase == Hunt.NONE; i++) {
                int q = w.offer.what;
                if (w.tale.free() && !w.feet.led() && (q == Offer.LIFT || q == Offer.HOUSE) && i % 40 == 0) { saw += q == Offer.LIFT ? "L" : "H"; w.release(); w.offer.take(); }
                else if (w.tale.free() && !w.feet.led() && w.tale.goal(g) >= 0 && q != Offer.LIFT && q != Offer.HOUSE) { w.yaw = (float) Math.atan2(g[0] - w.x, -(g[2] - w.z)); if (!w.down) w.press(500, 500); }
                w.update(dt);
                w.offer.update();
                top = Math.max(top, w.y);
                t += dt;
            }
            System.out.printf("   in after %.0f s, by %s, room %d, y %.1f of %.1f, call %d%n", t - home, saw, Loft.at(w.x, w.y, w.z), w.y, Loft.lot.floor, w.hunt.phase);
            t = 0f;
            w.release();
            while (d.state != Duty.STANDS && t < 200f) { w.update(dt); t += dt; }
            if (d.state != Duty.STANDS) System.out.printf("   not back: state %d at %.0f of %d, waited %.1f%n", d.state, d.car.s, d.car.ring.n, d.waited);
        }
        World w = world();
        w.tale.home = true;
        w.tale.step = Prologue.OVER;
        w.put(38f, 435f, 0f);
        for (int i = 0; i < 600; i++) { w.yaw = (float) Math.atan2(Loft.base.mx - w.x, -(Loft.base.mz - w.z)); if (!w.down) w.press(500, 500); w.update(dt); }
        System.out.println("walked there: " + w.tale.rode);
    }
}
