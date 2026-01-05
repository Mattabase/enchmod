#version 150

uniform sampler2D DiffuseSampler;

uniform vec2 BlurDir;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main() {
    vec2 sampleStep = oneTexel * BlurDir;
    float value = 0.0;
    float radius = 1.0;
    for (int a = -int(radius); a <= int(radius); a++) {
        vec4 s = texture(DiffuseSampler, texCoord + sampleStep * a);
        value += s.a;
    }

    if (value > 0.0) {
        fragColor = vec4(0.0, 0.0, 0.0, 1.0);
    } else {
        fragColor = vec4(0.0, 0.0, 0.0, 0.0);
    }
}
