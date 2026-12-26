package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityBlazeArrow (1.7.10): flecha EntityBlazeArrow — comportamento completo no lote entity. */
public class EntityBlazeArrow extends EntityTrickArrow {
   public EntityBlazeArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
