package com.fiskmods.heroes.client.pack.json.model;

import org.lwjgl.opengl.GL11;

public class TblModelRenderer extends AbstractTblModelRenderer {
   public final float[] renderScale;

   public TblModelRenderer(TblModelBase model, TblCube c) {
      super(model, c.name);
      this.field_78809_i = c.txMirror;
      this.func_78784_a(c.txOffset[0], c.txOffset[1]);
      this.func_78790_a(c.offset[0], c.offset[1], c.offset[2], c.dimensions[0], c.dimensions[1], c.dimensions[2], c.mcScale);
      this.func_78793_a(c.position[0], c.position[1], c.position[2]);
      this.field_78795_f = (float)Math.toRadians(c.rotation[0]);
      this.field_78796_g = (float)Math.toRadians(c.rotation[1]);
      this.field_78808_h = (float)Math.toRadians(c.rotation[2]);
      this.renderScale = c.scale[0] == 1.0F && c.scale[1] == 1.0F && c.scale[2] == 1.0F ? null : c.scale;
      this.setInitState();
   }

   @Override
   public void func_78785_a(float scale) {
      if (this.renderScale != null) {
         GL11.glPushMatrix();
         GL11.glTranslatef(this.field_82906_o, this.field_82908_p, this.field_82907_q);
         GL11.glTranslatef(this.field_78800_c * scale, this.field_78797_d * scale, this.field_78798_e * scale);
         GL11.glScalef(this.renderScale[0], this.renderScale[1], this.renderScale[2]);
         GL11.glTranslatef(-this.field_82906_o, -this.field_82908_p, -this.field_82907_q);
         GL11.glTranslatef(-this.field_78800_c * scale, -this.field_78797_d * scale, -this.field_78798_e * scale);
         super.func_78785_a(scale);
         GL11.glPopMatrix();
      } else {
         super.func_78785_a(scale);
      }
   }
}
