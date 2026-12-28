package android.opengl;

public class EGLConfig {
    final long at;

    EGLConfig(long at) { this.at = at; }

    @Override
    public boolean equals(Object o) { return o instanceof EGLConfig && ((EGLConfig) o).at == at; }

    @Override
    public int hashCode() { return (int) at; }
}
