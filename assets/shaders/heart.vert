// Hearts on their way up, many in one go: each its place and size on the screen, how much shows.
uniform vec4 uHearts[64];                // across and up, in the column's own measure; how large; its red, and after the point how much it covers
uniform vec4 uColumn;                    // the column's middle and its foot, half its width, its height; the screen's own measure
uniform vec2 uUnit;                      // a heart's half size
out vec2 vUv;
flat out vec2 vHow;
void main() {
    vec4 h = uHearts[gl_InstanceID];
    vec2 q = vec2(float(gl_VertexID & 1), float(gl_VertexID >> 1)) * 2.0 - 1.0;
    vUv = q;
    vHow = vec2(fract(h.w), floor(h.w));
    gl_Position = vec4(uColumn.x + h.x * uColumn.z + q.x * uUnit.x * h.z, uColumn.y + h.y * uColumn.w + q.y * uUnit.y * h.z, 0.0, 1.0);
}
