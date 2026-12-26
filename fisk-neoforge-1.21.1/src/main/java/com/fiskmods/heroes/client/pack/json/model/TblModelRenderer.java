// Port fiel do original 1.7.10 (Fase 6a) - renderer de cubo tbl v2-4 (com renderScale).
package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class TblModelRenderer extends AbstractTblModelRenderer {
   public final float[] renderScale;

   public TblModelRenderer(TblModelBase model, TblCube c) {
      super(model, c.name);
      this.mirror = c.txMirror;
      this.textureOffsetX = c.txOffset[0];
      this.textureOffsetY = c.txOffset[1];
      // fiel: func_78790_a(offset, dimensions, mcScale) do original
      this.cubeList.add(
         new TblModelCube(
            c.txOffset[0], c.txOffset[1],
            c.offset[0], c.offset[1], c.offset[2],
            c.dimensions[0], c.dimensions[1], c.dimensions[2],
            c.mcScale, c.mcScale, c.mcScale,
            c.txMirror, this.textureWidth, this.textureHeight
         )
      );
      this.rotationPointX = c.position[0];
      this.rotationPointY = c.position[1];
      this.rotationPointZ = c.position[2];
      this.rotateAngleX = (float)Math.toRadians(c.rotation[0]);
      this.rotateAngleY = (float)Math.toRadians(c.rotation[1]);
      this.rotateAngleZ = (float)Math.toRadians(c.rotation[2]);
      this.renderScale = c.scale[0] == 1.0F && c.scale[1] == 1.0F && c.scale[2] == 1.0F ? null : c.scale;
      this.setInitState();
   }

   @Override
   public void render(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, float scale) {
      if (this.renderScale != null) {
         pose.pushPose();
         // NOTA (1.21.1): os glTranslatef(field_82906_o...) do original somem
         // (esses campos nunca eram atribuidos no 1.7, sempre 0) — resta a
         // escala sobre o ponto de rotacao, como no GL imediato.
         pose.translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         pose.scale(this.renderScale[0], this.renderScale[1], this.renderScale[2]);
         pose.translate(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
         super.render(pose, consumer, packedLight, packedOverlay, color, scale);
         pose.popPose();
      } else {
         super.render(pose, consumer, packedLight, packedOverlay, color, scale);
      }
   }
}
