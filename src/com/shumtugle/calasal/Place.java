package com.shumtugle.calasal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Everything that stands still, put together once, away from the drawing. */
final class Place {
    // the picture of the ground: its corner, its size in meters and in dots
    static final float GX = -850f, GZ = -400f;
    static final int GW = 1218, GH = 512;
    // how wide the pieces are that the scenery is cut into
    static final float CELL = 30f, STREETS = 60f;
    Mesh rinkside, ice, puck, rinkGate, tree, treeFar, treeLast, cypress, cypressFar, cypressLast, pine, pineFar, pineLast, stream, town, townNear, townFar, rocks, rocksFar, land, walls, over, cast, fall, body, bar, ball, room, cage, gate, buoy, bush, bushFar, tuft;
    /** The rider's hands on the bar, the left, the right. */
    final Mesh[] hands = new Mesh[2];
    Mesh upper;
    final Mesh[] palm = new Mesh[3], palmFar = new Mesh[3], palmLast = new Mesh[3];
    final float[][] palms = new float[3][];
    float[] bushes, tufts, trees, cypresses, pines;
    /** The two street lamps nearest to each piece of the town, four numbers each: where its light is, how much there is of it. */
    float[] lamps;
    static final float LX = -440f, LZ = 0f, LC = 4f;
    static final int LW = 164, LH = 134;
    FloatBuffer ground, water;
    int waterRound = 256, waterOut, waterIn = 13;
    /** The skeleton's motions, given before the building; and the figure on it. */
    Moves moves;
    Brum brum, brumFar;
    /** Who waits at the vets' door: the vet, the puppy's own. */
    final Folk[] folk = new Folk[2];
    /** The vets' door: its two leaves. */
    final Mesh[] leaf = {Town.leaf(1f), Town.leaf(-1f)};
    /** Freedie's own door, two leaves of it; the panes of that house. */
    final Mesh[] own = {Home.leaf(1f), Home.leaf(-1f)};
    final Mesh[] panes = new Mesh[4];
    /** The green one at home; its book. */
    Brum host;
    /** The black one that plays on the ice. */
    Brum rival;
    final Mesh read = Host.open();
    /** The plate by it: with the one name, and with the other over it. */
    /** A street lamp: whole and burning, its post, its glass dark and burning; a glass off its post, a crate of them; one's own steering wheel, a key. */
    Mesh lampWhole, lampFar, lampPost, lampDark, lampLit, lampPane, crate, rim, key, cabin;
    /** All the lamps, as many of one; which of them each light on the map is. */
    float[] posts;
    int[] whose;
    final Mesh[] plate = {Plate.of(false), Plate.of(true)};
    /** Those who run and cannot stop; the board on a brow, alight there, gone out by itself; the streets they run. */
    Brum[] runners;
    /** The helicopter from near by and from afar, its blades; a sheet of drawing paper, the folder. */
    Mesh copter, copterFar, blades, tailBlades, paper, boards;
    final Mesh[] board = {Brum.board(true, false), Brum.board(false, true)};
    Streets streets;
    /** Every way there is on foot, for the signs that lead. */
    Paths paths;
    Pup pup;
    /** Those who live here. */
    Crowd crowd;
    /** The concert hall within; what moves in its board: pieces of wire, dead and alive, the plate under them, a lamp, the feed, the handle; a fuse. Who sits there, by their looks, near and far; she who plays. */
    Mesh odeon, socket, feed, lever, fuse;
    final Mesh[][] wire = new Mesh[4][2];
    final Mesh[] spark = new Mesh[2];
    Mesh[][] listeners;
    Mesh[] plays;
    /** Those on the benches of the ice hall, by their looks: sitting, and up; the same two from afar. */
    Mesh[][] onlookers;
    Mesh[] gulls;
    Mesh tile;
    /** Those of the club from afar. */
    Mesh[][] runnersFar;
    /** The traffic: how it goes, the bodies from near and from afar, the wheels of each kind for either side, a barrier's arm. */
    Cars cars;
    final Mesh[] car = new Mesh[Cars.KINDS.length], carFar = new Mesh[Cars.KINDS.length], glass = new Mesh[Carriage.DIMS.length], wheel = new Mesh[Carriage.DIMS.length * 2];
    Mesh arm, post;
    /** Who drives the one on duty, and the same of one piece for afar; those who drive the other pickups. */
    Brum driver;
    Mesh driverFar;
    private final Mesh[][] atWheel = new Mesh[Cars.KINDS.length][];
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

    /** A car with its wheels on, all of one piece: for afar. */
    private Mesh shod(Mesh body, int kind) {
        float[] m = Carriage.DIMS[kind];
        Mesh[] all = {body, null, null, null, null};
        for (int k = 0; k < 4; k++) {
            float[] at = new float[16];
            M4.place(at, (k % 2 == 0 ? 1f : -1f) * Carriage.track(kind), m[5], k < 2 ? -m[4] : m[4], 0f, 0f, 0f);
            all[k + 1] = Carriage.wheel(m[5], k % 2 == 0 ? 1 : -1, false).put(at);
        }
        return Mesh.join(all);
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
                hands[0] = Rig.hand(-1);
                hands[1] = Rig.hand(1);
                upper = Rig.upper();
                if (moves != null) {
                    brum = new Brum(moves, 0.8f);
                    brumFar = new Brum(moves, 0.42f);
                    for (int i = 0; i < 2; i++) folk[i] = new Folk(moves, i);
                    driver = new Brum(moves, 0.5f, 1f, Brum.PLUM);
                    host = new Brum(moves, 0.5f, Brum.SIZE, Brum.GREEN);
                    rival = new Brum(moves, 0.42f, Brum.SIZE, Brum.SLATE, true);
                    for (int i = 0; i < Cars.KINDS.length; i++) if (Cars.KINDS[i].length > 2) {
                        Mesh[] two = {null, Brum.far(Cars.KINDS[i][2])};
                        if (i != Cars.LOOKS) {
                            Brum b = new Brum(moves, 0.12f, 1f, Cars.KINDS[i][2]);
                            Duty.sit(moves, 0f, 0f, 0f, 0f, b.q, b.p);
                            b.set(Carriage.SEAT_X, Carriage.SEAT_Y, Carriage.SEAT_Z, 0f);
                            two[0] = b.whole();
                        }
                        if (i == Cars.LOOKS) driverFar = two[1]; else atWheel[i] = two;
                    }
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
                for (int i = 0; i < car.length; i++) {
                    car[i] = Carriage.build(Cars.KINDS[i][0], Cars.KINDS[i][1], true);
                    carFar[i] = Carriage.build(Cars.KINDS[i][0], Cars.KINDS[i][1], false);
                }
                for (int i = 0; i < glass.length; i++) glass[i] = Carriage.glass(i);
                for (int i = 0; i < wheel.length; i++) wheel[i] = Carriage.wheel(Carriage.DIMS[i / 2][5], i % 2 == 0 ? 1 : -1);
                for (int i = 0; i < car.length; i++) carFar[i] = shod(carFar[i], Cars.KINDS[i][0]);
                arm = Carriage.arm();
                post = Carriage.post();
                cars = new Cars();
                gate = Hall.gate();
                copter = Copter.build(true);
                copterFar = Copter.build(false);
                blades = Copter.blades(false);
                tailBlades = Copter.blades(true);
                paper = Folder.paper();
                lampPost = Lamps.post();
                lampLit = Lamps.glass(true);
                lampDark = Lamps.glass(false);
                lampWhole = Mesh.join(new Mesh[]{lampPost, lampLit});
                lampFar = Lamps.far();
                lampPane = Lamps.pane();
                crate = Glass.box();
                rim = Carriage.rim();
                cabin = Carriage.cabin();
                key = Garage.key();
                rinkside = Arena.boards();
                ice = Arena.ice();
                puck = Arena.puck();
                rinkGate = Arena.leaf();
                boards = Folder.boards();
                for (int k = 0; k < 4; k++) for (int e = 0; e < 2; e++) wire[k][e] = Odeon.piece(k, e == 1);
                socket = Odeon.plate();
                feed = Odeon.feed();
                lever = Odeon.lever();
                fuse = Odeon.fuse();
                for (int e = 0; e < 2; e++) spark[e] = Odeon.lamp(e == 1);
                ground();
                water();
                ready(0.15f);
            }
        };
        Mesh[] t = Town.build();
        Cape.lay(t[0]);
        town = t[0].cut(STREETS);
        townNear = t[1].cut(CELL);
        townFar = t[2].cut(CELL);
        stream = t[3].cut(STREETS);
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
        Hand runs = moves == null ? null : new Hand("runners") {
            void work() {
                Brum[] b = new Brum[Hunt.MANY];
                for (int i = 0; i < b.length; i++) b[i] = new Brum(moves, 0.17f, Brum.SIZE, Hunt.CLAY[i]);
                runnersFar = new Mesh[b.length][];
                for (int i = 0; i < b.length; i++) {
                    runnersFar[i] = new Mesh[b[i].on.length];
                    for (int k = 0; k < b[i].on.length; k++) if (b[i].on[k] != null) runnersFar[i][k] = b[i].on[k].coarse(0.055f);
                }
                runners = b;
            }
        };
        land = land().cut(CELL);
        ready(0.1f);
        for (int k = 0; k < 3; k++) {
            palm[k] = Plants.palm(k * 7 + 3, 7.4f + k * 0.9f, false);
            palmFar[k] = Plants.palm(k * 7 + 3, 7.4f + k * 0.9f, true);
            palmLast[k] = Plants.palmLast(k * 7 + 3, 7.4f + k * 0.9f);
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
        cypress = Plants.cypress(3, 0);
        cypressFar = Plants.cypress(3, 1);
        cypressLast = Plants.cypress(3, 2);
        cypresses = new float[Quarter.CYPRESSES.size() * 8];
        for (int i = 0; i < Quarter.CYPRESSES.size(); i++) {
            float[] a = Quarter.CYPRESSES.get(i);
            System.arraycopy(new float[]{a[0], a[1], a[2], i * 1.9f, a[3], 0.1f * Noise.hash(i, 5, 2), i * 2.3f, 0f}, 0, cypresses, i * 8, 8);
        }
        pine = Plants.pine(6, 0);
        pineFar = Plants.pine(6, 1);
        pineLast = Plants.pine(6, 2);
        pines = new float[Cape.PINES.size() * 8];
        for (int i = 0; i < Cape.PINES.size(); i++) {
            float[] a = Cape.PINES.get(i);
            System.arraycopy(new float[]{a[0], a[1], a[2], i * 2.1f, a[3], 0.1f * Noise.hash(i, 5, 3), i * 1.3f, 0f}, 0, pines, i * 8, 8);
        }
        lamps();
        posts = new float[Lamps.ALL.size() * 8];
        for (int i = 0; i < Lamps.ALL.size(); i++) {
            Lamps.One a = Lamps.ALL.get(i);
            System.arraycopy(new float[]{a.x, a.y, a.z, i * 0.7f, 1f, 0f, 0f, 0f}, 0, posts, i * 8, 8);
        }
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
        if (runs != null) runs.done();
        streets = new Streets();
        paths = new Paths();
        panes[0] = Home.panes();
        panes[1] = Loft.panes();
        panes[2] = Council.panes();
        panes[3] = Odeon.panes();
        odeon = Odeon.build();
        gulls = Gulls.build();
        tile = Aloft.tile();
        if (crowd != null) {
            onlookers = new Mesh[Benches.LOOKS.length][];
            for (int i = 0; i < onlookers.length; i++) onlookers[i] = Benches.both(new Folk(moves, Folk.TOWN, Benches.LOOKS[i]), moves, i % 3);
        }
        if (crowd != null) {
            listeners = new Mesh[Odeon.LOOKS.length][];
            for (int i = 0; i < listeners.length; i++) listeners[i] = Odeon.sits(new Folk(moves, Folk.TOWN, Odeon.LOOKS[i]), moves);
            plays = Odeon.plays(moves);
        }
        if (crowd != null) for (int i = 0; i < Cars.PEOPLE.length; i++) atWheel[i] = crowd.driving(moves, Cars.PEOPLE[i], Carriage.seat(Cars.KINDS[i][0]));
        for (int i = 0; i < atWheel.length; i++) if (atWheel[i] != null) {
            car[i] = Mesh.join(new Mesh[]{car[i], atWheel[i][0]});
            carFar[i] = Mesh.join(new Mesh[]{carFar[i], atWheel[i][1]});
        }
        took = (System.nanoTime() - from) / 1e9f;
        done = true;
    }

    private Mesh land() {
        Mesh m = new Mesh();
        sheet(m, Land.CAPE - 2f, 160f, 378, -78f, -17.4f, 62, false);
        Cape.land(m);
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
            if (x > MX0 + 1f && x < MX1 - 1f && z < MZ1 - 1f) y -= 2.5f;
            else if (z < 53f && x < Land.STREET_END) y -= 0.6f;
            else if (x > -190f && x < 94f && z < 208f) y -= 1.6f;
            m.corner(x, y, z, country(x - 4f, z) - country(x + 4f, z), 8f, country(x, z - 4f) - country(x, z + 4f), x, z);
        }
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int a = base + j * (n + 1) + i, d = a + n + 1;
            // where a finer net is laid
            float x = -1500f + 3000f * (i + 0.5f) / n, t = (j + 0.5f) / h;
            if (x > MX0 && x < MX1 && 47.5f + 1500f * t * t < MZ1 || Land.cape(x, 47.5f + 1500f * t * t)) continue;
            m.tri(a, d, d + 1);
            m.tri(a, d + 1, a + 1);
        }
        near(m);
        // the shore farther east, where no one goes: from the water up to the hills
        n = 20;
        h = 12;
        base = m.verts;
        for (int j = 0; j <= h; j++) for (int i = 0; i <= n; i++) {
            float x = -1500f + (Cape.FAR + 1500f) * i / n, z = -100f + 147.5f * j / h, y = shore(x, z);
            m.corner(x, y, z, shore(x - 4f, z) - shore(x + 4f, z), 8f, shore(x, z - 4f) - shore(x, z + 4f), x, z);
        }
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int a = base + j * (n + 1) + i, d = a + n + 1;
            m.tri(a, d, d + 1);
            m.tri(a, d + 1, a + 1);
        }
    }

    /** What the coarse net makes of the land between its knots. */
    static float coarse(float x, float z) {
        int row = Math.min(43, (int) (44f * (float) Math.sqrt(Math.max(0f, z - 47.5f) / 1500f) + 0.001f));
        float a = -1500f + 25f * (float) Math.floor((x + 1500.001f) / 25f), k = (x - a) / 25f, z0 = 47.5f + 1500f * row * row / 1936f, z1 = 47.5f + 1500f * (row + 1) * (row + 1) / 1936f, f = (z - z0) / (z1 - z0);
        return Noise.mix(Noise.mix(country(a, z0), country(a + 25f, z0), k), Noise.mix(country(a, z1), country(a + 25f, z1), k), f);
    }

    static float shore(float x, float z) { return Noise.mix(Land.beach(x, Math.min(z, Land.PARAPET)), country(x, 47.5f), Noise.step(-30f, 47.5f, z)); }

    // where the hills near the town are laid closer: from the coarse net's own lines to its own lines
    private static final float MX0 = -475f, MX1 = 250f, MZ0 = 47.5f, MZ1 = 47.5f + 1500f * 26f * 26f / 44f / 44f;

    /** The hills round the town: a net of six meters, none where the fine ground is laid, a hair under it at its edge. */
    private void near(Mesh m) {
        int n = 122, h = 84, base = m.verts;
        boolean[] on = new boolean[(n + 1) * (h + 1)];
        for (int j = 0; j <= h; j++) for (int i = 0; i <= n; i++) {
            float x = MX0 + (MX1 - MX0) * i / n, z = MZ0 + (MZ1 - MZ0) * j / h, y = country(x, z);
            on[j * (n + 1) + i] = Ways.laid(x, z) && Ways.laid(x - 2f, z) && Ways.laid(x + 2f, z) && Ways.laid(x, z - 2f) && Ways.laid(x, z + 2f);
            float by = Ways.beside(x, z);
            if (by < 60f || x > -204f && z < 222f) y -= 0.12f;
            // along its edge it keeps to the coarse net's straight lines, so that no light comes through between the two
            if (j == h) {
                float a = -1500f + 25f * (float) Math.floor((x + 1500.001f) / 25f), k = (x - a) / 25f;
                y = country(a, z) * (1f - k) + country(a + 25f, z) * k;
            } else if (i == 0 || i == n) {
                int row = Math.min(25, (int) (44f * (float) Math.sqrt((z - 47.5f) / 1500f) + 0.001f));
                float z0 = 47.5f + 1500f * row * row / 1936f, z1 = 47.5f + 1500f * (row + 1) * (row + 1) / 1936f, k = (z - z0) / (z1 - z0);
                y = country(x, z0) * (1f - k) + country(x, z1) * k;
            }
            m.corner(x, y, z, country(x - 3f, z) - country(x + 3f, z), 6f, country(x, z - 3f) - country(x, z + 3f), x, z);
        }
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            int o = j * (n + 1) + i, a = base + o, d = a + n + 1;
            if (on[o] && on[o + 1] && on[o + n + 1] && on[o + n + 2]) continue;
            m.tri(a, d, d + 1);
            m.tri(a, d + 1, a + 1);
        }
    }

    /** The hill of the old town, west of the upper one. */
    private static float oldTown(float x, float z) {
        float dx = (x - 196f) / 78f, dz = (z - 246f) / 70f, d = dx * dx + dz * dz;
        return d > 1.85f ? 0f : 41f * ((float) Math.exp(-d) - 0.157f);
    }

    /** The lie of the land all round: the town's hill, and the mountains it leans on. */
    static float country(float x, float z) {
        float up = Noise.step(190f, 980f, z), side = Noise.step(200f, 520f, Math.abs(x + 50f));
        float r = Noise.ridge(x / 330f, 4.4f, z / 330f, 4), f = Noise.fbm(x / 90f, 7.1f, z / 90f, 4), out = Math.max(Noise.step(215f, 330f, z), side * Noise.step(47f, 150f, z));
        // by the town's own streets it is as they are
        float wild = x > -520f && x < 300f && z < 600f ? Noise.step(50f, 112f, Ways.beside(x, z)) : 1f;
        // round the bay behind the cape they stand back
        float calm = x < -430f && z < 420f ? Noise.mix(1f, Noise.step(60f, 300f, (float) Math.hypot(x + 675f, (z - 105f) * 0.85f)), Noise.step(-430f, -500f, x)) : 1f;
        wild *= 0.1f + 0.9f * calm;
        float h = Land.WALK + (0.12f + 0.88f * calm) * (Ways.slope(x, Math.min(z, 620f)) - Land.WALK) + oldTown(x, z) * wild + wild * ((200f * up * (0.35f + r) + 14f * f) * out + 30f * side * Noise.step(47f, 150f, z) * (0.6f + r));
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
        whose = new int[LW * LH * 2];
        java.util.Arrays.fill(whose, -1);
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
                whose[o / 4] = k / 3;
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
        // the first of them is a point: waves lean aside, and with them whatever is left open in the middle
        int n = 1;
        gap[0] = 0.34f;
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
