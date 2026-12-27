package com.shumtugle.calasal;

/** The traffic watched: whether it keeps to the asphalt, to itself, stops before a brum, goes round it, carries it. */
public final class Drive {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p;
        w.brum = p.brum;
        w.cars = p.cars;
        w.cars.w = w;
        w.screen(1200, 2600);
        float dt = 1f / 60f;
        for (int k = 0; k < w.cars.rings.length; k++) {
            Cars.Ring r = w.cars.rings[k];
            float worst = -9f, at = 0f, slow = 99f, step = 0f;
            for (int i = 0; i < r.n; i++) {
                float d = r.z[i] > 4f ? Ways.road(r.x[i], r.z[i]) : Math.abs(r.z[i]) - Land.ROAD;
                if (d > worst) { worst = d; at = i; }
                slow = Math.min(slow, r.fast[i]);
                step = Math.max(step, Math.abs(r.y[(i + 1) % r.n] - r.y[i]));
            }
            System.out.printf("ring %d: %d m, nearest to a kerb %.2f at %.0f %.0f; slowest bend %.1f m/s; steepest %.2f%n", k, r.n, worst, r.x[(int) at], r.z[(int) at], slow, step);
        }
        // left alone for ten minutes
        w.stand(20f, -14f, 0f);
        float close = 99f, far = 0f;
        for (int i = 0; i < 36000; i++) {
            w.cars.update(dt);
            for (int c = 0; c < w.cars.all.length; c++) for (int d = c + 1; d < w.cars.all.length; d++) close = Math.min(close, (float) Math.hypot(w.cars.all[c].x - w.cars.all[d].x, w.cars.all[c].z - w.cars.all[d].z));
            far += w.cars.all[0].v * dt;
        }
        System.out.printf("ten minutes: a car goes %.0f m, two never nearer than %.1f m, horns %d%n", far, close, w.cars.horns);
        // in the way, on each street
        float[][] at = {{-10.5f, 60f}, {-90f, 157.3f}, {-300f, 163.8f}, {-120f, 2.6f}, {-257f, 156f}, {0f, 400f}, {60f, 337f}};
        for (float[] s : at) {
            w.stand(20f, -14f, 0f);
            for (int i = 0; i < 60 * 100; i++) w.cars.update(dt);
            w.stand(s[0], s[1], 0f);
            w.y = Solid.floor(w.x, w.z, 60f);
            w.feet.place();
            int horns = w.cars.horns;
            float least = 99f, stopped = -1f, passed = -1f;
            Cars.Car first = null;
            for (int i = 0; i < 60 * 90 && passed < 0f; i++) {
                w.update(dt);
                for (Cars.Car c : w.cars.all) {
                    float d = (float) Math.hypot(c.x - w.x, c.z - w.z);
                    least = Math.min(least, d);
                    if (first == null && c.v < 0.05f && d < 9f) { first = c; stopped = i * dt; }
                }
                if (first != null && Math.hypot(first.x - w.x, first.z - w.z) > 14f) passed = i * dt;
            }
            System.out.printf("in the way at %.0f %.0f: stopped after %.1f s, gone round by %.1f s, nearest %.1f m, horns %d; pushed to %.1f %.1f%n", s[0], s[1], stopped, passed, least, w.cars.horns - horns, w.x, w.z);
        }
        // onto a roof, and along
        Cars.Car c = w.cars.all[2];
        w.stand(c.x, c.z, 0f);
        w.x = c.x;
        w.z = c.z;
        w.y = c.y + Carriage.DIMS[c.kind][3] + 0.6f;
        w.feet.place();
        w.y = c.y + Carriage.DIMS[c.kind][3];
        float x = w.x, z = w.z;
        int on = 0;
        for (int i = 0; i < 60 * 20; i++) { w.update(dt); if (w.cars.riding == c) on++; }
        System.out.printf("on a roof: %.1f s of 20, %.0f m along, %.2f over the road%n", on * dt, Math.hypot(w.x - x, w.z - z), w.y - c.y);
        // ridden as long as it goes, on either ring: never past a barrier
        for (int k = 0; k < 18; k += 5) {
            c = w.cars.all[k];
            if (Ways.open(c.x, c.z) < 3f || c.x < -224f && c.z < 47f) continue;
            w.stand(c.x, c.z, 0f);
            w.y = c.y + Carriage.DIMS[c.kind][3];
            w.feet.place();
            w.x = c.x; w.z = c.z; w.y = c.y + Carriage.DIMS[c.kind][3];
            float edge = 99f, most = 0f;
            on = 0;
            for (int i = 0; i < 60 * 150; i++) { w.update(dt); if (w.cars.riding == c) on++; if (w.z > 47f) edge = Math.min(edge, Ways.open(w.x, w.z)); }
            System.out.printf("ridden %.0f of 150 s, to %.0f %.0f, edge no nearer than %.1f, car %.1f m/s, foot %d%n", on * dt, w.x, w.z, edge, c.v, w.feet.state);
        }
        long q = System.nanoTime();
        for (int i = 0; i < 6000; i++) w.cars.update(dt);
        System.out.printf("%.3f ms a frame; body %d, far %d, wheel %d triangles%n", (System.nanoTime() - q) / 6e9, p.car[0].count / 3, p.carFar[0].count / 3, p.wheel[0].count / 3);
    }
}
