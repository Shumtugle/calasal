package com.shumtugle.calasal;

import static android.opengl.GLES30.*;

import java.util.HashMap;

/** A pair of shaders made ready; its inputs found by name. */
final class Program {
    interface Files { String read(String name); }

    final int id;
    /** The same, but it leaves out what the mirrors must not show: only for them, since a shader that may throw a spot away hides nothing behind it cheaply. */
    Program cut;
    private final HashMap<String, Integer> at = new HashMap<String, Integer>();
    private final String name;

    Program(Files f, String name, String vert, String frag, String vertWith, String fragWith, String defines) {
        this.name = name;
        String head = "#version 300 es\nprecision highp float;\nprecision highp int;\nprecision highp sampler2D;\nprecision highp sampler3D;\nprecision mediump sampler2DArray;\nprecision highp sampler2DShadow;\n" + defines + "\n";
        int v = shader(GL_VERTEX_SHADER, head + with(f, vertWith) + f.read(vert)), p = shader(GL_FRAGMENT_SHADER, head + with(f, fragWith) + f.read(frag));
        id = glCreateProgram();
        glAttachShader(id, v);
        glAttachShader(id, p);
        glLinkProgram(id);
        int[] ok = new int[1];
        glGetProgramiv(id, GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new RuntimeException(name + ": " + glGetProgramInfoLog(id));
        glDeleteShader(v);
        glDeleteShader(p);
        glUseProgram(id);
        glUniform1i(loc("uNoise"), 9);
    }

    private static String with(Files f, String names) {
        StringBuilder b = new StringBuilder();
        for (String s : names.split(" ")) if (s.length() > 0) b.append(f.read(s + ".glsl")).append('\n');
        return b.toString();
    }

    private int shader(int kind, String src) {
        int s = glCreateShader(kind);
        glShaderSource(s, src);
        glCompileShader(s);
        int[] ok = new int[1];
        glGetShaderiv(s, GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new RuntimeException(name + ": " + glGetShaderInfoLog(s));
        return s;
    }

    int loc(String n) {
        Integer i = at.get(n);
        if (i == null) {
            i = glGetUniformLocation(id, n);
            at.put(n, i);
        }
        return i;
    }

    Program use() { glUseProgram(id); return this; }

    Program set(String n, int v) { glUniform1i(loc(n), v); return this; }

    Program set(String n, float v) { glUniform1f(loc(n), v); return this; }

    Program set(String n, float a, float b) { glUniform2f(loc(n), a, b); return this; }

    Program set(String n, float a, float b, float c) { glUniform3f(loc(n), a, b, c); return this; }

    Program set(String n, float a, float b, float c, float d) { glUniform4f(loc(n), a, b, c, d); return this; }

    Program matrix(String n, float[] m) { glUniformMatrix4fv(loc(n), 1, false, m, 0); return this; }

    Program fours(String n, float[] v) { glUniform4fv(loc(n), v.length / 4, v, 0); return this; }
}
