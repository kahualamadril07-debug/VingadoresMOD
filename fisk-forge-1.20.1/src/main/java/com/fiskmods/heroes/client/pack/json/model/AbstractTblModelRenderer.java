package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.client.compat.ModelRenderer;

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

   public void addChild(ModelRenderer renderer) {
      super.addChild(renderer);
      if (renderer instanceof AbstractTblModelRenderer) {
         ((AbstractTblModelRenderer)renderer).parent = this;
      }
   }

   protected void setInitState() {
      this.defRotationPointX = this.rotationPointX;
      this.defRotationPointY = this.rotationPointY;
      this.defRotationPointZ = this.rotationPointZ;
      this.defRotateAngleX = this.rotateAngleX;
      this.defRotateAngleY = this.rotateAngleY;
      this.defRotateAngleZ = this.rotateAngleZ;
   }

   public void render(float scale) {
      super.render(scale);
      this.resetOwnDefaults();
   }

   private void resetOwnDefaults() {
      this.rotationPointX = this.defRotationPointX;
      this.rotationPointY = this.defRotationPointY;
      this.rotationPointZ = this.defRotationPointZ;
      this.rotateAngleX = this.defRotateAngleX;
      this.rotateAngleY = this.defRotateAngleY;
      this.rotateAngleZ = this.defRotateAngleZ;
   }

   public void resetDefaults() {
      this.resetOwnDefaults();
      if (this.childModels != null) {
         this.childModels.forEach(AbstractTblModelRenderer::resetDefaults);
      }
   }
}
