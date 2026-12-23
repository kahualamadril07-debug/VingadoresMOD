package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.compat.GL11;

public class TblModelRenderer extends AbstractTblModelRenderer {
   public final float[] renderScale;

   public TblModelRenderer(TblModelBase model, TblCube c) {
      super(model, c.name);
      this.mirror = c.txMirror;
      this.setTextureOffset(c.txOffset[0], c.txOffset[1]);
      this.addBox(c.offset[0], c.offset[1], c.offset[2], c.dimensions[0], c.dimensions[1], c.dimensions[2], c.mcScale);
      this.setRotationPoint(c.position[0], c.position[1], c.position[2]);
      this.rotateAngleX = (float)Math.toRadians(c.rotation[0]);
      this.rotateAngleY = (float)Math.toRadians(c.rotation[1]);
      this.rotateAngleZ = (float)Math.toRadians(c.rotation[2]);
      this.renderScale = c.scale[0] == 1.0F && c.scale[1] == 1.0F && c.scale[2] == 1.0F ? null : c.scale;
      this.setInitState();
   }

   @Override
   public void render(float scale) {
      if (this.renderScale != null) {
         GL11.glPushMatrix();
         GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
         GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
         GL11.glScalef(this.renderScale[0], this.renderScale[1], this.renderScale[2]);
         GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
         GL11.glTranslatef(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
         super.render(scale);
         GL11.glPopMatrix();
      } else {
         super.render(scale);
      }
   }
}
