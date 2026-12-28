package android.opengl;

public class EGLSurface {
    final long at;

    EGLSurface(long at) { this.at = at; }

    @Override
    public boolean equals(Object o) { return o instanceof EGLSurface && ((EGLSurface) o).at == at; }

    @Override
    public int hashCode() { return (int) at; }
}
