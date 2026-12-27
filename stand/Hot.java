package com.shumtugle.calasal;

/** The brum run hot: how long it takes to cool, going, standing, in water; that a touch ends it; that it is not called on again at once. */
public final class Hot {
    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        String[] how = {"at a walk", "standing", "in the shallows", "swimming", "under a roof in the storm", "let run on"};
        float[][] at = {{-14f, 74f}, {-14f, 74f}, {47f, -52f}, {-3f, -90f}, {-14f, 74f}, {-14f, 74f}};
        for (int k = 0; k < how.length; k++) {
            World w = new World();
            w.shore = p;
            w.brum = p.brum;
            w.tale.pup = p.pup;
            w.screen(1096, 2560);
            w.landing();
            w.mood(k == 4 ? World.STORM : World.DAY);
            w.tale.home = true;
            w.tale.step = Prologue.OVER;
            w.foot = true;
            w.put(at[k][0], at[k][1], 3.2f);
            w.heat.want = 1f;
            float t = 0f, from = -1f, to = -1f, fast = 0f;
            for (int i = 0; i < 60 * 300; i++) {
                if (k == 0 || k == 5) { if (!w.down) w.press(500, 500); if (i % 400 == 399) { w.x = at[k][0]; w.z = at[k][1]; } }
                w.update(1f / 60f);
                t += 1f / 60f;
                if (w.heat.over && from < 0f) from = t;
                if (w.heat.over && to < 0f && t > from + 8f) fast = Math.max(fast, w.speed);
                if (k == 5 && w.heat.over && t > from + 6f) w.heat.enough();
                if (!w.heat.over && from >= 0f && to < 0f) to = t;
            }
            System.out.printf("%-26s from %.1f s, for %.1f s, at most %.1f m/s meanwhile; in five minutes of a hot phone %d times; likes %d%n", how[k], from, to - from, fast, w.heat.times, w.hearts.total());
        }
    }
}
