#version 150
in vec3 Position;
uniform mat4 ViewProjection;
out vec3 ray;

void main() {
    gl_Position = vec4(Position, 1.0);
    ray = (inverse(ViewProjection) * gl_Position).xyz;
}
