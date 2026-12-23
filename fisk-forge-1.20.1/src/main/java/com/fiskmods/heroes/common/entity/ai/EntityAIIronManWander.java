package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

public class EntityAIIronManWander extends WaterAvoidingRandomStrollGoal {
   private EntityIronMan ironMan;

   public EntityAIIronManWander(EntityIronMan entity, double speed) {
      super(entity, speed);
      this.ironMan = entity;
   }

   public boolean shouldExecute() {
      return !Vars.SUIT_OPEN.get(this.ironMan) && super.shouldExecute();
   }

   public boolean continueExecuting() {
      return !Vars.SUIT_OPEN.get(this.ironMan) && super.continueExecuting();
   }
}
