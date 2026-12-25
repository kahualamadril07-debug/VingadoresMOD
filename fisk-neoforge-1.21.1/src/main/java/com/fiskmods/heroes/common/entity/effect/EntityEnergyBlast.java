package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityEnergyBlast (1.7.10): extends AbstractEntityCastEffect (hierarquia fiel). Comportamento na fase 3/4. */
public class EntityEnergyBlast extends AbstractEntityCastEffect {
   public EntityEnergyBlast(EntityType<?> type, Level level) {
      super(type, level);
   }
}
