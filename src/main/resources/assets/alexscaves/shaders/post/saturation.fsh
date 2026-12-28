#version 330

uniform sampler2D InSampler;

layout(std140) uniform SaturationConfig {
    float Saturation;
};

in vec2 texCoord;

out vec4 fragColor;

const vec3 Gray = vec3(0.3, 0.59, 0.11);

void main() {
    vec3 OutColor = texture(InSampler, texCoord).rgb;
    float Luma = dot(OutColor, Gray);
    vec3 Chroma = OutColor - Luma;
    fragColor = vec4((Chroma * Saturation) + Luma, 1.0);
}
