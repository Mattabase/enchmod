#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

bool approxEqualRGB(vec3 a, vec3 b, float eps) {
    vec3 d = abs(a - b);
    return max(d.r, max(d.g, d.b)) <= eps;
}

// This can definitely be improved its so ugly
vec3 mapColors(vec3 colorYP, vec3 colorYN, vec3 colorXP, vec3 colorXN) {
    float eps = 0.5/255;
    const vec3 notFoundColor = vec3(1,0,0);

    const vec3[] goldColorsTop = vec3[3](
    vec3(255, 231, 0)/255,
    vec3(249, 193, 0)/255,
    vec3(210, 170, 30)/255
    );
    vec3 goldColorTop = vec3(106, 48, 26)/255;
    //goldColorTop = vec3(0.0, 0.0, 1.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < goldColorsTop.length(); i++) {
        if (approxEqualRGB(colorYN, goldColorsTop[i], eps)) {
            return goldColorTop;
        }
    }

    const vec3[] goldColorsSides = vec3[4](
    vec3(255, 231, 0)/255,
    vec3(249, 193, 0)/255,
    vec3(210, 170, 30)/255,
    vec3(149, 97, 5)/255 // Special case due to projection adding thickness, may change later
    );
    vec3 goldColorSide = vec3(44, 24, 0)/255;
    //goldColorSide = vec3(0.0, 1.0, 0.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < goldColorsSides.length(); i++) {
        if (approxEqualRGB(colorXP, goldColorsSides[i], eps) || approxEqualRGB(colorXN, goldColorsSides[i], eps)) {
            return goldColorSide;
        }
    }

    const vec3[] goldColorsBottom = vec3[3](
    vec3(255, 231, 0)/255,
    vec3(176, 124, 11)/255,
    vec3(149, 97, 5)/255
    );
    vec3 goldColorBottom = vec3(28, 15, 0)/255;
    //goldColorBottom = vec3(1.0, 0.0, 1.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < goldColorsBottom.length(); i++) {
        if (approxEqualRGB(colorYP, goldColorsBottom[i], 0.25)) { // What :(
            return goldColorBottom;
        }
    }

    // Leather Sides
    const vec3[] leatherColorsSides = vec3[5](
    vec3(76, 32, 19)/255,
    vec3(106, 48, 26)/255,
    vec3(119, 66, 36)/255,
    vec3(132, 75, 43)/255,
    vec3(151, 77, 56)/255
    );
    vec3 leatherColorSides = vec3(56, 24, 14)/255;
    //leatherColorSides = vec3(1.0, 1.0, 0.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < leatherColorsSides.length(); i++) {
        if (approxEqualRGB(colorXP, leatherColorsSides[i], eps) || approxEqualRGB(colorXN, leatherColorsSides[i], eps)) {
            return leatherColorSides;
        }
    }


    const vec3[] leatherColorsTop = vec3[6](
    vec3(119, 66, 36)/255,
    vec3(132, 75, 43)/255,
    vec3(151, 77, 56)/255,
    vec3(106, 48, 26)/255,
    vec3(76, 32, 19)/255,
    vec3(57, 22, 11)/255
    );
    vec3 leatherColorTop = vec3(56, 24, 14)/255;
    //leatherColorTop = vec3(0.0, 1.0, 1.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < leatherColorsTop.length(); i++) {
        if (approxEqualRGB(colorYN, leatherColorsTop[i], eps)) {
            return leatherColorTop;
        }
    }

    const vec3[] leatherColorsBottom = vec3[3](
    vec3(106, 48, 26)/255,
    vec3(76, 32, 19)/255,
    vec3(56, 24, 14)/255
    );
    vec3 leatherColorBottom = vec3(36, 13, 5)/255;
    //leatherColorBottom = vec3(0.0, 1.0, 1.0); // REMOVE ME, JUST FOR TESTING VISUALLY
    for (int i = 0; i < leatherColorsBottom.length(); i++) {
        if (approxEqualRGB(colorYP, leatherColorsBottom[i], eps) || approxEqualRGB(colorXP, leatherColorsBottom[i], eps) || approxEqualRGB(colorXN, leatherColorsBottom[i], eps)) {
            return leatherColorBottom;
        }
    }

    return notFoundColor;
}

vec4 fetch(vec2 increment) {
    ivec2 texSize = textureSize(DiffuseSampler, 0);
    ivec2 p = ivec2(texCoord * vec2(texSize));
    return texelFetch(DiffuseSampler, p + ivec2(increment), 0);
}

void main() {
    vec4 c = fetch(vec2(0.0, 0.0));
    vec4 yp = fetch(vec2(0.0, 1.0));
    vec4 yn = fetch(vec2(0.0, -1.0));
    vec4 xp = fetch(vec2(1.0, 0.0));
    vec4 xn = fetch(vec2(-1.0, 0.0));

    float total = (c + yp + yn + xp + xn).a;

    vec4 diffuseColor = texture(DiffuseSampler, texCoord);
    bool isOutline = (diffuseColor.a == 0.0 && total > 0.0);
    if (isOutline) {
        vec3 mappedColor = mapColors(yp.rgb, yn.rgb, xp.rgb, xn.rgb);
        if (mappedColor == vec3(1,0,0)) {
            fragColor = diffuseColor;
        } else {
            fragColor = vec4(mappedColor, 1);
        }
    } else {
        fragColor = diffuseColor;
    }
}
