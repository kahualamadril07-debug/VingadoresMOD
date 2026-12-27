package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;

// fiel: EntityAIIronManAttack original — ataque à distância (EntityAIArrowAttack) que não roda com a suit aberta
// NOTA (1.21.1): EntityAIArrowAttack -> RangedAttackGoal; ctor (mob, intervalo único) do original omitido (sem uso além do IronMan)
public class EntityAIIronManAttack extends RangedAttackGoal {
   private final PathfinderMob entityHost;

   public <T extends PathfinderMob & RangedAttackMob> EntityAIIronManAttack(T mob, double moveSpeed, int minDelay, int maxDelay, float range) {
      super(mob, moveSpeed, minDelay, maxDelay, range);
      this.entityHost = mob;
   }

   @Override
   public boolean canUse() {
      return !Vars.SUIT_OPEN.get(this.entityHost) && super.canUse();
   }
}
