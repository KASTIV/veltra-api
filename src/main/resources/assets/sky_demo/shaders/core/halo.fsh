#version 330
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
void main(){
    float r = length(uv * 2.0 - 1.0);
    float glow = 1.0 - smoothstep(0.0, 0.17, abs(r - 0.82));
    fragColor = vec4(tint.rgb, tint.a * glow);
}
