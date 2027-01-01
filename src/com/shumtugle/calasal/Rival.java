package com.shumtugle.calasal;

/**
 * The black one, on the ice whenever the town wants nothing. Alone it goes round and round; when
 * somebody comes up to the gate it draws back to the far half and waits there, facing them. It is
 * large and calm, and not the same from one game to the next: now half asleep, now wide awake; it sees the puck as late as a hand of flesh would, holds its
 * mallet up a moment before it strikes, and does not reckon with the boards, so that a puck off
 * them finds it on the wrong foot. Behind, it wakes up a little; ahead, it takes its time.
 */
final class Rival {
    private static final float B = Rink.B, L = Rink.L, MR = Rink.MR, PR = Rink.PR, HOME = L - 0.22f, GATHER = 10f;
    private final World w;
    private final Rink r;
    /** Where on the ice, how fast; and so within one frame's small steps. */
    float x, z = HOME, vx, vz;
    /** How it stands (see Rink). */
    float yaw, low = 0.3f, stroke = 9f;
    private float lean, reach, strides, round, lifted, up;
    // where it means to go, how fast; when it looks again; how far wrong it is this time, where it aims, how long it has held its mallet up
    private float tx, tz = HOME, haste, think, wrong, aim, held, stuck;
    private boolean bank;
    /** How easy it takes it, 0 to 1: for this game, by lot; and now, by who is ahead. */
    float level = 0.50f;
    private float ease = 0.50f;
    private static final float[] LEVELS = {0.08f, 0.27f, 0.46f, 0.65f, 0.92f};
    /** The lot; the robots bring their own. */
    java.util.Random lot = new java.util.Random();
    // the puck as it was, a frame each
    private static final int N = 64;
    private final float[][] was = new float[N][5];
    private int head;
    private float now;
    private final java.util.Random chance = new java.util.Random(7);

    Rival(World w, Rink r) {
        this.w = w;
        this.r = r;
        draws();
    }

    /** Whether it is on the ice: not before it was caught and has cooled down, and not while there is work. */
    boolean here() { return w.hunt.done && !w.busy() && !(r.called && w.comic.live < 2); }

    void sets(float a, float b) {
        x = tx = a;
        z = tz = b;
        vx = vz = 0f;
        round = 0.5f;
    }

    /** Another game: as it will be this time, never as it just was. */
    void draws() {
        float was = level;
        while (level == was) level = LEVELS[lot.nextInt(LEVELS.length)];
    }

    /** The puck comes down anew. */
    void fresh() {
        for (float[] q : was) q[4] = -99f;
        think = held = stuck = 0f;
        aim();
    }

    private void aim() {
        aim = (chance.nextFloat() - 0.5f) * 2f * Rink.GOAL * (0.55f + 0.75f * ease);
        bank = chance.nextFloat() < 0.25f;
        wrong = (chance.nextFloat() - 0.5f) * 2f * (0.045f + 0.095f * ease);
    }

    private static float mix(float a, float b, float k) { return a + (b - a) * k; }

    /** What it wants in this frame; its way, not yet gone. */
    void mind(float dt) {
        now += dt;
        stroke += dt;
        ease = Math.max(0f, Math.min(1f, level + 0.10f * (r.theirs - r.mine)));
        if (!r.on) {
            float gx = Rink.x(Rink.GATE_X, -L) - w.x, gz = Rink.z(Rink.GATE_X, -L) - w.z;
            if (w.foot && Arena.in(w.x, w.y, w.z) && !(r.called && w.comic.live == 2) && gx * gx + gz * gz < 7f * 7f) { tx = 0f; tz = HOME; haste = 0.55f; }
            else {
                // round and round, a little differently each time
                round += dt * 0.55f;
                tx = 0.33f * M4.sin(round) + 0.05f * M4.sin(round * 0.37f);
                tz = 0.62f * M4.cos(round) + 0.08f * M4.sin(round * 0.53f);
                haste = 0.5f;
            }
        } else {
            head = (head + 1) % N;
            float[] q = was[head];
            q[0] = r.px;
            q[1] = r.pz;
            q[2] = r.vx;
            q[3] = r.vz;
            q[4] = r.live ? now : -99f;
            if ((think -= dt) <= 0f) {
                think = 0.07f + 0.05f * chance.nextFloat();
                play();
            }
            held += dt;
        }
        float ax = tx - x, az = tz - z, d = (float) Math.sqrt(ax * ax + az * az), want = Math.min(haste, d * 9f);
        ax = d > 1e-5f ? ax / d * want - vx : -vx;
        az = d > 1e-5f ? az / d * want - vz : -vz;
        d = (float) Math.sqrt(ax * ax + az * az);
        float most = (r.on ? GATHER : 2.5f) * dt;
        if (d > most) { ax *= most / d; az *= most / d; }
        vx += ax;
        vz += az;
    }

    /** Kept on its own half; let back to it, if it is off it. */
    void keep(float[] at) {
        Rink.clamp(at[0], at[1], at);
        if (r.on && at[1] < MR) at[1] = Math.max(at[1], Math.min(MR, z));
    }

    private void play() {
        // the puck as it was a moment ago
        float late = mix(0.07f, 0.38f, ease);
        float[] q = null;
        for (int i = 0; i < N; i++) {
            float[] a = was[(head - i + N) % N];
            if (a[4] < 0f) break;
            q = a;
            if (now - a[4] >= late) break;
        }
        lifted = 0f;
        haste = mix(2.9f, 1.0f, ease);
        if (q == null) { home(0f); return; }
        float px = q[0], pz = q[1], pvx = q[2], pvz = q[3], v = (float) Math.sqrt(pvx * pvx + pvz * pvz);
        stuck = pz > 0f && v < 0.12f ? stuck + think : 0f;
        if (pz > -0.01f && (v < 0.75f || pvz < -0.2f)) {
            // its own to play: round behind it, the mallet up, and through it
            // wide awake, it looks where the other one stands, and plays beside that
            if (ease < 0.45f && held < 0.1f) aim = (r.mx > 0f ? -1f : 1f) * Rink.GOAL * (0.45f + 0.35f * ease);
            float gx = bank ? (px > 0f ? -1f : 1f) * 2f * (B - PR) - aim : aim, ux = px - gx, uz = pz + L, l = (float) Math.sqrt(ux * ux + uz * uz);
            ux /= l;
            uz /= l;
            float behind = (x - px) * ux + (z - pz) * uz, off = Math.abs((x - px) * uz - (z - pz) * ux);
            if (stuck > 2.6f) { to(px, pz); return; }
            if (behind > 0f && off < MR * 0.7f) {
                if (held < mix(0.03f, 0.42f, ease) && v < 0.5f) { lifted = 1f; to(px + ux * (PR + MR + 0.05f), pz + uz * (PR + MR + 0.05f)); return; }
                haste = mix(2.7f, 0.65f, ease);
                to(px - ux * 0.16f, pz - uz * 0.16f);
                return;
            }
            held = 0f;
            if (behind < 0f && off < PR + MR + 0.01f) to(px + (x > px ? 1f : -1f) * (PR + MR + 0.04f), pz + 0.04f);
            else to(px + ux * (PR + MR + 0.04f), pz + uz * (PR + MR + 0.04f));
        } else if (pvz > 0.05f) {
            // it comes: to where it would cross, were there no boards; awake, it knows of them
            float t = Math.max(0f, (HOME - pz) / pvz), c = px + pvx * t, m = B - PR;
            c = ease < 0.42f ? fold(c) : Math.max(-m, Math.min(m, c));
            if (pz > 0f && t < 0.22f) to(px + wrong, Math.max(pz + 0.02f, MR)); else to(Math.max(-0.30f, Math.min(0.30f, c + wrong)), HOME);
        } else {
            home(px);
            if (pz < 0f && pvz < -0.05f) aim();
        }
    }

    /** A place across the ice, folded back off the boards as the puck would be. */
    private static float fold(float a) {
        float m = B - PR, all = 4f * m, u = ((a + m) % all + all) % all;
        return u < 2f * m ? u - m : 3f * m - u;
    }

    private void home(float px) { to(px * 0.35f, HOME); }

    private void to(float a, float b) {
        tx = a;
        tz = b;
    }

    /** How it holds itself, after it has gone; as Freedie does, only heavier. */
    void stand(float dt) {
        float v = (float) Math.sqrt(vx * vx + vz * vz), dx = r.px - x, dz = r.pz - z, mine = Arena.lot.yaw, want = yaw;
        if (r.on && r.goal >= 0f) want = Rink.way(r.mx - x, r.mz - z);
        else if (r.on && (r.live || r.high > 0f)) want = Rink.way(dx, dz);
        else if (!r.on && v < 0.12f) want = Rink.way(Rink.GATE_X - x, -L - z);
        else if (!r.on || v > 0.15f) want = Rink.way(vx, vz);
        yaw += (float) Math.IEEEremainder(want - yaw, 2 * Math.PI) * Math.min(1f, dt * (r.on ? 7f : 3f));
        float s = M4.sin(yaw - mine), c = M4.cos(yaw - mine);
        lean += (Math.max(-1f, Math.min(1f, (c * vx + s * vz) * 0.5f)) - lean) * Math.min(1f, dt * 7f);
        reach += (Math.max(-1f, Math.min(1f, (s * vx - c * vz) * 0.5f)) - lifted * 0.5f - reach) * Math.min(1f, dt * 8f);
        up += (lifted - up) * Math.min(1f, dt * (lifted > up ? 9f : 16f));
        low += ((r.on ? 0.55f + 0.35f * Math.min(1f, v) : 0.25f) - low) * Math.min(1f, dt * 4f);
        strides += dt * (0.4f + 1.3f * Math.min(1f, v * 0.6f)) * Math.min(1f, v * 2.5f);
    }

    void pose(Brum b, float dt) {
        float v = Math.min(1f, (float) Math.sqrt(vx * vx + vz * vz)), hit = Math.max(Rink.swing(stroke), 1.6f * up);
        Poses.skate(b.moves, 0.16f + 0.40f * low + 0.10f * reach, 0.28f + 0.42f * low, M4.sin(strides * 6.2832f) * v, lean, hit, b.q, b.p);
        b.hung(false, dt);
        b.done(Rink.x(x, z) - M4.sin(yaw) * 0.42f, Rink.top(), Rink.z(x, z) + M4.cos(yaw) * 0.42f, yaw, dt);
    }
}
