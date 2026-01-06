#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

float fetch(vec2 increment) {
    return texture(DiffuseSampler, texCoord + oneTexel * increment).a;
}

void main() {
    float c = fetch(vec2(0.0, 0.0));
    float yp = fetch(vec2(0.0, 1.0));
    float yn = fetch(vec2(0.0, -1.0));
    float xp = fetch(vec2(1.0, 0.0));
    float xn = fetch(vec2(-1.0, 0.0));

    float total = c + yp + yn + xp + xn;


    if (total > 0.0) {
        fragColor = vec4(0.0, 0.0, 0.0, 1.0);
    } else {
        fragColor = vec4(0.0, 0.0, 0.0, 0.0);
    }
}
