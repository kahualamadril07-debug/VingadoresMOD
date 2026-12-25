package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityEffect (1.7.10): base dos efeitos. Comportamento na fase 3/4. */
public abstract class AbstractEntityEffect extends Entity {
   protected AbstractEntityEffect(EntityType<?> type, Level level) {
      super(type, level);
   }
}
