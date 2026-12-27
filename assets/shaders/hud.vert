uniform vec4 uRect;                      // its middle and half its size, -1 to 1 over the screen
out vec2 vUv;
void main() {
    vec2 q = vec2(float(gl_VertexID & 1), float(gl_VertexID >> 1)) * 2.0 - 1.0;
    vUv = q;
    gl_Position = vec4(uRect.xy + q * uRect.zw, 0.0, 1.0);
}
