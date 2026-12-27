layout(location = 0) in vec3 aAt;        // round the eye: x, z; how far apart its neighbours are
uniform mat4 uVP;
uniform highp vec3 uEye;
uniform highp float uTime;
out highp vec3 vPos;
out highp vec2 vFlat;
out vec4 vWave;                          // the long waves' lean (x, z), how bunched up, how high
void main() {
    vec2 p = aAt.xy + uEye.xz;
    vec2 b = bed(p);
    float depth = -b.r, much = swell(depth);
    vec3 d = vec3(0.0);
    vec2 lean = vec2(0.0);
    float bunch = 0.0;
    for (int i = 0; i < TRAINS; i++) {
        vec4 s = uShape[i], t = uPace[i];
        float a = s.w * much * smoothstep(0.45, 0.16, aAt.z * s.z / 6.2831853);
        float ph = s.z * dot(s.xy, p) - t.x * uTime + t.z, sn = sin(ph), cs = cos(ph);
        d.y += a * sn;
        d.xz += t.y * a * s.xy * cs;
        lean += a * s.z * s.xy * cs;
        bunch += t.y * a * s.z * sn;
    }
    if (depth < 5.0 && aAt.z < 3.0) {
        vec2 f = surf(p, b.g, uTime);
        // a steep front toward the land, a long back
        float w = smoothstep(0.0, 0.10, f.x) * pow(1.0 - f.x, 3.0) * 1.6;
        d.y += w * f.y * uBreak + 0.05 * sin(uTime * 0.85 + p.x * 0.05) * exp(-max(b.g, 0.0) / 5.0);
    }
    vPos = vec3(p.x + d.x, d.y, p.y + d.z);
    vFlat = p;
    vWave = vec4(lean, bunch, d.y);
    gl_Position = uVP * vec4(vPos, 1.0);
}
