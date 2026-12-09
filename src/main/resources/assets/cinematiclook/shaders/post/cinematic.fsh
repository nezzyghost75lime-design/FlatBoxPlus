#version 330

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform CinematicConfig {
    vec4 A; // x bloom, y bloom threshold, z bloom radius (px at 1080p), w fire glow
    vec4 B; // x spider-verse split, y saturation, z contrast, w colour theme strength
    vec4 C; // rgb theme shadow colour, w blur amount (0 = none)
    vec4 D; // rgb theme highlight colour, w blur start distance (blocks)
    vec4 E; // x far plane, y near plane, z max blur radius (px at 1080p)
    vec4 F; // x rim light strength, y rim range (blocks), z rim thickness (px at 1080p)
};

in vec2 texCoord;
out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

// Fire and lava: strongly orange, bright, little blue.
float fireMask(vec3 s) {
    return clamp((s.r - 0.75) * 6.0, 0.0, 1.0)
         * clamp((s.g - 0.2) * 5.0, 0.0, 1.0)
         * clamp((0.6 - s.b) * 4.0, 0.0, 1.0)
         * step(s.g, s.r * 0.95);
}

// Spider-Verse split: red and blue slide apart sideways.
vec3 fetch(vec2 uv, vec2 split) {
    if (B.x <= 0.0) {
        return texture(InSampler, uv).rgb;
    }
    return vec3(texture(InSampler, uv + split).r, texture(InSampler, uv).g, texture(InSampler, uv - split).b);
}

float linearDepth(float d) {
    float z = d * 2.0 - 1.0;
    return 2.0 * E.y * E.x / (E.x + E.y - z * (E.x - E.y));
}

void main() {
    vec2 size = vec2(textureSize(InSampler, 0));
    float scale = size.y / 1080.0;
    vec2 uv = texCoord;
    vec2 split = vec2(B.x * 0.014, B.x * 0.0035);

    vec3 col = fetch(uv, split);

    // Background blur while moving: near things stay sharp, far things get soft.
    if (C.w > 0.0) {
        float d = linearDepth(texture(DepthSampler, uv).r);
        float far = smoothstep(D.w, D.w * 4.0 + 8.0, d);
        float radius = C.w * far * E.z * scale;
        if (radius > 0.5) {
            vec3 sum = col;
            float wsum = 1.0;
            for (int i = 0; i < 20; i++) {
                float t = (float(i) + 0.5) / 20.0;
                float ang = float(i) * 2.39996;
                vec2 off = vec2(cos(ang), sin(ang)) * sqrt(t) * radius / size;
                // Don't pull sharp near things into the blurred background.
                float sd = linearDepth(texture(DepthSampler, uv + off).r);
                float w = step(D.w * 0.6, sd) ;
                sum += fetch(uv + off, split) * w;
                wsum += w;
            }
            col = sum / wsum;
        }
    }

    // Rim light: a thin bright edge where a near thing meets something farther behind it.
    if (F.x > 0.0) {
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
            vec3 base = texture(InSampler, uv).rgb;
            col = mix(col, vec3(1.0), clamp(rim * fade * F.x, 0.0, 1.0));
            col += vec3(1.0, 0.97, 0.9) * rim * fade * F.x * 0.25 * (0.5 + luma(base));
        }
    }

    // World pass (before the hand is drawn) only does blur and rim light.
    if (E.w < 1.5) {
        fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
        return;
    }

    // Glow: bright things and fire shine softly.
    if (A.x > 0.0 || A.w > 0.0) {
        vec3 glow = vec3(0.0);
        vec3 fireGlow = vec3(0.0);
        for (int i = 0; i < 24; i++) {
            float t = (float(i) + 0.5) / 24.0;
            float ang = float(i) * 2.39996;
            float r = sqrt(t) * A.z * scale * 2.0;
            vec3 s = texture(InSampler, uv + vec2(cos(ang), sin(ang)) * r / size).rgb;
            float k = clamp((luma(s) - A.y) / max(1.0 - A.y, 0.05), 0.0, 1.0);
            glow += s * k * k;
            fireGlow += s * fireMask(s);
        }
        col += glow / 24.0 * A.x * 4.0;
        col += fireGlow / 24.0 * A.w * 5.0;
        // The fire itself gets a little brighter too.
        vec3 here = texture(InSampler, uv).rgb;
        col += here * fireMask(here) * A.w * 0.35;
    }

    // Colour theory shading.
    if (B.w > 0.0) {
        float l = luma(col);
        float shadowW = 1.0 - smoothstep(0.0, 0.65, l);
        float lightW = smoothstep(0.35, 1.0, l);
        vec3 graded = col + (C.rgb - 0.5) * 0.45 * shadowW + (D.rgb - 0.5) * 0.45 * lightW;
        col = mix(col, graded, B.w);
    }

    float l2 = luma(col);
    col = mix(vec3(l2), col, B.y);
    col = (col - 0.5) * B.z + 0.5;

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
