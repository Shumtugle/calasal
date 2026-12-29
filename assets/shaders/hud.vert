uniform vec4 uRect;                      // its middle and half its size, -1 to 1 over the screen
uniform vec2 uLean;                      // how far it is turned; the screen's breadth to its height
out vec2 vUv;
void main() {
    vec2 q = vec2(float(gl_VertexID & 1), float(gl_VertexID >> 1)) * 2.0 - 1.0;
    vUv = q;
    vec2 p = q * uRect.zw;
    if (uLean.x != 0.0) {
        float c = cos(uLean.x), s = sin(uLean.x);
        p.x *= uLean.y;
        p = vec2(p.x * c - p.y * s, p.x * s + p.y * c);
        p.x /= uLean.y;
    }
    gl_Position = vec4(uRect.xy + p, 0.0, 1.0);
}
