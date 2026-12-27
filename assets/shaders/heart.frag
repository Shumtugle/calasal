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
    // flat: one red to a heart, no light on it, what is behind it seen through
    float d = heart(vUv), e = fwidth(d);
    const vec3 RED[5] = vec3[5](vec3(1.0, 0.18, 0.30), vec3(0.93, 0.10, 0.20), vec3(0.80, 0.07, 0.16), vec3(1.0, 0.33, 0.42), vec3(0.90, 0.22, 0.24));
    o = vec4(RED[int(vHow.y + 0.5)], smoothstep(e, -e, d) * vHow.x);
}
