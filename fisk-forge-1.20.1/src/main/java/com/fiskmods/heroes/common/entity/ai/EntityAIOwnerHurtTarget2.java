package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.ai.EntityAITarget;

public class EntityAIOwnerHurtTarget2 extends EntityAITarget {
   EntityIronMan theIronMan;
   LivingEntity theTarget;
   private int attackTime;

   public EntityAIOwnerHurtTarget2(EntityIronMan entity) {
      super(entity, false);
      this.theIronMan = entity;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      this.theTarget = owner.getLastAttacker();
      int i = owner.getLastAttackerTime();
      return i != this.attackTime && this.isSuitableTarget(this.theTarget, false);
   }

   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.theTarget);
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.attackTime = owner.getLastAttackerTime();
      }

      super.startExecuting();
   }
}
