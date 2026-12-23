package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public enum SpeedsterPerms implements Predicate<EntityLivingBase> {
   WATER_RUN(4, t -> !t.func_70090_H() && t.func_70051_ag()),
   WALL_RUN(4, Entity::func_70051_ag);

   private final Predicate<EntityLivingBase> predicate;

   SpeedsterPerms(int speedBars, Predicate<EntityLivingBase> p) {
      this.predicate = t -> Vars.SPEEDING.get(t) && Vars.SPEED.get(t) >= speedBars && p.test(t);
   }

   public boolean test(EntityLivingBase entity) {
      return this.predicate.test(entity);
   }
}
