// Whatever is built of triangles: as it stands (uPut), or one of many (INSTANCED), moved by the wind.
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec4 aTint;
layout(location = 3) in vec4 aStuff;
layout(location = 4) in vec2 aUv;
#ifdef INSTANCED
layout(location = 5) in vec4 aAt;        // where it stands, its turn
layout(location = 6) in vec4 aHow;       // its size, how brown, when it sways; or its lean two ways
#endif
#ifdef PEOPLE
layout(location = 5) in vec4 aShut;      // where it goes as the eyes shut
layout(location = 6) in vec4 aGlad;      // and as the face smiles
uniform vec4 uLive;                      // how far of either; where the eyes look
#endif
uniform mat4 uVP;
uniform mat4 uPut;
uniform float uTime;
uniform float uWind;
uniform float uWet;                      // a coat of hair, how wet
out vec3 vPos;
out vec3 vNormal;
out vec4 vTint;
flat out vec3 vStuff;                    // its layer, how it takes the light, how rough
out vec2 vUv;
out float vDay;                          // how much of the day comes to it, indoors
#ifdef PEOPLE
uniform highp vec3 uEye;
uniform highp vec4 uBoard;              // the polished board over the keys: which way it faces, how far that way it is
uniform float uCast;
#endif
out vec3 vOwn;                           // where on the thing itself

void main() {
#ifdef INSTANCED
    vec3 p = aPos, n = aNormal;
    int flag = int(aStuff.y + 0.5);
#ifdef BUOY
    vec3 up = normalize(vec3(-aHow.y * 0.8, 1.0, -aHow.z * 0.8)), rt = normalize(cross(up, vec3(0.0, 0.0, 1.0))), bk = cross(rt, up);
    p = rt * p.x + up * p.y + bk * p.z;
    n = rt * n.x + up * n.y + bk * n.z;
    p += aAt.xyz;
    vTint = aTint;
#else
    float c = cos(aAt.w), s = sin(aAt.w);
    p = vec3(c * p.x + s * p.z, p.y, c * p.z - s * p.x) * aHow.x;
    n = vec3(c * n.x + s * n.z, n.y, c * n.z - s * n.x);
    p += aAt.xyz;
    if (flag == 5) {
        float t = uTime * 1.3 + aHow.z + p.x * 0.07;
        float gust = 0.6 + 0.4 * sin(uTime * 0.41 + p.x * 0.03) + 0.25 * sin(uTime * 0.97 + p.x * 0.11);
        float sway = aUv.y * uWind * aHow.x;
        p.x += sway * (0.30 * gust + 0.12 * sin(t * 1.7 + aUv.x) + 0.05 * sin(t * 5.3 + aUv.x * 3.0));
        p.z += sway * (0.10 * sin(t * 1.3 + aUv.x * 2.0) + 0.04 * sin(t * 6.1 + aUv.x * 5.0));
        p.y -= sway * 0.10 * sin(t * 2.1 + aUv.x * 1.7);
    }
    vTint = vec4(mix(aTint.rgb, vec3(0.74, 0.66, 0.42) * (0.5 + 0.7 * aTint.g), aHow.y * 0.6), aTint.a);
#endif
    vPos = p;
    vNormal = n;
#else
    vec3 p = aPos;
#ifdef PEOPLE
    p += (aShut.xyz * uLive.x + aGlad.xyz * uLive.y) * 0.016;
#endif
    bool hair = uWet > 0.0 && aUv.y > 0.0 && int(aStuff.y + 0.5) == 5;
    if (hair) {
        // wet, the hair lies close and hangs together in points
        float wet = uWet * aUv.y;
        p -= aNormal * aUv.x * uWet * 0.86;
        vec3 lock = (floor(p * 46.0) + 0.5) / 46.0 - p;
        p += (lock - aNormal * dot(lock, aNormal)) * wet * 0.85;
    }
    vPos = (uPut * vec4(p, 1.0)).xyz;
    if (hair) vPos.y -= uWet * aUv.y * 0.010;
    vNormal = mat3(uPut) * aNormal;
    vTint = aTint;
#endif
    vStuff = vec3(aStuff.xy, aStuff.z / 255.0);
    vUv = aUv;
    vDay = aStuff.w / 255.0;
    vOwn = aPos;
    gl_Position = uVP * vec4(vPos, 1.0);
#ifdef PEOPLE
    if (uCast > 1.5) {
        // what is seen in the lacquer over the keys: drawn close before it, what is farther in a little farther
        highp vec3 d = vPos - uEye;
        highp float t = (uBoard.w - dot(uBoard.xyz, uEye)) / dot(uBoard.xyz, d);
        gl_Position = uVP * vec4(uEye + d * clamp(t, 0.01, 1.0) * (0.974 + 0.014 * clamp(1.0 - t, 0.0, 1.0)), 1.0);
    }
#endif
}
