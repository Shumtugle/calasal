package com.shumtugle.calasal;

/**
 * A robot against the black one: hands of four kinds, from one that only pokes at the puck to one
 * that is quick and uses the boards, each for ten minutes. It says how the goals fell, how the
 * games ended, how long one lasted, how long the puck ever lay dead, and whether anybody left
 * their half or anything the ice. The whole of it once for each of the black one's moods.
 */
public final class Match {
    // how late a hand sees, how fast it goes (the ice's units a second), how far off it is, whether it waits before its goal and plays off the boards
    private static final float[][] HANDS = {{0.42f, 1.6f, 0.13f, 0f, 0f}, {0.34f, 2.2f, 0.09f, 1f, 0f}, {0.26f, 3.0f, 0.06f, 1f, 0.3f}, {0.20f, 4.0f, 0.04f, 1f, 0.5f}};

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        float[] levels = {0.08f, 0.27f, 0.46f, 0.65f, 0.92f};
        for (int level = a.length > 0 ? Integer.parseInt(a[0]) : 0; level < (a.length > 1 ? Integer.parseInt(a[1]) : levels.length); level++) for (int hand = 0; hand < HANDS.length; hand++) {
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
            w.tale.rode = w.tale.home = w.house.slept = w.hunt.done = true;
            w.tale.pup.away = true;
            Rink r = w.rink;
            r.lens(1096, 2560, 1.098f);
            w.put(Arena.lot.wx(11f, 3f), Arena.lot.wz(11f, 3f), Arena.lot.yaw + 3.14159f);
            w.y = Arena.lot.floor;
            w.feet.place();
            for (int i = 0; i < 240; i++) w.update(1f / 60f);
            System.out.printf("level " + levels[level] + ", hand %d: it is there %b, waits at %.2f %.2f; sign %d%n", hand, r.rival.here(), r.rival.x, r.rival.z, w.offer.what);
            w.offer.take();
            for (int n = 0; n < 900 && !r.on; n++) w.update(1f / 60f);
            float late = HANDS[hand][0], swift = HANDS[hand][1], off = HANDS[hand][2], tx = r.mx, tz = r.mz, dead = 0f, longest = 0f, over = 0f, mineOver = -9f, hisOver = 9f, out = 0f, aim = 0f, wx = 0f, last = 0f, games = 0f, worst = 1e9f, best = 0f, fast = 0f;
            java.util.Random rnd = new java.util.Random(11 + hand);
            float[][] was = new float[90][4];
            int won = 0, lost = 0, all = 0, his = 0, seen = 0, lostBy = 0;
            StringBuilder s = new StringBuilder();
            boolean ending = false;
            int m0 = 0, t0 = 0;
            for (int i = 0; i < 60 * 420; i++) {
                float[] q = was[i % 90];
                q[0] = r.px; q[1] = r.pz; q[2] = r.vx; q[3] = r.vz;
                q = was[(i - Math.min(i, Math.round(late * 60f)) + 90) % 90];
                if (i % 8 == 0) {
                    float v = (float) Math.hypot(q[2], q[3]);
                    if (rnd.nextInt(6) == 0) { aim = (rnd.nextFloat() - 0.5f) * 0.34f + (rnd.nextFloat() < HANDS[hand][4] ? (rnd.nextBoolean() ? 0.91f : -0.91f) : 0f); wx = (rnd.nextFloat() - 0.5f) * 2f * off; }
                    float gx, gz;
                    if (!r.live) { gx = 0f; gz = -0.6f; }
                    else if (q[1] < 0.02f && (v < 0.8f || q[3] > 0.1f)) {
                        float ux = aim - q[0], uz = 0.85f - q[1], l = (float) Math.hypot(ux, uz);
                        ux /= l; uz /= l;
                        boolean behind = (r.mx - q[0]) * ux + (r.mz - q[1]) * uz < -0.04f && Math.abs((r.mx - q[0]) * uz - (r.mz - q[1]) * ux) < 0.06f;
                        if (behind) { gx = q[0] + ux * 0.12f; gz = q[1] + uz * 0.12f; } else { gx = q[0] - ux * 0.17f + wx * 0.3f; gz = q[1] - uz * 0.17f; if (r.mz > q[1]) gx += (r.mx > q[0] ? 0.15f : -0.15f); }
                    } else if (HANDS[hand][3] > 0f) { gx = Math.max(-0.2f, Math.min(0.2f, q[3] < -0.1f ? q[0] + q[2] * Math.max(0f, (-0.66f - q[1]) / q[3]) + wx : q[0] * 0.4f)); gz = -0.66f; }
                    else { gx = q[0] + wx; gz = -0.4f; }
                    goalX = gx;
                    goalZ = gz;
                }
                float dx = goalX - tx, dz = goalZ - tz, d = (float) Math.hypot(dx, dz), k = Math.min(1f, swift / 60f / Math.max(d, 1e-4f));
                tx += dx * k;
                tz += dz * k;
                r.rival.level = levels[level];
                r.to(tx, tz);
                w.update(1f / 60f);
                if (!r.on) { System.out.println("  thrown off at " + i / 60f); break; }
                mineOver = Math.max(mineOver, r.mz);
                hisOver = Math.min(hisOver, r.rival.z);
                if (dead > 6f && dead < 6.02f) System.out.printf("   dead at %.2f %.2f, brum %.2f %.2f, hand %.2f %.2f, rival %.2f %.2f%n", r.px, r.pz, r.mx, r.mz, tx, tz, r.rival.x, r.rival.z);
                if (r.live) out = Math.max(out, Math.max(Math.abs(r.px) - Rink.B, Math.abs(r.pz) - Rink.L - Rink.PR));
                dead = r.live && Math.hypot(r.vx, r.vz) < 0.05f ? dead + 1f / 60f : 0f;
                longest = Math.max(longest, dead);
                fast = Math.max(fast, (float) Math.hypot(r.rival.vx, r.rival.vz));
                boolean end = Math.max(r.mine, r.theirs) >= Rink.GAME;
                if (end && !ending) {
                    boolean mine = r.mine >= Rink.GAME;
                    if (mine) won++; else lost++;
                    s.append(' ').append(r.mine).append(':').append(r.theirs);
                    all += r.mine; his += r.theirs;
                    float took = i / 60f - last;
                    worst = Math.min(worst, took); best = Math.max(best, took); games += took; last = i / 60f;
                }
                ending = end;
            }
            System.out.printf("  won %d, lost %d, goals %d to %d:%s%n  a game %.0f s (%.0f to %.0f); dead at most %.1f s; Freedie up to %.3f, the other down to %.3f; out by %.3f; it went %.1f m/s; likes %d%n",
                    won, lost, all, his, s, games / Math.max(1, won + lost), worst, best, longest, mineOver, hisOver, out, fast * Rink.S, w.hearts.total());
            r.leave();
            for (int i = 0; i < 300; i++) w.update(1f / 60f);
            System.out.printf("  off: at %.2f %.2f, in the goals %d and %d%n", r.rival.x, r.rival.z, r.mine, r.theirs);
        }
    }

    private static float goalX, goalZ;
}
