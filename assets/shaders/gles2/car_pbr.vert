#version 100
precision highp float;

attribute vec3 aPosition;
attribute vec3 aNormal;
attribute vec2 aTexCoord;
attribute vec4 aTangent;

uniform mat4 uModel;
uniform mat4 uViewProjection;
uniform mat3 uNormalMatrix;

varying vec3 vWorldPosition;
varying vec3 vNormal;
varying vec3 vTangent;
varying vec3 vBitangent;
varying vec2 vUV;

void main() {
    vec4 worldPosition = uModel * vec4(aPosition, 1.0);
    vec3 worldNormal = normalize(uNormalMatrix * aNormal);
    vec3 worldTangent = normalize(uNormalMatrix * aTangent.xyz);

    vWorldPosition = worldPosition.xyz;
    vNormal = worldNormal;
    vTangent = worldTangent;
    vBitangent = normalize(cross(worldNormal, worldTangent) * aTangent.w);
    vUV = aTexCoord;

    gl_Position = uViewProjection * worldPosition;
}
