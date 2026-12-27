in vec2 vUv;
flat in vec2 vHow;
out vec4 o;
float heart(vec2 p) {
    p = vec2(abs(p.x), p.y + 0.52) * 0.92;
    if (p.y + p.x > 1.0) return sqrt(dot(p - vec2(0.25, 0.75), p - vec2(0.25, 0.75))) - 0.35355;
    vec2 a = p - vec2(0.0, 1.0), b = p - 0.5 * max(p.x + p.y, 0.0);
    return sqrt(min(dot(a, a), dot(b, b))) * sign(p.x - p.y);
}
void main() {
    float d = heart(vUv), e = fwidth(d) * 1.2, in1 = smoothstep(e, -e, d);
    vec3 c = mix(vec3(0.90, 0.10, 0.20), vec3(1.0, 0.26, 0.36), vHow.y);
    // a soft light on its shoulder, a darker edge under it
    c += vec3(0.55, 0.35, 0.35) * smoothstep(0.34, 0.0, length(vUv - vec2(-0.30, 0.30)));
    c *= 0.82 + 0.25 * smoothstep(-0.6, 0.5, vUv.y);
    float under = smoothstep(0.16, -0.05, heart(vUv + vec2(0.0, 0.07))) * 0.35;
    o = vec4(mix(vec3(0.10, 0.0, 0.03), c, in1), max(in1, under) * vHow.x);
}
