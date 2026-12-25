package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class EntityAIFollowOwner2 extends Goal {
   private EntityIronMan theIronMan;
   private LivingEntity theOwner;
   Level theWorld;
   private double field_75336_f;
   private PathNavigation petPathfinder;
   private int field_75343_h;
   float maxDist;
   float minDist;
   private boolean field_75344_i;

   public EntityAIFollowOwner2(EntityIronMan entity, double d, float min, float max) {
      this.theIronMan = entity;
      this.theWorld = entity.level;
      this.field_75336_f = d;
      this.petPathfinder = entity.getNavigation();
      this.minDist = min;
      this.maxDist = max;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      LivingEntity entitylivingbase = this.theIronMan.getOwner();
      if (entitylivingbase == null) {
         return false;
      }

      if (Vars.SUIT_OPEN.get(this.theIronMan)) {
         return false;
      }

      if (this.theIronMan.distanceToSqr(entitylivingbase) < this.minDist * this.minDist) {
         return false;
      }

      this.theOwner = entitylivingbase;
      return true;
   }

   public boolean continueExecuting() {
      return !this.petPathfinder.noPath()
         && this.theIronMan.distanceToSqr(this.theOwner) > this.maxDist * this.maxDist
         && !Vars.SUIT_OPEN.get(this.theIronMan);
   }

   public void startExecuting() {
      this.field_75343_h = 0;
      this.field_75344_i = this.theIronMan.getNavigation().getAvoidsWater();
      this.theIronMan.getNavigation().setAvoidsWater(false);
   }

   public void resetTask() {
      this.theOwner = null;
      this.petPathfinder.clearPathEntity();
      this.theIronMan.getNavigation().setAvoidsWater(this.field_75344_i);
   }

   public void updateTask() {
      this.theIronMan.getLookHelper().setLookPositionWithEntity(this.theOwner, 10.0F, this.theIronMan.getVerticalFaceSpeed());
      if (!Vars.SUIT_OPEN.get(this.theIronMan) && --this.field_75343_h <= 0) {
         this.field_75343_h = 10;
         if (!this.petPathfinder.tryMoveToEntityLiving(this.theOwner, this.field_75336_f)
            && !this.theIronMan.getLeashed()
            && this.theIronMan.distanceToSqr(this.theOwner) >= 144.0) {
            int i = Mth.floor(this.theOwner.getX()) - 2;
            int j = Mth.floor(this.theOwner.getZ()) - 2;
            int k = Mth.floor(this.theOwner.getBoundingBox().minY);

            for (int l = 0; l <= 4; l++) {
               for (int i1 = 0; i1 <= 4; i1++) {
                  if ((l < 1 || i1 < 1 || l > 3 || i1 > 3)
                     && Level.doesBlockHaveSolidTopSurface(this.theWorld, i + l, k - 1, j + i1)
                     && !this.theWorld.getBlockState(i + l, k, j + i1).isRedstoneConductor()
                     && !this.theWorld.getBlockState(i + l, k + 1, j + i1).isRedstoneConductor()) {
                     this.theIronMan.moveTo(i + l + 0.5F, k, j + i1 + 0.5F, this.theIronMan.yRot, this.theIronMan.xRot);
                     this.petPathfinder.clearPathEntity();
                     return;
                  }
               }
            }
         }
      }
   }
}
