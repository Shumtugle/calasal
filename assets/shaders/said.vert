// What somebody says aloud in the place itself: the air round them, a little thicker. Its colour is
// that of the picture behind it, looked up here, at its four corners, so that it goes over softly.
uniform vec4 uRect;                      // its middle and half its size, -1 to 1 over the screen
uniform sampler2D uScene;
uniform float uExpose;
uniform vec3 uWarm;
out vec2 vUv;
out vec3 vAir;
void main() {
    vec2 q = vec2(float(gl_VertexID & 1), float(gl_VertexID >> 1)) * 2.0 - 1.0;
    vUv = q;
    vec3 c = vec3(0.0);
    for (int i = 0; i < 8; i++) for (int k = 0; k < 6; k++) {
        // the quarter on that side, and a good way out from it
        vec2 s = (vec2(float(i) + 0.5, float(k) + 0.5) / vec2(8.0, 6.0) * 2.0 - 1.0) * vec2(0.9, 1.1) + q * 0.6;
        c += min(textureLod(uScene, clamp((uRect.xy + s * uRect.zw) * 0.5 + 0.5, 0.01, 0.99), 0.0).rgb * uExpose * uWarm, vec3(2.0));
    }
    c /= 48.0;
    vAir = pow(c / (c + 0.6), vec3(1.0 / 2.2));
    gl_Position = vec4(uRect.xy + q * uRect.zw, 0.0, 1.0);
}
