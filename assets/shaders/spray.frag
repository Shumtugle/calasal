in vec3 vPos;
in vec2 vUv;
flat in vec4 vHow;
out vec4 o;
void main() {
    float r = length(vUv);
    if (r > 1.0) discard;
    if (vHow.y > 3.5 && vHow.y < 4.5) {
        // a spark: a hot dot in a small glow
        o = vec4(vec3(6.0, 2.2, 0.45), vHow.x * smoothstep(1.0, 0.15, r));
        return;
    }
    if (vHow.y > 5.5) {
        // a tongue of fire: yellow at its foot, red where it tears off
        float n = vnoise2((vUv + vHow.z) * vec2(2.6, 1.6) + vec2(0.0, -vHow.w * 2.0)), k = smoothstep(0.95, 0.25, r + 0.7 * (n - 0.45));
        o = vec4(mix(vec3(5.0, 1.25, 0.12), vec3(2.4, 0.20, 0.015), clamp(vHow.w * 1.3 + r * 0.4, 0.0, 1.0)), k * vHow.x);
        return;
    }
    float a;
    vec2 q = vUv + vHow.z;
    if (vHow.y > 0.5 && vHow.y < 1.5) {
        // drops: a handful in each, sharp
        float n = vnoise2(q * 5.5) * 0.6 + vnoise2(q * 12.0) * 0.4;
        a = smoothstep(0.50 + 0.22 * vHow.w + 0.25 * r, 0.66 + 0.22 * vHow.w + 0.25 * r, n);
    } else {
        float n = vnoise2(q * 2.3) * 0.65 + vnoise2(q * 5.7) * 0.35;
        a = smoothstep(1.0, 0.1, r + 0.55 * (n - 0.5)) * (0.35 + 0.9 * n);
    }
    a *= vHow.x;
    if (a < 0.004) discard;
    vec3 v = normalize(uEye - vPos);
    float th = pow(max(dot(-v, uSun), 0.0), 6.0);
    float sun = sunAt(vPos, uSun);
    vec3 amb = skyAt(vec3(0.0, 1.0, 0.0), uSkyLod - 2.0);
    vec3 tone = vHow.y > 1.5 && vHow.y < 2.5 ? vec3(0.62, 0.50, 0.36) : vec3(0.92, 0.95, 0.97);
    vec3 c = tone * (amb + uSunCol * sun * (0.38 + (vHow.y > 1.5 && vHow.y < 2.5 ? 0.6 : 2.2) * th));
    // steam off what glows: lit from below while it is young
    if (vHow.y > 4.5 && vHow.y < 5.5) c = c * 1.5 + vec3(1.0, 0.52, 0.24) * 0.65 * (1.0 - vHow.w) * (1.0 - vHow.w);
    o = vec4(airTo(c, vPos), a);
}
