package com.shumtugle.calasal;

import java.util.Random;

/** What people built along the shore: houses, the road, the promenade, the slipway, the pier, the lighthouse. */
final class Town {
    private static final int[] WALLS = {0xE08A6C, 0xEED9B2, 0xE2A746, 0xEFB48C, 0xC86A4A, 0xF0E4CC, 0xE9C25C, 0xD98C74, 0xB95A40, 0xE8CFA8};
    private static final int[] SHUTTERS = {0x3E8C84, 0x5B86A0, 0x66743A, 0x7A5A44, 0x2F6B62};
    private static final float STOREY = 3.3f, BAY = 2.9f, DEEP = 12f;

    private Mesh m = new Mesh();
    /** The small things as they are, for near by; and a few plain pieces that pass for them from afar. */
    private final Mesh near = new Mesh(), far = new Mesh();
    private final Random rnd = new Random(78);
    /** The mirror in a shop's front: its middle along the street and how high; its plane. */
    static float mirrorX, mirrorY;
    static final float MIRROR_Z = Land.FRONT + 0.10f;
    private boolean hung;

    static Mesh[] build() {
        Solid.clear();
        Town t = new Town();
        t.street();
        t.promenade();
        t.slipway();
        t.pier();
        t.lighthouse();
        float x = Land.TOWN_EAST;
        int k = 0;
        while (x < Land.TOWN_WEST - 10f) {
            int bays = 4 + t.rnd.nextInt(4);
            float wide = bays * BAY + 0.8f;
            if (x + wide > Land.TOWN_WEST) wide = Land.TOWN_WEST - x;
            t.house(x, wide, 3 + t.rnd.nextInt(3), WALLS[(k * 3 + t.rnd.nextInt(2)) % WALLS.length], k);
            if (t.pending == x) t.ladder(x, 1f, t.lastTop);
            x += wide;
            // a street goes up between some of them
            if (k % 4 == 3) {
                if (x < Land.TOWN_WEST - 10f) t.alley(x, x + 9f);
                x += 9f;
            }
            k++;
        }
        t.ends();
        t.behind();
        return new Mesh[]{t.m, t.near, t.far};
    }

    // ---- the houses ----

    private void house(float x0, float wide, int storeys, int wall, int seed) {
        float z = Land.FRONT, y0 = Land.WALK, x1 = x0 + wide, top = y0 + storeys * STOREY + 0.5f;
        int bays = (int) ((wide - 0.3f) / BAY);
        float side = (wide - bays * BAY) * 0.5f;
        int shutter = SHUTTERS[rnd.nextInt(SHUTTERS.length)];
        int stone = mix(wall, 0xC7BDAD, 0.6f);
        for (int s = 0; s < storeys; s++) {
            float y = y0 + s * STOREY, yt = s == storeys - 1 ? top : y + STOREY;
            plaster(s == 0 ? stone : wall);
            // the ends of the front
            front(x0, y, x0 + side, yt, z);
            front(x1 - side, y, x1, yt, z);
            for (int b = 0; b < bays; b++) {
                float bx = x0 + side + b * BAY;
                plaster(s == 0 ? stone : wall);
                if (s == 0) shop(bx, y, yt, z, seed * 31 + b, stone);
                else window(bx, y, yt, z, wall, shutter, rnd.nextInt(8) == 0, rnd.nextInt(10) < 4 && s > 0, s == 1 && seed % 3 == 0);
            }
            // a band of moulding over every floor
            m.of(Mesh.PLASTER, mix(wall, 0xF2EBDC, s == 0 ? 0.75f : 0.5f), 0.85f, Mesh.DULL);
            float d = s == 0 ? 0.2f : 0.11f;
            m.box(x0, yt - 0.2f, z - d, x1, yt - 0.02f, z + 0.02f);
            m.shade(0.94f);
            m.box(x0, yt - 0.32f, z - d * 0.5f, x1, yt - 0.2f, z + 0.02f);
        }
        behind(x0, x1, y0, top, z + DEEP, wall, shutter);
        Solid.block(x0, z, x1, z + DEEP, y0 - 1f, top + 0.1f);
        Solid.ROOFS.add(new float[]{x0 - 0.15f, x1 + 0.15f, z - 0.62f, z + DEEP + 0.4f, top + 0.12f, top + 2.32f});
        lastTop = top;
        // its sides, over its neighbours; the eaves; the roof
        plaster(mix(wall, 0xBFA98C, 0.35f));
        m.quad(x0, y0, z, x0, y0, z + DEEP, x0, top, z + DEEP, x0, top, z);
        m.quad(x1, y0, z + DEEP, x1, y0, z, x1, top, z, x1, top, z + DEEP);
        m.of(Mesh.PLASTER, 0xEFE6D4, 0.85f, Mesh.DULL);
        m.box(x0 - 0.1f, top - 0.05f, z - 0.5f, x1 + 0.1f, top + 0.13f, z + DEEP + 0.3f);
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
        for (int k = 0; k < 2; k++) {
            float cx = x0 + wide * (0.2f + 0.6f * rnd.nextFloat()), cz = rz - 1.4f + rnd.nextFloat() * 2f;
            plaster(0xCDB79A);
            m.box(cx - 0.35f, ry, cz - 0.3f, cx + 0.35f, ridge + 0.9f, cz + 0.3f);
            Solid.block(cx - 0.45f, cz - 0.4f, cx + 0.45f, cz + 0.4f, ry, ridge + 1.02f);
            m.of(Mesh.TILES, 0xB85B3C, 0.85f, Mesh.DULL);
            m.box(cx - 0.45f, ridge + 0.9f, cz - 0.4f, cx + 0.45f, ridge + 1.02f, cz + 0.4f);
        }
    }

    private float lastTop;
    private final Random other = new Random(41);

    /** A house from behind: windows flush in a plain wall, some of them shuttered. */
    private void behind(float x0, float x1, float y0, float y1, float z, int wall, int shutter) {
        plaster(mix(wall, 0xBFA98C, 0.45f));
        m.quad(x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z);
        int n = (int) ((x1 - x0 - 1f) / 3.4f);
        float gap = (x1 - x0) / n;
        for (float y = y0; y < y1 - 2.6f; y += STOREY) for (int b = 0; b < n; b++) {
            if (other.nextInt(5) == 0) continue;
            float cx = x0 + gap * (b + 0.5f), a = cx - 0.5f, e = cx + 0.5f, l = y + 0.95f, h = y + 2.6f;
            boolean door = y == y0 && other.nextInt(3) == 0;
            if (door) l = y + 0.02f;
            m.of(Mesh.PLASTER, mix(wall, 0xF6F0E2, 0.6f), 0.85f, Mesh.DULL);
            m.box(a - 0.12f, l - 0.1f, z - 0.02f, a, h + 0.12f, z + 0.07f);
            m.box(e, l - 0.1f, z - 0.02f, e + 0.12f, h + 0.12f, z + 0.07f);
            m.box(a - 0.12f, h, z - 0.02f, e + 0.12f, h + 0.14f, z + 0.09f);
            if (!door) m.box(a - 0.18f, l - 0.1f, z - 0.02f, e + 0.18f, l, z + 0.14f);
            if (door || other.nextInt(4) == 0) m.of(Mesh.WOOD, door ? mix(shutter, 0x4A3526, 0.6f) : shutter, 0.65f, Mesh.DULL);
            else m.of(Mesh.PLASTER, (other.nextInt(256) << 16) | (other.nextInt(256) << 8) | other.nextInt(256), 0.06f, Mesh.GLASS);
            m.quad(a, l, z + 0.03f, e, l, z + 0.03f, e, h, z + 0.03f, a, h, z + 0.03f);
            m.of(Mesh.WOOD, 0xEDE6D6, 0.6f, Mesh.DULL);
            if (!door) m.box(cx - 0.03f, l, z + 0.02f, cx + 0.03f, h, z + 0.055f);
        }
    }

    /** Between two houses: an iron ladder up the side of each, to the roof. */
    private void alley(float x0, float x1) {
        ladder(x0, -1f, lastTop);
        pending = x1;
    }

    private float pending = Float.NaN;

    private void ladder(float wall, float way, float top) {
        // the way from it to its wall; its plane a hand's breadth off
        float x = wall - way * 0.26f, z = Land.FRONT + 2.6f, y0 = Land.WALK, y1 = top + 0.12f + 2.2f * (2.6f + 0.62f) / 6.62f;
        Solid.LADDERS.add(new float[]{x, z, y0, y1, way});
        m.of(Mesh.PLASTER, 0x2B3A38, 0.45f, Mesh.METAL);
        float w = 0.27f;
        for (int s = -1; s <= 1; s += 2) {
            m.box(x - 0.025f, y0 + 0.25f, z + s * w - 0.025f, x + 0.025f, y1 + 0.95f, z + s * w + 0.025f);
            for (float y = y0 + 1.2f; y < top; y += 2.6f) m.box(Math.min(x, wall), y, z + s * w - 0.02f, Math.max(x, wall), y + 0.04f, z + s * w + 0.02f);
            // its rails bent over onto the roof
            m.box(Math.min(x, x + way * 0.85f), y1 + 0.90f, z + s * w - 0.025f, Math.max(x, x + way * 0.85f), y1 + 0.95f, z + s * w + 0.025f);
            m.box(x + way * 0.8f - 0.025f, y1 - 0.1f, z + s * w - 0.025f, x + way * 0.8f + 0.025f, y1 + 0.95f, z + s * w + 0.025f);
        }
        for (float y = y0 + 0.5f; y < y1; y += 0.32f) m.box(x - 0.016f, y, z - w, x + 0.016f, y + 0.032f, z + w);
        // a lamp over its foot, so it is found in the dark
        m.box(wall - way * 0.3f, y0 + 3.62f, z + 0.72f, wall, y0 + 3.66f, z + 0.78f);
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.lathe(wall - way * 0.3f, z + 0.75f, new float[]{0.17f, y0 + 3.52f, 0.05f, y0 + 3.68f, 0.0f, y0 + 3.69f}, 12);
        m.of(Mesh.PLASTER, 0xFFDDA8, 0.3f, Mesh.LAMP);
        m.lathe(wall - way * 0.3f, z + 0.75f, new float[]{0.0f, y0 + 3.36f, 0.07f, y0 + 3.4f, 0.08f, y0 + 3.52f}, 10);
    }

    /** Where the place ends: a wall across the street at either end, a garden wall along the lane behind. */
    private void ends() {
        float n = Land.YARD, w = Land.EAST - 1f, e = Land.STREET_END - 0.2f;
        wallAcross(w, Land.PARAPET, Land.FRONT);
        wallAcross(w, Land.FRONT + DEEP, n);
        wallAcross(e, Land.PARAPET, n);
        m.of(Mesh.ROCK, 0xCDB994, 0.9f, Mesh.DULL);
        for (float x = w; x < e; x += 8f) m.box(x, Land.STREET - 0.4f, n, Math.min(x + 8f, e), Land.WALK + 2.5f, n + 0.45f);
        m.of(Mesh.TILES, 0xC9694A, 0.8f, Mesh.DULL);
        for (float x = w; x < e; x += 8f) m.box(x, Land.WALK + 2.5f, n - 0.12f, Math.min(x + 8f, e), Land.WALK + 2.62f, n + 0.57f);
        Solid.block(w - 2f, n, e + 2f, n + 1.3f, Land.WALK - 2f, Land.WALK + 2.6f);
        // over it no one goes: the houses above are only to be looked at
        Solid.bar(w - 50f, n + 1.2f, e + 50f, n + 60f, Land.WALK - 2f, 90f);
        Solid.bar(w - 60f, Land.PARAPET, w - 0.7f, n + 1.3f, Land.WALK - 2f, 90f);
        Solid.bar(e + 1.2f, Land.PARAPET, e + 90f, n + 1.3f, Land.WALK - 2f, 90f);
    }

    private void wallAcross(float x, float z0, float z1) {
        m.of(Mesh.ROCK, 0xD9C6A2, 0.9f, Mesh.DULL);
        for (float z = z0; z < z1; z += 7f) m.box(x, Land.STREET - 1.6f, z, x + 0.5f, Land.WALK + 1.25f, Math.min(z + 7f, z1));
        m.of(Mesh.GRANITE, 0xE4D8C2, 0.8f, Mesh.DULL);
        for (float z = z0; z < z1; z += 7f) m.box(x - 0.08f, Land.WALK + 1.25f, z, x + 0.58f, Land.WALK + 1.38f, Math.min(z + 7f, z1));
        Solid.block(x < 0f ? x - 0.8f : x, z0, x < 0f ? x + 0.5f : x + 1.3f, z1, Land.WALK - 2f, Land.WALK + 1.38f);
    }

    private void plaster(int c) {
        m.of(Mesh.PLASTER, c, 0.9f, Mesh.DULL);
        m.open = 1f;
    }

    /** A flat of the front, facing the sea. */
    private void front(float x0, float y0, float x1, float y1, float z) {
        if (x1 - x0 < 1e-3f || y1 - y0 < 1e-3f) return;
        m.quad(x1, y0, z, x0, y0, z, x0, y1, z, x1, y1, z);
    }

    /** A hole through the front, so deep, with what fills it at its back. */
    private void hole(float x0, float y0, float x1, float y1, float z, float deep) {
        m.open = 0.62f;
        m.quad(x0, y0, z + deep, x0, y0, z, x0, y1, z, x0, y1, z + deep);
        m.quad(x1, y0, z, x1, y0, z + deep, x1, y1, z + deep, x1, y1, z);
        m.open = 0.5f;
        m.quad(x0, y1, z + deep, x0, y1, z, x1, y1, z, x1, y1, z + deep);
        m.open = 0.9f;
        m.quad(x0, y0, z, x0, y0, z + deep, x1, y0, z + deep, x1, y0, z);
        m.open = 1f;
    }

    private void glass(float x0, float y0, float x1, float y1, float z) {
        // each pane a number of its own in its colour: how lit, what is behind
        m.of(Mesh.PLASTER, (rnd.nextInt(256) << 16) | (rnd.nextInt(256) << 8) | rnd.nextInt(256), 0.06f, Mesh.GLASS);
        m.open = 0.8f;
        front(x0, y0, x1, y1, z);
        m.open = 1f;
    }

    private void window(float bx, float y, float yt, float z, int wall, int shutter, boolean shut, boolean rail, boolean arched) {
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
            for (float q = a + 0.02f; q < b; q += 0.13f) m.box(q, r0, z - d + 0.012f, q + 0.02f, r1, z - d + 0.032f);
            for (float q = z - d + 0.13f; q < z; q += 0.13f) {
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
    private void leaf(float x0, float y0, float x1, float y1, float z, int c) {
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
        for (float y = y0 + 0.08f; y < y1 - 0.1f; y += 0.085f)
            m.quad(x1 - 0.06f, y, z - t * 0.9f, x0 + 0.06f, y, z - t * 0.9f, x0 + 0.06f, y + 0.08f, z - t * 0.1f, x1 - 0.06f, y + 0.08f, z - t * 0.1f);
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
        if (!hung && bx > 24f) {
            // a glazier's: one tall mirror fills the window, in a gilded frame
            hung = true;
            mirrorX = (x0 + x1) * 0.5f;
            mirrorY = (y0 + y1) * 0.5f;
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

    /** More of the town going up behind, plain: it is only seen far off, over the roofs. */
    private void behind() {
        Random r = new Random(5);
        for (int row = 1; row <= 4; row++) {
            float x = Land.TOWN_EAST - 60f, z = Land.FRONT + 4f + row * 24f;
            while (x < Land.TOWN_WEST + 30f) {
                float w = 11f + r.nextFloat() * 12f, y = Land.WALK + row * 4.5f, h = 10f + r.nextInt(3) * 3.3f;
                int c = WALLS[r.nextInt(WALLS.length)];
                plaster(c);
                float x1 = x + w;
                front(x, y - 14f, x1, y + h, z);
                m.quad(x, y - 14f, z, x, y - 14f, z + 10f, x, y + h, z + 10f, x, y + h, z);
                m.quad(x1, y - 14f, z + 10f, x1, y - 14f, z, x1, y + h, z, x1, y + h, z + 10f);
                for (float q = x + 1f; q < x1 - 1.4f; q += 2.6f)
                    for (float u = y + 1f; u < y + h - 2f; u += 3.3f) {
                        glass(q, u, q + 0.95f, u + 1.8f, z - 0.02f);
                    }
                m.of(Mesh.TILES, 0xCF6A46, 0.85f, Mesh.DULL);
                m.quad(x1 + 0.3f, y + h, z - 0.5f, x - 0.3f, y + h, z - 0.5f, x - 0.3f, y + h + 2.2f, z + 5f, x1 + 0.3f, y + h + 2.2f, z + 5f);
                x = x1 + (r.nextInt(3) == 0 ? 5f : 0f);
            }
        }
        // a clock tower and a dome over them
        plaster(0xE8CDA0);
        m.box(-96f, 20f, 74f, -88f, 47f, 82f);
        m.of(Mesh.TILES, 0x3E7F74, 0.6f, Mesh.DULL);
        m.lathe(-92f, 78f, new float[]{5.6f, 47f, 4.2f, 50f, 1.2f, 56f, 0.05f, 60f}, 4);
        plaster(0xEAD9BC);
        m.lathe(38f, 86f, new float[]{9f, 18f, 9f, 33f, 9.6f, 33.4f, 9.6f, 34.2f}, 32);
        m.of(Mesh.TILES, 0x4B8C7E, 0.55f, Mesh.DULL);
        m.lathe(38f, 86f, new float[]{9f, 34.2f, 8.6f, 37f, 7.4f, 39.6f, 5.4f, 41.8f, 2.8f, 43.2f, 0.7f, 43.8f, 0.6f, 46f, 0.02f, 46.4f}, 32);
    }

    // ---- the street ----

    private void flat(float x0, float z0, float x1, float z1, float y, float cell) {
        for (float x = x0; x < x1 - 0.01f; x += cell) {
            float b = Math.min(x + cell, x1);
            m.quad(x, y, z1, b, y, z1, b, y, z0, x, y, z0);
        }
    }

    private void street() {
        float w = Land.TOWN_EAST - 90f, e = Land.STREET_END, R = Land.ROAD;
        m.of(Mesh.ASPHALT, 0x8C8A88, 0.88f, Mesh.DULL);
        flat(w, -R, e, R, Land.STREET, 40f);
        // the pavement by the houses, its curb
        m.of(Mesh.PAVING, 0xD9CDB8, 0.8f, Mesh.DULL);
        flat(w, R, e, Land.FRONT + 34f, Land.WALK, 40f);
        m.of(Mesh.GRANITE, 0xB9B4AA, 0.75f, Mesh.DULL);
        m.box(w, Land.STREET - 0.2f, R - 0.16f, e, Land.WALK + 0.012f, R + 0.14f);
        m.box(w, Land.STREET - 0.2f, -R - 0.14f, e, Land.WALK + 0.012f, -R + 0.16f);
        // worn paint: dashes down the middle, a line at each edge
        m.of(Mesh.ASPHALT, 0xF2ECDC, 0.7f, Mesh.DULL);
        float y = Land.STREET + 0.008f;
        for (float x = w; x < e; x += 6f) m.quad(x, y, 0.07f, x + 2.6f, y, 0.07f, x + 2.6f, y, -0.07f, x, y, -0.07f);
        flat(w, R - 0.55f, e, R - 0.43f, y, 40f);
        flat(w, -R + 0.43f, e, -R + 0.55f, y, 40f);
        // a crossing, before the slipway
        for (float z = -R + 0.8f; z < R - 0.9f; z += 1.02f) m.quad(-2f, y, z + 0.5f, 2f, y, z + 0.5f, 2f, y, z, -2f, y, z);
        for (float x = LAMPS; x < Land.STREET_END; x += 24f) lamp(x, LAMP_IN, 1f);
        // and along the sea, between them
        for (float x = LAMPS + 12f; x < Land.STREET_END; x += 24f) if (Math.abs(x) > 5f) lamp(x, LAMP_OUT, 1f);
    }

    /** The street's lamps: the first one along it, twenty-four meters apart; the row by the houses, the row by the sea (the light's shader knows them too). */
    static final float LAMPS = Land.TOWN_EAST + 12f, LAMP_IN = Land.ROAD + 0.7f, LAMP_OUT = Land.PARAPET + 1.3f;

    private void lamp(float x, float z, float way) {
        Solid.post(x, z, 0.18f, Land.WALK - 1f, Land.WALK + 4.6f);
        float y = Land.WALK;
        m.of(Mesh.PLASTER, 0x23302E, 0.45f, Mesh.METAL);
        m.lathe(x, z, new float[]{0.2f, y, 0.2f, y + 0.12f, 0.13f, y + 0.2f, 0.12f, y + 0.8f, 0.08f, y + 0.95f, 0.06f, y + 1.1f, 0.05f, y + 3.6f, 0.1f, y + 3.66f, 0.04f, y + 3.75f}, 12);
        m.lathe(x, z, new float[]{0.2f, y + 4.28f, 0.26f, y + 4.3f, 0.12f, y + 4.48f, 0.03f, y + 4.52f, 0.03f, y + 4.64f, 0.0f, y + 4.66f}, 12);
        m.of(Mesh.PLASTER, 0xFFE2B0, 0.3f, Mesh.LAMP);
        m.lathe(x, z, new float[]{0.09f, y + 3.75f, 0.19f, y + 4.28f}, 12);
    }

    private void promenade() {
        float w = Land.TOWN_EAST - 90f, e = Land.STREET_END, p = Land.PARAPET, s = Land.SLIP;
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
        Solid.LADDERS.add(new float[]{lx, lz, -1.4f, y, -1f});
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
    private void bush(float x, float y, float z, float r, int leaves, int c) {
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
