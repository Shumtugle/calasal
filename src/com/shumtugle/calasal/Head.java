package com.shumtugle.calasal;

/**
 * A head, as a sculptor builds one: the skull, the cheekbones, the jaw and the chin put on it, a nose,
 * lips, sockets with the lids round a ball, and the years over all that; nobody in particular. The
 * middle between the ears is at the origin, it looks along -z. Its skin has no colour yet, only where
 * the blood is near (red), where it is dark (green), where the lips are (blue): whose skin it is, is said
 * when it is drawn; and so with the hair, which carries the way it lies instead.
 */
final class Head extends Clay {
    /** What makes one face unlike another; 1, or 0, is the middle. */
    static final class Face1 {
        float wide = 1f, jaw = 1f, chin = 0f, nose = 1f, nosewide = 1f, bridge = 0f, lips = 1f, mouth = 1f, eye = 1f, slant = 0f, cheek = 1f, brow = 0f, age = 0.2f, smile = 0.3f, man = 0f, lid = 0f, down = 0f, full = 0f;
        /** The brows: how thick; a beard: none 0, a shadow of one 0.5, one 1. */
        float brows = 1f, beard = 0f;

        Face1 bones(float wide, float jaw, float chin, float cheek, float full) { this.wide = wide; this.jaw = jaw; this.chin = chin; this.cheek = cheek; this.full = full; return this; }
        Face1 nose(float nose, float nosewide, float bridge) { this.nose = nose; this.nosewide = nosewide; this.bridge = bridge; return this; }
        Face1 mouth(float lips, float mouth, float smile) { this.lips = lips; this.mouth = mouth; this.smile = smile; return this; }
        Face1 eyes(float eye, float slant, float lid, float down) { this.eye = eye; this.slant = slant; this.lid = lid; this.down = down; return this; }
        Face1 man(float brow, float beard) { man = 1f; this.brow = brow; this.beard = beard; brows = 1.5f; return this; }
        Face1 old(float age) { this.age = age; return this; }

        /** The same face, its eyes shut so far and smiling so much more. */
        Face1 as(float shut, float glad) {
            Face1 o = new Face1().bones(wide, jaw, chin, cheek, full).nose(nose, nosewide, bridge).mouth(lips, mouth * (1f + 0.05f * glad), smile + 0.9f * glad).eyes(eye, slant, lid + (1.28f * eye - lid) * shut + 0.06f * glad, down).old(age);
            o.man = man;
            o.brow = brow;
            o.brows = brows;
            o.beard = beard;
            return o;
        }
    }

    static final int KNOT = 0, BOB = 1, LONG = 2, CROP = 3, THIN = 4, CURLS = 5, UPDO = 6, BARE = 7;
    static final float EYE_A = 0.0312f, EYE_Y = 0.0140f, EYE_F = 0.0782f, BALL = 0.0121f;
    private static final float EA = 31.2f, EY = 14.0f, EF = 78.2f;
    final Face1 f;

    /** What grows on it: it darkens the skin at its edge. */
    Hair hair;
    /** Seen from close by; from farther off the dark about the eyes would run together. */
    float near = 1f;

    Head(Face1 f) { this.f = f; }

    // ---- the flesh: in millimeters, a aside from the middle, y up, w forward ----

    private float lips(float a, float y, float w, boolean upper) {
        float c = 23.5f * f.mouth, s = 2.2f * f.smile, l = f.lips;
        if (upper) return Math.min(limb(a, y, w, 0f, -46.9f, 97.6f, 3.4f * l, 5.5f, -46.2f, 97.2f, 3.9f * l), limb(a, y, w, 5.5f, -46.2f, 97.2f, 3.9f * l, c, -50.2f + s, 84.5f, 1.4f));
        return Math.min(limb(a, y, w, 0f, -54.9f, 95.4f, 4.9f * l, 8.5f, -54.5f, 94.2f, 4.5f * l), limb(a, y, w, 8.5f, -54.5f, 94.2f, 4.5f * l, c, -50.8f + s, 84.0f, 1.4f));
    }

    /** Where the lips meet. */
    private float line(float a) { float q = a / (23.5f * f.mouth); return -50.7f + 2.0f * f.smile * q * q - 0.6f * bell(a, 4f); }

    // how high over the middle of the eye the upper lid's edge is, how far under it the lower one's
    private float upper(float h) { return (4.3f * f.eye - 7.2f * f.lid) * (float) Math.pow(Math.max(0f, 1f - h * h), 0.72f) * (1f - 0.16f * h); }
    private float lower(float h) { return -5.0f * (0.5f + 0.5f * f.eye) * (float) Math.pow(Math.max(0f, 1f - h * h), 0.85f) * (1f + 0.15f * h); }

    private float mm(float x, float y, float w) {
        float a = Math.abs(x) / f.wide, man = f.man, k = f.age;
        // the skull, the forehead
        float d = ball(a, y, w, 0f, 46f, -14f, 72.5f, 77f, 95f);
        d = melt(d, ball(a, y, w, 0f, 45f, 26f, 57f, 54f, 60f - 3f * man), 24f);
        if (d > 90f) return d;
        // the face under it
        d = melt(d, ball(a, y, w, 0f, -2f, 33f, 60f + 3f * f.full, 70f, 55f), 20f);
        d = melt(d, ball(a, y, w, 38f, -6f, 58f, 19f, 13f, 19.5f * f.cheek), 18f);
        // the jaw from its corner to the chin
        float j = f.jaw, cy = -79f - 6f * f.chin - 2f * man;
        d = melt(d, limb(a, y, w, 42f * j, -42f - 4f * man, 14f, 13f, 9f * j, cy, 71f, 13f), 24f);
        d = melt(d, ball(a, y, w, 30f, -40f, 56f, 18f + 5f * f.full, 22f, 22f + 3f * f.full), 18f);
        d = melt(d, ball(a, y, w, 0f, cy + 2f, 79f + 2f * man, 16f + 4f * man, 11.5f, 14f), 18f);
        // round the mouth
        d = melt(d, ball(a, y, w, 0f, -47f, 66f, 31f, 26f, 31f), 16f);
        // the throat
        d = melt(d, limb(a, y, w, 0f, -62f, -12f, 43f + 8f * man, 0f, -230f, -62f, 32f + 12f * man), 16f);
        if (d > 30f) return d;
        // the brow's edge, the sockets, the ball in each with its lids
        d = melt(d, limb(a, y, w, 12f, 27f, 85.5f + f.brow * 2f, 7f, 46f, 27f, 69f + f.brow, 7.5f), 12f);
        d = carve(d, ball(a, y, w, EA - 3f, EY + 1f, 97f, 15f, 9.5f, 12f), 13f);
        float n = f.nose, b = f.bridge, tip = -19f - 4f * (n - 1f) * 3f;
        d = melt(d, limb(a, y, w, 0f, 14f, 76f, 6.5f, 0f, tip - 3f, 88f + 4f * (n - 1f), 12.5f * (0.5f + 0.5f * f.nosewide)), 7f);
        // the nose: its bridge, its tip, its wings, what parts the nostrils
        d = melt(d, limb(a, y, w, 0f, 17f, 81.5f + 3f * b, 5.5f, 0f, tip + 3f, 102.5f + 5f * (n - 1f), 6.5f), 9f);
        d = melt(d, ball(a, y, w, 0f, tip, 104f + 6f * (n - 1f), 8.4f * (0.5f + 0.5f * f.nosewide), 7.4f, 8.2f), 5f);
        d = melt(d, ball(a, y, w, 11.2f * f.nosewide, tip - 5.5f, 94.5f, 5.6f, 6.4f, 9.5f), 4.5f);
        d = melt(d, limb(a, y, w, 0f, tip - 5f, 105f, 3.4f, 0f, tip - 11.5f, 95f, 4f), 4f);
        d = carve(d, limb(a, y, w, 5.6f * f.nosewide, tip - 13f, 102.5f, 2.3f, 7.4f * f.nosewide, tip - 11f, 95.5f, 2.6f), 2.2f);
        // the eye: a ball under a lid, a slit in that
        float ex = a - EA, ey = y - EY, ew = w - EF, r = (float) Math.sqrt(ex * ex + ey * ey + ew * ew);
        if (r < 34f) {
            d = melt(d, r - 13.5f, 5.5f);
            float h = ex / 14.2f, up = ey - f.slant * ex * 0.14f - 0.4f, q = Math.max(up - upper(h), lower(h) - up);
            if (h < -1f || h > 1f) q = Math.max(q, (Math.abs(h) - 1f) * 14.2f);
            // the fold over it
            d += 1.5f * (1f - 0.4f * f.full) * bell(up - 9.6f + 0.022f * ex * ex + 2.2f * f.lid, 1.0f) * step(17f, 11f, Math.abs(ex)) * step(0f, 6f, ew);
            d = carve(d, Math.max(Math.max(q, 10.9f - r), 3f - ew), 0.9f);
        }
        // the lips, the line between them, the corners
        if (y < -25f && y > -75f && w > 60f) {
            d = melt(d, lips(a, y, w, true), 3.2f);
            d = melt(d, lips(a, y, w, false), 3.6f);
            float c = 23.5f * f.mouth, in = step(c + 2.5f, c - 2f, a);
            d += 2.2f * in * bell(y - line(a), 0.9f) * step(70f, 84f, w);
            d += 1.6f * bell(a - c - 1.5f, 3f) * bell(y - line(a), 4f);
            d += 1.0f * bell(a, 3.2f) * bell(y + 36.5f, 5.5f) - 0.5f * bell(a - 5.8f, 2.2f) * bell(y + 38f, 6f);
            d += 1.9f * bell(a, 15f) * bell(y + 64.5f, 4.2f);
        }
        if (w > 40f && y < 0f) {
            // from the wings of the nose past the mouth
            float t = Math.max(0f, Math.min(1f, (-22f - y) / 36f)), at = 17.5f * f.nosewide + 15.5f * t;
            d += (0.35f + 2.0f * k + 0.7f * f.smile) * bell(a - at, 2.4f + 1.2f * t) * step(-14f, -24f, y) * step(-62f, -50f, y);
            d -= (0.4f + 1.4f * k) * bell(a - at - 7f, 6f) * bell(y + 36f, 12f);
            // under the jaw's line with the years
            d -= 2.6f * k * k * bell(a - 32f, 9f) * bell(y + 74f, 9f);
            d += 1.4f * k * bell(a - 27f - 0.1f * (-60f - y), 2.5f) * bell(y + 66f, 9f);
        }
        if (k > 0.3f && w > 50f) {
            float q = (k - 0.3f) / 0.7f;
            // bags, crow's feet, lines across the forehead
            d += 1.3f * q * bell(a - EA, 11f) * bell(y - EY + 12.5f + 0.02f * (a - EA) * (a - EA), 1.3f);
            d -= 1.3f * q * bell(a - EA, 9f) * bell(y - EY + 9.2f, 2.0f);
            for (int i = 0; i < 3; i++) d += 0.45f * q * bell(y - 42f - 8.5f * i - 2f * M4.sin(a * 0.07f + i), 0.9f) * step(44f, 26f, a);
            d += 0.9f * q * bell(a - 6f, 1.2f) * bell(y - 26f, 6f);
        }
        if (f.man > 0f) d -= 2.6f * bell(a, 7f) * bell(y + 108f, 8f) * step(-20f, 20f, w);
        return d;
    }

    @Override
    float at(float x, float y, float z) { return mm(x * 1000f, y * 1000f, -z * 1000f) * 0.001f; }

    @Override
    void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o) {
        float a = Math.abs(x) * 1000f / f.wide, w = -z * 1000f, blood = 0f, dark = 0f, lip = 0f;
        y *= 1000f;
        if (w > 30f) {
            float tip = -19f - 12f * (f.nose - 1f);
            blood = 0.50f * bell(a - 40f, 13f) * bell(y + 14f, 13f) + 0.42f * bell(a, 12f) * bell(y - tip + 3f, 8f) + 0.22f * bell(a, 14f) * bell(y + 82f, 9f) + 0.35f * bell(a - EA, 15f) * bell(y - EY - 7f, 5f) + 0.25f * bell(a - EA, 15f) * bell(y - EY + 8f, 4f);
            dark = 0.22f * bell(a - EA + 2f, 13f) * bell(y - EY + 9f, 4f) * (0.5f + f.age) + 0.18f * bell(a - EA + 12f, 5f) * bell(y - EY - 2f, 7f) + 0.26f * bell(a - EA, 14f) * bell(y - EY - 7.5f, 3.2f);
            dark *= 0.35f + 0.65f * near;
            // the nostrils, the slit of the mouth
            dark += 0.85f * bell(a - 6.3f * f.nosewide, 2.6f) * bell(y - tip + 12.2f, 1.9f) * step(88f, 94f, w);
            float l = Math.min(lips(a, y, w, true), lips(a, y, w, false)), in = step(24.5f * f.mouth, 21f * f.mouth, a);
            lip = step(1.0f, 0.1f, l) * in * step(60f, 75f, w);
            dark += 0.75f * bell(y - line(a), 0.8f) * step(25f * f.mouth, 22f * f.mouth, a) * step(70f, 82f, w);
            // the edge of the lids
            float ex = a - EA, ey = y - EY - 0.4f - f.slant * ex * 0.14f, h = ex / 14.2f;
            if (h > -1.05f && h < 1.05f) {
                dark += near * (0.42f + 0.30f * (1f - f.man)) * bell(ey - upper(h) - 0.7f, 0.8f) * step(1.05f, 0.9f, Math.abs(h));
                blood += 0.5f * bell(ey - lower(h) + 0.5f, 0.8f);
            }
            // under the brow's hairs
            dark += 0.34f * f.brows * bell(y - brow(a), 2.2f) * step(9f, 15f, a) * step(51f, 43f, a);
        }
        if (f.beard > 0f) {
            float b = step(-30f, -44f, y + 0.25f * Math.max(0f, 60f - w)) * step(-4f, 14f, w) * step(-112f, -92f, y) + 0.9f * bell(a, 24f) * bell(y + 38f, 5f) * step(70f, 80f, w);
            dark += Math.min(1f, b) * (0.30f + 0.5f * Math.max(0f, f.beard - 0.5f)) * (1f - lip);
        }
        if (hair != null && hair.style != BARE && hair.style != BOB && hair.style != LONG && y > -60f) dark = Math.max(dark, 0.62f * step(-6f, 3f, hair.grows(a, y, w) + 5f * (Noise.value(a * 0.4f, y * 0.2f, 1f) - 0.5f)));
        m.of(0, 0, 0.45f, Mesh.SKIN);
        tint(m, blood, dark, lip);
    }

    private static void tint(Mesh m, float r, float g, float b) { m.tint((int) (255f * Math.min(1f, r)) << 16 | (int) (255f * Math.min(1f, g)) << 8 | (int) (255f * Math.min(1f, b))); }

    /** How high the brow is, that far aside. */
    private float brow(float a) { return 28.2f + 0.8f * (1f - f.man) + 3.2f * (1f - f.man) * M4.sin(Math.max(0f, a - 12f) * 0.062f) - 0.0042f * (a - 30f) * (a - 30f) * step(30f, 48f, a) - 1.6f * f.man; }

    // ---- as triangles ----

    private static final float SEE_Y = -4f, SEE_W = 22f;

    /** The skin of it, seen out of its middle: close where the face is, wide behind. */
    void skin(Mesh m, int n) {
        int base = m.verts, k = n;
        float[] o = new float[3];
        for (int j = 0; j <= k; j++) {
            float v = 2f * j / k - 1f, up = -0.12f + (0.60f * v + 0.40f * v * v * v) * (v > 0f ? 1.69f : 1.16f);
            for (int i = 0; i < n; i++) {
                float u = 2f * i / n - 1f, turn = 3.14159f * (0.36f * u + 0.64f * u * u * u), c = M4.cos(up), dx = M4.sin(turn) * c, dy = M4.sin(up), dw = M4.cos(turn) * c + 0.38f * Math.min(0f, dy), r = 20f, l = (float) Math.sqrt(dx * dx + dy * dy + dw * dw);
                // downward along the throat, which leans back
                dx /= l; dy /= l; dw /= l;
                for (int s = 0; s < 42; s++) {
                    float d = mm(dx * r, SEE_Y + dy * r, SEE_W + dw * r);
                    if (d > -0.04f || r > 175f) break;
                    r += Math.max(0.05f, -d * 0.82f);
                }
                corner(m, dx * r * 0.001f, (SEE_Y + dy * r) * 0.001f, -(SEE_W + dw * r) * 0.001f, n > 100 ? 0.0006f : n > 50 ? 0.0011f : 0.0022f);
            }
        }
        for (int j = 0; j < k; j++) for (int i = 0; i < n; i++) {
            int a = base + j * n + i, b = base + j * n + (i + 1) % n, c = b + n, d = a + n;
            m.tri(a, c, b);
            m.tri(a, d, c);
        }
    }

    /** The eyes: of each only its front; how far aside and up of its middle a spot is, as the program that draws it wants it. */
    void eyes(Mesh m, int n) {
        for (int s = -1; s <= 1; s += 2) {
            int base = m.verts;
            m.of(0, 0xFFFFFF, 0.05f, Mesh.EYE);
            for (int j = 0; j <= n; j++) for (int i = 0; i <= 2 * n; i++) {
                float t = 1.35f * j / n, g = 3.14159f * i / n, q = M4.sin(t), x = q * M4.cos(g), y = q * M4.sin(g), w = M4.cos(t);
                // it bulges where the iris is
                // (and gives way under a shut lid)
                float r = BALL + 0.0006f * step(0.50f, 0.2f, t) - 0.0017f * step(0.7f, 1.1f, f.lid);
                // both look a little down if so asked
                m.corner((s * EYE_A + r * x) * f.wide, EYE_Y + r * y, -(EYE_F + r * w), x, y, -w, x, y + 0.42f * f.down);
            }
            for (int j = 0; j < n; j++) for (int i = 0; i < 2 * n; i++) {
                int a = base + j * (2 * n + 1) + i;
                m.tri(a, a + 1, a + 2 * n + 2);
                m.tri(a, a + 2 * n + 2, a + 2 * n + 1);
            }
        }
    }

    /** A hair: a thin leaf, broad at its foot, turned to the front. */
    private static void hair(Mesh m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float wide, float nx, float ny, float nz, float deep) {
        m.of(0, 0, 0.5f, Mesh.HAIR);
        float dx = x2 - x0, dy = y2 - y0, dz = z2 - z0, sx = dy * nz - dz * ny, sy = dz * nx - dx * nz, sz = dx * ny - dy * nx, l = wide / (float) Math.sqrt(sx * sx + sy * sy + sz * sz + 1e-12f);
        sx *= l; sy *= l; sz *= l;
        float[] o = new float[2];
        way(m, dx, dy, dz, deep, o);
        int a = m.corner(x0 - sx, y0 - sy, z0 - sz, nx, ny, nz, o[0], o[1]);
        m.corner(x0 + sx, y0 + sy, z0 + sz, nx, ny, nz, o[0], o[1]);
        m.corner(x1 - sx * 0.7f, y1 - sy * 0.7f, z1 - sz * 0.7f, nx, ny, nz, o[0], o[1]);
        m.corner(x1 + sx * 0.7f, y1 + sy * 0.7f, z1 + sz * 0.7f, nx, ny, nz, o[0], o[1]);
        m.corner(x2, y2, z2, nx, ny, nz, o[0], o[1]);
        for (int s = 0; s < 2; s++) {
            int b = s == 0 ? a + 1 : a + 2, c = s == 0 ? a + 2 : a + 1;
            m.tri(a, b, c);
            b = s == 0 ? a + 3 : a + 2;
            c = s == 0 ? a + 2 : a + 3;
            m.tri(a + 1, b, c);
            b = s == 0 ? a + 3 : a + 4;
            c = s == 0 ? a + 4 : a + 3;
            m.tri(a + 2, b, c);
        }
    }

    /** A way the hair lies: two of its numbers in o, in place of where on its stuff a spot is; the third with how deep in the locks it is, in its tint. */
    private static void way(Mesh m, float x, float y, float z, float deep, float[] o) {
        float l = (float) Math.sqrt(x * x + y * y + z * z + 1e-12f);
        o[0] = x / l;
        o[1] = y / l;
        tint(m, deep, 0.5f + 0.5f * z / l, 0f);
    }

    /** The lashes and the brows, hair by hair. */
    void lashes(Mesh m, boolean close) {
        int n = close ? 34 : 12, b = close ? 90 : 22;
        for (int s = -1; s <= 1; s += 2) {
            float k = s * 0.001f * f.wide;
            if (f.man < 0.5f || close) for (int e = 0; e < 2; e++) for (int i = 0; i < n; i++) {
                if (e == 1 && (f.man > 0.5f || i % 2 == 1)) continue;
                float h = -0.90f + 1.84f * i / (n - 1f), ex = h * 14.2f, ey = (e == 0 ? upper(h) + 0.3f : lower(h) - 0.3f) + 0.4f + f.slant * ex * 0.14f, ew = (float) Math.sqrt(Math.max(1f, 13.2f * 13.2f - ex * ex * 0.8f - ey * ey)), long1 = (e == 0 ? 6.0f + 2.5f * h : 3.0f) * (1f - 0.5f * f.man), fan = 0.45f * h + 0.1f;
                float up = e == 0 ? 0.35f - 0.9f * f.lid : -0.35f;
                hair(m, (EA + ex) * k, (EY + ey) * 0.001f, -(EF + ew) * 0.001f, (EA + ex + fan * long1 * 0.5f) * k, (EY + ey + up * long1 * 0.25f) * 0.001f, -(EF + ew + long1 * 0.6f) * 0.001f, (EA + ex + fan * long1) * k, (EY + ey + (up + (e == 0 ? 0.55f : -0.2f)) * long1 * 0.8f) * 0.001f, -(EF + ew + long1 * 0.9f) * 0.001f, close ? 0.00022f : 0.0006f, 0f, e == 0 ? 0.3f : -0.3f, -1f, 0.10f);
            }
            for (int i = 0; i < b; i++) {
                float u = (i + 0.5f) / b, row = (Noise.hash(i, s, 3) - 0.5f) * 2f, a = 12.5f + 34f * u, thick = 2.6f * f.brows * (1f - 0.72f * u), y = brow(a) + row * thick, l = 7f + 2f * Noise.hash(i, 5, s);
                // out along it, those at its head more up
                float gx = l * (0.45f + 0.5f * u), gy = l * (0.52f - 0.85f * u) - row * 1.2f;
                float w0 = front(a, y), w1 = front(a + gx, y + gy);
                hair(m, a * k, y * 0.001f, -(w0 + 0.25f) * 0.001f, (a + gx * 0.5f) * k, (y + gy * 0.55f) * 0.001f, -(0.5f * (w0 + w1) + 1.0f) * 0.001f, (a + gx) * k, (y + gy) * 0.001f, -(w1 + 0.5f) * 0.001f, close ? 0.00038f : 0.0011f, s * 0.35f, 0.15f, -1f, 0.35f);
            }
        }
    }

    /** How far forward the skin is, before that place. */
    private float front(float a, float y) {
        float w = 125f;
        for (int i = 0; i < 24; i++) { float d = mm(a * f.wide, y, w); if (d < 0.05f) break; w -= d * 0.9f; }
        return w;
    }

    // ---- an ear ----

    private static final float[][] RIM = {{-3f, -1f, 3f}, {-2f, 12f, 6f}, {-8f, 23f, 9f}, {-18f, 27f, 11f}, {-27f, 20f, 13f}, {-28.5f, 5f, 13f}, {-23f, -10f, 9f}, {-15f, -19f, 4f}, {-6f, -21f, 0f}};

    private final Clay ear = new Clay() {
        @Override
        float at(float x, float y, float z) {
            // w forward, y up, a out of the head
            float a = Math.abs(x) * 1000f - 70f * f.wide, w = -z * 1000f;
            y *= 1000f;
            float d = 99f;
            for (int i = 0; i + 1 < RIM.length; i++) d = Math.min(d, limb(a, y, w, RIM[i][2], RIM[i][1], RIM[i][0], i == RIM.length - 2 ? 3.4f : 2.4f, RIM[i + 1][2], RIM[i + 1][1], RIM[i + 1][0], i == RIM.length - 2 ? 4.6f : i == RIM.length - 3 ? 3.4f : 2.4f));
            d = melt(d, ball(a, y, w, 4f, 1f, -14f, 3.5f, 22f, 12f), 4f);
            d = melt(d, limb(a, y, w, 8f, 14f, -17f, 2.2f, 6.5f, -8f, -18f, 2.4f), 3.5f);
            d = melt(d, limb(a, y, w, -6f, -2f, -12f, 10f, 1f, 1f, -14f, 9f), 5f);
            d = carve(d, ball(a, y, w, 10f, -2f, -10f, 7f, 8f, 6f), 3f);
            d = melt(d, ball(a, y, w, 3.5f, -2f, -2.5f, 3.5f, 5f, 3f), 2f);
            return d * 0.001f;
        }

        @Override
        void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o) {
            // (how rough it says it is, is how one knows that light comes through it)
            m.of(0, 0, 0.30f, Mesh.SKIN);
            float a = Math.abs(x) * 1000f - 70f * f.wide;
            tint(m, 0.45f, 0.55f * step(6f, 0f, a), 0f);
        }
    };

    void ears(Mesh m, float cell) {
        float x = 0.062f * f.wide;
        ear.net(m, x, -0.036f, -0.008f, x + 0.030f, 0.032f, 0.036f, cell);
        ear.net(m, -x - 0.030f, -0.036f, -0.008f, -x, 0.032f, 0.036f, cell);
    }

    // ---- the hair ----

    /** One head of hair: how it is worn. */
    final class Hair extends Clay {
        final int style;
        private final boolean fine;

        Hair(int style, boolean fine) { this.style = style; this.fine = fine; }

        /** How far inside the edge of where hair grows a place is, mm: the forehead, the temples, round the ear, the nape. */
        private float grows(float a, float y, float w) {
            float back = style == THIN ? 26f : 0f, man = f.man;
            // the line over the forehead comes down at the temples and before the ear
            float line = 70f + back + (4f + 6f * man) * bell(a - 34f, 12f) - 1.5f * bell(a, 9f) - 62f * step(46f, 66f, a) * step(60f, 30f, w) - 20f * step(40f, 64f, a);
            float front = y - line;
            float ear = y - (w > -14f ? 26f - 20f * step(4f, 16f, w) : 26f - 1.9f * (-14f - w)) + 4f;
            float nape = y + 52f - 0.12f * a;
            if (w < 24f) front = Math.max(front, Math.min(24f - w, 22f));
            return Math.min(front, Math.max(Math.min(ear, 30f), -30f) < 0f ? Math.max(ear, nape > 0f ? Math.min(nape, (-16f - w)) : nape) : nape);
        }

        private float skull(float a, float y, float w) { return melt(ball(a, y, w, 0f, 46f, -14f, 72.5f, 77f, 95f), ball(a, y, w, 0f, 45f, 26f, 57f, 54f, 60f - 3f * f.man), 24f); }

        /** Along which way the hair lies there. */
        private void lies(float x, float y, float w, float[] t) {
            float a = Math.abs(x), s = x < 0f ? -1f : 1f;
            if (style == KNOT || style == UPDO) {
                float ky = style == KNOT ? 6f : 92f, kw = style == KNOT ? -112f : -66f;
                float q = (float) Math.sqrt(x * x + (y - ky) * (y - ky) + (w - kw) * (w - kw));
                if (q < 36f) { t[0] = -(y - ky); t[1] = x; t[2] = 0.35f * (w - kw); return; }
                t[0] = -x; t[1] = ky - y + 20f * step(20f, 80f, w); t[2] = kw - w;
            } else if (style == BOB || style == LONG) {
                // from the parting down
                float over = step(92f, 60f, y);
                t[0] = s * (1f - over) * 1.2f; t[1] = -0.25f - over; t[2] = -0.30f * (1f - over) + (style == BOB ? 0.22f * over * step(0f, -60f, y) : 0f);
            } else if (style == CURLS) {
                t[0] = M4.sin(y * 0.3f + w * 0.2f); t[1] = M4.cos(x * 0.3f); t[2] = M4.sin(x * 0.25f + y * 0.1f);
            } else {
                // combed aside and back over the top, down at the sides
                float top = step(80f, 108f, y);
                t[0] = 0.9f * top + 0.1f * s; t[1] = -0.9f * (1f - top); t[2] = -0.7f;
            }
        }

        /** Locks: now thick, now thin across the way it lies. */
        private float locks(float x, float y, float w) {
            float s;
            if (style == KNOT || style == UPDO) {
                float ky = style == KNOT ? 6f : 92f, kw = style == KNOT ? -112f : -66f, q = (float) Math.sqrt(x * x + (y - ky) * (y - ky) + (w - kw) * (w - kw));
                if (q < 36f) { float g = (float) Math.atan2(y - ky, x); return M4.sin(3f * g + q * 0.32f) * 2.6f + M4.sin(9f * g + q * 0.7f) * 0.5f; }
                // about the axis from the forehead to the knot
                s = (float) Math.atan2(x, y - ky + 30f) * 62f;
                return 0.55f * M4.sin(s * 0.42f + 2f * M4.sin(w * 0.02f)) + 0.5f * M4.sin(s * 1.05f + 1.3f + 0.01f * w) + 1.1f * (Noise.value(s * 0.07f, w * 0.008f, 3f) - 0.5f);
            }
            if (style == CURLS) return 9f * (Noise.fbm(x * 0.055f, y * 0.055f, w * 0.055f, 2) - 0.3f) + 3f * (Noise.value(x * 0.16f, y * 0.16f, w * 0.16f) - 0.5f);
            if (style == BOB || style == LONG) {
                s = (float) Math.atan2(x, -w + 1f) * 80f + 0.10f * y * (style == LONG ? M4.sin(y * 0.03f) : 0f);
                return 1.2f * M4.sin(s * 0.30f + 0.01f * y) + 0.8f * M4.sin(s * 0.83f + 1f) + 2.4f * (Noise.value(s * 0.06f, y * 0.01f, 7f) - 0.5f);
            }
            s = x * 0.6f + w * 0.9f;
            return 0.8f * M4.sin(s * 0.55f + y * 0.05f) + 1.8f * (Noise.value(s * 0.12f, y * 0.03f, 5f) - 0.5f);
        }

        private float mass(float x, float y, float w) {
            float a = Math.abs(x) / f.wide, d = skull(a, y, w), in, thick;
            if (d > 120f) return d - 60f;
            x /= f.wide;
            float lock = d < 60f ? locks(x, y, w) : 0f;
            if (style == BOB || style == LONG) {
                // a parting a little aside, over the head and down past the ears
                float part = bell(x - 14f, 3f) * step(90f, 104f, y);
                float cap = melt(d - 15f, ball(a, y, w, 0f, 30f, -18f, 87f, 84f, 92f), 14f), low = style == BOB ? -62f : -170f;
                float side = ball(a, 0f, w, 0f, 0f, -20f, 86f - 0.05f * Math.max(0f, 20f - y), 900f, 84f);
                cap = melt(cap, Math.max(side, Math.max(y - 30f, low - y)), 14f);
                cap += 2.2f * part * step(62f, 40f, w) - lock * 0.9f;
                // open before the face, the locks there come forward to the jaw
                float open = Math.max(w - (style == BOB ? 30f + 0.38f * Math.max(0f, 40f - y) : 26f), -(a - (58f + 0.05f * Math.max(0f, 40f - y))));
                float face = Math.min(w - 8f, Math.min(64f + 10f * step(0f, 40f, a) - y, 62f + 8f * step(10f, -60f, y) - a));
                cap = carve(cap, -face, 9f);
                // hollow under it, where the neck is
                return carve(cap, Math.max(d - 2f, -999f) < 0f ? 1f : ball(a, y, w, 0f, -70f, -6f, 66f, 84f, 62f), 6f);
            }
            in = grows(a, y, w);
            float man = f.man;
            if (style == KNOT || style == UPDO) thick = 7.5f + 3.5f * step(60f, 110f, y); else if (style == CURLS) thick = 17f + 8f * step(50f, 110f, y); else if (style == THIN) thick = 4.5f; else if (style == BARE) thick = 2.2f;
            else thick = 5f + 11f * step(70f, 118f, y) + 5f * step(60f, 84f, y) * step(20f, 70f, w);
            in += 3.5f * (Noise.value(x * 0.22f, y * 0.10f, w * 0.10f) - 0.5f);
            thick *= 0.07f + 0.93f * (float) Math.sqrt(step(-1f, style == CURLS ? 18f : style == CROP || style == THIN ? 16f : 34f, in));
            float h = d - thick - lock * step(2f, 16f, in) + (in < 0f ? 1.5f - in * 0.5f : 0f);
            if (style == KNOT) {
                h = melt(h, ball(x, y, w, 0f, 6f, -112f, 37f, 31f, 25f) - lock, 5f);
            } else if (style == UPDO) h = melt(h, ball(x, y, w, 0f, 104f, -74f, 44f, 36f, 40f) - lock * 1.3f, 8f);
            return h;
        }

        @Override
        float at(float x, float y, float z) { return mass(x * 1000f, y * 1000f, -z * 1000f) * 0.001f; }

        private final float[] t = new float[3];

        @Override
        void paint(Mesh m, float x, float y, float z, float nx, float ny, float nz, float[] o) {
            x *= 1000f; y *= 1000f; z *= -1000f;
            lies(x, y, z, t);
            // along the surface
            float tz = -t[2], dot = t[0] * nx + t[1] * ny + tz * nz;
                        float deep = Math.max(0f, Math.min(1f, 0.78f + 0.13f * locks(x / f.wide, y, z)));
            m.of(0, 0, 0.5f, Mesh.HAIR);
            way(m, t[0] - dot * nx, t[1] - dot * ny, tz - dot * nz, deep, o);
        }

        void lay(Mesh m, float cell) {
            float low = style == LONG ? -0.20f : style == BOB ? -0.075f : -0.070f;
            net(m, -0.125f, low, -0.100f, 0.125f, 0.165f, 0.155f, cell);
        }
    }

    /** The skin and the hair over it, whichever is farther out. */
    private float over(Hair h, float x, float y, float z) { return Math.min(at(x, y, z), h.at(x, y, z)); }

    private final float[] out = new float[3];

    private void outward(Hair h, float x, float y, float z) {
        float e = 0.0015f, a = over(h, x + e, y, z) - over(h, x - e, y, z), b = over(h, x, y + e, z) - over(h, x, y - e, z), c = over(h, x, y, z + e) - over(h, x, y, z - e), l = (float) Math.sqrt(a * a + b * b + c * c) + 1e-9f;
        out[0] = a / l;
        out[1] = b / l;
        out[2] = c / l;
    }

    /**
     * Strands laid over the hair, each along the way it grows and no two of one tone; half of them where it
     * begins, their roots in the skin. They need nothing that is seen through: a strand is a narrow leaf.
     */
    void strands(Mesh m, Hair h, int many, int parts, float wide) {
        float[] o = new float[2];
        boolean hangs = h.style == BOB || h.style == LONG;
        for (int i = 0, tries = 0; i < many && tries < many * 14; tries++) {
            float u = Noise.hash(tries, 1, 9), v = Noise.hash(tries, 2, 9), turn = (u - 0.5f) * 6.2832f, up = (hangs ? -0.75f : -0.60f) + 2.1f * v;
            if (up > 1.45f) continue;
            boolean edge = !hangs && i % 4 == 0;
            float dx = M4.sin(turn) * M4.cos(up), dy = M4.sin(up), dz = -M4.cos(turn) * M4.cos(up), r = 0.21f, x = 0f, y = 0f, z = 0f, d = 1f;
            for (int s = 0; s < 40 && r > 0.05f; s++) { x = dx * r; y = 0.03f + dy * r; z = dz * r + 0.01f; d = over(h, x, y, z); if (d < 0.0005f) break; r -= d * 0.8f; }
            if (d > 0.001f) continue;
            float in = h.grows(Math.abs(x) * 1000f / f.wide, y * 1000f, -z * 1000f);
            if (edge ? in < -3.5f || in > 5f : h.at(x, y, z) > 0.0015f) continue;
            i++;
            float step = (edge ? 0.030f : 0.046f) * (0.7f + 0.6f * Noise.hash(tries, 3, 9)) / parts, lift = 0.0005f + 0.0022f * Noise.hash(tries, 4, 9) * (edge ? 0.5f : 1f), tone = edge ? 0.35f + 0.5f * Noise.hash(tries, 5, 9) : 0.30f + 1.0f * Noise.hash(tries, 5, 9) * Noise.hash(tries, 8, 9) + 0.25f * Noise.hash(tries, 5, 9), broad = wide * (0.6f + 0.8f * Noise.hash(tries, 6, 9)), stray = 0.5f * (Noise.hash(tries, 7, 9) - 0.5f);
            int base = m.verts;
            for (int k = 0; k <= parts; k++) {
                outward(h, x, y, z);
                float nx = out[0], ny = out[1], nz = out[2];
                h.lies(x * 1000f, y * 1000f, -z * 1000f, h.t);
                float tx = h.t[0], ty = h.t[1], tz = -h.t[2], dot = tx * nx + ty * ny + tz * nz;
                tx -= dot * nx; ty -= dot * ny; tz -= dot * nz;
                float l = (float) Math.sqrt(tx * tx + ty * ty + tz * tz) + 1e-9f;
                tx /= l; ty /= l; tz /= l;
                // each goes a little its own way
                float sx = ty * nz - tz * ny, sy = tz * nx - tx * nz, sz = tx * ny - ty * nx;
                tx += sx * stray * 0.5f; ty += sy * stray * 0.5f; tz += sz * stray * 0.5f;
                float q = k / (float) parts, w = broad * (k == 0 ? 0.35f : 1f - 0.85f * q * q), off = lift * 4f * q * (1f - q) + 0.0003f;
                m.of(0, 0, 0.5f, Mesh.HAIR);
                for (int e = -1; e <= 1; e += 2) {
                    way(m, tx, ty, tz, tone, o);
                    m.corner(x + nx * off + sx * w * e, y + ny * off + sy * w * e, z + nz * off + sz * w * e, nx + sx * 0.45f * e, ny + sy * 0.45f * e, nz + sz * 0.45f * e, o[0], o[1]);
                }
                if (hangs && z < -0.045f && Math.abs(x) < 0.052f && h.at(x + tx * step, y + ty * step, z + tz * step) > 0.002f) continue;
                x += tx * step; y += ty * step; z += tz * step;
                float far = over(h, x, y, z);
                // off the end of a lock it hangs free
                if (far < 0.006f) { outward(h, x, y, z); x -= out[0] * far; y -= out[1] * far; z -= out[2] * far; }
            }
            for (int k = 0; k < parts; k++) { int a = base + 2 * k; m.tri(a, a + 1, a + 3); m.tri(a, a + 3, a + 2); }
        }
    }

    /** Loose hairs about the temples, the nape and over the crown: what makes hair of a shape. */
    void loose(Mesh m, Hair h, int many) {
        for (int i = 0; i < many; i++) {
            float u = Noise.hash(i, 1, 5), v = Noise.hash(i, 2, 5), a = (u - 0.5f) * 5.6f, up = -0.25f + 1.75f * v;
            float dx = M4.sin(a) * M4.cos(up), dy = M4.sin(up), dz = -M4.cos(a) * M4.cos(up), r = 0.16f;
            for (int s = 0; s < 30; s++) { float d = h.at(dx * r, 0.03f + dy * r, dz * r + 0.01f); if (d < 0.0004f) break; r -= d * 0.8f; if (r < 0.05f) break; }
            if (r < 0.06f) continue;
            float x = dx * r, y = 0.03f + dy * r, z = dz * r + 0.01f;
            h.lies(x * 1000f, y * 1000f, -z * 1000f, h.t);
            float tx = h.t[0], ty = h.t[1], tz = -h.t[2], l = (0.022f + 0.03f * Noise.hash(i, 3, 5)) / (float) Math.sqrt(tx * tx + ty * ty + tz * tz + 1e-9f), off = 0.0015f + 0.006f * Noise.hash(i, 4, 5);
            hair(m, x - dx * 0.001f, y - dy * 0.001f, z - dz * 0.001f, x + tx * l * 0.5f + dx * off, y + ty * l * 0.5f + dy * off, z + tz * l * 0.5f + dz * off, x + tx * l + dx * off * 0.5f, y + ty * l + dy * off * 0.5f, z + tz * l + dz * off * 0.5f, 0.0003f, dx, dy, dz, 0.85f);
        }
    }
}
