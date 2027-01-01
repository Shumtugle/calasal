// The few round buttons and the count of frames.
in vec2 vUv;
uniform int uWhat;                       // 0 the weather, 1 the picture's quality, 2 the sound, 3 the count, 4 on foot or riding
uniform int uValue;
uniform int uTone;                       // a sign's colour: 0 that way, 1 to be touched, 2 it burns
uniform float uTurn;                     // an arrow's way
uniform float uPx;                       // half its size, in pixels
uniform float uTint;                     // how much there is of the steering wheel
uniform float uFade;                     // how much of it there is, for the one who leads
out vec4 o;
float seg(vec2 p, vec2 a, vec2 b) {
    vec2 q = p - a, d = b - a;
    return length(q - d * clamp(dot(q, d) / dot(d, d), 0.0, 1.0));
}
void main() {
    vec2 p = vUv;
    float e = 1.5 / uPx, a = 0.0;
    if (uWhat == 3) {
        vec2 q = vec2((p.x + 1.0) * 1.5, (p.y + 1.0) * 0.8);
        a = number(q, uValue, 0.07);
        float s = number(q + vec2(-0.04, 0.05), uValue, 0.12);
        o = vec4(vec3(a), max(a * 0.92, s * 0.35));
        return;
    }
    if (uWhat == 10) {
        // a ball of fire: which way, how near
        float r = length(p), n = vnoise(vec3(p * 3.2 + vec2(0.0, -uTurn * 1.9), float(uValue) * 7.0)), core = smoothstep(0.62, 0.50, r);
        vec3 c = mix(vec3(0.98, 0.30, 0.05), vec3(1.0, 0.84, 0.36), smoothstep(0.62, 0.05, length(p - vec2(-0.10, 0.12)) + 0.45 * (n - 0.5)));
        float ring = smoothstep(0.76, 0.68, r) * (1.0 - core), halo = pow(max(1.0 - r, 0.0), 1.6) * 0.75;
        o = vec4(mix(mix(vec3(1.0, 0.36, 0.06), vec3(0.10, 0.03, 0.02), ring), c, core), max(core, max(ring * 0.75, halo)));
        return;
    }
    if (uWhat == 14) {
        // a sheet of drawing paper, small: nobody's yet, one's own, another's
        vec2 q = abs(p) - vec2(0.62, 0.84);
        float d = max(q.x, q.y);
        d = max(d, (p.x + p.y) * 0.7071 - 0.76);
        float body = smoothstep(e, -e, d), line = smoothstep(0.10 + e, 0.10, abs(d + 0.10));
        float text = 0.0;
        for (int i = 0; i < 3; i++) text = max(text, smoothstep(e, 0.0, max(abs(p.x + 0.04) - 0.34, abs(p.y + 0.42 - 0.36 * float(i)) - 0.055)));
        vec3 c = uValue == 1 ? vec3(1.0, 0.80, 0.40) : vec3(0.95, 0.94, 0.90);
        o = uValue == 0 ? vec4(1.0, 0.95, 0.85, max(0.85 * line, 0.18) * body) : vec4(mix(c, vec3(0.10, 0.12, 0.14), text), body);
        return;
    }
    if (uWhat == 11) {
        // rings that spread from a spot
        float r = length(p);
        for (int i = 0; i < 2; i++) {
            float k = fract(uTurn + 0.5 * float(i));
            a = max(a, smoothstep(0.045 + e, 0.02, abs(r - mix(0.40, 0.95, k))) * (1.0 - k) * smoothstep(0.0, 0.12, k));
        }
        o = vec4(1.0, 0.88, 0.58, a * uFade);
        return;
    }
    if (uWhat == 12) {
        // all but one spot of it darker
        o = vec4(0.0, 0.008, 0.016, uFade * smoothstep(uTurn, uTurn * 2.1, length(p)));
        return;
    }
    if (uWhat == 13) {
        // a hand, one finger out
        float c = 0.970, s = 0.242;
        vec2 q = vec2(c * p.x - s * p.y, s * p.x + c * p.y);
        float f = seg(q, vec2(-0.045, 0.66), vec2(-0.045, -0.10)) - 0.135, d = f;
        float g1 = seg(q, vec2(0.200, 0.10), vec2(0.200, -0.20)) - 0.125, g2 = seg(q, vec2(0.415, 0.04), vec2(0.415, -0.22)) - 0.118, g3 = seg(q, vec2(0.605, -0.06), vec2(0.600, -0.26)) - 0.105;
        float thumb = seg(q, vec2(-0.36, -0.06), vec2(-0.16, -0.40)) - 0.115;
        vec2 b = abs(q - vec2(0.235, -0.36)) - vec2(0.245, 0.14);
        float palm = length(max(b, 0.0)) + min(max(b.x, b.y), 0.0) - 0.20;
        d = min(min(min(d, g1), min(g2, g3)), min(thumb, palm));
        float body = smoothstep(e, -e, d);
        // the seams between the fingers
        float seams = 0.0;
        for (int i = 0; i < 3; i++) seams = max(seams, 0.55 * smoothstep(0.024, 0.008, abs(q.x - (i == 0 ? 0.090 : i == 1 ? 0.308 : 0.510))) * smoothstep(-0.24, -0.18, q.y) * smoothstep(i == 0 ? 0.30 : 0.18, i == 0 ? 0.16 : 0.06, q.y));
        float edge = smoothstep(-0.055, -0.035, d), shade = smoothstep(0.16, 0.0, d) * 0.45;
        vec3 skin = mix(vec3(0.99, 0.95, 0.86), vec3(0.86, 0.78, 0.66), smoothstep(0.1, -0.7, q.y) * 0.8);
        // pressed, the end of the finger is warm
        skin = mix(skin, vec3(1.0, 0.66, 0.42), uTurn * 0.75 * smoothstep(0.26, 0.05, length(q - vec2(-0.045, 0.66))));
        vec3 col = mix(skin, vec3(0.10, 0.08, 0.07), max(edge * body, seams));
        o = vec4(mix(vec3(0.0), col, body), max(body, shade) * uFade);
        return;
    }
    if (uWhat == 7) {
        // an arrow at the edge: that way
        float c = cos(uTurn), s = sin(uTurn);
        vec2 q = vec2(c * p.x + s * p.y, -s * p.x + c * p.y);
        float d = min(seg(q, vec2(0.62, 0.0), vec2(0.10, 0.44)), seg(q, vec2(0.62, 0.0), vec2(0.10, -0.44))) - 0.10;
        a = smoothstep(e, 0.0, d);
        o = vec4(mix(vec3(0.0), vec3(1.0, 0.86, 0.55), a), max(a, 0.35 * smoothstep(0.16, 0.0, d)));
        return;
    }
    if (uWhat == 20) {
        // a steering wheel of thin tubes of light: the rim, three spokes, the hub; a white mark where its top is
        float c = cos(uTurn), s = sin(uTurn), rr = length(p);
        vec2 q = vec2(p.x * c - p.y * s, p.x * s + p.y * c);
        float ring = abs(rr - 0.80) - 0.055, sp = min(min(seg(q, vec2(0.0), vec2(-0.78, 0.02)), seg(q, vec2(0.0), vec2(0.78, 0.02))) - 0.038, seg(q, vec2(0.0), vec2(0.0, -0.78)) - 0.042);
        float d = min(min(ring, sp), rr - 0.11), px = 1.6 / uPx;
        vec3 free = mix(vec3(1.0, 0.36, 0.78), vec3(0.34, 0.92, 0.94), clamp(0.5 - 0.7 * dot(p, vec2(0.7071, -0.7071)), 0.0, 1.0));
        vec3 col = uValue == 2 ? vec3(0.42, 1.0, 0.50) : uValue == 3 ? vec3(1.0, 0.42, 0.32) : free;
        float edge = smoothstep(px, 0.0, abs(d) - 0.0065), glow = 0.42 * exp(-max(d, 0.0) / 0.030) * step(-0.012, d) + 0.30 * exp(-max(-d, 0.0) / 0.022) * step(d, 0.0), pane = smoothstep(px, 0.0, d);
        vec2 m = abs(q - vec2(0.0, 0.80)) - vec2(0.032, 0.060);
        float mark = smoothstep(px, 0.0, max(m.x, m.y));
        float al = max(max(edge * 0.95, glow), pane * 0.16);
        vec3 lit = mix(col, vec3(1.0), 0.30 * edge);
        o = vec4(mix(lit, mix(col, vec3(1.0), 0.75), mark), max(al, mark) * uTint * 0.80);
        return;
    }
    float r = length(p);
    if (r > 1.0) discard;
    float glass = 0.30 * smoothstep(1.0, 1.0 - e, r), rim = smoothstep(e * 1.6, 0.0, abs(r - 0.93));
    if (uWhat == 0) {
        if (uValue == 0) {
            // a low sun on the water's line
            float s = max(smoothstep(0.30 + e, 0.30, length(p - vec2(0.0, 0.0))) * step(-0.02, p.y), 0.0);
            for (int i = 1; i < 6; i++) {
                float t = 3.14159 * float(i) / 6.0;
                vec2 d = vec2(cos(t), sin(t));
                s = max(s, smoothstep(0.045 + e, 0.045, seg(p, d * 0.43, d * 0.58)));
            }
            s = max(s, smoothstep(0.045 + e, 0.045, seg(p, vec2(-0.55, -0.14), vec2(0.55, -0.14))));
            s = max(s, smoothstep(0.045 + e, 0.045, seg(p, vec2(-0.32, -0.32), vec2(0.32, -0.32))));
            a = s;
        } else if (uValue == 1) {
            float s = smoothstep(0.27 + e, 0.27, r);
            for (int i = 0; i < 8; i++) {
                float t = 3.14159 * float(i) / 4.0;
                vec2 d = vec2(cos(t), sin(t));
                s = max(s, smoothstep(0.045 + e, 0.045, seg(p, d * 0.42, d * 0.58)));
            }
            a = s;
        } else if (uValue == 3) {
            // a young moon and two stars
            a = smoothstep(0.42 + e, 0.42, length(p - vec2(-0.04, -0.02))) * smoothstep(0.36, 0.36 + e, length(p - vec2(0.15, 0.10)));
            for (int i = 0; i < 2; i++) {
                vec2 q = abs(p - (i == 0 ? vec2(0.24, 0.20) : vec2(0.40, -0.16)));
                a = max(a, smoothstep(e, 0.0, pow(pow(q.x, 0.6) + pow(q.y, 0.6), 1.667) - (i == 0 ? 0.17 : 0.11)));
            }
        } else {
            float d = min(min(length(p - vec2(-0.24, 0.12)) - 0.20, length(p - vec2(0.06, 0.22)) - 0.27), length(p - vec2(0.32, 0.08)) - 0.17);
            d = min(d, seg(p, vec2(-0.24, 0.03), vec2(0.32, 0.03)) - 0.11);
            a = smoothstep(e, 0.0, d);
            for (int i = 0; i < 3; i++) {
                float x = float(i) * 0.24 - 0.2;
                a = max(a, smoothstep(0.04 + e, 0.04, seg(p, vec2(x, -0.22), vec2(x - 0.10, -0.48))));
            }
        }
    } else if (uWhat == 4) {
        float d;
        if (uValue == 0) {
            // one walking
            d = length(p - vec2(0.06, 0.42)) - 0.12;
            d = min(d, seg(p, vec2(0.03, 0.18), vec2(-0.03, -0.10)) - 0.085);
            d = min(d, min(seg(p, vec2(-0.03, -0.10), vec2(0.17, -0.27)), seg(p, vec2(0.17, -0.27), vec2(0.13, -0.52))) - 0.05);
            d = min(d, min(seg(p, vec2(-0.03, -0.10), vec2(-0.08, -0.31)), seg(p, vec2(-0.08, -0.31), vec2(-0.27, -0.48))) - 0.05);
            d = min(d, min(seg(p, vec2(0.05, 0.17), vec2(0.25, 0.00)), seg(p, vec2(0.02, 0.17), vec2(-0.21, 0.02))) - 0.04);
        } else {
            // a bar with its two grips
            d = min(seg(p, vec2(-0.30, 0.16), vec2(-0.12, -0.02)), seg(p, vec2(0.30, 0.16), vec2(0.12, -0.02))) - 0.05;
            d = min(d, min(seg(p, vec2(-0.50, 0.16), vec2(-0.30, 0.16)), seg(p, vec2(0.50, 0.16), vec2(0.30, 0.16))) - 0.075);
            d = min(d, min(seg(p, vec2(-0.12, -0.02), vec2(0.12, -0.02)) - 0.05, max(abs(length(p - vec2(0.0, -0.30)) - 0.15) - 0.05, -1.0)));
        }
        if (uValue == 3) {
            // from where it is seen: an eye
            vec2 q = vec2(p.x, abs(p.y));
            d = abs(length(q - vec2(0.0, -0.36)) - 0.62) - 0.045;
            d = max(d, -q.y);
            d = min(d, length(p) - 0.14);
        }
        a = smoothstep(e, 0.0, d) * (uValue == 2 ? 0.3 : 1.0);
    } else if (uWhat == 9) {
        // a compass: marks round it, the needle's red half to the north
        float c = cos(uTurn), s = sin(uTurn);
        vec2 q = vec2(p.x * c - p.y * s, p.x * s + p.y * c);
        float round = atan(q.x, q.y) / 0.7853982, off = abs(round - floor(round + 0.5)) * 0.7853982 * r;
        float big = step(0.5, fract(floor(round + 0.5) * 0.5)) < 0.5 ? 1.0 : 0.0;
        a = smoothstep(e, 0.0, max(off - 0.028, abs(r - 0.76) - mix(0.035, 0.085, big)));
        float d = (abs(q.x) / 0.17 + abs(q.y) / 0.60 - 1.0) * 0.16, needle = smoothstep(e, 0.0, d);
        float hub = smoothstep(e, 0.0, r - 0.055);
        vec3 col = q.y > 0.0 ? vec3(0.96, 0.30, 0.22) : vec3(0.95, 0.93, 0.88);
        col *= q.x > 0.0 ? 0.80 : 1.0;
        vec3 whole = mix(vec3(max(a * 0.85, rim)), col, needle);
        whole = mix(whole, vec3(0.12), hub);
        o = vec4(mix(vec3(0.0), whole, max(max(a, rim), needle)), max(glass, max(max(a * 0.85, rim * 0.6), needle)));
        return;
    } else if (uWhat == 8) {
        // two bars: all stands still
        a = smoothstep(e, 0.0, max(abs(abs(p.x) - 0.17) - 0.075, abs(p.y) - 0.33));
    } else if (uWhat == 5 && uValue == 0) {
        // past it: two heads of an arrow and a bar
        for (int i = 0; i < 2; i++) {
            float x = -0.40 + 0.34 * float(i);
            vec2 q = p - vec2(x, 0.0);
            a = max(a, smoothstep(e, 0.0, max(-q.x, max(abs(q.y) - 0.32 + q.x * 0.94, q.x - 0.34))));
        }
        a = max(a, smoothstep(e, 0.0, max(abs(p.x - 0.36) - 0.05, abs(p.y) - 0.30)));
    } else if (uWhat == 5 || uWhat == 6) {
        if (uValue == 3 && uWhat == 6) {
            // a ladder: two rails, four rungs
            float d = seg(vec2(abs(p.x), p.y), vec2(0.23, -0.52), vec2(0.23, 0.52)) - 0.055;
            for (int i = 0; i < 4; i++) d = min(d, seg(vec2(abs(p.x), p.y), vec2(0.0, -0.345 + 0.23 * float(i)), vec2(0.23, -0.345 + 0.23 * float(i))) - 0.04);
            a = smoothstep(e, 0.0, d);
        } else if ((uValue == 10 || uValue == 13 || uValue == 14) && uWhat == 6) {
            // a board off a brow: a slip with a chip on it, a spark over it while it is alight
            float d = max(abs(p.x) - 0.44, abs(p.y + 0.10) - 0.19);
            d = abs(d) - 0.035;
            d = min(d, max(abs(p.x - 0.22) - 0.085, abs(p.y + 0.10) - 0.085));
            for (int i = 0; i < 2; i++) d = min(d, max(abs(p.x + 0.14) - 0.17, abs(p.y + 0.04 + 0.12 * float(i)) - 0.022));
            if (uValue != 14) {
                vec2 q = p - vec2(-0.02, 0.36);
                d = min(d, abs(q.x) * 1.6 + abs(q.y) - 0.19);
            }
            a = smoothstep(e, 0.0, d) * (uValue == 14 ? 0.40 : 1.0);
        } else if (uValue == 11 && uWhat == 6) {
            // the mallet, aslant
            vec2 q = vec2(p.x * 0.7071 + p.y * 0.7071, -p.x * 0.7071 + p.y * 0.7071);
            float d = max(abs(q.y - 0.20) - 0.165, abs(q.x) - 0.33);
            d = max(d, -max(abs(abs(q.x) - 0.20) - 0.022, abs(q.y - 0.20) - 0.2));
            d = min(d, max(abs(q.x) - 0.052, abs(q.y + 0.22) - 0.27));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 12 && uWhat == 6) {
            // once more: a ring with an arrow's head
            float l = length(p), g = atan(p.y, p.x);
            float d = max(abs(l - 0.34) - 0.055, 0.34 - abs(g - 0.9));
            vec2 q = p - vec2(0.34 * cos(0.62), 0.34 * sin(0.62));
            d = min(d, max(abs(q.x * 0.79 - q.y * 0.61) - 0.02 + 0.0, abs(q.x * 0.61 + q.y * 0.79) - 0.02));
            d = min(d, max(dot(q, vec2(0.82, -0.57)) - 0.13, max(dot(q, vec2(-0.90, -0.43)) - 0.10, dot(q, vec2(0.08, 0.99)) - 0.10)));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 16 && uWhat == 6) {
            // a sheet of drawing paper, its corner turned down
            vec2 q = abs(p) - vec2(0.31, 0.41);
            float d = max(max(q.x, q.y), (p.x + p.y) * 0.7071 - 0.36);
            d = abs(d + 0.035) - 0.035;
            for (int i = 0; i < 3; i++) d = min(d, max(abs(p.x + 0.02) - 0.17, abs(p.y + 0.22 - 0.17 * float(i)) - 0.026));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 31 && uWhat == 6) {
            // a bell, swung about where it hangs, its tongue a little behind it
            vec2 q = p - vec2(0.0, 0.46);
            float c = cos(uTurn), s = sin(uTurn), c2 = cos(uTurn * 0.4), s2 = sin(uTurn * 0.4);
            vec2 t = vec2(q.x * c2 - q.y * s2, q.x * s2 + q.y * c2);
            q = vec2(q.x * c - q.y * s, q.x * s + q.y * c);
            float y = clamp((-q.y - 0.06) / 0.66, 0.0, 1.0), wide = 0.13 + 0.14 * smoothstep(0.0, 0.22, y) + 0.14 * y * y * y;
            float d = max(abs(q.x) - wide, abs(q.y + 0.39) - 0.33);
            d = min(d, max(abs(q.x) - 0.43, abs(q.y + 0.72) - 0.045));
            d = min(d, abs(length(q - vec2(0.0, -0.02)) - 0.065) - 0.028);
            d = min(d, length(t - vec2(0.0, -0.84)) - 0.085);
            a = smoothstep(e, 0.0, d - 0.01);
        } else if (uValue == 30 && uWhat == 6) {
            // an edge, a bit of tile over it, two strokes of a fall
            float d = max(abs(p.x + 0.26) - 0.24, abs(p.y + 0.02) - 0.055);
            vec2 q = mat2(0.88, -0.47, 0.47, 0.88) * (p - vec2(0.20, 0.24));
            d = min(d, max(abs(q.x) - 0.145, abs(q.y) - 0.085));
            d = min(d, max(abs(p.x - 0.13) - 0.028, abs(p.y + 0.24) - 0.17));
            d = min(d, max(abs(p.x - 0.29) - 0.028, abs(p.y + 0.16) - 0.13));
            a = smoothstep(e, 0.0, d - 0.01);
        } else if (uValue == 29 && uWhat == 6) {
            // a folder, a tab on its back board, a string round it
            float d = max(abs(p.x) - 0.44, abs(p.y + 0.04) - 0.29);
            d = min(d, max(abs(p.x + 0.24) - 0.17, abs(p.y - 0.29) - 0.075));
            d = max(d, 0.024 - abs(p.y - 0.10));
            d = max(d, 0.020 - abs(p.x - 0.20));
            a = smoothstep(e, 0.0, d - 0.01);
        } else if (uValue == 17 && uWhat == 6) {
            // the town's shield, three towers over it
            float side = 0.36 * sqrt(clamp((p.y + 0.52) / 0.42, 0.0, 1.0));
            float d = max(abs(p.x) - side, max(p.y - 0.22, -p.y - 0.52));
            d = abs(d + 0.035) - 0.035;
            for (int i = -1; i <= 1; i++) d = min(d, max(abs(p.x - 0.25 * float(i)) - 0.075, max(0.27 - p.y, p.y - 0.42 - (i == 0 ? 0.07 : 0.0))));
            float l = length(p - vec2(0.0, -0.10)), g = atan(p.y + 0.10, p.x);
            d = min(d, max(abs(l - 0.135) - 0.035, 0.7 - abs(g)));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 19 && uWhat == 6) {
            // a steering wheel
            float l = length(p), d = abs(l - 0.43) - 0.065;
            d = min(d, l - 0.13);
            d = min(d, max(abs(p.y) - 0.055, l - 0.42));
            d = min(d, max(max(abs(p.x) - 0.055, l - 0.42), p.y));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 32 && uWhat == 6) {
            // a lyre: two horns that bend out and in, a bar across, strings, a foot
            vec2 q = vec2(abs(p.x), p.y);
            float d = seg(q, vec2(0.08, -0.34), vec2(0.27, -0.20)) - 0.050;
            d = min(d, seg(q, vec2(0.27, -0.20), vec2(0.34, 0.02)) - 0.050);
            d = min(d, seg(q, vec2(0.34, 0.02), vec2(0.24, 0.24)) - 0.047);
            d = min(d, seg(q, vec2(0.24, 0.24), vec2(0.34, 0.46)) - 0.044);
            d = min(d, max(q.x - 0.30, abs(p.y - 0.25) - 0.036));
            d = min(d, max(abs(q.x - 0.11) - 0.020, abs(p.y + 0.03) - 0.29));
            d = min(d, max(q.x - 0.020, abs(p.y + 0.03) - 0.29));
            d = min(d, max(q.x - 0.17, abs(p.y + 0.42) - 0.05));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 33 && uWhat == 6) {
            // a board of fuses: a box, a flash in it
            vec2 q = abs(p);
            float d = abs(max(q.x - 0.34, q.y - 0.44)) - 0.045;
            vec2 k = p.y > 0.0 ? p : -p;
            float f = max(max(-k.y - 0.02, k.y - 0.31), abs(k.x - 0.02 - 0.30 * k.y) - 0.085 + 0.02 * k.y);
            d = min(d, f);
            d = min(d, max(abs(p.y) - 0.045, q.x - 0.13));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 20 && uWhat == 6) {
            // a street lamp: a tall thin post, a small lantern under a pointed hood, its light to both sides
            float w = 0.12 + 0.10 * clamp((p.y - 0.02) / 0.28, 0.0, 1.0), d = abs(max(abs(p.x) - w, abs(p.y - 0.16) - 0.14)) - 0.028;
            d = min(d, max(max(abs(p.x) * 0.55 + p.y - 0.53, 0.32 - p.y), abs(p.x) - 0.30));
            d = min(d, length(p - vec2(0.0, 0.15)) - 0.065);
            d = min(d, max(abs(p.x) - 0.040, abs(p.y + 0.29) - 0.28));
            d = min(d, max(abs(p.x) - 0.15, abs(p.y + 0.56) - 0.04));
            for (int i = 0; i < 2; i++) d = min(d, seg(vec2(abs(p.x), p.y), vec2(0.37, 0.24 - 0.17 * float(i)), vec2(0.52, 0.29 - 0.27 * float(i))) - 0.030);
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 21 && uWhat == 6) {
            // a crate, a glass in it
            vec2 q = vec2(abs(p.x), p.y + 0.16);
            float d = abs(max(q.x - 0.40, abs(q.y) - 0.24)) - 0.045;
            d = min(d, max(q.x - 0.40, abs(q.y) - 0.035));
            d = min(d, max(q.x - 0.10 - 0.16 * clamp((p.y - 0.10) / 0.34, 0.0, 1.0), abs(p.y - 0.29) - 0.19));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 18 && uWhat == 6) {
            // a book lying open: two leaves that sag to the middle, lines on one
            vec2 q = vec2(abs(p.x), p.y - 0.10 * sin(min(abs(p.x) / 0.46, 1.0) * 2.6));
            float d = max(q.x - 0.46, abs(q.y + 0.03) - 0.27);
            d = max(d, 0.022 - q.x);
            for (int i = 0; i < 3; i++) d = max(d, 0.028 - max(abs(q.y + 0.03 - 0.13 * float(i - 1)), abs(p.x + 0.24) - 0.13));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 15 && uWhat == 6) {
            // up on it: a bench, an arrow over it
            vec2 q = vec2(abs(p.x), p.y);
            float d = max(q.x - 0.42, abs(p.y + 0.22) - 0.055);
            d = min(d, max(abs(q.x - 0.32) - 0.05, abs(p.y + 0.36) - 0.12));
            d = min(d, seg(q, vec2(0.0, -0.02), vec2(0.0, 0.44)) - 0.055);
            d = min(d, seg(q, vec2(0.0, 0.46), vec2(0.19, 0.25)) - 0.055);
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 22 && uWhat == 6) {
            // a mallet come down behind a puck
            float d = seg(p, vec2(0.12, 0.06), vec2(0.40, 0.52)) - 0.045;
            vec2 q = vec2(dot(p - vec2(0.12, 0.06), vec2(0.520, 0.854)), dot(p - vec2(0.12, 0.06), vec2(-0.854, 0.520)));
            d = min(d, max(abs(q.x) - 0.115, abs(q.y) - 0.27));
            vec2 k = vec2(abs(p.x + 0.17), p.y + 0.44);
            d = min(d, max(k.x - 0.24, abs(k.y) - 0.075));
            a = smoothstep(e, 0.0, d - 0.01);
        } else if (uValue == 23 && uWhat == 6) {
            // a gate in the boards, an arrow out of it
            float d = max(abs(abs(p.x) - 0.36) - 0.055, abs(p.y - 0.10) - 0.30);
            d = min(d, max(abs(abs(p.x) - 0.36) - 0.13, abs(p.y - 0.10) - 0.10));
            d = min(d, max(abs(p.x) - 0.055, abs(p.y - 0.06) - 0.26));
            d = min(d, max(abs(p.x) * 0.95 - p.y - 0.46, p.y + 0.18) * 0.72);
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 6 && uWhat == 6) {
            // a sofa: its back, two arms, the seat, two feet
            vec2 q = vec2(abs(p.x), p.y);
            float d = max(q.x - 0.40, abs(p.y - 0.17) - 0.15);
            d = min(d, max(abs(q.x - 0.45) - 0.09, abs(p.y + 0.03) - 0.17));
            d = min(d, max(q.x - 0.33, abs(p.y + 0.11) - 0.09));
            d = min(d, max(abs(q.x - 0.42) - 0.04, abs(p.y + 0.27) - 0.06));
            a = smoothstep(e, 0.0, d - 0.01);
        } else if (uValue == 7 && uWhat == 6) {
            // hours: a clock's face, its two hands
            float d = abs(length(p) - 0.42) - 0.045;
            d = min(d, seg(p, vec2(0.0), vec2(0.0, 0.27)) - 0.042);
            d = min(d, seg(p, vec2(0.0), vec2(0.19, -0.10)) - 0.042);
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 8 && uWhat == 6) {
            // a house with its door open
            float d = max(abs(p.x) - 0.30, abs(p.y + 0.10) - 0.26);
            d = min(d, max(abs(p.x) * 0.80 + p.y - 0.50, 0.12 - p.y));
            d = max(d, -max(abs(p.x) - 0.095, abs(p.y + 0.20) - 0.20));
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 9 && uWhat == 6) {
            // a window: a frame, a cross in it, a line of water
            vec2 q = abs(p);
            float d = abs(max(q.x - 0.36, q.y - 0.42)) - 0.04;
            d = min(d, max(q.x - 0.028, q.y - 0.42));
            d = min(d, max(abs(p.y - 0.04) - 0.028, q.x - 0.36));
            a = smoothstep(e, 0.0, d);
            a = max(a, smoothstep(0.035 + e, 0.035, abs(p.y + 0.22 + 0.04 * sin(p.x * 16.0)) + max(0.0, q.x - 0.36)));
        } else if (uValue == 5 && uWhat == 6) {
            // a lift: a cage, an arrow up and one down in it
            float d = abs(max(abs(p.x), abs(p.y) * 0.86) - 0.44) - 0.045;
            for (int i = 0; i < 2; i++) {
                vec2 q = i == 0 ? vec2(p.x + 0.185, p.y) : vec2(p.x - 0.185, -p.y);
                d = min(d, max(abs(q.x) * 1.5 + q.y - 0.29, 0.07 - q.y) * 0.6);
                d = min(d, max(abs(q.x) - 0.038, abs(q.y + 0.09) - 0.17));
            }
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 4 && uWhat == 6) {
            // a pickup: its cab, its bed, two wheels
            float d = max(abs(p.x - 0.02) - 0.50, abs(p.y + 0.10) - 0.10);
            d = min(d, max(abs(p.x + 0.12) - 0.17, abs(p.y - 0.13) - 0.17));
            d = max(d, -max(abs(p.x + 0.13) - 0.09, abs(p.y - 0.15) - 0.075));
            for (int i = 0; i < 2; i++) {
                float l = length(p - vec2(i == 0 ? -0.29 : 0.31, -0.23));
                d = min(max(d, 0.165 - l), l - 0.115);
            }
            a = smoothstep(e, 0.0, d);
        } else if (uValue == 2 && uWhat == 6) {
            // the shore: a house over a wave
            float d = max(abs(p.x) - 0.26, abs(p.y - 0.04) - 0.17);
            d = min(d, max(p.y - 0.52 + abs(p.x), 0.20 - p.y));
            a = smoothstep(e, 0.0, d);
            a = max(a, smoothstep(0.045 + e, 0.045, abs(p.y + 0.36 + 0.06 * sin(p.x * 12.0)) + max(0.0, abs(p.x) - 0.45)));
        } else if (uValue == 1 && uWhat == 6) {
            float d = min(seg(p, vec2(-0.30, 0.16), vec2(-0.12, -0.02)), seg(p, vec2(0.30, 0.16), vec2(0.12, -0.02))) - 0.05;
            d = min(d, min(seg(p, vec2(-0.50, 0.16), vec2(-0.30, 0.16)), seg(p, vec2(0.50, 0.16), vec2(0.30, 0.16))) - 0.075);
            d = min(d, min(seg(p, vec2(-0.12, -0.02), vec2(0.12, -0.02)) - 0.05, max(abs(length(p - vec2(0.0, -0.30)) - 0.15) - 0.05, -1.0)));
            a = smoothstep(e, 0.0, d);
        } else {
            // a paw
            vec2 q = p - vec2(0.0, -0.20);
            float d = length(q * vec2(1.0, 1.25)) - 0.25;
            d = min(d, length((p - vec2(-0.36, 0.05)) * vec2(1.25, 1.0)) - 0.13);
            d = min(d, length((p - vec2(0.36, 0.05)) * vec2(1.25, 1.0)) - 0.13);
            d = min(d, length((p - vec2(-0.14, 0.30)) * vec2(1.25, 1.0)) - 0.14);
            d = min(d, length((p - vec2(0.14, 0.30)) * vec2(1.25, 1.0)) - 0.14);
            a = smoothstep(e, 0.0, d);
        }
        if (uWhat == 6) {
            // a sign over a place: gold on dark glass; to be touched, cream on green; on fire, cream on dark red
            if (uTone > 0) {
                vec3 deep = uTone == 1 ? vec3(0.055, 0.36, 0.20) : vec3(0.42, 0.045, 0.10), pale = uTone == 1 ? vec3(0.10, 0.52, 0.30) : vec3(0.62, 0.10, 0.15);
                float disc = smoothstep(1.0, 1.0 - e, r);
                o = vec4(mix(mix(deep, pale, clamp(p.y * 0.5 + 0.5, 0.0, 1.0)), vec3(1.0, 0.97, 0.88), max(a, rim)), max(0.90 * disc, max(a, rim)));
                return;
            }
            o = vec4(mix(vec3(0.05, 0.06, 0.07), vec3(1.0, 0.86, 0.55), max(a, rim)), max(0.55 * smoothstep(1.0, 1.0 - e, r), max(a, rim)));
            return;
        }
    } else if (uWhat == 1) {
        for (int i = 0; i < 3; i++) {
            float x = float(i) * 0.27 - 0.27, h = 0.24 + 0.22 * float(i);
            float d = max(abs(p.x - x) - 0.085, max(-0.36 - p.y, p.y + 0.36 - h - 0.06));
            float s = smoothstep(e, 0.0, d);
            a = max(a, s * (i <= uValue ? 1.0 : 0.28));
        }
    } else {
        float d = max(abs(p.x + 0.32) - 0.13, abs(p.y) - 0.14);
        d = min(d, max(max(-0.30 - p.x, p.x + 0.02), abs(p.y) - 0.14 - max(p.x + 0.24, 0.0) * 1.0));
        a = smoothstep(e, 0.0, d);
        if (uValue == 1) {
            for (int i = 0; i < 2; i++) {
                vec2 q = p - vec2(-0.02, 0.0);
                float w = abs(length(q) - (0.26 + 0.19 * float(i))) - 0.04;
                w = max(w, abs(atan(q.y, q.x)) - 0.75);
                a = max(a, smoothstep(e, 0.0, w));
            }
        } else a = max(a, max(smoothstep(0.04 + e, 0.04, seg(p, vec2(0.14, -0.16), vec2(0.46, 0.16))), smoothstep(0.04 + e, 0.04, seg(p, vec2(0.14, 0.16), vec2(0.46, -0.16)))));
    }
    if (uWhat == 4 && uTone == 1) {
        float disc = smoothstep(1.0, 1.0 - e, r);
        o = vec4(mix(mix(vec3(0.055, 0.36, 0.20), vec3(0.10, 0.52, 0.30), clamp(p.y * 0.5 + 0.5, 0.0, 1.0)), vec3(1.0, 0.97, 0.88), max(a, rim)), max(0.92 * disc, max(a, rim)));
        return;
    }
    o = vec4(mix(vec3(0.02, 0.04, 0.06), vec3(1.0), max(a, rim * 0.6)), max(glass, max(a * 0.95, rim * 0.5)));
}
