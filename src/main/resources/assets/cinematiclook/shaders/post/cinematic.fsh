#version 330

uniform sampler2D InSampler;

layout(std140) uniform CinematicConfig {
    vec4 A; // x aberration, y vignette, z grain, w bloom strength
    vec4 B; // x bloom threshold, y bloom radius (px at 1080p), z saturation, w contrast
    vec4 C; // rgb colour multiplier (warmth), w = enchantment glint glow
};

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

void main() {
    vec2 size = vec2(textureSize(InSampler, 0));
    vec2 uv = texCoord;
    vec2 c = uv - 0.5;
    float aspect = size.x / size.y;
    float dist = length(c * vec2(aspect, 1.0));

    // Chromatic aberration: red and blue slide apart, more towards the edges.
    vec2 dir = c * A.x * 0.016 * (0.25 + dist * 1.6);
    vec3 col;
    col.r = texture(InSampler, uv + dir).r;
    col.g = texture(InSampler, uv).g;
    col.b = texture(InSampler, uv - dir).b;

    // Bloom: gather the bright parts around this pixel and add them back softly.
    if (A.w > 0.0) {
        float scale = size.y / 1080.0;
        vec3 glow = vec3(0.0);
        for (int i = 0; i < 24; i++) {
            float t = (float(i) + 0.5) / 24.0;
            float ang = float(i) * 2.39996;
            float r = sqrt(t) * B.y * scale * 2.0;
            vec2 off = vec2(cos(ang), sin(ang)) * r / size;
            vec3 s = texture(InSampler, uv + off).rgb;
            float l = dot(s, vec3(0.299, 0.587, 0.114));
            float k = clamp((l - B.x) / max(1.0 - B.x, 0.05), 0.0, 1.0);
            glow += s * k * k;
        }
        col += glow / 24.0 * A.w * 4.0;
    }

    // Enchantment glint glow: the purple shimmer on enchanted items shines a little.
    if (C.w > 0.0) {
        float scale = size.y / 1080.0;
        vec3 shine = vec3(0.0);
        for (int i = 0; i < 16; i++) {
            float t = (float(i) + 0.5) / 16.0;
            float ang = float(i) * 2.39996;
            float r = sqrt(t) * 6.0 * scale;
            vec3 s = texture(InSampler, uv + vec2(cos(ang), sin(ang)) * r / size).rgb;
            float purple = clamp((s.b - s.g * 1.7) * 3.0, 0.0, 1.0) * step(0.18, s.r);
            shine += s * purple;
        }
        col += shine / 16.0 * C.w * 3.0;
    }

    // Colour grading.
    float luma = dot(col, vec3(0.299, 0.587, 0.114));
    col = mix(vec3(luma), col, B.z);
    col = (col - 0.5) * B.w + 0.5;
    col *= C.rgb;

    // Vignette.
    col *= 1.0 - A.y * smoothstep(0.30, 0.95, dist * 1.25);

    // Film grain.
    col += (hash(gl_FragCoord.xy) - 0.5) * A.z * 0.12;

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
