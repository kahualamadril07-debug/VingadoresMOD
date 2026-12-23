package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.data.type.PlayerPerspective;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntityFrame;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.Display;

public class SHEntityRenderer extends EntityRenderer {
   private final Minecraft mc;
   private Entity pointedEntity;

   public SHEntityRenderer(Minecraft mc) {
      super(mc, mc.getResourceManager());
      this.mc = mc;
   }

   public void updateCameraAndRender(float partialTicks) {
      if (this.mc.thePlayer != null && !this.mc.thePlayer.isPlayerSleeping()) {
         boolean flag = (Vars.WEB_RAPPEL_TIMER.get(this.mc.thePlayer) > 0.0F || WallCrawling.isInverted(this.mc.thePlayer))
            && Display.isActive()
            && this.mc.inGameHasFocus
            && !this.mc.gameSettings.smoothCamera;
         if (flag) {
            this.mc.mouseHelper.mouseXYChange();
            float f1 = this.mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
            float f2 = f1 * f1 * f1 * -8.0F;
            float f3 = this.mc.mouseHelper.deltaX * f2;
            float f4 = this.mc.mouseHelper.deltaY * f2;
            byte b0 = 1;
            if (this.mc.gameSettings.invertMouse) {
               b0 = -1;
            }

            this.mc.thePlayer.setAngles(f3, f4 * b0);
            this.mc.inGameHasFocus = false;
         }

         this.mc.thePlayer.yOffset = (2.0F - PlayerPerspective.eyeHeight) * 1.62F;
         super.updateCameraAndRender(partialTicks);
         if (flag) {
            this.mc.inGameHasFocus = true;
         }

         this.mc.thePlayer.yOffset = 1.62F;
      } else {
         super.updateCameraAndRender(partialTicks);
      }
   }

   public void getMouseOver(float partialTicks) {
      if (this.mc.renderViewEntity != null && this.mc.theWorld != null) {
         this.mc.pointedEntity = null;
         double dist = SHHelper.getReachDistance(this.mc.thePlayer, this.mc.playerController.getBlockReachDistance());
         this.mc.objectMouseOver = this.mc.renderViewEntity.rayTrace(dist, partialTicks);
         double d1 = dist;
         Vec3 vec3 = this.mc.renderViewEntity.getPosition(partialTicks);
         if (this.mc.playerController.extendedReach()) {
            dist = SHHelper.getReachDistance(this.mc.thePlayer, 6.0);
            d1 = SHHelper.getReachDistance(this.mc.thePlayer, 6.0);
         } else {
            if (dist > SHHelper.getReachDistance(this.mc.thePlayer, 3.0)) {
               d1 = SHHelper.getReachDistance(this.mc.thePlayer, 3.0);
            }

            dist = d1;
         }

         if (this.mc.objectMouseOver != null) {
            d1 = this.mc.objectMouseOver.hitVec.distanceTo(vec3);
         }

         Vec3 vec31 = this.mc.renderViewEntity.getLook(partialTicks);
         Vec3 vec32 = vec3.addVector(vec31.xCoord * dist, vec31.yCoord * dist, vec31.zCoord * dist);
         this.pointedEntity = null;
         Vec3 vec33 = null;
         float f1 = 1.0F;
         double d2 = d1;

         for (Entity entity : this.mc
            .theWorld
            .getEntitiesWithinAABBExcludingEntity(
               this.mc.renderViewEntity,
               this.mc
                  .renderViewEntity
                  .boundingBox
                  .addCoord(vec31.xCoord * dist, vec31.yCoord * dist, vec31.zCoord * dist)
                  .expand(f1, f1, f1)
            )) {
            if (entity.canBeCollidedWith()) {
               float f2 = entity.getCollisionBorderSize();
               AABB aabb = entity.boundingBox.expand(f2, f2, f2);
               MovingObjectPosition mop = aabb.calculateIntercept(vec3, vec32);
               if (aabb.isVecInside(vec3)) {
                  if (0.0 < d2 || d2 == 0.0) {
                     this.pointedEntity = entity;
                     vec33 = mop == null ? vec3 : mop.hitVec;
                     d2 = 0.0;
                  }
               } else if (mop != null) {
                  double d3 = vec3.distanceTo(mop.hitVec);
                  if (d3 < d2 || d2 == 0.0) {
                     if (entity != this.mc.renderViewEntity.ridingEntity || entity.canRiderInteract()) {
                        this.pointedEntity = entity;
                        vec33 = mop.hitVec;
                        d2 = d3;
                     } else if (d2 == 0.0) {
                        this.pointedEntity = entity;
                        vec33 = mop.hitVec;
                     }
                  }
               }
            }
         }

         if (this.pointedEntity != null && (d2 < d1 || this.mc.objectMouseOver == null)) {
            this.mc.objectMouseOver = new MovingObjectPosition(this.pointedEntity, vec33);
            if (this.pointedEntity instanceof LivingEntity || this.pointedEntity instanceof EntityItemFrame) {
               this.mc.pointedEntity = this.pointedEntity;
            }
         }
      }
   }
}
