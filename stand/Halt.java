package com.shumtugle.calasal;

import java.nio.file.Files;
import java.nio.file.Paths;

/** From a run to standing, frame by frame: how much the body moves of itself; a statue shows as a run of nothing, then a jump. */
public final class Halt {
    public static void main(String[] a) throws Exception {
        Place pl = new Place();
        pl.moves = Moves.read(Files.readAllBytes(Paths.get("assets/moves.bin")));
        pl.build();
        World w = new World();
        w.screen(1096, 2560);
        w.shore = pl;
        w.tale.pup = pl.pup;
        w.brum = pl.brum;
        float dt = 1f / 60f;
        float[] runs = {3f, 0.35f, 0.8f};
        for (int k = 0; k < runs.length; k++) {
            w.stand(-200f, -8.5f, 1.5708f);
            for (int i = 0; i < 60; i++) w.update(dt);
            w.press(500, 1800);
            for (int i = 0; i < runs[k] / dt; i++) w.update(dt);
            w.lift();
            float[] was = w.brum.p.clone();
            StringBuilder s = new StringBuilder();
            float most = 0f;
            int still = 0, longest = 0;
            for (int i = 0; i < 150; i++) {
                float v = w.speed;
                w.update(dt);
                float d = 0f;
                for (int j = 0; j < was.length; j++) d = Math.max(d, Math.abs(w.brum.p[j] - was[j]));
                was = w.brum.p.clone();
                if (i > 2) most = Math.max(most, d);
                // after it stands: nothing at all moving is a statue, for the breath alone moves more
                still = d < 0.00012f ? still + 1 : 0;
                longest = Math.max(longest, still);
                if (i % 3 == 0 && i < 120) s.append(String.format(" %.1f:%.0f", v, d * 1000f));
            }
            System.out.printf("ran %.2f s; speed:mm a frame%s%n  most %.0f mm in a frame, longest quite still %.2f s%n", runs[k], s, most * 1000f, longest * dt);
        }
        // an hour of chance: the greatest jump of the pose from one frame to the next, and out of what into what
        java.util.Random r = new java.util.Random(3);
        float[] top = new float[25], was = null;
        int from = 0;
        for (int i = 0; i < 60 * 3600; i++) {
            if (i % (60 * 60) == 0) {
                w.stand(r.nextFloat() * 280f - 210f, -9f, r.nextFloat() * 6f);
                was = null;
            }
            if (i % 40 == 0) {
                int c = r.nextInt(8);
                if (c < 2) w.lift(); else if (!w.down) w.press(500, 500); else w.move(500 + (r.nextFloat() - 0.5f) * 500, 500);
            }
            if (r.nextInt(150) == 0) w.jump();
            if (r.nextInt(400) == 0) w.feet.slide();
            w.update(dt);
            float d = 0f;
            if (was != null) for (int j = 0; j < was.length; j++) d = Math.max(d, Math.abs(w.brum.p[j] - was[j]));
            if (d > 0.25f && System.getProperty("trace") != null) System.out.printf("%.0f mm, state %d, since %.2f, speed %.1f%n", d * 1000f, w.feet.state, w.feet.since, w.speed);
            was = w.brum.p.clone();
            top[from * 5 + w.feet.state] = Math.max(top[from * 5 + w.feet.state], d);
            from = w.feet.state;
        }
        String[] n = {"ground", "air", "water", "ladder"};
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) if (top[i * 5 + j] > 0f) System.out.printf("%s to %s: at most %.0f mm; ", n[i], n[j], top[i * 5 + j] * 1000f);
        System.out.println();
    }
}
