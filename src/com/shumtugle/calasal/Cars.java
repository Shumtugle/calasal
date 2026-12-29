package com.shumtugle.calasal;

/**
 * The traffic. Two rings, one inside the other, up the avenue, over the bridge to the terrace, down to
 * the shore and back along it; and three in the upper town, round the two blocks either side of the
 * boulevard, and the other way round both, no two ever on one lane. Each car keeps to the right. They brake before whoever is in the way,
 * sound the horn when it lasts, and in the end go round. One may stand on a roof: the car goes on.
 */
final class Cars {
    /** How many go round each ring; where the first of them is among all. */
    static final int[] COUNT = {9, 9, 5, 3, 7}, FROM = {0, 9, 18, 23, 26};
    private static final float CRUISE = 10.5f, SLOW = 4.2f, PICK = 2.2f, BRAKE = 5.5f, SEE = 26f;
    /** The colour of the one on duty. */
    static final int DUTY = 0xD9992E;
    /** The colour of one's own. */
    static final int MINE = 0x2C8A82;
    /** A kind, a colour, whose clay sits at a pickup's wheel. */
    static final int[][] KINDS = {{Carriage.SEDAN, 0x1F2C47}, {Carriage.SMALL, 0x8C9C86}, {Carriage.VAN, 0xA03A28}, {Carriage.HATCH, 0x74202A}, {Carriage.TAXI, 0x1E1E22}, {Carriage.SMALL, 0xC2963F}, {Carriage.HATCH, 0xC2B8A0}, {Carriage.SEDAN, 0x5B6C66}, {Carriage.SMALL, 0x9A4632}, {Carriage.PICKUP, 0x4F6874, Brum.PLUM}, {Carriage.PICKUP, 0x75493A, Brum.SLATE}, {Carriage.PICKUP, DUTY, Brum.PLUM}, {Carriage.PICKUP, MINE}};
    /** Who of the town drives the ones that are not pickups. */
    static final int[] PEOPLE = {10, 5, 2, 8, 6, 4, 9, 11, 5};
    /** How many of those are in the traffic; the last is the one on duty, by itself. */
    static final int LOOKS = KINDS.length - 2, OWN = KINDS.length - 1;

    /** One of the two ways round: a place every meter, closed; how fast one may go there. */
    static final class Ring {
        float[] x, z, y, yaw, fast;
        int n;

        /** A place so far along, so far to the left of it: x, y, z, the way, into o. */
        void at(float s, float left, float[] o) {
            s = ((s % n) + n) % n;
            int i = (int) s, j = (i + 1) % n;
            float k = s - i, turn = (float) Math.IEEEremainder(yaw[j] - yaw[i], 2 * Math.PI);
            o[3] = yaw[i] + turn * k;
            o[0] = x[i] + (x[j] - x[i]) * k - left * M4.cos(o[3]);
            o[1] = y[i] + (y[j] - y[i]) * k;
            o[2] = z[i] + (z[j] - z[i]) * k - left * M4.sin(o[3]);
        }
    }

    static final class Car {
        Ring ring;
        /** Which of the rings that is. */
        int of;
        /** Goes its own way, not with the traffic. */
        boolean duty;
        int kind, look;
        /** Where it is, how it lies; its wheels' turn, how far they are turned aside. */
        float x, y, z, yaw, pitch, roll, spin, steer;
        float s, v, aside, dip;
        float wantAside;
        /** How the ground lies under it, along it and across. */
        float was, lean, dipV;
        private float met, wait, horned;
        private boolean trodden;
        final float[][] solid = {{0f, 0f, 0f, 0f, 0f, -99f, 0f, 1f, 0f, 0f, 0f}, {0f, 0f, 0f, 0f, 0f, -99f, 0f, 1f, 0f, 0f, 0f}, {0f, 0f, 0f, 0f, 0f, -99f, 0f, 1f, 0f, 0f, 0f}};
    }

    final Ring[] rings = new Ring[COUNT.length];
    /** All of them; after them the one on duty, and one's own. */
    static final int MANY = 33;
    final Car[] all = new Car[MANY + 2];
    /** The barriers cars alone go through: x, y, z, the way across the road, half its breadth; how far each is up. */
    static final float[][] BARS = new float[2][];
    final float[] up = new float[2];
    final Duty duty;
    final Truck truck;
    /** Freedie taken along by one of them. */
    final Fare fare = new Fare(this);
    /** For the ear: the nearest one's noise, from which side; how many times a horn was sounded. */
    float loud, pan;
    int horns;
    World w;
    /** Where along each ring the barriers stand. */
    private final float[] gate = new float[4];
    private final float[] o = new float[4];

    Cars() {
        rings[0] = ring(false);
        rings[1] = ring(true);
        upper();
        for (int g = 0, i = 0; g < rings.length; g++) for (int k = 0; k < COUNT[g]; k++, i++) {
            Car c = all[i] = new Car();
            c.ring = rings[g];
            c.of = g;
            c.look = (i * 4 + g) % LOOKS;
            c.kind = KINDS[c.look][0];
            c.s = c.ring.n * (k + 0.35f * Noise.hash(i, 3, 5)) / COUNT[g];
            c.v = 8f;
            place(c, 0.02f);
        }
        all[MANY] = new Car();
        duty = new Duty(this, all[MANY]);
        all[MANY + 1] = new Car();
        truck = new Truck(this, all[MANY + 1]);
        float[] p = new float[4];
        BARS[0] = new float[]{Land.EAST - 1f, Land.STREET, 0f, 1.5708f, Land.ROAD};
        Ways.at(Ways.DOWN, 38.8f, p);
        BARS[1] = new float[]{p[0], Ways.hill(p[0], p[1]) - Land.WALK + Land.STREET, p[1], (float) Math.atan2(p[2], -p[3]), Ways.HALF[Ways.DOWN]};
        for (int k = 0; k < 4; k++) {
            Ring g = rings[k / 2];
            float best = 1e9f;
            for (int i = 0; i < g.n; i++) {
                float dx = g.x[i] - BARS[k % 2][0], dz = g.z[i] - BARS[k % 2][2], d = dx * dx + dz * dz;
                if (d < best) { best = d; gate[k] = i; }
            }
        }
    }

    // ---- the ways round ----

    private static Ring ring(boolean back) {
        // the avenue up, the third street and the bridge east, down to the sea, along it west; or all of it the other way
        float[] o = new float[1];
        Ways.from(Ways.THIRD, -36f, 142f, o);
        float third = o[0];
        Ways.from(Ways.AVENUE, -36f, 142f, o);
        float avenue = o[0];
        Ways.from(Ways.AVENUE, -1f, 5f, o);
        float foot = o[0], r = 8.5f;
        int[] line = {Ways.AVENUE, Ways.THIRD, Ways.BRIDGE, Ways.DOWN, -1};
        float[] from = {foot + r - 5f, third - r, 0f, r, -297f + r + 3f}, to = {avenue - r, 0f, Ways.length(Ways.BRIDGE) - r, Ways.length(Ways.DOWN) - r - 1f, -1f - r - 3f}, lane = {1.9f, 1.45f, 1.45f, 1.45f, 2.7f};
        return round(line, from, to, lane, back);
    }

    /** The three rings of the upper town: round the western block and the eastern, always to the right; and round both, always to the left. */
    private void upper() {
        float up = at(Ways.BOULEVARD, -36f, 342f), top = at(Ways.BOULEVARD, 6f, 414f), over = at(Ways.UPPER, -36f, 342f), east = at(Ways.UPPER, -96f, 327f), by = at(Ways.GATES, 6f, 414f), end = Ways.length(Ways.GATES), r = 11f, b = 3f, u = 2.5f, g = 2f;
        rings[2] = round(new int[]{Ways.GATES, Ways.BOULEVARD, Ways.UPPER}, new float[]{8f, top - r, over - r}, new float[]{by - r, up + r, 8f}, new float[]{g, b, u}, false);
        rings[3] = round(new int[]{Ways.BOULEVARD, Ways.GATES, Ways.UPPER}, new float[]{up + r, by + r, east - 9f}, new float[]{top - r, end - 9f, over + r}, new float[]{b, g, u}, false);
        rings[4] = round(new int[]{Ways.UPPER, Ways.GATES}, new float[]{9f, end - 10f}, new float[]{east - 10f, 9f}, new float[]{u, g}, false);
    }

    private static float at(int line, float x, float z) {
        float[] o = new float[1];
        Ways.from(line, x, z, o);
        return o[0];
    }

    /** A closed way along pieces of streets, one after another, each in its own lane: from where on each to where; or the other way. */
    private static Ring round(int[] line, float[] from, float[] to, float[] lane, boolean back) {
        java.util.ArrayList<float[]> l = new java.util.ArrayList<float[]>();
        float[] p = new float[4];
        java.util.ArrayList<float[][]> parts = new java.util.ArrayList<float[][]>();
        for (int k = 0; k < line.length; k++) {
            float len = Math.abs(to[k] - from[k]);
            int n = Math.round(len);
            float[][] part = new float[n + 1][];
            for (int i = 0; i <= n; i++) {
                float s = from[k] + (to[k] - from[k]) * i / n, g = Math.signum(to[k] - from[k]) * (back ? -1f : 1f);
                if (line[k] >= 0) Ways.at(line[k], s, p); else { p[0] = s; p[1] = 0f; p[2] = 1f; p[3] = 0f; }
                // its right is where its way, turned, looks
                float dx = p[2] * g, dz = p[3] * g;
                part[back ? n - i : i] = new float[]{p[0] - dz * lane[k], p[1] + dx * lane[k], dx, dz};
            }
            if (back) parts.add(0, part); else parts.add(part);
        }
        for (int k = 0; k < parts.size(); k++) {
            float[][] a = parts.get(k), b = parts.get((k + 1) % parts.size());
            for (int i = 0; i < a.length; i++) l.add(a[i]);
            // round the corner: a curve from one straight's end to the next one's beginning, by where they would meet
            float[] e = a[a.length - 1], f = b[0];
            float cross = e[2] * f[3] - e[3] * f[2], gap = (float) Math.hypot(f[0] - e[0], f[1] - e[1]);
            float mx = (e[0] + f[0]) * 0.5f, mz = (e[1] + f[1]) * 0.5f;
            if (Math.abs(cross) > 0.2f) {
                float t = ((f[0] - e[0]) * f[3] - (f[1] - e[1]) * f[2]) / cross;
                mx = e[0] + e[2] * t;
                mz = e[1] + e[3] * t;
            }
            int n = Math.max(1, Math.round(gap * 1.1f));
            for (int i = 1; i < n; i++) {
                float u = i / (float) n, v = 1f - u;
                l.add(new float[]{v * v * e[0] + 2 * u * v * mx + u * u * f[0], v * v * e[1] + 2 * u * v * mz + u * u * f[1]});
            }
        }
        return lay(l, 0f);
    }

    /** A closed way through some places, laid out anew, a place every meter; no faster on it than so, 0, as cars go. */
    static Ring lay(java.util.ArrayList<float[]> l, float most) {
        int m = l.size();
        float all = 0f;
        float[] at = new float[m + 1];
        for (int i = 0; i < m; i++) {
            float[] a = l.get(i), b = l.get((i + 1) % m);
            all += Math.hypot(b[0] - a[0], b[1] - a[1]);
            at[i + 1] = all;
        }
        Ring g = new Ring();
        g.n = Math.round(all);
        g.x = new float[g.n];
        g.z = new float[g.n];
        g.y = new float[g.n];
        g.yaw = new float[g.n];
        g.fast = new float[g.n];
        int j = 0;
        for (int i = 0; i < g.n; i++) {
            float s = all * i / g.n;
            while (at[j + 1] < s) j++;
            float[] a = l.get(j), b = l.get((j + 1) % m);
            float k = (s - at[j]) / Math.max(1e-4f, at[j + 1] - at[j]);
            g.x[i] = a[0] + (b[0] - a[0]) * k;
            g.z[i] = a[1] + (b[1] - a[1]) * k;
        }
        for (int turn = 0; turn < 3; turn++) {
            float[] x = g.x.clone(), z = g.z.clone();
            for (int i = 0; i < g.n; i++) {
                int a = (i + g.n - 1) % g.n, b = (i + 1) % g.n;
                g.x[i] = 0.5f * x[i] + 0.25f * (x[a] + x[b]);
                g.z[i] = 0.5f * z[i] + 0.25f * (z[a] + z[b]);
            }
        }
        for (int i = 0; i < g.n; i++) {
            int a = (i + g.n - 2) % g.n, b = (i + 2) % g.n;
            g.yaw[i] = (float) Math.atan2(g.x[b] - g.x[a], -(g.z[b] - g.z[a]));
            g.y[i] = g.z[i] < 18f ? Land.STREET : Ways.hill(g.x[i], g.z[i]) - Land.WALK + Land.STREET;
        }
        for (int i = 0; i < g.n; i++) {
            float bend = Math.abs((float) Math.IEEEremainder(g.yaw[(i + 3) % g.n] - g.yaw[(i + g.n - 3) % g.n], 2 * Math.PI)) / 6f;
            g.fast[i] = Math.max(SLOW, Math.min(most > 0f ? most : CRUISE, (float) Math.sqrt(2.4f / Math.max(bend, 1e-3f))));
        }
        // slowed for a bend before it, not in it
        for (int i = 2 * g.n - 1; i >= 0; i--) {
            int a = i % g.n, b = (i + 1) % g.n;
            g.fast[a] = Math.min(g.fast[a], (float) Math.sqrt(g.fast[b] * g.fast[b] + 2f * 2.2f));
        }
        return g;
    }

    /** Whether a spot is in or right over a car's body. */
    boolean within(float x, float y, float z, float wide) {
        for (int i = 0; i <= all.length; i++) {
            Car c = i < all.length ? all[i] : duty.car;
            float dx = x - c.x, dz = z - c.z;
            if (dx * dx + dz * dz > 20f || y < c.y - 0.2f) continue;
            float[] d = Carriage.DIMS[c.kind];
            if (y < c.y + d[3] + wide && Math.abs(dx * M4.cos(c.yaw) + dz * M4.sin(c.yaw)) < d[1] + wide && Math.abs(dz * M4.cos(c.yaw) - dx * M4.sin(c.yaw)) < d[0] + wide) return true;
        }
        return false;
    }

    /** One who runs, X and Z, led round the cars it comes upon: aside in good time, never through. */
    void round(float[] at, float y, float wayX, float wayZ, float dt) {
        for (int i = 0; i <= all.length; i++) {
            Car c = i < all.length ? all[i] : duty.car;
            float dx = at[0] - c.x, dz = at[1] - c.z;
            if (dx * dx + dz * dz > 110f || Math.abs(y - c.y) > 1.5f) continue;
            float[] d = Carriage.DIMS[c.kind];
            float a = M4.cos(c.yaw), b = M4.sin(c.yaw), u = dx * a + dz * b, v = dz * a - dx * b, wide = d[1] + 0.62f, out = Math.abs(v) - d[0] - 0.5f;
            if (Math.abs(u) >= wide || out > 5.5f) continue;
            // only one that lies ahead
            float across = wayX * a + wayZ * b;
            if (out > 0f && (dx * wayX + dz * wayZ > 0f || Math.abs(across) > 0.6f)) continue;
            if (out <= 0f && Math.abs(across) > 0.5f && across * u < 0f) {
                // into its side: along it, and behind it
                at[0] -= b * dt * 7f + a * Math.min(0.3f, wide - Math.abs(u)) * -Math.signum(u);
                at[1] += a * dt * 7f + b * Math.min(0.3f, wide - Math.abs(u)) * Math.signum(u);
                continue;
            }
            float s = Math.abs(u) > 0.25f ? Math.signum(u) : Math.signum(c.aside + 0.01f), go = Math.min(wide - s * u, dt * (out > 0f ? 4.2f : 9f)) * s;
            at[0] += a * go;
            at[1] += b * go;
        }
    }

    // ---- on the way ----

    void update(float dt) {
        float px = w.x, pz = w.z, py = w.y;
        boolean storm = w.mood == World.STORM;
        // who stands on a roof goes with it
        Car under = null;
        float lu = 0f, lv = 0f, was = 0f;
        if (w.foot && w.feet.state == Foot.GROUND) for (int i = 0; i < all.length; i++) {
            Car c = all[i];
            if (Math.abs(c.x - px) + Math.abs(c.z - pz) > 7f) continue;
            float dx = px - c.x, dz = pz - c.z, u = dx * M4.cos(c.yaw) + dz * M4.sin(c.yaw), v = dz * M4.cos(c.yaw) - dx * M4.sin(c.yaw);
            float[] d = Carriage.DIMS[c.kind];
            boolean bed = c.kind == Carriage.PICKUP && Math.abs(u) < 0.95f && v > Carriage.BED_FROM - 0.2f && v < Carriage.BED_TO + 0.2f && py - c.y > Carriage.BED - 0.2f && py - c.y < Carriage.BED + 0.6f;
            if (bed || Math.abs(u) < d[1] + 0.15f && Math.abs(v) < d[0] + 0.15f && py - c.y > d[2] - 0.25f && py - c.y < d[3] + 0.25f) {
                under = c;
                lu = u;
                lv = v;
                was = c.yaw;
            }
        }
        loud *= (float) Math.exp(-dt * 4f);
        for (int i = 0; i < MANY; i++) {
            Car c = all[i], next = all[FROM[c.of] + (i - FROM[c.of] + 1) % COUNT[c.of]];
            Ring r = c.ring;
            float want = r.fast[(int) c.s % r.n] * (storm ? 0.82f : 1f), gap = ((next.s - c.s) % r.n + r.n) % r.n - Carriage.DIMS[c.kind][0] - Carriage.DIMS[next.kind][0];
            float dx = c.x - w.eyeX, dz = c.z - w.eyeZ, far = dx * dx + dz * dz, stop = gap - 3f;
            boolean blocked = false, nose = false;
            // who is in its way now, to be gone round
            float qx = px, qy = py, qz = pz;
            if (c != under && c != fare.car && w.foot && !truck.on()) {
                float d = clear(c, px, py, pz, 0.75f);
                // behind one who runs it leaves room for whoever films
                float room = w.speed > 2f ? 8.6f : 4.2f;
                if (d < stop) { stop = d - room; blocked = d < 9f && w.speed <= 2f; }
            }
            if (truck.there && Math.abs(truck.car.x - c.x) + Math.abs(truck.car.z - c.z) < 44f) for (int e = -1; e <= 1; e++) {
                Car m = truck.car;
                float mx = m.x + 1.9f * e * M4.sin(m.yaw), mz = m.z - 1.9f * e * M4.cos(m.yaw), d = clear(c, mx, m.y, mz, 1.0f);
                if (d < stop) { stop = d - 3.4f; blocked = d < 9f && Math.abs(truck.v) < 0.5f; nose = d < 2.6f && truck.drives() && Math.abs(truck.v) < 1.2f; qx = mx; qy = m.y; qz = mz; }
            }
            if (w.tale.pup != null && !w.tale.carried && w.tale.pup.y < c.y + 1f) {
                float d = clear(c, w.tale.pup.x, w.tale.pup.y, w.tale.pup.z, 0.35f);
                if (d < stop) { stop = d - 3.6f; blocked = d < 8f; }
            }
            // for those who run through the streets and look at nothing
            if (w.hunt.phase != Hunt.NONE) for (int k = 0; k < Hunt.MANY; k++) {
                Runaway a = w.hunt.all[k];
                if (a.state == Runaway.AWAY || Math.abs(a.x - c.x) + Math.abs(a.z - c.z) > 36f) continue;
                float d = clear(c, a.x, a.y, a.z, 0.5f);
                if (d < stop) stop = d - 3.4f;
            }
            Car y = duty.car;
            if (Math.abs(y.x - c.x) + Math.abs(y.z - c.z) < 44f) for (int e = -1; e <= 1; e++) {
                float d = clear(c, y.x + 1.9f * e * M4.sin(y.yaw), y.y, y.z - 1.9f * e * M4.cos(y.yaw), 1.0f);
                if (d < stop) stop = d - 2.6f;
            }
            if (y.v > 1f) {
                // where streets meet, it goes first
                for (int k = 0; k < duty.cross.length; k++) {
                    float ox = duty.cross[k][0], oz = duty.cross[k][1], mx = c.x - ox, mz = c.z - oz, hx = y.x - ox, hz = y.z - oz, mine = (float) Math.sqrt(mx * mx + mz * mz);
                    if (mine > 10f && mine < 30f && hx * hx + hz * hz < 30f * 30f && mx * M4.sin(c.yaw) - mz * M4.cos(c.yaw) < 0f) stop = Math.min(stop, mine - 11f);
                }
            }
            if (fare.holds(c)) stop = 0f;
            float back = duty.waited > 1.2f && c.v < 0.1f && Math.abs(y.x - c.x) + Math.abs(y.z - c.z) < 9f ? 1.3f : 0f;
            // nose to nose with who is new at the wheel: back a little, and to its own kerb
            if (nose && c.v < 0.4f) c.met += dt; else c.met = Math.max(0f, c.met - dt * 0.7f);
            if (c.met > 0.7f) {
                Car last = all[FROM[c.of] + (i - FROM[c.of] + COUNT[c.of] - 1) % COUNT[c.of]];
                if (((c.s - last.s) % r.n + r.n) % r.n - Carriage.DIMS[c.kind][0] - Carriage.DIMS[last.kind][0] > 1.6f && nose) back = 1.5f;
                c.met = Math.min(c.met, 2.2f);
                c.wantAside = -0.75f;
            }
            if (blocked && c.v < 0.4f) c.wait += dt; else if (!blocked) c.wait = Math.max(0f, c.wait - dt * 2f);
            c.horned += dt;
            // no barrier is raised for one with a rider on the roof
            if (c == under && c.of < 2) for (int k = 0; k < 2; k++) {
                float d = ((gate[c.of * 2 + k] - c.s) % r.n + r.n) % r.n;
                if (d < 60f) stop = Math.min(stop, Math.max(0f, d - Carriage.DIMS[c.kind][0] - 2.5f));
            }
            if (c.wait > 2.2f && c.horned > 4.5f && far < 3600f) { c.horned = 0f; horns++; }
            // waited long enough: round it, on the other side, if no one comes there
            if (c.wait > 5f && c.wantAside == 0f) {
                if (room(c, -0.75f, qx, qy, qz)) c.wantAside = -0.75f;
                else if (free(c, c.wait > 9f)) c.wantAside = side(c);
                if (c.wantAside != 0f) blocked = false;
            }
            if (c.wantAside != 0f && !blocked && !by(c, px, pz) && !(truck.there && by(c, truck.car.x, truck.car.z))) c.wantAside = 0f;
            want = Math.min(want, (float) Math.sqrt(Math.max(0f, 2f * BRAKE * 0.7f * stop)));
            if (c.wantAside != 0f || Math.abs(c.aside) > 0.3f) want = Math.min(want, Math.abs(c.wantAside - c.aside) > 0.5f ? 1.9f : 4.5f);
            float a = want > c.v ? PICK : -BRAKE;
            float v0 = c.v;
            c.v = want > c.v ? Math.min(want, c.v + PICK * dt) : Math.max(want, c.v - BRAKE * dt);
            c.aside += Math.max(-1.7f * dt, Math.min(1.7f * dt, c.wantAside - c.aside)) * Math.min(1f, Math.max(c.v, back));
            // nose to nose with it: a little back
            c.s = (c.s + c.v * dt - back * dt + r.n) % r.n;
            // what is on it presses it down on its springs; braking, it nods
            float load = c == under || c == fare.car && fare.on() ? 0.075f : 0f;
            if (c == under && !c.trodden) { c.dipV -= 0.9f; c.trodden = true; if (c.horned > 2f) { c.horned = 0f; horns++; } }
            if (c != under) c.trodden = false;
            c.dipV += ((-load - c.dip) * 120f - c.dipV * 9f) * dt;
            c.dip += c.dipV * dt;
            float acc = (c.v - v0) / Math.max(dt, 1e-3f);
            c.pitch += (0.0065f * acc - c.pitch) * Math.min(1f, dt * 5f);
            c.spin += c.v * dt / Carriage.DIMS[c.kind][5];
            place(c, dt);
            heard(c, dx, dz, far, dt);
        }
        duty.update(dt);
        heard(duty.car, duty.car.x - w.eyeX, duty.car.z - w.eyeZ, (duty.car.x - w.eyeX) * (duty.car.x - w.eyeX) + (duty.car.z - w.eyeZ) * (duty.car.z - w.eyeZ), dt);
        if (under != null) {
            float turn = (float) Math.IEEEremainder(under.yaw - was, 2 * Math.PI);
            w.x = under.x + lu * M4.cos(under.yaw) - lv * M4.sin(under.yaw);
            w.z = under.z + lu * M4.sin(under.yaw) + lv * M4.cos(under.yaw);
            w.yaw += turn;
            w.y = Solid.floor(w.x, w.z, w.y + 0.4f);
            if (under.v > 3f) w.hearts.drift(0.25f);
        }
        riding = under;
        fare.update(dt);
        for (int k = 0; k < 2; k++) {
            boolean one = false;
            for (int i = 0; i < MANY && !one; i++) one = all[i] != under && Math.abs(all[i].x - BARS[k][0]) + Math.abs(all[i].z - BARS[k][2]) < 17f;
            up[k] += Math.max(-0.7f * dt, Math.min(1.1f * dt, (one ? 1f : 0f) - up[k]));
        }
        movers();
    }

    private void heard(Car c, float dx, float dz, float far, float dt) {
        if (far < 60f * 60f) {
            float n = (0.25f + c.v / CRUISE) / (1f + (float) Math.sqrt(far) / 9f);
            if (n > loud) {
                loud += (n - loud) * Math.min(1f, dt * 8f);
                float d = (float) Math.sqrt(far) + 0.1f;
                pan = (dx * M4.cos(w.eyeYaw) + dz * M4.sin(w.eyeYaw)) / d;
            }
        }
    }

    /** Whether it is on the stretch behind the barriers, where only cars go. */
    boolean shut(Car c) {
        if (c.duty || c.of > 1) return false;
        int k = c.of * 2;
        float a = gate[k], b = gate[k + 1], n = c.ring.n, long1 = ((b - a) % n + n) % n, at = ((c.s - a) % n + n) % n;
        // the shorter of the two ways between them is the shut one
        return (long1 < n * 0.5f) == (at < long1);
    }

    /** The one whose roof is stood on; null, none. */
    Car riding;

    private int near;

    /** One's own, while one sits in it: it is in no way of its own. */
    private boolean mine(int i) { return i == MANY + 1 && (truck.on() || !truck.there); }

    /** What of it is solid now, for those close by. */
    private void movers() {
        int n = 0;
        for (int i = 0; i < all.length; i++) if (!mine(i) && Math.abs(all[i].x - w.x) + Math.abs(all[i].z - w.z) < 30f) n += all[i].kind == Carriage.PICKUP ? 3 : 2;
        float[][] l = Solid.MOVERS.length == n ? Solid.MOVERS : new float[n][];
        n = 0;
        for (int i = 0; i < all.length; i++) {
            Car c = all[i];
            if (mine(i) || Math.abs(c.x - w.x) + Math.abs(c.z - w.z) >= 30f) continue;
            l[n++] = c.solid[0];
            l[n++] = c.solid[1];
            if (c.kind == Carriage.PICKUP) l[n++] = c.solid[2];
        }
        Solid.MOVERS = l;
    }

    void place(Car c, float dt) {
        Ring r = c.ring;
        float a = Carriage.DIMS[c.kind][4];
        r.at(c.s + a, c.aside, o);
        float fx = o[0], fy = o[1], fz = o[2], fw = o[3];
        r.at(c.s - a, c.aside, o);
        float yaw = (float) Math.atan2(fx - o[0], -(fz - o[2]));
        c.x = (fx + o[0]) * 0.5f;
        c.z = (fz + o[2]) * 0.5f;
        c.y = (fy + o[1]) * 0.5f;
        c.steer = (float) Math.IEEEremainder(fw - yaw, 2 * Math.PI) * 1.2f;
        c.roll += (-0.02f * (float) Math.IEEEremainder(yaw - c.yaw, 2 * Math.PI) / Math.max(dt, 1e-3f) * Math.min(1f, c.v / 6f) - c.roll) * Math.min(1f, dt * 5f);
        c.yaw = yaw;
        c.was = (float) Math.atan2(fy - o[1], 2f * a);
        solids(c);
    }

    /** Its boxes put where it is. */
    void solids(Car c) {
        float yaw = c.yaw;
        float[] d = Carriage.DIMS[c.kind];
        for (int k = 0; k < 3; k++) {
            float[] b = c.solid[k];
            // the body, as high as its belt; the cabin on it; of a pickup, the frame with its bed, the cab, the bonnet
            b[0] = -(b[2] = d[1] * (k == 0 ? 0.98f : 0.80f));
            b[1] = k == 0 ? -d[0] : c.kind == Carriage.VAN ? -1.2f : -0.5f;
            b[3] = k == 0 ? d[0] : c.kind == Carriage.VAN ? d[0] : 1.25f;
            b[4] = c.y;
            b[5] = c.y + (k == 0 ? d[2] : d[3]) + c.dip;
            if (c.kind == Carriage.PICKUP) {
                b[0] = -(b[2] = k == 2 ? 0.80f : 0.97f);
                b[1] = k == 1 ? -1.10f : -d[0];
                b[3] = k == 0 ? d[0] : k == 1 ? Carriage.BED_FROM : -1.10f;
                b[5] = c.y + (k == 0 ? Carriage.BED : k == 1 ? d[3] : 1.36f) + c.dip;
            }
            b[7] = M4.cos(yaw);
            b[8] = M4.sin(yaw);
            b[9] = c.x;
            b[10] = c.z;
        }
    }

    /** How the ground lies under it, along it. */
    static float slope(Car c) { return c.was; }

    /** How far it may go before it touches one so wide, there; far, if it would not. */
    float clear(Car c, float px, float py, float pz, float r) {
        if (Math.abs(c.x - px) + Math.abs(c.z - pz) > SEE + 14f || py > c.y + 2.3f || py < c.y - 1.5f) return 99f;
        float half = Carriage.DIMS[c.kind][0], wide = Carriage.DIMS[c.kind][1] + r + 0.12f;
        for (float a = half * 0.4f; a < SEE; a += 1f) {
            c.ring.at(c.s + a, c.wantAside, o);
            float dx = px - o[0], dz = pz - o[2];
            if (dx * dx + dz * dz < wide * wide) return Math.max(0f, a - half - r);
        }
        return 99f;
    }

    /** Whether it would pass so far aside in its own lane. */
    boolean room(Car c, float aside, float px, float py, float pz) {
        float keep = c.wantAside;
        c.wantAside = aside;
        boolean open = clear(c, px, py, pz, 0.7f) > 90f;
        c.wantAside = keep;
        return open;
    }

    /** Whether it is still beside one it goes round. */
    boolean by(Car c, float px, float pz) {
        c.ring.at(c.s - 1.5f, 0f, o);
        for (float a = -3f - Carriage.DIMS[c.kind][0]; a < 6f + Carriage.DIMS[c.kind][0]; a += 1f) {
            c.ring.at(c.s + a, 0f, o);
            float dx = px - o[0], dz = pz - o[2];
            if (dx * dx + dz * dz < 2.4f * 2.4f) return true;
        }
        return false;
    }

    /** How far over the other lane is. */
    private float side(Car c) { return c.z < 6f ? 4.4f : 2.8f; }

    /** Whether no one comes on the other side for a while. */
    private boolean free(Car c, boolean bold) {
        // in the upper town the lane beside may be any other ring's
        Ring other = c.of < 2 ? rings[1 - c.of] : null;
        for (int i = 0; i < all.length; i++) {
            Car e = all[i];
            if (other != null ? e.ring != other : e.of < 2 || e.ring == c.ring) continue;
            float dx = e.x - c.x, dz = e.z - c.z, on = dx * M4.sin(c.yaw) - dz * M4.cos(c.yaw);
            // one that itself stands and waits is no hindrance to who has waited longer
            if (dx * dx + dz * dz < 42f * 42f && on > -7f && !(bold && e.v < 0.3f && on > 13f)) return false;
        }
        return true;
    }
}
