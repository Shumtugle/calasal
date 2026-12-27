const int TRAINS = 9;
uniform highp vec4 uShape[9];
uniform highp vec4 uPace[9];
uniform highp sampler2D uGround;         // the ground's height; meters out from the water's edge
uniform highp vec4 uGroundAt;
uniform float uBreak;                    // how high the waves break on the shore
vec2 bed(highp vec2 p) { return textureLod(uGround, (p - uGroundAt.xy) / uGroundAt.zw, 0.0).rg; }
float swell(float depth) {
    float t = clamp((depth - 0.2) / 6.8, 0.0, 1.0);
    return 0.12 + 0.88 * t * t * (3.0 - 2.0 * t);
}
// the waves that come in over the shallows: how far through one a place is, how tall it stands there
vec2 surf(highp vec2 p, float out1, highp float time) {
    float ph = out1 / 8.5 + time * 0.135 + 0.55 * vnoise2(p * 0.045) + 0.16 * vnoise2(p * 0.21);
    float t = fract(ph), id = floor(ph);
    float tall = 0.45 + 0.75 * hash2(ivec2(int(id), 7));
    float big = exp(-max(out1 - 5.0, 0.0) / 13.0) * smoothstep(-2.0, 5.0, out1) * tall;
    return vec2(t, big);
}
