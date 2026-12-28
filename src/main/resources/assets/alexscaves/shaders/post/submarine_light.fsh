#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

const float FOV = 70.0;
const float exposure = 100.1;
const float AOE = 15.0;
// what the 1.21.1 shader got from a cleared depth buffer
const float depth = 500.0;

// Runs over the world before the hand and the submarine are drawn, the only things its depth test used to leave out
void main() {
    float distance = length(vec3(1.0, (2.0 * texCoord - 1.0) * vec2(ScreenSize.x / ScreenSize.y, 1.0) * tan(radians(FOV / 2.0))) * depth);
    vec2 uv = texCoord;
    float d = sqrt(pow(abs(uv.x - 0.5), 2.0) + pow(abs(uv.y - 0.5), 2.0));
    d = exp(-(d * AOE)) * exposure / (distance * 0.01);
    fragColor = vec4(texture(InSampler, texCoord).rgb * clamp(1.0 + d, 0.0, 10.0), 1.0);
}
