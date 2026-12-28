#ifndef ALEXSCAVES_TRANSLUCENT_OUTPUT_GLSL
#define ALEXSCAVES_TRANSLUCENT_OUTPUT_GLSL

#include <minecraft:oit.glsl>

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

// Writes the final color, both for plain blending and for each stage of improved transparency
void write_translucent(vec4 color) {
    #ifdef OIT_ADDITIVE
    // any higher and the surface counts as opaque, hiding what is behind it
    color.a = min(0.99, color.a);
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
        #ifdef OIT_ACCUMULATE
        color = sampleColorForAccumulation(color);
        #endif
    fragColor = color;
    #endif
}

#endif
