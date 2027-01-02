#version 150

// Port core (1.21.1) do silhouette.fsh original (#version 120): varying->in,
// gl_FragColor->fragColor; o sampler declarado no JSON como "Sampler0" (unidade 0),
// ligada em runtime a textura da arma (ver WeaponRenderer.renderSilhouette).

uniform sampler2D Sampler0;

in vec2 texCoord;
in vec4 color;

out vec4 fragColor;

void main() {
    fragColor = color * vec4(1, 1, 1, texture(Sampler0, texCoord).a);
}
