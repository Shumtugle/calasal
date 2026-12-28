package android.opengl;

public class EGLDisplay {
    final long at;

    EGLDisplay(long at) { this.at = at; }

    @Override
    public boolean equals(Object o) { return o instanceof EGLDisplay && ((EGLDisplay) o).at == at; }

    @Override
    public int hashCode() { return (int) at; }
}
