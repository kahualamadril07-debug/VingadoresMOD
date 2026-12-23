package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelMannequin extends HumanoidModel {
   public ModelMannequin(float f, boolean mirror) {
      this(0.0F, f, mirror);
   }

   public ModelMannequin(float scale, float f, boolean mirror) {
      this(scale, 0.0F, f, 64, mirror ? 32 : 64, mirror);
   }

   public ModelMannequin(float scale, float f, float f1, int width, int height, boolean mirror) {
      super(scale, f, width, height);
      this.textureWidth = width;
      this.textureHeight = height;
      this.bipedCloak = new ModelRenderer(this, 0, 0);
      this.bipedCloak.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, scale);
      this.bipedEars = new ModelRenderer(this, 24, 0);
      this.bipedEars.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, scale);
      this.bipedHead = new ModelRenderer(this, 0, 0);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
      this.bipedHead.setRotationPoint(0.0F, 0.0F + f, 0.0F);
      this.bipedHeadwear = new ModelRenderer(this, 32, 0);
      this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + f1);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + f, 0.0F);
      this.bipedBody = new ModelRenderer(this, 16, 16);
      this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
      this.bipedBody.setRotationPoint(0.0F, 0.0F + f, 0.0F);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale);
      this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + f, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + f, 0.0F);
      this.bipedLeftArm = mirror ? new ModelRenderer(this, 40, 16) : new ModelRenderer(this, 32, 48);
      this.bipedLeftArm.mirror = mirror;
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale);
      this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + f, 0.0F);
      this.bipedLeftLeg = mirror ? new ModelRenderer(this, 0, 16) : new ModelRenderer(this, 16, 48);
      this.bipedLeftLeg.mirror = mirror;
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + f, 0.0F);
   }
}
