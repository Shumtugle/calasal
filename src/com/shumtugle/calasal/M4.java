package com.shumtugle.calasal;

/** Four by four matrices, column after column, as the graphics library takes them. */
final class M4 {
    private M4() { }

    static void mul(float[] o, float[] a, float[] b) {
        float[] r = new float[16];
        for (int c = 0; c < 4; c++)
            for (int i = 0; i < 4; i++)
                r[c * 4 + i] = a[i] * b[c * 4] + a[4 + i] * b[c * 4 + 1] + a[8 + i] * b[c * 4 + 2] + a[12 + i] * b[c * 4 + 3];
        System.arraycopy(r, 0, o, 0, 16);
    }

    static void perspective(float[] o, float tanY, float aspect, float near, float far) {
        java.util.Arrays.fill(o, 0f);
        o[0] = 1f / (tanY * aspect);
        o[5] = 1f / tanY;
        o[10] = -(far + near) / (far - near);
        o[11] = -1f;
        o[14] = -2f * far * near / (far - near);
    }

    static void ortho(float[] o, float l, float r, float b, float t, float n, float f) {
        java.util.Arrays.fill(o, 0f);
        o[0] = 2f / (r - l);
        o[5] = 2f / (t - b);
        o[10] = -2f / (f - n);
        o[12] = -(r + l) / (r - l);
        o[13] = -(t + b) / (t - b);
        o[14] = -(f + n) / (f - n);
        o[15] = 1f;
    }

    /** A view from (ex, ey, ez): its right, up and back ways are the rows. */
    static void view(float[] o, float[] right, float[] up, float[] back, float ex, float ey, float ez) {
        for (int i = 0; i < 3; i++) {
            o[i * 4] = right[i];
            o[i * 4 + 1] = up[i];
            o[i * 4 + 2] = back[i];
            o[i * 4 + 3] = 0f;
        }
        o[12] = -(right[0] * ex + right[1] * ey + right[2] * ez);
        o[13] = -(up[0] * ex + up[1] * ey + up[2] * ez);
        o[14] = -(back[0] * ex + back[1] * ey + back[2] * ez);
        o[15] = 1f;
    }

    /** What stands at (x, y, z), turned by yaw (0 looks along -z), then nose up by pitch, then leaned by roll. */
    static void place(float[] o, float x, float y, float z, float yaw, float pitch, float roll) {
        float cy = cos(yaw), sy = sin(yaw), cp = cos(pitch), sp = sin(pitch), cr = cos(roll), sr = sin(roll);
        // back = the way opposite to the nose
        float bx = -sy * cp, by = -sp, bz = cy * cp;
        float rx0 = cy, rz0 = sy;                       // right, before the lean
        float ux0 = by * rz0, uy0 = bz * rx0 - bx * rz0, uz0 = -by * rx0;
        o[0] = rx0 * cr + ux0 * sr;
        o[1] = uy0 * sr;
        o[2] = rz0 * cr + uz0 * sr;
        o[4] = ux0 * cr - rx0 * sr;
        o[5] = uy0 * cr;
        o[6] = uz0 * cr - rz0 * sr;
        o[8] = bx;
        o[9] = by;
        o[10] = bz;
        o[12] = x;
        o[13] = y;
        o[14] = z;
        o[3] = o[7] = o[11] = 0f;
        o[15] = 1f;
    }

    static void point(float[] o, float[] m, float x, float y, float z) {
        for (int i = 0; i < 3; i++) o[i] = m[i] * x + m[4 + i] * y + m[8 + i] * z + m[12 + i];
    }

    static boolean invert(float[] o, float[] m) {
        float[][] a = new float[4][8];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) a[r][c] = m[c * 4 + r];
            a[r][4 + r] = 1f;
        }
        for (int c = 0; c < 4; c++) {
            int p = c;
            for (int r = c + 1; r < 4; r++) if (Math.abs(a[r][c]) > Math.abs(a[p][c])) p = r;
            float[] t = a[c];
            a[c] = a[p];
            a[p] = t;
            float d = a[c][c];
            if (d == 0f) return false;
            for (int k = 0; k < 8; k++) a[c][k] /= d;
            for (int r = 0; r < 4; r++) {
                if (r == c) continue;
                float f = a[r][c];
                for (int k = 0; k < 8; k++) a[r][k] -= f * a[c][k];
            }
        }
        for (int r = 0; r < 4; r++) for (int c = 0; c < 4; c++) o[c * 4 + r] = a[r][4 + c];
        return true;
    }

    static float sin(float a) { return (float) Math.sin(a); }
    static float cos(float a) { return (float) Math.cos(a); }
}
