#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D BookDepthSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main() {
    vec4 diffuseColor = texture(DiffuseSampler, texCoord);
    float bookDepth = texture(BookDepthSampler, texCoord).r;

    if (diffuseColor.a > 0.01) {
        fragColor = diffuseColor; // Useless shader now, remove from postchain
    } else {
        fragColor = vec4(0.0, 0.0, 0.0, 0.0);
    }
}
