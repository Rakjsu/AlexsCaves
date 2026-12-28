#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <alexscaves:translucent_output.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec4 overlayColor;
layout(location = 4) in vec2 texCoord0;

// The emissive translucent entity shader as it was in 1.21.1: it fades out in the fog instead of taking its color
void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1) {
        discard;
    }
    color *= vertexColor * ColorModulator;
#ifndef OIT_ALPHA_ONLY
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
#endif
    write_translucent(color * (1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd)));
}
