package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntitySmokeBombArrow (1.7.10): flecha EntitySmokeBombArrow — comportamento completo no lote entity. */
public class EntitySmokeBombArrow extends EntityTrickArrow {
   public EntitySmokeBombArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
