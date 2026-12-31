package com.shumtugle.calasal;

import java.util.Random;

/** What people built along the shore: houses, the road, the promenade, the slipway, the pier, the lighthouse. */
final class Town {
    static final int[] WALLS = {0xE08A6C, 0xEED9B2, 0xE2A746, 0xEFB48C, 0xC86A4A, 0xF0E4CC, 0xE9C25C, 0xD98C74, 0xB95A40, 0xE8CFA8};
    static final int[] SHUTTERS = {0x3E8C84, 0x5B86A0, 0x66743A, 0x7A5A44, 0x2F6B62};
    static final float STOREY = 3.3f, BAY = 2.9f, DEEP = 12f;

    Mesh m = new Mesh();
    private final Mesh main = m;
    /** The small things as they are, for near by; and a few plain pieces that pass for them from afar. */
    final Mesh near = new Mesh(), far = new Mesh();
    Random rnd = new Random(78);
    /** The mirror in a shop's front: its middle along the street and how high; its plane. */
    static float mirrorX, mirrorY;
    static final float MIRROR_Z = Land.FRONT + 0.10f;
    private boolean hung;

    /** The row by the shore: where each begins, how wide, how many storeys, its colour. Where one does not begin where the last ended, a way goes up between them. */
    private static final float[][] ROW = {{-236f, 18.2f, 5, 1}, {-217.8f, 18.2f, 4, 3}, {-199.6f, 21.1f, 5, 7}, {-178.5f, 18.2f, 3, 0}, {-151.3f, 12.4f, 3, 3}, {-138.9f, 21.1f, 4, 6}, {-117.8f, 18.2f, 3, 8}, {-99.6f, 15.3f, 4, 2},
            {-75.3f, 21.1f, 4, 5}, {-54.2f, 12.4f, 4, 7}, {-41.8f, 12.4f, 4, 1}, {-29.4f, 21.1f, 4, 3}, {6.7f, 12.4f, 5, 6}, {19.1f, 21.1f, 5, 9}, {40.2f, 15.3f, 4, 3}, {55.5f, 15.3f, 3, 5}, {79.8f, 21.1f, 5, 8}, {100.9f, 11.1f, 5, 1}};

    /** Every house there is, once laid out. */
    static Lot[] lots;

    /**
     * All that stands for good: the streets, the shore's works; and where every house is, what is
     * solid of it. The houses themselves are put up as one comes near them (see Masons).
     */
    static Mesh[] build() {
        Solid.clear();
        Lamps.ALL.clear();
        Town t = new Town(false);
        t.street();
        t.promenade();
        t.slipway();
        t.pier();
        t.lighthouse();
        java.util.ArrayList<Lot> all = new java.util.ArrayList<Lot>();
        for (int k = 0; k < ROW.length; k++) {
            float[] r = ROW[k];
            Lot l = new Lot();
            l.kind = Lot.SHORE;
            l.x = r[0];
            l.z = Land.FRONT;
            l.wide = r[1];
            l.deep = DEEP;
            l.floor = l.low = Land.WALK;
            l.storeys = (int) r[2];
            l.wall = (int) r[3];
            l.seed = k;
            l.shops = 1f;
            l.climbLeft = k > 0 && r[0] - ROW[k - 1][0] - ROW[k - 1][1] > 1f;
            l.climbRight = k + 1 < ROW.length && ROW[k + 1][0] - r[0] - r[1] > 1f;
            // one window of the row is a glazier's: a mirror fills it
            float side = (r[1] - bays(r[1]) * BAY) * 0.5f;
            for (int b = 0; b < bays(r[1]) && mirrorAt < 0; b++) if (r[0] + side + b * BAY > 24f) {
                mirrorAt = b;
                l.mirror = true;
                mirrorX = r[0] + side + b * BAY + 1.45f;
                mirrorY = Land.WALK + 1.385f;
            }
            all.add(l.boxed());
        }
        t.ends();
        Quarter q = new Quarter(t);
        q.build(all);
        Civic.build(t);
        Garage.build(t, t.m, t.near);
        Arena.draw(t);
        Council.draw(t, all);
        Hall.choose(all, q);
        t.laying = true;
        Arena.solid(t);
        Council.solid(t);
        for (int i = 0; i < all.size(); i++) t.raise(all.get(i));
        t.laying = false;
        lots = all.toArray(new Lot[0]);
        return new Mesh[]{t.m, t.near, t.far, q.water};
    }

    private static int mirrorAt = -1;

    static int bays(float wide) { return (int) ((wide - 0.3f) / BAY); }

    // the way in of the house in hand, if it has one
    private Hall hall, gone;
    // only what is solid is put down; nothing solid is, only what is seen
    private boolean laying;
    private final boolean mute;
    // a number for each window and wall, so that what is there is the same however often it is made
    private int key, houseSeed, wallNo = 1;

    private Town(boolean mute) { this.mute = mute; }

    private float chance(int n) { return Noise.hash(key, n, 57); }

    private static float chance(int seed, int n) { return Noise.hash(seed * 31 + 7, n, 91); }

    private int pane() { return ((int) (chance(11) * 255f) << 16) | ((int) (chance(12) * 255f) << 8) | (int) (chance(13) * 255f); }

    /** One house as it is close by: what passes for its small things from farther off, all the rest of it, the small things. So many corners of each. */
    static Mesh house(Lot a, int[] many) {
        Town t = new Town(true);
        t.raise(a);
        many[0] = t.far.count;
        many[1] = t.m.count;
        many[2] = t.near.count;
        Mesh[] all = {t.far, t.m, t.near};
        return Mesh.join(all);
    }

    /** A house put up, or, while laying, only what is solid of it. */
    private void raise(Lot a) {
        if (a.kind >= Lot.FAR) return;
        frame(a.yaw, a.x, a.floor, a.z);
        deep = a.deep;
        drop = a.kind == Lot.SHORE ? 0f : Math.max(0.05f, a.floor - a.low);
        rnd = new Random(a.seed * 77L + 5);
        houseSeed = a.seed * 13 + a.kind;
        if (a.home) { if (laying) Home.solid(this, drop); else Home.draw(this, drop); }
        else if (a.kind == Lot.VETS) vets(a.wide);
        else {
            int wall = wall(a);
            leftBare = a.left;
            rightBare = a.right;
            shops = a.shops;
            doorBay = door(a);
            hall = a.hall;
            crown = a.loft;
            hung = !a.mirror;
            if (a.kind == Lot.YARD) plainHouse(a.wide, a.storeys, wall, shutters(a), a.seed);
            else {
                house(0f, a.wide, a.storeys, wall, a.seed);
                if (a.climbLeft && (a.left || a.kind == Lot.SHORE)) ladder(0f, 1f, lastTop);
                if (a.climbRight && (a.right || a.kind == Lot.SHORE)) ladder(a.wide, -1f, lastTop);
            }
        }
        hall = null;
        crown = false;
        drop = 0f;
        deep = DEEP;
        straight();
    }

    private static int wall(Lot a) { return a.kind == Lot.VETS ? 0xF7F4EC : WALLS[a.kind == Lot.SHORE ? a.wall : colour(a.seed)]; }

    /** Its colour's number, never the one before's. */
    private static int colour(int seed) {
        int n = (int) (chance(seed, 1) * 0.999f * WALLS.length), last = seed > 0 ? (int) (chance(seed - 1, 1) * 0.999f * WALLS.length) : -1;
        return n == last ? (n + 3) % WALLS.length : n;
    }

    private static int door(Lot a) { return a.kind == Lot.VETS ? 2 : a.hall != null ? a.hall.bay : a.kind == Lot.SHORE ? -1 : (int) (chance(a.seed, 2) * 0.999f * bays(a.wide)); }

    private static int shutters(Lot a) { return a.kind == Lot.VETS ? TURQUOISE : SHUTTERS[(int) (chance(a.seed, 3) * 0.999f * SHUTTERS.length)]; }

    // ---- from far off ----

    /**
     * The same house as a few plain faces: walls and roof into m, what lies on the walls into over
     * (drawn a hair nearer), and a body a little smaller into cast, to throw its shadow.
     */
    static void silhouette(Lot a, Mesh walls, Mesh over, Mesh cast) {
        if (a.home) {
            a.walls = walls.count;
            a.over = over.count;
            a.cast = cast.count;
            Home.silhouette(a, walls, cast);
            a.wallsMany = walls.count - a.walls;
            a.castMany = cast.count - a.cast;
            return;
        }
        Town t = new Town(true);
        t.houseSeed = a.seed * 13 + a.kind;
        t.gone = a.hall != null && a.hall.through ? a.hall : null;
        float[] at = new float[16];
        M4.place(at, a.x, a.floor, a.z, a.yaw, 0f, 0f);
        walls.at = over.at = cast.at = at;
        a.walls = walls.count;
        a.over = over.count;
        a.cast = cast.count;
        boolean yard = a.kind == Lot.YARD, plain = a.kind == Lot.FAR;
        int wall = plain ? WALLS[a.wall] : wall(a), shutter = plain ? 0 : shutters(a), side = mix(wall, 0xBFA98C, 0.45f), tiles = plain ? a.tiles == 0 ? 0xCF6A46 : 0xC05C3C : a.seed % 2 == 0 ? 0xD8714A : 0xC96242;
        float w = a.wide, d = a.deep, top = plain ? a.high : a.storeys * STOREY + (yard ? 0.2f : 0.5f), foot = plain ? Math.min(-4f, a.low - a.floor - 2.5f) : a.low - a.floor - 0.8f, out = yard || plain ? 0.5f : 0.62f, ends = yard || plain ? 0.3f : 0.15f, back = yard || plain ? 0.5f : 0.4f, up = yard ? 2f : 2.2f, eaves = top + (plain ? 0f : 0.12f);
        Mesh m = walls;
        if (yard || plain) {
            m.of(Mesh.PLASTER, yard ? side : wall, 0.9f, Mesh.DULL);
            m.quad(w, foot, 0f, 0f, foot, 0f, 0f, top, 0f, w, top, 0f);
        } else for (int s = 0; s < a.storeys; s++) {
            float y = s == 0 ? foot : s * STOREY, yt = s == a.storeys - 1 ? top : s * STOREY + STOREY;
            m.of(Mesh.PLASTER, s == 0 ? mix(wall, 0xC7BDAD, 0.6f) : wall, 0.9f, Mesh.DULL);
            m.quad(w, y, 0f, 0f, y, 0f, 0f, yt - 0.3f, 0f, w, yt - 0.3f, 0f);
            m.of(Mesh.PLASTER, mix(wall, 0xF2EBDC, s == 0 ? 0.75f : 0.5f), 0.85f, Mesh.DULL);
            m.quad(w, yt - 0.3f, 0f, 0f, yt - 0.3f, 0f, 0f, yt, 0f, w, yt, 0f);
        }
        m.of(Mesh.PLASTER, plain ? wall : side, 0.9f, Mesh.DULL);
        m.quad(0f, foot, 0f, 0f, foot, d, 0f, top, d, 0f, top, 0f);
        m.quad(w, foot, d, w, foot, 0f, w, top, 0f, w, top, d);
        m.quad(0f, foot, d, w, foot, d, w, top, d, 0f, top, d);
        if (!a.loft) for (int k = 0; k < 2; k++) {
            float x = k * w, n = k == 0 ? -1f : 1f;
            int p = m.corner(x, top, 0f, n, 0f, 0f, 0f, 0f), q = m.corner(x, top, d, n, 0f, 0f, d, 0f), r = m.corner(x, eaves + up - 0.1f, d * 0.5f, n, 0f, 0f, d / 2, 2f);
            if (k == 0) m.tri(p, q, r); else m.tri(p, r, q);
        }
        if (!plain) {
            // the eaves' white edge
            m.of(Mesh.PLASTER, 0xEFE6D4, 0.85f, Mesh.DULL);
            m.quad(w, top - 0.05f, -0.5f, 0f, top - 0.05f, -0.5f, 0f, top + 0.13f, -0.5f, w, top + 0.13f, -0.5f);
            m.shade(0.7f);
            m.quad(0f, top - 0.05f, -0.5f, w, top - 0.05f, -0.5f, w, top - 0.05f, 0f, 0f, top - 0.05f, 0f);
        }
        m.of(Mesh.TILES, tiles, 0.8f, Mesh.DULL);
        if (!a.loft) roof(m, w, d, eaves, up, out, back, ends);
        // chimneys
        if (a.hall != null && a.hall.lift) {
            float x0 = a.hall.kx - 1.15f, x1 = a.hall.kx + 1.15f, z0 = a.hall.kz - 1.15f, z1 = a.hall.kz + 1.15f, eaves1 = a.loft ? a.hall.level - 2.2f : eaves;
            m.of(Mesh.PLASTER, 0xE9DEC8, 0.9f, Mesh.DULL);
            m.box(x0, eaves1, z0, x1, eaves1 + 5.15f, z1);
            m.of(Mesh.TILES, 0x4B8C7E, 0.55f, Mesh.DULL);
            m.box(x0 - 0.1f, eaves1 + 5.15f, z0 - 0.15f, x1 + 0.1f, eaves1 + 5.27f, z1 + 0.15f);
        }
        if (!plain && !a.loft) for (int k = 0; k < (yard ? 1 : stacks(a.hall)); k++) {
            float cx = stackX(a.seed, k, w, yard), cz = stackZ(a.seed, k, d * 0.5f, yard), h = eaves + up + 0.9f;
            m.of(Mesh.PLASTER, 0xCDB79A, 0.9f, Mesh.DULL);
            m.quad(cx + 0.35f, eaves, cz - 0.3f, cx - 0.35f, eaves, cz - 0.3f, cx - 0.35f, h, cz - 0.3f, cx + 0.35f, h, cz - 0.3f);
            m.quad(cx - 0.35f, eaves, cz + 0.3f, cx + 0.35f, eaves, cz + 0.3f, cx + 0.35f, h, cz + 0.3f, cx - 0.35f, h, cz + 0.3f);
            m.quad(cx + 0.35f, eaves, cz + 0.3f, cx + 0.35f, eaves, cz - 0.3f, cx + 0.35f, h, cz - 0.3f, cx + 0.35f, h, cz + 0.3f);
            m.quad(cx - 0.35f, eaves, cz - 0.3f, cx - 0.35f, eaves, cz + 0.3f, cx - 0.35f, h, cz + 0.3f, cx - 0.35f, h, cz - 0.3f);
        }
        t.m = over;
        if (plain) {
            for (float q = 1f; q < w - 1.4f; q += 2.7f) for (float u = 1f; u < top - 1.9f; u += 3.3f) {
                t.key = a.seed * 977 + (int) (q * 10f) * 31 + (int) (u * 10f);
                t.glass(q, u, q + 0.95f, u + 1.8f, 0f);
            }
        } else {
            if (yard) t.dots(0f, 0f, w, d, a.storeys, 4, shutter, false); else t.face(a, shutter);
            t.dots(0f, 0f, w, d, a.storeys, 1, shutter, a.kind == Lot.SHORE);
            if (yard || a.right || a.kind == Lot.VETS) t.dots(0f, 0f, w, d, a.storeys, 2, shutter, false);
            if (yard || a.left || a.kind == Lot.VETS) t.dots(0f, 0f, w, d, a.storeys, 3, shutter, false);
            if (a.kind == Lot.VETS) {
                over.of(Mesh.PLASTER, TURQUOISE, 0.8f, Mesh.DULL);
                over.quad(w, 0f, 0f, w * 0.5f + 0.9f, 0f, 0f, w * 0.5f + 0.9f, 0.62f, 0f, w, 0.62f, 0f);
                over.quad(w * 0.5f - 0.9f, 0f, 0f, 0f, 0f, 0f, 0f, 0.62f, 0f, w * 0.5f - 0.9f, 0.62f, 0f);
                over.quad(w, 3.0f, 0f, 0f, 3.0f, 0f, 0f, 3.2f, 0f, w, 3.2f, 0f);
            }
        }
        m = cast;
        float i = plain ? 0f : 0.55f;
        m.of(Mesh.PLASTER, 0xFFFFFF, 1f, Mesh.DULL);
        m.quad(w, foot, i, 0f, foot, i, 0f, top, i, w, top, i);
        m.quad(0f, foot, i, 0f, foot, d, 0f, top, d, 0f, top, i);
        m.quad(w, foot, d, w, foot, i, w, top, i, w, top, d);
        m.quad(0f, foot, d, w, foot, d, w, top, d, 0f, top, d);
        if (a.loft) Loft.silhouette(walls, cast); else {
        roof(m, w, d, eaves, up, out, back, ends);
        for (int k = 0; k < 2; k++) {
            float x = k * w;
            int p = m.corner(x, top, 0f, 1f, 0f, 0f, 0f, 0f), q = m.corner(x, top, d, 1f, 0f, 0f, d, 0f), r = m.corner(x, eaves + up, d * 0.5f, 1f, 0f, 0f, 0f, 2f);
            m.tri(p, q, r);
        }
        }
        walls.at = over.at = cast.at = null;
        a.wallsMany = walls.count - a.walls;
        a.overMany = over.count - a.over;
        a.castMany = cast.count - a.cast;
    }

    private static void roof(Mesh m, float w, float d, float eaves, float up, float out, float back, float ends) {
        float r = eaves + up, z = d * 0.5f;
        m.quad(w + ends, eaves, -out, -ends, eaves, -out, -ends, r, z, w + ends, r, z);
        m.quad(-ends, eaves, d + back, w + ends, eaves, d + back, w + ends, r, z, -ends, r, z);
    }

    /** The front's windows, shutters, doors and shops as flat patches, each where it is close by. */
    private void face(Lot a, int shutter) {
        int n = bays(a.wide), door = door(a);
        float side = (a.wide - n * BAY) * 0.5f;
        for (int s = 0; s < a.storeys; s++) for (int b = 0; b < n; b++) {
            float y = s * STOREY, x = side + b * BAY;
            key = houseSeed * 977 + s * 31 + b;
            if (s == 0 && b == door && a.hall != null) {
                m.of(Mesh.PLASTER, 0xD8C49C, 0.9f, Mesh.ROOM).open = 0.55f;
                front(a.hall.cx - Hall.DOOR, y, a.hall.cx + Hall.DOOR, y + Hall.DOOR_HIGH, 0f);
                m.open = 1f;
            } else if (s == 0 && b == door) {
                m.of(Mesh.WOOD, mix(shutter, 0x3A2A1E, 0.35f), 0.55f, Mesh.DULL);
                front(x + 0.75f, y, x + 2.15f, y + 2.75f, 0f);
            } else if (s == 0 && isShop(a.shops)) glass(x + 0.3f, y + 0.05f, x + 2.6f, y + 2.72f, 0f);
            else {
                boolean rail = isRail(s, a.kind == Lot.VETS);
                float y0 = y + (rail ? 0.12f : 0.72f), y1 = y + 2.7f;
                boolean shut = isShut(s);
                if (!shut) glass(x + 0.95f, y0, x + 1.95f, y1, 0f);
                m.of(Mesh.WOOD, shutter, 0.65f, Mesh.DULL).shade(0.9f);
                if (shut) front(x + 0.95f, y0, x + 1.95f, y1, 0f);
                else {
                    front(x + 0.33f, y0, x + 0.83f, y1, 0f);
                    front(x + 2.07f, y0, x + 2.57f, y1, 0f);
                }
                if (rail) {
                    m.of(Mesh.PLASTER, 0x4A4B4D, 0.6f, Mesh.DULL);
                    front(x + 0.45f, y - 0.05f, x + 2.45f, y + 0.12f, 0f);
                }
            }
        }
    }

    /** Which bays of a house's front have an awning over them: the middle of each, into o; how many. */
    static int awnings(Lot a, float[] o) {
        Town t = new Town(true);
        t.houseSeed = a.seed * 13 + a.kind;
        int n = bays(a.wide), door = door(a), k = 0;
        float side = (a.wide - n * BAY) * 0.5f;
        for (int b = 0; b < n && k < o.length; b++) {
            t.key = t.houseSeed * 977 + b;
            if (b != door && t.isShop(a.shops) && (a.seed * 31 + b) % 3 != 0 && !(a.mirror && a.x + side + b * BAY > 24f)) o[k++] = side + (b + 0.5f) * BAY;
        }
        return k;
    }

    private boolean isShop(float shops) { return shops >= 1f || chance(4) < shops; }

    private boolean isShut(int storey) { return chance(5) < (storey == 0 ? 0.2f : 0.125f); }

    private boolean isRail(int storey, boolean vets) { return storey > 0 && !vets && chance(6) < 0.4f; }

    /** A flush wall's windows as flat patches: the wall behind (1), at the right end (2), at the left (3), the front (4). */
    private void dots(float x0, float z0, float w, float d, int storeys, int which, int shutter, boolean doors) {
        float len = which == 2 || which == 3 ? d : w;
        int n = (int) ((len - 1f) / 3.4f);
        float gap = len / n;
        for (int s = 0; s < storeys; s++) for (int b = 0; b < n; b++) {
            key = houseSeed * 977 + which * 131 + s * 17 + b;
            if (chance(7) < 0.2f) continue;
            if (which == 1 && s == 0 && gone != null && Math.abs(gap * (b + 0.5f) - gone.cx) < 2.1f) continue;
            float y = s * STOREY, c = gap * (b + 0.5f), l = y + 0.95f, h = y + 2.6f;
            boolean door = doors && s == 0 && chance(8) < 0.33f;
            if (door) l = y;
            if (door || chance(9) < 0.25f) m.of(Mesh.WOOD, door ? mix(shutter, 0x4A3526, 0.6f) : shutter, 0.65f, Mesh.DULL);
            else m.of(Mesh.PLASTER, pane(), 0.06f, Mesh.GLASS);
            float a = c - 0.5f, e = c + 0.5f;
            if (which == 1) m.quad(a, l, d, e, l, d, e, h, d, a, h, d);
            else if (which == 4) m.quad(w - a, l, 0f, w - e, l, 0f, w - e, h, 0f, w - a, h, 0f);
            else if (which == 2) m.quad(w, l, d - a, w, l, d - e, w, h, d - e, w, h, d - a);
            else m.quad(0f, l, a, 0f, l, e, 0f, h, e, 0f, h, a);
        }
    }

    /** How many chimneys: none where a lift's hut stands on the ridge. */
    private static int stacks(Hall h) { return h != null && h.lift ? 0 : 2; }

    private static float stackX(int seed, int k, float wide, boolean yard) { return wide * (yard ? 0.25f + 0.5f * chance(seed, 20) : 0.2f + 0.6f * chance(seed, 20 + k)); }

    private static float stackZ(int seed, int k, float ridge, boolean yard) { return yard ? ridge + 1.2f : ridge - 1.4f + 2f * chance(seed, 30 + k); }

    // ---- the houses ----

    /** Along the shore; or, put down by a frame, along any street: then deep, bare-sided, on a slope, as the fields below say. */
    void house(float x0, float wide, int storeys, int wall, int seed) {
        float z = Land.FRONT, y0 = Land.WALK, x1 = x0 + wide, top = y0 + storeys * STOREY + 0.5f;
        float DEEP = deep;
        int bays = bays(wide);
        float side = (wide - bays * BAY) * 0.5f;
        int shutter = paint != 0 ? paint : SHUTTERS[(int) (chance(seed, 3) * 0.999f * SHUTTERS.length)];
        int stone = mix(wall, 0xC7BDAD, 0.6f);
        lastTop = top;
        if (laying) {
            if (hall != null) hall.solid(-1f - drop, top - y0); else Solid.block(x0, z, x1, z + DEEP, y0 - 1f - drop, top + 0.1f);
            if (crown) { Loft.solid(this); if (doorBay >= 0) steps(x0 + side + doorBay * BAY + 0.45f, x0 + side + doorBay * BAY + 2.45f, y0, z); return; }
            Solid.roof(x0 - 0.15f, x1 + 0.15f, z - 0.62f, z + DEEP + 0.4f, top + 0.12f, top + 2.32f);
            for (int k = 0; k < stacks(hall); k++) {
                float cx = x0 + stackX(seed, k, wide, false), cz = z + stackZ(seed, k, DEEP * 0.5f, false);
                Solid.block(cx - 0.45f, cz - 0.4f, cx + 0.45f, cz + 0.4f, top + 0.12f, top + 3.34f);
            }
            if (doorBay >= 0) steps(x0 + side + doorBay * BAY + 0.45f, x0 + side + doorBay * BAY + 2.45f, y0, z);
            return;
        }
        for (int s = 0; s < storeys; s++) {
            float y = y0 + s * STOREY, yt = s == storeys - 1 ? top : y + STOREY;
            plaster(s == 0 ? stone : wall);
            // the ends of the front
            front(x0, y, x0 + side, yt, z);
            front(x1 - side, y, x1, yt, z);
            for (int b = 0; b < bays; b++) {
                float bx = x0 + side + b * BAY;
                key = houseSeed * 977 + s * 31 + b;
                plaster(s == 0 ? stone : wall);
                if (s == 0 && b == doorBay && hall != null) {
                    front(bx, y, hall.cx - Hall.DOOR, yt, z);
                    front(hall.cx + Hall.DOOR, y, bx + BAY, yt, z);
                    front(hall.cx - Hall.DOOR, y + Hall.DOOR_HIGH, hall.cx + Hall.DOOR, yt, z);
                    steps(hall.cx - 1.3f, hall.cx + 1.3f, y, z);
                } else if (s == 0 && b == doorBay) door(bx, y, yt, z, shutter);
                else if (s == 0 && isShop(shops)) shop(bx, y, yt, z, seed * 31 + b, stone);
                else if (s == 0) window(bx, y, yt, z, stone, shutter, isShut(0), false, false);
                else window(bx, y, yt, z, wall, shutter, isShut(s), isRail(s, paint != 0), s == 1 && seed % 3 == 0);
            }
            // a band of moulding over every floor
            m.of(Mesh.PLASTER, mix(wall, 0xF2EBDC, s == 0 ? 0.75f : 0.5f), 0.85f, Mesh.DULL);
            float d = s == 0 ? 0.2f : 0.11f;
            m.box(x0, yt - 0.2f, z - d, x1, yt - 0.02f, z + 0.02f);
            m.shade(0.94f);
            m.box(x0, yt - 0.32f, z - d * 0.5f, x1, yt - 0.2f, z + 0.02f);
        }
        behind(x0, x1, y0, top, z + DEEP, wall, shutter);
        if (hall != null) hall.draw(this, stone, shutter);
        if (drop > 0f) foot(x0, x1, y0, z, wall);
        if (leftBare) side(x0, x1, y0, top, z, wall, shutter, -1f);
        if (rightBare) side(x0, x1, y0, top, z, wall, shutter, 1f);
        // its sides, over its neighbours; the eaves; the roof
        plaster(mix(wall, 0xBFA98C, 0.45f));
        m.quad(x0, y0, z, x0, y0, z + DEEP, x0, top, z + DEEP, x0, top, z);
        m.quad(x1, y0, z + DEEP, x1, y0, z, x1, top, z, x1, top, z + DEEP);
        m.of(Mesh.PLASTER, 0xEFE6D4, 0.85f, Mesh.DULL);
        m.box(x0 - 0.1f, top - 0.05f, z - 0.5f, x1 + 0.1f, top + 0.13f, z + DEEP + 0.3f);
        if (crown) { Loft.draw(this); return; }
        // brackets under them
        m.shade(0.85f);
        Mesh all = m;
        m = near;
        m.of(Mesh.PLASTER, 0xCBC4B4, 0.85f, Mesh.DULL);
        for (float bx = x0 + 0.3f; bx < x1 - 0.1f; bx += 0.62f) m.box(bx, top - 0.22f, z - 0.42f, bx + 0.12f, top - 0.05f, z);
        m = all;
        m.of(Mesh.TILES, seed % 2 == 0 ? 0xD8714A : 0xC96242, 0.8f, Mesh.DULL);
        float ry = top + 0.12f, ridge = ry + 2.2f, rz = z + DEEP * 0.5f;
        m.quad(x1 + 0.15f, ry, z - 0.62f, x0 - 0.15f, ry, z - 0.62f, x0 - 0.15f, ridge, rz, x1 + 0.15f, ridge, rz);
        m.quad(x0 - 0.15f, ry, z + DEEP + 0.4f, x1 + 0.15f, ry, z + DEEP + 0.4f, x1 + 0.15f, ridge, rz, x0 - 0.15f, ridge, rz);
        plaster(mix(wall, 0xBFA98C, 0.35f));
        int a = m.corner(x0, ry, z, -1f, 0f, 0f, 0f, 0f), b = m.corner(x0, ry, z + DEEP, -1f, 0f, 0f, DEEP, 0f), c = m.corner(x0, ridge - 0.1f, rz, -1f, 0f, 0f, DEEP / 2, 2f);
        m.tri(a, c, b);
        m.tri(a, b, c);
        a = m.corner(x1, ry, z, 1f, 0f, 0f, 0f, 0f);
        b = m.corner(x1, ry, z + DEEP, 1f, 0f, 0f, DEEP, 0f);
        c = m.corner(x1, ridge - 0.1f, rz, 1f, 0f, 0f, DEEP / 2, 2f);
        m.tri(a, b, c);
        m.tri(a, c, b);
        // chimneys
        for (int k = 0; k < stacks(hall); k++) {
            float cx = x0 + stackX(seed, k, wide, false), cz = z + stackZ(seed, k, DEEP * 0.5f, false);
            plaster(0xCDB79A);
            m.box(cx - 0.35f, ry, cz - 0.3f, cx + 0.35f, ridge + 0.9f, cz + 0.3f);
            m.of(Mesh.TILES, 0xB85B3C, 0.85f, Mesh.DULL);
            m.box(cx - 0.45f, ridge + 0.9f, cz - 0.4f, cx + 0.45f, ridge + 1.02f, cz + 0.4f);
        }
    }

    float lastTop;
    // how a house put down by a frame differs: its depth, how far down to the lowest ground, which sides are bare, which bay has the door, how many shops
    /** How close the bars of a rail are, the slats of a shutter. */
    private static final float BAR = 0.15f, SLAT = 0.105f;
    float deep = DEEP, drop, shops = 1f;
    /** Whether it has no roof of tiles but another house on top. */
    private boolean crown;
    boolean leftBare, rightBare;
    int doorBay = -1, paint;
    private float yaw, atX, atZ, lift;

    /** What is built next stands turned so, the row's (0, front) on a street's (x, z), its ground floor so high. */
    void frame(float yaw, float x, float y, float z) {
        this.yaw = yaw;
        lift = y - Land.WALK;
        atX = x + M4.sin(yaw) * Land.FRONT;
        atZ = z - M4.cos(yaw) * Land.FRONT;
        put();
    }

    private void put() {
        float[] at = new float[16];
        M4.place(at, atX, lift, atZ, yaw, 0f, 0f);
        main.at = near.at = far.at = at;
        if (!mute) Solid.frame(yaw, atX, lift, atZ);
    }

    void straight() {
        main.at = near.at = far.at = null;
        if (!mute) Solid.straight();
    }

    /** The ground there, as the frame has it. */
    float ground(float x, float z) {
        float c = M4.cos(yaw), s = M4.sin(yaw);
        return Ways.hill(atX + x * c - z * s, atZ + x * s + z * c) - lift;
    }

    /** The same for a flat roof so high. */
    void climb(float wall, float way, float top) { ladder(wall, way, top); }

    /** The same for one whose foot is laid from elsewhere. */
    void stands(float x0, float x1, float y0, float z, int wall) { foot(x0, x1, y0, z, wall); }

    /** What a house on a slope stands on: walls of stone down to the lowest of the ground. */
    private void foot(float x0, float x1, float y0, float z, int wall) {
        float d = 0.06f, y = y0 - drop - 0.6f, e = z + deep;
        m.of(Mesh.ROCK, mix(wall, 0xBDB2A0, 0.75f), 0.9f, Mesh.DULL);
        m.quad(x1 + d, y, z - d, x0 - d, y, z - d, x0 - d, y0, z - d, x1 + d, y0, z - d);
        m.quad(x0 - d, y, e + d, x1 + d, y, e + d, x1 + d, y0, e + d, x0 - d, y0, e + d);
        m.quad(x0 - d, y, z - d, x0 - d, y, e + d, x0 - d, y0, e + d, x0 - d, y0, z - d);
        m.quad(x1 + d, y, e + d, x1 + d, y, z - d, x1 + d, y0, z - d, x1 + d, y0, e + d);
        m.of(Mesh.GRANITE, 0xCFC5B4, 0.8f, Mesh.DULL);
        m.box(x0 - d - 0.03f, y0 - 0.12f, z - d - 0.03f, x1 + d + 0.03f, y0, z + 0.01f);
    }

    /** A side with no neighbour: windows in it too. Way 1 and -1, its two ends; 2, its front. */
    private void side(float x0, float x1, float y0, float y1, float z, int wall, int shutter, float way) {
        float c = M4.cos(yaw), s = M4.sin(yaw), keepX = atX, keepZ = atZ, keep = yaw, x = way > 0f ? x1 + (way > 1f ? 0f : 0.01f) : x0 - 0.01f, q = way > 1f ? z - 0.01f : way > 0f ? z + deep : z;
        float wx = atX + x * c - q * s, wz = atZ + x * s + q * c;
        yaw = keep - way * 1.5708f;
        atX = wx;
        atZ = wz;
        put();
        wallNo = way > 1f ? 4 : way > 0f ? 2 : 3;
        behind(0f, way > 1f ? x1 - x0 : deep, y0, y1, 0f, wall, shutter);
        wallNo = 1;
        yaw = keep;
        atX = keepX;
        atZ = keepZ;
        put();
    }

    /** A house of the yards: windows flush in all its walls, a roof, a chimney. */
    void plainHouse(float wide, int storeys, int wall, int shutter, int seed) {
        float z = Land.FRONT, y0 = Land.WALK, top = y0 + storeys * STOREY + 0.2f, e = z + deep, cx = stackX(seed, 0, wide, true), cz = z + stackZ(seed, 0, deep * 0.5f, true);
        if (laying) {
            Solid.block(0f, z, wide, e, y0 - 1f - drop, top + 0.1f);
            Solid.roof(-0.3f, wide + 0.3f, z - 0.5f, e + 0.5f, top + 0.12f, top + 2.12f);
            Solid.block(cx - 0.4f, cz - 0.35f, cx + 0.4f, cz + 0.35f, top + 0.12f, top + 2.94f);
            return;
        }
        side(0f, wide, y0, top, z, wall, shutter, 2f);
        side(0f, wide, y0, top, z, wall, shutter, 1f);
        side(0f, wide, y0, top, z, wall, shutter, -1f);
        behind(0f, wide, y0, top, e, wall, shutter);
        foot(0f, wide, y0, z, wall);
        m.of(Mesh.PLASTER, 0xE2D8C6, 0.85f, Mesh.DULL);
        m.box(-0.2f, top - 0.06f, z - 0.35f, wide + 0.2f, top + 0.13f, e + 0.35f);
        m.of(Mesh.TILES, seed % 2 == 0 ? 0xD8714A : 0xC96242, 0.8f, Mesh.DULL);
        float ry = top + 0.12f, ridge = ry + 2f, rz = z + deep * 0.5f, a = -0.3f, b = wide + 0.3f;
        m.quad(b, ry, z - 0.5f, a, ry, z - 0.5f, a, ridge, rz, b, ridge, rz);
        m.quad(a, ry, e + 0.5f, b, ry, e + 0.5f, b, ridge, rz, a, ridge, rz);
        m.shade(0.7f);
        m.quad(a, ry, z - 0.5f, b, ry, z - 0.5f, b, ridge, rz, a, ridge, rz);
        plaster(mix(wall, 0xBFA98C, 0.4f));
        for (int k = 0; k < 2; k++) {
            float x = k == 0 ? 0f : wide, n = k == 0 ? -1f : 1f;
            int p = m.corner(x, ry, z, n, 0f, 0f, 0f, 0f), q = m.corner(x, ry, e, n, 0f, 0f, deep, 0f), t = m.corner(x, ridge - 0.1f, rz, n, 0f, 0f, deep / 2, 2f);
            m.tri(p, q, t);
            m.tri(p, t, q);
        }
        plaster(0xCDB79A);
        m.box(cx - 0.35f, ry, cz - 0.3f, cx + 0.35f, ridge + 0.8f, cz + 0.3f);
    }

    static final int TURQUOISE = 0x27A9A0;

    /** The vets': a white house, a turquoise stripe round it, a paw over the door. */
    void vets(float wide) {
        float z = Land.FRONT, y0 = Land.WALK, mid = wide * 0.5f;
        shops = 0f;
        doorBay = 2;
        leftBare = rightBare = true;
        paint = TURQUOISE;
        house(0f, wide, 2, 0xF7F4EC, 3);
        paint = 0;
        float top = lastTop, bx = mid + 4.2f, bz = z - 1.3f, g = ground(bx, bz);
        if (laying) {
            Solid.block(bx - 0.9f, bz - 0.25f, bx + 0.9f, bz + 0.35f, g - 0.3f, g + 0.55f);
            return;
        }
        // the stripe: round the foot of the walls, but not over the door; and a thin one under the eaves
        m.of(Mesh.PLASTER, TURQUOISE, 0.8f, Mesh.DULL);
        m.box(-0.05f, y0, z - 0.05f, mid - 0.9f, y0 + 0.62f, z + 0.01f);
        m.box(mid + 0.9f, y0, z - 0.05f, wide + 0.05f, y0 + 0.62f, z + 0.01f);
        m.box(-0.06f, y0, z - 0.05f, -0.005f, y0 + 0.62f, z + deep + 0.06f);
        m.box(wide + 0.005f, y0, z - 0.05f, wide + 0.06f, y0 + 0.62f, z + deep + 0.06f);
        m.box(-0.06f, y0 + 3.0f, z - 0.24f, wide + 0.06f, y0 + 3.2f, z + 0.01f);
        m.box(-0.05f, top - 0.42f, z - 0.13f, wide + 0.05f, top - 0.2f, z + 0.01f);
        // the paw: on a disc over the door, and on one that stands out from the corner, to be seen along the street
        disc(mid, y0 + 3.32f, z - 0.27f, 0.62f, false);
        float ax = 0.35f, az = z - 1.05f;
        disc(ax, y0 + 4.0f, az, 0.62f, true);
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.box(ax - 0.03f, y0 + 4.66f, az - 0.7f, ax + 0.03f, y0 + 4.72f, z + 0.02f);
        m.box(ax - 0.02f, y0 + 4.55f, az - 0.02f, ax + 0.02f, y0 + 4.68f, az + 0.02f);
        // a lantern on either side of the door
        for (int s = -1; s <= 1; s += 2) {
            float x = mid + s * 1.25f;
            m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
            m.box(x - 0.02f, y0 + 2.5f, z - 0.22f, x + 0.02f, y0 + 2.54f, z);
            m.lathe(x, z - 0.2f, new float[]{0.13f, y0 + 2.46f, 0.03f, y0 + 2.56f, 0f, y0 + 2.57f}, 10);
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(x, z - 0.2f, new float[]{0.0f, y0 + 2.18f, 0.06f, y0 + 2.2f, 0.09f, y0 + 2.46f}, 10);
        }
        // boxes of flowers under the windows of the ground floor, a bench, a bowl of water by the steps
        for (int b = 0; b < 5; b++) if (b != 2) {
            float x = 0.4f + b * BAY + BAY * 0.5f;
            m.of(Mesh.WOOD, 0xF0EADC, 0.7f, Mesh.DULL);
            m.box(x - 0.6f, y0 + 0.42f, z - 0.34f, x + 0.6f, y0 + 0.64f, z - 0.06f);
            for (int k = 0; k < 4; k++) bush(x - 0.45f + 0.3f * k, y0 + 0.76f, z - 0.2f, 0.17f, 46, k % 2 == 0 ? 0xD24B5A : 0x5F8A3A);
        }
        m.of(Mesh.WOOD, TURQUOISE, 0.65f, Mesh.DULL);
        for (int k = 0; k < 4; k++) m.box(bx - 0.9f, g + 0.42f, bz - 0.24f + k * 0.125f, bx + 0.9f, g + 0.46f, bz - 0.14f + k * 0.125f);
        for (int k = 0; k < 3; k++) m.box(bx - 0.9f, g + 0.58f + k * 0.13f, bz + 0.27f + k * 0.03f, bx + 0.9f, g + 0.68f + k * 0.13f, bz + 0.3f + k * 0.03f);
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) {
            m.box(bx + s * 0.7f - 0.025f, g - 0.3f, bz - 0.22f, bx + s * 0.7f + 0.025f, g + 0.42f, bz - 0.17f);
            m.box(bx + s * 0.7f - 0.025f, g - 0.3f, bz + 0.27f, bx + s * 0.7f + 0.025f, g + 0.95f, bz + 0.32f);
        }
        float ox = mid + 1.75f, oz = z - 0.75f, h = ground(ox, oz);
        m.of(Mesh.PLASTER, 0xC9D3D6, 0.35f, Mesh.PAINT);
        m.lathe(ox, oz, new float[]{0.0f, h - 0.02f, 0.21f, h, 0.18f, h + 0.09f, 0.155f, h + 0.085f, 0.14f, h + 0.05f, 0.0f, h + 0.05f}, 20);
        m.of(Mesh.PLASTER, 0x6FA9B8, 0.08f, Mesh.PAINT);
        m.lathe(ox, oz, new float[]{0.15f, h + 0.068f, 0.0f, h + 0.0685f}, 20);
    }

    /** A turquoise disc with a white paw on it, its middle there; facing the street, or, across, both ways along it. */
    private void disc(float x, float y, float z, float r, boolean across) {
        int n = 40;
        for (int side = 0; side < (across ? 2 : 1); side++) {
            float way = side == 0 ? 1f : -1f;
            for (int layer = 0; layer < 7; layer++) {
                // the disc, its rim; then the pad and four toes
                float cx = 0f, cy = 0f, rx = r, ry = r, out = 0.05f;
                if (layer == 0) m.of(Mesh.PLASTER, 0xE9FFFB, 0.4f, Mesh.LAMP);
                else if (layer == 1) { m.of(Mesh.PLASTER, 0x1E9188, 0.4f, Mesh.PAINT); rx = ry = r * 0.91f; out = 0.056f; }
                else {
                    m.of(Mesh.PLASTER, 0xFFFFFF, 0.6f, Mesh.PAINT);
                    out = 0.075f;
                    if (layer == 2) { cy = -0.24f * r; rx = 0.36f * r; ry = 0.30f * r; }
                    else {
                        float a = (layer - 4.5f) * 0.56f;
                        cx = 0.55f * r * M4.sin(a);
                        cy = -0.12f * r + 0.55f * r * M4.cos(a);
                        rx = 0.125f * r;
                        ry = 0.175f * r;
                    }
                }
                int c = flat(x, y, z, cx, cy, out, across, way), last = -1;
                for (int i = 0; i <= n; i++) {
                    float a = (float) (2 * Math.PI * i / n), k = layer == 2 ? 1f - 0.22f * Math.max(0f, M4.cos(a * 3f + 1.5708f)) * (M4.sin(a) < 0f ? 1f : 0.4f) : 1f;
                    int e = flat(x, y, z, cx + rx * k * M4.cos(a), cy + ry * k * M4.sin(a), out, across, way);
                    if (i > 0) { m.tri(c, last, e); m.tri(c, e, last); }
                    last = e;
                }
            }
        }
        // its thickness
        m.of(Mesh.PLASTER, 0xDCD6C8, 0.5f, Mesh.PAINT);
        for (int i = 0; i < n; i++) {
            float a = (float) (2 * Math.PI * i / n), b = (float) (2 * Math.PI * (i + 1) / n), u = r * M4.cos(a), v = r * M4.sin(a), p = r * M4.cos(b), q = r * M4.sin(b), d = 0.05f, e = across ? -0.05f : -0.3f;
            if (across) m.quad(x + e, y + v, z + u, x + d, y + v, z + u, x + d, y + q, z + p, x + e, y + q, z + p);
            else m.quad(x + p, y + q, z - d, x + p, y + q, z - e, x + u, y + v, z - e, x + u, y + v, z - d);
        }
    }

    private int flat(float x, float y, float z, float u, float v, float out, boolean across, float way) {
        return across ? m.corner(x + way * out, y + v, z + u * way, way, 0f, 0f, u, v) : m.corner(x - u, y + v, z - out, 0f, 0f, -1f, u, v);
    }

    /** A door in the front: two leaves under a light, and as many steps down to the street as there must be. */
    void door(float bx, float y, float yt, float z, int color) {
        float x0 = bx + 0.75f, x1 = bx + 2.15f, y1 = y + 2.75f, l = y + 2.15f, deep = 0.3f, mid = (x0 + x1) * 0.5f;
        front(bx, y, x0, yt, z);
        front(x1, y, bx + BAY, yt, z);
        front(x0, y1, x1, yt, z);
        hole(x0, y, x1, y1, z, deep);
        m.of(Mesh.GRANITE, 0xE2D8C6, 0.8f, Mesh.DULL);
        m.box(x0 - 0.18f, y, z - 0.07f, x0, y1 + 0.18f, z + 0.02f);
        m.box(x1, y, z - 0.07f, x1 + 0.18f, y1 + 0.18f, z + 0.02f);
        m.box(x0 - 0.18f, y1, z - 0.09f, x1 + 0.18f, y1 + 0.2f, z + 0.02f);
        glass(x0, l, x1, y1, z + deep);
        m.of(Mesh.WOOD, mix(color, 0x3A2A1E, 0.35f), 0.55f, Mesh.DULL);
        float a = z + deep - 0.06f, b = z + deep + 0.02f;
        m.box(x0, l - 0.05f, a - 0.02f, x1, l + 0.05f, b);
        if (paint != 0) {
            // the vets': the leaves are hung apart, to be opened (see leaf); behind them a passage, light at its end
            m.of(Mesh.PLASTER, 0xF6E4C4, 0.8f, Mesh.CLOTH);
            hole(x0, y, x1, l - 0.05f, z + deep, 3.2f);
            m.of(Mesh.PLASTER, 0xFFDFAE, 0.3f, Mesh.LAMP);
            front(x0, y, x1, l - 0.05f, z + deep + 3.2f);
            steps(x0 - 0.3f, x1 + 0.3f, y, z);
            return;
        }
        for (int k = 0; k < 2; k++) {
            float p = k == 0 ? x0 : mid + 0.008f, q = k == 0 ? mid - 0.008f : x1;
            m.box(p, y, a, q, l, b);
            m.shade(1.12f);
            m.box(p + 0.1f, y + 0.16f, a - 0.025f, q - 0.1f, y + 0.92f, a);
            m.box(p + 0.1f, y + 1.06f, a - 0.025f, q - 0.1f, l - 0.14f, a);
            m.shade(1f / 1.12f);
        }
        m.of(Mesh.PLASTER, 0xB08A48, 0.35f, Mesh.METAL);
        m.box(mid + 0.05f, y + 0.94f, a - 0.09f, mid + 0.08f, y + 1.16f, a - 0.02f);
        steps(x0 - 0.3f, x1 + 0.3f, y, z);
    }

    /** A leaf of the vets' door, about its hinge at 0, the door's width to the way it is given: its face looks along -z. */
    static Mesh leaf(float way) {
        Mesh m = new Mesh();
        m.of(Mesh.WOOD, mix(TURQUOISE, 0x3A2A1E, 0.25f), 0.55f, Mesh.DULL);
        float p = Math.min(0f, way * 0.692f), q = Math.max(0f, way * 0.692f), l = 2.095f;
        m.box(p, 0f, -0.06f, q, l, 0f);
        m.shade(1.12f);
        m.box(p + 0.1f, 0.16f, -0.085f, q - 0.1f, 0.92f, 0.012f);
        m.box(p + 0.1f, 1.06f, -0.085f, q - 0.1f, l - 0.14f, 0.012f);
        m.of(Mesh.PLASTER, 0xB08A48, 0.35f, Mesh.METAL);
        float h = way * 0.63f;
        m.box(h - 0.015f, 0.94f, -0.12f, h + 0.015f, 1.16f, -0.03f);
        return m.trim();
    }

    /** Steps from a sill down to the ground before it. */
    void steps(float x0, float x1, float y, float z) {
        float low = Math.min(ground(x0, z - 0.6f), ground(x1, z - 0.6f));
        int n = Math.min(9, (int) Math.ceil((y - low - 0.03f) / 0.17f));
        if (n < 1) return;
        float rise = (y - low) / n, tread = 0.3f;
        m.of(Mesh.GRANITE, 0xCDC3B2, 0.8f, Mesh.DULL);
        for (int k = 0; k < n; k++) {
            float h = y - rise * k, a = z - 0.12f - tread * (k + 1), w = k == 0 ? 0f : 0f;
            if (laying) Solid.block(x0 - w, a, x1 + w, a + tread, low - 0.5f, h);
            else m.box(x0 - w, low - 0.5f, a, x1 + w, h, a + tread + (k == 0 ? 0.1f : 0f));
        }
    }

    /** A house from behind: windows flush in a plain wall, some of them shuttered. */
    void behind(float x0, float x1, float y0, float y1, float z, int wall, int shutter) {
        plaster(mix(wall, 0xBFA98C, 0.45f));
        boolean way = hall != null && hall.through && wallNo == 1;
        if (way) {
            float a = hall.cx - Hall.DOOR, b = hall.cx + Hall.DOOR, h = y0 + Hall.DOOR_HIGH;
            m.quad(x0, y0, z, a, y0, z, a, y1, z, x0, y1, z);
            m.quad(b, y0, z, x1, y0, z, x1, y1, z, b, y1, z);
            m.quad(a, h, z, b, h, z, b, y1, z, a, y1, z);
        } else m.quad(x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z);
        int n = (int) ((x1 - x0 - 1f) / 3.4f);
        float gap = (x1 - x0) / n;
        int s = 0;
        for (float y = y0; y < y1 - 2.6f; y += STOREY, s++) for (int b = 0; b < n; b++) {
            key = houseSeed * 977 + wallNo * 131 + s * 17 + b;
            if (chance(7) < 0.2f) continue;
            if (way && s == 0 && Math.abs(x0 + gap * (b + 0.5f) - hall.cx) < 2.1f) continue;
            float cx = x0 + gap * (b + 0.5f), a = cx - 0.5f, e = cx + 0.5f, l = y + 0.95f, h = y + 2.6f;
            boolean door = drop == 0f && y == y0 && chance(8) < 0.33f;
            if (door) l = y + 0.02f;
            m.of(Mesh.PLASTER, mix(wall, 0xF6F0E2, 0.6f), 0.85f, Mesh.DULL);
            m.box(a - 0.12f, l - 0.1f, z - 0.02f, a, h + 0.12f, z + 0.07f);
            m.box(e, l - 0.1f, z - 0.02f, e + 0.12f, h + 0.12f, z + 0.07f);
            m.box(a - 0.12f, h, z - 0.02f, e + 0.12f, h + 0.14f, z + 0.09f);
            if (!door) m.box(a - 0.18f, l - 0.1f, z - 0.02f, e + 0.18f, l, z + 0.14f);
            if (door || chance(9) < 0.25f) m.of(Mesh.WOOD, door ? mix(shutter, 0x4A3526, 0.6f) : shutter, 0.65f, Mesh.DULL);
            else m.of(Mesh.PLASTER, pane(), 0.06f, Mesh.GLASS);
            m.quad(a, l, z + 0.03f, e, l, z + 0.03f, e, h, z + 0.03f, a, h, z + 0.03f);
            m.of(Mesh.WOOD, 0xEDE6D6, 0.6f, Mesh.DULL);
            if (!door) m.box(cx - 0.03f, l, z + 0.02f, cx + 0.03f, h, z + 0.055f);
        }
    }

    /** An iron ladder up a house's side, to the roof. */
    void ladder(float wall, float way, float top) {
        // the way from it to its wall; its plane a hand's breadth off
        float x = wall - way * 0.26f, z = Land.FRONT + 2.6f, y0 = Land.WALK, y1 = top + 0.12f + 2.2f * (2.6f + 0.62f) / (deep * 0.5f + 0.62f), y2 = drop > 0f ? ground(x, z) : y0;
        if (laying) {
            Solid.ladder(x, z, y2, y1, way);
            return;
        }
        m.of(Mesh.PLASTER, 0x2B3A38, 0.45f, Mesh.METAL);
        float w = 0.27f;
        for (int s = -1; s <= 1; s += 2) {
            m.box(x - 0.025f, y2 + 0.25f, z + s * w - 0.025f, x + 0.025f, y1 + 0.95f, z + s * w + 0.025f);
            for (float y = y2 + 1.2f; y < top; y += 2.6f) m.box(Math.min(x, wall), y, z + s * w - 0.02f, Math.max(x, wall), y + 0.04f, z + s * w + 0.02f);
            // its rails bent over onto the roof
            m.box(Math.min(x, x + way * 0.85f), y1 + 0.90f, z + s * w - 0.025f, Math.max(x, x + way * 0.85f), y1 + 0.95f, z + s * w + 0.025f);
            m.box(x + way * 0.8f - 0.025f, y1 - 0.1f, z + s * w - 0.025f, x + way * 0.8f + 0.025f, y1 + 0.95f, z + s * w + 0.025f);
        }
        for (float y = y2 + 0.5f; y < y1; y += 0.32f) m.box(x - 0.016f, y, z - w, x + 0.016f, y + 0.032f, z + w);
        // a lamp over its foot, so it is found in the dark
        m.box(wall - way * 0.3f, y2 + 3.62f, z + 0.72f, wall, y2 + 3.66f, z + 0.78f);
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.lathe(wall - way * 0.3f, z + 0.75f, new float[]{0.17f, y2 + 3.52f, 0.05f, y2 + 3.68f, 0.0f, y2 + 3.69f}, 12);
        m.of(Mesh.PLASTER, 0xFFDDA8, 0.3f, Mesh.LAMP);
        m.lathe(wall - way * 0.3f, z + 0.75f, new float[]{0.0f, y2 + 3.36f, 0.07f, y2 + 3.4f, 0.08f, y2 + 3.52f}, 10);
    }

    /** Where the place ends: a wall across the street at either end; behind, only houses. */
    private void ends() {
        float n = Land.YARD, f = n + 7.2f, w = Land.EAST - 1f, e = Land.STREET_END - 0.2f, up = 90f;
        // to the east the road goes on, round the cape; the hills behind it begin at a wall
        for (float x = -290f; x < w + 4f; x += 8f) wallAlong(x, Math.min(x + 8f, w + 4f), 46.4f);
        wallAcross(e, Land.PARAPET, n);
        // past where the streets are done no one goes: what stands there is only to be looked at
        // (up the hill, see Ways.open)
        Solid.veil(w, f, Ways.EAST, f + 2f, Land.WALK - 2f, up);
        Solid.veil(Ways.WEST, f, e + 90f, f + 2f, Land.WALK - 2f, up);
        Solid.veil(e + 0.3f, Land.PARAPET, e + 90f, f + 1f, Land.WALK - 2f, up);
    }

    private void wallAlong(float x0, float x1, float z) {
        m.of(Mesh.ROCK, 0xD9C6A2, 0.9f, Mesh.DULL);
        Quarter.wall(m, x0, z, x1, z, Land.STREET - 1f, Land.WALK + 1.25f, Land.STREET - 1f, Land.WALK + 1.25f, 0.44f, true);
    }

    private void wallAcross(float x, float z0, float z1) {
        m.of(Mesh.ROCK, 0xD9C6A2, 0.9f, Mesh.DULL);
        for (float z = z0; z < z1; z += 7f) m.box(x, Land.STREET - 1.6f, z, x + 0.5f, Land.WALK + 1.25f, Math.min(z + 7f, z1));
        m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
        for (float z = z0; z < z1; z += 7f) m.box(x - 0.08f, Land.WALK + 1.25f, z, x + 0.58f, Land.WALK + 1.38f, Math.min(z + 7f, z1));
        Solid.block(x < 0f ? x - 0.8f : x, z0, x < 0f ? x + 0.5f : x + 1.3f, z1, Land.WALK - 2f, Land.WALK + 1.38f);
    }

    void plaster(int c) {
        m.of(Mesh.PLASTER, c, 0.9f, Mesh.DULL);
        m.open = 1f;
    }

    /** A flat of the front, facing the sea. */
    void front(float x0, float y0, float x1, float y1, float z) {
        if (x1 - x0 < 1e-3f || y1 - y0 < 1e-3f) return;
        m.quad(x1, y0, z, x0, y0, z, x0, y1, z, x1, y1, z);
    }

    /** A hole through the front, so deep, with what fills it at its back. */
    void hole(float x0, float y0, float x1, float y1, float z, float deep) {
        m.open = 0.62f;
        m.quad(x0, y0, z + deep, x0, y0, z, x0, y1, z, x0, y1, z + deep);
        m.quad(x1, y0, z, x1, y0, z + deep, x1, y1, z + deep, x1, y1, z);
        m.open = 0.5f;
        m.quad(x0, y1, z + deep, x0, y1, z, x1, y1, z, x1, y1, z + deep);
        m.open = 0.9f;
        m.quad(x0, y0, z, x0, y0, z + deep, x1, y0, z + deep, x1, y0, z);
        m.open = 1f;
    }

    void glass(float x0, float y0, float x1, float y1, float z) {
        // each pane a number of its own in its colour: how lit, what is behind
        m.of(Mesh.PLASTER, pane(), 0.06f, Mesh.GLASS);
        m.open = 0.8f;
        front(x0, y0, x1, y1, z);
        m.open = 1f;
    }

    void window(float bx, float y, float yt, float z, int wall, int shutter, boolean shut, boolean rail, boolean arched) {
        float x0 = bx + 0.95f, x1 = bx + 1.95f, y0 = y + (rail ? 0.12f : 0.72f), y1 = y + 2.7f, deep = 0.24f;
        front(bx, y, x0, yt, z);
        front(x1, y, bx + BAY, yt, z);
        front(x0, y, x1, y0, z);
        front(x0, y1, x1, yt, z);
        hole(x0, y0, x1, y1, z, deep);
        // a pale surround, a little proud of the wall
        m.of(Mesh.PLASTER, mix(wall, 0xF6F0E2, 0.72f), 0.85f, Mesh.DULL);
        m.box(x0 - 0.13f, y1, z - 0.06f, x1 + 0.13f, y1 + 0.16f, z + 0.02f);
        m.box(x0 - 0.13f, y0, z - 0.045f, x0, y1, z + 0.02f);
        m.box(x1, y0, z - 0.045f, x1 + 0.13f, y1, z + 0.02f);
        if (arched) m.box(x0 - 0.22f, y1 + 0.16f, z - 0.16f, x1 + 0.22f, y1 + 0.26f, z + 0.02f);
        if (!rail) m.box(x0 - 0.2f, y0 - 0.1f, z - 0.15f, x1 + 0.2f, y0, z + 0.02f);
        if (shut) {
            leaf(x0, y0, x0 + 0.5f, y1, z + 0.1f, shutter);
            leaf(x0 + 0.5f, y0, x1, y1, z + 0.1f, shutter);
        } else {
            glass(x0, y0, x1, y1, z + deep);
            Mesh all = m;
            m = far;
            m.spot(x0, z);
            m.of(Mesh.WOOD, 0xF0EADC, 0.6f, Mesh.DULL);
            m.open = 0.75f;
            front((x0 + x1) / 2 - 0.05f, y0, (x0 + x1) / 2 + 0.05f, y1, z + deep - 0.03f);
            front(x0, y0 + (y1 - y0) * 0.68f, x1, y0 + (y1 - y0) * 0.68f + 0.08f, z + deep - 0.03f);
            m.open = 1f;
            m.nowhere();
            m = near;
            m.spot(x0, z);
            m.of(Mesh.WOOD, 0xF0EADC, 0.6f, Mesh.DULL);
            m.open = 0.75f;
            float f = z + deep - 0.05f, g = z + deep;
            m.box(x0, y0, f, x0 + 0.06f, y1, g);
            m.box(x1 - 0.06f, y0, f, x1, y1, g);
            m.box((x0 + x1) / 2 - 0.035f, y0, f, (x0 + x1) / 2 + 0.035f, y1, g);
            m.box(x0, y1 - 0.06f, f, x1, y1, g);
            m.box(x0, y0, f, x1, y0 + 0.07f, g);
            m.box(x0, y0 + (y1 - y0) * 0.68f, f, x1, y0 + (y1 - y0) * 0.68f + 0.045f, g);
            m.open = 1f;
            m.nowhere();
            m = all;
            leaf(x0 - 0.62f, y0, x0 - 0.12f, y1, z - 0.06f, shutter);
            leaf(x1 + 0.12f, y0, x1 + 0.62f, y1, z - 0.06f, shutter);
        }
        if (rail) {
            // a balcony: its slab on two brackets, a rail of iron round it, some pots
            m.of(Mesh.PLASTER, 0xDDD2C0, 0.85f, Mesh.DULL);
            float d = 0.75f, a = x0 - 0.5f, b = x1 + 0.5f;
            m.box(a, y - 0.02f, z - d, b, y + 0.1f, z);
            m.shade(0.8f);
            m.box(a + 0.15f, y - 0.3f, z - 0.45f, a + 0.3f, y - 0.02f, z);
            m.box(b - 0.3f, y - 0.3f, z - 0.45f, b - 0.15f, y - 0.02f, z);
            m.of(Mesh.PLASTER, 0x26282B, 0.45f, Mesh.METAL);
            float r0 = y + 0.1f, r1 = y + 1.05f;
            m.box(a, r1 - 0.045f, z - d, b, r1, z - d + 0.045f);
            m.box(a, r0 + 0.08f, z - d + 0.01f, b, r0 + 0.11f, z - d + 0.035f);
            m.box(a, r1 - 0.045f, z - d, a + 0.045f, r1, z);
            m.box(b - 0.045f, r1 - 0.045f, z - d, b, r1, z);
            Mesh all = m;
            m = far;
            m.spot(x0, z);
            m.of(Mesh.PLASTER, 0x26282B, 0.45f, Mesh.METAL);
            for (float q = a + 0.02f; q < b; q += 0.26f) front(q, r0, q + 0.04f, r1, z - d + 0.02f);
            m.nowhere();
            m = near;
            m.spot(x0, z);
            m.of(Mesh.PLASTER, 0x26282B, 0.45f, Mesh.METAL);
            for (float q = a + 0.02f; q < b; q += BAR) m.box(q, r0, z - d + 0.012f, q + 0.02f, r1, z - d + 0.032f);
            for (float q = z - d + BAR; q < z; q += BAR) {
                m.box(a + 0.012f, r0, q, a + 0.032f, r1, q + 0.02f);
                m.box(b - 0.032f, r0, q, b - 0.012f, r1, q + 0.02f);
            }
            if (rnd.nextInt(3) > 0) {
                for (int k = 0; k < 3; k++) {
                    float px = a + 0.25f + rnd.nextFloat() * (b - a - 0.5f), pz = z - d + 0.2f;
                    m.of(Mesh.PLASTER, 0xB5603C, 0.8f, Mesh.DULL);
                    m.lathe(px, pz, new float[]{0.08f, r0, 0.12f, r0 + 0.22f, 0.13f, r0 + 0.26f, 0.09f, r0 + 0.25f}, 8);
                    bush(px, r0 + 0.4f, pz, 0.24f, 60, rnd.nextInt(2) == 0 ? 0xD24B5A : 0x5F8A3A);
                }
            }
            m.nowhere();
            m = all;
        }
        // washing, a rail, or nothing: the plaster under the sill a little stained already
        plaster(wall);
    }

    /** A leaf of slatted shutter. */
    void leaf(float x0, float y0, float x1, float y1, float z, int c) {
        float t = 0.045f;
        Mesh all = m;
        m = far;
        m.spot(x0, z);
        m.of(Mesh.WOOD, c, 0.65f, Mesh.DULL).shade(0.9f);
        front(x0, y0, x1, y1, z - t);
        m.nowhere();
        m = near;
        m.spot(x0, z);
        m.of(Mesh.WOOD, c, 0.65f, Mesh.DULL);
        m.box(x0, y0, z - t, x0 + 0.06f, y1, z);
        m.box(x1 - 0.06f, y0, z - t, x1, y1, z);
        m.box(x0 + 0.06f, y0, z - t, x1 - 0.06f, y0 + 0.08f, z);
        m.box(x0 + 0.06f, y1 - 0.08f, z - t, x1 - 0.06f, y1, z);
        float my = (y0 + y1) / 2;
        m.box(x0 + 0.06f, my - 0.04f, z - t, x1 - 0.06f, my + 0.04f, z);
        m.shade(0.9f);
        for (float y = y0 + 0.08f; y < y1 - 0.1f; y += SLAT)
            m.quad(x1 - 0.06f, y, z - t * 0.9f, x0 + 0.06f, y, z - t * 0.9f, x0 + 0.06f, y + SLAT - 0.005f, z - t * 0.1f, x1 - 0.06f, y + SLAT - 0.005f, z - t * 0.1f);
        m.nowhere();
        m = all;
    }

    private void shop(float bx, float y, float yt, float z, int seed, int stone) {
        float x0 = bx + 0.3f, x1 = bx + 2.6f, y0 = y + 0.05f, y1 = y + 2.72f, deep = 0.35f;
        front(bx, y, x0, yt, z);
        front(x1, y, bx + BAY, yt, z);
        front(x0, y, x1, y0, z);
        front(x0, y1, x1, yt, z);
        hole(x0, y0, x1, y1, z, deep);
        int[] frames = {0x2F4A44, 0x6B2D24, 0x3A3430, 0x35506A};
        int f = frames[Math.abs(seed) % frames.length];
        if (!hung && atX + bx > 24f) {
            // a glazier's: one tall mirror fills the window, in a gilded frame
            hung = true;
            float g = MIRROR_Z;
            m.of(Mesh.PLASTER, 0xFFFFFF, 0.06f, 9);
            front(x0, y0, x1, y1, g);
            m.of(Mesh.GRANITE, 0x96692C, 0.42f, Mesh.PAINT);
            float t = 0.11f, a = g - 0.16f, b = g + 0.02f;
            m.box(x0 - 0.03f, y0 - 0.03f, a, x1 + 0.03f, y0 + t, b);
            m.box(x0 - 0.03f, y1 - t, a, x1 + 0.03f, y1 + 0.05f, b);
            m.box(x0 - 0.03f, y0, a, x0 + t, y1, b);
            m.box(x1 - t, y0, a, x1 + 0.03f, y1, b);
            float u = t + 0.03f, a2 = g - 0.09f;
            m.of(Mesh.GRANITE, 0x6E4A20, 0.5f, Mesh.PAINT);
            m.box(x0 + t, y0 + t, a2, x1 - t, y0 + u, b);
            m.box(x0 + t, y1 - u, a2, x1 - t, y1 - t, b);
            m.box(x0 + t, y0 + t, a2, x0 + u, y1 - t, b);
            m.box(x1 - u, y0 + t, a2, x1 - t, y1 - t, b);
            return;
        }
        glass(x0, y0, x1, y1, z + deep);
        m.of(Mesh.WOOD, f, 0.5f, Mesh.DULL);
        float a = z + deep - 0.08f, b = z + deep;
        m.box(x0, y0, a, x1, y0 + 0.55f, b);
        m.box(x0, y1 - 0.35f, a, x1, y1, b);
        for (int k = 0; k < 4; k++) {
            float q = x0 + (x1 - x0 - 0.08f) * k / 3f;
            m.box(q, y0, a, q + 0.08f, y1, b);
        }
        if (seed % 3 != 0) {
            // an awning, striped, let down over it
            boolean red = seed % 2 == 0;
            float w0 = bx + 0.12f, w1 = bx + BAY - 0.12f, at = y1 + 0.12f, d = 1.45f, drop = 0.62f;
            int n = 9;
            for (int k = 0; k < n; k++) {
                float q0 = w0 + (w1 - w0) * k / n, q1 = w0 + (w1 - w0) * (k + 1) / n;
                m.of(Mesh.PLASTER, k % 2 == 0 ? (red ? 0xC8402E : 0x2F6F78) : 0xF3EAD8, 0.95f, Mesh.CLOTH);
                m.quad(q1, at - drop, z - d, q0, at - drop, z - d, q0, at, z - 0.02f, q1, at, z - 0.02f);
                m.quad(q1, at - drop - 0.24f, z - d, q0, at - drop - 0.24f, z - d, q0, at - drop, z - d, q1, at - drop, z - d);
                m.open = 0.55f;
                m.quad(q0, at - drop - 0.01f, z - d, q1, at - drop - 0.01f, z - d, q1, at - 0.01f, z - 0.02f, q0, at - 0.01f, z - 0.02f);
                m.open = 1f;
            }
        }
    }

    // ---- the street ----

    void flat(float x0, float z0, float x1, float z1, float y, float cell) {
        for (float x = x0; x < x1 - 0.01f; x += cell) {
            float b = Math.min(x + cell, x1);
            m.quad(x, y, z1, b, y, z1, b, y, z0, x, y, z0);
        }
    }

    private void street() {
        float w = Land.CAPE, e = Land.STREET_END, R = Land.ROAD;
        m.of(Mesh.ASPHALT, 0xB8ADA6, 0.88f, Mesh.DULL);
        // how far aside of its middle goes with the colour: the wheels' ways are worn by it
        for (float x = w; x < e - 0.01f; x += 32f) for (int k = 0; k < 2; k++) {
            float b = Math.min(x + 32f, e), z0 = k == 0 ? -R : 0f, z1 = k == 0 ? 0f : 4f;
            int[] c = new int[4];
            for (int i = 0; i < 4; i++) {
                float px = i == 0 || i == 3 ? x : b, pz = i < 2 ? z1 : z0;
                m.blue(Math.abs(pz) / 8f);
                c[i] = m.corner(px, Land.STREET, pz, 0f, 1f, 0f, px, pz);
            }
            m.tri(c[0], c[1], c[2]);
            m.tri(c[0], c[2], c[3]);
        }
        m.of(Mesh.GRANITE, 0xB9B4AA, 0.75f, Mesh.DULL);
        m.box(w, Land.STREET - 0.2f, -R - 0.14f, e, Land.WALK + 0.012f, -R + 0.16f);
        // worn paint: dashes down the middle, a line at each edge
        m.of(Mesh.ASPHALT, 0xF2ECDC, 0.7f, Mesh.DULL);
        float y = Land.STREET + 0.008f;
        for (float x = w; x < e; x += 6f) m.quad(x, y, 0.07f, x + 2.6f, y, 0.07f, x + 2.6f, y, -0.07f, x, y, -0.07f);
        flat(w, R - 0.55f, -12f, R - 0.43f, y, 40f);
        flat(10f, R - 0.55f, e, R - 0.43f, y, 40f);
        flat(w, -R + 0.43f, e, -R + 0.55f, y, 40f);
        // a crossing, by the avenue's foot
        for (float z = -R + 0.8f; z < R - 0.9f; z += 1.02f) m.quad(-15f, y, z + 0.5f, -11f, y, z + 0.5f, -11f, y, z, -15f, y, z);
        for (float x = LAMPS; x < Land.STREET_END; x += 24f) lamp(x, LAMP_IN, 1f);
        // and along the sea, between them
        for (float x = LAMPS + 12f; x < Land.STREET_END; x += 24f) if (Math.abs(x) > 5f) lamp(x, LAMP_OUT, 1f);
    }

    /** The street's lamps: the first one along it, twenty-four meters apart; the row by the houses, the row by the sea (the light's shader knows them too). */
    static final float LAMPS = Land.TOWN_EAST + 12f, LAMP_IN = Land.ROAD + 0.7f, LAMP_OUT = Land.PARAPET + 1.3f;

    private void lamp(float x, float z, float way) { lampAt(x, Land.WALK, z).inner = z > 0f; }

    Lamps.One lampAt(float x, float y, float z) {
        Solid.post(x, z, 0.18f, y - 1f, y + 4.6f);
        return Lamps.add(x, y, z, Solid.POSTS.get(Solid.POSTS.size() - 1));
    }

    private void promenade() {
        float w = Land.CAPE, e = Land.STREET_END, p = Land.PARAPET, s = Land.SLIP;
        m.of(Mesh.PAVING, 0xE6D8BC, 0.75f, Mesh.DULL);
        flat(w, p, -s, -Land.ROAD, Land.WALK, 40f);
        flat(s, p, e, -Land.ROAD, Land.WALK, 40f);
        m.quad(-s, Land.WALK, -Land.ROAD, s, Land.WALK, -Land.ROAD, s, Land.WALK, Land.SLIP_TOP, -s, Land.WALK, Land.SLIP_TOP);
        // open where the pier begins
        parapet(w, Land.PIER_X - Land.PIER_HALF - 0.4f);
        parapet(Land.PIER_X + Land.PIER_HALF + 0.4f, -s);
        parapet(s, e);
        // the wall under it, down to the sand
        m.of(Mesh.ROCK, 0xD9C6A2, 0.9f, Mesh.DULL);
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? w : s, b = k == 0 ? -s : e;
            for (float x = a; x < b - 0.01f; x += 8f) {
                float x2 = Math.min(x + 8f, b);
                m.quad(x2, -0.5f, p, x, -0.5f, p, x, Land.WALK, p, x2, Land.WALK, p);
            }
        }
        // benches facing the sea
        for (float x = Land.TOWN_EAST + 16f; x < 128f; x += 24f) if (Math.abs(x) > 8f && Math.abs(x - Land.PIER_X) > 6f) bench(x, p + 3.2f);
    }

    private void parapet(float a, float b) {
        float p = Land.PARAPET, y = Land.WALK, h = 0.95f, t = 0.24f;
        Solid.block(a - 0.3f, p - t - 0.05f, b + 0.3f, p + t + 0.05f, -4f, y + h + 0.2f);
        float step = 6f;
        int n = Math.max(1, Math.round((b - a) / step));
        step = (b - a) / n;
        for (int i = 0; i <= n; i++) {
            float x = a + step * i;
            m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
            m.box(x - 0.3f, y - 0.05f, p - 0.32f, x + 0.3f, y + h + 0.12f, p + 0.32f);
            m.box(x - 0.36f, y + h + 0.12f, p - 0.38f, x + 0.36f, y + h + 0.22f, p + 0.38f);
            if (i == n) break;
            // a foot, a row of turned balusters, a rail of stone
            m.box(x + 0.3f, y - 0.05f, p - t, x + step - 0.3f, y + 0.18f, p + t);
            m.box(x + 0.3f, y + h - 0.12f, p - t - 0.03f, x + step - 0.3f, y + h + 0.05f, p + t + 0.03f);
            Mesh all = m;
            for (int k = 0; k < 2; k++) {
                m = k == 0 ? near : far;
                m.spot(x + step * 0.5f, p);
                m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
                m.open = 0.8f;
                for (float q = x + 0.55f; q < x + step - 0.4f; q += 0.36f)
                    m.lathe(q, p, k == 0 ? new float[]{0.1f, y + 0.18f, 0.1f, y + 0.24f, 0.055f, y + 0.29f, 0.11f, y + 0.46f, 0.1f, y + 0.55f, 0.05f, y + 0.72f, 0.09f, y + 0.78f, 0.09f, y + h - 0.12f}
                            : new float[]{0.095f, y + 0.18f, 0.085f, y + h - 0.12f}, k == 0 ? 7 : 4);
                m.open = 1f;
                m.nowhere();
            }
            m = all;
            m.open = 1f;
        }
    }

    private void bench(float x, float z) {
        float y = Land.WALK;
        Solid.block(x - 0.9f, z - 0.25f, x + 0.9f, z + 0.35f, y, y + 0.55f);
        m.of(Mesh.WOOD, 0x9A6B42, 0.7f, Mesh.DULL);
        for (int k = 0; k < 4; k++) m.box(x - 0.9f, y + 0.42f, z - 0.24f + k * 0.125f, x + 0.9f, y + 0.46f, z - 0.14f + k * 0.125f);
        for (int k = 0; k < 3; k++) m.box(x - 0.9f, y + 0.58f + k * 0.13f, z + 0.27f + k * 0.03f, x + 0.9f, y + 0.68f + k * 0.13f, z + 0.3f + k * 0.03f);
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) {
            m.box(x + s * 0.7f - 0.025f, y, z - 0.22f, x + s * 0.7f + 0.025f, y + 0.42f, z - 0.17f);
            m.box(x + s * 0.7f - 0.025f, y, z + 0.27f, x + s * 0.7f + 0.025f, y + 0.95f, z + 0.32f);
            m.box(x + s * 0.7f - 0.025f, y + 0.38f, z - 0.22f, x + s * 0.7f + 0.025f, y + 0.42f, z + 0.3f);
        }
    }

    private void slipway() {
        float s = Land.SLIP, z = Land.SLIP_TOP;
        m.of(Mesh.PAVING, 0xC9BBA0, 0.85f, Mesh.DULL);
        for (; z > Land.SLIP_END; z -= 1.5f) {
            float b = z - 1.5f;
            m.quad(-s, Land.slip(z), z, s, Land.slip(z), z, s, Land.slip(b), b, -s, Land.slip(b), b);
        }
        // low walls down its sides
        for (int k = -1; k <= 1; k += 2) {
            float x = k * (s + 0.2f);
            m.of(Mesh.GRANITE, 0xDCCFB6, 0.8f, Mesh.DULL);
            for (float q = Land.PARAPET + 5f; q > -37f; q -= 2f) {
                float a = Land.slip(q), b = Land.slip(q - 2f), h = 0.45f;
                float x0 = x - 0.22f, x1 = x + 0.22f;
                m.quad(x1, a - 3f, q, x1, b - 3f, q - 2f, x1, b + h, q - 2f, x1, a + h, q);
                m.quad(x0, b - 3f, q - 2f, x0, a - 3f, q, x0, a + h, q, x0, b + h, q - 2f);
                m.quad(x0, a + h, q, x1, a + h, q, x1, b + h, q - 2f, x0, b + h, q - 2f);
            }
            float a = Land.slip(-37f) + 0.45f;
            m.quad(x + 0.22f, a - 2f, -37f, x - 0.22f, a - 2f, -37f, x - 0.22f, a, -37f, x + 0.22f, a, -37f);
            for (float q = Land.PARAPET + 5f; q > -36f; q -= 2f) Solid.block(x - 0.22f, q - 2f, x + 0.22f, q, -4f, Land.slip(q - 1f) + 0.5f);
        }
    }

    // ---- by the sea ----

    private void pier() {
        float x = Land.PIER_X, w = Land.PIER_HALF, y = Land.PIER_Y;
        Random r = new Random(9);
        for (float z = Land.PARAPET + 0.2f; z > Land.PIER_END; z -= 0.24f) {
            m.of(Mesh.WOOD, 0xA08A6E, 0.85f, Mesh.DULL);
            m.shade(0.8f + 0.25f * r.nextFloat());
            float o = r.nextFloat() * 0.08f, d = Land.pier(z - 0.11f);
            m.box(x - w - o, d - 0.06f, z - 0.22f, x + w + o, d, z);
        }
        for (float z = Land.PARAPET + 0.3f; z > Land.PIER_END; z -= 2f) {
            float b = Math.max(z - 2f, Land.PIER_END), d = Land.pier((z + b) * 0.5f);
            Solid.bar(x - w, b, x + w, z, d - 0.4f, d - 0.12f);
        }
        float first = -24f;
        for (float z = first; z > Land.PIER_END; z -= 6f) {
            float d = Land.pier(z), back = z == first ? Land.PARAPET - 0.2f : z + 6f, db = Land.pier(back);
            for (int s = -1; s <= 1; s += 2) {
                float px = x + s * (w - 0.25f);
                m.of(Mesh.BARK, 0x8A7864, 0.9f, Mesh.DULL);
                m.lathe(px, z, new float[]{0.19f, -10f, 0.18f, d + 1.05f, 0.05f, d + 1.1f}, 10);
                // weed and shells up to where the water comes
                m.of(Mesh.ROCK, 0x46503A, 0.7f, Mesh.DULL);
                m.lathe(px, z, new float[]{0.22f, -4f, 0.23f, 0.3f, 0.19f, 0.7f}, 10);
                Solid.post(px, z, 0.2f, -10f, d + 1.1f);
                // the rail to the post before; none where the steps to the landing begin
                if (s > 0 && z < Land.LAND_GATE && z + 6f > Land.LAND_GATE) continue;
                m.of(Mesh.WOOD, 0x7E6B54, 0.9f, Mesh.DULL);
                for (int k = 0; k < 2; k++) {
                    float l = k == 0 ? 0.86f : 0.42f, t = k == 0 ? 0.10f : 0.07f, a = px - 0.05f, b = px + 0.05f;
                    m.quad(b, d + l, z, b, db + l, back, b, db + l + t, back, b, d + l + t, z);
                    m.quad(a, db + l, back, a, d + l, z, a, d + l + t, z, a, db + l + t, back);
                    m.quad(a, d + l + t, z, b, d + l + t, z, b, db + l + t, back, a, db + l + t, back);
                    m.quad(a, db + l, back, b, db + l, back, b, d + l, z, a, d + l, z);
                }
                for (float q = back; q > z + 0.1f; q -= 2f) {
                    float e = Land.pier(q - 1f);
                    Solid.bar(px - 0.05f, q - 2f, px + 0.05f, q, e + 0.3f, e + 0.98f);
                }
            }
            m.of(Mesh.WOOD, 0x7E6B54, 0.9f, Mesh.DULL);
            m.box(x - w - 0.2f, d - 0.4f, z - 0.12f, x + w + 0.2f, d - 0.06f, z + 0.12f);
        }
        landing(r);
        // a lantern on the last two
        for (int s = -1; s <= 1; s += 2) {
            m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
            m.lathe(x + s * (w - 0.25f), first - 6f * (float) Math.floor((first - Land.PIER_END) / 6f - 1e-3f), new float[]{0.05f, y + 1.1f, 0.10f, y + 1.18f, 0.10f, y + 1.34f, 0.0f, y + 1.42f}, 10);
        }
    }

    /** On the pier's side, where its rail is open: wide steps down, a low deck by the water with a ladder into it. */
    private void landing(Random r) {
        float x0 = Land.LAND_IN, x1 = Land.LAND_FOOT, x2 = Land.LAND_OUT, z0 = Land.LAND_END, zs = Land.LAND_SIDE, z1 = Land.LAND_GATE, y = Land.LAND_Y, top = Land.PIER_Y;
        int n = 11;
        float run = (x1 - x0) / n, rise = (top - y) / n;
        for (int k = 0; k < n; k++) {
            float x = x0 + run * k, h = top - rise * (k + 1);
            board(r, x - 0.03f, x + run - 0.05f, zs, z1, h);
            Solid.block(x, zs, x + run, z1, -4f, h);
        }
        for (float z = z1; z > z0 + 0.05f; z -= 0.24f) board(r, x1, x2, Math.max(z - 0.22f, z0), z, y);
        Solid.block(x1, z0, x2, z1, -4f, y);
        // the strings of the steps, the beams under the deck
        m.of(Mesh.WOOD, 0x7E6B54, 0.9f, Mesh.DULL);
        for (int s = 0; s < 3; s++) {
            float a = s == 0 ? zs + 0.02f : s == 1 ? (zs + z1) * 0.5f : z1 - 0.10f, b = a + 0.08f;
            m.quad(x0, top - 0.50f, b, x1, y - 0.35f, b, x1, y - 0.04f, b, x0, top - 0.24f, b);
            m.quad(x1, y - 0.35f, a, x0, top - 0.50f, a, x0, top - 0.24f, a, x1, y - 0.04f, a);
        }
        for (int k = 0; k < 3; k++) {
            float z = z1 - 0.3f - (z1 - z0 - 0.6f) * k * 0.5f;
            m.box(x1 - 0.1f, y - 0.30f, z - 0.1f, x2 + 0.05f, y - 0.06f, z + 0.1f);
        }
        m.box(x2 - 0.02f, y - 0.26f, z0, x2 + 0.06f, y - 0.02f, z1);
        // its piles stand up over the deck, ropes between them; open toward the machine and the steps
        float[][] pile = {{x0 + 0.12f, zs + 0.05f, top + 1.0f}, {x1 + 0.1f, zs + 0.05f, y + 1.05f}, {x1 + 0.1f, z0 + 0.15f, y + 0.9f}, {x2 - 0.15f, z0 + 0.15f, y + 0.9f},
                {x0 + 0.12f, z1 - 0.05f, top + 1.0f}, {x1 + 0.1f, z1 - 0.12f, y + 1.05f}, {x2 - 0.15f, z1 - 0.12f, y + 0.9f}};
        for (int i = 0; i < pile.length; i++) {
            float[] p = pile[i];
            m.of(Mesh.BARK, 0x8A7864, 0.9f, Mesh.DULL);
            m.lathe(p[0], p[1], new float[]{0.15f, -10f, 0.14f, p[2], 0.04f, p[2] + 0.05f}, 10);
            m.of(Mesh.ROCK, 0x46503A, 0.7f, Mesh.DULL);
            m.lathe(p[0], p[1], new float[]{0.18f, -4f, 0.19f, 0.3f, 0.15f, 0.7f}, 10);
            Solid.post(p[0], p[1], 0.15f, -10f, p[2]);
        }
        for (int i = 0; i + 1 < pile.length; i++) if (i != 3) rope(pile[i], pile[i + 1]);
        Solid.bar(x1, z0 + 0.1f, x2, z0 + 0.2f, y + 0.45f, y + 0.8f);
        Solid.bar(x1, z1 - 0.17f, x2, z1 - 0.07f, y + 0.45f, y + 0.8f);
        Solid.bar(x1 + 0.05f, z0, x1 + 0.15f, zs, y + 0.45f, y + 0.8f);
        // a cleat to make fast to, a lantern on the corner
        m.of(Mesh.PLASTER, 0x2B2F30, 0.45f, Mesh.METAL);
        m.lathe(x2 - 0.35f, z1 - 1.0f, new float[]{0.10f, y, 0.10f, y + 0.03f, 0.05f, y + 0.05f, 0.05f, y + 0.20f, 0.11f, y + 0.24f, 0.0f, y + 0.27f}, 14);
        m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
        m.lathe(pile[3][0], pile[3][1], new float[]{0.04f, y + 0.95f, 0.09f, y + 1.02f, 0.09f, y + 1.17f, 0.0f, y + 1.24f}, 10);
        // the ladder up out of the water
        float lx = x2 + 0.26f, lz = z0 + 1.2f;
        Solid.ladder(lx, lz, -1.4f, y, -1f);
        m.of(Mesh.PLASTER, 0x8E9498, 0.4f, Mesh.METAL);
        for (int s = -1; s <= 1; s += 2) m.pipe(new float[]{lx - 0.12f, -1.9f, lz + s * 0.34f, 0.026f, lx - 0.12f, y + 0.55f, lz + s * 0.34f, 0.026f, lx - 0.22f, y + 0.74f, lz + s * 0.34f, 0.026f, lx - 0.50f, y + 0.74f, lz + s * 0.34f, 0.026f, lx - 0.62f, y + 0.02f, lz + s * 0.34f, 0.026f}, 8);
        for (float q = -1.6f; q < y; q += 0.36f) m.pipe(new float[]{lx - 0.12f, q, lz - 0.34f, 0.02f, lx - 0.12f, q, lz + 0.34f, 0.02f}, 8);
    }

    private void board(Random r, float x0, float x1, float z0, float z1, float y) {
        m.of(Mesh.WOOD, 0xA08A6E, 0.85f, Mesh.DULL);
        m.shade(0.8f + 0.25f * r.nextFloat());
        m.box(x0 - 0.03f * r.nextFloat(), y - 0.055f, z0, x1 + 0.04f * r.nextFloat(), y, z1);
    }

    /** A rope from post to post, hanging a little. */
    private void rope(float[] a, float[] b) {
        m.of(Mesh.GRANITE, 0xB9A47E, 0.95f, Mesh.CLOTH);
        float[] p = new float[9 * 4];
        for (int i = 0; i < 9; i++) {
            float k = i / 8f;
            p[i * 4] = a[0] + (b[0] - a[0]) * k;
            p[i * 4 + 1] = a[2] + (b[2] - a[2]) * k - 0.12f - 0.55f * k * (1f - k);
            p[i * 4 + 2] = a[1] + (b[1] - a[1]) * k;
            p[i * 4 + 3] = 0.022f;
        }
        m.pipe(p, 7);
    }

    private void lighthouse() {
        float x = Land.LIGHT_X, z = Land.LIGHT_Z, y = Land.lightFoot();
        m.of(Mesh.ROCK, 0xCDBB9C, 0.9f, Mesh.DULL);
        m.lathe(x, z, new float[]{4.6f, y - 3f, 4.4f, y + 1.2f, 4.5f, y + 1.3f, 3.2f, y + 1.35f}, 40);
        float h = 19f, b = y + 1.3f;
        for (int k = 0; k < 5; k++) {
            float r0 = 2.7f - 0.95f * k / 5f, r1 = 2.7f - 0.95f * (k + 1) / 5f;
            m.of(Mesh.PLASTER, (k & 1) == 0 ? 0xF1E8D6 : 0xB83A2C, 0.75f, Mesh.DULL);
            m.lathe(x, z, new float[]{r0, b + h * k / 5f, r1, b + h * (k + 1) / 5f}, 40);
        }
        float t = b + h;
        m.of(Mesh.PLASTER, 0xEDE4D2, 0.7f, Mesh.DULL);
        m.lathe(x, z, new float[]{1.75f, t - 0.5f, 2.7f, t, 2.75f, t + 0.2f, 1.2f, t + 0.22f}, 40);
        m.of(Mesh.PLASTER, 0x23282A, 0.4f, Mesh.METAL);
        m.lathe(x, z, new float[]{2.62f, t + 1.2f, 2.66f, t + 1.24f, 2.62f, t + 1.28f, 2.58f, t + 1.24f, 2.62f, t + 1.2f}, 40);
        for (int k = 0; k < 28; k++) {
            float a = (float) (2 * Math.PI * k / 28), px = x + 2.62f * M4.cos(a), pz = z + 2.62f * M4.sin(a);
            m.box(px - 0.02f, t + 0.2f, pz - 0.02f, px + 0.02f, t + 1.24f, pz + 0.02f);
        }
        m.of(Mesh.PLASTER, 0xFFD79A, 0.2f, Mesh.LAMP);
        m.lathe(x, z, new float[]{0.7f, t + 0.6f, 0.95f, t + 1.4f, 0.7f, t + 2.2f}, 20);
        m.of(Mesh.PLASTER, 0x23282A, 0.4f, Mesh.METAL);
        for (int k = 0; k < 10; k++) {
            float a = (float) (2 * Math.PI * k / 10), px = x + 1.3f * M4.cos(a), pz = z + 1.3f * M4.sin(a);
            m.box(px - 0.035f, t + 0.2f, pz - 0.035f, px + 0.035f, t + 2.6f, pz + 0.035f);
        }
        m.of(Mesh.TILES, 0xA8342A, 0.5f, Mesh.DULL);
        m.lathe(x, z, new float[]{1.75f, t + 2.55f, 1.5f, t + 3f, 0.8f, t + 3.7f, 0.14f, t + 4.1f, 0.12f, t + 4.7f, 0.03f, t + 4.8f, 0.02f, t + 6f}, 24);
        // the keeper's house beside it
        plaster(0xF0E6D0);
        m.box(x + 6f, y - 2f, z - 3f, x + 13f, y + 3f, z + 3f);
        m.of(Mesh.TILES, 0xC4603E, 0.8f, Mesh.DULL);
        m.quad(x + 13.4f, y + 2.9f, z - 3.5f, x + 5.6f, y + 2.9f, z - 3.5f, x + 5.6f, y + 5f, z, x + 13.4f, y + 5f, z);
        m.quad(x + 5.6f, y + 2.9f, z + 3.5f, x + 13.4f, y + 2.9f, z + 3.5f, x + 13.4f, y + 5f, z, x + 5.6f, y + 5f, z);
    }

    /** A ball of small leaves. */
    void bush(float x, float y, float z, float r, int leaves, int c) {
        Plants.leaves(m, rnd, x, y, z, r, r * 0.8f, r, leaves, r * 0.35f, c);
    }

    /** A buoy, about its own middle; it rides on the water, one of many. */
    static Mesh buoy() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xD8432A, 0.35f, Mesh.PAINT);
        m.lathe(0f, 0f, new float[]{0.02f, -0.5f, 0.5f, -0.35f, 0.62f, 0.05f, 0.55f, 0.35f, 0.2f, 0.55f}, 20);
        m.tint(0xF2EADA);
        m.lathe(0f, 0f, new float[]{0.2f, 0.55f, 0.14f, 1.3f, 0.16f, 1.34f, 0.02f, 1.36f}, 14);
        m.of(Mesh.PLASTER, 0xFFB070, 0.3f, Mesh.LAMP);
        m.lathe(0f, 0f, new float[]{0.08f, 1.34f, 0.1f, 1.5f, 0.01f, 1.58f}, 10);
        return m;
    }

    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int l = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | l;
    }
}
