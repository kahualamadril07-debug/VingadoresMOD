package com.fiskmods.heroes.client.pack.json.model;

import net.minecraft.client.model.ModelRenderer;

public abstract class AbstractTblModelRenderer extends ModelRenderer {
   public AbstractTblModelRenderer parent;
   private float defRotationPointX;
   private float defRotationPointY;
   private float defRotationPointZ;
   private float defRotateAngleX;
   private float defRotateAngleY;
   private float defRotateAngleZ;

   public AbstractTblModelRenderer(TblModelBase model, String name) {
      super(model, name);
      model.add(this);
   }

   public void func_78792_a(ModelRenderer renderer) {
      super.func_78792_a(renderer);
      if (renderer instanceof AbstractTblModelRenderer) {
         ((AbstractTblModelRenderer)renderer).parent = this;
      }
   }

   protected void setInitState() {
      this.defRotationPointX = this.field_78800_c;
      this.defRotationPointY = this.field_78797_d;
      this.defRotationPointZ = this.field_78798_e;
      this.defRotateAngleX = this.field_78795_f;
      this.defRotateAngleY = this.field_78796_g;
      this.defRotateAngleZ = this.field_78808_h;
   }

   public void func_78785_a(float scale) {
      super.func_78785_a(scale);
      this.resetOwnDefaults();
   }

   private void resetOwnDefaults() {
      this.field_78800_c = this.defRotationPointX;
      this.field_78797_d = this.defRotationPointY;
      this.field_78798_e = this.defRotationPointZ;
      this.field_78795_f = this.defRotateAngleX;
      this.field_78796_g = this.defRotateAngleY;
      this.field_78808_h = this.defRotateAngleZ;
   }

   public void resetDefaults() {
      this.resetOwnDefaults();
      if (this.field_78805_m != null) {
         this.field_78805_m.forEach(AbstractTblModelRenderer::resetDefaults);
      }
   }
}
