package com.fiskmods.heroes.client.model.shape;

import com.fiskmods.heroes.client.compat.PositionTextureVertex;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.phys.Vec3;

public class DrawnShape {
   public PositionTextureVertex[] vertexPositions;
   public int vertexMode;

   public DrawnShape(int mode, PositionTextureVertex... vertices) {
      this.vertexPositions = vertices;
      this.vertexMode = mode;
   }

   public DrawnShape(int mode, float u, float v, Vec3... vectors) {
      this.vertexPositions = new PositionTextureVertex[vectors.length];
      this.vertexMode = mode;

      for (int i = 0; i < vectors.length; i++) {
         this.vertexPositions[i] = new PositionTextureVertex(vectors[i], u, v);
      }
   }

   public DrawnShape(int mode, Vec3... vectors) {
      this(mode, 0.0F, 0.0F, vectors);
   }

   public void draw(Tessellator tessellator, float scale) {
      boolean flag = (this.vertexMode & 2896) == 2896;
      tessellator.startDrawing(this.vertexMode & -2897);
      if (this.vertexPositions.length > 2 && !flag) {
         Vec3 vec3 = this.vertexPositions[1].vector3D.subtract(this.vertexPositions[0].vector3D);
         Vec3 vec31 = this.vertexPositions[1].vector3D.subtract(this.vertexPositions[2].vector3D);
         Vec3 vec32 = vec31.crossProduct(vec3).normalize();
         tessellator.setNormal((float)vec32.xCoord, (float)vec32.yCoord, (float)vec32.zCoord);
      }

      for (PositionTextureVertex vertex : this.vertexPositions) {
         tessellator.addVertexWithUV(
            (float)vertex.vector3D.xCoord * scale,
            (float)vertex.vector3D.yCoord * scale,
            (float)vertex.vector3D.zCoord * scale,
            vertex.texturePositionX,
            vertex.texturePositionY
         );
      }

      tessellator.draw();
   }
}
