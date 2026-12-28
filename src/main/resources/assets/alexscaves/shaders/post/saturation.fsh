#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(std140) uniform SaturationConfig {
    float Saturation;
};

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

const vec3 Gray = vec3(0.3, 0.59, 0.11);

void main() {
    vec3 OutColor = texture(InSampler, texCoord).rgb;
    float Luma = dot(OutColor, Gray);
    vec3 Chroma = OutColor - Luma;
    fragColor = vec4((Chroma * Saturation) + Luma, 1.0);
}
