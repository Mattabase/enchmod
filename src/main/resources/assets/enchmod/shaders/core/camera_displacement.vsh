#version 150

#moj_import <lodestone:common_math.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
uniform float VertexOffset;

out vec4 vertexColor;
out float vertexDistance;
out vec2 texCoord0;
out vec2 texCoord2;

void main() {
    vec3 camDir = -Position;
    vec3 camDirNormalized = normalize(camDir);
    float camDistance = length(camDir);
    vec3 tempPos = Position;
    tempPos += min(VertexOffset, camDistance - 0.1) * camDirNormalized;
    vec4 pos = vec4(tempPos, 1.0);
    vec4 viewPos = ModelViewMat * pos;
    gl_Position = ProjMat * viewPos;


    vertexColor = Color * texelFetch(Sampler2, UV2 / 16, 0);
    vertexDistance = fogDistance(pos.xyz, FogShape);

    texCoord0 = UV0;
    texCoord2 = UV2;
}
