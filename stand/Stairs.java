package com.shumtugle.calasal;

/** The town hall walked through: in at the door, up the stair, round the gallery, down again, to the counter, out. */
public final class Stairs {
    static World w;

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p; w.brum = p.brum; w.folk = p.folk; w.crowd = p.crowd; w.cars = p.cars;
        w.cars.w = w; w.crowd.w = w; w.tale.pup = p.pup; w.hunt.bring(p.runners, p.streets); w.folder.bring(p.runners);
        w.screen(1096, 2560); w.landing(); w.mood(World.DAY);
        w.tale.home = w.tale.rode = w.house.slept = w.hunt.done = w.folder.done = w.glass.done = w.recital.done = w.rink.been = w.rink.invited = true;
        w.tale.pup.away = true; w.tale.step = Prologue.OVER;
        Lot l = Council.lot;
        w.put(l.wx(15f, -7f), l.wz(15f, -7f), l.yaw + 3.14159f);
        w.feet.place();
        w.eye.cut();
        float[][] way = {{15f, 1.5f, 0f}, {15f, 6f, 0f}, {15f, 13.2f, 2.6f}, {13f, 15.3f, 2.6f}, {7.6f, 15.3f, 5.2f}, {7.6f, 3f, 5.2f}, {15f, 2.6f, 5.2f}, {22.4f, 3f, 5.2f}, {22.4f, 15.3f, 5.2f}, {17f, 15.3f, 2.6f}, {15f, 13f, 2.6f},
                {15f, 7f, 0f}, {8.2f, 7.2f, 0f}, {4.8f, 7.2f, 0f}, {4.8f, 9.4f, 0f}, {5f, 7.2f, 0f}, {8.2f, 7.2f, 0f}, {21.5f, 9f, 0f}, {15f, 6f, 0f}, {15f, -3f, 0f}};
        float worst = 0f, most = 0f, near = 9f, wasYaw = w.eyeYaw;
        int inside = 0, frames = 0;
        String said = null;
        for (int i = 0; i < way.length; i++) {
            float gx = l.wx(way[i][0], way[i][1]), gz = l.wz(way[i][0], way[i][1]);
            int f = 0;
            for (; f < 60 * 20; f++) {
                float dx = gx - w.x, dz = gz - w.z;
                if (dx * dx + dz * dz < 0.5f) break;
                if (!w.down) w.press(500f, 1500f);
                float to = (float) Math.IEEEremainder(Math.atan2(dx, -dz) - w.yaw, 2 * Math.PI);
                w.yaw += Math.max(-0.07f, Math.min(0.07f, to));
                w.update(1 / 60f);
                frames++;
                if (Solid.inside(w.eyeX, w.eyeZ, w.eyeY - 0.05f, w.eyeY + 0.05f)) inside++;
                float d = (float) Math.hypot(w.eyeX - w.x, w.eyeZ - w.z), turn = Math.abs((float) Math.IEEEremainder(w.eyeYaw - wasYaw, 2 * Math.PI)) * 60f;
                near = Math.min(near, d);
                most = Math.max(most, turn);
                if (turn > 5f) System.out.printf("   turned %.0f at %.1f %.1f, eye %.1f %.1f far %.1f%n", turn, Council.inX(w.x, w.z), Council.inZ(w.x, w.z), Council.inX(w.eyeX, w.eyeZ), Council.inZ(w.eyeX, w.eyeZ), d);
                wasYaw = w.eyeYaw;
                if (w.tale.said != null) said = w.tale.said;
            }
            float off = Math.abs(w.y - l.floor - way[i][2]);
            worst = Math.max(worst, off);
            System.out.printf("%2d to %.1f %.1f: %.1f s, at height %.2f (%.2f)%s%n", i, way[i][0], way[i][1], f / 60f, w.y - l.floor, way[i][2], f >= 1200 ? "  STUCK at " + Council.inX(w.x, w.z) + " " + Council.inZ(w.x, w.z) : "");
        }
        System.out.printf("off by %.2f at most; the eye in something in %d of %d frames, never nearer than %.1f m, turns %.1f a second at most; said %s%n", worst, inside, frames, near, most, said);
    }
}
