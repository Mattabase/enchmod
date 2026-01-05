#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D BookSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

void main() {
    vec4 outline = texture(DiffuseSampler, texCoord);
    vec4 book = texture(BookSampler, texCoord);

    fragColor = outline;
    fragColor = mix(fragColor, book, book.a);
}
