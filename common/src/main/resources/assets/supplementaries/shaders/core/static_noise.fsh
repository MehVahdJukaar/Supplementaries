#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>

uniform sampler2D Sampler0;

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

const int NoiseSpeed = 10;
const int NoiseScale = 10000;

const float PHI = 1.61803398874989484820459; // Φ = Golden Ratio

float gold_noise(in vec2 xy, in float seed){
    return fract(tan(distance(xy * PHI, xy) * seed) * xy.x);
}

void main() {
    float seed = fract(GameTime*NoiseSpeed); // fractional base seed
    vec4 color = vec4 (
        gold_noise(texCoord0*NoiseScale, seed + 0.1), // r
        gold_noise(texCoord0*NoiseScale, seed + 0.2),  // g
        gold_noise(texCoord0*NoiseScale, seed + 0.3), // b
        gold_noise(texCoord0*NoiseScale, seed + 0.4));// α

    vec4 textColor = texture(Sampler0, texCoord0);

    // hack: vertex alpha is how much noise we want, nothing blends here
    float intensity = vertexColor.a;

    textColor.rgb *= vertexColor.rgb * ColorModulator.rgb;
    textColor.rgb = mix(overlayColor.rgb, textColor.rgb, overlayColor.a);
    textColor *= lightMapColor;
    textColor = apply_fog(textColor, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
    fragColor = vec4(mix(textColor.rgb, color.rgb, intensity), 1.0);
}
