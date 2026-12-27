package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

// fiel: EntityAIOwnerHurtTarget2 original — a sentry ataca o alvo atual do dono
// NOTA (1.21.1): func_110144_aD (getLastAttacker) -> getLastHurtByMob; contador func_142013_aG (getLastAttackerTime) -> getLastHurtByMobTimestamp
public class EntityAIOwnerHurtTarget2 extends TargetGoal {
   private final EntityIronMan theIronMan;
   private LivingEntity theTarget;
   private int attackTime;

   public EntityAIOwnerHurtTarget2(EntityIronMan entity) {
      super(entity, false);
      this.theIronMan = entity;
      this.setFlags(EnumSet.of(Goal.Flag.TARGET));
   }

   @Override
   public boolean canUse() {
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      this.theTarget = owner.getLastHurtByMob();
      int i = owner.getLastHurtByMobTimestamp();
      return i != this.attackTime && this.isSuitableTarget(this.theTarget, false);
   }

   @Override
   public void start() {
      this.theIronMan.setTarget(this.theTarget);
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.attackTime = owner.getLastHurtByMobTimestamp();
      }

      super.start();
   }
}
