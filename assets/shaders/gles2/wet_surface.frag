#version 100
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif

uniform sampler2D uBaseColorMap;
uniform sampler2D uWetnessMap;
uniform samplerCube uEnvironmentMap;
uniform float uWetness;
uniform vec3 uCameraPosition;
uniform vec3 uDryTint;
uniform vec3 uWetTint;

varying vec3 vWorldPosition;
varying vec3 vNormal;
varying vec2 vUV;

void main() {
    vec3 base = texture2D(uBaseColorMap, vUV).rgb;
    float mask = texture2D(uWetnessMap, vUV).r;
    float wet = clamp(uWetness * mask, 0.0, 1.0);

    vec3 n = normalize(vNormal);
    vec3 viewDirection = normalize(uCameraPosition - vWorldPosition);
    vec3 reflectionDirection = reflect(-viewDirection, n);
    vec3 environment = textureCube(uEnvironmentMap, reflectionDirection).rgb;

    float fresnel = pow(1.0 - max(dot(n, viewDirection), 0.0), 5.0);
    vec3 drySurface = base * uDryTint;
    vec3 wetSurface = base * uWetTint;
    vec3 reflection = environment * (0.04 + 0.5 * fresnel);

    vec3 color = mix(drySurface, wetSurface + reflection, wet);
    gl_FragColor = vec4(color, 1.0);
}
