// What the machine leaves behind it: foam on the water, tracks in the sand; the square moves with
// it, what is in it stays where it was, and fades.
in vec2 vUv;
uniform sampler2D uWas;
uniform sampler2D uGround;
uniform vec4 uGroundAt;
uniform vec4 uTrailAt;
uniform vec2 uMoved;
uniform vec4 uRun;                       // the machine then (x, z) and now
uniform vec4 uHow;                       // how much foam, how deep the tracks, its half width, the time gone
out vec4 o;
float line(vec2 p, vec2 a, vec2 b) {
    vec2 q = p - a, d = b - a;
    return length(q - d * clamp(dot(q, d) / max(dot(d, d), 1e-6), 0.0, 1.0));
}
void main() {
    float px = 1.0 / float(textureSize(uWas, 0).x);
    vec2 u = vUv + uMoved;
    vec4 w = textureLod(uWas, u, 0.0);
    vec4 nb = (textureLod(uWas, u + vec2(px, 0.0), 0.0) + textureLod(uWas, u - vec2(px, 0.0), 0.0)
             + textureLod(uWas, u + vec2(0.0, px), 0.0) + textureLod(uWas, u - vec2(0.0, px), 0.0)) * 0.25;
    if (any(lessThan(u, vec2(px))) || any(greaterThan(u, vec2(1.0 - px)))) { w = vec4(0.0); nb = w; }
    float dt = uHow.w;
    float foam = mix(w.r, nb.r, min(dt * 9.0, 0.6)) * exp(-dt * 0.34) - dt * 0.012;
    float track = w.g;
    vec2 p = uTrailAt.xy + (vUv - 0.5) * uTrailAt.z;
    float g = textureLod(uGround, (p - uGroundAt.xy) / uGroundAt.zw, 0.0).r;
    // the sea smooths the sand it reaches
    track *= g < 0.3 ? exp(-dt * 0.8) : 1.0;
    vec2 a = uRun.xy, b = uRun.zw, way = b - a;
    float l = length(way);
    if (l > 0.002) {
        way /= l;
        vec2 sd = vec2(-way.y, way.x);
        if (uHow.x > 0.0) {
            float d = min(line(p, a + sd * 0.55, b + sd * 0.55), line(p, a - sd * 0.55, b - sd * 0.55));
            float m = line(p, a, b);
            float n = 0.55 + 0.9 * vnoise2(p * 3.1 + uHow.w * 100.0);
            foam = max(foam, uHow.x * n * max(smoothstep(0.55, 0.05, d), 0.85 * smoothstep(0.8, 0.1, m)));
        }
        if (uHow.y > 0.0) {
            float d = min(line(p, a + sd * 0.55, b + sd * 0.55), line(p, a - sd * 0.55, b - sd * 0.55));
            float s = dot(p, way), tread = 0.72 + 0.28 * step(0.5, fract(s * 4.0));
            track = max(track, uHow.y * smoothstep(0.21, 0.10, d) * tread);
        }
    }
    o = vec4(clamp(foam, 0.0, 1.4), clamp(track, 0.0, 1.0), 0.0, 1.0);
}
