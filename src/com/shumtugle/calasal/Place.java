package com.shumtugle.calasal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Everything that stands still, put together once, away from the drawing. */
final class Place {
    // the picture of the ground: its corner, its size in meters and in dots
    static final float GX = -400f, GZ = -400f;
    static final int GW = 768, GH = 512;
    // how wide the pieces are that the scenery is cut into
    static final float CELL = 30f, STREETS = 60f;
    Mesh tree, treeFar, treeLast, town, townNear, townFar, rocks, rocksFar, land, walls, over, cast, fall, body, bar, hands, ball, room, cage, gate, buoy, bush, bushFar, tuft;
    final Mesh[] palm = new Mesh[3], palmFar = new Mesh[3];
    final float[][] palms = new float[3][];
    float[] bushes, tufts, trees;
    /** The two street lamps nearest to each piece of the town, four numbers each: where its light is, how much there is of it. */
    float[] lamps;
    static final float LX = -192f, LZ = 0f, LC = 4f;
    static final int LW = 72, LH = 56;
    FloatBuffer ground, water;
    int waterRound = 256, waterOut, waterIn = 12;
    /** The skeleton's motions, given before the building; and the figure on it. */
    Moves moves;
    Brum brum, brumFar;
    /** Who waits at the vets' door: the vet, the puppy's own. */
    final Folk[] folk = new Folk[2];
    /** The vets' door: its two leaves. */
    final Mesh[] leaf = {Town.leaf(1f), Town.leaf(-1f)};
    Pup pup;
    /** Those who live here. */
    Crowd crowd;
    private final float[] spot = new float[2];
    volatile boolean done;
    /** How much of it is ready, 0 to 1. */
    volatile float part;
    /** How long it took, seconds. */
    float took;

    /** A piece of the work with a hand of its own; it touches nothing the others do. */
    private abstract class Hand extends Thread {
        private Throwable wrong;

        Hand(String name) {
            super(name);
            start();
        }

        abstract void work();

        @Override
        public void run() { try { work(); } catch (Throwable e) { wrong = e; } }

        void done() {
            try { join(); } catch (InterruptedException e) { throw new RuntimeException(e); }
            if (wrong != null) throw new RuntimeException(wrong);
        }
    }

    private synchronized void ready(float much) { part += much; }

    void build() {
        long from = System.nanoTime();
        // what all of them read is there before they begin
        Ways.top(0f, 40f);
        Land.ground(0f, 0f);
        Noise.fbm(0f, 0f, 0f, 1);
        Hand rock = new Hand("rock") {
            void work() {
                rocks = Rocks.build(1).cut(CELL);
                rocksFar = Rocks.build(4).cut(CELL);
                fall = Rocks.fall();
                ready(0.15f);
            }
        };
        Hand figures = new Hand("figures") {
            void work() {
                body = Rig.body();
                bar = Rig.bar();
                hands = Rig.hands();
                if (moves != null) {
                    brum = new Brum(moves, 0.8f);
                    brumFar = new Brum(moves, 0.42f);
                    for (int i = 0; i < 2; i++) folk[i] = new Folk(moves, i);
                }
                ready(0.15f);
            }
        };
        Hand rest = new Hand("rest") {
            void work() {
                pup = new Pup();
                ball = Pup.ball();
                room = Room.build();
                cage = Hall.cage();
                gate = Hall.gate();
                ground();
                water();
                ready(0.15f);
            }
        };
        Mesh[] t = Town.build();
        town = t[0].cut(STREETS);
        townNear = t[1].cut(CELL);
        townFar = t[2].cut(CELL);
        // every house as it is from afar; the houses themselves are put up as one comes near
        walls = new Mesh();
        over = new Mesh();
        cast = new Mesh();
        for (int i = 0; i < Town.lots.length; i++) Town.silhouette(Town.lots[i], walls, over, cast);
        walls.trim();
        over.trim();
        cast.trim();
        ready(0.35f);
        Hand people = moves == null ? null : new Hand("people") {
            void work() { crowd = new Crowd(moves); }
        };
        land = land().cut(CELL);
        ready(0.1f);
        for (int k = 0; k < 3; k++) {
            palm[k] = Plants.palm(k * 7 + 3, 7.4f + k * 0.9f, false);
            palmFar[k] = Plants.palm(k * 7 + 3, 7.4f + k * 0.9f, true);
            palms[k] = Plants.palms(k);
        }
        tree = Plants.tree(4, 0);
        treeFar = Plants.tree(4, 1);
        treeLast = Plants.tree(4, 2);
        trees = new float[Quarter.TREES.size() * 8];
        for (int i = 0; i < Quarter.TREES.size(); i++) {
            float[] a = Quarter.TREES.get(i);
            System.arraycopy(new float[]{a[0], a[1], a[2], i * 2.4f, a[3], 0.15f * Noise.hash(i, 5, 1), i * 1.7f, 0f}, 0, trees, i * 8, 8);
        }
        lamps();
        bush = Plants.bush(2, false);
        bushFar = Plants.bush(2, true);
        bushes = Plants.bushes(0);
        tuft = Plants.tuft(5);
        tufts = Plants.tufts(0);
        buoy = Town.buoy();
        figures.done();
        if (moves != null) {
            for (int i = 0; i < 2; i++) {
                Folk f = folk[i];
                Quarter.before(i == 0 ? 2.5f : 2.9f, i == 0 ? -1.15f : 0.95f, spot);
                f.x = f.x0 = spot[0];
                f.z = f.z0 = spot[1];
                f.y = Land.drive(f.x, f.z);
                f.yaw = Quarter.vetsYaw;
                f.live(0f, f.x + M4.sin(f.yaw), f.z - M4.cos(f.yaw));
                Solid.post(f.x, f.z, 0.24f, f.y - 0.5f, f.y + 1.7f);
                f.post = Solid.POSTS.get(Solid.POSTS.size() - 1);
            }
        }
        if (people != null) {
            people.done();
            crowd.settle();
        }
        rock.done();
        rest.done();
        took = (System.nanoTime() - from) / 1e9f;
        done = true;
    }

    private Mesh land() {
        Mesh m = new Mesh();
        sheet(m, -330f, 160f, 392, -78f, -17.4f, 62, false);
        sheet(m, 128f, 346f, 109, -172f, 64f, 118, true);
        // the ground past the street's end, round the headland's back
        sheet(m, 126f, 420f, 98, -18f, 49f, 22, false);
        hills(m);
        return m;
    }

    /** The country behind the town: hills going up and away, the farther the higher. */
    private void hills(Mesh m) {
        int n = 120, h = 44, base = m.verts;
        for (int j = 0; j <= h; j++) for (int i = 0; i <= n; i++) {
            float x = -1500f + 3000f * i / n, t = j / (float) h, z = 47.5f + 1500f * t * t, y = country(x, z);
            // under the town's own ground, out of its way
            if (z < 53f && x < Land.STREET_END) y -= 0.6f;
            else if (x > -190f && x < 94f && z < 208f) y -= 1.6f;
            m.corner(x, y, z, country(x - 4f, z) - country(x + 4f, z), 8f, country(x, z - 4f) - country(x, z + 4f), x, z);
        }
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int a = base + j * (n + 1) + i, d = a + n + 1;
            m.tri(a, d, d + 1);
            m.tri(a, d + 1, a + 1);
        }
    }

    /** The lie of the land all round: the town's hill, and the mountains it leans on. */
    static float country(float x, float z) {
        float up = Noise.step(190f, 980f, z), side = Noise.step(200f, 520f, Math.abs(x + 50f));
        float r = Noise.ridge(x / 330f, 4.4f, z / 330f, 4), f = Noise.fbm(x / 90f, 7.1f, z / 90f, 4), out = Math.max(Noise.step(215f, 330f, z), side * Noise.step(47f, 150f, z));
        float h = Ways.hill(x, Math.min(z, 420f)) + (200f * up * (0.35f + r) + 14f * f) * out + 30f * side * Noise.step(47f, 150f, z) * (0.6f + r);
        // down to the bare ground behind the headland
        return Noise.mix(h, Land.WALK - 0.4f, Noise.step(100f, 140f, x) * (1f - Noise.step(48f, 100f, z)));
    }

    private void sheet(Mesh m, float x0, float x1, int n, float z0, float z1, int h, boolean top) {
        int[] id = new int[(n + 1) * (h + 1)];
        m.of(Mesh.SAND, 0xFFFFFF, 1f, Mesh.DULL);
        for (int j = 0; j <= h; j++) for (int i = 0; i <= n; i++) {
            float x = x0 + (x1 - x0) * i / n, z = z0 + (z1 - z0) * j / h, in = Land.inHead(x, z);
            boolean on = top ? in > 8.7f : in < 1.4f;
            id[j * (n + 1) + i] = -1;
            if (!on) continue;
            float y = Land.ground(x, z), e = 0.6f;
            float dx = in < 3f && top ? 0f : (Land.ground(x + e, z) - Land.ground(x - e, z)) / (2 * e);
            float dz = top && in < 3f ? 0f : (Land.ground(x, z + e) - Land.ground(x, z - e)) / (2 * e);
            if (in > -1.5f && !top) { dx = 0f; dz = 0f; }
            // darker close under the wall
            m.open = top ? 1f : 0.55f + 0.45f * Noise.step(0f, 3.4f, Land.PARAPET - z);
            if (Math.abs(x) < Land.SLIP + 0.1f && z > -52f) y -= 0.5f;
            id[j * (n + 1) + i] = m.corner(x, y, z, -dx, 1f, -dz, x, z);
        }
        m.open = 1f;
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int a = id[j * (n + 1) + i], b = id[j * (n + 1) + i + 1], c = id[(j + 1) * (n + 1) + i + 1], d = id[(j + 1) * (n + 1) + i];
            if (a < 0 || b < 0 || c < 0 || d < 0) continue;
            m.tri(a, d, c);
            m.tri(a, c, b);
        }
    }

    private void lamps() {
        lamps = new float[LW * LH * 8];
        float[] l = Quarter.lights;
        for (int j = 0; j < LH; j++) for (int i = 0; i < LW; i++) {
            float x = LX + (i + 0.5f) * LC, z = LZ + (j + 0.5f) * LC;
            int a = -1, b = -1;
            float da = 38f * 38f, db = da;
            for (int k = 0; k < l.length; k += 3) {
                float dx = l[k] - x, dz = l[k + 2] - z, d = dx * dx + dz * dz;
                if (d < da) { b = a; db = da; a = k; da = d; }
                else if (d < db) { b = k; db = d; }
            }
            for (int q = 0; q < 2; q++) {
                int k = q == 0 ? a : b, o = (j * LW + i) * 8 + q * 4;
                if (k < 0) continue;
                System.arraycopy(l, k, lamps, o, 3);
                lamps[o + 3] = 1f;
            }
        }
    }

    private void ground() {
        float[] h = new float[GW * GH], sea = new float[GW * GH], dry = new float[GW * GH];
        for (int j = 0; j < GH; j++) for (int i = 0; i < GW; i++) {
            float x = GX + i + 0.5f, z = GZ + j + 0.5f, y = Land.ground(x, z);
            for (int k = 0; k < Land.STACKS.length; k++) {
                float[] s = Land.STACKS[k];
                float dx = x - s[0], dz = z - s[1], in = s[2] * 0.95f - (float) Math.sqrt(dx * dx + dz * dz);
                if (in > -4f) y = Math.max(y, in > 0f ? 3f : y * Math.min(1f, -in / 4f) - 1.3f);
            }
            if (Math.abs(x) < Land.SLIP && z > Land.SLIP_END && z < Land.PARAPET) y = Math.max(y, Land.slip(z));
            int o = j * GW + i;
            h[o] = y;
            sea[o] = y > 0f ? 0f : 1e6f;
            dry[o] = y > 0f ? 1e6f : 0f;
        }
        spread(sea);
        spread(dry);
        ground = ByteBuffer.allocateDirect(GW * GH * 8).order(ByteOrder.nativeOrder()).asFloatBuffer();
        for (int o = 0; o < h.length; o++) ground.put(h[o]).put(sea[o] > 0f ? sea[o] : -Math.min(dry[o], 50f));
        ground.flip();
    }

    /** Meters out from the water's edge; under 0, on land. */
    float out(float x, float z) {
        float u = Math.max(0f, Math.min(GW - 1.001f, x - GX - 0.5f)), v = Math.max(0f, Math.min(GH - 1.001f, z - GZ - 0.5f));
        int i = (int) u, j = (int) v, o = (j * GW + i) * 2 + 1;
        float f = u - i, g = v - j;
        return Noise.mix(Noise.mix(ground.get(o), ground.get(o + 2), f), Noise.mix(ground.get(o + GW * 2), ground.get(o + GW * 2 + 2), f), g);
    }

    /** From 0s and far-offs, how far every dot is from the nearest 0. */
    private static void spread(float[] d) {
        float s = 1.4142f;
        for (int j = 0; j < GH; j++) for (int i = 0; i < GW; i++) {
            int o = j * GW + i;
            if (i > 0) d[o] = Math.min(d[o], d[o - 1] + 1f);
            if (j > 0) {
                d[o] = Math.min(d[o], d[o - GW] + 1f);
                if (i > 0) d[o] = Math.min(d[o], d[o - GW - 1] + s);
                if (i < GW - 1) d[o] = Math.min(d[o], d[o - GW + 1] + s);
            }
        }
        for (int j = GH - 1; j >= 0; j--) for (int i = GW - 1; i >= 0; i--) {
            int o = j * GW + i;
            if (i < GW - 1) d[o] = Math.min(d[o], d[o + 1] + 1f);
            if (j < GH - 1) {
                d[o] = Math.min(d[o], d[o + GW] + 1f);
                if (i > 0) d[o] = Math.min(d[o], d[o + GW - 1] + s);
                if (i < GW - 1) d[o] = Math.min(d[o], d[o + GW + 1] + s);
            }
        }
    }

    /** Rings round the eye, close together near it, far apart far off. */
    private void water() {
        float[] r = new float[400], gap = new float[400];
        int n = 0;
        float at = 0.25f;
        while (at < 8000f) {
            float g = Math.max(0.34f, at * 0.034f);
            r[n] = at;
            gap[n++] = g;
            at += g;
        }
        waterOut = n;
        water = ByteBuffer.allocateDirect(n * waterRound * 12).order(ByteOrder.nativeOrder()).asFloatBuffer();
        for (int k = 0; k < n; k++) for (int i = 0; i < waterRound; i++) {
            double a = 2 * Math.PI * (i + 0.5 * (k & 1)) / waterRound;
            water.put((float) (r[k] * Math.cos(a))).put((float) (r[k] * Math.sin(a))).put(gap[k]);
        }
        water.flip();
    }

    /** The innermost rings whole, then wedge after wedge out to the horizon, so only those ahead are drawn. */
    ByteBuffer waterOrder() {
        ByteBuffer b = ByteBuffer.allocateDirect((waterOut - 1) * waterRound * 24).order(ByteOrder.nativeOrder());
        for (int k = 0; k < waterIn; k++) for (int i = 0; i < waterRound; i++) patch(b, k, i);
        for (int i = 0; i < waterRound; i++) for (int k = waterIn; k + 1 < waterOut; k++) patch(b, k, i);
        b.flip();
        return b;
    }

    private void patch(ByteBuffer b, int k, int i) {
        int a = k * waterRound + i, c = k * waterRound + (i + 1) % waterRound, d = a + waterRound, e = c + waterRound;
        b.putInt(a).putInt(c).putInt(e).putInt(a).putInt(e).putInt(d);
    }
}
