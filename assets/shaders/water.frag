in highp vec3 vPos;
in highp vec2 vFlat;
in vec4 vWave;
uniform sampler2D uRipple;
uniform sampler2D uMirror;               // the place upside down in the water
uniform sampler2D uTrail;
uniform vec4 uTrailAt;
uniform vec2 uSize;                      // of the picture being drawn
uniform float uMirrored;
uniform float uRough;                    // how ruffled the wind has it
uniform vec3 uDeepCol;
uniform vec4 uFall;                      // where the falling water strikes: x, z, how wide, spare
out vec4 o;

uniform highp mat4 uHullAt;              // the machine: where it floats and how it lies
uniform float uHull;                     // how far over its sides water is still kept out; under 0, there is none
uniform highp vec4 uPup;                 // a small one that swims: x, z, its stroke, how much of it swims
void main() {
    highp vec3 m = vPos - uHullAt[3].xyz;
    if (uHull > 0.0 && dot(m, m) < 6.0) {
        // in the machine's own measures: between the black bands, over the deck, and not a hand's breadth further
        m = m * mat3(uHullAt);
        float along = (1.28 - m.z) / 3.10;
        if (along > 0.0 && along < 1.0) {
            float nose = pow(max((along - 0.35) / 0.65, 0.0), 2.3), wide = 0.60 * (0.94 + 0.06 * along) * sqrt(max(0.0, 1.0 - nose * nose * 0.985)), over = m.y - 0.58 - 0.09 * nose;
            if (abs(m.x) < wide && over > 0.0 && over < uHull) discard;
        }
    }
    highp vec2 q = vPos.xz;
    vec2 b = bed(q);
    float depth = vPos.y - b.r;
    if (depth < -0.02) discard;
    highp vec3 e = uEye - vPos;
    float far = length(e);
    vec3 v = e / far;

    // how it leans: the long waves, the small ones at three sizes
    vec2 lean = vWave.xy;
    float calm = mix(0.30, 1.0, smoothstep(0.05, 2.0, depth));
    float gust = 0.55 + 0.9 * vnoise2(q * 0.017 + uTime * 0.05) * (0.6 + 0.8 * vnoise2(q * 0.09 - uTime * 0.1));
    vec4 r1 = texture(uRipple, q / 17.0), r2 = texture(uRipple, mat2(0.8, 0.6, -0.6, 0.8) * q / 5.3 + 0.3), r3 = texture(uRipple, mat2(0.6, -0.8, 0.8, 0.6) * q / 61.0);
    vec2 small = r1.xy + mat2(0.8, -0.6, 0.6, 0.8) * r2.xy * 0.75 + mat2(0.6, 0.8, -0.8, 0.6) * r3.xy * 0.55;
    lean += small * uRough * gust * calm;
    vec2 trail = vec2(0.0);
    vec2 t = (q - uTrailAt.xy) / uTrailAt.z + 0.5;
    if (all(greaterThan(t, vec2(0.01))) && all(lessThan(t, vec2(0.99)))) {
        float px = 1.0 / float(textureSize(uTrail, 0).x);
        trail.x = textureLod(uTrail, t, 0.0).r;
        lean += vec2(textureLod(uTrail, t + vec2(px * 2.0, 0.0), 0.0).r - textureLod(uTrail, t - vec2(px * 2.0, 0.0), 0.0).r,
                     textureLod(uTrail, t + vec2(0.0, px * 2.0), 0.0).r - textureLod(uTrail, t - vec2(0.0, px * 2.0), 0.0).r) * 0.35;
    }
    float froth = 0.0;
    highp vec2 pq = q - uPup.xy;
    if (uPup.w > 0.01 && dot(pq, pq) < 12.0) {
        // rings going out from it, froth close about it
        float pd = length(pq), beat = 0.5 + 0.5 * sin(uTime * uPup.z * 2.0);
        lean += pq / max(pd, 0.05) * sin(pd * 11.0 - uTime * uPup.z) * smoothstep(0.1, 0.35, pd) * exp(-pd * 1.15) * 0.42 * uPup.w;
        float torn = vnoise2(pq * 7.0 + vec2(uTime * 0.9, -uTime * 0.7));
        froth = uPup.w * (smoothstep(0.66 + 0.10 * beat, 0.12, pd + 0.34 * torn) * (0.42 + 0.50 * torn) + 0.55 * smoothstep(0.35, 1.0, sin(pd * 11.0 - uTime * uPup.z)) * smoothstep(1.5, 0.4, pd) * torn);
    }
    vec3 n = normalize(vec3(-lean.x, 1.0, -lean.y));
    // a wave's far side is not seen: what leans away is turned to the eye
    float nv = dot(n, v);
    if (nv < 0.02) { n = normalize(n + v * (0.02 - nv)); nv = 0.02; }
    float f = 0.02 + 0.98 * pow(1.0 - nv, 5.0) / (1.0 + 3.0 * uRough * uRough * 0.2);
    f *= smoothstep(0.0, 0.10, depth) * 0.85 + 0.15;

    // what it mirrors: the sky, and what stands on the shore
    vec3 rd = reflect(-v, n);
    rd.y = abs(rd.y) + 0.01;
    float blur = clamp(log2(1.0 + far * 0.012), 0.0, 3.5);
    vec3 back = skyAt(normalize(rd), blur);
    if (uMirrored > 0.5) {
        vec2 s = gl_FragCoord.xy / uSize;
        s += vec2(lean.x, -abs(lean.y) * 0.6 - lean.y * 0.4) * vec2(0.16, 0.22) * smoothstep(0.0, 14.0, far);
        s.y += vWave.w * 0.6 / (far + 4.0);
        vec4 m = textureLod(uMirror, clamp(s, 0.002, 0.998), 0.0);
        back = mix(back, m.rgb / max(m.a, 0.001), clamp(m.a, 0.0, 1.0));
    }
    // a shadow on moving water has no edge to be seen: one look for each
    float sun = lit(uShadow, uShadowMat * vec4(vPos + vec3(0.0, 0.09, 0.0), 1.0), 1.0 / 4096.0, 0.0006, 0.0);
    if (sun > 0.0 && far < 9.0) sun *= lit(uClose, uCloseMat * vec4(vPos, 1.0), 1.0 / 1024.0, 0.0012, 1.0);

    // what is under it: the sand, the light dancing on it, dimmed on its way down and back
    vec3 way = refract(-v, n, 0.75);
    float path = depth / max(-way.y, 0.25);
    vec3 dim = vec3(0.52, 0.105, 0.085);
    vec2 on = q + way.xz * path * smoothstep(0.0, 0.4, depth);
    vec3 below = uDeepCol;
    vec3 amb = skyAt(vec3(0.0, 1.0, 0.0), uSkyLod - 2.0);
    if (depth < 14.0) {
        vec3 sand = lin(texture(uStuff, vec3(on / 2.4, 0.0)).rgb) * vec3(0.46, 0.42, 0.38);
        float c1 = texture(uRipple, on / 6.1 + 0.2).z, c2 = texture(uRipple, on.yx / 4.3).z;
        float dance = pow(clamp(1.0 - abs(c1 + c2) * 12.0, 0.0, 1.0), 3.0) * smoothstep(0.1, 0.8, depth) * exp(-depth * 0.25);
        vec3 light = amb + uSunCol * sun * max(uSun.y, 0.12) * (0.8 + 2.6 * dance);
        // dark patches of weed and rock further out
        if (depth > 1.2) sand = mix(sand, vec3(0.025, 0.04, 0.02), smoothstep(0.52, 0.68, vnoise2(on * 0.06 + 3.0)) * smoothstep(1.2, 3.0, depth) * 0.85);
        vec3 sc = exp(-dim * (path + depth));
        below = sand * light * sc + uDeepCol * (1.0 - sc);
    }
    // the light through a crest: green, brightest looking at the sun
    float crest = clamp(vWave.w * 0.9 + 0.25 + small.y * 0.25, 0.0, 1.5);
    float glow = pow(max(dot(-v, normalize(vec3(uSun.x, 0.05, uSun.z))), 0.0), 3.0);
    float slope = clamp(1.0 - n.y, 0.0, 0.5) * 2.0;
    below += vec3(0.025, 0.21, 0.165) * uSunCol * sun * crest * (0.035 + 0.55 * glow * (0.25 + 2.0 * slope)) * smoothstep(0.2, 1.5, depth);
    below += vec3(0.01, 0.075, 0.07) * amb * crest * 0.5 * smoothstep(0.2, 1.5, depth);

    vec3 c = below * (1.0 - f) + back * f;
    // the sun's road on it
    vec3 h = normalize(uSun + v);
    float a = 0.045 + 0.05 * uRough * 0.5 + min(far * 0.0007, 0.12);
    float gl = ggx(max(dot(n, h), 0.0), a) * (0.02 + 0.98 * pow(1.0 - max(dot(v, h), 0.0), 5.0)) * 0.25 / max(nv, 0.12);
    c += uSunCol * min(gl * 3.0, 55.0) * sun * calm;

    // foam: on breaking crests, in the wake, where it runs up the sand and against the rock
    float white = smoothstep(0.42, 1.0, vWave.z * 1.15 + small.x * 0.12) * 0.95 * smoothstep(0.6, 3.0, depth);
    if (b.g < 46.0) {
        vec2 s = surf(vFlat, b.g, uTime);
        float front = smoothstep(0.0, 0.05, s.x) * exp(-s.x * 3.6) * smoothstep(0.10, 0.42, s.y);
        white = max(white, front * 1.15);
        float lace = smoothstep(9.0, 0.0, b.g) * (0.30 + 0.45 * exp(-s.x * 2.0));
        white = max(white, lace);
        white = max(white, smoothstep(0.16, 0.02, depth) * 0.75);
    }
    // the swell bursting at a cliff's foot
    float cliff = clamp((-b.r - 1.2) / max(b.g, 0.3) * 0.22, 0.0, 1.0) * smoothstep(9.0, 1.0, b.g);
    white = max(white, cliff * (0.75 + 0.5 * sin(uTime * 0.9 + q.x * 0.21 + q.y * 0.17)));
    float under = distance(q, uFall.xy);
    white = max(white, smoothstep(uFall.z * 2.6, uFall.z * 0.5, under + 3.0 * vnoise2(q * 0.4 + uTime * 0.3)) * 1.1);
    white = max(max(white, trail.x), froth);
    c += lampsOn(vPos, n, v, vec3(0.0), 0.22, 0.03) * calm;
    if (white > 0.004) {
    vec2 fuv = vFlat + small * 0.4;
    float web = texture(uStuff, vec3(fuv / 5.0, 10.0)).r * 0.6 + texture(uStuff, vec3(mat2(0.8, 0.6, -0.6, 0.8) * fuv / 1.9 + uTime * 0.006, 10.0)).r * 0.4;
    float foam = smoothstep(1.0 - white, 1.0 - white + 0.42, web) * smoothstep(0.0, 0.12, white);
    foam = clamp(foam, 0.0, 1.0) * 0.94;
    float fl = max(dot(normalize(n + vec3(0.0, 0.3, 0.0)), uSun), 0.0) * 0.8 + 0.22;
    vec3 fc = vec3(0.86, 0.90, 0.91) * (amb * 0.95 + uSunCol * sun * fl * 0.85) * (0.72 + 0.4 * web);
    if (foam > 0.01) fc += lampsOn(vPos, vec3(0.0, 1.0, 0.0), v, vec3(0.8), 0.95, 0.0);
    c = mix(c, fc, foam);
    }
    c = airTo(c, vPos);
    o = vec4(c, far);
}
