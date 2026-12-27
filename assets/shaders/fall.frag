// Falling water: sheets torn into threads, faster the lower it is.
in vec3 vPos;
in vec3 vNormal;
in vec2 vUv;                             // across it 0 to 1, seconds fallen
out vec4 o;
void main() {
#ifdef CUT
    if (cut(vPos)) discard;
#endif
    float far = distance(vPos, uEye);
    vec3 v = (uEye - vPos) / far;
    float s = vUv.y - uTime;
    float a = vnoise2(vec2(vUv.x * 17.0, s * 2.6)), b = vnoise2(vec2(vUv.x * 46.0 + 3.0, s * 4.4)), c1 = vnoise2(vec2(vUv.x * 120.0, s * 7.0));
    float w = a * 0.45 + b * 0.35 + c1 * 0.2;
    float edge = smoothstep(0.0, 0.12, vUv.x) * smoothstep(1.0, 0.88, vUv.x);
    float fall = clamp(vUv.y / 2.6, 0.0, 1.0);
    float show = smoothstep(0.62 - 0.5 * edge, 0.92 - 0.5 * edge, w + 0.12) * (0.65 + 0.35 * edge);
    vec3 n = normalize(vNormal + vec3(a - 0.5, 0.0, b - 0.5) * 1.2);
    float sun = sunAt(vPos, uSun * 6.0);
    vec3 amb = skyAt(normalize(n + vec3(0.0, 0.5, 0.0)), uSkyLod - 2.0);
    float th = pow(max(dot(-v, uSun), 0.0), 3.0);
    vec3 c = vec3(0.86, 0.91, 0.93) * (amb * 0.9 + uSunCol * sun * (0.30 + 0.55 * max(dot(n, uSun), 0.0) + 0.8 * th)) * (0.62 + 0.6 * w);
    c = mix(c * vec3(0.72, 0.88, 0.9), c, smoothstep(0.3, 0.7, w));
    o = vec4(airTo(c, vPos), clamp(show * (0.96 - 0.15 * fall), 0.0, 1.0));
}
