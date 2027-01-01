package com.shumtugle.calasal;

/**
 * Those who look on in the ice hall: people of the town on the far benches, where the one who plays
 * has them before the eyes, and along the sides; the four of the club who do not play just now among
 * them. They sit and follow the puck with their eyes. At a goal, whoever's it is, they are up.
 */
final class Benches {
    /** The far stand: where its first row begins, how deep and how high a row is, from where to where across. */
    static final float FAR = 23.2f, ROW = 1.35f, STEP = 0.46f, LEFT = 4.62f, RIGHT = Arena.WIDE - 4.62f;
    static final int ROWS = 3;
    /** Each: which stand (0 far, 1 on the left, 2 on the right), which row, where along it. */
    private static final float[][] PEOPLE = {{0, 0, 9.0f}, {0, 0, 13.0f}, {0, 1, 6.9f}, {0, 1, 9.3f}, {0, 1, 12.0f}, {0, 1, 14.9f}, {0, 2, 6.1f}, {0, 2, 10.4f}, {0, 2, 13.1f}, {0, 2, 16.2f},
            {1, 0, 15.1f}, {1, 1, 10.6f}, {1, 1, 17.4f}, {2, 0, 14.4f}, {2, 1, 12.0f}, {2, 1, 19.9f}};
    /** And of the club: the same. */
    private static final float[][] CLUB = {{0, 0, 7.1f}, {0, 0, 14.9f}, {1, 0, 12.4f}, {2, 0, 18.2f}};
    static final int MANY = PEOPLE.length;
    private final World w;
    /** How loud they are, 0 to 1 and a little over; whether they are there at all. */
    float cheer;
    boolean there;
    private float lasts, gazeX, gazeZ, time;
    private boolean seated;

    Benches(World w) { this.w = w; }

    /** Up with them, so much, for so long. */
    void up(float much, float long0) {
        cheer = Math.max(cheer, much);
        lasts = Math.max(lasts, long0);
    }

    void update(float dt) {
        if (Arena.lot == null) return;
        there = w.hunt.done && !w.busy() && !w.dream.on && Arena.near(w.eyeX, w.eyeZ, 75f);
        time += dt;
        if ((lasts -= dt) < 0f) { lasts = 0f; cheer = Math.max(0f, cheer - 0.55f * dt); }
        // to the puck, or to whoever goes round on the ice alone
        float x = w.rink.on ? w.rink.px : w.rink.rival.x, z = w.rink.on ? w.rink.pz : w.rink.rival.z, k = Math.min(1f, dt * 4f);
        gazeX += (x - gazeX) * k;
        gazeZ += (z - gazeZ) * k;
        club(dt);
    }

    private void club(float dt) {
        Runaway[] all = w.hunt.all;
        if (all == null) return;
        if (!there) {
            for (Runaway a : all) { if (a.guest && a.state == Runaway.SITS) a.state = Runaway.AWAY; a.guest = false; }
            seated = false;
            return;
        }
        int n = 0;
        for (int i = 0; i < all.length; i++) {
            if (i == Rink.BLACK) { if (!seated) all[i].state = Runaway.AWAY; continue; }
            float[] s = CLUB[n++];
            Lot a = Arena.lot;
            float u = u(s, 0.42f), v = v(s, 0.42f);
            if (!seated) all[i].rests(a.wx(u, v), a.floor + STEP * s[1] + 0.30f, a.wz(u, v), faces(s));
            all[i].looks(cheer, gaze(s, u, v));
        }
        seated = true;
    }

    // ---- where each is, in the hall's own frame ----

    /** So far in from the edge of its row. */
    private static float u(float[] s, float in) { return s[0] == 0 ? s[2] : s[0] == 1 ? 4.5f - ROW * s[1] - in : Arena.WIDE - 4.5f + ROW * s[1] + in; }

    private static float v(float[] s, float in) { return s[0] == 0 ? FAR + ROW * s[1] + in : s[2]; }

    private static float faces(float[] s) { return Arena.lot.yaw + (s[0] == 0 ? 0f : s[0] == 1 ? 1.5708f : -1.5708f); }

    /** How far to the side it has to look for the puck. */
    private float gaze(float[] s, float u, float v) {
        float du = Arena.ICE_U + gazeX * Rink.S - u, dv = Arena.ICE_V + gazeZ * Rink.S - v;
        float way = Arena.lot.yaw + (float) Math.atan2(du, -dv);
        return Math.max(-0.9f, Math.min(0.9f, (float) Math.IEEEremainder(way - faces(s), 2 * Math.PI)));
    }

    /** Where the i-th of the people is, into m; whether it is up; -1, it is not there at all: by night the half of them are at home. */
    int place(int i, float[] m) {
        if (!there || w.mood == World.NIGHT && i % 2 == 1) return -1;
        float[] s = PEOPLE[i];
        Lot a = Arena.lot;
        float r = Noise.hash(i, 3, 41), beat = time * (6.2f + 1.6f * r) + 6.28f * r;
        boolean up = cheer > 0.25f + 0.45f * r;
        float in = up ? -0.20f : 0.24f, u = u(s, in), v = v(s, in), turn = gaze(s, u, v) * 0.55f;
        // up: feet on the step before the seat, in the air now and then
        float y = a.floor + STEP * s[1] + (up ? 0.16f * Math.min(1f, cheer) * Math.abs(M4.sin(beat)) : STEP);
        M4.place(m, a.wx(u, v), y, a.wz(u, v), faces(s) + turn, up ? 0f : 0.03f * M4.sin(time * 0.7f + 6.28f * r), up ? 0.05f * M4.sin(beat * 0.5f) : 0.03f * M4.sin(time * 0.43f + 9f * r));
        return up ? 1 : 0;
    }

    static int look(int i) { return i % LOOKS.length; }

    /** Dressed for a cold hall, and to be seen from over the ice. */
    static final Folk.Look[] LOOKS = {
            new Folk.Look(0.98f, 1.00f, 0.1f, 1.0f).face(0xE0B090, 0x5A3426, Folk.WAVY, 0.98f, 0.3f, 1.0f).coat(0xD8A02C, 0.82f, 0f, false).legs(0x38383A, 0x35506E, 1.05f, true, 0x6E4A34, 0.18f).scarf(0xB53A2E),
            new Folk.Look(1.03f, 1.08f, 0.4f, 1.05f).face(0xC08A66, 0x8E8A86, Folk.SHORT, 1.05f, 0.8f, 1.2f).coat(0xB84634, 0.84f, 0f, false).legs(0x38383A, 0x4B4741, 1.05f, false, 0x3E3732, 0.17f).scarf(0xEDE6D4),
            new Folk.Look(0.93f, 0.95f, 0f, 0.95f).face(0xD9AE92, 0x2A1C16, Folk.BOB, 0.97f, 0.2f, 0.95f).coat(0x2F8F8A, 0.60f, 0f, false).legs(0xEDE6D4, 0x424347, 1.10f, false, 0x533F35, 0.30f).scarf(0xE8C14A),
            new Folk.Look(1.04f, 1.12f, 0.2f, 1.08f).face(0x5A3A2A, 0x16110F, Folk.SHAVED, 1.05f, 0.4f, 1.2f).coat(0xE9DFC6, 0.86f, 0f, false).legs(0x38383A, 0x383D48, 1.05f, true, 0x443930, 0.18f).scarf(0xB53A2E),
            new Folk.Look(0.95f, 0.98f, 0.3f, 1.05f).face(0xE6BC9E, 0xA8A29A, Folk.BUN, 1.03f, 0.9f, 1.1f).coat(0x8A5AA6, 0.58f, 0f, false).legs(0x38383A, 0x3B393B, 1.15f, false, 0x3F332F, 0.15f).scarf(0xEDE6D4),
            new Folk.Look(1.00f, 1.02f, 0f, 0.98f).face(0x9A6444, 0x1E1412, Folk.CURLY, 0.97f, 0.2f, 1.05f).coat(0x3E74B0, 0.84f, 0f, false).legs(0xDDD8CD, 0x46423E, 1.05f, true, 0x514137, 0.18f).scarf(0xE07A2E),
            new Folk.Look(0.97f, 1.04f, 0.7f, 1.10f).face(0xCF9A78, 0x4A3222, Folk.SHORT, 1.10f, 0.6f, 1.25f).coat(0x6C9A48, 0.82f, 0f, false).legs(0x998257, 0x4A525C, 1.06f, false, 0x58493F, 0.17f).scarf(0xB53A2E).beard(),
            new Folk.Look(0.92f, 0.93f, 0f, 0.92f).face(0xD8A684, 0x8A5A30, Folk.WAVY, 0.95f, 0.1f, 0.95f).coat(0xE06A48, 0.70f, 0f, false).legs(0xEDE6D4, 0x35506E, 1.08f, false, 0x5F3E38, 0.34f).scarf(0x2E6E78)};

    private static final float[] KNEE_L = {-0.17f, 0.13f, -0.40f}, KNEE_R = {0.17f, 0.13f, -0.40f}, // up: both arms in the air; one fist; the hands together before the chest
            AIR_L[] = {{-0.34f, 1.00f, -0.12f}, {-0.26f, 0.22f, -0.24f}, {-0.045f, 0.50f, -0.36f}}, AIR_R[] = {{0.38f, 0.94f, -0.16f}, {0.20f, 1.06f, -0.14f}, {0.045f, 0.50f, -0.36f}};

    /** One who looks so, sitting, the seat at the origin; and up, arms in the air, the floor there. */
    static Mesh[] both(Folk f, Moves v, int how) {
        Folk a = new Folk(f);
        Poses.sit(v, 0.16f, 1.48f, 1.45f, 0f, 0.05f, KNEE_L, KNEE_R, a.q, a.p);
        a.set(0f, 0.10f, 0f, 0f);
        a.cloth.lay(a.put);
        Mesh sits = f.cloth.mesh.as(a.cloth.now);
        a = new Folk(f);
        Poses.sit(v, -0.06f, 0.10f, 0.14f, 0f, -0.18f, AIR_L[how], AIR_R[how], a.q, a.p);
        a.set(0f, 0.93f * a.look.tall, 0f, 0f);
        a.cloth.lay(a.put);
        Mesh up = f.cloth.mesh.as(a.cloth.now);
        return new Mesh[]{sits, up, sits.coarse(0.036f), up.coarse(0.036f)};
    }
}
