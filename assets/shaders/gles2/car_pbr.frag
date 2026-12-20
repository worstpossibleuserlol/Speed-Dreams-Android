#version 100
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif

const float PI = 3.14159265359;

uniform sampler2D uBaseColorMap;
uniform sampler2D uNormalMap;
uniform sampler2D uOrmMap;

uniform float uUseNormalMap;
uniform float uUseOrmMap;
uniform float uMetallic;
uniform float uRoughness;
uniform float uAmbientOcclusion;
uniform float uClearcoat;
uniform float uClearcoatRoughness;

uniform vec3 uBaseColorFactor;
uniform vec3 uCameraPosition;
uniform vec3 uLightDirection;
uniform vec3 uLightColor;
uniform vec3 uAmbientColor;

varying vec3 vWorldPosition;
varying vec3 vNormal;
varying vec3 vTangent;
varying vec3 vBitangent;
varying vec2 vUV;

vec3 fresnelSchlick(float cosTheta, vec3 f0) {
    return f0 + (1.0 - f0) * pow(1.0 - clamp(cosTheta, 0.0, 1.0), 5.0);
}

float distributionGGX(vec3 n, vec3 h, float roughness) {
    float a = roughness * roughness;
    float a2 = a * a;
    float nDotH = max(dot(n, h), 0.0);
    float nDotH2 = nDotH * nDotH;
    float denominator = nDotH2 * (a2 - 1.0) + 1.0;
    return a2 / max(PI * denominator * denominator, 0.0001);
}

float geometrySchlickGGX(float nDotV, float roughness) {
    float r = roughness + 1.0;
    float k = (r * r) / 8.0;
    return nDotV / max(nDotV * (1.0 - k) + k, 0.0001);
}

float geometrySmith(vec3 n, vec3 v, vec3 l, float roughness) {
    return geometrySchlickGGX(max(dot(n, v), 0.0), roughness)
         * geometrySchlickGGX(max(dot(n, l), 0.0), roughness);
}

void main() {
    vec4 baseSample = texture2D(uBaseColorMap, vUV);
    vec3 albedo = max(baseSample.rgb * uBaseColorFactor, vec3(0.0));

    vec3 n = normalize(vNormal);
    if (uUseNormalMap > 0.5) {
        vec3 tangentNormal = texture2D(uNormalMap, vUV).xyz * 2.0 - 1.0;
        mat3 tbn = mat3(normalize(vTangent), normalize(vBitangent), n);
        n = normalize(tbn * tangentNormal);
    }

    vec3 orm = texture2D(uOrmMap, vUV).rgb;
    float ao = mix(uAmbientOcclusion, uAmbientOcclusion * orm.r, uUseOrmMap);
    float roughness = mix(uRoughness, orm.g, uUseOrmMap);
    float metallic = mix(uMetallic, orm.b, uUseOrmMap);
    roughness = clamp(roughness, 0.08, 1.0);
    metallic = clamp(metallic, 0.0, 1.0);

    vec3 v = normalize(uCameraPosition - vWorldPosition);
    vec3 l = normalize(uLightDirection);
    vec3 h = normalize(v + l);

    float nDotL = max(dot(n, l), 0.0);
    float nDotV = max(dot(n, v), 0.001);
    vec3 f0 = mix(vec3(0.04), albedo, metallic);
    vec3 f = fresnelSchlick(max(dot(h, v), 0.0), f0);
    float d = distributionGGX(n, h, roughness);
    float g = geometrySmith(n, v, l, roughness);
    vec3 specular = (d * g * f) / max(4.0 * nDotV * max(nDotL, 0.001), 0.001);
    vec3 diffuseWeight = (vec3(1.0) - f) * (1.0 - metallic);
    vec3 direct = (diffuseWeight * albedo / PI + specular) * uLightColor * nDotL;

    float coat = clamp(uClearcoat, 0.0, 1.0);
    float coatRoughness = clamp(uClearcoatRoughness, 0.08, 1.0);
    float coatD = distributionGGX(n, h, coatRoughness);
    float coatG = geometrySmith(n, v, l, coatRoughness);
    float coatF = 0.04 + 0.96 * pow(1.0 - max(dot(h, v), 0.0), 5.0);
    vec3 clearcoat = vec3(coat * coatD * coatG * coatF * nDotL) * uLightColor;

    vec3 ambient = uAmbientColor * albedo * clamp(ao, 0.0, 1.0);
    vec3 color = ambient + direct + clearcoat;
    color = color / (color + vec3(1.0));
    color = pow(max(color, vec3(0.0)), vec3(1.0 / 2.2));

    gl_FragColor = vec4(color, baseSample.a);
}
