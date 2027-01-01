package com.shumtugle.calasal;

/**
 * A full house: a dozen heads and a few bodies, each at four finenesses, and who of all that sits in
 * which seat, with whose skin, hair and cloth. They look at the stage, now and then at each other, and
 * at whoever weighs a ton and walks by. Made by itself on the side, once the town stands.
 */
final class Audience {
    static final int FINE = 4;
    /** From how far on each is enough, meters. */
    static final float[] FROM = {2.7f, 5.2f, 9.5f};
    private static final float[] CELL = {0.018f, 0.040f, 0.068f, 0.110f}, LOCK = {0.0072f, 0.013f, 0.022f, 0.030f};
    private static final int[] ROUND = {76, 34, 19, 12};
    private static final int WOMEN = 7, GOWNS = 5;

    private static Head.Face1 face() { return new Head.Face1(); }

    /** The faces, those of women first; how the hair is worn on each. */
    static final Head.Face1[] FACES = {
            face().bones(0.97f, 0.95f, 0f, 1.03f, 0.1f).nose(0.95f, 0.95f, 0.2f).mouth(1.05f, 1f, 0.6f).eyes(1.05f, 0.4f, 0.05f, 0f),
            face().bones(1.02f, 1.0f, -0.3f, 1.06f, 0.7f).nose(0.90f, 1.10f, -0.5f).mouth(1.15f, 0.95f, 0.4f).eyes(0.92f, 1.0f, 0.10f, 0f),
            face().bones(0.95f, 0.90f, 0.3f, 1.0f, -0.2f).nose(1.15f, 0.95f, 0.7f).mouth(0.85f, 1.0f, 0.3f).eyes(1.0f, 0f, 0.10f, 0f).old(0.65f),
            face().bones(1.0f, 1.0f, 0f, 1.04f, 0.3f).nose(0.95f, 1.35f, -0.6f).mouth(1.40f, 1.08f, 0.5f).eyes(1.05f, 0.3f, 0.05f, 0f),
            face().bones(1.04f, 1.05f, -0.2f, 1.0f, 0.9f).nose(1.05f, 1.10f, 0.1f).mouth(0.85f, 0.95f, 0.5f).eyes(0.90f, -0.3f, 0.15f, 0f).old(0.95f),
            face().bones(0.96f, 0.92f, 0.1f, 1.07f, 0f).nose(1.0f, 0.90f, 0.5f).mouth(1.10f, 1.05f, 0.8f).eyes(1.10f, 0.6f, 0.02f, 0f),
            face().bones(0.99f, 0.97f, 0f, 1.02f, 0.4f).nose(1.10f, 1.05f, 0.4f).mouth(0.95f, 1.0f, 0.2f).eyes(0.95f, 0.2f, 0.15f, 0f).old(0.45f),
            face().bones(1.02f, 1.10f, 0.3f, 0.98f, 0f).nose(1.15f, 1.10f, 0.5f).mouth(0.80f, 1.05f, 0.1f).eyes(0.90f, 0f, 0.12f, 0f).man(1.0f, 0.5f).old(0.45f),
            face().bones(1.06f, 1.14f, 0.1f, 1.0f, 0.8f).nose(1.20f, 1.25f, 0.2f).mouth(0.85f, 1.05f, 0.2f).eyes(0.85f, -0.3f, 0.20f, 0f).man(1.2f, 0.3f).old(0.95f),
            face().bones(1.0f, 1.08f, 0.2f, 1.03f, 0.2f).nose(1.0f, 1.40f, -0.4f).mouth(1.25f, 1.10f, 0.3f).eyes(0.95f, 0.2f, 0.08f, 0f).man(0.8f, 0.6f).old(0.3f),
            face().bones(0.99f, 1.04f, 0.4f, 1.0f, -0.3f).nose(1.25f, 1.0f, 0.9f).mouth(0.75f, 1.0f, 0.1f).eyes(0.95f, 0f, 0.10f, 0f).man(1.3f, 1.0f).old(0.7f),
            face().bones(1.01f, 1.05f, 0f, 1.05f, 0.5f).nose(0.95f, 1.10f, -0.3f).mouth(0.95f, 1.0f, 0.4f).eyes(0.85f, 0.8f, 0.10f, 0f).man(0.6f, 0.3f).old(0.2f)};
    static final int[] WORN = {Head.UPDO, Head.BOB, Head.KNOT, Head.CURLS, Head.BOB, Head.LONG, Head.KNOT, Head.CROP, Head.THIN, Head.BARE, Head.THIN, Head.CROP};

    private static Guest.Cut lady(float stout) { return new Guest.Cut(false, stout); }

    private static Guest.Cut man(float stout) { return new Guest.Cut(true, stout); }

    static final Guest.Cut[] CUTS = {
            lady(1.0f).gown(Mesh.SILK, false, 0.480f, 0.43f, 11f),
            lady(1.1f).gown(Mesh.WOOL, true, 0.530f, 0.52f, 9f).hands(-0.080f, 0.235f, -0.225f, 0.10f, 0.05f, -1f, 0.090f, 0.235f, -0.225f, -0.10f, 0.05f, -1f).paper(),
            lady(0.96f).gown(Mesh.SEQUIN, false, 0.500f, 0.36f, 13f).hands(-0.060f, 0.205f, -0.260f, 0.80f, -0.10f, -0.50f, 0.085f, 0.215f, -0.270f, -0.35f, -0.25f, -0.90f),
            lady(1.25f).gown(Mesh.SILK, true, 0.505f, 0.50f, 8f),
            lady(1.0f).gown(Mesh.WOOL, true, 0.560f, 0.55f, 12f).hands(-0.110f, 0.180f, -0.250f, 0.30f, -0.15f, -1f, 0.050f, 0.215f, -0.250f, -0.70f, -0.15f, -0.70f),
            man(1.0f).suit(false, false).hands(-0.105f, 0.180f, -0.290f, 0.12f, -0.15f, -1f, 0.105f, 0.180f, -0.290f, -0.12f, -0.15f, -1f),
            man(1.18f).suit(true, false).hands(-0.060f, 0.215f, -0.240f, 0.75f, -0.15f, -0.60f, 0.075f, 0.245f, -0.250f, -0.80f, -0.15f, -0.55f),
            man(1.05f).suit(false, true).hands(-0.110f, 0.185f, -0.280f, 0.10f, -0.15f, -1f, 0.080f, 0.225f, -0.235f, -0.55f, -0.10f, -0.80f),
            man(0.95f).suit(false, false).hands(-0.085f, 0.235f, -0.230f, 0.10f, 0.05f, -1f, 0.095f, 0.235f, -0.230f, -0.10f, 0.05f, -1f).paper()};
    static { CUTS[8].tie = 0x1E3A58; }

    /** As light comes back off them: skins, hair, lips, eyes, cloth for an evening. */
    static final float[][] SKINS = {{0.60f, 0.36f, 0.25f}, {0.66f, 0.42f, 0.32f}, {0.48f, 0.27f, 0.165f}, {0.36f, 0.185f, 0.105f}, {0.19f, 0.088f, 0.048f}, {0.090f, 0.041f, 0.024f}, {0.58f, 0.37f, 0.24f}, {0.54f, 0.31f, 0.20f}};
    static final float[][] HAIRS = {{0.011f, 0.009f, 0.008f}, {0.028f, 0.014f, 0.008f}, {0.075f, 0.030f, 0.013f}, {0.140f, 0.042f, 0.014f}, {0.340f, 0.200f, 0.085f}, {0.20f, 0.19f, 0.18f}, {0.52f, 0.50f, 0.47f}};
    static final float[][] IRISES = {{0.085f, 0.038f, 0.016f}, {0.15f, 0.105f, 0.045f}, {0.11f, 0.18f, 0.25f}, {0.035f, 0.018f, 0.010f}, {0.10f, 0.15f, 0.08f}};
    static final float[][] GOWNED = {{0.42f, 0.020f, 0.030f}, {0.020f, 0.085f, 0.22f}, {0.015f, 0.14f, 0.095f}, {0.55f, 0.44f, 0.30f}, {0.20f, 0.030f, 0.13f}, {0.014f, 0.014f, 0.018f}, {0.025f, 0.16f, 0.19f}, {0.28f, 0.34f, 0.44f}, {0.13f, 0.17f, 0.045f}, {0.055f, 0.030f, 0.10f}};
    static final float[][] SUITED = {{0.016f, 0.016f, 0.019f}, {0.020f, 0.027f, 0.055f}, {0.060f, 0.060f, 0.066f}, {0.050f, 0.030f, 0.020f}, {0.018f, 0.036f, 0.030f}, {0.14f, 0.13f, 0.12f}};

    /** By look and fineness; null, when handed over. */
    final Mesh[][] heads = new Mesh[FACES.length][FINE], bodies = new Mesh[CUTS.length][FINE];
    final float[][] neck = new float[CUTS.length][];
    Soloist soloist;
    volatile boolean done;
    /** How long it took, seconds. */
    float took;

    /** One of them: in which seat, which head and body, whose colours. */
    static final class One {
        int seat, head, body;
        float[] skin, hair, lips, iris, cloth;
        float tall, look, nod, want;
        /** How far the eyes are shut; how glad; where they look, from where the face does, aside and up. */
        float shut, glad, eyeX, eyeY;
        final float[] put = new float[16], top = new float[16];
    }

    final One[] all;

    Audience() {
        all = new One[Odeon.MANY];
        int n = 0;
        for (int i = 0; i < Odeon.MANY; i++) {
            // a few seats are always left: somebody is ill, somebody is late
            if (Noise.hash(i, 11, 77) > 0.94f) continue;
            One o = all[n++] = new One();
            o.seat = i;
            float h = Noise.hash(i, 7, 79);
            o.head = (int) (h * 11.99f);
            // no two alike side by side
            if (n > 1 && all[n - 2].head == o.head) o.head = (o.head + 5) % FACES.length;
            boolean lady = o.head < WOMEN;
            o.body = lady ? (int) (Noise.hash(i, 9, 23) * (GOWNS - 0.01f)) : GOWNS + (int) (Noise.hash(i, 9, 23) * (CUTS.length - GOWNS - 0.01f));
            Head.Face1 f = FACES[o.head];
            int s = o.head == 3 || o.head == 9 ? 3 + (int) (Noise.hash(i, 2, 5) * 2.99f) : o.head == 1 || o.head == 11 ? 6 : (int) (Noise.hash(i, 2, 5) * 2.99f) + (Noise.hash(i, 4, 5) < 0.2f ? 1 : 0);
            o.skin = tone(SKINS[s], 0.92f + 0.16f * Noise.hash(i, 5, 5));
            int q = s >= 3 && s <= 6 ? 0 : (int) (Noise.hash(i, 6, 5) * 4.99f);
            if (f.age > 0.9f) q = Noise.hash(i, 8, 5) < 0.5f ? 6 : 5; else if (f.age > 0.6f && Noise.hash(i, 8, 5) < 0.6f) q = 5;
            o.hair = HAIRS[q];
            o.iris = IRISES[s >= 3 && s <= 6 ? 3 : (int) (Noise.hash(i, 10, 5) * 4.99f)];
            float red = lady ? Noise.hash(i, 12, 5) : 0f;
            o.lips = red > 0.75f ? new float[]{0.36f, 0.016f, 0.024f} : red > 0.5f ? new float[]{0.34f, 0.07f, 0.085f} : new float[]{o.skin[0] * 0.86f, o.skin[1] * 0.50f, o.skin[2] * 0.56f};
            o.cloth = lady ? GOWNED[(int) (Noise.hash(i, 13, 5) * (GOWNED.length - 0.01f))] : SUITED[(int) (Noise.hash(i, 13, 5) * (SUITED.length - 0.01f))];
            o.tall = 0.965f + 0.07f * Noise.hash(i, 14, 5);
        }
        some = n;
    }

    final int some;

    private static float[] tone(float[] c, float k) { return new float[]{c[0] * k, c[1] * k, c[2] * k}; }

    /** One of the heads, where its neck's joint is the origin; near by it can shut its eyes and smile. */
    static Mesh head(Head.Face1 f, int style, int round, float cell, boolean close, float lx, float ly, float lz) {
        boolean finest = round > 120;
        Head h = new Head(f);
        Head.Hair q = h.new Hair(style, close);
        h.hair = q;
        h.near = close ? 1f : 0.4f;
        Mesh m = new Mesh();
        face(h, m, round, close);
        int live = m.verts;
        if (round > 15) h.ears(m, Math.max(0.0018f, cell * 0.42f));
        if (style != Head.BARE) q.lay(m, cell);
        if (close && style != Head.BARE) {
            h.strands(m, q, finest ? 4200 : 520, finest ? 7 : 4, finest ? 0.00046f : 0.0010f);
            h.loose(m, q, finest ? 700 : 60);
        }
        m.trim();
        Clay.shade(m, null, round > 30 ? 24 : 12, lx, ly, lz);
        if (round > 30) {
            m.alive = new byte[m.verts * 8];
            for (int k = 0; k < 2; k++) {
                Head g = new Head(k == 0 ? f.as(1f, 0f) : f.as(0f, 1f));
                Mesh o = new Mesh();
                face(g, o, round, close);
                // laid in the same order, corner for corner
                if (o.verts != live) continue;
                for (int i = 0; i < live; i++) for (int c = 0; c < 3; c++) {
                    float d = (o.v.getFloat(i * Mesh.BYTES + c * 4) - m.v.getFloat(i * Mesh.BYTES + c * 4)) / Mesh.REACH;
                    m.alive[i * 8 + k * 4 + c] = (byte) Math.round(127f * Math.max(-1f, Math.min(1f, d)));
                }
            }
        }
        return m;
    }

    /** What of a head moves in itself: the skin, the eyes, the lashes and the brows. */
    private static void face(Head h, Mesh m, int round, boolean close) {
        h.skin(m, round);
        if (round > 15) h.eyes(m, close ? 9 : round > 30 ? 5 : 3);
        if (round > 30) h.lashes(m, round > 120);
    }

    private int next;
    boolean begun;

    /** The next thing to be made: the coarse before the fine, so that the house is full soonest from afar. */
    private synchronized int next() { return next++; }

    private void one(int i) {
        int each = CUTS.length + FACES.length;
        // she comes after the two coarsest of the rest
        if (i == 2 * each) { soloist = new Soloist(); return; }
        if (i > 2 * each) i--;
        int k = FINE - 1 - i / each, n = i % each;
        if (n >= CUTS.length) { n -= CUTS.length; heads[n][k] = head(FACES[n], WORN[n], ROUND[k], LOCK[k], k == 0, -0.35f, 0.8f, -0.5f); return; }
        Guest g = new Guest(CUTS[n]);
        neck[n] = new float[]{g.headY, g.headZ};
        Mesh m = g.body(CELL[k]).trim();
        // the head over it keeps the light from the throat
        Mesh over = new Mesh();
        over.of(0, 0, 1f, 0);
        over.stone(0f, g.headY + 0.015f, g.headZ - 0.03f, 0.075f, 0.12f, 0.095f, 2f, 0f, 1, 8);
        Clay.shade(m, over.trim(), k < 2 ? 20 : 10, -0.35f, 0.8f, -0.5f);
        bodies[n][k] = Mesh.join(new Mesh[]{m, g.hands});
    }

    /** How many things are there: read before they are looked for. */
    volatile int made;

    private synchronized void made() { made++; }

    /** All of it, by a few hands at once. */
    void make() {
        long from = System.nanoTime();
        final int all = 1 + FINE * (CUTS.length + FACES.length);
        Thread[] t = new Thread[3];
        for (int h = 0; h < t.length; h++) {
            t[h] = new Thread("audience") {
                @Override
                public void run() {
                    for (int i; (i = next()) < all; ) { one(i); made(); }
                }
            };
            t[h].setPriority(Thread.NORM_PRIORITY - 2);
            t[h].start();
        }
        for (Thread x : t) try { x.join(); } catch (InterruptedException e) { return; }
        took = (System.nanoTime() - from) / 1e9f;
        done = true;
    }

    /** The same, on the side. */
    void begin() {
        if (begun) return;
        begun = true;
        Thread t = new Thread("house") {
            @Override
            public void run() { make(); }
        };
        t.setPriority(Thread.NORM_PRIORITY - 2);
        t.start();
    }

    /** Where they sit now and whither they look; he who walks there is at x, z, if he is there. */
    void live(float dt, float time, boolean there, float x, float z, float glad) {
        Lot a = Odeon.lot;
        for (int i = 0; i < some; i++) {
            One o = all[i];
            float u = Odeon.ROW + Odeon.STEP * (o.seat / 12) - 0.02f, s = Odeon.SEATS[o.seat % 12], r = Noise.hash(o.seat, 3, 41), r2 = Noise.hash(o.seat, 4, 41);
            float px = a.wx(u, s), pz = a.wz(u, s), yaw = a.yaw - 1.5708f + 0.10f * (r - 0.5f);
            M4.place(o.put, px, a.floor + Odeon.SEAT, pz, yaw, 0.010f * M4.sin(time * 0.9f + 9f * r), 0.012f * M4.sin(time * 0.23f + 14f * r));
            for (int k = 0; k < 12; k++) o.put[k] *= o.tall;
            // toward the stage; to a neighbour for a while; after him
            float toStage = -0.16f * (s - Odeon.MID) * 0.45f, beat = time * 0.11f + 7f * r;
            o.want = toStage + (Noise.hash((int) beat, o.seat, 8) < 0.16f ? (r2 < 0.5f ? 0.75f : -0.75f) : 0.10f * M4.sin(time * 0.4f + 20f * r));
            float nod = 0.02f;
            if (there) {
                float dx = x - px, dz = z - pz, d = (float) Math.sqrt(dx * dx + dz * dz);
                if (d < 5.5f + 3f * r2) {
                    float to = (float) Math.IEEEremainder(Math.atan2(dx, -dz) - yaw, 2 * Math.PI);
                    // nobody's neck goes farther round
                    if (Math.abs(to) < 2.3f) { o.want = Math.max(-1.15f, Math.min(1.15f, to)); nod = Math.min(0.35f, 0.55f / Math.max(1f, d)); }
                }
            }
            o.look += (o.want - o.look) * Math.min(1f, dt * (2.0f + 2f * r));
            o.nod += (nod - o.nod) * Math.min(1f, dt * 2f);
            // the eyes are there before the head is; they never rest quite still
            float beat2 = time * (0.9f + 0.5f * r) + 11f * r2, dart = Noise.hash((int) beat2, o.seat, 21) - 0.5f, dart2 = Noise.hash((int) beat2, o.seat, 22) - 0.5f;
            float ex = Math.max(-0.42f, Math.min(0.42f, (o.want - o.look) * 1.1f + 0.16f * dart)), ey = 0.10f * dart2 - 0.4f * (nod - o.nod);
            o.eyeX += (ex - o.eyeX) * Math.min(1f, dt * 22f);
            o.eyeY += (ey - o.eyeY) * Math.min(1f, dt * 22f);
            o.shut = blink(time, r, r2);
            float joy = glad * (0.5f + 0.5f * r2) + (Math.abs(o.want - toStage) > 0.4f ? 0.35f * r : 0f);
            o.glad += (joy - o.glad) * Math.min(1f, dt * 1.6f);
            float[] n = neck[o.body];
            if (n != null) turned(o.top, o.put, 0f, n[0], n[1], o.look, o.nod, 0.05f * (r2 - 0.5f));
        }
    }

    /** How far eyes are shut: every few seconds, all but at once, each in its own time; now and then twice. */
    static float blink(float time, float r, float r2) {
        float every = 2.8f + 2.6f * r, t = time + 17f * r2, k = t % every, more = Noise.hash((int) (t / every), (int) (r * 999f), 5) < 0.18f ? 0.30f : 9f;
        return Math.max(wink(k), wink(k - more));
    }

    private static float wink(float t) { return t < 0f || t > 0.20f ? 0f : t < 0.06f ? t / 0.06f : t < 0.09f ? 1f : (0.20f - t) / 0.11f; }

    private static final float[] own = new float[16];

    /** A head on a neck there, turned and bent about the joint under it. */
    static void turned(float[] out, float[] on, float x, float y, float z, float yaw, float pitch, float roll) {
        M4.place(own, x, y - 0.060f, z + 0.030f, yaw, pitch, roll);
        for (int k = 0; k < 3; k++) own[12 + k] += own[4 + k] * 0.060f - own[8 + k] * 0.030f;
        M4.mul(out, on, own);
    }
}
