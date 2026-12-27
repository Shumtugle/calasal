in vec3 vPos;
in vec2 vUv;
flat in vec4 vHow;
out vec4 o;
void main() {
    float r = length(vUv);
    if (r > 1.0) discard;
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
    o = vec4(airTo(c, vPos), a);
}
