package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityBoxingGloveArrow (1.7.10): flecha EntityBoxingGloveArrow — comportamento completo no lote entity. */
public class EntityBoxingGloveArrow extends EntityTrickArrow {
   public EntityBoxingGloveArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
