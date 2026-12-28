// While the game gets ready, and before its film: night, a lighthouse, the name in stone over it.
// The lamp goes round; its beam runs over the letters behind it, comes about, and looks the eye in the face.
in vec2 vUv;
uniform sampler2D uInk;                  // the name
uniform vec4 uBox;                       // where that is: its middle and half its size, in units of the picture's half width
uniform vec2 uView;                      // half the picture, in the same units
uniform float uTurn;                     // the lamp's way: 0 at the letters, pi at the eye
uniform float uTime;
uniform float uWhite;                    // the last of it: nothing but light
uniform vec3 uMark;                      // the first letter is laid of brick: its middle, its radius; 0, it is not
uniform vec4 uCell[7];                   // each letter: from, to, how much of it stays lit, unused
out vec4 o;
const vec2 LAMP = vec2(0.0, -0.36);
const float WALL = 0.42;                 // the letters are so far behind the lamp
float grain(vec2 p) {
    vec2 i = floor(p), f = p - i;
    f = f * f * (3.0 - 2.0 * f);
    ivec2 c = ivec2(i) + 512;
    return mix(mix(hash2(c), hash2(c + ivec2(1, 0)), f.x), mix(hash2(c + ivec2(0, 1)), hash2(c + ivec2(1, 1)), f.x), f.y);
}
// the letter of brick: how much of it there is here; which brick, a little lamp in its middle
vec2 brick(vec2 p) {
    vec2 q = (p - uMark.xy) / uMark.z;
    float l = length(q), g = atan(q.y, q.x);
    g = g < 0.0 ? g + 6.2831853 : g;
    float k = (g - 0.733) / 4.817 * 7.0, i = floor(k), f = fract(k);
    float e = 2.2 / (float(textureSize(uInk, 0).x) * 0.5 * uMark.z);
    if (l < 0.30) return vec2(smoothstep(0.24 + e, 0.24, l), 9.0);
    if (i < 0.0 || i > 6.0) return vec2(0.0);
    float gap = min(f, 1.0 - f) * 0.688 * l - 0.016;
    return vec2(smoothstep(0.0, e, gap) * smoothstep(1.0 + e, 1.0, l) * smoothstep(0.505 - e, 0.505, l), i);
}
bool first(vec2 p) { return uMark.z > 0.0 && p.x < uMark.x + uMark.z * 0.86 && abs(p.y - uMark.y) < uMark.z * 1.3; }
float ink(vec2 p) {
    if (first(p)) return brick(p).x;
    vec2 q = (p - uBox.xy) / uBox.zw * vec2(0.5, -0.5) + 0.5;
    if (q.x <= 0.0 || q.x >= 1.0 || q.y <= 0.0 || q.y >= 1.0) return 0.0;
    return texture(uInk, q).r;
}
float off(float a, float b) { float d = a - b; return abs(d - 6.2831853 * floor(d / 6.2831853 + 0.5)); }
float box(vec2 p, vec2 b) { vec2 d = abs(p) - b; return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0); }
void main() {
    vec2 p = (vUv * 2.0 - 1.0) * uView;
    float e = 1.0 / float(textureSize(uInk, 0).x) * 2.0;
    float s = sin(uTurn), c = cos(uTurn), eye = exp(-pow(off(uTurn, 3.14159) / 0.24, 2.0)), toward = smoothstep(-0.15, 1.0, -c);
    vec3 warm = vec3(1.0, 0.90, 0.68);
    float sea = LAMP.y - 0.52;
    // the night: a little less dark low down
    vec3 col = mix(vec3(0.010, 0.017, 0.028), vec3(0.002, 0.004, 0.009), smoothstep(sea, sea + 1.5, p.y));
    if (p.y > sea) {
        vec2 g = p * 26.0, i = floor(g);
        float h = hash2(ivec2(i) + 700);
        col += vec3(0.75, 0.85, 1.0) * smoothstep(0.06, 0.0, length(fract(g) - 0.5 - 0.3 * vec2(hash2(ivec2(i) + 90) - 0.5, hash2(ivec2(i) + 40) - 0.5))) * step(0.93, h) * (0.16 + 0.14 * sin(uTime * (1.0 + 2.0 * h) + h * 60.0)) * smoothstep(sea, sea + 0.5, p.y);
    }
    // the beam in the haze: away from the eye it runs to the skyline, toward the eye it opens
    vec2 q = p - LAMP, d = normalize(vec2(s, -0.55 * c)), n = vec2(-d.y, d.x);
    float along = dot(q, d), across = dot(q, n), wide = 0.012 + max(along, 0.0) * mix(0.10, 0.62, toward);
    float haze = 0.72 + 0.56 * grain(p * 3.1 + vec2(uTime * 0.22, -uTime * 0.05));
    float beam = smoothstep(0.0, 0.03, along) * exp(-across * across / (wide * wide)) * exp(-max(along, 0.0) * mix(1.9 / (0.35 + abs(s)), 0.55, toward)) * haze;
    vec3 light = warm * beam * mix(0.42, 0.30, toward);
    // the letters: stone, in the dark but for what the beam has shown
    float a = ink(p);
    if (a > 0.003) {
        float stays = 0.0;
        for (int k = 0; k < 7; k++) stays = max(stays, uCell[k].z * smoothstep(uCell[k].x - 0.012, uCell[k].x + 0.004, p.x) * smoothstep(uCell[k].y + 0.012, uCell[k].y - 0.004, p.x));
        float now = c > 0.0 ? exp(-pow(off(uTurn, atan(p.x, WALL)) / 0.30, 2.0)) : 0.0;
        vec2 r = vec2(ink(p - vec2(e * 2.0, 0.0)) - ink(p + vec2(e * 2.0, 0.0)), ink(p - vec2(0.0, e * 2.0)) - ink(p + vec2(0.0, e * 2.0)));
        r += 0.7 * vec2(ink(p - vec2(e * 5.0, 0.0)) - ink(p + vec2(e * 5.0, 0.0)), ink(p - vec2(0.0, e * 5.0)) - ink(p + vec2(0.0, e * 5.0)));
        // cut in relief: the edge toward the lamp catches it
        vec2 to = normalize(LAMP - p);
        float edge = dot(-r, to), stone = 0.70 + 0.22 * grain(p * 58.0) + 0.16 * grain(p * 150.0) - 0.10 * step(0.80, grain(p * 34.0 + 9.0));
        vec3 rock = vec3(0.86, 0.76, 0.60) * stone;
        if (first(p)) {
            float i = brick(p).y, l = length(p - uMark.xy) / uMark.z;
            bool grey = i == 0.0 || i == 3.0 || i == 6.0;
            rock = (grey ? vec3(0.80, 0.74, 0.64) : vec3(0.74, 0.25, 0.13) * (0.9 + 0.2 * mod(i, 2.0))) * stone * (1.55 - 0.55 * smoothstep(0.5, 1.0, l));
            edge = edge * 0.45 + 0.25;
            if (i == 9.0) { rock = vec3(1.0, 0.72, 0.28) * 1.5; edge = 0.4; }
        }
        float bright = max(1.45 * now, 0.44 * stays);
        col = mix(col, rock * (0.035 + bright * (0.70 + 0.62 * edge)) + warm * now * 0.12, a);
    }
    col += light * (1.0 - 0.35 * a);
    // the sea under it: what light there is, broken by the small waves
    if (p.y < sea) {
        // long low waves, larger the nearer
        float deep = sea - p.y, far = log(0.035 + deep);
        float w = grain(vec2(p.x * 5.0 / (0.12 + deep) + 3.0 * sin(far * 2.0), far * 21.0 + uTime * 1.1)), w2 = grain(vec2(p.x * 12.0 / (0.14 + deep) - uTime * 0.3, far * 39.0 + uTime * 1.9));
        float wave = smoothstep(0.50, 0.86, 0.55 * w + 0.5 * w2);
        float path = exp(-pow(p.x / (0.05 + 0.34 * deep), 2.0)) * (0.16 + 0.9 * eye) + exp(-pow((p.x - 0.55 * s) / (0.12 + 0.5 * deep), 2.0)) * 0.20 * (1.0 - toward * 0.6);
        col = vec3(0.003, 0.008, 0.013) + warm * wave * path * exp(-deep * 1.5);
        col += vec3(0.020, 0.030, 0.036) * exp(-deep * 26.0);
    }
    // the tower on its rock, black against it
    vec2 t = p - vec2(LAMP.x, sea);
    float up = t.y / (LAMP.y - sea), half0 = mix(0.054, 0.034, clamp(up, 0.0, 1.0));
    float tower = max(abs(t.x) - half0, max(-t.y, t.y - (LAMP.y - sea) + 0.034));
    float top = LAMP.y - sea;
    tower = min(tower, box(t - vec2(0.0, top - 0.036), vec2(0.052, 0.006)));
    float room = box(t - vec2(0.0, top), vec2(0.026, 0.028));
    tower = min(tower, max(length((t - vec2(0.0, top + 0.028)) * vec2(1.0, 0.95)) - 0.034, top + 0.028 - t.y));
    tower = min(tower, box(t - vec2(0.0, top + 0.072), vec2(0.0022, 0.016)));
    float rock = t.y + 0.012 - 0.085 * exp(-pow(t.x / 0.17, 2.0)) * (0.75 + 0.5 * grain(vec2(t.x * 21.0, 3.0))) - 0.030 * exp(-pow((t.x + 0.17) / 0.09, 2.0));
    float px = 1.2 * uView.x * 2.0 / 1100.0;
    float solid = max(smoothstep(px, -px, tower), smoothstep(px, -px, rock) * step(-0.02, t.y));
    // white bands on it, only just to be seen
    float band = step(0.5, fract(up * 2.5)) * 0.5 + 0.5;
    col = mix(col, vec3(0.012, 0.014, 0.018) * band + warm * 0.05 * smoothstep(0.10, 0.0, abs(up - 1.0)) , solid);
    float bars = 0.55 + 0.45 * smoothstep(0.0015, 0.004, abs(fract(t.x / 0.0174 + 0.5) - 0.5) * 0.0174);
    col = mix(col, warm * (0.75 + 1.6 * eye) * bars, smoothstep(px, -px, room));
    // the lamp itself; and when it looks this way
    float l = length(q);
    col += warm * (0.0045 / (l * l + 0.010)) * (0.35 + 2.4 * eye) + warm * eye * 0.55 * exp(-l * 1.7);
    float star = max(exp(-abs(q.y) * 90.0) * exp(-abs(q.x) * 2.4), exp(-abs(q.x) * 120.0) * exp(-abs(q.y) * 3.4));
    col += warm * star * eye * 0.8;
    // no steps in the dark
    col = pow(max(col, 0.0), vec3(1.0 / 1.5)) + (hash2(ivec2(gl_FragCoord.xy)) - 0.5) / 160.0;
    float w = uWhite * uWhite * (3.0 - 2.0 * uWhite), near = exp(-l * mix(5.0, 0.0, w));
    o = vec4(mix(col, vec3(1.0, 0.99, 0.96), clamp(w * 1.35 * near + (w - 0.6) * 2.5 * step(0.6, w), 0.0, 1.0)), 1.0);
}
