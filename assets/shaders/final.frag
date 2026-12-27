// The picture as it is shown: smeared by speed, the light spilling over, drops on the glass, then
// its brightness brought into what a screen can show, its colours set, a little grain.
in vec2 vUv;
uniform sampler2D uScene;
uniform sampler2D uGlow;
uniform sampler2D uRays;
uniform highp mat4 uBack;
uniform highp mat4 uWasVP;
uniform highp vec3 uEye;
uniform highp float uTime;
uniform float uExpose;
uniform float uSmear;
uniform float uDrops;
uniform float uStorm;
uniform float uCalm;                     // how much the hour is softened, for the eyes' sake
uniform vec3 uWarm;
uniform vec4 uBeam;                      // the lighthouse: the way its beams point (x, z), how bright
uniform highp vec3 uLight;               // and where its lamp is
uniform vec2 uCurtain;                   // how dark it is made; how bright a flash is
uniform float uAspect;
uniform float uSharp;
uniform vec4 uKeep;                      // unused half pixel guards: (texel x, y, 0, 0)
out vec4 o;

// filmic: a soft shoulder, colours going pale as they burn
vec3 film(vec3 c) {
    const mat3 A = mat3(0.59719, 0.07600, 0.02840, 0.35458, 0.90834, 0.13383, 0.04823, 0.01566, 0.83777);
    const mat3 B = mat3(1.60475, -0.10208, -0.00327, -0.53108, 1.10813, -0.07276, -0.07367, -0.00605, 1.07602);
    c = A * c;
    vec3 a = c * (c + 0.0245786) - 0.000090537, b = c * (0.983729 * c + 0.4329510) + 0.238081;
    return clamp(B * (a / b), 0.0, 1.0);
}

void main() {
    vec2 uv = vUv;
    // drops on the glass: lenses that slide down and dry
    float drop = 0.0;
    if (uDrops > 0.01) {
        for (int k = 0; k < 2; k++) {
            float cells = k == 0 ? 15.0 : 31.0;
            vec2 g = vUv * vec2(uAspect, 1.0) * cells;
            g.y += uTime * (k == 0 ? 0.22 : 0.05);
            ivec2 i = ivec2(floor(g));
            float id = hash2(i + ivec2(0, k * 91)), id2 = hash2(i + ivec2(31, k * 57));
            vec2 q = fract(g) - vec2(0.3 + 0.4 * id, 0.3 + 0.4 * id2);
            float r = (0.10 + 0.17 * id2) * smoothstep(1.0 - uDrops * 0.75, 1.0 - uDrops * 0.75 + 0.25, id);
            q.y *= 0.82;
            float d = length(q);
            if (d < r) {
                float t = d / r;
                uv -= q / cells * vec2(1.0 / uAspect, 1.0) * (0.55 + 0.75 * t * t);
                drop = max(drop, (1.0 - smoothstep(0.75, 1.0, t)) * 0.9);
            }
        }
    }
    vec4 s = textureLod(uScene, uv, 0.0);
    vec3 c = s.rgb;
    float far = s.a;
    // where this was a moment ago
    if (far > 0.4) {
        vec4 q = uBack * vec4(uv * 2.0 - 1.0, 1.0, 1.0);
        vec3 p = uEye + normalize(q.xyz / q.w - uEye) * far;
        vec4 w = uWasVP * vec4(p, 1.0);
        vec2 move = (uv - (w.xy / w.w * 0.5 + 0.5)) * uSmear;
        float l = length(move * vec2(uAspect, 1.0));
        move *= min(1.0, 0.045 / max(l, 1e-5));
        if (l > 0.0012) {
            float j = hash2(ivec2(gl_FragCoord.xy)) - 0.5, t = 1.0;
            for (int i = 1; i <= 6; i++) {
                vec4 z = textureLod(uScene, clamp(uv - move * ((float(i) + j) / 6.0 - 0.5), 0.001, 0.999), 0.0);
                float k = step(0.4, z.a);
                c += min(z.rgb, vec3(30.0)) * k;
                t += k;
            }
            c /= t;
        }
    }
    if (uSharp > 0.0) {
        vec2 e = uKeep.xy;
        vec3 a = textureLod(uScene, uv + vec2(e.x, 0.0), 0.0).rgb, b = textureLod(uScene, uv - vec2(e.x, 0.0), 0.0).rgb;
        vec3 d = textureLod(uScene, uv + vec2(0.0, e.y), 0.0).rgb, f = textureLod(uScene, uv - vec2(0.0, e.y), 0.0).rgb;
        vec3 lo = min(min(a, b), min(d, min(f, s.rgb))), hi = max(max(a, b), max(d, max(f, s.rgb)));
        c = clamp(c + (s.rgb * 4.0 - a - b - d - f) * uSharp, lo * 0.9, hi * 1.1);
    }
    c += textureLod(uGlow, uv, 0.0).rgb * 0.045 * (1.0 - 0.22 * uCalm);
    c += textureLod(uRays, uv, 0.0).rgb * 0.10 * (1.0 - 0.25 * uCalm);
    if (uBeam.z > 0.0) {
        // two beams going round, seen where the haze takes their light; what stands before them hides them
        highp vec4 q = uBack * vec4(uv * 2.0 - 1.0, 1.0, 1.0);
        highp vec3 d = normalize(q.xyz / q.w - uEye), a = vec3(uBeam.x, -0.012, uBeam.y), e = uEye - uLight;
        highp float ad = dot(a, d), den = max(1.0 - ad * ad, 0.0009), ea = dot(e, a), ed = dot(e, d);
        highp float t = (ad * ea - ed) / den, along = (ea - ad * ed) / den;
        float h = length(e + d * t - a * along), wide = 0.9 + 0.030 * abs(along);
        float hides = far > 0.4 ? smoothstep(-6.0, 6.0, far - t) : 0.0;
        c += vec3(1.0, 0.90, 0.68) * uBeam.z * exp(-h * h / (wide * wide)) * 0.42 / (wide * sqrt(den) + 0.4) * exp(-abs(along) / 260.0) * hides * step(0.0, t);
        // its eye, when it looks this way
        float to = dot(normalize(-e), d), look = pow(abs(dot(normalize(e).xz, uBeam.xy)), 220.0);
        c += vec3(1.0, 0.88, 0.64) * uBeam.z * look * (exp((to - 1.0) * 26000.0) * 14.0 + exp((to - 1.0) * 900.0) * 0.20) * (far > 0.4 ? smoothstep(-8.0, 0.0, far - length(e)) : 0.0);
    }
    c += drop * textureLod(uGlow, uv, 0.0).rgb * 0.05;
    vec2 m = (vUv - 0.5) * vec2(min(uAspect, 1.4), min(1.0 / uAspect, 1.4)) * 1.1;
    c *= 1.0 - 0.24 * smoothstep(0.15, 0.95, dot(m, m));
    c = film(c * uExpose * uWarm * (1.0 + vec3(1.7, 1.9, 2.3) * uCurtain.y));
    // the shadows a little toward the sea's blue-green, the lights toward the sun's gold
    float l = dot(c, vec3(0.25, 0.6, 0.15));
    c = mix(vec3(l), c, mix(1.10, 0.86, uStorm));
    c += (vec3(0.006, 0.000, 0.006) * (1.0 - smoothstep(0.0, 0.45, l)) + vec3(0.014, 0.004, -0.014) * smoothstep(0.4, 0.9, l)) * (1.0 - 0.6 * uStorm);
    c = pow(max(c, 0.0), vec3(1.0 / 2.2));
    c = mix(c, c * c * (3.0 - 2.0 * c), 0.16 * (1.0 - 0.6 * uCalm));
    // the deep shadows opened a little, the brightest lights drawn in
    c += vec3(0.052, 0.040, 0.046) * uCalm * (1.0 - c) * (1.0 - c) * (1.0 - c);
    c *= 1.0 - 0.045 * uCalm * smoothstep(0.70, 1.0, c);
    float g = hash3(ivec3(ivec2(gl_FragCoord.xy), int(uTime * 24.0))) - 0.5;
    c += g * 0.028 * (1.0 - 0.6 * l);
    o = vec4(uCurtain.x < 0.0 ? mix(c, vec3(1.0, 0.99, 0.96), -uCurtain.x) : c * (1.0 - uCurtain.x), 1.0);
}
