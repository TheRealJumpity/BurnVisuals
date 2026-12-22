#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

// Vertex layout: DefaultVertexFormat.NEW_ENTITY
//   UV0 = offset of this vertex from the shape centre, in GUI pixels
//   UV1 = half size of the shape (width, height) in quarter pixels
//   UV2 = x: corner radius (quarter px, 12 bits) | mode << 12, y: thickness / softness (quarter px)
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;

out vec4 vColor;
out vec2 vLocal;
flat out vec4 vShape;
flat out int vMode;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vColor = Color * ColorModulator;
    vLocal = UV0;
    vShape = vec4(float(UV1.x), float(UV1.y), float(UV2.x & 0xFFF), float(UV2.y)) * 0.25;
    vMode = (UV2.x >> 12) & 7;
}
