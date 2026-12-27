package com.shumtugle.calasal;

/** Does the picture's size and pace find its place, and come back? A make-believe phone that grows hot and slow with work, and cools with rest. */
public final class Even {
    public static void main(String[] a) {
        // a whole picture's ms when cold: easy going, hard going between 60 s and 200 s; and how fast it grows hot
        float[][] phones = {{9f, 9f, 0f}, {14f, 22f, 0f}, {14f, 30f, 0.012f}, {16f, 44f, 0.03f}, {30f, 60f, 0f}, {17.5f, 17.5f, 0f}};
        for (float[] p : phones) {
            Pace pace = new Pace();
            StringBuilder s = new StringBuilder();
            float t = 0f, next = 0f, warm = 0f, worst = 0f, sec = 0f, most = 0f, bad = 0f, uneven = 0f, was = 0f;
            int n = 0;
            while (t < 420f) {
                float full = t > 60f && t < 200f ? p[1] : p[0], size = Pace.SIZES[pace.down];
                // hot, its clock falls to a half
                float slow = 1f + Math.max(0f, Math.min(1f, (warm - 0.5f) * 2f)), ms = (4f + (full - 4f) * size * size) * slow, due = pace.half ? 33.33f : 16.67f;
                float dt = Math.max(due, (float) Math.ceil(ms / 8.333f - 0.02f) * 8.333f) / 1000f, busy = ms / 1000f / dt;
                warm = Math.max(0f, Math.min(1.2f, warm + (busy - 0.45f) * p[2] * dt));
                pace.hot = p[2] == 0f ? -1 : warm > 0.9f ? 3 : warm > 0.6f ? 2 : warm > 0.4f ? 1 : 0;
                pace.frame(dt);
                t += dt;
                n++;
                sec += dt;
                if (sec > 1f) { most = Math.max(most, sec / n); if (sec / n > 0.040f) bad += sec; sec = 0f; n = 0; }
                if (was > 0f && Math.abs(dt - was) > 0.004f) uneven++;
                was = dt;
                if (t >= next) { s.append(Math.round(size * 100)).append(pace.half ? "h " : " "); next += 15f; }
            }
            System.out.printf("%.0f/%.0f ms, heats %.3f: every 15 s: %s%n   under 25 frames for %.0f s of 420, the worst second %.0f fps, the pace broken %.0f times, strain at the end %.1f%n", p[0], p[1], p[2], s, bad, 1f / most, uneven, pace.strain);
        }
    }
}
