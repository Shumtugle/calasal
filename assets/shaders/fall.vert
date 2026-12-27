layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 4) in vec2 aUv;
uniform mat4 uVP;
out vec3 vPos;
out vec3 vNormal;
out vec2 vUv;
void main() {
    vPos = aPos;
    vNormal = aNormal;
    vUv = aUv;
    gl_Position = uVP * vec4(aPos, 1.0);
}
