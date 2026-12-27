// Words, and the dark glass they stand on.
in vec2 vUv;
uniform sampler2D uInk;
uniform int uKind;                       // 0 words, 1 a panel, 2 a line
uniform vec4 uInkCol;
uniform float uWritten;                  // how much of it is written: rows, and a part of a row
uniform float uRows;
uniform vec2 uHalf;                      // half its size, in pixels
uniform float uRound;
out vec4 o;
void main() {
    if (uKind == 0) {
        vec2 p = vec2(vUv.x * 0.5 + 0.5, 0.5 - vUv.y * 0.5);
        float a = texture(uInk, p).r, row = floor(p.y * uRows), at = row + p.x;
        a *= 1.0 - smoothstep(uWritten - 0.02, uWritten + 0.02, at);
        o = vec4(uInkCol.rgb, uInkCol.a * a);
        return;
    }
    vec2 q = abs(vUv) * uHalf - uHalf + uRound;
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - uRound;
    float in1 = smoothstep(0.75, -0.75, d);
    if (uKind == 2) { o = vec4(uInkCol.rgb, uInkCol.a * in1 * (1.0 - smoothstep(0.55, 1.0, abs(vUv.x)))); return; }
    float rim = smoothstep(2.2, 0.6, abs(d + 1.4));
    o = vec4(mix(uInkCol.rgb, vec3(0.85, 0.72, 0.48), rim * 0.55), in1 * max(uInkCol.a, rim * 0.5));
}
