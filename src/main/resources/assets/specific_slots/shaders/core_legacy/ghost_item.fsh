#version 330

#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a == 0.0) {
        discard;
    }
    vec3 straight = texel.rgb / texel.a;
    float luma = dot(straight, vec3(0.299, 0.587, 0.114));
    vec3 gray = vec3(mix(0.5, luma, vertexColor.g) * vertexColor.b * 2.0);
    vec3 color = clamp(mix(gray, straight, vertexColor.r), 0.0, 1.0);
    float alpha = texel.a * vertexColor.a;
    fragColor = vec4(color * alpha, alpha) * ColorModulator;
}
