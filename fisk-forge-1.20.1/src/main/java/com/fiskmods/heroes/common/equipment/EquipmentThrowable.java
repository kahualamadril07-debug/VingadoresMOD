package com.fiskmods.heroes.common.equipment;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EquipmentThrowable extends Equipment {
   private final BiFunction<Level, LivingEntity, Entity> constructor;

   public EquipmentThrowable(EquipmentType type, EquipmentSet set, BiFunction<Level, LivingEntity, Entity> func) {
      super(type, set);
      this.constructor = func;
   }

   @Override
   public Function<LivingEntity, Entity> projectileFactory() {
      return t -> this.constructor.apply(t.worldObj, t);
   }

   public static BiFunction<EquipmentType, EquipmentSet, Equipment> create(BiFunction<Level, LivingEntity, Entity> func) {
      return (t, u) -> new EquipmentThrowable(t, u, func);
   }
}
