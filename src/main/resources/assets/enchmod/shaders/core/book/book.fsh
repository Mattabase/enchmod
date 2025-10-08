#version 150

in vec4 vertexColor;
in vec2 texCoord;

uniform sampler2D Sampler0;

out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord);
    //fragColor = vec4(texCoord, 0.0, 1.0);
}
