// What every pass over the scene shares: the light, the shadows, the air between.
uniform highp vec3 uEye;
uniform highp float uTime;
uniform vec3 uSun;
uniform vec3 uSunCol;
uniform sampler2D uSky;
uniform float uSkyLod;                 // the sky picture's smallest size, as a level
uniform highp sampler2DShadow uShadow; // the place's own shadows, drawn once for a weather
uniform highp sampler2DShadow uClose;  // the machine's and its rider's, drawn every frame
uniform highp mat4 uShadowMat;
uniform highp mat4 uCloseMat;
uniform float uFog;
/** The haze toward what lies below the eye, for each meter down. */
uniform float uDeep;
uniform float uSoft;                   // 1: shadows with soft edges
uniform vec4 uPane;                      // a mirror: the picture's size, whether one shows now
uniform highp vec3 uCut;                 // the plane it is in: which way is behind it, from where on
uniform float uClip;                   // the mirror's pass: 1, nothing under the water; 2, nothing behind the mirror
uniform mediump sampler2DArray uStuff;
uniform mediump sampler2DArray uRelief;

uniform highp vec4 uLamp;              // the street's lamps: how bright, where the first stands, the rows by the houses and by the sea
uniform highp sampler2D uLamps;          // the lamps up in the town: for each piece of it the two nearest, where, how bright
uniform highp vec4 uLampsAt;            // where that picture begins, a piece's size, how many across
uniform highp vec4 uDead;               // lamps along the shore that lie: where, 1000 more for the row by the houses; 9999, none
uniform highp vec4 uHead;              // the machine's headlamp: where, how bright
uniform vec3 uHeadWay;
uniform highp vec4 uFire;              // the nearest that burns: where, how bright
uniform float uTorch;                    // 1: the headlamp is a light carried or hung within, and falls on what is indoors
uniform highp vec4 uGoes;                // lamps within that go out one after another: which way, as far as where they burn, how much is left past it
uniform highp vec4 uHall;                // that hall's frame: where its corner is, its turn
uniform highp vec4 uShaft;               // the sun in at its doors: how far aside and down it goes for each meter in, how strong, its floor
uniform vec3 uRoom;                      // the lamps' light in the passages of the houses
uniform vec2 uIn;                       // what moves: how far indoors it is, how much of the day comes to it there

const float TILE[11] = float[11](2.4, 6.0, 2.4, 3.0, 2.0, 2.2, 1.5, 2.0, 0.9, 0.30, 5.0);

vec3 skyAt(vec3 d, float lod) { return textureLod(uSky, skyUv(d), lod).rgb; }
/** What comes from all round on a face: the sky's; indoors, the lamps' from above and off the walls, and a little of the day. */
vec3 around(vec3 d, float lod) {
    vec3 s = skyAt(d, lod);
    return mix(s, uRoom * (0.62 + 0.42 * d.y), uIn.x * (1.0 - uIn.y));
}

float lit(highp sampler2DShadow m, highp vec4 lp, float texel, float bias, float soft) {
    highp vec3 p = lp.xyz / lp.w * 0.5 + 0.5;
    if (p.x < 0.0 || p.x > 1.0 || p.y < 0.0 || p.y > 1.0 || p.z > 1.0) return 1.0;
    p.z -= bias;
    if (soft < 0.5) return texture(m, p);
    float s = 0.0;
    for (int i = 0; i < 8; i++) {
        float a = float(i) * 2.39996, q = sqrt((float(i) + 0.5) / 8.0) * 3.4;
        s += texture(m, vec3(p.xy + vec2(cos(a), sin(a)) * q * texel, p.z));
    }
    return s * 0.125;
}
float sunAt(highp vec3 p, vec3 n) {
    if (uTorch > 0.5) return 0.0;
    vec3 q = p + n * 0.09;
    highp float away = distance(p, uEye);
    // soft edges are for what is near: far off one look is as good
    float s = lit(uShadow, uShadowMat * vec4(q, 1.0), 1.0 / 4096.0, 0.0006, away < 40.0 ? uSoft : 0.0);
    if (s > 0.0 && away < 9.0) s *= lit(uClose, uCloseMat * vec4(p + n * 0.006, 1.0), 1.0 / 1024.0, 0.0012, 1.0);
    return s;
}

float ggx(float nh, float a) {
    float a2 = a * a, d = nh * nh * (a2 - 1.0) + 1.0;
    return a2 / (3.14159 * d * d);
}

/** One lamp's light on a face: its diffuse part, and its shine toward the eye. */
vec3 lampOn(highp vec3 p, vec3 n, vec3 v, highp vec3 at, vec3 base, float r, float f0) {
    vec3 l = at - p;
    float d2 = dot(l, l);
    if (d2 > 900.0) return vec3(0.0);
    l *= inversesqrt(d2);
    // its hood keeps the light from what is above it
    float w = clamp(1.0 - d2 / 900.0, 0.0, 1.0), down = smoothstep(-0.10, 0.30, l.y);
    float nl = max(dot(n, l) * 0.92 + 0.08, 0.0), a = max(r * r, 0.03);
    vec3 h = normalize(l + v);
    float s = min(ggx(max(dot(n, h), 0.0), a), 30.0) * (f0 + (1.0 - f0) * pow(1.0 - max(dot(v, h), 0.0), 5.0)) * 0.8;
    return (base + s) * nl * w * w * down / (d2 + 1.2);
}
/** The morning that comes in by the five doors, as it falls on a face there: back along its way to the doors, and whether it goes through one of them. */
vec3 shaftOn(highp vec3 p, vec3 n) {
    highp vec2 q = p.xz - uHall.xy;
    highp float u = q.x * uHall.z + q.y * uHall.w, in1 = q.y * uHall.z - q.x * uHall.w - 4.85;
    float x = u - uShaft.x * in1, y = p.y - uShaft.w + uShaft.y * in1, k = clamp(floor((x - 5.8) / 5.1 + 0.5), 0.0, 4.0), soft = 0.03 + 0.012 * max(in1, 0.0);
    x -= 5.8 + 5.1 * k;
    float edge = y > 4.2 ? length(vec2(x, y - 4.2)) - 1.45 : abs(x) - 1.45, lit1 = smoothstep(soft, -soft, edge) * smoothstep(-soft, soft, k == 2.0 ? y : y - 0.9) * step(0.0, in1);
    if (lit1 <= 0.0) return vec3(0.0);
    // the bars in the glass
    if (k != 2.0) {
        float b = min(abs(abs(x) - 0.725), abs(x)), h = abs(fract((y - 0.9) / 1.1 + 0.5) - 0.5) * 1.1;
        lit1 *= 1.0 - 0.75 * smoothstep(0.05 + soft, 0.02, min(b, h));
    }
    vec3 way = normalize(vec3(-uShaft.x * uHall.z + uHall.w, uShaft.y, -uShaft.x * uHall.w - uHall.z));
    return max(dot(n, way), 0.0) * lit1 * uShaft.z * vec3(1.0, 0.74, 0.46);
}
/** What a light with a way of its own throws on a face indoors. */
vec3 torchOn(highp vec3 p, vec3 n) {
    vec3 sun1 = uShaft.z > 0.01 ? shaftOn(p, n) : vec3(0.0);
    if (uHead.w < 0.01) return sun1;
    highp vec3 l = uHead.xyz - p;
    float d2 = dot(l, l);
    l *= inversesqrt(d2);
    // how narrow it is, the length of its way says
    float c = 1.0 - (1.0 - dot(-l, normalize(uHeadWay))) * dot(uHeadWay, uHeadWay), cone = smoothstep(0.76, 0.95, c) * (0.40 + 0.60 * smoothstep(0.90, 0.99, c)) + 0.05 * smoothstep(-0.2, 0.9, c);
    return sun1 + (max(dot(n, l), 0.0) * 0.85 + 0.15) * cone * vec3(1.0, 0.89, 0.72) * 110.0 * uHead.w / (0.55 * d2 + 22.0);
}
/** How much of the lamps within there is at a place. */
float burns(highp vec3 p) { return mix(uGoes.w, 1.0, smoothstep(1.6, -1.6, dot(p.xz, uGoes.xy) - uGoes.z)); }

/** All that burns at night, on a face: the two or three lamps nearest, the shops' windows, the headlamp. */
vec3 lampsOn(highp vec3 p, vec3 n, vec3 v, vec3 base, float r, float f0) {
    vec3 c = vec3(0.0);
    if (uFire.w > 0.01) {
        // no small light: it lies on the road and on the walls by day too
        highp vec3 l = uFire.xyz - p;
        float d2 = dot(l, l);
        if (d2 < 400.0) {
            l *= inversesqrt(d2);
            float w = 1.0 - d2 / 400.0;
            c += (base + vec3(f0 * 0.6)) * (max(dot(n, l), 0.0) * 0.85 + 0.15) * w * w * vec3(1.0, 0.34, 0.07) * uFire.w / (d2 + 1.6);
        }
    }
    if (uLamp.x > 0.0) {
        for (int row = 0; row < 2; row++) {
            highp float z = row == 0 ? uLamp.z : uLamp.w, x0 = uLamp.y + (row == 0 ? 0.0 : 12.0), k = (p.x - x0) / 24.0, a = floor(k);
            if (abs(p.z - z) > 30.0) continue;
            for (int i = 0; i < 2; i++) {
                highp float x = x0 + (a + float(i)) * 24.0;
                if (x < x0 - 1.0 || x > 128.0 || row == 1 && abs(x) < 5.0) continue;
                if (any(lessThan(abs(uDead - x - (row == 0 ? 1000.0 : 0.0)), vec4(0.6)))) continue;
                c += lampOn(p, n, v, vec3(x, 8.72, z), base, r, f0) * vec3(1.0, 0.60, 0.27) * 25.0;
            }
        }
        highp vec2 at = (p.xz - uLampsAt.xy) / uLampsAt.z;
        if (at.y > 4.0 && at.y < 134.0 && at.x > 0.0 && at.x < uLampsAt.w) {
            for (int i = 0; i < 2; i++) {
                highp vec4 l = texelFetch(uLamps, ivec2(int(at.x) * 2 + i, int(at.y)), 0);
                if (l.w > 0.0) c += lampOn(p, n, v, l.xyz, base, r, f0) * vec3(1.0, 0.62, 0.30) * 21.0 * l.w;
            }
        }
        // what the shops' windows throw out over the pavement
        if (p.z < 13.1 && p.z > 0.0 && p.y < 9.0 && p.x > -236.0 && p.x < 112.0) {
            float out1 = 13.1 - p.z, bay = smoothstep(0.30, 0.62, vnoise(vec3(p.x * 0.23, 1.0, 4.0)));
            float up = max(n.y, 0.0) * 0.5 + max(n.z, 0.0) * 0.8 + 0.08;
            c += base * vec3(1.0, 0.56, 0.25) * bay * up * 0.55 / (1.0 + out1 * out1 * 0.30) * smoothstep(9.0, 5.5, p.y);
        }
        c *= uLamp.x;
        // the night is never quite black: a little comes back off everything round about
        c += base * vec3(0.018, 0.026, 0.040) * uLamp.x * (0.6 + 0.4 * n.y);
    }
    if (uTorch > 0.5) c += base * torchOn(p, n) + f0 * 2.0 * torchOn(p, n);
    else if (uHead.w > 0.01) {
        highp vec3 l = uHead.xyz - p;
        float d2 = dot(l, l);
        l *= inversesqrt(d2);
        float cone = smoothstep(0.86, 0.985, dot(-l, normalize(uHeadWay)));
        c += base * (max(dot(n, l), 0.0) * 0.9 + 0.1) * cone * vec3(1.0, 0.93, 0.80) * 55.0 * uHead.w / (d2 + 14.0);
    }
    return c;
}

/** The light a face gives back: base its colour, r how rough, f0 its shine head on, ao how open it is. */
vec3 shine(vec3 base, vec3 n, vec3 v, float r, vec3 f0, float ao, float sun) {
    float nl = max(dot(n, uSun), 0.0), nv = max(dot(n, v), 0.02);
    vec3 h = normalize(uSun + v);
    float nh = max(dot(n, h), 0.0), vh = max(dot(v, h), 0.0);
    float a = max(r * r, 0.015);
    vec3 f = f0 + (1.0 - f0) * pow(1.0 - vh, 5.0);
    float k = (r + 1.0) * (r + 1.0) * 0.125;
    float g = 0.25 / ((nl * (1.0 - k) + k) * (nv * (1.0 - k) + k));
    vec3 direct = (base + min(f * ggx(nh, a) * g * 3.14159, vec3(30.0))) * nl * sun * uSunCol;
    vec3 amb = around(normalize(n * vec3(1.0, 0.8, 1.0) + vec3(0.0, 0.25, 0.0)), uSkyLod - 2.0);
    vec3 fe = f0 + (max(vec3(1.0 - r), f0) - f0) * pow(1.0 - nv, 5.0);
    vec3 rd = reflect(-v, n);
    float hor = clamp(1.0 + rd.y * 1.4, 0.0, 1.0);
    vec3 env = around(rd, r * (uSkyLod - 2.5)) * mix(0.35, 1.0, hor * hor);
    return direct + base * amb * ao + env * fe * ao * (1.0 - 0.55 * r) * (0.25 + 0.75 * max(sun, 1.0 - r));
}

vec3 airTo(vec3 c, highp vec3 p) {
    highp vec3 d = p - uEye;
    highp float l = length(d);
    d /= l;
    float low = exp(-max(p.y, 0.0) / 60.0);
    float f = 1.0 - exp(-l * uFog * (0.45 + 0.55 * low) - clamp(uEye.y - p.y - 4.0, 0.0, 45.0) * uDeep);
    // straight down there is no one side of the sky it would take after: it takes after all of them
    float k = smoothstep(0.35, 0.88, -d.y);
    vec3 in1 = skyAt(normalize(vec3(d.x, max(d.y, 0.0) * 0.5 + 0.025, d.z)), 3.0 + 3.0 * k);
    if (k > 0.0) in1 = mix(in1, 0.25 * (skyAt(vec3(1.0, 0.025, 0.0), 6.0) + skyAt(vec3(-1.0, 0.025, 0.0), 6.0) + skyAt(vec3(0.0, 0.025, 1.0), 6.0) + skyAt(vec3(0.0, 0.025, -1.0), 6.0)), k);
    return mix(c, in1, f);
}

vec3 bend(vec3 n, vec3 t, vec3 b, vec2 xy, float much) {
    return normalize(n * sqrt(max(1.0 - dot(xy, xy) * much * much, 0.05)) + (t * xy.x + b * xy.y) * much);
}
/** With the picture goes how far off each spot is; in the mirror's, only that something is there. */
/** What the pass under way leaves out: under the water, or behind the mirror in the street. */
bool cut(vec3 p) { return uClip > 1.5 ? dot(p.xz, uCut.xy) > uCut.z : uClip > 0.5 && p.y < 0.02; }
float off(float far) { return uClip > 0.5 ? 1.0 : far; }
vec3 lin(vec3 c) { return c * c * (c * 0.305306 + 0.682171) + c * 0.012522; }
