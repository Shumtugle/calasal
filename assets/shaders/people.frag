// Those who are seen from close by, within the hall: skin the light goes into and comes out of redder,
// hair that shines across the way it lies, wet eyes, wool, silk, sequins; and black lacquer.
in vec3 vPos;
in vec3 vNormal;
in vec4 vTint;
flat in vec3 vStuff;
in vec2 vUv;
in vec3 vOwn;
in float vDay;
uniform vec3 uSkin, uHair, uLips, uDress, uIris;       // whose it is: as light gives them back, not as they are written
uniform vec4 uLive;                      // (the eyes shut, the smile;) where the eyes look, aside and up
uniform highp vec4 uBack;                // the lamp behind her: where, how bright
uniform mat4 uPut;
uniform float uCast;                     // 1: not the thing itself but its shadow, along the boards of the stage; 2: as it is seen in the lacquer over the keys
uniform highp vec4 uBoard;              // that board: which way it faces, how far that way it is
uniform vec2 uKey;                       // how much of the one light's shadow is known here; how much of all light is left
out vec4 o;

// the lamps within, in the hall's own frame: how far in, how high, how far across, how bright
const vec4 BURN[5] = vec4[5](vec4(13.2, 6.7, 14.3, 15.0), vec4(19.4, 6.7, 14.3, 15.0), vec4(25.6, 6.7, 14.3, 15.0), vec4(4.6, 7.5, 10.4, 15.0), vec4(4.6, 7.5, 18.2, 15.0));
const vec3 WARM = vec3(1.0, 0.89, 0.72);

highp vec3 placed(vec3 a) { return vec3(uHall.x + a.x * uHall.z - a.z * uHall.w, uShaft.w + a.y, uHall.y + a.x * uHall.w + a.z * uHall.z); }

vec3 v, n, fineN, along;
float lay, spec2;
int kind;
vec3 base, shineCol;
float rough1;

/** What one light from that way, so strong, gives back here. */
vec3 under(vec3 l, vec3 light) {
    vec3 h = normalize(l + v);
    float nl = dot(fineN, l), nh = max(dot(fineN, h), 0.0), vh = max(dot(v, h), 0.0), f = pow(1.0 - vh, 5.0);
    if (kind == 14) {
        // red goes farthest in the flesh: the edge of a shadow is red
        vec3 w = vec3(0.40, 0.16, 0.09), d = clamp((mix(vec3(nl), vec3(dot(n, l)), vec3(0.8, 0.35, 0.2)) + w) / (1.0 + w), 0.0, 1.0);
        float s = (0.030 + 0.97 * f) * (ggx(nh, 0.24) * 0.80 + ggx(nh, 0.10) * 0.20) * 0.36 * smoothstep(-0.02, 0.25, nl);
        return light * (base * d * sqrt(d) + s * lay);
    }
    if (kind == 15) {
        float th = dot(normalize(along + n * (0.10 + 0.34 * (lay - 0.5))), h), th2 = dot(normalize(along + n * (-0.16 + 0.34 * (lay - 0.5))), h);
        float s1 = pow(sqrt(max(1.0 - th * th, 0.0)), 130.0), s2 = pow(sqrt(max(1.0 - th2 * th2, 0.0)), 26.0), on = smoothstep(-0.25, 0.45, dot(n, l));
        return light * on * (base * (0.25 + 0.75 * clamp(dot(n, l) * 0.7 + 0.3, 0.0, 1.0)) + (vec3(0.045) * s1 + sqrt(base) * 0.17 * s2) * spec2);
    }
    vec3 s = (shineCol + (1.0 - shineCol) * f) * min(ggx(nh, max(rough1 * rough1, 0.004)), 90.0) * 0.5 * smoothstep(0.0, 0.10, nl);
    float soft = kind == 17 ? 0.22 : kind == 21 ? 0.15 : 0.05;
    return light * (base * max(nl + soft, 0.0) / (1.0 + soft) + s);
}

void main() {
    if (uCast > 1.5) {
        // through the board itself, and not behind it
        highp vec3 d = vPos - uEye;
        highp float t = (uBoard.w - dot(uBoard.xyz, uEye)) / dot(uBoard.xyz, d);
        highp vec3 q = uEye + d * t;
        highp vec2 s = q.xz - uHall.xy;
        float across = s.x * uHall.z + s.y * uHall.w - 4.1, up = q.y - uShaft.w - 1.0;
        if (t < 0.0 || t > 1.0 || abs(across) > 0.655 || up < 0.80 || up > 0.955) discard;
    } else if (uCast > 0.5) {
        // the same wherever it lies on itself: the boards without the one light
        highp vec2 q = vPos.xz - uHall.xy;
        highp float across = q.y * uHall.z - q.x * uHall.w, plank = floor((across - 5.1) / 0.92);
        vec3 wood = mix(lin(vec3(0.725, 0.541, 0.345)), lin(vec3(0.612, 0.439, 0.267)), hash2(ivec2(int(plank), 5)));
        vec2 uv = vec2(across, q.x * uHall.z + q.y * uHall.w) / 1.5;
        wood *= 0.6 + 0.8 * texture(uStuff, vec3(uv.yx, 6.0)).g;
        o = vec4(airTo(wood * (uRoom * 0.75 + WARM * uHead.w * 0.10), vPos), off(distance(vPos, uEye)));
        return;
    }
    kind = int(vStuff.y + 0.5);
    highp float far = distance(vPos, uEye);
    v = (uEye - vPos) / far;
    n = normalize(vNormal);
    if (!gl_FrontFacing && kind != 15) n = -n;
    fineN = n;
    float ao = vTint.a, key = mix(1.0, vDay, uKey.x), near = 1.0 - smoothstep(1.6, 4.0, far);
    lay = 1.0;
    spec2 = 1.0;
    rough1 = vStuff.z;
    shineCol = vec3(0.04);
    along = vec3(0.0, 1.0, 0.0);
    vec3 amb = vec3(1.0);
    if (kind == 14) {
        float spot = vnoise(vOwn * 70.0) * 0.6 + vnoise(vOwn * 210.0) * 0.4, blood = clamp(vTint.r + (spot - 0.5) * 0.30, 0.0, 1.0);
        base = uSkin * mix(vec3(1.05, 1.03, 1.02), vec3(1.03, 0.66, 0.60), blood);
        // freckles and the like
        base *= 1.0 - 0.10 * smoothstep(0.66, 0.80, vnoise(vOwn * 330.0 + 9.0)) * near;
        base = mix(base, uLips, vTint.b * 0.80);
        base *= mix(vec3(1.0), vec3(0.17, 0.10, 0.09), vTint.g);
        if (near > 0.0) {
            vec3 p = vOwn * 1500.0, q = vOwn * 520.0;
            vec3 e = vec3(vnoise(p), vnoise(p + 17.0), vnoise(p + 31.0)) - 0.5, g = vec3(vnoise(q), vnoise(q + 17.0), vnoise(q + 31.0)) - 0.5;
            fineN = normalize(n + (e * 0.10 + g * 0.09) * near * (1.0 - 0.4 * vTint.b));
        }
        lay = (0.75 + 0.5 * spot) * mix(1.0, 1.9, vTint.b) * (1.0 - 0.7 * vTint.g);
        amb = mix(vec3(1.10, 0.92, 0.88), vec3(1.0), ao);
    } else if (kind == 15) {
        along = vec3(vUv, vTint.g * 2.0 - 1.0);
        vec3 own = normalize(along);
        along = normalize(mat3(uPut) * own);
        vec3 q = vOwn - own * dot(vOwn, own) * 0.94;
        float a = vnoise(q * 420.0), b = vnoise(q * 1300.0 + 5.0), c1 = vnoise(q * 2900.0 + 11.0);
        lay = mix(a, a * 0.45 + b * 0.35 + c1 * 0.20, 0.35 + 0.65 * near);
        float deep = vTint.r;
        base = uHair * (0.20 + 1.10 * deep * deep) * (0.45 + 1.05 * lay);
        spec2 = deep * deep * (0.35 + 1.3 * lay);
        ao *= 0.55 + 0.45 * deep;
    } else if (kind == 16) {
        vec2 q = vUv - uLive.zw;
        float r = length(q), g = atan(q.y, q.x), rim = smoothstep(0.50, 0.44, r), hole = smoothstep(0.215, 0.185, r);
        float rays = vnoise(vec3(g * 9.0, r * 5.0, 2.0)) * 0.6 + vnoise(vec3(g * 23.0, r * 9.0, 7.0)) * 0.4;
        vec3 iris = uIris * (0.45 + 1.1 * rays) * mix(1.5, 0.75, smoothstep(0.22, 0.44, r)) * (1.0 - 0.75 * smoothstep(0.37, 0.48, r));
        vec3 white = vec3(0.60, 0.55, 0.51) * mix(vec3(1.0), vec3(0.95, 0.66, 0.60), smoothstep(0.55, 1.05, abs(q.x)) * 0.8);
        base = mix(white, iris * (1.0 - hole), rim);
        // in the shadow of the lid and its lashes
        ao *= smoothstep(0.50, -0.10, vUv.y * 0.9) * 0.75 + 0.25;
        key *= 0.55 + 0.45 * smoothstep(0.45, 0.05, vUv.y);
        shineCol = vec3(0.05);
        rough1 = 0.13;
    } else if (kind == 17) {
        base = uDress * vTint.rgb * vTint.rgb;
        float w = near > 0.0 ? sin(vUv.x * 2400.0) * sin(vUv.y * 2400.0) * near : 0.0, k = vnoise(vec3(vUv * 60.0, 1.0));
        base *= 0.88 + 0.10 * w + 0.22 * (k - 0.4);
        rough1 = 0.85;
        // the nap of it takes the light at its edge
        base += uDress * 0.55 * pow(1.0 - max(dot(n, v), 0.0), 3.0);
        shineCol = vec3(0.015);
    } else if (kind == 18) {
        base = uDress * vTint.rgb * vTint.rgb * 0.80;
        vec3 q = vOwn * vec3(60.0, 14.0, 60.0);
        fineN = normalize(n + (vec3(vnoise(q), vnoise(q + 9.0), vnoise(q + 21.0)) - 0.5) * 0.16);
        shineCol = uDress * 0.42 + 0.03;
        rough1 = 0.46;
    } else if (kind == 19) {
        // small mirrors sewn on in rows, no two hanging alike
        vec2 q = vUv * mix(210.0, 90.0, smoothstep(2.0, 6.0, far));
        q.x += 0.5 * mod(floor(q.y), 2.0);
        ivec2 c = ivec2(floor(q));
        float h1 = hash2(c), h2 = hash2(c + 71), edge = length(fract(q) - 0.5), flat1 = smoothstep(4.0, 14.0, far);
        vec3 t1 = normalize(cross(n, vec3(0.1, 0.2, 1.0))), t2 = cross(n, t1);
        fineN = normalize(n + (t1 * (h1 - 0.5) + t2 * (h2 - 0.5)) * mix(0.75, 0.55, flat1));
        base = uDress * (0.42 + 0.30 * h1) * (1.0 - 0.5 * smoothstep(0.40, 0.56, edge) * (1.0 - flat1));
        shineCol = uDress * 0.75 + 0.10;
        rough1 = mix(0.24, 0.40, flat1);
        ao *= 0.95;
    } else if (kind == 21) {
        base = lin(vTint.rgb);
        base *= 0.94 + 0.12 * vnoise(vOwn * 160.0);
        rough1 = 0.7;
    } else base = lin(vTint.rgb);

    // what comes off the walls and the floor, all round
    vec3 c = base * uRoom * uKey.y * (0.27 + 0.10 * n.y) * ao * amb * mix(0.4, 1.0, burns(vPos));
    for (int i = 0; i < 5; i++) {
        highp vec3 at = placed(BURN[i].xyz), l = at - vPos;
        float d2 = dot(l, l);
        c += under(l * inversesqrt(d2), uRoom * uKey.y * BURN[i].w * burns(at) / (d2 + 6.0)) * mix(ao, 1.0, 0.35 * clamp(dot(n, normalize(l)), 0.0, 1.0));
    }
    if (uHead.w > 0.01) {
        highp vec3 l = uHead.xyz - vPos;
        float d2 = dot(l, l);
        l *= inversesqrt(d2);
        float q = 1.0 - (1.0 - dot(-l, normalize(uHeadWay))) * dot(uHeadWay, uHeadWay), cone = smoothstep(0.76, 0.95, q) * (0.40 + 0.60 * smoothstep(0.90, 0.99, q)) + 0.05 * smoothstep(-0.2, 0.9, q);
        vec3 light = cone * WARM * 110.0 * uHead.w / (0.55 * d2 + 22.0);
        c += under(l, light * key) + base * light * 0.15 * ao * amb;
        // it comes back off the boards, from under
        c += base * light * vec3(0.16, 0.10, 0.06) * max(0.3 - n.y, 0.0) * ao * uKey.x;
    }
    if (uBack.w > 0.01) {
        highp vec3 l = uBack.xyz - vPos;
        float d2 = dot(l, l);
        l *= inversesqrt(d2);
        vec3 light = vec3(0.74, 0.88, 1.0) * uBack.w * 210.0 / (d2 + 16.0);
        c += under(l, light) * mix(0.35, 1.0, ao);
        // through an ear, and the edge of thin flesh, it comes red
        if (kind == 14) c += uSkin * vec3(1.0, 0.16, 0.06) * light * (vStuff.z < 0.35 ? 0.24 : 0.0) * max(dot(-n, l), 0.0);
    }
    if (kind == 20) {
        // lacquer: the boards, the red cloth, the dark of the room, in it
        vec3 rd = reflect(-v, n);
        highp vec2 q = vPos.xz - uHall.xy;
        highp float u = q.x * uHall.z + q.y * uHall.w, y = vPos.y - uShaft.w - 1.0;
        float ru = rd.x * uHall.z + rd.z * uHall.w, f = 0.04 + 0.96 * pow(1.0 - max(dot(n, v), 0.0), 5.0);
        vec3 lamps = uRoom * uKey.y * 0.45, spot = WARM * uHead.w * 2.2, in1 = vec3(0.05, 0.035, 0.022) * lamps * 4.0;
        if (rd.y < -0.01) {
            highp vec2 at = vPos.xz + rd.xz * (max(y, 0.0) / -rd.y), r = at - uHall.xy;
            float pool = exp(-dot(at - placed(vec3(4.1, 0.0, 15.2)).xz, at - placed(vec3(4.1, 0.0, 15.2)).xz) * 0.16);
            in1 = vec3(0.30, 0.17, 0.085) * (lamps + spot * pool);
        } else if (ru < -0.05) in1 = mix(vec3(0.16, 0.022, 0.028) * (lamps + spot * 0.10), in1, smoothstep(0.35, 0.8, rd.y));
        // under the lid: the gold of the frame, the strings
        if (n.y < -0.3 && y > 0.9) { in1 = vec3(0.42, 0.25, 0.08) * (lamps + spot * 0.30) * (0.92 + 0.16 * step(0.5, fract(vUv.x * 24.0))); f = max(f, 0.050); }
        c += in1 * f * 1.5 * mix(ao, 1.0, 0.5);
    }
    if (kind == 16) {
        // wet: the lamps of the hall in it, each ring of them a ring; its five doors, with the night in them
        vec3 rd = reflect(-v, n);
        if (far < 5.0) {
            for (int i = 0; i < 3; i++) {
                highp vec3 to = placed(BURN[i].xyz) - vPos;
                float way = dot(to, rd);
                if (way < 0.5) continue;
                // where the look passes it, level with its ring
                highp vec3 at = rd * (to.y / max(rd.y, 0.05)) - to;
                float ring = length(at.xz), g = atan(at.z, at.x);
                c += uRoom * uKey.y * 2.6 * burns(vPos) * smoothstep(0.55, 0.10, abs(ring - 1.3)) * (0.4 + 0.6 * smoothstep(-0.2, 0.7, cos(g * 12.0))) * step(0.05, rd.y);
            }
            highp vec2 w1 = vPos.xz - uHall.xy;
            float u0 = w1.x * uHall.z + w1.y * uHall.w, v0 = w1.y * uHall.z - w1.x * uHall.w, ru = rd.x * uHall.z + rd.z * uHall.w, rv = rd.z * uHall.z - rd.x * uHall.w;
            if (rv < -0.02) {
                float t = (5.1 - v0) / rv, hu = u0 + ru * t, hy = vPos.y - uShaft.w + rd.y * t, k = clamp(floor((hu - 5.8) / 5.1 + 0.5), 0.0, 4.0);
                c += vec3(0.05, 0.08, 0.14) * smoothstep(1.55, 1.25, abs(hu - 5.8 - 5.1 * k)) * smoothstep(5.6, 5.0, hy) * smoothstep(0.0, 0.3, hy);
            }
        }
        c += (uRoom * uKey.y * 0.5 + WARM * uHead.w * 0.4) * (0.03 + 0.5 * pow(1.0 - max(dot(n, v), 0.0), 5.0)) * smoothstep(-0.2, 0.7, rd.y) * ao;
    }
    c = airTo(c, vPos);
    if (uCast > 1.5) c = c * 0.20 + 0.002;
    o = vec4(c, off(far));
}
