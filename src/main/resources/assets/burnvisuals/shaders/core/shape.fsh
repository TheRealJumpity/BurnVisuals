#version 330

in vec4 vColor;
in vec2 vLocal;
flat in vec4 vShape;   // halfWidth, halfHeight, radius, thickness/softness (GUI pixels)
flat in int vMode;     // 0 fill, 1 inner outline, 2 outer glow, 3 soft shadow

out vec4 fragColor;

float sdRoundBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    vec2 halfSize = vShape.xy;
    float r = clamp(vShape.z, 0.0, min(halfSize.x, halfSize.y));
    float d = sdRoundBox(vLocal, halfSize, r);
    // One device pixel expressed in GUI pixels: keeps edges crisp at every GUI scale.
    float w = max(fwidth(d), 0.0001);

    float inside = 1.0 - smoothstep(-0.5 * w, 0.5 * w, d);
    float a;
    if (vMode == 0) {
        a = inside;
    } else if (vMode == 1) {
        float t = max(vShape.w, 0.25);
        a = inside * smoothstep(-t - 0.5 * w, -t + 0.5 * w, d);
    } else if (vMode == 2) {
        float s = max(vShape.w, 0.5);
        float k = max(d, 0.0) / s;
        a = exp(-3.0 * k * k) * smoothstep(-w, 0.5 * w, d);
    } else {
        float s = max(vShape.w, 0.5);
        a = 1.0 - smoothstep(-s, s, d);
    }

    float alpha = vColor.a * a;
    if (alpha <= 0.002) {
        discard;
    }
    fragColor = vec4(vColor.rgb, alpha);
}
