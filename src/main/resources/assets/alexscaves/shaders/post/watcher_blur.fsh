#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;
uniform sampler2D BlurSampler;

in vec2 texCoord;

out vec4 fragColor;

const float FOV = 70.0;

void main() {
    vec4 ScaledTexel = texture(InSampler, texCoord);
    vec4 BlurTexel = texture(BlurSampler, texCoord);
    float distance = length(vec3(1.0, (2.0 * texCoord - 1.0) * vec2(ScreenSize.x / ScreenSize.y, 1.0) * tan(radians(FOV / 2.0))));
    float circleDistance = (distance * distance);
    vec4 OutTexel = ScaledTexel - BlurTexel + BlurTexel * circleDistance;
    fragColor = vec4(OutTexel.rgb, 1.0);
}
