package com.shumtugle.calasal;

/** One house: where its first corner is, its turn, its size; its floor and the lowest of the ground by it; what kind it is. */
final class Lot {
    /** Along a street; in a yard; in the shore's row; the vets'; far off, only to be looked at; no house, a place kept free. */
    static final int STREET = 0, YARD = 1, SHORE = 2, VETS = 3, FAR = 4, KEPT = 5;

    float x, z, yaw, wide, deep, floor, low;
    int storeys, kind, seed;
    /** The last house of the road, Freedie's own. */
    boolean home;
    /** The house Freedie lives on top of. */
    boolean loft;
    boolean left, right, climbLeft, climbRight, mirror;
    float shops;
    /** The way into it, if it has one for the tall; the street it stands on, how far along, on which side. */
    Hall hall;
    int line = -1;
    float along, hand;
    /** For one far off: how high; the numbers of its wall's colour and its roof's. */
    float high;
    int wall, tiles;
    /** Its middle, and all of it, the least and the most of each. */
    float mx, mz;
    final float[] box = new float[6];
    /** From afar: where its walls, what lies on them, its shadow's body begin among all the houses', how many corners. */
    int walls, wallsMany, over, overMany, cast, castMany;

    float wx(float px, float pz) { return x + px * M4.cos(yaw) - pz * M4.sin(yaw); }

    float wz(float px, float pz) { return z + px * M4.sin(yaw) + pz * M4.cos(yaw); }

    /** Its box worked out, with room for the eaves, the balconies, the ladders' ends. */
    Lot boxed() {
        float a = 1e9f, b = 1e9f, c = -1e9f, d = -1e9f, e = hall != null ? 3.2f : 1.7f;
        for (int i = 0; i < 4; i++) {
            float px = (i & 1) == 0 ? -e : wide + e, pz = (i & 2) == 0 ? -e : deep + e, qx = wx(px, pz), qz = wz(px, pz);
            a = Math.min(a, qx);
            c = Math.max(c, qx);
            b = Math.min(b, qz);
            d = Math.max(d, qz);
        }
        box[0] = a;
        box[1] = kind == FAR ? floor - 5f : low - 1f;
        box[2] = b;
        box[3] = c;
        box[4] = kind == FAR ? floor + high + 2.6f : floor + storeys * Town.STOREY + (loft ? 8f : hall != null && hall.lift ? 7f : 4.2f);
        box[5] = d;
        mx = wx(wide * 0.5f, deep * 0.5f);
        mz = wz(wide * 0.5f, deep * 0.5f);
        return this;
    }
}
