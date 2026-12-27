layout(location = 0) in vec4 aAt;        // where, how big
layout(location = 1) in vec4 aHow;       // how much shows, what, its turn, its age
uniform mat4 uVP;
uniform vec3 uRight;
uniform vec3 uUp;
out vec3 vPos;
out vec2 vUv;
flat out vec4 vHow;
void main() {
    vec2 q = vec2(float(gl_VertexID & 1), float(gl_VertexID >> 1)) * 2.0 - 1.0;
    float c = cos(aHow.z), s = sin(aHow.z);
    vec2 r = vec2(c * q.x - s * q.y, s * q.x + c * q.y) * aAt.w;
    vPos = aAt.xyz + uRight * r.x + uUp * r.y;
    vUv = q;
    vHow = aHow;
    gl_Position = uVP * vec4(vPos, 1.0);
}
