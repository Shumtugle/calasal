// A figure in seven bars, within 0..1 by 0..1.6; how lit the place is.
float bar7(vec2 p, vec2 a, vec2 b) {
    vec2 q = p - a, d = b - a;
    float t = clamp(dot(q, d) / dot(d, d), 0.0, 1.0);
    return length(q - d * t);
}
float digit(vec2 p, int n, float w) {
    p.x -= (p.y - 0.8) * 0.12;
    int m = n == 0 ? 119 : n == 1 ? 36 : n == 2 ? 93 : n == 3 ? 109 : n == 4 ? 46 : n == 5 ? 107 : n == 6 ? 123 : n == 7 ? 37 : n == 8 ? 127 : 111;
    float d = 9.0;
    const float L = 0.14, R = 0.86, B = 0.12, M = 0.8, T = 1.48, G = 0.10;
    if ((m & 1) != 0) d = min(d, bar7(p, vec2(L + G, T), vec2(R - G, T)));
    if ((m & 2) != 0) d = min(d, bar7(p, vec2(L, T - G), vec2(L, M + G)));
    if ((m & 4) != 0) d = min(d, bar7(p, vec2(R, T - G), vec2(R, M + G)));
    if ((m & 8) != 0) d = min(d, bar7(p, vec2(L + G, M), vec2(R - G, M)));
    if ((m & 16) != 0) d = min(d, bar7(p, vec2(L, M - G), vec2(L, B + G)));
    if ((m & 32) != 0) d = min(d, bar7(p, vec2(R, M - G), vec2(R, B + G)));
    if ((m & 64) != 0) d = min(d, bar7(p, vec2(L + G, B), vec2(R - G, B)));
    return 1.0 - smoothstep(w, w + 0.045, d);
}
// a whole number up to 999, its last figure ending at x = 3
float number(vec2 p, int n, float w) {
    if (p.x < 0.0 || p.x >= 3.0 || p.y < 0.0 || p.y > 1.6) return 0.0;
    int at = int(p.x), v = at == 2 ? n % 10 : at == 1 ? (n / 10) % 10 : n / 100;
    if (at == 1 && n < 10 || at == 0 && n < 100) return 0.0;
    return digit(vec2(fract(p.x) * 1.16 - 0.08, p.y), v, w);
}
