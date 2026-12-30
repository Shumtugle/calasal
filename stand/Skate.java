package com.shumtugle.calasal;

/**
 * A robot on the ice: in at the doors, to the sign, through the gate; then it plays by itself, as
 * a hand would that is quick and one that is slow; off by the gate, on foot and with the finger.
 * It says how many goals there were, whether the puck ever left the ice, how loud it was.
 */
public final class Skate {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        for (int hand = 0; hand < 3; hand++) {
            World w = new World();
            w.shore = p;
            w.brum = p.brum;
            w.folk = p.folk;
            w.crowd = p.crowd;
            w.crowd.w = w;
            w.cars = p.cars;
            w.cars.w = w;
            w.tale.pup = p.pup;
            w.hunt.bring(p.runners, p.streets);
            w.folder.bring(p.runners);
            w.screen(1096, 2560);
            w.landing();
            w.mood(World.DAY);
            w.tale.step = Prologue.OVER;
            w.tale.rode = true;
            Rink r = w.rink;
            r.lens(1096, 2560, 1.098f);
            // from the street in, by the finger
            w.put(Arena.lot.wx(11f, -9f), Arena.lot.wz(11f, -9f), Arena.lot.yaw + 3.14159f);
            w.feet.place();
            w.press(500f, 1800f);
            int n = 0;
            while (n++ < 600 && !(w.offer.what == Offer.PUCK)) w.update(1f / 60f);
            System.out.printf("hand %d: the sign after %.1f s, at v %.1f, offer %d%n", hand, n / 60f, Arena.inZ(w.x, w.z), w.offer.what);
            w.lift();
            // from beside the ice too
            if (hand == 1) { w.put(Arena.lot.wx(5.6f, 16f), Arena.lot.wz(5.6f, 16f), 0f); w.y = Arena.lot.floor; w.feet.place(); for (int i = 0; i < 20; i++) w.update(1f / 60f); System.out.println("  beside the ice, offer " + w.offer.what); }
            if (hand == 2) { w.put(Arena.lot.wx(17f, 25.5f), Arena.lot.wz(17f, 25.5f), 0f); w.y = Arena.lot.floor; w.feet.place(); for (int i = 0; i < 20; i++) w.update(1f / 60f); System.out.println("  behind the ice, offer " + w.offer.what); }
            if (w.offer.what == Offer.PUCK) w.offer.take();
            for (n = 0; n < 900 && !r.on; n++) w.update(1f / 60f);
            System.out.printf("  on the ice after %.1f s: %b at %.2f %.2f%n", n / 60f, r.on, r.mx, r.mz);
            float swift = hand == 0 ? 3.2f : hand == 1 ? 1.4f : 6f, tx = r.mx, tz = r.mz, worst = 0f, most = 0f;
            java.util.Random rnd = new java.util.Random(5 + hand);
            Synth s = new Synth();
            short[] out = new short[735 * 2];
            java.io.ByteArrayOutputStream wav = new java.io.ByteArrayOutputStream();
            double sum = 0;
            int peak = 0, frames = 60 * 90, first = -1;
            float ax = 0f, az = 0f, wait = 0f;
            for (int i = 0; i < frames; i++) {
                float gx, gz;
                boolean up = r.pz > 0f ? rnd.nextFloat() < 0.999f : true, behind = r.mz < r.pz - 0.05f;
                if ((wait -= 1f / 60f) <= 0f) { ax = 0.10f * (rnd.nextFloat() - 0.5f); az = 0.05f * (rnd.nextFloat() - 0.5f); wait = 0.3f; }
                if (!r.live) { gx = 0f; gz = -0.5f; }
                else if (behind) { gx = r.px + ax; gz = r.pz + 0.12f + az; }
                else { gx = r.px + (r.mx > r.px ? 0.19f : -0.19f); gz = r.pz - 0.28f; }
                float dx = gx - tx, dz = gz - tz, d = (float) Math.sqrt(dx * dx + dz * dz), k = Math.min(1f, swift / 60f / Math.max(d, 1e-4f));
                tx += dx * k;
                tz += dz * k;
                r.to(tx, tz);
                w.update(1f / 60f);
                if (!r.on) { System.out.println("  thrown off the ice at " + i / 60f); break; }
                if (r.live) worst = Math.max(worst, Math.max(Math.abs(r.px) - Rink.B, Math.abs(r.pz) - Rink.L - Rink.PR));
                most = Math.max(most, (float) Math.hypot(r.vx, r.vz));
                if (r.goals > 0 && first < 0) first = i;
                if (hand == 0 && i < 60 * 25) {
                    s.loud = 0.8f; s.hall = 1f; s.inside = 0.5f; s.knock = r.knock; s.knocks = r.knocks; s.bump = r.bump; s.bumps = r.bumps; s.falls = r.drops; s.goals = r.goals; s.glide = r.glide; s.slip = r.slip;
                    s.fill(out, 735);
                    for (short q : out) { sum += (double) q * q; peak = Math.max(peak, Math.abs(q)); wav.write(q & 255); wav.write(q >> 8); }
                }
            }
            System.out.printf("  %d goals in 90 s, the first after %.0f s, %d strokes, %d boards; out of the ice by %.3f, fastest %.1f m/s%n", r.goals, first / 60f, r.knocks, r.bumps, worst, most * Rink.S);
            if (hand == 0) {
                System.out.printf("  sound: peak %d, mean %.0f%n", peak, Math.sqrt(sum / (wav.size() / 2)));
                java.io.FileOutputStream f = new java.io.FileOutputStream("out/skate.raw");
                f.write(wav.toByteArray());
                f.close();
            }
            // off: by the sign, or by leaning on the gate
            r.lift();
            if (hand == 0) { w.update(1f / 60f); System.out.println("  sign " + w.offer.what); w.offer.take(); }
            else for (n = 0; n < 240 && r.on; n++) { r.to(Rink.GATE_X, -1.0f); w.update(1f / 60f); }
            for (int i = 0; i < 30; i++) w.update(1f / 60f);
            System.out.printf("  off: %b, state %d, at u %.1f v %.1f, y over the floor %.2f%n", !r.on, w.feet.state, Arena.inX(w.x, w.z), Arena.inZ(w.x, w.z), w.y - Arena.lot.floor);
            // and out of the doors
            w.yaw = Arena.lot.yaw;
            w.press(500f, 1800f);
            for (int i = 0; i < 150; i++) w.update(1f / 60f);
            System.out.printf("  out at v %.1f, on again %b%n", Arena.inZ(w.x, w.z), r.on);
        }
    }
}
