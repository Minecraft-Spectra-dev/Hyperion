#version 150
in vec2 uv;
in vec4 tint;
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
out vec4 result;
void main() {
    result = texture(Sampler0, uv) * tint * ColorModulator;
    if (result.a <= 0.0) discard;
}
