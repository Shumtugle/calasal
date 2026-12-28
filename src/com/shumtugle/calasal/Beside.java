package com.shumtugle.calasal;

import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;

/**
 * A second hand on the graphics side: a context of its own that shares what is made with the one
 * that draws. While it works, the picture goes on. Where there is no such thing to be had, nothing
 * is lost: the work is done the slow way.
 */
final class Beside implements Render.Aside {
    /** Told before anything is risked. */
    private final Runnable risk;
    private Thread hand;

    Beside(Runnable risk) { this.risk = risk; }

    @Override
    public boolean start(final Runnable work) {
        final EGLDisplay d = EGL14.eglGetCurrentDisplay();
        EGLContext with = EGL14.eglGetCurrentContext();
        if (d == EGL14.EGL_NO_DISPLAY || with == EGL14.EGL_NO_CONTEXT) return false;
        int[] id = new int[1], n = new int[1];
        EGLConfig[] c = new EGLConfig[1];
        if (!EGL14.eglQueryContext(d, with, EGL14.EGL_CONFIG_ID, id, 0)) return false;
        if (!EGL14.eglChooseConfig(d, new int[]{EGL14.EGL_CONFIG_ID, id[0], EGL14.EGL_NONE}, 0, c, 0, 1, n, 0) || n[0] < 1) return false;
        final EGLContext own = EGL14.eglCreateContext(d, c[0], with, new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE}, 0);
        if (own == null || own == EGL14.EGL_NO_CONTEXT) { EGL14.eglGetError(); return false; }
        EGLSurface s = EGL14.eglCreatePbufferSurface(d, c[0], new int[]{EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE}, 0);
        if (s == null || s == EGL14.EGL_NO_SURFACE) { EGL14.eglGetError(); s = EGL14.EGL_NO_SURFACE; }
        final EGLSurface on = s;
        final boolean[] can = new boolean[2];
        risk.run();
        hand = new Thread("beside") {
            @Override
            public void run() {
                boolean ok = EGL14.eglMakeCurrent(d, on, on, own);
                synchronized (can) { can[0] = ok; can[1] = true; can.notifyAll(); }
                if (ok) work.run();
                EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                if (on != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(d, on);
                EGL14.eglDestroyContext(d, own);
                EGL14.eglReleaseThread();
            }
        };
        hand.start();
        synchronized (can) {
            while (!can[1]) try { can.wait(); } catch (InterruptedException e) { return false; }
            return can[0];
        }
    }

    @Override
    public void stop() {
        Thread t = hand;
        hand = null;
        if (t != null) try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
