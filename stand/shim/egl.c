/* The phone's way to a second context, on the desktop: only what is asked for here. */
#include <jni.h>
#include <stdlib.h>
typedef void *P;
P eglGetCurrentDisplay(void); P eglGetCurrentContext(void); int eglQueryContext(P, P, int, int *); int eglChooseConfig(P, const int *, P *, int, int *);
P eglCreateContext(P, P, P, const int *); P eglCreatePbufferSurface(P, P, const int *); int eglMakeCurrent(P, P, P, P); int eglDestroyContext(P, P); int eglDestroySurface(P, P); int eglReleaseThread(void); int eglGetError(void); int eglBindAPI(unsigned);
#define N(n) Java_android_opengl_EGL14_##n
#define A(v, a) jint *v = (*e)->GetIntArrayElements(e, a, 0)
JNIEXPORT jlong N(d0)(JNIEnv *e, jclass k) { return (jlong) eglGetCurrentDisplay(); }
JNIEXPORT jlong N(c0)(JNIEnv *e, jclass k) { return (jlong) eglGetCurrentContext(); }
JNIEXPORT jint N(q0)(JNIEnv *e, jclass k, jlong d, jlong c, jint w) { int v = -1; return eglQueryContext((P) d, (P) c, w, &v) ? v : -1; }
JNIEXPORT jlong N(f0)(JNIEnv *e, jclass k, jlong d, jintArray a) { A(v, a); P c = 0; int n = 0; eglChooseConfig((P) d, v, &c, 1, &n); (*e)->ReleaseIntArrayElements(e, a, v, 0); return n ? (jlong) c : 0; }
JNIEXPORT jlong N(n0)(JNIEnv *e, jclass k, jlong d, jlong c, jlong s, jintArray a) { A(v, a); eglBindAPI(0x30A0); P r = eglCreateContext((P) d, (P) c, (P) s, v); (*e)->ReleaseIntArrayElements(e, a, v, 0); return (jlong) r; }
JNIEXPORT jlong N(p0)(JNIEnv *e, jclass k, jlong d, jlong c, jintArray a) { A(v, a); P r = eglCreatePbufferSurface((P) d, (P) c, v); (*e)->ReleaseIntArrayElements(e, a, v, 0); return (jlong) r; }
JNIEXPORT jboolean N(m0)(JNIEnv *e, jclass k, jlong d, jlong s, jlong c) { eglBindAPI(0x30A0); return eglMakeCurrent((P) d, (P) s, (P) s, (P) c) != 0; }
JNIEXPORT void N(x0)(JNIEnv *e, jclass k, jlong d, jlong s, jlong c) { if (s) eglDestroySurface((P) d, (P) s); if (c) eglDestroyContext((P) d, (P) c); }
JNIEXPORT void N(r0)(JNIEnv *e, jclass k) { eglReleaseThread(); }
JNIEXPORT jint N(eglGetError)(JNIEnv *e, jclass k) { return eglGetError(); }
