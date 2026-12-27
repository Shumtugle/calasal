// Rain round the eye: drops in a box that goes with it, each falling through the box again and again.
uniform mat4 uVP;
uniform highp vec3 uEye;
uniform highp float uTime;
uniform vec3 uWay;                       // how they go, against the eye, meters a second
uniform vec3 uFall;                      // how they go against the ground
uniform highp vec4 uDry;                  // a house one can be in: its middle, its turn
uniform highp vec3 uDryBy;               // half its breadth, half its depth, its top; none, 0
out float vShow;
out float vAcross;
float h1(uint n) {
    n = (n << 13U) ^ n;
    n = n * (n * n * 15731U + 789221U) + 1376312589U;
    return float(n & 0x7fffffffU) / float(0x7fffffff);
}
void main() {
    uint i = uint(gl_InstanceID);
    vec3 box = vec3(20.0, 13.0, 20.0), at = vec3(h1(i * 3U + 11U), h1(i * 3U + 5012U), h1(i * 3U + 9973U)) * box;
    highp vec3 p = mod(at + uFall * uTime * (0.9 + 0.2 * h1(i + 77U)) - uEye, box) - box * 0.5;
    vec2 q = vec2(float(gl_VertexID & 1) * 2.0 - 1.0, float(gl_VertexID >> 1));
    vec3 way = normalize(uWay), side = normalize(cross(way, normalize(p + vec3(0.0001))));
    float far = length(p);
    p += way * q.y * (0.22 + 0.016 * length(uWay)) + side * q.x * (0.0016 + 0.0009 * far);
    vShow = smoothstep(0.5, 1.8, far) * smoothstep(9.8, 5.0, far) * (0.55 + 0.45 * h1(i + 901U));
    // none falls in a house
    highp vec2 d = uEye.xz + p.xz - uDry.xy;
    d = vec2(d.x * uDry.z + d.y * uDry.w, d.y * uDry.z - d.x * uDry.w);
    if (abs(d.x) < uDryBy.x && abs(d.y) < uDryBy.y && uEye.y + p.y < uDryBy.z) vShow = 0.0;
    vAcross = q.x;
    gl_Position = uVP * vec4(uEye + p, 1.0);
}
