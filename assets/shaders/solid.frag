in vec3 vPos;
in vec3 vNormal;
in vec4 vTint;
flat in vec3 vStuff;
in vec2 vUv;
in vec3 vOwn;
in float vDay;
uniform float uNear;                     // 1: the machine itself, still before the eye
uniform float uEve;                      // how many windows are lit
uniform float uSpeed;
uniform float uWet;                      // a coat of hair, how wet
uniform float uBlaze;
uniform float uHot, uClear;                      // the brum: how its seams glow
out vec4 o;

uniform sampler2D uScratch;              // how the ice is scratched
uniform float uIced;                     // whether what stands on it is seen in it
uniform vec4 uOnIce[3];                  // what stands on it: where, how broad, how high over it
uniform sampler2D uMirror;               // the street as the mirror in it has it
#if !defined(INSTANCED) && !defined(CUT)
#define RAINED
uniform vec4 uRain;                      // how wet the streets are; whether it falls now; what is seen in them: 0 the sky, 1 in the puddles, 2 in all that shines; how far off the brum is
uniform highp sampler2D uBefore;         // the picture before this one, with how far off each spot was
uniform highp mat4 uWasVP;
uniform highp vec3 uWasEye;

/** What stands where the look off a wet stone goes, found in the picture before: its light, and how sure it is. */
vec4 thrown(highp vec3 p, highp vec3 d, float j) {
    highp vec4 a = uWasVP * vec4(p, 1.0), b = uWasVP * vec4(d, 0.0);
    highp float t = 0.25 + 0.10 * j, was = 0.0;
    for (int i = 0; i < 15; i++) {
        highp vec4 q = a + b * t;
        if (q.w < 0.1) break;
        highp vec2 at = q.xy / q.w * 0.5 + 0.5;
        if (at.x < 0.0 || at.x > 1.0 || at.y < 0.0 || at.y > 1.0) break;
        highp float s = textureLod(uBefore, at, 0.0).a, l = distance(p + d * t, uWasEye);
        // the brum has no distance of its own there
        bool own = s < 0.4;
        if (own) s = uRain.w;
        if (l > s && l - s < (own ? 1.3 : 0.6 + 1.15 * (t - was))) {
            // between the last two looks: nearer and nearer
            highp float lo = was, hi = t;
            for (int k = 0; k < 5; k++) {
                highp float m = (lo + hi) * 0.5;
                q = a + b * m;
                at = q.xy / q.w * 0.5 + 0.5;
                s = textureLod(uBefore, at, 0.0).a;
                if (s < 0.4) s = uRain.w;
                if (distance(p + d * m, uWasEye) > s) hi = m; else lo = m;
            }
            q = a + b * hi;
            at = q.xy / q.w * 0.5 + 0.5;
            highp vec4 got = textureLod(uBefore, at, 0.0);
            // behind a post, not on it: on, past it
            if (!own && distance(p + d * hi, uWasEye) - got.a > 0.35 + 0.06 * hi) { was = t; t = t * 1.36 + 0.10; continue; }
            vec2 e = smoothstep(vec2(0.0), vec2(0.10, 0.06), at) * smoothstep(vec2(0.0), vec2(0.10, 0.06), 1.0 - at);
            return vec4(min(got.rgb, vec3(24.0)), e.x * e.y);
        }
        was = t;
        t = t * 1.36 + 0.10;
    }
    return vec4(0.0);
}

/** Rings where drops fall into standing water: how they lean it. */
vec2 rings(highp vec2 q) {
    vec2 o1 = vec2(0.0);
    for (int k = 0; k < 2; k++) {
        highp vec2 g = q * (k == 0 ? 2.6 : 4.1) + float(k) * 7.3;
        ivec2 i = ivec2(floor(g));
        highp float beat = uTime * (1.3 + 0.5 * float(k)) + hash2(i + k * 31);
        vec2 c = fract(g) - 0.5 - 0.5 * (vec2(hash2(i + ivec2(int(beat), 5)), hash2(i + ivec2(9, int(beat)))) - 0.5);
        float l = length(c), r = fract(beat) * 0.42;
        o1 += c / max(l, 0.02) * sin((l - r) * 60.0) * smoothstep(0.09, 0.0, abs(l - r)) * (1.0 - fract(beat));
    }
    return o1;
}
#endif
void main() {
#ifdef CUT
    if (cut(vPos)) discard;
#endif
    int layer = int(vStuff.x + 0.5), flag = int(vStuff.y + 0.5);
    float rough = vStuff.z, far = distance(vPos, uEye);
    vec3 v = (uEye - vPos) / far, n = normalize(vNormal);
    // the machine's thin shells are seen from both their sides
    if (uNear > 0.5 && dot(n, v) < 0.0) n = -n;
    float ao = vTint.a;
    vec3 c;
    if (flag == 5) {
        // a leaf: lit through as well as on it
        if (!gl_FrontFacing) n = n;
        vec3 base = lin(vTint.rgb) * (1.0 - 0.60 * uWet);
        float sun = sunAt(vPos, uSun * 0.6);
        float d = dot(n, uSun), front = clamp(d * 0.75 + 0.25, 0.0, 1.0);
        float glow = pow(max(dot(-v, uSun), 0.0), 4.0);
        vec3 amb = around(normalize(n * 0.7 + vec3(0.0, 0.6, 0.0)), uSkyLod - 2.0);
        c = base * (uSunCol * sun * front + amb * ao);
        c += base * vec3(1.25, 1.2, 0.45) * uSunCol * sun * (0.20 + 0.9 * glow) * (0.4 + 0.6 * ao);
        vec3 h = normalize(uSun + v);
        c += uSunCol * sun * 0.05 * pow(max(abs(dot(n, h)), 0.0), 24.0) * 3.0;
        c += lampsOn(vPos, n, v, base, 0.9, 0.0) * 1.3;
        if (uWet > 0.0) c += skyAt(reflect(-v, n), 4.0) * uWet * (0.045 + 0.34 * pow(1.0 - max(dot(n, v), 0.0), 3.0)) * ao;
    } else {
        vec3 dp1 = dFdx(vPos), dp2 = dFdy(vPos);
        vec2 du1 = dFdx(vUv), du2 = dFdy(vUv);
        vec3 p2 = cross(dp2, n), p1 = cross(n, dp1);
        vec3 t = p2 * du1.x + p1 * du2.x, b = p2 * du1.y + p1 * du2.y;
        float inv = inversesqrt(max(max(dot(t, t), dot(b, b)), 1e-20));
        t *= inv;
        b *= inv;
        vec2 uv = vUv / TILE[layer];
        vec4 a = texture(uStuff, vec3(uv, float(layer)));
        vec4 r = texture(uRelief, vec3(uv, float(layer)));
        vec3 base = lin(vTint.rgb);
        vec3 f0 = vec3(0.04);
        if (flag == 0 && layer == 9 && uNear > 0.5) {
            // the rider's own stone: grains and small pits right through it
            float g1 = vnoise(vOwn * 620.0), g2 = vnoise(vOwn * 1150.0 + 7.0), big = vnoise(vOwn * 48.0), mid2 = vnoise(vOwn * 170.0 + 3.0);
            float pit = smoothstep(0.70, 0.86, vnoise(vOwn * 260.0 + 11.0));
            base *= 0.70 + 0.30 * big + 0.22 * (mid2 - 0.5) + 0.34 * (g1 - 0.5);
            base = mix(base, vec3(0.035), smoothstep(0.80, 0.90, g2) * 0.55);
            base *= 1.0 - 0.55 * pit;
            vec3 e = vec3(vnoise(vOwn * 300.0 + 1.0), vnoise(vOwn * 300.0 + 21.0), vnoise(vOwn * 300.0 + 41.0)) - 0.5;
            vec3 e2 = vec3(vnoise(vOwn * 90.0 + 1.0), vnoise(vOwn * 90.0 + 21.0), vnoise(vOwn * 90.0 + 41.0)) - 0.5;
            n = normalize(n + e * 0.38 + e2 * 0.30);
            rough = 0.78;
        } else if (flag == 0) {
            n = bend(n, t, b, r.xy * 2.0 - 1.0, 1.0);
            base *= lin(a.rgb) * 1.25;
            ao *= r.z;
            rough = clamp(rough * a.a * 1.1, 0.1, 1.0);
            if (layer == 4 && uNear < 0.5) {
                // a street that has been driven on: no two yards of it alike
                vec2 q = vPos.xz, w = vec2(vnoise(vec3(q * 0.31, 2.0)), vnoise(vec3(q * 0.31, 9.0))) - 0.5;
                vec4 a2 = texture(uStuff, vec3(mat2(0.76, 0.65, -0.65, 0.76) * q / 3.1, 4.0));
                float mixed = smoothstep(0.35, 0.65, vnoise(vec3(q * 0.9, 4.0)));
                vec3 tar = lin(mix(a.rgb, a2.rgb, mixed));
                float grain = dot(tar, vec3(0.33)) / 0.17, near = 1.0 - smoothstep(6.0, 26.0, far);
                bool paint = vTint.r > 0.9;
                float aside = paint ? 0.0 : vTint.b * 8.0;
                vec3 dust = lin(paint ? vTint.rgb : vec3(0.55, 0.541, 0.533));
                float broad = vnoise(vec3(q * vec2(0.055, 0.21), 1.0)), mid2 = vnoise(vec3(q * vec2(0.45, 0.8), 6.0));
                c = dust * 0.30 * mix(1.0, grain, 0.30 + 0.35 * near) * (0.72 + 0.42 * broad + 0.18 * mid2);
                n = normalize(mix(vNormal, n, 0.35 * near));
                rough = 0.82;
                // the wheels' ways, rubbed smooth and dark; between them, what dripped
                float lane = abs(aside - 2.75), track = exp(-pow((lane - 0.82) / 0.30, 2.0));
                c *= 1.0 - 0.20 * track * (0.6 + 0.8 * mid2);
                rough -= 0.16 * track;
                c *= 1.0 - 0.34 * exp(-pow(lane / 0.24, 2.0)) * smoothstep(0.55, 0.85, vnoise(vec3(q * vec2(0.6, 2.0), 12.0)));
                // what is not made out from afar is not worked out there
                if (far < 60.0) {
                // where it was dug up and laid again: a darker oblong, tar run round its edge
                float cell = floor(q.x / 23.0), pick = hash3(ivec3(int(cell), int(step(0.0, q.y)), 3));
                vec2 pc = vec2((cell + 0.2 + 0.6 * pick) * 23.0, (q.y > 0.0 ? 1.0 : -1.0) * (1.6 + 2.6 * fract(pick * 7.3))), ph = vec2(1.0 + 2.6 * fract(pick * 13.7), 0.45 + 0.75 * fract(pick * 5.1));
                vec2 pd = abs(q + w * 0.10 - pc) - ph;
                float edge = max(pd.x, pd.y);
                if (pick > 0.35) {
                    c = mix(c, vec3(0.030, 0.031, 0.033) * mix(1.0, grain, 0.4) , smoothstep(0.02, -0.02, edge) * 0.72);
                    float seam = smoothstep(0.045, 0.02, abs(edge));
                    c = mix(c, vec3(0.010), seam * 0.85);
                    rough = mix(rough, 0.35, seam);
                }
                // cracks, some of them sealed
                vec2 z = q * vec2(0.34, 0.52) + w * 2.2;
                float cr = abs(vnoise(vec3(z, 21.0)) - 0.5) + 0.35 * abs(vnoise(vec3(z * 3.1, 25.0)) - 0.5) * 0.4, here = smoothstep(0.50, 0.72, vnoise(vec3(q * 0.13, 30.0)));
                float line = smoothstep(0.012 + 0.0012 * far, 0.004, cr) * here;
                c *= 1.0 - 0.72 * line;
                }
                // sand blown in along the kerb
                c = mix(c, vec3(0.30, 0.24, 0.17), smoothstep(4.6, 5.5, aside) * (0.25 + 0.55 * mid2));
                if (paint) c = mix(c, vec3(0.55, 0.52, 0.46), smoothstep(0.28, 0.50, 0.5 * mid2 + 0.5 * a.r + 0.15 - 0.3 * track));
                base = c;
                ao = vTint.a;
            }
            // grime gathers in broad stains
            if (uNear < 0.5 && layer != 4) base *= 0.80 + 0.32 * vnoise(vPos * vec3(0.35, 0.22, 0.35) + 3.0);
            // wet where the sea has just been
            float wet = smoothstep(1.0, 0.25, vPos.y + 0.35 * vnoise(vPos * 1.7)) * step(vPos.z, -18.05);
            base *= 1.0 - 0.55 * wet;
            rough = mix(rough, 0.22, wet);
        } else if (flag == 1) {
            // a window: the sky in it, a little warped; a room behind it, or a lamp
            vec3 w = vec3(vnoise(vPos * 1.3), vnoise(vPos * 1.3 + 9.0), 0.0) - 0.5;
            n = normalize(n + w * 0.05);
            if (dot(n, v) < 0.0) n = -n;
            float nv = max(dot(n, v), 0.0), f = 0.05 + 0.95 * pow(1.0 - nv, 5.0);
            vec3 rd = reflect(-v, n);
            vec3 env = skyAt(normalize(vec3(rd.x, abs(rd.y) + 0.02, rd.z)), 1.5);
            if (uClear > 0.5) {
                // a car's, close by: only what it throws back and a little of its own green, over what is behind it
                float sp = pow(max(dot(n, normalize(uSun + v)), 0.0), 700.0);
                c = vec3(0.012, 0.016, 0.015) + env * max(f, 0.10) * 0.95 + uSunCol * sp * 9.0 * sunAt(vPos, n) + lampsOn(vPos, n, v, vec3(0.0), 0.12, 0.05);
                o = vec4(c, clamp(0.34 + f * 0.8, 0.0, 1.0));
                return;
            }
            vec3 room = vec3(0.018, 0.02, 0.022) * (0.5 + vTint.g);
            if (vTint.r < uEve * 0.42) room = mix(vec3(1.0, 0.52, 0.2), vec3(1.0, 0.72, 0.42), vTint.b) * (0.35 + 0.7 * vTint.g);
            float cur = step(0.55, vTint.g) * smoothstep(0.35, 0.3, abs(fract(vUv.x * 0.5) - 0.5));
            room = mix(room, room * 2.2 + vec3(0.03), cur * 0.6);
            vec3 h = normalize(uSun + v);
            float sp = pow(max(dot(n, h), 0.0), 900.0);
            c = room * ao + env * max(f, 0.16) * 0.85 + uSunCol * sp * 14.0 * sunAt(vPos, n);
            c += lampsOn(vPos, n, v, vec3(0.0), 0.12, 0.05);
            c = airTo(c, vPos);
            o = vec4(c, off(far));
            return;
        } else if (flag == 9) {
            // old glass, silvered: the street the other way round
            vec2 at = gl_FragCoord.xy / uPane.xy;
            vec3 rd = reflect(-v, n);
            c = uPane.z > 0.5 ? textureLod(uMirror, clamp(at, 0.001, 0.999), 0.0).rgb : skyAt(normalize(vec3(rd.x, abs(rd.y) + 0.05, rd.z)), 2.5) * 0.35;
            c = c * vec3(1.10, 1.14, 1.11) + vec3(0.004);       // (its silver a little kinder than life)
            o = vec4(c, off(far));
            return;
        } else if (flag == 8) {
            // embers
            o = vec4(lin(vTint.rgb) * (2.6 + 1.6 * vnoise(vOwn * 90.0 + uTime * 0.6)), 0.0);
            return;
        } else if (flag == 2) {
            c = lin(vTint.rgb) * mix(0.75, 4.0, uEve) * (1.0 + 1.5 * step(1.1, uEve));
            if (uNear > 0.5) c = lin(vTint.rgb) * 0.6 + skyAt(reflect(-v, n), 1.0) * 0.3;
            else c = airTo(c, vPos);
            o = vec4(c, uNear > 0.5 ? 0.0 : off(far));
            return;
        } else if (flag == 3) {
            // the console's glass: how fast, in figures of light, a thin bar over them
            vec2 q = vUv;
            int kmh = int(uSpeed + 0.5);
            float dg = number(vec2((q.x - 0.24) / 0.52 * 3.0 + (kmh < 10 ? 1.0 : kmh < 100 ? 0.5 : 0.0), (q.y - 0.12) / 0.56 * 1.6), kmh, 0.055);
            float bar = step(0.80, q.y) * step(q.y, 0.86) * step(0.12, q.x) * step(q.x, 0.12 + 0.76 * clamp(uSpeed / 95.0, 0.03, 1.0));
            float nv = max(dot(n, v), 0.0);
            vec3 env = skyAt(reflect(-v, n), 2.5);
            c = vec3(0.004) + env * (0.03 + 0.5 * pow(1.0 - nv, 5.0));
            c += vec3(0.85, 0.95, 1.0) * dg * 1.1 + vec3(1.0, 0.45, 0.08) * bar * 1.4;
            o = vec4(c, 0.0);
            return;
        } else if (flag == 4) {
            // lacquer: colour under a clear coat, a fine orange peel to it
            rough = max(rough, 0.05);
            // the lining of a wet coat, seen where it opens
            if (uNear < 0.5 && dot(n, v) < -0.2) { n = -n; base *= 0.30; rough = 0.95; ao *= 0.5; f0 = vec3(0.02); }
            if (uNear > 0.5) {
                vec3 pn = vec3(vnoise(vOwn * 160.0), vnoise(vOwn * 160.0 + 5.0), vnoise(vOwn * 160.0 + 9.0)) - 0.5;
                n = normalize(n + pn * 0.010);
            }
            float sun = sunAt(vPos, n);
            c = shine(base, n, v, 0.42, f0, ao, sun);
            float nv = max(dot(n, v), 0.02), f = 0.04 + 0.96 * pow(1.0 - nv, 5.0);
            vec3 rd = reflect(-v, n), h = normalize(uSun + v);
            c = c * (1.0 - f) + skyAt(rd, rough * uSkyLod) * f * 1.1;
            c += uSunCol * min(ggx(max(dot(n, h), 0.0), rough * 0.55) * 0.05, 14.0) * sun * step(0.0, dot(n, uSun));
            c += lampsOn(vPos, n, v, base, max(rough, 0.2), 0.05);
            if (uNear < 0.5) c = airTo(c, vPos);
            o = vec4(c, uNear > 0.5 ? 0.0 : off(far));
            return;
        } else if (flag == 6) {
            f0 = base;
            base *= 0.08;
        } else if (flag == 11) {
            // a lamp in a house: it always burns
            o = vec4(airTo(lin(vTint.rgb) * uRoom * (uTorch > 0.5 ? 5.5 * burns(vPos) + 0.02 : 5.5), vPos), off(far));
            return;
        } else if (flag == 12) {
            // the river: ripples going down it, the sky in them, the bed through them; over a weir and under it, white
            float s = vUv.y - uTime * 1.5, fall = vDay;
            vec2 q = vec2(vUv.x, s);
            float e = 0.12, h0 = vnoise(vec3(q * vec2(1.6, 0.8), uTime * 0.5)) + 0.5 * vnoise(vec3(q * vec2(4.1, 2.3), uTime * 0.9 + 5.0));
            float hx = vnoise(vec3((q + vec2(e, 0.0)) * vec2(1.6, 0.8), uTime * 0.5)) + 0.5 * vnoise(vec3((q + vec2(e, 0.0)) * vec2(4.1, 2.3), uTime * 0.9 + 5.0));
            float hy = vnoise(vec3((q + vec2(0.0, e)) * vec2(1.6, 0.8), uTime * 0.5)) + 0.5 * vnoise(vec3((q + vec2(0.0, e)) * vec2(4.1, 2.3), uTime * 0.9 + 5.0));
            float still = 1.0 - smoothstep(30.0, 140.0, far) * 0.7;
            vec3 w = normalize(vec3((h0 - hx) * 0.8 * still, 1.0, (h0 - hy) * 0.8 * still));
            float nv = max(dot(w, v), 0.03), f = 0.03 + 0.97 * pow(1.0 - nv, 5.0);
            vec3 rd = reflect(-v, w);
            rd.y = abs(rd.y) + 0.04;
            // its walls stand high: near them no sky but stone
            float wall = smoothstep(1.0, 5.5, 8.0 - abs(vUv.x));
            vec3 env = skyAt(normalize(rd), 1.5) * mix(0.35, 1.0, wall);
            vec3 deep = vec3(0.020, 0.052, 0.048) * (skyAt(vec3(0.0, 1.0, 0.0), uSkyLod - 2.0) * 1.6 + uSunCol * max(uSun.y, 0.0) * 0.35);
            float bed = vnoise(vec3(vUv * vec2(1.1, 1.1), 3.0));
            deep *= 0.7 + 0.8 * bed;
            c = mix(deep, env, f);
            float sun = sunAt(vPos, vec3(0.0, 1.0, 0.0));
            vec3 h = normalize(uSun + v);
            c += uSunCol * sun * min(pow(max(dot(w, h), 0.0), 260.0) * 6.0, 6.0);
            // foam: on the fall, dying out below it, a little along the walls
            float lace = vnoise(vec3(q * vec2(2.6, 1.3), uTime * 0.7)) * 0.6 + vnoise(vec3(q * vec2(7.0, 3.4), uTime * 1.1)) * 0.4;
            float streaks = vnoise(vec3(vUv.x * 5.0, vPos.y * 1.2 + uTime * 5.0, 2.0)) * 0.6 + vnoise(vec3(vUv.x * 14.0, vPos.y * 2.5 + uTime * 7.0, 4.0)) * 0.4;
            float foam = mix(smoothstep(0.62, 0.82, lace) * smoothstep(1.6, 0.2, 8.0 - abs(vUv.x)) * 0.6, smoothstep(0.25, 0.70, streaks), fall);
            vec3 white = vec3(0.80, 0.86, 0.88) * (uSunCol * sun * max(uSun.y, 0.1) * 0.8 + skyAt(vec3(0.0, 1.0, 0.0), uSkyLod - 2.0));
            c = mix(c, white, foam * 0.85);
            c += lampsOn(vPos, w, v, vec3(0.02), 0.25, 0.04);
            o = vec4(airTo(c, vPos), off(far));
            return;
        } else if (flag == 10) {
            // indoors: lit by its lamps, worked out when it was built; by the door, by the day
            // (straight up the sky's picture has its pole: what is flat asks it one question, not many near ones)
            // polished stone is smooth, a carpet has no grain of plaster
            float raw = layer == 3 ? smoothstep(0.25, 0.65, rough) * step(rough, 0.965) : 1.0, worn = layer == 3 ? 0.32 * mix(0.25, 1.0, raw) : layer == 6 ? 0.38 : 1.0;
            n = bend(n, t, b, r.xy * 2.0 - 1.0, layer == 6 ? 0.10 : 0.8 * worn * mix(0.15, 1.0, raw));
            base *= mix(vec3(0.80), lin(a.rgb) * 1.25, worn) * (0.90 + 0.18 * vnoise(vPos * vec3(0.5, 0.35, 0.5)));
            vec3 rd = reflect(-v, n), day = skyAt(normalize((raw < 0.5 || layer == 3 && abs(vNormal.y) > 0.97 ? normalize(vNormal) : n) + vec3(0.0, 0.2, 0.0)), uSkyLod - 2.0) * vDay;
            float k = 0.86 + 0.28 * dot(n, normalize(vec3(0.3, 1.0, 0.2))) * (1.0 - abs(normalize(vNormal).y)), f = (0.04 + 0.5 * pow(1.0 - max(dot(n, v), 0.0), 5.0)) * (1.0 - rough);
            vec3 lamps = uRoom * (uTorch > 0.5 ? burns(vPos) : 1.0);
            c = base * (lamps * vTint.a * k * 1.7 + day) * mix(1.0, r.z, worn) + (lamps * vTint.a * 0.8 + skyAt(rd, 5.0) * vDay) * f;
            if (uTorch > 0.5) c += torchOn(vPos, n) * (base + 0.25 * f);
            float sun = vDay > 0.02 ? sunAt(vPos, normalize(vNormal)) : 0.0;
            c += base * uSunCol * sun * max(dot(n, uSun), 0.0);
            if (uNear < 0.5) c = airTo(c, vPos);
            o = vec4(c, off(far));
            return;
        } else if (flag == 13) {
            // the ice: milk in glass, lines painted under it, scratches on it, the lamps and all that stands on it in it
            vec3 g = normalize(vNormal);
            vec2 q = vUv, deep = q - vec2(dot(v, t), dot(v, b)) / max(dot(v, g), 0.2) * 0.05;
            vec2 px = vec2(1.0 / 352.0, 1.0 / 608.0), at = q * 48.0 * px + 0.5;
            float s0 = texture(uScratch, at).r, sx = texture(uScratch, at + vec2(px.x, 0.0)).r, sz = texture(uScratch, at + vec2(0.0, px.y)).r;
            float near = 1.0 - smoothstep(8.0, 26.0, far);
            float milk = vnoise(vec3(deep * 0.55, 3.0)) * 0.6 + vnoise(vec3(deep * 1.9, 7.0)) * 0.4, fine = vnoise(vec3(deep * 14.0, 2.0));
            base = mix(vec3(0.30, 0.50, 0.62), vec3(0.52, 0.70, 0.78), milk);
            // hair cracks deep in it, a few bubbles held where they froze
            vec2 z = deep * 0.42 + 0.30 * vec2(vnoise(vec3(deep * 2.6, 20.0)), vnoise(vec3(deep * 2.6, 24.0))) + 0.05 * vec2(vnoise(vec3(deep * 11.0, 20.0)), vnoise(vec3(deep * 11.0, 24.0)));
            float cr = abs(vnoise(vec3(z, 11.0)) - 0.5);
            base += vec3(0.13, 0.14, 0.14) * smoothstep(0.007, 0.001, cr) * smoothstep(0.50, 0.68, vnoise(vec3(deep * 0.7, 31.0))) * near;
            ivec2 cell = ivec2(floor(deep * 3.0));
            float bub = length(fract(deep * 3.0) - vec2(hash2(cell), hash2(cell + 17)) * 0.7 - 0.15);
            base += 0.16 * smoothstep(0.045, 0.02, bub) * step(0.80, hash2(cell + 5)) * near;
            // the lines
            float e = 0.012 + 0.0012 * far, r0 = length(deep), mid1 = abs(deep.y);
            float red = max(smoothstep(0.05 + e, 0.05 - e, mid1), smoothstep(0.03 + e, 0.03 - e, abs(r0 - 1.45)));
            red = max(red, smoothstep(0.13 + e, 0.13 - e, r0));
            float end = abs(deep.y) - 5.95;
            red = max(red, smoothstep(0.028 + e, 0.028 - e, abs(end)));
            float crease = length(vec2(deep.x, min(end, 0.0))) - 1.45, inIt = smoothstep(e, -e, crease) * step(end, 0.0);
            base = mix(base, vec3(0.20, 0.46, 0.68), 0.40 * inIt);
            red = max(red, smoothstep(0.022 + e, 0.022 - e, abs(crease)) * step(end, 0.0));
            float blue = smoothstep(0.06 + e, 0.06 - e, abs(mid1 - 2.35));
            base = mix(base, vec3(0.62, 0.075, 0.055), red * 0.80);
            base = mix(base, vec3(0.045, 0.16, 0.46), blue * 0.78);
            // shaved where feet and the puck have gone
            base = mix(base, vec3(0.80, 0.88, 0.92), s0 * 0.72);
            float dark = 1.0;
            for (int i = 0; i < 3; i++) if (uOnIce[i].z > 0.01) {
                vec2 a1 = q - uOnIce[i].xy;
                dark *= 1.0 - (i == 1 ? 0.62 : 0.52) * exp(-dot(a1, a1) / (uOnIce[i].z * uOnIce[i].z));
            }
            float lit = uRoom.r * vTint.a * 1.75;
            vec3 white = vec3(0.90, 0.96, 1.04);
            c = base * (white * lit + skyAt(vec3(0.0, 1.0, 0.0), uSkyLod - 2.0) * vDay) * dark;
            // what it throws back: never quite level
            vec2 warp = vec2(vnoise(vec3(q * 2.3, 1.0)), vnoise(vec3(q * 2.3, 5.0))) - 0.5 + 0.5 * (vec2(vnoise(vec3(q * 7.0, 1.0)), vnoise(vec3(q * 7.0, 5.0))) - 0.5);
            vec2 tilt = warp * 0.030 + vec2(s0 - sx, s0 - sz) * 0.16;
            vec3 w1 = normalize(g + t * tilt.x + b * tilt.y), rd = reflect(-v, w1);
            float nv = max(dot(w1, v), 0.02), f = 0.055 + 0.945 * pow(1.0 - nv, 5.0), up = max(dot(rd, g), 0.05);
            vec2 dir = vec2(dot(rd, t), dot(rd, b)) / up, roof = q + dir * 11.0, hang = q + dir * 7.4;
            float rib = smoothstep(0.75, 0.55, abs(fract((roof.y + 15.6 - 2.0) / 4.0 + 0.5) - 0.5) * 4.0 + 0.5);
            vec3 over = uRoom * mix(0.30, 0.12, rib);
            over = mix(over, skyAt(vec3(0.0, 0.5, -0.8), uSkyLod - 3.0), smoothstep(15.0, 17.0, abs(roof.y + 1.6)) * 0.7);
            float glow = 0.0;
            for (int i = 0; i < 8; i++) {
                vec2 lamp = hang - vec2((i & 1) == 0 ? -4.8 : 4.8, -7.5 + 5.0 * float(i >> 1));
                float d2 = dot(lamp, lamp);
                glow += exp(-d2 * 3.2) * 3.4 + 0.10 * exp(-d2 * 0.25);
            }
            over += uRoom.r * vec3(1.0, 0.90, 0.74) * glow * 4.0 * (1.0 - 0.6 * s0);
            if (uIced > 0.5) {
                vec2 m = gl_FragCoord.xy / uPane.xy + tilt * vec2(0.35, 0.22);
                vec4 seen = vec4(0.0);
                for (int i = 0; i < 4; i++) seen += textureLod(uMirror, clamp(m + vec2(i < 2 ? -0.0016 : 0.0016, (i & 1) == 0 ? -0.0008 : 0.0008), 0.001, 0.999), 0.0);
                seen *= 0.25;
                // where nothing was drawn it is black
                float is = smoothstep(0.0, 0.004, seen.r + seen.g + seen.b);
                over = mix(over, seen.rgb, is);
                f = mix(f, max(f, 0.17), is);
            }
            c = c * (1.0 - f) + over * f * (1.0 - 0.45 * s0);
            c += white * lit * 0.05 * fine * fine * near;
            o = vec4(airTo(c, vPos), off(far));
            return;
        } else if (flag == 7) {
            // cloth: some light comes through it
            float sun = sunAt(vPos, uSun * 0.5);
            // its other side, seen through an opening, is dark; what is worn every day is worn
            if (uNear < 0.5 && dot(n, v) < -0.2) { n = -n; base *= 0.30; }
            float weave = (0.94 + 0.06 * vnoise(vec3(vUv * 700.0, 0.0))) * (uNear < 0.5 ? 0.80 + 0.40 * vnoise(vec3(vUv * 9.0, 3.0)) : 1.0);
            float d = dot(n, uSun);
            vec3 amb = around(normalize(n + vec3(0.0, 0.3, 0.0)), uSkyLod - 2.0);
            c = base * weave * (uSunCol * sun * (max(d, 0.0) + 0.35 * max(-d, 0.0) + 0.06) + amb * ao) + lampsOn(vPos, n, v, base * weave, 0.95, 0.02);
            if (uNear < 0.5) c = airTo(c, vPos);
            o = vec4(c, uNear > 0.5 ? 0.0 : off(far));
            return;
        }
        float glaze = 0.0;
#ifdef RAINED
        if (uRain.x > 0.003 && uNear < 0.5 && flag == 0) {
            vec3 g = normalize(vNormal);
            float up1 = smoothstep(0.45, 0.88, g.y), soaked = uRain.x * mix(0.35, 1.0, up1);
            // stone drinks: darker, its colour deeper
            base *= mix(vec3(1.0), vec3(0.60, 0.59, 0.60), soaked);
            rough = mix(rough, max(rough * 0.50, 0.26), soaked * up1);
            if (up1 > 0.5 && layer != 5) {
                // water stands where it is level: in broad hollows, by the kerb, in the joints
                highp vec2 q = vPos.xz;
                float low1 = 0.62 * vnoise2(q * 0.21 + 11.0) + 0.30 * vnoise2(q * 0.83 + 3.0) + 0.08 * vnoise2(q * 4.1) + (layer == 2 ? 0.10 * (1.0 - r.z) : 0.0);
                if (layer == 4 && vTint.r < 0.9) low1 += 0.14 * smoothstep(4.0, 5.4, vTint.b * 8.0);
                float line = mix(0.90, 0.50, uRain.x), pool = smoothstep(line, line + 0.045, low1) * smoothstep(0.972, 0.996, g.y) * smoothstep(90.0, 50.0, far);
                float edge = smoothstep(line - 0.10, line, low1) * uRain.x;
                base *= 1.0 - 0.18 * edge * up1;
                n = normalize(mix(n, g, max(0.62 * uRain.x, pool)));
                vec2 w = vec2(vnoise2(q * 1.7 + uTime * 0.35), vnoise2(q * 1.7 - uTime * 0.31 + 9.0)) - 0.5;
                n.xz += pool * (w * 0.012 + (uRain.y > 0.0 && far < 16.0 ? rings(q) * 0.10 * uRain.y * smoothstep(16.0, 8.0, far) : vec2(0.0)));
                n = normalize(n);
                rough = mix(rough, 0.07, pool);
                base *= 1.0 - 0.20 * pool;
                f0 = mix(f0, vec3(0.06), pool);
                ao = mix(ao, 1.0, 0.5 * pool);
                glaze = max(pool, 0.45 * uRain.x * smoothstep(70.0, 35.0, far));
            }
        }
#endif
        float sun = sunAt(vPos, uNear > 0.5 ? n : normalize(vNormal));
        c = shine(base, n, v, rough, f0, ao, sun) + lampsOn(vPos, n, v, base, rough, 0.04) * (0.35 + 0.65 * ao);
#ifdef RAINED
        if (glaze > 0.02 && uRain.z > (glaze > 0.5 ? 0.5 : 1.5)) {
            float nv = max(dot(n, v), 0.02), slick = smoothstep(0.45, 1.0, glaze);
            // so much of the sky is in it already, as the light was reckoned
            float had = (f0.r + (max(1.0 - rough, f0.r) - f0.r) * pow(1.0 - nv, 5.0)) * ao * (1.0 - 0.55 * rough) * (0.25 + 0.75 * max(sun, 1.0 - rough));
            // a little more than life: water at one's feet has a house in it too
            float f = max(had, (0.10 + 0.90 * pow(1.0 - nv, 4.0)) * slick), much = smoothstep(0.012, 0.045, f);
            if (much > 0.01) {
                // a film over rough stone throws back a smooth picture, only fainter
                vec3 rd = reflect(-v, normalize(mix(normalize(vNormal), n, mix(0.30, 1.0, slick))));
                rd.y = max(rd.y, 0.02);
                rd = normalize(rd);
                vec4 s = thrown(vPos + vec3(0.0, 0.02, 0.0), rd, hash2(ivec2(gl_FragCoord.xy)));
                // it stands in the place of the sky that would be there
                float hor = clamp(1.0 + rd.y * 1.4, 0.0, 1.0);
                vec3 sky1 = around(reflect(-v, n), rough * (uSkyLod - 2.5)) * mix(0.35, 1.0, hor * hor);
                c = max(c + (s.rgb * f - sky1 * had) * s.a * much, c * 0.25);
            }
        }
#endif
        if (uHot > 0.004 && flag == 0) {
            // the mortar burns, and the bricks' edges by it
            float seam = step(0.93, vStuff.z), beat = 0.75 + 0.5 * vnoise(vec3(vOwn * 5.0 + vec3(0.0, -uTime * 0.35, 0.0)));
            c += mix(vec3(1.0, 0.09, 0.008), vec3(1.0, 0.25, 0.03), uHot * beat) * uHot * uHot * beat * (seam * 1.9 + (1.0 - seam) * 0.10 * (1.2 - vTint.a));
        }
        if (uBlaze > 0.004 && flag == 0) {
            // the whole of it burns: the stone itself, and tongues going up over it
            float up = vnoise(vec3(vPos.xz * 2.6, vPos.y * 1.7 - uTime * 3.1)), fine = vnoise(vec3(vPos.xz * 7.0, vPos.y * 4.0 - uTime * 6.5));
            float heat = clamp(0.25 + 0.75 * up + 0.35 * (fine - 0.5) + 0.35 * step(0.93, vStuff.z), 0.0, 1.0);
            vec3 f = mix(vec3(1.05, 0.045, 0.004), vec3(4.6, 0.95, 0.07), heat * heat * heat);
            c = mix(c, f * (0.55 + 0.45 * a.g), uBlaze * 0.88);
        }
        // the one who is filmed is picked out from the dark a little, along the edges
        if (uNear > 0.5) c += (base * 0.030 + 0.030 * pow(1.0 - max(dot(n, v), 0.0), 3.0)) * vec3(0.72, 0.88, 1.15) * (uLamp.x + 0.9 * uTorch * step(0.01, uHead.w));
    }
    if (uNear < 0.5) c = airTo(c, vPos);
    o = vec4(c, uNear > 0.5 ? 0.0 : off(far));
}
