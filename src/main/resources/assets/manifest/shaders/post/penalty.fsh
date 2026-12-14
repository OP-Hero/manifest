#version 150

uniform sampler2D MainSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 texel = 1.0 / vec2(textureSize(MainSampler, 0));

    float center = texture(MainSampler, texCoord).r;
    float up     = texture(MainSampler, texCoord + vec2(0.0,  texel.y)).r;
    float down   = texture(MainSampler, texCoord + vec2(0.0, -texel.y)).r;
    float left   = texture(MainSampler, texCoord + vec2(-texel.x, 0.0)).r;
    float right  = texture(MainSampler, texCoord + vec2( texel.x, 0.0)).r;

    float diff = abs(center - up) + abs(center - down) + abs(center - left) + abs(center - right);
    float isLine = step(0.05, diff);

    vec3 fillColor = vec3(0.0, 0.0, 0.0);
    vec3 lineColor = vec3(0.607843, 0.0, 0.607843);

    fragColor = vec4(mix(fillColor, lineColor, isLine), 1.0);
}
