package com.shumtugle.calasal;

/**
 * Watches for where the going is hard: keeps the worst seconds of the walk, each somewhere else, with
 * what the picture was then, for the trial to tell under its table.
 */
final class Probe {
    private static final int MOST = 8;
    private static final String[] HOURS = {"evening", "day", "storm", "night"};
    private final float[] took = new float[MOST], x = new float[MOST], z = new float[MOST];
    private final String[] what = new String[MOST];
    private int n, frames;
    private float span, all, slow;

    void frame(float dt, World w, Pace pace, int percent) {
        if (dt > 0.6f || w.room.open || w.tale.filmed()) { span = 0f; frames = 0; return; }
        span += dt;
        frames++;
        if (span < 1f) return;
        float each = span / frames;
        all += span;
        if (each > 1f / 25f) slow += span;
        span = 0f;
        frames = 0;
        if (each < 1f / 45f || pace.half && each < 1f / 27f) return;
        // one for a neighbourhood: the worse of two
        int at = -1;
        for (int i = 0; i < n; i++) if (Math.abs(x[i] - w.x) + Math.abs(z[i] - w.z) < 45f) at = i;
        if (at < 0) {
            if (n < MOST) at = n++;
            else for (int i = 0; i < n; i++) if (took[i] < each && (at < 0 || took[i] < took[at])) at = i;
            if (at < 0) return;
        } else if (took[at] >= each) return;
        took[at] = each;
        x[at] = w.x;
        z[at] = w.z;
        what[at] = String.format(java.util.Locale.ROOT, "%2d fps  %3d%%  X %d Z %d  %s, %s%s, heat %s\n", Math.round(1f / each), percent, Math.round(-w.x), Math.round(w.z), HOURS[w.mood], w.foot ? w.feet.state == Foot.SWIM ? "swims" : "on foot" : "rides", pace.half ? ", at 30" : "", pace.hot < 0 ? "?" : "" + pace.hot);
    }

    String told() {
        StringBuilder s = new StringBuilder(String.format(java.util.Locale.ROOT, "walked %.0f min, under 25 fps %.0f s\n", all / 60f, slow));
        for (int i = 0; i < n; i++) {
            int worst = i;
            for (int k = i + 1; k < n; k++) if (took[k] > took[worst]) worst = k;
            float t = took[i]; took[i] = took[worst]; took[worst] = t;
            t = x[i]; x[i] = x[worst]; x[worst] = t;
            t = z[i]; z[i] = z[worst]; z[worst] = t;
            String q = what[i]; what[i] = what[worst]; what[worst] = q;
            s.append(what[i]);
        }
        return s.toString();
    }
}
