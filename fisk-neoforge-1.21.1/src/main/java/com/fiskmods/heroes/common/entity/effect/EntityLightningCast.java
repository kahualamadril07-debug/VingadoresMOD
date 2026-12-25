package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityLightningCast (1.7.10): extends AbstractEntityBlastEffect (hierarquia fiel). */
public class EntityLightningCast extends AbstractEntityBlastEffect {
   public EntityLightningCast(EntityType<?> type, Level level) {
      super(type, level);
   }
}
