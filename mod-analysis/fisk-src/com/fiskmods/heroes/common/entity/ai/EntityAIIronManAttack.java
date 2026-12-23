package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;

public class EntityAIIronManAttack extends EntityAIArrowAttack {
   private final EntityLiving entityHost;

   public EntityAIIronManAttack(IRangedAttackMob mob, double moveSpeed, int delay, float range) {
      this(mob, moveSpeed, delay, delay, range);
   }

   public EntityAIIronManAttack(IRangedAttackMob mob, double moveSpeed, int minDelay, int maxDelay, float range) {
      super(mob, moveSpeed, minDelay, maxDelay, range);
      this.entityHost = (EntityLiving)mob;
   }

   public boolean func_75250_a() {
      return !Vars.SUIT_OPEN.get(this.entityHost) && super.func_75250_a();
   }
}
