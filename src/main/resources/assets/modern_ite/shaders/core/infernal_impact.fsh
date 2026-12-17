#version 150
// The first exposure inks the scene. Reverse once, then let warm colour bleed back in.
uniform sampler2D Sampler0;
uniform vec4 Impact; // age in ticks, accessibility scale, projected centre
in vec2 uv;
out vec4 fragColor;

float hash(float x) {
    return fract(sin(mod(x, 628.0) * 13.723) * 4375.38);
}

float luma(vec2 p) {
    return dot(texture(Sampler0, clamp(p, 0.0, 1.0)).rgb, vec3(0.26, 0.63, 0.11));
}

void main() {
    float t = Impact.x;
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 d = (uv - Impact.zw) * vec2(size.x / size.y, 1.0);
    float r = length(d);
    float a = atan(d.y, d.x + 0.000001);
    vec3 scene = texture(Sampler0, uv).rgb;
    vec2 px = vec2(max(1.0, size.y / 540.0)) / size;
    vec2 gradient = vec2(luma(uv + vec2(px.x, 0)) - luma(uv - vec2(px.x, 0)),
                         luma(uv + vec2(0, px.y)) - luma(uv - vec2(0, px.y)));
    float edge = smoothstep(0.10, 0.24, length(gradient));
    float tone = smoothstep(0.46, 0.51, luma(uv) + 0.055 - 0.30 * r);
    float ink = mix(tone, 1.0 - tone, edge);

    // Uneven pen strokes converge on the detonation. Hold each drawing still for a few ticks.
    float sector = a * 38.0 + 119.0 + step(4.0, t) * 29.0;
    float lengthBias = hash(floor(sector));
    float stroke = abs(fract(sector) - 0.5);
    float taper = clamp((r - 0.12 - 0.83 * lengthBias) * 1.2, 0.0, 1.0);
    float lines = 1.0 - smoothstep(taper * 0.26, taper * 0.26 + 0.018, stroke);
    float star = 0.03 + 0.008 * min(t, 6.0) + 0.052 * pow(hash(floor(sector)), 3.0);
    star += 0.39 * exp(-abs(sin(a)) * 24.0) + 0.31 * exp(-abs(cos(a)) * 19.0);
    float burst = 1.0 - smoothstep(star, star + 0.004, r);
    float arc = 1.0 - smoothstep(0.001, 0.005, abs(r - 0.095 - 0.033 * t));
    ink = mix(ink, 1.0 - ink, lines * smoothstep(0.0, 0.12, taper));
    ink = mix(ink, 1.0 - ink, max(burst, arc));
    float exposure = t < 4.0 ? ink : 1.0 - ink;
    // Keep bright shader-pack skies and fog in two ink tones, with a narrow antialiased edge.
    vec3 paper = vec3(mix(0.014, 0.986, smoothstep(0.25, 0.75, exposure)));
    // The fire regains colour before the scenery. Let the outline and the peripheral streaks
    // die away gradually instead of flickering between additional positive/negative frames.
    float recovery = smoothstep(21.0, 60.0, t);
    float hot = smoothstep(0.22, 0.6, scene.r - scene.b) * smoothstep(0.5, 0.92, scene.r);
    float mono = smoothstep(0.12, 0.85, luma(uv)) - edge * 0.32;
    mono += (0.36 - 0.36 * smoothstep(8.0, 31.0, t)) * exp(-r * 2.5);
    mono += (arc * 0.55 - lines * taper * 0.56) * (1.0 - smoothstep(12.0, 44.0, t));
    vec3 graded = mix(vec3(clamp(mono, 0.0, 1.0)), scene, max(recovery, hot * smoothstep(11.0, 20.0, t)));
    vec3 colour = mix(paper, graded, smoothstep(7.0, 14.0, t));
    fragColor = vec4(mix(scene, colour, Impact.y), 1.0);
}
