// Words, and the dark glass they stand on.
in vec2 vUv;
uniform sampler2D uInk;
uniform int uKind;                       // 0 words, 1 a panel, 2 a line, 3 words in chalk, 4 a leaf of paper, 5 an old seal; of a comic: 6 a picture, 7 words with a line round them, 8 a box, 9 a burst, 10 its page, 11 a balloon
uniform vec4 uInkCol;
uniform float uWritten;                  // how much of it is written: rows, and a part of a row
uniform float uRows;
uniform vec2 uHalf;                      // half its size, in pixels
uniform float uRound;
uniform vec2 uBox, uTail;               // of a balloon: half its size; where its tail ends, from its middle
out vec4 o;
float grain(vec2 q) { return fract(sin(dot(floor(q), vec2(12.9898, 78.233))) * 43758.5453); }
float inkAt(vec2 q) {
    vec2 p = q / (uHalf - uWritten);
    return max(abs(p.x), abs(p.y)) > 1.0 ? 0.0 : texture(uInk, vec2(p.x * 0.5 + 0.5, 0.5 - p.y * 0.5)).r;
}
void main() {
    if (uKind == 6) { o = vec4(texture(uInk, vUv * 0.5 + 0.5).rgb, uInkCol.a); return; }
    if (uKind == 7) {
        // uRound: how thick the line; uWritten: how far the box goes out over the words
        vec2 q = vUv * uHalf;
        float a = inkAt(q), b = a;
        for (int i = 0; i < 12; i++) {
            float t = 0.5236 * float(i);
            vec2 e = vec2(cos(t), sin(t)) * uRound;
            b = max(b, max(inkAt(q + e), inkAt(q + e * 0.55)));
        }
        o = vec4(mix(vec3(0.05, 0.045, 0.05), uInkCol.rgb, a), uInkCol.a * b);
        return;
    }
    if (uKind == 8) {
        vec2 q = uHalf - abs(vUv) * uHalf;
        float e = min(q.x, q.y);
        o = vec4(mix(vec3(0.05, 0.045, 0.05), uInkCol.rgb * (0.985 + 0.03 * grain(gl_FragCoord.xy * 0.5)), smoothstep(uRound - 0.6, uRound + 0.6, e)), uInkCol.a);
        return;
    }
    if (uKind == 9) {
        float r = length(vUv), t = atan(vUv.y, vUv.x) * 2.5465, k = abs(fract(t) - 0.5) * 2.0, h = 0.72 + 0.10 * sin(floor(t) * 12.9898 + 1.0);
        float edge = mix(h - 0.10, h + 0.14, k * k), e = uRound / uHalf.y;
        float a = smoothstep(edge + 0.01, edge - 0.01, r);
        o = vec4(mix(uInkCol.rgb, vec3(0.05, 0.045, 0.05), smoothstep(edge - e - 0.01, edge - e + 0.01, r)), uInkCol.a * a);
        return;
    }
    if (uKind == 11) {
        vec2 q = vUv * uHalf, e = abs(q) - uBox + uRound;
        float d = length(max(e, 0.0)) + min(max(e.x, e.y), 0.0) - uRound;
        // the tail: broad where it leaves the balloon, bent a little, to a point
        float top = -uBox.y + uWritten * 2.0, t = clamp((q.y - top) / min(uTail.y - top, -1.0), 0.0, 1.0);
        float from = clamp(uTail.x, -uBox.x + uRound * 1.3, uBox.x - uRound * 1.3), mid = mix(from, uTail.x, t) + uRound * 0.16 * sin(3.1416 * t);
        float side = abs(q.x - mid) - uRound * 0.42 * (1.0 - t);
        if (q.y < top && q.y > uTail.y) d = min(d, side * 0.9);
        o = vec4(mix(uInkCol.rgb * (0.985 + 0.03 * grain(gl_FragCoord.xy * 0.5)), vec3(0.05, 0.045, 0.05), smoothstep(-uWritten - 0.6, -uWritten + 0.6, d)), uInkCol.a * smoothstep(0.75, -0.75, d));
        return;
    }
    if (uKind == 10) {
        o = vec4(vec3(0.965, 0.955, 0.925) * (0.985 + 0.03 * grain(gl_FragCoord.xy * 0.5)), 1.0);
        return;
    }
    if (uKind == 4) {
        // uRound: how far its shadow goes round it; uWritten: how far it lies flat, 0 on edge
        vec2 size = uHalf - uRound, p = vUv * uHalf, q = abs(p) - size;
        float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0), in1 = smoothstep(0.75, -0.75, d), x = p.x + size.x;
        vec3 c = vec3(0.957, 0.918, 0.827);
        c *= 1.0 - 0.34 * exp(-x / (uRound * 0.9)) - 0.05 * exp(d / (uRound * 0.8));
        c *= 0.985 + 0.03 * grain(gl_FragCoord.xy * 0.5) - 0.02 * grain(gl_FragCoord.yx * 0.08);
        c *= mix(0.62, 1.0, uWritten);
        o = vec4(mix(vec3(0.02, 0.015, 0.01), c, in1), uInkCol.a * max(in1, 0.55 * exp(-max(d, 0.0) / (uRound * 0.34)) * smoothstep(uRound, uRound * 0.4, d)));
        return;
    }
    if (uKind == 5) {
        // a gate with three towers, the sun in its arch over two waves; on a shield; the stamp was dry in places
        vec2 p = vUv * 1.04;
        float e = 1.5 / uHalf.x, side = 0.80 * sqrt(clamp((p.y + 1.0) / 0.95, 0.0, 1.0));
        float s = max((abs(p.x) - side) * 0.8, max(p.y - 0.94, -p.y - 1.0)), d = abs(s + 0.05) - 0.03;
        float wave = 0.055 * sin(p.x * 7.0 + 0.6), foot = p.y + 0.24 + wave, r = length(p - vec2(0.0, 0.06));
        float gate = max(abs(p.x) - 0.52, max(p.y - 0.50, -foot));
        for (int i = -1; i <= 1; i++) gate = min(gate, max(abs(p.x - 0.37 * float(i)) - 0.105, max(0.48 - p.y, p.y - 0.64 - (i == 0 ? 0.09 : 0.0))));
        float hole = p.y > 0.06 ? r - 0.29 : abs(p.x) - 0.29;
        gate = max(gate, -hole);
        float ring = p.y > 0.06 ? r - 0.40 : abs(p.x) - 0.40;
        gate = max(gate, 0.014 - abs(ring));
        float g = atan(p.y - 0.06, p.x) * 2.2282;
        if (p.y > 0.06 && ring < 0.0) gate = max(gate, 0.013 - abs(fract(g) - 0.5) * r / 2.2282);
        else gate = max(gate, 0.012 - abs(fract((p.y + 0.5) * 5.6) - 0.5) / 5.6);
        d = min(d, gate);
        d = min(d, max(length(p - vec2(0.0, 0.0)) - 0.20, 0.03 - foot));
        for (int i = 0; i < 2; i++) d = min(d, max(abs(foot + 0.09 + 0.17 * float(i)) - 0.035, abs(p.x) - (i == 0 ? 0.62 : 0.44)));
        float a = smoothstep(e, -e, d);
        a *= 0.62 + 0.38 * smoothstep(0.12, 0.5, 0.55 * grain(gl_FragCoord.xy * 0.4) + 0.45 * grain(gl_FragCoord.yx * 0.11));
        o = vec4(uInkCol.rgb, uInkCol.a * a);
        return;
    }
    if (uKind == 3) {
        // chalk: the hand not quite steady, the slate's grain showing through
        vec2 p = vec2(vUv.x * 0.5 + 0.5, 0.5 - vUv.y * 0.5), q = gl_FragCoord.xy;
        vec2 shake = vec2(sin(q.y * 0.061 + 1.3) + 0.6 * sin(q.x * 0.043), sin(q.x * 0.053) + 0.6 * sin(q.x * 0.117 + 2.0)) * 0.45 / uHalf;
        float a = texture(uInk, p + shake * 0.5).r, g = fract(sin(dot(floor(q * 0.75), vec2(12.9898, 78.233))) * 43758.5453), h = fract(sin(dot(floor(q * 0.24), vec2(39.346, 11.135))) * 24634.6345);
        a *= smoothstep(0.02, 0.55, g * 0.65 + h * 0.35 + a * 0.28);
        float halo = texture(uInk, p + vec2(2.5, 1.5) / uHalf * 0.5).r * 0.10;
        o = vec4(uInkCol.rgb, uInkCol.a * max(a * 0.92, halo));
        return;
    }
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
