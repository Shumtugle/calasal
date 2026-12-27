package com.shumtugle.calasal;

/** Does the picture's size find its place, and come back? A make-believe phone: so many ms for a whole picture, and a hard stretch on the way. */
public final class Pace {
    public static void main(String[] a) {
        float[][] phones = {{10f, 10f}, {22f, 22f}, {34f, 34f}, {15f, 30f}};
        for (float[] p : phones) {
            Render r = new Render(new World(), new Place(), null);
            StringBuilder s = new StringBuilder();
            float t = 0f, next = 0f;
            int late = 0, all = 0;
            while (t < 180f) {
                float full = t > 40f && t < 80f ? p[1] : p[0], size = r.asked();
                float ms = 5f + (full - 5f) * size * size, dt = (float) Math.ceil(ms / 16.667f - 0.02f) / 60f;
                r.pace(dt);
                t += dt;
                all++;
                if (dt > 0.02f) late++;
                if (t >= next) { s.append(Math.round(size * 100)).append(' '); next += 10f; }
            }
            System.out.printf("%.0f/%.0f ms: size every 10 s: %s; late frames %.1f%%%n", p[0], p[1], s, 100f * late / all);
        }
    }
}
