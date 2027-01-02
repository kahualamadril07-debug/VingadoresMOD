#version 150

// Port core (1.21.1) do silhouette.vsh original (#version 120, identico ao shield.vsh):
// gl_ModelViewProjectionMatrix vira ProjMat * ModelViewMat; gl_MultiTexCoord0/gl_Color
// viram os attributes Position/UV0/Color.

in vec3 Position;
in vec2 UV0;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec2 texCoord;
out vec4 color;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = UV0;
    color = Color;
}
