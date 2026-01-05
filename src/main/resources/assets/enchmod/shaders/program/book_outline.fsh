#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D BookDepthSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main() {
    float bookDepth = texture(BookDepthSampler, texCoord).r;
    if (bookDepth < 0.99) {
        fragColor = vec4(1.0, 1.0, 1.0, 1.0);
    } else {
        fragColor = vec4(0.0, 0.0, 0.0, 0.0);
    }
}
