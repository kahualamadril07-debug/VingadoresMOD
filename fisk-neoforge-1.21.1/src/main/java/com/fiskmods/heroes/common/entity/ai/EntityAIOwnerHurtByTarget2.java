package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.entity.EntityIronMan;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

// fiel: EntityAIOwnerHurtByTarget2 original — a sentry ataca quem feriu o dono
// NOTA (1.21.1): func_70643_av (getAITarget) -> getTarget; contador func_142015_aE (getRevengeTimer) -> getLastHurtByMobTimestamp
public class EntityAIOwnerHurtByTarget2 extends TargetGoal {
   private final EntityIronMan theIronMan;
   private LivingEntity theOwnerAttacker;
   private int revenge;

   public EntityAIOwnerHurtByTarget2(EntityIronMan entity) {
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

      this.theOwnerAttacker = owner instanceof net.minecraft.world.entity.Mob mob ? mob.getTarget() : null;
      int i = owner.getLastHurtByMobTimestamp();
      return i != this.revenge && this.theIronMan.canAttack(this.theOwnerAttacker);
   }

   @Override
   public void start() {
      this.theIronMan.setTarget(this.theOwnerAttacker);
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner != null) {
         this.revenge = owner.getLastHurtByMobTimestamp();
      }

      super.start();
   }
}
