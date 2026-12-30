// A street kept as spots, each a small round dab that looks at the eye: put where it was seen, as
// broad as it was seen. Drawn twice while the street is folded, the second time in the mirror.
layout(location = 0) in highp vec4 aAt;  // where, how broad
layout(location = 1) in vec4 aLight;     // the root of its light, and of its scale
layout(location = 2) in vec4 aHow;       // a number of its own; what: 0 the street, 1 rain, 2 the jet, 3 the hole, 4 the paving; whose; another number
uniform highp mat4 uVP;
uniform highp vec3 uEye;
uniform highp float uT;
uniform float uFocal;                    // so many of the picture's dots to a meter, a meter off
uniform vec4 uFold;                      // which way aside is (x, z); how far aside the edge is; whether there is one
uniform highp vec4 uHole;                // where, how much it has taken
uniform highp vec4 uStood[15];           // where each stood: x, z, y, which way
uniform highp vec4 uGone[15];            // how it has turned since, how far it has gone, how hot
uniform highp vec3 uFloor;               // the paving's height, by x and by z
uniform float uUnder;                    // 1: what is seen in the wet of it
uniform float uMost;                     // no dab is broader than that
out vec3 vC;
flat out vec4 vHow;                      // its number, what it is, how soft, how it is stretched

highp float mixed(highp vec2 q) {
    highp vec2 i = floor(q), f = fract(q);
    f *= f * (3.0 - 2.0 * f);
    highp vec4 h = fract(sin(vec4(dot(i, vec2(12.99, 78.23)), dot(i + vec2(1.0, 0.0), vec2(12.99, 78.23)), dot(i + vec2(0.0, 1.0), vec2(12.99, 78.23)), dot(i + 1.0, vec2(12.99, 78.23)))) * 4375.5);
    return mix(mix(h.x, h.y, f.x), mix(h.z, h.w, f.x), f.y);
}

void main() {
    highp vec3 p = aAt.xyz;
    float n = aHow.x, m = aHow.w, r = aAt.w, soft = 0.0, thin = 1.0;
    int kind = int(aHow.y * 255.0 + 0.5), whose = int(aHow.z * 255.0 + 0.5);
    float up = aLight.w * aLight.w * 24.0;
    vec3 c = aLight.rgb * aLight.rgb * up;
    bool paving = kind == 4;
    if (uUnder > 0.5 && (paving || kind == 1 || up < 0.035)) { gl_Position = vec4(2.0, 2.0, 2.0, 1.0); return; }
    if (paving) kind = 0;
    gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
    gl_PointSize = 1.0;
    vC = vec3(0.0);
    vHow = vec4(n, 0.0, 0.0, 1.0);
    if (kind == 1) {
        // it falls through a room that goes along with the eye
        highp vec3 room = vec3(14.0, 11.0, 14.0);
        p.y -= uT * (whose == 1 ? 0.9 : 7.5 + 3.0 * n);
        p.x += whose == 1 ? 0.5 * sin(uT * 0.7 + m * 30.0) : -0.8 * uT;
        p = uEye - room * 0.5 + mod(p - uEye, room);
        thin = whose == 1 ? 1.0 : 0.10;
        r *= whose == 1 ? 1.3 : 9.0;
        c *= whose == 1 ? 3.2 : 1.6;
    } else if (kind == 2) {
        // thin, and round it goes like a lighthouse's beam
        highp float a = uT * 1.15, l = aAt.x * 26.0;
        highp vec3 d = normalize(vec3(cos(a), -0.075, sin(a)));
        p = uHole.xyz + d * l + vec3(0.0, aAt.y, aAt.z) * 0.05 * (1.0 + 2.0 * aAt.x);
        c *= smoothstep(0.02, 0.25, uHole.w) * (1.0 - smoothstep(0.80, 0.95, uHole.w)) * (0.6 + 0.8 * n);
        if (c.b < 0.05) return;
    } else if (kind == 3) {
        p = uHole.xyz;
        r = 0.09 + 0.55 * smoothstep(0.15, 0.85, uHole.w) * (1.0 - smoothstep(0.93, 1.0, uHole.w));
        if (uHole.w <= 0.0) return;
    } else {
        // the whole of it is not quite still
        p += 0.010 * vec3(sin(uT * 1.3 + n * 40.0), sin(uT * 1.1 + m * 40.0), sin(uT * 0.9 + (n + m) * 40.0));
        if (whose > 0) {
            highp vec4 s = uStood[whose - 1], g = uGone[whose - 1];
            highp vec2 q = p.xz - s.xy;
            highp float a = g.x, ca = cos(a), sa = sin(a);
            p.xz = s.xy + vec2(ca * q.x - sa * q.y, sa * q.x + ca * q.y) + g.yz;
            // something ticks in each of them, and not together
            float beat = pow(0.5 + 0.5 * sin(uT * 6.2832 * (1.0 + 0.23 * fract(float(whose) * 0.37)) + float(whose)), 6.0);
            c *= 1.0 + (1.3 + 1.8 * g.w) * beat * step(c.b * 2.0, c.r);
            // sparks off the shoulders
            if (n > 0.93 && c.r > c.b * 2.0) { float k = fract(uT * (0.25 + 0.3 * m) + m * 7.0); p.y += k * 1.5; p.xz += 0.25 * k * vec2(sin(k * 7.0 + m * 9.0), cos(k * 6.0 + n * 90.0)); r *= 1.0 - k * 0.7; c = vec3(5.0, 1.3, 0.2) * (1.0 - k); }
        }
        if (uHole.w > 0.0) {
            // what the jet goes over is lit by it
            highp float a = uT * 1.15;
            highp vec3 d = normalize(vec3(cos(a), -0.075, sin(a))), h = p - uHole.xyz;
            highp float l = dot(h, d);
            float by = length(h - d * max(l, 0.0));
            c += vec3(0.50, 0.16, 1.5) * exp(-by * 1.5) * smoothstep(0.02, 0.25, uHole.w) * step(0.0, l) * exp(-l * 0.05);
            // and goes in, the near first, round and round
            highp float far = length(h), k = clamp(uHole.w * 2.4 - 0.40 - far / 26.0, 0.0, 1.0);
            k *= k * (0.7 + 0.6 * n);
            k = min(max(k, smoothstep(0.80, 0.97, uHole.w)), 1.0);
            highp vec3 ax = normalize(vec3(uFold.y, 0.35, -uFold.x)), o = h * (1.0 - k) * (1.0 - 0.3 * k);
            highp float turn = 7.0 * k * k + 1.6 * k / (0.4 + far * 0.15), ct = cos(turn), st = sin(turn);
            p = uHole.xyz + o * ct + cross(ax, o) * st + ax * dot(ax, o) * (1.0 - ct);
            r *= 1.0 - 0.8 * k;
            c = mix(c, c * 0.5 + vec3(0.25, 0.10, 0.9) * (0.2 + n), smoothstep(0.45, 0.95, k));
        }
    }
    if (uFold.w > 0.5 && kind != 1) {
        // folded: on the far side of the edge stands what is on the near side, turned about
        highp float s = dot(p.xz - uEye.xz, uFold.xy) - uFold.z;
        if (s > 0.0) return;
        if (gl_InstanceID == 1) p.xz -= 2.0 * s * uFold.xy;
        // at the edge itself it is torn
        float e = exp(s * 2.2) * smoothstep(0.0, 3.0, uFold.z);
        p += e * 0.8 * (vec3(n, m, fract(n * 7.0 + m * 3.0)) - 0.5);
    } else if (gl_InstanceID == 1) return;
    highp float ground = dot(uFloor.xy, p.xz) + uFloor.z;
    if (paving) {
        // wet in patches: there most of the dabs are gone, and those left are dark
        float wet = smoothstep(0.34, 0.60, mixed(p.xz * 0.55) * 0.65 + mixed(p.xz * 1.9 + 7.0) * 0.35);
        if (n < wet * 0.80) return;
        c *= 1.0 - 0.45 * wet;
    }
    if (uUnder > 0.5) {
        // drawn out toward the eye, the higher the more; shaken a little by the drops
        highp float h = p.y - ground;
        if (h < 0.0 || h > 9.0) return;
        p.y = ground - h * (1.0 + 0.10 * (n - 0.5)) - 0.05 * m * h;
        highp vec2 to = normalize(uEye.xz - p.xz);
        p.xz += to * (m - 0.35) * (0.5 + 0.35 * h) * 0.9;
        p.xz += 0.035 * sin(uT * 5.0 + vec2(n, m) * 40.0) * (1.0 + 0.3 * h);
        c *= 0.55;
        r *= 1.25;
    }
    highp vec4 g = uVP * vec4(p, 1.0);
    if (g.w < 0.25) return;
    if (kind == 0) {
        // it comes up out of the dark, the near first
        float seen = clamp(uT * 9.0 - g.w * 0.75 - 4.0 * m, 0.0, 1.0);
        if (seen <= 0.0) return;
        r *= seen;
        p.y += (1.0 - seen) * 0.6;
        g = uVP * vec4(p, 1.0);
        // too near to be sharp: fewer and broader
        float near = clamp((2.6 - g.w) / 2.0, 0.0, 1.0);
        if (n < near * 0.62) return;
        r *= 1.0 + 1.5 * near;
        soft = near;
        // each a little lighter or darker than the wall it is of, now and then much
        c *= 0.72 + 0.56 * m + (m > 0.94 ? 0.5 : 0.0) - (m < 0.05 ? 0.35 : 0.0);
    }
    float haze = exp(-g.w * 0.021);
    c = c * haze + vec3(0.0035, 0.0045, 0.0080) * (1.0 - haze);
    gl_Position = g;
    // nothing hides it
    if (kind == 3) gl_Position.z = -0.98 * g.w;
    float size = 2.0 * r * uFocal / g.w;
    gl_PointSize = clamp(size, kind == 1 ? 1.5 : 1.0, uMost);
    vC = c;
    vHow = vec4(n, float(kind), soft, thin);
}
