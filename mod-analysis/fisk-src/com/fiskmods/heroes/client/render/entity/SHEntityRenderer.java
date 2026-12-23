package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.data.type.PlayerPerspective;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.Display;

public class SHEntityRenderer extends EntityRenderer {
   private final Minecraft mc;
   private Entity pointedEntity;

   public SHEntityRenderer(Minecraft mc) {
      super(mc, mc.func_110442_L());
      this.mc = mc;
   }

   public void func_78480_b(float partialTicks) {
      if (this.mc.field_71439_g != null && !this.mc.field_71439_g.func_70608_bn()) {
         boolean flag = (Vars.WEB_RAPPEL_TIMER.get(this.mc.field_71439_g) > 0.0F || WallCrawling.isInverted(this.mc.field_71439_g))
            && Display.isActive()
            && this.mc.field_71415_G
            && !this.mc.field_71474_y.field_74326_T;
         if (flag) {
            this.mc.field_71417_B.func_74374_c();
            float f1 = this.mc.field_71474_y.field_74341_c * 0.6F + 0.2F;
            float f2 = f1 * f1 * f1 * -8.0F;
            float f3 = this.mc.field_71417_B.field_74377_a * f2;
            float f4 = this.mc.field_71417_B.field_74375_b * f2;
            byte b0 = 1;
            if (this.mc.field_71474_y.field_74338_d) {
               b0 = -1;
            }

            this.mc.field_71439_g.func_70082_c(f3, f4 * b0);
            this.mc.field_71415_G = false;
         }

         this.mc.field_71439_g.field_70129_M = (2.0F - PlayerPerspective.eyeHeight) * 1.62F;
         super.func_78480_b(partialTicks);
         if (flag) {
            this.mc.field_71415_G = true;
         }

         this.mc.field_71439_g.field_70129_M = 1.62F;
      } else {
         super.func_78480_b(partialTicks);
      }
   }

   public void func_78473_a(float partialTicks) {
      if (this.mc.field_71451_h != null && this.mc.field_71441_e != null) {
         this.mc.field_147125_j = null;
         double dist = SHHelper.getReachDistance(this.mc.field_71439_g, this.mc.field_71442_b.func_78757_d());
         this.mc.field_71476_x = this.mc.field_71451_h.func_70614_a(dist, partialTicks);
         double d1 = dist;
         Vec3 vec3 = this.mc.field_71451_h.func_70666_h(partialTicks);
         if (this.mc.field_71442_b.func_78749_i()) {
            dist = SHHelper.getReachDistance(this.mc.field_71439_g, 6.0);
            d1 = SHHelper.getReachDistance(this.mc.field_71439_g, 6.0);
         } else {
            if (dist > SHHelper.getReachDistance(this.mc.field_71439_g, 3.0)) {
               d1 = SHHelper.getReachDistance(this.mc.field_71439_g, 3.0);
            }

            dist = d1;
         }

         if (this.mc.field_71476_x != null) {
            d1 = this.mc.field_71476_x.field_72307_f.func_72438_d(vec3);
         }

         Vec3 vec31 = this.mc.field_71451_h.func_70676_i(partialTicks);
         Vec3 vec32 = vec3.func_72441_c(vec31.field_72450_a * dist, vec31.field_72448_b * dist, vec31.field_72449_c * dist);
         this.pointedEntity = null;
         Vec3 vec33 = null;
         float f1 = 1.0F;
         double d2 = d1;

         for (Entity entity : this.mc
            .field_71441_e
            .func_72839_b(
               this.mc.field_71451_h,
               this.mc
                  .field_71451_h
                  .field_70121_D
                  .func_72321_a(vec31.field_72450_a * dist, vec31.field_72448_b * dist, vec31.field_72449_c * dist)
                  .func_72314_b(f1, f1, f1)
            )) {
            if (entity.func_70067_L()) {
               float f2 = entity.func_70111_Y();
               AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(f2, f2, f2);
               MovingObjectPosition mop = aabb.func_72327_a(vec3, vec32);
               if (aabb.func_72318_a(vec3)) {
                  if (0.0 < d2 || d2 == 0.0) {
                     this.pointedEntity = entity;
                     vec33 = mop == null ? vec3 : mop.field_72307_f;
                     d2 = 0.0;
                  }
               } else if (mop != null) {
                  double d3 = vec3.func_72438_d(mop.field_72307_f);
                  if (d3 < d2 || d2 == 0.0) {
                     if (entity != this.mc.field_71451_h.field_70154_o || entity.canRiderInteract()) {
                        this.pointedEntity = entity;
                        vec33 = mop.field_72307_f;
                        d2 = d3;
                     } else if (d2 == 0.0) {
                        this.pointedEntity = entity;
                        vec33 = mop.field_72307_f;
                     }
                  }
               }
            }
         }

         if (this.pointedEntity != null && (d2 < d1 || this.mc.field_71476_x == null)) {
            this.mc.field_71476_x = new MovingObjectPosition(this.pointedEntity, vec33);
            if (this.pointedEntity instanceof EntityLivingBase || this.pointedEntity instanceof EntityItemFrame) {
               this.mc.field_147125_j = this.pointedEntity;
            }
         }
      }
   }
}
