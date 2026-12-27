package com.shumtugle.calasal;

/** Every way in tried: run through each from both ends, each lift ridden up and down, the eye watched on the way. */
public final class Halls {
    static World w;
    static float dt = 1f / 60f;

    static void at(Hall h, float u, float v, float du, float dv) {
        float x = h.lot.wx(u, v), z = h.lot.wz(u, v), dx = h.lot.wx(u + du, v + dv) - x, dz = h.lot.wz(u + du, v + dv) - z;
        w.release();
        w.stand(x, z, (float) Math.atan2(dx, -dz));
        w.y = Solid.floor(x, z, h.lot.floor + 0.3f);
        w.feet.place();
        w.eye.cut();
        for (int i = 0; i < 20; i++) w.update(dt);
    }

    public static void main(String[] a) throws Exception {
        Place p = new Place();
        p.moves = Moves.read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/moves.bin")));
        p.build();
        w = new World();
        w.shore = p;
        w.brum = p.brum;
        w.screen(1200, 2600);
        int through = 0, ways = 0, up = 0, down = 0, lifts = 0;
        float near = 0f, frames = 0f;
        for (int i = 0; i < Hall.ALL.size(); i++) {
            Hall h = Hall.ALL.get(i);
            for (int e = 0; e < 2; e++) {
                if (e == 1 && !h.through) continue;
                ways++;
                at(h, h.cx, e == 0 ? -2.6f : h.lot.deep + 1.2f + 0.3f * h.steps(), 0f, e == 0 ? 1f : -1f);
                w.press(600, 1600);
                boolean ok = false;
                for (int f = 0; f < 60 * 5 && !ok; f++) {
                    w.update(dt);
                    // held to the passage's line, as a hand would
                    float want = h.lot.yaw + (e == 0 ? 3.14159f : 0f);
                    w.yaw += (float) Math.IEEEremainder(want - w.yaw, 2 * Math.PI) * 0.1f;
                    float v = h.inZ(w.x, w.z), dx = w.eyeX - w.x, dy = w.eyeY - w.y - 1.6f, dz = w.eyeZ - w.z;
                    if (v > 0f && v < h.lot.deep) { frames++; if (dx * dx + dy * dy + dz * dz < 1.5f * 1.5f) near++; }
                    ok = e == 0 ? v > (h.through ? h.lot.deep + 1f : h.lot.deep - 1.6f) : v < -1f;
                }
                if (ok) through++; else System.out.printf("not through: %d from %d, x %.1f z %.1f y %.2f, in it %.1f %.1f%n", i, e, w.x, w.z, w.y, h.inX(w.x, w.z), h.inZ(w.x, w.z));
            }
            if (!h.lift) continue;
            lifts++;
            at(h, h.cx, h.kz, h.way, 0f);
            for (int e = 0; e < 2; e++) {
                w.press(600, 1600);
                int f = 0;
                float turn = 0f, last = 0f;
                boolean rode = false;
                for (; f < 60 * 12; f++) {
                    if (w.feet.state == Foot.LIFT) { rode = true; if (w.down) w.release(); }
                    w.update(dt);
                    if (rode && w.feet.state != Foot.LIFT) break;
                }
                boolean ok = rode && Math.abs(w.y - h.lot.floor - (e == 0 ? h.level : 0f)) < 0.6f;
                if (ok) { if (e == 0) up++; else down++; } else System.out.printf("lift %d %s: state %d y %.2f of %.2f, in it %.2f %.2f, rode %b%n", i, e == 0 ? "up" : "down", w.feet.state, w.y - h.lot.floor, h.level, h.inX(w.x, w.z) - h.kx, h.inZ(w.x, w.z) - h.kz, rode);
                if (i == 0) System.out.printf("  %.1f s%n", f * dt);
                // away from it, round, and back in
                w.release();
                if (e == 0) {
                    w.x = h.lot.wx(h.kx - h.way * 3.4f, h.kz);
                    w.z = h.lot.wz(h.kx - h.way * 3.4f, h.kz);
                    w.y = Solid.floor(w.x, w.z, h.lot.floor + h.level + 0.5f);
                    w.feet.place();
                    for (int k = 0; k < 30; k++) w.update(dt);
                    float dx = h.lot.wx(h.kx, h.kz) - w.x, dz = h.lot.wz(h.kx, h.kz) - w.z;
                    w.yaw = (float) Math.atan2(dx, -dz);
                }
            }
        }
        System.out.printf("%d halls: run through %d/%d; lifts %d: up %d, down %d; the eye nearer than 1.5 m %.1f%% of the time inside%n", Hall.ALL.size(), through, ways, lifts, up, down, 100f * near / frames);
    }
}
