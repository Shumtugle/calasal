// Words, and the dark glass they stand on.
in vec2 vUv;
uniform sampler2D uInk;
uniform int uKind;                       // 0 words, 1 a panel, 2 a line, 3 words in chalk, 4 the title with the sea in it
uniform vec4 uInkCol;
uniform float uWritten;                  // how much of it is written: rows, and a part of a row
uniform float uRows;
uniform vec2 uHalf;                      // half its size, in pixels
uniform float uRound;
out vec4 o;
void main() {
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
    if (uKind == 4) {
        // the sea stands in the letters: so high (uWritten), at that time (uRows)
        vec2 p = vec2(vUv.x * 0.5 + 0.5, 0.5 - vUv.y * 0.5);
        float a = texture(uInk, p).r, x = p.x * uHalf.x / uHalf.y, t = uRows, y = 1.0 - p.y;
        float wave = 0.030 * sin(x * 2.6 - t * 2.1) + 0.016 * sin(x * 6.1 + t * 2.9) + 0.008 * sin(x * 13.0 - t * 4.3);
        float at = mix(0.02, 1.12, uWritten) + wave * (1.0 - smoothstep(0.9, 1.0, uWritten)) - y;
        float wet = smoothstep(-0.012, 0.012, at), foam = smoothstep(0.075, 0.0, at) * wet * (1.0 - smoothstep(0.93, 1.0, uWritten));
        float net = pow(0.5 + 0.5 * sin(x * 9.0 + 2.0 * sin(y * 11.0 - t * 1.3) + t * 0.9) * sin(y * 13.0 + 1.6 * sin(x * 7.0 + t)), 3.0);
        vec3 sea = mix(vec3(0.05, 0.30, 0.38), vec3(0.42, 0.86, 0.84), smoothstep(0.45, 0.0, at)) + vec3(0.30, 0.42, 0.36) * net * 0.55;
        sea = mix(sea, vec3(0.97, 0.98, 0.95), foam);
        // full, it is the colour of the town's stone in the sun
        sea = mix(sea, uInkCol.rgb, smoothstep(0.90, 1.0, uWritten));
        o = vec4(mix(uInkCol.rgb, sea, wet), uInkCol.a * a * mix(0.16, 1.0, wet));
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
