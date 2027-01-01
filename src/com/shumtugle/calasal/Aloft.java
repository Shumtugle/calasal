package com.shumtugle.calasal;

/**
 * What tells one how high one stands, all that can be set of it in one place: the wind where a place
 * is open, a haze toward what lies below, the gulls (see there), and loose bits of tile on the eaves
 * that may be pushed off. They fall as things do, and the knock comes up when it has had the time to.
 */
final class Aloft {
    /** All of it on or off, for whoever compares. */
    static boolean on = true;
    /** The haze for each meter down, over the one there is for each meter off. */
    static final float HAZE = 0.0055f;
    /** Gulls that go about the town, and over the sea; how near one may come to one that sits; how high over the ground is clear of any roof; how far off a cry is heard. */
    static final int IN_TOWN = 5, AT_SEA = 4;
    static final float SHY = 7f, CLEAR = 30f, HEARD = 110f;
    /** What those over the sea go round: x, z, how widely, how high. */
    static final float[][] ROUNDS = {{-78f, -120f, 34f, 13f}, {-190f, -75f, 36f, 15f}, {30f, -45f, 36f, 12f}, {-78f, -150f, 46f, 20f}};
    /** The wind: how strong at the most; how far down it must go all round for that. */
    static final float WIND = 1f, DROP = 13f;
    /** A loose bit: how fast it is pushed off; what pulls it; how much it bounces; how far off its knock is heard; how fast sound goes; how long till there is another. */
    static final float PUSH = 1.7f, PULL = 9.81f, BOUNCE = 0.27f, KNOCK = 130f, SOUND = 343f, ANEW = 45f, SIZE = 0.05f;

    private final World w;

    Aloft(World w) { this.w = w; }

    // ---- the wind ----

    /** How much of it there is here, 0 to 1. */
    float wind;
    private final float[] open = new float[6];
    private float down, ask;
    private int turn;

    private void feel(float dt) {
        ask -= dt;
        if (ask <= 0f) {
            // one way at a time: how far it is free, how far down it is out there
            ask = 0.06f;
            turn = (turn + 1) % open.length;
            float a = 1.0472f * turn, s = M4.sin(a), c = M4.cos(a), y = w.y + 2f;
            open[turn] = Solid.open(w.x, y, w.z, w.x + 14f * s, y, w.z + 14f * c, 0.1f);
            float d = Math.max(0f, w.y - Math.max(0f, Solid.floor(w.x + 11f * s, w.z + 11f * c, w.y + 1f)));
            down += (Math.min(d, 25f) - down) * 0.25f;
        }
        float o = 0f;
        for (float f : open) o += f / open.length;
        float want = on && w.foot && !w.dream.on ? WIND * o * o * Noise.step(1.5f, DROP, down) : 0f;
        wind += (want - wind) * Math.min(1f, dt * 1.6f);
    }

    // ---- the loose bits ----

    /** One on the eaves: where; which way is out; whether it lies there. */
    static final class Bit {
        final float x, y, z, ox, oz;
        float gone;

        Bit(float x, float y, float z, float ox, float oz) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.ox = ox;
            this.oz = oz;
        }
    }

    Bit[] bits = {};
    private boolean made;
    /** The one that falls, or has: where; how it turns; how long it has been about. */
    float x, y, z, spin;
    boolean falls, lies;
    private float vx, vy, vz, lain, went;
    private Bit pushed, going;
    /** What is on its way to the ear: when it will be there, how loud. */
    private final float[] due = new float[6], hard = new float[6];
    /** How many knocks were heard; the last one's loudness, and whether it fell into water. */
    int knocks;
    float knock;
    boolean wet;

    /** One to be pushed, close by: its place, into o; nobody may be walking under it. */
    Bit near(float[] o) {
        if (!on || falls) return null;
        Bit best = null;
        float least = 2.6f * 2.6f;
        for (Bit b : bits) {
            float dx = b.x - w.x, dz = b.z - w.z, d = dx * dx + dz * dz;
            if (b.gone > 0f || d > least || Math.abs(b.y - w.y) > 1.6f) continue;
            least = d;
            best = b;
        }
        if (best == null || walked(best)) return null;
        o[0] = best.x;
        o[1] = best.y + 1.15f;
        o[2] = best.z;
        return best;
    }

    /** Whether somebody is about where it would come down. */
    private boolean walked(Bit b) {
        float lx = b.x + b.ox * 3.4f, lz = b.z + b.oz * 3.4f;
        if (w.crowd != null) for (Crowd.One o : w.crowd.all) if (!o.f.gone && Math.abs(o.f.x - lx) < 4.5f && Math.abs(o.f.z - lz) < 4.5f) return true;
        return w.cars != null && w.cars.within(lx, Solid.floor(lx, lz, b.y - 3f) + 0.8f, lz, 2.5f);
    }

    /** Gone up to, to be pushed. */
    void toward(Bit b) {
        going = b;
        w.feet.lead(new float[][]{{b.x - 0.95f * b.ox, b.z - 0.95f * b.oz}});
    }

    private void push(Bit b) {
        pushed = b;
        b.gone = ANEW;
        x = b.x;
        y = b.y + SIZE;
        z = b.z;
        vx = b.ox * PUSH;
        vz = b.oz * PUSH;
        vy = 0.5f;
        falls = true;
        lies = false;
        went = 0f;
        w.feet.nod();
        w.hearts.add(300, 5);
        w.gulls.scare(x, y, z, 12f);
    }

    private void fall(float dt) {
        went += dt;
        vy -= PULL * dt;
        float px = x, py = y, pz = z;
        x += vx * dt;
        y += vy * dt;
        z += vz * dt;
        spin += dt * (4f + 2f * (float) Math.sqrt(vx * vx + vz * vz));
        float sea = w.water(x, z), l = Solid.floor(x, z, py + 0.02f) + SIZE;
        if (y < sea && sea > l - SIZE) {
            heard(0.7f, true);
            w.spray.burst(x, sea, z, 0.35f);
            falls = false;
            return;
        }
        if (Solid.inside(x, z, y + 0.06f, y + 0.08f, false)) {
            // a wall, a rail: back off it
            x = px;
            z = pz;
            vx *= -0.3f;
            vz *= -0.3f;
        }
        if (y > l) return;
        y = l;
        float v = -vy;
        if (v > 0.8f) {
            heard(Math.min(1f, v / 15f), false);
            for (int i = 0; i < Math.min(9f, v * 0.7f); i++) w.spray.kick(x, y, z, vx * 0.4f, vz * 0.4f, 0.05f + 0.006f * v);
            w.gulls.scare(x, y, z, 9f);
            if (went > 0.4f && v > 6f) w.log.say("a bit of tile down after " + Math.round(went * 100f) / 100f + " s, " + Math.round(v * 10f) / 10f + " m/s");
        }
        vy = v > 1.1f ? v * BOUNCE : 0f;
        vx *= 0.62f;
        vz *= 0.62f;
        // not straight up again: a thing with corners
        if (v > 3f) { float a = 6.28f * Noise.hash(Math.round(went * 1000f), 3, 5); vx += 0.05f * v * M4.cos(a); vz += 0.05f * v * M4.sin(a); }
        if (vy == 0f && vx * vx + vz * vz < 0.05f) { falls = false; lies = true; lain = 0f; }
    }

    private void heard(float much, boolean in) {
        float dx = x - w.eyeX, dy = y - w.eyeY, dz = z - w.eyeZ, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d > KNOCK) return;
        int k = 0;
        for (int i = 0; i < due.length; i++) if (due[i] <= 0f) { k = i; break; }
        due[k] = d / SOUND + 1e-4f;
        hard[k] = (in ? -1f : 1f) * much / (1f + d / 7f);
    }

    void update(float dt) {
        if (!made && Town.lots != null && w.shore != null) { made = true; bits = loose(); }
        feel(dt);
        for (int i = 0; i < due.length; i++) if (due[i] > 0f && (due[i] -= dt) <= 0f) { knock = Math.abs(hard[i]); wet = hard[i] < 0f; knocks++; }
        for (Bit b : bits) if (b.gone > 0f) {
            b.gone -= dt;
            // not before the eyes
            if (b.gone <= 0f && (Math.abs(b.x - w.eyeX) + Math.abs(b.z - w.eyeZ) < 14f || b == pushed && falls)) b.gone = 1f;
        }
        if (going != null) {
            float dx = going.x - w.x, dz = going.z - w.z;
            if (dx * dx + dz * dz < 1.45f * 1.45f) { push(going); going = null; } else if (!w.feet.led()) going = null;
        }
        if (falls) for (int i = 0; i < 3; i++) { if (falls) fall(dt / 3f); }
        if (lies && (lain += dt) > ANEW) lies = false;
    }

    // ---- where on the roofs ----

    private static Lot[] front() {
        java.util.ArrayList<Lot> l = new java.util.ArrayList<Lot>();
        for (Lot a : Town.lots) if (a.kind == Lot.STREET && !a.loft && a.storeys >= 4 && (a.line == Ways.BOULEVARD || a.line == Ways.AVENUE)) l.add(a);
        return l.toArray(new Lot[0]);
    }

    /** Bits of tile: on every other house along the boulevard, where the way down is free as far as the street. */
    static Bit[] loose() {
        java.util.ArrayList<Bit> o = new java.util.ArrayList<Bit>();
        int n = 0;
        for (Lot a : front()) {
            if (a.line != Ways.BOULEVARD || n++ % 2 != 0 || Ways.open(a.mx, a.mz) < 5f || Ways.open(a.wx(a.wide * 0.5f, 2f), a.wz(a.wide * 0.5f, 2f)) < 2f) continue;
            for (int i = 0; i < 7; i++) {
                float u = a.wide * (0.2f + 0.6f * ((i * 0.38f + 0.37f * (n % 5)) % 1f)), v = -0.34f, wx = a.wx(u, v), wz = a.wz(u, v), y = Solid.floor(wx, wz, 120f);
                if (y < a.floor + a.storeys * Town.STOREY - 0.5f || !clear(a, u, v, y)) continue;
                o.add(new Bit(wx, y, wz, M4.sin(a.yaw), -M4.cos(a.yaw)));
                break;
            }
        }
        return o.toArray(new Bit[0]);
    }

    /** Whether one pushed off there falls past all balconies. */
    private static boolean clear(Lot a, float u, float v, float y) {
        float t = 0.05f;
        for (; t < 3f; t += 0.03f) {
            float q = v - PUSH * t, h = y + 0.05f + 0.5f * t - 0.5f * PULL * t * t, wx = a.wx(u, q), wz = a.wz(u, q), f = Solid.floor(wx, wz, h + 0.3f);
            if (h < f + 0.05f && t > 0.3f) return f < a.floor + 1.2f;
        }
        return false;
    }

    /** Where gulls sit: the edge of a roof over the street, the rail of the terrace, the boards at the pier's end: x, y, z; the way out from there; the street it is on. */
    static java.util.ArrayList<float[]> perches() {
        java.util.ArrayList<float[]> o = new java.util.ArrayList<float[]>();
        int n = 0;
        for (Lot a : front()) if (n++ % 3 == 1) {
            // two together, or one alone
            for (int k = 0; k < 1 + n / 3 % 2; k++) perch(o, a, a.wide * (0.16f + 0.1f * (n % 3)) + 0.55f * k, -0.30f);
        }
        if (Loft.lot != null) {
            Lot b = Loft.base;
            for (float u : new float[]{5.6f, 18.4f}) perch(o, b, u, 0.09f);
        }
        return o;
    }

    private static void perch(java.util.ArrayList<float[]> o, Lot a, float u, float v) {
        float x = a.wx(u, v), z = a.wz(u, v), y = Solid.floor(x, z, 120f);
        if (y < a.floor + 9f) return;
        float[] s = new float[1];
        int line = Ways.BOULEVARD;
        float best = 1e9f;
        for (int l : STREETS) { float d = Ways.from(l, x, z, s); if (d < best) { best = d; line = l; } }
        if (best < 16f) o.add(new float[]{x, y, z, M4.sin(a.yaw), -M4.cos(a.yaw), line});
    }

    private static final int[] STREETS = {Ways.BOULEVARD, Ways.AVENUE};

    /** A bit broken off a round tile: bent across, thick as a finger, no straight side to it but one. */
    static Mesh tile() {
        Mesh m = new Mesh();
        m.of(Mesh.PLASTER, 0xD27A4E, 0.9f, Mesh.CLOTH);
        float[] z0 = {-0.11f, -0.13f, -0.10f, -0.125f, -0.085f}, z1 = {0.05f, 0.10f, 0.13f, 0.115f, 0.14f};
        int n = z0.length - 1;
        float[][] p = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float a = -0.95f + 1.9f * i / n;
            p[i] = new float[]{0.105f * M4.sin(a), 0.105f * M4.cos(a) - 0.085f, 0.085f * M4.sin(a), 0.085f * M4.cos(a) - 0.085f, z0[i], z1[i]};
        }
        for (int i = 0; i < n; i++) {
            float[] a = p[i], b = p[i + 1];
            m.quad(a[0], a[1], a[5], b[0], b[1], b[5], b[0], b[1], b[4], a[0], a[1], a[4]);
            m.quad(b[2], b[3], b[5], a[2], a[3], a[5], a[2], a[3], a[4], b[2], b[3], b[4]);
            m.quad(a[2], a[3], a[5], b[2], b[3], b[5], b[0], b[1], b[5], a[0], a[1], a[5]);
            m.quad(b[2], b[3], b[4], a[2], a[3], a[4], a[0], a[1], a[4], b[0], b[1], b[4]);
        }
        float[] a = p[0], b = p[n];
        m.quad(a[2], a[3], a[4], a[2], a[3], a[5], a[0], a[1], a[5], a[0], a[1], a[4]);
        m.quad(b[2], b[3], b[5], b[2], b[3], b[4], b[0], b[1], b[4], b[0], b[1], b[5]);
        return m.trim();
    }
}
