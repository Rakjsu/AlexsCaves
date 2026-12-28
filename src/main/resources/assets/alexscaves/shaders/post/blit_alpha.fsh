#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 color = texture(InSampler, texCoord);
    // Post passes no longer blend: this is the alpha blending over an empty target the 1.21.1 blit did
    fragColor = vec4(color.rgb * color.a, color.a * color.a);
}
