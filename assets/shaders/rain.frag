in float vShow;
in float vAcross;
uniform vec3 uTone;
out vec4 o;
void main() { o = vec4(uTone, vShow * (1.0 - vAcross * vAcross) * 0.30); }
