package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de SpeedsterPerms (1.7.10): permissões do velocista (correr na água/parede) — lógica original integral. */
public enum SpeedsterPerms implements Predicate<LivingEntity> {
   WATER_RUN(4, t -> !t.isInWater() && t.isSprinting()),
   WALL_RUN(4, Entity::isSprinting);

   private final Predicate<LivingEntity> predicate;

   SpeedsterPerms(int speedBars, Predicate<LivingEntity> p) {
      this.predicate = t -> Vars.SPEEDING.get(t) && Vars.SPEED.get(t) >= speedBars && p.test(t);
   }

   public boolean test(LivingEntity entity) {
      return this.predicate.test(entity);
   }
}
