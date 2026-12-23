package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.level.entity.Mob;
import net.minecraft.world.level.entity.IRangedAttackMob;
import net.minecraft.world.level.entity.ai.EntityAIArrowAttack;

public class EntityAIIronManAttack extends EntityAIArrowAttack {
   private final Mob entityHost;

   public EntityAIIronManAttack(IRangedAttackMob mob, double moveSpeed, int delay, float range) {
      this(mob, moveSpeed, delay, delay, range);
   }

   public EntityAIIronManAttack(IRangedAttackMob mob, double moveSpeed, int minDelay, int maxDelay, float range) {
      super(mob, moveSpeed, minDelay, maxDelay, range);
      this.entityHost = (Mob)mob;
   }

   public boolean shouldExecute() {
      return !Vars.SUIT_OPEN.get(this.entityHost) && super.shouldExecute();
   }
}
