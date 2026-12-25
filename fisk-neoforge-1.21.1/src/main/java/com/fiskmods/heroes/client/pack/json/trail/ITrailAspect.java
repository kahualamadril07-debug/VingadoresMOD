package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ITrailAspect (1.7.10): aspecto do rastro c/ V9Wrapper — lógica original integral. */
public interface ITrailAspect {
   ITrailAspect DEFAULT = new ITrailAspect() {
      @Override
      public Integer getColor() {
         return -1;
      }

      @Override
      public Integer getColor(LivingEntity entity) {
         return this.getColor();
      }

      @Override
      public Vec3 getVecColor() {
         return SHRenderHelper.WHITE;
      }

      @Override
      public Vec3 getVecColor(LivingEntity entity) {
         return this.getVecColor();
      }

      @Override
      public boolean isLightning() {
         return true;
      }
   };

   Integer getColor();

   Integer getColor(LivingEntity var1);

   Vec3 getVecColor();

   Vec3 getVecColor(LivingEntity var1);

   boolean isLightning();

   class V9Wrapper<T extends ITrailAspect> implements ITrailAspect {
      private final T parent;

      public V9Wrapper(T aspect) {
         this.parent = aspect;
      }

      public T get() {
         return this.parent;
      }

      @Override
      public Integer getColor() {
         return this.parent.getColor();
      }

      @Override
      public Integer getColor(LivingEntity entity) {
         if (this.isLightning()) {
            ITrailAspect v9 = SHResourceHandler.getV9Trail().getTrailLightning();
            if (DataVar.isTracking(entity)) {
               float f = Vars.VEL9_CONVERT.interpolate(entity).floatValue();
               if (f == 1.0F) {
                  return v9.getColor();
               }

               if (f == 0.0F) {
                  return this.getColor();
               }

               return SHRenderHelper.getHex(SHRenderHelper.fade(this.getColor(), v9.getColor(), f));
            }

            if (StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
               return v9.getColor();
            }
         }

         return this.getColor();
      }

      @Override
      public Vec3 getVecColor() {
         return this.parent.getVecColor();
      }

      @Override
      public Vec3 getVecColor(LivingEntity entity) {
         if (this.isLightning()) {
            ITrailAspect v9 = SHResourceHandler.getV9Trail().getTrailLightning();
            if (DataVar.isTracking(entity)) {
               return SHRenderHelper.fade(this.getVecColor(), v9.getVecColor(), Vars.VEL9_CONVERT.interpolate(entity).floatValue());
            }

            if (StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
               return v9.getVecColor();
            }
         }

         return this.getVecColor();
      }

      @Override
      public boolean isLightning() {
         return this.parent.isLightning();
      }
   }
}
