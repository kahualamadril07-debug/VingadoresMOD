package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.compat.PositionTextureVertex;
import com.fiskmods.heroes.client.compat.TexturedQuad;

public class Tbl5TexturedQuad extends TexturedQuad {
   public Tbl5TexturedQuad(PositionTextureVertex[] vertices, float minU, float minV, float maxU, float maxV, float width, float height) {
      super(vertices);
      float f = 0.0F / width;
      float f1 = 0.0F / height;
      vertices[0] = vertices[0].setTexturePosition(maxU / width - f, minV / height + f1);
      vertices[1] = vertices[1].setTexturePosition(minU / width + f, minV / height + f1);
      vertices[2] = vertices[2].setTexturePosition(minU / width + f, maxV / height - f1);
      vertices[3] = vertices[3].setTexturePosition(maxU / width - f, maxV / height - f1);
   }
}
