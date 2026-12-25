package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de JsonTrailFlicker (1.7.10): cintilação do rastro — constantes originais. */
public class JsonTrailFlicker extends JsonConstantContainer implements ITrailAspect {
   private final JsonConstant<Integer> color = this.init("color", Integer.class, -1);
   private final JsonConstant<Integer> density = this.init("density", Integer.class, 16);
   private final JsonConstant<Float> frequency = this.init("frequency", Float.class, 0.4F);
   private final JsonConstant<Float> length = this.init("length", Float.class, 0.1F);
   private final JsonConstant<Float> spread = this.init("spread", Float.class, 1.0F);
   private final JsonConstant<Float> opacity = this.init("opacity", Float.class, 1.0F);
   private final JsonConstant<Boolean> confined = this.init("confined", Boolean.class, false);
   private Vec3 vecColor;

   public JsonTrailFlicker() {
   }

   @Override
   public Integer getColor() {
      return this.color.get();
   }

   @Override
   public Integer getColor(LivingEntity entity) {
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
   public Vec3 getVecColor(LivingEntity entity) {
      return this.getVecColor();
   }

   @Override
   public boolean isLightning() {
      return true;
   }

   public Integer getDensity() {
      return this.density.get();
   }

   public Float getFrequency() {
      return this.frequency.get();
   }

   public Float getLength() {
      return this.length.get();
   }

   public Float getSpread() {
      return this.spread.get();
   }

   public Float getOpacity() {
      return this.opacity.get();
   }

   public Boolean isConfined() {
      return this.confined.get();
   }
}
