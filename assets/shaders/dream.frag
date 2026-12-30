// One dab of the street: round, a little out of round, its rim a shade darker.
in vec3 vC;
flat in vec4 vHow;
out vec4 o;
void main() {
    vec2 q = gl_PointCoord * 2.0 - 1.0;
    if (vHow.w < 0.5) q.x /= vHow.w;
    float a = atan(q.y, q.x), d = length(q) * (1.0 + 0.07 * sin(a * 3.0 + vHow.x * 20.0) + 0.05 * sin(a * 5.0 - vHow.x * 33.0));
    if (vHow.y > 2.5) {
        // the hole: nothing, and a thin violet edge to it
        float r = length(q);
        if (r > 1.0) discard;
        o = vec4(vec3(1.1, 0.35, 3.8) * smoothstep(0.70, 0.90, r) * (1.0 - smoothstep(0.92, 1.0, r)) * 2.0, 0.0);
        return;
    }
    if (d > 1.0) discard;
    vec3 c = vC * mix(1.0 - 0.22 * d * d, 0.86 + 0.30 * smoothstep(0.55, 0.95, d), vHow.z);
    o = vec4(c, 0.0);
}
