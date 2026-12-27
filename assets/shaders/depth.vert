layout(location = 0) in vec3 aPos;
#ifdef INSTANCED
layout(location = 5) in vec4 aAt;
layout(location = 6) in vec4 aHow;
#endif
uniform mat4 uVP;
uniform mat4 uPut;
void main() {
#ifdef INSTANCED
    float c = cos(aAt.w), s = sin(aAt.w);
    vec3 p = vec3(c * aPos.x + s * aPos.z, aPos.y, c * aPos.z - s * aPos.x) * aHow.x + aAt.xyz;
    gl_Position = uVP * vec4(p, 1.0);
#else
    gl_Position = uVP * (uPut * vec4(aPos, 1.0));
#endif
}
