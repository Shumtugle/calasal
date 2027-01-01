// The open sky behind everything, and the sun in it.
in vec2 vUv;
uniform mat4 uBack;
uniform float uDisc;
uniform vec3 uDeepCol;       // the sea's own
out vec4 o;
void main() {
    vec4 q = uBack * vec4(vUv * 2.0 - 1.0, 1.0, 1.0);
    vec3 d = normalize(q.xyz / q.w - uEye);
    vec4 s = textureLod(uSky, skyUv(normalize(vec3(d.x, max(d.y, 0.0005), d.z))), 0.0);
    vec3 c = s.rgb;
    float mu = dot(d, uSun);
    if (uDisc > 1.5) {
        // the moon: its seas, a little of its own dark side, a ring of haze
        vec3 rt = normalize(cross(vec3(0.0, 1.0, 0.0), uSun)), up = cross(uSun, rt);
        vec2 m = vec2(dot(d, rt), dot(d, up)) / 0.0165;
        float r = length(m), in1 = smoothstep(1.03, 0.97, r) * step(0.0, mu);
        float seas = smoothstep(0.42, 0.66, vnoise(vec3(m * 1.7 + 3.0, 2.0)) * 0.7 + vnoise(vec3(m * 4.3, 7.0)) * 0.3);
        float phase = smoothstep(-0.35, 0.25, m.x * 0.8 + m.y * 0.35 + 0.62);
        c = mix(c, vec3(1.0, 0.95, 0.84) * (0.75 - 0.33 * seas) * mix(0.05, 1.7, phase), in1 * s.a);
        c += vec3(0.55, 0.68, 0.95) * (0.050 * pow(max(mu, 0.0), 1400.0) + 0.012 * pow(max(mu, 0.0), 90.0)) * (0.35 + 0.65 * s.a);
        // stars, where no cloud is, fewer toward the horizon
        if (d.y > 0.0) for (int k = 0; k < 2; k++) {
            vec3 q3 = d * (k == 0 ? 95.0 : 190.0);
            ivec3 i = ivec3(floor(q3));
            float id = hash3(i + 700 + k * 57);
            if (id < (k == 0 ? 0.965 : 0.955)) continue;
            vec3 at = vec3(i) + 0.2 + 0.6 * vec3(hash3(i + 731), hash3(i + 767), hash3(i + 793));
            vec3 w = normalize(at);
            float a = acos(clamp(dot(w, d), -1.0, 1.0)), big = fract(id * 91.7), size = 0.00055 + 0.0006 * big * big;
            float tw = 0.75 + 0.25 * sin(uTime * (2.0 + 5.0 * fract(id * 37.0)) + id * 900.0);
            c += mix(vec3(0.75, 0.85, 1.0), vec3(1.0, 0.86, 0.68), fract(id * 53.0)) * exp(-a * a / (size * size)) * (0.10 + 0.9 * big * big * big) * tw
                    * s.a * s.a * smoothstep(0.02, 0.22, d.y) * (1.0 - in1) * (k == 0 ? 1.0 : 0.35);
        }
    } else
    c += uSunCol * uDisc * s.a * (smoothstep(0.99986, 0.99993, mu) * 26.0 + 0.10 * pow(max(mu, 0.0), 900.0));
    // under the horizon there is no sky: whatever gap the sea has, there is sea in it
    vec3 sea = mix(uDeepCol, textureLod(uSky, skyUv(normalize(vec3(d.x, abs(d.y) + 0.05, d.z))), 3.0).rgb, 0.02 + 0.98 * pow(1.0 - clamp(-d.y, 0.0, 1.0), 5.0));
    c = mix(c, sea, smoothstep(0.03, 0.10, -d.y));
    o = vec4(c, 9000.0);
}
