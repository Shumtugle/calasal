package com.shumtugle.calasal;

import static android.opengl.GLES30.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Draws the place and the ride, light by light, onto the screen. */
final class Render {
    // the weathers: the sun's way (round, up; degrees), its light; clouds, storm, how the sky is seeded;
    // haze, exposure, wind, how ruffled the water; lit windows; the deep water's colour; the picture's tint
    private static final float[][] MOODS = {
            {-62f, 6.2f, 3.05f, 1.50f, 0.57f, 0.40f, 0f, 3.7f, 0.0011f, 0.92f, 0.8f, 0.95f, 0.75f, 0.004f, 0.030f, 0.036f, 1.02f, 1.0f, 0.98f},
            {-60f, 44f, 2.62f, 2.42f, 2.13f, 0.27f, 0f, 21.3f, 0.00055f, 0.555f, 0.6f, 0.85f, 0f, 0.004f, 0.050f, 0.070f, 1.0f, 1.0f, 1.0f},
            {-112f, 13f, 0.42f, 0.37f, 0.31f, 0.93f, 1f, 5.3f, 0.0032f, 1.25f, 2.2f, 1.75f, 1f, 0.012f, 0.042f, 0.047f, 0.98f, 1.0f, 1.03f},
            {-128f, 31f, 0.190f, 0.245f, 0.340f, 0.34f, 0f, 14.2f, 0.0012f, 1.80f, 0.6f, 0.80f, 1.35f, 0.0004f, 0.0022f, 0.0042f, 1.0f, 1.0f, 1.0f},
            {-103f, 17f, 3.30f, 2.12f, 1.22f, 0.26f, 0f, 9.4f, 0.0015f, 0.80f, 0.5f, 0.72f, 0.12f, 0.004f, 0.042f, 0.056f, 1.045f, 1.0f, 0.945f},
    };
    // the lamps in the houses' passages, as bright as they look
    private static final float[] ROOMS = {0.85f, 0.80f, 0.85f, 0.75f, 0.42f};
    // the lamps in the street for each weather, the lighthouse's beams, how much the hour is softened for the eyes
    private static final float[] LAMPS = {0f, 0f, 0.42f, 1f, 0f}, BEAMS = {0f, 0f, 0.55f, 1f, 0f}, CALM = {1f, 0.8f, 0.25f, 0.22f, 1f};
    private static final int SKY_W = 2048, SKY_H = 1024, SKY_LODS = 9, TILE = 1024, LAYERS = 11, SHADOW = 4096, CLOSE = 1024, TRAIL = 512;
    private static final float TRAIL_WIDE = 84f, RIPPLE_SIDE = 17f;
    private static final float[] DEEP = {9f, 26f, 12f, 11f, 13f, 11f, 9f, 22f, 26f, 14f, 6f};

    private final World w;
    private final Place place;
    private final Program.Files files;
    // the pictures' quality: how large they are drawn, how many samples, the mirror, soft shadows
    int quality = 2;
    /** How large it is drawn and how often, as the phone can. */
    final Pace pace = new Pace();
    private int sw, sh, W, H, samples;
    private boolean dirty, moody;
    private int mood = -1;
    // programs
    private Program pPaint, pRelief, pSky, pSolid, pPlant, pBuoy, pLand, pBack, pWater, pFall, pSpray, pDepth, pDepths, pRipple, pTrail, pGlow, pRays, pFinal, pHud, pText, pRain, pHeart, pBeacon, pDream, pSaid, pPeople;
    // what stands: arrays and counts
    private int vFall, vBody, vBar, vBuoy, vWater, vSpray, vNone;
    private Part town, townNear, townFar, rocks, rocksFar, land, stream;
    private Houses houses;
    private Kind bush, bushFar, tuft, tree, treeFar, treeLast, cypress, cypressFar, cypressLast, pine, pineFar, pineLast;
    private final Kind[] palm = new Kind[3], palmFar = new Kind[3], palmLast = new Kind[3];
    private FloatBuffer fMany;
    // the sides of what is seen, facing in: four numbers each
    private final float[] sides = new float[24];
    /** For the trial: what is left out (see Trial), and a size and smoothing that are held to. */
    int without;
    private float heldSize;
    private int heldSamples = -1;
    /** Triangles sent in the last frame. */
    int sent;
    /** How many times it was told to draw. */
    int calls;
    /** Waits for every house in reach before it draws: for the trial, for a still picture. */
    boolean patient;
    private int bBuoy, bSpray;
    private FloatBuffer fBuoy, fSpray;
    // pictures
    private int tLamps, tStuff, tRelief, tSky, tShadow, tClose, tGround, tRipple, tScene, tMirror, tRays;
    private final int[] tTrail = new int[2], tGlow = new int[7], fGlow = new int[7], gw = new int[7], gh = new int[7], fTrail = new int[2];
    private int fSky, fShadow, fClose, fRipple, fDraw, fScene, fMirror, fRays, rColor, rDepth, rMirror;
    private int mw, mh, trail;
    private float trailX, trailZ, wasX, wasZ;
    // the light
    private final float[] sun = new float[3], shadowMat = new float[16], closeMat = new float[16];
    // the eye
    private final float[] view = new float[16], proj = new float[16], vp = new float[16], back = new float[16], wasVP = new float[16], flip = new float[16], mirrorVP = new float[16];
    private final float[] right = new float[3], up = new float[3], behind = new float[3];
    private final float[] ONE = new float[16];
    private float wasOpen, tanY, aspect, lastX, lastY, lastZ;
    private boolean first = true;
    /** Whether the wet streets show what stands by them, or the sky alone: the slate's to say. */
    boolean thrown = true;
    // whether the picture before is one of the same place; where its eye was
    private boolean follows;
    private final float[] wasEye = new float[3];
    private int stage;
    private String fault;
    /** Frames a second, as counted. */
    int fps;
    boolean sound = true;

    Render(World w, Place place, Program.Files files) {
        this.w = w;
        this.place = place;
        this.files = files;
        for (int i = 0; i < 4; i++) ONE[i * 5] = 1f;
    }

    // ---- getting ready, a little every frame ----

    /** The surface is new: everything on the graphics side is to be made again. */
    void created() {
        halt();
        began = 0;
        java.util.Arrays.fill(tPast, 0);
        stage = loaded = vNone = 0;
        waited = 0f;
        vWait = 0;
        turn = -1.7f;
        white = 0f;
        lamped = 0;
        owed = 0f;
        measured = faced = hurried = false;
        pBeacon = null;
        mood = -1;
        pages.clear();
        first = true;
        W = 0;
        fDraw = 0;
        // what was put down for a dream is gone with all the rest: so is the dream
        vDream = tLook = 0;
        w.dream.stop();
        glDisable(GL_BLEND);
    }

    void screen(int a, int b) {
        sw = a;
        sh = b;
        dirty = true;
    }

    boolean ready() { return stage > 101; }

    /** Someone who does a piece of work on the graphics side beside this one, in a thread of its own; false, it cannot be. */
    interface Aside {
        boolean start(Runnable work);

        /** Not to begin anything more; back once it has stopped. */
        void stop();
    }

    Aside aside;
    // how far the work aside has come; it is done; it went wrong
    private volatile int madeAside;
    private volatile boolean doneAside, wrongAside, stopAside;
    private boolean started;
    private static final int PROGRAMS = 31;

    /** All programs but the lighthouse's, and the stuffs they paint: what holds a thread up longest. */
    private final Runnable making = new Runnable() {
        public void run() {
            try {
                for (int s = 1; s < PROGRAMS && !stopAside; s++) { program(s); madeAside = s; }
                if (stopAside) return;
                chance();
                stuff();
                glFinish();
                doneAside = true;
            } catch (Throwable e) {
                wrongAside = true;
            }
        }
    };

    private void halt() {
        stopAside = true;
        if (aside != null) aside.stop();
        stopAside = doneAside = wrongAside = started = false;
        madeAside = 0;
    }

    /** Does the next piece of getting ready, a short one, so that the lamp goes on evenly; how far along, 0 to 1. */
    float prepare() {
        if (began == 0) began = System.nanoTime();
        int s = stage;
        if (s < 100) {
            if (s == 1 && aside != null && !started && !wrongAside) started = aside.start(making);
            if (started && !wrongAside) {
                if (!doneAside) return 0.02f + 0.018f * madeAside;
                bind(9, GL_TEXTURE_3D, tChance);
                stage = 100;
            } else if (program(s)) { stage++; return 0.02f * s; }
            else {
                chance();
                stuff();
                stage = 100;
            }
            programs = since();
            vNone = array();
            return 0.55f;
        }
        if (s == 100) {
            if (!place.done) return 0.55f + 0.25f * place.part;
            if (waited == 0f) waited = since();
            // as much as goes into a part of one picture's time
            long from = System.nanoTime();
            do {
                if (!upload(loaded++)) {
                    targets();
                    stage = 101;
                    // where the eye is going to be
                    w.update(1f / 60f);
                    return 0.9f;
                }
            } while (System.nanoTime() - from < 4000000L);
            return 0.8f + 0.001f * Math.min(90, loaded);
        }
        // the houses close by, before anything is seen
        for (int i = 0; i < 4; i++) {
            if (houses.tend(w.eyeX, w.eyeZ, 110f)) { stage = 102; opened = since(); break; }
            if (aside == null) houses.masons.await();
        }
        return 0.98f;
    }

    private int loaded, tChance;

    // the time the getting ready began; how long after it the programs were done, the place was built, all was open; seconds
    private long began;
    float programs, waited, opened;

    float built() { return place.took; }

    private float since() { return (System.nanoTime() - began) / 1e9f; }

    private boolean program(int s) {
        String S = "noise skymap scene";
        switch (s) {
            // first the lighthouse, to be looked at meanwhile
            case 0: pBeacon = new Program(files, "beacon", "full.vert", "beacon.frag", "", "noise", ""); return true;
            case 1: pRelief = new Program(files, "relief", "full.vert", "relief.frag", "", "", ""); return true;
            case 2: pSky = new Program(files, "sky", "full.vert", "sky.frag", "", "noise skymap", ""); return true;
            case 3: pSolid = new Program(files, "solid", "solid.vert", "solid.frag", "", S + " digits", ""); return true;
            case 4: pPlant = new Program(files, "plant", "solid.vert", "solid.frag", "", S + " digits", "#define INSTANCED"); return true;
            case 5: pBuoy = new Program(files, "buoy", "solid.vert", "solid.frag", "", S + " digits", "#define INSTANCED\n#define BUOY"); return true;
            case 6: pLand = new Program(files, "land", "land.vert", "land.frag", "", S, ""); return true;
            case 7: pBack = new Program(files, "back", "full.vert", "back.frag", "", S, ""); return true;
            case 8: pWater = new Program(files, "water", "water.vert", "water.frag", "noise water", S + " water", ""); return true;
            case 9: pFall = new Program(files, "fall", "fall.vert", "fall.frag", "", S, ""); return true;
            case 10: pSpray = new Program(files, "spray", "spray.vert", "spray.frag", "", S, ""); return true;
            case 11: pDepth = new Program(files, "depth", "depth.vert", "depth.frag", "", "", ""); return true;
            case 12: pDepths = new Program(files, "depths", "depth.vert", "depth.frag", "", "", "#define INSTANCED"); return true;
            case 13: pRipple = new Program(files, "ripple", "full.vert", "ripple.frag", "", "noise", ""); return true;
            case 14: pTrail = new Program(files, "trail", "full.vert", "trail.frag", "", "noise", ""); return true;
            case 15: pGlow = new Program(files, "glow", "full.vert", "glow.frag", "", "", ""); return true;
            case 16: pRays = new Program(files, "rays", "full.vert", "rays.frag", "", "noise", ""); return true;
            case 17: pFinal = new Program(files, "final", "full.vert", "final.frag", "", "noise", ""); return true;
            case 18: pHud = new Program(files, "hud", "hud.vert", "hud.frag", "", "noise digits", ""); return true;
            case 19: pPaint = new Program(files, "paint", "full.vert", "paint.frag", "", "noise", ""); return true;
            case 20: pRain = new Program(files, "rain", "rain.vert", "rain.frag", "", "", ""); return true;
            case 21: pHeart = new Program(files, "heart", "heart.vert", "heart.frag", "", "", ""); return true;
            case 22: pSolid.cut = new Program(files, "solid", "solid.vert", "solid.frag", "", S + " digits", "#define CUT"); return true;
            case 23: pPlant.cut = new Program(files, "plant", "solid.vert", "solid.frag", "", S + " digits", "#define INSTANCED\n#define CUT"); return true;
            case 24: pBuoy.cut = new Program(files, "buoy", "solid.vert", "solid.frag", "", S + " digits", "#define INSTANCED\n#define BUOY\n#define CUT"); return true;
            case 25: pLand.cut = new Program(files, "land", "land.vert", "land.frag", "", S, "#define CUT"); return true;
            case 28: pDream = new Program(files, "dream", "dream.vert", "dream.frag", "", "", ""); return true;
            case 29: pSaid = new Program(files, "said", "said.vert", "said.frag", "", "", ""); return true;
            case 30: pPeople = new Program(files, "people", "solid.vert", "people.frag", "", S, "#define PEOPLE"); return true;
            case 27: pText = new Program(files, "text", "hud.vert", "text.frag", "", "", ""); return true;
            case 26: pFall.cut = new Program(files, "fall", "fall.vert", "fall.frag", "", S, "#define CUT"); return true;
            default: return false;
        }
    }

    private static int one(int kind) {
        int[] a = new int[1];
        if (kind == 0) glGenTextures(1, a, 0);
        else if (kind == 1) glGenFramebuffers(1, a, 0);
        else if (kind == 2) glGenRenderbuffers(1, a, 0);
        else if (kind == 3) glGenBuffers(1, a, 0);
        else glGenVertexArrays(1, a, 0);
        return a[0];
    }

    private static int array() { return one(4); }

    private static void bind(int unit, int target, int t) {
        glActiveTexture(GL_TEXTURE0 + unit);
        glBindTexture(target, t);
    }

    private static int texture(int target, int format, int w, int h, int deep, int levels, boolean smooth, boolean repeat) {
        int t = one(0);
        bind(15, target, t);
        if (target == GL_TEXTURE_2D_ARRAY) glTexStorage3D(target, levels, format, w, h, deep);
        else glTexStorage2D(target, levels, format, w, h);
        glTexParameteri(target, GL_TEXTURE_MIN_FILTER, levels > 1 ? GL_LINEAR_MIPMAP_LINEAR : smooth ? GL_LINEAR : GL_NEAREST);
        glTexParameteri(target, GL_TEXTURE_MAG_FILTER, smooth ? GL_LINEAR : GL_NEAREST);
        glTexParameteri(target, GL_TEXTURE_WRAP_S, repeat ? GL_REPEAT : GL_CLAMP_TO_EDGE);
        glTexParameteri(target, GL_TEXTURE_WRAP_T, repeat ? GL_REPEAT : GL_CLAMP_TO_EDGE);
        return t;
    }

    private static int onto(int t) {
        int f = one(1);
        glBindFramebuffer(GL_FRAMEBUFFER, f);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, t, 0);
        return f;
    }

    private static int shadowMap(int n, int[] f) {
        int t = texture(GL_TEXTURE_2D, GL_DEPTH_COMPONENT24, n, n, 0, 1, true, false);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);
        f[0] = one(1);
        glBindFramebuffer(GL_FRAMEBUFFER, f[0]);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, t, 0);
        glDrawBuffers(1, new int[]{GL_NONE}, 0);
        return t;
    }

    private void full() {
        glBindVertexArray(vNone);
        glDrawArrays(GL_TRIANGLES, 0, 3);
    }

    /** A block of chance numbers, once; it stays where every program looks for it. */
    private void chance() {
        int n = 64;
        ByteBuffer b = ByteBuffer.allocateDirect(n * n * n);
        b.put(Waves.CHANCE).flip();
        int t = tChance = one(0);
        bind(9, GL_TEXTURE_3D, t);
        glTexStorage3D(GL_TEXTURE_3D, 1, GL_R8, n, n, n);
        glTexSubImage3D(GL_TEXTURE_3D, 0, 0, 0, 0, n, n, n, GL_RED, GL_UNSIGNED_BYTE, b);
        glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_WRAP_T, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_WRAP_R, GL_REPEAT);
    }

    /** The painted stuffs, once. */
    private void stuff() {
        int levels = 11;
        tStuff = texture(GL_TEXTURE_2D_ARRAY, GL_RGBA8, TILE, TILE, LAYERS, levels, true, true);
        tRelief = texture(GL_TEXTURE_2D_ARRAY, GL_RGBA8, TILE, TILE, LAYERS, levels, true, true);
        int tH = texture(GL_TEXTURE_2D, GL_RGBA16F, TILE, TILE, 0, 1, false, true);
        String ext = glGetString(GL_EXTENSIONS);
        if (ext != null && ext.contains("texture_filter_anisotropic")) {
            glBindTexture(GL_TEXTURE_2D_ARRAY, tStuff);
            glTexParameterf(GL_TEXTURE_2D_ARRAY, 0x84FE, 8f);
            glBindTexture(GL_TEXTURE_2D_ARRAY, tRelief);
            glTexParameterf(GL_TEXTURE_2D_ARRAY, 0x84FE, 4f);
        }
        int f = one(1), g = one(1);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glViewport(0, 0, TILE, TILE);
        for (int k = 0; k < LAYERS; k++) {
            glBindFramebuffer(GL_FRAMEBUFFER, f);
            glFramebufferTextureLayer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, tStuff, 0, k);
            glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT1, GL_TEXTURE_2D, tH, 0);
            glDrawBuffers(2, new int[]{GL_COLOR_ATTACHMENT0, GL_COLOR_ATTACHMENT1}, 0);
            pPaint.use().set("uLayer", k);
            full();
            glBindFramebuffer(GL_FRAMEBUFFER, g);
            glFramebufferTextureLayer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, tRelief, 0, k);
            bind(0, GL_TEXTURE_2D, tH);
            pRelief.use().set("uH", 0).set("uDeep", DEEP[k]);
            full();
        }
        bind(15, GL_TEXTURE_2D_ARRAY, tStuff);
        glGenerateMipmap(GL_TEXTURE_2D_ARRAY);
        glBindTexture(GL_TEXTURE_2D_ARRAY, tRelief);
        glGenerateMipmap(GL_TEXTURE_2D_ARRAY);
        glDeleteTextures(1, new int[]{tH}, 0);
        glDeleteFramebuffers(2, new int[]{f, g}, 0);
    }

    private int bLast, iLast;
    private static final int PIECE = 1 << 20;
    private ByteBuffer bPiece;

    private int put(Mesh m, float[] many) {
        int v = array();
        glBindVertexArray(v);
        glBindBuffer(GL_ARRAY_BUFFER, bLast = one(3));
        // handed over a piece at a time: there is no room for the whole of the town twice
        glBufferData(GL_ARRAY_BUFFER, m.verts * Mesh.BYTES, null, GL_STATIC_DRAW);
        if (bPiece == null) bPiece = ByteBuffer.allocateDirect(PIECE).order(ByteOrder.nativeOrder());
        for (int o = 0; o < m.verts * Mesh.BYTES; o += PIECE) {
            int n = Math.min(PIECE, m.verts * Mesh.BYTES - o);
            m.corners(bPiece, o, n);
            glBufferSubData(GL_ARRAY_BUFFER, o, n, bPiece);
        }
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, iLast = one(3));
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, m.count * 4, null, GL_STATIC_DRAW);
        for (int o = 0; o < m.count; o += PIECE / 4) {
            int n = Math.min(PIECE / 4, m.count - o);
            m.order(bPiece, o, n);
            glBufferSubData(GL_ELEMENT_ARRAY_BUFFER, o * 4, n * 4, bPiece);
        }
        glVertexAttribPointer(0, 3, GL_FLOAT, false, Mesh.BYTES, 0);
        glVertexAttribPointer(1, 3, GL_BYTE, true, Mesh.BYTES, 12);
        glVertexAttribPointer(2, 4, GL_UNSIGNED_BYTE, true, Mesh.BYTES, 16);
        glVertexAttribPointer(3, 4, GL_UNSIGNED_BYTE, false, Mesh.BYTES, 20);
        glVertexAttribPointer(4, 2, GL_FLOAT, false, Mesh.BYTES, 24);
        for (int i = 0; i < 5; i++) glEnableVertexAttribArray(i);
        if (many != null) many(many, 5);
        glBindVertexArray(0);
        return v;
    }

    /** One of many: eight numbers each, from this input on. */
    private int many(float[] a, int at) {
        int b = one(3);
        glBindBuffer(GL_ARRAY_BUFFER, b);
        FloatBuffer f = floats(a.length);
        f.put(a).flip();
        glBufferData(GL_ARRAY_BUFFER, a.length * 4, f, GL_DYNAMIC_DRAW);
        for (int k = 0; k < 2; k++) {
            glVertexAttribPointer(at + k, 4, GL_FLOAT, false, 32, k * 16);
            glEnableVertexAttribArray(at + k);
            glVertexAttribDivisor(at + k, 1);
        }
        return b;
    }

    /** A piece of scenery, cut into cells. */
    private float north = ALL;

    private final class Part {
        final Mesh m;
        final int v;

        Part(Mesh m) {
            this.m = m;
            v = put(m, null);
        }

        /** Draws its cells that are in view and whose middles are from so near to so far off: pieces that lie together at one go, and over a small one out of view rather than round it. */
        void show(float from, float to) {
            glBindVertexArray(v);
            int start = 0, end = -1;
            for (int i = 0; i < m.first.length; i++) {
                float dx = m.cells[i * 2] - w.eyeX, dz = m.cells[i * 2 + 1] - w.eyeZ, d = (float) Math.sqrt(dx * dx + dz * dz);
                boolean no = d < from || d >= to || m.cells[i * 2 + 1] > north;
                if (!no && seen(m.boxes, i * 6)) {
                    if (end < 0) start = m.first[i];
                    end = m.first[i] + m.many[i];
                } else if (end >= 0 && (no || m.first[i] + m.many[i] - end > BRIDGE)) {
                    run(start, end - start);
                    end = -1;
                }
            }
            if (end >= 0) run(start, end - start);
        }

        void all() { draw(v, m.count); }
    }

    // so many corners may be drawn for nothing, to save a call
    private static final int BRIDGE = 2400;

    /** Out of the buffers bound now, so many corners from there on. */
    private void run(int start, int n) {
        glDrawElements(GL_TRIANGLES, n, GL_UNSIGNED_INT, start * 4);
        sent += n / 3;
        calls++;
    }

    /**
     * The houses: whole ones round about, each put up when one comes near and let go when one has
     * left; all the others as a few plain faces, many at one go.
     */
    private final class Houses {
        // drawn whole up to; put up from; let go from
        private static final float WHOLE = 125f, REACH = 150f, LEFT = 205f;
        private final Lot[] lots = Town.lots;
        private final int[] v = new int[lots.length], b = new int[lots.length], x = new int[lots.length];
        private final int[][] many = new int[lots.length][3];
        private final float[] off = new float[lots.length];
        private final Masons masons = new Masons();
        private final int vWalls = put(place.walls, null), vOver = put(place.over, null), vCast = put(place.cast, null);
        // put up since the shadows were last cast
        private final int[] fresh = new int[lots.length];
        private int freshMany;
        private float since;
        private final Mesh[] got = new Mesh[1];
        private final int[] parts = new int[3];

        /** Once a frame: lets go of what is far behind, takes what is ready, orders the nearest that is missing. True: there is nothing more to wait for within so far. */
        boolean tend(float ex, float ez, float within) {
            for (int i = 0; i < lots.length; i++) {
                // how far to its nearest wall, or so
                float dx = lots[i].mx - ex, dz = lots[i].mz - ez;
                off[i] = (float) Math.sqrt(dx * dx + dz * dz) - 9f;
                if (v[i] != 0 && off[i] > LEFT) drop(i);
            }
            Lot a = masons.fetch(got, parts);
            if (a != null) {
                int i = 0;
                while (i < lots.length && lots[i] != a) i++;
                if (i < lots.length && v[i] == 0 && off[i] < LEFT) {
                    v[i] = put(got[0], null);
                    b[i] = bLast;
                    x[i] = iLast;
                    System.arraycopy(parts, 0, many[i], 0, 3);
                    fresh[freshMany++] = i;
                }
                got[0] = null;
            }
            if (!masons.free()) return false;
            int next = -1;
            for (int i = 0; i < lots.length; i++) if (v[i] == 0 && lots[i].kind != Lot.FAR && off[i] < REACH && (next < 0 || off[i] < off[next])) next = i;
            if (next >= 0) masons.build(lots[next]);
            return next < 0 || off[next] >= within;
        }

        /** Until all in reach stand. */
        void finish(float ex, float ez) {
            while (!tend(ex, ez, REACH)) masons.await();
        }

        private void drop(int i) {
            glDeleteVertexArrays(1, new int[]{v[i]}, 0);
            glDeleteBuffers(2, new int[]{b[i], x[i]}, 0);
            v[i] = 0;
            for (int k = 0; k < freshMany; k++) if (fresh[k] == i) fresh[k--] = fresh[--freshMany];
        }

        void show(boolean mirror) {
            for (int i = 0; i < lots.length; i++) {
                if (mirror || !whole(i) || !seen(lots[i].box, 0)) continue;
                int[] n = many[i];
                glBindVertexArray(v[i]);
                if (off[i] < (high() ? 34f : TOWN_NEAR)) run(n[0], n[1] + n[2]); else run(0, n[0] + n[1]);
            }
            glBindVertexArray(vWalls);
            plain(mirror, false);
            // what lies on the walls, a hair nearer than they
            glEnable(GL_POLYGON_OFFSET_FILL);
            glPolygonOffset(-1f, -4f);
            glBindVertexArray(vOver);
            plain(mirror, true);
            glDisable(GL_POLYGON_OFFSET_FILL);
        }

        private boolean whole(int i) { return v[i] != 0 && off[i] < (high() ? 88f : WHOLE); }

        private void plain(boolean mirror, boolean over) {
            int start = 0, end = -1;
            for (int i = 0; i < lots.length; i++) {
                Lot a = lots[i];
                int first = over ? a.over : a.walls, n = over ? a.overMany : a.wallsMany;
                // over a wide street or yard's breadth away in the water nothing of it is seen
                boolean no = mirror ? a.z > 46f : whole(i);
                if (!no && seen(a.box, 0)) {
                    if (end < 0) start = first;
                    end = first + n;
                } else if (end >= 0 && (no || first + n - end > BRIDGE)) {
                    run(start, end - start);
                    end = -1;
                }
            }
            if (end >= 0) run(start, end - start);
        }

        /** Into the shadows, all there is: a body for each, and what stands whole as it is. */
        void cast() {
            draw(vCast, place.cast.count);
            for (int i = 0; i < lots.length; i++) if (v[i] != 0) draw(v[i], many[i][0] + many[i][1] + many[i][2]);
            freshMany = 0;
        }

        /** Whether some were put up and throw only their bodies' shadows yet; a few are waited for, to do them together. */
        boolean fresh(float dt) {
            if (freshMany == 0) return false;
            since += dt;
            return patient || since > 0.7f;
        }

        void castFresh() {
            for (int k = 0; k < freshMany; k++) draw(v[fresh[k]], many[fresh[k]][0] + many[fresh[k]][1] + many[fresh[k]][2]);
            freshMany = 0;
            since = 0f;
        }
    }

    /** What was put up since the last time, into the standing shadows. */
    private void shadowsOfFresh() {
        glBindFramebuffer(GL_FRAMEBUFFER, fShadow);
        glViewport(0, 0, SHADOW, SHADOW);
        glEnable(GL_DEPTH_TEST);
        glDepthMask(true);
        glDepthFunc(GL_LEQUAL);
        glEnable(GL_POLYGON_OFFSET_FILL);
        glPolygonOffset(1.6f, 3f);
        pDepth.use().matrix("uVP", shadowMat).matrix("uPut", ONE);
        houses.castFresh();
        glDisable(GL_POLYGON_OFFSET_FILL);
    }

    /** A thing that grows in many places. */
    private final class Kind {
        final Mesh m;
        final float[] at;
        final int v, b;

        Kind(Mesh m, float[] at) {
            this.m = m;
            this.at = at;
            v = put(m, null);
            glBindVertexArray(v);
            b = many(at, 5);
            glBindVertexArray(0);
        }

        /** Draws those in view, from so near to so far off; the last few meters of it, smaller and smaller, if they are to fade. */
        void show(float from, float to, float round, float high, boolean fade) {
            fMany.clear();
            int n = 0;
            for (int o = 0; o < at.length; o += 8) {
                float dx = at[o] - w.eyeX, dz = at[o + 2] - w.eyeZ, d = (float) Math.sqrt(dx * dx + dz * dz), s = at[o + 4];
                if (d < from || d >= to || !seen(at[o], at[o + 1] + high * s, at[o + 2], round * s)) continue;
                if (fade) s *= Math.min(1f, (to - d) / (to * 0.3f));
                fMany.put(at[o]).put(at[o + 1]).put(at[o + 2]).put(at[o + 3]).put(s).put(at[o + 5]).put(at[o + 6]).put(0f);
                n++;
            }
            if (n == 0) return;
            fMany.flip();
            glBindBuffer(GL_ARRAY_BUFFER, b);
            glBufferData(GL_ARRAY_BUFFER, n * 32, fMany, GL_STREAM_DRAW);
            draw(v, m.count, n);
        }

        void all() {
            fMany.clear();
            fMany.put(at).flip();
            glBindBuffer(GL_ARRAY_BUFFER, b);
            glBufferData(GL_ARRAY_BUFFER, at.length * 4, fMany, GL_STREAM_DRAW);
            draw(v, m.count, at.length / 8);
        }
    }

    /** From here on, in view means by this eye. */
    private void look(float[] m) {
        for (int k = 0; k < 6; k++) {
            int row = k / 2;
            float s = (k & 1) == 0 ? 1f : -1f, l = 0f;
            for (int c = 0; c < 4; c++) sides[k * 4 + c] = m[c * 4 + 3] + s * m[c * 4 + row];
            for (int c = 0; c < 3; c++) l += sides[k * 4 + c] * sides[k * 4 + c];
            l = (float) Math.sqrt(l);
            for (int c = 0; c < 4; c++) sides[k * 4 + c] /= l;
        }
    }

    private final float[] edge = new float[6], crop = new float[16], doorVP = new float[16];

    /** From within the concert hall nothing of the town is seen but through its doors: what is out of them is left out. */
    private void doors(float[] m) {
        Lot a = Odeon.lot;
        float l = 1f, r = -1f, lo = 1f, hi = -1f;
        for (float u : Odeon.DOORS) {
            float x0 = 1e9f, x1 = -1e9f, y0 = 1e9f, y1 = -1e9f;
            // round its four corners; where a side goes behind the eye, to where it does
            for (int i = 0; i < 4; i++) {
                for (int k = 0; k < 2; k++) {
                    int n = i + k & 3;
                    float e = u + (n == 0 || n == 3 ? -1.5f : 1.5f), x = a.wx(e, Odeon.PORCH), z = a.wz(e, Odeon.PORCH), y = a.floor + (n < 2 ? -0.1f : 5.8f);
                    int o = k * 3;
                    edge[o] = m[0] * x + m[4] * y + m[8] * z + m[12];
                    edge[o + 1] = m[1] * x + m[5] * y + m[9] * z + m[13];
                    edge[o + 2] = m[3] * x + m[7] * y + m[11] * z + m[15];
                }
                float d0 = edge[2] - 0.1f, d1 = edge[5] - 0.1f;
                if (d0 < 0f && d1 < 0f) continue;
                for (int k = 0; k < 2; k++) {
                    float t = k == 0 ? d0 < 0f ? d0 / (d0 - d1) : 0f : d1 < 0f ? d0 / (d0 - d1) : 1f, q = edge[2] + (edge[5] - edge[2]) * t;
                    float px = (edge[0] + (edge[3] - edge[0]) * t) / q, py = (edge[1] + (edge[4] - edge[1]) * t) / q;
                    x0 = Math.min(x0, px); x1 = Math.max(x1, px); y0 = Math.min(y0, py); y1 = Math.max(y1, py);
                }
            }
            if (x1 < x0) continue;
            l = Math.min(l, x0); r = Math.max(r, x1); lo = Math.min(lo, y0); hi = Math.max(hi, y1);
        }
        l = Math.max(-1f, l); r = Math.min(1f, r); lo = Math.max(-1f, lo); hi = Math.min(1f, hi);
        // none of them in view: a sliver far aside
        if (r - l < 0.002f || hi - lo < 0.002f) { l = lo = 50f; r = hi = 50.01f; }
        java.util.Arrays.fill(crop, 0f);
        crop[0] = 2f / (r - l); crop[12] = -(r + l) / (r - l);
        crop[5] = 2f / (hi - lo); crop[13] = -(hi + lo) / (hi - lo);
        System.arraycopy(m, 0, doorVP, 0, 16);
        for (int c = 0; c < 4; c++) { doorVP[c * 4] = crop[0] * m[c * 4] + crop[12] * m[c * 4 + 3]; doorVP[c * 4 + 1] = crop[5] * m[c * 4 + 1] + crop[13] * m[c * 4 + 3]; }
        look(doorVP);
    }

    private boolean seen(float[] b, int o) {
        for (int k = 0; k < 24; k += 4) {
            float x = sides[k] > 0f ? b[o + 3] : b[o], y = sides[k + 1] > 0f ? b[o + 4] : b[o + 1], z = sides[k + 2] > 0f ? b[o + 5] : b[o + 2];
            if (sides[k] * x + sides[k + 1] * y + sides[k + 2] * z + sides[k + 3] < 0f) return false;
        }
        return true;
    }

    private boolean seen(float x, float y, float z, float r) {
        for (int k = 0; k < 24; k += 4) if (sides[k] * x + sides[k + 1] * y + sides[k + 2] * z + sides[k + 3] < -r) return false;
        return true;
    }

    private static FloatBuffer floats(int n) { return ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer(); }

    /** The next slice of what was built, to the graphics side; false, that was all of it. */
    private boolean upload(int slice) {
        switch (slice) {
            case 0: {
                town = new Part(place.town);
                return true;
            }
            case 1: {
                townNear = new Part(place.townNear);
                return true;
            }
            case 2: {
                townFar = new Part(place.townFar);
                return true;
            }
            case 3: {
                stream = new Part(place.stream);
                houses = new Houses();
                return true;
            }
            case 4: {
                rocks = new Part(place.rocks);
                return true;
            }
            case 5: {
                rocksFar = new Part(place.rocksFar);
                return true;
            }
            case 6: {
                land = new Part(place.land);
                return true;
            }
            case 7: {
                vFall = put(place.fall, null);
                vBody = put(place.body, null);
                vBar = put(place.bar, null);
                for (int k = 0; k < 2; k++) vHand[k] = put(place.hands[k], null);
                vUpper = put(place.upper, null);
                vBall = put(place.ball, null);
                vRoom = put(place.room, null);
                return true;
            }
            case 8: {
                for (int i = 0; i < vCar.length; i++) {
                    vCar[i] = put(place.car[i], null);
                    vCarFar[i] = put(place.carFar[i], null);
                }
                return true;
            }
            case 9: {
                for (int i = 0; i < vGlass.length; i++) vGlass[i] = put(place.glass[i], null);
                for (int i = 0; i < vWheel.length; i++) vWheel[i] = put(place.wheel[i], null);
                for (int k = 0; k < 4; k++) vPanes[k] = put(place.panes[k], null);
                for (int k = 0; k < 2; k++) vBoard[k] = put(place.board[k], null);
                return true;
            }
            case 10: {
                if (place.runners != null) {
                    brow = place.moves.bone("Head");
                    vRunnerFar = new int[place.runners.length][];
                    vRunner = new int[place.runners.length][];
                    for (int k = 0; k < vRunner.length; k++) {
                        vRunnerFar[k] = new int[place.runners[k].on.length];
                        for (int i = 0; i < vRunnerFar[k].length; i++) if (place.runnersFar[k][i] != null) vRunnerFar[k][i] = put(place.runnersFar[k][i], null);
                        vRunner[k] = new int[place.runners[k].on.length];
                        for (int i = 0; i < vRunner[k].length; i++) if (place.runners[k].on[i] != null) vRunner[k][i] = put(place.runners[k].on[i], null);
                    }
                }
                return true;
            }
            case 11: {
                for (int k = 0; k < 2; k++) vOwn[k] = put(place.own[k], null);
                for (int k = 0; k < 2; k++) vPlate[k] = put(place.plate[k], null);
                vArm = put(place.arm, null);
                vPost = put(place.post, null);
                if (place.driver != null) {
                    vDriver = new int[place.driver.on.length];
                    for (int i = 0; i < vDriver.length; i++) if (place.driver.on[i] != null) vDriver[i] = put(place.driver.on[i], null);
                    vDriverFar = put(place.driverFar, null);
                }
                if (place.host != null) {
                    vHost = new int[place.host.on.length];
                    for (int i = 0; i < vHost.length; i++) if (place.host.on[i] != null) vHost[i] = put(place.host.on[i], null);
                }
                if (place.rival != null) {
                    vRival = new int[place.rival.on.length];
                    for (int i = 0; i < vRival.length; i++) if (place.rival.on[i] != null) vRival[i] = put(place.rival.on[i], null);
                }
                vRead = put(place.read, null);
                vCage = put(place.cage, null);
                vGate = put(place.gate, null);
                return true;
            }
            case 12: {
                vCopter[0] = put(place.copter, null);
                vCopter[1] = put(place.copterFar, null);
                vCopter[2] = put(place.blades, null);
                vCopter[3] = put(place.tailBlades, null);
                vPaper = put(place.paper, null);
                vFolder = put(place.boards, null);
                vLampPost = put(place.lampPost, null);
                vLampDark = put(place.lampDark, null);
                vLampLit = put(place.lampLit, null);
                vPane = put(place.lampPane, null);
                vCrate = put(place.crate, null);
                vRim = put(place.rim, null);
                vCabin = put(place.cabin, null);
                vKey = put(place.key, null);
                vOdeon = put(place.odeon, null);
                vSocket = put(place.socket, null);
                vFeed = put(place.feed, null);
                vLever = put(place.lever, null);
                vFuse = put(place.fuse, null);
                for (int k = 0; k < 4; k++) for (int e = 0; e < 2; e++) vWire[k][e] = put(place.wire[k][e], null);
                for (int e = 0; e < 2; e++) vSpark[e] = put(place.spark[e], null);
                if (place.grand != null) { vGrand = put(place.grand, null); vHeads = null; }
                vRinkside = put(place.rinkside, null);
                vIce = put(place.ice, null);
                vPuck = put(place.puck, null);
                vLeafOfGate = put(place.rinkGate, null);
                w.rink.row0 = 0;
                w.rink.row1 = Rink.LONG - 1;
                tScratch = texture(GL_TEXTURE_2D, GL_R8, Rink.WIDE, Rink.LONG, 0, 1, true, false);
                return true;
            }
            case 13: {
                for (int i = 0; i < Pup.PARTS; i++) {
                    vPup[i] = put(place.pup.on[i], null);
                    vPupBare[i] = put(place.pup.bare[i], null);
                }
                return true;
            }
            case 14: {
                w.tale.pup = place.pup;
                w.shore = place;
                if (place.runners != null) {
                        // once: on a new surface all goes on where it was
                        if (w.hunt.all == null) w.hunt.bring(place.runners, place.streets);
                        if (w.folder.racers == null) w.folder.bring(place.runners);
                        if (w.glass.many() == 0) w.glass.bring(place.runners);
                    }
                return true;
            }
            case 15: {
                if (place.brum != null) {
                    vBrum = new int[place.brum.on.length];
                    for (int i = 0; i < vBrum.length; i++) if (place.brum.on[i] != null) vBrum[i] = put(place.brum.on[i], null);
                    vBrumFar = new int[vBrum.length];
                    for (int i = 0; i < vBrum.length; i++) if (place.brumFar.on[i] != null) vBrumFar[i] = put(place.brumFar.on[i], null);
                    w.brum = place.brum;
                    for (int k = 0; k < 2; k++) {
                        vFolk[k] = new int[place.folk[k].on.length];
                        for (int i = 0; i < vFolk[k].length; i++) if (place.folk[k].on[i] != null) vFolk[k][i] = put(place.folk[k].on[i], null);
                        vCloth[k] = put(place.folk[k].cloth.mesh, null);
                        bCloth[k] = bLast;
                    }
                    for (int k = 0; k < 2; k++) vLeaf[k] = put(place.leaf[k], null);
                    w.folk = place.folk;
                    w.cars = place.cars;
                    w.cars.w = w;
                    vGull = new int[place.gulls.length];
                    for (int i = 0; i < vGull.length; i++) vGull[i] = put(place.gulls[i], null);
                    vTile = put(place.tile, null);
                    if (place.onlookers != null) {
                        vOnlookers = new int[place.onlookers.length][4];
                        for (int i = 0; i < vOnlookers.length; i++) for (int k = 0; k < 4; k++) vOnlookers[i][k] = put(place.onlookers[i][k], null);
                    }
                    w.crowd = place.crowd;
                    w.crowd.w = w;
                    int n = w.crowd.all.size();
                    vTown = new int[n];
                    bTown = new int[n];
                    for (int i = 0; i < n; i++) {
                        vTown[i] = put(w.crowd.all.get(i).f.cloth.mesh, null);
                        bTown[i] = bLast;
                        w.crowd.all.get(i).f.fresh = true;
                    }
                    for (int i = 0; i < vUmbrella.length; i++) {
                        Mesh u = Crowd.umbrella(Crowd.UMBRELLAS[i]);
                        vUmbrella[i] = put(u, null);
                        umbrella = u.count;
                    }
                }
                return true;
            }
            case 16: {
                bush = new Kind(place.bush, place.bushes);
                bushFar = new Kind(place.bushFar, place.bushes);
                tuft = new Kind(place.tuft, place.tufts);
                return true;
            }
            case 17: {
                tree = new Kind(place.tree, place.trees);
                treeFar = new Kind(place.treeFar, place.trees);
                treeLast = new Kind(place.treeLast, place.trees);
                return true;
            }
            case 18: {
                cypress = new Kind(place.cypress, place.cypresses);
                cypressFar = new Kind(place.cypressFar, place.cypresses);
                cypressLast = new Kind(place.cypressLast, place.cypresses);
                pine = new Kind(place.pine, place.pines);
                pineFar = new Kind(place.pineFar, place.pines);
                pineLast = new Kind(place.pineLast, place.pines);
                return true;
            }
            case 19: {
                for (int k = 0; k < 3; k++) {
                    palm[k] = new Kind(place.palm[k], place.palms[k]);
                    palmFar[k] = new Kind(place.palmFar[k], place.palms[k]);
                    palmLast[k] = new Kind(place.palmLast[k], place.palms[k]);
                }
                return true;
            }
            case 20: {
                fMany = floats(Math.max(place.posts.length, Math.max(place.bushes.length, place.tufts.length)));
                lamp = new Kind(place.lampWhole, place.posts);
                lampFar = new Kind(place.lampFar, place.posts);
                vBuoy = put(place.buoy, null);
                glBindVertexArray(vBuoy);
                bBuoy = many(w.buoys, 5);
                fBuoy = floats(w.buoys.length);
                vSpray = array();
                glBindVertexArray(vSpray);
                bSpray = many(w.spray.out, 0);
                fSpray = floats(w.spray.out.length);
                return true;
            }
            case 21: {
                vWater = array();
                glBindVertexArray(vWater);
                glBindBuffer(GL_ARRAY_BUFFER, one(3));
                glBufferData(GL_ARRAY_BUFFER, place.water.limit() * 4, place.water, GL_STATIC_DRAW);
                ByteBuffer o = place.waterOrder();
                glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, one(3));
                glBufferData(GL_ELEMENT_ARRAY_BUFFER, o.limit(), o, GL_STATIC_DRAW);
                glVertexAttribPointer(0, 3, GL_FLOAT, false, 12, 0);
                glEnableVertexAttribArray(0);
                glBindVertexArray(0);
                tGround = texture(GL_TEXTURE_2D, GL_RG16F, Place.GW, Place.GH, 0, 1, true, false);
                glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, Place.GW, Place.GH, GL_RG, GL_FLOAT, place.ground);
                tLamps = texture(GL_TEXTURE_2D, GL_RGBA32F, Place.LW * 2, Place.LH, 0, 1, false, false);
                FloatBuffer l = floats(place.lamps.length);
                l.put(place.lamps).flip();
                glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, Place.LW * 2, Place.LH, GL_RGBA, GL_FLOAT, l);
                return true;
            }
            default:
                return false;
        }
    }

    /** The pictures whose size does not hang on the screen's. */
    private void targets() {
        tSky = texture(GL_TEXTURE_2D, GL_RGBA16F, SKY_W, SKY_H, 0, SKY_LODS + 1, true, false);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
        fSky = onto(tSky);
        int[] f = new int[1];
        tShadow = shadowMap(SHADOW, f);
        fShadow = f[0];
        tClose = shadowMap(CLOSE, f);
        fClose = f[0];
        tRipple = texture(GL_TEXTURE_2D, GL_RGBA16F, 512, 512, 0, 10, true, true);
        fRipple = onto(tRipple);
        for (int k = 0; k < 2; k++) {
            tTrail[k] = texture(GL_TEXTURE_2D, GL_RGBA16F, TRAIL, TRAIL, 0, 1, true, false);
            fTrail[k] = onto(tTrail[k]);
            glClearColor(0f, 0f, 0f, 0f);
            glClear(GL_COLOR_BUFFER_BIT);
        }
        trailX = w.x;
        trailZ = w.z;
        wasX = w.x;
        wasZ = w.z;
    }

    /** The pictures that go with the screen, at the size they are drawn. */
    private void resize() {
        dirty = false;
        float base = Math.min(1f, 1200f / Math.min(sw, sh)) * wide();
        int a = Math.max(64, Math.round(sw * base) & ~1), b = Math.max(64, Math.round(sh * base) & ~1);
        if (fDraw != 0) {
            glDeleteFramebuffers(5, new int[]{fDraw, fScene, fMirror, fRays, fPane}, 0);
            glDeleteTextures(1, new int[]{tPane}, 0);
            glDeleteRenderbuffers(1, new int[]{rPane}, 0);
            glDeleteRenderbuffers(3, new int[]{rColor, rDepth, rMirror}, 0);
            glDeleteTextures(3, new int[]{tScene, tMirror, tRays}, 0);
            glDeleteFramebuffers(7, fGlow, 0);
            glDeleteTextures(7, tGlow, 0);
        }
        W = a;
        H = b;
        samples = heldSamples >= 0 ? heldSamples : quality == 0 ? 0 : Math.min(quality == 1 ? 2 : 4, Pace.SAMPLES[pace.down]);
        tScene = texture(GL_TEXTURE_2D, GL_RGBA16F, W, H, 0, 1, true, false);
        fScene = onto(tScene);
        fDraw = one(1);
        glBindFramebuffer(GL_FRAMEBUFFER, fDraw);
        rColor = one(2);
        rDepth = one(2);
        glBindRenderbuffer(GL_RENDERBUFFER, rColor);
        glRenderbufferStorageMultisample(GL_RENDERBUFFER, samples, GL_RGBA16F, W, H);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, rColor);
        glBindRenderbuffer(GL_RENDERBUFFER, rDepth);
        glRenderbufferStorageMultisample(GL_RENDERBUFFER, samples, GL_DEPTH_COMPONENT24, W, H);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rDepth);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE && samples > 0) {
            // no smoothed pictures of this kind here: drawn plain
            samples = 0;
            glBindRenderbuffer(GL_RENDERBUFFER, rColor);
            glRenderbufferStorageMultisample(GL_RENDERBUFFER, 0, GL_RGBA16F, W, H);
            glBindRenderbuffer(GL_RENDERBUFFER, rDepth);
            glRenderbufferStorageMultisample(GL_RENDERBUFFER, 0, GL_DEPTH_COMPONENT24, W, H);
        }
        mw = Math.max(32, W * 2 / 5);
        mh = Math.max(32, H * 2 / 5);
        pw = Math.max(32, W * 3 / 4);
        ph = Math.max(32, H * 3 / 4);
        tPane = texture(GL_TEXTURE_2D, GL_RGBA16F, pw, ph, 0, 1, true, false);
        fPane = onto(tPane);
        rPane = one(2);
        glBindRenderbuffer(GL_RENDERBUFFER, rPane);
        glRenderbufferStorageMultisample(GL_RENDERBUFFER, 0, GL_DEPTH_COMPONENT24, pw, ph);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rPane);
        tMirror = texture(GL_TEXTURE_2D, GL_RGBA16F, mw, mh, 0, 1, true, false);
        fMirror = onto(tMirror);
        rMirror = one(2);
        glBindRenderbuffer(GL_RENDERBUFFER, rMirror);
        glRenderbufferStorageMultisample(GL_RENDERBUFFER, 0, GL_DEPTH_COMPONENT24, mw, mh);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, rMirror);
        int x = W, y = H;
        for (int k = 0; k < 7; k++) {
            x = Math.max(2, x / 2);
            y = Math.max(2, y / 2);
            gw[k] = x;
            gh[k] = y;
            tGlow[k] = texture(GL_TEXTURE_2D, GL_R11F_G11F_B10F, x, y, 0, 1, true, false);
            fGlow[k] = onto(tGlow[k]);
        }
        tRays = texture(GL_TEXTURE_2D, GL_R11F_G11F_B10F, gw[1], gh[1], 0, 1, true, false);
        fRays = onto(tRays);
    }

    private float wide() { return heldSize > 0f ? heldSize : (quality == 0 ? 0.62f : quality == 1 ? 0.82f : 1f) * Pace.SIZES[pace.down]; }

    void quality(int q) {
        quality = q;
        pace.anew();
        dirty = true;
    }

    /** The share of the screen it is asked to be drawn at now. */
    float asked() { return wide(); }

    /** For the trial: drawn so large and so smooth, whatever comes; 0, as it was. */
    void hold(float size, int samples) {
        heldSize = size;
        heldSamples = size > 0f ? samples : -1;
        dirty = true;
    }

    int percent() { return Math.round(100f * W / Math.max(sw, 1)); }

    // ---- the weather: its sky and its shadows ----

    private void weather() {
        mood = w.mood;
        float[] m = MOODS[mood];
        double a = Math.toRadians(m[0]), e = Math.toRadians(m[1]);
        sun[0] = (float) (Math.cos(a) * Math.cos(e));
        sun[1] = (float) Math.sin(e);
        sun[2] = (float) (Math.sin(a) * Math.cos(e));
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glDisable(GL_BLEND);
        glBindFramebuffer(GL_FRAMEBUFFER, fSky);
        glViewport(0, 0, SKY_W, SKY_H);
        pSky.use().set("uNight", mood == World.NIGHT ? 1f : 0f).set("uSun", sun[0], sun[1], sun[2]).set("uCover", m[5]).set("uStorm", m[6]).set("uSeed", m[7]);
        // in pieces, so no one of them holds the screen up too long
        glEnable(GL_SCISSOR_TEST);
        for (int j = 0; j < 8; j++) for (int i = 0; i < 8; i++) {
            glScissor(i * SKY_W / 8, j * SKY_H / 8, SKY_W / 8, SKY_H / 8);
            full();
            if (i == 7) glFinish();
        }
        glDisable(GL_SCISSOR_TEST);
        bind(15, GL_TEXTURE_2D, tSky);
        glGenerateMipmap(GL_TEXTURE_2D);
        // the shadows of all that stands still
        standing();
    }

    // which piece of the town the standing shadows are cast for: by the sea, past the river, or on the cape
    private int part;

    /** The shadows of all that stands still, for the piece one is in. */
    private void standing() {
        if (part == 2) light(shadowMat, new float[]{-800f, -2f, -300f}, new float[]{-270f, 44f, 190f}); else if (part == 1) light(shadowMat, new float[]{-450f, 4f, 60f}, new float[]{-100f, 72f, 300f}); else light(shadowMat, new float[]{-250f, -3f, -255f}, new float[]{345f, 62f, 212f});
        glBindFramebuffer(GL_FRAMEBUFFER, fShadow);
        glViewport(0, 0, SHADOW, SHADOW);
        glEnable(GL_DEPTH_TEST);
        glDepthMask(true);
        glDepthFunc(GL_LEQUAL);
        glClear(GL_DEPTH_BUFFER_BIT);
        glEnable(GL_POLYGON_OFFSET_FILL);
        glPolygonOffset(1.6f, 3f);
        pDepth.use().matrix("uVP", shadowMat).matrix("uPut", ONE);
        town.all();
        townNear.all();
        houses.cast();
        rocks.all();
        land.all();
        pDepths.use().matrix("uVP", shadowMat);
        for (int k = 0; k < 3; k++) palm[k].all();
        bush.all();
        lamp.all();
        tree.all();
        cypressFar.all();
        pineFar.all();
        glDisable(GL_POLYGON_OFFSET_FILL);
        first = true;
    }

    /** The sun's view of a box. */
    private void light(float[] o, float[] lo, float[] hi) {
        float[] r = {-sun[2], 0f, sun[0]}, u = new float[3], v = new float[16], p = new float[3];
        float l = (float) Math.sqrt(r[0] * r[0] + r[2] * r[2]);
        r[0] /= l;
        r[2] /= l;
        u[0] = sun[1] * r[2] - sun[2] * r[1];
        u[1] = sun[2] * r[0] - sun[0] * r[2];
        u[2] = sun[0] * r[1] - sun[1] * r[0];
        M4.view(v, r, u, sun, 0f, 0f, 0f);
        float[] a = {1e9f, 1e9f, 1e9f}, b = {-1e9f, -1e9f, -1e9f};
        for (int i = 0; i < 8; i++) {
            M4.point(p, v, (i & 1) == 0 ? lo[0] : hi[0], (i & 2) == 0 ? lo[1] : hi[1], (i & 4) == 0 ? lo[2] : hi[2]);
            for (int k = 0; k < 3; k++) {
                a[k] = Math.min(a[k], p[k]);
                b[k] = Math.max(b[k], p[k]);
            }
        }
        M4.ortho(o, a[0], b[0], a[1], b[1], -b[2] - 2f, -a[2] + 2f);
        M4.mul(o, o, v);
    }

    // ---- a frame ----

    private int[] vBrum, vBrumFar;
    // the mirror in the street: its picture, and whether it is in view
    private int tPane, fPane, rPane, pw, ph;
    private boolean paned, clipped;

    /** What moves by itself: the machine, with the hands on its bar if it is ridden; the brum, if on foot. */
    private final int[] vHand = new int[2];
    private int vUpper;

    /** Whether the eye is that of who drives. */
    private boolean within() { return w.wheeled() && w.cars.truck.drives() && w.cars.truck.cabin && w.tale.cam == null && w.held5 == null && !w.room.open; }

    /** How much of a small lamp is on in the cab, by the mood. */
    private static final float[] LIT = {0.35f, 0f, 0.35f, 0.55f, 0.15f};

    private void rider(Program p) {
        ridden(p);
        if (hall1) outdoors(p);
    }

    private void ridden(Program p) {
        inside(p, w.x, w.y, w.z);
        // at the wheel one sees the street, and nothing of oneself
        if (within() && p != pDepth) return;
        if (w.foot && vBrum != null) {
            // plainer in its shadow, in the mirror, and from far off
            float ex = w.x - w.eyeX, ey = w.y - w.eyeY, ez = w.z - w.eyeZ;
            boolean plain = p == pDepth || clipped || ex * ex + ey * ey + ez * ez > 13f * 13f;
            Mesh[] on = plain ? place.brumFar.on : place.brum.on;
            int[] v = plain ? vBrumFar : vBrum;
            p.set("uHot", p == pDepth ? 0f : w.heat.glow * (0.86f + 0.14f * M4.sin(w.time * 2.1f)));
            if (!w.room.open || clipped) for (int i = 0; i < v.length; i++) {
                if (on[i] == null) continue;
                p.matrix("uPut", place.brum.put[i]);
                draw(v[i], on[i].count);
            }
            p.set("uHot", 0f);
            float dx = w.leftX - w.eyeX, dz = w.leftZ - w.eyeZ;
            if (dx * dx + dz * dz > 110f * 110f) return;
            p.set("uIn", 0f, 0f);
        }
        p.matrix("uPut", w.bar);
        draw(vBar, place.bar.count);
        if (!w.foot) {
            draw(vHand[1], place.hands[1].count);
            if (w.tale.hauls()) p.matrix("uPut", w.tale.hand);
            draw(vHand[0], place.hands[0].count);
            if (w.tale.hauls()) {
                p.matrix("uPut", w.tale.upper);
                draw(vUpper, place.upper.count);
            }
        }
        p.matrix("uPut", w.place);
        draw(vBody, place.body.count);
        p.set("uIn", 0f, 0f);
    }

    private int vRinkside, vIce, vPuck, vLeafOfGate, tScratch;
    private boolean iced;
    private final float[] icePut = new float[16], puckPut = new float[16], onIce = new float[12], lies = new float[3];
    private int[] vRival;

    /** The boards round the ice, its goals, its gate, the puck; the ice too, unless it is that which they are seen in. */
    private void rink(Program p, boolean ice) {
        if (Arena.lot == null || !Arena.near(w.eyeX, w.eyeZ, 62f)) return;
        boolean shade = p == pDepth;
        if (!shade && ice && !seen(Rink.x(0f, 0f), Rink.top() + 0.5f, Rink.z(0f, 0f), 7.6f)) return;
        Rink r = w.rink;
        float day = 0.25f;
        p.set("uIn", 1f, day);
        M4.place(icePut, Rink.x(0f, 0f), Rink.top(), Rink.z(0f, 0f), Arena.lot.yaw, 0f, 0f);
        p.matrix("uPut", icePut);
        draw(vRinkside, place.rinkside.count);
        // the gate's leaf turns out, away from the ice
        M4.place(onePut, (Rink.GATE_X - Rink.GATE_HALF) * Rink.S, 0f, -Rink.L * Rink.S - Arena.THICK * 0.5f, -1.9f * r.gate * r.gate * (3f - 2f * r.gate), 0f, 0f);
        M4.mul(turned, icePut, onePut);
        p.matrix("uPut", turned);
        draw(vLeafOfGate, place.rinkGate.count);
        // those that are in lie where they went in
        for (int e = -1; e <= 1; e += 2) for (int k = (e > 0 ? r.mine : r.theirs) - (r.loose(e) ? 1 : 0) - 1; k >= 0; k--) {
            Rink.slot(k, e, lies);
            M4.place(puckPut, lies[0] * Rink.S, lies[2] - r.sunk(), lies[1] * Rink.S, k * 1.7f, 0f, 0f);
            M4.mul(turned, icePut, puckPut);
            p.matrix("uPut", turned);
            draw(vPuck, place.puck.count);
        }
        if (r.on) {
            M4.place(puckPut, r.px * Rink.S, r.high - (r.goal >= 0f ? r.sunk() : 0f), r.pz * Rink.S, r.turn, (r.goal >= 0f ? 0f : 0.25f) * Math.min(1f, r.high) * M4.sin(r.t * 7f), 0f);
            M4.mul(turned, icePut, puckPut);
            p.matrix("uPut", turned);
            draw(vPuck, place.puck.count);
        }
        if (ice && !shade) {
            // what stands on it, for its shadows: the brum's feet, the puck, the feet of the other
            float s = M4.sin(r.yaw - Arena.lot.yaw), c = M4.cos(r.yaw - Arena.lot.yaw);
            onIce[0] = r.mx * Rink.S - 0.42f * s;
            onIce[1] = r.mz * Rink.S + 0.42f * c;
            onIce[2] = r.on ? 0.62f : 0f;
            onIce[4] = r.px * Rink.S;
            onIce[5] = r.pz * Rink.S;
            onIce[6] = r.on ? 0.36f / (1f + r.high) : 0f;
            onIce[7] = r.high;
            s = M4.sin(r.rival.yaw - Arena.lot.yaw);
            c = M4.cos(r.rival.yaw - Arena.lot.yaw);
            onIce[8] = r.rival.x * Rink.S - 0.42f * s;
            onIce[9] = r.rival.z * Rink.S + 0.42f * c;
            onIce[10] = r.rival.here() ? 0.62f : 0f;
            p.matrix("uPut", icePut).fours("uOnIce", onIce);
            draw(vIce, place.ice.count);
        }
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
    }

    private boolean dreamt;
    private boolean settles;
    private int vDream, bDream, fLook, tLook;
    private java.nio.FloatBuffer seenThere;

    /** One look down the lane, small, taken back out of the machine and put down spot by spot. */
    private void keeps() {
        int n = Dream.SIDE;
        // the wet stones throw back the picture before: so each look is drawn twice
        if (settles = !settles) return;
        if (tLook == 0) {
            tLook = texture(GL_TEXTURE_2D, GL_RGBA16F, n, n, 0, 1, false, false);
            fLook = onto(tLook);
            seenThere = java.nio.ByteBuffer.allocateDirect(n * n * 16).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer();
        }
        // out of the many samples first, then down to its own size
        glBindFramebuffer(GL_READ_FRAMEBUFFER, fDraw);
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, fScene);
        glBlitFramebuffer(0, 0, W, H, 0, 0, W, H, GL_COLOR_BUFFER_BIT, GL_NEAREST);
        glBindFramebuffer(GL_READ_FRAMEBUFFER, fScene);
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, fLook);
        glBlitFramebuffer(0, 0, W, H, 0, 0, n, n, GL_COLOR_BUFFER_BIT, GL_NEAREST);
        glBindFramebuffer(GL_FRAMEBUFFER, fLook);
        seenThere.position(0);
        glReadPixels(0, 0, n, n, GL_RGBA, GL_FLOAT, seenThere);
        w.dream.put(seenThere, back, new float[]{w.eyeX, w.eyeY, w.eyeZ});
    }

    /** The lane as it was put down. */
    private void dream() {
        Dream d = w.dream;
        if (vDream == 0) {
            vDream = array();
            bDream = one(3);
        }
        glBindVertexArray(vDream);
        if (d.fresh) {
            d.fresh = false;
            glBindBuffer(GL_ARRAY_BUFFER, bDream);
            glBufferData(GL_ARRAY_BUFFER, d.spots.limit(), d.spots, GL_STATIC_DRAW);
            for (int i = 0; i < 3; i++) glEnableVertexAttribArray(i);
            glVertexAttribPointer(0, 4, GL_FLOAT, false, 24, 0);
            glVertexAttribPointer(1, 4, GL_UNSIGNED_BYTE, true, 24, 16);
            glVertexAttribPointer(2, 4, GL_UNSIGNED_BYTE, true, 24, 20);
        }
        glBindFramebuffer(GL_FRAMEBUFFER, fDraw);
        glViewport(0, 0, W, H);
        glClearColor(0.0030f, 0.0058f, 0.0125f, 0f);
        glDisable(GL_BLEND);
        glDisable(GL_CULL_FACE);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glDepthMask(true);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glClearColor(0f, 0f, 0f, 0f);
        boolean folds = d.fold < Dream.FAR;
        pDream.use().matrix("uVP", vp).set("uEye", w.eyeX, w.eyeY, w.eyeZ).set("uT", d.t).set("uFocal", H * 0.5f / tanY).set("uMost", W * 0.16f);
        pDream.set("uFold", M4.cos(w.eyeYaw), M4.sin(w.eyeYaw), d.fold, folds ? 1f : 0f).set("uHole", d.hole[0], d.hole[1], d.hole[2], d.which == Dream.CHERRY ? d.taken : 0f);
        pDream.fours("uStood", d.stood).fours("uGone", d.gone);
        pDream.set("uFloor", d.floor[0], d.floor[1], d.floor[2]).set("uUnder", 1f);
        // first what is seen in the wet stones, upside down under them; then the stones, with gaps where they are wet
        glDrawArraysInstanced(GL_POINTS, 0, d.count, folds ? 2 : 1);
        glClear(GL_DEPTH_BUFFER_BIT);
        pDream.set("uUnder", 0f);
        glDrawArraysInstanced(GL_POINTS, 0, d.count, folds ? 2 : 1);
        sent = d.count * (folds ? 4 : 2);
        glBindVertexArray(vNone);
    }

    // how bright the lamps within are
    private float room;
    private int[] vGull;
    private int vTile;

    /** The gulls, wherever they are; the bits of tile on the eaves, and the one that falls. */
    private void aloft(Program p) {
        if (vGull == null || !Aloft.on || w.room.open) return;
        for (Gulls.One g : w.gulls.all) {
            if (!w.gulls.there(g) || d2(g.x, g.z) > 280f * 280f || !seen(g.x, g.y, g.z, 0.8f)) continue;
            M4.place(benchPut, g.x, g.y, g.z, g.yaw, g.nose, g.lean);
            p.matrix("uPut", benchPut);
            draw(vGull[g.pose], place.gulls[g.pose].count);
        }
        Aloft a = w.aloft;
        for (Aloft.Bit b : a.bits) if (b.gone <= 0f && d2(b.x, b.z) < 45f * 45f && seen(b.x, b.y, b.z, 0.3f)) {
            M4.place(benchPut, b.x, b.y + 0.035f, b.z, b.x, 0f, 0f);
            p.matrix("uPut", benchPut);
            draw(vTile, place.tile.count);
        }
        if (a.falls || a.lies) {
            M4.place(benchPut, a.x, a.y, a.z, a.spin * 0.4f, a.falls ? a.spin : 0f, 0f);
            p.matrix("uPut", benchPut);
            draw(vTile, place.tile.count);
        }
        p.matrix("uPut", ONE);
    }

    private int[][] vOnlookers;
    private final float[] benchPut = new float[16];

    private float d2(float x, float z) { return (x - w.eyeX) * (x - w.eyeX) + (z - w.eyeZ) * (z - w.eyeZ); }

    /** The people on the benches round the ice. */
    private void onlookers(Program p) {
        if (Arena.lot == null || vOnlookers == null || !w.benches.there) return;
        // right under lamps of their own, and whiter ones
        p.set("uRoom", 1.75f * room, 1.42f * room, 1.05f * room);
        for (int i = 0; i < Benches.MANY; i++) {
            int up = w.benches.place(i, benchPut);
            if (up < 0) continue;
            float x = benchPut[12], y = benchPut[13], z = benchPut[14];
            if (!seen(x, y + 0.7f, z, 1.0f)) continue;
            inside(p, x, y + 0.5f, z);
            p.matrix("uPut", benchPut);
            int k = Benches.look(i);
            if (d2(x, z) > 11f * 11f || w.eyeY > y + 6f) up += 2;
            draw(vOnlookers[k][up], place.onlookers[k][up].count);
        }
        p.matrix("uPut", ONE).set("uIn", 0f, 0f).set("uRoom", room, 0.70f * room, 0.42f * room);
    }

    /** The one who plays the far half. */
    private void rival(Program p) {
        Rival r = w.rink.rival;
        if (Arena.lot == null || vRival == null || !r.here() || !w.foot || !Arena.near(w.eyeX, w.eyeZ, 60f)) return;
        float x = Rink.x(r.x, r.z), z = Rink.z(r.x, r.z);
        if (!clipped && !seen(x, Rink.top() + 1f, z, 1.6f)) return;
        inside(p, x, Rink.top(), z);
        for (int k = 0; k < vRival.length; k++) if (place.rival.on[k] != null) {
            p.matrix("uPut", place.rival.put[k]);
            draw(vRival[k], place.rival.on[k].count);
        }
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
    }

    /** What stands on the ice, upside down in it, when the eye is in the hall; and the ice's new scratches. */
    private void iced() {
        iced = false;
        if (Arena.lot == null || !Arena.near(w.eyeX, w.eyeZ, 62f)) return;
        Rink r = w.rink;
        if (r.row1 >= r.row0) {
            bind(15, GL_TEXTURE_2D, tScratch);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
            r.ice.position(r.row0 * Rink.WIDE);
            glTexSubImage2D(GL_TEXTURE_2D, 0, 0, r.row0, Rink.WIDE, r.row1 - r.row0 + 1, GL_RED, GL_UNSIGNED_BYTE, r.ice.slice());
            r.ice.position(0);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            r.row0 = Rink.LONG;
            r.row1 = -1;
        }
        if (quality == 0 || paned || !Arena.in(w.eyeX, w.eyeY, w.eyeZ)) return;
        iced = true;
        // turned over about the ice's top
        float top = Rink.top();
        System.arraycopy(ONE, 0, flip, 0, 16);
        flip[5] = -1f;
        flip[13] = 2f * top;
        M4.mul(iceVP, vp, flip);
        bind(8, GL_TEXTURE_2D, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, fPane);
        glViewport(0, 0, pw, ph);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glDisable(GL_CULL_FACE);
        look(iceVP);
        clipped = true;
        Program p = scene(pSolid, iceVP, 0f).set("uNear", 1f);
        rider(p);
        rival(p);
        clipped = false;
        rink(scene(pSolid, iceVP, 0f).set("uNear", 0f), false);
        look(vp);
        glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, new int[]{GL_DEPTH_ATTACHMENT}, 0);
    }

    private final float[] iceVP = new float[16];

    /** The ball, wherever the waves have it. */
    private void ball(Program p) {
        Prologue q = w.tale;
        float dx = q.ballX - w.eyeX, dz = q.ballZ - w.eyeZ;
        if (place.pup == null || q.step == Prologue.TITLE || p != pDepth && (dx * dx + dz * dz > 160f * 160f || !seen(q.ballX, q.ballY, q.ballZ, 0.6f))) return;
        M4.place(ballPut, q.ballX, q.ballY, q.ballZ, q.ballYaw, -q.ballTurn, 0.4f);
        p.matrix("uPut", ballPut);
        draw(vBall, place.ball.count);
        p.matrix("uPut", ONE);
    }

    /** The puppy: with its coat near by, bare far off. */
    private void pup(Program p, boolean plain) {
        if (p != pDepth || w.tale.filmed()) ball(p);
        Pup d = place.pup;
        if (d == null || d.away && !w.tale.filmed() || w.tale.step == Prologue.TITLE) return;
        float dx = d.put[0][12] - w.eyeX, dy = d.put[0][13] - w.eyeY, dz = d.put[0][14] - w.eyeZ, far = dx * dx + dy * dy + dz * dz;
        // fifteen pieces: only where there is something to see of them
        if (p == pDepth && !w.tale.filmed() && Math.abs(d.put[0][12] - w.x) + Math.abs(d.put[0][14] - w.z) > 14f) return;
        // where it is put, not where it stands by itself: carried, it is with the brum
        if (p != pDepth && (far > 120f * 120f || !seen(d.put[0][12], d.put[0][13], d.put[0][14], 1.4f)) && !w.tale.filmed()) return;
        boolean bare = plain || far > 24f * 24f;
        inside(p, d.put[0][12], d.put[0][13], d.put[0][14]);
        p.set("uWet", d.wet);
        for (int i = 0; i < Pup.PARTS; i++) {
            p.matrix("uPut", d.put[i]);
            draw(bare ? vPupBare[i] : vPup[i], (bare ? d.bare[i] : d.on[i]).count);
        }
        p.set("uWet", 0f).set("uIn", 0f, 0f);
    }

    private final int[][] vFolk = new int[2][];
    private final int[] vCloth = new int[2], bCloth = new int[2], vLeaf = new int[2];
    private final float[] leafPut = new float[16], doorAt = new float[2];
    private boolean bySide;

    /** Those who stand by the vets' door. */
    private void folk(Program p) {
        if (vFolk[0] == null) return;
        for (int k = 0; k < 2; k++) {
            Folk f = place.folk[k];
            float dx = f.x - w.eyeX, dz = f.z - w.eyeZ;
            if (f.gone || dx * dx + dz * dz > 90f * 90f || p != pDepth && !seen(f.x, f.y + 0.9f, f.z, 1.2f)) continue;
            // the cloth as it hangs in this frame
            glBindBuffer(GL_ARRAY_BUFFER, bCloth[k]);
            f.cloth.now.clear();
            if (p == pDepth || !bySide) glBufferSubData(GL_ARRAY_BUFFER, 0, f.cloth.mesh.verts * Mesh.BYTES, f.cloth.now);
            if (p != pDepth) inside(p, f.x, f.y, f.z);
            p.matrix("uPut", ONE);
            draw(vCloth[k], f.cloth.mesh.count);
            for (int i = 0; i < vFolk[k].length; i++) if (f.on[i] != null) {
                p.matrix("uPut", f.put[i]);
                draw(vFolk[k][i], f.on[i].count);
            }
        }
        p.matrix("uPut", ONE);
    }

    private int[] vTown, bTown;
    private final int[] vUmbrella = new int[Crowd.UMBRELLAS.length];
    private int umbrella;
    private final float[] umbrellaPut = new float[16];

    /** Those in the streets, one piece each; what they hold over their heads. In the shadows by the brum, only those beside it. */
    private void town(Program p) {
        if (vTown == null) return;
        boolean shade = p == pDepth, below = high();
        for (int i = 0; i < vTown.length; i++) {
            Crowd.One o = w.crowd.all.get(i);
            Folk f = o.f;
            float dx = f.x - (shade ? w.x : w.eyeX), dz = f.z - (shade ? w.z : w.eyeZ), d = dx * dx + dz * dz;
            if (f.gone || d > (shade ? 36f : below ? 1600f : 5600f) || !shade && !seen(f.x, f.y + 1f, f.z, 1.3f)) continue;
            if (f.fresh) {
                glBindBuffer(GL_ARRAY_BUFFER, bTown[i]);
                f.cloth.now.clear();
                glBufferSubData(GL_ARRAY_BUFFER, 0, f.cloth.mesh.verts * Mesh.BYTES, f.cloth.now);
                f.fresh = false;
            }
            if (!shade) inside(p, f.x, f.y, f.z);
            p.matrix("uPut", ONE);
            draw(vTown[i], f.cloth.mesh.count);
            if (o.kind == 0 || f.holds < 0.2f) continue;
            // leant a little into the wind; folded, a stick
            M4.place(umbrellaPut, o.at[0], o.at[1], o.at[2], f.yaw, -0.10f * o.open, 0.06f);
            float k = 0.10f + 0.90f * o.open;
            for (int c = 0; c < 3; c++) {
                umbrellaPut[c] *= k;
                umbrellaPut[8 + c] *= k;
            }
            p.matrix("uPut", umbrellaPut);
            draw(vUmbrella[o.umbrella], umbrella);
        }
        p.matrix("uPut", ONE);
        if (!shade) p.set("uIn", 0f, 0f);
    }

    private final int[] vCar = new int[Cars.KINDS.length], vCarFar = new int[Cars.KINDS.length], vGlass = new int[Carriage.DIMS.length], vWheel = new int[Carriage.DIMS.length * 2];
    private int vArm, vPost, vDriverFar;
    private int[] vDriver;
    private final float[] carPut = new float[16], wheelPut = new float[16], onePut = new float[16];

    /** The cars, their wheels; the barriers they go through. Into the brum's shadows, only those beside it. */
    private void cars(Program p) {
        if (w.cars == null) return;
        boolean shade = p == pDepth;
        for (int i = 0; i < w.cars.all.length; i++) {
            Cars.Car c = w.cars.all[i];
            float dx = c.x - (shade ? w.x : w.eyeX), dz = c.z - (shade ? w.z : w.eyeZ), d = dx * dx + dz * dz;
            if (d > (shade ? 49f : 280f * 280f) || !shade && !seen(c.x, c.y + 0.8f, c.z, 2.8f)) continue;
            boolean near = d < NEAR * NEAR && !shade;
            float slope = Cars.slope(c);
            M4.place(carPut, c.x, c.y + c.dip, c.z, c.yaw, slope + c.pitch, c.roll + c.lean);
            p.matrix("uPut", carPut);
            // of one's own nothing, from within: the street is all there is to see; but its shadow goes before it
            if (!shade && c.look == Cars.OWN && within()) continue;
            draw((near ? vCar : vCarFar)[c.look], (near ? place.car : place.carFar)[c.look].count);
            if (c.duty && vDriver != null) {
                boolean fine = d < 60f * 60f && !shade;
                if (fine) {
                    // who sits at its wheel, moving
                    w.cars.duty.pose(place.driver);
                    p.set("uNear", d < 26f * 26f ? 1f : 0f);
                    for (int k = 0; k < vDriver.length; k++) if (place.driver.on[k] != null) {
                        p.matrix("uPut", place.driver.put[k]);
                        draw(vDriver[k], place.driver.on[k].count);
                    }
                    p.set("uNear", 0f);
                } else {
                    p.matrix("uPut", carPut);
                    draw(vDriverFar, place.driverFar.count);
                }
            }
            if (c.look == Cars.OWN && near) {
                M4.place(onePut, Carriage.SEAT_X, 1.58f, -0.60f, 0f, -Carriage.LEANT, -c.steer * 2.6f);
                M4.mul(wheelPut, carPut, onePut);
                p.matrix("uPut", wheelPut);
                draw(vRim, place.rim.count);
                p.set("uIn", 0f, 0f);
            }
            // farther off its wheels are of one piece with it
            if (!near) continue;
            M4.place(carPut, c.x, c.y, c.z, c.yaw, slope, c.lean);
            float[] m = Carriage.DIMS[c.kind];
            for (int k = 0; k < 4; k++) {
                int side = k % 2;
                M4.place(onePut, (side == 0 ? 1f : -1f) * Carriage.track(c.kind), m[5], k < 2 ? -m[4] : m[4], k < 2 ? c.steer : 0f, -c.spin % 6.28318f, 0f);
                M4.mul(wheelPut, carPut, onePut);
                p.matrix("uPut", wheelPut);
                draw(vWheel[c.kind * 2 + side], place.wheel[c.kind * 2 + side].count);
            }
        }
        if (!shade) for (int k = 0; k < Cars.BARS.length; k++) {
            float[] b = Cars.BARS[k];
            float dx = b[0] - w.eyeX, dz = b[2] - w.eyeZ;
            if (dx * dx + dz * dz > 200f * 200f) continue;
            // two arms, a half of the road each
            for (int e = 0; e < 2; e++) {
                float turn = b[3] + (e == 0 ? 0f : 3.14159f), h = b[4] + 0.35f;
                M4.place(carPut, b[0] - h * M4.cos(turn), b[1], b[2] - h * M4.sin(turn), turn, 0f, 0f);
                p.matrix("uPut", carPut);
                draw(vPost, place.post.count);
                M4.place(carPut, b[0] - h * M4.cos(turn), b[1] + 0.95f, b[2] - h * M4.sin(turn), turn, 0f, 0f);
                M4.place(onePut, 0f, 0f, 0f, 0f, 0f, 1.35f * w.cars.up[k]);
                M4.mul(wheelPut, carPut, onePut);
                for (int i = 0; i < 3; i++) wheelPut[i] *= h - 0.15f;
                p.matrix("uPut", wheelPut);
                draw(vArm, place.arm.count);
            }
        }
        p.matrix("uPut", ONE);
    }

    /** How near a car's own wheels turn and one sees into it. */
    private static final float NEAR = 42f;

    /** The panes of the cars close by, over all that is drawn: one sees through them. */
    private void panes() {
        if (w.cars == null) return;
        Program p = null;
        for (int k = 0; k < 4; k++) {
            Lot a = k == 0 ? Home.lot : k == 1 ? Loft.lot : k == 2 ? Council.lot : Odeon.lot;
            if (a == null || Math.abs(w.eyeX - a.mx) + Math.abs(w.eyeZ - a.mz) > 150f || (k == 3 ? !seen(a.mx, a.floor + 5f, a.mz, 21f) : !seen((k == 1 ? Loft.base : a).box, 0))) continue;
            if (p == null) p = clear();
            draw(vPanes[k], place.panes[k].count);
        }
        for (int i = 0; i < w.cars.all.length; i++) {
            Cars.Car c = w.cars.all[i];
            float dx = c.x - w.eyeX, dz = c.z - w.eyeZ;
            if (dx * dx + dz * dz >= NEAR * NEAR || !seen(c.x, c.y + 0.8f, c.z, 2.8f)) continue;
            if (p == null) p = clear();
            // the windscreen one looks through is not to be seen
            if (c.look == Cars.OWN && within()) continue;
            M4.place(carPut, c.x, c.y + c.dip, c.z, c.yaw, Cars.slope(c) + c.pitch, c.roll + c.lean);
            p.matrix("uPut", carPut);
            draw(vGlass[c.kind], place.glass[c.kind].count);
        }
        if (p == null) return;
        p.matrix("uPut", ONE).set("uClear", 0f);
        glDepthMask(true);
        glDisable(GL_BLEND);
    }

    private Program clear() {
        Program p = scene(pSolid, vp, 0f).set("uNear", 0f).set("uClear", 1f);
        glEnable(GL_BLEND);
        glBlendFuncSeparate(GL_ONE, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
        glDepthMask(false);
        return p;
    }

    private int[][] vRunner, vRunnerFar;
    private final int[] vBoard = new int[2];
    private final float[] relic = new float[16];

    /** Those who run, alight as far as they are; the boards off their brows; one of those on the shelf at home. */
    private void runaways(Program p) {
        if (vRunner == null) return;
        boolean shade = p == pDepth;
        for (int k = 0; k < Hunt.MANY; k++) {
            Runaway a = w.hunt.all[k];
            if (a.state == Runaway.AWAY) continue;
            float dx = a.x - w.eyeX, dz = a.z - w.eyeZ, d = dx * dx + dz * dz;
            if (d < (shade ? 1000f : 185f * 185f) && (shade || seen(a.x, a.y + 1.2f, a.z, 1.8f))) {
                inside(p, a.x, a.y, a.z);
                if (!shade && a.guest) p.set("uRoom", 1.75f * room, 1.42f * room, 1.05f * room);
                if (!shade) p.set("uBlaze", a.burning());
                if (!shade) p.set("uHot", Math.min(1f, a.hot * 1.15f) * (0.88f + 0.12f * M4.sin(w.time * 5.3f + k)));
                boolean far = a.guest && (d > 11f * 11f || w.eyeY > a.y + 6f);
                for (int i = 0; i < vRunner[k].length; i++) if (a.b.on[i] != null) {
                    p.matrix("uPut", a.b.put[i]);
                    if (far) draw(vRunnerFar[k][i], place.runnersFar[k][i].count); else draw(vRunner[k][i], a.b.on[i].count);
                }
                if (!shade) p.set("uHot", 0f).set("uBlaze", 0f);
                if (!shade && a.guest) p.set("uRoom", room, 0.70f * room, 0.42f * room);
                if (!a.bare && !shade) {
                    p.matrix("uPut", a.b.put[brow]);
                    draw(vBoard[0], place.board[0].count);
                }
            }
            if (a.bare && !a.guest && !shade && d < 60f * 60f) {
                p.matrix("uPut", a.plate);
                draw(vBoard[1], place.board[1].count);
            }
        }
        if (w.hunt.done && !shade && Loft.lot != null && Math.abs(w.eyeX - Loft.lot.mx) + Math.abs(w.eyeZ - Loft.lot.mz) < 30f) {
            // on its little stand, leaning back; larger than life, as what is kept is
            inside(p, House.x(Loft.RELIC[0], Loft.RELIC[2]), Loft.lot.floor + 1.5f, House.z(Loft.RELIC[0], Loft.RELIC[2]));
            M4.place(relic, House.x(Loft.RELIC[0], Loft.RELIC[2]), Loft.lot.floor + Loft.RELIC[1] + 0.115f, House.z(Loft.RELIC[0], Loft.RELIC[2]), Loft.lot.yaw + Loft.RELIC_TURN, 0.22f, 0f);
            for (int i = 0; i < 12; i++) relic[i] *= 2.1f;
            p.matrix("uPut", relic);
            draw(vBoard[1], place.board[1].count);
            p.set("uIn", 0f, 0f);
        }
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
    }

    private final int[] vCopter = new int[4];
    private int vPaper, vFolder;
    private int vLampPost, vLampDark, vLampLit, vPane, vCrate, vRim, vKey, vCabin;
    private Kind lamp, lampFar;
    private final float[] lampSent = new float[2];
    private final float[] flown = new float[16], turned = new float[16], both = new float[16];

    /** The helicopter, its blades about. */
    private void copter(Program p) {
        Copter c = w.copter;
        if (!c.up || vCopter[0] == 0 || w.room.open) return;
        float dx = c.x - w.eyeX, dy = c.y - w.eyeY, dz = c.z - w.eyeZ, d = dx * dx + dy * dy + dz * dz;
        if (d > 1100f * 1100f || !seen(c.x, c.y + 1.8f, c.z, 9f)) return;
        boolean near = d < 75f * 75f;
        M4.place(flown, c.x, c.y, c.z, c.yaw, c.nose(), c.lean());
        p.matrix("uPut", flown);
        draw(vCopter[near ? 0 : 1], (near ? place.copter : place.copterFar).count);
        M4.place(turned, 0f, Copter.MAST, 0f, c.spin, 0f, 0f);
        M4.mul(both, flown, turned);
        p.matrix("uPut", both);
        draw(vCopter[2], place.blades.count);
        if (near) {
            M4.place(turned, 0.24f, Copter.TAIL_Y, Copter.TAIL_Z, 0f, c.spin * 2f, 0f);
            M4.mul(both, flown, turned);
            p.matrix("uPut", both);
            draw(vCopter[3], place.tailBlades.count);
        }
        p.matrix("uPut", ONE);
    }

    /** Those who run over the roofs, the sheets that lie there; the folder, falling or on the shelf. */
    private void racers(Program p) {
        Folder f = w.folder;
        if (vRunner == null || f.racers == null) return;
        boolean shade = p == pDepth;
        for (Racer a : f.racers) {
            float dx = a.x - w.eyeX, dz = a.z - w.eyeZ, d = dx * dx + dz * dz;
            if (a.state == Racer.AWAY || d > (shade ? 180f : 200f * 200f) || !shade && !seen(a.x, a.y + 1.2f, a.z, 1.8f)) continue;
            if (!shade) inside(p, a.x, a.y, a.z);
            for (int i = 0; i < vRunner[a.who].length; i++) if (a.b.on[i] != null) {
                p.matrix("uPut", a.b.put[i]);
                draw(vRunner[a.who][i], a.b.on[i].count);
            }
        }
        if (!shade) p.set("uIn", 0f, 0f);
        if (!shade) {
            for (int i = 0; i < Folder.ALL; i++) if (f.sheet(i, turned)) {
                float dx = turned[12] - w.eyeX, dz = turned[14] - w.eyeZ;
                if (dx * dx + dz * dz > 170f * 170f || !seen(turned[12], turned[13], turned[14], 1f)) continue;
                p.matrix("uPut", turned);
                draw(vPaper, place.paper.count);
            }
            if (f.given(turned)) {
                float x = turned[12], y = turned[13], z = turned[14];
                inside(p, x, y, z);
                p.matrix("uPut", turned);
                draw(vFolder, place.boards.count);
                p.set("uIn", 0f, 0f);
            }
            if (f.falling()) {
                M4.place(turned, f.thing[0], f.thing[1], f.thing[2], f.t * 3f, f.t * 5f, 0.4f);
                for (int i = 0; i < 12; i++) turned[i] *= 2.2f;
                p.matrix("uPut", turned);
                draw(vFolder, place.boards.count);
            }
            if (f.done && Loft.lot != null && Math.abs(w.eyeX - Loft.lot.mx) + Math.abs(w.eyeZ - Loft.lot.mz) < 30f) {
                float x = House.x(Loft.RELIC2[0], Loft.RELIC2[2]), y = Loft.lot.floor + Loft.RELIC2[1], z = House.z(Loft.RELIC2[0], Loft.RELIC2[2]);
                inside(p, x, y - 0.8f, z);
                M4.place(turned, x, y + 0.012f, z, Loft.lot.yaw + Loft.RELIC_TURN, 0.16f, 0f);
                for (int i = 0; i < 12; i++) turned[i] *= 1.75f;
                p.matrix("uPut", turned);
                draw(vFolder, place.boards.count);
                p.set("uIn", 0f, 0f);
            }
        }
        p.matrix("uPut", ONE);
    }

    /** The lamps that are not as the rest are: dark, leaning, lying. */
    private void lamps(Program p) {
        for (int i = 0; i < Lamps.ALL.size(); i++) {
            Lamps.One a = Lamps.ALL.get(i);
            if (!a.odd()) continue;
            float dx = a.x - w.eyeX, dz = a.z - w.eyeZ;
            if (dx * dx + dz * dz > 300f * 300f || !seen(a.x, a.y + 2f, a.z, 5f)) continue;
            Lamps.put(a, turned);
            p.matrix("uPut", turned);
            draw(vLampPost, place.lampPost.count);
            if (a.glass) draw(a.lit > 0.5f ? vLampLit : vLampDark, place.lampLit.count);
        }
        p.matrix("uPut", ONE);
    }

    private final float[] lampWas = new float[512];
    private final float[] dead = new float[4];

    /** What of the lamps is otherwise than it was: into the many, and onto the map of the lights. */
    private void lights() {
        int n = 0;
        java.util.Arrays.fill(dead, 9999f);
        int least = Place.LH, most = -1;
        for (int i = 0; i < Lamps.ALL.size() && i < lampWas.length; i++) {
            Lamps.One a = Lamps.ALL.get(i);
            float on = a.lit > 0.5f ? 1f : 0f;
            place.posts[i * 8 + 4] = a.odd() ? 0f : 1f;
            if (a.light < 0) { if (on == 0f && n < 4) dead[n++] = a.x + (a.inner ? 1000f : 0f); continue; }
            // told as how much there is less than one, so that at first nothing is
            if (lampWas[i] == 1f - on) continue;
            lampWas[i] = 1f - on;
            int cz = (int) ((a.z - Place.LZ) / Place.LC), reach = (int) (38f / Place.LC) + 1;
            for (int j = Math.max(0, cz - reach); j <= Math.min(Place.LH - 1, cz + reach); j++) for (int k = 0; k < Place.LW * 2; k++) {
                int o = j * Place.LW * 2 + k;
                if (place.whose[o] == a.light) place.lamps[o * 4 + 3] = on;
            }
            least = Math.min(least, Math.max(0, cz - reach));
            most = Math.max(most, Math.min(Place.LH - 1, cz + reach));
        }
        if (most < least) return;
        if (fLamps == null) fLamps = floats(place.lamps.length);
        int row = Place.LW * 8;
        fLamps.clear();
        fLamps.put(place.lamps, least * row, (most - least + 1) * row).flip();
        bind(10, GL_TEXTURE_2D, tLamps);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, least, Place.LW * 2, most - least + 1, GL_RGBA, GL_FLOAT, fLamps);
    }

    private FloatBuffer fLamps;

    /** The third job's things: crates, the glass in the air, who rides behind; the key on its peg, the glass on the shelf. */
    private void glass(Program p) {
        Glass g = w.glass;
        if (g.phase >= Glass.LOAD || g.phase == Glass.CALL && g.page >= 1) for (int i = 0; i < Glass.CRATES; i++) {
            float[] a = g.crate[i];
            if (!seen(a[0], a[1] + 0.3f, a[2], 0.8f)) continue;
            Cars.Car c = w.cars.truck.car;
            boolean in = g.at[i] == 3;
            M4.place(turned, a[0], a[1], a[2], a[3], in && i != 2 ? c.was + c.pitch : 0f, in && i != 2 ? c.roll + c.lean : 0f);
            p.matrix("uPut", turned);
            draw(vCrate, place.crate.count);
        }
        if (g.phase == Glass.DRIVE && g.pane(turned)) {
            p.matrix("uPut", turned);
            draw(vPane, place.lampPane.count);
        }
        if (g.helps() && vRunner != null && seen(g.helperX(), g.helperY() + 1.2f, g.helperZ(), 1.8f)) for (int i = 0; i < vRunner[g.who].length; i++) if (g.helper.on[i] != null) {
            p.matrix("uPut", g.helper.put[i]);
            draw(vRunner[g.who][i], g.helper.on[i].count);
        }
        if (Loft.lot != null && Math.abs(w.eyeX - Loft.lot.mx) + Math.abs(w.eyeZ - Loft.lot.mz) < 45f) {
            if (w.cars != null && w.cars.truck.kept() && !w.cars.truck.on()) {
                Garage.peg(turned);
                p.matrix("uPut", turned);
                draw(vKey, place.key.count);
            }
            if (g.done) {
                float x = House.x(Loft.RELIC3[0], Loft.RELIC3[2]), y = Loft.lot.floor + Loft.RELIC3[1], z = House.z(Loft.RELIC3[0], Loft.RELIC3[2]);
                inside(p, x, y - 0.8f, z);
                M4.place(turned, x, y + 0.012f, z, 0.4f, 0f, 0f);
                p.matrix("uPut", turned);
                draw(vPane, place.lampPane.count);
                p.set("uIn", 0f, 0f);
            }
            if (w.recital.done) {
                float x = House.x(Loft.RELIC4[0], Loft.RELIC4[2]), y = Loft.lot.floor + Loft.RELIC4[1], z = House.z(Loft.RELIC4[0], Loft.RELIC4[2]);
                inside(p, x, y - 0.8f, z);
                M4.place(turned, x, y + 0.012f, z, 0.4f, 0f, 0f);
                p.matrix("uPut", turned);
                draw(vFuse, place.fuse.count);
                p.set("uIn", 0f, 0f);
            }
        }
        p.matrix("uPut", ONE);
    }

    private int brow, vRead;
    private final int[] vPanes = new int[4];
    private int[] vHost;
    private final int[] vOwn = new int[2], vPlate = new int[2];

    /** The two leaves of Freedie's own door, folded in as far as they are open. */
    private void own(Program p) {
        if (vOwn[0] == 0) return;
        leaves(p, Home.lot, Home.DOOR, w.host.door);
        host(p);
        Lot a = Loft.lot;
        if (!leaves(p, a, Loft.DOOR, w.house.door)) return;
        // the plate, as it is in the language of now
        int k = Lang.say("plate").length() > 0 ? 1 : 0;
        M4.place(leafPut, a.wx(Loft.PLATE_X, -0.012f), a.floor + Loft.PLATE_Y, a.wz(Loft.PLATE_X, -0.012f), a.yaw, 0f, 0f);
        p.matrix("uPut", leafPut);
        draw(vPlate[k], place.plate[k].count);
        p.matrix("uPut", ONE);
    }

    /** The two leaves of a house's door; false, that is far off. */
    private boolean leaves(Program p, Lot a, float door, float open) {
        if (a == null || Math.abs(a.mx - w.eyeX) + Math.abs(a.mz - w.eyeZ) > 200f) return false;
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? 1f : -1f, u = door - s * Home.DOOR_HALF;
            M4.place(leafPut, a.wx(u, 0.12f), a.floor, a.wz(u, 0.12f), a.yaw + s * 1.72f * open, 0f, 0f);
            p.matrix("uPut", leafPut);
            draw(vOwn[k], place.own[k].count);
        }
        p.matrix("uPut", ONE);
        return true;
    }

    /** The green one over the river, on its sofa with its book. */
    private void host(Program p) {
        Lot a = Home.lot;
        if (a == null || vHost == null || p == pDepth || Math.abs(a.mx - w.eyeX) + Math.abs(a.mz - w.eyeZ) > 60f || !seen(a.box, 0)) return;
        w.host.pose(place.host);
        inside(p, w.host.book[12], w.host.book[13], w.host.book[14]);
        for (int k = 0; k < vHost.length; k++) if (place.host.on[k] != null) {
            p.matrix("uPut", place.host.put[k]);
            draw(vHost[k], place.host.on[k].count);
        }
        p.matrix("uPut", w.host.book);
        draw(vRead, place.read.count);
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
    }

    /** The two leaves of the vets' door, as far open as they are. */
    private void leaves(Program p) {
        if (vLeaf[0] == 0) return;
        float dx = Quarter.vetsX - w.eyeX, dz = Quarter.vetsZ - w.eyeZ;
        if (dx * dx + dz * dz > 200f * 200f || !seen(Quarter.vetsX, Quarter.vetsY + 1f, Quarter.vetsZ, 2f)) return;
        for (int k = 0; k < 2; k++) {
            float way = k == 0 ? 1f : -1f;
            Quarter.before(-0.30f, -0.70f * way, doorAt);
            M4.place(leafPut, doorAt[0], Quarter.vetsY, doorAt[1], Quarter.vetsYaw + way * 1.75f * w.tale.door, 0f, 0f);
            p.matrix("uPut", leafPut);
            draw(vLeaf[k], place.leaf[k].count);
        }
        p.matrix("uPut", ONE);
    }

    private int vBall, vRoom, vCage, vGate;
    private final float[] cagePut = new float[16], in = new float[2];

    /** What stands there is lit as it is lit there: in a house, by the house's lamps. */
    private void inside(Program p, float x, float y, float z) {
        Hall h = Hall.by(x, y, z);
        in[0] = in[1] = 0f;
        if (Odeon.in(x, y, z)) { Odeon.light(x, y, z, in); hall(p, w.recital.shine(Odeon.inX(x, z))); p.set("uIn", in[0], in[1]); return; }
        if (hall1) outdoors(p);
        if (h != null) h.light(x, z, in); else if (Loft.in(x, y, z)) Loft.light(x, y, z, in); else if (Arena.in(x, y, z)) Arena.light(x, y, z, in); else if (Council.in(x, y, z)) Council.light(x, y, z, in); else if (Home.in(x, y, z)) Home.light(x, y, z, in);
        p.set("uIn", in[0], in[1]);
    }

    /** The cage of the lift close by, where it is now, its gate as far open as it is. */
    private void cage(Program p) {
        Hall h = w.lift.hall;
        if (h == null || !seen(h.lot.wx(h.kx, h.kz), h.lot.floor + w.lift.y + 1.4f, h.lot.wz(h.kx, h.kz), 2.2f)) return;
        float x = h.lot.wx(h.kx, h.kz), z = h.lot.wz(h.kx, h.kz), y = h.lot.floor + w.lift.y, turn = h.lot.yaw + (h.way > 0f ? 0f : 3.14159f);
        p.set("uIn", 1f, 0.12f);
        M4.place(cagePut, x, y + 0.008f, z, turn, 0f, 0f);
        p.matrix("uPut", cagePut);
        draw(vCage, place.cage.count);
        // folded back along itself to its hinge
        float a = -0.95f, b = -Hall.GATE * 0.5f, k = 1f - 0.88f * w.lift.open;
        for (int i = 0; i < 3; i++) {
            cagePut[12 + i] += cagePut[i] * a + cagePut[8 + i] * b;
            cagePut[8 + i] *= k;
        }
        p.matrix("uPut", cagePut);
        draw(vGate, place.gate.count);
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
    }

    /** Whether what is drawn now is lit as in the concert hall. */
    private boolean hall1;

    /** So much of the hall's lamps, none of the street's, and the one light that goes its own way there. */
    private void hall(Program p, float much) {
        Recital r = w.recital;
        hall1 = true;
        p.set("uRoom", room * 1.12f * much, room * 0.80f * much, room * 0.50f * much).set("uTorch", 1f).set("uHall", Odeon.lot.x, Odeon.lot.z, M4.cos(Odeon.lot.yaw), M4.sin(Odeon.lot.yaw)).set("uShaft", 0.62f, 0.30f, mood == World.MORNING ? 3.4f : 0f, Odeon.lot.floor).set("uLamp", 0f, Town.LAMPS, Town.LAMP_IN, Town.LAMP_OUT);
        p.set("uHead", r.from[0], r.from[1], r.from[2], r.beam * (r.phase == Recital.SEAT ? 1.25f : 0.85f) / MOODS[mood][9]).set("uHeadWay", r.way[0], r.way[1], r.way[2]);
    }

    private void outdoors(Program p) {
        hall1 = false;
        p.set("uRoom", room, 0.70f * room, 0.42f * room).set("uTorch", 0f).set("uLamp", LAMPS[mood], Town.LAMPS, Town.LAMP_IN, Town.LAMP_OUT).set("uHead", 0f, 0f, 0f, 0f);
    }

    private int vOdeon, vSocket, vFeed, vLever, vFuse;
    private final int[][] vWire = new int[4][2];
    private final int[] vSpark = new int[2];
    private final float[] boardPut = new float[16], tilePut = new float[16], tileOwn = new float[16];

    /** The concert hall: the room, those in its rows, she at the piano, what moves in the board. */
    private void odeon(Program p, float[] eyeVP) {
        Lot a = Odeon.lot;
        if (a == null || vOdeon == 0 || d2(a.mx, a.mz) > 260f * 260f) return;
        Recital r = w.recital;
        boolean in = Odeon.in(w.eyeX, w.eyeY, w.eyeZ);
        // from behind it nothing of it is seen
        if (!in && (Odeon.inZ(w.eyeX, w.eyeZ) > Odeon.PORCH || !seen(a.mx, a.floor + 5f, a.mz, 21f))) return;
        // from the dark street its windows are bright
        hall(p, r.level * (!in && mood == World.NIGHT ? 2.1f : 1f));
        p.set("uGoes", M4.cos(a.yaw), M4.sin(a.yaw), a.x * M4.cos(a.yaw) + a.z * M4.sin(a.yaw) + (r.early() ? -40f : r.reach), r.early() ? 0.22f : r.low);
        draw(vOdeon, place.odeon.count);
        p.set("uGoes", 0f, 0f, 9f, 1f);
        if (!in && d2(a.mx, a.mz) > 60f * 60f) { outdoors(p); return; }
        board(p, a, r);
        p.matrix("uPut", ONE).set("uIn", 0f, 0f);
        outdoors(p);
        people(eyeVP, a, r);
    }

    private int vGrand, vShe, bShe, vCrown;
    private final int[] vGrip = new int[2];
    private int[][] vHeads, vBodies;
    private int given;
    private boolean told;
    private float lived;
    private final float[] benchOwn = new float[16], castPut = new float[16], cast = new float[16];

    /** What the house is made of: begun when the town may soon call there, and handed on a few things a frame as they come. */
    private void handed() {
        Audience h = place.audience;
        if (h == null) return;
        if (!h.begun && (w.glass.done || w.recital.phase != Recital.NONE)) h.begin();
        int there = h.made;
        if (h.done && !told) { told = true; w.log.say("the house made in " + Math.round(h.took * 10f) / 10f + " s"); }
        if (vHeads == null) { vHeads = new int[h.heads.length][Audience.FINE]; vBodies = new int[h.bodies.length][Audience.FINE]; vShe = 0; given = 0; }
        if (given >= there) return;
        int n = 0;
        for (int k = Audience.FINE - 1; k >= 0; k--) for (int i = 0; i < h.heads.length + h.bodies.length && n < 5; i++) {
            boolean head = i < h.heads.length;
            int[] v = head ? vHeads[i] : vBodies[i - h.heads.length];
            Mesh m = head ? h.heads[i][k] : h.bodies[i - h.heads.length][k];
            if (v[k] != 0 || m == null) continue;
            v[k] = head ? living(m) : put(m, null);
            given++;
            n++;
        }
        if (vShe == 0 && h.soloist != null && n < 5) {
            Soloist o = h.soloist;
            vShe = put(o.body.mesh, null);
            bShe = bLast;
            vCrown = living(o.head);
            for (int s = 0; s < 2; s++) vGrip[s] = put(o.hand[s], null);
            given++;
        }
    }

    /** The finest there is yet of what is wanted so fine; under 0, none. */
    private static int fine(int[] v, int k) {
        while (k < v.length && v[k] == 0) k++;
        return k < v.length ? k : -1;
    }

    /** A head, and how its face moves. */
    private int living(Mesh m) {
        int v = put(m, null);
        if (m.alive == null) return v;
        glBindVertexArray(v);
        glBindBuffer(GL_ARRAY_BUFFER, one(3));
        ByteBuffer b = ByteBuffer.allocateDirect(m.alive.length).order(ByteOrder.nativeOrder());
        b.put(m.alive);
        b.flip();
        glBufferData(GL_ARRAY_BUFFER, m.alive.length, b, GL_STATIC_DRAW);
        for (int k = 0; k < 2; k++) { glVertexAttribPointer(5 + k, 4, GL_BYTE, true, 8, 4 * k); glEnableVertexAttribArray(5 + k); }
        glBindVertexArray(0);
        return v;
    }

    private static void of(Program p, float[] skin, float[] hair, float[] lips, float[] iris, float[] cloth) {
        p.set("uSkin", skin[0], skin[1], skin[2]).set("uHair", hair[0], hair[1], hair[2]).set("uLips", lips[0], lips[1], lips[2]).set("uIris", iris[0], iris[1], iris[2]).set("uDress", cloth[0], cloth[1], cloth[2]);
    }

    /** The grand piano, whoever plays it, and a full house. */
    private void people(float[] eyeVP, Lot a, Recital r) {
        if (vGrand == 0) return;
        boolean full = r.full() && vHeads != null, she = full && vShe != 0 && vHeads[6][1] != 0 && vHeads[6][2] != 0;
        Program p = scene(pPeople, eyeVP, 0f);
        hall(p, r.level);
        p.set("uGoes", M4.cos(a.yaw), M4.sin(a.yaw), a.x * M4.cos(a.yaw) + a.z * M4.sin(a.yaw) + (r.early() ? -40f : r.reach), r.early() ? 0.22f : r.low).set("uIn", 1f, 0.05f).set("uKey", 1f, 1f);
        // a second lamp over the stage, behind her: it is for her alone
        float back = r.phase == Recital.SEAT ? r.beam / MOODS[mood][9] : 0f;
        p.set("uBack", a.wx(0.9f, 18.6f), a.floor + 5.6f, a.wz(0.9f, 18.6f), back);
        float u = a.wx(Odeon.PIANO_U, Odeon.BENCH_V), v = a.wz(Odeon.PIANO_U, Odeon.BENCH_V), y = a.floor + Odeon.UP;
        boolean stage = seen(u, y + 0.8f, v, 3.6f);
        Audience h = place.audience;
        float gone = Math.max(0f, Math.min(0.1f, w.time - lived));
        lived = w.time;
        if (stage) {
            M4.place(benchOwn, u, y + 0.50f, v, a.yaw, 0f, 0f);
            // what stands in the light throws its shadow along the boards
            boolean shadow = r.beam > 0.05f && r.phase == Recital.SEAT;
            for (int pass = shadow ? 0 : 1; pass < 2; pass++) {
                p.set("uCast", pass == 0 ? 1f : 0f);
                if (pass == 0) {
                    float k = y + 0.006f, dx = (Odeon.SPOT[0] - Odeon.LIT[0]), dz = (Odeon.SPOT[2] - Odeon.LIT[2]), dy = Odeon.SPOT[1] - Odeon.LIT[1] + 0.5f, lx = (dx * M4.cos(a.yaw) - dz * M4.sin(a.yaw)) / dy, lz = (dx * M4.sin(a.yaw) + dz * M4.cos(a.yaw)) / dy;
                    java.util.Arrays.fill(cast, 0f);
                    cast[0] = cast[10] = cast[15] = 1f;
                    cast[4] = -lx; cast[6] = -lz;
                    cast[12] = lx * k; cast[13] = k; cast[14] = lz * k;
                }
                p.matrix("uPut", pass == 0 ? cast : ONE);
                draw(vGrand, place.grand.count);
                if (!she) continue;
                Soloist o = h.soloist;
                if (pass == (shadow ? 0 : 1)) {
                    o.pose(w.time, r.lift(), r.down());
                    glBindBuffer(GL_ARRAY_BUFFER, bShe);
                    o.body.now.clear();
                    glBufferSubData(GL_ARRAY_BUFFER, 0, o.body.mesh.verts * Mesh.BYTES, o.body.now);
                }
                p.set("uLive", Math.max(r.hushed(), Audience.blink(w.time, 0.4f, 0.3f)), 0.25f + 0.2f * r.hushed(), 0.03f * M4.sin(w.time * 0.7f), -0.04f);
                of(p, Soloist.SKIN, Soloist.HAIR, Soloist.LIPS, Soloist.IRIS, Soloist.GOWN);
                put(p, pass, benchOwn, null);
                draw(vShe, o.body.mesh.count);
                put(p, pass, benchOwn, o.top);
                // from afar, and for a shadow, any head with a knot will do
                if (pass == 0 || d2(u, v) > 32f) draw(vHeads[6][pass == 0 ? 2 : 1], h.heads[6][pass == 0 ? 2 : 1].count); else draw(vCrown, o.head.count);
                for (int k = 0; k < 2; k++) { put(p, pass, benchOwn, o.grip[k]); draw(vGrip[k], o.hand[k].count); }
            }
            // her hands again, in the lacquer over the keys
            float across = Odeon.inZ(w.eyeX, w.eyeZ) - Odeon.GLOSS_V;
            if (she && across > 0.05f && d2(u, v) < 49f) {
                float nx = -M4.sin(a.yaw), nz = M4.cos(a.yaw), at = nx * a.wx(Odeon.PIANO_U, Odeon.GLOSS_V) + nz * a.wz(Odeon.PIANO_U, Odeon.GLOSS_V);
                p.set("uCast", 2f).set("uBoard", nx, 0f, nz, at);
                java.util.Arrays.fill(cast, 0f);
                cast[0] = 1f - 2f * nx * nx; cast[2] = -2f * nx * nz; cast[5] = 1f; cast[8] = cast[2]; cast[10] = 1f - 2f * nz * nz; cast[12] = 2f * at * nx; cast[14] = 2f * at * nz; cast[15] = 1f;
                glFrontFace(GL_CW);
                Soloist o = h.soloist;
                put(p, 0, benchOwn, null);
                draw(vShe, o.body.mesh.count);
                for (int k = 0; k < 2; k++) { put(p, 0, benchOwn, o.grip[k]); draw(vGrip[k], o.hand[k].count); }
                glFrontFace(GL_CCW);
            }
            p.set("uCast", 0f);
        }
        if (!full) return;
        h.live(gone, w.time, w.foot && r.phase != Recital.SEAT && Odeon.in(w.x, w.y, w.z), w.x, w.z, r.phase == Recital.LIGHT || r.phase == Recital.FREE ? 0.8f : 0.1f);
        p.set("uKey", 0.5f, 1f).set("uBack", 0f, 0f, 0f, 0f);
        for (int i = 0; i < h.some; i++) {
            Audience.One o = h.all[i];
            float x = o.put[12], z = o.put[14], yy = o.put[13];
            if (!seen(x, yy + 0.25f, z, 0.85f)) continue;
            float d = (float) Math.sqrt(d2(x, z) + (w.eyeY - yy - 0.6f) * (w.eyeY - yy - 0.6f));
            int k = 0;
            while (k < Audience.FINE - 1 && d > Audience.FROM[k]) k++;
            of(p, o.skin, o.hair, o.lips, o.iris, o.cloth);
            p.set("uLive", o.shut, o.glad, o.eyeX, o.eyeY);
            int b = fine(vBodies[o.body], k), c = fine(vHeads[o.head], k);
            if (b < 0 || c < 0) continue;
            p.matrix("uPut", o.put);
            draw(vBodies[o.body][b], h.bodies[o.body][b].count);
            p.matrix("uPut", o.top);
            draw(vHeads[o.head][c], h.heads[o.head][c].count);
        }
    }

    /** Where a part of hers is: as it stands, or as its shadow lies. */
    private void put(Program p, int pass, float[] on, float[] own) {
        float[] m = on;
        if (own != null) { M4.mul(castPut, on, own); m = castPut; }
        if (pass == 0) { M4.mul(tileOwn, cast, m); m = tileOwn; }
        p.matrix("uPut", m);
    }

    /** The pieces in the board, each turned as it is; what the current reaches, burning. */
    private void board(Program p, Lot a, Recital r) {
        float x = a.wx(Odeon.BOARD_U, Odeon.BOARD_V), y = a.floor + Odeon.BOARD_Y, z = a.wz(Odeon.BOARD_U, Odeon.BOARD_V);
        if (d2(x, z) > 30f * 30f || !seen(x, y - 0.3f, z, 1.5f)) return;
        // right, up, out, as whoever stands before it has them
        float c = M4.cos(a.yaw), s = M4.sin(a.yaw);
        java.util.Arrays.fill(boardPut, 0f);
        boardPut[0] = -c; boardPut[2] = -s; boardPut[5] = 1f; boardPut[8] = s; boardPut[10] = -c; boardPut[12] = x; boardPut[13] = y; boardPut[14] = z; boardPut[15] = 1f;
        float much = r.shine(Odeon.BOARD_U), flash = r.sparked < 0.25f && M4.sin(r.sparked * 130f) > 0f ? 1f : 0f;
        hall(p, Math.max(much, flash * 1.5f));
        p.set("uIn", 1f, 0.05f);
        Panel q = r.panel;
        for (int i = 0; i < Panel.SIDE * Panel.SIDE; i++) {
            float px = (i % Panel.SIDE - Panel.SIDE / 2) * Odeon.CELL, py = (Panel.SIDE / 2 - i / Panel.SIDE) * Odeon.CELL;
            tile(px, py, 0f, 0f);
            p.matrix("uPut", tilePut);
            draw(vSocket, place.socket.count);
        }
        tile(0f, Odeon.LEVER_Y - Odeon.BOARD_Y, 0f, 2.3f * (1f - r.lever) + 0.25f);
        p.matrix("uPut", tilePut);
        draw(vLever, place.lever.count);
        if (q == null) return;
        for (int pass = 0; pass < 2; pass++) {
            float beat = q.nearly() ? 0.5f + 0.5f * M4.sin(w.time * 6f) : 0f;
            if (pass == 0) hall(p, Math.max(much, flash * 1.5f) + 0.5f * beat);
            else {
                float glow = (0.46f + 0.03f * M4.sin(w.time * 31f)) / MOODS[mood][9];
                p.set("uRoom", glow, glow, glow).set("uTorch", 0f);
            }
            for (int i = 0; i < Panel.SIDE * Panel.SIDE; i++) {
                if (q.live[i] != (pass == 1)) continue;
                float px = (i % Panel.SIDE - Panel.SIDE / 2) * Odeon.CELL, py = (Panel.SIDE / 2 - i / Panel.SIDE) * Odeon.CELL;
                tile(px, py, q.seen[i] * 1.570796f, 0f);
                p.matrix("uPut", tilePut);
                draw(vWire[q.kind[i]][pass], place.wire[q.kind[i]][pass].count);
                if (q.lamp[i]) draw(vSpark[pass], place.spark[pass].count);
            }
        }
        hall(p, Math.max(much, 0.25f));
        tile(0f, 0f, 0f, 0f);
        p.matrix("uPut", tilePut);
        draw(vFeed, place.feed.count);
    }

    /** A place on the board: so far right and up of its middle, turned as a clock goes, bent out toward the eye. */
    private void tile(float px, float py, float turn, float out) {
        float c = M4.cos(turn), s = M4.sin(turn), d = M4.cos(out), e = M4.sin(out);
        java.util.Arrays.fill(tileOwn, 0f);
        tileOwn[0] = c; tileOwn[1] = -s;
        tileOwn[4] = s * d; tileOwn[5] = c * d; tileOwn[6] = e;
        tileOwn[8] = -s * e; tileOwn[9] = -c * e; tileOwn[10] = d;
        tileOwn[12] = px; tileOwn[13] = py; tileOwn[14] = 0f; tileOwn[15] = 1f;
        M4.mul(tilePut, boardPut, tileOwn);
    }

    private final float[] roomPut = new float[16];
    private final int[] vPup = new int[Pup.PARTS], vPupBare = new int[Pup.PARTS];
    private final float[] ballPut = new float[16];

    private void draw(int v, int n) {
        sent += n / 3;
        glBindVertexArray(v);
        glDrawElements(GL_TRIANGLES, n, GL_UNSIGNED_INT, 0);
        calls++;
    }

    private void draw(int v, int n, int many) {
        sent += n / 3 * many;
        glBindVertexArray(v);
        glDrawElementsInstanced(GL_TRIANGLES, n, GL_UNSIGNED_INT, 0, many);
        calls++;
    }

    private Program scene(Program p, float[] eyeVP, float clip) {
        hall1 = false;
        float[] m = MOODS[mood];
        if (clip > 0f && p.cut != null) p = p.cut;
        p.use().matrix("uVP", eyeVP).matrix("uPut", ONE).set("uEye", w.eyeX, w.eyeY, w.eyeZ).set("uTime", w.time);
        p.set("uSun", sun[0], sun[1], sun[2]).set("uSunCol", m[2], m[3], m[4]);
        p.matrix("uShadowMat", shadowMat).matrix("uCloseMat", closeMat);
        p.set("uPane", (float) W, (float) H, paned ? 1f : 0f, 0f).set("uFog", m[8]).set("uDeep", Aloft.on ? Aloft.HAZE : 0f).set("uSoft", quality > 0 && clip == 0f ? 1f : 0f).set("uClip", clip).set("uCut", cutX, cutZ, cutAt).set("uSkyLod", (float) SKY_LODS);
        p.set("uLamp", LAMPS[mood], Town.LAMPS, Town.LAMP_IN, Town.LAMP_OUT).set("uDead", dead[0], dead[1], dead[2], dead[3]);
        if (w.room.open) {
            // the lantern on its beam, turned to the slate: from over and behind, a little to the left
            float[] o = roomPut;
            p.set("uHead", w.eyeX - 0.35f * o[0] + 1.0f * o[4] + 0.5f * o[8], w.eyeY - 0.35f * o[1] + 1.0f * o[5] + 0.5f * o[9], w.eyeZ - 0.35f * o[2] + 1.0f * o[6] + 0.5f * o[10], (0.85f + 0.03f * M4.sin(w.room.time * 7.3f)) / m[9]);
            p.set("uHeadWay", 0.11f * o[0] - 0.42f * o[4] - 0.90f * o[8], 0.11f * o[1] - 0.42f * o[5] - 0.90f * o[9], 0.11f * o[2] - 0.42f * o[6] - 0.90f * o[10]);
        } else if (w.foot && w.cars != null && (mood == World.STORM || mood == World.NIGHT)) {
            // no machine: the lamps of the car that comes nearest light the road before it
            Cars.Car c = null;
            float best = 70f * 70f;
            for (int i = 0; i < w.cars.all.length; i++) {
                Cars.Car a = w.cars.all[i];
                // one's own, left standing, has its lamps out
                if (a.look == Cars.OWN && !w.wheeled()) continue;
                float dx = a.x - w.x, dz = a.z - w.z, d = dx * dx + dz * dz;
                if (d < best) { best = d; c = a; }
            }
            if (c == null) p.set("uHead", 0f, 0f, 0f, 0f).set("uHeadWay", 0f, 0f, 1f);
            else p.set("uHead", c.x + M4.sin(c.yaw) * 2.3f, c.y + 0.65f, c.z - M4.cos(c.yaw) * 2.3f, (mood == World.NIGHT ? 0.9f : 0.5f) * (1f - Noise.step(40f, 68f, (float) Math.sqrt(best)))).set("uHeadWay", M4.sin(c.yaw), -0.12f + Cars.slope(c), -M4.cos(c.yaw));
        } else p.set("uHead", w.x + M4.sin(w.yaw) * 1.3f, w.y + 0.75f, w.z - M4.cos(w.yaw) * 1.3f, w.lamp).set("uHeadWay", M4.sin(w.yaw + 0.25f * w.steer), -0.10f + w.pitch, -M4.cos(w.yaw + 0.25f * w.steer));
        p.set("uTorch", 0f).set("uGoes", 0f, 0f, 9f, 1f);
        Runaway fire = w.hunt.blaze();
        if (fire == null) p.set("uFire", 0f, 0f, 0f, 0f);
        else p.set("uFire", fire.x, fire.y + 1.5f, fire.z, 30f * fire.burning() * (0.90f + 0.07f * M4.sin(w.time * 11f) + 0.05f * M4.sin(w.time * 17.3f + 1f)));
        // lamps in the houses: against a bright day, dim; the later, the more they are seen
        float in = ROOMS[mood] / m[9];
        p.set("uRoom", 1.0f * in, 0.70f * in, 0.42f * in).set("uIn", 0f, 0f);
        room = in;
        p.set("uWind", m[10]).set("uEve", m[12]).set("uNear", 0f).set("uSpeed", Math.abs(w.speed) * 3.6f);
        p.set("uSky", 0).set("uShadow", 1).set("uClose", 2).set("uStuff", 3).set("uRelief", 4).set("uGround", 5).set("uTrail", 6).set("uRipple", 7).set("uMirror", 8).set("uLamps", 10);
        if (p == pSolid) {
            p.set("uScratch", 12).set("uIced", iced ? 1f : 0f);
            // the streets after rain: what is seen in them is looked for in the picture before this one
            float dx = w.x - wasEye[0], dy = w.y + 1.1f - wasEye[1], dz = w.z - wasEye[2];
            float seen = clip > 0f || !follows || !thrown || quality == 0 || pace.rest || w.room.open || (without & Trial.PUDDLES) != 0 ? 0f : quality;
            p.set("uRain", (without & Trial.PUDDLES) == 0 ? w.rain : 0f, mood == World.STORM ? 1f : 0f, seen, w.foot ? (float) Math.sqrt(dx * dx + dy * dy + dz * dz) : 1e5f);
            p.set("uBefore", 11).matrix("uWasVP", wasVP).set("uWasEye", wasEye[0], wasEye[1], wasEye[2]);
        }
        if (p == pLand) p.set("uRained", w.rain);
        p.set("uLampsAt", Place.LX, Place.LZ, Place.LC, (float) Place.LW);
        p.set("uGroundAt", Place.GX, Place.GZ, (float) Place.GW, (float) Place.GH).set("uTrailAt", trailX, trailZ, TRAIL_WIDE, 0f);
        return p;
    }

    // from how far off the plain kinds of things do
    /** From up among the roofs much more is in view, and the small things of the fronts are not made out: less of them is drawn. */
    private boolean high() { return w.eyeY > Land.drive(w.eyeX, w.eyeZ) + 15f; }

    private static final float TOWN_NEAR = 64f, ROCKS_NEAR = 95f, PALM_NEAR = 34f, PALM_LAST = 95f, LAMP_FAR = 70f, BUSH_LAST = 230f, TREE_NEAR = 26f, TREE_LAST = 90f, BUSH_NEAR = 30f, TUFT_FAR = 58f, ALL = 1e9f;

    /** 0: the sea is drawn last; else, within what stands, before the ground: 2, with its mirror. */
    private int seaFirst;

    private void waves(boolean mirrored) {
        if ((without & Trial.SEA) != 0 || !seaward()) return;
        bind(8, GL_TEXTURE_2D, tMirror);
        water(scene(pWater, vp, 0f), mirrored);
        sea();
        bind(8, GL_TEXTURE_2D, tPane);
    }

    private void still(float[] eyeVP, float clip) {
        boolean mirror = clip == 1f, hall = clip == 0f && Odeon.in(w.eyeX, w.eyeY, w.eyeZ);
        if (hall) doors(eyeVP); else look(eyeVP);
        glEnable(GL_CULL_FACE);
        // the houses first: they hide most of the hills behind them
        if ((without & Trial.TOWN) == 0) {
            scene(pSolid, eyeVP, clip);
            houses.show(mirror);
            // in the water, only what stands by it
            north = mirror ? 46f : ALL;
            town.show(0f, ALL);
            if (!mirror) townNear.show(0f, TOWN_NEAR);
            townFar.show(mirror ? 0f : TOWN_NEAR, 260f);
            if (!mirror) stream.show(0f, 420f);
            north = ALL;
        }
        if (seaFirst > 0 && !mirror) {
            glDisable(GL_CULL_FACE);
            waves(seaFirst == 2);
            glEnable(GL_CULL_FACE);
        }
        if ((without & Trial.ROCK) == 0) {
            Program p = scene(pLand, eyeVP, clip).set("uRock", 0f);
            land.show(0f, ALL);
            p.set("uRock", 1f);
            // the two overlap a little, so no light comes through between them
            if (!mirror) rocks.show(0f, ROCKS_NEAR + 24f);
            rocksFar.show(mirror ? 0f : ROCKS_NEAR - 24f, ALL);
        }
        glDisable(GL_CULL_FACE);
        if ((without & Trial.PLANTS) == 0) {
            scene(pPlant, eyeVP, clip);
            lamp.show(0f, LAMP_FAR, 0.6f, 2.3f, false);
            lampFar.show(LAMP_FAR, ALL, 0.6f, 2.3f, false);
            for (int k = 0; k < 3; k++) {
                if (!mirror) palm[k].show(0f, PALM_NEAR, 6f, 5f, false);
                palmFar[k].show(mirror ? 0f : PALM_NEAR, PALM_LAST, 6f, 5f, false);
                palmLast[k].show(PALM_LAST, ALL, 6f, 5f, false);
            }
            if (!mirror) {
                tree.show(1.7f, TREE_NEAR, 1.9f, 2f, false);
                treeFar.show(TREE_NEAR, TREE_LAST, 1.9f, 2f, false);
                treeLast.show(TREE_LAST, ALL, 1.9f, 2f, false);
                cypress.show(1.2f, TREE_NEAR, 3.8f, 3.5f, false);
                cypressFar.show(TREE_NEAR, TREE_LAST, 3.8f, 3.5f, false);
                cypressLast.show(TREE_LAST, ALL, 3.8f, 3.5f, false);
                pine.show(0f, TREE_NEAR, 4.6f, 3.8f, false);
                pineFar.show(TREE_NEAR, TREE_LAST, 4.6f, 3.8f, false);
                pineLast.show(TREE_LAST, ALL, 4.6f, 3.8f, false);
                bush.show(0f, BUSH_NEAR, 1.3f, 0.5f, false);
                bushFar.show(BUSH_NEAR, BUSH_LAST, 1.3f, 0.5f, false);
                tuft.show(0f, TUFT_FAR, 0.9f, 0.3f, true);
            }
        }
        scene(pBuoy, eyeVP, clip);
        draw(vBuoy, place.buoy.count, w.buoys.length / 8);
        pup(scene(pSolid, eyeVP, clip).set("uNear", 0f), clip != 0f);
        if (clip == 0f) {
            folk(pSolid);
            leaves(pSolid);
            own(pSolid);
            runaways(pSolid);
            racers(pSolid);
            copter(pSolid);
            cage(pSolid);
            rink(pSolid, true);
            rival(pSolid);
            onlookers(pSolid);
            aloft(pSolid);
            lamps(pSolid);
            glass(pSolid);
            town(pSolid);
            cars(pSolid);
            if (hall) look(eyeVP);
            odeon(pSolid, eyeVP);
        }
    }

    /** Whether any of the sea may be in the picture: from up in the town, only looking down toward it. */
    private boolean seaward() {
        if (w.eyeZ < 24f) return true;
        if (Odeon.in(w.eyeX, w.eyeY, w.eyeZ)) return false;
        for (int k = 0; k < 4; k++) {
            float a = ((k & 1) == 0 ? -1f : 1f) * tanY * aspect, b = (k < 2 ? -1f : 1f) * tanY;
            if (-behind[2] + right[2] * a + up[2] * b < 0.02f) return true;
        }
        return false;
    }

    /** The sea ahead: the rings close by, then the wedges between the view's sides. */
    private void sea() {
        int round = place.waterRound, deep = (place.waterOut - 1 - place.waterIn) * 6, in = place.waterIn * round * 6;
        float cx = -behind[0], cz = -behind[2], ahead = (float) Math.atan2(cz, cx), most = 0f;
        for (int k = 0; k < 4; k++) {
            float a = ((k & 1) == 0 ? -1f : 1f) * tanY * aspect, b = (k < 2 ? -1f : 1f) * tanY;
            float x = cx + right[0] * a + up[0] * b, z = cz + right[2] * a + up[2] * b;
            float d = (float) Math.atan2(z, x) - ahead;
            d = (float) Math.abs(Math.IEEEremainder(d, 2 * Math.PI));
            most = Math.max(most, d);
        }
        glBindVertexArray(vWater);
        // high waves lean their tops aside: more of it is wanted at the sides then
        most += mood == 2 ? 0.55f : 0.12f;
        if (most > 2.6f) {
            glDrawElements(GL_TRIANGLES, in + deep * round, GL_UNSIGNED_INT, 0);
            sent += (in + deep * round) / 3;
            calls++;
            return;
        }
        glDrawElements(GL_TRIANGLES, in, GL_UNSIGNED_INT, 0);
        double turn = round / (2 * Math.PI);
        int from = (int) Math.floor((ahead - most) * turn), n = (int) Math.ceil(2 * most * turn) + 1;
        from = ((from % round) + round) % round;
        int one = Math.min(n, round - from);
        glDrawElements(GL_TRIANGLES, one * deep, GL_UNSIGNED_INT, (in + from * deep) * 4);
        if (n > one) glDrawElements(GL_TRIANGLES, (n - one) * deep, GL_UNSIGNED_INT, in * 4);
        sent += (in + n * deep) / 3;
        calls += n > one ? 3 : 2;
    }

    private void eye() {
        // in a comic's panel all of it is as broad and as high as that is
        paged = w.comic.open && w.comic.live >= 0;
        if (paged) w.comic.at(w.comic.live, sw, sh, panel);
        else { panel[0] = panel[1] = 0; panel[2] = sw; panel[3] = sh; }
        if (w.comic.open && w.comic.live != wasLive) { wasLive = w.comic.live; first = true; }
        aspect = (panel[2] - panel[0]) / (float) (panel[3] - panel[1]);
        float open = 1f + 0.05f * Math.min(1f, Math.abs(w.speed) / 25f);
        tanY = (w.room.open ? Math.max(0.92f, Math.min(1.10f, 0.47f / aspect)) : (aspect > 1f ? 0.60f : Math.min(1.10f, 0.47f / aspect)) * open) * (w.tale.cam != null ? w.tale.lens : 1f) * zoom;
        if (w.dream.looks()) { tanY = Dream.OPEN; aspect = 1f; }
        if (w.rink.on && !w.room.open) {
            w.rink.lens(sw, sh, tanY);
            tanY *= w.rink.lens();
        }
        float cy = M4.cos(w.eyeYaw), sy = M4.sin(w.eyeYaw), pitch = w.eyePitch + (sw > sh || w.room.open ? 0f : 0.10f * (w.tale.cam != null ? Math.min(1f, w.tale.lens) : 1f)), cp = M4.cos(pitch), sp = M4.sin(pitch);
        float[] put = new float[16];
        M4.place(put, 0f, 0f, 0f, w.eyeYaw, pitch, w.eyeRoll);
        for (int i = 0; i < 3; i++) {
            right[i] = put[i];
            up[i] = put[4 + i];
            behind[i] = put[8 + i];
        }
        if (aspect < 1f && !w.room.open && !w.dream.on) {
            // held upright, the rider sits a little further back, to see both hands
            w.eyeX -= sy * 0.16f;
            w.eyeZ += cy * 0.16f;
        }
        M4.view(view, right, up, behind, w.eyeX, w.eyeY, w.eyeZ);
        M4.perspective(proj, tanY, aspect, 0.08f, 9000f);
        System.arraycopy(vp, 0, wasVP, 0, 16);
        M4.mul(vp, proj, view);
        M4.invert(back, vp);
        for (int i = 0; i < 3; i++) { w.sight[i] = right[i]; w.sight[3 + i] = up[i]; w.sight[6 + i] = behind[i]; }
        w.sight[9] = tanY;
        w.sight[10] = aspect;
        // a cut in the film is a cut: nothing smears across it
        float mx = w.eyeX - lastX, my = w.eyeY - lastY, mz = w.eyeZ - lastZ;
        boolean cut = tanY != wasOpen && w.tale.filmed();
        wasOpen = tanY;
        if (first || cut || mx * mx + my * my + mz * mz > 1.7f * 1.7f) System.arraycopy(vp, 0, wasVP, 0, 16);
        follows = !first && !cut && mx * mx + my * my + mz * mz <= 1.7f * 1.7f;
        wasEye[0] = follows ? lastX : w.eyeX;
        wasEye[1] = follows ? lastY : w.eyeY;
        wasEye[2] = follows ? lastZ : w.eyeZ;
        lastX = w.eyeX;
        lastY = w.eyeY;
        lastZ = w.eyeZ;
        System.arraycopy(ONE, 0, flip, 0, 16);
        flip[5] = -1f;
        M4.mul(mirrorVP, vp, flip);
    }

    /** What the water asks besides. */
    private void water(Program p, boolean mirrored) {
        float[] m = MOODS[mood];
        p.fours("uShape", w.waves.shape).fours("uPace", w.waves.pace).set("uBreak", w.breaks());
        p.set("uSize", (float) W, (float) H).set("uMirrored", mirrored ? 1f : 0f).set("uRough", m[11]).set("uDeepCol", m[13], m[14], m[15]);
        p.set("uFall", Rocks.fallX, Rocks.fallZ, 3.6f, 0f);
        // no water in the hull, however the waves stand
        // from the saddle it is kept out however high it stands; from elsewhere a wave may go over it
        p.matrix("uHullAt", w.place).set("uHull", w.tale.filmed() ? -9f : w.foot ? 0.10f : 9f);
        float[] swims = place.pup == null || place.pup.away ? null : place.pup.put[0];
        p.set("uPup", swims == null ? 0f : swims[12], swims == null ? 0f : swims[14], Pup.STROKE, swims == null ? 0f : place.pup.swim);
    }

    /** The street as the mirror in it has it, when that is in view: all of it once more, from behind the glass. */
    private void pane() {
        look(vp);
        float dx = w.eyeX - Town.mirrorX, dz = w.eyeZ - Town.MIRROR_Z;
        paned = quality > 0 && dz < -0.3f && dx * dx + dz * dz < 24f * 24f && seen(Town.mirrorX, Town.mirrorY, Town.MIRROR_Z, 1.8f);
        // which way it looks, and how far off its plane is; what of the other side is left out
        wayX = 0f;
        wayZ = -1f;
        float at = -Town.MIRROR_Z, clear = 0.2f;
        if (!paned && quality > 0 && Loft.at(w.eyeX, w.eyeY, w.eyeZ) >= 0) {
            // the one over the basin
            Lot a = Loft.lot;
            float u = 0.5f * (Loft.MIRROR[0] + Loft.MIRROR[2]);
            if (Loft.inZ(w.eyeX, w.eyeZ) > Loft.MIRROR_V + 0.1f && seen(a.wx(u, Loft.MIRROR_V), a.floor + 2f, a.wz(u, Loft.MIRROR_V), 1.3f)) {
                paned = true;
                wayX = -M4.sin(a.yaw);
                wayZ = M4.cos(a.yaw);
                at = wayX * a.wx(u, Loft.MIRROR_V) + wayZ * a.wz(u, Loft.MIRROR_V);
                clear = 0.02f;
            }
        }
        if (!paned) return;
        cutX = -wayX;
        cutZ = -wayZ;
        cutAt = -at - clear;
        System.arraycopy(ONE, 0, flip, 0, 16);
        flip[0] = 1f - 2f * wayX * wayX;
        flip[2] = flip[8] = -2f * wayX * wayZ;
        flip[10] = 1f - 2f * wayZ * wayZ;
        flip[12] = 2f * at * wayX;
        flip[14] = 2f * at * wayZ;
        float[] seenVP = new float[16], seenBack = new float[16];
        M4.mul(seenVP, vp, flip);
        M4.invert(seenBack, seenVP);
        float x = w.eyeX, z = w.eyeZ, off = wayX * x + wayZ * z - at;
        w.eyeX = x - 2f * off * wayX;
        w.eyeZ = z - 2f * off * wayZ;
        turnAbout();
        bind(8, GL_TEXTURE_2D, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, fPane);
        glViewport(0, 0, pw, ph);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glDisable(GL_CULL_FACE);
        clipped = true;
        rider(scene(pSolid, seenVP, 2f).set("uNear", 1f));
        clipped = false;
        glFrontFace(GL_CW);
        still(seenVP, 2f);
        glFrontFace(GL_CCW);
        glDisable(GL_CULL_FACE);
        water(scene(pWater, seenVP, 2f), false);
        sea();
        scene(pBack, seenVP, 2f).matrix("uBack", seenBack).set("uDeepCol", MOODS[mood][13], MOODS[mood][14], MOODS[mood][15]).set("uDisc", mood == World.STORM ? 0f : mood == World.NIGHT ? 2f : 1f);
        full();
        glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, new int[]{GL_DEPTH_ATTACHMENT}, 0);
        w.eyeX = x;
        w.eyeZ = z;
        turnAbout();
        look(vp);
    }

    private void turnAbout() {
        about(right);
        about(up);
        about(behind);
    }

    private void about(float[] v) {
        float a = 2f * (wayX * v[0] + wayZ * v[2]);
        v[0] -= a * wayX;
        v[2] -= a * wayZ;
    }

    // which way the mirror looks that is in view; what its pass leaves out
    private float wayX, wayZ = -1f, cutX, cutZ = 1f, cutAt;

    private void refill(int b, FloatBuffer f, float[] a, int n) {
        f.clear();
        f.put(a, 0, n).flip();
        glBindBuffer(GL_ARRAY_BUFFER, b);
        glBufferSubData(GL_ARRAY_BUFFER, 0, n * 4, f);
    }

    void frame(float dt) {
        if (pace.changed) {
            pace.changed = false;
            dirty = true;
        }
        if (dirty) resize();
        if (vGrand != 0) handed();
        if (mood != w.mood) weather();
        if (w.dream.on != dreamt) {
            // it is made of dabs: so many dots would be drawn in vain
            dreamt = w.dream.on;
            hold(dreamt ? Math.min(0.62f, wide()) : 0f, 0);
            resize();
        }
        eye();
        if (w.dream.walks()) {
            dream();
            shown(dt);
            return;
        }
        if (patient || w.dream.looks()) houses.finish(w.eyeX, w.eyeZ); else houses.tend(w.eyeX, w.eyeZ, 0f);
        // past the clinic the shadows are cast anew, for what is there
        boolean cape = part == 2 ? w.eyeX < -300f && !(w.eyeZ > 54f && w.eyeX > Cape.INNER) : Land.cape(w.eyeX + 10f, w.eyeZ);
        int now = cape ? 2 : part == 1 && w.eyeX < -150f && w.eyeZ > 20f || w.eyeX < -178f && w.eyeZ > 60f ? 1 : 0;
        if (now != part) {
            part = now;
            standing();
        }
        if (houses.fresh(dt)) shadowsOfFresh();
        float[] m = MOODS[mood];
        sent = calls = 0;
        glDisable(GL_BLEND);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glDepthMask(true);

        // the small waves now
        glBindFramebuffer(GL_FRAMEBUFFER, fRipple);
        glViewport(0, 0, 512, 512);
        pRipple.use().fours("uWave", ripples(w.time));
        full();
        bind(7, GL_TEXTURE_2D, tRipple);
        glGenerateMipmap(GL_TEXTURE_2D);

        // what the machine leaves
        float cell = TRAIL_WIDE / TRAIL, nx = Math.round(w.x / cell) * cell, nz = Math.round(w.z / cell) * cell;
        int next = 1 - trail;
        glBindFramebuffer(GL_FRAMEBUFFER, fTrail[next]);
        glViewport(0, 0, TRAIL, TRAIL);
        bind(0, GL_TEXTURE_2D, tTrail[trail]);
        bind(5, GL_TEXTURE_2D, tGround);
        float fx = M4.sin(w.yaw), fz = -M4.cos(w.yaw), tail = 0.75f * w.afloat - 0.7f * (1f - w.afloat), v = Math.abs(w.speed);
        float bx = w.x + fx * tail, bz = w.z + fz * tail;
        pTrail.use().set("uWas", 0).set("uGround", 5).set("uGroundAt", Place.GX, Place.GZ, (float) Place.GW, (float) Place.GH);
        pTrail.set("uTrailAt", nx, nz, TRAIL_WIDE, 0f).set("uMoved", (nx - trailX) / TRAIL_WIDE, (nz - trailZ) / TRAIL_WIDE);
        if (first) { wasX = bx; wasZ = bz; }
        pTrail.set("uRun", wasX, wasZ, bx, bz).set("uHow", w.afloat > 0.4f ? Math.min(1f, v / 9f) : 0f, w.onSand() && !w.foot ? 1f : 0f, 0f, dt);
        full();
        trail = next;
        trailX = nx;
        trailZ = nz;
        wasX = bx;
        wasZ = bz;

        // the shadows of the machine and the hands
        float[] lo = {w.x - 1.9f, w.y - 0.3f, w.z - 1.9f}, hi = {w.x + 1.9f, w.y + (w.foot ? 2.9f : 1.7f), w.z + 1.9f};
        float ax = Math.abs(w.leftX - w.x), az = Math.abs(w.leftZ - w.z);
        if (w.foot && ax < 9f && az < 9f && Math.abs(w.leftY - w.y) < 6f) {
            // the machine left standing near by has its shadow too
            lo[0] = Math.min(lo[0], w.leftX - 1.7f); hi[0] = Math.max(hi[0], w.leftX + 1.7f);
            lo[2] = Math.min(lo[2], w.leftZ - 1.7f); hi[2] = Math.max(hi[2], w.leftZ + 1.7f);
            lo[1] = Math.min(lo[1], w.leftY - 0.3f);
        }
        if (w.room.open) {
            M4.place(roomPut, w.eyeX, w.eyeY, w.eyeZ, w.eyeYaw, w.eyePitch, 0f);
            for (int k = 0; k < 3; k++) { float c = k == 0 ? w.eyeX : k == 1 ? w.eyeY : w.eyeZ; lo[k] = c - 3f; hi[k] = c + 3f; }
        } else if (w.tale.filmed()) {
            // the one the film is about has the good shadow
            float[] c = place.pup.put[0];
            for (int k = 0; k < 3; k++) { lo[k] = c[12 + k] - 1.6f; hi[k] = c[12 + k] + 1.6f; }
        } else if (place.pup != null) {
            float[] c = place.pup.put[0];
            if (Math.abs(c[12] - w.x) < 7f && Math.abs(c[14] - w.z) < 7f && Math.abs(c[13] - w.y) < 4f) for (int k = 0; k < 3; k++) {
                lo[k] = Math.min(lo[k], c[12 + k] - 0.7f);
                hi[k] = Math.max(hi[k], c[12 + k] + 0.7f);
            }
        }
        bySide = false;
        if (place.folk[0] != null && !w.room.open && !w.tale.filmed()) for (int n = 0; n < 2; n++) {
            Folk f = place.folk[n];
            if (f.gone || Math.abs(f.x - w.x) > 8f || Math.abs(f.z - w.z) > 8f) continue;
            bySide = true;
            lo[0] = Math.min(lo[0], f.x - 0.9f); hi[0] = Math.max(hi[0], f.x + 0.9f);
            lo[2] = Math.min(lo[2], f.z - 0.9f); hi[2] = Math.max(hi[2], f.z + 0.9f);
            lo[1] = Math.min(lo[1], f.y - 0.3f); hi[1] = Math.max(hi[1], f.y + 2f);
        }
        lights();
        light(closeMat, lo, hi);
        glBindFramebuffer(GL_FRAMEBUFFER, fClose);
        glViewport(0, 0, CLOSE, CLOSE);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glClear(GL_DEPTH_BUFFER_BIT);
        glEnable(GL_POLYGON_OFFSET_FILL);
        glPolygonOffset(1.5f, 3f);
        pDepth.use().matrix("uVP", closeMat);
        if (w.room.open) {
            pDepth.matrix("uPut", roomPut);
            draw(vRoom, place.room.count);
        } else {
            if (!w.tale.filmed()) rider(pDepth);
            pup(pDepth, true);
            if (bySide) folk(pDepth);
            if (!w.tale.filmed()) town(pDepth);
            if (!w.tale.filmed()) cars(pDepth);
            if (!w.tale.filmed()) runaways(pDepth);
            racers(pDepth);
        }
        glDisable(GL_POLYGON_OFFSET_FILL);

        refill(bBuoy, fBuoy, w.buoys, w.buoys.length);
        refill(bSpray, fSpray, w.spray.out, Math.max(1, w.spray.count) * Spray.EACH);
        bind(0, GL_TEXTURE_2D, tSky);
        bind(1, GL_TEXTURE_2D, tShadow);
        bind(2, GL_TEXTURE_2D, tClose);
        bind(3, GL_TEXTURE_2D_ARRAY, tStuff);
        bind(10, GL_TEXTURE_2D, tLamps);
        bind(4, GL_TEXTURE_2D_ARRAY, tRelief);
        bind(6, GL_TEXTURE_2D, tTrail[trail]);

        // the place upside down, for the water
        glClearColor(0f, 0f, 0f, 0f);
        boolean mirrored = quality > 0 && !pace.rest && (without & Trial.MIRROR) == 0 && w.eyeZ < -14f;
        if (mirrored) {
            bind(8, GL_TEXTURE_2D, 0);
            glBindFramebuffer(GL_FRAMEBUFFER, fMirror);
            glViewport(0, 0, mw, mh);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glFrontFace(GL_CW);
            still(mirrorVP, 1f);
            glFrontFace(GL_CCW);
            scene(pFall, mirrorVP, 1f);
            glEnable(GL_BLEND);
            glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
            glDepthMask(false);
            draw(vFall, place.fall.count);
            glDepthMask(true);
            glDisable(GL_BLEND);
            glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, new int[]{GL_DEPTH_ATTACHMENT}, 0);
        }
        pane();
        iced();
        bind(8, GL_TEXTURE_2D, tPane);
        bind(12, GL_TEXTURE_2D, tScratch);
        bind(11, GL_TEXTURE_2D, tScene);

        // the picture: the near things first, the sky where nothing stands
        glBindFramebuffer(GL_FRAMEBUFFER, fDraw);
        glViewport(0, 0, W, H);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glDisable(GL_CULL_FACE);
        scene(pSolid, vp, 0f).set("uNear", 1f).matrix("uPut", w.bar);
        if ((without & Trial.RIDER) == 0 && !w.tale.filmed() && !(w.room.open && !w.foot)) rider(pSolid);
        // down by the water the sea goes before the sand: what lies under it is then not worked out in vain
        boolean by = w.eyeZ < 6f && w.eyeY < 16f;
        seaFirst = by ? mirrored ? 2 : 1 : 0;
        still(vp, 0f);
        seaFirst = 0;
        if (!by) waves(mirrored);
        scene(pBack, vp, 0f).matrix("uBack", back).set("uDeepCol", MOODS[mood][13], MOODS[mood][14], MOODS[mood][15]).set("uDisc", mood == World.STORM ? 0f : mood == World.NIGHT ? 2f : 1f);
        full();
        panes();
        glEnable(GL_BLEND);
        glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
        glDepthMask(false);
        scene(pFall, vp, 0f);
        draw(vFall, place.fall.count);
        scene(pSpray, vp, 0f).set("uRight", right[0], right[1], right[2]).set("uUp", up[0], up[1], up[2]);
        glBindVertexArray(vSpray);
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, w.spray.count);
        if (mood == World.STORM) {
            boolean rides = !w.foot && !w.tale.filmed();
            pRain.use().matrix("uVP", vp).set("uEye", w.eyeX, w.eyeY, w.eyeZ).set("uTime", w.time).set("uFall", -3.6f, -12.5f, 1.2f);
            pRain.set("uWay", -3.6f - (rides ? w.vx : 0f), -12.5f, 1.2f - (rides ? w.vz : 0f)).set("uTone", 0.60f, 0.64f, 0.68f);
            Hall h = Hall.close(w.eyeX, w.eyeZ);
            if (Loft.lot != null && Math.abs(w.eyeX - Loft.lot.mx) + Math.abs(w.eyeZ - Loft.lot.mz) < 40f) pRain.set("uDry", Loft.lot.mx, Loft.lot.mz, M4.cos(Loft.lot.yaw), M4.sin(Loft.lot.yaw)).set("uDryBy", Loft.WIDE * 0.5f, Loft.DEEP * 0.5f, Loft.lot.floor + Loft.TOP);
            else if (Home.lot != null && Math.abs(w.eyeX - Home.lot.mx) + Math.abs(w.eyeZ - Home.lot.mz) < 40f) pRain.set("uDry", Home.lot.mx, Home.lot.mz, M4.cos(Home.lot.yaw), M4.sin(Home.lot.yaw)).set("uDryBy", Home.WIDE * 0.5f, Home.DEEP * 0.5f, Home.lot.floor + Home.TOP);
            else if (Quarter.workshop != null && Math.abs(w.eyeX - Quarter.workshop.mx) + Math.abs(w.eyeZ - Quarter.workshop.mz) < 36f) {
                Lot a = Quarter.workshop;
                pRain.set("uDry", a.mx, a.mz, M4.cos(a.yaw), M4.sin(a.yaw)).set("uDryBy", a.wide * 0.5f, a.deep * 0.5f, a.floor + 9f);
            } else if (Arena.near(w.eyeX, w.eyeZ, 44f)) pRain.set("uDry", Arena.lot.mx, Arena.lot.mz, M4.cos(Arena.lot.yaw), M4.sin(Arena.lot.yaw)).set("uDryBy", Arena.WIDE * 0.5f, Arena.DEEP * 0.5f, Arena.lot.floor + 9f);
            else if (Odeon.near(w.eyeX, w.eyeZ, 44f)) pRain.set("uDry", Odeon.lot.mx, Odeon.lot.mz, M4.cos(Odeon.lot.yaw), M4.sin(Odeon.lot.yaw)).set("uDryBy", Odeon.WIDE * 0.5f, Odeon.DEEP * 0.5f, Odeon.lot.floor + 10f);
            else if (Council.near(w.eyeX, w.eyeZ, 44f)) pRain.set("uDry", Council.lot.mx, Council.lot.mz, M4.cos(Council.lot.yaw), M4.sin(Council.lot.yaw)).set("uDryBy", Council.WIDE * 0.5f, Council.DEEP * 0.5f, Council.lot.floor + 14f);
            else if (h == null) pRain.set("uDryBy", 0f, 0f, 0f);
            else pRain.set("uDry", h.lot.mx, h.lot.mz, M4.cos(h.lot.yaw), M4.sin(h.lot.yaw)).set("uDryBy", h.lot.wide * 0.5f, h.lot.deep * 0.5f, h.lot.floor + h.lot.storeys * Town.STOREY + 1.5f);
            glBindVertexArray(vNone);
            glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, quality == 0 || pace.rest ? 900 : 1800);
        }
        glDepthMask(true);
        glDisable(GL_BLEND);
        if (w.room.open) {
            // the room is nearer than anything out there
            glClear(GL_DEPTH_BUFFER_BIT);
            scene(pSolid, vp, 0f).set("uNear", 1f).matrix("uPut", roomPut);
            draw(vRoom, place.room.count);
        }
        if (w.dream.looks()) keeps();
        shown(dt);
    }

    /** What has been drawn, to the screen: the light spilling over, the lens, the signs. */
    private void shown(float dt) {
        float[] m = MOODS[mood];
        glDisable(GL_DEPTH_TEST);
        glBindFramebuffer(GL_READ_FRAMEBUFFER, fDraw);
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, fScene);
        glBlitFramebuffer(0, 0, W, H, 0, 0, W, H, GL_COLOR_BUFFER_BIT, GL_NEAREST);
        glInvalidateFramebuffer(GL_READ_FRAMEBUFFER, 2, new int[]{GL_COLOR_ATTACHMENT0, GL_DEPTH_ATTACHMENT}, 0);

        // the light spilling over
        pGlow.use().set("uFrom", 0).set("uOver", (mood == World.DAY || mood == World.MORNING ? 2.6f : mood == World.NIGHT ? 1.5f : 1.1f) / m[9]);
        int glows = (without & Trial.GLOW) == 0 ? 7 : 0;
        for (int k = 0; k < glows; k++) {
            glBindFramebuffer(GL_FRAMEBUFFER, fGlow[k]);
            glViewport(0, 0, gw[k], gh[k]);
            bind(0, GL_TEXTURE_2D, k == 0 ? tScene : tGlow[k - 1]);
            pGlow.set("uStep", k == 0 ? 0 : 1);
            full();
        }
        pGlow.set("uStep", 2);
        glEnable(GL_BLEND);
        glBlendFunc(GL_ONE, GL_ONE);
        for (int k = glows - 2; k >= 0; k--) {
            glBindFramebuffer(GL_FRAMEBUFFER, fGlow[k]);
            glViewport(0, 0, gw[k], gh[k]);
            bind(0, GL_TEXTURE_2D, tGlow[k + 1]);
            full();
        }
        glDisable(GL_BLEND);
        glBindFramebuffer(GL_FRAMEBUFFER, fRays);
        glViewport(0, 0, gw[1], gh[1]);
        float ahead = -(sun[0] * behind[0] + sun[1] * behind[1] + sun[2] * behind[2]);
        if (ahead > 0.15f && mood != World.STORM && mood != World.NIGHT && glows > 0) {
            float sx = (sun[0] * right[0] + sun[1] * right[1] + sun[2] * right[2]) / ahead / (tanY * aspect);
            float sy = (sun[0] * up[0] + sun[1] * up[1] + sun[2] * up[2]) / ahead / tanY;
            bind(0, GL_TEXTURE_2D, tScene);
            pRays.use().set("uFrom", 0).set("uSunUv", sx * 0.5f + 0.5f, sy * 0.5f + 0.5f).set("uOver", (mood == World.DAY ? 3f : mood == World.MORNING ? 1.6f : 0.9f) / m[9]);
            full();
        } else {
            glClear(GL_COLOR_BUFFER_BIT);
        }

        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glViewport(0, 0, sw, sh);
        if (paged) under();
        glViewport(panel[0], sh - panel[3], panel[2] - panel[0], panel[3] - panel[1]);
        bind(0, GL_TEXTURE_2D, tScene);
        bind(1, GL_TEXTURE_2D, tGlow[0]);
        bind(2, GL_TEXTURE_2D, tRays);
        float near = Math.min(1f, 0.011f / Math.max(dt, 0.004f));
        pFinal.use().set("uScene", 0).set("uGlow", 1).set("uRays", 2).matrix("uBack", back).matrix("uWasVP", wasVP).set("uEye", w.eyeX, w.eyeY, w.eyeZ);
        pFinal.set("uTime", w.time).set("uExpose", m[9]).set("uSmear", first ? 0f : near).set("uDrops", Math.max(w.wetGlass, mood == World.STORM ? w.room.open ? 0f : w.tale.filmed() ? 0.08f : w.foot ? 0.2f : 0.34f : 0f));
        pFinal.set("uCalm", CALM[mood]).set("uStorm", m[6]).set("uWarm", m[16], m[17], m[18]).set("uAspect", aspect).set("uSharp", 0.12f).set("uKeep", 1f / W, 1f / H, 0f, 0f);
        float beam = w.time * 0.42f;
        pFinal.set("uCurtain", dawn > 0f ? -ease(dawn) : w.room.open ? 1f - w.room.in : w.cars != null && w.cars.duty.white > 0f ? -w.cars.duty.white : w.dream.on ? w.dream.dark : w.tale.dark, w.dream.on ? 0f : w.tale.flash);
        pFinal.set("uBeam", M4.cos(beam), M4.sin(beam), w.room.open || w.dream.on ? 0f : BEAMS[mood], 0f).set("uLight", Land.LIGHT_X, Land.lightFoot() + 21.7f, Land.LIGHT_Z);
        full();
        if (paged) {
            if (w.comic.take) keep();
            glViewport(0, 0, sw, sh);
            aspect = sw / (float) sh;
        }
        if (w.tale.step == Prologue.TITLE) again(w.tale.t, dt);
        hud();
        // the film comes out of the lamp's light, and so does the game
        if (titling && w.tale.step != Prologue.TITLE) dawn = 1f;
        titling = w.tale.step == Prologue.TITLE;
        dawn = Math.max(0f, dawn - dt / 1.25f);
        first = false;
    }

    // ---- the buttons ----

    /** Which button is at a place on the screen: 0 all stands still, 1 down from the machine or up on it, 2 past the film, 4 the compass; -1 none. */
    int button(float x, float y) {
        float u = unit();
        if (w.room.open) return -1;
        for (int k = 0; k < buttons(); k++) {
            float dx = x - buttonX(k), dy = y - u * 1.6f;
            if (dx * dx + dy * dy < u * u * 1.35f) return w.tale.filmed() ? 2 : k == 0 ? 0 : k == 1 ? 4 : k == 3 ? 5 : 1;
        }
        return -1;
    }

    /** From the right: all stands still, or past the film; the compass; and, when it is of use, the machine's. */
    private int buttons() { return w.tale.filmed() || w.tale.cam != null ? 1 : w.wheeled() ? w.cars.truck.drives() ? 4 : 2 : w.mayRide() || w.house.sits || w.cars != null && w.cars.fare.on() ? 3 : 2; }

    /** Whether the place is told in numbers under the compass. */
    boolean placed;

    /** Whether a place on the screen is the sign over the goal. */
    boolean sign(float x, float y) {
        float u = unit(), dx = x - signX, dy = y - signY;
        return signed && !w.room.open && dx * dx + dy * dy < u * u * 1.3f;
    }

    private boolean signed;
    private float signX, signY;

    /** The row of the slate at a place on the screen, from the top; -1, none; -2, off the slate. */
    int row(float x, float y) {
        if (x < slateX0 || x > slateX1 || y < slateY0 - rowHigh || y > slateY1) return -2;
        int k = (int) Math.floor((y - slateY0) / rowHigh);
        return y < slateY0 ? -1 : k;
    }

    private float slateX0, slateX1, slateY0, slateY1, rowHigh;

    /** Whether a place on the screen is the count of frames. */
    boolean counter(float x, float y) {
        float u = unit();
        return x < u * 3.2f && y < u * 3.1f;
    }

    private float unit() { return Math.min(sw, sh) * 0.058f; }

    private float buttonX(int k) { return sw - unit() * (1.5f + 2.3f * k); }

    /** The small waves' numbers now: each its way round the tile twice over, its height, where it is on its way. */
    private final float[] ripple = new float[34 * 4];

    private float[] ripples(float t) {
        for (int i = 0; i < 34; i++) {
            float len = 3f + i * 0.92f + 5f * Noise.hash(i, 1, 5), a = 1.82f + (Noise.hash(i, 2, 5) - 0.5f) * 2.9f;
            float kx = Math.round(Math.cos(a) * len), kz = Math.round(Math.sin(a) * len), kk = (float) Math.sqrt(kx * kx + kz * kz);
            double each = 2 * Math.PI / RIPPLE_SIDE, k = kk * each, pace = Math.sqrt(9.81 * k + 0.000074 * k * k * k);
            ripple[i * 4] = kx;
            ripple[i * 4 + 1] = kz;
            ripple[i * 4 + 2] = kk < 0.5f ? 0f : 0.034f * (float) Math.pow(3f / kk, 1.25) * (0.6f + 0.8f * Noise.hash(i, 3, 5));
            ripple[i * 4 + 3] = (float) ((6.2831853 * Noise.hash(i, 4, 5) - pace * t) % (2 * Math.PI));
        }
        return ripple;
    }

    private boolean titling;

    static boolean clean;
    static float zoom = 1f;
    private void hud() {
        if (clean || w.dream.on) return;
        float u = unit();
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glBindVertexArray(vNone);
        pHud.use();
        boolean filmed = w.tale.filmed();
        signed = false;
        if (w.room.open) {
            slate(u);
            glDisable(GL_BLEND);
            return;
        }
        for (int k = 0, n = buttons(); k < n; k++) {
            pHud.set("uTone", k == 2 && meant() ? 1 : 0).set("uWhat", filmed ? 5 : k == 0 ? 8 : k == 1 ? 9 : 4).set("uValue", k == 3 ? 3 : k == 2 && w.foot && !w.wheeled() && !w.house.sits && !(w.cars != null && w.cars.fare.on()) ? 1 : 0).set("uPx", u);
            // north is behind one who looks out to sea
            pHud.set("uTurn", 3.14159f - w.eyeYaw);
            pHud.set("uRect", buttonX(k) / sw * 2f - 1f, 1f - u * 1.6f / sh * 2f, 2f * u / sw, 2f * u / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        if (!filmed && !w.comic.open) {
            count(fps, u * 1.6f, u * 1.45f, u * 0.42f);
            count(percent(), u * 1.6f, u * 2.35f, u * 0.24f);
            offered = false;
            if (w.tale.cam == null) {
                steering(u);
                offer(u);
                sign(u);
                bell(u);
            }
            else if (w.recital.phase == Recital.BOARD) offer(u);
            if (w.hunt.phase == Hunt.ON) balls(u);
            if (w.folder.phase == Folder.RACE && w.tale.cam == null) papers(u);
            if (w.hunt.on() && w.hunt.phase != Hunt.CALL) for (int k = 0; k < Hunt.MANY; k++) {
                // a board for each of them: alight, or out
                float s = u * 0.44f, x = u * (4.0f + 1.02f * k);
                pHud.use().set("uWhat", 6).set("uTone", 0).set("uValue", w.hunt.all[k].caught() ? 14 : 13).set("uPx", s).set("uRect", x / sw * 2f - 1f, 1f - u * 1.6f / sh * 2f, 2f * s / sw, 2f * s / sh);
                glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
            }
        }
        if (!filmed && w.folder.on() && w.folder.phase != Folder.CALL && w.folder.phase != Folder.TRIP) for (int k = 0; k < Folder.ALL; k++) {
            // a sheet for each there was: whose it is now, or nobody's yet
            float s = u * 0.31f, x = u * (3.85f + 0.55f * k);
            pHud.use().set("uWhat", 14).set("uValue", w.folder.has[k]).set("uPx", s).set("uRect", x / sw * 2f - 1f, 1f - u * 1.6f / sh * 2f, 2f * s / sw, 2f * s / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        if (w.tale.step != Prologue.TITLE && !w.book.open && !w.comic.open) likes(u);
        coached(u);
        if (placed && !filmed && !w.book.open && !w.comic.open && letters != null) figures("X " + whole(-w.x) + "   Z " + whole(w.z) + "   H " + whole(w.y), u * 0.46f, sw - u * 0.55f, u * 3.05f, false);
        words(u);
        hand(u);
        glDisable(GL_BLEND);
    }

    // where the light of the one who leads falls now, how much of it there is, how much the rest is dimmed; the hand
    private float litX, litY, lit, dim, handed;
    private int handDoes;
    /** How quickly signs and lines come and go: 1; for a still picture, at once. */
    float swift = 1f;

    /** The rest of the picture a little darker, a ring that spreads round the button or the sign that is meant. */
    private void coached(float u) {
        Coach c = w.tale.coach;
        int k = w.tale.filmed() || w.tale.cam != null || !w.tale.free() ? Coach.NONE : c.light();
        float x = buttonX(2), y = u * 1.6f;
        if (k == Coach.SIGN) { x = signX; y = signY; if (!signed) k = Coach.NONE; }
        else if (k == Coach.OFFER) { x = offerX; y = offerY; if (!offered) k = Coach.NONE; }
        else if (k == Coach.BUTTON && buttons() < 3) k = Coach.NONE;
        if (k != Coach.NONE) { litX = x; litY = y; }
        lit += ((k != Coach.NONE ? 1f : 0f) - lit) * Math.min(1f, 0.12f * swift);
        // the hand on the glass is about something: it is to see where it goes
        dim += ((k != Coach.NONE && !w.down ? 0.26f : 0f) - dim) * Math.min(1f, 0.10f * swift);
        if (lit < 0.02f) return;
        if (dim > 0.01f) {
            float all = Math.max(sw, sh) * 1.5f;
            pHud.use().set("uWhat", 12).set("uTurn", u * 1.75f / all).set("uPx", all).set("uFade", dim).set("uRect", litX / sw * 2f - 1f, 1f - litY / sh * 2f, 2f * all / sw, 2f * all / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        float r = u * 2.3f;
        pHud.use().set("uWhat", 11).set("uTurn", c.t * 0.75f).set("uPx", r).set("uFade", lit).set("uRect", litX / sw * 2f - 1f, 1f - litY / sh * 2f, 2f * r / sw, 2f * r / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    private static float ease(float a) { a = Math.max(0f, Math.min(1f, a)); return a * a * (3f - 2f * a); }

    /** The hand that shows it: puts a finger on the glass and holds it, draws it aside, flicks it up, or taps what is lit. */
    private void hand(float u) {
        Coach c = w.tale.coach;
        int does = w.tale.filmed() || w.tale.cam != null || !w.tale.free() ? Coach.NONE : c.hand();
        boolean shown = does != Coach.NONE && does != Coach.LOOK && !(does == Coach.HOLD && w.down) && !(does == Coach.TAP && lit < 0.5f);
        if (does != handDoes) { handed -= 0.09f * swift; if (handed <= 0f) { handed = 0f; handDoes = does; } }
        else handed = Math.max(0f, Math.min(1f, handed + (shown ? 0.06f : -0.09f) * swift));
        if (handed <= 0.01f || handDoes == Coach.NONE || handDoes == Coach.LOOK) return;
        // beside the brum, where the thumb is
        float bx = sw * (aspect < 1f ? 0.73f : 0.70f), by = sh * (aspect < 1f ? 0.66f : 0.55f);
        float t = c.t, x = bx, y = by, on = 1f, a = 1f, way = 9f, far = 0f, reach = Math.min(sw, sh);
        if (handDoes == Coach.HOLD) {
            float k = t % 3.4f;
            on = ease((k - 0.25f) / 0.25f) * (1f - ease((k - 2.8f) / 0.25f));
        } else if (handDoes == Coach.SIDES) {
            far = M4.sin(t * 2.1f);
            x += far * reach * 0.11f;
            way = 0f;
        } else if (handDoes == Coach.UP) {
            float k = t % 1.9f;
            on = ease(k / 0.2f) * (1f - ease((k - 0.72f) / 0.15f));
            y -= reach * (0.26f * ease((k - 0.5f) / 0.26f) - 0.08f);
            way = 1.5708f;
        } else if (handDoes == Coach.TAP) {
            float k = t % 1.5f;
            on = ease((k - 0.35f) / 0.18f) * (1f - ease((k - 0.75f) / 0.2f));
            x = litX;
            y = litY + u * 0.15f;
        }
        a = handed * (w.down && handDoes != Coach.TAP ? 0.62f : 1f);
        pHud.use();
        if (way < 9f) for (int k = way == 0f ? 0 : 1; k < 2; k++) {
            // which way it is to go
            float s = u * 0.62f, q = way == 0f ? k == 0 ? 3.14159f : 0f : way, ax = bx, ay = by;
            if (way == 0f) ax += (k == 0 ? -1f : 1f) * (reach * 0.11f + u * 1.3f); else { ax -= u * 1.7f; ay -= 0.10f * reach; }
            pHud.set("uWhat", 7).set("uPx", s).set("uTurn", q).set("uRect", ax / sw * 2f - 1f, 1f - ay / sh * 2f, 2f * s / sw, 2f * s / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        if (on > 0.02f && handDoes != Coach.TAP) {
            float r = u * 1.15f;
            pHud.set("uWhat", 11).set("uTurn", t * 0.9f).set("uPx", r).set("uFade", a * on).set("uRect", x / sw * 2f - 1f, 1f - y / sh * 2f, 2f * r / sw, 2f * r / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        // its finger's end is on the spot; lifted, it is nearer the eye and a little off
        float s = u * 2.0f * (1.12f - 0.12f * on), hx = x - s * 0.13f + u * 0.16f * (1f - on), hy = y + s * 0.67f + u * 0.34f * (1f - on);
        pHud.set("uWhat", 13).set("uTurn", on).set("uPx", s).set("uFade", a * (0.72f + 0.28f * on)).set("uRect", hx / sw * 2f - 1f, 1f - hy / sh * 2f, 2f * s / sw, 2f * s / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    private final float[] goal = new float[3];

    // the sign of what may be done close by: whether it is shown, where on the screen, how large
    private boolean offered;
    private float offerX, offerY, offerS;

    /** Over a thing close by that can be used: touched, the brum goes and does it. */
    private void offer(float u) {
        Offer f = w.offer;
        if (f.what < 0) return;
        float dx = f.x - w.eyeX, dy = f.y + 0.06f * M4.sin(w.time * 2.2f) - w.eyeY, dz = f.z - w.eyeZ;
        float ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]), a = dx * right[0] + dy * right[1] + dz * right[2], b = dx * up[0] + dy * up[1] + dz * up[2];
        float deep = Math.max(ahead, 1f), x = a / deep / (tanY * aspect), y = b / deep / tanY, calm = f.what == Offer.MALLET ? 1f : f.calm, s = u * Math.max(0.86f, Math.min(1.15f, 8f / deep)) * (0.46f + 0.54f * calm);
        // out of the picture, at its edge: within the thumb's reach all the same
        float ex = 1f - 2.4f * u / sw, ey = 0.62f;
        if (calm < 0.5f && (ahead < 1f || Math.abs(x) > ex || Math.abs(y) > ey)) return;
        if (ahead < 1f || Math.abs(x) > ex) {
            // lower than the sign over where to go, which may be at the same edge
            x = ahead < 1f ? a < 0f ? -ex : ex : x;
            y = -0.24f;
        }
        x = Math.max(-ex, Math.min(ex, x));
        y = Math.max(f.what == Offer.GATE ? -0.86f : -0.45f, Math.min(ey, y));
        // a ring that breathes, so that it is seen to be a thing to touch
        float r = s * (1.10f + 0.05f * calm * M4.sin(w.time * 3.4f));
        pHud.use().set("uWhat", 6).set("uValue", f.what).set("uTone", f.what == Offer.MALLET ? 2 : calm > 0.5f ? 1 : 0).set("uPx", r).set("uRect", x, y, 2f * r / sw, 2f * r / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        offered = true;
        offerS = r;
        offerX = (x * 0.5f + 0.5f) * sw;
        offerY = (0.5f - y * 0.5f) * sh;
    }

    private float bellX, bellY, bellS;

    /** The town's bell, at the left side: clear of the buttons, of the line at the top, of the sign over where to go. */
    private void bell(float u) {
        float k = w.bell.shown;
        bellS = 0f;
        if (k < 0.02f || w.bell.what < 0) return;
        bellX = u * (1.95f - 3.6f * (1f - k) * (1f - k));
        bellY = u * (aspect < 1f ? 9.2f : 5.4f);
        bellS = u * (0.98f + 0.05f * M4.sin(w.time * 3.1f));
        pHud.use().set("uWhat", 6).set("uValue", 31).set("uTone", 1).set("uTurn", w.bell.swing).set("uPx", bellS).set("uRect", bellX / sw * 2f - 1f, 1f - bellY / sh * 2f, 2f * bellS / sw, 2f * bellS / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    /** What it calls to, under it. */
    private void called(float u) {
        String n = "bell." + w.bell.what;
        int[] p = page(n, u * 0.62f, Math.round(u * 9f), Letters.BOLD, true);
        float half = letters(n, p) * 0.5f + u * 0.35f, x = Math.max(half + u * 0.3f, bellX), y = bellY + u * 1.25f + p[2] * 0.5f, a = w.bell.shown;
        pText.set("uInkCol", 0.030f, 0.036f, 0.044f, 0.55f * a).set("uRound", u * 0.4f);
        lay(1, x, y, half * 2f, p[2] + u * 0.25f);
        ink(p, x, y, 1f, 99f, 0.98f, 0.93f, 0.80f, a);
    }

    boolean bell(float x, float y) {
        float dx = x - bellX, dy = y - bellY;
        return bellS > 0f && w.bell.shown > 0.5f && !w.room.open && !w.book.open && !w.comic.open && w.tale.cam == null && w.tale.card() == null && dx * dx + dy * dy < bellS * bellS * 1.9f;
    }

    /** Whether a place on the screen is that sign. */
    boolean offer(float x, float y) {
        float dx = x - offerX, dy = y - offerY;
        return offered && w.offer.what >= 0 && !w.room.open && dx * dx + dy * dy < offerS * offerS * 1.7f;
    }

    /** Whether the third button is what is to be touched now: up on the machine, or down off whatever one is on. */
    private boolean meant() {
        if (w.house.sits) return true;
        if (w.wheeled()) return Math.abs(w.cars.truck.v) < 1f;
        if (w.cars != null && w.cars.fare.on()) return true;
        return w.foot ? w.mayRide() && w.tale.step != Prologue.BACK : w.tale.step == Prologue.BACK ? w.tale.moored() || w.aground > 0f : w.aground > 0f;
    }

    /** Whether the sign over the goal does something, touched. */
    private boolean touched(int what) { return what == 1 && w.foot && w.mayRide() || what == 2 && !w.foot && w.tale.moored(); }

    /** The steering wheel, right under the thumb: as large as a real one, of light, turned as the pickup's is; green with the gas on, coral with the brake; let go, a faint one where the thumb would come down. How fast one goes, up on the left. */
    private void steering(float u) {
        if (!w.wheeled() || !w.cars.truck.drives()) return;
        Truck t = w.cars.truck;
        boolean held = w.down && w.tale.free();
        float half = Math.min(sw, sh) * (aspect < 1f ? 0.48f : 0.36f), in = half * 0.85f, x = held ? t.midX() : sw * 0.285f, y = held ? t.midY() : sh - Math.min(sw, sh) * (aspect < 1f ? 0.42f : 0.34f);
        x = Math.max(in, Math.min(sw - in, x));
        y = Math.max(sh * 0.3f, Math.min(sh - in, y));
        wheelSeen += ((held ? 1f : 0f) - wheelSeen) * 0.2f;
        wheelX = held && wheelSeen < 0.3f || wheelX == 0f ? x : wheelX + (x - wheelX) * 0.35f;
        wheelY = held && wheelSeen < 0.3f || wheelY == 0f ? y : wheelY + (y - wheelY) * 0.35f;
        pHud.use().set("uWhat", 20).set("uValue", !held ? 0 : t.pull > 0f ? 2 : t.pull < 0f ? 3 : 1).set("uPx", half).set("uTurn", t.steer * 2.2f).set("uTint", 0.45f + 0.55f * wheelSeen);
        pHud.set("uRect", wheelX / sw * 2f - 1f, 1f - wheelY / sh * 2f, 2f * half / sw, 2f * half / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        pHud.set("uTint", 0f);
        // not under the line that tells how
        if (w.tale.hint() == null) count(Math.round(Math.abs(t.v) * 3.6f), u * 1.75f, u * 4.1f, u * 0.62f);
    }

    private float wheelX, wheelY, wheelSeen;

    /** The sign over where to go, how far it is under it; out of the picture, an arrow at its edge. */
    private void sign(float u) {
        // on the ice one is nowhere to go
        int what = w.rink.on ? -1 : w.tale.goal(goal);
        if (what < 0) return;
        float dx = goal[0] - w.eyeX, dy = goal[1] - w.eyeY, dz = goal[2] - w.eyeZ;
        float ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]), a = dx * right[0] + dy * right[1] + dz * right[2], b = dx * up[0] + dy * up[1] + dz * up[2];
        float far = (float) Math.sqrt(dx * dx + dz * dz), x = a / Math.max(Math.abs(ahead), 0.1f) / (tanY * aspect), y = b / Math.max(Math.abs(ahead), 0.1f) / tanY;
        float ex = 1f - 1.5f * 2f * u / sw, ey = 0.62f;
        boolean out = ahead < 0.1f || Math.abs(x) > ex;
        if (out) x = (ahead < 0.1f ? (a < 0f ? -1f : 1f) : Math.signum(x)) * ex;
        y = Math.max(-0.25f, Math.min(ey, out ? 0.05f : y));
        float s = u * 0.72f, px = (x * 0.5f + 0.5f) * sw, py = (0.5f - y * 0.5f) * sh;
        pHud.use().set("uWhat", 6).set("uValue", what).set("uTone", touched(what) ? 1 : 0).set("uPx", s).set("uRect", x, y, 2f * s / sw, 2f * s / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        if (out) {
            float side = x < 0f ? -1f : 1f;
            pHud.set("uWhat", 7).set("uPx", s * 0.7f).set("uTurn", side < 0f ? 3.14159f : 0f).set("uRect", x - side * 2f * s * 1.45f / sw * -0.62f, y, 1.4f * s / sw, 1.4f * s / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        signed = true;
        signX = px;
        signY = py;
        // and what it stands for, in a word: at first, and whenever one stops
        spelt = what != wasWhat ? 9f : Math.max(Math.abs(w.speed) < 0.6f ? 2f : 0f, spelt - swift / 60f);
        wasWhat = what;
        nameY = py + s * (far > 6f ? 2.15f : 1.5f);
        if (far > 6f) count(Math.min(999, Math.round(far + w.tale.further)), px, py + s * 1.55f, u * 0.26f);
    }

    /**
     * Where each of those that burn is: a ball of fire at the picture's edge the way it is, or over it where a
     * house hides it; the larger the nearer; under the nearest, how far. One that is seen needs none.
     */
    /** Over the sheets that lie on somebody else's way, when one is seen from here: a small quiet one of paper. */
    private void papers(float u) {
        for (int i = Folder.OURS; i < Folder.MANY; i++) {
            float[] g = w.folder.at[i];
            if (w.folder.has[i] != 0) continue;
            float dx = g[0] - w.eyeX, dy = g[1] + 1.5f - w.eyeY, dz = g[2] - w.eyeZ, far = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (far > 95f || Math.abs(g[1] - w.y) > 14f) continue;
            float ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]), x = (dx * right[0] + dy * right[1] + dz * right[2]) / Math.max(0.1f, ahead) / (tanY * aspect), y = (dx * up[0] + dy * up[1] + dz * up[2]) / Math.max(0.1f, ahead) / tanY;
            if (ahead < 1f || Math.abs(x) > 0.94f || Math.abs(y) > 0.80f) continue;
            float s = u * (0.38f + 0.16f * Math.max(0f, 1f - far / 60f));
            pHud.use().set("uWhat", 14).set("uValue", 2).set("uPx", s).set("uRect", x, y + 0.012f * M4.sin(w.time * 2.6f + i), 2f * s / sw, 2f * s / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
    }

    private float spelt, nameY;
    private int wasWhat = -9;

    /** The name of what the sign leads to, under it. */
    private void name(float u) {
        if (!signed || spelt <= 0f) return;
        String n = wasWhat == 0 ? w.tale.step == Prologue.GO ? "sign.puppy" : "sign.vets" : "sign." + wasWhat;
        if (Lang.say(n).length() == 0) return;
        int[] p = page(n, u * 0.62f, Math.round(u * 9f), Letters.BOLD, true);
        float half = letters(n, p) * 0.5f + u * 0.35f, x = Math.max(half + u * 0.2f, Math.min(sw - half - u * 0.2f, signX)), a = Math.min(1f, spelt);
        pText.set("uInkCol", 0.030f, 0.036f, 0.044f, 0.55f * a).set("uRound", u * 0.4f);
        lay(1, x, nameY + p[2] * 0.5f, half * 2f, p[2] + u * 0.25f);
        ink(p, x, nameY + p[2] * 0.5f, 1f, 99f, 0.98f, 0.93f, 0.80f, a);
    }

    private void balls(float u) {
        Runaway next = w.hunt.next();
        for (int i = 0; i < Hunt.MANY; i++) {
            Runaway g = w.hunt.all[i];
            if (g.state == Runaway.AWAY || g.caught()) continue;
            float dx = g.x - w.eyeX, dy = g.y + 1.5f - w.eyeY, dz = g.z - w.eyeZ, far = (float) Math.sqrt(dx * dx + dz * dz);
            float ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]), a = dx * right[0] + dy * right[1] + dz * right[2], b = dx * up[0] + dy * up[1] + dz * up[2];
            float d = Math.max(Math.abs(ahead), 0.1f), x = a / d / (tanY * aspect), y = b / d / tanY, ex = 1f - 1.5f * u / sw, top = 1f - 7.4f * u / sh, foot = -1f + 5f * u / sh;
            if (g == next && !(g.seen && far < 75f) && far > 14f && w.tale.round(g.x, g.z)) {
                // houses between, or what is not to be crossed: the way the streets go there
                w.tale.streets(g.x, g.y, g.z, goal);
                dx = goal[0] - w.eyeX; dy = goal[1] - 1.3f - w.eyeY; dz = goal[2] - w.eyeZ;
                far = Math.max(far, w.tale.further + 32f);
                ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]); a = dx * right[0] + dy * right[1] + dz * right[2]; b = dx * up[0] + dy * up[1] + dz * up[2];
                d = Math.max(Math.abs(ahead), 0.1f); x = a / d / (tanY * aspect); y = b / d / tanY;
            }
            boolean in = ahead > 0.5f && Math.abs(x) < ex && y < top && y > foot;
            if (in && g.seen && far < 75f) {
                if (g == next && far > 6f && w.offer.what != Offer.MALLET) count(Math.min(999, Math.round(far)), (x * 0.5f + 0.5f) * sw, (0.5f - y * 0.5f) * sh - 2.3f / far / tanY * sh * 0.5f - u * 0.5f, u * 0.26f);
                continue;
            }
            if (!in) {
                // the way it is from the middle of the picture, seen from above, cut at its edge
                float c = (float) Math.atan2(dx * M4.cos(w.eyeYaw) + dz * M4.sin(w.eyeYaw), dx * M4.sin(w.eyeYaw) - dz * M4.cos(w.eyeYaw)), sx = M4.sin(c), sy = M4.cos(c);
                float k = Math.min(ex / Math.max(1e-3f, Math.abs(sx)), (sy > 0f ? top : -foot) / Math.max(1e-3f, Math.abs(sy)));
                x = sx * k;
                y = sy * k;
            }
            float r = u * (0.62f + 0.72f * Math.max(0f, Math.min(1f, 1f - (far - 25f) / 230f))) * (1f + 0.05f * M4.sin(w.time * 7f + i * 2f)) * (g == next ? 1f : 0.55f);
            pHud.use().set("uWhat", 10).set("uValue", i).set("uPx", r).set("uTurn", w.time).set("uRect", x, y, 2f * r / sw, 2f * r / sh);
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
            if (g == next) count(Math.min(999, Math.round(far)), (x * 0.5f + 0.5f) * sw - Math.signum(x) * (Math.abs(x) > ex * 0.98f ? u * 0.35f : 0f), (0.5f - y * 0.5f) * sh + r * 0.95f, u * 0.28f);
        }
    }

    /** The hearts of those who watch, up the right side; at their foot, how many there have been. */
    private void likes(float u) {
        Hearts h = w.hearts;
        float foot = Math.min(sh * (aspect < 1f ? 0.735f : 0.80f), cardTop - u * 1.5f), tall = sh * (aspect < 1f ? 0.42f : 0.52f), x = sw - u * 1.35f, half = u * 0.64f;
        if (h.count > 0) {
            pHeart.use().fours("uHearts", h.out).set("uColumn", x / sw * 2f - 1f, 1f - foot / sh * 2f, u * 0.75f / sw * 2f, tall / sh * 2f).set("uUnit", half / sw * 2f, half / sh * 2f);
            glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, h.count);
        }
        if (h.total() <= 0) return;
        // the sum: a heart, and the figures in threes to the left of it
        float y = foot + u * 0.85f, at = sw - u * 0.75f;
        one[0] = 0f; one[1] = 0f; one[2] = 0.42f; one[3] = 0.96f;
        pHeart.use().fours("uHearts", one).set("uColumn", at / sw * 2f - 1f, 1f - y / sh * 2f, 0f, 0f).set("uUnit", half / sw * 2f, half / sh * 2f);
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, 1);
        if (letters == null) return;
        figures(Long.toString(h.shown()), u * 0.52f, at - u * 0.42f, y, true);
    }

    private static String whole(float v) {
        int n = Math.round(v);
        return n < 0 ? "\u2212" + -n : Integer.toString(n);
    }

    /** Figures and signs in a row, each as wide as the next, ending at x; in threes or as they come. */
    private void figures(String s, float size, float x, float y, boolean threes) {
        pText.use();
        float step = size * 0.60f;
        for (int i = s.length() - 1, n = 0; i >= 0; i--, n++) {
            if (threes && n > 0 && n % 3 == 0) x -= step * 0.45f;
            if (s.charAt(i) == ' ') { x -= step * 0.42f; continue; }
            int[] p = sheet("#" + s.charAt(i), s.substring(i, i + 1), size, Math.round(step * 1.5f), Letters.BOLD, true);
            bind(0, GL_TEXTURE_2D, p[0]);
            for (int k = 0; k < 2; k++) {
                float c = k == 0 ? 0f : 1f;
                pText.set("uInk", 0).set("uInkCol", c, c * 0.97f, c * 0.92f, k == 0 ? 0.55f : 0.95f).set("uRows", 1f).set("uWritten", 99f);
                lay(0, x - step * 0.5f + (k == 0 ? 1.5f : 0f), y + (k == 0 ? 2f : 0f), p[1], p[2]);
            }
            x -= step;
        }
    }

    private final float[] one = new float[4];

    /** The slate, in chalk: what is being done, and under it what may be. */
    private void slate(float u) {
        if (letters == null || w.room.in < 0.4f) return;
        // where it is on the glass: straight ahead, so many meters off
        float px = sh * 0.5f / (tanY * (Room.FRONT - 0.055f)), mx = sw * 0.5f, my = sh * 0.5f;
        slateX0 = mx - Room.SLATE * px;
        slateX1 = mx + Room.SLATE * px;
        float top = my - Room.TOP * px, foot = my - Room.FOOT * px, high = foot - top, a = Math.min(1f, (w.room.in - 0.4f) * 2.5f);
        slateY1 = foot;
        pText.use();
        float left = slateX0 + 0.10f * px, wide = slateX1 - slateX0 - 0.20f * px, size = Math.min(Math.min(u * 0.80f, high / 11.5f), wide / 12.3f);
        boolean job = w.tale.step != Prologue.OVER || w.busy();
        String head = w.room.levels ? "slate.levels" : w.tale.head();
        int[] h = page(head, size * 1.12f, Math.round(wide), Letters.HAND, false);
        chalk(h, left, top + high * 0.055f, 1.0f, 0.88f, 0.60f, a);
        float y = top + high * 0.055f + h[2] + high * 0.012f;
        pText.set("uInkCol", 0.9f, 0.88f, 0.82f, 0.45f * a).set("uRound", 0f);
        lay(2, mx, y, wide * 1.1f, 2.5f);
        slateY0 = y + high * 0.020f;
        if (w.room.about) {
            int[] b = page(w.tale.about(), size * 0.80f, Math.round(wide), Letters.HAND, false);
            chalk(b, left, slateY0 + high * 0.02f, 0.93f, 0.92f, 0.88f, a);
            int[] g = page("slate.back", size * 0.74f, Math.round(wide), Letters.HAND, false);
            chalk(g, left, foot - high * 0.045f - g[2], 0.72f, 0.80f, 0.84f, a);
            rowHigh = foot - slateY0;
            return;
        }
        if (w.room.levels) {
            rowHigh = (foot - high * 0.02f - slateY0) / Room.ALL;
            for (int k = 0; k < Room.ALL; k++) {
                int[] r = page("level." + k, size, Math.round(wide), Letters.HAND, false);
                boolean last = k == Room.LEVEL_BACK;
                chalk(r, left, slateY0 + rowHigh * (k + 0.5f) - r[2] * 0.5f, last ? 0.72f : 0.93f, last ? 0.80f : 0.92f, last ? 0.84f : 0.88f, a);
            }
            return;
        }
        int[] rows = Room.rows(w.tale);
        rowHigh = (foot - high * 0.02f - slateY0) / rows.length;
        for (int k = 0; k < rows.length; k++) {
            int[] r = page(rowWord(rows[k]), size, Math.round(wide), Letters.HAND, false);
            chalk(r, left, slateY0 + rowHigh * (k + 0.5f) - r[2] * 0.5f, 0.93f, 0.92f, 0.88f, a);
        }
    }

    private String rowWord(int r) {
        switch (r) {
            case Room.GO_ON: return "slate.on";
            case Room.ABOUT: return "slate.about";
            case Room.HOUSE: return "slate.house";
            case Room.RINK: return "slate.rink";
            case Room.JOURNAL: return "slate.journal";
            case Room.SKIP: return "slate.skip";
            case Room.LEVELS: return "slate.levels";
            case Room.WEATHER: return "slate.hour." + w.mood;
            case Room.SOUND: return sound ? "slate.sound.1" : "slate.sound.0";
            case Room.PICTURE: return "slate.picture." + quality;
            case Room.PUDDLES: return thrown ? "slate.puddles.1" : "slate.puddles.0";
            default: return "slate.language";
        }
    }

    private void chalk(int[] p, float x, float y, float r, float g, float b, float a) {
        bind(0, GL_TEXTURE_2D, p[0]);
        pText.set("uInk", 0).set("uInkCol", r, g, b, a);
        lay(3, Math.round(x) + p[1] * 0.5f, Math.round(y) + p[2] * 0.5f, p[1], p[2]);
    }

    /** The words are in another language now: written anew. */
    void rewrite() {
        for (int[] p : pages.values()) glDeleteTextures(1, new int[]{p[0]}, 0);
        pages.clear();
    }

    // ---- words ----

    Letters letters;
    private final java.util.HashMap<String, int[]> pages = new java.util.HashMap<String, int[]>();

    /** Some words as a picture, made once: its name, how wide, how high, how many rows. */
    private int[] page(String name, float size, int wide, int hand, boolean middle) {
        return sheet(name, null, size, wide, hand, middle);
    }

    private int[] sheet(String name, String words, float size, int wide, int hand, boolean middle) {
        String key = name + '/' + Math.round(size) + '/' + wide;
        int[] q = pages.get(key);
        if (q != null) return q;
        Letters.Page l = letters.write(words == null ? Lang.say(name) : words, size, wide, hand, middle);
        q = sheet(l);
        pages.put(key, q);
        int from = l.w, to = 0;
        for (int i = 0; i < l.ink.length; i += 3) if (l.ink[i] != 0) { int x = i % l.w; if (x < from) from = x; if (x > to) to = x; }
        broad.put(name + l.w + "/" + l.h, middle ? Math.max(0f, to - from) : to + 1f);
        return q;
    }

    private int[] sheet(Letters.Page p) {
        int t = one(0);
        bind(15, GL_TEXTURE_2D, t);
        ByteBuffer b = ByteBuffer.allocateDirect(p.w * p.h);
        b.put(p.ink).flip();
        glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
        glTexStorage2D(GL_TEXTURE_2D, 1, GL_R8, p.w, p.h);
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, p.w, p.h, GL_RED, GL_UNSIGNED_BYTE, b);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        return new int[]{t, p.w, p.h, p.rows};
    }

    private void lay(int kind, float x, float y, float wide, float high) {
        pText.set("uKind", kind).set("uHalf", wide * 0.5f, high * 0.5f).set("uRect", x / sw * 2f - 1f, 1f - y / sh * 2f, wide / sw, high / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    /** Words with their top at y, in the middle of the screen. */
    private void set(int[] p, float y, float written, float r, float g, float b, float a) {
        bind(0, GL_TEXTURE_2D, p[0]);
        pText.set("uInk", 0).set("uInkCol", r, g, b, a).set("uRows", (float) p[3]).set("uWritten", written);
        // on whole dots, so they are sharp
        lay(0, Math.round(sw * 0.5f - p[1] * 0.5f) + p[1] * 0.5f, Math.round(y) + p[2] * 0.5f, p[1], p[2]);
    }

    // how high the card reaches that is shown; the hearts keep over it
    private float cardTop = 1e9f;
    private float hinted, lineY, lineHigh;

    /** Whether a place on the screen is the line at its foot, while that tells of the heat. */
    boolean line(float x, float y) { return w.heat.over && hinted > 0.5f && Math.abs(y - lineY) < lineHigh * 0.75f && x > sw * 0.03f && x < sw * 0.97f; }

    private String hint;

    private void words(float u) {
        if (letters == null) return;
        Prologue q = w.tale;
        pText.use();
        if (q.step == Prologue.TITLE) {
            return;
        }
        String card = q.card();
        if (card == null && !w.book.open && !w.comic.open && !w.room.open) name(u);
        int wide = Math.round(Math.min(sw * 0.80f, u * 15f));
        cardTop = 1e9f;
        if (q.said != null && !w.book.open && !w.comic.open) aloud(u);
        if (card == null && bellS > 0f) called(u);
        if (w.book.open) { book(u); hint = null; hinted = 0f; return; }
        if (w.comic.open) { over(u); hint = null; hinted = 0f; return; }
        if ("brief".equals(card) || "dark".equals(card)) {
            // two lines under a living picture, with nothing round them
            int[] b = page(card, u * 0.80f, Math.round(sw * 0.88f), Letters.PLAIN, true);
            float y = sh * (aspect < 1f ? 0.80f : 0.76f), in = Math.min(1f, q.t * 3f);
            pText.set("uInkCol", 0.012f, 0.016f, 0.022f, 0.50f * in).set("uRound", 0f);
            lay(1, sw * 0.5f, y + b[2] * 0.5f, sw * 1.1f, b[2] + u * 1.5f);
            set(b, y, q.written * (b[3] + 0.05f), 0.97f, 0.94f, 0.87f, in);
            hint = null;
            hinted = 0f;
            return;
        }
        if (card != null) {
            int[] h = page(card + ".head", u * 0.98f, wide, Letters.BOLD, false), b = page(card, u * 0.70f, wide, Letters.PLAIN, false), g = page("go", u * 0.52f, wide, Letters.PLAIN, false);
            float pad = u * 0.95f, high = pad * 2f + h[2] + u * 0.75f + b[2] + u * 0.7f + g[2], in = Math.min(1f, q.t * 3f);
            float top = aspect < 1f ? sh * 0.90f - high : Math.max(u * 3f, (sh - high) * 0.5f);
            pText.set("uInkCol", 0.030f, 0.036f, 0.044f, 0.80f * in).set("uRound", u * 0.45f);
            lay(1, sw * 0.5f, top + high * 0.5f, wide + pad * 2f, high);
            if (aspect < 1f) cardTop = top;
            // what is told of the old drawings has their seal on it
            if (card.equals("leaf")) { pText.set("uInkCol", 0.86f, 0.42f, 0.28f, 0.72f * in); lay(5, sw * 0.5f + wide * 0.5f - u * 0.6f, top + high - pad - u * 0.55f, u * 2.2f, u * 2.2f); }
            float y = top + pad;
            set(h, y, 99f, 0.98f, 0.86f, 0.60f, in);
            y += h[2] + u * 0.32f;
            pText.set("uInkCol", 0.85f, 0.72f, 0.48f, 0.5f * in).set("uRound", 0f);
            lay(2, sw * 0.5f, y, wide, 2f);
            y += u * 0.43f;
            set(b, y, q.written * (b[3] + 0.05f), 0.93f, 0.92f, 0.89f, in);
            y += b[2] + u * 0.7f;
            if (q.written >= 1f) set(g, y, 99f, 0.72f, 0.74f, 0.75f, 0.65f + 0.35f * M4.sin(w.time * 3f));
            hint = null;
            hinted = 0f;
            return;
        }
        String now = w.heat.over && !q.filmed() ? "hint.heat" : w.rink.on ? w.rink.hint() : q.hint();
        if (now == null || !now.equals(hint)) {
            hinted -= 0.09f * swift;
            if (hinted <= 0f) { hinted = 0f; hint = now; }
        } else hinted = Math.min(1f, hinted + 0.06f * swift);
        if (hint == null || hinted <= 0f) return;
        int[] p = page(hint, u * 0.68f, wide, Letters.PLAIN, true);
        // at the top, under the buttons: the thumb covers the foot of the picture
        float y = u * (placed ? 4.4f : 3.2f) + (p[2] + u * 0.9f) * 0.5f;
        pText.set("uInkCol", 0.030f, 0.036f, 0.044f, 0.62f * hinted).set("uRound", u * 0.6f);
        lineY = y;
        lineHigh = p[2] + u * 0.9f;
        lay(1, sw * 0.5f, y, Math.min(sw * 0.94f, wide + u * 1.4f), p[2] + u * 0.9f);
        set(p, y - p[2] * 0.5f, 99f, 0.96f, 0.94f, 0.90f, hinted);
    }

    /** What somebody says, over whose head it is said: no paper of a comic, for
     * this is no page: the air there, a little thicker, in the colours of what is behind it. */
    private void aloud(float u) {
        float[] m = w.tale.mouth;
        float dx = m[0] - w.eyeX, dy = m[1] - w.eyeY, dz = m[2] - w.eyeZ;
        float ahead = -(dx * behind[0] + dy * behind[1] + dz * behind[2]), a = dx * right[0] + dy * right[1] + dz * right[2], b = dx * up[0] + dy * up[1] + dz * up[2];
        if (ahead < 0.3f || m[3] <= 0f) return;
        float px = (a / ahead / (tanY * aspect) * 0.5f + 0.5f) * sw, py = (0.5f - b / ahead / tanY * 0.5f) * sh;
        int[] p = page(w.tale.said, u * 0.92f, Math.round(Math.min(sw * 0.74f, u * 12f)), Letters.PRINT, true);
        float half = letters(w.tale.said, p) * 0.5f + u * 1.15f, high = p[2] * 0.5f + u * 0.72f, tail = u * 1.5f;
        // to the side where there is room, and wholly in the picture
        float x = Math.max(half + u * 0.4f, Math.min(sw - half - u * 0.4f, px + (px < sw * 0.5f ? 1f : -1f) * half * 0.35f)), y = Math.max(u * 3.4f + high, py - tail - high);
        float wide = half + u * 0.3f + Math.max(0f, Math.abs(px - x) - half), deep = Math.max(high, py - y) + u * 0.3f;
        bind(0, GL_TEXTURE_2D, tScene);
        float[] mm = MOODS[mood];
        pSaid.use().set("uScene", 0).set("uExpose", mm[9]).set("uWarm", mm[16], mm[17], mm[18]).set("uTime", w.time % 600f).set("uMuch", m[3]);
        pSaid.set("uRound", Math.min(high, u * 1.3f)).set("uSoft", u * 0.26f).set("uBox", half, high).set("uTail", px - x, y - py).set("uHalf", wide, deep);
        pSaid.set("uRect", x / sw * 2f - 1f, 1f - y / sh * 2f, wide * 2f / sw, deep * 2f / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        pText.use();
        ink(p, x, y, 1f, 99f, 0.97f, 0.95f, 0.90f, m[3]);
    }

    // ---- a page of a comic ----

    // where the panel is that is alive; those that are over, as they were
    private final int[] panel = new int[4], spot = new int[4], tPast = new int[Comic.MANY];
    private boolean paged;
    private int wasLive = -2;

    private void box(int kind, int[] b, float down) { lay(kind, (b[0] + b[2]) * 0.5f, (b[1] + b[3]) * 0.5f + down, b[2] - b[0], b[3] - b[1]); }

    /** The page itself and what is on it already, under the picture of now. */
    private void under() {
        glBindVertexArray(vNone);
        pText.use().set("uLean", 0f, 1f).set("uInkCol", 1f, 1f, 1f, 1f);
        lay(10, sw * 0.5f, sh * 0.5f, sw, sh);
        for (int k = 0; k < w.comic.live; k++) if (tPast[k] != 0) {
            w.comic.at(k, sw, sh, spot);
            bind(0, GL_TEXTURE_2D, tPast[k]);
            pText.set("uInk", 0);
            box(6, spot, 0f);
        }
    }

    /** The panel as it is on the screen now, for good. */
    private void keep() {
        int k = w.comic.live;
        if (tPast[k] == 0) tPast[k] = one(0);
        bind(15, GL_TEXTURE_2D, tPast[k]);
        glCopyTexImage2D(GL_TEXTURE_2D, 0, GL_RGB, panel[0], sh - panel[3], panel[2] - panel[0], panel[3] - panel[1], 0);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }

    /** What is drawn over the pictures: the lines round them, what is told, what is heard. */
    private void over(float u) {
        Comic c = w.comic;
        float down = c.live < 0 ? (1f - ease(c.in)) * sh : 0f, line = Math.max(2f, u * 0.075f), gone = c.grow > 0f ? Math.max(0f, 1f - c.grow * 3f) : 1f;
        pText.set("uLean", 0f, 1f).set("uInkCol", 1f, 1f, 1f, 1f);
        if (c.live < 0) lay(10, sw * 0.5f, sh * 0.5f + down, sw, sh);
        for (int k = 0; k < Comic.MANY; k++) {
            c.at(k, sw, sh, spot);
            boolean bare = k > c.live;
            if (gone <= 0f) continue;
            // what is still to come is there as an empty frame
            float t = bare ? 0.45f : 1f;
            pText.set("uInkCol", 0.05f, 0.045f, 0.05f, t * gone);
            for (int e = 0; e < 4; e++) {
                boolean flat = e < 2;
                float x = flat ? (spot[0] + spot[2]) * 0.5f : e == 2 ? spot[0] : spot[2], y = flat ? e == 0 ? spot[1] : spot[3] : (spot[1] + spot[3]) * 0.5f;
                pText.set("uRound", 99f);
                lay(8, x, y + down, flat ? spot[2] - spot[0] + line : line, flat ? line : spot[3] - spot[1] + line);
            }
            if (!bare) told(c, k, u, gone);
        }
        pText.set("uLean", 0f, 1f);
    }

    private void told(Comic c, int k, float u, float a) {
        c.at(k, sw, sh, spot);
        float s = k < c.live ? 99f : c.s, wide = spot[2] - spot[0], high = spot[3] - spot[1];
        String line = c.name + "." + (k + 1), sound = line + ".sound";
        if (Lang.say(line).length() > 0 && s > 0.35f && a > 0f) {
            float in = Math.min(1f, (s - 0.35f) / 0.25f) * a, pad = u * 0.36f;
            int[] p = page(line, u * 0.58f, Math.round(Math.min(wide * 0.94f, u * 10.5f) - pad * 2f), Letters.PRINT, false);
            float x = spot[0] - u * 0.14f, y = spot[1] - u * 0.14f, w0 = letters(line, p) + pad * 2f, h0 = p[2] + pad * 1.3f;
            pText.set("uInkCol", 0.99f, 0.95f, 0.78f, in).set("uRound", Math.max(2f, u * 0.055f));
            lay(8, x + w0 * 0.5f, y + h0 * 0.5f, w0, h0);
            ink(p, x + pad + p[1] * 0.5f, y + h0 * 0.5f, 1f, 99f, 0.07f, 0.06f, 0.06f, in);
        }
        float[] f = c.sounds[k];
        if (f == null || s < f[3] || Lang.say(sound).length() == 0 || a <= 0f) return;
        // it springs up larger than it is, and trembles while it is heard
        float now = s - f[3], big = now > 0.5f ? 1f : 1f + 0.55f * (float) Math.exp(-now * 9f) * M4.cos(now * 26f), lean = f[2] + (now < 1.6f ? 0.018f * M4.sin(now * 47f) * (1.6f - now) : 0f);
        int[] p = page(sound, u * f[4], Math.round(u * f[4] * 9f), Letters.BOLD, true);
        float grow = u * 0.30f, x = spot[0] + wide * f[0], y = spot[1] + high * f[1], w1 = letters(sound, p);
        pText.set("uLean", lean, sw / (float) sh);
        if (f[5] > 0f) {
            pText.set("uInkCol", 0.99f, 0.97f, 0.90f, a).set("uRound", u * 0.09f);
            lay(9, x, y, (w1 * 1.60f) * big, p[2] * 2.9f * big);
        }
        bind(0, GL_TEXTURE_2D, p[0]);
        pText.set("uInk", 0).set("uInkCol", f[6], f[7], f[8], a).set("uRound", u * 0.10f).set("uWritten", grow);
        lay(7, x, y, p[1] * big + grow * 2f, p[2] * big + grow * 2f);
        pText.set("uLean", 0f, 1f);
    }

    private final java.util.HashMap<String, Float> broad = new java.util.HashMap<String, Float>();

    /** How broad the words themselves are on their sheet: as far as there is ink. */
    private float letters(String name, int[] p) {
        Float f = broad.get(name + p[1] + "/" + p[2]);
        return f == null ? p[1] : f;
    }

    private float leafX, leafY, leafW, leafH;

    /** What a touch there does to the open book: 1 on, -1 back, 0 shuts it. */
    int leaf(float x, float y) {
        if (Math.abs(x - leafX) > leafW * 0.5f || Math.abs(y - leafY) > leafH * 0.5f) return 0;
        if (x > leafX + leafW * 0.5f - unit() * 2.2f && y < leafY - leafH * 0.5f + unit() * 2.2f) return 0;
        return x < leafX - leafW * 0.16f ? -1 : 1;
    }

    /** The open book, a leaf of it over the picture; one that turns goes over about its left edge. */
    private void book(float u) {
        Book b = w.book;
        float in = b.seen();
        if (in <= 0f) return;
        boolean tall = aspect < 1f;
        leafH = tall ? Math.min(sh * 0.66f, u * 26f) : sh * 0.90f;
        leafW = tall ? Math.min(sw * 0.88f, leafH * 0.72f) : Math.min(sw * 0.7f, leafH * 1.05f);
        leafX = sw * 0.5f;
        leafY = sh * (tall ? 0.50f : 0.52f);
        boolean on = b.page > b.last;
        float k = ease(b.turned), c = M4.cos((on ? k : 1f - k) * 1.5708f);
        if (b.turned >= 1f) leaf(b, b.page, 1f, in, u);
        else {
            leaf(b, on ? b.page : b.last, 1f, in, u);
            if (c > 0.02f) leaf(b, on ? b.last : b.page, c, in, u);
        }
    }

    private void leaf(Book b, int k, float c, float in, float u) {
        float left = leafX - leafW * 0.5f, top = leafY - leafH * 0.5f, pad = u * 1.45f, edge = u * 0.9f;
        int wide = Math.round(leafW - pad * 2f);
        boolean hand = b.hand(k), tall = aspect < 1f;
        pText.set("uInkCol", 1f, 1f, 1f, in).set("uRound", edge).set("uWritten", c);
        lay(4, left + leafW * c * 0.5f, leafY, leafW * c + edge * 2f, leafH + edge * 2f);
        String name = b.text(k);
        float y = top + pad * 1.15f, r = hand ? 0.10f : 0.17f, g = hand ? 0.16f : 0.13f, d = hand ? 0.34f : 0.10f;
        if (name != null) {
            int[] h = page(name + ".head", u * (tall ? 1.12f : 0.95f), wide, hand ? Letters.PEN : Letters.PRINT, !hand), p = page(name, u * (tall ? 0.80f : 0.62f), wide, hand ? Letters.PEN : Letters.PRINT, false);
            float done = b.written(k);
            ink(h, left + (pad + h[1] * 0.5f) * c, y + h[2] * 0.5f, c, 99f, r, g, d, in);
            y += h[2] + u * 0.35f;
            if (!hand) { pText.set("uInkCol", 0.66f, 0.30f, 0.20f, 0.8f * in).set("uRound", 0f); lay(2, left + leafW * 0.5f * c, y, wide * 0.55f * c, 2.5f); }
            y += u * 0.55f;
            ink(p, left + (pad + p[1] * 0.5f) * c, y + p[2] * 0.5f, c, done * (p[3] + 0.05f), r, g, d, in);
            y += p[2];
            if (k == 0) {
                float s = Math.min(u * 6.4f, top + leafH - pad * 1.5f - y - u * 0.3f), at = tall ? (y + top + leafH - pad) * 0.5f : y + s * 0.55f;
                if (s > u * 1.6f) { pText.set("uInkCol", 0.62f, 0.24f, 0.16f, 0.80f * in); lay(5, left + leafW * 0.5f * c, at, s * c, s); }
            }
        }
        // its number; which way it goes on; the way out
        float foot = top + leafH - pad * 0.62f, s = u * 0.62f;
        int box = Math.round(u * 1.4f);
        if (name != null) sign(Integer.toString(k + 1), left + leafW * 0.5f * c, foot, c, s, box, 0.62f * in);
        if (k > 0) sign("\u2039", left + pad * 0.75f * c, foot - u * 0.08f, c, s * 1.9f, box, 0.70f * in);
        if (k + 1 < b.pages()) sign("\u203A", left + (leafW - pad * 0.75f) * c, foot - u * 0.08f, c, s * 1.9f, box, 0.70f * in);
        sign("\u00D7", left + (leafW - pad * 0.72f) * c, top + pad * 0.62f, c, s * 1.7f, box, 0.60f * in);
    }

    private void sign(String s, float x, float y, float c, float size, int box, float a) { ink(sheet("#p" + s, s, size, box, Letters.PRINT, true), x, y, c, 99f, 0.17f, 0.13f, 0.10f, a); }

    private void ink(int[] p, float x, float y, float c, float written, float r, float g, float b, float a) {
        bind(0, GL_TEXTURE_2D, p[0]);
        pText.set("uInk", 0).set("uInkCol", r, g, b, a).set("uRows", (float) p[3]).set("uWritten", written);
        if (c >= 1f) { x = Math.round(x - p[1] * 0.5f) + p[1] * 0.5f; y = Math.round(y - p[2] * 0.5f) + p[2] * 0.5f; }
        lay(0, x, y, p[1] * c, p[2]);
    }

    private void count(int n, float x, float y, float half) {
        pHud.set("uWhat", 3).set("uValue", n).set("uPx", half);
        pHud.set("uRect", x / sw * 2f - 1f, 1f - y / sh * 2f, half * 1.6f * 2f / sw, half * 2f / sh);
        glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    }

    // ---- the lighthouse ----

    private static final float[] ORDER = {0.55f, 0.10f, 0.72f, 0.25f, 0.88f, 0.02f, 0.40f};
    private static final float TITLE_UP = 0.44f, WALL = 0.42f, FACE = (float) Math.PI;
    private final float[] cells = new float[7 * 4];
    private boolean measured;
    /** Where the first letter's middle is, and how large a one of brick in its stead: x, y, radius. */
    private final float[] mark = new float[3];
    /** The lamp's way: 0 at the letters, pi at the eye; how much there is of nothing but light, at the very end; how white the first pictures of the game still are. */
    float turn = -1.7f, white, dawn;
    private long lamped;
    private float owed;
    private boolean faced;

    /** Where in the picture each letter of the name is: the inked columns, one run a letter. */
    private int[] named;

    private void measure(int wide) {
        measured = true;
        Letters.Page p = letters.write(Lang.say("title"), titled(), wide, Letters.BOOK, true);
        int n = 0, from = -1, head = p.h, foot = 0;
        for (int y = 0; y < p.h; y++) for (int x = 0; x < p.w / 2; x++) if ((p.ink[y * p.w + x] & 255) > 40) { head = Math.min(head, y); foot = Math.max(foot, y); break; }
        for (int x = 0; x <= p.w && n < 7; x++) {
            boolean ink = false;
            for (int y = 0; x < p.w && y < p.h && !ink; y++) ink = (p.ink[y * p.w + x] & 255) > 40;
            if (ink && from < 0) from = x;
            if (!ink && from >= 0) { cell(n++, from, x, p.w); from = -1; }
        }
        // letters that touch: the whole in even parts
        boolean apart = n == 7;
        if (!apart) for (int k = 0; k < 7; k++) cell(k, Math.round(p.w * (0.12f + 0.76f * k / 7f)), Math.round(p.w * (0.12f + 0.76f * (k + 1) / 7f)), p.w);
        float half = Math.min(sw, sh) * 0.5f, high = (foot - head) / half;
        mark[2] = apart && foot > head ? high * 0.60f : 0f;
        mark[0] = cells[1] - high * 0.52f;
        mark[1] = (sh * 0.5f - sh * TITLE_UP - p.h * 0.5f + p.h * 0.5f - (head + foot) * 0.5f) / half;
        if (mark[2] > 0f) {
            mark[2] = Math.min(mark[2], (Math.min((head + foot) * 0.5f, p.h - (head + foot) * 0.5f) - 2f) / half);
            cells[0] = Math.min(cells[0], mark[0] - mark[2] - 0.01f);
            brick(p, mark[0] * half + p.w * 0.5f, (head + foot) * 0.5f, mark[2] * half, Math.round(cells[1] * half + p.w * 0.5f) + 3);
        }
        named = sheet(p);
    }

    /** The first letter of the name, laid of seven bricks about a lamp, into the picture of it instead of the one that was written. */
    private static void brick(Letters.Page p, float cx, float cy, float r, int until) {
        for (int y = 0; y < p.h; y++) for (int x = 0; x < Math.min(until, p.w); x++) {
            float dx = (x + 0.5f - cx) / r, dy = (cy - y - 0.5f) / r, l = (float) Math.sqrt(dx * dx + dy * dy), e = 1.4f / r, a = 0f;
            if (l < 0.30f) a = (0.24f - l) / e + 0.5f;
            else if (l < 1.05f) {
                double g = Math.atan2(dy, dx);
                float k = (float) ((g < 0 ? g + 2 * Math.PI : g) - 0.733) / 4.817f * 7f, f = k - (float) Math.floor(k);
                if (k > 0f && k < 7f) a = Math.min(Math.min((1f - l) / e, (l - 0.505f) / e) + 0.5f, (Math.min(f, 1f - f) * 0.688f * l - 0.016f) / e + 0.5f);
            }
            p.ink[y * p.w + x] = (byte) Math.round(255f * Math.max(0f, Math.min(1f, a)));
        }
    }

    private void cell(int k, int from, int to, int w) {
        float half = Math.min(sw, sh) * 0.5f;
        cells[k * 4] = (from - w * 0.5f) / half;
        cells[k * 4 + 1] = (to - w * 0.5f) / half;
        cells[k * 4 + 2] = 0f;
    }

    private float titled() { return Math.min(unit() * 2.0f, sh * 0.12f); }

    /** The lamp goes on so long: what it runs over stays lit, as many letters as things are ready. */
    private void lamp(float dt, float done, float round) {
        float was = turn;
        turn += dt * 2f * FACE / round;
        for (int k = 0; k < 7; k++) {
            float at = (float) Math.atan2((cells[k * 4] + cells[k * 4 + 1]) * 0.5f, WALL), n = (float) Math.floor((turn - at) / (2f * FACE)), before = (float) Math.floor((was - at) / (2f * FACE));
            if (n > before && done >= ORDER[k]) cells[k * 4 + 3] = 1f;
            if (cells[k * 4 + 3] > 0f) cells[k * 4 + 2] += (1f - cells[k * 4 + 2]) * Math.min(1f, dt * 5f);
        }
    }

    /** The night, the lighthouse, the name. */
    void beacon() {
        int[] p = named;
        float half = Math.min(sw, sh) * 0.5f;
        bind(0, GL_TEXTURE_2D, p[0]);
        pBeacon.use().set("uInk", 0).set("uBox", 0f, (sh * 0.5f - sh * TITLE_UP - p[2] * 0.5f) / half, p[1] * 0.5f / half, p[2] * 0.5f / half).set("uView", sw * 0.5f / half, sh * 0.5f / half);
        pBeacon.set("uTurn", turn).set("uTime", (System.nanoTime() / 1000000L % 100000L) / 1000f).set("uWhite", white).fours("uCell", cells).set("uMark", mark[0], mark[1], mark[2]);
        glDrawArrays(GL_TRIANGLES, 0, 3);
    }

    /** Whether it has looked the eye in the face for the last time, and there is nothing but its light. */
    boolean dawned() { return white >= 1f; }

    /** A touch while all is ready: on with it. */
    boolean hurried;

    /** While it is getting ready. The lamp is not left off in the middle: it comes about once more, and out of its light comes the game. */
    void waiting(float done) {
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glViewport(0, 0, sw, sh);
        glDisable(GL_BLEND);
        glClearColor(0f, 0f, 0f, 1f);
        glClear(GL_COLOR_BUFFER_BIT);
        long now = System.nanoTime();
        // a long wait between two pictures does not throw it round: it makes that good little by little
        float gone = lamped == 0 ? 0f : Math.min(0.4f, (now - lamped) / 1e9f), dt = Math.min(0.034f, gone);
        owed = Math.min(0.8f, owed + gone - dt);
        float more = Math.min(owed, dt * 0.35f);
        owed -= more;
        dt += more;
        lamped = now;
        if (pBeacon == null || letters == null) return;
        if (!measured) measure(sw);
        boolean all = done >= 1f;
        if (!faced) {
            float was = turn;
            lamp(dt, done, all ? 1.9f : 2.9f);
            // round once at least, over all the letters
            if (all && (hurried || turn > FACE && (float) Math.floor((turn - FACE) / (2f * FACE)) > (float) Math.floor((was - FACE) / (2f * FACE)))) faced = true;
            // the last time round, whatever is still dark comes up
            if (all) for (int k = 0; k < 7; k++) cells[k * 4 + 3] = 1f;
        } else white = Math.min(1f, white + dt / 0.42f);
        if (vWait == 0) vWait = array();
        glBindVertexArray(vWait);
        beacon();
    }

    /** The same before the film, when the first story is begun again: once round. */
    private void again(float t, float dt) {
        if (!measured) measure(sw);
        if (!titling) { turn = -1.45f; white = 0f; for (int k = 0; k < 7; k++) cells[k * 4 + 2] = cells[k * 4 + 3] = 0f; }
        if (turn < FACE) lamp(dt, 1f, 2.9f);
        turn = Math.min(turn, FACE);
        white = Math.max(0f, Math.min(1f, (t - 2.16f) / 0.42f));
        glBindVertexArray(vNone);
        beacon();
    }

    /** For a still picture: the lamp turned so, so much ready, so white. */
    void lit(float to, float done, float whiter) {
        if (!measured) measure(sw);
        for (int k = 0; k < 7; k++) cells[k * 4 + 2] = done >= ORDER[k] ? 1f : 0f;
        turn = to;
        white = whiter;
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glViewport(0, 0, sw, sh);
        glBindVertexArray(vNone);
        beacon();
    }

    private int vWait;
}
