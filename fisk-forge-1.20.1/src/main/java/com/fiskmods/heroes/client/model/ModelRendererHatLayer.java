package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelRendererHatLayer extends ModelRenderer {
   private static final ModelBiped MODEL_DUMMY = new ModelBiped();
   private final ModelBiped modelBiped;
   private final ModelRenderer parent;
   private final ModelRenderer hatLayer;

   public ModelRendererHatLayer(ModelBiped model, ModelRenderer headwear) {
      super(MODEL_DUMMY, model.bipedHeadwear.boxName);
      MODEL_DUMMY.boxList.clear();
      this.parent = model.bipedHeadwear;
      this.hatLayer = headwear;
      this.modelBiped = model;
      sync(this.parent, this);
      this.setTextureSize(model.textureWidth, model.textureHeight);
   }

   public void addChild(ModelRenderer p_78792_1_) {
      this.parent.addChild(p_78792_1_);
      this.childModels = this.parent.childModels;
   }

   public ModelRenderer setTextureOffset(int p_78784_1_, int p_78784_2_) {
      if (this.parent != null) {
         this.parent.setTextureOffset(p_78784_1_, p_78784_2_);
         super.setTextureOffset(p_78784_1_, p_78784_2_);
      }

      return this;
   }

   public ModelRenderer addBox(String p_78786_1_, float p_78786_2_, float p_78786_3_, float p_78786_4_, int p_78786_5_, int p_78786_6_, int p_78786_7_) {
      this.parent.addBox(p_78786_1_, p_78786_2_, p_78786_3_, p_78786_4_, p_78786_5_, p_78786_6_, p_78786_7_);
      this.cubeList = this.parent.cubeList;
      return this;
   }

   public ModelRenderer addBox(float p_78789_1_, float p_78789_2_, float p_78789_3_, int p_78789_4_, int p_78789_5_, int p_78789_6_) {
      this.parent.addBox(p_78789_1_, p_78789_2_, p_78789_3_, p_78789_4_, p_78789_5_, p_78789_6_);
      this.cubeList = this.parent.cubeList;
      return this;
   }

   public void addBox(float p_78790_1_, float p_78790_2_, float p_78790_3_, int p_78790_4_, int p_78790_5_, int p_78790_6_, float p_78790_7_) {
      this.parent.addBox(p_78790_1_, p_78790_2_, p_78790_3_, p_78790_4_, p_78790_5_, p_78790_6_, p_78790_7_);
      this.cubeList = this.parent.cubeList;
   }

   public void setRotationPoint(float p_78793_1_, float p_78793_2_, float p_78793_3_) {
      this.parent.setRotationPoint(p_78793_1_, p_78793_2_, p_78793_3_);
      super.setRotationPoint(p_78793_1_, p_78793_2_, p_78793_3_);
   }

   @SideOnly(Side.CLIENT)
   public void render(float p_78785_1_) {
      sync(this, this.parent);
      ModelBipedMultiLayer.sync(this, this.hatLayer);
      this.hatLayer.render(p_78785_1_);
   }

   @SideOnly(Side.CLIENT)
   public void renderWithRotation(float p_78791_1_) {
      sync(this, this.parent);
      ModelBipedMultiLayer.sync(this, this.hatLayer);
      this.hatLayer.renderWithRotation(p_78791_1_);
   }

   @SideOnly(Side.CLIENT)
   public void postRender(float p_78794_1_) {
      sync(this, this.parent);
      this.parent.postRender(p_78794_1_);
   }

   public ModelRenderer setTextureSize(int p_78787_1_, int p_78787_2_) {
      if (this.parent != null) {
         this.parent.setTextureSize(p_78787_1_, p_78787_2_);
         super.setTextureSize(p_78787_1_, p_78787_2_);
      }

      return this;
   }

   public ModelRenderer reset() {
      sync(this, this.parent);
      return this.parent;
   }

   private static void sync(ModelRenderer from, ModelRenderer to) {
      to.textureWidth = from.textureWidth;
      to.textureHeight = from.textureHeight;
      to.rotationPointX = from.rotationPointX;
      to.rotationPointY = from.rotationPointY;
      to.rotationPointZ = from.rotationPointZ;
      to.rotateAngleX = from.rotateAngleX;
      to.rotateAngleY = from.rotateAngleY;
      to.rotateAngleZ = from.rotateAngleZ;
      to.offsetX = from.offsetX;
      to.offsetY = from.offsetY;
      to.offsetZ = from.offsetZ;
      to.mirror = from.mirror;
      to.showModel = from.showModel;
      to.cubeList = from.cubeList;
      to.childModels = from.childModels;
   }
}
