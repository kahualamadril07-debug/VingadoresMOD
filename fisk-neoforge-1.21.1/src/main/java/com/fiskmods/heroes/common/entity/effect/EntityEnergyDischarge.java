package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEnergyDischarge (1.7.10): extends EntityLightningCast (hierarquia fiel). */
public class EntityEnergyDischarge extends EntityLightningCast {
   public EntityEnergyDischarge(EntityType<?> type, Level level) {
      super(type, level);
   }
}
