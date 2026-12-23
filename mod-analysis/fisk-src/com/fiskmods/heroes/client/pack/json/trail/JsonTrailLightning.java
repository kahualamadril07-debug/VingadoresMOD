package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class JsonTrailLightning extends JsonConstantContainer implements ITrailAspect {
   private final JsonConstant<Integer> color = this.init("color", Integer.class, -1);
   private final JsonConstant<Integer> density = this.init("density", Integer.class, 6);
   private final JsonConstant<Float> differ = this.init("differ", Float.class, 0.435F);
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, 1.0F);
   private Vec3 vecColor;

   public JsonTrailLightning() {
   }

   @Override
   public Integer getColor() {
      return this.color.get();
   }

   @Override
   public Integer getColor(EntityLivingBase entity) {
      return this.getColor();
   }

   @Override
   public Vec3 getVecColor() {
      if (this.vecColor == null) {
         this.vecColor = SHRenderHelper.getColorFromHex(this.getColor());
      }

      return this.vecColor;
   }

   @Override
   public Vec3 getVecColor(EntityLivingBase entity) {
      return this.getVecColor();
   }

   @Override
   public boolean isLightning() {
      return true;
   }

   public Integer getDensity() {
      return this.density.get();
   }

   public Float getDiffer() {
      return this.differ.get();
   }

   public Float getOpacity() {
      return this.opacity.get();
   }
}
