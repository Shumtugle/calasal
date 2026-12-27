package com.shumtugle.calasal;

import java.util.Random;

/** A rider who knows nothing: hours of chance fingers, looking for places one can fall out of the world. */
public final class Bot {
    public static void main(String[] a) {
        new Place().build();
        Random r = new Random(1);
        float maxV = 0f, minY = 9f, maxY = -9f, stuck = 0f;
        int bad = 0, wet = 0, dry = 0, turns = 0;
        for (int life = 0; life < 60; life++) {
            World w = new World();
            // one life in three begins far off, by the shore or a rock
            if (life % 3 == 1) w.put(-180f + 6f * life, -90f, r.nextFloat() * 6f);
            w.mood(life % 4);
            w.screen(1000, 2000);
            boolean was = false;
            for (int t = 0; t < 180; t++) {
                w.press(500f, 500f);
                boolean back = r.nextInt(6) == 0;
                w.move(500f + (r.nextFloat() * 2f - 1f) * 340f, back ? 860f : 500f);
                float x = w.x, z = w.z;
                for (int i = 0; i < 60; i++) {
                    w.update(1f / 60f);
                    float g = Solid.floor(w.x, w.z, w.y + 0.75f);
                    if (Float.isNaN(w.x + w.y + w.z + w.yaw + w.pitch + w.roll) || w.y < g - 0.6f || Math.abs(w.pitch) > 1.2f || Math.abs(w.roll) > 1.2f
                            || w.x < -262f || w.x > 335f || w.z < -315f || Land.ground(w.x, w.z) > -0.2f) {
                        if (bad++ % 400 == 0) System.out.printf("life %d t %d: %.1f %.1f %.1f ground %.1f pitch %.2f roll %.2f%n", life, t, w.x, w.y, w.z, g, w.pitch, w.roll);
                    }
                    maxV = Math.max(maxV, Math.abs(w.speed));
                    minY = Math.min(minY, w.y);
                    maxY = Math.max(maxY, w.y);
                    if (w.afloat > 0.5f) wet++; else dry++;
                    if (w.afloat > 0.8f && !was || w.afloat < 0.1f && was) { was = !was; turns++; }
                }
                if (Math.abs(w.x - x) + Math.abs(w.z - z) < 0.3f) stuck++;
            }
        }
        System.out.printf("3 hours: bad %d; top %.0f km/h; height %.1f..%.1f; wet %d%% dry %d%%; in and out %d times; stood still %.1f%% of the time%n",
                bad, maxV * 3.6f, minY, maxY, 100L * wet / (wet + dry), 100L * dry / (wet + dry), turns, stuck * 100f / (60 * 180));
        // what it sounds like: levels, still and at speed
        Synth s = new Synth();
        s.loud = 0.8f;
        for (int k = 0; k < 3; k++) {
            s.rev = k == 0 ? 0.15f : 0.95f;
            s.speed = k * 12f;
            s.afloat = k == 2 ? 1f : 0f;
            short[] b = new short[Synth.RATE * 6 * 2];
            s.fill(b, b.length / 2);
            double e = 0;
            int top = 0;
            for (int i = b.length / 2; i < b.length; i++) {
                e += b[i] * (double) b[i];
                top = Math.max(top, Math.abs(b[i]));
            }
            System.out.printf("sound %d: rms %.0f peak %d%n", k, Math.sqrt(e / (b.length / 2)), top);
        }
    }
}
