package com.shumtugle.calasal;

/** What is heard, made up sample by sample: the engine, the surf, the wind, water torn by the hull. */
final class Synth {
    static final int RATE = 44100;
    // what it is told of the ride
    volatile float rev = 0.15f, speed, afloat, shore = 0.5f, splash, storm, loud;
    /** How many of each there have been: a yap, a whine, thunder; where the last voice was, how loud. */
    volatile int yaps, whines, thunders, bells, clangs;
    /** Heard from inside: all of it far and dull. */
    /** Steam off hot stone in the wet. */
    volatile float hiss;
    volatile float inside, hum;
    /** A car going by: how near, on which side; how many times a horn was sounded. */
    volatile float road, roadPan;
    volatile int horns;
    volatile float pan, near;
    private float r = 0.15f, v, a, s = 0.5f, p, st, l;
    private double turn, half, slow1, slow2;
    private float b0, b1, b2, low1, low2, hiss1, hiss2, eng1, eng2, rush1, rush2, wind1, wind2;
    private int yapped, whined, thundered, voice = -1;
    private float va, vl, vr, f1a, f1b, f2a, f2b, th = 9f, tl1, tl2, tl3, drops;
    private double vp;
    private int seed = 12345;

    /** A small dog's voice: a buzz whose pitch leaps up and falls, through a throat of two hollows. */
    private float dog(float w) {
        if (yaps != yapped) { yapped = yaps; start(0); }
        if (whines != whined) { whined = whines; start(1); }
        if (voice < 0) return 0f;
        va += 1f / RATE;
        float len = voice == 0 ? 0.17f : 0.55f, u = va / len;
        if (u >= 1f) { voice = -1; return 0f; }
        float f = voice == 0 ? 560f + 620f * M4.sin(3.1416f * (float) Math.pow(u, 0.6)) : 880f + 420f * M4.sin(3.1416f * u) + 24f * M4.sin(va * 190f);
        vp += f / RATE;
        vp -= Math.floor(vp);
        float p = (float) vp, buzz = voice == 0 ? 1f - 2f * p + 0.35f * w : 0.8f * M4.sin(6.2832f * p) + 0.25f * M4.sin(12.566f * p) + 0.06f * w;
        float e = Math.min(1f, va / (voice == 0 ? 0.008f : 0.07f)) * (voice == 0 ? (float) Math.pow(1f - u, 1.3) : (float) Math.sqrt(1f - u) * 0.45f);
        // the hollows: the mouth opens and shuts
        float open = M4.sin(3.1416f * u), c1 = 2f * M4.sin(3.1416f * (900f + 700f * open) / RATE), c2 = 2f * M4.sin(3.1416f * (2300f + 500f * open) / RATE);
        f1a += c1 * (buzz - f1b - 0.22f * f1a);
        f1b += c1 * f1a;
        f2a += c2 * (buzz - f2b - 0.25f * f2a);
        f2b += c2 * f2a;
        return (f1a * 0.30f + f2a * 0.16f + buzz * 0.05f) * e;
    }

    // the bell of the old town: what sounds in it, how loud, how long
    private static final float[] TONE = {0.5f, 1f, 1.19f, 1.5f, 2f, 2.52f, 3.01f, 4.1f}, WEIGHT = {0.8f, 1f, 0.7f, 0.45f, 0.75f, 0.35f, 0.25f, 0.15f}, HOLD = {5.5f, 4f, 3f, 2.4f, 1.8f, 1.1f, 0.8f, 0.45f};
    private int rung;
    private float bt = 99f, in1, in2, near1 = 1f;
    private final double[] ring = new double[8];
    private final float[] swing = new float[8];

    private int clanged;
    private float ct = 9f;

    /** A hand of stone on an iron rail: short, high, dull at the end. */
    private float clang(float w) {
        if (clangs != clanged) {
            clanged = clangs;
            ct = 0f;
        }
        if (ct > 0.6f) return 0f;
        ct += 1f / RATE;
        float a = (float) Math.exp(-ct * 13f), b = (float) Math.exp(-ct * 28f), t = ct * 6.2831853f;
        return Math.min(1f, ct / 0.0015f) * (0.060f * a * M4.sin(t * 713f) + 0.045f * a * M4.sin(t * 1874f) + 0.035f * b * M4.sin(t * 3190f) + 0.05f * w * (float) Math.exp(-ct * 90f));
    }

    private float rm, rl, rn1, rn2, ht = 9f;
    private double ra;
    private int honked;

    /** A car: its motor's beat, the tyres on the road, wet or dry. */
    private float car(float w) {
        rm += (road - rm) * 0.0006f;
        if (rm < 0.003f) return 0f;
        rl += (rm - rl) * 0.0002f;
        ra += (31.0 + 24.0 * rm) / RATE;
        float t = (float) (ra - Math.floor(ra)) * 6.2831853f, beat = M4.sin(t) * 0.5f + M4.sin(2f * t + 0.8f) * 0.32f + M4.sin(4f * t + 0.3f) * 0.14f;
        rn1 += (w - rn1) * 0.09f;
        rn2 += (rn1 - rn2) * 0.02f;
        return rm * (0.085f * beat + (rn1 - rn2) * (0.10f + 0.22f * st));
    }

    /** Its horn: two notes at once, short. */
    private float horn() {
        if (horns != honked) {
            honked = horns;
            ht = 0f;
        }
        if (ht > 0.42f) return 0f;
        ht += 1f / RATE;
        float e = Math.min(1f, ht / 0.012f) * Math.min(1f, (0.42f - ht) / 0.05f), a = 0f;
        for (int k = 1; k < 6; k += 2) a += (M4.sin(6.2831853f * ((370f * k * ht) % 1f)) + M4.sin(6.2831853f * ((466f * k * ht) % 1f))) / k;
        return 0.05f * e * a * (0.35f + 0.65f * Math.min(1f, rl * 1.6f));
    }

    /** The ice hall: how much one is in it; strokes on the puck, the puck on the boards, pucks come down, goals, and how hard the last; feet and puck going over the ice. */
    volatile float hall, knock, bump, glide, slip;
    /** Whether a machine runs under the floor of that hall. */
    volatile float cold = 1f;
    /** Those on the benches there: how many of them, 0 to 1, how loud. */
    volatile float people, cheer;
    volatile int knocks, bumps, falls, goals;
    private int knocked, bumped, dropped, netted;
    private float hl, pt = 9f, kh, mt = 9f, mh, nt = 9f, gl, sl, g1, g2, g3, s1, s2, k1, k2, hum1, hum2;
    private Echo echo;

    /** All that sounds on the ice, dry, as it is close by. */
    private float pl, cl2, m1, m2, m3, m4, mw, palms, pv1, pv2, pd1, pd2, roar1, roar2, palmAt;

    /** People on benches: a murmur without words that swells and sinks; at a goal hands, many and not together, and a breath of voices. */
    private float benches(float w, float w2) {
        pl += (people - pl) * 0.00005f;
        cl2 += (Math.min(1.3f, cheer) - cl2) * (cheer > cl2 ? 0.0009f : 0.00008f);
        if (pl < 0.01f) return 0f;
        // voices lie between 250 and 900: noise through two soft bands that wander
        mw += 0.37f / RATE;
        if (mw > 1f) mw -= 1f;
        float wander = M4.sin(6.2831853f * mw), f1 = 0.055f + 0.012f * wander, f2 = 0.10f - 0.02f * wander;
        m1 += f1 * m2;
        m2 += f1 * (w - m1 - 0.55f * m2);
        m3 += f2 * m4;
        m4 += f2 * (w2 - m3 - 0.60f * m4);
        float o = (m2 * 0.080f + m4 * 0.050f) * pl * (0.75f + 0.25f * M4.sin(6.2831853f * mw * 3f));
        if (cl2 < 0.02f) return o;
        // a breath: the same, higher and wide open
        roar1 += 0.085f * roar2;
        roar2 += 0.085f * (w - roar1 - 0.38f * roar2);
        o += roar2 * 0.19f * cl2 * cl2 * pl;
        // hands: each clap a short knock of air, no two alike
        palmAt -= 1f / RATE;
        if (palmAt <= 0f) {
            palmAt = (0.006f + 0.030f * Math.abs(w2)) / Math.max(0.15f, cl2 * pl);
            palms = 0.35f + 0.65f * Math.abs(w);
            pd1 = 0.13f + 0.09f * Math.abs(w2);
        }
        palms *= 0.9945f;
        pv1 += pd1 * pv2;
        pv2 += pd1 * (w * palms - pv1 - 0.5f * pv2);
        return o + pv2 * 0.72f * Math.min(1f, cl2) * pl;
    }

    /** A board of fuses: how many pieces were turned, how many switches fell, how many sparks jumped; how loud it hums. */
    volatile int clicks, clacks, sparks;
    volatile float mains;
    private int clicked, clacked, sparked;
    private float qt = 9f, lt = 9f, st9 = 9f, mn, q1, l1, s9, hz;

    private float board(float w, float w2) {
        if (clicks != clicked) { clicked = clicks; qt = 0f; }
        if (clacks != clacked) { clacked = clacks; lt = 0f; }
        if (sparks != sparked) { sparked = sparks; st9 = 0f; }
        mn += (mains - mn) * 0.0002f;
        float o = 0f;
        if (mn > 0.003f) {
            hz += 50f / RATE;
            hz -= (int) hz;
            float a = 6.2831853f * hz;
            o += mn * (0.020f * M4.sin(2f * a) + 0.012f * M4.sin(4f * a + 0.7f) + 0.007f * M4.sin(6f * a + 1.9f));
        }
        if (qt < 0.12f) {
            // clay on brass: a small dry tick, and its second half
            qt += 1f / RATE;
            q1 += (w - q1) * 0.6f;
            float b = qt - 0.045f;
            o += 0.30f * (float) Math.exp(-qt * 190f) * (q1 + 0.8f * M4.sin(qt * 6.2832f * 2150f));
            if (b > 0f) o += 0.22f * (float) Math.exp(-b * 150f) * (q1 * 0.7f + 0.9f * M4.sin(b * 6.2832f * 1420f));
        }
        if (lt < 0.9f) {
            // a great switch goes home: iron on iron, and the steel of the box after it
            lt += 1f / RATE;
            l1 += (w2 - l1) * 0.22f;
            float t = lt * 6.2832f;
            o += Math.min(1f, lt / 0.0008f) * (1.0f * l1 * (float) Math.exp(-lt * 55f) + 0.50f * M4.sin(t * 118f) * (float) Math.exp(-lt * 17f) + 0.26f * M4.sin(t * 463f) * (float) Math.exp(-lt * 24f) + 0.12f * M4.sin(t * 1287f) * (float) Math.exp(-lt * 31f));
        }
        if (st9 < 0.35f) {
            st9 += 1f / RATE;
            s9 = Math.abs(w) > 0.93f ? w : s9 * 0.80f;
            o += 0.42f * s9 * (float) Math.exp(-st9 * 14f) * (0.55f + 0.45f * M4.sin(st9 * 6.2832f * 100f));
        }
        return o;
    }

    private float ice(float w, float w2) {
        if (knocks != knocked) { knocked = knocks; pt = 0f; kh = knock; }
        if (bumps != bumped) { bumped = bumps; mt = 0f; mh = bump; }
        if (falls != dropped) { dropped = falls; mt = 0f; mh = 0.45f + 0.55f * bump; pt = 0f; kh = 0.35f * bump; }
        if (goals != netted) { netted = goals; nt = 0f; }
        float o = 0f;
        if (pt < 0.4f) {
            // wood on hard rubber: a clap, two short notes of an oaken head, higher the harder it is
            pt += 1f / RATE;
            float t = pt * 6.2831853f, up = 1f + 0.10f * kh;
            k1 += (w - k1) * 0.45f;
            o += kh * Math.min(1f, pt / 0.0006f) * (0.62f * M4.sin(t * 415f * up) * (float) Math.exp(-pt * 46f) + 0.42f * M4.sin(t * 1130f * up) * (float) Math.exp(-pt * 78f) + 0.20f * M4.sin(t * 2350f * up) * (float) Math.exp(-pt * 130f) + 0.55f * k1 * (float) Math.exp(-pt * 210f));
        }
        if (mt < 0.7f) {
            // the boards: planks that boom, and a rattle in them after a hard one
            mt += 1f / RATE;
            float t = mt * 6.2831853f;
            k2 += (w2 - k2) * 0.18f;
            o += mh * Math.min(1f, mt / 0.0012f) * (0.75f * M4.sin(t * 92f) * (float) Math.exp(-mt * 15f) + 0.50f * M4.sin(t * 171f) * (float) Math.exp(-mt * 23f) + 0.24f * M4.sin(t * 388f) * (float) Math.exp(-mt * 40f) + 1.1f * k2 * (float) Math.exp(-mt * 60f)
                    + 0.20f * mh * k2 * (0.5f + 0.5f * M4.sin(t * 27f)) * (float) Math.exp(-mt * 9f));
        }
        if (nt < 1.2f) {
            // the net: cord that takes it, a pipe that rings
            nt += 1f / RATE;
            float t = nt * 6.2831853f;
            o += Math.min(1f, nt / 0.002f) * (0.16f * M4.sin(t * 846f) * (float) Math.exp(-nt * 5f) + 0.10f * M4.sin(t * 1523f) * (float) Math.exp(-nt * 7f) + 0.05f * M4.sin(t * 2711f) * (float) Math.exp(-nt * 11f) + 0.35f * k2 * (float) Math.exp(-nt * 14f));
        }
        // stone feet shaving the ice: a hiss with a grain to it; the puck: a thin long breath
        gl += (glide - gl) * 0.0008f;
        sl += (slip - sl) * 0.0008f;
        g1 += (w - g1) * (0.30f + 0.25f * gl);
        g2 += (g1 - g2) * 0.09f;
        g3 += (Math.abs(w2) - g3) * 0.004f;
        o += (g1 - g2) * gl * gl * 0.30f * (0.4f + 1.1f * g3);
        s1 += (w2 - s1) * 0.16f;
        s2 += (s1 - s2) * 0.05f;
        o += (s1 - s2) * sl * 0.10f;
        return o;
    }

    /** The chase's music: how much of it; how near a fire burns, 0 to 1. */
    volatile float chase, fire;
    private Iron iron;
    private float cm, fm, fl, fp, fq;

    /** Metal while someone is run after; none of it is made while it is not heard. */
    private float drive() {
        cm += (chase - cm) * (chase > cm ? 0.00006f : 0.00002f);
        if (cm < 0.004f) { iron = null; return 0f; }
        if (iron == null) iron = new Iron(System.nanoTime());
        return iron.next() * cm;
    }

    /** Fire: a low flutter, and cracks in it. */
    private float burns(float w, float w2) {
        fm += (fire - fm) * 0.0003f;
        if (fm < 0.004f) return 0f;
        fl += (w - fl) * 0.018f;
        fq += (fl - fq) * 0.004f;
        fp = Math.abs(w2) > 0.9994f ? 1f : fp * 0.9965f;
        return fm * ((fl - fq) * 1.1f + w * fp * 0.22f);
    }

    /** How open and high it is here; how many cries of gulls, on which side, how near; knocks far down. */
    volatile float high, gullPan, gullNear, tap;
    volatile int cries, taps;
    volatile boolean wet;
    private float hg, g5, g6, g7, g8, ws1, ws2, roadLow;
    private double gust1, gust2, cryAt1;
    private int cried, tapped;
    private float cryT = 9f, cryL, cryR, cryUp, tapT = 9f, tapH, tk;
    private boolean tapWet;

    /** Wind over roofs: it has no note of its own, it comes and goes; where it is strong, something up there begins to sing. */
    private float aloft(float w) {
        hg += (high - hg) * 0.00003f;
        if (hg < 0.004f) return 0f;
        gust1 += 0.11 / RATE;
        if (gust1 >= 1) gust1 -= 1;
        gust2 += 0.037 / RATE;
        if (gust2 >= 1) gust2 -= 1;
        float e = 0.5f + 0.28f * M4.sin(6.2831853f * (float) gust1) + 0.22f * M4.sin(6.2831853f * (float) gust2 + 1f), cut = 0.016f + 0.050f * e * hg;
        g5 += (w - g5) * cut;
        g6 += (g5 - g6) * cut;
        g7 += (g6 - g7) * 0.0045f;
        ws1 += (0.072f + 0.014f * e) * ws2;
        ws2 += (0.072f + 0.014f * e) * (g5 - g7 - ws1 - 0.05f * ws2);
        return (g6 - g7) * hg * (0.5f + 1.3f * e) * 1.15f + ws2 * 0.020f * hg * hg * e * e;
    }

    /** A gull: a few cries one after another, each up and then long down, rough in the throat. */
    private float gull() {
        if (cries != cried) {
            cried = cries;
            cryT = 0f;
            float a = Math.max(-0.8f, Math.min(0.8f, gullPan));
            cryL = gullNear * (1f - 0.6f * a);
            cryR = gullNear * (1f + 0.6f * a);
            cryUp = 0.92f + 0.16f * Math.abs(noise());
        }
        if (cryT > 1.9f) return 0f;
        cryT += 1f / RATE;
        int k = (int) (cryT / 0.38f);
        float t = cryT - 0.38f * k, long1 = k == 0 ? 0.36f : 0.27f;
        if (k > 4 || t > long1) return 0f;
        float u = t / long1, f = cryUp * (760f + 560f * M4.sin(Math.min(1f, u * 3.2f) * 1.5708f) - 420f * u * u) * (1f - 0.03f * k);
        cryAt1 += f / RATE;
        if (cryAt1 >= 1) cryAt1 -= 1;
        float q = 6.2831853f * (float) cryAt1, e = Math.min(1f, t / 0.02f) * (1f - u) * (1f - u * u) * (1f - 0.15f * k);
        return e * (0.72f + 0.28f * M4.sin(6.2831853f * 74f * t)) * (0.55f * M4.sin(q) + 0.62f * M4.sin(2f * q + 0.4f) + 0.34f * M4.sin(3f * q + 1.1f) + 0.16f * M4.sin(4f * q)) * 0.20f;
    }

    /** A small hard thing on stone, far down; or into water. */
    private float taps(float w) {
        if (taps != tapped) { tapped = taps; tapT = 0f; tapH = tap; tapWet = wet; }
        if (tapT > 0.35f) return 0f;
        tapT += 1f / RATE;
        tk += (w - tk) * (tapWet ? 0.10f : 0.5f);
        float t = tapT * 6.2831853f;
        if (tapWet) return tapH * (0.5f * tk * (float) Math.exp(-tapT * 16f) + 0.25f * M4.sin(t * (420f + 900f * tapT)) * (float) Math.exp(-tapT * 22f)) * Math.min(1f, tapT / 0.004f);
        return 1.5f * tapH * (0.60f * M4.sin(t * 1720f) * (float) Math.exp(-tapT * 85f) + 0.40f * M4.sin(t * 2930f) * (float) Math.exp(-tapT * 120f) + 0.5f * tk * (float) Math.exp(-tapT * 190f));
    }

    /** The helicopter: how near, on which side; how many times paper rustled. */
    volatile float chop, chopPan;
    volatile int rustles;
    private float km, kn, ko, kl;
    private double kt, ku;
    private int rustled;
    private float pt9 = 9f, p91, p92;

    /** Its blades beat the air, the motors whine over them; far off only the beat is left. */
    private float blades(float w) {
        km += (chop - km) * 0.0002f;
        if (km < 0.003f) return 0f;
        kt += 14.6 / RATE;
        if (kt >= 1) kt -= 1;
        ku += 412.0 / RATE;
        if (ku >= 1) ku -= 1;
        float p = (float) kt, e = (float) Math.exp(-p * 9f) + 0.55f * (float) Math.exp(-((p + 0.5f) % 1f) * 9f);
        kn += (w - kn) * (0.03f + 0.10f * km);
        ko += (kn - ko) * 0.006f;
        kl += ((kn - ko) * (0.25f + 1.9f * e) - kl) * 0.35f;
        float thud = M4.sin(6.2831853f * (float) ((kt * 2) % 1.0)) * e * 0.10f, t = (float) ku * 6.2831853f;
        return km * (kl * 0.95f + thud + km * km * 0.012f * (M4.sin(t) + 0.6f * M4.sin(2f * t + 1f)));
    }

    /** A sheet of paper taken up: three short breaths of hiss. */
    private float rustle(float w) {
        if (rustles != rustled) { rustled = rustles; pt9 = 0f; }
        if (pt9 > 0.5f) return 0f;
        pt9 += 1f / RATE;
        p91 += (w - p91) * 0.55f;
        p92 += (p91 - p92) * 0.16f;
        float e = M4.sin(Math.min(1f, pt9 / 0.5f) * 3.1416f) * (0.35f + 0.65f * Math.abs(M4.sin(pt9 * 21f)));
        return (p91 - p92) * e * 0.13f;
    }

    /** How many times glass clinked in its crate, a lamp got its glass, a car struck something. */
    volatile int clinks, rings, thuds;
    private int clinked, rang, thudded;
    private float ck = 9f, rk = 9f, dk = 9f, d1, d2;

    /** Glass on glass, two knocks close together; a glass set home, clear and long; a blow on a body of steel. */
    private float knock(float w) {
        if (clinks != clinked) { clinked = clinks; ck = 0f; }
        if (rings != rang) { rang = rings; rk = 0f; }
        if (thuds != thudded) { thudded = thuds; dk = 0f; }
        float o = 0f;
        if (ck < 0.5f) {
            ck += 1f / RATE;
            for (int k = 0; k < 3; k++) {
                float t = ck - 0.062f * k - 0.02f * k * k;
                if (t > 0f) o += 0.030f / (k + 1) * (float) Math.exp(-t * 34f) * (M4.sin(t * 6.2832f * (3120f + 410f * k)) + 0.7f * M4.sin(t * 6.2832f * (5230f - 280f * k)));
            }
        }
        if (rk < 1.8f) {
            rk += 1f / RATE;
            o += Math.min(1f, rk / 0.002f) * (0.050f * (float) Math.exp(-rk * 3.4f) * M4.sin(rk * 6.2832f * 1568f) + 0.030f * (float) Math.exp(-rk * 5.5f) * M4.sin(rk * 6.2832f * 3151f) + 0.018f * (float) Math.exp(-rk * 9f) * M4.sin(rk * 6.2832f * 5610f));
        }
        if (dk < 0.5f) {
            dk += 1f / RATE;
            d1 += (w - d1) * 0.05f;
            d2 += (d1 - d2) * 0.02f;
            o += (float) Math.exp(-dk * 11f) * (0.22f * M4.sin(dk * 6.2832f * (74f - 40f * dk)) + 0.9f * (d1 - d2) + 0.05f * M4.sin(dk * 6.2832f * 391f) * (float) Math.exp(-dk * 14f));
        }
        return o;
    }

    private float hi, h1, h2;

    private float steam(float w) {
        hi += (hiss - hi) * 0.0003f;
        if (hi < 0.004f) return 0f;
        h1 += (w - h1) * 0.42f;
        h2 += (h1 - h2) * 0.10f;
        return hi * 0.075f * (h1 - h2);
    }

    private float hm;
    private double ha;

    /** The lift's motor, far up under the roof, and the wheel over it. */
    private float motor(float w) {
        hm += (hum - hm) * 0.0002f;
        if (hm < 0.004f) return 0f;
        ha += (38.0 + 34.0 * hm) / RATE;
        float t = (float) (ha - Math.floor(ha)) * 6.2831853f;
        return hm * (0.050f * M4.sin(t) + 0.028f * M4.sin(2f * t + 0.6f) + 0.016f * M4.sin(5f * t) * (0.6f + 0.4f * M4.sin((float) (ha * 0.21 % 1.0) * 6.2831853f)) + 0.006f * w);
    }

    private float bell() {
        if (bells != rung) {
            rung = bells;
            bt = 0f;
            for (int i = 0; i < 8; i++) swing[i] += WEIGHT[i];
        }
        if (bt > 9f) return 0f;
        bt += 1f / RATE;
        float h = 0f;
        for (int i = 0; i < 8; i++) {
            ring[i] += 196f * TONE[i] / RATE;
            if (ring[i] >= 1) ring[i] -= 1;
            swing[i] *= 1f - 1f / (HOLD[i] * RATE);
            h += swing[i] * M4.sin(6.2831853f * (float) ring[i]);
        }
        return h * 0.055f * Math.min(1f, bt / 0.004f + 0.2f);
    }

    private void start(int k) {
        voice = k;
        va = 0f;
        float a = Math.max(-1f, Math.min(1f, pan));
        vl = near * (float) Math.sqrt(0.5f - 0.42f * a);
        vr = near * (float) Math.sqrt(0.5f + 0.42f * a);
    }

    /** Thunder: a crack, then rolling off lower and lower. */
    private float thunder(float w) {
        if (thunders != thundered) { thundered = thunders; th = -0.35f; }
        if (th > 6f) return 0f;
        th += 1f / RATE;
        if (th < 0f) return 0f;
        float cut = 0.012f + 0.16f * (float) Math.exp(-th * 5f);
        tl1 += (w - tl1) * cut;
        tl2 += (tl1 - tl2) * cut;
        tl3 += (tl2 - tl3) * 0.0009f;
        float roll = 0.55f + 0.45f * M4.sin(th * 7.3f + 2f * M4.sin(th * 3.1f));
        return (tl2 - tl3) * (0.9f * (float) Math.exp(-th * 6f) + 2.4f * roll * (float) Math.exp(-th * 0.85f) * Math.min(1f, th * 6f));
    }

    private float noise() {
        seed ^= seed << 13;
        seed ^= seed >>> 17;
        seed ^= seed << 5;
        return seed / 2147483648f;
    }

    /** A dream: how much of one; how near those are in whom something ticks; how loud the hole is. */
    volatile float dream, ticks, roar;
    private float deep, close, gape, note1, note2, note3, damp, draw;
    private final float[] ticked = new float[9], rests = new float[9];

    private float dreams(float w) {
        deep += (dream - deep) * 0.00012f;
        if (deep < 0.002f) return 0f;
        close += (ticks - close) * 0.0002f;
        gape += (roar - gape) * 0.0001f;
        // low, two notes that do not quite agree; the rain as through a wall; nine clocks, none with another
        note1 += 55f / RATE; note1 -= (int) note1;
        note2 += 82.9f / RATE; note2 -= (int) note2;
        note3 += (31f + 46f * gape) / RATE; note3 -= (int) note3;
        damp += (w - damp) * 0.035f;
        draw += (w - draw) * (0.004f + 0.03f * gape);
        float o = 0.055f * M4.sin(6.2831853f * note1) + 0.030f * M4.sin(6.2831853f * note2) + 0.10f * damp;
        for (int i = 0; i < ticked.length; i++) {
            ticked[i] += (1.35f + 0.17f * i + 1.6f * close * close) / RATE;
            if (ticked[i] >= 1f) { ticked[i] -= 1f; rests[i] = 0f; }
            if (rests[i] < 0.05f) {
                rests[i] += 1f / RATE;
                float t = rests[i];
                o += close * (0.13f + 0.03f * (i % 3)) * M4.sin(6.2831853f * ((1650f + 210f * i) * t % 1f)) * (float) Math.exp(-t * 210f);
            }
        }
        o += gape * (0.30f * M4.sin(6.2831853f * note3) + 0.75f * draw * gape);
        return o * deep;
    }

    /** So many frames of two, into out. */
    void fill(short[] out, int frames) {
        float k = 0.0006f;
        for (int i = 0; i < frames; i++) {
            r += (rev - r) * k;
            v += (speed - v) * k;
            a += (afloat - a) * k;
            s += (shore - s) * k * 0.4f;
            p += (splash - p) * (splash > p ? 0.01f : 0.0005f);
            st += (storm - st) * k * 0.3f;
            l += (loud - l) * 0.0004f;
            float w = noise(), w2 = noise();
            // pinkish
            b0 = 0.99765f * b0 + w * 0.0990460f;
            b1 = 0.96300f * b1 + w * 0.2965164f;
            b2 = 0.57000f * b2 + w * 1.0526913f;
            float pink = (b0 + b1 + b2 + w * 0.1848f) * 0.16f;

            // a twin: two uneven strokes a turn, through its pipe
            double f = 26 + 92 * r;
            turn += f / RATE;
            if (turn >= 1) turn -= 1;
            half += f * 0.5 / RATE;
            if (half >= 1) half -= 1;
            float t = (float) turn, h = (float) half;
            float beat = (float) (Math.exp(-t * 7.0) + 0.7 * Math.exp(-((t + 0.42f) % 1f) * 8.0)) * (1f + 0.22f * M4.sin(6.28318f * h));
            float raw = beat - 0.24f + w * 0.10f * beat;
            float cut = 0.035f + 0.16f * r;
            eng1 += (raw - eng1) * cut;
            eng2 += (eng1 - eng2) * cut;
            float engine = (eng2 * 0.75f + (eng1 - eng2) * 0.6f) * (0.20f + 0.34f * r) * (1f - 0.2f * a);

            // the surf: slow swells of hiss, a rumble under them
            slow1 += 0.105 / RATE;
            slow2 += 0.067 / RATE;
            float swell = 0.5f + 0.5f * (float) Math.sin(6.28318 * slow1), swell2 = 0.5f + 0.5f * (float) Math.sin(6.28318 * slow2 + 2);
            swell = swell * swell * swell;
            low1 += (pink - low1) * 0.02f;
            hiss1 += (pink - hiss1) * (0.10f + 0.25f * swell);
            hiss2 += (w2 * 0.16f - hiss2) * (0.08f + 0.2f * swell2 * swell2);
            float far = 0.25f + 0.75f * s;
            float surfL = (hiss1 * (0.10f + 0.55f * swell) + low1 * 0.9f) * far * (0.65f + 0.9f * st);
            float surfR = (hiss2 * (0.10f + 0.55f * swell2 * swell2) * 2.2f + low1 * 0.9f) * far * (0.65f + 0.9f * st);

            // the water along the hull; the wind past the ears
            float fast = Math.min(1f, v / 24f);
            rush1 += (w - rush1) * (0.10f + 0.25f * fast);
            rush2 += (rush1 - rush2) * 0.03f;
            float rush = (rush1 - rush2) * (0.20f * fast * a + 0.55f * p);
            wind1 += (w2 - wind1) * (0.012f + 0.035f * fast);
            wind2 += (wind1 - wind2) * 0.004f;
            float wind = (wind1 - wind2) * (0.75f * fast * fast + 0.5f * st);

            // rain on everything near: a hiss, single drops in it
            drops += ((Math.abs(w) > 0.9985f ? w * 2.2f : 0f) - drops) * 0.22f;
            float rain = st * (0.030f * (w2 - wind1) + 0.16f * drops), dog = dog(w), mid = engine + rush + wind + rain + thunder(w2) + bell() + clang(w) + motor(w);
            float rotor = blades(w2), aside = Math.max(-0.8f, Math.min(0.8f, chopPan));
            mid += rustle(w) + knock(w);
            float road = car(w) + horn() + steam(w), side = Math.max(-0.8f, Math.min(0.8f, roadPan));
            float song = drive(), hot = burns(w2, w), call = gull();
            mid += hot + aloft(w2) + taps(w);
            // from high up the street is heard through all that air
            roadLow += (road - roadLow) * 0.06f;
            road += (roadLow * 1.25f - road) * 0.8f * hg;
            float a1 = (mid + song + surfL + dog * vl + call * cryL + road * (1f - 0.6f * side) + rotor * (1f - 0.6f * aside)) * l, a2 = (mid + song + surfR + dog * vr + call * cryR + road * (1f + 0.6f * side) + rotor * (1f + 0.6f * aside)) * l;
            // behind a wall of brick
            in1 += (a1 - in1) * 0.045f;
            in2 += (a2 - in2) * 0.045f;
            near1 += (1f - inside - near1) * 0.0004f;
            float o1 = a1 * near1 + in1 * 0.55f * (1f - near1), o2 = a2 * near1 + in2 * 0.55f * (1f - near1);
            hl += (hall - hl) * 0.0002f;
            if (hl > 0.003f) {
                if (echo == null) echo = new Echo();
                // the town outside all but gone; the hall's own quiet: a machine under the ice, far off
                hum1 += 50f / RATE;
                hum1 -= (int) hum1;
                hum2 += (w - hum2) * 0.006f;
                float dry = (ice(w, w2) + board(w, w2) + benches(w, w2)) * hl * l, bed = (0.010f * M4.sin(6.2831853f * hum1) + 0.006f * M4.sin(12.566371f * hum1) + 0.05f * hum2) * cold * hl * l;
                echo.feed(dry + 0.10f * (a1 + a2) * hl);
                o1 = o1 * (1f - 0.55f * hl) + dry * 0.80f + bed + echo.left * 0.55f * hl;
                o2 = o2 * (1f - 0.55f * hl) + dry * 0.80f + bed + echo.right * 0.55f * hl;
            } else echo = null;
            float asleep = dreams(w) * l;
            o1 = o1 * (1f - 0.93f * deep) + asleep;
            o2 = o2 * (1f - 0.93f * deep) + asleep;
            out[i * 2] = clip(o1);
            out[i * 2 + 1] = clip(o2);
        }
    }

    private static short clip(float f) {
        f *= 1.15f;
        // round off what is too loud
        f = f / (float) Math.sqrt(1f + f * f);
        return (short) (f * 32000f);
    }
}
