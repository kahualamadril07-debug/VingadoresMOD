package com.fiskmods.heroes.common.equipment;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EquipmentThrowable extends Equipment {
   private final BiFunction<World, EntityLivingBase, Entity> constructor;

   public EquipmentThrowable(EquipmentType type, EquipmentSet set, BiFunction<World, EntityLivingBase, Entity> func) {
      super(type, set);
      this.constructor = func;
   }

   @Override
   public Function<EntityLivingBase, Entity> projectileFactory() {
      return t -> this.constructor.apply(t.field_70170_p, t);
   }

   public static BiFunction<EquipmentType, EquipmentSet, Equipment> create(BiFunction<World, EntityLivingBase, Entity> func) {
      return (t, u) -> new EquipmentThrowable(t, u, func);
   }
}
