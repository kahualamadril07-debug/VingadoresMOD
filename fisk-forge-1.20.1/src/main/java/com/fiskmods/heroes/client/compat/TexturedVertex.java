package com.fiskmods.heroes.client.compat;

import com.fiskmods.heroes.client.compat.util.vector.Vector3f;

/** Classe fiel de net.minecraft.client.model.TexturedVertex (1.7.10) — removida no 1.20.1. */
public class TexturedVertex {
   public Vector3f vector3D;
   public float texturePositionX;
   public float texturePositionY;

   public TexturedVertex(float x, float y, float z, float u, float v) {
      this.vector3D = new Vector3f(x, y, z);
      this.texturePositionX = u;
      this.texturePositionY = v;
   }
   public TexturedVertex setTexturePosition(float u, float v) {
      this.texturePositionX = u;
      this.texturePositionY = v;
      return this;
   }
}
