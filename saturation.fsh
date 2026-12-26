#version 330

uniform sampler2D InSampler;
in vec2 texCoord;

layout(std140) uniform SatConfig {
    float Saturation;
};

out vec4 fragColor;

void main() {
    vec4 c = texture(InSampler, texCoord);
    float gray = dot(c.rgb, vec3(0.299, 0.587, 0.114));
    fragColor = vec4(clamp(mix(vec3(gray), c.rgb, Saturation), 0.0, 1.0), c.a);
}
