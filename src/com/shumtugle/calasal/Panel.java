package com.shumtugle.calasal;

import java.util.Random;

/**
 * A board of fuses opened up: a square of pieces of wire, each a straight, a corner, a branch of
 * three or an end; the feed in the middle. A touch turns one a quarter round. The current runs from
 * the feed through every two whose wires meet, and what it reaches glows. It is mended when it
 * reaches all of them: then the wiring is one tree, without a loop and without a loose end. Three of
 * the ends are lamps; those alone are not enough, and while they burn and something is still dead,
 * the dead pieces pulse. Every board is new: grown at random as such a tree, then each piece turned.
 * Nothing here knows of the world or of how it is drawn.
 */
final class Panel {
    static final int SIDE = 5, LAMPS = 3;
    private static final int COUNT = SIDE * SIDE;
    /** What a piece may be, by its wires as it is made: an end, a straight, a corner, a branch. */
    static final int END = 0, STRAIGHT = 1, CORNER = 2, BRANCH = 3;
    private static final int[] MADE = {1, 1 | 4, 1 | 2, 1 | 2 | 8};

    /** Each one's wires now, a bit each: up, right, down, left; row after row from the top. */
    final int[] wires = new int[COUNT];
    private final int[] grown = new int[COUNT];
    final boolean[] lamp = new boolean[COUNT], live = new boolean[COUNT];
    /** What each is; how many quarters it has been turned in all, and how many it is seen to be. */
    final int[] kind = new int[COUNT], quarters = new int[COUNT];
    final float[] seen = new float[COUNT];
    final int feed = COUNT / 2;
    /** The current reaches all of them; how many of the lamps burn. */
    boolean whole;
    int burning;
    /** How many times one was touched. */
    int turns;

    Panel(long seed) {
        Random r = new Random(seed);
        grow(r);
        System.arraycopy(wires, 0, grown, 0, COUNT);
        int[] ends = new int[COUNT];
        int m = 0;
        for (int i = 0; i < COUNT; i++) if (i != feed && Integer.bitCount(wires[i]) == 1) ends[m++] = i;
        for (int k = 0; k < LAMPS && m > 0; k++) {
            int j = r.nextInt(m);
            lamp[ends[j]] = true;
            ends[j] = ends[--m];
        }
        do {
            for (int i = 0; i < COUNT; i++) for (int k = r.nextInt(4); k > 0; k--) wires[i] = turned(wires[i]);
            runs();
        } while (whole);
        for (int i = 0; i < COUNT; i++) {
            int n = Integer.bitCount(wires[i]);
            kind[i] = n == 1 ? END : n == 3 ? BRANCH : wires[i] == 5 || wires[i] == 10 ? STRAIGHT : CORNER;
            for (int a = MADE[kind[i]]; a != wires[i]; a = turned(a)) quarters[i]++;
            seen[i] = quarters[i];
        }
    }

    /** Out from the feed, always from one that is in the tree to a neighbour that is not yet; none gets four. */
    private void grow(Random r) {
        boolean[] in = new boolean[COUNT];
        int[] ways = new int[COUNT * 4];
        in[feed] = true;
        for (int n = 1; n < COUNT; ) {
            int m = 0;
            for (int i = 0; i < COUNT; i++) {
                if (!in[i] || Integer.bitCount(wires[i]) >= 3) continue;
                for (int d = 0; d < 4; d++) { int j = next(i, d); if (j >= 0 && !in[j]) ways[m++] = i * 4 + d; }
            }
            if (m == 0) {
                // shut in by those of three: from the beginning
                java.util.Arrays.fill(wires, 0);
                java.util.Arrays.fill(in, false);
                in[feed] = true;
                n = 1;
                continue;
            }
            int e = ways[r.nextInt(m)], i = e / 4, d = e % 4, j = next(i, d);
            wires[i] |= 1 << d;
            wires[j] |= 1 << (d + 2) % 4;
            in[j] = true;
            n++;
        }
    }

    /** The one beside it that way: 0 up, 1 right, 2 down, 3 left; -1, past the edge. */
    private static int next(int i, int d) {
        int y = i / SIDE - (d == 0 ? 1 : 0) + (d == 2 ? 1 : 0), x = i % SIDE + (d == 1 ? 1 : 0) - (d == 3 ? 1 : 0);
        return y < 0 || x < 0 || y >= SIDE || x >= SIDE ? -1 : y * SIDE + x;
    }

    /** Wires turned a quarter, as a clock goes. */
    static int turned(int w) { return (w << 1 | w >> 3) & 15; }

    private void runs() {
        java.util.Arrays.fill(live, false);
        int[] q = new int[COUNT];
        int head = 0, tail = 0;
        q[tail++] = feed;
        live[feed] = true;
        while (head < tail) {
            int i = q[head++];
            for (int d = 0; d < 4; d++) {
                int j = (wires[i] & 1 << d) == 0 ? -1 : next(i, d);
                if (j < 0 || live[j] || (wires[j] & 1 << (d + 2) % 4) == 0) continue;
                live[j] = true;
                q[tail++] = j;
            }
        }
        whole = tail == COUNT;
        burning = 0;
        for (int i = 0; i < COUNT; i++) if (lamp[i] && live[i]) burning++;
    }

    /** Every lamp burns, and still it is not whole. */
    boolean nearly() { return !whole && burning == LAMPS; }

    /** One touched: a quarter round. */
    void turn(int i) {
        wires[i] = turned(wires[i]);
        quarters[i]++;
        turns++;
        runs();
    }

    /** How many turns one of them still wants; 0, it is as it was made. */
    int wants(int i) {
        int n = 0;
        for (int a = wires[i]; a != grown[i]; a = turned(a)) n++;
        return n;
    }

    /** All of it put right, as it was made. */
    void mend() {
        for (int i = 0; i < COUNT; i++) for (int n = wants(i); n > 0; n--) { wires[i] = turned(wires[i]); quarters[i]++; }
        runs();
    }

    void update(float dt) { for (int i = 0; i < COUNT; i++) seen[i] += (quarters[i] - seen[i]) * Math.min(1f, dt * 16f); }
}
