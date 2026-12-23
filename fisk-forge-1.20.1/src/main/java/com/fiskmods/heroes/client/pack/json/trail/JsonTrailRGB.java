package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Color;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class JsonTrailRGB extends JsonTrail {
   public final float hueShift;

   public JsonTrailRGB(IResourceManager manager, int step) throws IOException {
      this.hueShift = step / 360.0F;
      this.parent = "fiskheroes:velocity_nine";
      this.inherit(SHResourceHandler.getV9Trail());
      this.init(manager);
      this.postInit(manager);
   }

   @Override
   public void inherit(JsonTrail parent) throws IOException {
      if (parent != null) {
         if (parent.lightning != null) {
            this.lightning = new JsonTrailRGB.RGBWrapper<>(new JsonTrailLightning());
         }

         if (parent.flicker != null) {
            this.flicker = new JsonTrailRGB.RGBWrapper<>(new JsonTrailFlicker());
         }
      }

      super.inherit(parent);
   }

   private class RGBWrapper<T extends ITrailAspect> extends ITrailAspect.V9Wrapper<T> implements ITrailAspect {
      public RGBWrapper(T aspect) {
         super(aspect);
      }

      private Integer getColorInternal(Entity entity) {
         return Color.HSBtoRGB((entity.ticksExisted + ClientRenderHandler.renderTick) * JsonTrailRGB.this.hueShift % 1.0F, 1.0F, 1.0F);
      }

      private Vec3 getVecColorInternal(Entity entity) {
         return SHRenderHelper.getColorFromHex(this.getColorInternal(entity));
      }

      @Override
      public Integer getColor() {
         return this.getColorInternal(Minecraft.getMinecraft().thePlayer);
      }

      @Override
      public Integer getColor(LivingEntity entity) {
         if (this.isLightning()) {
            ITrailAspect v9 = SHResourceHandler.getV9Trail().getTrailLightning();
            if (DataVar.isTracking(entity)) {
               float f = Vars.VEL9_CONVERT.interpolate(entity);
               if (f == 1.0F) {
                  return v9.getColor();
               }

               if (f == 0.0F) {
                  return this.getColorInternal(entity);
               }

               return SHRenderHelper.getHex(SHRenderHelper.fade(this.getColorInternal(entity), v9.getColor(), f));
            }

            if (StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
               return v9.getColor();
            }
         }

         return this.getColorInternal(entity);
      }

      @Override
      public Vec3 getVecColor() {
         return this.getVecColorInternal(Minecraft.getMinecraft().thePlayer);
      }

      @Override
      public Vec3 getVecColor(LivingEntity entity) {
         if (this.isLightning()) {
            ITrailAspect v9 = SHResourceHandler.getV9Trail().getTrailLightning();
            if (DataVar.isTracking(entity)) {
               return SHRenderHelper.fade(this.getVecColorInternal(entity), v9.getVecColor(), Vars.VEL9_CONVERT.interpolate(entity));
            }

            if (StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
               return v9.getVecColor();
            }
         }

         return this.getVecColorInternal(entity);
      }
   }
}
