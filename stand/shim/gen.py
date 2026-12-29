#!/usr/bin/env python3
"""Writes a desktop stand-in for the platform's GLES30 class: the few calls the renderer makes,
passed on to a desktop GLES library, so the very same renderer draws on a computer."""
import re,sys,os
J={'i':'int','f':'float','b':'boolean','S':'String','A':'int[]','F':'float[]','B':'java.nio.Buffer','v':'void','o':'int'}
C={'i':'jint','f':'jfloat','b':'jboolean','S':'jstring','A':'jintArray','F':'jfloatArray','B':'jobject','v':'void','o':'jint'}
PROTO="""typedef void*P;typedef int EGLint;typedef unsigned GLuint,GLenum,EGLenum;typedef P EGLDisplay,EGLConfig,EGLSurface,EGLContext;
P eglGetProcAddress(const char*);int eglInitialize(P,int*,int*);int eglGetError(void);int eglChooseConfig(P,const int*,P*,int,int*);
P eglCreatePbufferSurface(P,P,const int*);P eglCreateContext(P,P,P,const int*);int eglMakeCurrent(P,P,P,P);int eglBindAPI(unsigned);
#define EGL_NONE 0x3038
#define EGL_SURFACE_TYPE 0x3033
#define EGL_PBUFFER_BIT 1
#define EGL_RENDERABLE_TYPE 0x3040
#define EGL_RED_SIZE 0x3024
#define EGL_GREEN_SIZE 0x3023
#define EGL_BLUE_SIZE 0x3022
#define EGL_ALPHA_SIZE 0x3021
#define EGL_WIDTH 0x3057
#define EGL_HEIGHT 0x3056
void glShaderSource(int,int,const char**,int*);void glGetShaderInfoLog(int,int,int*,char*);void glGetProgramInfoLog(int,int,int*,char*);
void glGetShaderiv(int,int,int*);void glGetProgramiv(int,int,int*);void glGetIntegerv(int,int*);void glDrawBuffers(int,const GLenum*);
void glInvalidateFramebuffer(int,int,const GLenum*);void glUniformMatrix4fv(int,int,unsigned char,const float*);void glUniform4fv(int,int,const float*);void glUniform3fv(int,int,const float*);void glUniform2fv(int,int,const float*);"""
PT={'i':'int','f':'float','b':'unsigned char','S':'const char*','B':'const void*','o':'const void*','v':'void'}
fn='''glActiveTexture v i
glAttachShader v ii
glBindAttribLocation v iiS
glBindBuffer v ii
glBindFramebuffer v ii
glBindRenderbuffer v ii
glBindTexture v ii
glBindVertexArray v i
glBlendFunc v ii
glBlendFuncSeparate v iiii
glBlitFramebuffer v iiiiiiiiii
glBufferData v iiBi
glBufferSubData v iiiB
glCheckFramebufferStatus i i
glClear v i
glClearColor v ffff
glColorMask v bbbb
glCompileShader v i
glCopyTexImage2D v iiiiiiii
glCreateProgram i -
glCreateShader i i
glCullFace v i
glDepthFunc v i
glDepthMask v b
glDisable v i
glDrawArrays v iii
glDrawArraysInstanced v iiii
glDrawElements v iiio
glDrawElementsInstanced v iiioi
glEnable v i
glEnableVertexAttribArray v i
glFinish v -
glFramebufferRenderbuffer v iiii
glFramebufferTexture2D v iiiii
glFramebufferTextureLayer v iiiii
glFrontFace v i
glGenerateMipmap v i
glGetError i -
glGetString S i
glGetUniformLocation i iS
glLinkProgram v i
glPolygonOffset v ff
glReadPixels v iiiiiiB
glRenderbufferStorageMultisample v iiiii
glScissor v iiii
glTexParameterf v iif
glTexParameteri v iii
glTexStorage2D v iiiii
glTexStorage3D v iiiiii
glTexSubImage2D v iiiiiiiiB
glTexSubImage3D v iiiiiiiiiiB
glUniform1f v if
glUniform1i v ii
glUniform2f v iff
glUniform3f v ifff
glUniform4f v iffff
glUseProgram v i
glVertexAttribDivisor v ii
glVertexAttribPointer v iiibio
glViewport v iiii
glDeleteProgram v i
glPixelStorei v ii
glReadBuffer v i
glTexImage2D v iiiiiiiiB
glDeleteShader v i'''.split('\n')
gens='Textures Buffers VertexArrays Framebuffers Renderbuffers'.split()
java=['package android.opengl;','/** Written by gen.py. */','public class GLES30 {','    static { System.load(System.getProperty("shim")); }','    public static native void open(int w, int h);']
c=['#include <jni.h>','#include <stdio.h>','#include <stdlib.h>',PROTO,'#define N(x) JNICALL Java_android_opengl_GLES30_##x']
c.append('''
JNIEXPORT void N(open)(JNIEnv*e,jclass k,jint w,jint h){
 EGLDisplay (*gpd)(EGLenum,void*,const EGLint*)=(void*)eglGetProcAddress("eglGetPlatformDisplayEXT");
 EGLDisplay d=gpd(0x31DD,NULL,NULL);
 if(!eglInitialize(d,NULL,NULL)){printf("egl init %x\\n",eglGetError());exit(2);}
 EGLint ca[]={EGL_SURFACE_TYPE,EGL_PBUFFER_BIT,EGL_RENDERABLE_TYPE,0x40,EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,EGL_ALPHA_SIZE,8,EGL_NONE};
 EGLConfig cf;EGLint n;eglBindAPI(0x30A0);eglChooseConfig(d,ca,&cf,1,&n);
 EGLint pa[]={EGL_WIDTH,w,EGL_HEIGHT,h,EGL_NONE};EGLSurface s=eglCreatePbufferSurface(d,cf,pa);
 EGLint xa[]={0x3098,3,EGL_NONE};EGLContext x=eglCreateContext(d,cf,NULL,xa);
 if(!eglMakeCurrent(d,s,s,x)){printf("egl current %x\\n",eglGetError());exit(2);}
}''')
for l in fn:
    n,r,a=l.split(); a='' if a=='-' else a
    java.append('    public static native %s %s(%s);'%(J[r],n,', '.join('%s a%d'%(J[t],i) for i,t in enumerate(a))))
    c.insert(5,'%s %s(%s);'%(PT[r],n,','.join(PT[t] for t in a) or 'void'))
    pre=post='';args=[]
    for i,t in enumerate(a):
        if t=='S': pre+='const char*s%d=(*e)->GetStringUTFChars(e,a%d,0);'%(i,i);post+='(*e)->ReleaseStringUTFChars(e,a%d,s%d);'%(i,i);args.append('s%d'%i)
        elif t=='B': args.append('a%d?(*e)->GetDirectBufferAddress(e,a%d):0'%(i,i))
        elif t=='o': args.append('(void*)(long)a%d'%i)
        else: args.append('a%d'%i)
    call='%s(%s)'%(n,','.join(args))
    if r=='v': body=pre+call+';'+post
    elif r=='S': body='return (*e)->NewStringUTF(e,(const char*)%s);'%call
    else: body=pre+'jint r=%s;'%call+post+'return r;'
    c.append('JNIEXPORT %s N(%s)(JNIEnv*e,jclass k%s){%s}'%(C[r],n,''.join(',%s a%d'%(C[t],i) for i,t in enumerate(a)),body))
def arr(n,sig,call,T='int'):
    java.append('    public static native void %s(%s);'%(n,', '.join('%s a%d'%(J[t],i) for i,t in enumerate(sig))))
    k=[i for i,t in enumerate(sig) if t in 'AF'][0]; ty='Int' if sig[k]=='A' else 'Float'
    c.append('JNIEXPORT void N(%s)(JNIEnv*e,jclass k%s){j%s*p=(*e)->Get%sArrayElements(e,a%d,0);%s;(*e)->Release%sArrayElements(e,a%d,p,0);}'%(n,''.join(',%s a%d'%(C[t],i) for i,t in enumerate(sig)),ty.lower(),ty,k,call,ty,k))
for g in gens:
    c.insert(5,'void glGen%s(int,GLuint*);void glDelete%s(int,const GLuint*);'%(g,g))
    arr('glGen'+g,'iAi','glGen%s(a0,(GLuint*)p+a2)'%g); arr('glDelete'+g,'iAi','glDelete%s(a0,(GLuint*)p+a2)'%g)
arr('glGetShaderiv','iiAi','glGetShaderiv(a0,a1,p+a3)');arr('glGetProgramiv','iiAi','glGetProgramiv(a0,a1,p+a3)');arr('glGetIntegerv','iAi','glGetIntegerv(a0,p+a2)')
arr('glDrawBuffers','iAi','glDrawBuffers(a0,(GLenum*)p+a2)');arr('glInvalidateFramebuffer','iiAi','glInvalidateFramebuffer(a0,a1,(GLenum*)p+a3)')
arr('glUniformMatrix4fv','iibFi','glUniformMatrix4fv(a0,a1,a2,p+a4)');arr('glUniform4fv','iiFi','glUniform4fv(a0,a1,p+a3)');arr('glUniform3fv','iiFi','glUniform3fv(a0,a1,p+a3)');arr('glUniform2fv','iiFi','glUniform2fv(a0,a1,p+a3)')
java+=['    public static native void glShaderSource(int s, String src);','    public static native String glGetShaderInfoLog(int s);','    public static native String glGetProgramInfoLog(int s);']
c.append('JNIEXPORT void N(glShaderSource)(JNIEnv*e,jclass k,jint s,jstring t){const char*p=(*e)->GetStringUTFChars(e,t,0);glShaderSource(s,1,&p,0);(*e)->ReleaseStringUTFChars(e,t,p);}')
for w in('Shader','Program'): c.append('JNIEXPORT jstring N(glGet%sInfoLog)(JNIEnv*e,jclass k,jint s){static char b[16000];b[0]=0;glGet%sInfoLog(s,15999,0,b);return (*e)->NewStringUTF(e,b);}'%(w,w))
# constants, from the platform jar itself
import subprocess
jar=os.environ['ANDROID_JAR']; seen=set()
for cl in('GLES20','GLES30'):
    out=subprocess.run(['javap','-constants','-cp',jar,'android.opengl.'+cl],capture_output=True,text=True).stdout
    for m in re.finditer(r'public static final int (GL_\w+) = (-?\d+);',out):
        if m[1] not in seen: seen.add(m[1]); java.append('    public static final int %s = %s;'%(m[1],m[2]))
java.append('}')
o=sys.argv[1]; os.makedirs(o+'/android/opengl',exist_ok=True)
open(o+'/android/opengl/GLES30.java','w').write('\n'.join(java)); open(o+'/shim.c','w').write('\n'.join(c))
