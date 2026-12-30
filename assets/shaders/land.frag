// The bare ground and the rock: sand dry and wet, tracks in it, grass on the headland, cliffs.
in vec3 vPos;
in vec3 vNormal;
in vec4 vTint;
uniform sampler2D uTrail;
uniform vec4 uTrailAt;                   // its middle (x, z), its width, spare
uniform float uRock;                     // 1: a cliff
uniform float uRained;                   // how wet the rain has left it
out vec4 o;

void side(vec2 uv, float layer, float w, inout vec3 c, inout vec3 r, inout float rough) {
    if (w < 0.02) return;
    vec4 a = texture(uStuff, vec3(uv, layer)), b = texture(uRelief, vec3(uv, layer));
    c += lin(a.rgb) * w;
    r += b.xyz * w;
    rough += a.a * w;
}

void main() {
#ifdef CUT
    if (cut(vPos)) discard;
#endif
    float far = distance(vPos, uEye);
    vec3 v = (uEye - vPos) / far, n = normalize(vNormal), g = n;
    vec3 base, f0 = vec3(0.04);
    float ao = vTint.a, rough;
    vec3 w = pow(abs(n), vec3(5.0));
    w /= w.x + w.y + w.z;
    float mac = vnoise(vPos * 0.11), mac2 = vnoise(vPos * 0.031 + 4.0);
    if (uRock > 0.5) {
        vec3 q = vPos / 6.0, c = vec3(0.0), r = vec3(0.0), c2 = vec3(0.0), r2 = vec3(0.0);
        float ro = 0.0, ro2 = 0.0;
        // the rock from its three sides, coarse, and again fine close by
        vec3 tx = vec3(0.0), ty = vec3(0.0), tz = vec3(0.0);
        side(q.zy, 1.0, w.x, c, tx, ro);
        side(q.xz, 1.0, w.y, c, ty, ro);
        side(q.xy, 1.0, w.z, c, tz, ro);
        float fine = smoothstep(70.0, 12.0, far);
        vec3 bumps = vec3(0.0);
        if (w.x >= 0.02) { vec2 e = tx.xy / w.x * 2.0 - 1.0; bumps += vec3(0.0, e.y, e.x) * w.x; }
        if (w.y >= 0.02) { vec2 e = ty.xy / w.y * 2.0 - 1.0; bumps += vec3(e.x, 0.0, e.y) * w.y; }
        if (w.z >= 0.02) { vec2 e = tz.xy / w.z * 2.0 - 1.0; bumps += vec3(e.x, e.y, 0.0) * w.z; }
        ao *= (tx.z + ty.z + tz.z) * 0.7 + 0.3;
        if (fine > 0.0) {
            vec3 k = vec3(0.0);
            float kr = 0.0;
            vec3 kt = vec3(0.0);
            side(vPos.zy / 1.7, 1.0, w.x + w.y * 0.5, k, kt, kr);
            side(vPos.xy / 1.7, 1.0, w.z + w.y * 0.5, k, kt, kr);
            c = mix(c, c * (0.45 + k * 0.95), fine);
            vec2 e = kt.xy * 2.0 - 1.0;
            bumps += vec3(e.x * w.z, e.y, e.x * w.x) * 0.7 * fine;
        }
        n = normalize(n + bumps * 1.1);
        base = c * lin(vTint.rgb) * 1.35 * (0.72 + 0.5 * mac);
        // dark streaks where rain runs down; rust; grass hanging on the ledges and the edge
        float run = vnoise(vec3(vPos.x * 0.9, vPos.y * 0.05, vPos.z * 0.9));
        base *= mix(1.0, 0.52, smoothstep(0.58, 0.85, run) * (1.0 - w.y));
        base = mix(base, base * vec3(1.25, 0.72, 0.42), smoothstep(0.55, 0.8, mac2) * 0.7);
        float green = smoothstep(0.42, 0.72, n.y + 0.25 * (mac - 0.5) + 0.14 * smoothstep(20.0, 34.0, vPos.y)) * smoothstep(3.0, 9.0, vPos.y);
        vec4 ga = texture(uStuff, vec3(vPos.xz / 2.2, 5.0));
        base = mix(base, lin(ga.rgb) * vec3(0.85, 0.9, 0.7), green);
        rough = mix(ro, 0.95, green);
        // by the water: dark, wet, weed on it
        float tide = vPos.y + 0.9 * (vnoise(vPos * 0.8) - 0.5);
        float wet = smoothstep(2.0, 0.7, tide);
        base *= mix(vec3(1.0), vec3(0.30, 0.31, 0.27), wet);
        base = mix(base, vec3(0.018, 0.028, 0.010), smoothstep(0.75, 0.25, tide) * 0.75);
        rough = mix(rough, 0.28, wet);
    } else {
        vec2 q = vPos.xz;
        vec4 a = texture(uStuff, vec3(q / 2.4, 0.0)), r = texture(uRelief, vec3(q / 2.4, 0.0));
        // laid a second time, turned and larger, so the tile does not show
        vec2 q2 = mat2(0.79, 0.61, -0.61, 0.79) * q / 7.3;
        vec4 a2 = texture(uStuff, vec3(q2, 0.0)), r2 = texture(uRelief, vec3(q2, 0.0));
        float k = smoothstep(0.3, 0.7, vnoise(vec3(q * 0.23, 2.0)));
        base = lin(mix(a.rgb, a2.rgb, 0.35 + 0.3 * k));
        vec2 e = (r.xy * 2.0 - 1.0) + (r2.xy * 2.0 - 1.0) * 0.5;
        ao *= r.z;
        rough = 0.95;
        base *= 0.80 + 0.32 * mac;
        // where the waves reach: dark, smooth, the sky in it; drying upward
        float edge = vPos.y + 0.10 * (vnoise(vec3(q * 0.35, 1.0)) - 0.5) + 0.03 * vnoise(vec3(q * 2.1, 3.0));
        float wet = smoothstep(0.62, 0.22, edge), film = smoothstep(0.26, 0.10, edge);
        base *= mix(vec3(1.0), vec3(0.46, 0.42, 0.38), wet);
        e *= 1.0 - 0.85 * wet;
        rough = mix(rough, 0.34, wet);
        rough = mix(rough, 0.07, film);
        f0 = mix(f0, vec3(0.03), wet);
        // a line of weed and shell the last tide left
        float line = smoothstep(0.045, 0.0, abs(edge - 0.66 - 0.12 * (vnoise(vec3(q * 0.09, 6.0)) - 0.5)));
        float bits = smoothstep(0.52, 0.72, vnoise(vec3(q * 5.0, 8.0)));
        base = mix(base, vec3(0.05, 0.04, 0.025), line * bits * 0.85);
        // the machine's own tracks
        vec2 t = (q - uTrailAt.xy) / uTrailAt.z + 0.5;
        if (all(greaterThan(t, vec2(0.01))) && all(lessThan(t, vec2(0.99)))) {
            float px = 1.0 / float(textureSize(uTrail, 0).x);
            float h = textureLod(uTrail, t, 0.0).g, hx = textureLod(uTrail, t + vec2(px, 0.0), 0.0).g, hz = textureLod(uTrail, t + vec2(0.0, px), 0.0).g;
            e += vec2(hx - h, hz - h) * 1.6;
            base *= 1.0 - 0.26 * h;
        }
        // grass on the headland, stones at its foot
        float in1 = smoothstep(9.0, 14.0, vPos.y);
        vec4 ga = texture(uStuff, vec3(q / 2.2, 5.0)), gr = texture(uRelief, vec3(q / 2.2, 5.0));
        base = mix(base, lin(ga.rgb) * (0.7 + 0.5 * mac2) * vec3(0.95, 1.0, 0.75), in1);
        e = mix(e, gr.xy * 2.0 - 1.0, in1);
        // the hills behind the town: scrub and pine woods, clearings between them, bare rock high up
        float back = smoothstep(52.0, 90.0, vPos.z);
        if (back > 0.0) {
            float w1 = vnoise(vec3(q * 0.012, 5.0)) * 0.6 + vnoise(vec3(q * 0.04, 6.0)) * 0.4, tr = vnoise(vec3(q * 0.16, 7.0)), t2 = vnoise(vec3(q * 0.41, 8.0));
            float wood = smoothstep(0.34, 0.52, w1 + 0.12 * (tr - 0.5));
            vec3 pine = mix(vec3(0.020, 0.032, 0.012), vec3(0.060, 0.080, 0.028), tr * 0.6 + t2 * 0.4);
            vec3 open1 = mix(vec3(0.13, 0.115, 0.05), vec3(0.20, 0.17, 0.09), t2);
            vec3 hill = mix(open1, pine, wood);
            hill = mix(hill, vec3(0.24, 0.20, 0.155) * (0.7 + 0.5 * t2), smoothstep(0.90, 0.80, g.y + 0.10 * (tr - 0.5)) * (1.0 - 0.6 * wood));
            base = mix(base, hill, back);
            e = mix(e, vec2(tr - 0.5, t2 - 0.5) * 1.1 * wood, back);
            ao *= 1.0 - back * wood * 0.4 * (1.0 - tr);
        }
        // round the cape: grass burnt by the sun, green in the hollows, scrub in dark cushions, the sand showing through
        float mead = 1.0 - vTint.g;
        if (mead > 0.01) {
            float d1 = vnoise(vec3(q * 0.07, 11.0)), d2 = vnoise(vec3(q * 0.55, 12.0)), d3 = vnoise(vec3(q * 1.7, 13.0));
            vec4 gb = texture(uStuff, vec3(q2 * 1.6, 5.0));
            vec3 blade = lin(mix(ga.rgb, gb.rgb, 0.45)), dry = blade * mix(vec3(1.85, 1.62, 1.30), vec3(1.05, 1.12, 0.75), smoothstep(0.35, 0.75, d1 * 0.7 + d2 * 0.3));
            dry = mix(dry, blade * vec3(0.55, 0.66, 0.36), smoothstep(0.62, 0.80, d2 * 0.75 + d1 * 0.35) * 0.8);
            float cover = mead * smoothstep(0.16, 0.42, d3 * 0.35 + d2 * 0.35 + mead * 0.45);
            base = mix(base, dry, cover);
            e = mix(e, gr.xy * 2.0 - 1.0, cover);
        }
        float stone = (1.0 - in1) * smoothstep(0.93, 0.80, g.y);
        stone = mix(stone, smoothstep(0.86, 0.72, g.y + 0.10 * (mac - 0.5)), mead);
        vec4 sa = texture(uStuff, vec3(vPos.xz / 3.0, 1.0)), sr = texture(uRelief, vec3(vPos.xz / 3.0, 1.0));
        if (mead > 0.01) sa = mix(sa, texture(uStuff, vec3(q2 * 1.1, 1.0)), 0.55);
        base = mix(base, lin(sa.rgb) * vec3(0.55, 0.47, 0.38) * mix(1.0, 0.5, wet), stone);
        e = mix(e, (sr.xy * 2.0 - 1.0) * 1.3, stone);
        n = normalize(n + vec3(e.x, 0.0, e.y));
    }
    base *= 1.0 - 0.42 * uRained;
    rough = mix(rough, rough * 0.72, uRained);
    float sun = sunAt(vPos, g);
    vec3 c = shine(base, n, v, rough, f0, ao, sun) + lampsOn(vPos, n, v, base, rough, 0.03) * ao;
    o = vec4(airTo(c, vPos), off(far));
}
