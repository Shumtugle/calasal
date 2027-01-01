// A cloud of speech out in the weather: no paper and no ink line, its edge soft, dark enough for
// pale words by any light, and always of the place's own colour.
in vec2 vUv;
in vec3 vAir;
uniform vec2 uHalf, uBox, uTail;         // half the whole, half the cloud; where its tail ends, from its middle; in pixels, up is up
uniform float uRound, uSoft, uMuch;      // its corners, how far its edge goes over into air, how much of it there is
uniform float uTime;
out vec4 o;
float grain(vec2 q) { return fract(sin(dot(floor(q), vec2(12.9898, 78.233))) * 43758.5453); }
void main() {
    vec2 q = vUv * uHalf;
    // its edge is never quite still
    float a = atan(q.y * 2.0, q.x), w = sin(a * 3.0 + uTime * 0.7) + 0.7 * sin(a * 5.0 - uTime * 0.5 + 1.0);
    vec2 e = abs(q) - uBox + uRound;
    float d = length(max(e, 0.0)) + min(max(e.x, e.y), 0.0) - uRound + w * uSoft * 0.22;
    // the tail: a breath, going thin on its way to the mouth
    float top = -uBox.y + uSoft, t = clamp((q.y - top) / min(uTail.y - top, -1.0), 0.0, 1.0);
    float from = clamp(uTail.x, -uBox.x + uRound * 1.3, uBox.x - uRound * 1.3), mid = mix(from, uTail.x, t) + uRound * 0.22 * sin(3.1416 * t);
    float side = abs(q.x - mid) - uRound * (0.50 * (1.0 - t) * (1.0 - t) + 0.10), k = uRound * 0.5;
    side = max(side, max(q.y - top, uTail.y - q.y));
    // the two run into one
    float h = clamp(0.5 + 0.5 * (d - side) / k, 0.0, 1.0);
    d = mix(d, side, h) - k * h * (1.0 - h);
    float in1 = smoothstep(uSoft * 0.5, -uSoft, d);
    float l = dot(vAir, vec3(0.25, 0.60, 0.15));
    // the same colour, brought down to where words can be read on it; not black in the night
    vec3 c = max(mix(vec3(l), vAir, 2.1), 0.0) * clamp(l * 0.30, 0.10, 0.205) / max(l, 0.02) + vec3(0.010, 0.012, 0.016);
    // what light there is lies along its upper edge
    c += vAir * 0.13 * smoothstep(-uSoft * 2.2, -uSoft * 0.3, d) * smoothstep(-0.3, 1.0, q.y / uBox.y);
    c += (grain(gl_FragCoord.xy) - 0.5) * 0.012;
    o = vec4(c, uMuch * in1 * mix(0.88, 0.58, smoothstep(0.1, 1.0, t) * step(q.y, top)));
}
