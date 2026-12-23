package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.ai.EntityAITarget;

public class EntityAIOwnerHurtByTarget2 extends EntityAITarget {
   EntityIronMan theIronMan;
   LivingEntity theOwnerAttacker;
   private int revenge;

   public EntityAIOwnerHurtByTarget2(EntityIronMan entity) {
      super(entity, false);
      this.theIronMan = entity;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      this.theOwnerAttacker = owner.getAITarget();
      int i = owner.getRevengeTimer();
      return i != this.revenge && this.isSuitableTarget(this.theOwnerAttacker, false);
   }

   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.theOwnerAttacker);
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.revenge = owner.getRevengeTimer();
      }

      super.startExecuting();
   }
}
