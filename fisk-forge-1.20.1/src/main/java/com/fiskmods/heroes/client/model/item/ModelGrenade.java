package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelGrenade extends ModelBase {
   private final ModelRenderer bb_main;
   private final ModelRenderer cube_r1;
   private final ModelRenderer cube_r2;
   private final ModelRenderer cube_r3;

   public ModelGrenade() {
      this.textureWidth = 8;
      this.textureHeight = 8;
      this.bb_main = new ModelRenderer(this);
      this.bb_main.setRotationPoint(0.0F, 24.0F, 0.0F);
      this.bb_main.cubeList.add(new ModelBox(this.bb_main, 0, 0, -0.5F, -3.0F, -0.5F, 1, 3, 1, 0.0F));
      this.bb_main.cubeList.add(new ModelBox(this.bb_main, 0, 4, -0.5039F, -1.8F, -0.5039F, 1, 2, 1, 0.1F));
      this.cube_r1 = new ModelRenderer(this);
      this.cube_r1.setRotationPoint(0.0F, -3.3834F, 0.6725F);
      this.bb_main.addChild(this.cube_r1);
      this.setRotationAngle(this.cube_r1, -1.3963F, 0.0F, 0.0F);
      this.cube_r1.cubeList.add(new ModelBox(this.cube_r1, 2, 1, -0.5F, 0.0F, 0.0F, 1, 0, 2, 0.0F));
      this.cube_r2 = new ModelRenderer(this);
      this.cube_r2.setRotationPoint(0.0F, -3.0F, -0.25F);
      this.bb_main.addChild(this.cube_r2);
      this.setRotationAngle(this.cube_r2, 0.3927F, 0.0F, 0.0F);
      this.cube_r2.cubeList.add(new ModelBox(this.cube_r2, 2, 0, -0.5F, 0.0F, 0.0F, 1, 0, 1, 0.0F));
      this.cube_r3 = new ModelRenderer(this);
      this.cube_r3.setRotationPoint(0.0F, -2.0F, 0.0F);
      this.bb_main.addChild(this.cube_r3);
      this.setRotationAngle(this.cube_r3, 0.0F, 0.0F, -3.1416F);
      this.cube_r3.cubeList.add(new ModelBox(this.cube_r3, 0, 4, -0.5F, -0.8F, -0.5F, 1, 2, 1, 0.1F));
   }

   public void render() {
      this.bb_main.render(0.0625F);
   }

   public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
