package com.shumtugle.calasal;
/** A night at home: on the sofa, an hour goes by, the dream (its looks answered with a plain wall), the bell; and how it sounds. */
public final class Night {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        World w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.crowd.w = w; w.cars = p.cars; w.cars.w = w; w.tale.pup = p.pup;
        w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners); w.screen(1096, 2560); w.landing();
        w.tale.step = Prologue.OVER; w.tale.rode = w.tale.home = w.house.slept = w.hunt.done = w.folder.done = w.glass.done = w.recital.done = true; w.tale.pup.away = true;
        for (int night = 0; night < 3; night++) {
            w.mood(World.NIGHT); w.house.put(true);
            int n = 0;
            while (n++ < 600 && w.offer.what != Offer.HOUR) w.update(1f / 60f);
            System.out.println("night " + night + ": sign " + w.offer.what + " after " + n / 60f);
            w.offer.take();
            for (n = 0; n < 200 && !w.dream.on; n++) w.update(1f / 60f);
            System.out.println("  dream " + w.dream.on + ", which " + w.dream.which + ", free " + w.tale.free() + ", mood " + w.mood);
            java.nio.FloatBuffer b = java.nio.ByteBuffer.allocateDirect(Dream.SIDE * Dream.SIDE * 16).asFloatBuffer();
            float[] one = new float[16]; one[0] = one[5] = one[10] = one[15] = 1f;
            while (w.dream.looks()) { w.update(1f / 60f); w.dream.put(b, one, new float[3]); }
            Synth s = new Synth(); short[] out = new short[735 * 2]; int bells = w.tale.bells; double[] loud = new double[30]; int f = 0;
            boolean touched = false;
            while (w.dream.on && f < 3000) {
                w.update(1f / 60f);
                s.loud = 0.8f; s.inside = 0.3f; s.dream = 1f; s.ticks = w.dream.tick; s.roar = w.dream.roar; s.fill(out, 735);
                double e = 0; for (short q : out) e += q * (double) q; loud[Math.min(29, f / 60)] += e / out.length / 60; f++;
                if (night == 2 && w.dream.t > 3f && !touched) { touched = true; w.tale.touch(); }
            }
            StringBuilder l = new StringBuilder(); for (int i = 0; i < f / 60; i++) l.append(Math.round(Math.sqrt(loud[i]))).append(' ');
            System.out.println("  awake after " + f / 60f + " s, sound " + l);
            for (n = 0; n < 420; n++) w.update(1f / 60f);
            System.out.println("  bells " + (w.tale.bells - bells) + ", mood " + w.mood + ", sits " + w.house.sits + ", free " + w.tale.free() + ", cam " + (w.tale.cam != null) + ", rain " + w.rain + ", next " + w.dream.which);
        }
    }
}
