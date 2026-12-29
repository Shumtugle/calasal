package com.shumtugle.calasal;

/**
 * The oldest of the brums, the only green one there is, at home at the end of the road over the
 * river: on its sofa, a book in its hands. It turns a page now and then, and looks up at whoever
 * comes in; then it reads on.
 */
final class Host {
    /** How far its door stands open; how far its head is turned to who has come, and up from the page. */
    float door;
    private float look, nod = 0.42f, leaf;
    private final float[] left = new float[3], right = new float[3];
    /** Where the book is. */
    final float[] book = new float[16];

    void update(World w, float dt) {
        Lot a = Home.lot;
        if (a == null) return;
        float dx = w.x - a.wx(Home.DOOR, 0f), dz = w.z - a.wz(Home.DOOR, 0f);
        boolean near = w.foot && dx * dx + dz * dz < 4.6f * 4.6f && Math.abs(w.y - a.floor) < 2.2f;
        door += Math.max(-1.6f * dt, Math.min(2.2f * dt, (near ? 1f : 0f) - door));
        boolean guest = w.foot && Home.in(w.x, w.y, w.z);
        // it looks for a while, not for ever
        float ex = w.x - x(), ez = w.z - z(), to = 0f, up = 0.42f, slow = w.time * 0.19f % 1f;
        if (guest && slow < 0.55f) {
            to = Math.max(-1.25f, Math.min(1.25f, (float) Math.IEEEremainder(Math.atan2(ex, -ez) - a.yaw - Math.PI, 2 * Math.PI)));
            up = -0.02f;
        }
        look += (to - look) * Math.min(1f, dt * 4f);
        nod += (up - nod) * Math.min(1f, dt * 4f);
        float page = w.time % 11f;
        leaf = !guest && page < 0.9f ? M4.sin(3.1416f * page / 0.9f) : 0f;
    }

    private static float x() { return Home.lot.wx(Home.SOFA_X - 0.72f, Home.SOFA_Z - 0.10f); }
    private static float z() { return Home.lot.wz(Home.SOFA_X - 0.72f, Home.SOFA_Z - 0.10f); }

    /** As it sits now: into its bones; the book into its hands. */
    void pose(Brum b) {
        left[0] = -0.21f; left[1] = 0.40f; left[2] = -0.52f;
        right[0] = 0.21f - 0.30f * leaf; right[1] = 0.40f + 0.10f * leaf; right[2] = -0.52f;
        Poses.sit(b.moves, 0.03f, 1.25f, 1.05f, -look, nod, left, right, b.q, b.p);
        float y = Home.lot.floor + Home.SEAT + 0.20f, yaw = Home.lot.yaw + 3.14159f;
        b.set(x(), y, z(), yaw);
        float on = 0.60f * Brum.SIZE;
        M4.place(book, x() + on * M4.sin(yaw), y + 0.44f * Brum.SIZE, z() - on * M4.cos(yaw), yaw, 0.95f, 0f);
    }

    /** The book, open: its back away from the one who reads, a ribbon in it. */
    static Mesh open() {
        Mesh m = new Mesh();
        for (int s = -1; s <= 1; s += 2) {
            m.of(Mesh.PLASTER, 0x6B1F24, 0.6f, Mesh.CLOTH);
            m.box(s < 0 ? -0.27f : 0f, -0.022f, -0.19f, s < 0 ? 0f : 0.27f, 0f, 0.19f);
            m.of(Mesh.PLASTER, 0xEFE4CB, 0.9f, Mesh.CLOTH);
            m.stone(s * 0.126f, 0.012f, 0f, 0.122f, 0.026f, 0.172f, 5f, 0f, 1, 12);
            m.of(Mesh.PLASTER, 0x5A4E42, 0.9f, Mesh.CLOTH);
            for (int k = 0; k < 8; k++) m.box(s * 0.126f - 0.085f, 0.036f, -0.125f + 0.034f * k, s * 0.126f + (k == 7 ? 0.01f : 0.085f), 0.0385f, -0.116f + 0.034f * k);
        }
        m.of(Mesh.PLASTER, 0xD8902C, 0.8f, Mesh.CLOTH);
        m.box(-0.010f, 0.012f, -0.19f, 0.010f, 0.036f, 0.27f);
        return m.trim();
    }
}
