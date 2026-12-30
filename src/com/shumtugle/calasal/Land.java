package com.shumtugle.calasal;

/**
 * The lie of the land: a shore road with a row of houses behind it, a town going up a hill from it (see Ways), a promenade with a stone
 * parapet, a slipway down through it onto the beach, the beach shelving into the sea, and a
 * headland at its end with a lighthouse on top. Meters; the sea's level is 0; the sea is toward -z.
 * The sea is to the south: north is +z, west +x.
 */
final class Land {
    // across the shore, from the road's middle: its half, where the houses' fronts are, the parapet
    static final float ROAD = 5.5f, FRONT = 13f, PARAPET = -18f, STREET = 4.6f, WALK = 4.74f;
    // the slipway through the parapet: its half, where it starts down and where it ends under water
    static final float SLIP = 4f, SLIP_TOP = -12f, SLIP_END = -66f;
    // the row of houses along the road
    static final float TOWN_EAST = -236f, TOWN_WEST = 112f;
    // the headland: its middle, its mean radius, its top
    static final float HEAD_X = 236f, HEAD_Z = -62f, HEAD_R = 92f, HEAD_TOP = 36f;
    // two stacks of rock out at sea: x, z, radius, height
    static final float[][] STACKS = {{96f, -206f, 11f, 21f}, {62f, -238f, 6.5f, 11f}, {-190f, -215f, 8f, 12f}, {-598f, -322f, 10f, 20f}, {-629f, -311f, 5f, 9f}, {-468f, -303f, 7f, 12f}};
    // the pier: where it stands along the shore, its half, its deck, its end
    static final float PIER_X = -74f, PIER_HALF = 2.2f, PIER_Y = 3.4f, PIER_END = -128f;
    // the landing on the pier's side: wide steps straight down from a gap in its rail, then a low deck, and the machine afloat by it
    static final float LAND_IN = PIER_X + PIER_HALF, LAND_FOOT = LAND_IN + 4.8f, LAND_OUT = LAND_FOOT + 5.4f, LAND_Y = 1.5f, LAND_GATE = -84.4f, LAND_SIDE = -89.6f, LAND_END = -93.2f;
    static final float MOOR_X = LAND_OUT + 1.5f, MOOR_Z = -88f;
    // how far one may go
    static final float EAST = -228f, WEST = 300f, STREET_END = 128f, YARD = 40f, SOUTH = -305f, NORTH = 12f;
    // the lighthouse's foot
    static final float LIGHT_X = 178f, LIGHT_Z = -92f;

    /** Where the shore stops being straight and the cape begins (see Cape). */
    static final float CAPE = -311f;

    private Land() { }

    /** Whether a place is on the cape. */
    static boolean cape(float x, float z) { return x < CAPE && x > Cape.FAR && z > Cape.SOUTH && z < (x > Cape.INNER ? Cape.COAST : Cape.NORTH - 0.1f); }

    /** How far out the headland's foot is from its middle, that way round. */
    static float headR(double a) {
        return (float) (HEAD_R * (1 + 0.13 * Math.sin(2 * a + 0.6) + 0.085 * Math.sin(3 * a + 2.1)
                + 0.05 * Math.sin(5 * a + 0.4) + 0.028 * Math.sin(9 * a + 1.0) + 0.014 * Math.sin(17 * a)));
    }

    /** How far inside the headland's edge (x, z) is, meters; under 0, outside. */
    static float inHead(float x, float z) {
        float dx = x - HEAD_X, dz = z - HEAD_Z;
        return headR(Math.atan2(dz, dx)) - (float) Math.sqrt(dx * dx + dz * dz);
    }

    /** The headland's top. */
    static float headTop(float x, float z) {
        float in = Math.max(inHead(x, z), 0f);
        float h = HEAD_TOP + 5f * Noise.fbm(x / 46f, 2.2f, z / 46f, 3) + 1.2f * Noise.fbm(x / 9f, 5.5f, z / 9f, 2);
        // rounded off toward the edge; lower toward the town
        h -= 3.6f * (float) Math.exp(-in / 5f);
        h -= 13f * Noise.step(-120f, 20f, z);
        float dx = x - LIGHT_X, dz = z - LIGHT_Z;
        float flat = 1f - Noise.step(7f, 17f, (float) Math.sqrt(dx * dx + dz * dz));
        return Noise.mix(h, lightFoot(), flat);
    }

    static float lightFoot() { return 33.4f; }

    /** Where the water's edge is along the shore. */
    static float edge(float x) {
        return -50f + 5f * M4.sin(x / 47f + 0.7f) + 2.4f * M4.sin(x / 19f);
    }

    /** The bare ground: sand, the sea's bed, the headland's top; not the street, which is built. */
    static float ground(float x, float z) { return cape(x, z) ? Cape.y(x, z) : beach(x, z); }

    /** The same along the town's own shore, straight on however far. */
    static float beach(float x, float z) {
        float e = edge(x);
        float out = e - z;                                  // meters out to sea from the water's edge
        float h;
        if (out < 0f) {
            float up = Math.min(-out, 60f);
            h = 0.045f * up + 0.0011f * up * up;
            // a berm of dry sand, and the wind's work on it
            h += (0.16f * Noise.fbm(x / 7f, 0.3f, z / 7f, 3) + 0.05f * Noise.fbm(x / 1.7f, 0.8f, z / 1.7f, 2)) * Noise.step(3f, 14f, up);
        } else {
            h = -0.055f * out - 0.9f * Noise.step(8f, 34f, out) - 5.5f * Noise.step(30f, 120f, out);
            h += 0.35f * Noise.fbm(x / 11f, 1.3f, z / 11f, 3) * Noise.step(4f, 20f, out);
        }
        if (z > PARAPET + 0.2f) h = Math.min(h, STREET - 0.8f);
        // toward the headland: fallen rock at its foot
        float in = inHead(x, z);
        if (in > -26f) {
            float near = Noise.step(-22f, -1f, in);
            h += near * (1.1f * Noise.ridge(x / 5f, 0.4f, z / 5f, 3) - 0.25f);
            if (in > 1.5f) h = headTop(x, z);
        }
        return h;
    }

    /** The top of what one drives on: the ground, the slipway, the street. */
    static float drive(float x, float z) {
        if (cape(x, z)) return Cape.y(x, z);
        if (z > PARAPET && (x < STREET_END || z > 200f)) {
            if (Math.abs(x) < SLIP && z < SLIP_TOP) return slip(z);
            return z > 4f ? Ways.top(x, z) : z > -ROAD ? STREET : WALK;
        }
        float g = ground(x, z);
        if (Math.abs(x) < SLIP && z > SLIP_END) return Math.max(g, slip(z));
        return g;
    }

    /** Whether the pier's deck is over (or under) a place. */
    static boolean onPier(float x, float z) { return Math.abs(x - PIER_X) < PIER_HALF + 0.1f && z < PARAPET + 0.3f && z > PIER_END - 0.1f; }

    /** The pier's deck: from the promenade down a gentle ramp, then level. */
    static float pier(float z) {
        return PIER_Y + (WALK - PIER_Y) * Math.max(0f, Math.min(1f, (z - PARAPET + 11f) / 11f));
    }

    /** The slipway's stone. */
    static float slip(float z) {
        // down at an even slope to the sand, then laid along it out under the water, the bend eased
        float a = WALK - 0.172f * (SLIP_TOP - z), b = 0.5f - 0.066f * (-40f - z), d = a - b, k = 0.35f;
        return b + 0.5f * (d + (float) Math.sqrt(d * d + k * k)) - 0.02f;
    }

    /** How much of their height the long waves keep over water so deep. */
    static float swell(float depth) {
        return 0.12f + 0.88f * Noise.step(0.2f, 7f, depth);
    }
}
