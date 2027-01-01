package com.shumtugle.calasal;

/** Out along the road round the cape, about in the round place, back, up to the house; then on foot, all over the cape, for whatever one falls through or is held by. */
public final class Round {
    static World w;
    static final float[] at = new float[4], s = new float[1];

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w;
        w.crowd.w = w;
        w.folder.bring(p.runners);
        w.glass.bring(p.runners);
        w.tale.pup = p.pup;
        w.screen(1096, 2560);
        w.landing();
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = w.glass.done = w.recital.done = w.rink.been = true;
        w.tale.pup.away = true;
        w.tale.step = Prologue.OVER;
        Truck k = w.cars.truck;
        k.put(-120f, -2.6f, -1.5708f);
        k.enter();
        float end = Ways.length(Ways.CAPE);
        System.out.printf("the road is %.0f m%n", end);
        goes(-1, -120f, -290f, 1f, 0.8f);
        goes(Ways.CAPE, 0f, end - 14f, 1f, 1f);
        System.out.printf("at %.0f %.0f, thuds %d%n", k.car.x, k.car.z, k.thuds);
        // about in the round place: a circle of its own, against the clock as seen from above
        float t = 0f, start = (float) Math.atan2(k.car.z - Cape.END_Z, k.car.x - Cape.END_X);
        for (float g = 0f; g < 5.6f && t < 60f; t += 1 / 60f) {
            float q = (float) Math.atan2(k.car.z - Cape.END_Z, k.car.x - Cape.END_X), way = 1f;
            g = Math.max(g, Math.abs(turned(q, start)));
            start = q;
            float n = q + way * 0.75f, x = Cape.END_X + 9.6f * M4.cos(n), z = Cape.END_Z + 9.6f * M4.sin(n);
            to(x, z, 0.32f);
            step();
        }
        System.out.printf("round in %.0f s, thuds %d%n", t, k.thuds);
        goes(Ways.CAPE, end - 12f, 6f, -1f, 1f);
        goes(Ways.DOWN, Ways.length(Ways.DOWN) - 8f, 10f, -1f, 0.6f);
        System.out.printf("at %.0f %.0f, thuds %d%n", k.car.x, k.car.z, k.thuds);
        k.off();
        run(2f);
        foot();
    }

    static float all, last;

    static float turned(float q, float was) { all += Math.IEEEremainder(q - was, 2 * Math.PI); return all; }

    static void to(float x, float z, float gas) {
        Truck k = w.cars.truck;
        if (!w.down) w.press(w.wide * 0.5f, w.tall * 0.7f);
        float want = (float) Math.IEEEremainder(Math.atan2(x - k.car.x, -(z - k.car.z)) - k.car.yaw, 2 * Math.PI), u = Math.max(-1f, Math.min(1f, want * 1.7f));
        w.move(k.midX() + u * k.hand(), k.midY() - gas * k.hand());
    }

    /** Along a line, on its right half, the thumb as good as one's own. */
    static void goes(int line, float from, float till, float way, float gas) {
        Truck k = w.cars.truck;
        float t = 0f, top = 0f, sum = 0f, aside = 0f, now = from;
        int th = k.thuds;
        for (; t < 240f; t += 1 / 60f) {
            if (line < 0) { now = k.car.x; at[0] = k.car.x - 14f; at[1] = -2.7f; if (now < till) break; }
            else {
                Ways.from(line, k.car.x, k.car.z, s);
                now = s[0];
                if ((now - till) * way > 0f) break;
                float ahead = 7f + 0.55f * k.v, half = Math.min(2.5f, Ways.HALF[line] * 0.45f);
                Ways.at(line, Math.max(0f, Math.min(Ways.length(line), now + way * ahead)), at);
                at[0] -= way * half * at[3];
                at[1] += way * half * at[2];
                aside = Math.max(aside, Ways.from(line, k.car.x, k.car.z, null));
            }
            to(at[0], at[1], gas);
            step();
            top = Math.max(top, k.v);
            sum += k.v / 60f;
            if (Boolean.getBoolean("tell") && (int) (t * 60) % 90 == 0) System.out.printf("  %.0f: %.0f %.0f y %.1f, %.0f km/h%n", t, k.car.x, k.car.z, k.car.y, k.v * 3.6f);
        }
        System.out.printf("line %d: %.0f m in %.0f s, fastest %.0f km/h, farthest aside %.1f, thuds %d%n", line, sum, t, top * 3.6f, aside, k.thuds - th);
    }

    static void foot() {
        java.util.Random r = new java.util.Random(4);
        w.release();
        int held = 0, fell = 0, runs = 0, wet = 0;
        for (int n = 0; n < 260; n++) {
            float x = -320f - 460f * r.nextFloat(), z = -300f + 470f * r.nextFloat();
            if (!Land.cape(x, z) || Cape.open(x, z) < 1f || Cape.y(x, z) < 0.3f || Solid.inside(x, z, Cape.y(x, z) + 0.3f, Cape.y(x, z) + 1.9f)) continue;
            runs++;
            float yaw = 6.283f * r.nextFloat();
            w.put(x, z, yaw);
            w.feet.place();
            run(0.3f);
            w.press(w.wide * 0.5f, w.tall * 0.7f);
            w.move(w.wide * 0.5f, w.tall * 0.45f);
            float gone = 0f;
            boolean under = false;
            for (int i = 0; i < 60 * 9; i++) {
                float px = w.x, pz = w.z;
                step();
                gone += Math.hypot(w.x - px, w.z - pz);
                if (w.y < Land.drive(w.x, w.z) - 0.8f && w.water(w.x, w.z) < w.y) under = true;
            }
            w.release();
            run(0.3f);
            if (under) { fell++; System.out.printf("  under the ground: from %.0f %.0f, now %.0f %.1f %.0f, ground %.1f%n", x, z, w.x, w.y, w.z, Land.drive(w.x, w.z)); }
            if (Land.drive(w.x, w.z) < -0.3f) wet++;
            if (gone < 12f) { held++; if (held < 12) System.out.printf("  held: from %.0f %.0f yaw %.1f, went %.1f, open %.1f%n", x, z, yaw, gone, Ways.open(w.x, w.z)); }
        }
        System.out.printf("on foot: %d runs, fell through %d, held %d, into the sea %d%n", runs, fell, held, wet);
    }

    static void run(float t) { for (float q = 0f; q < t; q += 1 / 60f) step(); }

    static void step() { w.update(1 / 60f); }
}
