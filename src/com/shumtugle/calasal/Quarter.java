package com.shumtugle.calasal;

import java.util.ArrayList;
import java.util.Random;

/**
 * The quarter up from the sea: the ground of its streets, the houses along them, each turned to its
 * own street and standing on its own piece of the slope, what fills the yards behind, the vets'
 * house at the end of the way, and the rest of the town farther off, which is only to be looked at.
 */
final class Quarter {
    private final Town t;
    private Random r = new Random(1207);
    private final ArrayList<Lot> lots = new ArrayList<Lot>();
    private final float[] p = new float[4], q = new float[4];
    /** Every lamp of these streets: x, y, z of its light. */
    static float[] lights = new float[0];
    /** The vets' house: its door, and which way that looks. */
    static float vetsX, vetsY, vetsZ, vetsYaw;
    /** Where trees stand: x, y, z, size. */
    static final ArrayList<float[]> TREES = new ArrayList<float[]>();

    Quarter(Town t) { this.t = t; }

    void build(ArrayList<Lot> all) {
        TREES.clear();
        Ways.reckoned = Ways.UPPER;
        vets();
        along(Ways.AVENUE, 1f, 46f, 3, 5, 0.8f);
        along(Ways.AVENUE, -1f, 46f, 3, 5, 0.8f);
        along(Ways.THIRD, -1f, 0f, 2, 4, 0.25f);
        along(Ways.THIRD, 1f, 0f, 2, 4, 0.25f);
        along(Ways.SECOND, 1f, 0f, 3, 4, 0.4f);
        along(Ways.SECOND, -1f, 0f, 3, 4, 0.4f);
        back();
        along(Ways.LANE, 1f, 8f, 2, 3, 0f);
        along(Ways.LANE, -1f, 8f, 2, 3, 0f);
        yards();
        east();
        Ways.reckoned = Ways.HALLS;
        upper();
        Ways.reckoned = Ways.LINE.length;
        // what the fourth piece's streets go through is not there
        for (int i = lots.size() - 1; i > 1; i--) if (crossed(lots.get(i))) lots.remove(i);
        middle();
        penthouse();
        rink();
        sides();
        trees();
        ground();
        river();
        bridge(Ways.BRIDGE, cross);
        bridge(Ways.HIGH, crossHigh);
        bridge(Ways.GARDEN, crossMid);
        walls();
        lamps();
        lines();
        washing();
        closed(Ways.BOULEVARD, 482f, false);
        closed(Ways.SECOND, Ways.EAST + 3f, true);
        closed(Ways.SECOND, Ways.WEST - 3f, true);
        closed(Ways.THIRD, Ways.WEST - 3f, true);
        beyond();
        for (int i = 0; i < lots.size(); i++) if (lots.get(i).kind != Lot.KEPT) all.add(lots.get(i).boxed());
        all.addAll(crowd);
    }

    // ---- where the houses go ----

    private static float wx(Lot a, float x, float z) { return a.wx(x, z); }

    private static float wz(Lot a, float x, float z) { return a.wz(x, z); }

    /** Whether a house other than this one stands at a place, by more than so much. */
    boolean taken(Lot but, float x, float z, float by) {
        for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            if (a == but || a.kind >= Lot.FAR || Math.abs(x - a.x) + Math.abs(z - a.z) > 60f) continue;
            float c = M4.cos(a.yaw), s = M4.sin(a.yaw), dx = x - a.x, dz = z - a.z, u = dx * c + dz * s, v = dz * c - dx * s;
            if (u > by && u < a.wide - by && v > by && v < a.deep - by) return true;
        }
        return false;
    }

    /** Whether two of them, one let out by so much, touch. */
    private static boolean meet(Lot a, Lot b, float by) {
        for (int k = 0; k < 2; k++) {
            Lot u = k == 0 ? a : b, v = k == 0 ? b : a;
            float g = k == 0 ? by : 0f, h = k == 0 ? 0f : by, c = M4.cos(u.yaw), s = M4.sin(u.yaw);
            float x0 = 1e9f, x1 = -1e9f, z0 = 1e9f, z1 = -1e9f;
            for (int i = 0; i < 4; i++) {
                float ex = (i & 1) == 0 ? -h : v.wide + h, ez = (i & 2) == 0 ? -h : v.deep + h, dx = wx(v, ex, ez) - u.x, dz = wz(v, ex, ez) - u.z;
                float lx = dx * c + dz * s, lz = dz * c - dx * s;
                x0 = Math.min(x0, lx);
                x1 = Math.max(x1, lx);
                z0 = Math.min(z0, lz);
                z1 = Math.max(z1, lz);
            }
            if (x1 < -g || x0 > u.wide + g || z1 < -g || z0 > u.deep + g) return false;
        }
        return true;
    }

    /** Whether it keeps off the streets and the shore's row, by so much. */
    private boolean clear(Lot a, float by) {
        int nx = Math.max(2, Math.round(a.wide / 2f)), nz = Math.max(2, Math.round(a.deep / 2f));
        for (int i = 0; i <= nx; i++) for (int j = 0; j <= nz; j++) {
            if (i > 0 && i < nx && j > 0 && j < nz) continue;
            float x = wx(a, a.wide * i / nx, a.deep * j / nz), z = wz(a, a.wide * i / nx, a.deep * j / nz);
            if (z < Land.FRONT + Town.DEEP + 8f || Ways.front(x, z) < by) return false;
            if (Ways.reckoned > Ways.GARDEN && square(x, z)) return false;
        }
        return true;
    }

    /** Whether a street of the fourth piece goes through it, or the squares by its bridge want its place. */
    private boolean crossed(Lot a) {
        if (a.kind > Lot.YARD || a.home || a.z < 150f) return false;
        for (int i = 0; i <= 8; i++) for (int j = 0; j <= 8; j++) {
            float x = wx(a, a.wide * i / 8f, a.deep * j / 8f), z = wz(a, a.wide * i / 8f, a.deep * j / 8f);
            for (int l = Ways.HALLS; l <= Ways.COURT; l++) if (Ways.from(l, x, z, null) < Ways.WIDE[l] - 0.6f) return true;
            if (square(x, z)) return true;
        }
        return false;
    }

    /** A small square at either end of the bridge for those on foot, so that the street sees the river. */
    private static boolean square(float x, float z) { return x > -274f && x < -212f && Ways.from(Ways.GARDEN, x, z, null) < 9f; }

    private boolean fits(Lot a, Lot but, float by, float off) {
        for (int i = 0; i < lots.size(); i++) if (lots.get(i) != but && meet(a, lots.get(i), by)) return false;
        return clear(a, off);
    }

    private void stand(Lot a) {
        float hi = -1e9f, lo = 1e9f;
        for (int i = 0; i <= 6; i++) {
            hi = Math.max(hi, Ways.hill(wx(a, a.wide * i / 6f, -0.3f), wz(a, a.wide * i / 6f, -0.3f)));
            lo = Math.min(lo, Math.min(Ways.hill(wx(a, a.wide * i / 6f, -0.3f), wz(a, a.wide * i / 6f, -0.3f)), Ways.hill(wx(a, a.wide * i / 6f, a.deep), wz(a, a.wide * i / 6f, a.deep))));
        }
        a.floor = hi + 0.05f;
        a.low = lo;
    }

    /** Houses side by side along one side of a street, now and then a passage between them. */
    private void along(int line, float side, float from, int least, int most, float shops) { along(line, side, from, Ways.length(line), least, most, shops, 4); }

    /** The far side of the lane behind the shore's row. Where the quarter ends it is shut: house by house, no way between. */
    private void back() {
        float west = Ways.WEST + 236f + 4f, east = Ways.EAST + 237f - 4f;
        along(Ways.BACK, 1f, 0f, east, 2, 3, 0.1f, 99);
        along(Ways.BACK, 1f, east, west, 2, 4, 0.2f, 3);
        along(Ways.BACK, 1f, west, Ways.length(Ways.BACK), 2, 3, 0.1f, 99);
    }

    private void along(int line, float side, float from, float all, int least, int most, float shops, int row0) { along(line, side, from, all, least, most, shops, row0, 0f, 0f); }

    /** The same, stood so far back from the street, so much left between one and the next. */
    private void along(int line, float side, float from, float all, int least, int most, float shops, int row0, float back, float gap) {
        float w = Ways.WIDE[line] + back, s = from;
        Lot last = null;
        int row = 0;
        while (s < all - 6f) {
            Lot a = null;
            float next = s;
            int bays = 3 + r.nextInt(3);
            for (int b = bays; b >= 2 && a == null; b--) {
                float wide = b * Town.BAY + 0.8f, e = s;
                Ways.at(line, s, p);
                float ax = p[0] - side * p[3] * w, az = p[1] + side * p[2] * w, bx = ax, bz = az;
                while (e < all && Math.hypot(bx - ax, bz - az) < wide) {
                    e += 0.1f;
                    Ways.at(line, Math.min(e, all), p);
                    bx = p[0] - side * p[3] * w;
                    bz = p[1] + side * p[2] * w;
                }
                if (e >= all) continue;
                // its front looks at the street: the way there, square to the front
                float dx = (bx - ax) / wide, dz = (bz - az) / wide, fx = side * dz, fz = -side * dx;
                for (float deep = line == Ways.LANE ? 9f : line == Ways.BACK ? 10f : 11.5f; deep > 6.9f && a == null; deep -= 1.5f) {
                    Lot h = new Lot();
                    h.yaw = (float) Math.atan2(fx, -fz);
                    // across the front from its own left: x grows that way
                    boolean fwd = dx * M4.cos(h.yaw) + dz * M4.sin(h.yaw) > 0f;
                    h.x = fwd ? ax : bx;
                    h.z = fwd ? az : bz;
                    h.wide = wide;
                    h.deep = deep;
                    if (!fits(h, last, -0.12f, -0.45f)) continue;
                    if (last != null && meet(h, last, -1.6f)) continue;
                    h.storeys = least + r.nextInt(most - least + 1);
                    h.kind = Lot.STREET;
                    h.line = line;
                    h.hand = side;
                    h.along = (s + e) * 0.5f;
                    h.shops = shops;
                    h.seed = lots.size();
                    a = h;
                    next = e;
                    if (last != null && row % row0 == 0 && row > 0) {
                        // a passage was left before this one: a way up to the roofs from it
                        if (fwd) h.climbLeft = true; else h.climbRight = true;
                    }
                }
            }
            if (a == null) {
                s += 1.5f;
                last = null;
                continue;
            }
            stand(a);
            lots.add(a);
            last = a;
            row++;
            s = next + (gap > 0f ? gap * (0.75f + 0.5f * r.nextFloat()) : row % row0 == 0 ? 3.4f : 0.02f);
            if (gap > 0f) last = null;
        }
    }

    /** What stands behind the streets: smaller houses, each its own way, room to go round them. */
    private void yards() {
        for (int k = 0; k < 6000; k++) {
            Lot a = new Lot();
            a.wide = 9f + 5f * r.nextFloat();
            a.deep = 7.5f + 2f * r.nextFloat();
            a.x = Ways.EAST - 14f + (Ways.WEST - Ways.EAST + 28f) * r.nextFloat();
            a.z = 44f + (Ways.NORTH - 34f) * r.nextFloat();
            Ways.at(a.z < 118f ? Ways.SECOND : Ways.THIRD, 20f + (a.x + 150f) * 0.9f < 0f ? 0f : Math.min(170f, 20f + (a.x + 150f) * 0.9f), p);
            a.yaw = (float) Math.atan2(p[3], -p[2]) + (r.nextInt(3) == 0 ? 1.5708f : 0f) + (r.nextInt(2) == 0 ? 3.1416f : 0f) + 0.3f * (r.nextFloat() - 0.5f) + 1.5708f;
            if (!fits(a, null, 2.2f + 2.5f * r.nextFloat(), 1.5f)) continue;
            a.kind = Lot.YARD;
            a.storeys = 2 + r.nextInt(2);
            a.seed = lots.size();
            stand(a);
            for (int i = 0; i < 4; i++) a.floor = Math.max(a.floor, Ways.hill(wx(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep), wz(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep)) + 0.05f);
            lots.add(a);
        }
    }

    /** Whose sides no one stands by. */
    private void sides() {
        for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            a.left = free(a, -0.9f);
            a.right = free(a, a.wide + 0.9f);
        }
    }

    /** Trees where there is room left: in the first piece's yards, in the second's gardens. */
    private void trees() {
        r = new Random(415);
        for (int k = 0; k < 900 && TREES.size() < 70; k++) {
            float x = Ways.EAST + (Ways.WEST - Ways.EAST) * r.nextFloat(), z = Land.YARD + 3f + (Ways.NORTH - Land.YARD - 6f) * r.nextFloat();
            if (Ways.front(x, z) < 1.2f || !open(x, z, 2.1f)) continue;
            tree(x, z, 0.9f + 0.5f * r.nextFloat());
        }
        for (int k = 0; k < 1500 && TREES.size() < 120; k++) {
            float x = -440f + 255f * r.nextFloat(), z = 95f + 180f * r.nextFloat();
            if (Ways.east(x, z) < 1.5f || Ways.front(x, z) < 1.4f || Ways.river(x, z) < 13f || !open(x, z, 2.1f)) continue;
            tree(x, z, 1.0f + 0.5f * r.nextFloat());
        }
        for (int k = 0; k < 2400 && TREES.size() < 175; k++) {
            float x = -400f + 600f * r.nextFloat(), z = 200f + 285f * r.nextFloat();
            if (Ways.upper(x, z) < 2f || Ways.front(x, z) < 1.4f || Ways.river(x, z) < 13f || !open(x, z, 2.1f)) continue;
            tree(x, z, 1.0f + 0.5f * r.nextFloat());
        }
        // the garden over the river, thick with them; a few in the yards by the town hall
        for (int k = 0; k < 4000 && TREES.size() < 255; k++) {
            float x = k % 4 == 0 ? -235f + 170f * r.nextFloat() : -395f + 140f * r.nextFloat(), z = 160f + 170f * r.nextFloat();
            if (Ways.middle(x, z) < 1f || Ways.front(x, z) < 1.4f || Ways.river(x, z) < 13f || !open(x, z, 2.1f)) continue;
            tree(x, z, 1.0f + 0.5f * r.nextFloat());
        }
        // cypresses: along the way up to the house, and here and there on the terrace
        CYPRESSES.clear();
        for (int side = -1; side <= 1; side += 2) for (float s = 14f; s < Ways.length(Ways.HOME) - 8f; s += 7.5f) {
            Ways.at(Ways.HOME, s, p);
            cypress(p[0] - side * p[3] * 4.3f, p[1] + side * p[2] * 4.3f, 0.95f + 0.25f * r.nextFloat());
        }
        for (int k = 0; k < 700 && CYPRESSES.size() < 46; k++) {
            float x = -440f + 180f * r.nextFloat(), z = 95f + 180f * r.nextFloat();
            if (Ways.east(x, z) < 1f || Ways.front(x, z) < 1.2f || Ways.river(x, z) < 14f || !open(x, z, 1.4f)) continue;
            cypress(x, z, 0.8f + 0.5f * r.nextFloat());
        }
    }

    /** Where cypresses stand: x, y, z, size. */
    static final ArrayList<float[]> CYPRESSES = new ArrayList<float[]>();

    private void cypress(float x, float z, float size) {
        if (!open(x, z, 0.8f) || Ways.road(x, z) < 0.5f || Garage.over(x, z, 5f)) return;
        for (int i = 0; i < CYPRESSES.size(); i++) if (Math.hypot(CYPRESSES.get(i)[0] - x, CYPRESSES.get(i)[2] - z) < 2.6f) return;
        float y = Ways.hill(x, z);
        CYPRESSES.add(new float[]{x, y, z, size});
        Solid.post(x, z, 0.34f * size, y - 1f, y + 5.5f * size);
    }

    // ---- the second piece: the road home ----

    /** How far along the road the river's quays begin and end; along the river, where the road crosses it. */
    private float quay0, quay1, cross;

    /** Houses to the river and along its quays; past it, villas in gardens, farther and farther apart; at the end of the way up, one apart from all. */
    private void east() {
        r = new Random(3107);
        float best = 99f;
        quay0 = quay1 = 0f;
        for (float s = 0f; s < Ways.length(Ways.BRIDGE); s += 0.5f) {
            Ways.at(Ways.BRIDGE, s, p);
            float d = Ways.river(p[0], p[1]);
            if (d < 12.3f && quay0 == 0f) quay0 = s;
            if (d < 12.3f) quay1 = s;
            if (d < best) {
                best = d;
                float[] o = new float[1];
                Ways.from(Ways.RIVER, p[0], p[1], o);
                cross = o[0];
            }
        }
        // the clock tower stands where it stood, in a yard by the road
        Lot tower = kept(-201f, 123f, 0f, 10f);
        tower.kind = Lot.KEPT;
        lots.add(tower);
        // the house the road goes to: across its end, looking back down it
        homestead();
        along(Ways.BRIDGE, 1f, 2f, quay0 + 1f, 3, 4, 0.5f, 3);
        along(Ways.BRIDGE, -1f, 2f, quay0 + 1f, 3, 4, 0.5f, 3);
        for (int side = -1; side <= 1; side += 2) {
            along(Ways.RIVER, side, Math.max(0f, cross - 92f), cross + 88f, 2 + r.nextInt(2), 4, 0.15f, 4);
        }
        along(Ways.BRIDGE, 1f, quay1 + 8f, Ways.length(Ways.BRIDGE) - 3f, 2, 2, 0f, 2, 3.5f, 7f);
        along(Ways.BRIDGE, -1f, quay1 + 8f, Ways.length(Ways.BRIDGE) - 3f, 2, 2, 0f, 2, 3.5f, 7f);
        along(Ways.HOME, 1f, 8f, Ways.length(Ways.HOME) - 22f, 2, 2, 0f, 2, 4f, 9f);
        along(Ways.HOME, -1f, 8f, Ways.length(Ways.HOME) - 22f, 2, 2, 0f, 2, 4f, 9f);
        // nothing stands between its great window and the sea
        for (int i = lots.size() - 1; i > 0; i--) {
            Lot b = lots.get(i);
            float mx = b.wx(b.wide * 0.5f, b.deep * 0.5f), mz = b.wz(b.wide * 0.5f, b.deep * 0.5f), u = Home.inX(mx, mz), v = Home.inZ(mx, mz);
            if (!b.home && v < 0f && v > -48f && u < 8f && u > -30f) lots.remove(i);
        }
        along(Ways.DOWN, 1f, 9f, Ways.length(Ways.DOWN), 2, 3, 0f, 2, 1.5f, 4f);
        along(Ways.DOWN, -1f, 9f, Ways.length(Ways.DOWN), 2, 3, 0f, 2, 1.5f, 4f);
    }

    // ---- the third piece: the upper town ----

    /** Along the river, where the second bridge crosses it; along that bridge's way, its quays. */
    private float crossHigh, high0, high1;
    /** The three that everybody knows: the town hall, the concert hall, the brums' workshop; each a lot of its own, put up apart. */
    static Lot hall, concert, workshop;

    /** A place kept for one of those: by a line, so far along, on a side, so wide, so deep, so far back; its front looks at the street. */
    private Lot apart(int line, float s, float side, float wide, float deep, float back) {
        Ways.at(line, s, p);
        Lot a = new Lot();
        a.kind = Lot.KEPT;
        float w = Ways.WIDE[line] + back, cx = p[0] - side * p[3] * w, cz = p[1] + side * p[2] * w, fx = side * p[3], fz = -side * p[2];
        a.yaw = (float) Math.atan2(fx, -fz);
        a.wide = wide;
        a.deep = deep;
        a.x = cx - wide * 0.5f * M4.cos(a.yaw);
        a.z = cz - wide * 0.5f * M4.sin(a.yaw);
        a.line = line;
        a.hand = side;
        a.along = s;
        stand(a);
        for (float u = 0f; u <= wide; u += 1f) for (float v = 0f; v <= deep; v += 1f) a.floor = Math.max(a.floor, Ways.hill(a.wx(u, v), a.wz(u, v)) + 0.04f);
        a.mx = a.wx(wide * 0.5f, deep * 0.5f);
        a.mz = a.wz(wide * 0.5f, deep * 0.5f);
        lots.add(a);
        // nobody builds before its door
        if (back > 1f) {
            Lot f = new Lot();
            f.kind = Lot.KEPT;
            f.yaw = a.yaw;
            f.wide = wide;
            f.deep = back - 0.2f;
            f.x = a.wx(0f, -back + 0.1f);
            f.z = a.wz(0f, -back + 0.1f);
            lots.add(f);
        }
        return a;
    }

    /** So far along a line the place nearest a spot is. */
    private static float by(int line, float x, float z) {
        float[] o = new float[1];
        Ways.from(line, x, z, o);
        return o[0];
    }

    /** Tall houses, five and six floors, along the boulevard and the streets off it; behind them others, each its own way; the three that stand apart. */
    private void upper() {
        r = new Random(8123);
        float best = 99f;
        for (float s = 0f; s < Ways.length(Ways.HIGH); s += 0.5f) {
            Ways.at(Ways.HIGH, s, p);
            float d = Ways.river(p[0], p[1]);
            if (d < 12.3f && high0 == 0f) high0 = s;
            if (d < 12.3f) high1 = s;
            if (d < best) { best = d; crossHigh = by(Ways.RIVER, p[0], p[1]); }
        }
        hall = apart(Ways.BOULEVARD, by(Ways.BOULEVARD, -62f, 252f), 1f, 30f, 17f, 5f);
        concert = apart(Ways.BOULEVARD, by(Ways.BOULEVARD, -13f, 382f), -1f, 32f, 24f, 6f);
        workshop = apart(Ways.GATES, by(Ways.GATES, 100f, 441f), -1f, 34f, 20f, 9f);
        along(Ways.BOULEVARD, 1f, 3f, Ways.length(Ways.BOULEVARD), 5, 6, 0.8f, 4);
        along(Ways.BOULEVARD, -1f, 3f, Ways.length(Ways.BOULEVARD), 5, 6, 0.8f, 4);
        for (int side = 1; side >= -1; side -= 2) {
            along(Ways.UPPER, side, 0f, Ways.length(Ways.UPPER), 4, 5, 0.5f, 4);
            along(Ways.HIGH, side, 0f, high0 + 1f, 4, 5, 0.3f, 4);
            along(Ways.GATES, side, 0f, Ways.length(Ways.GATES), 4, 5, 0.3f, 4);
            along(Ways.HIGH, side, high1 + 8f, Ways.length(Ways.HIGH) - 14f, 2, 2, 0f, 2, 3.5f, 9f);
            along(Ways.RIVER, side, 3f, crossHigh + 44f, 3, 4, 0f, 4);
        }
        for (int k = 0; k < 5000; k++) {
            Lot a = new Lot();
            a.wide = 10f + 6f * r.nextFloat();
            a.deep = 8f + 2f * r.nextFloat();
            a.x = -140f + 350f * r.nextFloat();
            a.z = 214f + 270f * r.nextFloat();
            float in = Ways.upper(a.x, a.z);
            if (in < -14f) continue;
            Ways.at(a.z > 385f ? Ways.GATES : Ways.UPPER, 60f + 90f * r.nextFloat(), p);
            a.yaw = (float) Math.atan2(p[3], -p[2]) + r.nextInt(4) * 1.5708f + 0.25f * (r.nextFloat() - 0.5f);
            if (!fits(a, null, 2.4f + 2.5f * r.nextFloat(), 1.8f)) continue;
            a.kind = Lot.YARD;
            a.storeys = 3 + r.nextInt(2);
            a.seed = lots.size();
            stand(a);
            for (int i = 0; i < 4; i++) a.floor = Math.max(a.floor, Ways.hill(wx(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep), wz(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep)) + 0.05f);
            lots.add(a);
        }
    }

    // ---- the fourth piece: the middle of the town ----

    /** Along the river, where the bridge for those on foot crosses it. */
    private float crossMid;

    /** The street from the town hall to the river and its houses, shops below; the quays built on to the end; past the bridge a few villas in the garden; yards behind it all; the lane in the upper town. */
    private void middle() {
        r = new Random(6211);
        float best = 99f, reach = 0f;
        for (float s = 0f; s < 40f; s += 0.5f) {
            Ways.at(Ways.GARDEN, s, p);
            float d = Ways.river(p[0], p[1]);
            if (d < 12.3f) reach = s;
            if (d < best) { best = d; crossMid = by(Ways.RIVER, p[0], p[1]); }
        }
        for (int side = 1; side >= -1; side -= 2) {
            along(Ways.HALLS, side, 4f, Ways.length(Ways.HALLS) - 1f, 4, 5, 0.7f, 4);
            along(Ways.COURT, side, 7f, Ways.length(Ways.COURT) - 6f, 3, 4, 0.2f, 3);
            along(Ways.RIVER, side, crossHigh + 10f, cross - 10f, 3, 4, 0.2f, 3);
            along(Ways.GARDEN, side, reach + 14f, Ways.length(Ways.GARDEN) - 9f, 2, 2, 0f, 2, 5f, 15f);
        }
        for (int k = 0; k < 6000; k++) {
            Lot a = new Lot();
            a.wide = 9f + 5f * r.nextFloat();
            a.deep = 7.5f + 2f * r.nextFloat();
            a.x = -400f + 560f * r.nextFloat();
            a.z = 160f + 280f * r.nextFloat();
            // few on the garden's side of the river
            if (Ways.middle(a.x, a.z) < 4f || a.x < -248f && r.nextInt(14) > 0) continue;
            Ways.at(a.x > 0f ? Ways.COURT : a.x > -230f ? Ways.HALLS : Ways.GARDEN, 10f + 60f * r.nextFloat(), p);
            a.yaw = (float) Math.atan2(p[3], -p[2]) + r.nextInt(4) * 1.5708f + 0.25f * (r.nextFloat() - 0.5f);
            if (!fits(a, null, a.x < -248f ? 9f : 2.6f + 2.4f * r.nextFloat(), a.x < -248f ? 5f : 1.8f)) continue;
            a.kind = Lot.YARD;
            a.storeys = a.x < -248f ? 2 : 2 + r.nextInt(3);
            a.seed = lots.size();
            stand(a);
            for (int i = 0; i < 4; i++) a.floor = Math.max(a.floor, Ways.hill(wx(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep), wz(a, (i & 1) * a.wide, (i & 2) / 2 * a.deep)) + 0.05f);
            lots.add(a);
        }
    }

    /** Where the house stands that the road ends at; its door's place, which way it looks. */
    static float homeX, homeY, homeZ, homeYaw;

    private void homestead() {
        Ways.at(Ways.HOME, Ways.length(Ways.HOME), p);
        Lot a = new Lot();
        // its front looks back along the road
        a.kind = Lot.STREET;
        a.line = Ways.HOME;
        a.yaw = (float) Math.atan2(-p[2], p[3]);
        a.home = true;
        a.wide = Home.WIDE;
        a.deep = Home.DEEP;
        float cx = p[0] + p[2] * 9f, cz = p[1] + p[3] * 9f;
        a.x = cx - a.wide * 0.5f * M4.cos(a.yaw);
        a.z = cz - a.wide * 0.5f * M4.sin(a.yaw);
        a.storeys = 2;
        a.seed = lots.size();
        stand(a);
        // no ground comes up through its floor
        for (float u = 0f; u <= a.wide; u += 0.4f) for (float v = 0f; v <= a.deep; v += 0.4f) a.floor = Math.max(a.floor, Ways.hill(a.wx(u, v), a.wz(u, v)) + 0.06f);
        a.boxed();
        lots.add(a);
        Home.lot = a;
        homeX = cx;
        homeZ = cz;
        homeY = a.floor;
        homeYaw = a.yaw;
        Garage.none();
        Garage.place(a, 15.0f);
    }

    /** The ice hall, a little way up the boulevard from the town hall: where it stands, whatever was there is not. */
    private void rink() {
        Lot a = apart(Ways.BOULEVARD, 80.5f, 1f, Arena.WIDE, Arena.DEEP, 4f);
        for (int i = lots.size() - 1; i > 1; i--) {
            Lot l = lots.get(i);
            if (l.kind > Lot.YARD || Math.abs(l.x - a.x) + Math.abs(l.z - a.z) > 90f) continue;
            boolean in = false;
            for (int k = 0; k <= 8 && !in; k++) for (int j = 0; j <= 8 && !in; j++) {
                float x = l.wx(l.wide * k / 8f, l.deep * j / 8f), z = l.wz(l.wide * k / 8f, l.deep * j / 8f), dx = x - a.x, dz = z - a.z, u = dx * M4.cos(a.yaw) + dz * M4.sin(a.yaw), v = dz * M4.cos(a.yaw) - dx * M4.sin(a.yaw);
                in = u > -0.5f && u < a.wide + 0.5f && v > -3.5f && v < a.deep + 0.8f;
            }
            if (in) lots.remove(i);
        }
        Arena.lot = a;
    }

    /**
     * Where the boulevard begins, three houses in a row give way to one: seven storeys, on top of
     * them Freedie's rooms, a garage beside it. It begins where the one before it ends.
     */
    private void penthouse() {
        Lot by = null;
        float best = 1e9f;
        for (Lot l : lots) {
            float dx = l.wx(l.wide, 0f) - 7.8f, dz = l.wz(l.wide, 0f) - 441.5f, d = dx * dx + dz * dz;
            if (l.kind == Lot.STREET && l.line == Ways.BOULEVARD && d < best) { best = d; by = l; }
        }
        Lot a = new Lot();
        a.kind = Lot.STREET;
        a.line = Ways.BOULEVARD;
        a.loft = true;
        a.yaw = by.yaw;
        a.x = by.wx(by.wide, 0f);
        a.z = by.wz(by.wide, 0f);
        a.wide = Loft.BASE_WIDE;
        a.deep = Loft.BASE_DEEP;
        a.storeys = Loft.STOREYS;
        a.seed = by.seed + 2;
        a.shops = 0.7f;
        a.right = true;
        stand(a);
        for (float u = 0f; u <= a.wide; u += 0.5f) for (float v = 0f; v <= a.deep; v += 0.5f) a.floor = Math.max(a.floor, Ways.hill(a.wx(u, v), a.wz(u, v)) + 0.04f);
        // whatever stands where it is to stand, and its garage, goes
        for (int i = lots.size() - 1; i > 1; i--) {
            Lot l = lots.get(i);
            if (l == by || l.kind > Lot.YARD || Math.abs(l.x - a.x) + Math.abs(l.z - a.z) > 90f) continue;
            boolean in = false;
            for (int k = 0; k <= 6 && !in; k++) for (int j = 0; j <= 6 && !in; j++) {
                float x = l.wx(l.wide * k / 6f, l.deep * j / 6f), z = l.wz(l.wide * k / 6f, l.deep * j / 6f), dx = x - a.x, dz = z - a.z, u = dx * M4.cos(a.yaw) + dz * M4.sin(a.yaw), v = dz * M4.cos(a.yaw) - dx * M4.sin(a.yaw);
                in = u > 0.3f && u < a.wide + 0.35f + Garage.WIDE + 0.6f && v > -3f && v < a.deep + (l.kind == Lot.YARD ? 2.5f : 0.5f);
            }
            if (in) lots.remove(i);
        }
        a.boxed();
        lots.add(a);
        Loft.crown(a);
        Garage.place(a, a.wide + 0.35f);
    }

    // ---- the river, the bridge, the walls ----

    /** A piece of wall from one place to another, from so high to so high at either end, so thick; solid, if it is to be. */
    static void wall(Mesh m, float ax, float az, float bx, float bz, float a0, float a1, float b0, float b1, float thick, boolean solid) {
        float dx = bx - ax, dz = bz - az, l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 0.05f) return;
        dx /= l;
        dz /= l;
        float h = thick * 0.5f, nx = -dz * h, nz = dx * h, e = 0.02f;
        ax -= dx * e; az -= dz * e; bx += dx * e; bz += dz * e;
        m.quad(bx - nx, b0, bz - nz, ax - nx, a0, az - nz, ax - nx, a1, az - nz, bx - nx, b1, bz - nz);
        m.quad(ax + nx, a0, az + nz, bx + nx, b0, bz + nz, bx + nx, b1, bz + nz, ax + nx, a1, az + nz);
        m.quad(ax - nx, a1, az - nz, ax + nx, a1, az + nz, bx + nx, b1, bz + nz, bx - nx, b1, bz - nz);
        m.quad(ax - nx, a0, az - nz, ax + nx, a0, az + nz, ax + nx, a1, az + nz, ax - nx, a1, az - nz);
        m.quad(bx + nx, b0, bz + nz, bx - nx, b0, bz - nz, bx - nx, b1, bz - nz, bx + nx, b1, bz + nz);
        if (!solid) return;
        Solid.frame((float) Math.atan2(dz, dx), ax, 0f, az);
        Solid.block(0f, -h, l + 2 * e, h, Math.min(a0, b0) - 0.3f, Math.max(a1, b1));
        Solid.straight();
    }

    /** A low wall of stone with a coping, along a line, so far aside of it, from s0 to s1; broken where gaps say so. */
    private void parapet(int line, float aside, float s0, float s1, float high, float down, float[] gaps) {
        Mesh m = t.m;
        float step = 2.5f;
        for (float s = s0; s < s1 - 0.1f; s += step) {
            float b = Math.min(s + step, s1);
            boolean gone = false;
            for (int i = 0; gaps != null && i + 1 < gaps.length; i += 2) if (b > gaps[i] && s < gaps[i + 1]) gone = true;
            if (gone) continue;
            Ways.at(line, s, p);
            Ways.at(line, b, q);
            float ax = p[0] - aside * p[3], az = p[1] + aside * p[2], bx = q[0] - aside * q[3], bz = q[1] + aside * q[2];
            if (Garage.drive(ax, az) < 0f || Garage.drive(bx, bz) < 0f) continue;
            // not out across another street
            if (line != Ways.BRIDGE && line != Ways.HIGH && line != Ways.GARDEN || Math.abs(aside) > Ways.DECK) if (line != Ways.RIVER && (Ways.front(ax, az) < 0.1f || Ways.front(bx, bz) < 0.1f)) continue;
            float ya = Ways.hill(ax, az), yb = Ways.hill(bx, bz);
            m.of(Mesh.ROCK, 0xD6C6A6, 0.9f, Mesh.DULL);
            wall(m, ax, az, bx, bz, ya - down, ya + high, yb - down, yb + high, 0.32f, true);
            m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
            wall(m, ax, az, bx, bz, ya + high, ya + high + 0.12f, yb + high, yb + high + 0.12f, 0.46f, false);
        }
    }

    /** Where ladders go down into the river: along it from the bridge of the road home, or, with a third number, from that for those on foot; which side. */
    private static final float[][] RUNGS = {{-14f, 1f}, {-14f, -1f}, {19f, 1f}, {19f, -1f}, {30f, 1f}, {-30f, -1f}, {-13f, 1f, 1f}, {-13f, -1f, 1f}, {12f, 1f, 1f}, {12f, -1f, 1f}, {-32f, -1f, 1f}, {-54f, 1f, 1f}, {34f, 1f, 1f}};

    private float rung(int i) { return (RUNGS[i].length > 2 ? crossMid : cross) + RUNGS[i][0]; }

    /** Its walls, its bed, the weirs, its water; the low walls along it, iron ladders up out of it. */
    private void river() {
        Mesh m = t.m, w = water;
        float all = Ways.length(Ways.RIVER), c = Ways.CHANNEL;
        float[] a = new float[4], b = new float[4];
        for (float s = 0f, e; s < all - 0.1f; s = e) {
            e = Math.min(s + 3f, all);
            for (int i = 0; i < Ways.WEIRS.length; i++) if (Ways.WEIRS[i] > s + 0.05f && Ways.WEIRS[i] < e) e = Ways.WEIRS[i];
            for (int i = 0; i < 6; i++) { float at = (i < 2 ? cross : i < 4 ? crossHigh : crossMid) + (i % 2 == 0 ? -4.7f : 4.7f); if (at > s + 0.05f && at < e) e = at; }
            Ways.at(Ways.RIVER, s, a);
            Ways.at(Ways.RIVER, e, b);
            float y = Ways.level((s + e) * 0.5f), y0 = Ways.level(s + 0.01f), y1 = Ways.level(e - 0.01f);
            for (int k = -1; k <= 1; k += 2) {
                float ax = a[0] - k * c * a[3], az = a[1] + k * c * a[2], bx = b[0] - k * c * b[3], bz = b[1] + k * c * b[2], ha = Ways.hill(ax, az), hb = Ways.hill(bx, bz), low = Math.min(y0, y1) - 1.6f;
                // under a bridge it ends below the roadway
                if (Math.min(Math.abs(s - crossMid), Math.min(Math.abs(s - cross), Math.abs(s - crossHigh))) < 4.6f) ha -= 0.3f;
                if (Math.min(Math.abs(e - crossMid), Math.min(Math.abs(e - cross), Math.abs(e - crossHigh))) < 4.6f) hb -= 0.3f;
                m.of(Mesh.ROCK, 0xCDBB98, 0.9f, Mesh.DULL);
                m.open = 0.8f;
                if (k < 0) m.quad(ax, low, az, bx, low, bz, bx, hb, bz, ax, ha, az); else m.quad(bx, low, bz, ax, low, az, ax, ha, az, bx, hb, bz);
                m.open = 1f;
            }
            // the bed: pebbles, darker toward the walls
            m.of(Mesh.SAND, 0x8E8468, 0.9f, Mesh.DULL);
            float d = Ways.DEEP + 0.02f;
            m.open = 0.6f;
            across(m, a, b, c + 0.1f, y - d, y - d);
            m.open = 1f;
            w.of(0, 0xFFFFFF, 0.1f, Mesh.RIVER);
            w.day = 0f;
            stream(w, a, b, s, e, y, y);
        }
        // a weir: a sill of dressed stone, the water over it
        for (int i = 0; i < Ways.WEIRS.length; i++) {
            float s = Ways.WEIRS[i], up = Ways.level(s - 1.5f), low = Ways.level(s + 1.5f);
            Ways.at(Ways.RIVER, s - 0.5f, a);
            Ways.at(Ways.RIVER, s + 0.7f, b);
            m.of(Mesh.GRANITE, 0xB7AC98, 0.7f, Mesh.DULL);
            across(m, a, b, c, up - 0.07f, up - 0.12f);
            float[] g = {b[0] - c * b[3], b[1] + c * b[2], b[0] + c * b[3], b[1] - c * b[2]};
            m.quad(g[0], low - 1.4f, g[1], g[2], low - 1.4f, g[3], g[2], up - 0.12f, g[3], g[0], up - 0.12f, g[1]);
            m.quad(g[2], low - 1.4f, g[3], g[0], low - 1.4f, g[1], g[0], up - 0.12f, g[1], g[2], up - 0.12f, g[3]);
            Ways.at(Ways.RIVER, s + 0.1f, p);
            Solid.frame((float) Math.atan2(p[2], -p[3]), p[0], 0f, p[1]);
            Solid.block(-c - 0.3f, -0.6f, c + 0.3f, 0.6f, low - 2f, up - 0.1f);
            Solid.straight();
            w.of(0, 0xFFFFFF, 0.1f, Mesh.RIVER);
            Ways.at(Ways.RIVER, s + 0.72f, p);
            Ways.at(Ways.RIVER, s + 1.35f, q);
            w.day = 1f;
            stream(w, a, p, s - 0.5f, s + 0.72f, up, up - 0.03f);
            stream(w, p, q, s + 0.72f, s + 3f, up - 0.03f, low);
            w.day = 0f;
        }
        // both its ends: out of a vault, and into one, under the town
        for (int e = 0; e < 2; e++) {
            Ways.at(Ways.RIVER, e == 0 ? 0.3f : all - 0.3f, p);
            float k = e == 0 ? 1f : -1f, y = Ways.level(e == 0 ? 0.3f : all - 0.3f), h = Ways.hill(p[0], p[1]);
            float ax = p[0] - k * c * p[3], az = p[1] + k * c * p[2], bx = p[0] + k * c * p[3], bz = p[1] - k * c * p[2];
            m.of(Mesh.ROCK, 0xCDBB98, 0.9f, Mesh.DULL);
            m.quad(ax, y - 2f, az, bx, y - 2f, bz, bx, h + 1f, bz, ax, h + 1f, az);
            m.quad(bx, y - 2f, bz, ax, y - 2f, az, ax, h + 1f, az, bx, h + 1f, bz);
            m.of(Mesh.PLASTER, 0x0A0A0A, 1f, Mesh.DULL);
            m.open = 0.05f;
            int mid = -1, last = -1;
            for (int i = 0; i <= 16; i++) {
                double v = Math.PI * i / 16;
                float u = (float) Math.cos(v) * 5.6f, o = 0.06f * k, z = y - 0.8f + (float) Math.sin(v) * 3.6f;
                int n = m.corner(p[0] + u * p[3] + o * p[2], z, p[1] - u * p[2] + o * p[3], k * p[2], 0f, k * p[3], u, z);
                if (mid < 0) mid = n; else if (i > 1) { m.tri(mid, last, n); m.tri(mid, n, last); }
                last = n;
            }
            m.open = 1f;
        }
        // the low walls, open at the bridge and where a ladder comes up
        for (int k = -1; k <= 1; k += 2) {
            float[] gaps = new float[6 + RUNGS.length * 2];
            gaps[0] = cross - 6.2f;
            gaps[1] = cross + 6.2f;
            gaps[2 + RUNGS.length * 2] = crossHigh - 6.2f;
            gaps[3 + RUNGS.length * 2] = crossHigh + 6.2f;
            gaps[4 + RUNGS.length * 2] = crossMid - 6.2f;
            gaps[5 + RUNGS.length * 2] = crossMid + 6.2f;
            for (int i = 0; i < RUNGS.length; i++) if (RUNGS[i][1] == k) {
                gaps[2 + i * 2] = rung(i) - 1.0f;
                gaps[3 + i * 2] = rung(i) + 1.0f;
            }
            parapet(Ways.RIVER, k * (c + 0.22f), 1f, all - 1f, 0.72f, 0.25f, gaps);
        }
        for (int i = 0; i < RUNGS.length; i++) rungs(rung(i), RUNGS[i][1]);
    }

    /** The river's water, its own mesh. */
    final Mesh water = new Mesh();

    private static void across(Mesh m, float[] a, float[] b, float c, float ya, float yb) {
        m.quad(a[0] + c * a[3], ya, a[1] - c * a[2], a[0] - c * a[3], ya, a[1] + c * a[2], b[0] - c * b[3], yb, b[1] + c * b[2], b[0] + c * b[3], yb, b[1] - c * b[2]);
        m.quad(a[0] - c * a[3], ya, a[1] + c * a[2], a[0] + c * a[3], ya, a[1] - c * a[2], b[0] + c * b[3], yb, b[1] - c * b[2], b[0] - c * b[3], yb, b[1] + c * b[2]);
    }

    /** A piece of its surface: with each corner goes how far across it is, how far along. */
    private static void stream(Mesh w, float[] a, float[] b, float s, float e, float ya, float yb) {
        float c = Ways.CHANNEL;
        int[] o = new int[4];
        for (int i = 0; i < 4; i++) {
            float[] g = i < 2 ? a : b;
            float k = i == 0 || i == 3 ? 1f : -1f;
            o[i] = w.corner(g[0] + k * c * g[3], i < 2 ? ya : yb, g[1] - k * c * g[2], (ya - yb) * g[2], 1f, (ya - yb) * g[3], k * c, i < 2 ? s : e);
        }
        w.tri(o[0], o[1], o[2]);
        w.tri(o[0], o[2], o[3]);
    }

    /** An iron ladder out of the river, up onto its quay. */
    private void rungs(float s, float side) {
        Ways.at(Ways.RIVER, s, p);
        float c = Ways.CHANNEL, x = p[0] - side * c * p[3], z = p[1] + side * c * p[2], top = Ways.hill(x, z), foot = Ways.level(s) - Ways.DEEP;
        // its own x out toward the wall
        t.frame((float) Math.atan2(side * p[2], -side * p[3]), x, 0f, z);
        Mesh m = t.m;
        float f = Land.FRONT, lift = Land.WALK;
        m.of(Mesh.PLASTER, 0x2B3A38, 0.45f, Mesh.METAL);
        for (int e = -1; e <= 1; e += 2) {
            m.box(-0.28f, lift + foot + 0.2f, f + e * 0.27f - 0.025f, -0.23f, lift + top + 1.0f, f + e * 0.27f + 0.025f);
            m.box(-0.28f, lift + top + 0.95f, f + e * 0.27f - 0.025f, 0.6f, lift + top + 1.0f, f + e * 0.27f + 0.025f);
            m.box(0.55f, lift + top - 0.1f, f + e * 0.27f - 0.025f, 0.6f, lift + top + 1.0f, f + e * 0.27f + 0.025f);
        }
        for (float y = foot + 0.4f; y < top; y += 0.32f) m.box(-0.27f, lift + y, f - 0.27f, -0.24f, lift + y + 0.03f, f + 0.27f);
        Solid.ladder(-0.26f, f, lift + foot, lift + top, 1f);
        t.straight();
    }

    /** A bridge: an arch of stone, the street goes on over it; low walls, a lantern at each corner. */
    private void bridge(int line, float cross) {
        Mesh m = t.m;
        float s0 = 0f, s1 = 0f, mid = 0f, best = 99f;
        for (float s = 0f; s < Ways.length(line); s += 0.25f) {
            Ways.at(line, s, p);
            float d = Ways.river(p[0], p[1]);
            if (d < best) { best = d; mid = s; }
        }
        float reach = Ways.CHANNEL + 1.6f, w = Ways.DECK, y = Ways.level(cross);
        s0 = mid - reach;
        s1 = mid + reach;
        int n = 22;
        Ways.at(line, mid, p);
        float crown = Ways.hill(p[0], p[1]) - 0.75f, spring = y + 0.5f;
        float[] a = new float[4], b = new float[4];
        for (int i = 0; i < n; i++) {
            float u0 = -1f + 2f * i / n, u1 = -1f + 2f * (i + 1) / n;
            Ways.at(line, mid + u0 * reach, a);
            Ways.at(line, mid + u1 * reach, b);
            float k = Ways.CHANNEL - 0.7f, v0 = Math.min(1f, Math.abs(u0 * reach) / k), v1 = Math.min(1f, Math.abs(u1 * reach) / k);
            float ya = v0 >= 1f ? spring - 2.2f : spring + (crown - spring) * (float) Math.sqrt(1f - v0 * v0), yb = v1 >= 1f ? spring - 2.2f : spring + (crown - spring) * (float) Math.sqrt(1f - v1 * v1);
            for (int e = -1; e <= 1; e += 2) {
                float ax = a[0] - e * w * a[3], az = a[1] + e * w * a[2], bx = b[0] - e * w * b[3], bz = b[1] + e * w * b[2], ha = Ways.hill(ax, az) + 0.02f, hb = Ways.hill(bx, bz) + 0.02f;
                m.of(Mesh.ROCK, 0xD9C8A4, 0.9f, Mesh.DULL);
                if (e > 0) m.quad(bx, yb, bz, ax, ya, az, ax, ha, az, bx, hb, bz); else m.quad(ax, ya, az, bx, yb, bz, bx, hb, bz, ax, ha, az);
                // the ring of its stones
                if (v0 < 1f || v1 < 1f) {
                    m.of(Mesh.GRANITE, i % 2 == 0 ? 0xE2D6BE : 0xD2C4A8, 0.8f, Mesh.DULL);
                    float o = e * 0.04f, cx = ax - o * a[3], cz = az + o * a[2], ex = bx - o * b[3], ez = bz + o * b[2], ra = Math.min(ha - 0.1f, ya + 0.55f), rb = Math.min(hb - 0.1f, yb + 0.55f);
                    if (e > 0) m.quad(ex, yb, ez, cx, ya, cz, cx, ra, cz, ex, rb, ez); else m.quad(cx, ya, cz, ex, yb, ez, ex, rb, ez, cx, ra, cz);
                }
            }
            m.of(Mesh.ROCK, 0xBFAE8C, 0.9f, Mesh.DULL);
            m.open = 0.45f;
            m.quad(a[0] - w * a[3], ya, a[1] + w * a[2], b[0] - w * b[3], yb, b[1] + w * b[2], b[0] + w * b[3], yb, b[1] - w * b[2], a[0] + w * a[3], ya, a[1] - w * a[2]);
            m.quad(b[0] - w * b[3], yb, b[1] + w * b[2], a[0] - w * a[3], ya, a[1] + w * a[2], a[0] + w * a[3], ya, a[1] - w * a[2], b[0] + w * b[3], yb, b[1] - w * b[2]);
            m.open = 1f;
            // what the head and the eye do not go through
            float dx = b[0] - a[0], dz = b[1] - a[1], l = (float) Math.sqrt(dx * dx + dz * dz), h = Math.min(Ways.hill(a[0], a[1]), Ways.hill(b[0], b[1]));
            Solid.frame((float) Math.atan2(dz, dx), a[0], 0f, a[1]);
            Solid.bar(0f, -w, l, w, Math.min(ya, yb), h - 0.42f);
            Solid.straight();
        }
        for (int e = -1; e <= 1; e += 2) {
            parapet(line, e * (w - 0.1f), s0 + 0.4f, s1 - 0.4f, 0.82f, 0.2f, null);
            for (int k = 0; k < 2; k++) {
                Ways.at(line, k == 0 ? s0 + 0.2f : s1 - 0.2f, p);
                float x = p[0] - e * (w - 0.1f) * p[3], z = p[1] + e * (w - 0.1f) * p[2], h = Ways.hill(x, z);
                m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
                m.box(x - 0.36f, h - 0.4f, z - 0.36f, x + 0.36f, h + 1.25f, z + 0.36f);
                m.box(x - 0.44f, h + 1.25f, z - 0.44f, x + 0.44f, h + 1.4f, z + 0.44f);
                Solid.block(x - 0.36f, z - 0.36f, x + 0.36f, z + 0.36f, h - 0.4f, h + 1.4f);
                m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
                m.lathe(x, z, new float[]{0.10f, h + 1.4f, 0.05f, h + 1.55f, 0.04f, h + 2.5f, 0.09f, h + 2.56f}, 10);
                m.lathe(x, z, new float[]{0.2f, h + 3.08f, 0.26f, h + 3.1f, 0.12f, h + 3.28f, 0.0f, h + 3.42f}, 10);
                m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
                m.lathe(x, z, new float[]{0.09f, h + 2.56f, 0.19f, h + 3.08f}, 10);
                lanterns.add(new float[]{x, h + 2.8f, z});
            }
        }
    }

    // lamps that are not the street's own, for the map of them
    private final ArrayList<float[]> lanterns = new ArrayList<float[]>();

    /** Round the edge of what is done of the second piece, a wall of dry stone; and before the villas, a lower one, with a way in. */
    private void walls() {
        Mesh m = t.m;
        float g = 3f, in = 0.7f;
        for (float z = 48f; z < 282f; z += g) for (float x = -446f; x < -186f; x += g) {
            float[] f = {Ways.east(x, z) - in, Ways.east(x + g, z) - in, Ways.east(x + g, z + g) - in, Ways.east(x, z + g) - in};
            int k = (f[0] > 0f ? 1 : 0) + (f[1] > 0f ? 1 : 0) + (f[2] > 0f ? 1 : 0) + (f[3] > 0f ? 1 : 0);
            if (k == 0 || k == 4) continue;
            float[] c = {x, z, x + g, z, x + g, z + g, x, z + g}, o = new float[4];
            int n = 0;
            for (int i = 0; i < 4 && n < 2; i++) {
                int j = (i + 1) % 4;
                if (f[i] > 0f == f[j] > 0f) continue;
                float u = f[i] / (f[i] - f[j]);
                o[n * 2] = c[i * 2] + (c[j * 2] - c[i * 2]) * u;
                o[n++ * 2 + 1] = c[i * 2 + 1] + (c[j * 2 + 1] - c[i * 2 + 1]) * u;
            }
            if (n < 2) continue;
            float mx = (o[0] + o[2]) * 0.5f, mz = (o[1] + o[3]) * 0.5f;
            if (Ways.river(mx, mz) < 9.6f || Ways.road(mx, mz) < 0.6f || !open(mx, mz, 0.3f) || mx > -178f || Ways.upper(mx, mz) > 0f || Ways.middle(mx, mz) > 0f) continue;
            float ya = Ways.hill(o[0], o[1]), yb = Ways.hill(o[2], o[3]);
            m.of(Mesh.ROCK, 0xCBB891, 0.9f, Mesh.DULL);
            wall(m, o[0], o[1], o[2], o[3], ya - 0.6f, ya + 1.55f, yb - 0.6f, yb + 1.55f, 0.42f, true);
        }
        edge(m);
        // the gardens' walls along the street, open before each house's door
        gardens(Ways.BRIDGE, quay1 + 6f, Ways.length(Ways.BRIDGE) - 7f);
        gardens(Ways.HOME, 7f, Ways.ROUNDEL_AT - 8.5f);
        gardens(Ways.HIGH, high1 + 6f, Ways.length(Ways.HIGH) - 16f);
    }

    /** The same wall round the third piece, where no house closes it. */
    private void edge(Mesh m) {
        float g = 3f, in = 0.7f;
        int nx = 206, nz = 112;
        float[] f = new float[(nx + 1) * (nz + 1)];
        for (int j = 0; j <= nz; j++) for (int i = 0; i <= nx; i++) {
            float x = -426f + i * g, z = 186f + j * g;
            f[j * (nx + 1) + i] = Ways.upper(x, z) < -6f && Ways.east(x, z) < -6f && Ways.middle(x, z) < -6f ? -9f : Ways.open(x, z) - in;
        }
        for (int j = 0; j < nz; j++) for (int i = 0; i < nx; i++) {
            float x = -426f + i * g, z = 186f + j * g;
            float[] v = {f[j * (nx + 1) + i], f[j * (nx + 1) + i + 1], f[(j + 1) * (nx + 1) + i + 1], f[(j + 1) * (nx + 1) + i]};
            int k = (v[0] > 0f ? 1 : 0) + (v[1] > 0f ? 1 : 0) + (v[2] > 0f ? 1 : 0) + (v[3] > 0f ? 1 : 0);
            if (k == 0 || k == 4) continue;
            float[] c = {x, z, x + g, z, x + g, z + g, x, z + g}, o = new float[4];
            int n = 0;
            for (int e = 0; e < 4 && n < 2; e++) {
                int h = (e + 1) % 4;
                if (v[e] > 0f == v[h] > 0f) continue;
                float u = v[e] / (v[e] - v[h]);
                o[n * 2] = c[e * 2] + (c[h * 2] - c[e * 2]) * u;
                o[n++ * 2 + 1] = c[e * 2 + 1] + (c[h * 2 + 1] - c[e * 2 + 1]) * u;
            }
            if (n < 2) continue;
            float mx = (o[0] + o[2]) * 0.5f, mz = (o[1] + o[3]) * 0.5f;
            // the second piece's own wall is there already
            if (Ways.east(mx, mz) > -2f && mx < -178f || Ways.river(mx, mz) < 9.6f || Ways.road(mx, mz) < 0.6f || !open(mx, mz, 0.3f)) continue;
            float ya = Ways.hill(o[0], o[1]), yb = Ways.hill(o[2], o[3]);
            m.of(Mesh.ROCK, 0xCBB891, 0.9f, Mesh.DULL);
            wall(m, o[0], o[1], o[2], o[3], ya - 0.6f, ya + 2.1f, yb - 0.6f, yb + 2.1f, 0.42f, true);
        }
    }

    private void gardens(int line, float s0, float s1) {
        for (int side = -1; side <= 1; side += 2) {
            float w = Ways.WIDE[line] + 0.35f;
            ArrayList<Float> l = new ArrayList<Float>();
            for (int i = 0; i < lots.size(); i++) {
                Lot a = lots.get(i);
                if (a.line != line || a.hand != side || a.along < s0 - 8f) continue;
                l.add(a.along - 1.9f);
                l.add(a.along + 1.9f);
            }
            float[] gaps = new float[l.size()];
            for (int i = 0; i < gaps.length; i++) gaps[i] = l.get(i);
            parapet(line, side * w, s0, s1, 0.85f, 0.4f, gaps);
        }
    }


    private boolean free(Lot a, float x) { return open(wx(a, x, a.deep * 0.3f), wz(a, x, a.deep * 0.3f), 0.1f) && open(wx(a, x, a.deep * 0.7f), wz(a, x, a.deep * 0.7f), 0.1f); }

    boolean open(float x, float z, float by) {
        for (int i = 0; i < lots.size(); i++) {
            Lot a = lots.get(i);
            float c = M4.cos(a.yaw), s = M4.sin(a.yaw), dx = x - a.x, dz = z - a.z, lx = dx * c + dz * s, lz = dz * c - dx * s;
            if (lx > -by && lx < a.wide + by && lz > -by && lz < a.deep + by) return false;
        }
        for (int i = 0; i < TREES.size(); i++) {
            float dx = TREES.get(i)[0] - x, dz = TREES.get(i)[2] - z;
            if (by > 1f && dx * dx + dz * dz < 9f) return false;
        }
        return true;
    }

    private void tree(float x, float z, float size) {
        if (Garage.over(x, z, 1.8f)) return;
        float y = Ways.hill(x, z);
        TREES.add(new float[]{x, y, z, size});
        Solid.post(x, z, 0.16f * size, y - 1f, y + 1.9f * size);
    }

    // ---- the ground ----

    // a piece of the ground being cut up: x, z of its corners
    private final float[][] cut = new float[8][16];
    private final int[] many = new int[8];

    /** The part of a piece where what f says is over 0 (keep 1) or under it (keep -1); so much at each corner, on along the edges. */
    private void part(int from, int to, float[] f, float keep) {
        int n = many[from], o = 0;
        float[] a = cut[from], b = cut[to];
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float u = f[i] * keep, v = f[j] * keep;
            if (u >= 0f) {
                b[o * 2] = a[i * 2];
                b[o++ * 2 + 1] = a[i * 2 + 1];
            }
            if (u >= 0f != v >= 0f) {
                float k = u / (u - v);
                b[o * 2] = a[i * 2] + (a[j * 2] - a[i * 2]) * k;
                b[o++ * 2 + 1] = a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * k;
            }
        }
        many[to] = o;
    }

    private boolean grass;

    private void lay(int from, float down, boolean road) {
        int n = many[from];
        boolean grass = this.grass;
        this.grass = false;
        if (n < 3) return;
        Mesh m = t.m;
        int first = -1, last = -1;
        for (int i = 0; i < n; i++) {
            float x = cut[from][i * 2], z = cut[from][i * 2 + 1], e = 0.8f;
            if (road) m.blue(Math.min(1f, Math.min(Ways.aside(x, z), Land.ROAD * (1f + Ways.road(x, z) / 2.9f)) / 8f));
            if (grass) m.tint(Town.mix(0x7C8A48, 0xBBAA70, Math.max(0f, Math.min(1f, 0.45f + 1.5f * Noise.fbm(x / 8f, 3f, z / 8f, 3)))));
            int c = m.corner(x, Ways.hill(x, z) - down, z, Ways.hill(x - e, z) - Ways.hill(x + e, z), 2 * e, Ways.hill(x, z - e) - Ways.hill(x, z + e), x, z);
            if (i == 0) first = c;
            if (i > 1) m.tri(first, last, c);
            last = c;
        }
    }

    /** Asphalt, pavement and yards, cut along the kerbs' true lines out of a coarse net; none in the river's channel but over the bridge. */
    private void ground() {
        float x0 = -442f, x1 = 212f, z0 = 4f, z1 = 530f, step = 2f;
        int nx = (int) ((x1 - x0) / step), nz = (int) ((z1 - z0) / step), row = nx + 1;
        float[] road = new float[row * 2], yard = new float[row * 2], bank = new float[row * 2], f = new float[8], g = new float[8], h = new float[8];
        boolean[] on = new boolean[row * 2];
        for (int j = 0; j <= nz; j++) {
            System.arraycopy(road, row, road, 0, row);
            System.arraycopy(yard, row, yard, 0, row);
            System.arraycopy(bank, row, bank, 0, row);
            System.arraycopy(on, row, on, 0, row);
            float z = z0 + j * step;
            for (int i = 0; i <= nx; i++) {
                float x = x0 + i * step;
                int o = row + i;
                on[o] = Ways.laid(x, z) && (x < Land.STREET_END || z > 200f);
                boolean by = on[o] && (x < 90f || z < 56f || z > 230f);
                road[o] = by ? Ways.road(x, z) : 9f;
                yard[o] = z < Land.FRONT + 6f ? -9f : by ? Math.min(z - Land.FRONT - 6f, Math.min(Ways.front(x, z) - 0.4f, court(x, z))) : 9f;
                float d = on[o] ? Ways.river(x, z) : 99f;
                bank[o] = d > 30f ? 9f : Math.max(d - Ways.CHANNEL, d < Ways.CHANNEL + 4f ? Ways.DECK - Math.min(Ways.from(Ways.GARDEN, x, z, null), Math.min(Ways.from(Ways.BRIDGE, x, z, null), Ways.from(Ways.HIGH, x, z, null))) : -9f);
            }
            if (j == 0) continue;
            for (int i = 0; i < nx; i++) {
                float x = x0 + i * step, zb = z - step;
                if (!on[i] || !on[i + 1] || !on[row + i] || !on[row + i + 1]) continue;
                for (int k = 0; k < 2; k++) {
                    // corners going round so that they face up
                    int[] cx = k == 0 ? new int[]{0, 0, 1} : new int[]{0, 1, 1}, cz = k == 0 ? new int[]{0, 1, 1} : new int[]{0, 1, 0};
                    many[0] = 3;
                    for (int c = 0; c < 3; c++) {
                        cut[0][c * 2] = x + cx[c] * step;
                        cut[0][c * 2 + 1] = zb + cz[c] * step;
                        f[c] = road[cz[c] * row + i + cx[c]];
                        g[c] = yard[cz[c] * row + i + cx[c]];
                        h[c] = bank[cz[c] * row + i + cx[c]];
                    }
                    if (h[0] <= 0f && h[1] <= 0f && h[2] <= 0f) continue;
                    if (h[0] < 0f || h[1] < 0f || h[2] < 0f) {
                        // at the channel's edge: paving up to it
                        part(0, 5, h, 1f);
                        t.m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
                        lay(5, 0f, false);
                        continue;
                    }
                    if (f[0] > 0f && f[1] > 0f && f[2] > 0f && g[0] > 0f && g[1] > 0f && g[2] > 0f) {
                        yard(x, zb);
                        lay(0, 0.02f, false);
                        continue;
                    }
                    part(0, 1, f, -1f);
                    part(0, 2, f, 1f);
                    t.m.of(Mesh.ASPHALT, 0xB8ADA6, 0.88f, Mesh.DULL);
                    lay(1, Land.WALK - Land.STREET, true);
                    if (many[1] >= 3 && many[2] >= 3) kerb(f);
                    for (int c = 0; c < many[2]; c++) g[c] = many[2] == 3 && many[1] < 3 ? g[c] : -1f;
                    part(2, 3, g, -1f);
                    t.m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
                    lay(3, 0f, false);
                    part(2, 4, g, 1f);
                    yard(x, zb);
                    lay(4, 0.02f, false);
                }
            }
        }
    }

    /** What a yard is of: trodden sand by the sea; past the river, more and more grass. */
    private void yard(float x, float z) {
        grass = x < -262f && z > 60f || z > 236f && Ways.front(x, z) > 8f;
        if (grass) t.m.of(Mesh.GRASS, 0x8E9656, 0.95f, Mesh.DULL); else t.m.of(Mesh.SAND, 0xC9B48E, 0.95f, Mesh.DULL);
    }

    /** How far from the vets' forecourt; under 0, on it. */
    private float court(float x, float z) {
        if (z > 200f) {
            float o = Garage.drive(x, z);
            for (int k = 0; k < 3; k++) {
                Lot a = k == 0 ? hall : k == 1 ? concert : workshop;
                float dx = x - a.x, dz = z - a.z;
                if (Math.abs(dx) + Math.abs(dz) > 70f) continue;
                float lx = dx * M4.cos(a.yaw) + dz * M4.sin(a.yaw), lz = dz * M4.cos(a.yaw) - dx * M4.sin(a.yaw);
                o = Math.min(o, Math.max(Math.abs(lx - a.wide * 0.5f) - a.wide * 0.5f - 0.6f, Math.max(-11f - lz, lz - 1f)));
            }
            return o;
        }
        float c = M4.cos(house.yaw), s = M4.sin(house.yaw), dx = x - house.x, dz = z - house.z, lx = dx * c + dz * s, lz = dz * c - dx * s;
        return Math.max(Math.abs(lx - house.wide * 0.5f) - house.wide * 0.5f - 1.2f, Math.max(-6f - lz, lz - 1f));
    }

    /** Along where the roadway is cut from the pavement in the piece in hand: a face of granite, and its top. */
    private void kerb(float[] f) {
        float[] a = cut[0], e = new float[4];
        int n = 0;
        for (int i = 0; i < 3 && n < 2; i++) {
            int j = (i + 1) % 3;
            if (f[i] >= 0f == f[j] >= 0f) continue;
            float k = f[i] / (f[i] - f[j]);
            e[n * 2] = a[i * 2] + (a[j * 2] - a[i * 2]) * k;
            e[n++ * 2 + 1] = a[i * 2 + 1] + (a[j * 2 + 1] - a[i * 2 + 1]) * k;
        }
        if (n < 2) return;
        float dx = e[2] - e[0], dz = e[3] - e[1], l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 0.01f) return;
        // out, onto the pavement
        float ox = -dz / l, oz = dx / l, w = 0.16f;
        if (Ways.road(e[0] + ox * 0.3f, e[1] + oz * 0.3f) < Ways.road(e[0] - ox * 0.3f, e[1] - oz * 0.3f)) { ox = -ox; oz = -oz; }
        // the pair so ordered that the face looks at the road
        if ((dx * oz - dz * ox) > 0f) {
            float s = e[0]; e[0] = e[2]; e[2] = s;
            s = e[1]; e[1] = e[3]; e[3] = s;
        }
        float ha = Ways.hill(e[0], e[1]), hb = Ways.hill(e[2], e[3]), up = 0.012f, d = Land.WALK - Land.STREET + 0.05f;
        Mesh m = t.m;
        m.of(Mesh.GRANITE, 0xB9B4AA, 0.75f, Mesh.DULL);
        m.open = 0.8f;
        m.quad(e[0], ha - d, e[1], e[2], hb - d, e[3], e[2], hb + up, e[3], e[0], ha + up, e[1]);
        m.open = 1f;
        m.quad(e[0], ha + up, e[1], e[2], hb + up, e[3], e[2] + ox * w, hb + up, e[3] + oz * w, e[0] + ox * w, ha + up, e[1] + oz * w);
    }

    // ---- what is in the streets ----

    /** A flat strip on the roadway: along a line from a to b, so far aside, so wide. */
    private void strip(int line, float a, float b, float aside, float wide) {
        Ways.at(line, a, p);
        Ways.at(line, b, q);
        float w = wide * 0.5f, up = 0.010f - (Land.WALK - Land.STREET);
        float ax = p[0] - p[3] * aside, az = p[1] + p[2] * aside, bx = q[0] - q[3] * aside, bz = q[1] + q[2] * aside;
        float[] x = {ax - p[3] * w, ax + p[3] * w, bx + q[3] * w, bx - q[3] * w}, z = {az + p[2] * w, az - p[2] * w, bz - q[2] * w, bz + q[2] * w};
        Mesh m = t.m;
        int[] c = new int[4];
        for (int i = 0; i < 4; i++) c[i] = m.corner(x[i], Ways.hill(x[i], z[i]) + up, z[i], 0f, 1f, 0f, x[i], z[i]);
        m.tri(c[0], c[2], c[1]);
        m.tri(c[0], c[3], c[2]);
        m.tri(c[0], c[1], c[2]);
        m.tri(c[0], c[2], c[3]);
    }

    private void lines() {
        t.m.of(Mesh.ASPHALT, 0xF2ECDC, 0.7f, Mesh.DULL);
        float all = Ways.length(Ways.AVENUE);
        for (float s = 34f; s < all - 3f; s += 6f) {
            Ways.at(Ways.AVENUE, s + 1.3f, p);
            if (Ways.from(Ways.SECOND, p[0], p[1], null) < 8f || Ways.from(Ways.THIRD, p[0], p[1], null) < 8f) continue;
            strip(Ways.AVENUE, s, s + 1.3f, 0f, 0.13f);
            strip(Ways.AVENUE, s + 1.3f, s + 2.6f, 0f, 0.13f);
        }
        // the boulevard: broad dashes down its middle, one crossing before each street that meets it
        all = Ways.length(Ways.BOULEVARD);
        for (float s = 8f; s < all - 3f; s += 7.5f) {
            Ways.at(Ways.BOULEVARD, s + 1.5f, p);
            if (Ways.from(Ways.UPPER, p[0], p[1], null) < 13f || Ways.from(Ways.GATES, p[0], p[1], null) < 13f) continue;
            strip(Ways.BOULEVARD, s, s + 1.5f, 0f, 0.16f);
            strip(Ways.BOULEVARD, s + 1.5f, s + 3f, 0f, 0.16f);
        }
        for (int k = Ways.UPPER; k <= Ways.GATES; k++) {
            float at = k == Ways.UPPER ? by(Ways.BOULEVARD, -36f, 342f) : by(Ways.BOULEVARD, 6f, 414f);
            zebra(Ways.BOULEVARD, at - 11.5f);
            zebra(Ways.BOULEVARD, at + 11.5f);
            float over = k == Ways.UPPER ? by(Ways.UPPER, -36f, 342f) : by(Ways.GATES, 6f, 414f);
            zebra(k, over - 11.5f);
            zebra(k, over + 11.5f);
        }
        all = Ways.length(Ways.AVENUE);
        // crossings: by the shore, and on the avenue below each of the two streets
        float[] o = new float[1];
        Ways.from(Ways.AVENUE, -1f, 11.4f, o);
        zebra(Ways.AVENUE, o[0]);
        for (int k = Ways.SECOND; k <= Ways.THIRD; k++) {
            float best = 0f, d = 1e9f;
            for (float s = 0f; s < all; s += 0.5f) {
                Ways.at(Ways.AVENUE, s, p);
                float e = Ways.from(k, p[0], p[1], null);
                if (e < d) { d = e; best = s; }
            }
            zebra(Ways.AVENUE, best - 8.2f);
        }
        // the lane: a long step every meter and a half
        t.m.of(Mesh.GRANITE, 0xC9BFAE, 0.8f, Mesh.DULL);
        for (int k = 0; k < 2; k++) for (float s = k == 0 ? 7f : 34f; s < Ways.length(k == 0 ? Ways.LANE : Ways.GARDEN) - 7f; s += 1.55f) {
            Ways.at(k == 0 ? Ways.LANE : Ways.GARDEN, s, p);
            float w = Ways.WIDE[k == 0 ? Ways.LANE : Ways.GARDEN], y = Ways.hill(p[0], p[1]);
            float[] at = new float[16];
            float yaw = (float) Math.atan2(p[2], -p[3]);
            M4.place(at, p[0], y, p[1], yaw, 0f, 0f);
            if (k == 1) {
                // the garden's slope goes across it as well: the step lies on it
                float[] e = new float[3], f = new float[3];
                M4.point(e, at, w, 0f, 0f);
                M4.point(f, at, -w, 0f, 0f);
                float lean = (float) Math.atan((Ways.hill(e[0], e[2]) - Ways.hill(f[0], f[2])) / (2f * w));
                M4.place(at, p[0], y, p[1], yaw, 0f, 0.1f);
                M4.point(f, at, w, 0f, 0f);
                M4.place(at, p[0], y, p[1], yaw, 0f, f[1] > y ? lean : -lean);
            }
            t.m.at = at;
            t.m.box(-w, -0.2f, -0.16f, w, 0.085f, 0.16f);
            t.m.at = null;
        }
    }

    private void zebra(int line, float s) {
        for (float a = -Ways.HALF[line] + 0.5f; a < Ways.HALF[line] - 0.3f; a += 1.02f) strip(line, s - 1.7f, s + 1.7f, a + 0.1f, 0.5f);
    }

    private void lamps() {
        ArrayList<float[]> l = new ArrayList<float[]>();
        for (int k = 0; k < Ways.LINE.length; k++) {
            if (k == Ways.LANE || k == Ways.RIVER || k == Ways.CAPE) continue;
            float all = Ways.length(k), side = 1f;
            for (float s = k == Ways.AVENUE ? 40f : 8f; s < all - 2f; s += k == Ways.AVENUE ? 15f : k == Ways.BACK ? 26f : 17f, side = -side) {
                Ways.at(k, s, p);
                float d = Ways.HALF[k] < 0f ? Ways.WIDE[k] - 0.4f - (k == Ways.BACK ? 0.15f : 0f) : Ways.HALF[k] + 0.55f, x = p[0] - side * p[3] * d, z = p[1] + side * p[2] * d;
                if (Ways.road(x, z) < 0.35f || Ways.river(x, z) < 10.5f) continue;
                float y = Ways.hill(x, z);
                Lamps.One a = t.lampAt(x, y, z);
                a.light = l.size();
                a.line = k;
                a.s = s;
                l.add(new float[]{x, y + 3.98f, z});
            }
            // the boulevard: a tree on either side every so far
            if (k == Ways.BOULEVARD) for (float s = 12f; s < all - 30f; s += 10f) for (int e = -1; e <= 1; e += 2) {
                Ways.at(k, s, p);
                float d = Ways.HALF[k] + 1.05f, x = p[0] - e * p[3] * d, z = p[1] + e * p[2] * d;
                if (Ways.road(x, z) < 0.7f || Ways.from(Ways.UPPER, x, z, null) < 11f || Ways.from(Ways.GATES, x, z, null) < 11f) continue;
                boolean lit = false;
                for (int i = 0; i < l.size(); i++) if (Math.hypot(l.get(i)[0] - x, l.get(i)[2] - z) < 2.6f) lit = true;
                // the town hall and the concert hall are to be seen
                if (Math.abs(s - hall.along) < 9f && e == hall.hand || Math.abs(s - concert.along) < 10f && e == concert.hand || Math.abs(s - Arena.lot.along) < 8f && e == Arena.lot.hand) continue;
                if (!lit) tree(x, z, 1.35f + 0.25f * r.nextFloat());
            }
            // trees along the avenue, between the lamps
            if (k == Ways.AVENUE) for (float s = 47.5f; s < all - 6f; s += 7.5f) for (int e = -1; e <= 1; e += 2) {
                Ways.at(k, s, p);
                float d = Ways.HALF[k] + 0.95f, x = p[0] - e * p[3] * d, z = p[1] + e * p[2] * d;
                if (Ways.road(x, z) < 0.6f || Ways.from(Ways.SECOND, x, z, null) < 9f || Ways.from(Ways.THIRD, x, z, null) < 9f) continue;
                boolean lit = false;
                for (int i = 0; i < l.size(); i++) if (Math.hypot(l.get(i)[0] - x, l.get(i)[2] - z) < 2.6f) lit = true;
                if (lit) continue;
                tree(x, z, 1.15f + 0.2f * r.nextFloat());
            }
        }
        l.addAll(lanterns);
        // the lanterns by the vets' door, as one
        l.add(new float[]{vetsX + M4.sin(vetsYaw) * 0.7f, vetsY + 2.5f, vetsZ - M4.cos(vetsYaw) * 0.7f});
        l.add(Garage.lantern());
        l.add(new float[]{Home.lot.wx(Home.DOOR + 1.72f, -1.5f), Home.lot.floor + 2.5f, Home.lot.wz(Home.DOOR + 1.72f, -1.5f)});
        l.add(new float[]{Loft.lot.wx(Loft.DOOR + 1.72f, -0.6f), Loft.lot.floor + 2.5f, Loft.lot.wz(Loft.DOOR + 1.72f, -0.6f)});
        lights = new float[l.size() * 3];
        for (int i = 0; i < l.size(); i++) System.arraycopy(l.get(i), 0, lights, i * 3, 3);
    }

    /** Across the narrow streets, from house to house: a line, and what was washed. */
    private void washing() {
        int[] colors = {0xF1EBDD, 0xD8E2E4, 0xC8503C, 0xF1EBDD, 0x4A7FA0, 0xE8B64C, 0xEDE4D0, 0x6E9A8C};
        for (int k = Ways.SECOND; k <= Ways.BRIDGE; k++) for (float s = 22f; s < Ways.length(k) - 12f; s += k == Ways.LANE ? 19f : 31f + 8f * r.nextFloat()) {
            Ways.at(k, s, p);
            float w = Ways.WIDE[k] - 0.1f, ax = p[0] - p[3] * w, az = p[1] + p[2] * w, bx = p[0] + p[3] * w, bz = p[1] - p[2] * w;
            // a house to tie it to on either side
            if (open(ax - p[3] * 0.8f, az + p[2] * 0.8f, 0f) || open(bx + p[3] * 0.8f, bz - p[2] * 0.8f, 0f) || Ways.from(Ways.AVENUE, p[0], p[1], null) < 12f) continue;
            float y = Ways.hill(p[0], p[1]) + 6.4f;
            Mesh m = t.m;
            m.of(Mesh.GRANITE, 0xCFC6B4, 0.9f, Mesh.CLOTH);
            int n = 9;
            float[] l = new float[n * 4];
            for (int i = 0; i < n; i++) {
                float u = i / (n - 1f);
                l[i * 4] = ax + (bx - ax) * u;
                l[i * 4 + 1] = y - 0.45f * 4f * u * (1f - u);
                l[i * 4 + 2] = az + (bz - az) * u;
                l[i * 4 + 3] = 0.012f;
            }
            m.pipe(l, 5);
            float u = 0.12f;
            while (u < 0.84f) {
                float len = (0.5f + 0.9f * r.nextFloat()) / (2f * w), v = Math.min(u + len, 0.9f), h = 0.55f + 0.75f * r.nextFloat();
                m.of(Mesh.PLASTER, colors[r.nextInt(colors.length)], 0.95f, Mesh.CLOTH);
                float x0 = ax + (bx - ax) * u, z0 = az + (bz - az) * u, x1 = ax + (bx - ax) * v, z1 = az + (bz - az) * v, y0 = y - 1.8f * u * (1f - u), y1 = y - 1.8f * v * (1f - v), sw = 0.10f * (r.nextFloat() - 0.3f);
                m.quad(x0, y0 - h, z0 + sw, x1, y1 - h, z1 + sw, x1, y1, z1, x0, y0, z0);
                m.quad(x1, y1 - h, z1 + sw, x0, y0 - h, z0 + sw, x0, y0, z0, x1, y1, z1);
                u = v + 0.02f + 0.05f * r.nextFloat();
            }
        }
    }

    /** Where a street is shut: the paving up, planks across it, red lamps on them. */
    private void closed(int line, float where, boolean byX) {
        float best = 0f, d = 1e9f;
        for (float s = 0f; s < Ways.length(line); s += 0.25f) {
            Ways.at(line, s, p);
            float e = Math.abs((byX ? p[0] : p[1]) - where);
            if (e < d) { d = e; best = s; }
        }
        Ways.at(line, best, p);
        // from the open side: its front looks back down the street
        boolean on = byX ? where < 0f == p[2] < 0f : p[3] > 0f;
        float dx = on ? -p[2] : p[2], dz = on ? -p[3] : p[3], w = Ways.WIDE[line] - 0.15f, y = Ways.hill(p[0], p[1]);
        t.frame((float) Math.atan2(dx, -dz), p[0], y, p[1]);
        Mesh m = t.m;
        float z = Land.FRONT, g = Land.WALK - 0.14f;
        for (float x = -w + 0.2f; x < w; x += (2 * w - 0.4f) / 4f) {
            m.of(Mesh.WOOD, 0x9C7A52, 0.85f, Mesh.DULL);
            m.box(x - 0.05f, g - 0.4f, z - 0.05f, x + 0.05f, g + 1.35f, z + 0.05f);
            m.box(x - 0.04f, g - 0.4f, z + 0.5f, x + 0.04f, g + 0.12f, z + 0.6f);
            m.quad(x + 0.04f, g + 0.02f, z + 0.6f, x + 0.04f, g + 1.0f, z + 0.05f, x - 0.04f, g + 1.0f, z + 0.05f, x - 0.04f, g + 0.02f, z + 0.6f);
        }
        for (int k = 0; k < 2; k++) {
            float y0 = g + 0.42f + 0.5f * k;
            int n = (int) (2 * w / 0.42f);
            for (int i = 0; i < n; i++) {
                m.of(Mesh.WOOD, (i + k) % 2 == 0 ? 0xC23A28 : 0xEFE8DA, 0.6f, Mesh.DULL);
                m.box(-w + 2 * w * i / n, y0, z - 0.09f, -w + 2 * w * (i + 1) / n, y0 + 0.24f, z - 0.05f);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
            m.lathe(s * w * 0.5f + 0.1f, z, new float[]{0.09f, g + 1.35f, 0.09f, g + 1.4f, 0.0f, g + 1.41f}, 10);
            m.of(Mesh.PLASTER, 0xFF5A30, 0.3f, Mesh.LAMP);
            m.lathe(s * w * 0.5f + 0.1f, z, new float[]{0.07f, g + 1.4f, 0.075f, g + 1.56f, 0.0f, g + 1.6f}, 10);
        }
        // sand to lay it in, stones in a heap
        m.of(Mesh.SAND, 0xE2C894, 0.95f, Mesh.DULL);
        m.stone(-1.4f, g - 0.1f, z + 2.6f, 1.7f, 0.95f, 1.5f, 1.6f, 0.12f, 5, 14);
        Random h = new Random(line * 31 + (byX ? 1 : 0));
        m.of(Mesh.GRANITE, 0xA7A096, 0.85f, Mesh.DULL);
        for (int i = 0; i < 46; i++) {
            float a = h.nextFloat() * 6.28f, e = 1.1f * (float) Math.sqrt(h.nextFloat());
            m.stone(1.9f + e * M4.cos(a), g + 0.08f + Math.max(0f, 0.75f - 0.7f * e) * h.nextFloat(), z + 2.4f + e * M4.sin(a), 0.11f, 0.09f, 0.13f, 4.5f, 0.1f, i, 5);
        }
        Solid.bar(-w - 0.4f, z - 0.12f, w + 0.4f, z + 0.12f, g - 0.5f, g + 1.3f);
        Solid.veil(-w - 0.4f, z - 0.12f, w + 0.4f, z + 0.12f, g + 1.3f, 90f);
        t.straight();
    }

    /** More of the town, up the hill and to both sides: plain, only seen from afar. */
    private void beyond() {
        Random h = new Random(5);
        for (float row = 50f; row < 640f; row += row < 350f ? 19f : 23f) {
            float x = -330f - 20f * h.nextFloat();
            while (x < (row < 180f ? 230f : 300f)) {
                float w = 11f + 11f * h.nextFloat(), z = row + 7f * M4.sin(x / 37f + row) + 5f * h.nextFloat(), yaw = 0.35f * M4.sin(x / 61f + row / 40f) + 0.2f * (h.nextFloat() - 0.5f), at = x + w * 0.5f;
                float keep = x;
                x += w + (h.nextInt(3) == 0 ? 8f * h.nextFloat() : 0.6f);
                boolean mine = at > Ways.EAST - 40f && at < Ways.WEST + 40f && z < Ways.NORTH + 30f;
                if (mine) {
                    // only where nothing of the quarter's own is
                    Lot a = new Lot();
                    a.x = keep;
                    a.z = z;
                    a.yaw = yaw;
                    a.wide = w;
                    a.deep = 10f;
                    if (keep > Ways.EAST - 6f - w && keep < Ways.WEST + 4f && z < Ways.NORTH + 4f || !fits(a, null, 0.6f, 0.6f)) continue;
                }
                if (Ways.beside(at, z) < 30f || Ways.open(at, z) > -9f && z > 60f && Ways.yard(at, z) < 0f || !fits(kept(keep, z, yaw, w), null, 0.6f, 0.6f)) continue;
                if (Land.inHead(at, z) > -14f || at > 100f && z < 70f || h.nextFloat() > 1.25f - Math.max(0f, z - 330f) / 300f) continue;
                far(keep, z, yaw, w, 9f + 3.3f * h.nextInt(3), h.nextInt(Town.WALLS.length), h);
            }
        }
        // a clock tower and a dome over them
        float y = Ways.hill(-196f, 128f), z = 128f;
        Mesh m = t.m;
        t.plaster(0xE8CDA0);
        m.box(-200f, y - 6f, z - 4f, -192f, y + 30f, z + 4f);
        Solid.block(-200f, z - 4f, -192f, z + 4f, y - 6f, y + 30f);
        Solid.block(-198f, z - 2f, -194f, z + 2f, y + 30f, y + 36f);
        m.of(Mesh.TILES, 0x3E7F74, 0.6f, Mesh.DULL);
        m.lathe(-196f, z, new float[]{5.6f, y + 30f, 4.2f, y + 33f, 1.2f, y + 39f, 0.05f, y + 43f}, 4);
        y = Ways.hill(78f, 168f);
        t.plaster(0xEAD9BC);
        m.lathe(78f, 168f, new float[]{9f, y - 6f, 9f, y + 15f, 9.6f, y + 15.4f, 9.6f, y + 16.2f}, 32);
        m.of(Mesh.TILES, 0x4B8C7E, 0.55f, Mesh.DULL);
        m.lathe(78f, 168f, new float[]{9f, y + 16.2f, 8.6f, y + 19f, 7.4f, y + 21.6f, 5.4f, y + 23.8f, 2.8f, y + 25.2f, 0.7f, y + 25.8f, 0.6f, y + 28f, 0.02f, y + 28.4f}, 32);
    }

    private static Lot kept(float x, float z, float yaw, float w) {
        Lot a = new Lot();
        a.x = x;
        a.z = z;
        a.yaw = yaw;
        a.wide = w;
        a.deep = 10f;
        return a;
    }

    private final ArrayList<Lot> crowd = new ArrayList<Lot>();

    private void far(float x, float z, float yaw, float w, float high, int wall, Random h) {
        Lot a = new Lot();
        a.kind = Lot.FAR;
        a.x = x;
        a.z = z;
        a.yaw = yaw;
        a.wide = w;
        a.deep = 10f;
        a.floor = a.low = Place.country(x + w * 0.5f, z);
        // as deep into the slope as its lowest corner asks
        for (int k = 0; k < 6; k++) a.low = Math.min(a.low, Place.country(a.wx(w * 0.5f * (k % 3), 10f * (k / 3)), a.wz(w * 0.5f * (k % 3), 10f * (k / 3))));
        a.high = high;
        a.wall = wall;
        a.tiles = h.nextInt(2);
        a.seed = 1000 + crowd.size();
        if (Ways.yard(a.x + w * 0.5f, z) > 0f && z > 47f) {
            // one walks there: no mere block, but a plain house, on the ground as it is laid
            a.kind = Lot.YARD;
            a.storeys = Math.max(2, Math.round((high - 0.2f) / Town.STOREY));
            a.floor = Ways.hill(a.wx(w * 0.5f, 5f), a.wz(w * 0.5f, 5f));
            a.low = a.floor;
            for (int k = 0; k < 6; k++) a.low = Math.min(a.low, Ways.hill(a.wx(w * 0.5f * (k % 3), 10f * (k / 3)), a.wz(w * 0.5f * (k % 3), 10f * (k / 3))));
        }
        crowd.add(a.boxed());
    }

    // ---- the vets' ----

    private Lot house;

    /** Its place is taken first: a little back from the third street, a forecourt before it. */
    private void vets() {
        float best = 0f, d = 1e9f;
        for (float s = 0f; s < Ways.length(Ways.THIRD); s += 0.25f) {
            Ways.at(Ways.THIRD, s, p);
            float e = Math.abs(p[0] + 116f);
            if (e < d) { d = e; best = s; }
        }
        Ways.at(Ways.THIRD, best, p);
        // the uphill side of the street; its front looks down at it
        float fx = p[3], fz = -p[2];
        if (fz > 0f) { fx = -fx; fz = -fz; }
        house = new Lot();
        house.kind = Lot.VETS;
        house.yaw = (float) Math.atan2(fx, -fz);
        house.wide = 5 * Town.BAY + 0.8f;
        house.deep = 11f;
        float back = Ways.WIDE[Ways.THIRD] + 5.2f, cx = p[0] - fx * back, cz = p[1] - fz * back;
        house.x = cx - house.wide * 0.5f * M4.cos(house.yaw);
        house.z = cz - house.wide * 0.5f * M4.sin(house.yaw);
        stand(house);
        lots.add(house);
        // no one builds on the forecourt
        Lot yard = new Lot();
        yard.kind = -2;
        yard.yaw = house.yaw;
        yard.wide = house.wide + 4f;
        yard.deep = 5.0f;
        yard.x = wx(house, -2f, -5.1f);
        yard.z = wz(house, -2f, -5.1f);
        lots.add(yard);
        vetsX = cx;
        vetsY = house.floor;
        vetsZ = cz;
        vetsYaw = house.yaw;
    }

    /** A place before the vets' door: so far out from it, so far to the side. */
    static void before(float out, float aside, float[] o) {
        o[0] = vetsX + M4.sin(vetsYaw) * out + M4.cos(vetsYaw) * aside;
        o[1] = vetsZ - M4.cos(vetsYaw) * out + M4.sin(vetsYaw) * aside;
    }

}
