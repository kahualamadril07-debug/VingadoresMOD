package com.fiskmods.heroes.client.compat;

/** Classe fiel de net.minecraft.client.model.TexturedQuad (1.7.10) — removida no 1.20.1. */
public class TexturedQuad {
   public TexturedVertex[] vertexPositions;
   public int nVertices;
   public boolean invertNormal;

   public TexturedQuad(TexturedVertex[] vertices) {
      this.vertexPositions = vertices;
      this.nVertices = vertices.length;
   }
   public TexturedQuad(TexturedVertex[] vertices, int texcoordU1, int texcoordV1, int texcoordU2, int texcoordV2, float textureWidth, float textureHeight) {
      this(vertices);
   }
   public void flipFace() { this.invertNormal = !this.invertNormal; }
}
