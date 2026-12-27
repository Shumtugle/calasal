package com.shumtugle.calasal;

/** Those in the streets watched for a quarter of an hour in each weather: whether everyone gets where they go, and on what they stand. */
public final class Folks {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p;
        w.brum = p.brum;
        w.folk = p.folk;
        w.crowd = p.crowd;
        w.crowd.w = w;
        w.screen(1200, 2600);
        float dt = 1f / 30f;
        for (int mood = 0; mood < World.MOODS; mood++) {
            w.mood(mood);
            int n = w.crowd.all.size(), came = 0, high = 0, stuck = 0, seen = 0;
            float[] still = new float[n], x = new float[n], z = new float[n];
            boolean[] gone = new boolean[n];
            long t = 0;
            float[][] at = {{-47f, 9f}, {-110f, 9f}, {-10f, 60f}, {-30f, 110f}, {-80f, 82f}};
            for (int s = 0; s < 900 * 30; s++) {
                if (s % (180 * 30) == 0) w.stand(at[s / (180 * 30) % 5][0], at[s / (180 * 30) % 5][1], 3.14f);
                w.foot = true;
                long q = System.nanoTime();
                w.crowd.update(dt);
                t += System.nanoTime() - q;
                w.time += dt;
                w.eyeX = w.x;
                w.eyeZ = w.z - 5f;
                w.eyeYaw = 3.14f;
                for (int i = 0; i < n; i++) {
                    Crowd.One o = w.crowd.all.get(i);
                    if (!o.f.gone) seen++;
                    if (o.kind == 0) continue;
                    if (o.f.gone && !gone[i]) came++;
                    gone[i] = o.f.gone;
                    float dx = o.f.x - x[i], dz = o.f.z - z[i];
                    still[i] = o.f.gone || dx * dx + dz * dz > 0.25f ? 0f : still[i] + dt;
                    if (still[i] == 0f) { x[i] = o.f.x; z[i] = o.f.z; }
                    if (still[i] > 5f) { if (stuck++ == 0) System.out.printf("  %d stands at %.1f %.1f %.1f%n", i, o.f.x, o.f.y, o.f.z); still[i] = 0f; }
                    if (!o.f.gone && o.f.y - Solid.floor(o.f.x, o.f.z, o.f.y + 0.6f) > 0.5f && !Solid.inside(o.f.x, o.f.z, o.f.y + 0.4f, o.f.y + 1.5f)) high++;
                }
            }
            System.out.printf("mood %d: about %.1f, came home %d times, stood still %d, over the ground %d; %.3f ms a frame%n", mood, seen / (900f * 30f), came, stuck, high, t / 1e6 / (900 * 30));
        }
    }
}
