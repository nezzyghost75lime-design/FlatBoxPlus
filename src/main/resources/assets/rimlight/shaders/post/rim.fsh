#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform RimConfig {
    vec4 E; // x far plane, y near plane
    vec4 F; // x rim strength, y rim range (blocks), z rim thickness (px at 1080p)
};

in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

float linearDepth(float d) {
    float z = d * 2.0 - 1.0;
    return 2.0 * E.y * E.x / (E.x + E.y - z * (E.x - E.y));
}

void main() {
    vec2 size = vec2(textureSize(InSampler, 0));
    float scale = size.y / 1080.0;
    vec2 uv = texCoord;
    vec3 col = texture(InSampler, uv).rgb;

    float d0 = linearDepth(texture(DepthSampler, uv).r);
    if (d0 < F.y) {
        float px = max(1.0, F.z * scale);
        vec2 lightDir = normalize(vec2(-0.55, 0.85));
        float rim = 0.0;
        for (int i = 0; i < 8; i++) {
            float a = float(i) * 0.785398;
            vec2 dir = vec2(cos(a), sin(a));
            float dn = linearDepth(texture(DepthSampler, uv + dir * px / size).r);
            float edge = clamp((dn - d0) / (d0 * 0.05 + 0.08), 0.0, 1.0);
            // Edges that face the light shine most; the rest keeps a faint shine.
            float facing = 0.3 + 0.7 * max(dot(vec2(dir.x, -dir.y), lightDir), 0.0);
            rim = max(rim, edge * facing);
        }
        float fade = 1.0 - smoothstep(F.y * 0.75, F.y, d0);
        col = mix(col, vec3(1.0), clamp(rim * fade * F.x, 0.0, 1.0));
        col += vec3(1.0, 0.97, 0.9) * rim * fade * F.x * 0.25 * (0.5 + luma(col));
    }
    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
