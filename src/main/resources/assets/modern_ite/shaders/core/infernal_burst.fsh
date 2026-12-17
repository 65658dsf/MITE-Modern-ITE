#version 150
// NingMeng123. All distances below are in blocks at adult scale.
uniform sampler2D Sampler0;
uniform mat4 ViewProjection;
uniform vec4 Center;  // camera-relative detonation, scale
uniform vec4 Shape;   // time, height, crown radius, turbulence offset
uniform int Samples;
in vec3 ray;
out vec4 fragColor;

float noise(vec3 p) {
    vec3 cell = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    vec2 uv = cell.xy + f.xy + cell.z * vec2(37, 17);
    vec2 layers = textureLod(Sampler0, (uv + 0.5) / 256.0, 0.0).rg;
    return mix(layers.r, layers.g, f.z);
}

float joinSoft(float a, float b, float width) {
    float k = max(width - abs(a - b), 0.0);
    return min(a, b) - 0.25 * k * k / width;
}

// The hot torus rolls outward under a broad ash dome. A flared chimney joins
// its underside to a separate fast, low wall of debris rushing over the ground.
float field(vec3 p, float crown, float ground, out vec3 region) {
    float h = Shape.y, radius = Shape.z;
    float r = length(p.xz);
    float y = p.y - h;
    float u = clamp(p.y / h, 0.0, 1.0);
    float lip = length(vec2(r - 0.68 * radius, y * 1.15)) - 0.32 * radius;
    float dome = length(vec2(r * mix(1.0, 0.43, crown), y - 4.5 * crown)) - radius * mix(1.0, 0.35, crown);
    float cap = joinSoft(dome, lip, 3.0 * crown + 0.1);
    float waist = 4.6 + 10.0 * pow(1.0 - u, 4.0) + 18.0 * pow(u, 6.0);
    float stem = max(r - waist, max(-p.y - 1.0, y + 2.0)) + (1.0 - crown) * 19.0;
    float dust = length(vec2((r - ground * 0.77) * 0.62, 1.12 * (p.y - 1.9))) - min(6.0, ground * 0.22);
    dust = min(dust, max(p.y - 1.8, r - ground * 0.62));
    region = vec3(r, y, smoothstep(-3.0, 1.0, min(cap, stem) - dust));
    return joinSoft(joinSoft(cap, stem, 4.0), dust, 2.0);
}

void main() {
    float t = Shape.x, h = Shape.y, radius = Shape.z;
    float crown = smoothstep(18.0, 74.0, t);
    float ground = 37.0 * (1.0 - exp(-t * 0.032));
    float width = max(ground, radius) + 10.0;
    vec3 eye = -Center.xyz / Center.w;
    vec3 dir = normalize(ray);
    vec3 low = (vec3(-width, -5.0, -width) - eye) / dir;
    vec3 high = (vec3(width, h + 28.0, width) - eye) / dir;
    vec3 a = min(low, high), b = max(low, high);
    float start = max(max(a.x, a.y), max(a.z, 0.03));
    float end = min(min(b.x, b.y), b.z);
    if (end <= start) discard;

    float cool = smoothstep(128.0, 279.0, t);
    float scatter = smoothstep(230.0, 355.0, t);
    float speed = min(t, 150.0) + 50.0 * (1.0 - exp(-max(t - 150.0, 0.0) * 0.02));
    float stepSize = max(0.48, (end - start) / float(Samples));
    float jitter = fract(52.982 * fract(dot(gl_FragCoord.xy, vec2(0.06711, 0.00584))));
    float travel = start + stepSize * jitter;
    vec4 sum = vec4(0);
    float first = end;
    for (int i = 0; i < Samples && travel < end && sum.a < 0.987; ++i) {
        vec3 p = eye + travel * dir;
        vec3 region;
        float d = field(p, crown, ground, region);
        if (d > 7.0) {
            travel += max(stepSize, (d - 4.0) * 0.88);
            continue;
        }
        float r = region.x, y = region.y, dust = region.z;
        float cap = smoothstep(-19.0, -5.0, y);
        // The centre rises, the rim folds over, and the cooler ground surge moves radially.
        vec3 q = p;
        float turn = speed * 0.041 + r * 0.13;
        q.y -= mix(speed * 0.27, h + 3.8 * sin(turn), cap);
        q.xz -= p.xz / max(r, 1.0) * (cap * 4.6 * cos(turn) + dust * ground * 0.54);
        q += Shape.w;
        float n = noise(q * 0.19);
        float curls = noise(q.yzx * 0.39 + n * 1.75);
        float detail = noise(q.zxy * 0.85 + curls);
        float fine = noise(q * 1.82 + n);
        float billow = dot(vec4(n, curls, detail, fine) - 0.5, vec4(0.54, 0.27, 0.13, 0.06));
        float turbulent = d - (8.0 + 7.0 * cap) * billow;
        turbulent += scatter * (6.0 + dust * 4.0);
        float density = 1.0 - smoothstep(-2.5, 1.75, turbulent);
        if (density > 0.003) {
            float edge = 1.0 - smoothstep(-3.0, 1.5, turbulent);
            float light = 0.18 + 0.82 * n * curls + 0.24 * detail;
            float flames = 0.82 - 0.36 * crown + 0.27 * edge + 0.61 * billow + 0.34 * (detail - 0.5);
            // Heat is strongest in the molten throat and in the underside of the rolling lip.
            flames += 0.34 * exp(-abs(y + 6.5) * 0.19) * crown;
            flames -= cap * (0.38 * smoothstep(0.53, 1.0, r / radius) + 0.40 * smoothstep(-2.0, 10.0, y));
            flames += (1.0 - crown) * (0.53 - 0.55 * r / radius);
            flames -= 0.83 * dust + 1.08 * cool;
            vec3 ash = mix(vec3(0.068, 0.049, 0.057), vec3(0.43, 0.38, 0.34), light);
            ash += 0.18 * cap * smoothstep(4.0, 14.0, y);
            ash += vec3(0.23, 0.09, 0.014) * (1.0 - cool) * dust * smoothstep(0.1, 0.68, n) * exp(-r * 0.035);
            vec3 colour = mix(ash, vec3(0.71, 0.102, 0.016), smoothstep(0.01, 0.37, flames));
            colour = mix(colour, vec3(1.0, 0.43, 0.025), smoothstep(0.31, 0.58, flames));
            colour = mix(colour, vec3(1.0, 0.91, 0.39), smoothstep(0.53, 0.86, flames));
            colour = mix(colour, vec3(1.0, 1.0, 0.96), smoothstep(0.75, 1.1, flames));
            float opacity = 1.0 - exp(-stepSize * density * mix(0.69, 0.075, scatter));
            if (sum.a < 0.04) first = travel;
            sum += vec4(colour, 1.0) * (1.0 - sum.a) * opacity;
        }
        travel += stepSize;
    }
    if (sum.a < 0.01) discard;
    vec4 clip = ViewProjection * vec4(dir * first * Center.w, 1.0);
    gl_FragDepth = 0.5 + 0.5 * clip.z / clip.w;
    fragColor = vec4(sum.rgb / sum.a, sum.a * (1.0 - smoothstep(292.0, 360.0, t)));
}
