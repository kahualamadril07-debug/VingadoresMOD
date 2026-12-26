package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityGrossArrow (1.7.10): flecha EntityGrossArrow — comportamento completo no lote entity. */
public class EntityGrossArrow extends EntityTrickArrow {
   public EntityGrossArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
