package android.opengl;

/** The second context, on the desktop: see egl.c. */
public class EGL14 {
    static { System.load(System.getProperty("shim")); }

    public static final EGLDisplay EGL_NO_DISPLAY = new EGLDisplay(0);
    public static final EGLContext EGL_NO_CONTEXT = new EGLContext(0);
    public static final EGLSurface EGL_NO_SURFACE = new EGLSurface(0);
    public static final int EGL_NONE = 0x3038, EGL_CONFIG_ID = 0x3028, EGL_CONTEXT_CLIENT_VERSION = 0x3098, EGL_WIDTH = 0x3057, EGL_HEIGHT = 0x3056;

    static native long d0();
    static native long c0();
    static native int q0(long d, long c, int what);
    static native long f0(long d, int[] a);
    static native long n0(long d, long c, long share, int[] a);
    static native long p0(long d, long c, int[] a);
    static native boolean m0(long d, long s, long c);
    static native void x0(long d, long s, long c);
    static native void r0();
    public static native int eglGetError();

    public static EGLDisplay eglGetCurrentDisplay() { return new EGLDisplay(d0()); }

    public static EGLContext eglGetCurrentContext() { return new EGLContext(c0()); }

    public static boolean eglQueryContext(EGLDisplay d, EGLContext c, int what, int[] o, int at) { o[at] = q0(d.at, c.at, what); return o[at] >= 0; }

    public static boolean eglChooseConfig(EGLDisplay d, int[] a, int ao, EGLConfig[] c, int co, int size, int[] n, int no) {
        long f = f0(d.at, a);
        n[no] = f == 0 ? 0 : 1;
        c[co] = new EGLConfig(f);
        return true;
    }

    public static EGLContext eglCreateContext(EGLDisplay d, EGLConfig c, EGLContext share, int[] a, int at) { return new EGLContext(n0(d.at, c.at, share.at, a)); }

    public static EGLSurface eglCreatePbufferSurface(EGLDisplay d, EGLConfig c, int[] a, int at) { return new EGLSurface(p0(d.at, c.at, a)); }

    public static boolean eglMakeCurrent(EGLDisplay d, EGLSurface draw, EGLSurface read, EGLContext c) { return m0(d.at, draw.at, c.at); }

    public static boolean eglDestroySurface(EGLDisplay d, EGLSurface s) { x0(d.at, s.at, 0); return true; }

    public static boolean eglDestroyContext(EGLDisplay d, EGLContext c) { x0(d.at, 0, c.at); return true; }

    public static boolean eglReleaseThread() { r0(); return true; }
}
