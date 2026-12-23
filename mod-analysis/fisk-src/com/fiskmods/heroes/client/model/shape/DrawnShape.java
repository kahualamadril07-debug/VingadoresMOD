package com.fiskmods.heroes.client.model.shape;

import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;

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
      tessellator.func_78371_b(this.vertexMode & -2897);
      if (this.vertexPositions.length > 2 && !flag) {
         Vec3 vec3 = this.vertexPositions[1].field_78243_a.func_72444_a(this.vertexPositions[0].field_78243_a);
         Vec3 vec31 = this.vertexPositions[1].field_78243_a.func_72444_a(this.vertexPositions[2].field_78243_a);
         Vec3 vec32 = vec31.func_72431_c(vec3).func_72432_b();
         tessellator.func_78375_b((float)vec32.field_72450_a, (float)vec32.field_72448_b, (float)vec32.field_72449_c);
      }

      for (PositionTextureVertex vertex : this.vertexPositions) {
         tessellator.func_78374_a(
            (float)vertex.field_78243_a.field_72450_a * scale,
            (float)vertex.field_78243_a.field_72448_b * scale,
            (float)vertex.field_78243_a.field_72449_c * scale,
            vertex.field_78241_b,
            vertex.field_78242_c
         );
      }

      tessellator.func_78381_a();
   }
}
