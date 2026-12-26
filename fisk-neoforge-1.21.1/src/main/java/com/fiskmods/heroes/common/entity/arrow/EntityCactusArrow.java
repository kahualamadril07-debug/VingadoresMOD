package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de EntityCactusArrow (1.7.10): flecha EntityCactusArrow — comportamento completo no lote entity. */
public class EntityCactusArrow extends EntityTrickArrow {
   public EntityCactusArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }
}
