package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import net.minecraft.entity.ai.EntityAIWander;

public class EntityAIIronManWander extends EntityAIWander {
   private EntityIronMan ironMan;

   public EntityAIIronManWander(EntityIronMan entity, double speed) {
      super(entity, speed);
      this.ironMan = entity;
   }

   public boolean func_75250_a() {
      return !Vars.SUIT_OPEN.get(this.ironMan) && super.func_75250_a();
   }

   public boolean func_75253_b() {
      return !Vars.SUIT_OPEN.get(this.ironMan) && super.func_75253_b();
   }
}
