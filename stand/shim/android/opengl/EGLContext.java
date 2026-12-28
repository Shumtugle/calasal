package android.opengl;

public class EGLContext {
    final long at;

    EGLContext(long at) { this.at = at; }

    @Override
    public boolean equals(Object o) { return o instanceof EGLContext && ((EGLContext) o).at == at; }

    @Override
    public int hashCode() { return (int) at; }
}
